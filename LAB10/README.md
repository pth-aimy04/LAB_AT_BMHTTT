

# LAB 1 - MÃ HÓA ĐỐI XỨNG CỔ ĐIỂN

## Thông tin sinh viên

- **Họ tên:** Phan Thị Ái My
- **MSSV:** 1150080106
- **Lớp:** 11CNPM2
- **YouTube:** [Phan Thị Ái My](https://www.youtube.com/@phanthiaimy7753)

## Công nghệ sử dụng

- Java 17, Java Swing
- Visual Studio Code
- Apache Maven
- SQL Server 2022, JDBC

## Kết quả thực hành

| Thuật toán | Plaintext | Key | Ciphertext |
|---|---|---|---|
| Caesar | HELLO | 3 | KHOOR |
| Vigenère | HELLO | KEY | RIJVS |
| Rail Fence | HELLO WORLD | 3 | HOREL OLLWD |
| Playfair | HELLOWORLD | KEYWORD | GYIZSCOKCFBU |
| Transposition | BAOMAT | 2,3,1 | AAOTBM |
| Autokey | HELLO | KEY | RIJSS |

## Bài nâng cao

### Nâng cao 01
- Tổng hợp 6 thuật toán trên cùng một giao diện.
- Kết nối SQL Server thông qua JDBC.
- Lưu và hiển thị lịch sử mã hóa, giải mã.

### Nâng cao 02
- Brute Force Caesar: KHOOR → HELLO (k = 3).
- Frequency Analysis: H và W xuất hiện nhiều nhất (21,7%).
- Known Plaintext Vigenère: suy ra dòng khóa KEYKE.

## Chạy chương trình

```bash
mvn clean compile exec:java
```

## Kết luận

Bài thực hành giúp hiểu rõ nguyên lý mã hóa, giải mã
và những hạn chế bảo mật của các thuật toán cổ điển,
đồng thời rèn luyện kỹ năng lập trình Java Swing
và kết nối cơ sở dữ liệu SQL Server.
