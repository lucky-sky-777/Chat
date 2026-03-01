package com.thienbao.chat.v1;

import com.thienbao.chat.v1.server.ocsf.AbstractServer;
import com.thienbao.chat.v1.server.ocsf.MainServer;

import java.io.IOException;

public class Server {
    public static void main(String[] args) throws IOException {
        AbstractServer mainServer = new MainServer(8080);
        mainServer.listen();
    }
}