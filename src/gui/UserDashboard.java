package gui;

import dao.DonationDAO;
import dao.RequestDAO;
import model.User;

import javax.swing.*;
import java.awt.*;
import java.sql.Connection;
import java.util.List;

public class UserDashboard extends JFrame {
    private final Connection con;
    private final User user;
    private final DonationDAO donationDAO;
    private final RequestDAO requestDAO;

    public UserDashboard(Connection con, User user) {
        this.con = con;
        this.user = user;
        this.donationDAO = new DonationDAO(con);
        this.requestDAO = new RequestDAO(con);

        setTitle("User Dashboard - " + user.getName());
        setSize(600,420);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        initUI();

        setVisible(true);
    }

    private void initUI() {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(new Color(34,49,63));

        JLabel lbl = new JLabel("Welcome, " + user.getName());
        lbl.setFont(new Font("Arial", Font.BOLD, 18));
        lbl.setForeground(Color.WHITE);
        lbl.setBorder(BorderFactory.createEmptyBorder(10,10,10,10));
        p.add(lbl, BorderLayout.NORTH);

        JPanel center = new JPanel(new GridLayout(1,2,10,10));
        center.setOpaque(false);

        JPanel left = new JPanel(new GridLayout(4,1,10,10));
        left.setOpaque(false);
        JButton btnDonate = makeButton("Add Donation");
        JButton btnRequest = makeButton("Add Request");
        JButton btnMyDon = makeButton("My Donations");
        JButton btnMyReq = makeButton("My Requests");
        left.add(btnDonate); left.add(btnRequest); left.add(btnMyDon); left.add(btnMyReq);

        JPanel right = new JPanel(new BorderLayout());
        right.setOpaque(false);
        JTextArea info = new JTextArea();
        info.setEditable(false);
        info.setFont(new Font("Monospaced", Font.PLAIN, 12));
        right.add(new JScrollPane(info), BorderLayout.CENTER);

        center.add(left);
        center.add(right);
        p.add(center, BorderLayout.CENTER);

        // button actions
        btnDonate.addActionListener(e -> new DonationFrame(con, user));
        btnRequest.addActionListener(e -> new RequestFrame(con, user));
        btnMyDon.addActionListener(e -> {
            try {
                List modelList = donationDAO.getUserDonations(user.getId());
                info.setText(formatDonations(modelList));
            } catch (Exception ex) { ex.printStackTrace(); JOptionPane.showMessageDialog(this, "Error: "+ex.getMessage()); }
        });
        btnMyReq.addActionListener(e -> {
            try {
                List modelList = requestDAO.getUserRequests(user.getId());
                info.setText(formatRequests(modelList));
            } catch (Exception ex) { ex.printStackTrace(); JOptionPane.showMessageDialog(this, "Error: "+ex.getMessage()); }
        });

        // bottom logout
        JPanel bottom = new JPanel();
        bottom.setOpaque(false);
        JButton btnLogout = makeButton("Logout");
        btnLogout.addActionListener(e -> {
            new LoginFrame(con);
            dispose();
        });
        bottom.add(btnLogout);

        p.add(bottom, BorderLayout.SOUTH);

        add(p);
    }

    private JButton makeButton(String text){
        JButton b = new JButton(text);
        b.setBackground(new Color(52,152,219));
        b.setForeground(Color.WHITE);
        b.setFocusPainted(false);
        b.setFont(new Font("Arial", Font.BOLD, 14));
        return b;
    }

    private String formatDonations(java.util.List list){
        if(list==null || list.isEmpty()) return "No donations.";
        StringBuilder sb = new StringBuilder();
        sb.append(String.format("%-4s %-20s %-6s %-12s\n","ID","Food","Qty","Date"));
        for(Object o: list){
            model.Donation d = (model.Donation)o;
            sb.append(String.format("%-4d %-20s %-6d %-12s\n", d.getId(), d.getFoodItem(), d.getQuantity(), d.getDate()));
        }
        return sb.toString();
    }

    private String formatRequests(java.util.List list){
        if(list==null || list.isEmpty()) return "No requests.";
        StringBuilder sb = new StringBuilder();
        sb.append(String.format("%-4s %-20s %-6s %-20s\n","ID","Food","Qty","Status"));
        for(Object o: list){
            model.Request r = (model.Request)o;
            String status = r.getStatus();
            sb.append(String.format("%-4d %-20s %-6d %-20s\n",
                    r.getId(), r.getFoodItem(), r.getQuantity(), status));
        }
        return sb.toString();
    }

}
