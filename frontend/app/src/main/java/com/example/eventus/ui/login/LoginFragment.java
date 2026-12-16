package com.example.eventus.ui.login;

import android.os.Bundle;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.fragment.NavHostFragment;

import com.example.eventus.BuildConfig;
import com.example.eventus.R;
import com.example.eventus.data.model.UserDisplay;
import com.example.eventus.databinding.FragmentLoginBinding;
import com.example.eventus.ui.common.Fields;
import com.example.eventus.ui.mainScreen.MainScreenActivity;
import com.example.eventus.ui.registration.AccountViewModel;

public class LoginFragment extends Fragment {
    private FragmentLoginBinding binding;
    private AccountViewModel account;

    public LoginFragment() {
        super(R.layout.fragment_login);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        binding = FragmentLoginBinding.bind(view);
        account = new ViewModelProvider(this).get(AccountViewModel.class);

        Fields.clearErrorsOnEdit(binding.emailLayout, binding.passwordLayout);
        binding.toolbar.setNavigationOnClickListener(v -> NavHostFragment.findNavController(this).navigateUp());
        binding.login.setOnClickListener(v -> submit());
        binding.password.setOnEditorActionListener((field, action, event) -> {
            submit();
            return true;
        });
        binding.registerLink.setOnClickListener(v ->
                NavHostFragment.findNavController(this).navigate(R.id.login_to_registration));

        binding.demo.setVisibility(BuildConfig.DEBUG ? View.VISIBLE : View.GONE);
        binding.demoParticipant.setOnClickListener(v -> fillDemo("adam@example.com", R.id.roleParticipant));
        binding.demoOrganizer.setOnClickListener(v -> fillDemo("maya@example.com", R.id.roleOrganizer));

        account.result().observe(getViewLifecycleOwner(), result -> {
            binding.progress.setVisibility(result.isLoading() ? View.VISIBLE : View.INVISIBLE);
            binding.login.setEnabled(!result.isLoading());
            binding.passwordLayout.setError(result.error);
            if (result.data != null) {
                ((MainScreenActivity) requireActivity()).openApp();
            }
        });
    }

    private void fillDemo(String email, int role) {
        binding.role.check(role);
        binding.email.setText(email);
        binding.password.setText(BuildConfig.DEMO_PASSWORD);
        submit();
    }

    private void submit() {
        String email = Fields.text(binding.email);
        String password = binding.password.getText().toString();
        boolean valid = Fields.check(binding.emailLayout, Fields.emailError(email))
                & Fields.check(binding.passwordLayout, password.isEmpty() ? R.string.field_required : null);
        if (valid) {
            boolean organizer = binding.role.getCheckedButtonId() == R.id.roleOrganizer;
            account.login(email, password, organizer ? UserDisplay.ORGANIZER : UserDisplay.PARTICIPANT);
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
