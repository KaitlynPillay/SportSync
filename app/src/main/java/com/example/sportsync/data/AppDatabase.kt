package com.example.sportsync.data


import android.annotation.SuppressLint
import android.content.Context
import androidx.room3.Room
import androidx.room3.Database
import androidx.room3.RoomDatabase
import com.example.SportSync.data.User

@SuppressLint("RestrictedApi")
@Database(entities = [User::class], version = 1)
abstract class AppDatabase : RoomDatabase() {

    abstract fun userDao(): UserDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "sportsync_database"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}