// TODO: improve reading in LIST and STATUS commands

import java.io.*;
import java.net.*;
import java.util.Scanner;

public class Client {
    public static void main(String[] args) {
        Scanner s = new Scanner(System.in);
        String command = "";

        try {
            Socket socket = new Socket("localhost", 5000);

            BufferedReader in = new BufferedReader(
                    new InputStreamReader(socket.getInputStream()));

            PrintWriter out = new PrintWriter(socket.getOutputStream(), true);

            while (true) {
                System.out.println("Enter a command (LIST, STATUS, QUIT)");
                command = s.nextLine();

                if (command.equalsIgnoreCase("LIST")) {
                    String line = "";
                    out.println(command);

                    // reads lines till "END" line is reached
                    while(!(line = in.readLine()).equals("END".trim())) {
                        System.out.println(line);
                    }

                    System.out.println();
                } else if (command.equalsIgnoreCase("STATUS")) {
                    String line = "";
                    out.println(command);

                    System.out.println("Enter order ID:");
                    String orderID = s.nextLine();
                    out.println(orderID);

                    while(!(line = in.readLine()).equals("END".trim())) {
                        System.out.println(line);
                    }

                    System.out.println();
                } else if (command.equalsIgnoreCase("ORDER")) {
                    String line = "";
                    out.println(command);

                    System.out.println("Enter product ID:");
                    String productID = s.nextLine();
                    out.println(productID);

                    System.out.println("Enter Quantity:");
                    String quantity = s.nextLine();
                    out.println(quantity);

                    while (!(line = in.readLine()).equals("END".trim())) {
                        System.out.println(line);
                    }

                } else if (command.equalsIgnoreCase("QUIT")) {
                    out.println(command);
                    break;
                } else {
                    System.out.println("Invalid command: " + "\"" + command + "\"");
                }
            }

            in.close();
            out.close();
            socket.close();
        } catch (IOException e) {
            e.printStackTrace();
        }
        s.close();
    }
}
