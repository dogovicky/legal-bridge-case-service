package ke.co.legalbridge.caseservice.repository;

import ke.co.legalbridge.caseservice.model.CaseHandleRequest;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface CaseHandleRequestRepository extends JpaRepository<CaseHandleRequest, UUID> {

    boolean existsByCaseEntity_IdAndTargetId(UUID caseId, UUID targetId);

    Optional<CaseHandleRequest> findByCaseEntity_IdAndTargetId(UUID caseId, UUID targetId);

    @Modifying
    @Transactional
    @Query("UPDATE CaseHandleRequest hr SET hr.status = CANCELLED " +
            "WHERE hr.caseEntity.id = :caseId " +
            "AND hr.targetId != :acceptedTargetId " +
            "AND hr.status = PENDING")
    void cancelOtherRequests(@Param("caseId") UUID caseId, @Param("acceptedTargetId") UUID acceptedTargetId);

    Optional<CaseHandleRequest> findByCaseEntity_Id(UUID caseId);

}
