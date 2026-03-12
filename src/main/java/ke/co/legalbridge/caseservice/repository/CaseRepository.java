package ke.co.legalbridge.caseservice.repository;

import ke.co.legalbridge.caseservice.model.Case;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface CaseRepository extends JpaRepository<Case, UUID> {

    Optional<Case> findByCaseNumber(String caseNumber);

    Optional<Case> findByCaseNumberAndClientId(String caseNumber, UUID clientId);

}
