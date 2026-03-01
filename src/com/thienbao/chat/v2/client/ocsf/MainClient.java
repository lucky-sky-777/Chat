package com.thienbao.chat.v2.client.ocsf;

import com.thienbao.chat.v2.Session;
import com.thienbao.chat.v2.middle.Console;
import com.thienbao.chat.v2.middle.command.Command;
import com.thienbao.chat.v2.middle.dto.ResponseDTO;
import com.thienbao.chat.v2.middle.dto.auth.AuthResponse;
import com.thienbao.chat.v2.middle.dto.message.MessageResponse;
import com.thienbao.chat.v2.middle.dto.messagelist.MessageListResponse;
import com.thienbao.chat.v2.middle.dto.room.RoomResponse;
import com.thienbao.chat.v2.server.model.Message;

import java.io.Serializable;
import java.util.List;

@SuppressWarnings("SpellCheckingInspection")
public class MainClient extends AbstractClient {

    public MainClient(String host, int port) {
        super(host, port);
    }

    public void send(Serializable obj) {
        try {
            sendToServer(obj);
        } catch (Exception e) {
            Console.logError("MainClient.send(Serializable)", e.getMessage());
        }
    }

    public boolean open() {
        try {
            openConnection();
            return true;
        } catch (Exception ignored) {
        }
        return false;
    }

    public boolean close() {
        try {
            if (isConnected()) {
                closeConnection();
                return true;
            }
        } catch (Exception ignored) {
        }
        return false;
    }

    @Override
    protected void handleMessageFromServer(Object msg) {
        ResponseDTO responseDTO = (ResponseDTO) msg;
        boolean result = responseDTO.result();
        String command = responseDTO.command();

        String log = null;

        switch (command) {
            case (Command.SIGN_UP): {
                if (result) {
                    log = "Đăng ký thành công";
                } else {
                    log = "Đăng ký thất bại";
                }
                break;
            }
            case (Command.SIGN_IN): {
                if (result) {
                    AuthResponse authResponse = (AuthResponse) responseDTO.obj();
                    Session.setUserName(authResponse.userName());

                    log = "Đăng nhập thành công";
                } else {
                    log = "Đăng nhập thất bại";
                }
                break;
            }
            case (Command.SIGN_OUT): {
                Session.signOut();

                log = "Đăng xuất thành công";
                break;
            }
            case (Command.CREATE_ROOM): {
                if (result) {
                    RoomResponse roomResponse = (RoomResponse) responseDTO.obj();

                    log = "Tạo phòng thành công, mã phòng: " + roomResponse.roomCode();
                } else {
                    log = "Tạo phòng thất bại";
                }
                break;
            }
            case (Command.JOIN_ROOM): {
                if (result) {
                    RoomResponse roomResponse = (RoomResponse) responseDTO.obj();
                    Session.setCurrentRoomCode(roomResponse.roomCode());

                    log = "Tham gia phòng thành công, tên phòng: " + roomResponse.roomName();
                } else {
                    log = "Tham gia phòng thất bại";
                }
                break;
            }
            case (Command.LEAVE_ROOM): {
                if (result) {
                    RoomResponse roomResponse = (RoomResponse) responseDTO.obj();
                    Session.setCurrentRoomCode(null);

                    log = "Rời phòng thành công, tên phòng: " + roomResponse.roomName();
                } else {
                    log = "Rời phòng thất bại";
                }
                break;
            }
            case (Command.GET_MESSAGE_LIST): {
                if (result) {
                    MessageListResponse messageListResponse = (MessageListResponse) responseDTO.obj();
                    List<Message> messageList = messageListResponse.messageList();
                    messageList.forEach(message -> {
                        Console.log(message.sender() + ": " + message.content());
                    });
                } else {
                    log = "Không thể lấy danh sách tin nhắn";
                }
                break;
            }
            case (Command.SEND): {
                if (result) {
                    MessageResponse messageResponse = (MessageResponse) responseDTO.obj();

                    log = messageResponse.messageSender() + ": " + messageResponse.messageContent();
                }
                break;
            }
        }

        Console.log(log);
    }

}