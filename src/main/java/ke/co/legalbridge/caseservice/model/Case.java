package ke.co.legalbridge.caseservice.model;

import jakarta.persistence.*;
import ke.co.legalbridge.sharedlibraries.enums.CaseStatus;
import ke.co.legalbridge.sharedlibraries.enums.UrgencyLevel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.UuidGenerator;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;

@Entity
@Table(name = "cases")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class Case {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @UuidGenerator
    private UUID id;

    @Column(nullable = false)
    private UUID clientId; // Extract from JWT

    @Column(nullable = false)
    private UUID caseTypeId; // Selected from a dropdown fetched from the DB

    @Column(nullable = false, unique = true)
    private String caseNumber; // Auto Generated

    @Column(nullable = false)
    private String title;

    private String description;

    @Enumerated(EnumType.STRING)
    private UrgencyLevel urgencyLevel;

    private BigDecimal budgetMin;
    private BigDecimal budgetMax;

    private String preferredLanguage;

    private String locationCity;
    private String locationCountry;

    private Boolean isRemoteOk = false;

    @Enumerated(EnumType.STRING)
    private CaseStatus caseStatus; // Set to Open when user creates a case

    private Boolean isAnonymous = false;

    private LocalDateTime publishedAt;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    @OneToOne(mappedBy = "caseEntity", cascade = CascadeType.ALL, orphanRemoval = true)
    private CaseAssignment caseAssignment;

    @OneToMany(mappedBy = "caseEntity", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<CaseDocument> caseDocuments = new ArrayList<>();

    @OneToMany(mappedBy = "caseEntity", cascade =  CascadeType.ALL, orphanRemoval = true)
    private List<CaseApplication> caseApplications = new ArrayList<>();

    @OneToMany(mappedBy = "caseEntity", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<CaseStatusHistory> caseStatusHistory = new ArrayList<>();

    @OneToMany(mappedBy = "caseEntity", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<CaseActivityLog> caseActivityLogs = new ArrayList<>();

    @OneToMany(mappedBy = "caseEntity", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<CaseHandleRequest>  caseHandleRequests = new ArrayList<>();

}
