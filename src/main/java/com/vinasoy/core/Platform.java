package com.vinasoy.core;

public enum Platform {
    ANDROID,
    IOS;

    public static Platform from(String value) {
        return Platform.valueOf(value.trim().toUpperCase());
    }
}
