
# LAB 2 - MÃ HÓA ĐỐI XỨNG HIỆN ĐẠI

## Thông tin sinh viên
- **Họ tên:** Phan Thị Ái My
- **MSSV:** 1150080106
- **Lớp:** 11CNPM2
- **YouTube:** [Phan Thị Ái My](https://www.youtube.com/@phanthiaimy7753)



## Kết quả thực hành

| Bài | Thuật toán | Kết quả |
|---|---|---|
| 2.1 | DES | Mã hóa, giải mã với khóa 8 byte |
| 2.2 | TripleDES | Mã hóa, giải mã với khóa 24 byte |
| 2.3 | AES | AES-256/GCM, Register, Login và Ticket |
| 2.4 | RC4 | Plaintext + Key → BBF316E8D940AF0AD3 |
| 2.5 | Twofish | Mã hóa, giải mã với Key và IV |

## Chức năng chương trình
- Mã hóa và giải mã 5 thuật toán.
- Đọc và lưu tệp văn bản.
- Đăng ký, đăng nhập và cấp Ticket.
- Bảo vệ mật khẩu bằng PBKDF2.
- Kết nối SQL Server và lưu lịch sử thao tác.
- Menu tổng hợp các chức năng.

## Chạy chương trình

```bash
mvn clean compile exec:java
```

## Kết luận
Bài thực hành giúp hiểu rõ nguyên lý mã hóa đối xứng
hiện đại, vai trò của Key, IV, Nonce và Salt, đồng thời
rèn luyện kỹ năng lập trình Java Swing và kết nối SQL Server.

Phạm vi thực hiện: Bài 2.1 đến 2.5.

