/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.smgame.common;

/**
 *
 * @author Admin
 */
public enum MessageType {
    // Login & presence
    LOGIN_REQ, LOGIN_OK, LOGIN_FAIL,
    ONLINE_LIST,

    // Rooms
    CREATE_ROOM_REQ, JOIN_ROOM_REQ, LEAVE_ROOM_REQ,
    ROOM_JOINED, ROOM_STATE,

    // Game flow
    START_GAME_REQ, ORDER_PUSH, SUBMIT_REQ, SUBMIT_ACK,
    TIME_LEFT, ROUND_RESULT, ROOM_RESULT,

    ERROR;
}
