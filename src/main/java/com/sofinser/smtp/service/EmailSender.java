package com.sofinser.smtp.service;

import com.sofinser.smtp.config.SmtpProperties;
import com.sofinser.smtp.model.EmailQueueItem;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
public class EmailSender {

  private final SmtpProperties properties;
  private final HttpClient httpClient;

  public EmailSender(SmtpProperties properties) {
    this.properties = properties;
    this.httpClient = HttpClient.newHttpClient();
  }

  public void send(EmailQueueItem item) throws Exception {
    if (!StringUtils.hasText(item.getRecipientTo())) {
      throw new IllegalArgumentException("Destinatario requerido");
    }
    if (!StringUtils.hasText(properties.getResendApiKey())) {
      throw new IllegalStateException("RESEND_API_KEY es obligatorio");
    }
    if (!StringUtils.hasText(properties.getFrom())) {
      throw new IllegalStateException("RESEND_FROM_EMAIL es obligatorio");
    }

    HttpRequest request = HttpRequest.newBuilder()
        .uri(URI.create(resolveBaseUrl() + "/emails"))
        .header("Authorization", "Bearer " + properties.getResendApiKey().trim())
        .header("Content-Type", "application/json")
        .POST(HttpRequest.BodyPublishers.ofString(buildPayload(item)))
        .build();

    HttpResponse<String> response;
    try {
      response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
    } catch (IOException | InterruptedException ex) {
      if (ex instanceof InterruptedException) {
        Thread.currentThread().interrupt();
      }
      throw new IllegalStateException("Error enviando correo con Resend", ex);
    }

    if (response.statusCode() < 200 || response.statusCode() >= 300) {
      String body = response.body();
      if (!StringUtils.hasText(body)) {
        body = "HTTP " + response.statusCode();
      }
      throw new IllegalStateException(body);
    }
  }

  private String resolveBaseUrl() {
    String baseUrl = properties.getResendBaseUrl();
    if (!StringUtils.hasText(baseUrl)) {
      return "https://api.resend.com";
    }
    return baseUrl.trim().replaceAll("/+$", "");
  }

  private String buildPayload(EmailQueueItem item) {
    StringBuilder json = new StringBuilder();
    json.append('{')
        .append("\"from\":\"").append(escapeJson(properties.getFrom().trim())).append('"')
        .append(",\"to\":[\"").append(escapeJson(item.getRecipientTo().trim())).append('"');

    if (StringUtils.hasText(item.getRecipientCc())) {
      for (String cc : item.getRecipientCc().split(",")) {
        if (StringUtils.hasText(cc)) {
          json.append(",\"").append(escapeJson(cc.trim())).append('"');
        }
      }
    }

    json.append(']')
        .append(",\"subject\":\"").append(escapeJson(defaultString(item.getSubject()))).append('"')
        .append(",\"html\":\"").append(escapeJson(defaultString(item.getMessage()))).append('"');

    if (StringUtils.hasText(properties.getReplyTo())) {
      json.append(",\"reply_to\":\"").append(escapeJson(properties.getReplyTo().trim())).append('"');
    }

    json.append('}');
    return json.toString();
  }

  private String defaultString(String value) {
    return value == null ? "" : value;
  }

  private String escapeJson(String value) {
    StringBuilder escaped = new StringBuilder(value.length() + 16);
    for (int i = 0; i < value.length(); i++) {
      char ch = value.charAt(i);
      switch (ch) {
        case '"' -> escaped.append("\\\"");
        case '\\' -> escaped.append("\\\\");
        case '\b' -> escaped.append("\\b");
        case '\f' -> escaped.append("\\f");
        case '\n' -> escaped.append("\\n");
        case '\r' -> escaped.append("\\r");
        case '\t' -> escaped.append("\\t");
        default -> {
          if (ch < 0x20) {
            escaped.append(String.format("\\u%04x", (int) ch));
          } else {
            escaped.append(ch);
          }
        }
      }
    }
    return escaped.toString();
  }
}
