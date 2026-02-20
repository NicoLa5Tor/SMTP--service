package com.sofinser.smtp.service;

import jakarta.mail.internet.MimeMessage;

import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.JavaMailSenderImpl;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

import com.sofinser.smtp.config.SmtpProperties;
import com.sofinser.smtp.model.EmailQueueItem;

@Service
public class EmailSender {

  private final JavaMailSender mailSender;
  private final SmtpProperties properties;

  public EmailSender(JavaMailSender mailSender, SmtpProperties properties) {
    this.mailSender = mailSender;
    this.properties = properties;
  }

  public void send(EmailQueueItem item) throws Exception {
    if (item.getRecipientTo() == null || item.getRecipientTo().isBlank()) {
      throw new IllegalArgumentException("Destinatario requerido");
    }

    MimeMessage message = mailSender.createMimeMessage();
    MimeMessageHelper helper = new MimeMessageHelper(message, "UTF-8");

    String from = resolveFrom();
    if (from != null && !from.isBlank()) {
      helper.setFrom(from);
    }

    if (properties.getReplyTo() != null && !properties.getReplyTo().isBlank()) {
      helper.setReplyTo(properties.getReplyTo());
    }

    helper.setTo(item.getRecipientTo());
    if (item.getRecipientCc() != null && !item.getRecipientCc().isBlank()) {
      helper.setCc(item.getRecipientCc());
    }

    helper.setSubject(item.getSubject() == null ? "" : item.getSubject());
    helper.setText(item.getMessage() == null ? "" : item.getMessage(), true);

    mailSender.send(message);
  }

  private String resolveFrom() {
    if (properties.getFrom() != null && !properties.getFrom().isBlank()) {
      return properties.getFrom();
    }
    if (mailSender instanceof JavaMailSenderImpl impl) {
      return impl.getUsername();
    }
    return null;
  }
}
