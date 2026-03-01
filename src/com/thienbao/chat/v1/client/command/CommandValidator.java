package com.thienbao.chat.v1.client.command;

import com.thienbao.chat.v1.client.command.annotation.RequiredJoinedRoom;
import com.thienbao.chat.v1.client.command.annotation.RequiredSignedIn;
import com.thienbao.chat.v1.client.command.annotation.ValidLength;
import com.thienbao.chat.v1.middle.command.Command;

import java.lang.reflect.Modifier;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

public class CommandValidator {

    private static final List<String> REQUIRED_SIGNED_IN_COMMANDS;
    private static final List<String> REQUIRED_JOINED_ROOM_COMMANDS;
    private static final List<String> VALID_COMMAND_PREFIXES;
    private static final Map<String, Integer> VALID_COMMAND_LENGTHS;

    static {
        REQUIRED_SIGNED_IN_COMMANDS = Arrays.stream(Command.class.getDeclaredFields())
                .filter(field -> field.isAnnotationPresent(RequiredSignedIn.class))
                .map(field -> {
                    try {
                        return (String) field.get(null);
                    } catch (IllegalArgumentException | IllegalAccessException e) {
                        return null;
                    }
                })
                .filter(Objects::nonNull)
                .toList();

        REQUIRED_JOINED_ROOM_COMMANDS = Arrays.stream(Command.class.getDeclaredFields())
                .filter(field -> field.isAnnotationPresent(RequiredJoinedRoom.class))
                .map(field -> {
                    try {
                        return (String) field.get(null);
                    } catch (IllegalArgumentException | IllegalAccessException e) {
                        return null;
                    }
                })
                .filter(Objects::nonNull)
                .toList();

        VALID_COMMAND_PREFIXES = Arrays.stream(Command.class.getDeclaredFields())
                .filter(field -> Modifier.isPublic(field.getModifiers()))
                .filter(field -> Modifier.isStatic(field.getModifiers()))
                .filter(field -> Modifier.isFinal(field.getModifiers()))
                .filter(field -> field.getType() == String.class)
                .map(field -> {
                    try {
                        return (String) field.get(null);
                    } catch (IllegalArgumentException | IllegalAccessException e) {
                        return null;
                    }
                })
                .filter(Objects::nonNull)
                .toList();

        VALID_COMMAND_LENGTHS = Arrays.stream(Command.class.getDeclaredFields())
                .filter(field ->  field.isAnnotationPresent(ValidLength.class))
                .collect(Collectors.toMap(
                        field -> {
                            try {
                                return (String) field.get(null);
                            } catch (IllegalArgumentException | IllegalAccessException e) {
                                return null;
                            }
                        },
                        field -> field.getAnnotation(ValidLength.class).value()
                ));
    }

    private static boolean isNotCommand(String command) {
        return !command.startsWith("/");
    }

    public static boolean isRequiredSignedIn(String commandPrefix) {
        if (isNotCommand(commandPrefix)) {
            return false;
        }

        return REQUIRED_SIGNED_IN_COMMANDS.contains(commandPrefix);
    }

    public static boolean isRequiredJoinedRoom(String commandPrefix) {
        if (isNotCommand(commandPrefix)) {
            return false;
        }

        return REQUIRED_JOINED_ROOM_COMMANDS.contains(commandPrefix);
    }

    public static boolean isValidPrefix(String commandPrefix) {
        if (isNotCommand(commandPrefix)) {
            return false;
        }

        return VALID_COMMAND_PREFIXES.contains(commandPrefix);
    }

    public static boolean isValidLength(String commandPrefix, int length) {
        if (isNotCommand(commandPrefix)) {
            return false;
        }

        if (Command.SEND.equals(commandPrefix)) {
            return length >= 2;
        }

        Integer validLength = VALID_COMMAND_LENGTHS.get(commandPrefix);

        if (Objects.equals(validLength, null)) {
            return false;
        }

        return validLength == length;
    }

}