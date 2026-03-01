package com.thienbao.chat.v1.server.service;

import com.thienbao.chat.v1.server.model.Message;
import com.thienbao.chat.v1.middle.util.FileUtils;

import java.io.File;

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

        if (!FileUtils.write(messageFile.getAbsolutePath() + File.separator + messageFileName, message.content())) {
            return false;
        }

        return true;
    }

}