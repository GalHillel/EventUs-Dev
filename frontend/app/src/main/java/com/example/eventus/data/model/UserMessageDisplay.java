package com.example.eventus.data.model;

import androidx.annotation.Nullable;

import java.util.Date;

/** One message in the inbox. */
public class UserMessageDisplay {
    protected String _id;
    protected UserDisplay[] sender_id;
    protected String title;
    protected Date date_sent;
    private transient boolean read;

    public String get_id() {
        return _id;
    }

    /** Null if the account of the sender no longer exists. */
    @Nullable
    public UserDisplay getSender() {
        return sender_id.length > 0 ? sender_id[0] : null;
    }

    public String getSenderName() {
        UserDisplay sender = getSender();
        return sender == null ? "Deleted account" : sender.getName();
    }

    public String getTitle() {
        return title;
    }

    public Date getDate() {
        return date_sent;
    }

    public boolean isRead() {
        return read;
    }

    public void setRead(boolean read) {
        this.read = read;
    }
}
