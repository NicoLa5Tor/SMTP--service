package com.sofinser.smtp;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

import com.sofinser.smtp.util.DotenvLoader;

@SpringBootApplication
@EnableScheduling
public class SmtpServiceApplication {

  public static void main(String[] args) {
    DotenvLoader.loadIfPresent();
    SpringApplication.run(SmtpServiceApplication.class, args);
  }
}
