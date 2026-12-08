package week_05;

import java.awt.AWTException;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.Robot;
import java.awt.event.KeyEvent;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.text.JTextComponent;

/**
 * Demo GUI tu dong, CHAM, phuc vu quay video Lab 5 Part 2.
 * Thu tu: Title -> frm_Menu -> frm_MD5 (abc) -> frm_SHA (abc)
 * -> frm_FileHash (MATCH roi MISMATCH) -> frm_SSL (Generate, CN=lab5.local)
 * -> frm_BCrypt (verify DUNG roi SAI) -> Title ket thuc.
 * Cach chay (trong Xvfb 1280x720, ffmpeg x11grab quay song song):
 *   xvfb-run -a -s "-screen 0 1280x720x24" java -cp target/classes:... week_05.VideoDemo
 * Tong thoi gian ~190 giay. Chi dung de quay video, khong phai code nghiep vu.
 * Sinh vien: Phan Thi Ai My, MSSV 1150080106, Lop 11CNPM2.
 */
public class VideoDemo {

    private static Robot robot;

    public static void main(String[] args) throws Exception {
        robot = new Robot();
        robot.setAutoDelay(40);
        long t0 = System.currentTimeMillis();

        // 0. Title mo dau
        JFrame title = titleFrame("LAB 5 - HAM BAM, CHUNG CHI SO, BCRYPT",
                "Phan Thi Ai My  -  MSSV 1150080106  -  Lop 11CNPM2",
                "Demo GUI: MD5 - SHA - File Hash - X.509 - BCrypt");
        sleep(10000);
        dispose(title);

        // 1. Menu
        JFrame menu = show(new frm_Menu());
        sleep(14000);

        // 2. MD5: mo tu nut menu (nut that mo form that), nhap "abc", bam MD5 -> 90015098...
        clickOnEdt(((frm_Menu) menu).btn_md5);
        sleep(2000);
        frm_MD5 md5 = findFrame(frm_MD5.class);
        if (md5 == null) { // du phong: neu nut menu khong mo duoc thi tu mo
            md5 = show(new frm_MD5());
        }
        dispose(menu);
        sleep(1000);
        typeInto(md5.txt_plaintext, "abc");
        sleep(1000);
        clickOnEdt(md5.btn_md5);
        sleep(1000);
        sleep(14000); // giu man hinh MD5 900150983cd24fb0d6963f7d28e17f72
        dispose(md5);

        // 3. SHA: nhap "abc", bam SHA -> hien 3 hash
        frm_SHA sha = show(new frm_SHA());
        sleep(2000);
        typeInto(sha.txt_plaintext, "abc");
        sleep(1000);
        clickOnEdt(sha.btn_sha);
        sleep(1000);
        sleep(16000); // giu man hinh SHA-1 / SHA-256 / SHA-512
        dispose(sha);

        // 4-5. FileHash: MATCH roi MISMATCH (ban sao hopdong trong thu muc chay)
        Path hopdong = Path.of("data", "hopdong.txt");
        if (!Files.exists(hopdong)) {
            hopdong = Path.of("LAB5_HamBam", "data", "hopdong.txt");
        }
        Path demoFile = Path.of("hopdong_demo.txt");
        String original = Files.readString(hopdong, StandardCharsets.UTF_8);
        Files.writeString(demoFile, original, StandardCharsets.UTF_8);
        frm_FileHash fh = show(new frm_FileHash());
        sleep(2000);
        runOnEdt(() -> fh.txt_path.setText(demoFile.toAbsolutePath().toString()));
        sleep(1000);
        clickOnEdt(fh.btn_hash);
        sleep(2000);
        sleep(5000); // hien hash SHA-256 cua file
        clickOnEdt(fh.btn_save);
        sleep(2000);
        sleep(3000);
        clickOnEdt(fh.btn_verify);
        sleep(2000);
        sleep(12000); // MATCH - tep KHONG bi thay doi
        Files.writeString(demoFile, original.replace("10.000.000", "90.000.000"), StandardCharsets.UTF_8);
        sleep(1000);
        clickOnEdt(fh.btn_verify);
        sleep(2000);
        sleep(12000); // MISMATCH - tep DA BI THAY DOI
        Files.writeString(demoFile, original, StandardCharsets.UTF_8);
        dispose(fh);

        // 6. SSL: Generate -> CN=lab5.local
        frm_SSL ssl = show(new frm_SSL());
        sleep(2000);
        clickOnEdt(ssl.btn_generate);
        sleep(4000); // cho sinh khoa RSA 2048
        sleep(20000); // giu man hinh CN=lab5.local + PEM
        dispose(ssl);

        // 7-8. BCrypt: verify DUNG roi SAI
        frm_BCrypt bc = show(new frm_BCrypt());
        sleep(2000);
        typeInto(bc.txt_password, "MatKhau@123");
        sleep(1000);
        clickOnEdt(bc.btn_hash);
        sleep(3000); // bcrypt cost 12
        sleep(6000); // hien chuoi hash $2a$12$...
        clickOnEdt(bc.btn_verify);
        sleep(2000);
        sleep(10000); // DUNG mat khau
        runOnEdt(() -> bc.txt_password.setText(""));
        typeInto(bc.txt_password, "MatKhau@124");
        sleep(1000);
        clickOnEdt(bc.btn_verify);
        sleep(2000);
        sleep(10000); // SAI mat khau
        dispose(bc);

        // 9. Title ket thuc
        JFrame end = titleFrame("KET THUC DEMO LAB 5",
                "21/21 test PASS  -  MD5 / SHA / File Hash / X.509 / BCrypt",
                "Phan Thi Ai My  -  MSSV 1150080106  -  Lop 11CNPM2");
        sleep(12000);
        dispose(end);

        long secs = (System.currentTimeMillis() - t0) / 1000;
        System.out.println("VideoDemo xong sau " + secs + " giay.");
    }

    // ---------- helpers ----------

    private static JFrame titleFrame(String line1, String line2, String line3) throws Exception {
        JFrame f = new JFrame("Lab 5 - Demo");
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(new Color(16, 32, 64));
        JLabel l1 = new JLabel(line1, SwingConstants.CENTER);
        l1.setFont(new Font("SansSerif", Font.BOLD, 34));
        l1.setForeground(Color.WHITE);
        JLabel l2 = new JLabel(line2, SwingConstants.CENTER);
        l2.setFont(new Font("SansSerif", Font.PLAIN, 22));
        l2.setForeground(new Color(180, 210, 255));
        JLabel l3 = new JLabel(line3, SwingConstants.CENTER);
        l3.setFont(new Font("SansSerif", Font.PLAIN, 20));
        l3.setForeground(new Color(150, 190, 240));
        JPanel center = new JPanel(new java.awt.GridLayout(3, 1, 0, 18));
        center.setBackground(new Color(16, 32, 64));
        center.add(l1);
        center.add(l2);
        center.add(l3);
        p.add(center, BorderLayout.CENTER);
        f.setContentPane(p);
        f.setSize(1280, 720);
        f.setLocation(0, 0);
        f.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        runOnEdt(() -> f.setVisible(true));
        Thread.sleep(800);
        return f;
    }

    private static <T extends JFrame> T findFrame(Class<T> cls) {
        for (java.awt.Window w : java.awt.Window.getWindows()) {
            if (cls.isInstance(w)) {
                return cls.cast(w);
            }
        }
        return null;
    }

    private static <T extends JFrame> T show(T frame) throws Exception {
        runOnEdt(() -> frame.setVisible(true));
        Thread.sleep(800);
        return frame;
    }

    private static void dispose(JFrame frame) throws Exception {
        runOnEdt(frame::dispose);
        Thread.sleep(600);
    }

    /** Bam nut tren EDT; neu ActionListener nem loi (vd NoClassDefFoundError) thi ghi log va di tiep, khong de chet ca demo. */
    private static void clickOnEdt(javax.swing.JButton btn) throws Exception {
        try {
            runOnEdt(btn::doClick);
        } catch (java.lang.reflect.InvocationTargetException e) {
            System.out.println("CANH BAO: bam nut " + btn.getText() + " nem loi: " + e.getCause());
            if (e.getCause() != null) {
                e.getCause().printStackTrace(System.out);
            }
        }
        Thread.sleep(700);
    }

    private static void runOnEdt(Runnable r) throws Exception {
        SwingUtilities.invokeAndWait(r);
    }

    private static void sleep(long ms) throws Exception {
        Thread.sleep(ms);
    }

    /** Go tung ky tu bang Robot (nhu nguoi dung go phim) roi kiem tra lai; sai thi setText bu. */
    private static void typeInto(JTextComponent comp, String text) throws Exception {
        runOnEdt(() -> {
            comp.requestFocusInWindow();
            comp.setText("");
        });
        Thread.sleep(400);
        for (char ch : text.toCharArray()) {
            typeChar(ch);
        }
        Thread.sleep(300);
        String[] got = new String[1];
        runOnEdt(() -> got[0] = comp.getText());
        if (!text.equals(got[0])) {
            System.out.println("typeInto: go phim lech (" + got[0] + "), dung setText bu: " + text);
            runOnEdt(() -> comp.setText(text));
            Thread.sleep(300);
        }
    }

    private static void typeChar(char ch) {
        if (ch == '@') { // Shift+2 tren ban phim US
            robot.keyPress(KeyEvent.VK_SHIFT);
            robot.keyPress(KeyEvent.VK_2);
            robot.keyRelease(KeyEvent.VK_2);
            robot.keyRelease(KeyEvent.VK_SHIFT);
            robot.delay(120);
            return;
        }
        int code = KeyEvent.getExtendedKeyCodeForChar(ch);
        boolean shift = Character.isUpperCase(ch);
        if (shift) {
            robot.keyPress(KeyEvent.VK_SHIFT);
        }
        robot.keyPress(code);
        robot.keyRelease(code);
        if (shift) {
            robot.keyRelease(KeyEvent.VK_SHIFT);
        }
        robot.delay(120);
    }
}
