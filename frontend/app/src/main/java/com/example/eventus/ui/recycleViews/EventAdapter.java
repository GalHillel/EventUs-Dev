package com.example.eventus.ui.recycleViews;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.eventus.R;
import com.example.eventus.data.Session;
import com.example.eventus.data.model.UserEventDisplay;
import com.example.eventus.ui.common.Dates;
import com.example.eventus.ui.common.RibbonView;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.function.Consumer;

/** Events in sections. A row is a title (String) or an event. */
public class EventAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {
    private static final int SECTION = R.layout.item_section;
    private static final int EVENT = R.layout.item_event;
    private static final int LARGE_EVENT = R.layout.item_event_large;

    private final Consumer<UserEventDisplay> onClick;
    private List<Object> rows = Collections.emptyList();
    private boolean largeFirst;

    public EventAdapter(Consumer<UserEventDisplay> onClick) {
        this.onClick = onClick;
    }

    /** Collects the rows of a list. A section without events does not appear. */
    public static class Rows {
        private final List<Object> rows = new ArrayList<>();

        public Rows section(String title, List<UserEventDisplay> events) {
            if (!events.isEmpty()) {
                rows.add(title);
                rows.addAll(events);
            }
            return this;
        }
    }

    /** @param largeFirst gives the first event a large card */
    public void show(Rows newRows, boolean largeFirst) {
        this.rows = newRows.rows;
        this.largeFirst = largeFirst;
        notifyDataSetChanged();
    }

    @Override
    public int getItemViewType(int position) {
        if (rows.get(position) instanceof String) {
            return SECTION;
        }
        return largeFirst && position == 1 ? LARGE_EVENT : EVENT;
    }

    @Override
    public int getItemCount() {
        return rows.size();
    }

    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(viewType, parent, false);
        return viewType == SECTION ? new RecyclerView.ViewHolder(view) {
        } : new EventHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
        if (holder instanceof EventHolder) {
            UserEventDisplay event = (UserEventDisplay) rows.get(position);
            ((EventHolder) holder).bind(event);
            holder.itemView.setOnClickListener(v -> onClick.accept(event));
        } else {
            ((TextView) holder.itemView).setText((String) rows.get(position));
        }
    }

    private static class EventHolder extends RecyclerView.ViewHolder {
        private final RibbonView cover = itemView.findViewById(R.id.cover);
        private final TextView day = itemView.findViewById(R.id.day);
        private final TextView month = itemView.findViewById(R.id.month);
        private final TextView name = itemView.findViewById(R.id.name);
        private final TextView when = itemView.findViewById(R.id.when);
        private final TextView location = itemView.findViewById(R.id.location);
        private final TextView going = itemView.findViewById(R.id.going);
        private final TextView status = itemView.findViewById(R.id.status);

        EventHolder(View view) {
            super(view);
        }

        void bind(UserEventDisplay event) {
            Context context = itemView.getContext();
            cover.setEvent(event.getId());
            day.setText(Dates.day(event.getDate()));
            month.setText(Dates.month(event.getDate()));
            name.setText(event.getName());
            when.setText(Dates.when(event.getDate(), new Date()));
            location.setText(event.getLocation());

            boolean rated = event.hasEnded() && event.getRatingCount() > 0;
            going.setText(rated ? ratings(context, event) : guests(context, event));
            going.setCompoundDrawablesRelativeWithIntrinsicBounds(rated ? R.drawable.ic_star : 0, 0, 0, 0);
            EventStatus.of(event, context).show(status);
        }

        private static String ratings(Context context, UserEventDisplay event) {
            int count = event.getRatingCount();
            return context.getResources().getQuantityString(R.plurals.ratings, count, event.getRating(), count);
        }

        private static String guests(Context context, UserEventDisplay event) {
            if (event.getGoing() > 0) {
                return context.getResources().getQuantityString(R.plurals.going_count, event.getGoing(), event.getGoing());
            }
            boolean canJoin = !event.hasEnded() && !Session.user().isOrganizer();
            return context.getString(canJoin ? R.string.nobody_yet : R.string.no_guests);
        }
    }
}
