package vn.hutech.intern.incident;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.io.ByteArrayInputStream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class IncidentApiIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void searchIncidents_returnsSeededPagedData() throws Exception {
        mockMvc.perform(get("/api/v1/incidents?page=0&size=5")
                .with(httpBasic("engineer", "engineer123")))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.content.length()").value(5))
            .andExpect(jsonPath("$.page.totalElements").value(org.hamcrest.Matchers.greaterThanOrEqualTo(10)));
    }

    @Test
    void rbac_rejectsStaffClosingIncidentAndExportingExcel() throws Exception {
        mockMvc.perform(patch("/api/v1/incidents/1/status")
                .with(httpBasic("staff", "staff123"))
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"nextStatus\":\"CLOSED\"}"))
            .andExpect(status().isForbidden());

        mockMvc.perform(get("/api/v1/reports/export-excel")
                .with(httpBasic("engineer", "engineer123")))
            .andExpect(status().isForbidden());
    }

    @Test
    void createAndCloseIncident_enforces4ClosureRulesThenSucceeds() throws Exception {
        String createPayload = """
            {
              "recordedDate": "2026-12-08",
              "detectionSource": "USER",
              "category": "SOFTWARE",
              "impactLevel": "LEVEL_1_CRITICAL",
              "affectedSystem": "Module Xét nghiệm Demo",
              "impactScope": "Khoa Xét nghiệm",
              "startedAt": "2026-12-08T08:00:00",
              "recoveredAt": "2026-12-08T08:25:00",
              "symptom": "Chậm xác nhận phiếu xét nghiệm mẫu",
              "rootCause": "Thiếu cấu hình pool kết nối",
              "temporaryFix": "Tăng kích thước pool tạm thời",
              "resolutionResult": "Hoạt động ổn định",
              "responsibleUnit": "SOFTWARE_TECH",
              "backupActivated": false
            }
            """;

        MvcResult createRes = mockMvc.perform(post("/api/v1/incidents")
                .with(httpBasic("staff", "staff123"))
                .contentType(MediaType.APPLICATION_JSON)
                .content(createPayload))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.downtimeMinutes").value(25))
            .andExpect(jsonPath("$.clinicalDowntimeMinutes").value(25))
            .andExpect(jsonPath("$.auditLogs.length()").value(1))
            .andReturn();

        JsonNode createdJson = objectMapper.readTree(createRes.getResponse().getContentAsString());
        long newId = createdJson.get("id").asLong();

        // Attempt to close Mức 1 without preventiveAction -> 400 ProblemDetail
        mockMvc.perform(patch("/api/v1/incidents/{id}/status", newId)
                .with(httpBasic("manager", "manager123"))
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"nextStatus\":\"CLOSED\",\"reporterConfirmed\":true}"))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.detail").value(org.hamcrest.Matchers.containsString("4/4")));

        // Provide preventiveAction -> 200 OK CLOSED
        mockMvc.perform(patch("/api/v1/incidents/{id}/status", newId)
                .with(httpBasic("manager", "manager123"))
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                      "nextStatus": "CLOSED",
                      "reporterConfirmed": true,
                      "preventiveAction": "Chuẩn hóa cấu hình connection pool và giám sát ngưỡng",
                      "note": "Hoàn tất nghiệm thu"
                    }
                    """))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.status").value("CLOSED"))
            .andExpect(jsonPath("$.auditLogs.length()").value(2));
    }

    @Test
    void reportSummaryAndExcelExport_produceValid3SheetWorkbookWith19Columns() throws Exception {
        mockMvc.perform(get("/api/v1/reports/summary")
                .with(httpBasic("manager", "manager123")))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.totalIncidents").value(org.hamcrest.Matchers.greaterThanOrEqualTo(10)))
            .andExpect(jsonPath("$.byImpactLevel['Mức 4 - Cảnh báo']").exists());

        MvcResult excelRes = mockMvc.perform(get("/api/v1/reports/export-excel")
                .with(httpBasic("manager", "manager123")))
            .andExpect(status().isOk())
            .andExpect(header().string("Content-Disposition", org.hamcrest.Matchers.containsString("SoNhatKySuCo_Demo.xlsx")))
            .andReturn();

        byte[] bytes = excelRes.getResponse().getContentAsByteArray();
        try (Workbook wb = new XSSFWorkbook(new ByteArrayInputStream(bytes))) {
            assertThat(wb.getNumberOfSheets()).isEqualTo(3);
            assertThat(wb.getSheetName(0)).isEqualTo("NHAT KY SU CO");
            assertThat(wb.getSheetName(1)).isEqualTo("TONG HOP");
            assertThat(wb.getSheetName(2)).isEqualTo("DANH MUC");

            Sheet logSheet = wb.getSheet("NHAT KY SU CO");
            Row headerRow = logSheet.getRow(3);
            assertThat(headerRow.getLastCellNum()).isEqualTo((short) 19);
            assertThat(headerRow.getCell(0).getStringCellValue()).isEqualTo("STT");
            assertThat(headerRow.getCell(18).getStringCellValue()).isEqualTo("Kích hoạt dự phòng?");

            // Verify overnight incident (#4 at row index 7) preserves dd/MM/yyyy HH:mm
            Row overnightRow = logSheet.getRow(7);
            assertThat(overnightRow.getCell(7).getStringCellValue()).isEqualTo("08/11/2026 22:45");
            assertThat(overnightRow.getCell(8).getStringCellValue()).isEqualTo("09/11/2026 00:15");

            // Verify IN_PROGRESS incident (#8 at row index 11) leaves downtime blank ""
            Row inProgressRow = logSheet.getRow(11);
            assertThat(inProgressRow.getCell(9).getStringCellValue()).isEmpty();
        }
    }

    @Test
    void authLogin_returnsJwtTokenAndRejectsBadPassword() throws Exception {
        mockMvc.perform(post("/api/v1/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"username\":\"manager\",\"password\":\"manager123\"}"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.tokenType").value("Bearer"))
            .andExpect(jsonPath("$.accessToken").isNotEmpty())
            .andExpect(jsonPath("$.username").value("manager"));

        mockMvc.perform(post("/api/v1/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"username\":\"manager\",\"password\":\"wrongpass\"}"))
            .andExpect(status().isUnauthorized());
    }

    @Test
    void jwtBearerAuth_accessesProtectedSummaryEndpoint() throws Exception {
        MvcResult loginRes = mockMvc.perform(post("/api/v1/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"username\":\"engineer\",\"password\":\"engineer123\"}"))
            .andExpect(status().isOk())
            .andReturn();

        String jwt = objectMapper.readTree(loginRes.getResponse().getContentAsString())
            .get("accessToken").asText();

        mockMvc.perform(get("/api/v1/reports/summary")
                .header("Authorization", "Bearer " + jwt))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.totalIncidents").value(org.hamcrest.Matchers.greaterThanOrEqualTo(10)));
    }

    @Test
    void optimisticLocking_returns409ConflictWhenExpectedVersionStale() throws Exception {
        mockMvc.perform(patch("/api/v1/incidents/9/status")
                .with(httpBasic("manager", "manager123"))
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"nextStatus\":\"CLOSED\",\"expectedVersion\":999,\"reporterConfirmed\":true}"))
            .andExpect(status().isConflict())
            .andExpect(jsonPath("$.status").value(409))
            .andExpect(jsonPath("$.title").value(org.hamcrest.Matchers.containsString("Optimistic Locking")));
    }

    @Test
    void openApiDocs_isAccessibleWithoutAuth() throws Exception {
        mockMvc.perform(get("/v3/api-docs"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.info.title").value("IT Incident Log Demo API"));
    }
}
