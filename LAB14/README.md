# LAB 5 — HÀM BĂM – CHỨNG CHỈ SỐ – BCRYPT

## 1. Thông tin sinh viên

- **Họ và tên:** Phan Thị Ái My
- **MSSV:** 1150080106
- **Lớp:** 11CNPM2
- **Học phần:** An toàn và bảo mật thông tin
- **YouTube:** https://www.youtube.com/@phanthiaimy7753

## 2. Giới thiệu

Lab 5 thực hành các hàm băm MD5, SHA-1/256/512, kiểm tra toàn vẹn tệp bằng
SHA-256, tạo chứng chỉ số tự ký X.509 (SHA256withRSA, khóa RSA 2048),
băm mật khẩu bằng BCrypt, và lưu lịch sử thao tác vào SQL Server.
Project Java 17 + Maven, package `week_05`, giao diện Java Swing.

## 3. Cấu trúc thư mục

```
LAB14/
├── README.md                          (file này)
├── HUONG_DAN_SQL_ADMIN-PC.md          (hướng dẫn SQL riêng cho máy ADMIN-PC\SQLEXPRESS)
├── Lab14_11CNPM2_1150080106_PhanThiAiMy.docx   (báo cáo thực hành, theo template Lab 13)
├── demo_lab5.mp4                    (video demo các form, ~40 giây, quay dưới Xvfb)
├── Lab14_Part1_Code_Build.mp4       (video 3:06, quay màn hình thật: xem code, mvn clean package BUILD SUCCESS, TestRunner 21 PASS)
├── Lab14_Part2_Demo_GUI.mp4         (video 3:41, quay màn hình thật: demo lần lượt Menu → MD5 → SHA → FileHash MATCH/MISMATCH → SSL → BCrypt)
├── LAB5_PhanThiAiMy.zip             (bản zip toàn bộ project LAB5_HamBam, dùng .zip thay .rar vì máy Linux không có rar)
├── hash-table-values.txt            (bảng giá trị băm thật cho abc / abd / “An toàn và bảo mật thông tin”)
├── test-results.txt                 (bản TestRunner + kiểm tra kết nối SQL 127.0.0.1:14333 trên Linux)
├── screenshots/                     (bản gốc chưa cắt viền đen của 9 ảnh chụp form)
└── LAB5_HamBam/
    ├── pom.xml
    ├── data/hopdong.txt
    ├── sql/
    │   ├── 01_TAO_CSDL.sql            (tạo database LAB5_HamBam + 3 bảng)
    │   ├── 02_TAO_TAI_KHOAN.sql       (tạo login lab5_user / LabUser@2026)
    │   └── 03_KIEM_TRA.sql            (kiểm tra 3 bảng)
    ├── screenshots/                   (ảnh chụp màn hình các form)
    ├── src/main/java/week_05/
    │   ├── HashUtil.java  MD5Util.java  SHAUtil.java  FileHashUtil.java  FileTextIO.java
    │   ├── SSLUtil.java               (chứng chỉ X.509)
    │   ├── BCryptUtil.java  UserDao.java
    │   ├── DbConfig.java  HistoryDao.java
    │   ├── TestRunner.java            (kiểm chứng CLI, 21 kiểm tra)
    │   ├── ScreenshotDemo.java        (chụp màn hình các form dưới Xvfb)
    │   └── frm_Menu.java  frm_MD5.java  frm_SHA.java  frm_FileHash.java
    │       frm_SSL.java  frm_BCrypt.java  frm_KetNoiSQL.java  frm_LichSu.java
    ├── test-results.txt               (kết quả TestRunner)
    └── lab5_certificate.pem.txt       (chứng chỉ mẫu do TestRunner tạo)
```

## 4. Kết quả kiểm chứng (đã chạy thật trên Linux, 2026-12-08)

Chạy `week_05.TestRunner` sau khi build thành công bằng Maven
(`mvn clean package` cho `BUILD SUCCESS` lúc 2026-12-08 06:47 UTC):

```
=== Ket qua: 21 PASS, 0 FAIL ===
ALL TESTS PASSED
```

- MD5("abc") = `900150983cd24fb0d6963f7d28e17f72`
- SHA-1("abc") = `a9993e364706816aba3e25717850c26c9cd0d89d`
- SHA-256("abc") = `ba7816bf8f01cfea414140de5dae2223b00361a396177a9cb410ff61f20015ad`
- SHA-512("abc") bắt đầu `ddaf35a193617aba`, dài 128 ký tự
- File Hash: `hopdong.txt` nguyên vẹn → MATCH; sửa `10.000.000` thành
  `90.000.000` → MISMATCH; sửa lại → MATCH
- X.509: tự ký, `SHA256withRSA`, RSA 2048, verify chữ ký thành công,
  fingerprint SHA-256 dài 64 ký tự
- BCrypt: 2 lần băm cùng mật khẩu cho 2 chuỗi khác nhau, đều `$2a$12$`,
  dài 60; verify đúng = true, verify sai = false; mật khẩu < 8 ký tự bị từ chối
- Khi chưa kết nối SQL Server: `DbConfig.isReady() = false`, các hàm ghi
  lịch sử trả về `(Chưa kết nối SQL Server - chưa lưu lịch sử)`

Chi tiết đầy đủ trong `LAB5_HamBam/test-results.txt`.

## 5. SQL Server (chạy trên máy Windows ADMIN-PC)

SQL Server chỉ chạy local trên máy của sinh viên nên không thể thao tác
trực tiếp từ máy Linux. Làm theo `HUONG_DAN_SQL_ADMIN-PC.md`:

1. Mở SSMS, kết nối `ADMIN-PC\SQLEXPRESS` bằng Windows Authentication.
2. Chạy `sql/01_TAO_CSDL.sql` rồi `sql/02_TAO_TAI_KHOAN.sql` (đúng thứ tự).
3. Bật TCP/IP, đặt IPAll TCP Port `14333`, bật Mixed Mode, restart dịch vụ.
4. Test login `lab5_user` / `LabUser@2026` tại `127.0.0.1,14333`.
5. Trong app, form **Kết nối SQL Server**: `127.0.0.1`, `14333`,
   `LAB5_HamBam`, `lab5_user`, rồi bấm **Test Connection**.
6. Kiểm tra bằng `sql/03_KIEM_TRA.sql` hoặc form **Xem lịch sử** trong app.

## 6. Lưu ý về build bằng Maven

`mvn clean package` đã cho `BUILD SUCCESS` (2026-12-08 06:47 UTC).
Trước đó, lúc 06:37 UTC, build từng lỗi ở plugin `maven-resources-plugin`
do thiếu descriptor `plexus-utils:3.5.0` trong kho local; sau khi các
dependency/plugin được tải đủ, build chạy lại thành công. Nếu trên máy
Windows / NetBeans gặp lỗi tương tự, hãy build lại sau khi mạng đã tải
đủ dependency, hoặc dùng Clean and Build trong NetBeans theo hướng dẫn Lab 5.

## 7. Chạy chương trình

```bash
cd LAB5_HamBam
mvn exec:java -Dexec.mainClass=week_05.frm_Menu
# hoặc, nếu Maven gặp lỗi plugin như mục 6, biên dịch bằng javac rồi chạy:
# java -cp <classes>:<mssql-jdbc>:<bcprov>:<bcpkix>:<bcutil>:<jbcrypt> week_05.frm_Menu
```

Kiểm chứng không cần giao diện:

```bash
java -cp <classes>:<các jar trên> week_05.TestRunner
```
