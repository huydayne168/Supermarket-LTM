package com.smgame.server;


import com.google.gson.Gson;
import com.smgame.common.*;
import com.smgame.common.Models.*;
import java.util.*;
import java.util.concurrent.*;


public class RoomManager {
static class Room {
String id; String host; Set<String> members = ConcurrentHashMap.newKeySet();
boolean inGame = false;
GameRoom game;
}


private final Map<String, Room> rooms = new ConcurrentHashMap<>();
private final Map<String, String> user2room = new ConcurrentHashMap<>();
private final Gson G = new Gson();


public String createRoom(String host){
Room r = new Room(); r.id = "R"+UUID.randomUUID().toString().substring(0,6); r.host = host;
rooms.put(r.id, r); return r.id;
}


public boolean addMember(String roomId, String user){
Room r = rooms.get(roomId); if (r==null) return false;
r.members.add(user); user2room.put(user, roomId); return true;
}


public void removeMemberByUser(String user){
String rid = user2room.remove(user); if (rid==null) return; Room r = rooms.get(rid);
if (r!=null){ r.members.remove(user); broadcastRoomState(rid); if (r.members.isEmpty()) rooms.remove(rid); }
}


public String roomOf(String user){ return user2room.get(user); }
public boolean isBusy(String user){ String rid = user2room.get(user); if (rid==null) return false; Room r = rooms.get(rid); return r!=null && r.inGame; }


public void broadcastRoomState(String roomId){
Room r = rooms.get(roomId); if (r==null) return;
Models.RoomInfo info = new Models.RoomInfo();
info.roomId = r.id; info.host = r.host; info.members = new ArrayList<>(r.members); info.inGame = r.inGame;
Message m = new Message(MessageType.ROOM_STATE, Map.of("room", info));
broadcastToRoom(roomId, m);
}


private void broadcastToRoom(String roomId, Message m){
Room r = rooms.get(roomId); if (r==null) return;
ServerMain.roomsGetHandlers(r.members).forEach(h -> h.send(m));
}


public void startGame(String roomId){
Room r = rooms.get(roomId); if (r==null || r.inGame) return; r.inGame = true;
r.game = new GameRoom(roomId, new ArrayList<>(r.members), this);
r.game.start();
}


public void onSubmit(String roomId, String user, Models.SubmitPayload payload){
Room r = rooms.get(roomId); if (r==null || r.game==null) return; r.game.onSubmit(user, payload);
}


// Helpers for accessing handlers from ServerMain
static List<ClientHandler> handlersOf(Collection<String> users){ return users.stream().map(ServerMain::getHandler).filter(Objects::nonNull).toList(); }
}