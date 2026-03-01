package com.thienbao.chat.v1;

import java.util.Objects;

public class Session {

    private static String userName;

    public static void setUserName(String userName) {
        Session.userName = userName;
    }

    public static String getUserName() {
        return userName;
    }

    private static String currentRoomCode;

    public static void setCurrentRoomCode(String currentRoomCode) {
        Session.currentRoomCode = currentRoomCode;
    }

    public static String getCurrentRoomCode() {
        return currentRoomCode;
    }

    private static String sendMode;

    public static void setSendMode(String sendMode) {
        Session.sendMode = sendMode;
    }

    public static String getSendMode() {
        return sendMode;
    }

    public static boolean isNotJoinedRoom() {
        return Objects.equals(currentRoomCode, null);
    }

    public static boolean isNotSignedIn() {
        return Objects.equals(userName, null);
    }

    public static void signOut() {
        userName = null;
        currentRoomCode = null;
        sendMode = null;
    }

}