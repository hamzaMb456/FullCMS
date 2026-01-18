package com.example.project.repository;

import com.example.project.model.RefreshToken;
import java.time.Instant;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RefreshTokenRepository extends JpaRepository<RefreshToken, Long> {
  Optional<RefreshToken> findByTokenHashAndRevokedAtIsNull(String tokenHash);
  long deleteByExpiresAtBefore(Instant cutoff);
}
