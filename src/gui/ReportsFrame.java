package gui;

import dao.DonationDAO;
import dao.RequestDAO;
import model.Donation;
import model.Request;

import javax.swing.*;
import java.awt.*;
import java.sql.Connection;
import java.util.List;

public class ReportsFrame extends JFrame {
    private final Connection con;

    public ReportsFrame(Connection con, int userId, String role) {
        this.con = con;
        setTitle("Reports & Analytics");
        setSize(600,500);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        initUI(userId, role);

        setVisible(true);
    }

    private void initUI(int userId, String role) {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(new Color(34,49,63));

        JTextArea area = new JTextArea();
        area.setFont(new Font("Monospaced", Font.PLAIN, 12));
        area.setEditable(false);
        p.add(new JScrollPane(area), BorderLayout.CENTER);

        try {
            DonationDAO dDAO = new DonationDAO(con);
            RequestDAO rDAO = new RequestDAO(con);
            List<Donation> donations = (role.equals("admin")) ? dDAO.getAllDonations() : dDAO.getUserDonations(userId);
            List<Request> requests = (role.equals("admin")) ? rDAO.getAllRequests() : rDAO.getUserRequests(userId);

            int totalDon = donations.stream().mapToInt(Donation::getQuantity).sum();
            int totalReq = requests.stream().mapToInt(Request::getQuantity).sum();

            StringBuilder sb = new StringBuilder();
            sb.append("=== Reports & Analytics ===\n\n");
            sb.append("Total Donations: ").append(totalDon).append("\n");
            sb.append("Total Requests: ").append(totalReq).append("\n\n");

            sb.append("Donations:\n");
            donations.forEach(d -> sb.append(String.format("%-4d %-15s %-6d %-12s\n", d.getId(), d.getFoodItem(), d.getQuantity(), d.getDate())));
            sb.append("\nRequests:\n");
            requests.forEach(r -> sb.append(String.format("%-4d %-15s %-6d %-12s %-10s\n", r.getId(), r.getFoodItem(), r.getQuantity(), r.getDate(), r.getStatus())));

            area.setText(sb.toString());
        } catch (Exception ex) {
            ex.printStackTrace();
            area.setText("Error loading reports: " + ex.getMessage());
        }

        add(p);
    }
}
