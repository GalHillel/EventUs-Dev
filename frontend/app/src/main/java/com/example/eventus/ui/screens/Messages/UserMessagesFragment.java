package com.example.eventus.ui.screens.Messages;

import android.os.Bundle;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.example.eventus.R;
import com.example.eventus.data.Load;
import com.example.eventus.data.model.UserMessageDisplay;
import com.example.eventus.databinding.FragmentUserMessagesBinding;
import com.example.eventus.ui.recycleViews.MessageAdaptor;
import com.example.eventus.ui.screens.UserMainScreen.MainViewModel;

import java.util.List;

/** The inbox, newest first. */
public class UserMessagesFragment extends Fragment {
    private FragmentUserMessagesBinding binding;
    private MainViewModel model;
    private MessageAdaptor adapter;

    public UserMessagesFragment() {
        super(R.layout.fragment_user_messages);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        binding = FragmentUserMessagesBinding.bind(view);
        model = new ViewModelProvider(requireActivity()).get(MainViewModel.class);
        adapter = new MessageAdaptor(message -> MessageActivity.open(requireContext(), message.get_id()));
        binding.list.setAdapter(adapter);
        model.messages().observe(getViewLifecycleOwner(), this::show);
    }

    private void show(Load<List<UserMessageDisplay>> load) {
        binding.subtitle.setText("");
        if (load.isLoading()) {
            binding.state.showLoading();
        } else if (load.data == null) {
            binding.state.showError(load.error, model::refresh);
        } else if (load.data.isEmpty()) {
            adapter.show(load.data);
            binding.state.showEmpty(R.string.inbox_empty_title, R.string.inbox_empty_text);
        } else {
            binding.state.hide();
            adapter.show(load.data);
            int unread = (int) load.data.stream().filter(message -> !message.isRead()).count();
            binding.subtitle.setText(unread == 0 ? getString(R.string.inbox_all_read)
                    : getResources().getQuantityString(R.plurals.unread_count, unread, unread));
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
