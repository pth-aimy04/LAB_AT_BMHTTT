package week_05;

import java.awt.AWTException;
import java.awt.Rectangle;
import java.awt.Robot;
import java.awt.Toolkit;
import java.awt.event.KeyEvent;
import java.awt.image.BufferedImage;
import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import javax.imageio.ImageIO;
import javax.swing.JFrame;
import javax.swing.SwingUtilities;

/**
 * Chụp màn hình từng form Lab 5 dưới Xvfb (1280x720) bằng java.awt.Robot.
 * Cách chạy: xvfb-run -a -s "-screen 0 1280x720x24" java -cp ... week_05.ScreenshotDemo &lt;thu-muc-dich&gt;
 * Mỗi ảnh là cửa sổ form thật đang hiển thị; form được đóng sau mỗi lần chụp.
 */
public class ScreenshotDemo {

    private static Robot robot;
    private static Path outDir;

    public static void main(String[] args) throws Exception {
        outDir = Path.of(args.length > 0 ? args[0] : "screenshots");
        Files.createDirectories(outDir);
        robot = new Robot();
        robot.setAutoDelay(50);

        // 1. Menu
        JFrame menu = show(new frm_Menu());
        shot("menu.png");
        close(menu);

        // 2. MD5 "abc"
        frm_MD5 md5 = show(new frm_MD5());
        runOnEdt(() -> md5.txt_plaintext.setText("abc"));
        click(md5.btn_md5);
        shot("md5_abc.png");
        close(md5);

        // 3. SHA "abc"
        frm_SHA sha = show(new frm_SHA());
        runOnEdt(() -> sha.txt_plaintext.setText("abc"));
        click(sha.btn_sha);
        shot("sha_abc.png");
        close(sha);

        // 4-5. FileHash MATCH rồi MISMATCH (bản sao hopdong trong thư mục đích)
        Path hopdong = outDir.resolve("hopdong.txt");
        Path orig = Path.of("data", "hopdong.txt");
        if (!Files.exists(orig)) {
            orig = Path.of("LAB5_HamBam", "data", "hopdong.txt");
        }
        Files.copy(orig, hopdong, java.nio.file.StandardCopyOption.REPLACE_EXISTING);
        frm_FileHash fh = show(new frm_FileHash());
        runOnEdt(() -> fh.txt_path.setText(hopdong.toAbsolutePath().toString()));
        click(fh.btn_hash);
        click(fh.btn_save);
        click(fh.btn_verify);
        shot("filehash_match.png");
        String content = Files.readString(hopdong, StandardCharsets.UTF_8);
        Files.writeString(hopdong, content.replace("10.000.000", "90.000.000"), StandardCharsets.UTF_8);
        click(fh.btn_verify);
        shot("filehash_mismatch.png");
        Files.writeString(hopdong, content, StandardCharsets.UTF_8);
        close(fh);

        // 6. SSL generate
        frm_SSL ssl = show(new frm_SSL());
        click(ssl.btn_generate);
        Thread.sleep(1500); // chờ sinh khóa RSA 2048
        shot("ssl.png");
        close(ssl);

        // 7-8. BCrypt đúng rồi sai
        frm_BCrypt bc = show(new frm_BCrypt());
        runOnEdt(() -> bc.txt_password.setText("MatKhau@123"));
        click(bc.btn_hash);
        Thread.sleep(600);
        click(bc.btn_verify);
        shot("bcrypt_dung.png");
        runOnEdt(() -> bc.txt_password.setText("MatKhau@124"));
        click(bc.btn_verify);
        shot("bcrypt_sai.png");
        close(bc);

        // 9. Kết nối SQL (điền mật khẩu lab, bấm Test -> sẽ thất bại vì không có SQL Server;
        // hộp thoại lỗi hiện lên, đóng nó đi rồi mới chụp để thấy đủ form + dòng trạng thái
        // "Kết nối thất bại" — hộp thoại JOptionPane quá rộng, che mất trường Server)
        frm_KetNoiSQL sql = show(new frm_KetNoiSQL());
        runOnEdt(() -> sql.txt_password.setText("LabUser@2026"));
        clickLater(sql.btn_test);
        Thread.sleep(1500);
        dismissDialog();
        // Dòng trạng thái lỗi rất dài làm nội dung tràn khỏi khung đã pack sẵn
        // (tiêu đề + hàng Server bị đẩy khỏi khung hình): giới hạn chiều rộng
        // của nhãn trạng thái rồi pack lại + căn giữa rồi mới chụp.
        runOnEdt(() -> {
            String t = sql.lbl_status.getText().replaceAll("(?i)^<html>|</html>$", "");
            sql.lbl_status.setText("<html><div style='width:430px'>" + t + "</div></html>");
            sql.pack();
            sql.setLocationRelativeTo(null);
        });
        Thread.sleep(400);
        shot("ketnoi_sql.png");
        close(sql);

        System.out.println("ScreenshotDemo xong. Anh da luu vao: " + outDir.toAbsolutePath());
    }

    private static <T extends JFrame> T show(T frame) throws Exception {
        runOnEdt(() -> frame.setVisible(true));
        Thread.sleep(800);
        return frame;
    }

    private static void close(JFrame frame) throws Exception {
        dismissDialog();
        runOnEdt(frame::dispose);
        Thread.sleep(400);
    }

    /** Bấm nút trên EDT nhưng không chờ (để hộp thoại modal không kẹt luồng chính). */
    private static void clickLater(javax.swing.JButton btn) {
        SwingUtilities.invokeLater(btn::doClick);
    }

    private static void click(javax.swing.JButton btn) throws Exception {
        runOnEdt(btn::doClick);
        Thread.sleep(800);
    }

    private static void runOnEdt(Runnable r) throws Exception {
        SwingUtilities.invokeAndWait(r);
    }

    private static void shot(String name) throws Exception {
        Thread.sleep(800);
        Rectangle screen = new Rectangle(Toolkit.getDefaultToolkit().getScreenSize());
        BufferedImage img = robot.createScreenCapture(screen);
        File f = outDir.resolve(name).toFile();
        ImageIO.write(img, "png", f);
        System.out.println("Da chup: " + f.getAbsolutePath() + " (" + img.getWidth() + "x" + img.getHeight() + ")");
    }

    /** Đóng hộp thoại JOptionPane nếu đang mở (nhấn Enter = nút OK mặc định). */
    private static void dismissDialog() throws Exception {
        Thread.sleep(300);
        robot.keyPress(KeyEvent.VK_ENTER);
        robot.keyRelease(KeyEvent.VK_ENTER);
        Thread.sleep(400);
    }
}
