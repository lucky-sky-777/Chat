package com.thienbao.chat.v2.client.command;

import com.thienbao.chat.v2.Session;
import com.thienbao.chat.v2.client.ocsf.MainClient;
import com.thienbao.chat.v2.middle.Console;
import com.thienbao.chat.v2.middle.command.Command;
import com.thienbao.chat.v2.middle.dto.RequestDTO;
import com.thienbao.chat.v2.middle.dto.auth.AuthRequest;
import com.thienbao.chat.v2.middle.dto.message.MessageRequest;
import com.thienbao.chat.v2.middle.dto.messagelist.MessageListRequest;
import com.thienbao.chat.v2.middle.dto.room.RoomRequest;
import com.thienbao.chat.v2.middle.util.CodeGenerator;
import com.thienbao.chat.v2.middle.util.Hasher;

import java.util.Objects;

public class CommandProcessor {

    private final MainClient client;

    public CommandProcessor(MainClient client) {
        this.client = client;
    }

    public void sendCommand(String command) {
        if (!command.startsWith(Command.SEND_MODE)) {
            if (Objects.equals(Session.getSendMode(), "1")) {
                command = "/send " + command;
            }
        }

        String[] commandParts = command.trim().split("\\s+");
        String commandPrefix = commandParts[0];

        boolean isValidPrefix = CommandValidator.isValidPrefix(commandPrefix);
        boolean isValidLength = CommandValidator.isValidLength(commandPrefix, commandParts.length);

        if (!isValidPrefix || !isValidLength) {
            Console.log("Yêu cầu không hợp lệ");
            return;
        }

        if (Session.isNotSignedIn()) {
            if (CommandValidator.isRequiredSignedIn(commandPrefix)) {
                Console.log("Chưa đăng nhập");
                return;
            }
        }

        if (Session.isNotJoinedRoom()) {
            if (CommandValidator.isRequiredJoinedRoom(commandPrefix)) {
                Console.log("Chưa tham gia phòng");
                return;
            }
        }

        switch (commandPrefix) {
            case (Command.SIGN_UP), (Command.SIGN_IN): {
                String userName = commandParts[1];
                String password = commandParts[2];

                client.send(
                        new RequestDTO(
                                commandPrefix,
                                new AuthRequest(userName, Hasher.hash(password, Hasher.Algorithm.SHA_512))
                        )
                );

                break;
            }
            case (Command.SIGN_OUT): {

                client.send(
                        new RequestDTO(
                                commandPrefix,
                                new AuthRequest(Session.getUserName(), null)
                        )
                );

                break;
            }
            case (Command.JOIN_ROOM), (Command.LEAVE_ROOM): {
                String roomCode = commandParts[1];

                client.send(
                        new RequestDTO(
                                commandPrefix,
                                new RoomRequest(null, roomCode, null)
                        )
                );

                break;
            }
            case (Command.CREATE_ROOM): {
                String roomName = commandParts[1];

                client.send(
                        new RequestDTO(
                                Command.CREATE_ROOM,
                                new RoomRequest(roomName, CodeGenerator.generate(6), Session.getUserName())
                        )
                );

                break;
            }
            case (Command.GET_MESSAGE_LIST): {

                client.send(
                        new RequestDTO(
                                Command.GET_MESSAGE_LIST,
                                new MessageListRequest(Session.getCurrentRoomCode())
                        )
                );

                break;
            }
            case (Command.SEND): {
                String messageContent = command.substring(command.indexOf(" ") + 1);

                client.send(
                        new RequestDTO(
                                Command.SEND,
                                new MessageRequest(Session.getUserName(), Session.getCurrentRoomCode(), messageContent)
                        )
                );

                break;
            }
            case (Command.SEND_MODE): {
                String mode = commandParts[1];
                Session.setSendMode(mode);
                switch (Session.getSendMode()) {
                    case ("0"): {
                        Console.log("Đã tắt chế độ gửi nhanh");
                        break;
                    }
                    case ("1"): {
                        Console.log("Đã bật chế độ gửi nhanh");
                        break;
                    }
                }
                break;
            }
            case (Command.CURRENT_USER): {
                Console.log("Người dùng hiện tại: " + Session.getUserName());
                break;
            }
            case (Command.EXIT): {
                System.exit(0);
                break;
            }
        }
    }

}