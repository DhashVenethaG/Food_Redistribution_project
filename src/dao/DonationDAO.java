package dao;

import model.Donation;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class DonationDAO {
    private Connection con;

    public DonationDAO(Connection con) { this.con = con; }

    public void addDonation(Donation donation) throws SQLException {
        String sql = "INSERT INTO donations (donor_id, food_item, quantity, date) VALUES (?,?,?,?)";
        PreparedStatement ps = con.prepareStatement(sql);
        ps.setInt(1, donation.getDonorId());
        ps.setString(2, donation.getFoodItem());
        ps.setInt(3, donation.getQuantity());
        ps.setDate(4, new java.sql.Date(donation.getDate().getTime()));
        ps.executeUpdate();
    }

    public List<Donation> getAllDonations() throws SQLException {
        List<Donation> donations = new ArrayList<>();
        String sql = "SELECT * FROM donations";
        Statement st = con.createStatement();
        ResultSet rs = st.executeQuery(sql);
        while(rs.next()) {
            donations.add(new Donation(rs.getInt("id"), rs.getInt("donor_id"),
                    rs.getString("food_item"), rs.getInt("quantity"),
                    rs.getDate("date")));
        }
        return donations;
    }

    public List<Donation> getUserDonations(int userId) throws SQLException {
        List<Donation> donations = new ArrayList<>();
        String sql = "SELECT * FROM donations WHERE donor_id=?";
        PreparedStatement ps = con.prepareStatement(sql);
        ps.setInt(1, userId);
        ResultSet rs = ps.executeQuery();
        while(rs.next()) {
            donations.add(new Donation(rs.getInt("id"), rs.getInt("donor_id"),
                    rs.getString("food_item"), rs.getInt("quantity"),
                    rs.getDate("date")));
        }
        return donations;
    }
}
