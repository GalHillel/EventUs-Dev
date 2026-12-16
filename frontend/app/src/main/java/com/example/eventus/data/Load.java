package com.example.eventus.data;

import androidx.annotation.Nullable;

/** What a screen shows: loading, an error, or data. Old data stays visible while new data loads. */
public final class Load<T> {
    @Nullable
    public final T data;
    @Nullable
    public final String error;

    private Load(@Nullable T data, @Nullable String error) {
        this.data = data;
        this.error = error;
    }

    public static <T> Load<T> loading() {
        return new Load<>(null, null);
    }

    public static <T> Load<T> of(T data) {
        return new Load<>(data, null);
    }

    public static <T> Load<T> failed(String error) {
        return new Load<>(null, error);
    }

    public boolean isLoading() {
        return data == null && error == null;
    }
}
