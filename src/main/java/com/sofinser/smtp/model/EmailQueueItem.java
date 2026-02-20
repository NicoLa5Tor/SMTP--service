package com.sofinser.smtp.model;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Lob;
import jakarta.persistence.Table;

@Entity
@Table(name = "SN_NOT_CONTROL_ENVIOS", schema = "SNIES_HECAA_V3")
public class EmailQueueItem {

  @Id
  @Column(name = "ID")
  private Long id;

  @Column(name = "ASUNTO")
  private String subject;

  @Lob
  @Column(name = "MENSAJE")
  private String message;

  @Column(name = "DESTINATARIO_TO")
  private String recipientTo;

  @Column(name = "DESTINATARIO_CC")
  private String recipientCc;

  @Column(name = "FECHA_CREACION")
  private LocalDateTime createdAt;

  @Column(name = "ESTADO_ENVIO")
  private String status;

  @Column(name = "ERROR_ENVIO")
  private String error;

  @Column(name = "HOST_NAME")
  private String hostName;

  @Column(name = "ID_PLANTILLA")
  private Long templateId;

  @Column(name = "REPLY_ID")
  private String replyId;

  @Column(name = "REINTENTOS")
  private Integer retries;

  @Column(name = "ID_MODULO")
  private Long moduleId;

  @Column(name = "FECHA_PROGRAMADO")
  private LocalDateTime scheduledAt;

  @Column(name = "FECHA_ENVIO")
  private LocalDateTime sentAt;

  public Long getId() {
    return id;
  }

  public void setId(Long id) {
    this.id = id;
  }

  public String getSubject() {
    return subject;
  }

  public void setSubject(String subject) {
    this.subject = subject;
  }

  public String getMessage() {
    return message;
  }

  public void setMessage(String message) {
    this.message = message;
  }

  public String getRecipientTo() {
    return recipientTo;
  }

  public void setRecipientTo(String recipientTo) {
    this.recipientTo = recipientTo;
  }

  public String getRecipientCc() {
    return recipientCc;
  }

  public void setRecipientCc(String recipientCc) {
    this.recipientCc = recipientCc;
  }

  public String getStatus() {
    return status;
  }

  public void setStatus(String status) {
    this.status = status;
  }

  public String getError() {
    return error;
  }

  public void setError(String error) {
    this.error = error;
  }

  public String getHostName() {
    return hostName;
  }

  public void setHostName(String hostName) {
    this.hostName = hostName;
  }

  public Long getTemplateId() {
    return templateId;
  }

  public void setTemplateId(Long templateId) {
    this.templateId = templateId;
  }

  public String getReplyId() {
    return replyId;
  }

  public void setReplyId(String replyId) {
    this.replyId = replyId;
  }

  public Integer getRetries() {
    return retries;
  }

  public void setRetries(Integer retries) {
    this.retries = retries;
  }

  public Long getModuleId() {
    return moduleId;
  }

  public void setModuleId(Long moduleId) {
    this.moduleId = moduleId;
  }

  public LocalDateTime getScheduledAt() {
    return scheduledAt;
  }

  public void setScheduledAt(LocalDateTime scheduledAt) {
    this.scheduledAt = scheduledAt;
  }

  public LocalDateTime getCreatedAt() {
    return createdAt;
  }

  public void setCreatedAt(LocalDateTime createdAt) {
    this.createdAt = createdAt;
  }

  public LocalDateTime getSentAt() {
    return sentAt;
  }

  public void setSentAt(LocalDateTime sentAt) {
    this.sentAt = sentAt;
  }
}
