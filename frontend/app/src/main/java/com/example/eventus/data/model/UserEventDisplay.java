package com.example.eventus.data.model;

import java.io.Serializable;
import java.util.Date;

/** One event in a list. */
public class UserEventDisplay implements Serializable {
    protected String _id;
    protected String name;
    protected String location;
    protected String creator_id;
    protected String creator_name;
    protected Date date;
    protected boolean isPrivate;
    protected float rating;
    protected int num_ratings;
    protected int going;
    protected int pending;
    protected Boolean accepted;

    public String getId() {
        return _id;
    }

    public String getName() {
        return name;
    }

    public String getLocation() {
        return location;
    }

    public String getCreatorId() {
        return creator_id;
    }

    public String getCreatorName() {
        return creator_name;
    }

    public Date getDate() {
        return date;
    }

    public boolean isPrivate() {
        return isPrivate;
    }

    public float getRating() {
        return rating;
    }

    public int getRatingCount() {
        return num_ratings;
    }

    /** Guests, without the organizer. */
    public int getGoing() {
        return going;
    }

    /** Requests that wait for an answer. Only the organizer gets a number other than 0. */
    public int getPending() {
        return pending;
    }

    public boolean isGoing() {
        return Boolean.TRUE.equals(accepted);
    }

    public boolean isWaiting() {
        return Boolean.FALSE.equals(accepted);
    }

    public boolean hasEnded() {
        return !date.after(new Date());
    }
}
