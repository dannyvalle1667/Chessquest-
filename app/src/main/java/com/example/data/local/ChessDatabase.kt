package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        UserProfile::class,
        LessonProgress::class,
        PuzzleProgress::class,
        MatchRecord::class,
        DailyCompletion::class,
        GateProgress::class
    ],
    version = 1,
    exportSchema = false
)
abstract class ChessDatabase : RoomDatabase() {

    abstract fun chessDao(): ChessDao

    companion object {
        @Volatile
        private var instance: ChessDatabase? = null

        fun getInstance(context: Context): ChessDatabase {
            return instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    ChessDatabase::class.java,
                    "chessquest_offline.db"
                ).build().also { instance = it }
            }
        }
    }
}
