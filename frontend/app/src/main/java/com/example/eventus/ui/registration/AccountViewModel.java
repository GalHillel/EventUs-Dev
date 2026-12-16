package com.example.eventus.ui.registration;

import androidx.annotation.Nullable;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.eventus.data.Async;
import com.example.eventus.data.Database;
import com.example.eventus.data.Load;
import com.example.eventus.data.model.LoggedInUser;

import java.util.concurrent.Callable;

/** Logs in or signs up. It survives a rotation, so a running request is not lost or sent twice. */
public class AccountViewModel extends ViewModel {
    private final MutableLiveData<Load<LoggedInUser>> result = new MutableLiveData<>();

    /** Null until the first request. */
    public LiveData<Load<LoggedInUser>> result() {
        return result;
    }

    public void login(String email, String password, String userType) {
        send(() -> Database.login(email, password, userType));
    }

    public void register(String name, String email, String password, String userType) {
        send(() -> Database.register(name, email, password, userType));
    }

    private void send(Callable<LoggedInUser> call) {
        @Nullable Load<LoggedInUser> current = result.getValue();
        if (current != null && current.isLoading()) {
            return;
        }
        result.setValue(Load.loading());
        Async.run(null, call, user -> result.setValue(Load.of(user)), error -> result.setValue(Load.failed(error)));
    }
}
