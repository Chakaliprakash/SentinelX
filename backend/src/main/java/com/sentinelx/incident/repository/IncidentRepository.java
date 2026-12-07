package com.sentinelx.incident.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import com.sentinelx.incident.model.Incident;

public interface IncidentRepository extends JpaRepository<Incident, Long> {
    Optional<Incident> findFirstByApplicationIdAndSubjectKeyAndStatusInOrderByLastSeenDesc(
            Long applicationId, String subjectKey, List<String> statuses);

    Page<Incident> findAllByOrderByLastSeenDesc(Pageable pageable);
}
