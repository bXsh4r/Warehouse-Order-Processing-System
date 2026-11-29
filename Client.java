import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.util.Scanner;

public class Client {
    public static void main(String[] args) {
        final int BUFFER_SIZE = 512;
        Scanner s = new Scanner(System.in);
        String command = "";
        // character buffer to read all concnents from BufferedReader
        // instead of line by line via readLine()
        // on the previous iteration: you'd have to type "LIST" multiple
        // times to get the entire catalog
        char[] cbuf = new char[BUFFER_SIZE];
        try {
            Socket socket = new Socket("localhost", 5000);

            BufferedReader in = new BufferedReader(
                    new InputStreamReader(socket.getInputStream()));

            PrintWriter out = new PrintWriter(socket.getOutputStream(), true);

            while (true) {
                System.out.println("Enter a command (LIST, STATUS, QUIT)");
                command = s.nextLine();

                if (command.equalsIgnoreCase("LIST")) {
                    out.println(command);

                    // reading everything from the server's socket and
                    // knowing how many characters have been read
                    int msg = in.read(cbuf);

                    // StringBuilder is used to append the read buffer into
                    // a variable to be printed
                    System.out.println(new StringBuilder().append(cbuf, 0, msg));
                } else if (command.equalsIgnoreCase("STATUS")) {
                    out.println(command);
                    System.out.print("Enter product ID: ");
                    // sends the integer immediately to the socket
                    // don't use nextInt() it keeps the newline in the
                    // stdin buffer which is read on the next iteration
                    // of the while loop that causes an invalid input
                    out.println(s.nextLine());
                    int msg = in.read(cbuf);
                    System.out.println(new StringBuilder().append(cbuf, 0, msg));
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
