package com.example.eventmanageradmin.utils;

import android.content.Context;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.os.Handler;
import android.os.Looper;

import com.example.eventmanageradmin.database.DatabaseHelper;
import com.example.eventmanageradmin.models.Event;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class FirebaseSyncHelper {

    public interface SyncCallback {
        void onSyncStarted();
        void onSyncSuccess(String message);
        void onSyncError(String error);
    }

    public static boolean isNetworkAvailable(Context context) {
        ConnectivityManager cm = (ConnectivityManager) context.getSystemService(Context.CONNECTIVITY_SERVICE);
        if (cm == null) return false;
        Network network = cm.getActiveNetwork();
        if (network == null) return false;
        NetworkCapabilities capabilities = cm.getNetworkCapabilities(network);
        return capabilities != null && (
                capabilities.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) ||
                        capabilities.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) ||
                        capabilities.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET));
    }

    public static void syncAllData(Context context, DatabaseHelper dbHelper, SyncCallback callback) {
        if (!isNetworkAvailable(context)) {
            callback.onSyncError("No Internet connection! Please check your network and try again.");
            return;
        }

        callback.onSyncStarted();
        ExecutorService executor = Executors.newSingleThreadExecutor();
        Handler mainHandler = new Handler(Looper.getMainLooper());

        executor.execute(() -> {
            try {
                DatabaseReference eventsRef = FirebaseDatabase.getInstance().getReference("events");
                List<Event> eventsToUpload = dbHelper.getEventsToSync();
                List<Integer> deletedIds = dbHelper.getDeletedEventIds();

                if (eventsToUpload.isEmpty() && deletedIds.isEmpty()) {
                    mainHandler.post(() -> callback.onSyncSuccess("All local data is already up to date with Cloud!"));
                    return;
                }

                for (int delId : deletedIds) {
                    eventsRef.child(String.valueOf(delId)).removeValue();
                    dbHelper.clearDeletedEventId(delId);
                }

                for (Event event : eventsToUpload) {
                    eventsRef.child(String.valueOf(event.getEventId())).setValue(event);
                    dbHelper.markEventSynced(event.getEventId());
                }

                int totalSynced = eventsToUpload.size() + deletedIds.size();
                mainHandler.post(() -> callback.onSyncSuccess("Synchronized " + totalSynced + " change(s) to Cloud successfully!"));
            } catch (Exception e) {
                mainHandler.post(() -> callback.onSyncError("Sync failed: " + e.getMessage()));
            }
        });
    }
}
