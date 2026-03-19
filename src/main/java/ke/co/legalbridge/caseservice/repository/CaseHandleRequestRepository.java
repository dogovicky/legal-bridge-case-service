package ke.co.legalbridge.caseservice.repository;

import ke.co.legalbridge.caseservice.model.CaseHandleRequest;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface CaseHandleRequestRepository extends JpaRepository<CaseHandleRequest, UUID> {

    boolean existsByCaseEntity_IdAndTargetId(UUID caseId, UUID targetId);

}
