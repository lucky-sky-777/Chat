package com.thienbao.chat.v1.middle.dto.room;

import java.io.Serializable;

public record RoomRequest(String roomName, String roomCode, String roomOwner) implements Serializable {}