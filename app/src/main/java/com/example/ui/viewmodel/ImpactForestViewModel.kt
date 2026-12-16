package com.example.ui.viewmodel

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.ImpactForestDatabase
import com.example.data.model.AchievementItem
import com.example.data.model.DailyQuest
import com.example.data.model.ForcePetition
import com.example.data.model.ForestProfileEntity
import com.example.data.model.LeaderboardEntry
import com.example.data.model.LeaderboardScope
import com.example.data.model.MaintenanceHistoryLog
import com.example.data.model.MaintenanceZoneProgress
import com.example.data.model.MonthlyChartPoint
import com.example.data.model.PetitionCategory
import com.example.data.model.RewardCategory
import com.example.data.model.RewardOffer
import com.example.data.model.SponsorshipEventEntity
import com.example.data.model.TreeFilter
import com.example.data.model.TreeRecordEntity
import com.example.data.model.TreeSpeciesChoice
import com.example.data.repository.ImpactForestRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class ImpactForestUiState(
    val profile: ForestProfileEntity = ForestProfileEntity(),
    val trees: List<TreeRecordEntity> = emptyList(),
    val allTreesCount: Int = 8,
    val selectedTreeFilter: TreeFilter = TreeFilter.ALL,
    val events: List<SponsorshipEventEntity> = emptyList(),
    val chartPoints: List<MonthlyChartPoint> = emptyList(),
    val dailyQuests: List<DailyQuest> = emptyList(),
    val maintenanceZones: List<MaintenanceZoneProgress> = emptyList(),
    val maintenanceLogs: List<MaintenanceHistoryLog> = emptyList(),
    val achievements: List<AchievementItem> = emptyList(),
    val selectedTree: TreeRecordEntity? = null,
    val leaderboardScope: LeaderboardScope = LeaderboardScope.GLOBAL,
    val podium: List<LeaderboardEntry> = emptyList(),
    val rankedList: List<LeaderboardEntry> = emptyList(),
    val selectedRewardCategory: RewardCategory = RewardCategory.ALL,
    val rewardOffers: List<RewardOffer> = emptyList(),
    val redeemedOfferIds: Set<String> = emptySet(),
    val selectedPetitionCategory: PetitionCategory = PetitionCategory.ALL,
    val forcePetitions: List<ForcePetition> = emptyList(),
    val signedPetitionsCount: Int = 0,
    val totalForceSignatures: Int = 175205,
    val statusBannerMessage: String? = null,
    val isDarkTheme: Boolean = false,
) {
    val maintenanceGroups: Int
        get() = ((profile.totalTrees + 19) / 20).coerceAtLeast(1)

    val monthlyMaintenanceCost: Int
        get() = maintenanceGroups * profile.maintenanceTierRate

    val estimatedCo2Tonnes: String
        get() {
            val tonnes = profile.totalTrees * 0.02
            return String.format(java.util.Locale.US, "%.1ft", tonnes)
        }

    val monthlyGoalProgressPercent: Int
        get() = ((profile.monthlyTrees * 100) / 25).coerceAtMost(100)

    val totalContributedRupees: Int
        get() = events.sumOf { it.amountRupees }
}

class ImpactForestViewModel(application: Application) : AndroidViewModel(application) {
    private val prefs = application.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    private val repository = ImpactForestRepository(
        ImpactForestDatabase.getInstance(application).impactForestDao(),
    )

    private val _isDarkTheme = MutableStateFlow(prefs.getBoolean(KEY_DARK_THEME, false))
    val isDarkTheme: StateFlow<Boolean> = _isDarkTheme.asStateFlow()

    private val selectedTree = MutableStateFlow<TreeRecordEntity?>(null)
    private val selectedTreeFilter = MutableStateFlow(TreeFilter.ALL)
    private val leaderboardScope = MutableStateFlow(LeaderboardScope.GLOBAL)
    private val selectedRewardCategory = MutableStateFlow(RewardCategory.ALL)
    private val selectedPetitionCategory = MutableStateFlow(PetitionCategory.ALL)
    private val statusBanner = MutableStateFlow<String?>(null)

    init {
        viewModelScope.launch {
            repository.ensureSeeded()
        }
    }

    private val forceFlow = combine(
        repository.signedPetitions,
        repository.customPetitions,
        selectedPetitionCategory,
    ) { signedMap, customList, petitionCategory ->
        Triple(signedMap, customList, petitionCategory)
    }

    val uiState: StateFlow<ImpactForestUiState> = combine(
        repository.profile,
        repository.trees,
        repository.events,
        combine(repository.redeemedOfferIds, forceFlow) { redeemedIds, force ->
            redeemedIds to force
        },
        combine(
            combine(
                selectedTree,
                selectedTreeFilter,
                leaderboardScope,
                selectedRewardCategory,
                statusBanner,
            ) { tree, treeFilter, scope, cat, msg ->
                FilterTuple(tree, treeFilter, scope, cat, msg)
            },
            _isDarkTheme,
        ) { filters, dark ->
            filters to dark
        },
    ) { profile, trees, events, (redeemedIds, forceTriple), (filters, dark) ->
        val (signedMap, customList, petitionCategory) = forceTriple
        val filteredTrees = when (filters.treeFilter) {
            TreeFilter.ALL -> trees
            TreeFilter.THRIVING -> trees.filter { it.statusBadge.equals("Thriving", ignoreCase = true) }
            TreeFilter.PLANTED -> trees.filter { it.statusBadge.equals("Planted", ignoreCase = true) }
            TreeFilter.VERIFIED -> trees.filter { it.statusBadge.equals("Verified", ignoreCase = true) }
        }
        val allOffers = repository.getRewardOffers()
        val filteredOffers = if (filters.category == RewardCategory.ALL) {
            allOffers
        } else {
            allOffers.filter { it.category == filters.category }
        }
        val allPetitions = repository.getForcePetitions(signedMap, customList)
        val filteredPetitions = if (petitionCategory == PetitionCategory.ALL) {
            allPetitions
        } else {
            allPetitions.filter { it.category == petitionCategory }
        }
        val groupsCount = ((profile.totalTrees + 19) / 20).coerceAtLeast(1)

        ImpactForestUiState(
            profile = profile,
            trees = filteredTrees,
            allTreesCount = trees.size,
            selectedTreeFilter = filters.treeFilter,
            events = events,
            chartPoints = repository.getMonthlyChart(profile.monthlyTrees),
            dailyQuests = repository.getDailyQuests(profile),
            maintenanceZones = repository.getMaintenanceZones(),
            maintenanceLogs = repository.getMaintenanceLogs(groupsCount),
            achievements = repository.getAchievements(profile),
            selectedTree = filters.tree,
            leaderboardScope = filters.scope,
            podium = repository.getLeaderboardPodium(filters.scope),
            rankedList = repository.getLeaderboardList(filters.scope, profile),
            selectedRewardCategory = filters.category,
            rewardOffers = filteredOffers,
            redeemedOfferIds = redeemedIds,
            selectedPetitionCategory = petitionCategory,
            forcePetitions = filteredPetitions,
            signedPetitionsCount = allPetitions.count { it.isSigned },
            totalForceSignatures = allPetitions.sumOf { it.signatureCount },
            statusBannerMessage = filters.message,
            isDarkTheme = dark,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = ImpactForestUiState(
            chartPoints = repository.getMonthlyChart(22),
            dailyQuests = repository.getDailyQuests(ForestProfileEntity()),
            maintenanceZones = repository.getMaintenanceZones(),
            maintenanceLogs = repository.getMaintenanceLogs(8),
            achievements = repository.getAchievements(ForestProfileEntity()),
            podium = repository.getLeaderboardPodium(LeaderboardScope.GLOBAL),
            rankedList = repository.getLeaderboardList(LeaderboardScope.GLOBAL, ForestProfileEntity()),
            rewardOffers = repository.getRewardOffers(),
            forcePetitions = repository.getForcePetitions(emptyMap(), emptyList()),
            isDarkTheme = _isDarkTheme.value,
        ),
    )

    fun toggleTheme() {
        setDarkTheme(!_isDarkTheme.value)
    }

    fun setDarkTheme(enabled: Boolean) {
        if (_isDarkTheme.value == enabled) return
        _isDarkTheme.value = enabled
        prefs.edit().putBoolean(KEY_DARK_THEME, enabled).apply()
    }

    fun selectPetitionCategory(category: PetitionCategory) {
        selectedPetitionCategory.value = category
    }

    fun signPetition(petition: ForcePetition, comment: String = "") {
        viewModelScope.launch {
            val signed = repository.signPetition(petition, comment)
            if (signed) {
                statusBanner.value = "Voice added to \"${petition.title.take(30)}\"! +${petition.rewardPoints} Forest Points earned."
            }
        }
    }

    fun createCustomPetition(
        title: String,
        targetDecisionMaker: String,
        summary: String,
        category: PetitionCategory,
        goalCount: Int,
        location: String,
    ) {
        if (title.isBlank() || summary.isBlank()) return
        viewModelScope.launch {
            repository.createCustomPetition(
                title = title,
                targetDecisionMaker = targetDecisionMaker,
                summary = summary,
                category = category,
                goalCount = goalCount,
                location = location,
            )
            selectedPetitionCategory.value = PetitionCategory.ALL
            statusBanner.value = "Campaign launched on Force! +100 Forest Points earned."
        }
    }

    fun sponsorTrees(quantity: Int, species: TreeSpeciesChoice = TreeSpeciesChoice.NEEM) {
        viewModelScope.launch {
            repository.sponsorTrees(quantity, species)
        }
    }

    companion object {
        private const val PREFS_NAME = "impact_forest_prefs"
        private const val KEY_DARK_THEME = "is_dark_theme"
    }

    fun claimDailyQuest(quest: DailyQuest) {
        if (quest.isClaimed || quest.current < quest.target) return
        viewModelScope.launch {
            val claimed = repository.claimDailyQuest(quest.id, quest.rewardPoints)
            if (claimed) {
                statusBanner.value = "Quest complete! +${quest.rewardPoints} Forest Points earned!"
            }
        }
    }

    fun selectTree(tree: TreeRecordEntity?) {
        selectedTree.value = tree
    }

    fun selectTreeFilter(filter: TreeFilter) {
        selectedTreeFilter.value = filter
    }

    fun selectLeaderboardScope(scope: LeaderboardScope) {
        leaderboardScope.value = scope
    }

    fun selectMaintenanceTier(rate: Int) {
        viewModelScope.launch {
            repository.updateMaintenanceTier(rate)
        }
    }

    fun selectCardTier(tierName: String) {
        viewModelScope.launch {
            repository.updateCardTier(tierName)
        }
    }

    fun selectRewardCategory(category: RewardCategory) {
        selectedRewardCategory.value = category
    }

    fun redeemOffer(offer: RewardOffer) {
        viewModelScope.launch {
            val success = repository.redeemReward(offer)
            statusBanner.value = if (success) {
                if (offer.bonusTrees > 0) {
                    "Woohoo! Redeemed ${offer.title} — +${offer.bonusTrees} trees planted!"
                } else {
                    "Unlocked ${offer.title} (${offer.tag})! Check your rewards vault."
                }
            } else {
                "You need ${offer.pointsCost} pts to unlock ${offer.title}. Plant more trees!"
            }
        }
    }

    fun setAutoRenew(enabled: Boolean) {
        viewModelScope.launch {
            repository.setAutoRenew(enabled)
        }
    }

    fun setNotificationsEnabled(enabled: Boolean) {
        viewModelScope.launch {
            repository.setNotificationsEnabled(enabled)
        }
    }

    fun clearStatusBanner() {
        statusBanner.value = null
    }

    private data class FilterTuple(
        val tree: TreeRecordEntity?,
        val treeFilter: TreeFilter,
        val scope: LeaderboardScope,
        val category: RewardCategory,
        val message: String?,
    )
}
