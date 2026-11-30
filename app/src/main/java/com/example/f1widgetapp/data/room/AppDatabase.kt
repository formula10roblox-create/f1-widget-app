package com.example.f1widgetapp.data.room

import android.content.Context
import androidx.room.Database
import androidx.room.migration.Migration
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.f1widgetapp.data.modals.Constructor
import com.example.f1widgetapp.data.modals.Driver
import com.example.f1widgetapp.data.modals.Race


@Database(entities = [Driver::class, Race::class, Constructor::class], version = 13)
abstract class AppDatabase : RoomDatabase() {
    abstract fun driverDao(): DriverDao
    abstract fun raceDao(): RaceDao
    abstract fun constructorDao(): ConstructorDao

    companion object {
        private val MIGRATION_12_13 = object : Migration(12, 13) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL("ALTER TABLE races ADD COLUMN circuitLocality TEXT")
                database.execSQL("ALTER TABLE races ADD COLUMN circuitCountry TEXT")
                database.execSQL("ALTER TABLE races ADD COLUMN qualifyingDate TEXT")
                database.execSQL("ALTER TABLE races ADD COLUMN qualifyingTime TEXT")
                database.execSQL("ALTER TABLE races ADD COLUMN sprintQualifyingDate TEXT")
                database.execSQL("ALTER TABLE races ADD COLUMN sprintQualifyingTime TEXT")
            }
        }

        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "f1_database"
                )
                    .addMigrations(MIGRATION_12_13)
                    .fallbackToDestructiveMigration()
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}