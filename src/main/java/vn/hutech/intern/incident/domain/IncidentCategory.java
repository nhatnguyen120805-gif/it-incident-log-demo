package vn.hutech.intern.incident.domain;

public enum IncidentCategory {
    IT_INFRASTRUCTURE("Hạ tầng kỹ thuật CNTT", "Sự cố máy chủ, lưu trữ SAN/NAS, mạng LAN/WAN/Wifi, Firewall, Data Center."),
    SOFTWARE("Phần mềm", "Sự cố ứng dụng nghiệp vụ (HIS, EMR, LIS, PACS, Mobile), CSDL (deadlock/truy vấn), API tích hợp."),
    INFO_SECURITY("An toàn thông tin", "Sự cố đe dọa tính bảo mật, toàn vẹn, khả dụng (DDoS, mã độc, lỗ hổng, lộ lọt dữ liệu)."),
    OTHER_VERIFYING("Khác / đang xác minh", "Sự cố khách quan từ đối tác ngoài, lỗi thao tác hoặc đang điều tra ban đầu (cần chốt trước khi đóng).");

    private final String displayLabel;
    private final String description;

    IncidentCategory(String displayLabel, String description) {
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
