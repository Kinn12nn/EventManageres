package com.example.eventmanageradmin;

import android.Manifest;
import android.app.AlertDialog;
import android.app.DatePickerDialog;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.location.Address;
import android.location.Geocoder;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.example.eventmanageradmin.database.DatabaseHelper;
import com.example.eventmanageradmin.models.Event;
import com.example.eventmanageradmin.utils.ValidationUtils;
import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public class AddEditEventActivity extends AppCompatActivity {

    private EditText etEventName, etEventDate, etLocation, etOrganizer, etDescription, etContactEmail, etContactPhone;
    private TextView tvFormHeader, tvPhotoStatus;
    private ImageView ivEventPreview;
    private DatabaseHelper dbHelper;
    private FusedLocationProviderClient fusedLocationClient;

    private Event existingEvent = null;
    private String savedImagePath = "";

    // Launcher chụp ảnh từ Camera (Mục f)
    private final ActivityResultLauncher<Void> takePhotoLauncher =
            registerForActivityResult(new ActivityResultContracts.TakePicturePreview(), bitmap -> {
                if (bitmap != null) {
                    savedImagePath = saveBitmapToInternalStorage(bitmap);
                    ivEventPreview.setImageBitmap(bitmap);
                    ivEventPreview.setVisibility(View.VISIBLE);
                    tvPhotoStatus.setText("Photo attached!");
                }
            });

    // Launcher xin quyền Camera
    private final ActivityResultLauncher<String> cameraPermissionLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), isGranted -> {
                if (isGranted) {
                    takePhotoLauncher.launch(null);
                } else {
                    Toast.makeText(this, "Camera permission denied", Toast.LENGTH_SHORT).show();
                }
            });

    // Launcher xin quyền GPS (Mục f)
    private final ActivityResultLauncher<String> locationPermissionLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), isGranted -> {
                if (isGranted) {
                    fetchCurrentLocation();
                } else {
                    Toast.makeText(this, "Location permission denied", Toast.LENGTH_SHORT).show();
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_edit_event);

        dbHelper = new DatabaseHelper(this);
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);

        tvFormHeader = findViewById(R.id.tvFormHeader);
        etEventName = findViewById(R.id.etEventName);
        etEventDate = findViewById(R.id.etEventDate);
        etLocation = findViewById(R.id.etLocation);
        etOrganizer = findViewById(R.id.etOrganizer);
        etDescription = findViewById(R.id.etDescription);
        etContactEmail = findViewById(R.id.etContactEmail);
        etContactPhone = findViewById(R.id.etContactPhone);
        tvPhotoStatus = findViewById(R.id.tvPhotoStatus);
        ivEventPreview = findViewById(R.id.ivEventPreview);

        Button btnGetGps = findViewById(R.id.btnGetGpsLocation);
        Button btnTakePhoto = findViewById(R.id.btnTakePhoto);
        Button btnReviewAndSave = findViewById(R.id.btnReviewAndSave);

        // Kiểm tra nếu đang ở chế độ Edit Event
        if (getIntent().hasExtra("EVENT_DATA")) {
            existingEvent = (Event) getIntent().getSerializableExtra("EVENT_DATA");
            populateExistingData();
        }

        etEventDate.setOnClickListener(v -> showDatePicker());

        btnGetGps.setOnClickListener(v -> {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
                fetchCurrentLocation();
            } else {
                locationPermissionLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION);
            }
        });

        btnTakePhoto.setOnClickListener(v -> {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) {
                takePhotoLauncher.launch(null);
            } else {
                cameraPermissionLauncher.launch(Manifest.permission.CAMERA);
            }
        });

        btnReviewAndSave.setOnClickListener(v -> validateAndShowConfirmation());
    }

    private void populateExistingData() {
        tvFormHeader.setText("Edit Event");
        etEventName.setText(existingEvent.getEventName());
        etEventDate.setText(existingEvent.getEventDate());
        etLocation.setText(existingEvent.getLocation());
        etOrganizer.setText(existingEvent.getOrganizer());
        etDescription.setText(existingEvent.getDescription());
        etContactEmail.setText(existingEvent.getContactEmail());
        etContactPhone.setText(existingEvent.getContactPhone());

        savedImagePath = existingEvent.getImagePath();
        if (savedImagePath != null && !savedImagePath.isEmpty()) {
            File imgFile = new File(savedImagePath);
            if (imgFile.exists()) {
                ivEventPreview.setImageBitmap(BitmapFactory.decodeFile(imgFile.getAbsolutePath()));
                ivEventPreview.setVisibility(View.VISIBLE);
                tvPhotoStatus.setText("Photo attached");
            }
        }
    }

    private void showDatePicker() {
        Calendar cal = Calendar.getInstance();
        new DatePickerDialog(this, (view, year, month, dayOfMonth) -> {
            String dateStr = String.format(Locale.US, "%02d/%02d/%04d", dayOfMonth, month + 1, year);
            etEventDate.setText(dateStr);
            etEventDate.setError(null);
        }, cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH)).show();
    }

    private void fetchCurrentLocation() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            return;
        }
        Toast.makeText(this, "Fetching GPS location...", Toast.LENGTH_SHORT).show();
        fusedLocationClient.getLastLocation().addOnSuccessListener(this, location -> {
            if (location != null) {
                try {
                    Geocoder geocoder = new Geocoder(this, Locale.getDefault());
                    List<Address> addresses = geocoder.getFromLocation(location.getLatitude(), location.getLongitude(), 1);
                    if (addresses != null && !addresses.isEmpty()) {
                        etLocation.setText(addresses.get(0).getAddressLine(0));
                    } else {
                        etLocation.setText(location.getLatitude() + ", " + location.getLongitude());
                    }
                    etLocation.setError(null);
                } catch (IOException e) {
                    etLocation.setText(location.getLatitude() + ", " + location.getLongitude());
                }
            } else {
                Toast.makeText(this, "Unable to detect location. Make sure GPS is enabled.", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private String saveBitmapToInternalStorage(Bitmap bitmap) {
        File dir = getFilesDir();
        File file = new File(dir, "event_" + System.currentTimeMillis() + ".jpg");
        try (FileOutputStream fos = new FileOutputStream(file)) {
            bitmap.compress(Bitmap.CompressFormat.JPEG, 85, fos);
            return file.getAbsolutePath();
        } catch (IOException e) {
            return "";
        }
    }

    private void validateAndShowConfirmation() {
        String name = etEventName.getText().toString().trim();
        String date = etEventDate.getText().toString().trim();
        String location = etLocation.getText().toString().trim();
        String organizer = etOrganizer.getText().toString().trim();
        String description = etDescription.getText().toString().trim();
        String email = etContactEmail.getText().toString().trim();
        String phone = etContactPhone.getText().toString().trim();

        // 1. Kiểm tra các trường bắt buộc (Required)
        if (TextUtils.isEmpty(name)) {
            etEventName.setError("Please enter the event name");
            etEventName.requestFocus();
            return;
        }
        if (TextUtils.isEmpty(date)) {
            etEventDate.setError("Please enter the event date");
            etEventDate.requestFocus();
            return;
        }
        if (!ValidationUtils.isValidDate(date)) {
            etEventDate.setError("Invalid date! Format must be DD/MM/YYYY");
            etEventDate.requestFocus();
            return;
        }
        if (TextUtils.isEmpty(location)) {
            etLocation.setError("Please enter the event location");
            etLocation.requestFocus();
            return;
        }
        if (TextUtils.isEmpty(organizer)) {
            etOrganizer.setError("Please enter the event organizer");
            etOrganizer.requestFocus();
            return;
        }

        // 2. Kiểm tra định dạng các trường tùy chọn (Optional) nếu có nhập
        if (!ValidationUtils.isValidOptionalEmail(email)) {
            etContactEmail.setError("Invalid email format");
            etContactEmail.requestFocus();
            return;
        }
        if (!ValidationUtils.isValidOptionalPhone(phone)) {
            etContactPhone.setError("Invalid phone number (9-15 digits)");
            etContactPhone.requestFocus();
            return;
        }

        // 3. Kiểm tra trùng lặp Tên + Ngày
        int excludeId = (existingEvent != null) ? existingEvent.getEventId() : -1;
        if (dbHelper.isDuplicateEvent(name, date, excludeId)) {
            etEventName.setError("An event with the same name and date already exists!");
            etEventName.requestFocus();
            return;
        }

        // 4. Hiển thị Confirmation Dialog để người dùng xem lại & có thể quay lại sửa (Mục a)
        String summary = "• Event Name: " + name + "\n" +
                "• Date: " + date + "\n" +
                "• Location: " + location + "\n" +
                "• Organizer: " + organizer + "\n" +
                "• Description: " + (description.isEmpty() ? "N/A" : description) + "\n" +
                "• Contact Email: " + (email.isEmpty() ? "N/A" : email) + "\n" +
                "• Contact Phone: " + (phone.isEmpty() ? "N/A" : phone) + "\n" +
                "• Photo Attached: " + (savedImagePath.isEmpty() ? "No" : "Yes");

        new AlertDialog.Builder(this)
                .setTitle("Confirm Event Details")
                .setMessage(summary)
                .setPositiveButton("Confirm & Save", (dialog, which) -> {
                    if (existingEvent == null) {
                        Event newEvent = new Event(name, date, location, organizer, description, email, phone, savedImagePath);
                        dbHelper.insertEvent(newEvent);
                        Toast.makeText(this, "Event saved successfully!", Toast.LENGTH_SHORT).show();
                    } else {
                        existingEvent.setEventName(name);
                        existingEvent.setEventDate(date);
                        existingEvent.setLocation(location);
                        existingEvent.setOrganizer(organizer);
                        existingEvent.setDescription(description);
                        existingEvent.setContactEmail(email);
                        existingEvent.setContactPhone(phone);
                        existingEvent.setImagePath(savedImagePath);
                        dbHelper.updateEvent(existingEvent);
                        Toast.makeText(this, "Event updated successfully!", Toast.LENGTH_SHORT).show();
                    }
                    finish();
                })
                .setNegativeButton("Go Back & Edit", null)
                .show();
    }
}