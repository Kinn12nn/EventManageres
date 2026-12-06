package com.example.eventmanageradmin.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.example.eventmanageradmin.R;
import com.example.eventmanageradmin.models.Event;

import java.util.List;

public class EventAdapter extends RecyclerView.Adapter<EventAdapter.EventViewHolder> {

    public interface OnEventClickListener {
        void onEventClick(Event event);
    }

    private final List<Event> eventList;
    private final OnEventClickListener listener;

    public EventAdapter(List<Event> eventList, OnEventClickListener listener) {
        this.eventList = eventList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public EventViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_event, parent, false);
        return new EventViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull EventViewHolder holder, int position) {
        Event event = eventList.get(position);
        holder.tvName.setText(event.getEventName());
        holder.tvDate.setText("Date: " + event.getEventDate());
        holder.tvLocation.setText("Location: " + event.getLocation());
        holder.tvOrganizer.setText("Organizer: " + event.getOrganizer());
        holder.tvSessionCount.setText(event.getTotalSessions() + " Sessions");

        if (event.getSyncStatus() == 1) {
            holder.tvSyncBadge.setText("Synced");
            holder.tvSyncBadge.setBackgroundColor(ContextCompat.getColor(holder.itemView.getContext(), R.color.synced_green));
        } else {
            holder.tvSyncBadge.setText("Pending Sync");
            holder.tvSyncBadge.setBackgroundColor(ContextCompat.getColor(holder.itemView.getContext(), R.color.unsynced_orange));
        }

        holder.itemView.setOnClickListener(v -> listener.onEventClick(event));
    }

    @Override
    public int getItemCount() {
        return eventList.size();
    }

    static class EventViewHolder extends RecyclerView.ViewHolder {
        TextView tvName, tvDate, tvLocation, tvOrganizer, tvSessionCount, tvSyncBadge;

        public EventViewHolder(@NonNull View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tvEventName);
            tvDate = itemView.findViewById(R.id.tvEventDate);
            tvLocation = itemView.findViewById(R.id.tvEventLocation);
            tvOrganizer = itemView.findViewById(R.id.tvEventOrganizer);
            tvSessionCount = itemView.findViewById(R.id.tvSessionCount);
            tvSyncBadge = itemView.findViewById(R.id.tvSyncBadge);
        }
    }
}