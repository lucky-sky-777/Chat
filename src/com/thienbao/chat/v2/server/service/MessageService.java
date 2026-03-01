package com.thienbao.chat.v2.server.service;

import com.thienbao.chat.v2.middle.util.FileUtils;
import com.thienbao.chat.v2.server.model.Message;

import java.io.File;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class MessageService {

    public static final String MESSAGE_PATH = "server" + File.separator + "room";

    public static boolean send(Message message) {
        File messageFile = new File(MESSAGE_PATH + File.separator + message.receiver() + File.separator + "message");

        long timestamp = System.currentTimeMillis();
        String messageFileName = timestamp + ".txt";

        if (FileUtils.isNotExists(messageFile.getAbsolutePath())) {
            if (!FileUtils.createDirectory(messageFile.getAbsolutePath())) {
                return false;
            }
        }

        if (!FileUtils.createFile(messageFile.getAbsolutePath() + File.separator + messageFileName)) {
            return false;
        }

        if (!FileUtils.write(messageFile.getAbsolutePath() + File.separator + messageFileName, message.sender() + "\n" + message.receiver() + "\n" + message.content())) {
            return false;
        }

        return true;
    }

    public static List<Message> getMessages(String roomCode) {
        File messageFile = new File(MESSAGE_PATH + File.separator + roomCode + File.separator + "message");
        if (FileUtils.isNotExists(messageFile.getAbsolutePath())) {
            return null;
        }

        File[] messageFiles = messageFile.listFiles();
        assert messageFiles != null;
        if (messageFiles.length == 0) {
            return new ArrayList<>();
        }

        List<Message> messages = new ArrayList<>();
        Arrays.stream(messageFiles).forEach(file -> {
            String messageData  = FileUtils.read(file.getAbsolutePath());
            String[] parts = messageData.split("\\R");
            Message message = new Message(parts[0], parts[1], parts[2]);
            messages.add(message);
        });

        return messages;
    }

}