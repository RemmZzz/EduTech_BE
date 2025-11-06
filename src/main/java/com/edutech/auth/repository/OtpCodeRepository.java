package com.edutech.auth.repository;

import com.edutech.auth.entity.OtpCode;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.OffsetDateTime;
import java.util.Optional;

public interface OtpCodeRepository extends JpaRepository<OtpCode, Long> {

    Optional<OtpCode> findTopByEmailAndTypeAndUsedFalseOrderByCreatedAtDesc(String email, String type);

    long deleteByExpiresAtBefore(OffsetDateTime cutoff);
}
