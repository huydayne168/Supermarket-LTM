package com.smgame.server;

import com.google.gson.Gson;
import com.smgame.common.*;
import java.io.*;
import java.net.*;
import java.util.*;
import java.util.concurrent.*;

public class ServerMain {
    public static ClientHandler getHandler(String u){ return online.get(u); }
        public static List<ClientHandler> roomsGetHandlers(Collection<String> users){
        return users.stream().map(online::get).filter(Objects::nonNull).toList();
    }
    
    public static final int PORT = 9099;
    static final Gson G = new Gson();

// Fake account store (username -> password). TODO: thay bằng DB.
    static final Map<String, String> accounts = new ConcurrentHashMap<>();

    static final Map<String, ClientHandler> online = new ConcurrentHashMap<>(); // username -> handler
    static final RoomManager rooms = new RoomManager();

    public static void main(String[] args) throws Exception {
// seed accounts
        accounts.put("alice", "123");
        accounts.put("bob", "123");
        accounts.put("carol", "123");

        try (ServerSocket ss = new ServerSocket(PORT)) {
            System.out.println("Server listening on " + PORT);
            while (true) {
                Socket s = ss.accept();
                new ClientHandler(s, accounts, online, rooms).start();
            }
        }
    }
}
