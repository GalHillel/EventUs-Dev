package com.example.eventus.data.model;

import androidx.annotation.NonNull;

public class UserProfile extends UserDisplay {
    protected String bio;

    @NonNull
    public String getBio() {
        return bio == null ? "" : bio;
    }
}
