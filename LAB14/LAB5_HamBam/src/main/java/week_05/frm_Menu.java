package week_05;

import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.SwingUtilities;

/** LAB 5 - Hàm băm, chứng chỉ số, BCrypt. Sinh viên: Phan Thị Ái My, MSSV 1150080106, Lớp 11CNPM2. */
public class frm_Menu extends JFrame {

    JButton btn_md5, btn_sha, btn_file, btn_ssl, btn_bcrypt, btn_sql, btn_history;

    public frm_Menu() {
        initComponents();
        setLocationRelativeTo(null);
    }

    private void initComponents() {
        setTitle("LAB 5 - Hàm băm");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(6, 10, 6, 10);
        c.fill = GridBagConstraints.HORIZONTAL;
        c.gridx = 0; c.gridy = 0;
        JLabel title = new JLabel("LAB 5 - HÀM BĂM, CHỨNG CHỈ SỐ, BCRYPT");
        title.setFont(new Font("Segoe UI", Font.BOLD, 20));
        add(title, c);
        c.gridy = 1;
        add(new JLabel("Chọn bài để mở form tương ứng:"), c);

        btn_md5 = new JButton("5.1 MD5");
        btn_sha = new JButton("5.2 SHA");
        btn_file = new JButton("5.3 File Hash");
        btn_ssl = new JButton("5.4 Chứng chỉ X.509");
        btn_bcrypt = new JButton("5.5 BCrypt");
        btn_sql = new JButton("Kết nối SQL Server");
        btn_history = new JButton("Xem lịch sử băm");
        JButton[] buttons = {btn_md5, btn_sha, btn_file, btn_ssl, btn_bcrypt, btn_sql, btn_history};
        for (int i = 0; i < buttons.length; i++) {
            c.gridy = 2 + i;
            add(buttons[i], c);
        }
        btn_md5.addActionListener(e -> new frm_MD5().setVisible(true));
        btn_sha.addActionListener(e -> new frm_SHA().setVisible(true));
        btn_file.addActionListener(e -> new frm_FileHash().setVisible(true));
        btn_ssl.addActionListener(e -> new frm_SSL().setVisible(true));
        btn_bcrypt.addActionListener(e -> new frm_BCrypt().setVisible(true));
        btn_sql.addActionListener(e -> new frm_KetNoiSQL().setVisible(true));
        btn_history.addActionListener(e -> new frm_LichSu().setVisible(true));
        pack();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new frm_Menu().setVisible(true));
    }
}
