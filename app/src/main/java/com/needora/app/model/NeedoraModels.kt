package com.needora.app.model

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector

data class ServiceCategory(
    val id: String,
    val name: String,
    val icon: ImageVector,
    val accentColor: Color
)

data class ServiceItem(
    val id: String,
    val categoryId: String,
    val title: String,
    val providerName: String,
    val rating: Double,
    val reviewCount: Int,
    val priceUsd: Int,
    val durationMinutes: Int,
    val distanceKm: Double,
    val summary: String,
    val includedItems: List<String>,
    val availableSlots: List<String>,
    val isFeatured: Boolean = false,
    val badgeText: String? = null
)

enum class BookingStatus(val label: String) {
    UPCOMING("Upcoming"),
    COMPLETED("Completed"),
    CANCELLED("Cancelled")
}

data class Booking(
    val id: String,
    val serviceId: String,
    val serviceTitle: String,
    val providerName: String,
    val dateLabel: String,
    val timeSlot: String,
    val address: String,
    val totalUsd: Int,
    val status: BookingStatus
)

data class UserProfile(
    val name: String,
    val email: String,
    val phone: String,
    val primaryAddress: String,
    val memberSince: String
)

enum class ExploreSortOption(val label: String) {
    RECOMMENDED("Recommended"),
    TOP_RATED("Top Rated"),
    PRICE_LOW_TO_HIGH("Lowest Price"),
    NEAREST("Nearest")
}

data class NeedoraUiState(
    val categories: List<ServiceCategory> = emptyList(),
    val services: List<ServiceItem> = emptyList(),
    val bookings: List<Booking> = emptyList(),
    val favoriteServiceIds: Set<String> = emptySet(),
    val selectedCategoryId: String? = null,
    val searchQuery: String = "",
    val sortOption: ExploreSortOption = ExploreSortOption.RECOMMENDED,
    val profile: UserProfile = UserProfile(
        name = "Sanjana Nair",
        email = "sanjana@needora.app",
        phone = "+91 98765 43210",
        primaryAddress = "42 Residency Road, Bengaluru",
        memberSince = "Member since 2026"
    ),
    val isDarkTheme: Boolean = false,
    val lastBookedId: String? = null
) {
    val upcomingBookingsCount: Int
        get() = bookings.count { it.status == BookingStatus.UPCOMING }

    val filteredServices: List<ServiceItem>
        get() {
            val normalizedQuery = searchQuery.trim().lowercase()
            val matching = services.filter { service ->
                val matchesCategory = selectedCategoryId == null || service.categoryId == selectedCategoryId
                val matchesQuery = normalizedQuery.isEmpty() ||
                    service.title.lowercase().contains(normalizedQuery) ||
                    service.providerName.lowercase().contains(normalizedQuery) ||
                    service.summary.lowercase().contains(normalizedQuery)
                matchesCategory && matchesQuery
            }
            return when (sortOption) {
                ExploreSortOption.RECOMMENDED -> matching.sortedByDescending { it.isFeatured }
                ExploreSortOption.TOP_RATED -> matching.sortedByDescending { it.rating }
                ExploreSortOption.PRICE_LOW_TO_HIGH -> matching.sortedBy { it.priceUsd }
                ExploreSortOption.NEAREST -> matching.sortedBy { it.distanceKm }
            }
        }
}
