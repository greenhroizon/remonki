package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.data.model.ForestProfileEntity
import com.example.data.model.RedeemedOfferEntity
import com.example.data.model.SponsorshipEventEntity
import com.example.data.model.TreeRecordEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ImpactForestDao {
    @Query("SELECT * FROM forest_profile WHERE id = 1")
    fun observeProfile(): Flow<ForestProfileEntity?>

    @Query("SELECT * FROM forest_profile WHERE id = 1")
    suspend fun getProfileOnce(): ForestProfileEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProfile(profile: ForestProfileEntity)

    @Query("SELECT * FROM tree_records ORDER BY uid ASC")
    fun observeTrees(): Flow<List<TreeRecordEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTrees(trees: List<TreeRecordEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTree(tree: TreeRecordEntity)

    @Query("SELECT COUNT(*) FROM tree_records")
    suspend fun getTreeRecordCount(): Int

    @Query("SELECT * FROM sponsorship_events ORDER BY uid DESC")
    fun observeEvents(): Flow<List<SponsorshipEventEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEvents(events: List<SponsorshipEventEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEvent(event: SponsorshipEventEntity)

    @Query("SELECT * FROM redeemed_offers")
    fun observeRedeemedOffers(): Flow<List<RedeemedOfferEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRedeemedOffer(offer: RedeemedOfferEntity)
}
