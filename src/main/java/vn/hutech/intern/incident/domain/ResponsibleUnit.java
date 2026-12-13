package vn.hutech.intern.incident.domain;

public enum ResponsibleUnit {
    HARDWARE_NETWORK("Tổ Phần cứng - Mạng", "Phụ trách máy chủ vật lý, ảo hóa, SAN/NAS, mạng LAN/WAN/Wifi, Firewall, Data Center."),
    SOFTWARE_TECH("Tổ kỹ thuật phần mềm", "Phụ trách mã nguồn, logic nghiệp vụ, CSDL, dịch vụ tích hợp API và bảo mật tầng ứng dụng."),
    SOFTWARE_DEPLOY("Tổ triển khai phần mềm", "Phụ trách hỗ trợ người dùng, cấu hình phân hệ, kiểm thử và triển khai phiên bản mới."),
    VENDOR_PARTNER("Nhà cung cấp/ đối tác", "Sự cố thuộc phạm vi bảo hành, bảo trì hoặc hệ thống do bên ngoài vận hành.");

    private final String displayLabel;
    private final String description;

    ResponsibleUnit(String displayLabel, String description) {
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
