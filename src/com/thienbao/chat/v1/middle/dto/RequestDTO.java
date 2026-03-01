package com.thienbao.chat.v1.middle.dto;

import java.io.Serializable;

public record RequestDTO(String command, Serializable obj) implements Serializable {}