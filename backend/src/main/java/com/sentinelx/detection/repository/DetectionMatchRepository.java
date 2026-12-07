package com.sentinelx.detection.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import com.sentinelx.detection.model.DetectionMatch;

public interface DetectionMatchRepository extends JpaRepository<DetectionMatch, Long> {
    boolean existsByDedupKey(String dedupKey);
    Page<DetectionMatch> findAllByOrderByDetectedAtDesc(Pageable pageable);
}