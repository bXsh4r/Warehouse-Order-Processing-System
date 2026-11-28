import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.util.Scanner;

public class Client {
    public static void main(String[] args) {
        Scanner s = new Scanner(System.in);
        String command = "";

        try {
            Socket socket = new Socket("localhost", 5000);

            BufferedReader in = new BufferedReader(
                new InputStreamReader(socket.getInputStream())
            );

            PrintWriter out = new PrintWriter(
                socket.getOutputStream(), true
            );

            while (true) {
                System.out.println("Enter a command (LIST, STATUS, QUIT)");
                command = s.nextLine();

                if (command.equalsIgnoreCase("LIST")) {
                    out.println(command);
                    in.readLine();
                }
                else if(command.equalsIgnoreCase("STATUS")) {
                    out.println(command);
                    System.out.println("Enter product ID: ");
                    int id = s.nextInt();
                    out.println(id);
                    s.nextLine();
                }
                else if (command.equalsIgnoreCase("QUIT")) {
                    out.println(command);
                    break;
                }
                else {
                    System.out.println("Invalid command");
                }

                System.out.println("Server: " + in.readLine());
            }

            socket.close();
        } catch (IOException e) {
            e.printStackTrace();
        }
        s.close();
    }
}
