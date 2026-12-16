package com.example.eventus.ui.screens.EventDetails;

import androidx.annotation.Nullable;
import androidx.annotation.StringRes;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.eventus.R;
import com.example.eventus.data.Async;
import com.example.eventus.data.Database;
import com.example.eventus.data.Load;
import com.example.eventus.data.Session;
import com.example.eventus.data.model.UserDisplay;
import com.example.eventus.data.model.UserEvent;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/** One event with its people. The page and both tabs watch it, so a change shows up everywhere at once. */
public class EventViewModel extends ViewModel {
    /** Sends a request that returns nothing. */
    interface Action {
        void run() throws Exception;
    }

    /** What the page shows. */
    static final class Page {
        final UserEvent event;
        /** Requests first, then the organizer, then the guests by name. */
        final List<UserDisplay> people;

        Page(UserEvent event, List<UserDisplay> people) {
            this.event = event;
            this.people = new ArrayList<>(people);
            this.people.sort(Comparator.<UserDisplay>comparingInt(this::rank).thenComparing(UserDisplay::getName));
        }

        private int rank(UserDisplay user) {
            if (isWaiting(user)) {
                return 0;
            }
            return isOrganizer(user) ? 1 : 2;
        }

        boolean isOrganizer(UserDisplay user) {
            return user.get_id().equals(event.getCreatorId());
        }

        boolean isWaiting(UserDisplay user) {
            return Boolean.FALSE.equals(event.statusOf(user.get_id()));
        }

        boolean isMine() {
            return isOrganizer(Session.user());
        }

        /** True if the user is going, false if the request waits, null if neither. */
        @Nullable
        Boolean myStatus() {
            return event.statusOf(Session.user().get_id());
        }

        /** A private event shows its guests only to its organizer and to each other. */
        boolean hidesPeople() {
            return event.isPrivate() && !Boolean.TRUE.equals(myStatus());
        }

        @Nullable
        UserDisplay organizer() {
            return people.stream().filter(this::isOrganizer).findFirst().orElse(null);
        }

        int waiting() {
            return (int) people.stream().filter(this::isWaiting).count();
        }
    }

    /** A message that appears once, and not again after a rotation. */
    static final class Notice {
        @StringRes
        final int resource;
        final String text;
        private boolean shown;

        Notice(@StringRes int resource, String text) {
            this.resource = resource;
            this.text = text;
        }

        boolean take() {
            boolean first = !shown;
            shown = true;
            return first;
        }
    }

    private final MutableLiveData<Load<Page>> page = new MutableLiveData<>(Load.loading());
    private final MutableLiveData<Boolean> busy = new MutableLiveData<>(false);
    private final MutableLiveData<Boolean> closed = new MutableLiveData<>(false);
    private final MutableLiveData<Notice> notice = new MutableLiveData<>();
    private String eventId;

    LiveData<Load<Page>> page() {
        return page;
    }

    LiveData<Boolean> busy() {
        return busy;
    }

    /** True after the event was deleted or rated: the page has nothing more to show. */
    LiveData<Boolean> closed() {
        return closed;
    }

    LiveData<Notice> notice() {
        return notice;
    }

    void load(String id) {
        eventId = id;
        if (page.getValue().error != null) {
            page.setValue(Load.loading());
        }
        Async.run(null, () -> new Page(Database.loadEvent(id), Database.getUserList(id)), loaded -> {
            page.setValue(Load.of(loaded));
            busy.setValue(false);
        }, error -> {
            busy.setValue(false);
            if (page.getValue().data == null) {
                page.setValue(Load.failed(error));
            } else {
                notice.setValue(new Notice(0, error));
            }
        });
    }

    void join(boolean isPrivate) {
        send(() -> Database.joinEvent(eventId), isPrivate ? R.string.requested : R.string.joined, false);
    }

    void leave() {
        send(() -> Database.exitEvent(Session.user().get_id(), eventId), R.string.left, false);
    }

    void accept(String userId) {
        send(() -> Database.acceptUser(eventId, userId), 0, false);
    }

    void remove(String userId) {
        send(() -> Database.exitEvent(userId, eventId), 0, false);
    }

    void delete() {
        send(() -> Database.deleteEvent(eventId), R.string.event_deleted, true);
    }

    void rate(float rating) {
        send(() -> Database.rateEvent(eventId, rating), R.string.rated, true);
    }

    /** After every change the event loads again: the server decides what is true now. */
    private void send(Action action, @StringRes int message, boolean close) {
        if (Boolean.TRUE.equals(busy.getValue())) {
            return;
        }
        busy.setValue(true);
        Async.run(null, () -> {
            action.run();
            return true;
        }, done -> {
            if (message != 0) {
                notice.setValue(new Notice(message, null));
            }
            if (close) {
                closed.setValue(true);
            } else {
                load(eventId);
            }
        }, error -> {
            notice.setValue(new Notice(0, error));
            load(eventId);
        });
    }
}
