package dao;

import model.User;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class UserDAO {
    private Connection con;

    public UserDAO(Connection con) { this.con = con; }

    public void addUser(User user) throws SQLException {
        String sql = "INSERT INTO users (name,email,password,role) VALUES (?,?,?,?)";
        PreparedStatement ps = con.prepareStatement(sql);
        ps.setString(1, user.getName());
        ps.setString(2, user.getEmail());
        ps.setString(3, user.getPassword());
        ps.setString(4, user.getRole());
        ps.executeUpdate();
    }

    public User login(String email, String password) throws SQLException {
        String sql = "SELECT * FROM users WHERE email=? AND password=?";
        PreparedStatement ps = con.prepareStatement(sql);
        ps.setString(1,email);
        ps.setString(2,password);
        ResultSet rs = ps.executeQuery();
        if(rs.next()) {
            return new User(rs.getInt("id"), rs.getString("name"),
                    rs.getString("email"), rs.getString("password"),
                    rs.getString("role"));
        }
        return null;
    }

    public List<User> getAllUsers() throws SQLException {
        List<User> users = new ArrayList<>();
        String sql = "SELECT * FROM users";
        Statement st = con.createStatement();
        ResultSet rs = st.executeQuery(sql);
        while(rs.next()) {
            users.add(new User(rs.getInt("id"), rs.getString("name"),
                    rs.getString("email"), rs.getString("password"),
                    rs.getString("role")));
        }
        return users;
    }
}
