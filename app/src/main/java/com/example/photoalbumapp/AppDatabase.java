package com.example.photoalbumapp;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import androidx.room.migration.Migration;
import androidx.sqlite.db.SupportSQLiteDatabase;

@Database(entities = {Photo.class}, version = 2, exportSchema = false)
public abstract class AppDatabase extends RoomDatabase {

    private static final String DATABASE_NAME = "photo_database";

    /**
     * Version 2 makes the Picsum id unique so a photo can only be saved once.
     * Duplicate rows saved by version 1 are removed first, keeping the oldest,
     * so existing favorites survive the upgrade.
     */
    static final Migration MIGRATION_1_2 = new Migration(1, 2) {
        @Override
        public void migrate(@NonNull SupportSQLiteDatabase db) {
            db.execSQL("DELETE FROM `photos` WHERE `localId` NOT IN "
                    + "(SELECT MIN(`localId`) FROM `photos` GROUP BY `apiId`)");
            db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_photos_apiId` ON `photos` (`apiId`)");
        }
    };

    private static volatile AppDatabase instance;

    public abstract PhotoDao photoDao();

    public static AppDatabase getInstance(Context context) {
        if (instance == null) {
            synchronized (AppDatabase.class) {
                if (instance == null) {
                    instance = Room.databaseBuilder(context.getApplicationContext(),
                                    AppDatabase.class, DATABASE_NAME)
                            .addMigrations(MIGRATION_1_2)
                            .build();
                }
            }
        }
        return instance;
    }
}
