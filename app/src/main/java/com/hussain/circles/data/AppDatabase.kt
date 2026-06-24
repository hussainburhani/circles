package com.hussain.circles.data

import android.content.Context
import androidx.room.*
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.hussain.circles.data.dao.CircleDao
import com.hussain.circles.data.dao.EventDao
import com.hussain.circles.data.entity.*

class Converters {
    @TypeConverter fun fromInviteType(type: InviteType): String = type.name
    @TypeConverter fun toInviteType(value: String): InviteType = InviteType.valueOf(value)
}

val MIGRATION_1_2 = object : Migration(1, 2) {
    override fun migrate(database: SupportSQLiteDatabase) {
        database.execSQL("ALTER TABLE events ADD COLUMN latitude REAL NOT NULL DEFAULT 0")
        database.execSQL("ALTER TABLE events ADD COLUMN longitude REAL NOT NULL DEFAULT 0")
        database.execSQL("ALTER TABLE circle_members ADD COLUMN contactPhotoUri TEXT")
    }
}

@Database(
    entities = [Circle::class, CircleMember::class, Event::class, EventInvite::class],
    version = 2,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun circleDao(): CircleDao
    abstract fun eventDao(): EventDao

    companion object {
        @Volatile private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase =
            INSTANCE ?: synchronized(this) {
                Room.databaseBuilder(context.applicationContext, AppDatabase::class.java, "circles_db")
                    .addMigrations(MIGRATION_1_2)
                    .build()
                    .also { INSTANCE = it }
            }
    }
}
