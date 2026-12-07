package com.sentinelx.behavior.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.sentinelx.behavior.dto.BehaviorAnomalyResponse;
import com.sentinelx.behavior.repository.BehaviorAnomalyRepository;

@Service
public class BehaviorAnomalyQueryService {
    private final BehaviorAnomalyRepository anomalies;

    public BehaviorAnomalyQueryService(BehaviorAnomalyRepository anomalies) {
        this.anomalies = anomalies;
    }

    @Transactional(readOnly = true)
    public Page<BehaviorAnomalyResponse> latest(int page, int size) {
        if (page < 0 || size < 1 || size > 100) {
            throw new IllegalArgumentException("Page must be non-negative and size must be between 1 and 100");
        }

        return anomalies.findAllByOrderByDetectedAtDesc(
                        PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "detectedAt")))
                .map(BehaviorAnomalyResponse::from);
    }
}
