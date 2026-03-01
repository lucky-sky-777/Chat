package com.thienbao.chat.v2.server.model;

import java.io.Serializable;

public record Room(String name, String code, String owner) implements Serializable {}