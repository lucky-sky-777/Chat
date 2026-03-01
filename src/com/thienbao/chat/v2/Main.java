package com.thienbao.chat.v2;

import com.thienbao.chat.v2.client.command.CommandProcessor;
import com.thienbao.chat.v2.client.ocsf.MainClient;
import com.thienbao.chat.v2.middle.Console;

public class Main {

    public static void main(String[] args) {
        MainClient mainClient = new MainClient("127.0.0.1", 8080);
        if (!mainClient.open()) {
            throw new RuntimeException("Không thể mở kết nối");
        }

        CommandProcessor cmd = new CommandProcessor(mainClient);
        Console console1 = Console.getInstance();

        console1
                .observe(System.in)
                .addInputListener(new Console.InputListener() {
                    @Override
                    public void onInput(String input) {
                        cmd.sendCommand(input);
                    }

                    @Override
                    public void onError(String message) {
                        Console.log(message);
                    }
                })
                .start();
    }

}