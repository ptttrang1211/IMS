# Báo cáo Project: IMS

## 1. Giới thiệu

Project **IMS_Mock** là một ứng dụng web quản lý quy trình tuyển dụng nội bộ. Hệ thống hỗ trợ các nghiệp vụ chính như quản lý người dùng, phân quyền đăng nhập, quản lý ứng viên, quản lý vị trí tuyển dụng, lập lịch phỏng vấn và tạo offer cho ứng viên sau phỏng vấn.

Ứng dụng được xây dựng bằng **Spring Boot**, sử dụng mô hình **MVC**, giao diện server-side rendering với **Thymeleaf**, tầng truy cập dữ liệu bằng **Spring Data JPA**, xác thực và phân quyền bằng **Spring Security**, cơ sở dữ liệu **Microsoft SQL Server**.

## 2. Mục tiêu project

Mục tiêu của project là xây dựng một hệ thống hỗ trợ phòng nhân sự và bộ phận tuyển dụng quản lý toàn bộ luồng tuyển dụng từ lúc tạo job, tiếp nhận ứng viên, sắp xếp phỏng vấn, đánh giá kết quả đến khi phát hành offer.

Các mục tiêu cụ thể:

- Xây dựng hệ thống web có giao diện dễ sử dụng cho các vai trò khác nhau.
- Quản lý thông tin ứng viên, bao gồm hồ sơ, kỹ năng, vị trí ứng tuyển, kinh nghiệm và trạng thái.
- Quản lý job tuyển dụng, bao gồm tiêu đề, thời gian tuyển, kỹ năng yêu cầu, mức lương, phúc lợi và trạng thái.
- Quản lý lịch phỏng vấn, người phỏng vấn, ứng viên, thời gian, địa điểm và kết quả.
- Quản lý offer cho ứng viên sau khi đạt vòng phỏng vấn.
- Cung cấp đăng nhập, đăng ký, quên mật khẩu và phân quyền truy cập theo role.

## 3. Công nghệ sử dụng

| Thành phần | Công nghệ |
| --- | --- |
| Ngôn ngữ lập trình | Java 17 |
| Framework backend | Spring Boot 3.3.4 |
| Web MVC | Spring MVC |
| View template | Thymeleaf |
| ORM | Spring Data JPA / Hibernate |
| Database | Microsoft SQL Server |
| Security | Spring Security |
| Validation | Jakarta Validation / Hibernate Validator |
| Email | Spring Boot Starter Mail |
| Build tool | Maven |
| Thư viện hỗ trợ | Lombok, JJWT |

## 4. Kiến trúc hệ thống

Project được tổ chức theo mô hình nhiều tầng:

- **Controller layer**: tiếp nhận request từ người dùng, xử lý điều hướng trang và gọi service tương ứng.
- **Service layer**: xử lý logic nghiệp vụ chính của hệ thống.
- **Repository layer**: giao tiếp với database thông qua Spring Data JPA.
- **Entity layer**: định nghĩa các bảng dữ liệu và quan hệ giữa các đối tượng.
- **Template layer**: chứa các file giao diện Thymeleaf hiển thị dữ liệu cho người dùng.
- **Security layer**: cấu hình xác thực, phân quyền và xử lý đăng nhập/đăng xuất.

Cấu trúc thư mục chính:

```text
src/main/java/com/springboot/IMS
├── controller
├── service
├── service/impl
├── repository
├── entity
├── constraint
├── security
├── exception
├── data
└── utilis
```

## 5. Các vai trò trong hệ thống

Hệ thống sử dụng role để phân quyền người dùng. Các vai trò chính gồm:

- **ADMIN**: có quyền quản lý user và truy cập hầu hết chức năng.
- **MANAGER**: có quyền quản lý nghiệp vụ tuyển dụng và duyệt thông tin.
- **RECRUITER**: quản lý ứng viên, job, lịch phỏng vấn và offer.
- **INTERVIEWER**: tham gia xem và xử lý các thông tin liên quan đến lịch phỏng vấn.

Phân quyền được cấu hình trong `SecurityConfig`, trong đó các URL được giới hạn truy cập theo từng nhóm role.

## 6. Chức năng chính

### 6.1. Đăng nhập, đăng ký và quên mật khẩu

Module xác thực gồm các chức năng:

- Hiển thị form đăng nhập.
- Đăng ký tài khoản người dùng mới.
- Đăng xuất khỏi hệ thống.
- Quên mật khẩu và reset mật khẩu qua email.
- Mã hóa mật khẩu bằng BCrypt trước khi lưu vào database.
- Kiểm tra trạng thái tài khoản khi đăng nhập.

Các controller liên quan:

- `AuthController`
- `PasswordResetController`
- `SecurityConfig`
- `CustomUserDetailsService`

### 6.2. Quản lý người dùng

Module User cho phép quản trị viên hoặc quản lý thực hiện các thao tác:

- Xem danh sách người dùng.
- Tạo tài khoản mới.
- Chỉnh sửa thông tin người dùng.
- Tìm kiếm người dùng theo từ khóa và role.
- Phân loại người dùng theo vai trò như admin, manager, recruiter, interviewer.

Thông tin người dùng bao gồm họ tên, email, role, mật khẩu, ngày sinh, số điện thoại, trạng thái, địa chỉ, giới tính, phòng ban và ghi chú.

### 6.3. Quản lý ứng viên

Module Candidate hỗ trợ quản lý thông tin ứng viên trong quy trình tuyển dụng:

- Thêm ứng viên mới.
- Upload CV của ứng viên.
- Xem danh sách ứng viên.
- Tìm kiếm ứng viên theo từ khóa.
- Xem chi tiết ứng viên.
- Chỉnh sửa thông tin ứng viên.
- Xóa ứng viên nếu thỏa điều kiện nghiệp vụ.

Thông tin ứng viên bao gồm họ tên, ngày sinh, số điện thoại, email, địa chỉ, giới tính, CV, vị trí ứng tuyển, kỹ năng, trạng thái, số năm kinh nghiệm, trình độ và ghi chú.

### 6.4. Quản lý job

Module Job dùng để quản lý các vị trí tuyển dụng:

- Xem danh sách job.
- Tạo job mới.
- Chỉnh sửa job.
- Xóa job.
- Xem chi tiết job.
- Tìm kiếm theo tiêu đề job.
- Lọc job theo trạng thái.

Một job bao gồm tiêu đề, ngày bắt đầu, ngày kết thúc, kỹ năng yêu cầu, level yêu cầu, mức lương tối thiểu, mức lương tối đa, phúc lợi, địa điểm làm việc, mô tả và trạng thái.

Hệ thống có validation để đảm bảo:

- Tiêu đề job không được rỗng.
- Ngày bắt đầu không được sau ngày kết thúc.
- Mức lương tối thiểu không được lớn hơn mức lương tối đa.
- Kỹ năng, level và phúc lợi phải có ít nhất một giá trị.

### 6.5. Quản lý lịch phỏng vấn

Module Interview Schedule hỗ trợ lập và quản lý lịch phỏng vấn:

- Xem toàn bộ lịch phỏng vấn.
- Tìm kiếm lịch phỏng vấn theo từ khóa, người phỏng vấn và trạng thái.
- Tạo lịch phỏng vấn mới.
- Xem chi tiết lịch phỏng vấn.
- Chỉnh sửa lịch phỏng vấn.
- Gán ứng viên, người tạo lịch và danh sách interviewer.
- Lưu thông tin thời gian, địa điểm, meeting ID, ghi chú, trạng thái và kết quả phỏng vấn.

Entity `InterviewScheduleDetails` được dùng để biểu diễn quan hệ giữa lịch phỏng vấn và người phỏng vấn. Quan hệ này sử dụng khóa chính kết hợp thông qua `InterviewScheduleDetailPK`.

### 6.6. Quản lý offer

Module Offer hỗ trợ tạo offer cho ứng viên sau phỏng vấn:

- Xem danh sách offer.
- Tạo offer mới.
- Xem chi tiết offer.
- Lấy thông tin ứng viên để hỗ trợ tạo offer.
- Lưu thông tin người duyệt offer, loại hợp đồng, phòng ban, level, lương, ngày bắt đầu, ngày kết thúc và ghi chú.

Offer có quan hệ một-một với Candidate và nhiều-một với User đóng vai trò approver.

## 7. Thiết kế database

Các entity chính của hệ thống:

### 7.1. User

Bảng `users` lưu thông tin tài khoản và nhân sự tham gia hệ thống. Một user có thể:

- Tạo nhiều lịch phỏng vấn.
- Tham gia nhiều lịch phỏng vấn với vai trò interviewer.
- Quản lý nhiều candidate với vai trò recruiter.
- Duyệt nhiều offer với vai trò approver.

### 7.2. Candidate

Bảng `candidates` lưu thông tin ứng viên. Candidate có quan hệ:

- Nhiều-một với User recruiter.
- Một-một với InterviewSchedule.
- Một-một với Offer.

### 7.3. Job

Bảng `Job` lưu thông tin vị trí tuyển dụng. Một số thuộc tính như skills, level và benefits được lưu bằng converter để chuyển danh sách enum sang dữ liệu lưu trữ trong database.

### 7.4. InterviewSchedule

Bảng `interview_schedule` lưu thông tin lịch phỏng vấn. Một lịch phỏng vấn liên kết với:

- Một candidate.
- Một creator.
- Nhiều interviewer thông qua bảng trung gian `interview_schedule_detail`.

### 7.5. InterviewScheduleDetails

Bảng `interview_schedule_detail` biểu diễn quan hệ giữa user và interview schedule. Bảng này dùng khóa chính kết hợp gồm `user_id` và `schedule_id`.

### 7.6. Offer

Bảng `offer` lưu thông tin offer cho ứng viên. Offer liên kết:

- Một-một với candidate.
- Nhiều-một với user approver.

## 8. Bảo mật và phân quyền

Hệ thống sử dụng Spring Security để xử lý xác thực và phân quyền.

Các điểm chính:

- Mật khẩu được mã hóa bằng `BCryptPasswordEncoder`.
- Form login tùy chỉnh tại `/login`.
- Sau khi đăng nhập thành công, người dùng được chuyển đến `/home`.
- Các trang public gồm login, register, forgot password, access denied và static resources.
- Các chức năng quản trị user chỉ cho phép `ADMIN` và `MANAGER`.
- Các chức năng job và offer cho phép `ADMIN`, `MANAGER`, `RECRUITER`.
- Các chức năng interview schedule và candidate cho phép `ADMIN`, `MANAGER`, `RECRUITER`, `INTERVIEWER`.

Trong project hiện tại, CSRF đang được tắt để các form HTML hiện có hoạt động ổn định. Đây là điểm cần cải thiện trong các phiên bản tiếp theo.

## 9. Dữ liệu khởi tạo

Project có lớp `DataLoader` dùng để khởi tạo dữ liệu mẫu khi database chưa có dữ liệu. Dữ liệu mẫu gồm:

- Một số tài khoản người dùng với các role khác nhau.
- Một số ứng viên mẫu với kỹ năng, vị trí, kinh nghiệm và trạng thái.

`DataLoader` cũng có logic migrate nhẹ cho mật khẩu cũ chưa mã hóa BCrypt và kích hoạt một số tài khoản phù hợp để tránh lỗi đăng nhập sau khi register.

## 10. Giao diện người dùng

Giao diện được xây dựng bằng Thymeleaf và các file HTML trong thư mục `src/main/resources/templates`.

Các màn hình chính:

- Login, register, forgot password, reset password.
- Home dashboard.
- Danh sách user và form tạo/sửa user.
- Danh sách candidate, form tạo/sửa candidate, trang chi tiết candidate.
- Danh sách job, form tạo/sửa job, trang chi tiết job.
- Danh sách interview schedule, form tạo/sửa lịch, trang chi tiết lịch.
- Danh sách offer, form tạo offer, trang chi tiết offer.

CSS chung được đặt tại `src/main/resources/static/style.css`.

## 11. Luồng nghiệp vụ tổng quát

Luồng hoạt động chính của hệ thống:

1. Người dùng đăng nhập vào hệ thống.
2. Admin hoặc manager tạo và quản lý tài khoản cho các vai trò liên quan.
3. Recruiter hoặc manager tạo job tuyển dụng.
4. Recruiter thêm candidate và upload CV.
5. Người phụ trách tạo lịch phỏng vấn cho candidate.
6. Interviewer tham gia phỏng vấn và cập nhật kết quả.
7. Nếu candidate đạt yêu cầu, recruiter tạo offer.
8. Approver xem xét và quản lý thông tin offer.

## 12. Ưu điểm của project

- Cấu trúc project rõ ràng theo mô hình MVC.
- Có phân tách controller, service, repository và entity.
- Có sử dụng Spring Security để xác thực và phân quyền.
- Có mã hóa mật khẩu bằng BCrypt.
- Có validation cho dữ liệu job.
- Có dữ liệu mẫu giúp dễ chạy thử hệ thống.
- Bao phủ được nhiều nghiệp vụ quan trọng trong quy trình tuyển dụng.
- Giao diện được render bằng Thymeleaf, phù hợp với ứng dụng quản trị nội bộ.

## 13. Hạn chế hiện tại

- CSRF đang bị tắt, chưa phù hợp với yêu cầu bảo mật production.
- Một số cấu hình nhạy cảm như database password và mail app password đang đặt trực tiếp trong `application.properties`.
- Test tự động còn ít, hiện mới có test khởi tạo context.
- Một số tên package/class/field còn sai chính tả, ví dụ `utilis`, `Benenfits`, `PostitionConverter`, `CandidateDetailsRespons`.
- Chưa có tài liệu API hoặc tài liệu hướng dẫn chạy project.
- Một số quan hệ nghiệp vụ có thể cần ràng buộc chặt hơn, ví dụ điều kiện xóa candidate, điều kiện tạo offer, trạng thái sau phỏng vấn.
- Giao diện hiện tại chủ yếu phục vụ thao tác cơ bản, chưa có dashboard thống kê nâng cao.

## 14. Hướng phát triển

Trong tương lai, project có thể được cải tiến theo các hướng:

- Bật lại CSRF và thêm CSRF token đầy đủ cho toàn bộ form.
- Đưa thông tin nhạy cảm sang biến môi trường.
- Bổ sung unit test và integration test cho service, controller và repository.
- Thêm dashboard thống kê số lượng candidate, job, interview và offer theo trạng thái.
- Bổ sung phân trang cho danh sách user, candidate, job, interview schedule và offer.
- Thêm chức năng gửi email thông báo lịch phỏng vấn.
- Thêm chức năng export dữ liệu candidate/job/offer ra Excel.
- Chuẩn hóa naming convention trong code.
- Tách rõ DTO cho request/response thay vì truyền trực tiếp entity ở một số luồng.
- Bổ sung audit log để theo dõi người tạo, người sửa và thời gian thay đổi dữ liệu.

## 15. Kết luận

Project **IMS** đã xây dựng được một hệ thống quản lý tuyển dụng nội bộ với các chức năng nền tảng quan trọng: quản lý user, candidate, job, interview schedule và offer. Hệ thống sử dụng stack công nghệ phổ biến của Java web như Spring Boot, Spring MVC, Spring Data JPA, Thymeleaf, Spring Security và SQL Server.

Mặc dù vẫn còn một số điểm cần hoàn thiện về bảo mật, testing, chuẩn hóa code và tài liệu vận hành, project đã đáp ứng được mục tiêu chính là mô phỏng quy trình tuyển dụng trong doanh nghiệp và cung cấp nền tảng tốt để mở rộng trong các phiên bản tiếp theo.
