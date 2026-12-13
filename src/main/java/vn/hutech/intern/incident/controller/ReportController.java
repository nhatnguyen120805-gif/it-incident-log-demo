package vn.hutech.intern.incident.controller;

import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import vn.hutech.intern.incident.dto.ReportSummaryResponse;
import vn.hutech.intern.incident.service.ReportService;

@RestController
@RequestMapping("/api/v1/reports")
public class ReportController {

    private static final MediaType XLSX_MEDIA_TYPE = MediaType.parseMediaType(
        "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"
    );

    private final ReportService reportService;

    public ReportController(ReportService reportService) {
        this.reportService = reportService;
    }

    @GetMapping("/summary")
    @PreAuthorize("hasAnyRole('ENGINEER', 'MANAGER')")
    public ResponseEntity<ReportSummaryResponse> getSummary() {
        return ResponseEntity.ok(reportService.getSummary());
    }

    @GetMapping("/export-excel")
    @PreAuthorize("hasRole('MANAGER')")
    public ResponseEntity<byte[]> exportExcel() {
        byte[] bytes = reportService.exportExcel();
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(XLSX_MEDIA_TYPE);
        headers.setContentDisposition(
            ContentDisposition.attachment().filename("SoNhatKySuCo_Demo.xlsx").build()
        );
        return ResponseEntity.ok().headers(headers).body(bytes);
    }
}
