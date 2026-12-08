# HƯỚNG DẪN SQL SERVER CHO LAB 5 — INSTANCE `ADMIN-PC\SQLEXPRESS`

> **Lưu ý quan trọng:** Hướng dẫn này phải chạy **trên máy Windows của bạn (ADMIN-PC)**,
> vì SQL Server của bạn chỉ chạy local trên máy đó, không expose ra internet.
> Máy Linux dùng để code/build **không thể** kết nối trực tiếp tới SQL Server trên PC của bạn.
> Vì vậy: **không có chuyện ai đó đã thao tác trực tiếp lên server của bạn từ xa** —
> mọi bước dưới đây đều do chính bạn thực hiện trên máy ADMIN-PC.
> TestRunner/báo cáo của Lab 5 vẫn ghi trung thực là SQL **chưa kết nối** trên Linux.

- **Sinh viên:** Phan Thị Ái My — **MSSV:** 1150080106 — **Lớp:** 11CNPM2
- **Lab:** LAB 5 — Hàm băm – Chứng chỉ số – BCrypt
- **Database:** `LAB5_HamBam`
- **Tài khoản lab:** `lab5_user` / `LabUser@2026`
  (mật khẩu chỉ dùng trên máy cá nhân; nếu đổi thì phải gõ đúng mật khẩu mới trên form kết nối)
- **Các script:** nằm trong thư mục `LAB5_HamBam/sql/`
  - `01_TAO_CSDL.sql` — tạo database và 3 bảng
  - `02_TAO_TAI_KHOAN.sql` — tạo login `lab5_user` và cấp quyền
  - `03_KIEM_TRA.sql` — kiểm tra dữ liệu 3 bảng

---

## 1. Mở SSMS và kết nối bằng Windows Authentication

1. Mở **SQL Server Management Studio (SSMS)**.
2. Hộp thoại **Connect to Server**:
   - **Server name:** `ADMIN-PC\SQLEXPRESS`
   - **Authentication:** `Windows Authentication`
   - **Login:** `ADMIN-PC\hp` (tự điền theo tài khoản Windows đang đăng nhập)
3. Bấm **Connect**.

> Đây là cách kết nối để **tạo database và tài khoản** (cần quyền quản trị).
> Lúc này chưa cần quan tâm tới cổng 14333.

## 2. Chạy script tạo database và tài khoản (đúng thứ tự)

1. Trong SSMS, mở **File → Open → File...** (Ctrl+O) → chọn `sql\01_TAO_CSDL.sql`
   → bấm **Execute (F5)**.
   - Script tạo database `LAB5_HamBam` và 3 bảng:
     `dbo.HashHistory`, `dbo.PasswordUsers`, `dbo.CertificateHistory`.
2. Mở `sql\02_TAO_TAI_KHOAN.sql` → bấm **Execute (F5)**.
   - Script tạo login `lab5_user` với mật khẩu `LabUser@2026`,
     tạo user trong database `LAB5_HamBam` và cấp quyền `SELECT, INSERT`
     trên cả 3 bảng.
3. **Không đảo thứ tự:** phải chạy `01` trước, `02` sau
   (vì `02` tạo user bên trong database mà `01` mới tạo ra).

## 3. Bật TCP/IP cổng 14333 cho SQLEXPRESS

1. Mở **SQL Server Configuration Manager**.
2. Vào **SQL Server Network Configuration → Protocols for SQLEXPRESS**:
   - **TCP/IP = Enabled**.
   - Nhấp đúp **TCP/IP → tab IP Addresses → mục IPAll**:
     - **TCP Port = `14333`**
     - **TCP Dynamic Ports = để trống** (xóa hết nếu có số).
   - Bấm **OK**.
3. **Restart dịch vụ SQL Server (SQLEXPRESS)** để cổng mới có hiệu lực:
   - Trong Configuration Manager: **SQL Server Services → SQL Server (SQLEXPRESS)**
     → nhấp phải → **Restart**.
   - (Hoặc mở `services.msc`, tìm `SQL Server (SQLEXPRESS)` → Restart.)

## 4. Bật Mixed Mode (SQL Server and Windows Authentication mode)

1. Trong SSMS (đang kết nối bằng Windows Authentication tới `ADMIN-PC\SQLEXPRESS`),
   nhấp phải tên server trong **Object Explorer → Properties**.
2. Vào trang **Security** → chọn **SQL Server and Windows Authentication mode** → **OK**.
3. **Restart lại dịch vụ SQL Server (SQLEXPRESS)** như bước 3
   (đổi chế độ xác thực chỉ có hiệu lực sau khi restart).

> Nếu không bật Mixed Mode, tài khoản SQL `lab5_user` sẽ không đăng nhập được
> (lỗi `Login failed for user 'lab5_user'`).

## 5. Test login `lab5_user` bằng SQL Server Authentication

1. Trong SSMS, bấm **Connect → Database Engine...** (kết nối thứ hai, giữ nguyên kết nối cũ).
2. Điền:
   - **Server name:** `127.0.0.1,14333` (chú ý **dấu phẩy** trước số cổng)
   - **Authentication:** `SQL Server Authentication`
   - **Login:** `lab5_user`
   - **Password:** `LabUser@2026`
   - Tích chọn **Trust server certificate**.
3. Bấm **Connect**.

**Kết quả mong đợi:** kết nối thứ hai xuất hiện trong Object Explorer với tên
`127.0.0.1,14333 (... - lab5_user)`; mở **Databases** thấy `LAB5_HamBam`
với 3 bảng `HashHistory`, `PasswordUsers`, `CertificateHistory`.

> Đăng nhập được ở bước này thì chương trình Java chắc chắn kết nối được
> (cùng địa chỉ, cổng, tài khoản).

## 6. Kết nối từ app Java (form Kết nối SQL Server)

Trong app Java, mở form **Kết nối SQL Server** (từ `frm_Menu` → nút **Kết nối SQL Server**)
và nhập đúng:

| Ô trên form | Giá trị |
|---|---|
| Server | `127.0.0.1` |
| Port | `14333` |
| Database | `LAB5_HamBam` |
| User | `lab5_user` |
| Password | `LabUser@2026` |

Bấm **Test Connection** → phải hiện `Kết nối thành công: ... - database LAB5_HamBam`.
Sau đó dùng các form 5.1–5.5, rồi bấm **Xem lịch sử băm** để thấy dữ liệu đã ghi.

### Vì sao có 2 cách kết nối khác nhau?

- **SSMS lúc tạo DB dùng `ADMIN-PC\SQLEXPRESS` + Windows Authentication:**
  kết nối nội bộ tới instance bằng tên máy, xác thực bằng tài khoản Windows `ADMIN-PC\hp`
  (có quyền quản trị để tạo database, tạo login).
- **Java app dùng `127.0.0.1,14333` (TCP) + SQL Server Authentication:**
  kết nối qua mạng loopback tới cùng instance đó, nhưng bằng tài khoản SQL `lab5_user`
  (chỉ có quyền `SELECT, INSERT` trên 3 bảng của `LAB5_HamBam`).

Hai cách kết nối tới **cùng một instance local** (`SQLEXPRESS` trên ADMIN-PC),
chỉ khác cơ chế: tên instance + Windows Auth (quản trị) so với
IP + cổng TCP + SQL Auth (tài khoản lab, quyền hạn chế).

## 7. Checklist kiểm tra

Chạy trong SSMS (kết nối Windows Authentication tới `ADMIN-PC\SQLEXPRESS`)
hoặc mở và chạy file `sql\03_KIEM_TRA.sql`:

- [ ] `SELECT DB_NAME()` trả về `LAB5_HamBam`.
- [ ] 3 bảng tồn tại: `dbo.HashHistory`, `dbo.PasswordUsers`, `dbo.CertificateHistory`
  (mở **Databases → LAB5_HamBam → Tables** để xem).
- [ ] Login `lab5_user` tồn tại (**Security → Logins**) và có user tương ứng
  trong database `LAB5_HamBam` (**LAB5_HamBam → Security → Users**).
- [ ] `lab5_user` có quyền `SELECT, INSERT` trên cả 3 bảng
  (do script `02_TAO_TAI_KHOAN.sql` cấp; nếu báo lỗi `The INSERT/SELECT permission was denied`
  thì chạy lại script `02`).
- [ ] Chạy `03_KIEM_TRA.sql`: 3 câu `SELECT TOP 20 ...` trên 3 bảng đều chạy được.
  **Kết quả mong đợi:** ban đầu 3 bảng **có thể rỗng** — đó là bình thường,
  dữ liệu chỉ xuất hiện sau khi app Java đã kết nối thành công và ghi lịch sử
  (băm MD5/SHA, tạo chứng chỉ, đăng ký BCrypt).
  Sau khi dùng app: bảng `PasswordUsers` chỉ chứa chuỗi `$2a$12$...` (BCrypt),
  **không có mật khẩu gốc**.

## Lỗi thường gặp

| Hiện tượng | Nguyên nhân | Cách sửa |
|---|---|---|
| `Login failed for user 'lab5_user'` | Sai mật khẩu hoặc chưa bật Mixed Mode | Kiểm tra mật khẩu `LabUser@2026`; bật Mixed Mode (mục 4) rồi restart |
| `The TCP/IP connection ... port 14333 has failed` | TCP/IP chưa bật hoặc chưa đặt cổng | Làm lại mục 3, restart dịch vụ |
| `The INSERT/SELECT permission was denied` | Chưa cấp quyền cho user | Chạy lại script `02_TAO_TAI_KHOAN.sql` |
| `Cannot open database "LAB5_HamBam"` | Chưa chạy script `01` hoặc sai thứ tự | Chạy lại `01` rồi `02` theo đúng thứ tự |
| Kết nối `ADMIN-PC\SQLEXPRESS` được nhưng `127.0.0.1,14333` không được | TCP/IP chưa bật / chưa restart / Mixed Mode chưa bật | Làm lại mục 3 và 4 (kèm restart sau mỗi mục) |
