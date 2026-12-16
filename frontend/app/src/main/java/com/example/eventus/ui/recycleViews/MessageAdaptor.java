package com.example.eventus.ui.recycleViews;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.core.content.res.ResourcesCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.example.eventus.R;
import com.example.eventus.data.model.UserDisplay;
import com.example.eventus.data.model.UserMessageDisplay;
import com.example.eventus.databinding.ItemMessageBinding;
import com.example.eventus.ui.common.Avatars;
import com.example.eventus.ui.common.Dates;

import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.function.Consumer;

public class MessageAdaptor extends RecyclerView.Adapter<MessageAdaptor.MessageHolder> {
    private final Consumer<UserMessageDisplay> onClick;
    private List<UserMessageDisplay> messages = Collections.emptyList();

    public MessageAdaptor(Consumer<UserMessageDisplay> onClick) {
        this.onClick = onClick;
    }

    public void show(List<UserMessageDisplay> newMessages) {
        messages = newMessages;
        notifyDataSetChanged();
    }

    @Override
    public int getItemCount() {
        return messages.size();
    }

    @NonNull
    @Override
    public MessageHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new MessageHolder(ItemMessageBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull MessageHolder holder, int position) {
        UserMessageDisplay message = messages.get(position);
        ItemMessageBinding row = holder.binding;
        UserDisplay sender = message.getSender();
        Avatars.show(row.avatar, message.getSenderName(), sender == null ? "" : sender.getProfile_pic());
        row.sender.setText(message.getSenderName());
        row.date.setText(Dates.ago(message.getDate(), new Date()));
        row.title.setText(message.getTitle());
        row.title.setTypeface(ResourcesCompat.getFont(row.title.getContext(), message.isRead() ? R.font.figtree_regular : R.font.figtree_bold));
        row.title.setTextColor(row.title.getContext().getColor(message.isRead() ? R.color.ink_soft : R.color.ink));
        row.unread.setVisibility(message.isRead() ? View.INVISIBLE : View.VISIBLE);
        row.row.setOnClickListener(v -> onClick.accept(message));
    }

    static class MessageHolder extends RecyclerView.ViewHolder {
        final ItemMessageBinding binding;

        MessageHolder(ItemMessageBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}
