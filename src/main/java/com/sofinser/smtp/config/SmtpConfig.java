package com.sofinser.smtp.config;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableConfigurationProperties(SmtpProperties.class)
public class SmtpConfig {}
