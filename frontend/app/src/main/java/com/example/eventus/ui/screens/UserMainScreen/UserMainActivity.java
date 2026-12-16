package com.example.eventus.ui.screens.UserMainScreen;

import android.os.Bundle;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;
import androidx.lifecycle.ViewModelProvider;

import com.example.eventus.R;
import com.example.eventus.data.Session;
import com.example.eventus.databinding.ActivityUserMainMenuBinding;
import com.example.eventus.ui.common.BaseActivity;
import com.example.eventus.ui.screens.Messages.UserMessagesFragment;
import com.google.android.material.badge.BadgeDrawable;

/** The main screen with the bottom navigation. Organizers publish events, participants discover them. */
public class UserMainActivity extends BaseActivity {
    private ActivityUserMainMenuBinding binding;
    private MainViewModel model;

    @Override
    protected void create(@Nullable Bundle savedInstanceState) {
        binding = ActivityUserMainMenuBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        model = new ViewModelProvider(this).get(MainViewModel.class);

        boolean organizer = Session.user().isOrganizer();
        binding.mainMenuUserNavigation.getMenu().removeItem(organizer ? R.id.discover : R.id.newEvent);
        binding.mainMenuUserNavigation.setOnItemSelectedListener(item -> show(item.getItemId()));
        binding.mainMenuUserNavigation.setOnItemReselectedListener(item -> {
        });
        if (savedInstanceState == null) {
            int first = organizer ? R.id.myevents : R.id.discover;
            if (binding.mainMenuUserNavigation.getSelectedItemId() == first) {
                show(first);
            } else {
                binding.mainMenuUserNavigation.setSelectedItemId(first);
            }
        }

        BadgeDrawable badge = binding.mainMenuUserNavigation.getOrCreateBadge(R.id.messages);
        badge.setBackgroundColor(getColor(R.color.magenta));
        badge.setBadgeTextColor(getColor(R.color.on_magenta));
        badge.setVisible(false);
        model.messages().observe(this, messages -> {
            long unread = messages.data == null ? 0 : messages.data.stream().filter(message -> !message.isRead()).count();
            badge.setNumber((int) unread);
            badge.setVisible(unread > 0);
        });
    }

    @Override
    protected View bottomBar() {
        return binding.mainMenuUserNavigation;
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (model != null) {
            model.refresh();
        }
    }

    public void openTab(int itemId) {
        binding.mainMenuUserNavigation.setSelectedItemId(itemId);
    }

    private boolean show(int itemId) {
        getSupportFragmentManager().beginTransaction()
                .setTransition(FragmentTransaction.TRANSIT_FRAGMENT_FADE)
                .replace(R.id.userMainMenuFrame, tab(itemId))
                .commit();
        return true;
    }

    @NonNull
    private static Fragment tab(int itemId) {
        if (itemId == R.id.newEvent) {
            return new CreateEventFragment();
        }
        if (itemId == R.id.discover) {
            return new UserDiscoverFragment();
        }
        if (itemId == R.id.messages) {
            return new UserMessagesFragment();
        }
        return itemId == R.id.profile ? new UserProfileFragment() : new UserEventsFragment();
    }
}
