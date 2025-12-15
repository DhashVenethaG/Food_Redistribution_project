package gui;

import dao.RequestDAO;
import model.Request;
import model.User;

import javax.swing.*;
import java.awt.*;
import java.sql.Connection;
import java.util.Date;

public class RequestFrame extends JFrame {
    private final Connection con;
    private final User user;
    private JTextField txtFood, txtQty;

    public RequestFrame(Connection con, User user) {
        this.con = con;
        this.user = user;

        setTitle("Add Request");
        setSize(400,250);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        initUI();

        setVisible(true);
    }

    private void initUI() {
        JPanel p = new JPanel(new GridBagLayout());
        p.setBackground(new Color(44,62,80));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10,10,10,10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx=0; gbc.gridy=0; p.add(new JLabel("Food Item:"), gbc); ((JLabel)p.getComponent(p.getComponentCount()-1)).setForeground(Color.WHITE);
        txtFood = new JTextField(20); gbc.gridx=1; p.add(txtFood, gbc);

        gbc.gridy++; gbc.gridx=0; p.add(new JLabel("Quantity:"), gbc); ((JLabel)p.getComponent(p.getComponentCount()-1)).setForeground(Color.WHITE);
        txtQty = new JTextField(10); gbc.gridx=1; p.add(txtQty, gbc);

        gbc.gridy++; gbc.gridx=0; JButton btnAdd = new JButton("Add Request"); p.add(btnAdd, gbc);
        gbc.gridx=1; JButton btnClose = new JButton("Close"); p.add(btnClose, gbc);

        btnAdd.addActionListener(e -> addRequest());
        btnClose.addActionListener(e -> dispose());

        add(p);
    }

    private void addRequest() {
        String food = txtFood.getText().trim();
        String qtyS = txtQty.getText().trim();
        if(food.isEmpty() || qtyS.isEmpty()) { JOptionPane.showMessageDialog(this,"Fill fields"); return; }
        int qty;
        try { qty = Integer.parseInt(qtyS); } catch(NumberFormatException ex){ JOptionPane.showMessageDialog(this,"Enter valid quantity"); return; }

        try {
            RequestDAO dao = new RequestDAO(con);
            // auto-approved by default here
            Request r = new Request(0, user.getId(), food, qty, new Date(), "approved");
            dao.addRequest(r);
            JOptionPane.showMessageDialog(this,"Request added and waiting for approval.");
            dispose();
        } catch(Exception ex) { ex.printStackTrace(); JOptionPane.showMessageDialog(this,"Error: "+ex.getMessage()); }
    }
}
