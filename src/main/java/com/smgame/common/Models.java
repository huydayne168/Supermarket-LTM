package com.smgame.common;


import java.util.*;


public class Models {
// Categories
    public enum Category { FOOD, DRINK, HOME }


    public static class Product {
        public String id; // e.g. "p_cola"
        public String name; // e.g. "Coca Cola"
        public Category category;
        public String image; // filename/url (client UI dùng)
    }


    public static class OrderItem {
        public String productId;
        public int quantity;
    }


    public static class Order {
        public String orderId;
        public List<OrderItem> items = new ArrayList<>();
    }


    public static class PlayerInfo {
        public String username;
        public boolean busy;
    }


    public static class RoomInfo {
        public String roomId;
        public String host;
        public List<String> members = new ArrayList<>();
        public boolean inGame;
    }


    public static class SubmitLine {
        public String productId;
        public int quantity;
    }


    public static class SubmitPayload {
        public String orderId;
        public List<SubmitLine> lines = new ArrayList<>();
    }


    public static class ScoreEntry {
        public String productId;
        public boolean correct;
    }


    public static class RoundResult {
        public String orderId;
        public int total;
        public int max;
        public List<ScoreEntry> entries = new ArrayList<>();
    }
}