package com.needora.app.data

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AcUnit
import androidx.compose.material.icons.rounded.CleaningServices
import androidx.compose.material.icons.rounded.ElectricalServices
import androidx.compose.material.icons.rounded.FormatPaint
import androidx.compose.material.icons.rounded.LocalLaundryService
import androidx.compose.material.icons.rounded.PestControl
import androidx.compose.material.icons.rounded.Plumbing
import androidx.compose.material.icons.rounded.ShoppingBasket
import androidx.compose.ui.graphics.Color
import com.needora.app.model.Booking
import com.needora.app.model.BookingStatus
import com.needora.app.model.ServiceCategory
import com.needora.app.model.ServiceItem

object NeedoraRepository {

    val categories: List<ServiceCategory> = listOf(
        ServiceCategory("cleaning", "Cleaning", Icons.Rounded.CleaningServices, Color(0xFF0F766E)),
        ServiceCategory("plumbing", "Plumbing", Icons.Rounded.Plumbing, Color(0xFF2563EB)),
        ServiceCategory("electrical", "Electrical", Icons.Rounded.ElectricalServices, Color(0xFFD97706)),
        ServiceCategory("ac_repair", "AC & Cooling", Icons.Rounded.AcUnit, Color(0xFF0891B2)),
        ServiceCategory("painting", "Painting", Icons.Rounded.FormatPaint, Color(0xFF7C3AED)),
        ServiceCategory("laundry", "Laundry", Icons.Rounded.LocalLaundryService, Color(0xFFDB2777)),
        ServiceCategory("grocery", "Essentials", Icons.Rounded.ShoppingBasket, Color(0xFF16A34A)),
        ServiceCategory("pest", "Pest Control", Icons.Rounded.PestControl, Color(0xFFDC2626))
    )

    val services: List<ServiceItem> = listOf(
        ServiceItem(
            id = "srv_deep_clean",
            categoryId = "cleaning",
            title = "Full Home Deep Cleaning",
            providerName = "SparkNest Pros",
            rating = 4.9,
            reviewCount = 412,
            priceUsd = 69,
            durationMinutes = 180,
            distanceKm = 1.4,
            summary = "Eco-safe deep scrub covering kitchen grease, bathrooms, floors, windows, and high-touch surfaces.",
            includedItems = listOf(
                "2 verified cleaning specialists",
                "Non-toxic supplies & HEPA vacuum",
                "Kitchen & bathroom sanitization",
                "48-hour satisfaction guarantee"
            ),
            availableSlots = listOf("09:00 AM", "11:30 AM", "02:00 PM", "04:30 PM"),
            isFeatured = true,
            badgeText = "Most Booked"
        ),
        ServiceItem(
            id = "srv_leak_fix",
            categoryId = "plumbing",
            title = "Express Leak & Pipe Repair",
            providerName = "FlowRight Plumbing",
            rating = 4.8,
            reviewCount = 268,
            priceUsd = 39,
            durationMinutes = 60,
            distanceKm = 0.9,
            summary = "Rapid diagnosis and repair for leaking faucets, traps, under-sink joints, and slow drains.",
            includedItems = listOf(
                "Licensed plumbing technician",
                "Pressure & leak-point inspection",
                "Sealant & minor washer replacement",
                "30-day workmanship warranty"
            ),
            availableSlots = listOf("10:00 AM", "12:00 PM", "03:00 PM", "05:30 PM"),
            isFeatured = true,
            badgeText = "Fast Arrival"
        ),
        ServiceItem(
            id = "srv_ac_service",
            categoryId = "ac_repair",
            title = "Split AC Foam-Jet Tune-Up",
            providerName = "BreezeCare HVAC",
            rating = 4.9,
            reviewCount = 329,
            priceUsd = 45,
            durationMinutes = 75,
            distanceKm = 2.1,
            summary = "Foam-jet coil wash, drain flush, thermostat check, and airflow optimization to cut cooling bills.",
            includedItems = listOf(
                "Indoor & outdoor unit jet wash",
                "Filter deep clean & drain unclog",
                "Refrigerant pressure check",
                "Post-service cooling verification"
            ),
            availableSlots = listOf("09:30 AM", "01:00 PM", "03:30 PM"),
            isFeatured = true,
            badgeText = "Top Rated"
        ),
        ServiceItem(
            id = "srv_electrical_check",
            categoryId = "electrical",
            title = "Smart Switch & Wiring Fix",
            providerName = "VoltGuard Electric",
            rating = 4.7,
            reviewCount = 194,
            priceUsd = 35,
            durationMinutes = 60,
            distanceKm = 1.8,
            summary = "Safe installation and troubleshooting for outlets, ceiling fans, smart switches, and breakers.",
            includedItems = listOf(
                "Certified electrician visit",
                "Circuit safety & grounding check",
                "Up to 2 switch/fixture installs",
                "Insulated wiring cleanup"
            ),
            availableSlots = listOf("10:30 AM", "01:30 PM", "04:00 PM", "06:00 PM")
        ),
        ServiceItem(
            id = "srv_wash_fold",
            categoryId = "laundry",
            title = "Express Wash, Steam & Fold",
            providerName = "CrispFold Studio",
            rating = 4.8,
            reviewCount = 521,
            priceUsd = 22,
            durationMinutes = 45,
            distanceKm = 1.1,
            summary = "Doorstep pickup and 24-hour turnaround with gentle detergent, steam finishing, and crisp folding.",
            includedItems = listOf(
                "Doorstep pickup & delivery",
                "Fabric-sorted gentle wash",
                "Steam press for collared wear",
                "Moisture-safe garment packing"
            ),
            availableSlots = listOf("08:30 AM", "11:00 AM", "02:30 PM", "06:30 PM"),
            badgeText = "Same Day"
        ),
        ServiceItem(
            id = "srv_accent_wall",
            categoryId = "painting",
            title = "Room Refresh & Accent Wall",
            providerName = "HueCraft Painters",
            rating = 4.6,
            reviewCount = 118,
            priceUsd = 89,
            durationMinutes = 240,
            distanceKm = 3.2,
            summary = "Low-VOC matte or eggshell repainting with full furniture masking, edge prep, and spotless cleanup.",
            includedItems = listOf(
                "Drop cloths & tape masking",
                "Minor crack & putty touch-up",
                "Two smooth finish coats",
                "Zero-mess room reset"
            ),
            availableSlots = listOf("09:00 AM", "12:30 PM")
        ),
        ServiceItem(
            id = "srv_essentials_box",
            categoryId = "grocery",
            title = "Fresh Essentials Restock",
            providerName = "Needora Market",
            rating = 4.8,
            reviewCount = 684,
            priceUsd = 29,
            durationMinutes = 35,
            distanceKm = 0.7,
            summary = "Curated household essentials, pantry staples, and fresh produce delivered straight to your door.",
            includedItems = listOf(
                "Hand-picked daily fresh goods",
                "Temperature-safe insulated bag",
                "Contactless doorstep drop-off",
                "Instant item substitution chat"
            ),
            availableSlots = listOf("08:00 AM", "10:00 AM", "01:00 PM", "05:00 PM"),
            isFeatured = true,
            badgeText = "35 min"
        ),
        ServiceItem(
            id = "srv_pest_shield",
            categoryId = "pest",
            title = "Odorless Home Pest Shield",
            providerName = "SafeHome Guard",
            rating = 4.7,
            reviewCount = 157,
            priceUsd = 54,
            durationMinutes = 90,
            distanceKm = 2.6,
            summary = "Pet-safe, odorless gel and barrier treatment targeting kitchens, drains, baseboards, and entry points.",
            includedItems = listOf(
                "Family & pet-safe treatment",
                "Kitchen gel & drain barrier",
                "Full entry-point inspection",
                "90-day complimentary follow-up"
            ),
            availableSlots = listOf("10:00 AM", "02:00 PM", "04:30 PM")
        )
    )

    val initialBookings: List<Booking> = listOf(
        Booking(
            id = "bk_1001",
            serviceId = "srv_deep_clean",
            serviceTitle = "Full Home Deep Cleaning",
            providerName = "SparkNest Pros",
            dateLabel = "Tomorrow, Jan 1",
            timeSlot = "11:30 AM",
            address = "42 Residency Road, Bengaluru",
            totalUsd = 69,
            status = BookingStatus.UPCOMING
        ),
        Booking(
            id = "bk_1002",
            serviceId = "srv_wash_fold",
            serviceTitle = "Express Wash, Steam & Fold",
            providerName = "CrispFold Studio",
            dateLabel = "Dec 24",
            timeSlot = "02:30 PM",
            address = "42 Residency Road, Bengaluru",
            totalUsd = 22,
            status = BookingStatus.COMPLETED
        )
    )

    val availableDateLabels: List<String> = listOf(
        "Today",
        "Tomorrow",
        "Sat, Jan 2",
        "Sun, Jan 3"
    )
}
