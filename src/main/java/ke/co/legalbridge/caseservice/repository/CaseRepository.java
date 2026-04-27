package ke.co.legalbridge.caseservice.repository;

import ke.co.legalbridge.caseservice.model.Case;
import ke.co.legalbridge.sharedlibraries.enums.CaseStatus;
import org.jspecify.annotations.NullMarked;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface CaseRepository extends JpaRepository<Case, UUID> {

    Optional<Case> findByCaseNumber(String caseNumber);

    Optional<Case> findByCaseNumberAndClientId(String caseNumber, UUID clientId);

    @NullMarked
    Optional<Case> findById(UUID id);

    List<Case> findAllByClientId(UUID clientId);

    void deleteCaseByCaseNumber(String caseNumber);

}
