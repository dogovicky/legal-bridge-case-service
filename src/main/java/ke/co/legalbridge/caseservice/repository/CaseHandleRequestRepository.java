package ke.co.legalbridge.caseservice.repository;

import ke.co.legalbridge.caseservice.dto.handlerequests.HandleRequestSummaryDTO;
import ke.co.legalbridge.caseservice.model.CaseHandleRequest;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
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

//    @Query("SELECT r FROM CaseHandleRequest r WHERE r.caseEntity.id = :caseId AND r.clientId = :clientId")
//    List<HandleRequestSummaryDTO> findAllByCaseIdAndClientId(@Param("caseId") UUID caseId, @Param("clientId") UUID clientId);

    @Query("SELECT r FROM CaseHandleRequest r WHERE r.caseEntity.id = :caseId AND r.clientId = :clientId")
    List<CaseHandleRequest> findAllByCaseIdAndClientId(
            @Param("caseId") UUID caseId,
            @Param("clientId") UUID clientId
    );


    @Query("""
            SELECT r from CaseHandleRequest r
            JOIN FETCH r.caseEntity c
            WHERE r.targetId = :lawyerProfileId
            AND r.status = 'ACCEPTED'
          """)
    List<CaseHandleRequest> findAcceptedCasesByLawyer(@Param("lawyerProfileId") UUID lawyerProfileId);

}
