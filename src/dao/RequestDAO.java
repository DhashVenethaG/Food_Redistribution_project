package dao;

import model.Request;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class RequestDAO {
    private Connection con;

    public RequestDAO(Connection con) { this.con = con; }

    public void addRequest(Request request) throws SQLException {
        String sql = "INSERT INTO requests (requester_id, food_item, quantity, date, status) VALUES (?,?,?,?,?)";
        PreparedStatement ps = con.prepareStatement(sql);
        ps.setInt(1, request.getRequesterId());
        ps.setString(2, request.getFoodItem());
        ps.setInt(3, request.getQuantity());
        ps.setDate(4, new java.sql.Date(request.getDate().getTime()));
        ps.setString(5, "Pending");
        ps.executeUpdate();
    }

    public List<Request> getAllRequests() throws SQLException {
        List<Request> requests = new ArrayList<>();
        String sql = "SELECT * FROM requests";
        Statement st = con.createStatement();
        ResultSet rs = st.executeQuery(sql);
        while(rs.next()) {
            requests.add(new Request(rs.getInt("id"), rs.getInt("requester_id"),
                    rs.getString("food_item"), rs.getInt("quantity"),
                    rs.getDate("date"), rs.getString("status")));
        }
        return requests;
    }

    public List<Request> getUserRequests(int userId) throws SQLException {
        List<Request> requests = new ArrayList<>();
        String sql = "SELECT * FROM requests WHERE requester_id=?";
        PreparedStatement ps = con.prepareStatement(sql);
        ps.setInt(1, userId);
        ResultSet rs = ps.executeQuery();
        while(rs.next()) {
            requests.add(new Request(rs.getInt("id"), rs.getInt("requester_id"),
                    rs.getString("food_item"), rs.getInt("quantity"),
                    rs.getDate("date"), rs.getString("status")));
        }
        return requests;
    }
}
