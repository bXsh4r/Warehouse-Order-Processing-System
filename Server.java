import java.io.*;
import java.net.*;

public class Server {
    public static void main(String[] args) {
        String clientMessage = "";

        try {
            ServerSocket serverSocket = new ServerSocket(5000);
            Database db = new Database();
            System.out.println("Waiting for client...");

            Socket socket = serverSocket.accept();

            BufferedReader in = new BufferedReader(
                    new InputStreamReader(socket.getInputStream()));

            PrintWriter out = new PrintWriter(
                    socket.getOutputStream(), true);

            while (true) {
                clientMessage = in.readLine();
                System.out.println("Client: " + clientMessage);

                if (clientMessage.equalsIgnoreCase("LIST")) {
                    // adds "END" delimeter so the client knows all data is sent
                    out.println(db.listCommand() + "END");
                } else if (clientMessage.equalsIgnoreCase("STATUS")) {
                    try {
                        // handling NumberFormatException is user doesnt enter number for ID
                        String productID = in.readLine();
                        int intProductID = Integer.parseInt(productID);
                        out.println(db.statusCommand(intProductID) + "END");
                    } catch (NumberFormatException e) {
                        out.println("Invalid ID\nEND");
                        continue;
                    }
                } else if (clientMessage == null || clientMessage.equalsIgnoreCase("QUIT")) {
                    break;
                }
            }
            in.close();
            out.close();
            socket.close();
            serverSocket.close();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
