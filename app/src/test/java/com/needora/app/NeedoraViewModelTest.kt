package com.needora.app

import com.needora.app.model.AlertSeverity
import com.needora.app.model.ChecklistGroup
import com.needora.app.model.PriorityTier
import com.needora.app.model.ReliefCategory
import com.needora.app.model.RequestImportance
import com.needora.app.model.RequestStatus
import com.needora.app.model.RequestUrgency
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
    fun reliefPrioritization_ranksByUrgencyAndImportanceAndAllowsUpdates() {
        val vm = NeedoraViewModel()
        val low = vm.submitReliefRequest(
            category = ReliefCategory.FOOD_WATER,
            title = "Water refill",
            location = "Block C",
            notes = "Routine supply",
            peopleCount = 1,
            urgency = RequestUrgency.STANDARD,
            importance = RequestImportance.SUPPORT
        )
        val high = vm.submitReliefRequest(
            category = ReliefCategory.RESCUE,
            title = "Flood rescue needed",
            location = "Riverbank",
            notes = "Trapped indoors",
            peopleCount = 4,
            urgency = RequestUrgency.CRITICAL,
            importance = RequestImportance.LIFE_SAFETY
        )
        assertEquals(PriorityTier.P3, low.priorityTier)
        assertEquals(PriorityTier.P1, high.priorityTier)
        assertTrue(high.priorityScore > low.priorityScore)

        vm.updateRequestPriority(low.id, RequestUrgency.CRITICAL, RequestImportance.LIFE_SAFETY)
        val promoted = vm.uiState.value.requests.first { it.id == low.id }
        assertEquals(PriorityTier.P1, promoted.priorityTier)
    }
}
