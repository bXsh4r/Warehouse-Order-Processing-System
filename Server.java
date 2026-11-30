import java.io.*;
import java.net.*;
import java.util.concurrent.*;

public class Server {
    public static void main(String[] args) {
        BlockingQueue<Socket> queue = new LinkedBlockingQueue<>();

        // starts 5 threads that waits for the arrival of a socket in the queue
        for (int i = 0; i < 5; i++) {
            String client = "client -" + i + "-"; 
            new Thread(() -> {
                while (true) {
                    try {
                        // once a socket is added to the queue it'll be passed to handleClient method
                        Socket socket = queue.take();
                        handleClient(socket, client);
                    } catch (InterruptedException e) {
                        e.printStackTrace();
                        break;
                    }
                }
            }).start();
        }


        try (ServerSocket serverSocket = new ServerSocket(5000)){
            System.out.println("Waiting for client...");

            // always listens for incoming connections and put them in the queue (if the queue is not full)
            while (true) {
                Socket socket = serverSocket.accept();
                queue.put(socket);
            }
        } catch (IOException | InterruptedException e) {
            e.printStackTrace();
        }
    }

    static void handleClient(Socket socket, String client) {
        String clientMessage = "";
        try(socket;
            BufferedReader in = new BufferedReader(
                    new InputStreamReader(socket.getInputStream()));
    
            PrintWriter out = new PrintWriter(
                    socket.getOutputStream(), true)){

            Database db = new Database(client);


            while (true) {
                clientMessage = in.readLine();
                System.out.println(client + clientMessage);

                if (clientMessage.equalsIgnoreCase("LIST")) {
                    // adds "END" delimeter so the client knows all data is sent
                    out.println(db.listCommand() + "END");
                } else if (clientMessage.equalsIgnoreCase("STATUS")) {
                    try {
                        // handling NumberFormatException if user doesnt enter number for ID
                        int orderID = Integer.parseInt(in.readLine());
                        out.println(db.statusCommand(orderID) + "END");
                    } catch (NumberFormatException e) {
                        out.println("Invalid ID\nEND");
                        continue;
                    }
                } else if (clientMessage.equalsIgnoreCase("ORDER")) {
                    try {
                        int productID = Integer.parseInt(in.readLine());
                        int quantity = Integer.parseInt(in.readLine());

                        out.println("Your Order ID is -" + db.orderCommand(productID, quantity) + "-\nEND");
                    } catch (NumberFormatException e) {
                        out.println("Invalid ID or Quantity\nEND");
                        continue;
                    }


                } else if (clientMessage == null || clientMessage.equalsIgnoreCase("QUIT")) {
                    break;
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
