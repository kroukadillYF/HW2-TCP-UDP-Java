import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;

public class CalculatorTCPClient {
    private static final String HOST = "localhost";
    private static final int PORT = 9090;

    public static void main(String[] args) {
        try (
            Socket socket = new Socket(HOST, PORT);
            BufferedReader consoleReader = new BufferedReader(new InputStreamReader(System.in));
            BufferedReader serverIn = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            PrintWriter serverOut = new PrintWriter(socket.getOutputStream(), true)
        ) {
            System.out.println("Connected to server at " + HOST + ":" + PORT);

            String userInput;
            while ((userInput = consoleReader.readLine()) != null) {
                serverOut.println(userInput);

                if (userInput.trim().equals("exit")) {
                    break;
                }

                String response = serverIn.readLine();
                if (response == null) {
                    System.out.println("Server closed the connection.");
                    break;
                }

                System.out.println(userInput + " = " + response);
            }
        } catch (IOException e) {
            System.err.println("Client error: " + e.getMessage());
        }
    }
}