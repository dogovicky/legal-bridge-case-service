package ke.co.legalbridge.caseservice.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.UuidGenerator;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "case_assignments")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class CaseAssignment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @UuidGenerator
    private UUID id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "case_id", nullable = false, unique = true)
    private Case caseEntity;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "application_id", nullable = false)
    private CaseApplication caseApplication;

    private UUID lawyerId;
    private UUID lawFirmId;
    private String assignedType;

    private BigDecimal agreedFee;
    private String contractTerms;

    private LocalDate startDate;
    private LocalDate expectedEndDate;

    private String assignmentStatus;

    private String completionNotes;
    private String terminationReason;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
