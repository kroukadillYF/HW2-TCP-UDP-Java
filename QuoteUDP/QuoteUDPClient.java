import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.nio.charset.StandardCharsets;

public class QuoteUDPClient {
    private static final String HOST = "localhost";
    private static final int SERVER_PORT = 8080;
    private static final int BUFFER_SIZE = 2048;

    public static void main(String[] args) {
        try (
            DatagramSocket socket = new DatagramSocket();
            BufferedReader consoleReader = new BufferedReader(new InputStreamReader(System.in))
        ) {
            InetAddress serverAddress = InetAddress.getByName(HOST);
            byte[] receiveBuffer = new byte[BUFFER_SIZE];

            System.out.println("UDP client ready. Type GET to request a quote or EXIT to quit.");

            String input;
            while ((input = consoleReader.readLine()) != null) {
                String command = input.trim();
                byte[] sendBytes = command.getBytes(StandardCharsets.UTF_8);

                DatagramPacket sendPacket = new DatagramPacket(
                    sendBytes,
                    sendBytes.length,
                    serverAddress,
                    SERVER_PORT
                );
                socket.send(sendPacket);

                if ("exit".equalsIgnoreCase(command)) {
                    System.out.println("Exiting client...");
                    break;
                }

                DatagramPacket receivePacket = new DatagramPacket(receiveBuffer, receiveBuffer.length);
                socket.receive(receivePacket);

                String quote = new String(
                    receivePacket.getData(),
                    receivePacket.getOffset(),
                    receivePacket.getLength(),
                    StandardCharsets.UTF_8
                );
                System.out.println(quote);
            }
        } catch (IOException e) {
            System.err.println("Client error: " + e.getMessage());
        }
    }
}