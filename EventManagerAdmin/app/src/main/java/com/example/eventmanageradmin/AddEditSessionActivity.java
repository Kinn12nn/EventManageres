package com.example.eventmanageradmin;

import android.app.TimePickerDialog;
import android.os.Build;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.eventmanageradmin.database.DatabaseHelper;
import com.example.eventmanageradmin.models.Session;

import java.util.Calendar;
import java.util.Locale;

public class AddEditSessionActivity extends AppCompatActivity {

    private EditText etSessionId, etSessionName, etSessionTime, etSpeaker, etRoom, etSessionDescription;
    private Spinner spSessionType;
    private DatabaseHelper dbHelper;

    private int eventId;
    private Session existingSession = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_edit_session);

        dbHelper = new DatabaseHelper(this);
        eventId = getIntent().getIntExtra("EVENT_ID", -1);

        TextView tvHeader = findViewById(R.id.tvSessionFormHeader);
        etSessionId = findViewById(R.id.etSessionId);
        etSessionName = findViewById(R.id.etSessionName);
        etSessionTime = findViewById(R.id.etSessionTime);
        etSpeaker = findViewById(R.id.etSpeaker);
        etRoom = findViewById(R.id.etRoom);
        spSessionType = findViewById(R.id.spSessionType);
        etSessionDescription = findViewById(R.id.etSessionDescription);
        Button btnSave = findViewById(R.id.btnSaveSession);

        if (getIntent().hasExtra("SESSION_DATA")) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                existingSession = getIntent().getSerializableExtra("SESSION_DATA", Session.class);
            } else {
                existingSession = (Session) getIntent().getSerializableExtra("SESSION_DATA");
            }
        }

        if (existingSession != null) {
            tvHeader.setText(R.string.app_name);
            tvHeader.setText("Edit Session");
            etSessionId.setText("Session ID: #" + existingSession.getSessionId());
            etSessionName.setText(existingSession.getSessionName());
            etSessionTime.setText(existingSession.getSessionTime());
            etSpeaker.setText(existingSession.getSpeaker());
            etRoom.setText(existingSession.getRoom());
            etSessionDescription.setText(existingSession.getDescription());
            setSpinnerSelection(spSessionType, existingSession.getSessionType());
        } else {
            int autoId = dbHelper.getNextSessionId();
            etSessionId.setText("Session ID: #" + autoId + " (Auto-generated)");
        }

        etSessionTime.setOnClickListener(v -> showTimePicker());
        btnSave.setOnClickListener(v -> saveSession());
    }

    private void showTimePicker() {
        Calendar cal = Calendar.getInstance();
        new TimePickerDialog(this, (view, hourOfDay, minute) -> {
            String amPm = (hourOfDay >= 12) ? "PM" : "AM";
            int hour12 = (hourOfDay % 12 == 0) ? 12 : (hourOfDay % 12);
            String formattedTime = String.format(Locale.US, "%02d:%02d %s", hour12, minute, amPm);
            etSessionTime.setText(formattedTime);
            etSessionTime.setError(null);
        }, cal.get(Calendar.HOUR_OF_DAY), cal.get(Calendar.MINUTE), false).show();
    }

    private void saveSession() {
        String name = etSessionName.getText().toString().trim();
        String time = etSessionTime.getText().toString().trim();
        String speaker = etSpeaker.getText().toString().trim();
        String room = etRoom.getText().toString().trim();
        String type = spSessionType.getSelectedItem().toString();
        String desc = etSessionDescription.getText().toString().trim();

        if (TextUtils.isEmpty(name)) {
            etSessionName.setError("Please enter session name");
            etSessionName.requestFocus();
            return;
        }
        if (TextUtils.isEmpty(time)) {
            etSessionTime.setError("Please select or enter session time");
            etSessionTime.requestFocus();
            return;
        }

        if (existingSession == null) {
            Session newSession = new Session(eventId, name, time, speaker, room, type, desc);
            dbHelper.insertSession(newSession);
            Toast.makeText(this, "Session added!", Toast.LENGTH_SHORT).show();
        } else {
            existingSession.setSessionName(name);
            existingSession.setSessionTime(time);
            existingSession.setSpeaker(speaker);
            existingSession.setRoom(room);
            existingSession.setSessionType(type);
            existingSession.setDescription(desc);
            dbHelper.updateSession(existingSession);
            Toast.makeText(this, "Session updated!", Toast.LENGTH_SHORT).show();
        }
        finish();
    }

    private void setSpinnerSelection(Spinner spinner, String value) {
        ArrayAdapter<?> adapter = (ArrayAdapter<?>) spinner.getAdapter();
        for (int i = 0; i < adapter.getCount(); i++) {
            if (adapter.getItem(i).toString().equalsIgnoreCase(value)) {
                spinner.setSelection(i);
                break;
            }
        }
    }
}