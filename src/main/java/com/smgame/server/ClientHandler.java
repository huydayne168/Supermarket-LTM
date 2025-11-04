package com.smgame.server;


import com.google.gson.Gson;
import com.smgame.common.*;
import com.smgame.common.Models.*;
import java.io.*;
import java.net.Socket;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import static com.smgame.common.Util.*;

public class ClientHandler extends Thread {

    private final Socket sock;
    private final Map<String, String> accounts;
    private final Map<String, ClientHandler> online;
    private final RoomManager rooms;
    private String username = null;
    private BufferedReader in;
    private BufferedWriter out;
    private static final Gson G = new Gson();

    public ClientHandler(Socket sock, Map<String, String> accounts,
            Map<String, ClientHandler> online, RoomManager rooms) {
        this.sock = sock;
        this.accounts = accounts;
        this.online = online;
        this.rooms = rooms;
    }

    @Override
    public void run() {
        try {
            in = new BufferedReader(new InputStreamReader(sock.getInputStream()));
            out = new BufferedWriter(new OutputStreamWriter(sock.getOutputStream()));

            // login loop
            while (username == null) {
                Message m = Message.fromJson(readLine(in));
                if (m.type == MessageType.LOGIN_REQ) {
                    String u = (String) m.data.get("user");
                    String p = (String) m.data.get("pass");
                    if (accounts.containsKey(u) && accounts.get(u).equals(p) && !online.containsKey(u)) {
                        username = u;
                        online.put(u, this);
                        writeLine(out, new Message(MessageType.LOGIN_OK, Map.of("user", u)).toJson());
                        broadcastOnlineList();
                    } else {
                        writeLine(out, new Message(MessageType.LOGIN_FAIL, Map.of("reason", "invalid or already online")).toJson());
                    }
                }
            
        
    
}
            // after login
            String line;
            while ((line = readLine(in)) != null) {
                Message m = Message.fromJson(line);
                switch (m.type) {
                    case CREATE_ROOM_REQ -> {
                        String roomId = rooms.createRoom(username);
                        rooms.addMember(roomId, username);
                        send(new Message(MessageType.ROOM_JOINED, Map.of("roomId", roomId)));
                        rooms.broadcastRoomState(roomId);
                    }
                    case JOIN_ROOM_REQ -> {
                        String roomId = (String) m.data.get("roomId");
                        if (rooms.addMember(roomId, username)) {
                            send(new Message(MessageType.ROOM_JOINED, Map.of("roomId", roomId)));
                            rooms.broadcastRoomState(roomId);
                        } else {
                            sendError("join failed");
                        }
                    }
                    case LEAVE_ROOM_REQ -> {
                        rooms.removeMemberByUser(username);
                    }
                    case START_GAME_REQ -> {
                        String roomId = rooms.roomOf(username);
                        if (roomId != null) {
                            rooms.startGame(roomId);
                        } else {
                            sendError("not in room");
                        }
                    }
                    case SUBMIT_REQ -> {
                        String roomId = rooms.roomOf(username);
                        if (roomId != null) {
                            rooms.onSubmit(roomId, username, G.fromJson(G.toJson(m.data), SubmitPayload.class));
                        }
                    }
                    default -> {
                    }
                }
            }
        } catch (Exception e) {
            System.out.println("Client error: " + e.getMessage());
        } finally {
            try {
                if (username != null) {
                    online.remove(username);
                }
                sock.close();
            } catch (Exception ignored) {
            }
            rooms.removeMemberByUser(username);
            broadcastOnlineList();
        }
}
    void send(Message msg) {
        try {
            writeLine(out, msg.toJson());
        } catch (IOException e) {
            /* ignore */ }
    }

    void sendError(String reason) {
        send(new Message(MessageType.ERROR, Map.of("reason", reason)));
    }

    void broadcastOnlineList() {
        List<PlayerInfo> list = online.keySet().stream().map(u -> {
            PlayerInfo p = new PlayerInfo();
            p.username = u;
            p.busy = rooms.isBusy(u);
            return p;
        }).toList();
        Message m = new Message(MessageType.ONLINE_LIST, Map.of("players", list));
        online.values().forEach(h -> h.send(m));
    }
}
