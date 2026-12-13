package vn.hutech.intern.incident.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import vn.hutech.intern.incident.domain.IncidentAuditLog;

import java.util.List;

public interface IncidentAuditLogRepository extends JpaRepository<IncidentAuditLog, Long> {
    List<IncidentAuditLog> findByIncidentIdOrderByLoggedAtAsc(Long incidentId);
}
