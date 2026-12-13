package vn.hutech.intern.incident.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import vn.hutech.intern.incident.domain.AppUser;
import vn.hutech.intern.incident.domain.DetectionSource;
import vn.hutech.intern.incident.domain.ImpactLevel;
import vn.hutech.intern.incident.domain.IncidentCategory;
import vn.hutech.intern.incident.domain.IncidentStatus;
import vn.hutech.intern.incident.domain.ResponsibleUnit;
import vn.hutech.intern.incident.dto.CreateIncidentRequest;
import vn.hutech.intern.incident.dto.IncidentResponse;
import vn.hutech.intern.incident.dto.UpdateIncidentStatusRequest;
import vn.hutech.intern.incident.repository.AppUserRepository;
import vn.hutech.intern.incident.repository.IncidentRepository;
import vn.hutech.intern.incident.service.IncidentService;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Seeds 100% synthetic demo incidents for prototype testing.
 * Contains zero real hospital hostnames, accounts, serials, or patient data.
 */
@Component
public class DemoDataSeeder implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DemoDataSeeder.class);

    private final AppUserRepository appUserRepository;
    private final IncidentRepository incidentRepository;
    private final IncidentService incidentService;
    private final PasswordEncoder passwordEncoder;

    public DemoDataSeeder(
        AppUserRepository appUserRepository,
        IncidentRepository incidentRepository,
        IncidentService incidentService,
        PasswordEncoder passwordEncoder
    ) {
        this.appUserRepository = appUserRepository;
        this.incidentRepository = incidentRepository;
        this.incidentService = incidentService;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        if (appUserRepository.count() == 0) {
            appUserRepository.save(new AppUser("staff", passwordEncoder.encode("staff123"), "ROLE_STAFF", "Nhân viên Tiếp nhận (Demo)"));
            appUserRepository.save(new AppUser("engineer", passwordEncoder.encode("engineer123"), "ROLE_ENGINEER", "Kỹ sư Trực vận hành (Demo)"));
            appUserRepository.save(new AppUser("manager", passwordEncoder.encode("manager123"), "ROLE_MANAGER,ROLE_ENGINEER", "Quản lý Phê duyệt (Demo)"));
        }
        if (incidentRepository.count() > 0) {
            return;
        }

        // 1. Mức 3 - Phần mềm - Đã đóng
        IncidentResponse inc1 = incidentService.createIncident(new CreateIncidentRequest(
            LocalDate.of(2026, 10, 22),
            DetectionSource.USER,
            IncidentCategory.SOFTWARE,
            ImpactLevel.LEVEL_3_MEDIUM,
            "Module Tiếp nhận Ngoại trú (Demo)",
            "Khu khám bệnh A",
            LocalDateTime.of(2026, 10, 22, 8, 30),
            LocalDateTime.of(2026, 10, 22, 8, 55),
            "Thao tác lưu phiếu tiếp nhận phản hồi chậm hơn bình thường",
            "Truy vấn CSDL thiếu chỉ mục trên cột ngày tạo",
            "Bổ sung chỉ mục tạm thời và làm mới bộ đệm truy vấn",
            "Chức năng tiếp nhận hoạt động ổn định",
            ResponsibleUnit.SOFTWARE_TECH,
            "Rà soát và chuẩn hóa index cho các bảng giao dịch lớn",
            false
        ), "staff");
        closeIncident(inc1.id(), "Xác nhận ổn định từ khoa Khám bệnh");

        // 2. Mức 2 - Hạ tầng - Đã đóng (Có kích hoạt dự phòng)
        IncidentResponse inc2 = incidentService.createIncident(new CreateIncidentRequest(
            LocalDate.of(2026, 10, 28),
            DetectionSource.MONITORING_SYSTEM,
            IncidentCategory.IT_INFRASTRUCTURE,
            ImpactLevel.LEVEL_2_HIGH,
            "Switch phân phối Tầng 3 (Demo-SW-03)",
            "Khu Cận lâm sàng",
            LocalDateTime.of(2026, 10, 28, 14, 10),
            LocalDateTime.of(2026, 10, 28, 14, 45),
            "Mất kết nối mạng cục bộ tại một dãy phòng lấy mẫu",
            "Nguồn cấp thiết bị chuyển mạch nhánh bị suy hao",
            "Chuyển cổng sang thiết bị dự phòng lạnh và kích hoạt tuyến dự phòng",
            "Kết nối mạng khu Cận lâm sàng thông suốt trở lại",
            ResponsibleUnit.HARDWARE_NETWORK,
            "Kiểm tra định kỳ bộ nguồn thiết bị mạng và chuẩn bị vật tư thay thế",
            true
        ), "engineer");
        closeIncident(inc2.id(), "Hoàn tất nghiệm thu chuyển đổi đường truyền dự phòng");

        // 3. Mức 4 - Cảnh báo - Đã đóng (Thời gian gián đoạn KCB = 0 phút)
        IncidentResponse inc3 = incidentService.createIncident(new CreateIncidentRequest(
            LocalDate.of(2026, 11, 3),
            DetectionSource.MONITORING_SYSTEM,
            IncidentCategory.IT_INFRASTRUCTURE,
            ImpactLevel.LEVEL_4_WARNING,
            "Cụm lưu trữ SAN Demo-Node-01",
            "Phòng máy chủ trung tâm",
            LocalDateTime.of(2026, 11, 3, 10, 0),
            LocalDateTime.of(2026, 11, 3, 10, 30),
            "Cảnh báo suy giảm 1 ổ đĩa trong mảng RAID dự phòng nóng",
            "Ổ đĩa vật lý suy giảm tuổi thọ theo cảnh báo SMART",
            "Hệ thống tự động chuyển dự phòng nóng RAID, cô lập đĩa lỗi",
            "Hệ thống lưu trữ hoạt động bình thường, không gián đoạn người dùng",
            ResponsibleUnit.HARDWARE_NETWORK,
            "Thay thế ổ đĩa dự phòng mới trong kỳ bảo trì",
            false
        ), "engineer");
        closeIncident(inc3.id(), "Mức 4 không tính gián đoạn KCB");

        // 4. Mức 1 - Nghiêm trọng - Phần mềm - Vắt qua nửa đêm (22:45 -> 00:15 = 90 phút) - Đã đóng
        IncidentResponse inc4 = incidentService.createIncident(new CreateIncidentRequest(
            LocalDate.of(2026, 11, 8),
            DetectionSource.MONITORING_SYSTEM,
            IncidentCategory.SOFTWARE,
            ImpactLevel.LEVEL_1_CRITICAL,
            "Dịch vụ Cổng thanh toán QR Demo",
            "Toàn khu vực Thu ngân",
            LocalDateTime.of(2026, 11, 8, 22, 45),
            LocalDateTime.of(2026, 11, 9, 0, 15),
            "Không sinh được mã QR thanh toán không dùng tiền mặt trên phiếu chỉ định",
            "Hết hạn chứng thư số kết nối API giữa dịch vụ thanh toán và cổng nội bộ",
            "Kích hoạt quy trình thu tiền dự phòng tại quầy và gia hạn chứng thư số",
            "Dịch vụ tạo mã QR hoạt động bình thường trở lại",
            ResponsibleUnit.SOFTWARE_TECH,
            "Thiết lập cảnh báo tự động trước khi chứng thư số hết hạn 30 ngày",
            true
        ), "engineer");
        closeIncident(inc4.id(), "Đã gia hạn chứng thư số và có biện pháp phòng ngừa");

        // 5. Mức 2 - An toàn thông tin - Đã khôi phục (chờ manager chốt đóng)
        incidentService.createIncident(new CreateIncidentRequest(
            LocalDate.of(2026, 11, 14),
            DetectionSource.MONITORING_SYSTEM,
            IncidentCategory.INFO_SECURITY,
            ImpactLevel.LEVEL_2_HIGH,
            "API Cổng tra cứu nội bộ (Demo-Gateway)",
            "Phân hệ tra cứu kết quả",
            LocalDateTime.of(2026, 11, 14, 9, 15),
            LocalDateTime.of(2026, 11, 14, 9, 50),
            "Phát hiện lưu lượng truy vấn bất thường nghi ngờ dò quét tham số API",
            "Thiếu giới hạn tần suất (Rate Limiting) trên endpoint công khai",
            "Kích hoạt rule chặn IP trên tường lửa ứng dụng (WAF) và vá giới hạn request",
            "Dịch vụ ổn định, lưu lượng trở lại mức bình thường",
            ResponsibleUnit.SOFTWARE_TECH,
            "Áp dụng Rate Limiting và kiểm thử bảo mật định kỳ cho các API",
            false
        ), "engineer");

        // 6. Mức 3 - Phần mềm - Đã đóng
        IncidentResponse inc6 = incidentService.createIncident(new CreateIncidentRequest(
            LocalDate.of(2026, 11, 19),
            DetectionSource.USER,
            IncidentCategory.SOFTWARE,
            ImpactLevel.LEVEL_3_MEDIUM,
            "Phân hệ Ký số Phiếu chỉ định (Demo)",
            "Khoa Dược ngoại trú",
            LocalDateTime.of(2026, 11, 19, 13, 20),
            LocalDateTime.of(2026, 11, 19, 13, 40),
            "Một số phiếu in đơn thuốc thiếu chữ ký số khi thao tác nhanh",
            "Người dùng bấm in trước khi tác vụ ký số bất đồng bộ hoàn tất",
            "Ràng buộc khóa nút in cho tới khi nhận phản hồi ký số thành công",
            "Chức năng in kèm chữ ký số hoạt động chính xác",
            ResponsibleUnit.SOFTWARE_DEPLOY,
            "Cập nhật cảnh báo UI và hướng dẫn quy trình thao tác cho khoa Dược",
            false
        ), "staff");
        closeIncident(inc6.id(), "Khoa Dược xác nhận ổn định");

        // 7. Mức 4 - Cảnh báo - Phần mềm - Đã đóng
        IncidentResponse inc7 = incidentService.createIncident(new CreateIncidentRequest(
            LocalDate.of(2026, 11, 24),
            DetectionSource.VENDOR_PARTNER,
            IncidentCategory.SOFTWARE,
            ImpactLevel.LEVEL_4_WARNING,
            "Dịch vụ đồng bộ dữ liệu đối tác (Demo-Sync)",
            "Hệ thống chạy ngầm ban đêm",
            LocalDateTime.of(2026, 11, 24, 2, 0),
            LocalDateTime.of(2026, 11, 24, 2, 20),
            "Một lượt tác vụ đồng bộ lịch định kỳ báo timeout do đối tác bảo trì",
            "Đối tác bảo trì định kỳ hệ thống trong khung giờ đêm",
            "Chạy lại tác vụ đồng bộ bù dữ liệu thành công trong chu kỳ 24h",
            "Dữ liệu đồng bộ đầy đủ, không ảnh hưởng hoạt động ban ngày",
            ResponsibleUnit.VENDOR_PARTNER,
            "Cấu hình cơ chế retry tự động khi đối tác bảo trì",
            false
        ), "engineer");
        closeIncident(inc7.id(), "Đã đồng bộ bù đầy đủ");

        // 8. Mức 3 - Khác / đang xác minh - Đang xử lý (chưa có recoveredAt)
        incidentService.createIncident(new CreateIncidentRequest(
            LocalDate.of(2026, 11, 30),
            DetectionSource.USER,
            IncidentCategory.OTHER_VERIFYING,
            ImpactLevel.LEVEL_3_MEDIUM,
            "Cổng tra cứu BHYT demo",
            "Quầy tiếp nhận số 2",
            LocalDateTime.of(2026, 11, 30, 15, 10),
            null,
            "Phản hồi tra cứu thẻ từ cổng liên thông bị chậm cục bộ tại một quầy",
            null,
            "Hướng dẫn nhân viên chuyển sang quầy dự phòng trong lúc kiểm tra mạng",
            null,
            ResponsibleUnit.SOFTWARE_DEPLOY,
            null,
            false
        ), "staff");

        // 9. Mức 2 - Phần mềm - Đã khôi phục
        incidentService.createIncident(new CreateIncidentRequest(
            LocalDate.of(2026, 12, 4),
            DetectionSource.USER,
            IncidentCategory.SOFTWARE,
            ImpactLevel.LEVEL_2_HIGH,
            "Module Quản lý Nội trú (Demo-HIS)",
            "Khoa Nội tổng hợp",
            LocalDateTime.of(2026, 12, 4, 8, 5),
            LocalDateTime.of(2026, 12, 4, 8, 35),
            "Không lưu được diễn biến bệnh án trong khung giờ cao điểm buổi sáng",
            "Khóa chéo (deadlock) giữa thủ tục lưu diễn biến và báo cáo tổng hợp",
            "Giải phóng phiên treo và tách truy vấn báo cáo sang bản sao đọc",
            "Khoa Nội tổng hợp thao tác lưu bệnh án bình thường",
            ResponsibleUnit.SOFTWARE_TECH,
            null,
            false
        ), "engineer");

        // 10. Mức 3 - Hạ tầng - Đã đóng
        IncidentResponse inc10 = incidentService.createIncident(new CreateIncidentRequest(
            LocalDate.of(2026, 12, 6),
            DetectionSource.MONITORING_SYSTEM,
            IncidentCategory.IT_INFRASTRUCTURE,
            ImpactLevel.LEVEL_3_MEDIUM,
            "Hệ thống điều hòa phòng máy chủ (Demo-DC)",
            "Phòng Công nghệ thông tin",
            LocalDateTime.of(2026, 12, 6, 11, 15),
            LocalDateTime.of(2026, 12, 6, 11, 40),
            "Cảm biến nhiệt độ phòng máy chủ vượt ngưỡng cảnh báo nhẹ do nghẽn ống thoát",
            "Đường ống xả ngưng tụ điều hòa bị tắc nhẹ",
            "Bật điều hòa dự phòng và phối hợp vệ sinh thông ống thoát nước",
            "Nhiệt độ phòng máy trở về ngưỡng chuẩn 20°C",
            ResponsibleUnit.HARDWARE_NETWORK,
            "Tăng tần suất kiểm tra vệ sinh định kỳ hệ thống làm mát phòng máy",
            false
        ), "engineer");
        closeIncident(inc10.id(), "Nhiệt độ phòng máy đã ổn định");

        log.info("Seeded {} synthetic demo incidents.", incidentRepository.count());
    }

    private void closeIncident(Long id, String note) {
        incidentService.updateStatus(id, new UpdateIncidentStatusRequest(
            IncidentStatus.CLOSED,
            null,
            null,
            null,
            null,
            null,
            null,
            null,
            true,
            note,
            null
        ), "manager");
    }
}
