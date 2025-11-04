/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.smgame.common;

import com.google.gson.Gson;
import com.google.gson.annotations.SerializedName;
import java.util.Map;
/**
 *
 * @author Admin
 */
public class Message {
    private static final Gson GSON = new Gson();

    @SerializedName("type")
    public MessageType type;

    @SerializedName("data")
    public Map<String, Object> data;

    public Message() {}
    public Message(MessageType t, Map<String, Object> d){ this.type=t; this.data=d; }

    public String toJson(){ return GSON.toJson(this); }
    public static Message fromJson(String s){ return GSON.fromJson(s, Message.class); }
}
