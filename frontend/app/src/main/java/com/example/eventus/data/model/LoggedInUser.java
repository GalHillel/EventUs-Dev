package com.example.eventus.data.model;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

public class LoggedInUser extends UserProfile {
    private HashMap<String, Boolean> messages;

    /** Message id -> was it read. */
    @NonNull
    public Map<String, Boolean> getMessages() {
        return messages == null ? Collections.emptyMap() : messages;
    }

    /** A null value means that the field did not change. */
    public void update(@Nullable String name, @Nullable String bio, @Nullable String profilePic) {
        this.name = name == null ? this.name : name;
        this.bio = bio == null ? this.bio : bio;
        this.profile_pic = profilePic == null ? this.profile_pic : profilePic;
    }
}
