package com.thienbao.chat.v2.middle;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.ArrayList;

public class Console {

    private static Console INSTANCE = null;

    private Console() {}

    public static Console getInstance() {
        if (INSTANCE == null) {
            INSTANCE = new Console();
        }
        return INSTANCE;
    }

    private boolean exit = false;
    private boolean started = false;

    public interface InputListener {
        void onInput(String input);
        default void onError(String message) {}
    }

    private InputStream inputStream;
    private ArrayList<InputListener> inputListeners = new ArrayList<>();

    public Console observe(InputStream inputStream) {
        this.inputStream = inputStream;
        return this;
    }

    public Console addInputListener(InputListener inputListener) {
        inputListeners.add(inputListener);
        return this;
    }

    public void start() {
        if (inputStream == null) {
            return;
        }

        if (!started) {
            new Thread(new Runnable() {
                @Override
                public void run() {
                    start(inputStream);
                }
            }).start();
        }
    }

    public void release() {
        stop();
    }

    private void start(InputStream inputStream) {
        if (inputStream == null) {
            return;
        }

        started = true;

        BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(inputStream));

        String line;
        try {
            while ((line = bufferedReader.readLine()) != null) {
                if (exit) {
                    break;
                }
                for (InputListener inputListener : inputListeners) {
                    inputListener.onInput(line);
                }
            }
        } catch (IOException e) {
            for (InputListener inputListener : inputListeners) {
                inputListener.onError(e.getMessage());
            }
        }
    }

    private void stop() {
        started = false;
        exit = true;
    }

    public static void log(Object object) {
        if (object == null) {
            return;
        }
        System.out.println(object);
    }

    public static void logError(String location, String errorMessage) {
        System.out.println("Error at [" + location + "] => " + errorMessage);
    }

}