package ke.co.legalbridge.caseservice.repository;

import jakarta.persistence.LockModeType;
import ke.co.legalbridge.caseservice.model.CaseNumberSequence;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface CaseNumberSequenceRepository extends JpaRepository<CaseNumberSequence, String> {

    @Modifying
//    @Query(value = """
//        INSERT INTO case_number_sequences (month_year, last_count)
//        VALUES (:key, 1)
//        ON CONFLICT (month_year)
//        DO UPDATE SET last_count = case_number_sequences + 1
//        """, nativeQuery = true)
//    @Query(value = """
//        MERGE INTO case_number_sequences (month_year, last_count)
//        KEY (month_year)
//        VALUES (:key, 1)
//        """, nativeQuery = true)
    @Query(value = """
        MERGE INTO case_number_sequences AS cns
        USING (VALUES (:key)) AS vals(month_year)
        ON cns.month_year = vals.month_year
        WHEN MATCHED THEN
            UPDATE SET last_count = cns.last_count + 1
        WHEN NOT MATCHED THEN
            INSERT (month_year, last_count) VALUES (:key, 1)
        """, nativeQuery = true)
    void upsert(@Param("key") String key);

    @Query("SELECT c.lastCount FROM CaseNumberSequence c WHERE c.monthYear = :key")
    int getCount(@Param("key") String key);

    default int incrementAndGet(String key) {
        upsert(key);
        return getCount(key);
    }

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT s FROM CaseNumberSequence s WHERE s.monthYear = :key")
    Optional<CaseNumberSequence> findByIdForUpdate(@Param("key") String key);

}
