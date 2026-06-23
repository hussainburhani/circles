package com.hussain.circles.data

import android.content.Context
import androidx.room.*
import com.hussain.circles.data.dao.CircleDao
import com.hussain.circles.data.dao.EventDao
import com.hussain.circles.data.entity.*

class Converters {
    @TypeConverter fun fromInviteType(type: InviteType): String = type.name
    @TypeConverter fun toInviteType(value: String): InviteType = InviteType.valueOf(value)
}

@Database(
    entities = [Circle::class, CircleMember::class, Event::class, EventInvite::class],
    version = 1,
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
                    .build()
                    .also { INSTANCE = it }
            }
    }
}
