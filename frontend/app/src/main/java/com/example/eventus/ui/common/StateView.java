package com.example.eventus.ui.common;

import android.content.Context;
import android.util.AttributeSet;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.FrameLayout;

import androidx.annotation.Nullable;
import androidx.annotation.StringRes;

import com.example.eventus.R;
import com.example.eventus.databinding.ViewStateBinding;

/** What a list shows instead of rows: loading, nothing to show, or an error with a way to try again. */
public class StateView extends FrameLayout {
    private final ViewStateBinding binding;

    public StateView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        binding = ViewStateBinding.inflate(LayoutInflater.from(context), this);
        hide();
    }

    public void showLoading() {
        show(true);
    }

    public void showEmpty(@StringRes int title, @StringRes int text) {
        show(false);
        binding.title.setText(title);
        binding.text.setText(text);
        binding.retry.setVisibility(GONE);
    }

    public void showError(String message, Runnable retry) {
        show(false);
        binding.title.setText(R.string.error_title);
        binding.text.setText(message);
        binding.retry.setVisibility(VISIBLE);
        binding.retry.setOnClickListener(v -> retry.run());
    }

    public void hide() {
        setVisibility(GONE);
    }

    private void show(boolean loading) {
        setVisibility(VISIBLE);
        binding.progress.setVisibility(loading ? VISIBLE : GONE);
        binding.message.setVisibility(loading ? View.GONE : View.VISIBLE);
    }
}
