package com.smgame.client;

import com.smgame.common.*;
import java.io.*;
import java.net.Socket;
import java.util.concurrent.*;
import static com.smgame.common.Util.*;

public class NetClient implements AutoCloseable {
    private final String host;
    private final int port;
    private Socket sock;
    private BufferedReader in;
    private BufferedWriter out;
    private final BlockingQueue<Message> inbox = new LinkedBlockingQueue<>();

    public NetClient(String host, int port) {
        this.host = host;
        this.port = port;
    }

    public void connect() throws Exception {
        sock = new Socket(host, port);
        in = new BufferedReader(new InputStreamReader(sock.getInputStream()));
        out = new BufferedWriter(new OutputStreamWriter(sock.getOutputStream()));
// reader thread
        Thread t = new Thread(() -> {
            try {
                String line;
                while ((line = readLine(in)) != null) {
                    inbox.offer(Message.fromJson(line));
                }
            } catch (Exception ignored) {
            }
        });
        t.setDaemon(true);
        t.start();
    }

    public void send(Message m) throws IOException {
        writeLine(out, m.toJson());
    }

    public Message take() throws InterruptedException {
        return inbox.take();
    }

    public Message poll(long ms) {
        try {
            return inbox.poll(ms, TimeUnit.MILLISECONDS);
        } catch (InterruptedException e) {
            return null;
        }
    }

    @Override
    public void close() throws Exception {
        if (sock != null) {
            sock.close();
        }
    }
}
