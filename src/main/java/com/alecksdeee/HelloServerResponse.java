package com.alecksdeee;

public enum HelloServerResponse {
    Success(7),
    NeedUpdate(8);

    private final int code;

    HelloServerResponse(int code) {
        this.code = code;
    }

    public int getCode() {
        return code;
    }

    public static HelloServerResponse fromCode(int code) {
        for (HelloServerResponse resp : values()) {
            if (resp.code == code) return resp;
        }
        throw new IllegalArgumentException("Unknown HelloServerResponse code: " + code);
    }
}