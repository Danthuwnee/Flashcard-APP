package com.example.englishfalshcard.Data.local;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import androidx.room.TypeConverters;

import com.example.englishfalshcard.Data.local.StringListConverter; // Import converter
import com.example.englishfalshcard.Data.local.dao.AchievementDao;
import com.example.englishfalshcard.Data.local.dao.FolderDao;
import com.example.englishfalshcard.Data.local.dao.TopicDao;
import com.example.englishfalshcard.Data.local.dao.VocabularyDao;
import com.example.englishfalshcard.Data.local.dao.UserDao;
import com.example.englishfalshcard.Data.local.entities.Achievement;
import com.example.englishfalshcard.Data.local.entities.Folder;
import com.example.englishfalshcard.Data.local.entities.Topic;
import com.example.englishfalshcard.Data.local.entities.Vocabulary;
import com.example.englishfalshcard.Data.local.entities.User;

// Khai báo database và version
@Database(
        entities = {Folder.class, Topic.class, Vocabulary.class, User.class, Achievement.class},
        version = 2,
        exportSchema = false // Xuất schema để quản lý thay đổi
)

@TypeConverters({StringListConverter.class}) // Đăng ký converter
public abstract class AppDatabase extends RoomDatabase {
    private static volatile AppDatabase INSTANCE;

    // Khai báo các DAO
    public abstract FolderDao folderDao();
    public abstract TopicDao topicDao();
    public abstract VocabularyDao vocabularyDao();
    public abstract UserDao userDao();
    public abstract AchievementDao achievementDao();

    // Phương thức khởi tạo singleton
    public static AppDatabase getInstance(Context context) {
        if (INSTANCE == null) {
            synchronized (AppDatabase.class) {
                if (INSTANCE == null) {
                    INSTANCE = Room.databaseBuilder(
                                    context.getApplicationContext(),
                                    AppDatabase.class,
                                    "english_flashcard.db"
                            )
                            .fallbackToDestructiveMigration() // Xóa dữ liệu nếu không có migration
                            .build();
                }
            }
        }
        return INSTANCE;
    }
}
