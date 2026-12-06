package com.example.eventmanageradmin.utils;

import android.util.Patterns;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Locale;

public class ValidationUtils {

    public static boolean isValidDate(String dateStr) {
        if (dateStr == null || !dateStr.matches("\\d{2}/\\d{2}/\\d{4}")) {
            return false;
        }
        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy", Locale.US);
        sdf.setLenient(false);
        try {
            sdf.parse(dateStr);
            return true;
        } catch (ParseException e) {
            return false;
        }
    }

    public static boolean isValidOptionalEmail(String email) {
        if (email == null || email.trim().isEmpty()) {
            return true;
        }
        return Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches();
    }

    public static boolean isValidOptionalPhone(String phone) {
        if (phone == null || phone.trim().isEmpty()) {
            return true;
        }
        return phone.trim().matches("^[+]?[0-9]{9,15}$");
    }
}