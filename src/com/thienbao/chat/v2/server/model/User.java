package com.thienbao.chat.v2.server.model;

import java.io.Serializable;

public record User(String userName, String hashedPassword) implements Serializable {}