package com.needora.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import com.needora.app.data.NeedoraRepository
import com.needora.app.model.AlertSeverity
import com.needora.app.model.ChecklistGroup
import com.needora.app.model.DisasterAlert
import com.needora.app.model.DisasterCategoryInfo
import com.needora.app.model.NeedoraUiState
import com.needora.app.model.PreparednessItem
import com.needora.app.model.ReliefCategory
import com.needora.app.model.ReliefRequest
import com.needora.app.model.RequestImportance
import com.needora.app.model.RequestStatus
import com.needora.app.model.RequestUrgency
import com.needora.app.model.ShelterFilter
import com.needora.app.model.ShelterLocation
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.util.concurrent.atomic.AtomicInteger

class NeedoraViewModel : ViewModel() {

    private val nextRequestNumber = AtomicInteger(2042)
    private val nextChecklistNumber = AtomicInteger(100)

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
            val updated = if (itemId in state.checkedPreparednessIds) {
                state.checkedPreparednessIds - itemId
            } else {
                state.checkedPreparednessIds + itemId
            }
            state.copy(checkedPreparednessIds = updated)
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
            importance = importance
        )
        _uiState.update { state ->
            state.copy(
                requests = listOf(request) + state.requests,
                lastRequestId = request.id
            )
        }
        return request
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
                        request.copy(urgency = urgency, importance = importance)
                    } else {
                        request
                    }
                }
            )
        }
    }

    fun updateRequestStatus(requestId: String, status: RequestStatus) {
        _uiState.update { state ->
            state.copy(
                requests = state.requests.map { request ->
                    if (request.id == requestId) request.copy(status = status)
                    else request
                }
            )
        }
    }

    fun markRequestResolved(requestId: String) {
        _uiState.update { state ->
            state.copy(
                requests = state.requests.map { request ->
                    if (request.id == requestId) request.copy(status = RequestStatus.RESOLVED)
                    else request
                }
            )
        }
    }

    fun dismissLastRequestBanner() {
        _uiState.update { it.copy(lastRequestId = null) }
    }

    fun toggleDarkTheme() {
        _uiState.update { it.copy(isDarkTheme = !it.isDarkTheme) }
    }

    fun applyAuthenticatedUser(name: String, email: String, phone: String, memberSince: String) {
        _uiState.update { state ->
            state.copy(
                profile = state.profile.copy(
                    name = name,
                    email = email,
                    phone = phone,
                    memberSince = memberSince
                )
            )
        }
    }
}
