package vn.hutech.intern.incident.dto;

import vn.hutech.intern.incident.domain.IncidentStatus;

import java.time.LocalDateTime;

public record IncidentAuditLogResponse(
    Long id,
    String actorUsername,
    IncidentStatus fromStatus,
    IncidentStatus toStatus,
    String note,
    LocalDateTime loggedAt
) {
}
