package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.data.model.CustomPetitionEntity
import com.example.data.model.ForestProfileEntity
import com.example.data.model.RedeemedOfferEntity
import com.example.data.model.SignedPetitionEntity
import com.example.data.model.SponsorshipEventEntity
import com.example.data.model.TreeRecordEntity

@Database(
    entities = [
        ForestProfileEntity::class,
        TreeRecordEntity::class,
        SponsorshipEventEntity::class,
        RedeemedOfferEntity::class,
        SignedPetitionEntity::class,
        CustomPetitionEntity::class,
    ],
    version = 3,
    exportSchema = false,
)
abstract class ImpactForestDatabase : RoomDatabase() {
    abstract fun impactForestDao(): ImpactForestDao

    companion object {
        @Volatile
        private var INSTANCE: ImpactForestDatabase? = null

        fun getInstance(context: Context): ImpactForestDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    ImpactForestDatabase::class.java,
                    "impact_forest.db",
                )
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
