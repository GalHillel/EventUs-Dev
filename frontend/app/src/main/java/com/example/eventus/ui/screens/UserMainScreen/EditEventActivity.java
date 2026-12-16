package com.example.eventus.ui.screens.UserMainScreen;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;

import androidx.annotation.Nullable;

import com.example.eventus.R;
import com.example.eventus.data.model.UserEvent;
import com.example.eventus.databinding.ActivityEditEventBinding;
import com.example.eventus.ui.common.BaseActivity;

public class EditEventActivity extends BaseActivity {
    private static final String EVENT = "event";

    public static void open(Context context, UserEvent event) {
        context.startActivity(new Intent(context, EditEventActivity.class).putExtra(EVENT, event));
    }

    @Override
    protected void create(@Nullable Bundle savedInstanceState) {
        ActivityEditEventBinding binding = ActivityEditEventBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        binding.toolbar.setNavigationOnClickListener(v -> finish());
        if (savedInstanceState == null) {
            UserEvent event = (UserEvent) getIntent().getSerializableExtra(EVENT);
            getSupportFragmentManager().beginTransaction().replace(R.id.form, CreateEventFragment.edit(event)).commit();
        }
    }
}
