package ke.co.legalbridge.caseservice.model;

import jakarta.persistence.*;
import ke.co.legalbridge.caseservice.model.enums.ApplicationStatus;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.UuidGenerator;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "case_applications")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class CaseApplication {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @UuidGenerator
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "case_id", nullable = false)
    private Case caseEntity;

    private UUID applicantId;

    private String applicantType;
    private BigDecimal proposedFee;

    private String coverLetter;
    private Integer estimatedDurationDays;

    @Enumerated(EnumType.STRING)
    private ApplicationStatus applicationStatus;

    private String rejectionReason;

    private LocalDateTime appliedAt;
    private LocalDateTime respondedAt;
    private LocalDateTime withdrawnAt;


    //private LocalDateTime updatedAt;

    @OneToOne(mappedBy = "caseApplication",  cascade =  CascadeType.ALL)
    private CaseAssignment caseAssignment;

}
