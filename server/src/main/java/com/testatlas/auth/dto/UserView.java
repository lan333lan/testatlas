package com.testatlas.auth.dto;

import com.testatlas.auth.User;

public record UserView(long id, String username, String nickname, String role) {

    public static UserView from(User user) {
        return new UserView(user.getId(), user.getUsername(), user.getNickname(), user.getRole());
    }
}
