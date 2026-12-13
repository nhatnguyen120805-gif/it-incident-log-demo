package vn.hutech.intern.incident.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import vn.hutech.intern.incident.domain.Incident;

public interface IncidentRepository extends JpaRepository<Incident, Long>, JpaSpecificationExecutor<Incident> {

    @Query(value = "SELECT nextval('incident_ticket_seq')", nativeQuery = true)
    Long nextTicketSequence();
}
