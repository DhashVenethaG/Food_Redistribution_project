import gui.LoginFrame;
import java.sql.Connection;
import java.sql.DriverManager;

public class Main {
    public static void main(String[] args) {
        try {
            String url = "jdbc:mysql://localhost:3306/food_redistribution";
            String user = "root";
            String password = "Gtrd@2004";

            Connection con = DriverManager.getConnection(url, user, password);
            new LoginFrame(con);
        } catch(Exception e) {
            e.printStackTrace();
        }
    }

}
