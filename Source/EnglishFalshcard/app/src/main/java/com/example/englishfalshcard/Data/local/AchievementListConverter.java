package com.example.englishfalshcard.Data.local;
import androidx.room.TypeConverter;
import com.example.englishfalshcard.Data.local.entities.Achievement;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import java.lang.reflect.Type;
import java.util.List;
public class AchievementListConverter {

    @TypeConverter
    public static String fromAchievementList(List<Achievement> achievements) {
        if (achievements == null) {
            return null;
        }
        Gson gson = new Gson();
        return gson.toJson(achievements);
    }

    @TypeConverter
    public static List<Achievement> toAchievementList(String achievementsJson) {
        if (achievementsJson == null) {
            return null;
        }
        Gson gson = new Gson();
        Type type = new TypeToken<List<Achievement>>(){}.getType();
        return gson.fromJson(achievementsJson, type);
    }
}
