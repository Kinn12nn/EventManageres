package com.example.eventmanageradmin;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SearchView;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.eventmanageradmin.adapters.SessionAdapter;
import com.example.eventmanageradmin.database.DatabaseHelper;
import com.example.eventmanageradmin.models.Event;
import com.example.eventmanageradmin.models.Session;

import java.util.ArrayList;
import java.util.List;

public class EventDetailActivity extends AppCompatActivity implements SessionAdapter.OnSessionActionListener {

    private TextView tvName, tvInfo, tvContact, tvDesc, tvSessionsHeader;
    private DatabaseHelper dbHelper;
    private int eventId;
    private Event currentEvent;

    private final List<Session> sessionList = new ArrayList<>();
    private SessionAdapter sessionAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_event_detail);

        dbHelper = new DatabaseHelper(this);
        eventId = getIntent().getIntExtra("EVENT_ID", -1);

        tvName = findViewById(R.id.tvDetailEventName);
        tvInfo = findViewById(R.id.tvDetailEventInfo);
        tvContact = findViewById(R.id.tvDetailEventContact);
        tvDesc = findViewById(R.id.tvDetailEventDesc);
        tvSessionsHeader = findViewById(R.id.tvSessionsHeader);

        Button btnEditEvent = findViewById(R.id.btnEditEvent);
        Button btnDeleteEvent = findViewById(R.id.btnDeleteEvent);
        Button btnExportSchedule = findViewById(R.id.btnExportSchedule);
        Button btnAddSession = findViewById(R.id.btnAddSession);
        SearchView svSearchSession = findViewById(R.id.svSearchSession);
        RecyclerView rvSessions = findViewById(R.id.rvSessions);

        sessionAdapter = new SessionAdapter(sessionList, this);
        rvSessions.setLayoutManager(new LinearLayoutManager(this));
        rvSessions.setAdapter(sessionAdapter);

        btnEditEvent.setOnClickListener(v -> {
            Intent intent = new Intent(this, AddEditEventActivity.class);
            intent.putExtra("EVENT_DATA", currentEvent);
            startActivity(intent);
        });

        btnDeleteEvent.setOnClickListener(v -> confirmDeleteEvent());
        btnExportSchedule.setOnClickListener(v -> exportSchedule());

        btnAddSession.setOnClickListener(v -> {
            Intent intent = new Intent(this, AddEditSessionActivity.class);
            intent.putExtra("EVENT_ID", eventId);
            startActivity(intent);
        });

        svSearchSession.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                loadSessions(query);
                return true;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                loadSessions(newText);
                return true;
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadEventAndSessions();
    }

    private void loadEventAndSessions() {
        currentEvent = dbHelper.getEventById(eventId);
        if (currentEvent == null) {
            finish();
            return;
        }
        tvName.setText(currentEvent.getEventName());
        tvInfo.setText("Date: " + currentEvent.getEventDate() + "  |  Location: " + currentEvent.getLocation() + "\nOrganizer: " + currentEvent.getOrganizer());

        String email = (currentEvent.getContactEmail() == null || currentEvent.getContactEmail().isEmpty()) ? "N/A" : currentEvent.getContactEmail();
        String phone = (currentEvent.getContactPhone() == null || currentEvent.getContactPhone().isEmpty()) ? "N/A" : currentEvent.getContactPhone();
        tvContact.setText("Email: " + email + "  |  Phone: " + phone);

        String desc = (currentEvent.getDescription() == null || currentEvent.getDescription().isEmpty()) ? "No description" : currentEvent.getDescription();
        tvDesc.setText("Description: " + desc);

        loadSessions("");
    }

    private void loadSessions(String keyword) {
        sessionList.clear();
        sessionList.addAll(dbHelper.searchSessions(eventId, keyword));
        sessionAdapter.notifyDataSetChanged();
        tvSessionsHeader.setText("Sessions (" + sessionList.size() + ")");
    }

    private void confirmDeleteEvent() {
        new AlertDialog.Builder(this)
                .setTitle("Delete Event")
                .setMessage("Deleting this event will also delete all of its sessions. Continue?")
                .setPositiveButton("Delete", (dialog, which) -> {
                    dbHelper.deleteEvent(eventId);
                    Toast.makeText(this, "Event and all linked sessions deleted", Toast.LENGTH_SHORT).show();
                    finish();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    // Export session schedule (Mục f)
    private void exportSchedule() {
        if (currentEvent == null) return;
        StringBuilder sb = new StringBuilder();
        sb.append("EVENT SCHEDULE: ").append(currentEvent.getEventName()).append("\n");
        sb.append("Date: ").append(currentEvent.getEventDate()).append(" | Location: ").append(currentEvent.getLocation()).append("\n");
        sb.append("Organizer: ").append(currentEvent.getOrganizer()).append("\n\n");
        sb.append("SESSIONS (").append(sessionList.size()).append("):\n");

        if (sessionList.isEmpty()) {
            sb.append("- No sessions scheduled yet.\n");
        } else {
            for (Session s : sessionList) {
                sb.append("• [").append(s.getSessionTime()).append("] ")
                        .append(s.getSessionName()).append(" (").append(s.getSessionType()).append(")\n")
                        .append("  Speaker: ").append(s.getSpeaker() == null || s.getSpeaker().isEmpty() ? "N/A" : s.getSpeaker())
                        .append(" | Room: ").append(s.getRoom() == null || s.getRoom().isEmpty() ? "N/A" : s.getRoom()).append("\n");
            }
        }

        Intent shareIntent = new Intent(Intent.ACTION_SEND);
        shareIntent.setType("text/plain");
        shareIntent.putExtra(Intent.EXTRA_SUBJECT, "Schedule - " + currentEvent.getEventName());
        shareIntent.putExtra(Intent.EXTRA_TEXT, sb.toString());
        startActivity(Intent.createChooser(shareIntent, "Export Event Schedule"));
    }

    @Override
    public void onEditSession(Session session) {
        Intent intent = new Intent(this, AddEditSessionActivity.class);
        intent.putExtra("EVENT_ID", eventId);
        intent.putExtra("SESSION_DATA", session);
        startActivity(intent);
    }

    @Override
    public void onDeleteSession(Session session) {
        new AlertDialog.Builder(this)
                .setTitle("Delete Session")
                .setMessage("Delete session \"" + session.getSessionName() + "\"?")
                .setPositiveButton("Delete", (dialog, which) -> {
                    dbHelper.deleteSession(session.getSessionId(), eventId);
                    loadSessions("");
                    Toast.makeText(this, "Session deleted", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
}