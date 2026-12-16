package com.example.eventus.ui.registration;

import android.os.Bundle;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.fragment.NavHostFragment;

import com.example.eventus.R;
import com.example.eventus.data.model.UserDisplay;
import com.example.eventus.databinding.FragmentRegistrationBinding;
import com.example.eventus.ui.common.Fields;
import com.example.eventus.ui.mainScreen.MainScreenActivity;

public class RegistrationFragment extends Fragment {
    private FragmentRegistrationBinding binding;
    private AccountViewModel account;

    public RegistrationFragment() {
        super(R.layout.fragment_registration);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        binding = FragmentRegistrationBinding.bind(view);
        account = new ViewModelProvider(this).get(AccountViewModel.class);

        Fields.clearErrorsOnEdit(binding.usernameLayout, binding.emailLayout, binding.passwordLayout, binding.passwordValidationLayout);
        binding.toolbar.setNavigationOnClickListener(v -> NavHostFragment.findNavController(this).navigateUp());
        binding.register.setOnClickListener(v -> submit());
        binding.loginLink.setOnClickListener(v ->
                NavHostFragment.findNavController(this).navigate(R.id.registration_to_login));

        account.result().observe(getViewLifecycleOwner(), result -> {
            binding.progress.setVisibility(result.isLoading() ? View.VISIBLE : View.INVISIBLE);
            binding.register.setEnabled(!result.isLoading());
            binding.emailLayout.setError(result.error);
            if (result.error != null) {
                binding.emailLayout.getParent().requestChildFocus(binding.emailLayout, binding.emailLayout);
            }
            if (result.data != null) {
                ((MainScreenActivity) requireActivity()).openApp();
            }
        });
    }

    private void submit() {
        String name = Fields.text(binding.username);
        String email = Fields.text(binding.email);
        String password = binding.password.getText().toString();
        String repeated = binding.passwordValidation.getText().toString();
        boolean valid = Fields.check(binding.usernameLayout, name.length() < 2 ? R.string.name_short : null)
                & Fields.check(binding.emailLayout, Fields.emailError(email))
                & Fields.check(binding.passwordLayout, password.length() < 6 ? R.string.password_short : null)
                & Fields.check(binding.passwordValidationLayout, password.equals(repeated) ? null : R.string.passwords_differ);
        if (valid) {
            boolean organizer = binding.role.getCheckedButtonId() == R.id.roleOrganizer;
            account.register(name, email, password, organizer ? UserDisplay.ORGANIZER : UserDisplay.PARTICIPANT);
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
