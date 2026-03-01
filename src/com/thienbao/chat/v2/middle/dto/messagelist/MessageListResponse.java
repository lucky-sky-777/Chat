package com.thienbao.chat.v2.middle.dto.messagelist;

import com.thienbao.chat.v2.server.model.Message;

import java.io.Serializable;
import java.util.List;

public record MessageListResponse(List<Message> messageList) implements Serializable {}