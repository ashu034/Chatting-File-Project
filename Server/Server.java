package Server;
import java.io.*;
import java.net.ServerSocket;
import java.net.Socket;


public class Server {
    public static void main(String[] args) {
        try (ServerSocket serverSocket = new ServerSocket(12345)) {
            System.out.println("Server started on port 12345.");
            while (true) {
                Socket clientSocket = serverSocket.accept(); // Accept client connections
                System.out.println("Client connected: " + clientSocket.getInetAddress());

                // Start a new thread for handling this client
                new Thread(new ClientHandler(clientSocket)).start();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}



// ClientHandler.java
class ClientHandler implements Runnable {
    private Socket clientSocket;

    public ClientHandler(Socket clientSocket) {
        this.clientSocket = clientSocket;
    }

    @Override
    public void run() {
        try {
            BufferedReader in = new BufferedReader(new InputStreamReader(clientSocket.getInputStream())); // Input stream from client
            String message;
            while ((message = in.readLine()) != null) { // Continuously read messages
                System.out.println("Message received from client: " + message); // Print to console
                // You can also broadcast this message to other clients if needed
            }
        } catch (IOException e) {
            e.printStackTrace();
        } finally {
            try {
                clientSocket.close(); // Close client connection
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }
}
