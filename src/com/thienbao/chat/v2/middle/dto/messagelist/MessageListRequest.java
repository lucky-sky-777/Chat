package com.thienbao.chat.v2.middle.dto.messagelist;

import java.io.Serializable;

public record MessageListRequest(String roomCode) implements Serializable {}