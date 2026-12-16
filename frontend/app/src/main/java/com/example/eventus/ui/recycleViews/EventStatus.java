package com.example.eventus.ui.recycleViews;

import android.content.Context;
import android.view.View;
import android.widget.TextView;

import androidx.core.content.ContextCompat;

import com.example.eventus.R;
import com.example.eventus.data.Session;
import com.example.eventus.data.model.UserEventDisplay;

/** The small label of an event. Magenta asks the user for something, blue only informs. */
public final class EventStatus {
    private final String text;
    private final boolean attention;

    private EventStatus(String text, boolean attention) {
        this.text = text;
        this.attention = attention;
    }

    public static EventStatus of(UserEventDisplay event, Context context) {
        boolean mine = event.getCreatorId().equals(Session.user().get_id());
        if (mine && event.getPending() > 0 && !event.hasEnded()) {
            return new EventStatus(context.getResources().getQuantityString(R.plurals.requests_waiting, event.getPending(), event.getPending()), true);
        }
        if (!mine && event.isGoing()) {
            return event.hasEnded()
                    ? new EventStatus(context.getString(R.string.status_rate), true)
                    : new EventStatus(context.getString(R.string.status_going), false);
        }
        if (!mine && event.isWaiting()) {
            return new EventStatus(context.getString(R.string.status_requested), true);
        }
        return new EventStatus(event.isPrivate() ? context.getString(R.string.status_private) : "", false);
    }

    public void show(TextView view) {
        view.setVisibility(text.isEmpty() ? View.GONE : View.VISIBLE);
        view.setText(text);
        view.setBackgroundResource(attention ? R.drawable.bg_chip_attention : R.drawable.bg_chip);
        view.setTextColor(ContextCompat.getColor(view.getContext(), attention ? R.color.on_magenta_soft : R.color.on_sky_soft));
    }
}
