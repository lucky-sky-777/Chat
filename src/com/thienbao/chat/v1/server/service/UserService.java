package com.thienbao.chat.v1.server.service;

import com.thienbao.chat.v1.server.model.User;
import com.thienbao.chat.v1.middle.util.FileUtils;
import com.thienbao.chat.v1.middle.util.StringUtils;

import java.io.File;

public class UserService {

    public static final String USER_PATH = "server" + File.separator + "user";

    public static boolean createUser(User user) {
        if (isUserExists(user.userName())) {
            return false;
        }

        File userFile = new File(USER_PATH + File.separator + user.userName());

        String userPath = userFile.getAbsolutePath();
        if (!FileUtils.createDirectory(userPath)) {
            return false;
        }

        String passwordPath = getPasswordPathOf(user.userName());
        if (!FileUtils.createFile(passwordPath)) {
            FileUtils.delete(userPath);
            return false;
        }

        if (!FileUtils.write(passwordPath, user.hashedPassword())) {
            FileUtils.delete(userPath);
            return false;
        }

        return true;
    }

    private static String getPasswordPathOf(String userName) {
        return USER_PATH + File.separator + userName + File.separator + "password.txt";
    }

    public static String getHashedPasswordOf(String userName) {
        File passwordFile = new File(getPasswordPathOf(userName));

        try {
            return FileUtils.read(passwordFile.getAbsolutePath());
        } catch (Exception e) {
            return StringUtils.EMPTY;
        }
    }

    public static boolean isUserExists(String userName) {
        return FileUtils.isExists(USER_PATH + File.separator + userName);
    }

}