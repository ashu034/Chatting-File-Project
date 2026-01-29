package Server;

import java.io.*;
import java.util.*;

public class ChatRoom {
    @SuppressWarnings("unused")
    private String roomName;
    private Set<PrintWriter> users = new HashSet<>();

    public ChatRoom(String roomName) {
        this.roomName = roomName;
    }

    public void addUser(PrintWriter user) {
        users.add(user);
    }

    public void removeUser(PrintWriter user) {
        users.remove(user);
    }

    public void broadcast(String message) {
        for (PrintWriter user : users) {
            user.println(message);
        }
    }
}
