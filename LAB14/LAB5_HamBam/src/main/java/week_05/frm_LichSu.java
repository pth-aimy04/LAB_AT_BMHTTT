package week_05;

import java.awt.BorderLayout;
import java.awt.Font;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingUtilities;

public class frm_LichSu extends JFrame {

    JTable tbl_history;
    JButton btn_refresh;
    JLabel lbl_status;

    public frm_LichSu() {
        initComponents();
        setLocationRelativeTo(null);
        tbl_history.setModel(HistoryDao.emptyModel());
        loadData();
    }

    private void initComponents() {
        setTitle("Lịch sử thao tác (SQL Server)");
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout(8, 8));
        JLabel title = new JLabel("LỊCH SỬ THAO TÁC - BẢNG DBO.HASHHISTORY");
        title.setFont(new Font("Segoe UI", Font.BOLD, 18));
        add(title, BorderLayout.NORTH);
        tbl_history = new JTable();
        add(new JScrollPane(tbl_history), BorderLayout.CENTER);
        JPanel bottom = new JPanel(new BorderLayout(8, 8));
        btn_refresh = new JButton("Tải lại");
        bottom.add(btn_refresh, BorderLayout.WEST);
        lbl_status = new JLabel("Đang tải...");
        bottom.add(lbl_status, BorderLayout.CENTER);
        add(bottom, BorderLayout.SOUTH);
        btn_refresh.addActionListener(e -> loadData());
        setSize(800, 400);
    }

    /** Đọc 50 dòng mới nhất từ SQL Server và hiện lên JTable. */
    private void loadData() {
        try {
            tbl_history.setModel(HistoryDao.loadLatest(50));
            lbl_status.setText("Đã tải " + tbl_history.getRowCount() + " dòng mới nhất từ dbo.HashHistory.");
        } catch (java.sql.SQLException ex) {
            lbl_status.setText("Không đọc được lịch sử: " + ex.getMessage());
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new frm_LichSu().setVisible(true));
    }
}
