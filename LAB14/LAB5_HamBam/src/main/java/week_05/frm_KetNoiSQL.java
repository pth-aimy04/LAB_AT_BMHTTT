package week_05;

import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;

public class frm_KetNoiSQL extends JFrame {

    JTextField txt_server, txt_port, txt_database, txt_user;
    JPasswordField txt_password;
    JButton btn_test, btn_history;
    JLabel lbl_status;

    public frm_KetNoiSQL() {
        initComponents();
        setLocationRelativeTo(null);
    }

    private void initComponents() {
        setTitle("Kết nối Microsoft SQL Server");
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setLayout(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(6, 10, 6, 10);
        c.fill = GridBagConstraints.HORIZONTAL;
        c.gridx = 0; c.gridy = 0; c.gridwidth = 2;
        JLabel title = new JLabel("KẾT NỐI MICROSOFT SQL SERVER");
        title.setFont(new Font("Segoe UI", Font.BOLD, 18));
        add(title, c);
        c.gridwidth = 1;
        txt_server = addField(c, 1, "Server:", "127.0.0.1");
        txt_port = addField(c, 2, "Port:", "14333");
        txt_database = addField(c, 3, "Database:", "LAB5_HamBam");
        txt_user = addField(c, 4, "User:", "lab5_user");
        c.gridx = 0; c.gridy = 5;
        add(new JLabel("Password:"), c);
        c.gridx = 1;
        txt_password = new JPasswordField(25);
        add(txt_password, c);
        c.gridx = 0; c.gridy = 6;
        btn_test = new JButton("Test Connection");
        add(btn_test, c);
        c.gridx = 1;
        btn_history = new JButton("Xem lịch sử");
        add(btn_history, c);
        c.gridx = 0; c.gridy = 7; c.gridwidth = 2;
        lbl_status = new JLabel("Chưa kết nối.");
        add(lbl_status, c);
        btn_test.addActionListener(e -> btn_testActionPerformed());
        btn_history.addActionListener(e -> new frm_LichSu().setVisible(true));
        pack();
    }

    private JTextField addField(GridBagConstraints c, int row, String label, String value) {
        c.gridx = 0; c.gridy = row;
        add(new JLabel(label), c);
        c.gridx = 1;
        JTextField tf = new JTextField(value, 25);
        add(tf, c);
        return tf;
    }

    void btn_testActionPerformed() {
        try {
            int port = Integer.parseInt(txt_port.getText().trim());
            DbConfig.set(txt_server.getText().trim(), port, txt_database.getText().trim(),
                    txt_user.getText().trim(), txt_password.getPassword());
            lbl_status.setText("<html>" + DbConfig.test() + "</html>");
        } catch (Exception ex) {
            DbConfig.clear();
            lbl_status.setText("<html>Kết nối thất bại: " + ex.getMessage() + "</html>");
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Không kết nối được SQL Server", JOptionPane.ERROR_MESSAGE);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new frm_KetNoiSQL().setVisible(true));
    }
}
