package com.example.projetdevmobile.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        GroupeEntity::class,
        ColocataireEntity::class,
        ArticleCourseEntity::class,
        DepenseEntity::class,
        TacheEntity::class,
        EvenementEntity::class
    ],
    version = 4,
    exportSchema = false
)
abstract class ColocDatabase : RoomDatabase() {
    abstract fun groupeDao(): GroupeDao
    abstract fun courseDao(): CourseDao
    abstract fun depenseDao(): DepenseDao
    abstract fun tacheDao(): TacheDao
    abstract fun evenementDao(): EvenementDao

    companion object {
        @Volatile
        private var INSTANCE: ColocDatabase? = null

        fun getInstance(context: Context): ColocDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    ColocDatabase::class.java,
                    "coloc_database"
                )
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
