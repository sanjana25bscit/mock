package com.needora.app

import com.needora.app.data.LocalDataSnapshot
import com.needora.app.model.AlertSeverity
import com.needora.app.model.AppNotification
import com.needora.app.model.ChecklistGroup
import com.needora.app.model.NotificationType
import com.needora.app.model.PriorityLevel
import com.needora.app.model.ReliefCategory
import com.needora.app.model.RequestImportance
import com.needora.app.model.RequestStatus
import com.needora.app.model.RequestUrgency
import com.needora.app.model.UserProfile
import com.needora.app.model.ShelterFilter
import com.needora.app.model.ShelterStatus
import com.needora.app.ui.navigation.needoraBottomNavItems
import com.needora.app.ui.screens.needoraOnboardingPages
import com.needora.app.ui.viewmodel.NeedoraViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class NeedoraViewModelTest {

    @Test
    fun filterAlertsBySeverity_returnsMatchingOnly() {
        val vm = NeedoraViewModel()
        vm.selectSeverityFilter(AlertSeverity.CRITICAL)
        val alerts = vm.uiState.value.filteredAlerts
        assertTrue(alerts.isNotEmpty())
        assertTrue(alerts.all { it.severity == AlertSeverity.CRITICAL })
    }

    @Test
    fun filterSheltersOpen_excludesFullShelters() {
        val vm = NeedoraViewModel()
        vm.selectShelterFilter(ShelterFilter.OPEN)
        val shelters = vm.uiState.value.filteredShelters
        assertTrue(shelters.isNotEmpty())
        assertTrue(shelters.all { it.status == ShelterStatus.OPEN })
    }

    @Test
    fun toggleSavedShelter_updatesBookmarkSet() {
        val vm = NeedoraViewModel()
        val id = "sh_arena_03"
        assertFalse(id in vm.uiState.value.savedShelterIds)
        vm.toggleSavedShelter(id)
        assertTrue(id in vm.uiState.value.savedShelterIds)
        vm.toggleSavedShelter(id)
        assertFalse(id in vm.uiState.value.savedShelterIds)
    }

    @Test
    fun submitAndResolveReliefRequest_updatesState() {
        val vm = NeedoraViewModel()
        val initialCount = vm.uiState.value.requests.size
        val created = vm.submitReliefRequest(
            category = ReliefCategory.MEDICAL,
            title = "Need first aid kit",
            location = "MG Road",
            notes = "Urgent supplies",
            peopleCount = 2
        )
        assertEquals(initialCount + 1, vm.uiState.value.requests.size)
        assertEquals(RequestStatus.ACTIVE, created.status)

        vm.markRequestResolved(created.id)
        val updated = vm.uiState.value.requests.first { it.id == created.id }
        assertEquals(RequestStatus.RESOLVED, updated.status)
    }

    @Test
    fun togglePreparednessItem_changesProgress() {
        val vm = NeedoraViewModel()
        val before = vm.uiState.value.preparednessProgress
        vm.togglePreparednessItem("pp_docs")
        assertTrue(vm.uiState.value.preparednessProgress > before)
    }

    @Test
    fun onboardingPages_coverPreventionPreparednessAndPrioritization() {
        assertEquals(3, needoraOnboardingPages.size)
        assertTrue(needoraOnboardingPages[0].stepLabel.contains("PREVENTION"))
        assertTrue(needoraOnboardingPages[1].stepLabel.contains("PREPAREDNESS"))
        assertTrue(needoraOnboardingPages[2].stepLabel.contains("PRIORITIZATION"))
        assertTrue(needoraOnboardingPages[2].isPriorityPage)
        assertEquals(3, needoraOnboardingPages[2].highlights.size)
    }

    @Test
    fun dashboard_hasPreparednessResourcesWithSteps() {
        val vm = NeedoraViewModel()
        val resources = vm.uiState.value.preparednessResources
        assertTrue(resources.size >= 6)
        assertTrue(
            resources.all {
                it.steps.isNotEmpty() &&
                    it.preventionTips.isNotEmpty() &&
                    it.illustrationKey.isNotBlank() &&
                    it.title.isNotBlank()
            }
        )
    }

    @Test
    fun bottomNavigation_containsExpectedFiveTabs() {
        val labels = needoraBottomNavItems.map { it.label }
        assertEquals(
            listOf("Home", "Relief Board", "Learn", "Activities", "Profile"),
            labels
        )
    }

    @Test
    fun disasterCategories_includeAllFiveRequiredHazards() {
        val vm = NeedoraViewModel()
        val categories = vm.uiState.value.disasterCategories
        assertEquals(
            listOf("Flood", "Earthquake", "Cyclone", "Fire", "Landslide"),
            categories.map { it.name }
        )
        assertTrue(
            categories.all {
                it.warningSigns.isNotEmpty() &&
                    it.duringSteps.isNotEmpty() &&
                    it.afterSteps.isNotEmpty() &&
                    it.essentials.isNotEmpty() &&
                    it.helpline.isNotBlank()
            }
        )
    }

    @Test
    fun checklist_supportsAddToggleRemoveMarkAllAndReset() {
        val vm = NeedoraViewModel()
        val initialTotal = vm.uiState.value.totalChecklistCount
        val added = vm.addChecklistItem("Spare glasses", "Backup prescription", ChecklistGroup.MEDICAL)
        assertEquals(initialTotal + 1, vm.uiState.value.totalChecklistCount)

        vm.markAllChecklistItems()
        assertTrue(vm.uiState.value.isChecklistComplete)
        assertEquals(1f, vm.uiState.value.preparednessProgress, 0.001f)

        vm.removeCustomChecklistItem(added!!.id)
        assertEquals(initialTotal, vm.uiState.value.totalChecklistCount)

        vm.resetChecklist()
        assertEquals(0, vm.uiState.value.completedChecklistCount)
        assertEquals(0f, vm.uiState.value.preparednessProgress, 0.001f)
    }

    @Test
    fun reliefPrioritization_classifiesCriticalHighMediumAndLow() {
        val vm = NeedoraViewModel()
        val critical = vm.submitReliefRequest(
            category = ReliefCategory.RESCUE,
            title = "Flood rescue needed",
            location = "Riverbank",
            notes = "Trapped indoors",
            peopleCount = 4,
            urgency = RequestUrgency.CRITICAL,
            importance = RequestImportance.LIFE_SAFETY
        )
        val high = vm.submitReliefRequest(
            category = ReliefCategory.MEDICAL,
            title = "Urgent medical dressing",
            location = "12th Main",
            notes = "Bleeding cut",
            peopleCount = 1,
            urgency = RequestUrgency.HIGH,
            importance = RequestImportance.ESSENTIAL
        )
        val medium = vm.submitReliefRequest(
            category = ReliefCategory.FOOD_WATER,
            title = "Drinking water kit",
            location = "Block B",
            notes = "10L needed",
            peopleCount = 2,
            urgency = RequestUrgency.MEDIUM,
            importance = RequestImportance.IMPORTANT
        )
        val low = vm.submitReliefRequest(
            category = ReliefCategory.POWER,
            title = "Extra torch batteries",
            location = "Lane 4",
            notes = "Backup supply",
            peopleCount = 1,
            urgency = RequestUrgency.LOW,
            importance = RequestImportance.SUPPORT
        )

        assertEquals(PriorityLevel.CRITICAL, critical.priorityLevel)
        assertEquals(PriorityLevel.HIGH, high.priorityLevel)
        assertEquals(PriorityLevel.MEDIUM, medium.priorityLevel)
        assertEquals(PriorityLevel.LOW, low.priorityLevel)
        assertTrue(critical.priorityScore > high.priorityScore)
        assertTrue(high.priorityScore > medium.priorityScore)
        assertTrue(medium.priorityScore > low.priorityScore)

        vm.updateRequestPriority(low.id, RequestUrgency.CRITICAL, RequestImportance.LIFE_SAFETY)
        val promoted = vm.uiState.value.requests.first { it.id == low.id }
        assertEquals(PriorityLevel.CRITICAL, promoted.priorityLevel)
    }

    @Test
    fun requestLifecycle_supportsSubmitViewEditStatusTrackingAndDelete() {
        val vm = NeedoraViewModel()
        val created = vm.submitReliefRequest(
            category = ReliefCategory.MEDICAL,
            title = "First-aid kit needed",
            location = "MG Road Block A",
            notes = "Minor injury dressing",
            peopleCount = 1,
            requesterName = "Sanjana Nair",
            contactPhone = "+91 98765 43210",
            urgency = RequestUrgency.HIGH,
            importance = RequestImportance.ESSENTIAL
        )
        assertEquals(created.id, vm.getRequestById(created.id)?.id)
        assertEquals(1, created.statusHistory.size)

        vm.updateReliefRequest(
            requestId = created.id,
            category = ReliefCategory.FOOD_WATER,
            title = "Water and medical kit",
            location = "MG Road Block B",
            notes = "Updated for 3 family members",
            peopleCount = 3,
            requesterName = "Sanjana Nair",
            contactPhone = "+91 98765 43210",
            urgency = RequestUrgency.CRITICAL,
            importance = RequestImportance.LIFE_SAFETY
        )
        val edited = vm.getRequestById(created.id)!!
        assertEquals("Water and medical kit", edited.title)
        assertEquals(3, edited.peopleCount)
        assertEquals(2, edited.statusHistory.size)

        vm.updateRequestStatus(created.id, RequestStatus.IN_REVIEW)
        vm.updateRequestStatus(created.id, RequestStatus.DISPATCHED)
        vm.updateRequestStatus(created.id, RequestStatus.RESOLVED)
        val resolved = vm.getRequestById(created.id)!!
        assertEquals(RequestStatus.RESOLVED, resolved.status)
        assertEquals(5, resolved.statusHistory.size)

        vm.deleteReliefRequest(created.id)
        assertEquals(null, vm.getRequestById(created.id))
    }

    @Test
    fun searchAndFilter_filtersDisasterCategoriesAndReliefRequests() {
        val vm = NeedoraViewModel()
        val floods = vm.filterDisasterCategories(query = "flood")
        assertEquals(listOf("Flood"), floods.map { it.name })

        val criticalCats = vm.filterDisasterCategories(query = "", selectedRiskBadge = "Critical")
        assertEquals(listOf("Fire"), criticalCats.map { it.name })

        val criticalRequests = vm.filterReliefRequests(
            query = "",
            priorityLevel = PriorityLevel.CRITICAL
        )
        assertTrue(criticalRequests.isNotEmpty())
        assertTrue(criticalRequests.all { it.priorityLevel == PriorityLevel.CRITICAL })

        val insulin = vm.filterReliefRequests(
            query = "insulin",
            category = ReliefCategory.MEDICAL,
            priorityLevel = PriorityLevel.HIGH
        )
        assertEquals(1, insulin.size)
        assertEquals("REQ-2043", insulin.first().id)
    }

    @Test
    fun quizzesAndDrills_trackBestScoresAndXp() {
        val vm = NeedoraViewModel()
        val quiz = vm.uiState.value.quizzes.first()
        assertTrue(vm.uiState.value.quizzes.size >= 3)
        assertTrue(vm.uiState.value.preparednessActivities.size >= 4)

        // First attempt: 2/4
        vm.recordQuizResult(quiz.id, correctCount = 2, totalCount = quiz.questions.size)
        assertEquals(40, vm.uiState.value.awarenessScoreXp)

        // Lower attempt should not overwrite best score
        vm.recordQuizResult(quiz.id, correctCount = 1, totalCount = quiz.questions.size)
        assertEquals(2, vm.uiState.value.quizResults[quiz.id]?.correctCount)

        // Higher attempt updates best score and passes (>=75%)
        vm.recordQuizResult(quiz.id, correctCount = 4, totalCount = quiz.questions.size)
        assertTrue(vm.uiState.value.quizResults[quiz.id]?.passed == true)
        assertEquals(80, vm.uiState.value.awarenessScoreXp)

        // Completing a drill awards its points
        val activity = vm.uiState.value.preparednessActivities.first()
        vm.recordDrillAttempt(activity.id, (activity.correctOptionIndex + 1) % activity.options.size)
        assertEquals(false, vm.uiState.value.drillResults[activity.id]?.isCorrect)
        assertEquals(80, vm.uiState.value.awarenessScoreXp)

        vm.recordDrillAttempt(activity.id, activity.correctOptionIndex)
        assertEquals(true, vm.uiState.value.drillResults[activity.id]?.isCorrect)
        assertEquals(2, vm.uiState.value.drillResults[activity.id]?.attempts)
        assertEquals(80 + activity.points, vm.uiState.value.awarenessScoreXp)
        assertEquals(100, vm.uiState.value.overallQuizAccuracyPercent)
        assertTrue(vm.uiState.value.overallCompletionPercent > 0)
    }

    @Test
    fun learningProgressAndSnapshot_roundTripAndResetCleanly() {
        val vm = NeedoraViewModel()
        val guideId = vm.uiState.value.preparednessResources.first().id
        val catId = vm.uiState.value.disasterCategories.first().id
        val quiz = vm.uiState.value.quizzes.first()

        vm.markGuideRead(guideId)
        vm.markCategoryReviewed(catId)
        vm.recordQuizResult(quiz.id, correctCount = 3, totalCount = quiz.questions.size)
        vm.togglePreparednessItem("pp_docs")

        assertTrue(vm.uiState.value.learningProgressPercent > 0)
        assertTrue(vm.uiState.value.userActivityLogs.size >= 4)

        val snapshot = vm.exportProgressSnapshot()
        val restored = NeedoraViewModel()
        restored.restoreSavedProgress(snapshot)
        assertEquals(setOf(guideId), restored.uiState.value.readGuideIds)
        assertEquals(setOf(catId), restored.uiState.value.reviewedCategoryIds)
        assertEquals(3, restored.uiState.value.quizResults[quiz.id]?.correctCount)
        assertEquals(snapshot.userActivityLogs.size, restored.uiState.value.userActivityLogs.size)

        restored.resetAllSavedProgress()
        assertEquals(0, restored.uiState.value.completedQuizzesCount)
        assertEquals(0, restored.uiState.value.completedLearningModulesCount)
        assertTrue(restored.uiState.value.userActivityLogs.isEmpty())
    }

    @Test
    fun updateProfileDetails_updatesSafetyIdFields() {
        val vm = NeedoraViewModel()
        vm.updateProfileDetails(
            name = "Asha Verma",
            phone = "+91 99887 76655",
            primaryAddress = "HSR Layout, Bengaluru",
            bloodGroup = "B+",
            emergencyContactName = "Rohan Verma",
            emergencyContactPhone = "+91 91234 56789"
        )
        val p = vm.uiState.value.profile
        assertEquals("Asha Verma", p.name)
        assertEquals("+91 99887 76655", p.phone)
        assertEquals("HSR Layout, Bengaluru", p.primaryAddress)
        assertEquals("B+", p.bloodGroup)
        assertEquals("Rohan Verma", p.emergencyContactName)
        assertEquals("+91 91234 56789", p.emergencyContactPhone)
    }

    @Test
    fun notifications_triggerOnRequestUpdatesAndSupportReadAllAndDelete() {
        val vm = NeedoraViewModel()
        val initialUnread = vm.uiState.value.unreadNotificationsCount
        assertTrue(initialUnread >= 1)

        val reminder = vm.sendPreparednessReminder()
        assertEquals(reminder.id, vm.uiState.value.activeBannerNotification?.id)
        assertEquals(initialUnread + 1, vm.uiState.value.unreadNotificationsCount)

        val createdReq = vm.submitReliefRequest(
            category = ReliefCategory.MEDICAL,
            title = "Oxygen cylinder request",
            location = "Indiranagar",
            notes = "Urgent backup"
        )
        assertTrue(vm.uiState.value.notifications.any { it.targetKey == "request:${createdReq.id}" })

        vm.markAllNotificationsRead()
        assertEquals(0, vm.uiState.value.unreadNotificationsCount)

        vm.deleteNotification(reminder.id)
        assertTrue(vm.uiState.value.notifications.none { it.id == reminder.id })
    }

    @Test
    fun restoreLocalData_restoresUserProfileRequestsNotificationsAndPreventsIdCollision() {
        val vm = NeedoraViewModel()
        val savedProfile = UserProfile(
            name = "Divya Rao",
            email = "divya@needora.app",
            phone = "+91 90000 11111",
            primaryAddress = "Jayanagar, Bengaluru",
            bloodGroup = "AB+",
            emergencyContactName = "Kiran Rao",
            emergencyContactPhone = "+91 90000 22222",
            memberSince = "Member since 2026"
        )
        val savedRequest = vm.submitReliefRequest(
            category = ReliefCategory.SHELTER,
            title = "Dry shelter needed",
            location = "Jayanagar 4th Block",
            notes = "Family of 3",
            peopleCount = 3
        ).copy(id = "REQ-3010")
        val savedNotification = AppNotification(
            id = "ntf_saved_1",
            type = NotificationType.REQUEST_UPDATE,
            title = "Saved alert",
            message = "Persisted message",
            timeLabel = "Yesterday",
            isRead = true
        )

        val restoredVm = NeedoraViewModel()
        restoredVm.restoreLocalData(
            LocalDataSnapshot(
                profile = savedProfile,
                requests = listOf(savedRequest),
                notifications = listOf(savedNotification)
            )
        )
        assertEquals("Divya Rao", restoredVm.uiState.value.profile.name)
        assertEquals("REQ-3010", restoredVm.uiState.value.requests.single().id)
        assertEquals("ntf_saved_1", restoredVm.uiState.value.notifications.single().id)

        // New request should advance past REQ-3010 without colliding
        val nextReq = restoredVm.submitReliefRequest(
            category = ReliefCategory.FOOD_WATER,
            title = "Water kit",
            location = "Jayanagar",
            notes = "10L needed"
        )
        assertEquals("REQ-3011", nextReq.id)
    }

    @Test
    fun edgeCases_missingLookupsAndEmptySearchReturnSafely() {
        val vm = NeedoraViewModel()
        assertEquals(null, vm.getAlertById("nonexistent"))
        assertEquals(null, vm.getShelterById("nonexistent"))
        assertEquals(null, vm.getRequestById("nonexistent"))
        assertEquals(null, vm.getDisasterCategoryById("nonexistent"))
        assertEquals(null, vm.getQuizById("nonexistent"))

        assertTrue(vm.filterDisasterCategories("   ").size == vm.uiState.value.disasterCategories.size)
        assertTrue(vm.filterReliefRequests("   ").size == vm.uiState.value.requests.size)
        assertTrue(vm.filterReliefRequests("zzzz_no_match").isEmpty())
    }
}
