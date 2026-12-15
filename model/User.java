package model;

import enums.UserTier;

public class User {
    private final String userId;
    public UserTier tier;

    public User(String userId, UserTier tier) {
        this.userId = userId;
        this.tier = tier;
    }

    public String getUserId() {
        return this.userId;
    }
}