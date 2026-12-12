package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.ImpactForestDatabase
import com.example.data.repository.ImpactForestRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

  @Test
  fun `read string from context`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val appName = context.getString(R.string.app_name)
    assertEquals("ImpactForest", appName)
  }

  @Test
  fun `sponsoring trees updates Vasu Dev profile totals and adds tree record`() = runTest {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val db = Room.inMemoryDatabaseBuilder(context, ImpactForestDatabase::class.java)
      .allowMainThreadQueries()
      .build()
    try {
      val repo = ImpactForestRepository(db.impactForestDao())
      repo.ensureSeeded()
      val initial = repo.profile.first()
      assertEquals("Vasu Dev", initial.userName)
      assertEquals(145, initial.totalTrees)
      assertEquals(3240, initial.forestPoints)
      assertEquals(8, repo.trees.first().size)

      repo.sponsorTrees(40)
      val updated = repo.profile.first()
      assertEquals(185, updated.totalTrees)
      assertEquals(4040, updated.forestPoints)
      assertEquals(9, repo.trees.first().size)

      val coffeeOffer = repo.getRewardOffers().first { it.id == "forest_coffee" }
      assertTrue(repo.redeemReward(coffeeOffer))
      val afterRedeem = repo.profile.first()
      assertEquals(190, afterRedeem.totalTrees)
      assertEquals(3540, afterRedeem.forestPoints)
    } finally {
      db.close()
    }
  }
}
