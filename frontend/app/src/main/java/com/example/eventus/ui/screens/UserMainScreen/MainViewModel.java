package com.example.eventus.ui.screens.UserMainScreen;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.eventus.data.Async;
import com.example.eventus.data.Database;
import com.example.eventus.data.Load;
import com.example.eventus.data.Session;
import com.example.eventus.data.model.UserEventDisplay;
import com.example.eventus.data.model.UserMessageDisplay;

import java.util.List;
import java.util.concurrent.Callable;

/** The data of the main tabs. They share it, so a switch between tabs is immediate. */
public class MainViewModel extends ViewModel {
    private final MutableLiveData<Load<List<UserEventDisplay>>> myEvents = new MutableLiveData<>(Load.loading());
    private final MutableLiveData<Load<List<UserMessageDisplay>>> messages = new MutableLiveData<>(Load.loading());
    private final MutableLiveData<Load<List<UserEventDisplay>>> found = new MutableLiveData<>(Load.loading());
    private String searchText = "";

    public LiveData<Load<List<UserEventDisplay>>> myEvents() {
        return myEvents;
    }

    public LiveData<Load<List<UserMessageDisplay>>> messages() {
        return messages;
    }

    /** Upcoming events that match {@link #searchText()}. */
    public LiveData<Load<List<UserEventDisplay>>> found() {
        return found;
    }

    public String searchText() {
        return searchText;
    }

    /** Called each time the main screen appears, so changes made on other screens show up. */
    public void refresh() {
        load(myEvents, () -> Database.getEventList(Session.user().get_id()));
        load(messages, Database::getMessageInbox);
        if (!Session.user().isOrganizer()) {
            search(searchText);
        }
    }

    public void search(String text) {
        searchText = text;
        Async.run(null, () -> Database.searchEvents(text), events -> {
            // An older, slower answer must not replace a newer one.
            if (text.equals(searchText)) {
                found.setValue(Load.of(events));
            }
        }, error -> {
            if (text.equals(searchText)) {
                found.setValue(Load.failed(error));
            }
        });
    }

    /** Keeps the data on the screen while it loads again. An error replaces it only if there is none. */
    private static <T> void load(MutableLiveData<Load<T>> target, Callable<T> call) {
        Load<T> before = target.getValue();
        if (before.error != null) {
            target.setValue(Load.loading());
        }
        Async.run(null, call, data -> target.setValue(Load.of(data)), error -> {
            if (before.data == null) {
                target.setValue(Load.failed(error));
            }
        });
    }
}
