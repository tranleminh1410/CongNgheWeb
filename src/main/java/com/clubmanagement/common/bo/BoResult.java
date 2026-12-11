package com.clubmanagement.common.bo;

public class BoResult {

    private final boolean success;
    private final String message;

    private BoResult(boolean success, String message) {
        this.success = success;
        this.message = message;
    }

    public static BoResult ok(String message) {
        return new BoResult(true, message);
    }

    public static BoResult error(String message) {
        return new BoResult(false, message);
    }

    public boolean isSuccess() {
        return success;
    }

    public String getMessage() {
        return message;
    }
}
