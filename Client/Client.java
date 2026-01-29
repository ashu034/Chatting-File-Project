package Client;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;

// Client.java or ClientGUI.java


public class Client {
    public static void main(String[] args) {
        try {
            Socket socket = new Socket("localhost", 12345); // Connect to the server
            BufferedReader userInput = new BufferedReader(new InputStreamReader(System.in)); // User input
            PrintWriter out = new PrintWriter(socket.getOutputStream(), true); // Output stream to server

            System.out.println("Connected to the server. Type your message:");
            
            // Continuously read messages from the user and send to server
            while (true) {
                String message = userInput.readLine();
                if (message.equalsIgnoreCase("exit")) {
                    System.out.println("Disconnecting...");
                    break;
                }
                out.println(message); // Send message to the server
            }
            socket.close(); // Close the connection
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
