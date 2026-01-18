package com.example.project;

import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.beans.factory.annotation.Value;

@SpringBootApplication
public class ProjectApplication {
  private static final Logger log = LoggerFactory.getLogger(ProjectApplication.class);

  @Value("${DB_URL:}")
  private String dbUrl;

  @Value("${DB_USER:}")
  private String dbUser;

  @Value("${DB_PASSWORD:}")
  private String dbPassword;

  @Value("${JWT_SECRET:}")
  private String jwtSecret;

  @Value("${JWT_EXPIRATION_MS:}")
  private String jwtExpirationMs;

  @Value("${JWT_REFRESH_EXPIRATION_MS:}")
  private String jwtRefreshExpirationMs;

  @Value("${CORS_ALLOWED_ORIGINS:}")
  private String corsAllowedOrigins;

  @Value("${spring.datasource.url}")
  private String propDatasourceUrl;

  @Value("${spring.datasource.username}")
  private String propDatasourceUsername;

  @Value("${spring.datasource.password}")
  private String propDatasourcePassword;

  @Value("${app.jwt.secret}")
  private String propJwtSecret;

  @Value("${app.jwt.expiration-ms}")
  private String propJwtExpirationMs;

  @Value("${app.jwt.refresh-expiration-ms}")
  private String propJwtRefreshExpirationMs;

  @Value("${app.cors.allowed-origins}")
  private String propCorsAllowedOrigins;

  @PostConstruct
  void test() {
    log.info("ENV DB_URL = {}", safe(dbUrl));
    log.info("ENV DB_USER = {}", safe(dbUser));
    log.info("ENV DB_PASSWORD = {}", mask(dbPassword));
    log.info("ENV JWT_SECRET = {}", mask(jwtSecret));
    log.info("ENV JWT_EXPIRATION_MS = {}", safe(jwtExpirationMs));
    log.info("ENV JWT_REFRESH_EXPIRATION_MS = {}", safe(jwtRefreshExpirationMs));
    log.info("ENV CORS_ALLOWED_ORIGINS = {}", safe(corsAllowedOrigins));

    log.info("PROP spring.datasource.url = {}", safe(propDatasourceUrl));
    log.info("PROP spring.datasource.username = {}", safe(propDatasourceUsername));
    log.info("PROP spring.datasource.password = {}", mask(propDatasourcePassword));
    log.info("PROP app.jwt.secret = {}", mask(propJwtSecret));
    log.info("PROP app.jwt.expiration-ms = {}", safe(propJwtExpirationMs));
    log.info("PROP app.jwt.refresh-expiration-ms = {}", safe(propJwtRefreshExpirationMs));
    log.info("PROP app.cors.allowed-origins = {}", safe(propCorsAllowedOrigins));
  }

  private static String safe(String value) {
    if (value == null || value.isBlank()) {
      return "<NOT SET>";
    }
    return value;
  }

  private static String mask(String value) {
    if (value == null || value.isBlank()) {
      return "<NOT SET>";
    }
    int len = value.length();
    if (len <= 4) {
      return "****";
    }
    return value.substring(0, 2) + "****" + value.substring(len - 2) + " (len=" + len + ")";
  }

  public static void main(String[] args) {
    SpringApplication.run(ProjectApplication.class, args);
  }
}
