package dev.sorokin.eventnotificator.config;

public final class RedisKeys {

    public static String unreadCounter(Long userId) {
        return "notif:unread:" + userId;
    }

    private RedisKeys() {}
}