package com.thienbao.chat.v1.middle.dto.auth;

import java.io.Serializable;

public record AuthRequest(String userName, String hashedPassword) implements Serializable {}