import java.io.IOException;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.nio.charset.StandardCharsets;
import java.util.Random;

public class QuoteUDPServer {
    private static final int PORT = 8080;
    private static final int BUFFER_SIZE = 1024;

    private static final String[] QUOTES = {
        "Be yourself, everyone else is already taken.",
        "You only live once, but if you do it right, once is enough.",
        "In the middle of difficulty lies opportunity.",
        "In life, if you don’t risk anything, you risk everything",
        "It’s better to know and be disappointed than to never know and always wonder.",
        "The best way to predict the future is to invent it. - Alan Kay"
    };

    public static void main(String[] args) {
        Random random = new Random();
        byte[] receiveBuffer = new byte[BUFFER_SIZE];

        System.out.println("Quote UDP Server listening on port " + PORT);

        try (DatagramSocket socket = new DatagramSocket(PORT)) {
            while (true) {
                DatagramPacket requestPacket = new DatagramPacket(receiveBuffer, receiveBuffer.length);
                socket.receive(requestPacket);

                String message = new String(
                    requestPacket.getData(),
                    requestPacket.getOffset(),
                    requestPacket.getLength(),
                    StandardCharsets.UTF_8
                ).trim();

                InetAddress clientAddress = requestPacket.getAddress();
                int clientPort = requestPacket.getPort();

                if ("exit".equalsIgnoreCase(message)) {
                    System.out.println("Received exit from " + clientAddress + ":" + clientPort);
                    continue;
                }

                System.out.println("Request received from " + clientAddress + ":" + clientPort + " -> " + message);

                if ("GET".equalsIgnoreCase(message)) {
                    String randomQuote = QUOTES[random.nextInt(QUOTES.length)];
                    byte[] responseBytes = randomQuote.getBytes(StandardCharsets.UTF_8);
                    DatagramPacket responsePacket = new DatagramPacket(
                        responseBytes,
                        responseBytes.length,
                        clientAddress,
                        clientPort
                    );
                    socket.send(responsePacket);
                } else {
                    String errorMsg = "Unsupported command. Send GET or exit.";
                    byte[] responseBytes = errorMsg.getBytes(StandardCharsets.UTF_8);
                    DatagramPacket responsePacket = new DatagramPacket(
                        responseBytes,
                        responseBytes.length,
                        clientAddress,
                        clientPort
                    );
                    socket.send(responsePacket);
                }
            }
        } catch (IOException e) {
            System.err.println("Server error: " + e.getMessage());
        }
    }
}