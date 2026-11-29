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
                    out.println(db.listCommand());
                } else if (clientMessage.equalsIgnoreCase("STATUS")) {
                    String id = in.readLine();
                    out.println(db.statusCommand(Integer.parseInt(id)));
                } else if (clientMessage == null || clientMessage.equalsIgnoreCase("QUIT")) {
                    break;
                }

                out.println("Recieved: " + clientMessage);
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
