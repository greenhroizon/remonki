package com.example.data.repository

import com.example.data.local.ImpactForestDao
import com.example.data.model.AchievementItem
import com.example.data.model.CustomPetitionEntity
import com.example.data.model.DailyQuest
import com.example.data.model.ForcePetition
import com.example.data.model.ForestProfileEntity
import com.example.data.model.LeaderboardEntry
import com.example.data.model.LeaderboardScope
import com.example.data.model.MaintenanceHistoryLog
import com.example.data.model.MaintenanceZoneProgress
import com.example.data.model.MonthlyChartPoint
import com.example.data.model.PetitionCategory
import com.example.data.model.RedeemedOfferEntity
import com.example.data.model.RewardCategory
import com.example.data.model.RewardOffer
import com.example.data.model.SignedPetitionEntity
import com.example.data.model.SponsorshipEventEntity
import com.example.data.model.StitchImages
import com.example.data.model.TreeRecordEntity
import com.example.data.model.TreeSpeciesChoice
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class ImpactForestRepository(
    private val dao: ImpactForestDao,
) {
    val profile: Flow<ForestProfileEntity> = dao.observeProfile().map { it ?: ForestProfileEntity() }
    val trees: Flow<List<TreeRecordEntity>> = dao.observeTrees()
    val events: Flow<List<SponsorshipEventEntity>> = dao.observeEvents()
    val redeemedOfferIds: Flow<Set<String>> = dao.observeRedeemedOffers().map { list ->
        list.map { it.offerId }.toSet()
    }
    val signedPetitions: Flow<Map<String, SignedPetitionEntity>> = dao.observeSignedPetitions().map { list ->
        list.associateBy { it.petitionId }
    }
    val customPetitions: Flow<List<CustomPetitionEntity>> = dao.observeCustomPetitions()

    suspend fun ensureSeeded() {
        val existingProfile = dao.getProfileOnce()
        if (existingProfile == null) {
            dao.upsertProfile(ForestProfileEntity())
        } else if (existingProfile.userName.contains("Alex", ignoreCase = true)) {
            dao.upsertProfile(
                existingProfile.copy(
                    userName = "Vasu Dev",
                    firstName = "Vasu",
                    handle = "@vasudev",
                ),
            )
        }
        if (dao.getTreeRecordCount() == 0) {
            dao.insertTrees(
                listOf(
                    TreeRecordEntity(
                        code = "ID: IF-WG-1042",
                        shortPin = "WG-1042",
                        species = "Neem (Azadirachta indica)",
                        statusBadge = "Thriving",
                        detailStatus = "Thriving · +1.6m Canopy",
                        maintenanceLabel = "Active (Group 1)",
                        plantingDate = "18 Mar 2026",
                        locationLabel = "Western Ghats, KA",
                        heightMeters = "2.4m",
                        healthPercent = 99,
                        pinOffsetXFraction = 0.12f,
                        pinOffsetYFraction = 0.28f,
                    ),
                    TreeRecordEntity(
                        code = "ID: IF-AR-2014",
                        shortPin = "AR-2014",
                        species = "Banyan (Ficus benghalensis)",
                        statusBadge = "Thriving",
                        detailStatus = "Thriving · Aerial Roots",
                        maintenanceLabel = "Active (Group 2)",
                        plantingDate = "11 May 2026",
                        locationLabel = "Aravalli Ridge, RJ",
                        heightMeters = "2.1m",
                        healthPercent = 98,
                        pinOffsetXFraction = 0.62f,
                        pinOffsetYFraction = 0.30f,
                    ),
                    TreeRecordEntity(
                        code = "ID: IF-SB-3051",
                        shortPin = "SB-3051",
                        species = "Sundari Mangrove",
                        statusBadge = "Verified",
                        detailStatus = "Verified Coastal Belt",
                        maintenanceLabel = "Active (Group 3)",
                        plantingDate = "29 Jun 2026",
                        locationLabel = "Sundarbans Belt, WB",
                        heightMeters = "1.5m",
                        healthPercent = 97,
                        pinOffsetXFraction = 0.28f,
                        pinOffsetYFraction = 0.68f,
                    ),
                    TreeRecordEntity(
                        code = "ID: IF-NH-4088",
                        shortPin = "NH-4088",
                        species = "Peepal (Ficus religiosa)",
                        statusBadge = "Thriving",
                        detailStatus = "Thriving · Strong Trunk",
                        maintenanceLabel = "Active (Group 4)",
                        plantingDate = "14 Aug 2026",
                        locationLabel = "Nilgiri Biosphere, TN",
                        heightMeters = "1.9m",
                        healthPercent = 100,
                        pinOffsetXFraction = 0.64f,
                        pinOffsetYFraction = 0.66f,
                    ),
                    TreeRecordEntity(
                        code = "ID: IF-SV-5120",
                        shortPin = "SV-5120",
                        species = "Gulmohar (Delonix regia)",
                        statusBadge = "Planted",
                        detailStatus = "Planted · First Buds",
                        maintenanceLabel = "Active (Group 5)",
                        plantingDate = "02 Oct 2026",
                        locationLabel = "Sahyadri Valley, MH",
                        heightMeters = "1.1m",
                        healthPercent = 96,
                        pinOffsetXFraction = 0.42f,
                        pinOffsetYFraction = 0.46f,
                    ),
                    TreeRecordEntity(
                        code = "ID: IF-KB-6194",
                        shortPin = "KB-6194",
                        species = "Indian Bamboo Cluster",
                        statusBadge = "Verified",
                        detailStatus = "Verified · Rapid Growth",
                        maintenanceLabel = "Active (Group 6)",
                        plantingDate = "19 Nov 2026",
                        locationLabel = "Kaziranga Buffer, AS",
                        heightMeters = "2.8m",
                        healthPercent = 99,
                        pinOffsetXFraction = 0.14f,
                        pinOffsetYFraction = 0.54f,
                    ),
                    TreeRecordEntity(
                        code = "ID: IF-ST-7231",
                        shortPin = "ST-7231",
                        species = "Arjun (Terminalia arjuna)",
                        statusBadge = "Planted",
                        detailStatus = "Planted & Geo-Tagged",
                        maintenanceLabel = "Active (Group 7)",
                        plantingDate = "04 Dec 2026",
                        locationLabel = "Satpura Foothills, MP",
                        heightMeters = "0.9m",
                        healthPercent = 98,
                        pinOffsetXFraction = 0.48f,
                        pinOffsetYFraction = 0.24f,
                    ),
                    TreeRecordEntity(
                        code = "ID: IF-DC-8305",
                        shortPin = "DC-8305",
                        species = "Tamarind (Tamarindus indica)",
                        statusBadge = "Verified",
                        detailStatus = "Verified · Mulch Care",
                        maintenanceLabel = "Active (Group 8)",
                        plantingDate = "08 Dec 2026",
                        locationLabel = "Deccan Plateau, TS",
                        heightMeters = "0.8m",
                        healthPercent = 97,
                        pinOffsetXFraction = 0.56f,
                        pinOffsetYFraction = 0.74f,
                    ),
                ),
            )
            dao.insertEvents(
                listOf(
                    SponsorshipEventEntity(
                        title = "25 Native Saplings",
                        subtitle = "18 Mar 2026 · Western Ghats",
                        amountRupees = 625,
                        isTreePlanting = true,
                    ),
                    SponsorshipEventEntity(
                        title = "30 Banyan & Peepal",
                        subtitle = "11 May 2026 · Aravalli Ridge",
                        amountRupees = 750,
                        isTreePlanting = true,
                    ),
                    SponsorshipEventEntity(
                        title = "Monsoon Soil Shield",
                        subtitle = "01 Aug 2026 · 5 Groups Care",
                        amountRupees = 495,
                        isTreePlanting = false,
                    ),
                    SponsorshipEventEntity(
                        title = "40 Sundari Mangroves",
                        subtitle = "14 Sep 2026 · Sundarbans Belt",
                        amountRupees = 1000,
                        isTreePlanting = true,
                    ),
                    SponsorshipEventEntity(
                        title = "Post-Monsoon Care Audit",
                        subtitle = "01 Nov 2026 · 7 Groups Care",
                        amountRupees = 693,
                        isTreePlanting = false,
                    ),
                    SponsorshipEventEntity(
                        title = "8 Groups Maintenance",
                        subtitle = "01 Dec 2026 · Monthly Care",
                        amountRupees = 792,
                        isTreePlanting = false,
                    ),
                    SponsorshipEventEntity(
                        title = "22 Native Saplings",
                        subtitle = "08 Dec 2026 · Satpura & Deccan",
                        amountRupees = 550,
                        isTreePlanting = true,
                    ),
                ),
            )
        }
    }

    suspend fun sponsorTrees(quantity: Int, species: TreeSpeciesChoice = TreeSpeciesChoice.NEEM) {
        if (quantity <= 0) return
        val current = dao.getProfileOnce() ?: ForestProfileEntity()
        val pointsEarned = quantity * 20
        val rupees = quantity * 25
        val newTotal = current.totalTrees + quantity
        val newMonthly = current.monthlyTrees + quantity
        val newPoints = current.forestPoints + pointsEarned
        val newGroupNumber = (newTotal + 19) / 20
        val newCount = dao.getTreeRecordCount() + 1

        dao.upsertProfile(
            current.copy(
                totalTrees = newTotal,
                monthlyTrees = newMonthly,
                forestPoints = newPoints,
                streakDays = current.streakDays + 1,
            ),
        )

        val serial = 8400 + newCount * 19
        val shortPin = "${species.regionCode}-$serial"

        dao.insertTree(
            TreeRecordEntity(
                code = "ID: IF-$shortPin",
                shortPin = shortPin,
                species = "${species.commonName} (${species.botanicalName}) × $quantity",
                statusBadge = "Planted",
                detailStatus = "Freshly Planted · Geo-Tagged",
                maintenanceLabel = "Active (Group $newGroupNumber)",
                plantingDate = "10 Dec 2026",
                locationLabel = "${species.regionTag}, IN",
                heightMeters = "0.7m",
                healthPercent = 100,
                pinOffsetXFraction = (0.16f + (newCount % 3) * 0.24f).coerceIn(0.12f, 0.70f),
                pinOffsetYFraction = (0.26f + (newCount % 2) * 0.36f).coerceIn(0.24f, 0.72f),
            ),
        )

        dao.insertEvent(
            SponsorshipEventEntity(
                title = "$quantity ${species.commonName} ${if (quantity == 1) "Sapling" else "Saplings"}",
                subtitle = "10 Dec 2026 · ${species.regionTag}",
                amountRupees = rupees,
                isTreePlanting = true,
            ),
        )
    }

    suspend fun claimDailyQuest(questId: String, rewardPoints: Int): Boolean {
        val current = dao.getProfileOnce() ?: ForestProfileEntity()
        val claimedSet = current.claimedDailyQuestIds
            .split(",")
            .filter { it.isNotBlank() }
            .toMutableSet()
        if (claimedSet.contains(questId)) return false
        claimedSet.add(questId)
        dao.upsertProfile(
            current.copy(
                forestPoints = current.forestPoints + rewardPoints,
                claimedDailyQuestIds = claimedSet.joinToString(","),
            ),
        )
        return true
    }

    suspend fun updateMaintenanceTier(ratePerGroup: Int) {
        val current = dao.getProfileOnce() ?: ForestProfileEntity()
        dao.upsertProfile(current.copy(maintenanceTierRate = ratePerGroup))
    }

    suspend fun updateCardTier(tierName: String) {
        val current = dao.getProfileOnce() ?: ForestProfileEntity()
        dao.upsertProfile(current.copy(cardTierName = tierName))
    }

    suspend fun setAutoRenew(enabled: Boolean) {
        val current = dao.getProfileOnce() ?: ForestProfileEntity()
        dao.upsertProfile(current.copy(autoRenewMaintenance = enabled))
    }

    suspend fun setNotificationsEnabled(enabled: Boolean) {
        val current = dao.getProfileOnce() ?: ForestProfileEntity()
        dao.upsertProfile(current.copy(pushNotificationsEnabled = enabled))
    }

    suspend fun redeemReward(offer: RewardOffer): Boolean {
        val current = dao.getProfileOnce() ?: ForestProfileEntity()
        if (current.forestPoints < offer.pointsCost) return false
        dao.upsertProfile(
            current.copy(
                forestPoints = current.forestPoints - offer.pointsCost,
                totalTrees = current.totalTrees + offer.bonusTrees,
                monthlyTrees = current.monthlyTrees + offer.bonusTrees,
            ),
        )
        dao.insertRedeemedOffer(RedeemedOfferEntity(offerId = offer.id))
        if (offer.bonusTrees > 0) {
            dao.insertEvent(
                SponsorshipEventEntity(
                    title = "${offer.bonusTrees} Bonus Tree Credits",
                    subtitle = "10 Dec 2026 · ${offer.title}",
                    amountRupees = 0,
                    isTreePlanting = true,
                ),
            )
        }
        return true
    }

    suspend fun signPetition(petition: ForcePetition, comment: String = ""): Boolean {
        if (dao.getSignedPetition(petition.id) != null) return false
        dao.insertSignedPetition(
            SignedPetitionEntity(
                petitionId = petition.id,
                comment = comment.trim(),
            ),
        )
        val current = dao.getProfileOnce() ?: ForestProfileEntity()
        dao.upsertProfile(
            current.copy(
                forestPoints = current.forestPoints + petition.rewardPoints,
            ),
        )
        dao.insertEvent(
            SponsorshipEventEntity(
                title = "Signed: ${petition.title.take(28)}",
                subtitle = "15 Dec 2026 · Force Petition (+${petition.rewardPoints} pts)",
                amountRupees = 0,
                isTreePlanting = false,
            ),
        )
        return true
    }

    suspend fun createCustomPetition(
        title: String,
        targetDecisionMaker: String,
        summary: String,
        category: PetitionCategory,
        goalCount: Int,
        location: String,
    ): ForcePetition {
        val current = dao.getProfileOnce() ?: ForestProfileEntity()
        val id = "custom_${System.currentTimeMillis()}"
        val entity = CustomPetitionEntity(
            id = id,
            title = title.trim(),
            targetDecisionMaker = targetDecisionMaker.trim().ifBlank { "Local Municipal & Forest Authority" },
            summary = summary.trim(),
            categoryName = category.name,
            goalCount = goalCount.coerceIn(100, 100000),
            location = location.trim().ifBlank { "India" },
            createdBy = current.userName,
        )
        dao.insertCustomPetition(entity)
        dao.insertSignedPetition(
            SignedPetitionEntity(
                petitionId = id,
                comment = "Started this environmental campaign on Force!",
            ),
        )
        dao.upsertProfile(
            current.copy(
                forestPoints = current.forestPoints + 100,
            ),
        )
        dao.insertEvent(
            SponsorshipEventEntity(
                title = "Launched: ${entity.title.take(26)}",
                subtitle = "15 Dec 2026 · Force Campaign (+100 pts)",
                amountRupees = 0,
                isTreePlanting = false,
            ),
        )
        return ForcePetition(
            id = entity.id,
            title = entity.title,
            targetDecisionMaker = entity.targetDecisionMaker,
            organizer = entity.createdBy,
            location = entity.location,
            summary = entity.summary,
            impactNote = "Community-led environmental petition started on Force.",
            category = category,
            signatureCount = 1,
            goalCount = entity.goalCount,
            rewardPoints = 50,
            highlightTag = "Your Campaign",
            isSigned = true,
            userComment = "Started this environmental campaign on Force!",
            isUserCreated = true,
        )
    }

    fun getForcePetitions(
        signedMap: Map<String, SignedPetitionEntity>,
        customList: List<CustomPetitionEntity>,
    ): List<ForcePetition> {
        val userCreated = customList.reversed().map { entity ->
            val cat = runCatching { PetitionCategory.valueOf(entity.categoryName) }
                .getOrDefault(PetitionCategory.FORESTS)
            val signed = signedMap[entity.id]
            ForcePetition(
                id = entity.id,
                title = entity.title,
                targetDecisionMaker = entity.targetDecisionMaker,
                organizer = entity.createdBy,
                location = entity.location,
                summary = entity.summary,
                impactNote = "Started by ${entity.createdBy} on ImpactForest Force.",
                category = cat,
                signatureCount = if (signed != null) 1 else 0,
                goalCount = entity.goalCount,
                rewardPoints = 50,
                highlightTag = "Your Campaign",
                isSigned = signed != null,
                userComment = signed?.comment.orEmpty(),
                isUserCreated = true,
            )
        }

        val featured = listOf(
            ForcePetition(
                id = "save_hasdeo_forest",
                title = "Protect Hasdeo Arand Ancient Forest Canopy",
                targetDecisionMaker = "Ministry of Environment & Forests",
                organizer = "Central India Forest Alliance",
                location = "Chhattisgarh, IN",
                summary = "Hasdeo Arand is one of Central India's largest intact forest corridors, home to ancient sal trees, elephants, and vital river watersheds. Sign to demand permanent protected reserve status and halt further deforestation.",
                impactNote = "Protects 1,70,000 hectares of biodiversity-rich forest and critical wildlife corridors.",
                category = PetitionCategory.FORESTS,
                signatureCount = 48920,
                goalCount = 50000,
                rewardPoints = 50,
                highlightTag = "Victory Close",
            ),
            ForcePetition(
                id = "clean_yamuna_floodplain",
                title = "Restore Yamuna Floodplain Wetlands & Native Trees",
                targetDecisionMaker = "Delhi Jal Board & National Green Tribunal",
                organizer = "Citizens for Living Rivers",
                location = "Delhi NCR, IN",
                summary = "Natural wetlands and riverside bamboo-arjun groves act as living water filters and recharge groundwater. Urge authorities to enforce zero untreated sewage discharge and restore a 50km native green buffer along the river.",
                impactNote = "Restores river biodiversity, cuts monsoon flooding, and improves clean water access for millions.",
                category = PetitionCategory.WATER_AIR,
                signatureCount = 36410,
                goalCount = 50000,
                rewardPoints = 50,
                highlightTag = "Trending",
            ),
            ForcePetition(
                id = "ban_park_plastic",
                title = "Ban Single-Use Plastic Inside All National Parks",
                targetDecisionMaker = "National Tiger Conservation Authority",
                organizer = "Zero Waste Trails India",
                location = "Pan-India Reserves",
                summary = "Plastic bottles and wrappers discarded along forest tourism routes choke streams and harm deer, birds, and wild elephants. Call for mandatory reusable steel bottle check-ins and refill stations at every wildlife sanctuary gate.",
                impactNote = "Eliminates an estimated 140 tonnes of plastic waste from India's protected forests each year.",
                category = PetitionCategory.PLASTIC,
                signatureCount = 24185,
                goalCount = 30000,
                rewardPoints = 50,
                highlightTag = "High Impact",
            ),
            ForcePetition(
                id = "western_ghats_elephants",
                title = "Secure Safe Elephant Corridors in the Western Ghats",
                targetDecisionMaker = "Karnataka & Kerala Forest Departments",
                organizer = "Nilgiri Wildlife Coalition",
                location = "Western Ghats, KA & KL",
                summary = "Unplanned fencing and fast highway expansion fragment ancient elephant migration paths. Demand vegetated wildlife overpasses, solar warning lights, and legal corridor protection across the Nilgiri biosphere.",
                impactNote = "Safeguards 12 critical migration routes and protects both wild elephants and farming villages.",
                category = PetitionCategory.WILDLIFE,
                signatureCount = 19840,
                goalCount = 25000,
                rewardPoints = 50,
                highlightTag = "Urgent",
            ),
            ForcePetition(
                id = "green_highways_native",
                title = "Plant Native Shade Trees Along Every New Highway",
                targetDecisionMaker = "National Highways Authority of India",
                organizer = "Green Roads Collective",
                location = "National Highways, IN",
                summary = "Replace ornamental shrubs with native Neem, Banyan, Peepal, and Arjun trees along expressways and urban ring roads, complete with 3-year survival audits and public GPS tree maps.",
                impactNote = "Cools road microclimates by up to 4°C and captures thousands of tonnes of vehicle emissions.",
                category = PetitionCategory.FORESTS,
                signatureCount = 31200,
                goalCount = 40000,
                rewardPoints = 50,
            ),
            ForcePetition(
                id = "clean_air_school_zones",
                title = "Create Green Low-Emission Clean Air Zones Around Schools",
                targetDecisionMaker = "State Pollution Control Boards",
                organizer = "Breathe Easy Students Network",
                location = "Metro Cities, IN",
                summary = "Children breathe faster and are most vulnerable to urban smog. Sign to mandate dense native tree barriers, anti-idling rules, and electric school transport within 500 meters of every urban school.",
                impactNote = "Directly reduces particulate dust exposure for students and builds cooler neighborhood campuses.",
                category = PetitionCategory.WATER_AIR,
                signatureCount = 14650,
                goalCount = 20000,
                rewardPoints = 50,
            ),
        ).map { petition ->
            val signed = signedMap[petition.id]
            if (signed != null) {
                petition.copy(
                    signatureCount = petition.signatureCount + 1,
                    isSigned = true,
                    userComment = signed.comment,
                )
            } else {
                petition
            }
        }

        return userCreated + featured
    }

    fun getDailyQuests(profile: ForestProfileEntity): List<DailyQuest> {
        val claimed = profile.claimedDailyQuestIds.split(",").filter { it.isNotBlank() }.toSet()
        return listOf(
            DailyQuest(
                id = "quest_streak",
                title = "Keep a 14-day Eco Streak",
                current = profile.streakDays.coerceAtMost(14),
                target = 14,
                rewardPoints = 150,
                isClaimed = claimed.contains("quest_streak"),
            ),
            DailyQuest(
                id = "quest_monthly_20",
                title = "Plant 20 trees this month",
                current = profile.monthlyTrees.coerceAtMost(20),
                target = 20,
                rewardPoints = 250,
                isClaimed = claimed.contains("quest_monthly_20"),
            ),
            DailyQuest(
                id = "quest_canopy_150",
                title = "Reach 150 total living trees",
                current = profile.totalTrees.coerceAtMost(150),
                target = 150,
                rewardPoints = 400,
                isClaimed = claimed.contains("quest_canopy_150"),
            ),
        )
    }

    fun getMonthlyChart(currentDecTrees: Int): List<MonthlyChartPoint> = listOf(
        MonthlyChartPoint("Jul", 14),
        MonthlyChartPoint("Aug", 22),
        MonthlyChartPoint("Sep", 18),
        MonthlyChartPoint("Oct", 26),
        MonthlyChartPoint("Nov", 20),
        MonthlyChartPoint("Dec", currentDecTrees, isCurrent = true),
    )

    fun getMaintenanceZones(): List<MaintenanceZoneProgress> = listOf(
        MaintenanceZoneProgress("Groups 1–2 · Western Ghats", 40, 40, "green"),
        MaintenanceZoneProgress("Groups 3–4 · Aravalli & Nilgiri", 39, 40, "blue"),
        MaintenanceZoneProgress("Groups 5–6 · Sundarbans & Sahyadri", 39, 40, "gold"),
        MaintenanceZoneProgress("Groups 7–8 · Kaziranga & Satpura", 25, 25, "purple"),
    )

    fun getMaintenanceLogs(groupsCount: Int): List<MaintenanceHistoryLog> = listOf(
        MaintenanceHistoryLog("Winter Mulching & Moisture Check", "08 Dec 2026 · $groupsCount Groups", "Completed"),
        MaintenanceHistoryLog("Drone Canopy NDVI Health Scan", "26 Nov 2026 · 7 Groups", "98.6% Score"),
        MaintenanceHistoryLog("Post-Monsoon Soil Enrichment", "01 Nov 2026 · 7 Groups", "Completed"),
        MaintenanceHistoryLog("Organic Neem Pest Shield", "14 Oct 2026 · 6 Groups", "Completed"),
        MaintenanceHistoryLog("Monsoon Root Stabilization", "18 Sep 2026 · 5 Groups", "Completed"),
        MaintenanceHistoryLog("Summer Drip Irrigation Cycle", "22 Aug 2026 · 4 Groups", "Completed"),
    )

    fun getAchievements(profile: ForestProfileEntity): List<AchievementItem> = listOf(
        AchievementItem("Canopy Hero", "100+ living trees", 4, 0.92f, "trophy"),
        AchievementItem("Flame Keeper", "${profile.streakDays}-day streak", 3, 0.78f, "flame"),
        AchievementItem("Rain Bringer", "8 active care groups", 3, 0.85f, "water"),
        AchievementItem("Carbon Crusher", "2.9t CO₂ offset/yr", 2, 0.65f, "eco"),
        AchievementItem("Bio Diversity", "6 native species", 4, 1.0f, "park"),
        AchievementItem("Emerald Rank", "Top 2% nationwide", 3, 0.88f, "star"),
    )

    fun getRewardOffers(): List<RewardOffer> = listOf(
        RewardOffer(
            id = "steel_flask",
            title = "Eco Steel Flask",
            subtitle = "Insulated 750ml bottle",
            tag = "20% Off",
            pointsCost = 400,
            category = RewardCategory.DISCOUNT,
            imageUrl = StitchImages.REWARD_BOTTLE,
        ),
        RewardOffer(
            id = "organic_tote",
            title = "Organic Canvas Tote",
            subtitle = "Fair-trade cotton bag",
            tag = "15% Cashback",
            pointsCost = 300,
            category = RewardCategory.CASHBACK,
            imageUrl = StitchImages.REWARD_TOTE,
        ),
        RewardOffer(
            id = "solar_charger",
            title = "Solar Power Bank",
            subtitle = "10,000mAh trail pack",
            tag = "₹350 Off",
            pointsCost = 950,
            category = RewardCategory.DISCOUNT,
            imageUrl = StitchImages.REWARD_SOLAR,
        ),
        RewardOffer(
            id = "forest_coffee",
            title = "Shade-Grown Coffee",
            subtitle = "Coorg estate roast",
            tag = "+5 Trees",
            pointsCost = 500,
            category = RewardCategory.CREDITS,
            imageUrl = StitchImages.REWARD_COFFEE,
            bonusTrees = 5,
        ),
        RewardOffer(
            id = "seed_bombs",
            title = "Native Seed Bombs",
            subtitle = "12 wildflower clay pods",
            tag = "+3 Trees",
            pointsCost = 350,
            category = RewardCategory.CREDITS,
            imageUrl = StitchImages.FOREST_MAP_CANOPY,
            bonusTrees = 3,
        ),
        RewardOffer(
            id = "bamboo_kit",
            title = "Bamboo Travel Kit",
            subtitle = "Zero-waste dining set",
            tag = "25% Off",
            pointsCost = 450,
            category = RewardCategory.DISCOUNT,
            imageUrl = StitchImages.REWARD_TOTE,
        ),
        RewardOffer(
            id = "ev_ride_cashback",
            title = "Green Commute Pass",
            subtitle = "EV & metro ride perk",
            tag = "20% Cashback",
            pointsCost = 600,
            category = RewardCategory.CASHBACK,
            imageUrl = StitchImages.REWARD_SOLAR,
        ),
        RewardOffer(
            id = "mini_grove",
            title = "Mini Grove Bundle",
            subtitle = "Instant 10 saplings",
            tag = "+10 Trees",
            pointsCost = 1100,
            category = RewardCategory.CREDITS,
            imageUrl = StitchImages.DASHBOARD_FOREST_CARD,
            bonusTrees = 10,
        ),
    )

    fun getLeaderboardPodium(scope: LeaderboardScope): List<LeaderboardEntry> {
        val factor = when (scope) {
            LeaderboardScope.GLOBAL -> 1.0f
            LeaderboardScope.MONTHLY -> 0.18f
            LeaderboardScope.STATE -> 0.68f
            LeaderboardScope.SCHOOL -> 0.45f
        }
        val base = listOf(
            LeaderboardEntry(1, "Priya Nair", "Priya Nair", 520, "99.2%", 11400, 42, StitchImages.AVATAR_PRIYA),
            LeaderboardEntry(2, "Rohan Mehta", "Rohan M.", 412, "98.7%", 8940, 31, StitchImages.AVATAR_ROHAN),
            LeaderboardEntry(3, "Ananya Rao", "Ananya R.", 368, "98.1%", 7620, 27, StitchImages.AVATAR_ANANYA),
        )
        return if (scope == LeaderboardScope.GLOBAL) base else base.map {
            it.copy(
                livingTrees = (it.livingTrees * factor).toInt().coerceAtLeast(24),
                points = (it.points * factor).toInt().coerceAtLeast(520),
            )
        }
    }

    fun getLeaderboardList(scope: LeaderboardScope, profile: ForestProfileEntity): List<LeaderboardEntry> {
        val factor = when (scope) {
            LeaderboardScope.GLOBAL -> 1.0f
            LeaderboardScope.MONTHLY -> 0.18f
            LeaderboardScope.STATE -> 0.68f
            LeaderboardScope.SCHOOL -> 0.45f
        }
        val base = listOf(
            LeaderboardEntry(4, "Kabir Sharma", "Kabir Sharma", 310, "99.0%", 6410, 24, StitchImages.AVATAR_ROHAN, "verified"),
            LeaderboardEntry(5, "Meera Krishnan", "Meera Krishnan", 284, "97.9%", 5890, 21, StitchImages.AVATAR_ANANYA, "eco"),
            LeaderboardEntry(6, "Vikram Joshi", "Vikram Joshi", 245, "98.8%", 5120, 19, StitchImages.AVATAR_PRIYA, "military_tech"),
            LeaderboardEntry(7, "Aarav Kulkarni", "Aarav Kulkarni", 210, "98.4%", 4480, 16, StitchImages.AVATAR_ROHAN, "verified"),
            LeaderboardEntry(8, "Diya Menon", "Diya Menon", 178, "98.9%", 3810, 15, StitchImages.AVATAR_PRIYA, "eco"),
            LeaderboardEntry(
                9,
                "${profile.userName} (You)",
                profile.userName,
                profile.totalTrees,
                "98.6%",
                profile.forestPoints,
                profile.streakDays,
                StitchImages.AVATAR_VASU,
                "verified",
                isCurrentUser = true,
            ),
            LeaderboardEntry(10, "Siddharth Verma", "Siddharth V.", 132, "97.5%", 2890, 11, StitchImages.AVATAR_ROHAN, "eco"),
            LeaderboardEntry(11, "Kavya Iyer", "Kavya Iyer", 118, "98.2%", 2540, 9, StitchImages.AVATAR_ANANYA, "military_tech"),
            LeaderboardEntry(12, "Arjun Deshmukh", "Arjun D.", 104, "97.8%", 2190, 8, StitchImages.AVATAR_ROHAN, "verified"),
        )
        return if (scope == LeaderboardScope.GLOBAL) base else base.map {
            if (it.isCurrentUser) it else it.copy(
                livingTrees = (it.livingTrees * factor).toInt().coerceAtLeast(16),
                points = (it.points * factor).toInt().coerceAtLeast(360),
            )
        }
    }
}
