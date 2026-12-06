package com.example.eventmanageradmin.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.eventmanageradmin.R;
import com.example.eventmanageradmin.models.Session;

import java.util.List;

public class SessionAdapter extends RecyclerView.Adapter<SessionAdapter.SessionViewHolder> {

    public interface OnSessionActionListener {
        void onEditSession(Session session);
        void onDeleteSession(Session session);
    }

    private final List<Session> sessionList;
    private final OnSessionActionListener listener;

    public SessionAdapter(List<Session> sessionList, OnSessionActionListener listener) {
        this.sessionList = sessionList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public SessionViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_session, parent, false);
        return new SessionViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull SessionViewHolder holder, int position) {
        Session session = sessionList.get(position);
        holder.tvTitle.setText("#" + session.getSessionId() + " - " + session.getSessionName());
        holder.tvType.setText(session.getSessionType());
        holder.tvTime.setText("Time: " + session.getSessionTime());

        String speaker = (session.getSpeaker() == null || session.getSpeaker().isEmpty()) ? "N/A" : session.getSpeaker();
        String room = (session.getRoom() == null || session.getRoom().isEmpty()) ? "N/A" : session.getRoom();
        holder.tvDetails.setText("Speaker: " + speaker + " | Room: " + room);

        holder.btnEdit.setOnClickListener(v -> listener.onEditSession(session));
        holder.btnDelete.setOnClickListener(v -> listener.onDeleteSession(session));
    }

    @Override
    public int getItemCount() {
        return sessionList.size();
    }

    static class SessionViewHolder extends RecyclerView.ViewHolder {
        TextView tvTitle, tvType, tvTime, tvDetails;
        Button btnEdit, btnDelete;

        public SessionViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTitle = itemView.findViewById(R.id.tvSessionTitle);
            tvType = itemView.findViewById(R.id.tvSessionType);
            tvTime = itemView.findViewById(R.id.tvSessionTime);
            tvDetails = itemView.findViewById(R.id.tvSessionDetails);
            btnEdit = itemView.findViewById(R.id.btnEditSession);
            btnDelete = itemView.findViewById(R.id.btnDeleteSession);
        }
    }
}