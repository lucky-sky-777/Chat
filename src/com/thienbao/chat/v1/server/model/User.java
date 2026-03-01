package com.thienbao.chat.v1.server.model;

import java.io.Serializable;

public record User(String userName, String hashedPassword) implements Serializable {}