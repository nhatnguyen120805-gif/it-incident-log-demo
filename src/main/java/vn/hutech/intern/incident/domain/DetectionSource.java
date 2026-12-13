package vn.hutech.intern.incident.domain;

public enum DetectionSource {
    MONITORING_SYSTEM("Hệ thống giám sát", "Công cụ giám sát tự động (NMS, Zabbix, SIEM/SOC) hoặc nhân viên CNTT chủ động phát hiện."),
    USER("Người dùng", "Nhân viên y tế, khoa/phòng hoặc người bệnh phản ánh trực tiếp sự cố."),
    VENDOR_PARTNER("Nhà cung cấp/ đối tác", "Thông báo chủ động từ đơn vị cung cấp phần mềm, hạ tầng, đường truyền hoặc đối tác bảo trì."),
    OTHER("Nguồn khác", "Cảnh báo từ cơ quan quản lý nhà nước, kiểm toán nội bộ hoặc nguồn có căn cứ khác.");

    private final String displayLabel;
    private final String description;

    DetectionSource(String displayLabel, String description) {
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
