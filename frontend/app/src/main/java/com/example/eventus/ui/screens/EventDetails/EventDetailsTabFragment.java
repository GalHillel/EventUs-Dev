package com.example.eventus.ui.screens.EventDetails;

import android.os.Bundle;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.example.eventus.R;
import com.example.eventus.data.Load;
import com.example.eventus.data.model.UserDisplay;
import com.example.eventus.data.model.UserEvent;
import com.example.eventus.databinding.FragmentEventDetailsTabBinding;
import com.example.eventus.ui.common.Avatars;
import com.example.eventus.ui.common.Dates;
import com.example.eventus.ui.screens.Profile.ViewUserProfileActivity;

public class EventDetailsTabFragment extends Fragment {
    private FragmentEventDetailsTabBinding binding;

    public EventDetailsTabFragment() {
        super(R.layout.fragment_event_details_tab);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        binding = FragmentEventDetailsTabBinding.bind(view);
        EventViewModel model = new ViewModelProvider(requireActivity()).get(EventViewModel.class);
        model.page().observe(getViewLifecycleOwner(), this::show);

        binding.ratingBar.setOnRatingBarChangeListener((bar, rating, byUser) -> binding.saveRatingButton.setEnabled(rating >= 1));
        binding.saveRatingButton.setOnClickListener(v -> model.rate(binding.ratingBar.getRating()));
        model.busy().observe(getViewLifecycleOwner(), busy ->
                binding.saveRatingButton.setEnabled(!busy && binding.ratingBar.getRating() >= 1));
    }

    private void show(Load<EventViewModel.Page> load) {
        if (load.data == null) {
            return;
        }
        UserEvent event = load.data.event;
        binding.longDay.setText(Dates.longDay(event.getDate()));
        binding.time.setText(Dates.time(event.getDate()));
        binding.location.setText(event.getLocation());
        binding.description.setText(event.getDescription().isEmpty() ? getString(R.string.no_description) : event.getDescription());
        binding.privateNote.setVisibility(event.isPrivate() ? View.VISIBLE : View.GONE);

        UserDisplay organizer = load.data.organizer();
        binding.organizer.setVisibility(organizer == null ? View.GONE : View.VISIBLE);
        if (organizer != null) {
            Avatars.show(binding.organizerIcon, organizer.getName(), organizer.getProfile_pic());
            binding.organizerName.setText(organizer.getName());
            binding.organizerRole.setText(R.string.role_organizer);
            binding.organizer.setOnClickListener(v -> ViewUserProfileActivity.open(requireContext(), organizer.get_id()));
        }
        boolean canRate = event.hasEnded() && !load.data.isMine() && Boolean.TRUE.equals(load.data.myStatus());
        binding.ratingCard.setVisibility(canRate ? View.VISIBLE : View.GONE);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
