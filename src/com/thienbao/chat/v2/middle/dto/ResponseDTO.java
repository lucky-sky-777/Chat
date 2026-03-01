package com.thienbao.chat.v2.middle.dto;

import java.io.Serializable;

public record ResponseDTO(boolean result, String command, Serializable obj) implements Serializable {}