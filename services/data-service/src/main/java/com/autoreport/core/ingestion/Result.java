package com.autoreport.core.ingestion;

public record Result<T>(T value, String error) {

    public static <T> Result<T> ok(T value) {
        return new Result<>(value, null);
    }

    public static <T> Result<T> fail(String error) {
        return new Result<>(null, error);
    }

    public boolean isValid() {
        return error == null;
    }
}
