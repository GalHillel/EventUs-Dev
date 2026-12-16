package com.example.eventus.data;

import android.content.Context;
import android.content.SharedPreferences;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.eventus.data.model.LoggedInUser;
import com.google.gson.Gson;

/** The signed-in user and the token. Kept in private storage, so the app opens where the user left it. */
public final class Session {
    private static final String TOKEN = "token";
    private static final String USER = "user";
    private static final Gson GSON = new Gson();
    private static final MutableLiveData<Boolean> EXPIRED = new MutableLiveData<>(false);

    private static SharedPreferences store;
    private static volatile String token;
    private static volatile LoggedInUser user;

    /** What the server returns for a sign-in and for a sign-up. */
    static final class Data {
        String token;
        LoggedInUser user;
    }

    private Session() {
    }

    public static void init(Context context) {
        store = context.getSharedPreferences("session", Context.MODE_PRIVATE);
        token = store.getString(TOKEN, null);
        user = GSON.fromJson(store.getString(USER, null), LoggedInUser.class);
    }

    static LoggedInUser start(Data data) {
        token = data.token;
        EXPIRED.postValue(false);
        save(data.user);
        return data.user;
    }

    public static void save(LoggedInUser newUser) {
        user = newUser;
        store.edit().putString(TOKEN, token).putString(USER, GSON.toJson(newUser)).apply();
    }

    public static void end() {
        token = null;
        user = null;
        store.edit().clear().apply();
    }

    /** The server no longer accepts the token. {@link #expired()} sends the user back to the sign-in. */
    static void expire() {
        if (token != null) {
            end();
            EXPIRED.postValue(true);
        }
    }

    public static LiveData<Boolean> expired() {
        return EXPIRED;
    }

    public static boolean isActive() {
        return token != null && user != null;
    }

    @Nullable
    public static String token() {
        return token;
    }

    @NonNull
    public static LoggedInUser user() {
        return user;
    }
}
