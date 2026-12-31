package com.needora.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import com.needora.app.data.NeedoraRepository
import com.needora.app.model.Booking
import com.needora.app.model.BookingStatus
import com.needora.app.model.ExploreSortOption
import com.needora.app.model.NeedoraUiState
import com.needora.app.model.ServiceItem
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.util.concurrent.atomic.AtomicInteger

class NeedoraViewModel : ViewModel() {

    private val nextBookingNumber = AtomicInteger(1003)

    private val _uiState = MutableStateFlow(
        NeedoraUiState(
            categories = NeedoraRepository.categories,
            services = NeedoraRepository.services,
            bookings = NeedoraRepository.initialBookings,
            favoriteServiceIds = setOf("srv_deep_clean", "srv_ac_service")
        )
    )
    val uiState: StateFlow<NeedoraUiState> = _uiState.asStateFlow()

    fun getServiceById(serviceId: String): ServiceItem? {
        return _uiState.value.services.find { it.id == serviceId }
    }

    fun selectCategory(categoryId: String?) {
        _uiState.update { state ->
            val next = if (state.selectedCategoryId == categoryId) null else categoryId
            state.copy(selectedCategoryId = next)
        }
    }

    fun setCategoryFilter(categoryId: String?) {
        _uiState.update { it.copy(selectedCategoryId = categoryId) }
    }

    fun updateSearchQuery(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }

    fun updateSortOption(option: ExploreSortOption) {
        _uiState.update { it.copy(sortOption = option) }
    }

    fun toggleFavorite(serviceId: String) {
        _uiState.update { state ->
            val updated = if (serviceId in state.favoriteServiceIds) {
                state.favoriteServiceIds - serviceId
            } else {
                state.favoriteServiceIds + serviceId
            }
            state.copy(favoriteServiceIds = updated)
        }
    }

    fun createBooking(
        service: ServiceItem,
        dateLabel: String,
        timeSlot: String
    ): Booking {
        val booking = Booking(
            id = "bk_${nextBookingNumber.getAndIncrement()}",
            serviceId = service.id,
            serviceTitle = service.title,
            providerName = service.providerName,
            dateLabel = dateLabel,
            timeSlot = timeSlot,
            address = _uiState.value.profile.primaryAddress,
            totalUsd = service.priceUsd,
            status = BookingStatus.UPCOMING
        )
        _uiState.update { state ->
            state.copy(
                bookings = listOf(booking) + state.bookings,
                lastBookedId = booking.id
            )
        }
        return booking
    }

    fun cancelBooking(bookingId: String) {
        _uiState.update { state ->
            state.copy(
                bookings = state.bookings.map { booking ->
                    if (booking.id == bookingId) {
                        booking.copy(status = BookingStatus.CANCELLED)
                    } else {
                        booking
                    }
                }
            )
        }
    }

    fun rebookService(booking: Booking): Booking? {
        val service = getServiceById(booking.serviceId) ?: return null
        return createBooking(
            service = service,
            dateLabel = "Tomorrow",
            timeSlot = service.availableSlots.firstOrNull() ?: "10:00 AM"
        )
    }

    fun toggleDarkTheme() {
        _uiState.update { it.copy(isDarkTheme = !it.isDarkTheme) }
    }

    fun clearLastBookedBanner() {
        _uiState.update { it.copy(lastBookedId = null) }
    }
}
