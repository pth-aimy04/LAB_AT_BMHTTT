# LAB 5 — HÀM BĂM – CHỨNG CHỈ SỐ – BCRYPT

- **Họ và tên:** Phan Thị Ái My
- **MSSV:** 1150080106
- **Lớp:** 11CNPM2
- **Học phần:** An toàn và bảo mật thông tin
- **YouTube:** https://www.youtube.com/@phanthiaimy7753

## Nội dung

Lab 5 thực hành MD5, SHA-1/256/512, kiểm tra toàn vẹn tệp bằng SHA-256,
chứng chỉ X.509 tự ký (SHA256withRSA, RSA 2048), băm mật khẩu BCrypt,
và lưu lịch sử vào SQL Server. Project Java 17 + Maven, package `week_05`.

## File nộp

- `Lab14_11CNPM2_1150080106_PhanThiAiMy.docx` — báo cáo thực hành
- `LAB5_PhanThiAiMy.zip` — source code

## Kết quả

TestRunner: 21 PASS, 0 FAIL. MD5("abc") = `900150983cd24fb0d6963f7d28e17f72`,
SHA-256("abc") = `ba7816bf8f01cfea414140de5dae2223b00361a396177a9cb410ff61f20015ad`.
File Hash: MATCH → sửa file → MISMATCH → sửa lại → MATCH.

## Ghi chú

MD5 / SHA-1 chỉ để học. SQL Server chạy trên máy Windows
(`ADMIN-PC\SQLEXPRESS`, port 14333).
