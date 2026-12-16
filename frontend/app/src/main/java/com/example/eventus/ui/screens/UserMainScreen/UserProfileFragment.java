package com.example.eventus.ui.screens.UserMainScreen;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.example.eventus.R;
import com.example.eventus.data.Session;
import com.example.eventus.databinding.FragmentUserProfileBinding;
import com.example.eventus.ui.common.BaseActivity;
import com.example.eventus.ui.screens.EditProfile.EditProfileActivity;
import com.example.eventus.ui.screens.Profile.ProfileHeader;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

/** The profile of the user who is signed in. */
public class UserProfileFragment extends Fragment {
    private FragmentUserProfileBinding binding;

    public UserProfileFragment() {
        super(R.layout.fragment_user_profile);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        binding = FragmentUserProfileBinding.bind(view);
        binding.header.stats.setVisibility(View.INVISIBLE);
        binding.editProfileButton.setOnClickListener(v -> startActivity(new Intent(requireContext(), EditProfileActivity.class)));
        binding.logout.setOnClickListener(v -> new MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.log_out_question)
                .setNegativeButton(R.string.cancel, null)
                .setPositiveButton(R.string.log_out, (dialog, button) -> BaseActivity.signOut(requireContext(), false))
                .show());
        new ViewModelProvider(requireActivity()).get(MainViewModel.class).myEvents().observe(getViewLifecycleOwner(), events -> {
            if (events.data != null) {
                ProfileHeader.showStats(binding.header, Session.user(), events.data);
            }
        });
    }

    @Override
    public void onResume() {
        super.onResume();
        ProfileHeader.show(binding.header, Session.user());
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
