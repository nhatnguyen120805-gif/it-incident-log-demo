package vn.hutech.intern.incident.domain;

public enum IncidentStatus {
    IN_PROGRESS("Đang xử lý", "Sự cố đã ghi nhận, đang khoanh vùng hoặc khắc phục; dịch vụ chưa ổn định."),
    RECOVERED("Đã khôi phục", "Dịch vụ đã hoạt động trở lại (có thể tạm thời), đang giám sát và hoàn thiện biện pháp phòng ngừa."),
    CLOSED("Đã đóng", "Đã thỏa đủ 4 điều kiện đóng: đơn vị xác nhận, đủ mốc thời gian, chốt nguyên nhân và có phòng ngừa.");

    private final String displayLabel;
    private final String description;

    IncidentStatus(String displayLabel, String description) {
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
