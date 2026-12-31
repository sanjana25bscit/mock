package com.needora.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import com.needora.app.data.LocalDataSnapshot
import com.needora.app.data.NeedoraRepository
import com.needora.app.data.SavedProgressSnapshot
import com.needora.app.model.AlertSeverity
import com.needora.app.model.AppNotification
import com.needora.app.model.ChecklistGroup
import com.needora.app.model.DisasterAlert
import com.needora.app.model.DisasterCategoryInfo
import com.needora.app.model.DisasterQuiz
import com.needora.app.model.DrillAttemptResult
import com.needora.app.model.NeedoraUiState
import com.needora.app.model.NotificationType
import com.needora.app.model.PreparednessItem
import com.needora.app.model.PriorityLevel
import com.needora.app.model.QuizAttemptResult
import com.needora.app.model.ReliefCategory
import com.needora.app.model.ReliefRequest
import com.needora.app.model.RequestImportance
import com.needora.app.model.RequestStatus
import com.needora.app.model.RequestUrgency
import com.needora.app.model.ShelterFilter
import com.needora.app.model.ShelterLocation
import com.needora.app.model.StatusUpdateEvent
import com.needora.app.model.UserActivityLog
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.util.concurrent.atomic.AtomicInteger

class NeedoraViewModel : ViewModel() {

    private val nextRequestNumber = AtomicInteger(2042)
    private val nextChecklistNumber = AtomicInteger(100)
    private val nextLogNumber = AtomicInteger(1)
    private val nextNotificationNumber = AtomicInteger(10)

    private val _uiState = MutableStateFlow(
        NeedoraUiState(
            quickActions = NeedoraRepository.quickActions,
            alerts = NeedoraRepository.alerts,
            shelters = NeedoraRepository.shelters,
            requests = NeedoraRepository.initialRequests,
            emergencyContacts = NeedoraRepository.emergencyContacts,
            preparednessItems = NeedoraRepository.preparednessItems,
            preparednessResources = NeedoraRepository.preparednessResources,
            disasterCategories = NeedoraRepository.disasterCategories,
            quizzes = NeedoraRepository.quizzes,
            preparednessActivities = NeedoraRepository.preparednessActivities,
            notifications = NeedoraRepository.initialNotifications,
            checkedPreparednessIds = setOf("pp_water", "pp_kit", "pp_power"),
            savedShelterIds = setOf("sh_civic_01")
        )
    )
    val uiState: StateFlow<NeedoraUiState> = _uiState.asStateFlow()

    fun getAlertById(alertId: String): DisasterAlert? =
        _uiState.value.alerts.find { it.id == alertId }

    fun getShelterById(shelterId: String): ShelterLocation? =
        _uiState.value.shelters.find { it.id == shelterId }

    fun getDisasterCategoryById(categoryId: String): DisasterCategoryInfo? =
        _uiState.value.disasterCategories.find { it.id == categoryId }

    fun getRequestById(requestId: String): ReliefRequest? =
        _uiState.value.requests.find { it.id == requestId }

    fun getQuizById(quizId: String): DisasterQuiz? =
        _uiState.value.quizzes.find { it.id == quizId }

    fun recordQuizResult(
        quizId: String,
        correctCount: Int,
        totalCount: Int,
        selectedAnswers: Map<String, Int> = emptyMap()
    ) {
        _uiState.update { state ->
            val existing = state.quizResults[quizId]
            val nextAttemptCount = (existing?.attemptCount ?: 0) + 1
            val newResult = QuizAttemptResult(
                quizId = quizId,
                correctCount = correctCount.coerceIn(0, totalCount),
                totalCount = totalCount.coerceAtLeast(1),
                selectedAnswers = selectedAnswers,
                attemptCount = nextAttemptCount
            )
            val best = if (existing != null && existing.correctCount > newResult.correctCount) {
                existing.copy(attemptCount = nextAttemptCount)
            } else {
                newResult
            }
            val quizTitle = state.quizzes.find { it.id == quizId }?.title ?: "Safety Quiz"
            val log = UserActivityLog(
                id = "log_${System.currentTimeMillis()}_${nextLogNumber.getAndIncrement()}",
                type = "QUIZ",
                title = "Quiz: $quizTitle",
                subtitle = "Scored ${newResult.correctCount}/${newResult.totalCount} (${newResult.percentage}%)",
                badge = newResult.statusLabel,
                timestamp = "Saved locally"
            )
            state.copy(
                quizResults = state.quizResults + (quizId to best),
                userActivityLogs = (listOf(log) + state.userActivityLogs).take(40)
            )
        }
    }

    fun recordDrillAttempt(activityId: String, selectedIndex: Int) {
        _uiState.update { state ->
            val activity = state.preparednessActivities.find { it.id == activityId } ?: return@update state
            val isCorrect = selectedIndex == activity.correctOptionIndex
            val existing = state.drillResults[activityId]
            val alreadyPassed = existing?.isCorrect == true
            val attemptResult = DrillAttemptResult(
                activityId = activityId,
                selectedIndex = selectedIndex,
                isCorrect = isCorrect || alreadyPassed,
                attempts = (existing?.attempts ?: 0) + 1,
                pointsEarned = if (isCorrect || alreadyPassed) activity.points else 0
            )
            val updatedCompleted = if (isCorrect) {
                state.completedActivityIds + activityId
            } else {
                state.completedActivityIds
            }
            val log = UserActivityLog(
                id = "log_${System.currentTimeMillis()}_${nextLogNumber.getAndIncrement()}",
                type = "DRILL",
                title = "Drill: ${activity.title}",
                subtitle = if (isCorrect) "Validated correct (+${activity.points} XP)" else "Attempt logged — retry available",
                badge = if (isCorrect) "Completed" else "Retry",
                timestamp = "Saved locally"
            )
            state.copy(
                drillResults = state.drillResults + (activityId to attemptResult),
                completedActivityIds = updatedCompleted,
                userActivityLogs = (listOf(log) + state.userActivityLogs).take(40)
            )
        }
    }

    fun markGuideRead(guideId: String) {
        _uiState.update { state ->
            if (guideId in state.readGuideIds) return@update state
            val guide = state.preparednessResources.find { it.id == guideId } ?: return@update state
            val log = UserActivityLog(
                id = "log_${System.currentTimeMillis()}_${nextLogNumber.getAndIncrement()}",
                type = "LEARN",
                title = "Read: ${guide.title}",
                subtitle = "${guide.category} · Safety guide completed",
                badge = "Read",
                timestamp = "Saved locally"
            )
            state.copy(
                readGuideIds = state.readGuideIds + guideId,
                userActivityLogs = (listOf(log) + state.userActivityLogs).take(40)
            )
        }
    }

    fun markCategoryReviewed(categoryId: String) {
        _uiState.update { state ->
            if (categoryId in state.reviewedCategoryIds) return@update state
            val cat = state.disasterCategories.find { it.id == categoryId } ?: return@update state
            val log = UserActivityLog(
                id = "log_${System.currentTimeMillis()}_${nextLogNumber.getAndIncrement()}",
                type = "LEARN",
                title = "Reviewed: ${cat.name} Playbook",
                subtitle = "${cat.riskBadge} · Prevention & response steps",
                badge = "Learned",
                timestamp = "Saved locally"
            )
            state.copy(
                reviewedCategoryIds = state.reviewedCategoryIds + categoryId,
                userActivityLogs = (listOf(log) + state.userActivityLogs).take(40)
            )
        }
    }

    fun restoreSavedProgress(snapshot: SavedProgressSnapshot) {
        _uiState.update { state ->
            state.copy(
                quizResults = snapshot.quizResults,
                drillResults = snapshot.drillResults,
                completedActivityIds = snapshot.completedActivityIds,
                readGuideIds = snapshot.readGuideIds,
                reviewedCategoryIds = snapshot.reviewedCategoryIds,
                savedShelterIds = snapshot.savedShelterIds,
                userActivityLogs = snapshot.userActivityLogs,
                isDarkTheme = snapshot.isDarkTheme
            )
        }
    }

    fun exportProgressSnapshot(): SavedProgressSnapshot {
        val state = _uiState.value
        return SavedProgressSnapshot(
            quizResults = state.quizResults,
            drillResults = state.drillResults,
            completedActivityIds = state.completedActivityIds,
            readGuideIds = state.readGuideIds,
            reviewedCategoryIds = state.reviewedCategoryIds,
            savedShelterIds = state.savedShelterIds,
            userActivityLogs = state.userActivityLogs,
            isDarkTheme = state.isDarkTheme
        )
    }

    fun restoreLocalData(snapshot: LocalDataSnapshot) {
        _uiState.update { state ->
            state.copy(
                profile = snapshot.profile ?: state.profile,
                requests = snapshot.requests ?: state.requests,
                notifications = snapshot.notifications ?: state.notifications
            )
        }
        snapshot.requests?.let { restored ->
            val maxNum = restored
                .mapNotNull { it.id.removePrefix("REQ-").toIntOrNull() }
                .maxOrNull() ?: 2045
            if (maxNum >= nextRequestNumber.get()) {
                nextRequestNumber.set(maxNum + 1)
            }
        }
    }

    fun resetAllSavedProgress() {
        _uiState.update { state ->
            state.copy(
                quizResults = emptyMap(),
                drillResults = emptyMap(),
                completedActivityIds = emptySet(),
                readGuideIds = emptySet(),
                reviewedCategoryIds = emptySet(),
                userActivityLogs = emptyList(),
                checkedPreparednessIds = emptySet(),
                preparednessItems = NeedoraRepository.preparednessItems
            )
        }
    }

    fun markActivityCompleted(activityId: String) {
        val activity = _uiState.value.preparednessActivities.find { it.id == activityId } ?: return
        recordDrillAttempt(activityId, activity.correctOptionIndex)
    }

    fun filterDisasterCategories(
        query: String,
        selectedRiskBadge: String? = null
    ): List<DisasterCategoryInfo> {
        val q = query.trim().lowercase()
        return _uiState.value.disasterCategories.filter { cat ->
            val matchesRisk = selectedRiskBadge == null ||
                cat.riskBadge.equals(selectedRiskBadge, ignoreCase = true)
            val matchesQuery = q.isEmpty() ||
                cat.name.lowercase().contains(q) ||
                cat.tagline.lowercase().contains(q) ||
                cat.overview.lowercase().contains(q) ||
                cat.riskBadge.lowercase().contains(q) ||
                cat.essentials.any { it.lowercase().contains(q) }
            matchesRisk && matchesQuery
        }
    }

    fun filterReliefRequests(
        query: String,
        status: RequestStatus? = null,
        priorityLevel: PriorityLevel? = null,
        category: ReliefCategory? = null
    ): List<ReliefRequest> {
        val q = query.trim().lowercase()
        return _uiState.value.requests
            .filter { status == null || it.status == status }
            .filter { priorityLevel == null || it.priorityLevel == priorityLevel }
            .filter { category == null || it.category == category }
            .filter { req ->
                q.isEmpty() ||
                    req.title.lowercase().contains(q) ||
                    req.id.lowercase().contains(q) ||
                    req.location.lowercase().contains(q) ||
                    req.notes.lowercase().contains(q) ||
                    req.requesterName.lowercase().contains(q) ||
                    req.category.label.lowercase().contains(q) ||
                    req.priorityLevel.label.lowercase().contains(q)
            }
            .sortedWith(
                compareByDescending<ReliefRequest> { it.priorityScore }
                    .thenByDescending { it.urgency.weight }
                    .thenByDescending { it.importance.weight }
            )
    }

    fun selectSeverityFilter(severity: AlertSeverity?) {
        _uiState.update { it.copy(selectedSeverityFilter = severity) }
    }

    fun updateAlertSearchQuery(query: String) {
        _uiState.update { it.copy(alertSearchQuery = query) }
    }

    fun selectShelterFilter(filter: ShelterFilter) {
        _uiState.update { it.copy(selectedShelterFilter = filter) }
    }

    fun updateShelterSearchQuery(query: String) {
        _uiState.update { it.copy(shelterSearchQuery = query) }
    }

    fun toggleSavedShelter(shelterId: String) {
        _uiState.update { state ->
            val updated = if (shelterId in state.savedShelterIds) {
                state.savedShelterIds - shelterId
            } else {
                state.savedShelterIds + shelterId
            }
            state.copy(savedShelterIds = updated)
        }
    }

    fun togglePreparednessItem(itemId: String) {
        _uiState.update { state ->
            val checking = itemId !in state.checkedPreparednessIds
            val updated = if (checking) {
                state.checkedPreparednessIds + itemId
            } else {
                state.checkedPreparednessIds - itemId
            }
            val itemTitle = state.preparednessItems.find { it.id == itemId }?.title ?: "Checklist item"
            val log = UserActivityLog(
                id = "log_${System.currentTimeMillis()}_${nextLogNumber.getAndIncrement()}",
                type = "CHECKLIST",
                title = if (checking) "Packed: $itemTitle" else "Unchecked: $itemTitle",
                subtitle = "Emergency kit ${updated.size}/${state.preparednessItems.size} ready",
                badge = if (checking) "Done" else "Pending",
                timestamp = "Saved locally"
            )
            state.copy(
                checkedPreparednessIds = updated,
                userActivityLogs = (listOf(log) + state.userActivityLogs).take(40)
            )
        }
    }

    fun restoreChecklistState(checkedIds: Set<String>, customItems: List<PreparednessItem>) {
        _uiState.update { state ->
            val baseItems = NeedoraRepository.preparednessItems
            state.copy(
                preparednessItems = baseItems + customItems,
                checkedPreparednessIds = checkedIds
            )
        }
    }

    fun addChecklistItem(title: String, subtitle: String, group: ChecklistGroup): PreparednessItem? {
        val cleanTitle = title.trim()
        if (cleanTitle.isEmpty()) return null
        val newItem = PreparednessItem(
            id = "pp_custom_${nextChecklistNumber.getAndIncrement()}",
            title = cleanTitle,
            subtitle = subtitle.trim().ifEmpty { "Added to your ${group.label.lowercase()} kit" },
            group = group,
            isCustom = true
        )
        _uiState.update { state ->
            state.copy(preparednessItems = state.preparednessItems + newItem)
        }
        return newItem
    }

    fun removeCustomChecklistItem(itemId: String) {
        _uiState.update { state ->
            state.copy(
                preparednessItems = state.preparednessItems.filterNot { it.id == itemId && it.isCustom },
                checkedPreparednessIds = state.checkedPreparednessIds - itemId
            )
        }
    }

    fun markAllChecklistItems() {
        _uiState.update { state ->
            state.copy(checkedPreparednessIds = state.preparednessItems.map { it.id }.toSet())
        }
    }

    fun resetChecklist() {
        _uiState.update { state ->
            state.copy(checkedPreparednessIds = emptySet())
        }
    }

    fun submitReliefRequest(
        category: ReliefCategory,
        title: String,
        location: String,
        notes: String,
        peopleCount: Int = 1,
        requesterName: String = _uiState.value.profile.name,
        contactPhone: String = _uiState.value.profile.phone,
        urgency: RequestUrgency = if (category == ReliefCategory.RESCUE) RequestUrgency.CRITICAL else RequestUrgency.HIGH,
        importance: RequestImportance = when (category) {
            ReliefCategory.RESCUE -> RequestImportance.LIFE_SAFETY
            ReliefCategory.MEDICAL -> RequestImportance.ESSENTIAL
            else -> RequestImportance.SUPPORT
        }
    ): ReliefRequest {
        val request = ReliefRequest(
            id = "REQ-${nextRequestNumber.getAndIncrement()}",
            category = category,
            title = title.ifBlank { category.label },
            location = location.ifBlank { _uiState.value.profile.primaryAddress },
            notes = notes.ifBlank { "Priority assistance requested via Needora." },
            submittedAgo = "Just now",
            peopleCount = peopleCount.coerceAtLeast(1),
            status = RequestStatus.ACTIVE,
            requesterName = requesterName.ifBlank { _uiState.value.profile.name },
            contactPhone = contactPhone.ifBlank { _uiState.value.profile.phone },
            urgency = urgency,
            importance = importance,
            lastUpdatedLabel = "Just now",
            statusHistory = listOf(
                StatusUpdateEvent(RequestStatus.ACTIVE, "Request submitted and scored (${urgency.label} / ${importance.label})", "Just now")
            )
        )
        _uiState.update { state ->
            val notification = AppNotification(
                id = "ntf_${nextNotificationNumber.getAndIncrement()}",
                type = NotificationType.REQUEST_UPDATE,
                title = "Request Submitted (${request.id})",
                message = "${request.title} logged as ${request.priorityLevel.label} priority.",
                timeLabel = "Just now",
                isRead = false,
                targetKey = "request:${request.id}"
            )
            state.copy(
                requests = listOf(request) + state.requests,
                lastRequestId = request.id,
                notifications = listOf(notification) + state.notifications,
                activeBannerNotification = notification
            )
        }
        return request
    }

    fun updateReliefRequest(
        requestId: String,
        category: ReliefCategory,
        title: String,
        location: String,
        notes: String,
        peopleCount: Int,
        requesterName: String,
        contactPhone: String,
        urgency: RequestUrgency,
        importance: RequestImportance
    ): ReliefRequest? {
        var updatedItem: ReliefRequest? = null
        _uiState.update { state ->
            state.copy(
                requests = state.requests.map { request ->
                    if (request.id == requestId) {
                        val event = StatusUpdateEvent(
                            status = request.status,
                            note = "Details updated (${category.label}, $peopleCount people, ${urgency.label})",
                            timestamp = "Just now"
                        )
                        request.copy(
                            category = category,
                            title = title.trim().ifBlank { request.title },
                            location = location.trim().ifBlank { request.location },
                            notes = notes.trim(),
                            peopleCount = peopleCount.coerceAtLeast(1),
                            requesterName = requesterName.trim().ifBlank { request.requesterName },
                            contactPhone = contactPhone.trim().ifBlank { request.contactPhone },
                            urgency = urgency,
                            importance = importance,
                            lastUpdatedLabel = "Just now",
                            statusHistory = listOf(event) + request.statusHistory
                        ).also { updatedItem = it }
                    } else {
                        request
                    }
                }
            )
        }
        return updatedItem
    }

    fun deleteReliefRequest(requestId: String) {
        _uiState.update { state ->
            state.copy(
                requests = state.requests.filterNot { it.id == requestId },
                lastRequestId = if (state.lastRequestId == requestId) null else state.lastRequestId
            )
        }
    }

    fun updateRequestPriority(
        requestId: String,
        urgency: RequestUrgency,
        importance: RequestImportance
    ) {
        _uiState.update { state ->
            state.copy(
                requests = state.requests.map { request ->
                    if (request.id == requestId) {
                        val event = StatusUpdateEvent(
                            status = request.status,
                            note = "Priority updated to ${urgency.label} / ${importance.label}",
                            timestamp = "Just now"
                        )
                        request.copy(
                            urgency = urgency,
                            importance = importance,
                            lastUpdatedLabel = "Just now",
                            statusHistory = listOf(event) + request.statusHistory
                        )
                    } else {
                        request
                    }
                }
            )
        }
    }

    fun updateRequestStatus(requestId: String, status: RequestStatus, note: String? = null) {
        _uiState.update { state ->
            var notif: AppNotification? = null
            val updatedRequests = state.requests.map { request ->
                if (request.id == requestId) {
                    val eventNote = note ?: "Status changed to ${status.label}"
                    val event = StatusUpdateEvent(status = status, note = eventNote, timestamp = "Just now")
                    notif = AppNotification(
                        id = "ntf_${nextNotificationNumber.getAndIncrement()}",
                        type = NotificationType.REQUEST_UPDATE,
                        title = "${request.id} · ${status.label}",
                        message = "${request.title}: $eventNote",
                        timeLabel = "Just now",
                        isRead = false,
                        targetKey = "request:${request.id}"
                    )
                    request.copy(
                        status = status,
                        lastUpdatedLabel = "Just now",
                        statusHistory = listOf(event) + request.statusHistory
                    )
                } else {
                    request
                }
            }
            val n = notif
            state.copy(
                requests = updatedRequests,
                notifications = if (n != null) listOf(n) + state.notifications else state.notifications,
                activeBannerNotification = n ?: state.activeBannerNotification
            )
        }
    }

    fun pushNotification(
        type: NotificationType,
        title: String,
        message: String,
        targetKey: String? = null,
        showBanner: Boolean = true
    ): AppNotification {
        val notification = AppNotification(
            id = "ntf_${nextNotificationNumber.getAndIncrement()}",
            type = type,
            title = title,
            message = message,
            timeLabel = "Just now",
            isRead = false,
            targetKey = targetKey
        )
        _uiState.update { state ->
            state.copy(
                notifications = listOf(notification) + state.notifications,
                activeBannerNotification = if (showBanner) notification else state.activeBannerNotification
            )
        }
        return notification
    }

    fun markNotificationRead(notificationId: String) {
        _uiState.update { state ->
            state.copy(
                notifications = state.notifications.map { n ->
                    if (n.id == notificationId) n.copy(isRead = true) else n
                }
            )
        }
    }

    fun markAllNotificationsRead() {
        _uiState.update { state ->
            state.copy(
                notifications = state.notifications.map { it.copy(isRead = true) }
            )
        }
    }

    fun deleteNotification(notificationId: String) {
        _uiState.update { state ->
            state.copy(
                notifications = state.notifications.filterNot { it.id == notificationId },
                activeBannerNotification = if (state.activeBannerNotification?.id == notificationId) null
                else state.activeBannerNotification
            )
        }
    }

    fun dismissBannerNotification() {
        _uiState.update { it.copy(activeBannerNotification = null) }
    }

    fun sendPreparednessReminder(): AppNotification {
        return pushNotification(
            type = NotificationType.REMINDER,
            title = "Preparedness Check Reminder",
            message = "Your emergency go-bag is ${(_uiState.value.preparednessProgress * 100).toInt()}% packed. Take 2 minutes to verify water & contacts.",
            targetKey = "checklist",
            showBanner = true
        )
    }

    fun markRequestResolved(requestId: String) {
        updateRequestStatus(requestId, RequestStatus.RESOLVED, "Marked resolved by requester")
    }

    fun dismissLastRequestBanner() {
        _uiState.update { it.copy(lastRequestId = null) }
    }

    fun toggleDarkTheme() {
        _uiState.update { it.copy(isDarkTheme = !it.isDarkTheme) }
    }

    fun applyAuthenticatedUser(name: String, email: String, phone: String, memberSince: String) {
        _uiState.update { state ->
            val isSameUser = state.profile.email.equals(email, ignoreCase = true)
            state.copy(
                profile = if (isSameUser) {
                    state.profile.copy(memberSince = memberSince)
                } else {
                    state.profile.copy(
                        name = name,
                        email = email,
                        phone = phone,
                        memberSince = memberSince
                    )
                }
            )
        }
    }

    fun updateProfileDetails(
        name: String,
        phone: String,
        primaryAddress: String,
        bloodGroup: String,
        emergencyContactName: String,
        emergencyContactPhone: String
    ) {
        _uiState.update { state ->
            state.copy(
                profile = state.profile.copy(
                    name = name.trim().ifBlank { state.profile.name },
                    phone = phone.trim().ifBlank { state.profile.phone },
                    primaryAddress = primaryAddress.trim().ifBlank { state.profile.primaryAddress },
                    bloodGroup = bloodGroup.trim().ifBlank { state.profile.bloodGroup },
                    emergencyContactName = emergencyContactName.trim().ifBlank { state.profile.emergencyContactName },
                    emergencyContactPhone = emergencyContactPhone.trim().ifBlank { state.profile.emergencyContactPhone }
                )
            )
        }
    }
}
