package vn.hutech.intern.incident.dto;

import java.util.Map;

public record ReportSummaryResponse(
    long totalIncidents,
    long inProgressCount,
    long recoveredCount,
    long closedCount,
    long totalClinicalDowntimeMinutes,
    double averageClinicalDowntimeMinutes,
    long backupActivatedCount,
    Map<String, Long> byImpactLevel,
    Map<String, Long> byCategory,
    Map<String, Long> byStatus
) {
}
