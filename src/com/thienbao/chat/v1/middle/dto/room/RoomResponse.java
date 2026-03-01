package com.thienbao.chat.v1.middle.dto.room;

import java.io.Serializable;

public record RoomResponse(String roomName, String roomCode) implements Serializable {}