package week_05;

import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;

public class frm_MD5 extends JFrame {

    JTextArea txt_plaintext;
    JButton btn_md5;
    JTextField txt_hash;
    JLabel lbl_status;

    public frm_MD5() {
        initComponents();
        setLocationRelativeTo(null);
    }

    private void initComponents() {
        setTitle("MD5 Hash");
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setLayout(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(6, 10, 6, 10);
        c.fill = GridBagConstraints.HORIZONTAL;
        c.gridx = 0; c.gridy = 0; c.gridwidth = 2;
        JLabel title = new JLabel("HÀM BĂM MD5");
        title.setFont(new Font("Segoe UI", Font.BOLD, 18));
        add(title, c);
        c.gridwidth = 1; c.gridy = 1;
        add(new JLabel("Plaintext:"), c);
        c.gridx = 1;
        txt_plaintext = new JTextArea(3, 40);
        txt_plaintext.setLineWrap(true);
        add(new JScrollPane(txt_plaintext), c);
        c.gridx = 0; c.gridy = 2; c.gridwidth = 2;
        btn_md5 = new JButton("MD5 Hash");
        add(btn_md5, c);
        c.gridy = 3;
        add(new JLabel("(kết quả: 128 bit = 32 ký tự HEX)"), c);
        c.gridy = 4; c.gridwidth = 1;
        add(new JLabel("MD5:"), c);
        c.gridx = 1;
        txt_hash = new JTextField(40);
        txt_hash.setEditable(false);
        txt_hash.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        add(txt_hash, c);
        c.gridx = 0; c.gridy = 5; c.gridwidth = 2;
        lbl_status = new JLabel("Nhập văn bản rồi bấm MD5 Hash.");
        add(lbl_status, c);
        btn_md5.addActionListener(e -> btn_md5ActionPerformed());
        pack();
    }

    void btn_md5ActionPerformed() {
        String text = txt_plaintext.getText();
        try {
            String hash = MD5Util.md5(text);
            txt_hash.setText(hash);
            lbl_status.setText("<html>Độ dài " + hash.length() + " ký tự HEX. "
                    + HistoryDao.tryInsertDigest("MD5", "TEXT", null, hash) + "</html>");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new frm_MD5().setVisible(true));
    }
}
