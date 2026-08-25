package com.example.util

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

object DateUtils {
    private val displayDateFormat = SimpleDateFormat("dd-MM-yyyy", Locale.ENGLISH)
    private val displayTimeFormat = SimpleDateFormat("hh:mm a", Locale.ENGLISH)
    private val dayOfWeekFormatBn = SimpleDateFormat("EEEE", Locale("bn"))
    private val dayOfWeekFormatEn = SimpleDateFormat("EEEE", Locale.ENGLISH)

    fun getCurrentDate(): String {
        return displayDateFormat.format(Date())
    }

    fun getCurrentTime(): String {
        return displayTimeFormat.format(Date())
    }

    fun getDayOfWeek(dateStr: String, language: String = "bn"): String {
        return try {
            val date = displayDateFormat.parse(dateStr) ?: Date()
            if (language == "bn") {
                val calendar = Calendar.getInstance().apply { time = date }
                when (calendar.get(Calendar.DAY_OF_WEEK)) {
                    Calendar.SUNDAY -> "রবিবার"
                    Calendar.MONDAY -> "সোমবার"
                    Calendar.TUESDAY -> "মঙ্গলবার"
                    Calendar.WEDNESDAY -> "বুধবার"
                    Calendar.THURSDAY -> "বৃহস্পতিবার"
                    Calendar.FRIDAY -> "শুক্রবার"
                    Calendar.SATURDAY -> "শনিবার"
                    else -> "দিন"
                }
            } else {
                dayOfWeekFormatEn.format(date)
            }
        } catch (e: Exception) {
            if (language == "bn") "সোমবার" else "Monday"
        }
    }

    fun calculateAge(dobStr: String): Int {
        return try {
            val dob = displayDateFormat.parse(dobStr) ?: return 25
            val dobCal = Calendar.getInstance().apply { time = dob }
            val today = Calendar.getInstance()
            var age = today.get(Calendar.YEAR) - dobCal.get(Calendar.YEAR)
            if (today.get(Calendar.DAY_OF_YEAR) < dobCal.get(Calendar.DAY_OF_YEAR)) {
                age--
            }
            if (age < 0) 0 else age
        } catch (e: Exception) {
            25
        }
    }

    fun calculateRelationshipDays(startDateStr: String): Long {
        return try {
            val start = displayDateFormat.parse(startDateStr) ?: return 0L
            val diffMs = System.currentTimeMillis() - start.time
            val days = diffMs / (1000 * 60 * 60 * 24)
            if (days < 0) 0L else days
        } catch (e: Exception) {
            0L
        }
    }

    fun addDaysToDate(dateStr: String, daysToAdd: Int): String {
        return try {
            val date = displayDateFormat.parse(dateStr) ?: Date()
            val cal = Calendar.getInstance().apply {
                time = date
                add(Calendar.DAY_OF_YEAR, daysToAdd)
            }
            displayDateFormat.format(cal.time)
        } catch (e: Exception) {
            dateStr
        }
    }

    /**
     * Estimates next period, ovulation date, and fertile window start/end
     */
    fun estimatePeriodPredictions(startDateStr: String, cycleLengthDays: Int = 28): Triple<String, String, Pair<String, String>> {
        val nextPeriod = addDaysToDate(startDateStr, cycleLengthDays)
        // Ovulation is approximately 14 days before next period
        val ovulationDayOffset = (cycleLengthDays - 14).coerceAtLeast(1)
        val ovulationDate = addDaysToDate(startDateStr, ovulationDayOffset)
        // Fertile window is approx 4 days before ovulation to 1 day after
        val fertileStart = addDaysToDate(startDateStr, (ovulationDayOffset - 4).coerceAtLeast(1))
        val fertileEnd = addDaysToDate(startDateStr, ovulationDayOffset + 1)
        return Triple(nextPeriod, ovulationDate, Pair(fertileStart, fertileEnd))
    }
}
