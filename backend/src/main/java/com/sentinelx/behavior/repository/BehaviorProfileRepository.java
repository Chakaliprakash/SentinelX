package com.sentinelx.behavior.repository;

import java.util.Optional;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import com.sentinelx.behavior.model.BehaviorProfile;

public interface BehaviorProfileRepository extends JpaRepository<BehaviorProfile, Long> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select profile from BehaviorProfile profile " +
            "where profile.applicationId = :applicationId and profile.actorId = :actorId")
    Optional<BehaviorProfile> findForUpdate(@Param("applicationId") Long applicationId,
                                            @Param("actorId") String actorId);
}
