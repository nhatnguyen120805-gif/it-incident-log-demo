package vn.hutech.intern.incident.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import jakarta.persistence.Version;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(
    name = "INCIDENTS",
    indexes = {
        @Index(name = "idx_inc_status_date", columnList = "status, recorded_date"),
        @Index(name = "idx_inc_impact_cat", columnList = "impact_level, category")
    }
)
public class Incident {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // 01 NHẬN DIỆN
    @Column(name = "recorded_date", nullable = false)
    private LocalDate recordedDate;

    @Enumerated(EnumType.STRING)
    @Column(name = "detection_source", nullable = false, length = 30)
    private DetectionSource detectionSource;

    @Enumerated(EnumType.STRING)
    @Column(name = "category", nullable = false, length = 30)
    private IncidentCategory category;

    @Enumerated(EnumType.STRING)
    @Column(name = "impact_level", nullable = false, length = 30)
    private ImpactLevel impactLevel;

    // 02 ẢNH HƯỞNG
    @Column(name = "affected_system", nullable = false, length = 255)
    private String affectedSystem;

    @Column(name = "impact_scope", nullable = false, length = 255)
    private String impactScope;

    // 03 THỜI GIAN
    @Column(name = "started_at")
    private LocalDateTime startedAt;

    @Column(name = "recovered_at")
    private LocalDateTime recoveredAt;

    @Column(name = "downtime_minutes")
    private Long downtimeMinutes;

    // 04 XỬ LÝ KỸ THUẬT
    @Column(name = "symptom", nullable = false, length = 1000)
    private String symptom;

    @Column(name = "root_cause", length = 500)
    private String rootCause;

    @Column(name = "temporary_fix", length = 1000)
    private String temporaryFix;

    @Column(name = "resolution_result", length = 500)
    private String resolutionResult;

    @Enumerated(EnumType.STRING)
    @Column(name = "responsible_unit", nullable = false, length = 30)
    private ResponsibleUnit responsibleUnit;

    // 05 THEO DÕI
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 25)
    private IncidentStatus status;

    @Column(name = "preventive_action", length = 1000)
    private String preventiveAction;

    // 06 GHI CHÚ
    @Column(name = "ticket_code", nullable = false, unique = true, length = 40)
    private String ticketCode;

    @Column(name = "backup_activated", nullable = false)
    private boolean backupActivated;

    @Column(name = "reporter_confirmed", nullable = false)
    private boolean reporterConfirmed;

    @Version
    @Column(name = "version", nullable = false)
    private Long version = 0L;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    public Incident() {
    }

    @PrePersist
    protected void onCreate() {
        LocalDateTime now = LocalDateTime.now();
        this.createdAt = now;
        this.updatedAt = now;
    }

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public LocalDate getRecordedDate() {
        return recordedDate;
    }

    public void setRecordedDate(LocalDate recordedDate) {
        this.recordedDate = recordedDate;
    }

    public DetectionSource getDetectionSource() {
        return detectionSource;
    }

    public void setDetectionSource(DetectionSource detectionSource) {
        this.detectionSource = detectionSource;
    }

    public IncidentCategory getCategory() {
        return category;
    }

    public void setCategory(IncidentCategory category) {
        this.category = category;
    }

    public ImpactLevel getImpactLevel() {
        return impactLevel;
    }

    public void setImpactLevel(ImpactLevel impactLevel) {
        this.impactLevel = impactLevel;
    }

    public String getAffectedSystem() {
        return affectedSystem;
    }

    public void setAffectedSystem(String affectedSystem) {
        this.affectedSystem = affectedSystem;
    }

    public String getImpactScope() {
        return impactScope;
    }

    public void setImpactScope(String impactScope) {
        this.impactScope = impactScope;
    }

    public LocalDateTime getStartedAt() {
        return startedAt;
    }

    public void setStartedAt(LocalDateTime startedAt) {
        this.startedAt = startedAt;
    }

    public LocalDateTime getRecoveredAt() {
        return recoveredAt;
    }

    public void setRecoveredAt(LocalDateTime recoveredAt) {
        this.recoveredAt = recoveredAt;
    }

    public Long getDowntimeMinutes() {
        return downtimeMinutes;
    }

    public void setDowntimeMinutes(Long downtimeMinutes) {
        this.downtimeMinutes = downtimeMinutes;
    }

    public String getSymptom() {
        return symptom;
    }

    public void setSymptom(String symptom) {
        this.symptom = symptom;
    }

    public String getRootCause() {
        return rootCause;
    }

    public void setRootCause(String rootCause) {
        this.rootCause = rootCause;
    }

    public String getTemporaryFix() {
        return temporaryFix;
    }

    public void setTemporaryFix(String temporaryFix) {
        this.temporaryFix = temporaryFix;
    }

    public String getResolutionResult() {
        return resolutionResult;
    }

    public void setResolutionResult(String resolutionResult) {
        this.resolutionResult = resolutionResult;
    }

    public ResponsibleUnit getResponsibleUnit() {
        return responsibleUnit;
    }

    public void setResponsibleUnit(ResponsibleUnit responsibleUnit) {
        this.responsibleUnit = responsibleUnit;
    }

    public IncidentStatus getStatus() {
        return status;
    }

    public void setStatus(IncidentStatus status) {
        this.status = status;
    }

    public String getPreventiveAction() {
        return preventiveAction;
    }

    public void setPreventiveAction(String preventiveAction) {
        this.preventiveAction = preventiveAction;
    }

    public String getTicketCode() {
        return ticketCode;
    }

    public void setTicketCode(String ticketCode) {
        this.ticketCode = ticketCode;
    }

    public boolean isBackupActivated() {
        return backupActivated;
    }

    public void setBackupActivated(boolean backupActivated) {
        this.backupActivated = backupActivated;
    }

    public boolean isReporterConfirmed() {
        return reporterConfirmed;
    }

    public void setReporterConfirmed(boolean reporterConfirmed) {
        this.reporterConfirmed = reporterConfirmed;
    }

    public Long getVersion() {
        return version;
    }

    public void setVersion(Long version) {
        this.version = version;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
}
