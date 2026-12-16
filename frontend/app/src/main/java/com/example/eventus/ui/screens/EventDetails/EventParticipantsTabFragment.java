package com.example.eventus.ui.screens.EventDetails;

import android.os.Bundle;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.example.eventus.R;
import com.example.eventus.data.model.UserDisplay;
import com.example.eventus.databinding.FragmentParticipantsTabBinding;
import com.example.eventus.ui.recycleViews.UserAdapter;
import com.example.eventus.ui.screens.Profile.ViewUserProfileActivity;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

public class EventParticipantsTabFragment extends Fragment implements UserAdapter.Listener {
    private EventViewModel model;

    public EventParticipantsTabFragment() {
        super(R.layout.fragment_participants_tab);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        FragmentParticipantsTabBinding binding = FragmentParticipantsTabBinding.bind(view);
        model = new ViewModelProvider(requireActivity()).get(EventViewModel.class);
        UserAdapter adapter = new UserAdapter(this);
        binding.list.setAdapter(adapter);
        model.page().observe(getViewLifecycleOwner(), load -> {
            if (load.data != null) {
                adapter.show(load.data.people, load.data.event, load.data.isMine());
                binding.hidden.setVisibility(load.data.hidesPeople() ? View.VISIBLE : View.GONE);
            }
        });
    }

    @Override
    public void onOpen(UserDisplay user) {
        ViewUserProfileActivity.open(requireContext(), user.get_id());
    }

    @Override
    public void onAccept(UserDisplay user) {
        model.accept(user.get_id());
    }

    @Override
    public void onRemove(UserDisplay user, boolean waiting) {
        if (waiting) {
            model.remove(user.get_id());
            return;
        }
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle(getString(R.string.remove_question, user.getName()))
                .setNegativeButton(R.string.cancel, null)
                .setPositiveButton(R.string.remove, (dialog, which) -> model.remove(user.get_id()))
                .show();
    }
}
