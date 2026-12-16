package com.example.eventus.ui.mainScreen;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.eventus.R;
import com.example.eventus.data.Session;
import com.example.eventus.ui.screens.UserMainScreen.UserMainActivity;

/** The start: welcome, log in and sign up. A user with a session goes straight to the app. */
public class MainScreenActivity extends AppCompatActivity {
    public static final String EXPIRED = "expired";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (Session.isActive()) {
            openApp();
            return;
        }
        setContentView(R.layout.activity_main_screen);
        if (savedInstanceState == null && getIntent().getBooleanExtra(EXPIRED, false)) {
            Toast.makeText(this, R.string.session_expired, Toast.LENGTH_LONG).show();
        }
    }

    public void openApp() {
        startActivity(new Intent(this, UserMainActivity.class));
        finish();
    }
}
