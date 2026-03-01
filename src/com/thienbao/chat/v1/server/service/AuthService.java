package com.thienbao.chat.v1.server.service;

import com.thienbao.chat.v1.server.model.User;

public class AuthService {

    public static boolean signIn(User user) {
        if (!UserService.isUserExists(user.userName())) {
            return false;
        }

        return user.hashedPassword().equals(UserService.getHashedPasswordOf(user.userName()));
    }

    public static boolean signUp(User user) {
        return UserService.createUser(user);
    }

}