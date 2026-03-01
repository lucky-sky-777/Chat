package com.thienbao.chat.v2.middle.dto.message;

import java.io.Serializable;

public record MessageResponse(String messageSender, String messageReceiver, String messageContent) implements Serializable {}