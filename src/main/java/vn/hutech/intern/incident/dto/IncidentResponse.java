package vn.hutech.intern.incident.dto;

import vn.hutech.intern.incident.domain.DetectionSource;
import vn.hutech.intern.incident.domain.ImpactLevel;
import vn.hutech.intern.incident.domain.IncidentCategory;
import vn.hutech.intern.incident.domain.IncidentStatus;
import vn.hutech.intern.incident.domain.ResponsibleUnit;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public record IncidentResponse(
    Long id,
    String ticketCode,
    LocalDate recordedDate,
    DetectionSource detectionSource,
    String detectionSourceLabel,
    IncidentCategory category,
    String categoryLabel,
    ImpactLevel impactLevel,
    String impactLevelLabel,
    String affectedSystem,
    String impactScope,
    LocalDateTime startedAt,
    LocalDateTime recoveredAt,
    Long downtimeMinutes,
    Long clinicalDowntimeMinutes,
    String symptom,
    String rootCause,
    String temporaryFix,
    String resolutionResult,
    ResponsibleUnit responsibleUnit,
    String responsibleUnitLabel,
    IncidentStatus status,
    String statusLabel,
    String preventiveAction,
    boolean backupActivated,
    boolean reporterConfirmed,
    Long version,
    LocalDateTime createdAt,
    LocalDateTime updatedAt,
    List<IncidentAuditLogResponse> auditLogs
) {
}
