package vn.hutech.intern.incident.service;

import jakarta.persistence.criteria.Predicate;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.hutech.intern.incident.domain.ImpactLevel;
import vn.hutech.intern.incident.domain.Incident;
import vn.hutech.intern.incident.domain.IncidentAuditLog;
import vn.hutech.intern.incident.domain.IncidentCategory;
import vn.hutech.intern.incident.domain.IncidentStatus;
import vn.hutech.intern.incident.domain.ResponsibleUnit;
import vn.hutech.intern.incident.dto.CreateIncidentRequest;
import vn.hutech.intern.incident.dto.IncidentAuditLogResponse;
import vn.hutech.intern.incident.dto.IncidentResponse;
import vn.hutech.intern.incident.dto.UpdateIncidentStatusRequest;
import vn.hutech.intern.incident.exception.BusinessRuleException;
import vn.hutech.intern.incident.exception.ResourceNotFoundException;
import vn.hutech.intern.incident.repository.IncidentAuditLogRepository;
import vn.hutech.intern.incident.repository.IncidentRepository;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class IncidentService {

    private static final Logger log = LoggerFactory.getLogger(IncidentService.class);
    private static final DateTimeFormatter YM_FMT = DateTimeFormatter.ofPattern("yyyyMM");

    private final IncidentRepository incidentRepository;
    private final IncidentAuditLogRepository auditLogRepository;

    public IncidentService(
        IncidentRepository incidentRepository,
        IncidentAuditLogRepository auditLogRepository
    ) {
        this.incidentRepository = incidentRepository;
        this.auditLogRepository = auditLogRepository;
    }

    @Transactional
    public IncidentResponse createIncident(CreateIncidentRequest req, String actorUsername) {
        Long downtime = calculateDowntimeMinutes(req.startedAt(), req.recoveredAt());
        IncidentStatus initialStatus = req.recoveredAt() != null
            ? IncidentStatus.RECOVERED
            : IncidentStatus.IN_PROGRESS;

        Incident incident = new Incident();
        incident.setRecordedDate(req.recordedDate());
        incident.setDetectionSource(req.detectionSource());
        incident.setCategory(req.category());
        incident.setImpactLevel(req.impactLevel());
        incident.setAffectedSystem(req.affectedSystem().trim());
        incident.setImpactScope(req.impactScope().trim());
        incident.setStartedAt(req.startedAt());
        incident.setRecoveredAt(req.recoveredAt());
        incident.setDowntimeMinutes(downtime);
        incident.setSymptom(req.symptom().trim());
        incident.setRootCause(trimOrNull(req.rootCause()));
        incident.setTemporaryFix(trimOrNull(req.temporaryFix()));
        incident.setResolutionResult(trimOrNull(req.resolutionResult()));
        incident.setResponsibleUnit(req.responsibleUnit());
        incident.setStatus(initialStatus);
        incident.setPreventiveAction(trimOrNull(req.preventiveAction()));
        incident.setTicketCode(nextTicketCode(req.recordedDate()));
        incident.setBackupActivated(req.backupActivated());
        incident.setReporterConfirmed(false);

        Incident saved = incidentRepository.save(incident);
        IncidentAuditLog initialLog = auditLogRepository.save(new IncidentAuditLog(
            saved,
            actorUsername,
            null,
            initialStatus,
            "Tiếp nhận và khởi tạo phiếu sự cố " + saved.getTicketCode(),
            LocalDateTime.now()
        ));

        log.info("Created synthetic incident ticket={} status={} by={}",
            saved.getTicketCode(), initialStatus, actorUsername);
        return toResponse(saved, List.of(new IncidentAuditLogResponse(
            initialLog.getId(),
            initialLog.getActorUsername(),
            initialLog.getFromStatus(),
            initialLog.getToStatus(),
            initialLog.getNote(),
            initialLog.getLoggedAt()
        )));
    }

    public Page<IncidentResponse> searchIncidents(
        IncidentStatus status,
        IncidentCategory category,
        ImpactLevel impactLevel,
        ResponsibleUnit responsibleUnit,
        String keyword,
        Pageable pageable
    ) {
        Specification<Incident> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (status != null) {
                predicates.add(cb.equal(root.get("status"), status));
            }
            if (category != null) {
                predicates.add(cb.equal(root.get("category"), category));
            }
            if (impactLevel != null) {
                predicates.add(cb.equal(root.get("impactLevel"), impactLevel));
            }
            if (responsibleUnit != null) {
                predicates.add(cb.equal(root.get("responsibleUnit"), responsibleUnit));
            }
            if (keyword != null && !keyword.isBlank()) {
                String pattern = "%" + keyword.trim().toLowerCase() + "%";
                predicates.add(cb.or(
                    cb.like(cb.lower(root.get("ticketCode")), pattern),
                    cb.like(cb.lower(root.get("affectedSystem")), pattern),
                    cb.like(cb.lower(root.get("symptom")), pattern)
                ));
            }
            return cb.and(predicates.toArray(Predicate[]::new));
        };

        return incidentRepository.findAll(spec, pageable).map(i -> toResponse(i, null));
    }

    public IncidentResponse getIncidentById(Long id) {
        Incident incident = incidentRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy sự cố có ID = " + id));
        List<IncidentAuditLogResponse> logs = auditLogRepository.findByIncidentIdOrderByLoggedAtAsc(id)
            .stream()
            .map(l -> new IncidentAuditLogResponse(
                l.getId(),
                l.getActorUsername(),
                l.getFromStatus(),
                l.getToStatus(),
                l.getNote(),
                l.getLoggedAt()
            ))
            .toList();
        return toResponse(incident, logs);
    }

    @Transactional
    public IncidentResponse updateStatus(Long id, UpdateIncidentStatusRequest req, String actorUsername) {
        Incident incident = incidentRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy sự cố có ID = " + id));

        if (req.expectedVersion() != null && !req.expectedVersion().equals(incident.getVersion())) {
            throw new ObjectOptimisticLockingFailureException(Incident.class, incident.getId());
        }

        IncidentStatus previousStatus = incident.getStatus();
        if (previousStatus == IncidentStatus.CLOSED && req.nextStatus() != IncidentStatus.CLOSED) {
            throw new BusinessRuleException("Sự cố đã đóng không được chuyển ngược lại trạng thái trước đó.");
        }

        if (req.category() != null) {
            incident.setCategory(req.category());
        }
        if (req.recoveredAt() != null) {
            incident.setRecoveredAt(req.recoveredAt());
        }
        if (req.rootCause() != null) {
            incident.setRootCause(trimOrNull(req.rootCause()));
        }
        if (req.temporaryFix() != null) {
            incident.setTemporaryFix(trimOrNull(req.temporaryFix()));
        }
        if (req.resolutionResult() != null) {
            incident.setResolutionResult(trimOrNull(req.resolutionResult()));
        }
        if (req.preventiveAction() != null) {
            incident.setPreventiveAction(trimOrNull(req.preventiveAction()));
        }
        if (req.backupActivated() != null) {
            incident.setBackupActivated(req.backupActivated());
        }
        if (req.reporterConfirmed() != null) {
            incident.setReporterConfirmed(req.reporterConfirmed());
        }

        if (req.nextStatus() == IncidentStatus.RECOVERED && incident.getRecoveredAt() == null) {
            incident.setRecoveredAt(LocalDateTime.now());
        }

        incident.setDowntimeMinutes(
            calculateDowntimeMinutes(incident.getStartedAt(), incident.getRecoveredAt())
        );

        if (req.nextStatus() == IncidentStatus.CLOSED) {
            validateClosureInvariant(incident);
        }

        incident.setStatus(req.nextStatus());
        Incident saved = incidentRepository.save(incident);

        String auditNote = trimOrNull(req.note());
        if (auditNote == null) {
            auditNote = "Cập nhật trạng thái sang " + req.nextStatus().getDisplayLabel();
        }
        auditLogRepository.save(new IncidentAuditLog(
            saved,
            actorUsername,
            previousStatus,
            req.nextStatus(),
            auditNote,
            LocalDateTime.now()
        ));

        log.info("Updated incident ticket={} {} -> {} by={}",
            saved.getTicketCode(), previousStatus, req.nextStatus(), actorUsername);
        return getIncidentById(saved.getId());
    }

    /**
     * Hospital Rule 06 (THỜI LƯỢNG):
     * Downtime = recoveredAt - startedAt in minutes (supports overnight timestamps).
     * Rejects negative durations fail-closed.
     */
    public Long calculateDowntimeMinutes(LocalDateTime startedAt, LocalDateTime recoveredAt) {
        if (startedAt == null || recoveredAt == null) {
            return null;
        }
        if (recoveredAt.isBefore(startedAt)) {
            throw new BusinessRuleException(
                "Thời điểm khôi phục sự cố không được nhỏ hơn thời điểm bắt đầu sự cố."
            );
        }
        return Duration.between(startedAt, recoveredAt).toMinutes();
    }

    /**
     * Hospital Rule 06 (THỜI LƯỢNG):
     * Level 4 (Cảnh báo) incidents do not affect clinical end-users and are excluded from clinical downtime.
     */
    public long effectiveClinicalDowntime(Incident incident) {
        if (incident.getImpactLevel() == ImpactLevel.LEVEL_4_WARNING) {
            return 0L;
        }
        return incident.getDowntimeMinutes() == null ? 0L : incident.getDowntimeMinutes();
    }

    /**
     * Hospital Rule 03 (KHÔI PHỤC / ĐÓNG) — 4 mandatory invariants before transitioning to CLOSED:
     * 1. Reporting unit confirmed stability (reporterConfirmed == true)
     * 2. Category finalized (not OTHER_VERIFYING) and rootCause documented
     * 3. Complete timestamps (startedAt & recoveredAt) for Mức 1–3
     * 4. Preventive action documented for Mức 1, Mức 2, or An toàn thông tin
     */
    public void validateClosureInvariant(Incident incident) {
        if (!incident.isReporterConfirmed()) {
            throw new BusinessRuleException(
                "Điều kiện đóng (1/4): Đơn vị sử dụng chưa xác nhận hệ thống hoạt động ổn định."
            );
        }
        if (incident.getCategory() == IncidentCategory.OTHER_VERIFYING) {
            throw new BusinessRuleException(
                "Điều kiện đóng (2/4): Phải chốt phân loại sự cố chính xác trước khi đóng (không được để 'Khác / đang xác minh')."
            );
        }
        if (incident.getRootCause() == null || incident.getRootCause().isBlank()) {
            throw new BusinessRuleException(
                "Điều kiện đóng (2/4): Phải ghi rõ nguyên nhân gốc trước khi đóng sự cố."
            );
        }
        if (incident.getImpactLevel() != ImpactLevel.LEVEL_4_WARNING
            && (incident.getStartedAt() == null || incident.getRecoveredAt() == null)) {
            throw new BusinessRuleException(
                "Điều kiện đóng (3/4): Sự cố Mức 1–3 bắt buộc phải có đầy đủ mốc thời gian bắt đầu và khôi phục."
            );
        }
        boolean requiresPreventive = incident.getImpactLevel() == ImpactLevel.LEVEL_1_CRITICAL
            || incident.getImpactLevel() == ImpactLevel.LEVEL_2_HIGH
            || incident.getCategory() == IncidentCategory.INFO_SECURITY;
        if (requiresPreventive && (incident.getPreventiveAction() == null || incident.getPreventiveAction().isBlank())) {
            throw new BusinessRuleException(
                "Điều kiện đóng (4/4): Sự cố Mức 1, Mức 2 hoặc An toàn thông tin bắt buộc phải có Giải pháp phòng ngừa."
            );
        }
    }

    private String nextTicketCode(LocalDate date) {
        long seq = incidentRepository.nextTicketSequence();
        return "INC-" + date.format(YM_FMT) + "-" + String.format("%04d", seq);
    }

    private static String trimOrNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }

    private IncidentResponse toResponse(Incident inc, List<IncidentAuditLogResponse> auditLogs) {
        return new IncidentResponse(
            inc.getId(),
            inc.getTicketCode(),
            inc.getRecordedDate(),
            inc.getDetectionSource(),
            inc.getDetectionSource().getDisplayLabel(),
            inc.getCategory(),
            inc.getCategory().getDisplayLabel(),
            inc.getImpactLevel(),
            inc.getImpactLevel().getDisplayLabel(),
            inc.getAffectedSystem(),
            inc.getImpactScope(),
            inc.getStartedAt(),
            inc.getRecoveredAt(),
            inc.getDowntimeMinutes(),
            effectiveClinicalDowntime(inc),
            inc.getSymptom(),
            inc.getRootCause(),
            inc.getTemporaryFix(),
            inc.getResolutionResult(),
            inc.getResponsibleUnit(),
            inc.getResponsibleUnit().getDisplayLabel(),
            inc.getStatus(),
            inc.getStatus().getDisplayLabel(),
            inc.getPreventiveAction(),
            inc.isBackupActivated(),
            inc.isReporterConfirmed(),
            inc.getVersion(),
            inc.getCreatedAt(),
            inc.getUpdatedAt(),
            auditLogs
        );
    }
}
