package vn.hutech.intern.incident.domain;

public enum ImpactLevel {
    LEVEL_1_CRITICAL("Mức 1 - Nghiêm trọng", "Gián đoạn toàn viện, tê liệt KCB cốt lõi hoặc đe dọa an toàn người bệnh / bảo mật dữ liệu."),
    LEVEL_2_HIGH("Mức 2 - Cao", "Gián đoạn cục bộ tại khu vực trọng yếu (Cấp cứu, Xét nghiệm, Thu ngân, Tiếp nhận) chưa có phương án thay thế."),
    LEVEL_3_MEDIUM("Mức 3 - Trung bình", "Gián đoạn một khoa không trọng yếu, lỗi chức năng phụ hoặc hệ thống chậm nhưng vẫn thao tác được."),
    LEVEL_4_WARNING("Mức 4 - Cảnh báo", "Chưa gián đoạn người dùng cuối (nhờ dự phòng nóng HA/RAID), không tính vào thời gian gián đoạn KCB.");

    private final String displayLabel;
    private final String description;

    ImpactLevel(String displayLabel, String description) {
        this.displayLabel = displayLabel;
        this.description = description;
    }

    public String getDisplayLabel() {
        return displayLabel;
    }

    public String getDescription() {
        return description;
    }
}
