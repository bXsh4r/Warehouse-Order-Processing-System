import java.io.*;
import java.net.*;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.locks.ReentrantLock;

// create class OrderRequest that carries ORDER data across threads
class OrderRequest {
    final int productID;
    final int quantity;
    final CompletableFuture<Integer> result = new CompletableFuture<>();

    OrderRequest(int productID, int quantity) {
        this.productID = productID;
        this.quantity = quantity;
    }
}

public class Server {
    public static void main(String[] args) {
        ExecutorService workerPool = Executors.newFixedThreadPool(4);
        ExecutorService clientPool = Executors.newCachedThreadPool();
        BlockingQueue<OrderRequest> queue = new LinkedBlockingQueue<>();
        ReentrantLock lock = new ReentrantLock();

        for (int i = 0; i < 3; i++) {
            workerPool.submit(() -> {
                Database workerDB = new Database();
                while (true) {
                    try {
                        OrderRequest req = queue.take();
                        lock.lock();
                        try {
                            int orderID = workerDB.orderCommand(req.productID, req.quantity);
                            req.result.complete(orderID);
                        } finally {
                            lock.unlock();
                        }
                    } catch (InterruptedException e) {
                        System.out.println("Worker Thread " + Thread.currentThread().getName() + " shutting down");
                        break;
                    } catch (Exception e) {
                        e.printStackTrace();
                        break;
                    }
                }
            });
        }
        List<Socket> clientSockets = Collections.synchronizedList(new ArrayList<>());
        try {
            ServerSocket serverSocket = new ServerSocket(5000);
            workerPool.submit(() -> {
                System.out.println("To quit at any time, enter q");
                Scanner s = new Scanner(System.in);
                while (true) {
                    String ans = s.nextLine();
                    if (ans.equalsIgnoreCase("Q")) {
                        s.close();
                        workerPool.shutdownNow();
                        clientPool.shutdownNow();
                        try {
                            serverSocket.close();
                            for (Socket clientSocket : clientSockets) {
                                try {
                                    clientSocket.close();
                                    System.out.println("Socket array closed");
                                } catch (IOException e) {
                                }
                            }
                        } catch (IOException e) {
                            System.out.println("ServerSocket closed");
                        }
                        System.out.println("Keyboard Listener Thread " + Thread.currentThread().getName()
                                + " shutting down");
                        return;
                    } else {
                        System.out.println("Invalid input: " + "\"" + ans + "\"");
                    }
                }
            });
            while (true) {
                System.out.println("Waiting for client...");
                try {
                    Socket socket = serverSocket.accept();
                    clientSockets.add(socket);
                    System.out.println("A client connected to server");
                    clientPool.submit(() -> {
                        try {
                            handleClient(socket, Thread.currentThread().getName(), queue);
                        } finally {
                            clientSockets.remove(socket);
                        }
                    });
                } catch (SocketException e) {
                    System.out.println("Socket closed");
                    break;
                }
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
                    System.out.println("Client disconnected");
                    break;
                }

                System.out.println(client + ": " + clientMessage);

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

                        // the get() method will wait until we call
                        // the complete() method on the req object
                        int orderID = req.result.get();
                        switch (orderID) {
                            case -1 -> out.println("Unable to process order. Try again\nEND");
                            case -2 -> out.println("Unable to process order. Product not found\nEND");
                            case -3 -> out.println("Unable to process order. Stock too few\nEND");
                            case -4 -> out.println("Unable to process order. Quantity must be greater than 0\nEND");
                            default -> out.println("Your Order ID is -" + orderID + "-\nEND");
                        }
                    } catch (NumberFormatException e) {
                        out.println("Invalid ID or Quantity\nEND");
                    } catch (InterruptedException e) {
                        out.println("Order interrupted\nEND");
                        break;
                    } catch (ExecutionException e) {
                        e.printStackTrace();
                        out.println("Order failed\nEND");
                    }
                }
            }
        } catch (IOException e) {
            System.out.println("Socket closed: clients bye bye");
        }
    }
}
