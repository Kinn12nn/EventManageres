package com.example.eventmanageradmin;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SearchView;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.eventmanageradmin.adapters.EventAdapter;
import com.example.eventmanageradmin.database.DatabaseHelper;
import com.example.eventmanageradmin.models.Event;
import com.example.eventmanageradmin.utils.FirebaseSyncHelper;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity implements EventAdapter.OnEventClickListener {

    private DatabaseHelper dbHelper;
    private final List<Event> eventList = new ArrayList<>();
    private EventAdapter eventAdapter;

    private TextView tvEmptyEvents;
    private Button btnResetFilter, btnSyncCloud;
    private SearchView svSearchEvent;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        dbHelper = new DatabaseHelper(this);

        tvEmptyEvents = findViewById(R.id.tvEmptyEvents);
        btnResetFilter = findViewById(R.id.btnResetFilter);
        btnSyncCloud = findViewById(R.id.btnSyncCloud);
        svSearchEvent = findViewById(R.id.svSearchEvent);

        Button btnAddEvent = findViewById(R.id.btnAddEvent);
        Button btnAdvancedSearch = findViewById(R.id.btnAdvancedSearch);
        RecyclerView rvEvents = findViewById(R.id.rvEvents);

        eventAdapter = new EventAdapter(eventList, this);
        rvEvents.setLayoutManager(new LinearLayoutManager(this));
        rvEvents.setAdapter(eventAdapter);

        btnAddEvent.setOnClickListener(v -> startActivity(new Intent(this, AddEditEventActivity.class)));

        btnAdvancedSearch.setOnClickListener(v -> showAdvancedSearchDialog());

        btnResetFilter.setOnClickListener(v -> {
            svSearchEvent.setQuery("", false);
            btnResetFilter.setVisibility(View.GONE);
            loadAllEvents();
        });

        btnSyncCloud.setOnClickListener(v -> syncWithFirebase());

        svSearchEvent.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                filterEventsByKeyword(query);
                return true;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                filterEventsByKeyword(newText);
                return true;
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadAllEvents();
    }

    private void loadAllEvents() {
        eventList.clear();
        eventList.addAll(dbHelper.getAllEvents());
        eventAdapter.notifyDataSetChanged();
        tvEmptyEvents.setVisibility(eventList.isEmpty() ? View.VISIBLE : View.GONE);
    }

    private void filterEventsByKeyword(String keyword) {
        eventList.clear();
        if (keyword == null || keyword.trim().isEmpty()) {
            eventList.addAll(dbHelper.getAllEvents());
        } else {
            eventList.addAll(dbHelper.searchEvents(keyword));
        }
        eventAdapter.notifyDataSetChanged();
        tvEmptyEvents.setVisibility(eventList.isEmpty() ? View.VISIBLE : View.GONE);
    }

    // Hộp thoại tìm kiếm nâng cao theo Date & Organizer (Mục d)
    private void showAdvancedSearchDialog() {
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(50, 30, 50, 10);

        final EditText etDate = new EditText(this);
        etDate.setHint("Date (e.g., DD/MM/YYYY)");
        layout.addView(etDate);

        final EditText etOrganizer = new EditText(this);
        etOrganizer.setHint("Organizer name");
        layout.addView(etOrganizer);

        new AlertDialog.Builder(this)
                .setTitle("Advanced Search")
                .setMessage("Filter events by Date and/or Organizer:")
                .setView(layout)
                .setPositiveButton("Search", (dialog, which) -> {
                    String dateQuery = etDate.getText().toString().trim();
                    String orgQuery = etOrganizer.getText().toString().trim();

                    eventList.clear();
                    eventList.addAll(dbHelper.advancedSearchEvents(dateQuery, orgQuery));
                    eventAdapter.notifyDataSetChanged();

                    tvEmptyEvents.setVisibility(eventList.isEmpty() ? View.VISIBLE : View.GONE);
                    btnResetFilter.setVisibility(View.VISIBLE);
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    // Đồng bộ dữ liệu lên Firebase Cloud trên Thread nền (Mục e & f)
    private void syncWithFirebase() {
        FirebaseSyncHelper.syncAllData(this, dbHelper, new FirebaseSyncHelper.SyncCallback() {
            @Override
            public void onSyncStarted() {
                btnSyncCloud.setEnabled(false);
                btnSyncCloud.setText("Syncing...");
            }

            @Override
            public void onSyncSuccess(String message) {
                btnSyncCloud.setEnabled(true);
                btnSyncCloud.setText("☁️ Sync Cloud");
                Toast.makeText(MainActivity.this, message, Toast.LENGTH_LONG).show();
                loadAllEvents(); // Cập nhật nhãn Pending Sync -> Synced
            }

            @Override
            public void onSyncError(String error) {
                btnSyncCloud.setEnabled(true);
                btnSyncCloud.setText("☁️ Sync Cloud");
                new AlertDialog.Builder(MainActivity.this)
                        .setTitle("Cloud Sync Failed")
                        .setMessage(error)
                        .setPositiveButton("OK", null)
                        .show();
            }
        });
    }

    @Override
    public void onEventClick(Event event) {
        Intent intent = new Intent(this, EventDetailActivity.class);
        intent.putExtra("EVENT_ID", event.getEventId());
        startActivity(intent);
    }
}