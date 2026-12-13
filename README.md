# IT Incident Log Demo (Java 21 + Spring Boot 3.5)

> **Lưu ý:** Toàn bộ dữ liệu khởi tạo (`DemoDataSeeder`), tài khoản mẫu và sự cố trong dự án này là **100% dữ liệu giả lập** nhằm minh họa quy trình chuẩn hóa Sổ Nhật ký Sự cố CNTT (19 cột). Tuyệt đối không chứa dữ liệu bệnh nhân hay thông tin hạ tầng thật.

## Tính năng chính (v2)
- **PostgreSQL 16 + Flyway Migration (`V1__init_schema.sql`)**: Quản lý schema `app_users`, `incidents`, `incident_audit_logs` và sequence `incident_ticket_seq` (giữ chế độ H2 PostgreSQL-mode cho kiểm thử cục bộ).
- **Docker Compose**: Đóng gói 2 service (`postgres:16-alpine` + `app` Java 21) chạy một lệnh `docker compose up --build`.
- **Spring Security + JWT (`POST /api/v1/auth/login`)**: Xác thực người dùng trong bảng `app_users` (mã hóa BCrypt), cấp JWT Bearer token theo 3 vai trò `ROLE_STAFF`, `ROLE_ENGINEER`, `ROLE_MANAGER` (vẫn hỗ trợ HTTP Basic để tương thích).
- **Optimistic Locking (`@Version` -> HTTP 409 Conflict)**: Chặn ghi đè dữ liệu khi hai người dùng cập nhật đồng thời cùng một sự cố, trả lỗi RFC 7807 `ProblemDetail`.
- **Swagger / OpenAPI 3 (`/swagger-ui.html`)**: Tài liệu tương tác API có tích hợp nút Authorize `BearerAuth` JWT.
- **Chuẩn hóa 19 cột & Xuất Excel 3 sheet Apache POI**: `NHAT KY SU CO`, `TONG HOP`, `DANH MUC`, hỗ trợ ca sự cố vắt qua nửa đêm và loại trừ Mức 4 khỏi gián đoạn KCB.
- **GitHub Actions CI (`.github/workflows/ci.yml`)**: Tự động chạy bộ kiểm thử Maven và build JAR khi push lên nhánh `main`.

## Cách chạy nhanh

### Cách 1: Chạy cục bộ (H2 in-memory + Flyway)
```bash
mvn clean package
java -jar target/it-incident-log-demo-1.0.0.jar
```
Mở trình duyệt:
- **Web Dashboard**: `http://localhost:8080/`
- **Swagger UI**: `http://localhost:8080/swagger-ui.html`
- **H2 Console**: `http://localhost:8080/h2-console` (`jdbc:h2:mem:incident_demo_db`)

### Cách 2: Chạy với PostgreSQL qua Docker Compose
```bash
docker compose up --build
```

## Tài khoản demo (seed vào `app_users` bằng BCrypt)
- `staff / staff123` (`ROLE_STAFF`)
- `engineer / engineer123` (`ROLE_ENGINEER`)
- `manager / manager123` (`ROLE_MANAGER, ROLE_ENGINEER`)

## Kiểm thử
```bash
mvn test
postman collection run postman/IT-Incident-Log-Demo.postman_collection.json
```
