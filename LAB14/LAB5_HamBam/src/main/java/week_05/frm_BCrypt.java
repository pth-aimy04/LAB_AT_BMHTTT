package week_05;

import java.awt.Color;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;

public class frm_BCrypt extends JFrame {

    JTextField txt_user;
    JPasswordField txt_password;
    JButton btn_hash, btn_verify, btn_register, btn_login;
    JTextArea txt_hash;
    JLabel lbl_result, lbl_status;

    public frm_BCrypt() {
        initComponents();
        setLocationRelativeTo(null);
    }

    private void initComponents() {
        setTitle("BCrypt Password");
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setLayout(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(6, 10, 6, 10);
        c.fill = GridBagConstraints.HORIZONTAL;
        c.gridx = 0; c.gridy = 0; c.gridwidth = 3;
        JLabel title = new JLabel("BĂM MẬT KHẨU BẰNG BCRYPT");
        title.setFont(new Font("Segoe UI", Font.BOLD, 18));
        add(title, c);
        c.gridwidth = 1; c.gridy = 1;
        add(new JLabel("Username:"), c);
        c.gridx = 1;
        txt_user = new JTextField("sinhvien01", 20);
        add(txt_user, c);
        c.gridx = 0; c.gridy = 2;
        add(new JLabel("Password:"), c);
        c.gridx = 1;
        txt_password = new JPasswordField(20);
        add(txt_password, c);
        c.gridx = 2;
        add(new JLabel("(ít nhất 8 ký tự)"), c);
        c.gridx = 0; c.gridy = 3;
        btn_hash = new JButton("Hash Password");
        add(btn_hash, c);
        c.gridx = 1;
        btn_verify = new JButton("Verify Password");
        add(btn_verify, c);
        c.gridx = 0; c.gridy = 4;
        add(new JLabel("BCrypt hash:"), c);
        c.gridx = 1; c.gridwidth = 2;
        txt_hash = new JTextArea(2, 40);
        txt_hash.setLineWrap(true);
        txt_hash.setEditable(false);
        txt_hash.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        add(new JScrollPane(txt_hash), c);
        c.gridx = 0; c.gridy = 5; c.gridwidth = 1;
        btn_register = new JButton("Register SQL");
        add(btn_register, c);
        c.gridx = 1;
        btn_login = new JButton("Login SQL");
        add(btn_login, c);
        c.gridx = 0; c.gridy = 6;
        add(new JLabel("Kết quả:"), c);
        c.gridx = 1; c.gridwidth = 2;
        lbl_result = new JLabel("");
        lbl_result.setFont(new Font("Segoe UI", Font.BOLD, 20));
        add(lbl_result, c);
        c.gridx = 0; c.gridy = 7; c.gridwidth = 3;
        lbl_status = new JLabel("Nhập mật khẩu rồi bấm Hash Password.");
        add(lbl_status, c);
        btn_hash.addActionListener(e -> btn_hashActionPerformed());
        btn_verify.addActionListener(e -> btn_verifyActionPerformed());
        btn_register.addActionListener(e -> btn_registerActionPerformed());
        btn_login.addActionListener(e -> btn_loginActionPerformed());
        pack();
    }

    void btn_hashActionPerformed() {
        String password = new String(txt_password.getPassword());
        try {
            long start = System.currentTimeMillis();
            String hash = BCryptUtil.hash(password);
            txt_hash.setText(hash);
            lbl_result.setText("");
            lbl_status.setText("Băm mất " + (System.currentTimeMillis() - start) + " ms. Bấm lại: chuỗi khác (salt mới).");
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Mật khẩu không hợp lệ", JOptionPane.ERROR_MESSAGE);
        }
    }

    void btn_verifyActionPerformed() {
        String password = new String(txt_password.getPassword());
        try {
            boolean ok = BCryptUtil.verify(password, txt_hash.getText().trim());
            lbl_result.setText(ok ? "ĐÚNG mật khẩu" : "SAI mật khẩu");
            lbl_result.setForeground(ok ? new Color(0, 128, 0) : Color.RED);
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }

    void btn_registerActionPerformed() {
        String password = new String(txt_password.getPassword());
        try {
            UserDao.register(txt_user.getText(), password);
            lbl_result.setText("");
            lbl_status.setText("Đăng ký thành công (SQL Server chỉ lưu chuỗi BCrypt).");
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
        } catch (java.sql.SQLException ex) {
            JOptionPane.showMessageDialog(this, "Lỗi SQL Server: " + ex.getMessage(), "Lỗi SQL Server", JOptionPane.ERROR_MESSAGE);
        }
    }

    void btn_loginActionPerformed() {
        String password = new String(txt_password.getPassword());
        try {
            boolean ok = UserDao.login(txt_user.getText(), password);
            lbl_result.setText(ok ? "ĐĂNG NHẬP THÀNH CÔNG" : "SAI USERNAME/MẬT KHẨU");
            lbl_result.setForeground(ok ? new Color(0, 128, 0) : Color.RED);
        } catch (java.sql.SQLException ex) {
            JOptionPane.showMessageDialog(this, "Lỗi SQL Server: " + ex.getMessage(), "Lỗi SQL Server", JOptionPane.ERROR_MESSAGE);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new frm_BCrypt().setVisible(true));
    }
}
