package Client;

import javax.swing.*;

import Utils.FileTransfer;

import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.*;
import java.net.Socket;

public class ClientGUI {
    private PrintWriter out;
    private Socket socket;
    private JTextArea chatArea;

    public ClientGUI() {
        // GUI Setup
        JFrame frame = new JFrame("Chat Application");
        chatArea = new JTextArea(20, 40);
        JTextField inputField = new JTextField(30);
        JButton sendButton = new JButton("Send");
        JButton sendFileButton = new JButton("Send File");

        chatArea.setEditable(false);
        JPanel panel = new JPanel();
        panel.add(inputField);
        panel.add(sendButton);
        panel.add(sendFileButton);

        frame.add(new JScrollPane(chatArea), BorderLayout.CENTER);
        frame.add(panel, BorderLayout.SOUTH);
        frame.pack();
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setVisible(true);

        try {
            // Initialize Socket and Streams
            socket = new Socket("localhost", 12345);
            out = new PrintWriter(socket.getOutputStream(), true);

            // Start a Thread to Listen to Messages
            new Thread(() -> {
                try (BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()))) {
                    String msg;
                    while ((msg = in.readLine()) != null) {
                        chatArea.append(msg + "\n");
                    }
                } catch (IOException ex) {
                    ex.printStackTrace();
                }
            }).start();

            // Send Button Action
            sendButton.addActionListener(_ -> {
                String message = inputField.getText();
                out.println(message);
                chatArea.append("Me: " + message + "\n");
                inputField.setText("");
            });

            // Send File Button Action
            sendFileButton.addActionListener(new ActionListener() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    JFileChooser fileChooser = new JFileChooser();
                    int returnValue = fileChooser.showOpenDialog(null);
                    if (returnValue == JFileChooser.APPROVE_OPTION) {
                        File file = fileChooser.getSelectedFile();
                        try {
                            // Notify the server about the file
                            out.println("/sendfile " + file.getName());

                            // Send the file using FileTransfer utility
                            FileTransfer.sendFile(file, socket.getOutputStream());

                            // Update chat area
                            chatArea.append("File sent: " + file.getName() + "\n");
                        } catch (IOException ex) {
                            chatArea.append("Error sending file: " + ex.getMessage() + "\n");
                            ex.printStackTrace();
                        }
                    }
                }
            });

        } catch (IOException ex) {
            chatArea.append("Error connecting to server: " + ex.getMessage() + "\n");
            ex.printStackTrace();
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(ClientGUI::new);
    }
}
