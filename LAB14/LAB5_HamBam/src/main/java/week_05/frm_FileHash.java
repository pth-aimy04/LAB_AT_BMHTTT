package week_05;

import java.awt.Color;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.nio.file.Path;
import javax.swing.JButton;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;

public class frm_FileHash extends JFrame {

    JTextField txt_path, txt_hash;
    JButton btn_choose, btn_hash, btn_save, btn_verify;
    JLabel lbl_result, lbl_status;

    public frm_FileHash() {
        initComponents();
        setLocationRelativeTo(null);
    }

    private void initComponents() {
        setTitle("File Hash - SHA-256");
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setLayout(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(6, 10, 6, 10);
        c.fill = GridBagConstraints.HORIZONTAL;
        c.gridx = 0; c.gridy = 0; c.gridwidth = 3;
        JLabel title = new JLabel("KIỂM TRA TÍNH TOÀN VẸN TỆP (SHA-256)");
        title.setFont(new Font("Segoe UI", Font.BOLD, 18));
        add(title, c);
        c.gridwidth = 1; c.gridy = 1;
        add(new JLabel("Tệp:"), c);
        c.gridx = 1;
        txt_path = new JTextField(30);
        add(txt_path, c);
        c.gridx = 2;
        btn_choose = new JButton("Choose File");
        add(btn_choose, c);
        c.gridx = 0; c.gridy = 2;
        btn_hash = new JButton("File Hash");
        add(btn_hash, c);
        c.gridx = 1;
        btn_save = new JButton("Save Hash");
        add(btn_save, c);
        c.gridx = 2;
        btn_verify = new JButton("Verify Hash");
        add(btn_verify, c);
        c.gridx = 0; c.gridy = 3;
        add(new JLabel("SHA-256:"), c);
        c.gridx = 1; c.gridwidth = 2;
        txt_hash = new JTextField(40);
        txt_hash.setEditable(false);
        txt_hash.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        add(txt_hash, c);
        c.gridx = 0; c.gridy = 4; c.gridwidth = 1;
        add(new JLabel("Kết quả:"), c);
        c.gridx = 1; c.gridwidth = 2;
        lbl_result = new JLabel("");
        lbl_result.setFont(new Font("Segoe UI", Font.BOLD, 22));
        add(lbl_result, c);
        c.gridx = 0; c.gridy = 5; c.gridwidth = 3;
        lbl_status = new JLabel("Bấm Choose File để chọn tệp.");
        add(lbl_status, c);
        btn_choose.addActionListener(e -> btn_chooseActionPerformed());
        btn_hash.addActionListener(e -> btn_hashActionPerformed());
        btn_save.addActionListener(e -> btn_saveActionPerformed());
        btn_verify.addActionListener(e -> btn_verifyActionPerformed());
        pack();
    }

    private Path selectedFile() {
        if (txt_path.getText().isBlank()) {
            throw new IllegalStateException("Hãy bấm Choose File để chọn tệp.");
        }
        return Path.of(txt_path.getText().trim());
    }

    void btn_chooseActionPerformed() {
        JFileChooser chooser = new JFileChooser();
        if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            txt_path.setText(chooser.getSelectedFile().getAbsolutePath());
            txt_hash.setText("");
            lbl_result.setText("");
        }
    }

    void btn_hashActionPerformed() {
        try {
            Path file = selectedFile();
            String hash = FileHashUtil.sha256(file);
            txt_hash.setText(hash);
            lbl_status.setText("<html>Đã băm tệp " + file.getFileName() + ". "
                    + HistoryDao.tryInsertDigest("SHA-256", "FILE", file.getFileName().toString(), hash) + "</html>");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }

    void btn_saveActionPerformed() {
        try {
            Path side = FileHashUtil.saveHash(selectedFile());
            lbl_status.setText("<html>Đã lưu " + side + "</html>");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }

    void btn_verifyActionPerformed() {
        try {
            boolean ok = FileHashUtil.verify(selectedFile());
            lbl_result.setText(ok ? "MATCH" : "MISMATCH");
            lbl_result.setForeground(ok ? new Color(0, 128, 0) : Color.RED);
            lbl_status.setText(ok ? "Tệp KHÔNG bị thay đổi so với lúc Save Hash." : "Tệp ĐÃ BỊ THAY ĐỔI so với lúc Save Hash!");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new frm_FileHash().setVisible(true));
    }
}
