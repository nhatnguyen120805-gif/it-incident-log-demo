package vn.hutech.intern.incident.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import vn.hutech.intern.incident.domain.ImpactLevel;
import vn.hutech.intern.incident.domain.Incident;
import vn.hutech.intern.incident.domain.IncidentCategory;
import vn.hutech.intern.incident.domain.IncidentStatus;
import vn.hutech.intern.incident.dto.UpdateIncidentStatusRequest;
import vn.hutech.intern.incident.exception.BusinessRuleException;
import vn.hutech.intern.incident.repository.IncidentAuditLogRepository;
import vn.hutech.intern.incident.repository.IncidentRepository;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatNoException;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class IncidentServiceTest {

    @Mock
    private IncidentRepository incidentRepository;

    @Mock
    private IncidentAuditLogRepository auditLogRepository;

    private IncidentService incidentService;

    @BeforeEach
    void setUp() {
        incidentService = new IncidentService(incidentRepository, auditLogRepository);
    }

    @Test
    void calculateDowntimeMinutes_handlesOvernightSpanAccurately() {
        LocalDateTime start = LocalDateTime.of(2026, 11, 8, 22, 45);
        LocalDateTime end = LocalDateTime.of(2026, 11, 9, 0, 15);

        Long minutes = incidentService.calculateDowntimeMinutes(start, end);

        assertThat(minutes).isEqualTo(90L);
    }

    @Test
    void calculateDowntimeMinutes_rejectsNegativeDurationFailClosed() {
        LocalDateTime start = LocalDateTime.of(2026, 11, 8, 10, 30);
        LocalDateTime end = LocalDateTime.of(2026, 11, 8, 10, 0);

        assertThatThrownBy(() -> incidentService.calculateDowntimeMinutes(start, end))
            .isInstanceOf(BusinessRuleException.class)
            .hasMessageContaining("không được nhỏ hơn");
    }

    @Test
    void effectiveClinicalDowntime_excludesLevel4WarningIncidents() {
        Incident level4 = validClosableIncident(ImpactLevel.LEVEL_4_WARNING, IncidentCategory.IT_INFRASTRUCTURE);
        level4.setDowntimeMinutes(45L);

        Incident level2 = validClosableIncident(ImpactLevel.LEVEL_2_HIGH, IncidentCategory.SOFTWARE);
        level2.setDowntimeMinutes(45L);

        assertThat(incidentService.effectiveClinicalDowntime(level4)).isZero();
        assertThat(incidentService.effectiveClinicalDowntime(level2)).isEqualTo(45L);
    }

    @Test
    void validateClosureInvariant_failsWhenReporterNotConfirmed() {
        Incident inc = validClosableIncident(ImpactLevel.LEVEL_3_MEDIUM, IncidentCategory.SOFTWARE);
        inc.setReporterConfirmed(false);

        assertThatThrownBy(() -> incidentService.validateClosureInvariant(inc))
            .isInstanceOf(BusinessRuleException.class)
            .hasMessageContaining("1/4");
    }

    @Test
    void validateClosureInvariant_failsWhenCategoryStillVerifying() {
        Incident inc = validClosableIncident(ImpactLevel.LEVEL_3_MEDIUM, IncidentCategory.OTHER_VERIFYING);

        assertThatThrownBy(() -> incidentService.validateClosureInvariant(inc))
            .isInstanceOf(BusinessRuleException.class)
            .hasMessageContaining("2/4");
    }

    @Test
    void validateClosureInvariant_failsWhenLevel1MissingTimestamps() {
        Incident inc = validClosableIncident(ImpactLevel.LEVEL_1_CRITICAL, IncidentCategory.SOFTWARE);
        inc.setRecoveredAt(null);

        assertThatThrownBy(() -> incidentService.validateClosureInvariant(inc))
            .isInstanceOf(BusinessRuleException.class)
            .hasMessageContaining("3/4");
    }

    @Test
    void validateClosureInvariant_failsWhenInfoSecurityMissingPreventiveAction() {
        Incident inc = validClosableIncident(ImpactLevel.LEVEL_3_MEDIUM, IncidentCategory.INFO_SECURITY);
        inc.setPreventiveAction("   ");

        assertThatThrownBy(() -> incidentService.validateClosureInvariant(inc))
            .isInstanceOf(BusinessRuleException.class)
            .hasMessageContaining("4/4");
    }

    @Test
    void validateClosureInvariant_passesWhenAllFourConditionsSatisfied() {
        Incident inc = validClosableIncident(ImpactLevel.LEVEL_1_CRITICAL, IncidentCategory.INFO_SECURITY);

        assertThatNoException().isThrownBy(() -> incidentService.validateClosureInvariant(inc));
    }

    @Test
    void updateStatus_rejectsStaleVersionWithOptimisticLockingException() {
        Incident existing = validClosableIncident(ImpactLevel.LEVEL_3_MEDIUM, IncidentCategory.SOFTWARE);
        existing.setStatus(IncidentStatus.RECOVERED);
        existing.setVersion(2L);
        when(incidentRepository.findById(99L)).thenReturn(Optional.of(existing));

        UpdateIncidentStatusRequest staleReq = new UpdateIncidentStatusRequest(
            IncidentStatus.CLOSED, null, null, null, null, null, null, null, true, "note", 1L
        );

        assertThatThrownBy(() -> incidentService.updateStatus(99L, staleReq, "manager"))
            .isInstanceOf(ObjectOptimisticLockingFailureException.class);
    }

    private static Incident validClosableIncident(ImpactLevel impactLevel, IncidentCategory category) {
        Incident inc = new Incident();
        inc.setImpactLevel(impactLevel);
        inc.setCategory(category);
        inc.setReporterConfirmed(true);
        inc.setRootCause("Nguyên nhân giả lập đã xác minh");
        inc.setStartedAt(LocalDateTime.of(2026, 12, 1, 8, 0));
        inc.setRecoveredAt(LocalDateTime.of(2026, 12, 1, 8, 25));
        inc.setDowntimeMinutes(25L);
        inc.setPreventiveAction("Biện pháp phòng ngừa giả lập");
        return inc;
    }
}
