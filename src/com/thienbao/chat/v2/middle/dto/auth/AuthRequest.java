package com.thienbao.chat.v2.middle.dto.auth;

import java.io.Serializable;

public record AuthRequest(String userName, String hashedPassword) implements Serializable {}