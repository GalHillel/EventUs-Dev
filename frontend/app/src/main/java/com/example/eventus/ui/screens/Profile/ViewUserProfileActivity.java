package com.example.eventus.ui.screens.Profile;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;

import androidx.annotation.Nullable;

import com.example.eventus.R;
import com.example.eventus.data.Async;
import com.example.eventus.data.Database;
import com.example.eventus.data.Session;
import com.example.eventus.data.model.UserEventDisplay;
import com.example.eventus.data.model.UserProfile;
import com.example.eventus.databinding.ActivityViewUserProfileBinding;
import com.example.eventus.ui.common.BaseActivity;
import com.example.eventus.ui.recycleViews.EventAdapter;
import com.example.eventus.ui.screens.EventDetails.EventDetailsActivity;
import com.example.eventus.ui.screens.Messages.CreateMessageActivity;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

/** The profile of someone else. For an organizer it also lists the events. */
public class ViewUserProfileActivity extends BaseActivity {
    private static final String USER_ID = "userId";

    private ActivityViewUserProfileBinding binding;
    private EventAdapter adapter;

    private static final class Page {
        UserProfile profile;
        List<UserEventDisplay> events = Collections.emptyList();
    }

    public static void open(Context context, String userId) {
        context.startActivity(new Intent(context, ViewUserProfileActivity.class).putExtra(USER_ID, userId));
    }

    @Override
    protected void create(@Nullable Bundle savedInstanceState) {
        binding = ActivityViewUserProfileBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        adapter = new EventAdapter(event -> EventDetailsActivity.open(this, event.getId()));
        binding.list.setAdapter(adapter);
        binding.backButton.setOnClickListener(v -> finish());
        load();
    }

    private void load() {
        String userId = getIntent().getStringExtra(USER_ID);
        binding.state.showLoading();
        Async.run(this, () -> {
            Page page = new Page();
            page.profile = Database.userProfile(userId);
            if (page.profile.isOrganizer()) {
                page.events = Database.getEventList(userId);
            }
            return page;
        }, this::show, error -> binding.state.showError(error, this::load));
    }

    private void show(Page page) {
        UserProfile profile = page.profile;
        binding.state.hide();
        binding.body.setVisibility(View.VISIBLE);
        ProfileHeader.show(binding.header, profile);
        binding.header.stats.setVisibility(View.GONE);
        if (profile.isOrganizer()) {
            ProfileHeader.showStats(binding.header, profile, page.events);
            List<UserEventDisplay> past = page.events.stream().filter(UserEventDisplay::hasEnded).collect(Collectors.toList());
            Collections.reverse(past);
            adapter.show(new EventAdapter.Rows()
                    .section(getString(R.string.coming_up), page.events.stream().filter(event -> !event.hasEnded()).collect(Collectors.toList()))
                    .section(getString(R.string.past_events), past), false);
        }
        boolean self = profile.get_id().equals(Session.user().get_id());
        binding.sendMessageButton.setVisibility(self ? View.GONE : View.VISIBLE);
        binding.sendMessageButton.setOnClickListener(v -> CreateMessageActivity.open(this, Collections.singletonList(profile), ""));
    }
}
