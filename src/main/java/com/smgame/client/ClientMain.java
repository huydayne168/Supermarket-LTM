package com.smgame.client;

public class ClientMain {

    public static void main(String[] args) throws Exception {
        try (NetClient nc = new NetClient("127.0.0.1", 9099)) {
            nc.connect();
            new ConsoleUI(nc).run();
        }
    }
}
