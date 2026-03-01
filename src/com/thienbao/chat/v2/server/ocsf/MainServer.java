package com.thienbao.chat.v2.server.ocsf;

import com.thienbao.chat.v2.middle.Console;
import com.thienbao.chat.v2.middle.command.Command;
import com.thienbao.chat.v2.middle.dto.RequestDTO;
import com.thienbao.chat.v2.middle.dto.ResponseDTO;
import com.thienbao.chat.v2.middle.dto.auth.AuthRequest;
import com.thienbao.chat.v2.middle.dto.auth.AuthResponse;
import com.thienbao.chat.v2.middle.dto.message.MessageRequest;
import com.thienbao.chat.v2.middle.dto.message.MessageResponse;
import com.thienbao.chat.v2.middle.dto.messagelist.MessageListRequest;
import com.thienbao.chat.v2.middle.dto.messagelist.MessageListResponse;
import com.thienbao.chat.v2.middle.dto.room.RoomRequest;
import com.thienbao.chat.v2.middle.dto.room.RoomResponse;
import com.thienbao.chat.v2.server.model.Message;
import com.thienbao.chat.v2.server.model.Room;
import com.thienbao.chat.v2.server.model.User;
import com.thienbao.chat.v2.server.service.AuthService;
import com.thienbao.chat.v2.server.service.MessageService;
import com.thienbao.chat.v2.server.service.RoomService;

import java.util.List;

public class MainServer extends AbstractServer {

    public MainServer(int port) {
        super(port);
    }

    private void send(ConnectionToClient client, Object msg) {
        try {
            client.sendToClient(msg);
        } catch (Exception e) {
            Console.logError("MainServer.send(ConnectionToClient, Object)", e.getMessage());
        }
    }

    private void broadcast(ResponseDTO responseDTO, Iterable<ConnectionToClient> clients) {
        if (clients == null) {
            return;
        }

        clients.forEach(client -> send(client, responseDTO));
    }

    @Override
    protected void clientConnected(ConnectionToClient client) {
        Console.log("Client connected");
    }

    @Override
    protected synchronized void clientDisconnected(ConnectionToClient client) {
        Console.log("Client disconnected");
    }

    @Override
    protected synchronized void clientException(ConnectionToClient client, Throwable exception) {
        Console.log("Client exception: " + exception.getCause());
    }

    @Override
    protected void listeningException(Throwable exception) {
        Console.log("Listening exception: " + exception.getMessage());
    }

    @Override
    protected void serverStarted() {
        Console.log("Server started");
    }

    @Override
    protected void serverStopped() {
        Console.log("Server stopped");
    }

    @Override
    protected void serverClosed() {
        Console.log("Server closed");
    }

    @Override
    protected void handleMessageFromClient(Object msg, ConnectionToClient client) {
        RequestDTO requestDTO = (RequestDTO) msg;
        boolean result = false;

        switch (requestDTO.command()) {
            case (Command.SIGN_UP), (Command.SIGN_IN): {
                AuthRequest authRequest = (AuthRequest) requestDTO.obj();
                User user = new User(authRequest.userName(), authRequest.hashedPassword());

                if (Command.SIGN_UP.equals(requestDTO.command())) {
                    result = AuthService.signUp(user);
                }
                if (Command.SIGN_IN.equals(requestDTO.command())) {
                    result = AuthService.signIn(user);
                }

                AuthResponse authResponse = new AuthResponse(user.userName());
                ResponseDTO responseDTO = new ResponseDTO(result, requestDTO.command(), authResponse);

                send(client, responseDTO);
                break;
            }
            case (Command.SIGN_OUT): {
                RoomService.removeFromRoomIfAny(client);

                ResponseDTO responseDTO = new ResponseDTO(true, requestDTO.command(), null);

                send(client, responseDTO);
                break;
            }
            case (Command.JOIN_ROOM), (Command.LEAVE_ROOM): {
                RoomRequest roomRequest = (RoomRequest) requestDTO.obj();
                Room room = RoomService.getRoom(roomRequest.roomCode());

                if (room != null) {
                    if (Command.JOIN_ROOM.equals(requestDTO.command())) {
                        result = RoomService.addToRoom(client, room.code());
                    }
                    if (Command.LEAVE_ROOM.equals(requestDTO.command())) {
                        result = RoomService.removeFromRoom(client, room.code());
                    }
                }

                RoomResponse roomResponse = new RoomResponse(room != null ? room.name() : null, room != null ? room.code() : null);
                ResponseDTO responseDTO = new ResponseDTO(result, requestDTO.command(), roomResponse);

                send(client, responseDTO);
                break;
            }
            case (Command.CREATE_ROOM): {
                RoomRequest roomRequest = (RoomRequest) requestDTO.obj();
                Room room = new Room(roomRequest.roomName(), roomRequest.roomCode(), roomRequest.roomOwner());

                result = RoomService.createRoom(room);

                RoomResponse roomResponse = new RoomResponse(room.name(), room.code());
                ResponseDTO responseDTO = new ResponseDTO(result, requestDTO.command(), roomResponse);

                send(client, responseDTO);
                break;
            }
            case (Command.GET_MESSAGE_LIST): {
                MessageListRequest messageListRequest = (MessageListRequest) requestDTO.obj();
                String roomCode = messageListRequest.roomCode();

                List<Message> messageList = MessageService.getMessages(roomCode);
                result = messageList != null;

                MessageListResponse messageListResponse = new MessageListResponse(messageList);
                ResponseDTO responseDTO = new ResponseDTO(result, requestDTO.command(), messageListResponse);

                send(client, responseDTO);
                break;
            }
            case (Command.SEND): {
                MessageRequest messageRequest = (MessageRequest) requestDTO.obj();
                Message message = new Message(messageRequest.messageSender(), messageRequest.messageReceiver(), messageRequest.messageContent());

                result = MessageService.send(message);

                MessageResponse messageResponse = new MessageResponse(message.sender(), message.receiver(), message.content());
                ResponseDTO responseDTO = new ResponseDTO(result, requestDTO.command(), messageResponse);

                Iterable<ConnectionToClient> clients = RoomService.getAllRoomClient(message.receiver());
                broadcast(responseDTO, clients);
                break;
            }
        }
    }

}