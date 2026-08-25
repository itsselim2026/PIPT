package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.UUID

/**
 * Supported User Roles
 */
enum class UserRole {
    OWNER,
    PARTNER
}

/**
 * Shifts for intimacy logs
 */
enum class IntimacyShift {
    MORNING,
    AFTERNOON,
    EVENING,
    NIGHT
}

/**
 * Protection options
 */
enum class ProtectionStatus {
    YES,
    NO,
    NOT_APPLICABLE
}

/**
 * Type of sex (Applicable only to additional partners, NOT default Life Partner)
 */
enum class SexType {
    COUPLE,
    GROUP
}

/**
 * Notes Visibility
 */
enum class NotesVisibility {
    OWNER_ONLY,
    SHARED_WITH_PARTNER
}

/**
 * Period Flow
 */
enum class PeriodFlow {
    LIGHT,
    MEDIUM,
    HEAVY
}

/**
 * Quality Time Level definition with duration badge
 */
enum class QualityTimeLevel(val minMinutes: Int, val maxMinutes: Int, val badge: String, val titleEn: String, val titleBn: String) {
    STARTER(5, 9, "🌱", "Starter", "শুরুর ধাপ"),
    BRONZE(10, 14, "🥉", "Bronze", "ব্রোঞ্জ"),
    SILVER(15, 19, "🥈", "Silver", "সিলভার"),
    GOLD(20, 24, "🥇", "Gold", "গোল্ড"),
    PLATINUM(25, 29, "💎", "Platinum", "প্লাটিনাম"),
    DIAMOND(30, 34, "💠", "Diamond", "ডায়মন্ড"),
    SAPPHIRE(35, 39, "🔷", "Sapphire", "স্যাফায়ার"),
    ELITE(40, 44, "👑", "Elite", "এলিট"),
    MASTER(45, 49, "🏆", "Master", "মাস্টার"),
    GRAND_MASTER(50, 54, "🌟", "Grand Master", "গ্র্যান্ড মাস্টার"),
    LEGEND(55, 59, "✨", "Legend", "লেজেন্ড"),
    ULTIMATE(60, 60, "👑", "Ultimate", "আলটিমেট"),
    ULTIMATE_PLUS(61, 9999, "👑", "Ultimate+", "আলটিমেট+");

    companion object {
        fun fromMinutes(minutes: Int): QualityTimeLevel {
            return when {
                minutes < 5 -> STARTER
                minutes in 5..9 -> STARTER
                minutes in 10..14 -> BRONZE
                minutes in 15..19 -> SILVER
                minutes in 20..24 -> GOLD
                minutes in 25..29 -> PLATINUM
                minutes in 30..34 -> DIAMOND
                minutes in 35..39 -> SAPPHIRE
                minutes in 40..44 -> ELITE
                minutes in 45..49 -> MASTER
                minutes in 50..54 -> GRAND_MASTER
                minutes in 55..59 -> LEGEND
                minutes == 60 -> ULTIMATE
                else -> ULTIMATE_PLUS
            }
        }
    }
}

/**
 * Owner User Profile Entity
 */
@Entity(tableName = "user_profiles")
data class UserProfile(
    @PrimaryKey val id: String = "owner_default_id",
    val fullName: String = "Owner",
    val dateOfBirth: String = "01-01-1998", // DD-MM-YYYY
    val bloodGroup: String = "O+",
    val email: String = "owner@wellness.local",
    val avatarUri: String = "",
    val favoriteCoupleActivities: String = "Deep Conversation,Shower Together,Dinner Together", // Comma-separated (max 3)
    val favoriteSexualActivities: String = "Foreplay,Intercourse,Love Bite", // Comma-separated (max 3)
    val favoritePositions: String = "Missionary,Lotus,Spooning", // Comma-separated (max 3)
    val personalNotes: String = "",
    val isConsentAccepted: Boolean = false,
    val passcodeHash: String = "",
    val isBiometricEnabled: Boolean = false,
    val stealthModeEnabled: Boolean = false,
    val panicScreenType: String = "CALCULATOR", // "CALCULATOR" or "SAFE_NOTES"
    val language: String = "bn" // "bn" (Bangla default) or "en"
)

/**
 * Partner Entity (Life Partner or Additional Partners)
 */
@Entity(tableName = "partners")
data class Partner(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val name: String,
    val isLifePartner: Boolean = false, // Default Life Partner flag
    val dateOfBirth: String = "15-05-1999", // DD-MM-YYYY
    val email: String = "",
    val bloodGroup: String = "A+",
    val bodyType: String = "Average / Fit",
    val avatarUri: String = "",
    val favoriteCoupleActivities: String = "", // Comma-separated (max 3)
    val favoriteSexualActivities: String = "", // Comma-separated (max 3)
    val favoritePositions: String = "", // Comma-separated (max 3)
    val personalNotes: String = "",
    val relationshipStatus: String = "Married", // Married, Dating, Engaged, etc.
    val relationshipStartDate: String = "10-02-2022", // DD-MM-YYYY
    val anniversaryDate: String = "10-02", // DD-MM
    val colorHex: String = "#E05375",
    val inviteStatus: String = "ACTIVE", // ACTIVE, PENDING, REVOKED
    val inviteToken: String = UUID.randomUUID().toString().take(8).uppercase(),
    val isArchived: Boolean = false,
    val isHidden: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

/**
 * Intimacy Log Entity
 */
@Entity(tableName = "intimacy_logs")
data class IntimacyLog(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val partnerId: String,
    val date: String, // DD-MM-YYYY
    val dayOfWeek: String, // Automatic (e.g., Monday / সোমবার)
    val checkInTime: String = "", // 12h AM/PM (Omitted for Life Partner)
    val checkOutTime: String = "", // 12h AM/PM (Omitted for Life Partner)
    val totalTimeMinutes: Int = 0,
    val totalQualityTimeMinutes: Int = 0,
    val shift: String = IntimacyShift.NIGHT.name,
    val location: String = "Home",
    val place: String = "Master Bed", // Master Bed, Bathroom, Floor Bed, Sofa, Chair, Table, In Front of Mirror, Bathtub, etc.
    val photoCaptured: Boolean = false,
    val videoRecorded: Boolean = false,
    val protectionUsed: String = ProtectionStatus.YES.name,
    val contraceptionMethod: String = "Condom",
    val medicineTaken: Boolean = false,
    val outfit: String = "Casual Silk",
    val accessories: String = "Perfume, Scented Candle",
    val personalNotes: String = "",
    val coupleActivities: String = "Deep Conversation,Body Massage", // Comma-separated
    val sexualActivities: String = "Intercourse,Foreplay", // Comma-separated
    val sexType: String = SexType.COUPLE.name, // Omitted for Life Partner
    val selectedPositions: String = "Missionary,Lotus", // Comma-separated
    val personalRounds: Int = 1,
    val partnerRounds: Int = 1,
    val roundDurations: String = "20", // Comma-separated durations in minutes e.g. "20,15"
    val userRating: Int = 5, // 1 to 5 stars
    val partnerRating: Int = 5, // 1 to 5 stars
    val overallRating: Double = 5.0,
    val notesVisibility: String = NotesVisibility.OWNER_ONLY.name,
    val createdAt: Long = System.currentTimeMillis()
)

/**
 * Masturbation / Personal Self Log (Strictly Private to Owner)
 */
@Entity(tableName = "self_logs")
data class SelfLog(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val date: String, // DD-MM-YYYY
    val time: String, // 12h AM/PM e.g. "11:30 PM"
    val durationMinutes: Int = 15,
    val mood: String = "Relaxed", // Relaxed, Stressed, Horny, Bored, Curious
    val watching: String = "Audio / Erotica", // Fantasy, Audio, Video, Memories, None
    val privateNotes: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

/**
 * Period Cycle Log
 */
@Entity(tableName = "period_cycles")
data class PeriodCycle(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val partnerId: String,
    val startDate: String, // DD-MM-YYYY
    val endDate: String = "", // DD-MM-YYYY
    val cycleLengthDays: Int = 28, // Default 28 days
    val periodLengthDays: Int = 5, // Default 5 days
    val flow: String = PeriodFlow.MEDIUM.name,
    val symptoms: String = "Cramps,Mood Swings", // Comma-separated
    val mood: String = "Sensitive",
    val notesVisibility: String = NotesVisibility.SHARED_WITH_PARTNER.name,
    val notes: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

/**
 * Relationship Timeline & Memory Entity
 */
@Entity(tableName = "memories")
data class Memory(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val partnerId: String,
    val title: String,
    val date: String, // DD-MM-YYYY
    val category: String = "Memory", // First Meet, Relationship Start, Anniversary, Trip, Special Date, Gift, Milestone
    val description: String = "",
    val imageResOrUri: String = "",
    val isSharedWithPartner: Boolean = true,
    val createdAt: Long = System.currentTimeMillis()
)

/**
 * Custom Reusable Place Entity
 */
@Entity(tableName = "custom_places")
data class CustomPlace(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val name: String
)

/**
 * Custom Reusable Activity Entity
 */
@Entity(tableName = "custom_activities")
data class CustomActivity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val name: String,
    val isSexual: Boolean = false // false = couple activity, true = sexual activity
)

/**
 * Configurable Reminder Entity
 */
@Entity(tableName = "reminders")
data class Reminder(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val title: String = "Private reminder",
    val category: String = "Custom", // Anniversary, Memory, Birthday, Period, Medicine, Notes, Custom
    val partnerId: String = "",
    val targetDate: String = "", // DD-MM-YYYY or DD-MM
    val targetTime: String = "09:00 AM",
    val isEnabled: Boolean = true,
    val safeNotificationText: String = "You have a private reminder."
)
