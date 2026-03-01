package com.thienbao.chat.v2.server.service;

import com.thienbao.chat.v2.middle.util.FileUtils;
import com.thienbao.chat.v2.server.model.Room;
import com.thienbao.chat.v2.server.ocsf.ConnectionToClient;

import java.io.File;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.concurrent.ConcurrentHashMap;

public class RoomService {

    public static final String ROOM_PATH = "server" + File.separator + "room";

    public static boolean createRoom(Room room) {
        if (isRoomExists(room.code())) {
            return false;
        }

        File roomFile = new File(ROOM_PATH + File.separator + room.code());

        String roomPath = roomFile.getAbsolutePath();
        if (!FileUtils.createDirectory(roomPath)) {
            return false;
        }

        String dataPath = getDataPathOf(room.code());
        if (!FileUtils.createFile(dataPath)) {
            FileUtils.delete(roomPath);
            return false;
        }

        if (!FileUtils.write(dataPath, room.name() + "\n" + room.code() + "\n" + room.owner())) {
            FileUtils.delete(roomPath);
            return false;
        }

        return true;
    }

    public static String getDataPathOf(String roomCode) {
        return ROOM_PATH + File.separator + roomCode + File.separator + "data.txt";
    }

    public static boolean isRoomExists(String roomCode) {
        return FileUtils.isExists(ROOM_PATH + File.separator + roomCode);
    }

    public static Room getRoom(String roomCode) {
        File roomFile = new File(getDataPathOf(roomCode));
        String roomPath = roomFile.getAbsolutePath();

        if (FileUtils.isNotExists(roomPath)) {
            return null;
        }

        String roomData = FileUtils.read(roomPath);
        String[] parts = roomData.split("\\R");
        if (parts.length != 3) {
            return null;
        }

        return new Room(parts[0], parts[1], parts[2]);
    }

    private static final ConcurrentHashMap<String, HashSet<ConnectionToClient>> roomCode_clientSet = new ConcurrentHashMap<>();
    private static final ConcurrentHashMap<String, String> clientName_roomCode = new ConcurrentHashMap<>();

    public static HashSet<ConnectionToClient> getAllRoomClient(String roomCode) {
        return roomCode_clientSet.get(roomCode);
    }

    public static synchronized boolean addToRoom(ConnectionToClient client, String roomCode) {
        if (roomCode == null) {
            return false;
        }

        String currentRoomCode = clientName_roomCode
                .getOrDefault(client.getName(), null);
        if (currentRoomCode != null) {
            return false;
        }

        boolean addedClientToClientSet = roomCode_clientSet
                .computeIfAbsent(
                        roomCode,
                        k -> new LinkedHashSet<>()
                )
                .add(client);
        if (!addedClientToClientSet) {
            return false;
        }

        String previousValue = clientName_roomCode.put(client.getName(), roomCode);
        return previousValue == null;
    }

    public static synchronized boolean removeFromRoom(ConnectionToClient client, String roomCode) {
        if (roomCode == null) {
            return false;
        }

        String currentRoomCode = clientName_roomCode
                .getOrDefault(client.getName(), null);
        if (currentRoomCode == null || !currentRoomCode.equals(roomCode)) {
            return false;
        }

        boolean removedClientFromClientSet = roomCode_clientSet
                .getOrDefault(
                        roomCode,
                        new LinkedHashSet<>()
                )
                .remove(client);
        if (!removedClientFromClientSet) {
            return false;
        }

        String previousValue = clientName_roomCode.remove(client.getName());
        return previousValue != null;
    }

    public static synchronized boolean removeFromRoomIfAny(ConnectionToClient client) {
        return removeFromRoom(client, clientName_roomCode.get(client.getName()));
    }

}