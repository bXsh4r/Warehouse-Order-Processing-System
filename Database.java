import java.sql.*;

public class Database {
    private final String url = "jdbc:mysql://localhost:3306/warehouseDB";
    private final String user = "root";
    private final String pass = "";
    private Connection con;

    Database(String client) {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            con = DriverManager.getConnection(url, user, pass);
            System.out.println(client + " Connected to Database..");
        } catch (Exception e) {
            e.printStackTrace();
            System.out.println("Error");
        }
    }

    String listCommand() {
        String data = "";
        try {
            Statement stmt = con.createStatement();
            ResultSet rs = stmt.executeQuery("SELECT * FROM products");

            while (rs.next()) {
                int id = rs.getInt("id");
                String name = rs.getString("name");
                int stock = rs.getInt("stock");
                double price = rs.getDouble("price");

                data += "ID: " + id + "\nName: " + name + "\nStock: " + stock + "\nPrice: " + price + "$\n\n";
            }
            stmt.close();
            rs.close();
            return data;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    String statusCommand(int queryId) {
        String data = "";
        try {
            PreparedStatement ps = con.prepareStatement("SELECT * FROM orders WHERE id=?");
            ps.setInt(1, queryId);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                int id = rs.getInt("id");
                int product_id = rs.getInt("product_id");
                int qty = rs.getInt("qty");
                String status = rs.getString("status");
                int timestamp = rs.getInt("timestamp");

                data += "ID: " + id + "\nProduct ID: " + product_id + "\nQuantity: " + qty +
                        "\nStatus: " + status + "\nTimestamp: " + timestamp + "\n\n";
            }
            ps.close();
            rs.close();
            // if the ID isnt in the database return "Product not found"
            return data.isEmpty() ? "Product not found\n" : data;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    int orderCommand(int productID, int quantity) {
        int stock = 0;
        try {
            PreparedStatement selectQuery = con.prepareStatement("SELECT stock FROM products WHERE id=?");
            selectQuery.setInt(1, productID);
            ResultSet rs = selectQuery.executeQuery();

            if (rs.next()) {
                stock = rs.getInt("stock");
            }

            if (stock >= quantity) {
                stock -= quantity;

                PreparedStatement updateQuery = con.prepareStatement("UPDATE products SET stock=? WHERE id=?");

                updateQuery.setInt(1, stock);
                updateQuery.setInt(2, productID);

                updateQuery.executeUpdate();

                return addOrder(productID, quantity);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return -1;
    }

    private int addOrder(int productID, int quantity) {
        try {
            PreparedStatement ps = con.prepareStatement(
                    "INSERT INTO orders (product_id, qty, status, timestamp) VALUES (?, ?, ?, ?)",
                    Statement.RETURN_GENERATED_KEYS);

            ps.setInt(1, productID);
            ps.setInt(2, quantity);
            ps.setString(3, "Pending");
            ps.setInt(4, (int) System.currentTimeMillis() / 1000);

            int rows = ps.executeUpdate();

            if (rows > 0) {
                ResultSet rs = ps.getGeneratedKeys();

                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return -1;
    }

    // currently unused
    void close() {
        try {
            con.close();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
