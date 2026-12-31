package com.needora.app

import com.needora.app.model.BookingStatus
import com.needora.app.model.ExploreSortOption
import com.needora.app.ui.viewmodel.NeedoraViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class NeedoraViewModelTest {

    @Test
    fun filterByCategory_returnsMatchingServices() {
        val vm = NeedoraViewModel()
        vm.setCategoryFilter("cleaning")
        val filtered = vm.uiState.value.filteredServices
        assertTrue(filtered.isNotEmpty())
        assertTrue(filtered.all { it.categoryId == "cleaning" })
    }

    @Test
    fun sortByLowestPrice_ordersAscending() {
        val vm = NeedoraViewModel()
        vm.updateSortOption(ExploreSortOption.PRICE_LOW_TO_HIGH)
        val prices = vm.uiState.value.filteredServices.map { it.priceUsd }
        assertEquals(prices.sorted(), prices)
    }

    @Test
    fun toggleFavorite_addsAndRemovesServiceId() {
        val vm = NeedoraViewModel()
        val id = "srv_leak_fix"
        assertFalse(id in vm.uiState.value.favoriteServiceIds)
        vm.toggleFavorite(id)
        assertTrue(id in vm.uiState.value.favoriteServiceIds)
        vm.toggleFavorite(id)
        assertFalse(id in vm.uiState.value.favoriteServiceIds)
    }

    @Test
    fun createAndCancelBooking_updatesState() {
        val vm = NeedoraViewModel()
        val service = vm.getServiceById("srv_ac_service")
        assertNotNull(service)

        val initialCount = vm.uiState.value.bookings.size
        val created = vm.createBooking(service!!, "Tomorrow", "01:00 PM")
        assertEquals(initialCount + 1, vm.uiState.value.bookings.size)
        assertEquals(BookingStatus.UPCOMING, created.status)

        vm.cancelBooking(created.id)
        val updated = vm.uiState.value.bookings.first { it.id == created.id }
        assertEquals(BookingStatus.CANCELLED, updated.status)
    }
}
