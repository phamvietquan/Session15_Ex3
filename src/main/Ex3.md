## http://localhost:8080/orders

## 1. Phân tích Đầu vào / Đầu ra (I/O)

**Tham số đầu vào (Input) từ URL (Query Parameters):**
Để đáp ứng yêu cầu Lọc, Phân trang và Sắp xếp, Controller cần tiếp nhận các tham số sau từ URL (ví dụ: `/orders?status=PROCESSING&page=2&sortBy=totalAmount&sortDir=desc`):
* `status` (String): Trạng thái đơn hàng muốn lọc (VD: ALL, PROCESSING, CANCELLED).
* `page` (int): Trang hiện tại người dùng muốn xem (thường UI bắt đầu từ 1).
* `size` (int): Số lượng đơn hàng trên mỗi trang (fix cứng là 10 hoặc truyền từ UI).
* `sortBy` (String): Tên cột cần sắp xếp (VD: createdAt, totalAmount).
* `sortDir` (String): Chiều sắp xếp (asc - tăng dần, desc - giảm dần).
* *(Ẩn)* `userId` (Long): Lấy từ Session của người dùng đang đăng nhập, không truyền qua URL để bảo mật.

**Dữ liệu đầu ra (Output) trả về Model:**
* `orderPage` (Page<Order>): Đối tượng chứa danh sách đơn hàng của trang hiện tại và các thông tin siêu dữ liệu (metadata) như: tổng số phần tử (`totalElements`), tổng số trang (`totalPages`).
* Các tham số trạng thái hiện tại (để View tô sáng/chọn lại đúng UI): `currentPage`, `currentStatus`, `currentSortBy`, `currentSortDir`.

## 2. Đề xuất giải pháp bằng Spring Data JPA
Thay vì tự viết câu lệnh `LIMIT`, `OFFSET` trong native SQL, ta sẽ tận dụng triệt để bộ 3 interface của Spring Data JPA:
* **`Sort`**: Định nghĩa tiêu chí sắp xếp (theo trường nào, chiều tăng/giảm).
* **`Pageable`**: Interface đóng gói thông tin phân trang (trang số mấy, kích thước bao nhiêu) và thông tin `Sort`. Ta sẽ dùng class triển khai là `PageRequest`.
* **`Page<T>`**: Kiểu trả về của Repository, tự động đếm tổng số bản ghi và đóng gói kết quả truy vấn thành từng trang.

## 3. Thiết kế luồng xử lý
1. **Trình duyệt (Browser):** Người dùng thao tác, trình duyệt gửi HTTP GET request kèm Query Parameters lên Server.
2. **Controller (`OrderController`):** Nhận tham số qua `@RequestParam`, gán giá trị mặc định nếu thiếu. Gọi hàm của Service.
3. **Service (`OrderService`):**
    * *Xử lý bẫy 1 (Tràn viền):* Kiểm tra số trang. Nếu `< 1`, ép về `1`. Nếu gọi DB xong phát hiện vượt quá `totalPages`, ép về trang cuối và gọi DB lại.
    * *Xử lý bẫy 2 (Lỗi sắp xếp):* Kiểm tra `sortBy` có nằm trong danh sách các trường hợp lệ (Whitelist) không. Nếu sai, gán về mặc định là `createdAt`.
    * Đóng gói thành đối tượng `Pageable` và chuyển xuống Repository.
4. **Repository (`OrderRepository`):** Nhận `Pageable`, tự động sinh câu lệnh SQL an toàn để lọc và phân trang, trả về `Page<Order>`.
5. **Controller:** Nhận kết quả từ Service, đẩy vào `Model` và trả về View `order-history`.