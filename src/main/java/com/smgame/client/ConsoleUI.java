package com.smgame.client;

import com.google.gson.Gson;
import com.smgame.common.*;
import com.smgame.common.Models.*;
import java.util.*;

public class ConsoleUI {

    private final NetClient nc;
    private final Gson G = new Gson();

    public ConsoleUI(NetClient nc) {
        this.nc = nc;
    }

    public void run() throws Exception {
        Scanner sc = new Scanner(System.in);

        System.out.print("Username: ");
        String u = sc.nextLine();
        System.out.print("Password: ");
        String p = sc.nextLine();

        nc.send(new Message(MessageType.LOGIN_REQ, Map.of("user", u, "pass", p)));
        Message m = nc.take();
        if (m.type != MessageType.LOGIN_OK) {
            System.out.println("Login fail");
            return;
        }
        System.out.println("Login OK as " + u);

        // show online list asynchronously
        new Thread(() -> {
            while (true) {
                Message msg = nc.poll(100);
                if (msg == null) {
                    continue;
                }
                switch (msg.type) {
                    case ONLINE_LIST ->
                        System.out.println("ONLINE: " + G.toJson(msg.data));
                    case ROOM_STATE ->
                        System.out.println("ROOM: " + G.toJson(msg.data));
                    case ORDER_PUSH ->
                        System.out.println("ORDER: " + G.toJson(msg.data));
                    case TIME_LEFT ->
                        System.out.println("TIME LEFT: " + msg.data.get("sec"));
                    case ROUND_RESULT ->
                        System.out.println("RESULT: " + G.toJson(msg.data));
                    case SUBMIT_ACK ->
                        System.out.println("SUBMITTED");
                    case ERROR ->
                        System.out.println("ERROR: " + msg.data.get("reason"));
                    default -> {
                    }
                }
            }
        }).start();

// simple command loop
        System.out.println("Commands: create | join <roomId> | start | submit | quit");
        while (true) {
            System.out.print("> ");
            String line = sc.nextLine();
            if (line.equals("create")) {
                nc.send(new Message(MessageType.CREATE_ROOM_REQ, Map.of()));
            } else if (line.startsWith("join ")) {
                nc.send(new Message(MessageType.JOIN_ROOM_REQ, Map.of("roomId", line.substring(5))));
            } else if (line.equals("start")) {
                nc.send(new Message(MessageType.START_GAME_REQ, Map.of()));
            } else if (line.equals("submit")) {
// Demo nhập tay (đúng thứ tự): pid:qty,pid:qty,...
                System.out.println("Enter lines (e.g. p_cola:2,p_banana:1)");
                String s = sc.nextLine();
                Models.SubmitPayload sp = new Models.SubmitPayload();
// orderId sẽ lấy từ lần ORDER_PUSH gần nhất => tạm yêu cầu user dán vào cho gọn demo
                System.out.print("orderId: ");
                sp.orderId = sc.nextLine();
                if (!s.isBlank()) {
                    for (String tok : s.split(",")) {
                        String[] kv = tok.trim().split(":");
                        if (kv.length != 2) {
                            continue;
                        }
                        Models.SubmitLine sl = new Models.SubmitLine();
                        sl.productId = kv[0];
                        sl.quantity = Integer.parseInt(kv[1]);
                        sp.lines.add(sl);
                    }
                }
                nc.send(new Message(MessageType.SUBMIT_REQ, Map.of("orderId", sp.orderId, "lines", sp.lines)));
            } else if (line.equals("quit")) {
                break;
            }
        }
    }
}
