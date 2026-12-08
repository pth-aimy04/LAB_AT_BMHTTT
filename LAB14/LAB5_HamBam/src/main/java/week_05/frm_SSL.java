package week_05;

import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.security.cert.X509Certificate;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;

public class frm_SSL extends JFrame {

    JTextField txt_cn, txt_o, txt_ou, txt_l, txt_st, txt_c;
    JButton btn_generate, btn_save;
    JTextArea txt_info, txt_certificate;
    JLabel lbl_status;
    X509Certificate certificate;

    public frm_SSL() {
        initComponents();
        setLocationRelativeTo(null);
    }

    private void initComponents() {
        setTitle("X.509 Certificate");
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setLayout(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(5, 10, 5, 10);
        c.fill = GridBagConstraints.HORIZONTAL;
        c.gridx = 0; c.gridy = 0; c.gridwidth = 4;
        JLabel title = new JLabel("CHỨNG CHỈ X.509 TỰ KÝ (RSA 2048 + SHA256withRSA)");
        title.setFont(new Font("Segoe UI", Font.BOLD, 18));
        add(title, c);
        c.gridwidth = 1;
        txt_cn = addField(c, 1, 0, "CN (tên miền):", "lab5.local");
        txt_o = addField(c, 1, 2, "O (tổ chức):", "Truong Dai hoc");
        txt_ou = addField(c, 2, 0, "OU (đơn vị):", "Khoa CNTT");
        txt_l = addField(c, 2, 2, "L (thành phố):", "Ho Chi Minh");
        txt_st = addField(c, 3, 0, "ST (tỉnh):", "Ho Chi Minh");
        txt_c = addField(c, 3, 2, "C (quốc gia):", "VN");
        c.gridx = 0; c.gridy = 4; c.gridwidth = 2;
        btn_generate = new JButton("Generate Certificate");
        add(btn_generate, c);
        c.gridx = 2;
        btn_save = new JButton("Save Certificate");
        add(btn_save, c);
        c.gridx = 0; c.gridy = 5; c.gridwidth = 4;
        add(new JLabel("Thông tin:"), c);
        c.gridy = 6;
        txt_info = new JTextArea(6, 50);
        txt_info.setLineWrap(true);
        txt_info.setEditable(false);
        add(new JScrollPane(txt_info), c);
        c.gridy = 7;
        add(new JLabel("PEM:"), c);
        c.gridy = 8;
        txt_certificate = new JTextArea(8, 50);
        txt_certificate.setEditable(false);
        txt_certificate.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 11));
        add(new JScrollPane(txt_certificate), c);
        c.gridy = 9;
        lbl_status = new JLabel("Nhập thông tin rồi bấm Generate Certificate.");
        add(lbl_status, c);
        btn_generate.addActionListener(e -> btn_generateActionPerformed());
        btn_save.addActionListener(e -> btn_saveActionPerformed());
        pack();
    }

    private JTextField addField(GridBagConstraints c, int row, int col, String label, String value) {
        c.gridx = col; c.gridy = row;
        add(new JLabel(label), c);
        c.gridx = col + 1;
        JTextField tf = new JTextField(value, 18);
        add(tf, c);
        return tf;
    }

    void btn_generateActionPerformed() {
        try {
            certificate = SSLUtil.generate(txt_cn.getText(), txt_o.getText(), txt_ou.getText(),
                    txt_l.getText(), txt_st.getText(), txt_c.getText());
            txt_info.setText(SSLUtil.describe(certificate));
            txt_info.setCaretPosition(0);
            txt_certificate.setText(SSLUtil.toPem(certificate));
            txt_certificate.setCaretPosition(0);
            lbl_status.setText("<html>Đã tạo chứng chỉ. " + HistoryDao.tryInsertCertificate(certificate) + "</html>");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Không tạo được chứng chỉ: " + ex.getMessage(),
                    "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }

    void btn_saveActionPerformed() {
        if (certificate == null) {
            JOptionPane.showMessageDialog(this, "Hãy Generate Certificate trước.");
            return;
        }
        String path = FileTextIO.saveString(this, txt_certificate.getText(), "lab5_certificate.pem.txt");
        if (path != null) {
            lbl_status.setText("<html>Đã lưu chứng chỉ PEM: " + path + "</html>");
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new frm_SSL().setVisible(true));
    }
}
