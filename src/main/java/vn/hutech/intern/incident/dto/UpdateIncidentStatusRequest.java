package vn.hutech.intern.incident.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import vn.hutech.intern.incident.domain.IncidentCategory;
import vn.hutech.intern.incident.domain.IncidentStatus;

import java.time.LocalDateTime;

public record UpdateIncidentStatusRequest(
    @NotNull(message = "Trạng thái tiếp theo không được để trống")
    IncidentStatus nextStatus,

    IncidentCategory category,
    LocalDateTime recoveredAt,

    @Size(max = 500)
    String rootCause,

    @Size(max = 1000)
    String temporaryFix,

    @Size(max = 500)
    String resolutionResult,

    @Size(max = 1000)
    String preventiveAction,

    Boolean backupActivated,
    Boolean reporterConfirmed,

    @Size(max = 500)
    String note,

    Long expectedVersion
) {
}
