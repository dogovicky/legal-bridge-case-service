package ke.co.legalbridge.caseservice.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.UuidGenerator;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "case_activity_log")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CaseActivityLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @UuidGenerator
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "case_id")
    private Case caseEntity;

    private String activityType;
    private UUID performedBy;

    @Column(columnDefinition = "TEXT", name = "activity_details")
    private String details;

    private LocalDateTime createdAt;
}
