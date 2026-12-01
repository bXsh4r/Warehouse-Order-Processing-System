import java.io.*;
import java.net.*;
import java.util.Scanner;

public class Client {
    public static void main(String[] args) {
        Scanner s = new Scanner(System.in);
        String command = "";

        try (Socket socket = new Socket("localhost", 5000);

                BufferedReader in = new BufferedReader(
                        new InputStreamReader(socket.getInputStream()));

                PrintWriter out = new PrintWriter(socket.getOutputStream(), true);) {

            while (true) {
                System.out.print("Enter a command (LIST, STATUS, ORDER, QUIT): ");
                command = s.nextLine().trim();

                if (command.equalsIgnoreCase("LIST")) {
                    String line = "";
                    out.println(command);

                    // reads lines till "END" line is reached
                    try {
                        System.out.println();
                        while (!(line = in.readLine()).equals("END".trim())) {
                            System.out.println(line);
                        }
                    } catch (Exception e) {
                        System.out.println("Server disconnected. Shutting down...");
                        return;
                    }

                } else if (command.equalsIgnoreCase("STATUS")) {
                    out.println(command);

                    System.out.print("Enter order ID: ");
                    out.println(s.nextLine().trim());

                    String line = "";
                    try {
                        System.out.println();
                        while (!(line = in.readLine()).equals("END".trim())) {
                            System.out.println(line);
                        }
                    } catch (Exception e) {
                        System.out.println("Server disconnected. Shutting down...");
                        return;
                    }

                } else if (command.equalsIgnoreCase("ORDER")) {
                    out.println(command);

                    System.out.print("Enter product ID: ");
                    out.println(s.nextLine().trim());

                    System.out.print("Enter Quantity: ");
                    out.println(s.nextLine().trim());

                    String line = "";
                    try {
                        System.out.println();
                        while (!(line = in.readLine()).equals("END".trim())) {
                            System.out.println(line);
                        }
                    } catch (Exception e) {
                        System.out.println("Server disconnected. Shutting down...");
                        return;
                    }

                } else if (command.equalsIgnoreCase("QUIT")) {
                    out.println(command);
                    break;
                } else {
                    System.out.println("Invalid command: " + "\"" + command + "\"");
                }
            }

        } catch (IOException e) {
            System.out.println("No server found. Shutting down...");
        }
        s.close();
    }
}
