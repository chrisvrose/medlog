package me.kekvrose.medlog.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters

@Database(entities = [Case::class], version = 1, exportSchema = false)
@TypeConverters(Converters::class)
abstract class MedlogDatabase : RoomDatabase() {

    abstract fun caseDao(): CaseDao

    companion object {
        @Volatile
        private var INSTANCE: MedlogDatabase? = null

        fun getInstance(context: Context): MedlogDatabase {
            return INSTANCE ?: synchronized(this) {
                Room.databaseBuilder(
                    context.applicationContext,
                    MedlogDatabase::class.java,
                    "medlog.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
