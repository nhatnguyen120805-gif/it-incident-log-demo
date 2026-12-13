# IT Incident Log Demo (Spring Boot 3.5 + Apache POI + Web Dashboard)

Prototype Backend Java Spring Boot kết hợp giao diện Web Dashboard mô phỏng số hóa quy trình **Sổ Nhật ký Sự cố CNTT (19 cột)** và xuất báo cáo Excel 3 sheet (`NHAT KY SU CO`, `TONG HOP`, `DANH MUC`).

> **Lưu ý bảo mật:** Dự án sử dụng **100% dữ liệu mẫu giả lập (synthetic mock data)** và cơ sở dữ liệu H2 (chế độ tương thích Oracle `MODE=Oracle`) chạy cục bộ, hoàn toàn không kết nối hệ thống nội bộ hay dữ liệu người bệnh thật.

## Yêu cầu môi trường
- Java 21+ (đã kiểm chứng trên JDK 22)
- Maven 3.9+ (hoặc mở trực tiếp trong IntelliJ IDEA)

## Tài khoản demo (RBAC - HTTP Basic)
- `staff` / `staff123` (`ROLE_STAFF`): tạo phiếu sự cố, tra cứu danh sách
- `engineer` / `engineer123` (`ROLE_ENGINEER`): cập nhật xử lý/khôi phục sự cố, xem thống kê KPI
- `manager` / `manager123` (`ROLE_MANAGER`): phê duyệt đóng sự cố (kiểm tra đủ 4 điều kiện), xuất file Excel `.xlsx`

## Chạy kiểm thử & khởi động
1. Chạy toàn bộ 12 Unit Test & Integration Test (JUnit 5 + Mockito + MockMvc):
   ```powershell
   mvn test
   ```
2. Khởi chạy ứng dụng tại `http://localhost:8080/`:
   ```powershell
   mvn spring-boot:run
   ```
   Hoặc mở file `IncidentLogApplication.java` trong IntelliJ IDEA và bấm **Run** (hoặc chạy tệp `run-demo.bat`).
3. Mở trình duyệt tại **`http://localhost:8080/`** để thao tác trực tiếp trên **Web Dashboard**:
   - Đổi vai trò RBAC (`manager` / `engineer` / `staff`) ngay trên thanh tiêu đề.
   - Lọc sự cố, tạo phiếu mới, kiểm tra quy tắc chặn đóng sự cố (HTTP 400 ProblemDetail) và xuất tệp `SoNhatKySuCo_Demo.xlsx` bằng 1 cú nhấp chuột.
4. Kiểm thử API bằng Postman: Import tệp `postman/IT-Incident-Log-Demo.postman_collection.json` (đã tích hợp sẵn biến `{{baseUrl}}` và các `pm.test(...)`) vào Postman Desktop hoặc chạy bằng Postman CLI:
   ```powershell
   postman collection run postman/IT-Incident-Log-Demo.postman_collection.json
   ```
