package com.example.englishfalshcard.Data.local;
import androidx.room.TypeConverter;
import com.example.englishfalshcard.Data.local.entities.Topic;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import java.lang.reflect.Type;
import java.util.List;
public class TopicListConverter {
    @TypeConverter
    public static List<Topic> fromString(String value) {
        Type listType = new TypeToken<List<Topic>>() {}.getType();
        return new Gson().fromJson(value, listType);
    }
    @TypeConverter
    public static String fromList(List<Topic> list) {
        Gson gson = new Gson();
        return gson.toJson(list);
    }
}
