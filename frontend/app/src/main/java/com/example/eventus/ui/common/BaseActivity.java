package com.example.eventus.ui.common;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;

import androidx.annotation.Nullable;
import androidx.annotation.StringRes;
import androidx.appcompat.app.AppCompatActivity;

import com.example.eventus.data.Session;
import com.example.eventus.ui.mainScreen.MainScreenActivity;
import com.google.android.material.snackbar.Snackbar;

/** Every screen after the sign-in. Without a session it goes back to the start. */
public abstract class BaseActivity extends AppCompatActivity {
    @Override
    protected final void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (!Session.isActive()) {
            signOut(this, false);
            return;
        }
        Session.expired().observe(this, expired -> {
            if (expired) {
                signOut(this, true);
            }
        });
        create(savedInstanceState);
    }

    /** Replaces onCreate, with a user who is signed in. */
    protected abstract void create(@Nullable Bundle savedInstanceState);

    /** The bar that a message must not cover. */
    @Nullable
    protected View bottomBar() {
        return null;
    }

    public void toast(String message) {
        Snackbar snackbar = Snackbar.make(findViewById(android.R.id.content), message, Snackbar.LENGTH_LONG);
        View bottomBar = bottomBar();
        if (bottomBar != null && bottomBar.isShown()) {
            snackbar.setAnchorView(bottomBar);
        }
        snackbar.show();
    }

    public void toast(@StringRes int message) {
        toast(getString(message));
    }

    public static void signOut(Context context, boolean expired) {
        Session.end();
        context.startActivity(new Intent(context, MainScreenActivity.class)
                .putExtra(MainScreenActivity.EXPIRED, expired)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK));
    }
}
