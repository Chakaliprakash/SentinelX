package com.sentinelx.response.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import com.sentinelx.response.model.ResponseRequest;

public interface ResponseRequestRepository extends JpaRepository<ResponseRequest, Long> {
    Page<ResponseRequest> findAllByOrderByCreatedAtDesc(Pageable pageable);
}
