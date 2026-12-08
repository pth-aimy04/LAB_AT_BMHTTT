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
import javax.swing.SwingUtilities;

public class frm_SHA extends JFrame {

    JTextArea txt_plaintext, txt_sha1, txt_sha256, txt_sha512;
    JButton btn_sha;
    JLabel lbl_status;

    public frm_SHA() {
        initComponents();
        setLocationRelativeTo(null);
    }

    private void initComponents() {
        setTitle("SHA Hash");
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setLayout(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(6, 10, 6, 10);
        c.fill = GridBagConstraints.HORIZONTAL;
        c.gridx = 0; c.gridy = 0; c.gridwidth = 2;
        JLabel title = new JLabel("HỌ HÀM BĂM SHA (SHA-1, SHA-256, SHA-512)");
        title.setFont(new Font("Segoe UI", Font.BOLD, 18));
        add(title, c);
        c.gridwidth = 1; c.gridy = 1;
        add(new JLabel("Plaintext:"), c);
        c.gridx = 1;
        txt_plaintext = new JTextArea(2, 40);
        txt_plaintext.setLineWrap(true);
        add(new JScrollPane(txt_plaintext), c);
        c.gridx = 0; c.gridy = 2; c.gridwidth = 2;
        btn_sha = new JButton("SHA Hash");
        add(btn_sha, c);
        txt_sha1 = addRow(c, 3, "SHA-1:");
        txt_sha256 = addRow(c, 4, "SHA-256:");
        txt_sha512 = addRow(c, 5, "SHA-512:");
        c.gridx = 0; c.gridy = 6; c.gridwidth = 2;
        lbl_status = new JLabel("Nhập văn bản rồi bấm SHA Hash.");
        add(lbl_status, c);
        btn_sha.addActionListener(e -> btn_shaActionPerformed());
        pack();
    }

    private JTextArea addRow(GridBagConstraints c, int row, String label) {
        c.gridx = 0; c.gridy = row; c.gridwidth = 1;
        add(new JLabel(label), c);
        c.gridx = 1;
        JTextArea ta = new JTextArea(2, 40);
        ta.setLineWrap(true);
        ta.setEditable(false);
        ta.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        add(new JScrollPane(ta), c);
        return ta;
    }

    void btn_shaActionPerformed() {
        String text = txt_plaintext.getText();
        try {
            txt_sha1.setText(SHAUtil.sha1(text));
            txt_sha256.setText(SHAUtil.sha256(text));
            txt_sha512.setText(SHAUtil.sha512(text));
            HistoryDao.tryInsertDigest("SHA-1", "TEXT", null, txt_sha1.getText());
            HistoryDao.tryInsertDigest("SHA-512", "TEXT", null, txt_sha512.getText());
            lbl_status.setText("<html>Độ dài: 40 / 64 / 128 ký tự HEX. "
                    + HistoryDao.tryInsertDigest("SHA-256", "TEXT", null, txt_sha256.getText()) + "</html>");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new frm_SHA().setVisible(true));
    }
}
