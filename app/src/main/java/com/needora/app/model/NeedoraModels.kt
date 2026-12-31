package com.needora.app.model

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector

enum class AlertSeverity(val label: String) {
    CRITICAL("Critical"),
    WARNING("Warning"),
    ADVISORY("Advisory"),
    SAFE("All Clear")
}

data class DisasterAlert(
    val id: String,
    val title: String,
    val area: String,
    val severity: AlertSeverity,
    val category: String,
    val issuedAgo: String,
    val distanceKm: Double,
    val summary: String,
    val actionSteps: List<String>,
    val source: String
)

enum class ShelterStatus(val label: String) {
    OPEN("Open"),
    LIMITED("Filling Fast"),
    FULL("Full")
}

data class ShelterLocation(
    val id: String,
    val name: String,
    val address: String,
    val distanceKm: Double,
    val capacity: Int,
    val occupied: Int,
    val status: ShelterStatus,
    val facilities: List<String>,
    val contactPhone: String,
    val openHours: String,
    val isVerified: Boolean = true
) {
    val availableBeds: Int get() = (capacity - occupied).coerceAtLeast(0)
    val occupancyFraction: Float
        get() = if (capacity == 0) 0f else (occupied.toFloat() / capacity).coerceIn(0f, 1f)
}

data class QuickActionCategory(
    val id: String,
    val label: String,
    val icon: ImageVector,
    val accentColor: Color
)

enum class ReliefCategory(val label: String) {
    RESCUE("Rescue / SOS"),
    MEDICAL("Medical Aid"),
    FOOD_WATER("Food & Water"),
    SHELTER("Shelter Spot"),
    POWER("Power Outage")
}

enum class RequestStatus(val label: String, val stepIndex: Int) {
    ACTIVE("Submitted", 0),
    IN_REVIEW("In Review", 1),
    DISPATCHED("Dispatched", 2),
    RESOLVED("Resolved", 3);

    val next: RequestStatus?
        get() = when (this) {
            ACTIVE -> IN_REVIEW
            IN_REVIEW -> DISPATCHED
            DISPATCHED -> RESOLVED
            RESOLVED -> null
        }
}

data class StatusUpdateEvent(
    val status: RequestStatus,
    val note: String,
    val timestamp: String
)

enum class RequestUrgency(val label: String, val weight: Int) {
    CRITICAL("Critical", 4),
    HIGH("High", 3),
    MEDIUM("Medium", 2),
    LOW("Low", 1)
}

enum class RequestImportance(val label: String, val weight: Int) {
    LIFE_SAFETY("Life Safety", 4),
    ESSENTIAL("Essential", 3),
    IMPORTANT("Important", 2),
    SUPPORT("Support", 1)
}

enum class PriorityLevel(
    val label: String,
    val subtitle: String,
    val segmentCount: Int
) {
    CRITICAL("Critical", "Immediate life-safety dispatch", 4),
    HIGH("High", "Urgent medical, rescue, or family care", 3),
    MEDIUM("Medium", "Essential shelter & supply coordination", 2),
    LOW("Low", "Routine follow-up & non-urgent support", 1)
}

data class ReliefRequest(
    val id: String,
    val category: ReliefCategory,
    val title: String,
    val location: String,
    val notes: String,
    val submittedAgo: String,
    val peopleCount: Int,
    val status: RequestStatus,
    val requesterName: String = "Needora Member",
    val contactPhone: String = "",
    val urgency: RequestUrgency = RequestUrgency.HIGH,
    val importance: RequestImportance = when (category) {
        ReliefCategory.RESCUE -> RequestImportance.LIFE_SAFETY
        ReliefCategory.MEDICAL -> RequestImportance.ESSENTIAL
        ReliefCategory.SHELTER, ReliefCategory.FOOD_WATER -> RequestImportance.IMPORTANT
        ReliefCategory.POWER -> RequestImportance.SUPPORT
    },
    val lastUpdatedLabel: String = submittedAgo,
    val statusHistory: List<StatusUpdateEvent> = listOf(
        StatusUpdateEvent(status, "Request logged on Needora", submittedAgo)
    )
) {
    val priorityScore: Int
        get() {
            val base = urgency.weight + importance.weight // 2..8
            val groupBonus = when {
                peopleCount >= 6 -> 2
                peopleCount >= 3 -> 1
                else -> 0
            }
            return (base + groupBonus).coerceIn(1, 10)
        }

    val priorityLevel: PriorityLevel
        get() = when {
            urgency == RequestUrgency.CRITICAL || importance == RequestImportance.LIFE_SAFETY || priorityScore >= 8 -> PriorityLevel.CRITICAL
            priorityScore >= 6 -> PriorityLevel.HIGH
            priorityScore >= 4 -> PriorityLevel.MEDIUM
            else -> PriorityLevel.LOW
        }
}

data class EmergencyContact(
    val id: String,
    val name: String,
    val subtitle: String,
    val number: String
)

enum class ChecklistGroup(val label: String) {
    ESSENTIALS("Water & Food"),
    MEDICAL("First Aid & Meds"),
    DOCUMENTS("IDs & Contacts"),
    GEAR("Tools & Safety")
}

data class PreparednessItem(
    val id: String,
    val title: String,
    val subtitle: String,
    val group: ChecklistGroup = ChecklistGroup.ESSENTIALS,
    val isCustom: Boolean = false
)

data class PreparednessResource(
    val id: String,
    val title: String,
    val category: String,
    val readTime: String,
    val summary: String,
    val preventionTips: List<String>,
    val steps: List<String>,
    val illustrationKey: String,
    val icon: ImageVector,
    val accentColor: Color
)

data class DisasterCategoryInfo(
    val id: String,
    val name: String,
    val tagline: String,
    val riskBadge: String,
    val overview: String,
    val warningSigns: List<String>,
    val duringSteps: List<String>,
    val afterSteps: List<String>,
    val essentials: List<String>,
    val helpline: String,
    val illustrationKey: String,
    val icon: ImageVector,
    val accentColor: Color
)

data class QuizQuestion(
    val id: String,
    val prompt: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String
)

data class DisasterQuiz(
    val id: String,
    val title: String,
    val category: String,
    val difficulty: String,
    val durationLabel: String,
    val icon: ImageVector,
    val accentColor: Color,
    val questions: List<QuizQuestion>
)

data class QuizAttemptResult(
    val quizId: String,
    val correctCount: Int,
    val totalCount: Int,
    val selectedAnswers: Map<String, Int> = emptyMap(),
    val attemptCount: Int = 1
) {
    val percentage: Int
        get() = if (totalCount == 0) 0 else ((correctCount * 100f) / totalCount).toInt()
    val passed: Boolean
        get() = percentage >= 75
    val statusLabel: String
        get() = when {
            passed -> "Passed"
            else -> "Needs Review"
        }
}

data class DrillAttemptResult(
    val activityId: String,
    val selectedIndex: Int,
    val isCorrect: Boolean,
    val attempts: Int = 1,
    val pointsEarned: Int = 0
) {
    val statusLabel: String
        get() = if (isCorrect) "Completed" else "Retry Needed"
}

data class PreparednessActivity(
    val id: String,
    val title: String,
    val category: String,
    val scenarioPrompt: String,
    val options: List<String>,
    val correctOptionIndex: Int,
    val feedbackCorrect: String,
    val feedbackIncorrect: String,
    val points: Int,
    val accentColor: Color
)

data class UserActivityLog(
    val id: String,
    val type: String,
    val title: String,
    val subtitle: String,
    val badge: String,
    val timestamp: String
)

enum class NotificationType(val label: String) {
    AWARENESS("Awareness"),
    REQUEST_UPDATE("Request Update"),
    REMINDER("Reminder")
}

data class AppNotification(
    val id: String,
    val type: NotificationType,
    val title: String,
    val message: String,
    val timeLabel: String,
    val isRead: Boolean = false,
    val targetKey: String? = null
)

data class UserProfile(
    val name: String,
    val email: String,
    val phone: String,
    val primaryAddress: String,
    val bloodGroup: String,
    val emergencyContactName: String,
    val emergencyContactPhone: String,
    val memberSince: String
)

enum class ShelterFilter(val label: String) {
    ALL("All"),
    OPEN("Open Now"),
    MEDICAL("Medical"),
    FOOD("Food & Water"),
    FAMILY("Family Safe")
}

data class NeedoraUiState(
    val quickActions: List<QuickActionCategory> = emptyList(),
    val alerts: List<DisasterAlert> = emptyList(),
    val shelters: List<ShelterLocation> = emptyList(),
    val requests: List<ReliefRequest> = emptyList(),
    val emergencyContacts: List<EmergencyContact> = emptyList(),
    val preparednessItems: List<PreparednessItem> = emptyList(),
    val preparednessResources: List<PreparednessResource> = emptyList(),
    val disasterCategories: List<DisasterCategoryInfo> = emptyList(),
    val quizzes: List<DisasterQuiz> = emptyList(),
    val quizResults: Map<String, QuizAttemptResult> = emptyMap(),
    val preparednessActivities: List<PreparednessActivity> = emptyList(),
    val drillResults: Map<String, DrillAttemptResult> = emptyMap(),
    val completedActivityIds: Set<String> = emptySet(),
    val readGuideIds: Set<String> = emptySet(),
    val reviewedCategoryIds: Set<String> = emptySet(),
    val userActivityLogs: List<UserActivityLog> = emptyList(),
    val notifications: List<AppNotification> = emptyList(),
    val activeBannerNotification: AppNotification? = null,
    val checkedPreparednessIds: Set<String> = emptySet(),
    val savedShelterIds: Set<String> = emptySet(),
    val selectedSeverityFilter: AlertSeverity? = null,
    val alertSearchQuery: String = "",
    val selectedShelterFilter: ShelterFilter = ShelterFilter.ALL,
    val shelterSearchQuery: String = "",
    val lastRequestId: String? = null,
    val profile: UserProfile = UserProfile(
        name = "Sanjana Nair",
        email = "sanjana@needora.app",
        phone = "+91 98765 43210",
        primaryAddress = "Indiranagar, Bengaluru",
        bloodGroup = "O+",
        emergencyContactName = "Riya Nair",
        emergencyContactPhone = "+91 98450 11223",
        memberSince = "Member since 2026"
    ),
    val isDarkTheme: Boolean = false
) {
    val criticalAlertsCount: Int
        get() = alerts.count { it.severity == AlertSeverity.CRITICAL }

    val activeRequestsCount: Int
        get() = requests.count { it.status != RequestStatus.RESOLVED }

    val openSheltersCount: Int
        get() = shelters.count { it.status != ShelterStatus.FULL }

    val unreadNotificationsCount: Int
        get() = notifications.count { !it.isRead }

    val completedChecklistCount: Int
        get() = preparednessItems.count { it.id in checkedPreparednessIds }

    val totalChecklistCount: Int
        get() = preparednessItems.size

    val isChecklistComplete: Boolean
        get() = preparednessItems.isNotEmpty() && completedChecklistCount == totalChecklistCount

    val preparednessProgress: Float
        get() = if (preparednessItems.isEmpty()) 0f
        else completedChecklistCount.toFloat() / preparednessItems.size

    val completedQuizzesCount: Int
        get() = quizResults.size

    val passedQuizzesCount: Int
        get() = quizResults.values.count { it.passed }

    val totalQuizCorrectCount: Int
        get() = quizResults.values.sumOf { it.correctCount }

    val totalQuizQuestionsAttempted: Int
        get() = quizResults.values.sumOf { it.totalCount }

    val totalQuizQuestionsAvailable: Int
        get() = quizzes.sumOf { it.questions.size }

    val overallQuizAccuracyPercent: Int
        get() = if (totalQuizQuestionsAttempted == 0) 0
        else ((totalQuizCorrectCount * 100f) / totalQuizQuestionsAttempted).toInt()

    val totalActivityPoints: Int
        get() = preparednessActivities
            .filter { it.id in completedActivityIds }
            .sumOf { it.points }

    val awarenessScoreXp: Int
        get() = (totalQuizCorrectCount * 20) + totalActivityPoints

    val maxAwarenessScoreXp: Int
        get() = (totalQuizQuestionsAvailable * 20) + preparednessActivities.sumOf { it.points }

    val totalLearningModulesCount: Int
        get() = preparednessResources.size + disasterCategories.size

    val completedLearningModulesCount: Int
        get() = preparednessResources.count { it.id in readGuideIds } +
            disasterCategories.count { it.id in reviewedCategoryIds }

    val learningProgressPercent: Int
        get() = if (totalLearningModulesCount == 0) 0
        else ((completedLearningModulesCount * 100f) / totalLearningModulesCount).toInt().coerceIn(0, 100)

    val overallCompletionPercent: Int
        get() {
            val totalUnits = quizzes.size + preparednessActivities.size + preparednessItems.size + totalLearningModulesCount
            if (totalUnits == 0) return 0
            val completedUnits = completedQuizzesCount + completedActivityIds.size + completedChecklistCount + completedLearningModulesCount
            return ((completedUnits * 100f) / totalUnits).toInt().coerceIn(0, 100)
        }

    val performanceSummaryLabel: String
        get() = when {
            completedQuizzesCount == 0 && completedActivityIds.isEmpty() -> "Getting Started"
            overallQuizAccuracyPercent >= 85 && completedActivityIds.size == preparednessActivities.size -> "Readiness Champion"
            overallQuizAccuracyPercent >= 70 || overallCompletionPercent >= 60 -> "Strong Progress"
            else -> "Keep Practicing"
        }

    val filteredAlerts: List<DisasterAlert>
        get() {
            val q = alertSearchQuery.trim().lowercase()
            return alerts.filter { alert ->
                val matchesSeverity = selectedSeverityFilter == null || alert.severity == selectedSeverityFilter
                val matchesQuery = q.isEmpty() ||
                    alert.title.lowercase().contains(q) ||
                    alert.area.lowercase().contains(q) ||
                    alert.category.lowercase().contains(q)
                matchesSeverity && matchesQuery
            }
        }

    val filteredShelters: List<ShelterLocation>
        get() {
            val q = shelterSearchQuery.trim().lowercase()
            return shelters.filter { shelter ->
                val matchesFilter = when (selectedShelterFilter) {
                    ShelterFilter.ALL -> true
                    ShelterFilter.OPEN -> shelter.status == ShelterStatus.OPEN
                    ShelterFilter.MEDICAL -> shelter.facilities.any { it.contains("Medical", ignoreCase = true) }
                    ShelterFilter.FOOD -> shelter.facilities.any { it.contains("Food", ignoreCase = true) || it.contains("Water", ignoreCase = true) }
                    ShelterFilter.FAMILY -> shelter.facilities.any { it.contains("Family", ignoreCase = true) }
                }
                val matchesQuery = q.isEmpty() ||
                    shelter.name.lowercase().contains(q) ||
                    shelter.address.lowercase().contains(q) ||
                    shelter.facilities.any { it.lowercase().contains(q) }
                matchesFilter && matchesQuery
            }
        }
}
