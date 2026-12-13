package vn.hutech.intern.incident.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import vn.hutech.intern.incident.domain.DetectionSource;
import vn.hutech.intern.incident.domain.ImpactLevel;
import vn.hutech.intern.incident.domain.IncidentCategory;
import vn.hutech.intern.incident.domain.ResponsibleUnit;

import java.time.LocalDate;
import java.time.LocalDateTime;

public record CreateIncidentRequest(
    @NotNull(message = "Ngày ghi nhận không được để trống")
    LocalDate recordedDate,

    @NotNull(message = "Nguồn phát hiện không được để trống")
    DetectionSource detectionSource,

    @NotNull(message = "Phân loại sự cố không được để trống")
    IncidentCategory category,

    @NotNull(message = "Mức ảnh hưởng không được để trống")
    ImpactLevel impactLevel,

    @NotBlank(message = "Hệ thống / thiết bị bị ảnh hưởng không được để trống")
    @Size(max = 255)
    String affectedSystem,

    @NotBlank(message = "Phạm vi ảnh hưởng không được để trống")
    @Size(max = 255)
    String impactScope,

    LocalDateTime startedAt,
    LocalDateTime recoveredAt,

    @NotBlank(message = "Mô tả hiện tượng không được để trống")
    @Size(max = 1000)
    String symptom,

    @Size(max = 500)
    String rootCause,

    @Size(max = 1000)
    String temporaryFix,

    @Size(max = 500)
    String resolutionResult,

    @NotNull(message = "Đơn vị / người phụ trách không được để trống")
    ResponsibleUnit responsibleUnit,

    @Size(max = 1000)
    String preventiveAction,

    boolean backupActivated
) {
}
