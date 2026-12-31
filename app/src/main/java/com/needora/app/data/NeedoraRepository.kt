package com.needora.app.data

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.Air
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.ElectricBolt
import androidx.compose.material.icons.rounded.Flood
import androidx.compose.material.icons.rounded.HealthAndSafety
import androidx.compose.material.icons.rounded.HomeWork
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.LocalHospital
import androidx.compose.material.icons.rounded.MedicalServices
import androidx.compose.material.icons.rounded.NightShelter
import androidx.compose.material.icons.rounded.Sos
import androidx.compose.material.icons.rounded.Terrain
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.ui.graphics.Color
import com.needora.app.model.AlertSeverity
import com.needora.app.model.AppNotification
import com.needora.app.model.ChecklistGroup
import com.needora.app.model.DisasterAlert
import com.needora.app.model.DisasterCategoryInfo
import com.needora.app.model.DisasterQuiz
import com.needora.app.model.EmergencyContact
import com.needora.app.model.NotificationType
import com.needora.app.model.PreparednessActivity
import com.needora.app.model.PreparednessItem
import com.needora.app.model.PreparednessResource
import com.needora.app.model.QuickActionCategory
import com.needora.app.model.QuizQuestion
import com.needora.app.model.ReliefCategory
import com.needora.app.model.ReliefRequest
import com.needora.app.model.RequestImportance
import com.needora.app.model.RequestStatus
import com.needora.app.model.RequestUrgency
import com.needora.app.model.ShelterLocation
import com.needora.app.model.ShelterStatus
import com.needora.app.model.StatusUpdateEvent

object NeedoraRepository {

    val quickActions: List<QuickActionCategory> = listOf(
        QuickActionCategory("sos", "SOS Help", Icons.Rounded.Sos, Color(0xFFDC2626)),
        QuickActionCategory("shelters", "Shelters", Icons.Rounded.NightShelter, Color(0xFF1565C0)),
        QuickActionCategory("alerts", "Alerts", Icons.Rounded.Campaign, Color(0xFFD97706)),
        QuickActionCategory("medical", "Medical", Icons.Rounded.LocalHospital, Color(0xFF0284C7)),
        QuickActionCategory("water", "Supplies", Icons.Rounded.WaterDrop, Color(0xFF0EA5E9)),
        QuickActionCategory("power", "Power", Icons.Rounded.ElectricBolt, Color(0xFF2563EB)),
        QuickActionCategory("firstaid", "Safety", Icons.Rounded.HealthAndSafety, Color(0xFF16A34A)),
        QuickActionCategory("guides", "Checklist", Icons.AutoMirrored.Rounded.MenuBook, Color(0xFF1E40AF))
    )

    val alerts: List<DisasterAlert> = listOf(
        DisasterAlert(
            id = "al_flood_01",
            title = "Flash Flood Warning",
            area = "East Valley & Riverbank Ward",
            severity = AlertSeverity.CRITICAL,
            category = "Flood",
            issuedAgo = "12 min ago",
            distanceKm = 2.4,
            summary = "Heavy upstream rainfall has pushed river levels above the caution mark. Low-lying streets may experience rapid waterlogging over the next 4 hours.",
            actionSteps = listOf(
                "Move immediately to higher ground or the nearest verified shelter.",
                "Avoid walking or driving through moving water.",
                "Keep phones charged and turn off main power if water enters your home.",
                "Monitor official updates every 30 minutes."
            ),
            source = "City Disaster Response Authority"
        ),
        DisasterAlert(
            id = "al_storm_02",
            title = "Severe Thunderstorm Watch",
            area = "Central Metro & Indiranagar",
            severity = AlertSeverity.WARNING,
            category = "Weather",
            issuedAgo = "38 min ago",
            distanceKm = 0.8,
            summary = "Strong gusty winds (55–70 km/h) and frequent lightning expected tonight. Possible tree-fall and brief power interruptions.",
            actionSteps = listOf(
                "Secure loose balcony items, signage, and outdoor furniture.",
                "Stay indoors away from windows and skylights.",
                "Unplug sensitive electronics during peak lightning.",
                "Charge backup lights and portable power banks."
            ),
            source = "Meteorological Center"
        ),
        DisasterAlert(
            id = "al_power_03",
            title = "Scheduled Grid Stabilization",
            area = "Sector 4 & Lakefront Block",
            severity = AlertSeverity.ADVISORY,
            category = "Power",
            issuedAgo = "1 hr ago",
            distanceKm = 3.1,
            summary = "Emergency crews are reinforcing flooded feeder lines. Temporary 45-minute outages may occur while repairs conclude.",
            actionSteps = listOf(
                "Keep emergency flashlights accessible.",
                "Avoid using elevators during active repair windows.",
                "Store drinking water in clean covered containers."
            ),
            source = "Utility Emergency Desk"
        ),
        DisasterAlert(
            id = "al_route_04",
            title = "West Bridge Traffic Cleared",
            area = "West Ring Expressway",
            severity = AlertSeverity.SAFE,
            category = "Roads",
            issuedAgo = "2 hrs ago",
            distanceKm = 5.6,
            summary = "Drainage crews have cleared debris from West Bridge. Both lanes are open for relief vehicles and civilian transit.",
            actionSteps = listOf(
                "Drive cautiously on damp road surfaces.",
                "Yield immediately to ambulances and relief convoys."
            ),
            source = "Traffic Control Command"
        )
    )

    val shelters: List<ShelterLocation> = listOf(
        ShelterLocation(
            id = "sh_civic_01",
            name = "BlueGate Civic Relief Center",
            address = "18 MG Road, Central Ward",
            distanceKm = 1.2,
            capacity = 240,
            occupied = 152,
            status = ShelterStatus.OPEN,
            facilities = listOf("Medical Aid", "Food & Water", "Family Safe", "Power Backup"),
            contactPhone = "+91 80 2233 4410",
            openHours = "Open 24/7"
        ),
        ShelterLocation(
            id = "sh_school_02",
            name = "St. Joseph Community Hall",
            address = "44 Residency Cross, East Zone",
            distanceKm = 2.0,
            capacity = 180,
            occupied = 158,
            status = ShelterStatus.LIMITED,
            facilities = listOf("Food & Water", "Family Safe", "Blankets", "Charging Hub"),
            contactPhone = "+91 80 2244 8890",
            openHours = "Open 24/7"
        ),
        ShelterLocation(
            id = "sh_arena_03",
            name = "Metro Indoor Sports Arena",
            address = "90 Airport Link Road, North",
            distanceKm = 3.5,
            capacity = 500,
            occupied = 215,
            status = ShelterStatus.OPEN,
            facilities = listOf("Medical Aid", "Food & Water", "Pet Friendly", "Power Backup"),
            contactPhone = "+91 80 2299 1020",
            openHours = "Open 24/7"
        ),
        ShelterLocation(
            id = "sh_health_04",
            name = "CarePoint Relief Clinic",
            address = "12 Lakeview Avenue, South",
            distanceKm = 1.8,
            capacity = 90,
            occupied = 90,
            status = ShelterStatus.FULL,
            facilities = listOf("Medical Aid", "Oxygen Support", "Ambulance Bay"),
            contactPhone = "+91 80 2211 7744",
            openHours = "Triage only"
        )
    )

    val initialRequests: List<ReliefRequest> = listOf(
        ReliefRequest(
            id = "REQ-2045",
            category = ReliefCategory.RESCUE,
            title = "Elderly couple stranded on ground floor",
            location = "East Valley, Riverbank Lane 2",
            notes = "Water rising near doorway; boat or high-clearance rescue needed.",
            submittedAgo = "6 min ago",
            peopleCount = 2,
            status = RequestStatus.IN_REVIEW,
            requesterName = "Arjun Menon",
            contactPhone = "+91 98451 22019",
            urgency = RequestUrgency.CRITICAL,
            importance = RequestImportance.LIFE_SAFETY,
            lastUpdatedLabel = "2 min ago",
            statusHistory = listOf(
                StatusUpdateEvent(RequestStatus.IN_REVIEW, "Assigned to Flood Rescue Desk (Critical)", "2 min ago"),
                StatusUpdateEvent(RequestStatus.ACTIVE, "Request submitted via Needora SOS", "6 min ago")
            )
        ),
        ReliefRequest(
            id = "REQ-2043",
            category = ReliefCategory.MEDICAL,
            title = "Urgent insulin & bandage restock",
            location = "Indiranagar, 12th Main",
            notes = "Diabetic patient needs cold-packed insulin and wound dressing.",
            submittedAgo = "14 min ago",
            peopleCount = 1,
            status = RequestStatus.ACTIVE,
            requesterName = "Meera Krishnan",
            contactPhone = "+91 99001 44582",
            urgency = RequestUrgency.HIGH,
            importance = RequestImportance.ESSENTIAL
        ),
        ReliefRequest(
            id = "REQ-2041",
            category = ReliefCategory.FOOD_WATER,
            title = "Clean drinking water kit",
            location = "Indiranagar, Block B",
            notes = "Family of 4 requesting 15L water & dry rations.",
            submittedAgo = "25 min ago",
            peopleCount = 4,
            status = RequestStatus.DISPATCHED,
            requesterName = "Sanjana Nair",
            contactPhone = "+91 98765 43210",
            urgency = RequestUrgency.MEDIUM,
            importance = RequestImportance.IMPORTANT,
            lastUpdatedLabel = "8 min ago",
            statusHistory = listOf(
                StatusUpdateEvent(RequestStatus.DISPATCHED, "Volunteer van #14 en route with 15L kit", "8 min ago"),
                StatusUpdateEvent(RequestStatus.IN_REVIEW, "Verified quantity for 4 residents", "17 min ago"),
                StatusUpdateEvent(RequestStatus.ACTIVE, "Request submitted via Needora", "25 min ago")
            )
        ),
        ReliefRequest(
            id = "REQ-2039",
            category = ReliefCategory.SHELTER,
            title = "Temporary overnight shelter beds",
            location = "Koramangala 4th Block",
            notes = "Family with two young children seeking dry verified shelter.",
            submittedAgo = "42 min ago",
            peopleCount = 4,
            status = RequestStatus.ACTIVE,
            requesterName = "Priya Shetty",
            contactPhone = "+91 97412 88310",
            urgency = RequestUrgency.HIGH,
            importance = RequestImportance.IMPORTANT
        ),
        ReliefRequest(
            id = "REQ-2034",
            category = ReliefCategory.POWER,
            title = "Downed streetlight near gate",
            location = "100ft Road, Lane 4",
            notes = "Reported to municipal electrical response desk.",
            submittedAgo = "Yesterday",
            peopleCount = 1,
            status = RequestStatus.RESOLVED,
            requesterName = "Vikram Rao",
            contactPhone = "+91 98860 33104",
            urgency = RequestUrgency.LOW,
            importance = RequestImportance.SUPPORT
        ),
        ReliefRequest(
            id = "REQ-2031",
            category = ReliefCategory.FOOD_WATER,
            title = "Extra batteries & dry snacks",
            location = "Ulsoor Lakeview Road",
            notes = "Non-urgent request for backup radio batteries.",
            submittedAgo = "2 hrs ago",
            peopleCount = 2,
            status = RequestStatus.ACTIVE,
            requesterName = "Karan Patel",
            contactPhone = "+91 96112 77890",
            urgency = RequestUrgency.LOW,
            importance = RequestImportance.SUPPORT
        )
    )

    val emergencyContacts: List<EmergencyContact> = listOf(
        EmergencyContact("ec_112", "National Emergency", "Police, Fire & Ambulance", "112"),
        EmergencyContact("ec_108", "Medical Ambulance", "24/7 Emergency Response", "108"),
        EmergencyContact("ec_1077", "Disaster Helpline", "District Control Room", "1077"),
        EmergencyContact("ec_101", "Fire & Rescue", "Search, Rescue & Fire", "101")
    )

    val preparednessItems: List<PreparednessItem> = listOf(
        PreparednessItem("pp_water", "3 days of drinking water", "At least 3 liters per person each day", ChecklistGroup.ESSENTIALS),
        PreparednessItem("pp_food", "Non-perishable dry rations", "Ready-to-eat meals and baby/pet food", ChecklistGroup.ESSENTIALS),
        PreparednessItem("pp_kit", "First-aid kit & bandages", "Antiseptic, gauze, tape, and scissors", ChecklistGroup.MEDICAL),
        PreparednessItem("pp_meds", "7-day prescription meds", "Essential family medicines + ORS packets", ChecklistGroup.MEDICAL),
        PreparednessItem("pp_docs", "Waterproof document pouch", "ID cards, medical info, and insurance copies", ChecklistGroup.DOCUMENTS),
        PreparednessItem("pp_plan", "Family meet-up point", "Confirmed safe spot and backup contact number", ChecklistGroup.DOCUMENTS),
        PreparednessItem("pp_power", "Flashlight & power bank", "Fully charged with spare batteries", ChecklistGroup.GEAR),
        PreparednessItem("pp_whistle", "Emergency whistle & radio", "Signal for help & hear offline broadcasts", ChecklistGroup.GEAR)
    )

    val preparednessResources: List<PreparednessResource> = listOf(
        PreparednessResource(
            id = "res_flood",
            title = "Flood Prevention & Evacuation",
            category = "Flood Safety",
            readTime = "3 min",
            summary = "Simple steps to protect your home and move safely when water levels rise.",
            preventionTips = listOf(
                "Keep street drains and roof gutters clear before heavy rains.",
                "Store important papers, meds, and chargers in a waterproof bag."
            ),
            steps = listOf(
                "Move to higher floors or the nearest verified relief shelter early.",
                "Never walk, swim, or drive through moving floodwater.",
                "Switch off the main power breaker if water enters your home.",
                "Boil or purify drinking water until authorities give the all-clear."
            ),
            illustrationKey = "flood",
            icon = Icons.Rounded.Flood,
            accentColor = Color(0xFF0284C7)
        ),
        PreparednessResource(
            id = "res_quake",
            title = "Earthquake Drop, Cover & Hold",
            category = "Tremor Guide",
            readTime = "2 min",
            summary = "Easy, life-saving habits to practice before and during sudden shaking.",
            preventionTips = listOf(
                "Anchor tall shelves, TVs, and water heaters securely to walls.",
                "Keep a pair of sturdy shoes and a torch beside every bed."
            ),
            steps = listOf(
                "DROP down on your hands and knees before shaking pushes you.",
                "COVER your head and neck under a sturdy table away from glass.",
                "HOLD ON until shaking stops completely, then use stairs to exit."
            ),
            illustrationKey = "earthquake",
            icon = Icons.Rounded.HomeWork,
            accentColor = Color(0xFF1565C0)
        ),
        PreparednessResource(
            id = "res_cyclone",
            title = "Cyclone & High-Wind Safety",
            category = "Weather",
            readTime = "3 min",
            summary = "Prepare doors, water, and shelter ahead of strong winds and coastal storms.",
            preventionTips = listOf(
                "Trim weak tree branches and tie down loose balcony items.",
                "Charge phones, power banks, and fill clean drinking water drums."
            ),
            steps = listOf(
                "Stay indoors away from windows and glass doors during gusts.",
                "Evacuate early if officials announce a storm surge warning.",
                "Do not step outside during the brief calm 'eye' of the storm."
            ),
            illustrationKey = "cyclone",
            icon = Icons.Rounded.Air,
            accentColor = Color(0xFF0891B2)
        ),
        PreparednessResource(
            id = "res_fire",
            title = "Home Fire Prevention & Exit",
            category = "Fire Safety",
            readTime = "3 min",
            summary = "Prevent electrical fires and escape toxic smoke quickly and calmly.",
            preventionTips = listOf(
                "Test smoke alarms monthly and avoid overloading power strips.",
                "Keep a working extinguisher and clear hallway exits at home."
            ),
            steps = listOf(
                "Alert everyone and head immediately for the nearest safe exit.",
                "Crawl low under smoke where the air stays cooler and cleaner.",
                "Touch closed doors lightly first; use another route if hot.",
                "Call 101 only after reaching a safe outdoor spot."
            ),
            illustrationKey = "fire",
            icon = Icons.Rounded.LocalFireDepartment,
            accentColor = Color(0xFFDC2626)
        ),
        PreparednessResource(
            id = "res_landslide",
            title = "Landslide Warning & Escape",
            category = "Terrain Safety",
            readTime = "2 min",
            summary = "Spot slope warning signs early and move quickly out of debris paths.",
            preventionTips = listOf(
                "Check walls and hillsides for new cracks after long rainfall.",
                "Keep drainage channels on sloped land free from blockages."
            ),
            steps = listOf(
                "Move sideways or uphill, away from the flowing path of mud/rocks.",
                "Warn nearby homes downhill by phone or whistle right away.",
                "Stay away from the slide zone until engineers inspect it."
            ),
            illustrationKey = "landslide",
            icon = Icons.Rounded.Terrain,
            accentColor = Color(0xFFD97706)
        ),
        PreparednessResource(
            id = "res_firstaid",
            title = "First-Aid & Outage Basics",
            category = "Medical",
            readTime = "4 min",
            summary = "Simple emergency care and safe lighting while waiting for responders.",
            preventionTips = listOf(
                "Check bandages, antiseptic, and prescription expiry every 3 months.",
                "Keep LED flashlights ready instead of open-flame candles."
            ),
            steps = listOf(
                "Ensure the area is safe before helping an injured person.",
                "Press a clean cloth firmly on bleeding cuts to slow blood loss.",
                "Unplug sensitive appliances during storm power outages.",
                "Call 108 or 112 and share clear nearby landmarks."
            ),
            illustrationKey = "firstaid",
            icon = Icons.Rounded.MedicalServices,
            accentColor = Color(0xFF1565C0)
        )
    )

    val disasterCategories: List<DisasterCategoryInfo> = listOf(
        DisasterCategoryInfo(
            id = "cat_flood",
            name = "Flood",
            tagline = "Rising water & flash flood safety",
            riskBadge = "High Risk",
            overview = "Floods occur rapidly during intense rainfall, dam releases, or blocked drainage. Early movement to higher ground saves lives.",
            warningSigns = listOf(
                "Continuous heavy rainfall or upstream storm warnings",
                "Rapidly rising streams, drains, or muddy water pooling on streets",
                "Official flash flood watches from local disaster authorities"
            ),
            duringSteps = listOf(
                "Move immediately to higher floors or verified safe shelters.",
                "Never walk, swim, or drive through moving floodwater.",
                "Switch off main electricity and gas valves if water enters indoors.",
                "Keep emergency kits, IDs, and phones inside waterproof pouches."
            ),
            afterSteps = listOf(
                "Avoid standing water that may hide live wires or sharp debris.",
                "Boil or purify drinking water until municipal supply is cleared.",
                "Document structural damage and disinfect wet surfaces."
            ),
            essentials = listOf("Waterproof pouch", "Drinking water", "Flashlight", "Rubber boots", "Power bank"),
            helpline = "1077",
            illustrationKey = "flood",
            icon = Icons.Rounded.Flood,
            accentColor = Color(0xFF0284C7)
        ),
        DisasterCategoryInfo(
            id = "cat_earthquake",
            name = "Earthquake",
            tagline = "Drop, cover & hold on protocol",
            riskBadge = "Sudden Event",
            overview = "Earthquakes strike without warning. Knowing how to protect your head and avoid falling debris is the safest response.",
            warningSigns = listOf(
                "Sudden ground shaking, rumbling, or swaying fixtures",
                "Rattling windows, doors, and unstable shelves",
                "Aftershocks may follow the main tremor within minutes or hours"
            ),
            duringSteps = listOf(
                "DROP onto your hands and knees immediately.",
                "COVER your head and neck under a sturdy table away from glass.",
                "HOLD ON until all shaking stops completely.",
                "Do not use elevators; evacuate via stairs if structural cracks appear."
            ),
            afterSteps = listOf(
                "Check yourself and family for injuries; give basic first aid.",
                "Stay clear of damaged buildings, leaning poles, and gas leaks.",
                "Expect aftershocks and keep emergency shoes near your bed."
            ),
            essentials = listOf("Whistle", "First-aid kit", "Sturdy shoes", "Torch & batteries", "Copies of ID"),
            helpline = "112",
            illustrationKey = "earthquake",
            icon = Icons.Rounded.HomeWork,
            accentColor = Color(0xFF1565C0)
        ),
        DisasterCategoryInfo(
            id = "cat_cyclone",
            name = "Cyclone",
            tagline = "High winds, surge & storm prep",
            riskBadge = "Weather Alert",
            overview = "Cyclones bring destructive winds, heavy downpours, and coastal storm surges. Early shelter and securing structures reduce harm.",
            warningSigns = listOf(
                "Falling barometric pressure and official cyclone landfall bulletins",
                "Sustained strong gusts, dark towering clouds, and heavy rain bands",
                "Sudden tidal rise or rough surf near coastal areas"
            ),
            duringSteps = listOf(
                "Stay indoors away from windows, skylights, and weak roofing.",
                "Reinforce doors, unplug appliances, and fill clean water containers.",
                "Follow evacuation orders early if you live in low-lying or coastal zones.",
                "Do not venture outside during the calm 'eye' of the storm."
            ),
            afterSteps = listOf(
                "Wait for official all-clear before leaving your home or shelter.",
                "Stay far away from downed power lines and flooded roads.",
                "Check neighbors, elders, and report blocked routes via Needora."
            ),
            essentials = listOf("Battery radio", "3-day water", "Dry rations", "Charged phone", "Rain gear"),
            helpline = "1077",
            illustrationKey = "cyclone",
            icon = Icons.Rounded.Air,
            accentColor = Color(0xFF0891B2)
        ),
        DisasterCategoryInfo(
            id = "cat_fire",
            name = "Fire",
            tagline = "Evacuation, smoke & burn response",
            riskBadge = "Critical",
            overview = "Fires spread in seconds and produce toxic smoke. Low-crawl evacuation, working alarms, and quick calling of 101 save lives.",
            warningSigns = listOf(
                "Smoke smell, flickering sparks, overheating wiring, or burning odors",
                "Activated smoke detectors or unusually warm interior doors",
                "Rapidly darkening ceilings or visible flames"
            ),
            duringSteps = listOf(
                "Alert everyone around you and evacuate via the nearest safe exit.",
                "Stay low beneath smoke where the air is cooler and cleaner.",
                "Test closed doors with the back of your hand before opening.",
                "Call 101 (Fire & Rescue) only after you are safely outside."
            ),
            afterSteps = listOf(
                "Never re-enter a burned structure until fire officials approve.",
                "Cool minor burns under clean running water for 10–15 minutes.",
                "Seek immediate medical care for smoke inhalation or severe burns."
            ),
            essentials = listOf("Fire extinguisher", "Smoke mask", "First-aid burn gel", "Emergency rope", "Flashlight"),
            helpline = "101",
            illustrationKey = "fire",
            icon = Icons.Rounded.LocalFireDepartment,
            accentColor = Color(0xFFDC2626)
        ),
        DisasterCategoryInfo(
            id = "cat_landslide",
            name = "Landslide",
            tagline = "Slope failure & debris flow safety",
            riskBadge = "Terrain Alert",
            overview = "Landslides and mudflows occur on steep slopes after prolonged rain, earthquakes, or excavation. Moving quickly perpendicular to flow is vital.",
            warningSigns = listOf(
                "New cracks in walls, pavements, retaining structures, or hillsides",
                "Tilting trees, fences, or utility poles along sloped ground",
                "Muddy water suddenly gushing from springs or rumbling sounds uphill"
            ),
            duringSteps = listOf(
                "Move rapidly away from the path of sliding soil, rocks, or mud.",
                "Evacuate uphill or sideways perpendicular to the debris flow.",
                "Alert neighbors below the slope immediately by phone or whistle.",
                "Do not stop to collect belongings or drive across unstable roads."
            ),
            afterSteps = listOf(
                "Stay clear of the slide area; secondary slides often follow.",
                "Report damaged bridges, gas lines, and stranded families.",
                "Have qualified engineers inspect slopes and foundations before returning."
            ),
            essentials = listOf("Whistle", "Helmet / cap", "Emergency cash", "Torch", "First-aid kit"),
            helpline = "1077",
            illustrationKey = "landslide",
            icon = Icons.Rounded.Terrain,
            accentColor = Color(0xFFD97706)
        )
    )

    val quizzes: List<DisasterQuiz> = listOf(
        DisasterQuiz(
            id = "quiz_flood_cyclone",
            title = "Flood & Cyclone Safety",
            category = "Water & Storm",
            difficulty = "Easy",
            durationLabel = "3 min",
            icon = Icons.Rounded.Flood,
            accentColor = Color(0xFF0284C7),
            questions = listOf(
                QuizQuestion(
                    id = "q_fc_1",
                    prompt = "What should you do if moving floodwater covers a road ahead?",
                    options = listOf(
                        "Drive slowly through the shallow edge",
                        "Turn around and move to higher ground",
                        "Park in the middle and wait inside",
                        "Walk across while holding a rope"
                    ),
                    correctIndex = 1,
                    explanation = "Even shallow moving water can sweep away vehicles and knock people off their feet. Always turn around and seek higher ground."
                ),
                QuizQuestion(
                    id = "q_fc_2",
                    prompt = "When floodwater begins entering your home, what is the safest power action?",
                    options = listOf(
                        "Switch off the main electrical breaker if safe",
                        "Leave fans running to dry the floor",
                        "Unplug only the refrigerator",
                        "Keep lights on in flooded rooms"
                    ),
                    correctIndex = 0,
                    explanation = "Water conducts electricity. Turning off the main breaker (only if the panel is dry and safe to reach) helps prevent electrocution."
                ),
                QuizQuestion(
                    id = "q_fc_3",
                    prompt = "During the brief calm 'eye' of a cyclone, you should:",
                    options = listOf(
                        "Head outside to repair the roof",
                        "Go for a short drive to inspect damage",
                        "Stay indoors and wait for the official all-clear",
                        "Open all windows to cool the house"
                    ),
                    correctIndex = 2,
                    explanation = "The calm eye is followed quickly by destructive winds from the opposite direction. Stay sheltered until authorities issue an all-clear."
                ),
                QuizQuestion(
                    id = "q_fc_4",
                    prompt = "How much drinking water per person per day should an emergency kit include?",
                    options = listOf(
                        "0.5 liters",
                        "1 liter",
                        "At least 3 liters",
                        "Only soda or juice"
                    ),
                    correctIndex = 2,
                    explanation = "Preparedness standards recommend at least 3 liters of clean drinking water per person each day for at least 3 days."
                )
            )
        ),
        DisasterQuiz(
            id = "quiz_quake_landslide",
            title = "Earthquake & Landslide",
            category = "Ground & Slope",
            difficulty = "Medium",
            durationLabel = "3 min",
            icon = Icons.Rounded.HomeWork,
            accentColor = Color(0xFF1565C0),
            questions = listOf(
                QuizQuestion(
                    id = "q_ql_1",
                    prompt = "What is the recommended immediate action when an earthquake strikes indoors?",
                    options = listOf(
                        "Run toward the elevator",
                        "Stand near a large glass window",
                        "Drop, Cover, and Hold On under sturdy furniture",
                        "Step onto the balcony"
                    ),
                    correctIndex = 2,
                    explanation = "Dropping down, covering your head/neck under a sturdy table, and holding on protects you from falling objects and shattering glass."
                ),
                QuizQuestion(
                    id = "q_ql_2",
                    prompt = "Which sign warns of a possible landslide after heavy rain?",
                    options = listOf(
                        "Sudden cracks in walls or tilting trees on a slope",
                        "Cool evening breeze",
                        "Quiet street traffic",
                        "Slightly cloudy skies"
                    ),
                    correctIndex = 0,
                    explanation = "New cracks in walls or ground, tilting poles/trees, and muddy water gushing from slopes are major landslide warning signs."
                ),
                QuizQuestion(
                    id = "q_ql_3",
                    prompt = "If debris starts sliding down a hillside toward you, which way should you move?",
                    options = listOf(
                        "Straight downhill ahead of it",
                        "Sideways or uphill away from the flow path",
                        "Stand under a tall tree",
                        "Stop to pack valuables"
                    ),
                    correctIndex = 1,
                    explanation = "Debris flows rush straight down gullies and valleys. Moving quickly perpendicular to or uphill from the path gives the best escape margin."
                ),
                QuizQuestion(
                    id = "q_ql_4",
                    prompt = "After a strong earthquake stops shaking, you should:",
                    options = listOf(
                        "Immediately re-enter cracked buildings",
                        "Use the elevator to reach the lobby",
                        "Watch for aftershocks and stay clear of damaged structures",
                        "Light matches to check for gas leaks"
                    ),
                    correctIndex = 2,
                    explanation = "Aftershocks can collapse weakened structures. Never use open flames if you suspect a gas leak, and use stairs only."
                )
            )
        ),
        DisasterQuiz(
            id = "quiz_fire_firstaid",
            title = "Fire & First-Aid Basics",
            category = "Rescue & Care",
            difficulty = "Easy",
            durationLabel = "3 min",
            icon = Icons.Rounded.LocalFireDepartment,
            accentColor = Color(0xFFDC2626),
            questions = listOf(
                QuizQuestion(
                    id = "q_ff_1",
                    prompt = "How should you move through a smoke-filled hallway during a fire?",
                    options = listOf(
                        "Walk upright as fast as possible",
                        "Stay low or crawl close to the floor",
                        "Open every door to air out the hallway",
                        "Wait inside a closet without calling"
                    ),
                    correctIndex = 1,
                    explanation = "Heat and toxic smoke rise. Cleaner, cooler air stays closer to the floor, so crawling low helps protect your lungs."
                ),
                QuizQuestion(
                    id = "q_ff_2",
                    prompt = "Before opening a closed door during a building fire, you should:",
                    options = listOf(
                        "Kick it open quickly",
                        "Press your face against it",
                        "Test the door handle/panel lightly with the back of your hand",
                        "Spray water on the floor"
                    ),
                    correctIndex = 2,
                    explanation = "If the door feels hot, flames or intense heat are right behind it—use an alternate escape route instead."
                ),
                QuizQuestion(
                    id = "q_ff_3",
                    prompt = "What is the best first step for a minor skin burn?",
                    options = listOf(
                        "Apply ice directly",
                        "Cool under clean running water for 10–15 minutes",
                        "Cover with butter or toothpaste",
                        "Pop any blisters immediately"
                    ),
                    correctIndex = 1,
                    explanation = "Cool running water reduces tissue damage and pain safely. Avoid ice, butter, or popping blisters."
                ),
                QuizQuestion(
                    id = "q_ff_4",
                    prompt = "Which number reaches Fire & Rescue directly in India?",
                    options = listOf("100", "101", "104", "181"),
                    correctIndex = 1,
                    explanation = "Dial 101 for Fire & Rescue (or 112 for the unified national emergency dispatch covering Police, Fire, and Ambulance)."
                )
            )
        )
    )

    val preparednessActivities: List<PreparednessActivity> = listOf(
        PreparednessActivity(
            id = "act_gobag_item",
            title = "Go-Bag Quick Check",
            category = "Kit Drill",
            scenarioPrompt = "You have 2 minutes to grab ONE essential item for a storm evacuation go-bag. Which is the best pick?",
            options = listOf(
                "Waterproof pouch with IDs, medicines & power bank",
                "Heavy glass photo frame",
                "Extra desktop speakers",
                "Open cardboard box of snacks"
            ),
            correctOptionIndex = 0,
            feedbackCorrect = "Spot on! Critical documents, prescriptions, and backup phone power keep your family connected and safe.",
            feedbackIncorrect = "Try prioritizing lightweight, waterproof life-safety essentials like IDs, medications, and a charged power bank.",
            points = 30,
            accentColor = Color(0xFF1565C0)
        ),
        PreparednessActivity(
            id = "act_priority_triage",
            title = "Priority Triage Challenge",
            category = "Relief Board",
            scenarioPrompt = "Which incoming request MUST be tagged Critical (top priority) first?",
            options = listOf(
                "Extra flashlight batteries for backup",
                "Two elderly residents trapped by rising floodwater",
                "Slightly dim streetlight on a side lane",
                "Dry snack delivery for tomorrow"
            ),
            correctOptionIndex = 1,
            feedbackCorrect = "Correct! Life-safety rescues with immediate danger always get Critical priority above supply or maintenance tasks.",
            feedbackIncorrect = "Not quite. Always classify active life-safety danger (trapped residents) as Critical ahead of routine needs.",
            points = 40,
            accentColor = Color(0xFFDC2626)
        ),
        PreparednessActivity(
            id = "act_storm_shelter",
            title = "Lightning Safe Zone Drill",
            category = "Weather Drill",
            scenarioPrompt = "A severe thunderstorm hits while you are outdoors. What is the safest decision?",
            options = listOf(
                "Stand under the tallest nearby tree",
                "Hold a metal umbrella in an open field",
                "Move inside a solid enclosed building away from windows",
                "Continue swimming in an outdoor pool"
            ),
            correctOptionIndex = 2,
            feedbackCorrect = "Great choice! Enclosed buildings protect you from both lightning strikes and flying debris.",
            feedbackIncorrect = "Tall trees, open fields, metal objects, and water sharply increase lightning risk. Move indoors promptly.",
            points = 30,
            accentColor = Color(0xFF0284C7)
        ),
        PreparednessActivity(
            id = "act_bleeding_aid",
            title = "First-Aid Response Check",
            category = "Medical Drill",
            scenarioPrompt = "A neighbor cuts their arm on broken glass after a tremor and it is bleeding steadily. What comes first?",
            options = listOf(
                "Ask them to run upstairs",
                "Apply firm, direct pressure with a clean cloth and call 108/112",
                "Leave the wound uncovered in dusty air",
                "Give hot coffee right away"
            ),
            correctOptionIndex = 1,
            feedbackCorrect = "Well done! Firm direct pressure with a clean cloth slows bleeding while emergency care is dispatched.",
            feedbackIncorrect = "To control steady bleeding safely, apply firm direct pressure with a clean cloth and summon medical help.",
            points = 35,
            accentColor = Color(0xFF16A34A)
        )
    )

    val initialNotifications: List<AppNotification> = listOf(
        AppNotification(
            id = "ntf_flood_warn",
            type = NotificationType.AWARENESS,
            title = "Flash Flood Advisory Active",
            message = "East Valley & Riverbank Ward remain on high alert. Avoid low-lying roads and keep phones charged.",
            timeLabel = "12 min ago",
            isRead = false,
            targetKey = "alert:al_flood_01"
        ),
        AppNotification(
            id = "ntf_req_dispatch",
            type = NotificationType.REQUEST_UPDATE,
            title = "Relief Van Dispatched (REQ-2041)",
            message = "Volunteer van #14 is en route to Indiranagar Block B with your drinking water & dry ration kit.",
            timeLabel = "8 min ago",
            isRead = false,
            targetKey = "request:REQ-2041"
        ),
        AppNotification(
            id = "ntf_rem_gobag",
            type = NotificationType.REMINDER,
            title = "Go-Bag Readiness Reminder",
            message = "Verify your emergency water, medicines, and waterproof document pouch before tonight's storm.",
            timeLabel = "32 min ago",
            isRead = false,
            targetKey = "checklist"
        ),
        AppNotification(
            id = "ntf_req_review",
            type = NotificationType.REQUEST_UPDATE,
            title = "REQ-2045 Under Critical Review",
            message = "Flood Rescue Desk has picked up the stranded residents request in East Valley.",
            timeLabel = "25 min ago",
            isRead = true,
            targetKey = "request:REQ-2045"
        ),
        AppNotification(
            id = "ntf_rem_quiz",
            type = NotificationType.REMINDER,
            title = "Practice Earthquake Safety Quiz",
            message = "Refresh your Drop, Cover & Hold On steps in 3 minutes and earn up to +80 XP.",
            timeLabel = "2 hrs ago",
            isRead = true,
            targetKey = "quiz:quiz_quake_landslide"
        ),
        AppNotification(
            id = "ntf_storm_tip",
            type = NotificationType.AWARENESS,
            title = "Thunderstorm Preparedness Tip",
            message = "Unplug sensitive electronics during peak lightning and keep an LED torch handy.",
            timeLabel = "3 hrs ago",
            isRead = true,
            targetKey = "alert:al_storm_02"
        )
    )
}
