package com.example.eventus.data.model;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.util.HashMap;

/** An event with everything its page shows. */
public class UserEvent extends UserEventDisplay {
    private String description;
    private HashMap<String, Boolean> attendents;

    @NonNull
    public String getDescription() {
        return description == null ? "" : description;
    }

    /** @return true if accepted, false if the request waits for an answer, null if not in the event */
    @Nullable
    public Boolean statusOf(String userId) {
        return attendents.get(userId);
    }
}
