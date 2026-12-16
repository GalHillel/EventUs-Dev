package com.example.eventus.ui.screens.UserMainScreen;

import android.os.Bundle;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.example.eventus.R;
import com.example.eventus.data.Load;
import com.example.eventus.data.Session;
import com.example.eventus.data.model.UserEventDisplay;
import com.example.eventus.databinding.FragmentUserEventsBinding;
import com.example.eventus.ui.recycleViews.EventAdapter;
import com.example.eventus.ui.screens.EventDetails.EventDetailsActivity;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

/** The events of the user: what comes next, and what ended. A participant can rate what ended. */
public class UserEventsFragment extends Fragment {
    private FragmentUserEventsBinding binding;
    private MainViewModel model;
    private EventAdapter adapter;

    public UserEventsFragment() {
        super(R.layout.fragment_user_events);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        binding = FragmentUserEventsBinding.bind(view);
        model = new ViewModelProvider(requireActivity()).get(MainViewModel.class);
        adapter = new EventAdapter(event -> EventDetailsActivity.open(requireContext(), event.getId()));
        binding.list.setAdapter(adapter);
        model.myEvents().observe(getViewLifecycleOwner(), this::show);
    }

    private void show(Load<List<UserEventDisplay>> load) {
        boolean organizer = Session.user().isOrganizer();
        binding.list.setVisibility(load.data == null ? View.GONE : View.VISIBLE);
        binding.subtitle.setText("");
        if (load.isLoading()) {
            binding.state.showLoading();
            return;
        }
        if (load.data == null) {
            binding.state.showError(load.error, model::refresh);
            return;
        }
        List<UserEventDisplay> upcoming = load.data.stream().filter(event -> !event.hasEnded()).collect(Collectors.toList());
        List<UserEventDisplay> past = load.data.stream().filter(event -> event.hasEnded() && event.isGoing()).collect(Collectors.toList());
        Collections.reverse(past);

        if (upcoming.isEmpty() && past.isEmpty()) {
            binding.state.showEmpty(R.string.my_events_empty_title,
                    organizer ? R.string.my_events_empty_organizer : R.string.my_events_empty_participant);
        } else {
            binding.state.hide();
            binding.subtitle.setText(getResources().getQuantityString(R.plurals.upcoming_count, upcoming.size(), upcoming.size()));
        }
        adapter.show(new EventAdapter.Rows()
                .section(getString(R.string.coming_up), upcoming)
                .section(getString(organizer ? R.string.past_events : R.string.rate_these), past), false);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
