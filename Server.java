import java.io.*;
import java.net.*;
import java.util.concurrent.*;
import java.util.concurrent.locks.ReentrantLock;

// create class OrderRequest that carries ORDER data across threads
class OrderRequest {
    final int productID;
    final int quantity;
    final CompletableFuture<Integer> result = new CompletableFuture<>();

    OrderRequest (int productID, int quantity) {
        this.productID = productID;
        this.quantity = quantity;
    }
}

public class Server {
    public static void main(String[] args) {
        BlockingQueue<OrderRequest> queue = new LinkedBlockingQueue<>();

        ReentrantLock lock = new ReentrantLock();

        // this makes 3 threads that will wait for the queue to add an OrderRequest
        // once an OrderRequest is added a thread will "take" it and call the orderCommand from the database
        // when the database returns the orderID CompletableFuture calls complete() method that give this value to its get() method 
        // (which is waiting for the complete() method to "complete") 
        for (int i = 0; i < 3; i++) {
            new Thread(() -> {
                Database workerDB = new Database();
                while (true) {
                    try {
                        OrderRequest req = queue.take();
                        lock.lock();                           
                        try{
                            int orderID = workerDB.orderCommand(req.productID, req.quantity);
                            req.result.complete(orderID);
                        } finally {
                            lock.unlock();
                        }
                    } catch (InterruptedException e) {
                        e.printStackTrace();
                        break;
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }
            }).start();
        }

        try (ServerSocket serverSocket = new ServerSocket(5000)) {
            System.out.println("Waiting for client...");

            // always listens for incoming sockets
            // when a socket is accepted a thread calls the handleClient method
            // we also pass the queue because we want to "put" OrderRequests inside it.
            while (true) {
                Socket socket = serverSocket.accept();
                new Thread(() -> handleClient(socket, "client", queue)).start();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    static void handleClient(Socket socket, String client, BlockingQueue<OrderRequest> queue) {
        Database db = new Database();
        try (socket;
                BufferedReader in = new BufferedReader(
                        new InputStreamReader(socket.getInputStream()));

                PrintWriter out = new PrintWriter(
                        socket.getOutputStream(), true);) {


            while (true) {
                String clientMessage = in.readLine();

                if (clientMessage == null || clientMessage.equalsIgnoreCase("QUIT")) {
                    break;
                }

                System.out.println(client + clientMessage);

                if (clientMessage.equalsIgnoreCase("LIST")) {
                    // adds "END" delimeter so the client knows all data is sent
                    out.println(db.listCommand() + "END");
                } else if (clientMessage.equalsIgnoreCase("STATUS")) {
                    try {
                        // handling NumberFormatException if user doesnt enter number for ID
                        out.println(db.statusCommand(Integer.parseInt(in.readLine())) + "END");
                    } catch (NumberFormatException e) {
                        out.println("Invalid ID\nEND");
                        continue;
                    }
                } else if (clientMessage.equalsIgnoreCase("ORDER")) {
                    try {
                        int productID = Integer.parseInt(in.readLine());
                        int quantity = Integer.parseInt(in.readLine());

                        // make an OrderRequest then "put" it in the queue
                        OrderRequest req = new OrderRequest(productID, quantity);
                        queue.put(req);

                        // the get() method will wait until we call the complete() method on the req object
                        int orderID = req.result.get();
                        out.println("Your Order ID is -" + orderID + "-\nEND");
                    } catch (NumberFormatException e) {
                        out.println("Invalid ID or Quantity\nEND");
                    } catch (InterruptedException e) {
                        out.println("Order interrupted\nEND");
                        break;
                    } catch (ExecutionException e) {
                        out.println("Order failed\nEND");
                    }
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
