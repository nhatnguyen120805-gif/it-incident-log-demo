package vn.hutech.intern.incident.service;

import org.apache.poi.ss.usermodel.BorderStyle;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.FillPatternType;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.HorizontalAlignment;
import org.apache.poi.ss.usermodel.IndexedColors;
import org.apache.poi.ss.usermodel.PrintSetup;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.VerticalAlignment;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.util.CellRangeAddress;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.hutech.intern.incident.domain.DetectionSource;
import vn.hutech.intern.incident.domain.ImpactLevel;
import vn.hutech.intern.incident.domain.Incident;
import vn.hutech.intern.incident.domain.IncidentCategory;
import vn.hutech.intern.incident.domain.IncidentStatus;
import vn.hutech.intern.incident.domain.ResponsibleUnit;
import vn.hutech.intern.incident.dto.ReportSummaryResponse;
import vn.hutech.intern.incident.repository.IncidentRepository;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
@Transactional(readOnly = true)
public class ReportService {

    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter DATETIME_FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private final IncidentRepository incidentRepository;
    private final IncidentService incidentService;

    public ReportService(IncidentRepository incidentRepository, IncidentService incidentService) {
        this.incidentRepository = incidentRepository;
        this.incidentService = incidentService;
    }

    public ReportSummaryResponse getSummary() {
        List<Incident> all = incidentRepository.findAll(Sort.by(Sort.Direction.ASC, "id"));

        Map<String, Long> byImpact = new LinkedHashMap<>();
        for (ImpactLevel level : ImpactLevel.values()) {
            byImpact.put(level.getDisplayLabel(), 0L);
        }

        Map<String, Long> byCategory = new LinkedHashMap<>();
        for (IncidentCategory cat : IncidentCategory.values()) {
            byCategory.put(cat.getDisplayLabel(), 0L);
        }

        Map<String, Long> byStatus = new LinkedHashMap<>();
        for (IncidentStatus st : IncidentStatus.values()) {
            byStatus.put(st.getDisplayLabel(), 0L);
        }

        long totalClinicalDowntime = 0L;
        long clinicalTimedCount = 0L;
        long backupActivated = 0L;

        for (Incident inc : all) {
            byImpact.computeIfPresent(inc.getImpactLevel().getDisplayLabel(), (k, v) -> v + 1);
            byCategory.computeIfPresent(inc.getCategory().getDisplayLabel(), (k, v) -> v + 1);
            byStatus.computeIfPresent(inc.getStatus().getDisplayLabel(), (k, v) -> v + 1);

            if (inc.isBackupActivated()) {
                backupActivated++;
            }
            if (inc.getImpactLevel() != ImpactLevel.LEVEL_4_WARNING && inc.getDowntimeMinutes() != null) {
                totalClinicalDowntime += inc.getDowntimeMinutes();
                clinicalTimedCount++;
            }
        }

        double avgDowntime = clinicalTimedCount == 0
            ? 0.0
            : Math.round((totalClinicalDowntime * 100.0) / clinicalTimedCount) / 100.0;

        return new ReportSummaryResponse(
            all.size(),
            byStatus.getOrDefault(IncidentStatus.IN_PROGRESS.getDisplayLabel(), 0L),
            byStatus.getOrDefault(IncidentStatus.RECOVERED.getDisplayLabel(), 0L),
            byStatus.getOrDefault(IncidentStatus.CLOSED.getDisplayLabel(), 0L),
            totalClinicalDowntime,
            avgDowntime,
            backupActivated,
            byImpact,
            byCategory,
            byStatus
        );
    }

    public byte[] exportExcel() {
        List<Incident> incidents = incidentRepository.findAll(Sort.by(Sort.Direction.ASC, "id"));
        ReportSummaryResponse summary = getSummary();

        try (Workbook wb = new XSSFWorkbook(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            CellStyle titleStyle = createTitleStyle(wb);
            CellStyle groupStyle = createHeaderStyle(wb, IndexedColors.DARK_BLUE.getIndex());
            CellStyle colHeaderStyle = createHeaderStyle(wb, IndexedColors.ROYAL_BLUE.getIndex());
            CellStyle dataStyle = createDataStyle(wb, false);
            CellStyle centerStyle = createDataStyle(wb, true);

            buildIncidentLogSheet(wb, incidents, titleStyle, groupStyle, colHeaderStyle, dataStyle, centerStyle);
            buildSummarySheet(wb, summary, titleStyle, colHeaderStyle, dataStyle, centerStyle);
            buildCatalogSheet(wb, titleStyle, colHeaderStyle, dataStyle);

            wb.write(out);
            return out.toByteArray();
        } catch (IOException ex) {
            throw new IllegalStateException("Không thể kết xuất tệp Excel báo cáo sự cố.", ex);
        }
    }

    private void buildIncidentLogSheet(
        Workbook wb,
        List<Incident> incidents,
        CellStyle titleStyle,
        CellStyle groupStyle,
        CellStyle colHeaderStyle,
        CellStyle dataStyle,
        CellStyle centerStyle
    ) {
        Sheet sheet = wb.createSheet("NHAT KY SU CO");

        Row r0 = sheet.createRow(0);
        Cell c0 = r0.createCell(0);
        c0.setCellValue("PHÒNG CÔNG NGHỆ THÔNG TIN - BÁO CÁO DEMO SỔ NHẬT KÝ SỰ CỐ CNTT (DỮ LIỆU GIẢ LẬP)");
        c0.setCellStyle(titleStyle);
        sheet.addMergedRegion(new CellRangeAddress(0, 0, 0, 18));

        // Group header row (01 NHẬN DIỆN .. 06 GHI CHÚ)
        Row groupRow = sheet.createRow(2);
        groupRow.setHeightInPoints(24);
        String[] groupTitles = new String[19];
        groupTitles[0] = "01  NHẬN DIỆN";
        groupTitles[5] = "02  ẢNH HƯỞNG";
        groupTitles[7] = "03  THỜI GIAN";
        groupTitles[10] = "04  XỬ LÝ KỸ THUẬT";
        groupTitles[15] = "05  THEO DÕI";
        groupTitles[17] = "06  GHI CHÚ";
        for (int i = 0; i < 19; i++) {
            Cell cell = groupRow.createCell(i);
            if (groupTitles[i] != null) {
                cell.setCellValue(groupTitles[i]);
            }
            cell.setCellStyle(groupStyle);
        }
        sheet.addMergedRegion(new CellRangeAddress(2, 2, 0, 4));
        sheet.addMergedRegion(new CellRangeAddress(2, 2, 5, 6));
        sheet.addMergedRegion(new CellRangeAddress(2, 2, 7, 9));
        sheet.addMergedRegion(new CellRangeAddress(2, 2, 10, 14));
        sheet.addMergedRegion(new CellRangeAddress(2, 2, 15, 16));
        sheet.addMergedRegion(new CellRangeAddress(2, 2, 17, 18));

        // 19 Column headers matching hospital template
        String[] columns = {
            "STT", "Ngày ghi nhận", "Nguồn phát hiện", "Phân loại", "Mức ảnh hưởng",
            "Hệ thống / thiết bị", "Phạm vi ảnh hưởng",
            "Bắt đầu sự cố", "Khôi phục sự cố", "Gián đoạn (phút)",
            "Mô tả hiện tượng", "Nguyên nhân", "Xử lý tạm thời", "Kết quả khắc phục", "Đơn vị phụ trách",
            "Trạng thái", "Giải pháp phòng ngừa",
            "Mã ticket / tài liệu", "Kích hoạt dự phòng?"
        };
        Row headerRow = sheet.createRow(3);
        headerRow.setHeightInPoints(28);
        for (int i = 0; i < columns.length; i++) {
            Cell cell = headerRow.createCell(i);
            cell.setCellValue(columns[i]);
            cell.setCellStyle(colHeaderStyle);
        }

        int rowIdx = 4;
        int stt = 1;
        for (Incident inc : incidents) {
            Row row = sheet.createRow(rowIdx++);
            long clinicalDowntime = incidentService.effectiveClinicalDowntime(inc);
            Object downtimeVal;
            if (inc.getImpactLevel() == ImpactLevel.LEVEL_4_WARNING) {
                downtimeVal = 0L;
            } else if (inc.getRecoveredAt() == null) {
                downtimeVal = "";
            } else {
                downtimeVal = clinicalDowntime;
            }
            Object[] values = {
                stt++,
                inc.getRecordedDate().format(DATE_FMT),
                inc.getDetectionSource().getDisplayLabel(),
                inc.getCategory().getDisplayLabel(),
                inc.getImpactLevel().getDisplayLabel(),
                inc.getAffectedSystem(),
                inc.getImpactScope(),
                inc.getStartedAt() == null ? "" : inc.getStartedAt().format(DATETIME_FMT),
                inc.getRecoveredAt() == null ? "" : inc.getRecoveredAt().format(DATETIME_FMT),
                downtimeVal,
                inc.getSymptom(),
                nonNull(inc.getRootCause()),
                nonNull(inc.getTemporaryFix()),
                nonNull(inc.getResolutionResult()),
                inc.getResponsibleUnit().getDisplayLabel(),
                inc.getStatus().getDisplayLabel(),
                nonNull(inc.getPreventiveAction()),
                inc.getTicketCode(),
                inc.isBackupActivated() ? "Có" : "Không"
            };
            for (int c = 0; c < values.length; c++) {
                Cell cell = row.createCell(c);
                if (values[c] instanceof Number num) {
                    cell.setCellValue(num.doubleValue());
                } else {
                    cell.setCellValue(String.valueOf(values[c]));
                }
                cell.setCellStyle(c == 0 || c == 1 || c == 7 || c == 8 || c == 9 || c == 18 ? centerStyle : dataStyle);
            }
        }

        sheet.createFreezePane(0, 4);
        if (rowIdx > 4) {
            sheet.setAutoFilter(new CellRangeAddress(3, rowIdx - 1, 0, 18));
        }

        int[] widths = {1600, 3400, 4600, 5200, 4800, 5800, 5200, 4400, 4400, 3600, 7200, 6000, 6800, 6200, 5200, 3800, 7200, 4600, 3800};
        for (int i = 0; i < widths.length; i++) {
            sheet.setColumnWidth(i, widths[i]);
        }
        configureLandscapePrint(sheet);
    }

    private void buildSummarySheet(
        Workbook wb,
        ReportSummaryResponse summary,
        CellStyle titleStyle,
        CellStyle headerStyle,
        CellStyle dataStyle,
        CellStyle centerStyle
    ) {
        Sheet sheet = wb.createSheet("TONG HOP");

        Row r0 = sheet.createRow(0);
        Cell c0 = r0.createCell(0);
        c0.setCellValue("TỔNG HỢP CHỈ SỐ SỰ CỐ CNTT (TỰ ĐỘNG TỪ DỮ LIỆU DEMO)");
        c0.setCellStyle(titleStyle);
        sheet.addMergedRegion(new CellRangeAddress(0, 0, 0, 2));

        // KPI table
        Row kpiHdr = sheet.createRow(2);
        String[] kpiCols = {"Chỉ số vận hành (KPI)", "Giá trị", "Ghi chú nghiệp vụ"};
        for (int i = 0; i < kpiCols.length; i++) {
            Cell c = kpiHdr.createCell(i);
            c.setCellValue(kpiCols[i]);
            c.setCellStyle(headerStyle);
        }

        Object[][] kpiRows = {
            {"Tổng số sự cố ghi nhận", summary.totalIncidents(), "Tổng bản ghi trong NHAT KY SU CO"},
            {"Đang xử lý", summary.inProgressCount(), "Chưa khôi phục hoàn toàn"},
            {"Đã khôi phục / Đã đóng", summary.recoveredCount() + summary.closedCount(), "Đã khôi phục: " + summary.recoveredCount() + " | Đã đóng: " + summary.closedCount()},
            {"Tổng thời gian gián đoạn KCB (phút)", summary.totalClinicalDowntimeMinutes(), "Loại trừ Mức 4 - Cảnh báo theo Quy ước 06"},
            {"Thời gian gián đoạn trung bình (phút)", summary.averageClinicalDowntimeMinutes(), "Tính trên các sự cố Mức 1–3 có mốc thời gian"},
            {"Số sự cố kích hoạt dự phòng (DR/BCP)", summary.backupActivatedCount(), "Không tính chuyển mạch dự phòng nóng HA/RAID"}
        };
        int r = 3;
        for (Object[] rowData : kpiRows) {
            Row row = sheet.createRow(r++);
            Cell cA = row.createCell(0);
            cA.setCellValue(String.valueOf(rowData[0]));
            cA.setCellStyle(dataStyle);

            Cell cB = row.createCell(1);
            if (rowData[1] instanceof Long lv) {
                cB.setCellValue(lv);
            } else if (rowData[1] instanceof Double dv) {
                cB.setCellValue(dv);
            }
            cB.setCellStyle(centerStyle);

            Cell cC = row.createCell(2);
            cC.setCellValue(String.valueOf(rowData[2]));
            cC.setCellStyle(dataStyle);
        }

        r = writeBreakdownTable(sheet, r + 1, "THEO MỨC ĐỘ ẢNH HƯỞNG", summary.byImpactLevel(), headerStyle, dataStyle, centerStyle);
        r = writeBreakdownTable(sheet, r + 1, "THEO NHÓM SỰ CỐ", summary.byCategory(), headerStyle, dataStyle, centerStyle);
        writeBreakdownTable(sheet, r + 1, "THEO TRẠNG THÁI", summary.byStatus(), headerStyle, dataStyle, centerStyle);

        sheet.setColumnWidth(0, 9500);
        sheet.setColumnWidth(1, 3500);
        sheet.setColumnWidth(2, 11000);
        configureLandscapePrint(sheet);
    }

    private int writeBreakdownTable(
        Sheet sheet,
        int startRow,
        String title,
        Map<String, Long> map,
        CellStyle headerStyle,
        CellStyle dataStyle,
        CellStyle centerStyle
    ) {
        Row hdr = sheet.createRow(startRow);
        Cell h0 = hdr.createCell(0);
        h0.setCellValue(title);
        h0.setCellStyle(headerStyle);
        Cell h1 = hdr.createCell(1);
        h1.setCellValue("Số sự cố");
        h1.setCellStyle(headerStyle);

        int r = startRow + 1;
        for (Map.Entry<String, Long> entry : map.entrySet()) {
            Row row = sheet.createRow(r++);
            Cell c0 = row.createCell(0);
            c0.setCellValue(entry.getKey());
            c0.setCellStyle(dataStyle);
            Cell c1 = row.createCell(1);
            c1.setCellValue(entry.getValue());
            c1.setCellStyle(centerStyle);
        }
        return r;
    }

    private void buildCatalogSheet(Workbook wb, CellStyle titleStyle, CellStyle headerStyle, CellStyle dataStyle) {
        Sheet sheet = wb.createSheet("DANH MUC");

        Row r0 = sheet.createRow(0);
        Cell c0 = r0.createCell(0);
        c0.setCellValue("DANH MỤC & QUY ƯỚC CHUẨN HÓA SỰ CỐ CNTT");
        c0.setCellStyle(titleStyle);
        sheet.addMergedRegion(new CellRangeAddress(0, 0, 0, 2));

        Row hdr = sheet.createRow(2);
        String[] cols = {"Nhóm danh mục", "Giá trị chuẩn", "Diễn giải áp dụng"};
        for (int i = 0; i < cols.length; i++) {
            Cell c = hdr.createCell(i);
            c.setCellValue(cols[i]);
            c.setCellStyle(headerStyle);
        }

        int r = 3;
        for (DetectionSource ds : DetectionSource.values()) {
            r = addCatalogRow(sheet, r, "Nguồn phát hiện", ds.getDisplayLabel(), ds.getDescription(), dataStyle);
        }
        for (IncidentCategory cat : IncidentCategory.values()) {
            r = addCatalogRow(sheet, r, "Phân loại", cat.getDisplayLabel(), cat.getDescription(), dataStyle);
        }
        for (ImpactLevel lvl : ImpactLevel.values()) {
            r = addCatalogRow(sheet, r, "Mức ảnh hưởng", lvl.getDisplayLabel(), lvl.getDescription(), dataStyle);
        }
        for (ResponsibleUnit unit : ResponsibleUnit.values()) {
            r = addCatalogRow(sheet, r, "Đơn vị phụ trách", unit.getDisplayLabel(), unit.getDescription(), dataStyle);
        }
        for (IncidentStatus st : IncidentStatus.values()) {
            r = addCatalogRow(sheet, r, "Trạng thái", st.getDisplayLabel(), st.getDescription(), dataStyle);
        }

        sheet.setColumnWidth(0, 5200);
        sheet.setColumnWidth(1, 6800);
        sheet.setColumnWidth(2, 14500);
        configureLandscapePrint(sheet);
    }

    private static void configureLandscapePrint(Sheet sheet) {
        sheet.setFitToPage(true);
        PrintSetup ps = sheet.getPrintSetup();
        ps.setLandscape(true);
        ps.setFitWidth((short) 1);
        ps.setFitHeight((short) 0);
    }

    private int addCatalogRow(Sheet sheet, int rowIdx, String group, String label, String desc, CellStyle style) {
        Row row = sheet.createRow(rowIdx);
        Cell c0 = row.createCell(0);
        c0.setCellValue(group);
        c0.setCellStyle(style);
        Cell c1 = row.createCell(1);
        c1.setCellValue(label);
        c1.setCellStyle(style);
        Cell c2 = row.createCell(2);
        c2.setCellValue(desc);
        c2.setCellStyle(style);
        return rowIdx + 1;
    }

    private static CellStyle createTitleStyle(Workbook wb) {
        CellStyle style = wb.createCellStyle();
        Font font = wb.createFont();
        font.setFontName("Times New Roman");
        font.setFontHeightInPoints((short) 14);
        font.setBold(true);
        font.setColor(IndexedColors.DARK_BLUE.getIndex());
        style.setFont(font);
        style.setAlignment(HorizontalAlignment.LEFT);
        style.setVerticalAlignment(VerticalAlignment.CENTER);
        return style;
    }

    private static CellStyle createHeaderStyle(Workbook wb, short bgColor) {
        CellStyle style = wb.createCellStyle();
        Font font = wb.createFont();
        font.setFontName("Times New Roman");
        font.setFontHeightInPoints((short) 11);
        font.setBold(true);
        font.setColor(IndexedColors.WHITE.getIndex());
        style.setFont(font);
        style.setFillForegroundColor(bgColor);
        style.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        style.setAlignment(HorizontalAlignment.CENTER);
        style.setVerticalAlignment(VerticalAlignment.CENTER);
        style.setWrapText(true);
        setAllBorders(style);
        return style;
    }

    private static CellStyle createDataStyle(Workbook wb, boolean centered) {
        CellStyle style = wb.createCellStyle();
        Font font = wb.createFont();
        font.setFontName("Times New Roman");
        font.setFontHeightInPoints((short) 11);
        style.setFont(font);
        style.setAlignment(centered ? HorizontalAlignment.CENTER : HorizontalAlignment.LEFT);
        style.setVerticalAlignment(VerticalAlignment.TOP);
        style.setWrapText(true);
        setAllBorders(style);
        return style;
    }

    private static void setAllBorders(CellStyle style) {
        style.setBorderTop(BorderStyle.THIN);
        style.setBorderBottom(BorderStyle.THIN);
        style.setBorderLeft(BorderStyle.THIN);
        style.setBorderRight(BorderStyle.THIN);
    }

    private static String nonNull(String s) {
        return s == null ? "" : s;
    }
}
