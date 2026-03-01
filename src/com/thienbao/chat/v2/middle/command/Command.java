package com.thienbao.chat.v2.middle.command;

import com.thienbao.chat.v2.client.command.annotation.RequiredJoinedRoom;
import com.thienbao.chat.v2.client.command.annotation.RequiredSignedIn;
import com.thienbao.chat.v2.client.command.annotation.ValidLength;

public final class Command {

    @ValidLength(1)
    @RequiredSignedIn
    @RequiredJoinedRoom
    public static final String GET_MESSAGE_LIST = "/getmessagelist";

    @ValidLength(3)
    public static final String SIGN_UP = "/signup";

    @ValidLength(3)
    public static final String SIGN_IN = "/signin";

    @ValidLength(1)
    @RequiredSignedIn
    public static final String SIGN_OUT = "/signout";

    @ValidLength(1)
    @RequiredSignedIn
    public static final String CURRENT_USER = "/current-user";

    @ValidLength(2)
    @RequiredSignedIn
    public static final String CREATE_ROOM = "/create-room";

    @ValidLength(2)
    @RequiredSignedIn
    public static final String JOIN_ROOM = "/join-room";

    @ValidLength(2)
    @RequiredSignedIn
    @RequiredJoinedRoom
    public static final String LEAVE_ROOM = "/leave-room";

    @RequiredSignedIn
    @RequiredJoinedRoom
    public static final String SEND = "/send";

    @ValidLength(2)
    @RequiredSignedIn
    @RequiredJoinedRoom
    public static final String SEND_MODE = "/send-mode";

    @ValidLength(1)
    public static final String EXIT = "/exit";

}
