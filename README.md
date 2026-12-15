# Mini API tuyển dụng

REST API quản lý Company, Job và hồ sơ ứng tuyển (Application).

**Công nghệ:** Java 17, Spring Boot, Spring Data JPA, PostgreSQL, Gradle, Lombok.

## Cách chạy

1. Cài Java 17 và PostgreSQL.
2. Tạo database:
   ```sql
   CREATE DATABASE job_db;
   ```
3. Chỉnh `src/main/resources/application.properties` nếu user/mật khẩu PostgreSQL khác (mặc định `postgres` / `admin`).
4. Tạo bảng, chọn một trong hai cách:
   - Để Hibernate tự tạo (mặc định, `spring.jpa.hibernate.ddl-auto=update`).
   - Chạy script: `psql -U postgres -d job_db -f db/schema.sql`
5. Chạy ứng dụng (cổng `8080`):
   ```bash
   ./gradlew bootRun        # Windows: gradlew.bat bootRun
   ```
6. Chạy unit test:
   ```bash
   ./gradlew test
   ```
   Test tầng service dùng Mockito, không cần database. `MiniApiApplicationTests` (contextLoads) cần PostgreSQL đang chạy.

## Danh sách API

| Method | URL | Mô tả |
|--------|-----|-------|
| GET | `/companies` | Danh sách công ty |
| POST | `/companies` | Tạo công ty |
| PUT | `/companies/{id}` | Sửa công ty |
| DELETE | `/companies/{id}` | Xoá công ty |
| GET | `/jobs` | Tìm kiếm, lọc, phân trang, sắp xếp Job |
| POST | `/jobs` | Tạo Job |
| PUT | `/jobs/{id}` | Sửa Job |
| DELETE | `/jobs/{id}` | Xoá Job |
| POST | `/jobs/{id}/applications` | Nộp hồ sơ vào Job |

### GET /jobs

| Tham số | Mặc định | Ý nghĩa |
|---------|----------|---------|
| `keyword` | - | Tìm trong tiêu đề hoặc mô tả (không phân biệt hoa thường) |
| `address` | - | Lọc theo địa điểm (chứa chuỗi, không phân biệt hoa thường) |
| `status` | - | `OPEN` hoặc `CLOSED` |
| `page` | `0` | Số trang, bắt đầu từ 0 |
| `size` | `10` | Số phần tử mỗi trang, từ 1 đến 100 |
| `sortBy` | `id` | `id`, `title`, `minimumWage`, `maximumWage`, `address`, `jobStatus` |
| `direction` | `asc` | `asc` hoặc `desc` |

## Ví dụ request

Tạo công ty:
```bash
curl -X POST http://localhost:8080/companies -H "Content-Type: application/json" -d '{
  "companyName": "ABC Tech",
  "address": "1 Láng Hạ, Hà Nội",
  "website": "https://abctech.vn"
}'
```

Tạo Job (thuộc công ty có id = 1):
```bash
curl -X POST http://localhost:8080/jobs -H "Content-Type: application/json" -d '{
  "title": "Java Backend Developer",
  "description": "Phát triển API với Spring Boot",
  "minimumWage": 15000000,
  "maximumWage": 25000000,
  "address": "Hà Nội",
  "jobStatus": "OPEN",
  "companyId": 1
}'
```

Tìm Job: từ khoá "java", ở Hà Nội, đang mở, trang đầu 5 phần tử, lương tối đa giảm dần:
```bash
curl "http://localhost:8080/jobs?keyword=java&address=Hà Nội&status=OPEN&page=0&size=5&sortBy=maximumWage&direction=desc"
```

Nộp hồ sơ vào Job id = 1:
```bash
curl -X POST http://localhost:8080/jobs/1/applications -H "Content-Type: application/json" -d '{
  "fullName": "Nguyễn Văn A",
  "email": "a@mail.com",
  "cvLink": "https://example.com/cv-nguyen-van-a.pdf"
}'
```

Đóng Job (dùng PUT với `"jobStatus": "CLOSED"`), sau đó nộp hồ sơ sẽ bị từ chối.

## Lỗi trả về

Mọi lỗi dùng chung một dạng JSON:
```json
{
  "timestamp": "2026-12-15T10:30:00",
  "status": 409,
  "error": "Conflict",
  "message": "Email này đã ứng tuyển vào việc làm này",
  "path": "/jobs/1/applications"
}
```

| Mã | Khi nào |
|----|---------|
| 400 | Dữ liệu không hợp lệ (thiếu trường, email sai, lương min > max, tham số `sortBy`/`size` sai...). Lỗi validate có thêm `details` theo từng trường |
| 404 | Không tìm thấy Company, Job hoặc đường dẫn |
| 409 | Trùng email trong cùng một Job, Job đã `CLOSED`, hoặc xoá bản ghi đang được tham chiếu |
| 500 | Lỗi không dự đoán được |

Ví dụ lỗi validate:
```json
{
  "timestamp": "2026-12-15T10:30:00",
  "status": 400,
  "error": "Bad Request",
  "message": "Dữ liệu không hợp lệ",
  "path": "/jobs/1/applications",
  "details": { "email": "Email không đúng định dạng" }
}
```
