package vn.hutech.intern.incident.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.time.LocalDateTime;

@Entity
@Table(name = "INCIDENT_AUDIT_LOGS")
public class IncidentAuditLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "incident_id", nullable = false)
    private Incident incident;

    @Column(name = "actor_username", nullable = false, length = 60)
    private String actorUsername;

    @Enumerated(EnumType.STRING)
    @Column(name = "from_status", length = 25)
    private IncidentStatus fromStatus;

    @Enumerated(EnumType.STRING)
    @Column(name = "to_status", nullable = false, length = 25)
    private IncidentStatus toStatus;

    @Column(name = "note", length = 500)
    private String note;

    @Column(name = "logged_at", nullable = false)
    private LocalDateTime loggedAt;

    public IncidentAuditLog() {
    }

    public IncidentAuditLog(
        Incident incident,
        String actorUsername,
        IncidentStatus fromStatus,
        IncidentStatus toStatus,
        String note,
        LocalDateTime loggedAt
    ) {
        this.incident = incident;
        this.actorUsername = actorUsername;
        this.fromStatus = fromStatus;
        this.toStatus = toStatus;
        this.note = note;
        this.loggedAt = loggedAt;
    }

    public Long getId() {
        return id;
    }

    public Incident getIncident() {
        return incident;
    }

    public String getActorUsername() {
        return actorUsername;
    }

    public IncidentStatus getFromStatus() {
        return fromStatus;
    }

    public IncidentStatus getToStatus() {
        return toStatus;
    }

    public String getNote() {
        return note;
    }

    public LocalDateTime getLoggedAt() {
        return loggedAt;
    }
}
