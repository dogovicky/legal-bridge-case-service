package ke.co.legalbridge.caseservice.model;

import jakarta.persistence.*;
import ke.co.legalbridge.caseservice.model.enums.HandleRequestStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.UuidGenerator;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "case_handle_requests")
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class CaseHandleRequest {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @UuidGenerator
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "case_id", nullable = false)
    private Case caseEntity;

    @Column(nullable = false)
    private UUID clientId;

    @Column(nullable = false)
    private UUID targetId;

    @Column(nullable = false)
    private UUID caseTypeId;

    @Enumerated(EnumType.STRING)
    private HandleRequestStatus status;

    private LocalDateTime createdAt;
    private LocalDateTime expiresAt;
}
