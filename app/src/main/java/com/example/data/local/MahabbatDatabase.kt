package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        CircleEntity::class,
        StudentEntity::class,
        MemorizationEntity::class,
        RevisionEntity::class,
        AttendanceEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class MahabbatDatabase : RoomDatabase() {
    abstract fun circleDao(): CircleDao
    abstract fun studentDao(): StudentDao
    abstract fun memorizationDao(): MemorizationDao
    abstract fun revisionDao(): RevisionDao
    abstract fun attendanceDao(): AttendanceDao

    companion object {
        @Volatile
        private var INSTANCE: MahabbatDatabase? = null

        fun getInstance(context: Context): MahabbatDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    MahabbatDatabase::class.java,
                    "mahabbat_al_quran.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
