package com.example.englishfalshcard.Data.local;
import androidx.room.TypeConverter;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

public class StringListConverter {
    @TypeConverter
    public static String fromList(List<String> list) {
        return list != null ? String.join(",", list) : null;
    }

    @TypeConverter
    public static List<String> fromString(String value) {
        return value != null ? Arrays.stream(value.split(","))
                .map(String::trim)
                .collect(Collectors.toList()) : null;
    }
}
