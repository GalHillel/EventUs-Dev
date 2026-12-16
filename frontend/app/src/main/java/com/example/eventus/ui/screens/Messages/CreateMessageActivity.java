package com.example.eventus.ui.screens.Messages;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.annotation.Nullable;

import com.example.eventus.R;
import com.example.eventus.data.Async;
import com.example.eventus.data.Database;
import com.example.eventus.data.model.UserDisplay;
import com.example.eventus.databinding.ActivityCreateMessageBinding;
import com.example.eventus.ui.common.BaseActivity;
import com.example.eventus.ui.common.Fields;
import com.google.android.material.chip.Chip;

import java.util.ArrayList;
import java.util.List;

/** Writes a message to one person or to everyone in an event. */
public class CreateMessageActivity extends BaseActivity {
    private static final String IDS = "ids";
    private static final String NAMES = "names";
    private static final String SUBJECT = "subject";

    private ActivityCreateMessageBinding binding;

    /** @param subject empty for a new message */
    public static void open(Context context, List<? extends UserDisplay> receivers, String subject) {
        ArrayList<String> ids = new ArrayList<>();
        ArrayList<String> names = new ArrayList<>();
        for (UserDisplay receiver : receivers) {
            ids.add(receiver.get_id());
            names.add(receiver.getName());
        }
        context.startActivity(new Intent(context, CreateMessageActivity.class)
                .putStringArrayListExtra(IDS, ids)
                .putStringArrayListExtra(NAMES, names)
                .putExtra(SUBJECT, subject));
    }

    @Override
    protected void create(@Nullable Bundle savedInstanceState) {
        binding = ActivityCreateMessageBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        for (String name : getIntent().getStringArrayListExtra(NAMES)) {
            Chip chip = new Chip(this);
            chip.setText(name);
            chip.setClickable(false);
            binding.recipients.addView(chip);
        }
        if (savedInstanceState == null) {
            binding.subject.setText(getIntent().getStringExtra(SUBJECT));
        }
        Fields.clearErrorsOnEdit(binding.subjectLayout, binding.contentLayout);
        binding.toolbar.setNavigationOnClickListener(v -> finish());
        binding.sendButton.setOnClickListener(v -> send());
    }

    private void send() {
        String subject = Fields.text(binding.subject);
        String content = Fields.text(binding.content);
        boolean valid = Fields.check(binding.subjectLayout, subject.isEmpty() ? R.string.field_required : null)
                & Fields.check(binding.contentLayout, content.isEmpty() ? R.string.field_required : null);
        if (!valid) {
            return;
        }
        setBusy(true);
        List<String> ids = getIntent().getStringArrayListExtra(IDS);
        Async.run(this, () -> {
            Database.sendMessage(ids, subject, content);
            return true;
        }, done -> {
            Toast.makeText(this, R.string.message_sent, Toast.LENGTH_SHORT).show();
            finish();
        }, error -> {
            setBusy(false);
            toast(error);
        });
    }

    private void setBusy(boolean busy) {
        binding.progress.setVisibility(busy ? View.VISIBLE : View.INVISIBLE);
        binding.sendButton.setEnabled(!busy);
    }
}
