package gui;

import dao.DonationDAO;
import dao.RequestDAO;
import dao.UserDAO;
import model.Donation;
import model.Request;
import model.User;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.Connection;
import java.util.List;

public class AdminDashboard extends JFrame {
    private final Connection con;
    private final User admin;
    private final UserDAO userDAO;
    private final DonationDAO donationDAO;
    private final RequestDAO requestDAO;

    private JTable userTable, donationTable, requestTable;

    public AdminDashboard(Connection con, User admin) {
        this.con = con;
        this.admin = admin;
        this.userDAO = new UserDAO(con);
        this.donationDAO = new DonationDAO(con);
        this.requestDAO = new RequestDAO(con);

        setTitle("Admin Dashboard - " + admin.getName());
        setSize(900, 600);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        initUI();

        setVisible(true);
    }

    private void initUI() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(new Color(34,49,63));

        JLabel lbl = new JLabel("Admin Dashboard");
        lbl.setFont(new Font("Arial", Font.BOLD, 20));
        lbl.setForeground(Color.WHITE);
        lbl.setBorder(BorderFactory.createEmptyBorder(10,10,10,10));
        root.add(lbl, BorderLayout.NORTH);

        JTabbedPane tabs = new JTabbedPane();

        // Users tab
        userTable = new JTable();
        JScrollPane usersPane = new JScrollPane(userTable);
        tabs.addTab("Users", usersPane);

        // Donations tab
        donationTable = new JTable();
        JScrollPane donationsPane = new JScrollPane(donationTable);
        tabs.addTab("Donations", donationsPane);

        // Requests tab with approve/reject
        JPanel reqPanel = new JPanel(new BorderLayout());
        requestTable = new JTable();
        reqPanel.add(new JScrollPane(requestTable), BorderLayout.CENTER);

        JPanel reqButtons = new JPanel();
        JButton btnApprove = new JButton("Approve Selected");
        JButton btnReject = new JButton("Reject Selected");
        reqButtons.add(btnApprove); reqButtons.add(btnReject);
        reqPanel.add(reqButtons, BorderLayout.SOUTH);

        tabs.addTab("Requests", reqPanel);

        // Reports tab
        JButton btnRefresh = new JButton("Refresh All");
        btnRefresh.addActionListener(e -> loadAll());
        JPanel reportsPanel = new JPanel(new BorderLayout());
        JTextArea reportsArea = new JTextArea();
        reportsArea.setEditable(false);
        reportsArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        reportsPanel.add(btnRefresh, BorderLayout.NORTH);
        reportsPanel.add(new JScrollPane(reportsArea), BorderLayout.CENTER);
        tabs.addTab("Reports", reportsPanel);

        root.add(tabs, BorderLayout.CENTER);

        // bottom logout
        JPanel bottom = new JPanel();
        JButton btnLogout = new JButton("Logout");
        btnLogout.addActionListener(e -> { new LoginFrame(con); dispose(); });
        JButton btnClear = new JButton("Clear All Data & Exit");
        btnClear.addActionListener(e -> clearAllAndExit());
        bottom.add(btnClear); bottom.add(btnLogout);
        root.add(bottom, BorderLayout.SOUTH);

        add(root);

        // Wire approve/reject
        btnApprove.addActionListener(e -> bulkUpdateRequestStatus("approved"));
        btnReject.addActionListener(e -> bulkUpdateRequestStatus("rejected"));

        // initial load
        loadAll();

        // refresh reports when refresh pressed
        btnRefresh.addActionListener(e -> {
            try {
                List<Donation> dlist = donationDAO.getAllDonations();
                List<Request> rlist = requestDAO.getAllRequests();
                StringBuilder sb = new StringBuilder();
                int totalDon = dlist.stream().mapToInt(Donation::getQuantity).sum();
                int totalReq = rlist.stream().mapToInt(Request::getQuantity).sum();
                sb.append("Total Donations: ").append(totalDon).append("\n");
                sb.append("Total Requests: ").append(totalReq).append("\n\n");
                sb.append("Donations:\n");
                dlist.forEach(d -> sb.append(String.format("%-4d %-15s %-6d %-10s\n", d.getId(), d.getFoodItem(), d.getQuantity(), d.getDate())));
                sb.append("\nRequests:\n");
                rlist.forEach(r -> sb.append(String.format("%-4d %-15s %-6d %-10s\n", r.getId(), r.getFoodItem(), r.getQuantity(), r.getStatus())));
                reportsArea.setText(sb.toString());
            } catch (Exception ex) { ex.printStackTrace(); JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage()); }
        });
    }

    private void loadAll() {
        try {
            // users
            java.util.List<User> users = userDAO.getAllUsers();
            DefaultTableModel userModel = new DefaultTableModel(new Object[]{"ID","Name","Email","Role"}, 0);
            for(User u: users) userModel.addRow(new Object[]{u.getId(), u.getName(), u.getEmail(), u.getRole()});
            userTable.setModel(userModel);

            // donations
            java.util.List<Donation> dons = donationDAO.getAllDonations();
            DefaultTableModel donModel = new DefaultTableModel(new Object[]{"ID","DonorID","Food","Qty","Date"},0);
            for(Donation d: dons) donModel.addRow(new Object[]{d.getId(), d.getDonorId(), d.getFoodItem(), d.getQuantity(), d.getDate()});
            donationTable.setModel(donModel);

            // requests
            java.util.List<Request> reqs = requestDAO.getAllRequests();
            DefaultTableModel reqModel = new DefaultTableModel(new Object[]{"ID","RequesterID","Food","Qty","Date","Status"},0);
            for(Request r: reqs) reqModel.addRow(new Object[]{r.getId(), r.getRequesterId(), r.getFoodItem(), r.getQuantity(), r.getDate(), r.getStatus()});
            requestTable.setModel(reqModel);

        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error loading data: "+ex.getMessage());
        }
    }

    private void bulkUpdateRequestStatus(String status) {
        int[] rows = requestTable.getSelectedRows();
        if(rows.length==0){
            JOptionPane.showMessageDialog(this,"Select one or more requests");
            return;
        }

        try {
            for(int r: rows) {
                Object idObj = requestTable.getValueAt(r, 0);
                if(idObj != null) {
                    int id = Integer.parseInt(idObj.toString());

                    String finalStatus = status;

                    // If status is "rejected", ask for custom reason
                    if("rejected".equalsIgnoreCase(status)) {
                        String reason = JOptionPane.showInputDialog(this,
                                "Enter rejection reason for request ID " + id + ":",
                                "No stocks / Invalid request / Other"
                        );
                        if(reason != null && !reason.trim().isEmpty()) {
                            finalStatus = "rejected - " + reason.trim();
                        }
                    }

                    // update DB
                    java.sql.PreparedStatement ps = con.prepareStatement("UPDATE requests SET status=? WHERE id=?");
                    ps.setString(1, finalStatus);
                    ps.setInt(2, id);
                    ps.executeUpdate();
                    ps.close();
                }
            }
            JOptionPane.showMessageDialog(this,"Updated statuses successfully.");
            loadAll();
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this,"Error updating: "+ex.getMessage());
        }
    }


    private void clearAllAndExit() {
        int ans = JOptionPane.showConfirmDialog(this, "Clear all data from DB and exit?", "Confirm", JOptionPane.YES_NO_OPTION);
        if(ans==JOptionPane.YES_OPTION) {
            try {
                java.sql.Statement st = con.createStatement();
                st.executeUpdate("DELETE FROM donations");
                st.executeUpdate("DELETE FROM requests");
                st.executeUpdate("DELETE FROM users");
                st.close();
            } catch(Exception e) { e.printStackTrace(); }
            System.exit(0);
        }
    }
}
