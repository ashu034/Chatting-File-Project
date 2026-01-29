package Client;
import java.io.*;
import java.net.*;
import java.util.*;

import Utils.FileTransfer;

public class ClientHandler implements Runnable {
    private Socket clientSocket;
    private BufferedReader in;
    private PrintWriter out;
    private String clientName;
    private static final Map<String, ClientHandler> activeClients = Collections.synchronizedMap(new HashMap<>());

    public ClientHandler(Socket clientSocket) {
        this.clientSocket = clientSocket;
        try {
            in = new BufferedReader(new InputStreamReader(clientSocket.getInputStream()));
            out = new PrintWriter(clientSocket.getOutputStream(), true);
        } catch (IOException e) {
            System.err.println("Error initializing I/O streams: " + e.getMessage());
        }
    }

    @Override
    public void run() {
        try {
            // Handle client connection and name setup
            out.println("Enter your name:");
            clientName = in.readLine();
            if (clientName == null || clientName.isEmpty()) {
                clientName = "Anonymous";
            }
            activeClients.put(clientName, this);
            broadcastMessage("Server", clientName + " has joined the chat.");

            String message;
            while ((message = in.readLine()) != null) {
                if (message.startsWith("/sendfile")) {
                    handleFileTransfer(message);
                } else if (message.startsWith("/quit")) {
                    break;
                } else {
                    broadcastMessage(clientName, message);
                }
            }
        } catch (IOException e) {
            System.err.println("Error handling client: " + e.getMessage());
        } finally {
            closeConnection();
        }
    }

    private void handleFileTransfer(String message) {
        try {
            String fileName = message.split(" ")[1];
            File saveTo = new File("server_files/" + fileName);
            FileTransfer.receiveFile(saveTo, clientSocket.getInputStream());
            broadcastMessage("Server", "File received from " + clientName + ": " + fileName);
        } catch (IOException e) {
            System.err.println("Error receiving file: " + e.getMessage());
        }
    }

    private void broadcastMessage(String sender, String message) {
        synchronized (activeClients) {
            for (ClientHandler client : activeClients.values()) {
                client.out.println(sender + ": " + message);
            }
        }
    }

    private void closeConnection() {
        try {
            activeClients.remove(clientName);
            broadcastMessage("Server", clientName + " has left the chat.");
            if (clientSocket != null) clientSocket.close();
            if (in != null) in.close();
            if (out != null) out.close();
        } catch (IOException e) {
            System.err.println("Error closing connection: " + e.getMessage());
        }
    }
}
