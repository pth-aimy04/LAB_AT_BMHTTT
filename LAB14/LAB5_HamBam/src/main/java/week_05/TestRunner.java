package week_05;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.cert.X509Certificate;
import java.util.ArrayList;
import java.util.List;

/**
 * Kiểm chứng CLI (không cần GUI) cho Lab 5. Chạy:
 *   mvn exec:java -Dexec.mainClass=week_05.TestRunner
 * In PASS/FAIL từng mục ra stdout và ghi thêm vào test-results.txt trong thư mục chạy.
 * Sinh viên: Phan Thị Ái My, MSSV 1150080106, Lớp 11CNPM2.
 */
public class TestRunner {

    private static final List<String> LINES = new ArrayList<>();
    private static int passed = 0;
    private static int failed = 0;

    private static void check(String name, boolean ok, String detail) {
        String line = (ok ? "PASS" : "FAIL") + " - " + name + (detail == null ? "" : " : " + detail);
        LINES.add(line);
        System.out.println(line);
        if (ok) {
            passed++;
        } else {
            failed++;
        }
    }

    public static void main(String[] args) throws Exception {
        System.out.println("=== LAB 5 TestRunner - Phan Thi Ai My, MSSV 1150080106, Lop 11CNPM2 ===");
        LINES.add("=== LAB 5 TestRunner - Phan Thi Ai My, MSSV 1150080106, Lop 11CNPM2 ===");

        // --- MD5 ---
        String md5abc = MD5Util.md5("abc");
        check("MD5(abc)", "900150983cd24fb0d6963f7d28e17f72".equals(md5abc), md5abc);
        String md5empty = MD5Util.md5("");
        check("MD5(\"\")", "d41d8cd98f00b204e9800998ecf8427e".equals(md5empty), md5empty);

        // --- SHA ---
        String sha1abc = SHAUtil.sha1("abc");
        check("SHA-1(abc)", "a9993e364706816aba3e25717850c26c9cd0d89d".equals(sha1abc), sha1abc);
        String sha256abc = SHAUtil.sha256("abc");
        check("SHA-256(abc)", "ba7816bf8f01cfea414140de5dae2223b00361a396177a9cb410ff61f20015ad".equals(sha256abc), sha256abc);
        String sha512abc = SHAUtil.sha512("abc");
        check("SHA-512(abc) bat dau ddaf35a193617aba, dai 128",
                sha512abc.startsWith("ddaf35a193617aba") && sha512abc.length() == 128, sha512abc);
        String sha256abd = SHAUtil.sha256("abd");
        check("SHA-256(abd) khac hoan toan SHA-256(abc)", !sha256abd.equals(sha256abc),
                "abc=" + sha256abc + " abd=" + sha256abd);

        // --- FileHash (dùng bản sao tạm để không làm hỏng data/hopdong.txt) ---
        Path orig = Path.of("data", "hopdong.txt");
        if (!Files.exists(orig)) {
            orig = Path.of("LAB5_HamBam", "data", "hopdong.txt");
        }
        Path tmpDir = Files.createTempDirectory("lab5-filehash-");
        Path hopdong = tmpDir.resolve("hopdong.txt");
        Files.copy(orig, hopdong);
        String fileHash = FileHashUtil.sha256(hopdong);
        check("FileHash SHA-256(hopdong.txt) dai 64", fileHash.length() == 64, fileHash);
        FileHashUtil.saveHash(hopdong);
        check("FileHash verify MATCH (nguyen ven)", FileHashUtil.verify(hopdong), "MATCH");
        String content = Files.readString(hopdong, StandardCharsets.UTF_8);
        Files.writeString(hopdong, content.replace("10.000.000", "90.000.000"), StandardCharsets.UTF_8);
        check("FileHash verify MISMATCH sau khi sua 10.000.000 -> 90.000.000", !FileHashUtil.verify(hopdong), "MISMATCH");
        Files.writeString(hopdong, content, StandardCharsets.UTF_8);
        check("FileHash verify MATCH sau khi sua lai", FileHashUtil.verify(hopdong), "MATCH");

        // --- X.509 ---
        X509Certificate cert = SSLUtil.generate("lab5.local", "Truong Dai hoc", "Khoa CNTT",
                "Ho Chi Minh", "Ho Chi Minh", "VN");
        boolean sigOk = false;
        try {
            cert.verify(cert.getPublicKey());
            sigOk = true;
        } catch (Exception ex) {
            sigOk = false;
        }
        check("X.509 generate + verify chu ky (self-signed)", sigOk,
                "Subject=" + cert.getSubjectX500Principal().getName() + " SigAlg=" + cert.getSigAlgName());
        check("X.509 SigAlg SHA256withRSA, khoa RSA 2048",
                "SHA256withRSA".equals(cert.getSigAlgName())
                        && "RSA".equals(cert.getPublicKey().getAlgorithm()),
                cert.getSigAlgName() + " / " + cert.getPublicKey().getAlgorithm());
        String pem = SSLUtil.toPem(cert);
        Path pemPath = Path.of("lab5_certificate.pem.txt");
        Files.writeString(pemPath, pem, StandardCharsets.UTF_8);
        check("X.509 luu lab5_certificate.pem.txt", Files.exists(pemPath) && pem.startsWith("-----BEGIN CERTIFICATE-----"),
                pemPath.toAbsolutePath().toString());
        String fp = SSLUtil.fingerprint(cert);
        check("X.509 SHA-256 fingerprint dai 64", fp.length() == 64, fp);
        check("HistoryDao.tryInsertCertificate khi chua ket noi",
                "(Chưa kết nối SQL Server - chưa lưu lịch sử)".equals(HistoryDao.tryInsertCertificate(cert)),
                HistoryDao.tryInsertCertificate(cert));
        check("HistoryDao.tryInsertDigest khi chua ket noi",
                "(Chưa kết nối SQL Server - chưa lưu lịch sử)".equals(HistoryDao.tryInsertDigest("MD5", "TEXT", null, md5abc)),
                HistoryDao.tryInsertDigest("MD5", "TEXT", null, md5abc));

        // --- BCrypt ---
        String h1 = BCryptUtil.hash("MatKhau@123");
        String h2 = BCryptUtil.hash("MatKhau@123");
        check("BCrypt hash 2 lan khac nhau, deu $2a$12$, dai 60",
                !h1.equals(h2) && h1.startsWith("$2a$12$") && h1.length() == 60
                        && h2.startsWith("$2a$12$") && h2.length() == 60, h1 + " | " + h2);
        check("BCrypt verify dung = true", BCryptUtil.verify("MatKhau@123", h1), "true");
        check("BCrypt verify sai = false", !BCryptUtil.verify("MatKhau@124", h1), "false");
        boolean shortRejected = false;
        try {
            BCryptUtil.hash("123");
        } catch (IllegalArgumentException ex) {
            shortRejected = true;
        }
        check("BCrypt mat khau <8 ky tu bi tu choi", shortRejected, "IllegalArgumentException");

        // --- DbConfig chua ket noi ---
        check("DbConfig.isReady() = false khi chua ket noi", !DbConfig.isReady(), "false");

        String summary = "=== Ket qua: " + passed + " PASS, " + failed + " FAIL ===\n"
                + (failed == 0 ? "ALL TESTS PASSED" : "SOME TESTS FAILED");
        System.out.println(summary);
        LINES.add(summary);
        try {
            Files.writeString(Path.of("test-results.txt"), String.join(System.lineSeparator(), LINES)
                    + System.lineSeparator(), StandardCharsets.UTF_8);
        } catch (IOException ex) {
            System.out.println("Khong ghi duoc test-results.txt: " + ex.getMessage());
        }
        if (failed > 0) {
            System.exit(1);
        }
    }
}
