package com.example.projectpmd_volunteerme.util;

import androidx.room.TypeConverter;

import java.util.Date;

/**
 * Utility class to convert Date objects to Long and vice versa for Room persistence
 */
public class DateConverter {
    @TypeConverter
    public static Date fromTimestamp(Long value) {
        return value == null ? null : new Date(value);
    }

    @TypeConverter
    public static Long dateToTimestamp(Date date) {
        return date == null ? null : date.getTime();
    }
} 