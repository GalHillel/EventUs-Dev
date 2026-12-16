package com.example.eventus.ui.screens.EventDetails;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.viewpager2.adapter.FragmentStateAdapter;

import com.example.eventus.R;
import com.example.eventus.data.Load;
import com.example.eventus.data.Session;
import com.example.eventus.data.model.UserDisplay;
import com.example.eventus.data.model.UserEvent;
import com.example.eventus.databinding.ActivityEventDetailsBinding;
import com.example.eventus.ui.common.BaseActivity;
import com.example.eventus.ui.screens.Messages.CreateMessageActivity;
import com.example.eventus.ui.screens.UserMainScreen.EditEventActivity;
import com.google.android.material.badge.BadgeDrawable;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.tabs.TabLayout;
import com.google.android.material.tabs.TabLayoutMediator;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

/** One event: the cover, two tabs, and the actions that fit the user and the state of the event. */
public class EventDetailsActivity extends BaseActivity {
    private static final String EVENT_ID = "eventId";
    private static final String JUST_PUBLISHED = "justPublished";
    private static final long CLOSE_DELAY_MS = 900;

    private ActivityEventDetailsBinding binding;
    private EventViewModel model;
    private String eventId;

    public static void open(Context context, String eventId) {
        context.startActivity(intent(context, eventId));
    }

    /** Right after publishing. */
    public static void openNew(Context context, String eventId) {
        context.startActivity(intent(context, eventId).putExtra(JUST_PUBLISHED, true));
    }

    private static Intent intent(Context context, String eventId) {
        return new Intent(context, EventDetailsActivity.class).putExtra(EVENT_ID, eventId);
    }

    @Override
    protected void create(@Nullable Bundle savedInstanceState) {
        binding = ActivityEventDetailsBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        eventId = getIntent().getStringExtra(EVENT_ID);
        model = new ViewModelProvider(this).get(EventViewModel.class);

        binding.cover.setEvent(eventId);
        binding.backButton.setOnClickListener(v -> finish());
        binding.viewPager.setAdapter(new FragmentStateAdapter(this) {
            @NonNull
            @Override
            public Fragment createFragment(int position) {
                return position == 0 ? new EventDetailsTabFragment() : new EventParticipantsTabFragment();
            }

            @Override
            public int getItemCount() {
                return 2;
            }
        });
        new TabLayoutMediator(binding.tabLayout, binding.viewPager, (tab, position) ->
                tab.setText(position == 0 ? R.string.details : R.string.people)).attach();

        model.page().observe(this, this::show);
        model.busy().observe(this, busy -> binding.mainButton.setEnabled(!busy));
        model.notice().observe(this, notice -> {
            if (notice.take()) {
                toast(notice.resource == 0 ? notice.text : getString(notice.resource));
            }
        });
        model.closed().observe(this, closed -> {
            if (closed) {
                // Long enough to read the message.
                binding.getRoot().postDelayed(this::finish, CLOSE_DELAY_MS);
            }
        });
        if (savedInstanceState == null && getIntent().getBooleanExtra(JUST_PUBLISHED, false)) {
            toast(R.string.event_published);
        }
    }

    @Override
    protected View bottomBar() {
        return binding.actions;
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (model != null) {
            model.load(eventId);
        }
    }

    private void show(Load<EventViewModel.Page> load) {
        boolean ready = load.data != null;
        int visibility = ready ? View.VISIBLE : View.INVISIBLE;
        binding.header.setVisibility(visibility);
        binding.tabLayout.setVisibility(visibility);
        binding.viewPager.setVisibility(visibility);
        if (load.isLoading()) {
            binding.state.showLoading();
        } else if (!ready) {
            binding.state.showError(load.error, () -> model.load(eventId));
        } else {
            binding.state.hide();
            showEvent(load.data);
            showActions(load.data);
        }
    }

    private void showEvent(EventViewModel.Page page) {
        UserEvent event = page.event;
        binding.eventName.setText(event.getName());
        binding.ratingText.setVisibility(event.getRatingCount() > 0 ? View.VISIBLE : View.GONE);
        binding.ratingText.setText(getResources().getQuantityString(
                R.plurals.ratings, event.getRatingCount(), event.getRating(), event.getRatingCount()));

        int label = statusLabel(page);
        binding.status.setVisibility(label == 0 ? View.GONE : View.VISIBLE);
        if (label != 0) {
            boolean attention = label == R.string.status_requested || label == R.string.private_event;
            binding.status.setText(label);
            binding.status.setBackgroundResource(attention ? R.drawable.bg_chip_attention : R.drawable.bg_chip);
            binding.status.setTextColor(getColor(attention ? R.color.on_magenta_soft : R.color.on_sky_soft));
        }

        TabLayout.Tab people = binding.tabLayout.getTabAt(1);
        people.setText(page.hidesPeople()
                ? getString(R.string.people)
                : getString(R.string.people_count, page.people.size() - page.waiting()));
        BadgeDrawable badge = people.getOrCreateBadge();
        badge.setBackgroundColor(getColor(R.color.magenta));
        badge.setBadgeTextColor(getColor(R.color.on_magenta));
        badge.setNumber(page.waiting());
        badge.setHorizontalOffset(-getResources().getDimensionPixelSize(R.dimen.badge_gap));
        badge.setVisible(page.isMine() && page.waiting() > 0);
    }

    /** 0 if there is nothing to say. */
    private static int statusLabel(EventViewModel.Page page) {
        if (page.event.hasEnded()) {
            return R.string.event_ended;
        }
        if (page.isMine()) {
            return R.string.you_host;
        }
        if (page.myStatus() != null) {
            return page.myStatus() ? R.string.status_going : R.string.status_requested;
        }
        return page.event.isPrivate() ? R.string.private_event : 0;
    }

    private void showActions(EventViewModel.Page page) {
        UserEvent event = page.event;
        boolean open = !event.hasEnded();
        binding.ownerActions.setVisibility(page.isMine() ? View.VISIBLE : View.GONE);
        if (page.isMine()) {
            binding.editButton.setVisibility(open ? View.VISIBLE : View.GONE);
            binding.editButton.setOnClickListener(v -> EditEventActivity.open(this, event));
            binding.deleteButton.setOnClickListener(v ->
                    confirm(R.string.delete_question, R.string.delete_explain, R.string.delete, model::delete));
            List<UserDisplay> guests = page.people.stream()
                    .filter(user -> !page.isOrganizer(user) && !page.isWaiting(user))
                    .collect(Collectors.toList());
            binding.actions.setVisibility(guests.isEmpty() ? View.GONE : View.VISIBLE);
            binding.messageButton.setVisibility(View.GONE);
            mainButton(R.string.message_everyone, true, () -> CreateMessageActivity.open(this, guests, ""));
            return;
        }

        binding.actions.setVisibility(open && !Session.user().isOrganizer() ? View.VISIBLE : View.GONE);
        binding.messageButton.setOnClickListener(v ->
                CreateMessageActivity.open(this, Collections.singletonList(page.organizer()), ""));
        if (page.myStatus() == null) {
            mainButton(event.isPrivate() ? R.string.request_to_join : R.string.join_event, true, () -> model.join(event.isPrivate()));
        } else if (page.myStatus()) {
            mainButton(R.string.leave_event, false, () ->
                    confirm(R.string.leave_question, R.string.leave_explain, R.string.leave_event, model::leave));
        } else {
            mainButton(R.string.cancel_request, false, model::leave);
        }
    }

    /** @param strong false for a step back, such as leaving, which should not be the loudest thing on the page */
    private void mainButton(int text, boolean strong, Runnable action) {
        binding.mainButton.setText(text);
        binding.mainButton.setTextColor(getColor(strong ? R.color.on_sky : R.color.on_sky_soft));
        binding.mainButton.setBackgroundTintList(getColorStateList(strong ? R.color.sky : R.color.sky_soft));
        binding.mainButton.setOnClickListener(v -> action.run());
    }

    private void confirm(int title, int text, int button, Runnable action) {
        new MaterialAlertDialogBuilder(this)
                .setTitle(title)
                .setMessage(text)
                .setNegativeButton(R.string.cancel, null)
                .setPositiveButton(button, (dialog, which) -> action.run())
                .show();
    }
}
