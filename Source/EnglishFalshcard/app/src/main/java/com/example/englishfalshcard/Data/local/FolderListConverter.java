package com.example.englishfalshcard.Data.local;

import androidx.room.TypeConverter;
import com.example.englishfalshcard.Data.local.entities.Folder;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import java.lang.reflect.Type;
import java.util.List;

public class FolderListConverter {

    @TypeConverter
    public static List<Folder> fromString(String value) {
        Type listType = new TypeToken<List<Folder>>() {}.getType();
        return new Gson().fromJson(value, listType);
    }

    @TypeConverter
    public static String fromList(List<Folder> list) {
        Gson gson = new Gson();
        return gson.toJson(list);
    }
}
