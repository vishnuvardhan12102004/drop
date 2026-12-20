package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        DonorEntity::class,
        BloodCampEntity::class,
        CampRegistrationEntity::class,
        EmergencyRequestEntity::class,
        ContactMessageEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class LifeDropDatabase : RoomDatabase() {
    abstract fun donorDao(): DonorDao
    abstract fun bloodCampDao(): BloodCampDao
    abstract fun campRegistrationDao(): CampRegistrationDao
    abstract fun emergencyRequestDao(): EmergencyRequestDao
    abstract fun contactMessageDao(): ContactMessageDao

    companion object {
        @Volatile
        private var INSTANCE: LifeDropDatabase? = null

        fun getInstance(context: Context): LifeDropDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    LifeDropDatabase::class.java,
                    "lifedrop_local.db"
                ).fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
