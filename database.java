import java.sql.*;
import java.util.Scanner;

public class database {
    public static void main(String[] args) {
        Scanner s = new Scanner(System.in);

        String url = "jdbc:mysql://localhost:3306/warehouseDB";
        String user = "root";
        String pass = "";

        String command = "";
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            Connection con = DriverManager.getConnection(url, user, pass);

            while (true) {
                System.out.println("Enter a command (LIST, STATUS, QUIT)");
                command = s.nextLine();

                if (command.equalsIgnoreCase("LIST")) {
                    Statement stmt = con.createStatement();
                    ResultSet rs = stmt.executeQuery("SELECT * FROM products");

                    while (rs.next()) {
                        int id = rs.getInt("id");
                        String name = rs.getString("name");
                        int stock = rs.getInt("stock");
                        double price = rs.getDouble("price");

                        System.out.println(
                                "ID: " + id + "\nName: " + name + "\nStock: " + stock + "\nPrice: " + price + "$");
                        System.out.println();
                    }
                    stmt.close();
                    rs.close();
                }

                else if (command.equalsIgnoreCase("STATUS")) {
                    System.out.println("Enter ID of product:");
                    int queryId = s.nextInt();

                    PreparedStatement ps = con.prepareStatement("SELECT * FROM orders WHERE product_id=?");
                    ps.setInt(1, queryId);
                    ResultSet rs = ps.executeQuery();

                    while (rs.next()) {
                        int id = rs.getInt("id");
                        int product_id = rs.getInt("product_id");
                        int qty = rs.getInt("qty");
                        String status = rs.getString("status");
                        int timestamp = rs.getInt("timestamp");

                        System.out.println("ID: " + id + "\nProduct ID: " + product_id + "\nQuantity: " + qty +
                                "\nStatus: " + status + "\nTimestamp: " + timestamp);

                        System.out.println();
                    }

                    ps.close();
                    rs.close();
                    s.nextLine();
                }

                else if (command.equalsIgnoreCase("QUIT")) {
                    break;
                }

                else {
                    System.out.println("invalid command");
                }
            }

            con.close();
            s.close();
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
}
