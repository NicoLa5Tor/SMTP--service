package com.sofinser.smtp.service;

import java.util.Comparator;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.sql.Timestamp;

import com.sofinser.smtp.config.SmtpProperties;
import com.sofinser.smtp.model.EmailQueueItem;
import com.sofinser.smtp.repository.EmailQueueRepository;

@Service
public class EmailQueueService {

  private static final Logger log = LoggerFactory.getLogger(EmailQueueService.class);

  private final EmailQueueRepository repository;
  private final SmtpProperties properties;

  public EmailQueueService(EmailQueueRepository repository, SmtpProperties properties) {
    this.repository = repository;
    this.properties = properties;
  }

  @Transactional
  public List<EmailQueueItem> claimPending() {
    List<EmailQueueItem> items = repository.findPendingForUpdate(
        "PENDIENTE",
        properties.getModuleId(),
        properties.getBatchSize());
    if (items.isEmpty()) {
      return Collections.emptyList();
    }
    items.sort(Comparator
        .comparing(EmailQueueItem::getScheduledAt, Comparator.nullsFirst(Comparator.naturalOrder()))
        .thenComparing(EmailQueueItem::getCreatedAt, Comparator.nullsFirst(Comparator.naturalOrder()))
        .thenComparing(EmailQueueItem::getId));
    List<Long> ids = items.stream()
        .map(EmailQueueItem::getId)
        .collect(Collectors.toList());
    int updated = repository.markAsSending(ids, properties.getModuleId());
    if (updated != ids.size()) {
      log.warn("Aviso: se marcaron {} de {} registros como ENVIANDO.", updated, ids.size());
    }
    return items;
  }

  @Transactional
  public void markAsSent(long id) {
    repository.markAsSent(id);
  }

  @Transactional
  public void markAsError(long id, String error, int retries) {
    if (retries >= properties.getMaxRetries()) {
      repository.markAsError(id, error, retries);
      return;
    }
    Timestamp nextDate = null;
    if (properties.getRetryDelayMinutes() > 0) {
      long delayMs = properties.getRetryDelayMinutes() * 60L * 1000L;
      nextDate = new Timestamp(System.currentTimeMillis() + delayMs);
    }
    repository.markAsPending(id, error, retries, nextDate);
  }

  @Transactional
  public int recoverStuck() {
    return repository.recoverStuck(
        properties.getModuleId(),
        properties.getRecoverMinutes(),
        properties.getMaxRetries());
  }

  @Transactional
  public int markStuckAsError() {
    String error = "MAX_REINTENTOS";
    return repository.markStuckAsError(
        properties.getModuleId(),
        properties.getRecoverMinutes(),
        properties.getMaxRetries(),
        error);
  }
}
