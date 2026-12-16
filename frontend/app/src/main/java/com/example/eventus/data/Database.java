package com.example.eventus.data;

import com.bumptech.glide.load.model.GlideUrl;
import com.bumptech.glide.load.model.LazyHeaders;
import com.example.eventus.data.model.LoggedInUser;
import com.example.eventus.data.model.UserDisplay;
import com.example.eventus.data.model.UserEvent;
import com.example.eventus.data.model.UserEventDisplay;
import com.example.eventus.data.model.UserMessage;
import com.example.eventus.data.model.UserMessageDisplay;
import com.example.eventus.data.model.UserProfile;
import com.google.gson.Gson;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;

import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.RequestBody;

/** Every call the app makes to the API. All of them block, so run them with {@link Async}. */
public class Database {
    private static final Gson GSON = new Gson();

    private Database() {
    }

    // Account

    public static LoggedInUser register(String name, String email, String password, String userType) throws Exception {
        return startSession("users/register", Map.of("name", name, "email", email, "password", password, "user_type", userType));
    }

    public static LoggedInUser login(String email, String password, String userType) throws Exception {
        return startSession("users/login", Map.of("email", email, "password", password, "user_type", userType));
    }

    private static LoggedInUser startSession(String path, Map<String, String> body) throws Exception {
        return Session.start(GSON.fromJson(Http.post(path, body), Session.Data.class));
    }

    /** Sends only the fields that changed and updates the saved session. */
    public static LoggedInUser editUser(Map<String, String> changes) throws Exception {
        LoggedInUser user = Session.user();
        Http.patch("users/" + user.get_id() + "/edit", changes);
        user.update(changes.get("name"), changes.get("bio"), changes.get("profile_pic"));
        Session.save(user);
        return user;
    }

    /** @return the id to save in the field profile_pic */
    public static String uploadProfilePic(byte[] jpeg) throws Exception {
        RequestBody image = RequestBody.create(jpeg, MediaType.get("image/jpeg"));
        return Http.post("profilepics", new MultipartBody.Builder()
                .setType(MultipartBody.FORM)
                .addFormDataPart("icon", "picture.jpg", image)
                .build());
    }

    /** Glide downloads the picture by itself and caches it. An id never changes its content. */
    public static GlideUrl profilePic(String pictureId) {
        return new GlideUrl(Http.url("profilepics/" + pictureId).toString(),
                new LazyHeaders.Builder().addHeader("Authorization", () -> "Bearer " + Session.token()).build());
    }

    public static UserProfile userProfile(String userId) throws Exception {
        return GSON.fromJson(Http.get("users/" + userId + "/profile", null), UserProfile.class);
    }

    // Events

    public static List<UserEventDisplay> searchEvents(String text) throws Exception {
        return list(Http.get("events/search", Map.of("q", text)), UserEventDisplay[].class);
    }

    public static List<UserEventDisplay> getEventList(String userId) throws Exception {
        return list(Http.get("users/" + userId + "/events", null), UserEventDisplay[].class);
    }

    public static UserEvent loadEvent(String eventId) throws Exception {
        return GSON.fromJson(Http.get("events/" + eventId + "/info", null), UserEvent.class);
    }

    public static List<UserDisplay> getUserList(String eventId) throws Exception {
        return list(Http.get("events/" + eventId + "/users", null), UserDisplay[].class);
    }

    /** Fields: name, date (ISO 8601, UTC), location, description, isPrivate. */
    public static UserEvent addEvent(Map<String, Object> fields) throws Exception {
        return GSON.fromJson(Http.post("events/create", fields), UserEvent.class);
    }

    public static void editEvent(String eventId, Map<String, Object> fields) throws Exception {
        Http.patch("events/" + eventId + "/edit", fields);
    }

    public static void deleteEvent(String eventId) throws Exception {
        Http.delete("events/" + eventId);
    }

    public static void joinEvent(String eventId) throws Exception {
        Http.patch("events/" + eventId + "/joinEvent", Collections.emptyMap());
    }

    public static void acceptUser(String eventId, String userId) throws Exception {
        Http.patch("events/" + eventId + "/acceptuser", Map.of("_id", userId));
    }

    /** Leaves an event, cancels a request, or lets the organizer remove someone. */
    public static void exitEvent(String userId, String eventId) throws Exception {
        Http.patch("users/" + userId + "/exitEvent", Map.of("_id", eventId));
    }

    public static void rateEvent(String eventId, float rating) throws Exception {
        Http.patch("users/" + Session.user().get_id() + "/rate", Map.of("_id", eventId, "rating", rating));
    }

    // Messages

    public static List<UserMessageDisplay> getMessageInbox() throws Exception {
        String path = "users/" + Session.user().get_id();
        Map<String, Boolean> read = GSON.fromJson(Http.get(path + "/messageField", null), LoggedInUser.class).getMessages();
        List<UserMessageDisplay> messages = list(Http.get(path + "/messages", null), UserMessageDisplay[].class);
        messages.forEach(message -> message.setRead(Boolean.TRUE.equals(read.get(message.get_id()))));
        return messages;
    }

    /** The server marks the message as read. */
    public static UserMessage loadMessage(String messageId) throws Exception {
        return GSON.fromJson(Http.get("messages/" + messageId + "/info", null), UserMessage.class);
    }

    public static void sendMessage(List<String> receiverIds, String title, String content) throws Exception {
        Http.post("messages", Map.of("receiver_ids", receiverIds, "title", title, "content", content));
    }

    public static void removeMessage(String messageId) throws Exception {
        Http.patch("users/" + Session.user().get_id() + "/removeMessage", Map.of("_id", messageId));
    }

    private static <T> List<T> list(String json, Class<T[]> type) {
        return Arrays.asList(GSON.fromJson(json, type));
    }
}
