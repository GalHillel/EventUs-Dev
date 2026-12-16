package com.example.eventus.data;

import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import androidx.annotation.Nullable;
import androidx.lifecycle.LifecycleOwner;
import androidx.lifecycle.MutableLiveData;

import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.Consumer;

/** Runs a blocking call on a worker thread and returns the result on the main thread. */
public final class Async {
    private static final ExecutorService WORKERS = Executors.newFixedThreadPool(4);
    private static final Handler MAIN = new Handler(Looper.getMainLooper());

    private Async() {
    }

    /**
     * @param owner     the screen that waits. The result reaches it only while it is visible. A ViewModel passes null.
     * @param onFailure receives a message that can be shown to the user
     */
    public static <T> void run(@Nullable LifecycleOwner owner, Callable<T> call, Consumer<T> onSuccess, Consumer<String> onFailure) {
        WORKERS.execute(() -> {
            Runnable finish;
            try {
                T result = call.call();
                finish = () -> onSuccess.accept(result);
            } catch (Exception e) {
                Log.w("EventUs", "Request failed", e);
                finish = () -> onFailure.accept(Http.describe(e));
            }
            Runnable deliver = finish;
            MAIN.post(() -> {
                if (owner == null) {
                    deliver.run();
                } else {
                    // LiveData waits while the screen is in the background and forgets a screen that was destroyed.
                    new MutableLiveData<>(deliver).observe(owner, Runnable::run);
                }
            });
        });
    }
}
