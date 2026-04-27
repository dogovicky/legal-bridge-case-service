package ke.co.legalbridge.caseservice.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.UuidGenerator;

import java.math.BigInteger;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "case_documents")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class CaseDocument {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @UuidGenerator
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "case_id", nullable = false)
    private Case caseEntity;

    @Column(nullable = false, length = 100)
    private String documentName;

    @Column(nullable = false, length = 100)
    private String documentUrl;

    private String documentType;

    private BigInteger fileSizeBytes;
    private String mimeType;

    private UUID uploadedBy;

    private Boolean isConfidential = true;

    private LocalDateTime uploadedAt;
    private LocalDateTime createdAt;
   // private LocalDateTime updatedAt;
}


