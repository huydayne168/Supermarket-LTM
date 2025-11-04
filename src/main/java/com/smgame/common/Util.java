package com.smgame.common;


import java.io.*;


public class Util {
    // Đọc/ghi dòng JSON theo Line-Delimited JSON (mỗi message 1 dòng)
    public static void writeLine(BufferedWriter out, String s) throws IOException {
    out.write(s);
    out.write("\n");
    out.flush();
    }
    public static String readLine(BufferedReader in) throws IOException {
    return in.readLine();
    }
}