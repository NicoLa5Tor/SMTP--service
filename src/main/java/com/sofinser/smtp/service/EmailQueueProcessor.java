package com.sofinser.smtp.service;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import com.sofinser.smtp.config.SmtpProperties;
import com.sofinser.smtp.model.EmailQueueItem;

@Component
public class EmailQueueProcessor {

  private static final Logger log = LoggerFactory.getLogger(EmailQueueProcessor.class);

  private final EmailQueueService queueService;
  private final EmailSender emailSender;
  private final SmtpProperties properties;

  public EmailQueueProcessor(EmailQueueService queueService, EmailSender emailSender, SmtpProperties properties) {
    this.queueService = queueService;
    this.emailSender = emailSender;
    this.properties = properties;
  }

  @Scheduled(fixedDelayString = "${smtp.poll-ms:10000}")
  public void processQueue() {
    long start = System.currentTimeMillis();
    List<EmailQueueItem> items = queueService.claimPending();
    if (items.isEmpty()) {
      return;
    }

    int sent = 0;
    int failed = 0;

    for (EmailQueueItem item : items) {
      try {
        emailSender.send(item);
        queueService.markAsSent(item.getId());
        sent++;
      } catch (Exception ex) {
        int retries = item.getRetries() == null ? 0 : item.getRetries();
        String error = ex.getMessage();
        if (error == null) {
          error = ex.getClass().getSimpleName();
        }
        error = truncate(error, properties.getMaxErrorLength());
        queueService.markAsError(item.getId(), error, retries + 1);
        log.warn("Error enviando correo id {}: {}", item.getId(), error);
        failed++;
      }
    }

    long durationMs = System.currentTimeMillis() - start;
    log.info("Lote SMTP procesado. batchSize={}, claimed={}, enviadosOk={}, errores={}, duracionMs={}",
        properties.getBatchSize(), items.size(), sent, failed, durationMs);
  }

  @Scheduled(fixedDelayString = "${smtp.recover-interval-ms:300000}")
  public void recoverStuckSending() {
    int recovered = queueService.recoverStuck();
    int markedError = queueService.markStuckAsError();
    if (recovered > 0 || markedError > 0) {
      log.warn("Recovery ENVIANDO: recuperados={}, marcadosError={}", recovered, markedError);
    }
  }

  private String truncate(String message, int maxLength) {
    if (message == null || maxLength <= 0) {
      return message;
    }
    if (message.length() <= maxLength) {
      return message;
    }
    return message.substring(0, maxLength);
  }
}
