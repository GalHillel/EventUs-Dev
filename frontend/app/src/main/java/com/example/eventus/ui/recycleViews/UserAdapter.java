package com.example.eventus.ui.recycleViews;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.eventus.R;
import com.example.eventus.data.model.UserDisplay;
import com.example.eventus.data.model.UserEvent;
import com.example.eventus.databinding.ItemUserBinding;
import com.example.eventus.ui.common.Avatars;

import java.util.Collections;
import java.util.List;

/** The people of an event. The organizer of the event can also accept, decline and remove. */
public class UserAdapter extends RecyclerView.Adapter<UserAdapter.UserHolder> {
    public interface Listener {
        void onOpen(UserDisplay user);

        void onAccept(UserDisplay user);

        /** @param waiting true for a request, false for someone who was accepted */
        void onRemove(UserDisplay user, boolean waiting);
    }

    private final Listener listener;
    private List<UserDisplay> users = Collections.emptyList();
    private UserEvent event;
    private boolean canManage;

    public UserAdapter(Listener listener) {
        this.listener = listener;
    }

    public void show(List<UserDisplay> newUsers, UserEvent newEvent, boolean isOrganizer) {
        users = newUsers;
        event = newEvent;
        canManage = isOrganizer && !newEvent.hasEnded();
        notifyDataSetChanged();
    }

    @Override
    public int getItemCount() {
        return users.size();
    }

    @NonNull
    @Override
    public UserHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new UserHolder(ItemUserBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull UserHolder holder, int position) {
        UserDisplay user = users.get(position);
        ItemUserBinding row = holder.binding;
        boolean organizer = user.get_id().equals(event.getCreatorId());
        boolean waiting = Boolean.FALSE.equals(event.statusOf(user.get_id()));

        Avatars.show(row.avatar, user.getName(), user.getProfile_pic());
        row.name.setText(user.getName());
        row.role.setText(organizer ? R.string.role_organizer : waiting ? R.string.role_waiting : R.string.role_going);
        row.role.setTextColor(row.role.getContext().getColor(waiting ? R.color.magenta : R.color.ink_soft));
        row.row.setOnClickListener(v -> listener.onOpen(user));

        row.request.setVisibility(canManage && waiting ? View.VISIBLE : View.GONE);
        row.accept.setOnClickListener(v -> listener.onAccept(user));
        row.decline.setOnClickListener(v -> listener.onRemove(user, true));
        row.remove.setVisibility(canManage && !waiting && !organizer ? View.VISIBLE : View.GONE);
        row.remove.setOnClickListener(v -> listener.onRemove(user, false));
    }

    static class UserHolder extends RecyclerView.ViewHolder {
        final ItemUserBinding binding;

        UserHolder(ItemUserBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}
