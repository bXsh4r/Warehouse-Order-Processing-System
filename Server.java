import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;

public class Server {
    public static void main(String[] args) {
        String clientMessage = "";
        
        try {
            ServerSocket serverSocket = new ServerSocket(5000);
            Database db = new Database();
            System.out.println("Waiting for client...");
            
            Socket socket = serverSocket.accept();

            BufferedReader in = new BufferedReader(
                new InputStreamReader(socket.getInputStream())
            );

            PrintWriter out = new PrintWriter(
                socket.getOutputStream(), true
            );

            while (true) {
                clientMessage = in.readLine(); 
                System.out.println("Client: " + clientMessage);
                
                if (clientMessage.equalsIgnoreCase("LIST")) {
                    out.println(db.listCommand());
                }
                else if (clientMessage.equalsIgnoreCase("STATUS")) {
                    String id = in.readLine();
                    System.out.println("The id is: " + id);
                }
                else if (clientMessage == null  || clientMessage.equalsIgnoreCase("QUIT")) {
                   break; 
                }

                out.println("Recieved: " + clientMessage);
            }
            socket.close();
            serverSocket.close();
        }
        catch(IOException e) {
            e.printStackTrace();
        }
    }
}
