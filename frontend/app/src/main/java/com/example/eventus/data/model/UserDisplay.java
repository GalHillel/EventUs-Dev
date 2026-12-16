package com.example.eventus.data.model;

import androidx.annotation.NonNull;

import java.io.Serializable;

public class UserDisplay implements Serializable {
    public static final String ORGANIZER = "Organizer";
    public static final String PARTICIPANT = "Participant";

    protected String _id;
    protected String name;
    protected String user_type;
    protected String profile_pic;

    public String get_id() {
        return _id;
    }

    public String getName() {
        return name;
    }

    public boolean isOrganizer() {
        return ORGANIZER.equals(user_type);
    }

    /** Empty when the user has no picture. */
    @NonNull
    public String getProfile_pic() {
        return profile_pic == null ? "" : profile_pic;
    }
}
