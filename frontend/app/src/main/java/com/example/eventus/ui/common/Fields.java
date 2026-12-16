package com.example.eventus.ui.common;

import android.text.Editable;
import android.text.TextWatcher;
import android.util.Patterns;
import android.widget.EditText;

import androidx.annotation.Nullable;
import androidx.annotation.StringRes;

import com.example.eventus.R;
import com.google.android.material.textfield.TextInputLayout;

import java.util.function.Consumer;

/** Small helpers for forms. */
public final class Fields {
    private Fields() {
    }

    public static String text(EditText field) {
        return field.getText().toString().trim();
    }

    /** Shows the error under the field. @return true if there is no error */
    public static boolean check(TextInputLayout layout, @Nullable @StringRes Integer error) {
        layout.setError(error == null ? null : layout.getContext().getString(error));
        return error == null;
    }

    @Nullable
    public static Integer emailError(String email) {
        return Patterns.EMAIL_ADDRESS.matcher(email).matches() ? null : R.string.email_invalid;
    }

    /** An error disappears as soon as the user starts to fix it. */
    public static void clearErrorsOnEdit(TextInputLayout... layouts) {
        for (TextInputLayout layout : layouts) {
            onChange(layout.getEditText(), text -> layout.setError(null));
        }
    }

    public static void onChange(EditText field, Consumer<String> listener) {
        field.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                listener.accept(s.toString());
            }
        });
    }
}
