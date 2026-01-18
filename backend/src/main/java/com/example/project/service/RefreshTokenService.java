package com.example.project.service;

import com.example.project.model.AppUser;
import com.example.project.model.RefreshToken;
import com.example.project.repository.RefreshTokenRepository;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Instant;
import java.util.Base64;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class RefreshTokenService {
  private final RefreshTokenRepository refreshTokenRepository;
  private final SecureRandom secureRandom = new SecureRandom();
  private final long refreshExpirationMs;

  public record RotationResult(AppUser user, String refreshToken) {}

  public RefreshTokenService(
      RefreshTokenRepository refreshTokenRepository,
      @Value("${app.jwt.refresh-expiration-ms}") long refreshExpirationMs) {
    this.refreshTokenRepository = refreshTokenRepository;
    this.refreshExpirationMs = refreshExpirationMs;
  }

  @Transactional
  public String issue(AppUser user) {
    String raw = generateRawToken();
    String hash = hash(raw);

    RefreshToken rt = new RefreshToken(user, hash, Instant.now().plusMillis(refreshExpirationMs));
    refreshTokenRepository.save(rt);
    return raw;
  }

  @Transactional
  public RotationResult rotate(String rawToken) {
    String hash = hash(rawToken);
    RefreshToken existing = refreshTokenRepository.findByTokenHashAndRevokedAtIsNull(hash)
        .orElseThrow(() -> new BadCredentialsException("Invalid refresh token"));

    if (existing.getExpiresAt().isBefore(Instant.now())) {
      existing.setRevokedAt(Instant.now());
      refreshTokenRepository.save(existing);
      throw new BadCredentialsException("Refresh token expired");
    }

    existing.setRevokedAt(Instant.now());
    refreshTokenRepository.save(existing);

    AppUser user = existing.getUser();
    String newRaw = issue(user);
    return new RotationResult(user, newRaw);
  }

  @Transactional
  public void revoke(String rawToken) {
    String hash = hash(rawToken);
    refreshTokenRepository.findByTokenHashAndRevokedAtIsNull(hash).ifPresent(rt -> {
      rt.setRevokedAt(Instant.now());
      refreshTokenRepository.save(rt);
    });
  }

  private String generateRawToken() {
    byte[] bytes = new byte[32];
    secureRandom.nextBytes(bytes);
    return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
  }

  private String hash(String raw) {
    try {
      MessageDigest digest = MessageDigest.getInstance("SHA-256");
      byte[] hashed = digest.digest(raw.getBytes(StandardCharsets.UTF_8));
      return Base64.getUrlEncoder().withoutPadding().encodeToString(hashed);
    } catch (NoSuchAlgorithmException e) {
      throw new IllegalStateException("SHA-256 not available", e);
    }
  }
}
