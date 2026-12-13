package vn.hutech.intern.incident.controller;

import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import vn.hutech.intern.incident.domain.ImpactLevel;
import vn.hutech.intern.incident.domain.IncidentCategory;
import vn.hutech.intern.incident.domain.IncidentStatus;
import vn.hutech.intern.incident.domain.ResponsibleUnit;
import vn.hutech.intern.incident.dto.CreateIncidentRequest;
import vn.hutech.intern.incident.dto.IncidentResponse;
import vn.hutech.intern.incident.dto.UpdateIncidentStatusRequest;
import vn.hutech.intern.incident.service.IncidentService;

@RestController
@RequestMapping("/api/v1/incidents")
public class IncidentController {

    private final IncidentService incidentService;

    public IncidentController(IncidentService incidentService) {
        this.incidentService = incidentService;
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('STAFF', 'ENGINEER', 'MANAGER')")
    public ResponseEntity<IncidentResponse> create(
        @Valid @RequestBody CreateIncidentRequest request,
        Authentication authentication
    ) {
        IncidentResponse created = incidentService.createIncident(request, authentication.getName());
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @GetMapping
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<Page<IncidentResponse>> search(
        @RequestParam(required = false) IncidentStatus status,
        @RequestParam(required = false) IncidentCategory category,
        @RequestParam(required = false) ImpactLevel impactLevel,
        @RequestParam(required = false) ResponsibleUnit responsibleUnit,
        @RequestParam(required = false) String keyword,
        @PageableDefault(size = 10, sort = "recordedDate", direction = Sort.Direction.DESC) Pageable pageable
    ) {
        return ResponseEntity.ok(
            incidentService.searchIncidents(status, category, impactLevel, responsibleUnit, keyword, pageable)
        );
    }

    @GetMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<IncidentResponse> getById(@PathVariable Long id) {
        return ResponseEntity.ok(incidentService.getIncidentById(id));
    }

    @PatchMapping("/{id}/status")
    @PreAuthorize("hasAnyRole('ENGINEER', 'MANAGER')")
    public ResponseEntity<IncidentResponse> updateStatus(
        @PathVariable Long id,
        @Valid @RequestBody UpdateIncidentStatusRequest request,
        Authentication authentication
    ) {
        boolean isManager = authentication.getAuthorities().stream()
            .anyMatch(a -> "ROLE_MANAGER".equals(a.getAuthority()));
        if (request.nextStatus() == IncidentStatus.CLOSED && !isManager) {
            throw new AccessDeniedException("Chỉ tài khoản ROLE_MANAGER mới có quyền phê duyệt đóng sự cố.");
        }
        return ResponseEntity.ok(
            incidentService.updateStatus(id, request, authentication.getName())
        );
    }
}
