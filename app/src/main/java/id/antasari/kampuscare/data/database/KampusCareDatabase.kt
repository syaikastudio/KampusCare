package id.antasari.kampuscare.data.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import id.antasari.kampuscare.data.dao.CatatanDao
import id.antasari.kampuscare.data.entity.CatatanEntity

@Database(
    entities = [CatatanEntity::class],
    version = 1,
    exportSchema = true
)
abstract class KampusCareDatabase : RoomDatabase() {

    abstract fun catatanDao(): CatatanDao

    companion object {
        @Volatile
        private var INSTANCE: KampusCareDatabase? = null

        fun getDatabase(context: Context): KampusCareDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    KampusCareDatabase::class.java,
                    "kampuscare.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}