package com.example.eventus.ui.screens.Messages;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;

import androidx.annotation.Nullable;

import com.example.eventus.R;
import com.example.eventus.data.Async;
import com.example.eventus.data.Database;
import com.example.eventus.data.model.UserDisplay;
import com.example.eventus.data.model.UserMessage;
import com.example.eventus.databinding.ActivityUserMessageBinding;
import com.example.eventus.ui.common.Avatars;
import com.example.eventus.ui.common.BaseActivity;
import com.example.eventus.ui.common.Dates;
import com.example.eventus.ui.screens.Profile.ViewUserProfileActivity;

import java.util.Collections;
import java.util.Date;

/** One message. Opening it marks it as read on the server. */
public class MessageActivity extends BaseActivity {
    private static final String MESSAGE_ID = "messageId";
    private static final String REPLY = "Re: ";

    private ActivityUserMessageBinding binding;
    private String messageId;

    public static void open(Context context, String messageId) {
        context.startActivity(new Intent(context, MessageActivity.class).putExtra(MESSAGE_ID, messageId));
    }

    @Override
    protected void create(@Nullable Bundle savedInstanceState) {
        binding = ActivityUserMessageBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        messageId = getIntent().getStringExtra(MESSAGE_ID);
        binding.toolbar.setNavigationOnClickListener(v -> finish());
        binding.toolbar.setOnMenuItemClickListener(item -> {
            delete();
            return true;
        });
        load();
    }

    private void load() {
        binding.state.showLoading();
        binding.replyButton.setVisibility(View.GONE);
        Async.run(this, () -> Database.loadMessage(messageId), this::show, error -> binding.state.showError(error, this::load));
    }

    private void show(UserMessage message) {
        UserDisplay sender = message.getSender();
        binding.state.hide();
        binding.body.setVisibility(View.VISIBLE);
        binding.title.setText(message.getTitle());
        binding.senderName.setText(message.getSenderName());
        binding.date.setText(Dates.when(message.getDate(), new Date()));
        binding.content.setText(message.getContent());
        Avatars.show(binding.avatar, message.getSenderName(), sender == null ? "" : sender.getProfile_pic());
        if (sender != null) {
            binding.sender.setOnClickListener(v -> ViewUserProfileActivity.open(this, sender.get_id()));
            binding.replyButton.setVisibility(View.VISIBLE);
            String title = message.getTitle().startsWith(REPLY) ? message.getTitle() : REPLY + message.getTitle();
            binding.replyButton.setOnClickListener(v -> CreateMessageActivity.open(this, Collections.singletonList(sender), title));
        }
    }

    private void delete() {
        Async.run(this, () -> {
            Database.removeMessage(messageId);
            return true;
        }, done -> finish(), this::toast);
    }
}
