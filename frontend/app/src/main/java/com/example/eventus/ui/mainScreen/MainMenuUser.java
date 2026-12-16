package com.example.eventus.ui.mainScreen;

import android.os.Bundle;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;

import com.example.eventus.R;
import com.example.eventus.databinding.FragmentMainBinding;

public class MainMenuUser extends Fragment {
    public MainMenuUser() {
        super(R.layout.fragment_main);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        FragmentMainBinding binding = FragmentMainBinding.bind(view);
        binding.loginButton.setOnClickListener(Navigation.createNavigateOnClickListener(R.id.to_login));
        binding.registerButton.setOnClickListener(Navigation.createNavigateOnClickListener(R.id.to_registration));
    }
}
