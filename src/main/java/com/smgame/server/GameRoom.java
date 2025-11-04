package com.smgame.server;

import com.google.gson.Gson;
import com.smgame.common.*;
import com.smgame.common.Models.*;
import java.util.*;
import java.util.concurrent.*;

public class GameRoom {

    private final String roomId;
    private final List<String> members;
    private final RoomManager mgr;
    private final Map<String, SubmitPayload> submissions = new ConcurrentHashMap<>();
    private final ScheduledExecutorService ses = Executors.newSingleThreadScheduledExecutor();
    private final Gson G = new Gson();

    private Order currentOrder;
    private final int ROUND_SECONDS = 30; // theo yêu cầu

    public GameRoom(String roomId, List<String> members, RoomManager mgr) {
        this.roomId = roomId;
        this.members = members;
        this.mgr = mgr;
    }

    public void start() {
// tạo order và gửi xuống
        currentOrder = OrderGenerator.randomOrder();
        Message orderMsg = new Message(MessageType.ORDER_PUSH, Map.of("order", currentOrder));
        broadcast(orderMsg);

// countdown
        for (int i = ROUND_SECONDS; i >= 0; i--) {
            int t = i;
            ses.schedule(() -> broadcast(new Message(MessageType.TIME_LEFT, Map.of("sec", t))), ROUND_SECONDS - i, TimeUnit.SECONDS);
        }

// auto close & score
        ses.schedule(this::closeAndScore, ROUND_SECONDS, TimeUnit.SECONDS);
    }

    public void onSubmit(String user, SubmitPayload payload) {
        if (payload == null || payload.orderId == null || !payload.orderId.equals(currentOrder.orderId)) {
            return;
        }
        submissions.put(user, payload);
// gửi ACK
        broadcastTo(user, new Message(MessageType.SUBMIT_ACK, Map.of("ok", true)));
    }

    private void closeAndScore() {
// chấm điểm mỗi user
        for (String u : members) {
            SubmitPayload sp = submissions.get(u);
            RoundResult rr = ScoreEngine.score(currentOrder, sp);
            broadcast(new Message(MessageType.ROUND_RESULT, Map.of("user", u, "result", rr)));
        }
// room xong round -> thả trạng thái
// (demo 1 round). Có thể lặp nhiều round nếu muốn.
    }

    private void broadcast(Message m) {
        ServerMain.roomsGetHandlers(members).forEach(h -> h.send(m));
    }

    private void broadcastTo(String user, Message m) {
        ClientHandler h = ServerMain.getHandler(user);
        if (h != null) {
            h.send(m);
        }
    }
}
