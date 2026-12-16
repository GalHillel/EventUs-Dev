package com.example.eventus.data;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.example.eventus.BuildConfig;
import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;

import java.io.IOException;
import java.net.HttpURLConnection;
import java.util.Map;
import java.util.concurrent.TimeUnit;

import okhttp3.HttpUrl;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

/** Sends one request and waits for the answer. Call it from a background thread only, see {@link Async}. */
final class Http {
    private static final MediaType JSON = MediaType.get("application/json");
    private static final Gson GSON = new Gson();
    private static final OkHttpClient CLIENT = new OkHttpClient.Builder()
            .connectTimeout(8, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .build();

    private Http() {
    }

    static String get(String path, @Nullable Map<String, String> query) throws Exception {
        HttpUrl.Builder url = url(path).newBuilder();
        if (query != null) {
            query.forEach(url::addQueryParameter);
        }
        return send(new Request.Builder().url(url.build()));
    }

    static String post(String path, Object body) throws Exception {
        return send(new Request.Builder().url(url(path)).post(json(body)));
    }

    static String post(String path, RequestBody body) throws Exception {
        return send(new Request.Builder().url(url(path)).post(body));
    }

    static void patch(String path, Object body) throws Exception {
        send(new Request.Builder().url(url(path)).patch(json(body)));
    }

    static void delete(String path) throws Exception {
        send(new Request.Builder().url(url(path)).delete());
    }

    static HttpUrl url(String path) {
        return HttpUrl.get(BuildConfig.API_BASE_URL + path);
    }

    private static RequestBody json(Object body) {
        return RequestBody.create(GSON.toJson(body), JSON);
    }

    private static String send(Request.Builder request) throws IOException, ServerSideException {
        String token = Session.token();
        if (token != null) {
            request.header("Authorization", "Bearer " + token);
        }
        try (Response response = CLIENT.newCall(request.build()).execute()) {
            String body = response.body() == null ? "" : response.body().string();
            if (response.isSuccessful()) {
                return body;
            }
            if (response.code() == HttpURLConnection.HTTP_UNAUTHORIZED) {
                Session.expire();
            }
            throw new ServerSideException(response.code(), errorMessage(body));
        }
    }

    /** The server sends {"message": "text"} or, for an invalid form, {"message": ["first", "second"]}. */
    @NonNull
    static String errorMessage(String body) {
        try {
            JsonObject error = JsonParser.parseString(body).getAsJsonObject();
            JsonElement message = error.get("message");
            return (message.isJsonArray() ? message.getAsJsonArray().get(0) : message).getAsString();
        } catch (JsonParseException | IllegalStateException | NullPointerException | IndexOutOfBoundsException e) {
            return "Something went wrong. Try again";
        }
    }

    /** What to tell the user about a failed call. */
    static String describe(Exception e) {
        if (e instanceof ServerSideException) {
            return e.getMessage();
        }
        return e instanceof IOException
                ? "Cannot reach the server. Check your connection and try again"
                : "Something went wrong. Try again";
    }
}
