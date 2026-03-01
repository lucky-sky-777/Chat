package com.thienbao.chat.v2.server.model;

import java.io.Serializable;

public record Message(String sender, String receiver, String content) implements Serializable {}