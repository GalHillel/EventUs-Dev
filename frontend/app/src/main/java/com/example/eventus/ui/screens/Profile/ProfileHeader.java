package com.example.eventus.ui.screens.Profile;

import android.view.View;
import android.widget.TextView;

import com.example.eventus.R;
import com.example.eventus.data.model.UserEventDisplay;
import com.example.eventus.data.model.UserProfile;
import com.example.eventus.databinding.ViewProfileBinding;
import com.example.eventus.ui.common.Avatars;

import java.util.List;
import java.util.Locale;

/** The top of a profile, the same for the user and for other people. */
public final class ProfileHeader {
    private ProfileHeader() {
    }

    public static void show(ViewProfileBinding header, UserProfile profile) {
        header.cover.setEvent(profile.get_id());
        Avatars.show(header.avatar, profile.getName(), profile.getProfile_pic());
        header.name.setText(profile.getName());
        header.role.setText(profile.isOrganizer() ? R.string.role_organizer : R.string.role_participant);
        header.bio.setText(profile.getBio().isEmpty() ? header.getRoot().getContext().getString(R.string.no_bio) : profile.getBio());
    }

    /** An organizer has a rating. A participant has requests and events to rate. */
    public static void showStats(ViewProfileBinding header, UserProfile profile, List<UserEventDisplay> events) {
        header.stats.setVisibility(View.VISIBLE);
        long upcoming = events.stream().filter(event -> !event.hasEnded() && event.isGoing() || !event.hasEnded() && profile.isOrganizer()).count();
        long past = events.stream().filter(UserEventDisplay::hasEnded).count();
        stat(header.statOne, header.statOneLabel, String.valueOf(upcoming), R.string.stat_upcoming);
        if (profile.isOrganizer()) {
            stat(header.statTwo, header.statTwoLabel, String.valueOf(past), R.string.stat_past);
            stat(header.statThree, header.statThreeLabel, rating(events), R.string.stat_rating);
        } else {
            long waiting = events.stream().filter(event -> !event.hasEnded() && event.isWaiting()).count();
            long toRate = events.stream().filter(event -> event.hasEnded() && event.isGoing()).count();
            stat(header.statTwo, header.statTwoLabel, String.valueOf(waiting), R.string.stat_requested);
            stat(header.statThree, header.statThreeLabel, String.valueOf(toRate), R.string.stat_to_rate);
        }
    }

    /** The average of all votes, so an event with many votes weighs more. */
    static String rating(List<UserEventDisplay> events) {
        int votes = events.stream().mapToInt(UserEventDisplay::getRatingCount).sum();
        double total = events.stream().mapToDouble(event -> event.getRating() * event.getRatingCount()).sum();
        return votes == 0 ? "–" : String.format(Locale.ENGLISH, "%.1f", total / votes);
    }

    private static void stat(TextView value, TextView label, String text, int labelText) {
        value.setText(text);
        label.setText(labelText);
    }
}
