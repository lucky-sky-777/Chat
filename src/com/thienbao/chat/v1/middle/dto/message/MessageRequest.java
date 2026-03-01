package com.thienbao.chat.v1.middle.dto.message;

import java.io.Serializable;

public record MessageRequest(String messageSender, String messageReceiver, String messageContent) implements Serializable {}