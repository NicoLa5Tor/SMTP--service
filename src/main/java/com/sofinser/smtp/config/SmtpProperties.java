package com.sofinser.smtp.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "smtp")
public class SmtpProperties {

  private long pollMs = 10000;
  private int batchSize = 25;
  private long moduleId = 1;
  private String from;
  private String replyTo;
  private String resendApiKey;
  private String resendBaseUrl = "https://api.resend.com";
  private int maxErrorLength = 2000;
  private int maxRetries = 5;
  private int recoverMinutes = 10;
  private long recoverIntervalMs = 300000;
  private int retryDelayMinutes = 1;

  public long getPollMs() {
    return pollMs;
  }

  public void setPollMs(long pollMs) {
    this.pollMs = pollMs;
  }

  public int getBatchSize() {
    return batchSize;
  }

  public void setBatchSize(int batchSize) {
    this.batchSize = batchSize;
  }

  public long getModuleId() {
    return moduleId;
  }

  public void setModuleId(long moduleId) {
    this.moduleId = moduleId;
  }

  public String getFrom() {
    return from;
  }

  public void setFrom(String from) {
    this.from = from;
  }

  public String getReplyTo() {
    return replyTo;
  }

  public void setReplyTo(String replyTo) {
    this.replyTo = replyTo;
  }

  public String getResendApiKey() {
    return resendApiKey;
  }

  public void setResendApiKey(String resendApiKey) {
    this.resendApiKey = resendApiKey;
  }

  public String getResendBaseUrl() {
    return resendBaseUrl;
  }

  public void setResendBaseUrl(String resendBaseUrl) {
    this.resendBaseUrl = resendBaseUrl;
  }

  public int getMaxErrorLength() {
    return maxErrorLength;
  }

  public void setMaxErrorLength(int maxErrorLength) {
    this.maxErrorLength = maxErrorLength;
  }

  public int getMaxRetries() {
    return maxRetries;
  }

  public void setMaxRetries(int maxRetries) {
    this.maxRetries = maxRetries;
  }

  public int getRecoverMinutes() {
    return recoverMinutes;
  }

  public void setRecoverMinutes(int recoverMinutes) {
    this.recoverMinutes = recoverMinutes;
  }

  public long getRecoverIntervalMs() {
    return recoverIntervalMs;
  }

  public void setRecoverIntervalMs(long recoverIntervalMs) {
    this.recoverIntervalMs = recoverIntervalMs;
  }

  public int getRetryDelayMinutes() {
    return retryDelayMinutes;
  }

  public void setRetryDelayMinutes(int retryDelayMinutes) {
    this.retryDelayMinutes = retryDelayMinutes;
  }
}
