package com.example.eventus.ui.screens.UserMainScreen;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.example.eventus.R;
import com.example.eventus.data.Load;
import com.example.eventus.data.model.UserEventDisplay;
import com.example.eventus.databinding.FragmentUserDiscoverBinding;
import com.example.eventus.ui.common.Fields;
import com.example.eventus.ui.recycleViews.EventAdapter;
import com.example.eventus.ui.screens.EventDetails.EventDetailsActivity;

import java.util.List;

/** All upcoming events. The search runs while the user types. */
public class UserDiscoverFragment extends Fragment {
    private static final long PAUSE_MS = 300;

    private final Handler handler = new Handler(Looper.getMainLooper());
    private FragmentUserDiscoverBinding binding;
    private MainViewModel model;
    private EventAdapter adapter;

    public UserDiscoverFragment() {
        super(R.layout.fragment_user_discover);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        binding = FragmentUserDiscoverBinding.bind(view);
        model = new ViewModelProvider(requireActivity()).get(MainViewModel.class);
        adapter = new EventAdapter(event -> EventDetailsActivity.open(requireContext(), event.getId()));
        binding.list.setAdapter(adapter);
        model.found().observe(getViewLifecycleOwner(), this::show);
        binding.searchEditText.setOnEditorActionListener((field, action, event) -> {
            ViewCompat.getWindowInsetsController(field).hide(WindowInsetsCompat.Type.ime());
            return true;
        });
    }

    @Override
    public void onViewStateRestored(@Nullable Bundle savedInstanceState) {
        super.onViewStateRestored(savedInstanceState);
        binding.searchEditText.setText(model.searchText());
        Fields.onChange(binding.searchEditText, text -> {
            handler.removeCallbacksAndMessages(null);
            handler.postDelayed(() -> model.search(text.trim()), PAUSE_MS);
        });
    }

    private void show(Load<List<UserEventDisplay>> found) {
        boolean searching = !model.searchText().isEmpty();
        List<UserEventDisplay> events = found.data;
        binding.list.setVisibility(events == null ? View.GONE : View.VISIBLE);
        if (found.isLoading()) {
            binding.state.showLoading();
        } else if (events == null) {
            binding.state.showError(found.error, () -> model.search(model.searchText()));
        } else if (events.isEmpty()) {
            binding.list.setVisibility(View.GONE);
            binding.state.showEmpty(searching ? R.string.no_results_title : R.string.no_events_title,
                    searching ? R.string.no_results_text : R.string.no_events_text);
        } else {
            binding.state.hide();
            EventAdapter.Rows rows = new EventAdapter.Rows();
            if (searching) {
                rows.section(getString(R.string.results), events);
            } else {
                rows.section(getString(R.string.up_next), events.subList(0, 1))
                        .section(getString(R.string.more_events), events.subList(1, events.size()));
            }
            adapter.show(rows, !searching);
        }
        binding.subtitle.setText(events == null || events.isEmpty() ? ""
                : getResources().getQuantityString(R.plurals.upcoming_count, events.size(), events.size()));
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        handler.removeCallbacksAndMessages(null);
        binding = null;
    }
}
