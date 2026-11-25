package com.example.project_for_ca4.utils

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

object DateTimeUtils {

    private val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
    private val displayDateFormat = SimpleDateFormat("EEE, dd MMM yyyy", Locale.getDefault())
    private val timeFormat = SimpleDateFormat("HH:mm", Locale.getDefault())
    private val displayTimeFormat = SimpleDateFormat("hh:mm a", Locale.getDefault())

    fun getCurrentDateString(): String {
        return dateFormat.format(Date())
    }

    fun formatDateForDisplay(dateString: String): String {
        return try {
            val date = dateFormat.parse(dateString)
            if (date != null) displayDateFormat.format(date) else dateString
        } catch (e: Exception) {
            dateString
        }
    }

    fun formatTimeForDisplay(timeString: String): String {
        return try {
            val date = timeFormat.parse(timeString)
            if (date != null) displayTimeFormat.format(date) else timeString
        } catch (e: Exception) {
            timeString
        }
    }

    fun generateTimeSlots(
        openingTime: String = "06:00",
        closingTime: String = "22:00",
        slotDurationMinutes: Int = 60
    ): List<Pair<String, String>> {
        val slots = mutableListOf<Pair<String, String>>()
        try {
            val startCal = Calendar.getInstance().apply {
                val parts = openingTime.split(":")
                set(Calendar.HOUR_OF_DAY, parts[0].toInt())
                set(Calendar.MINUTE, parts[1].toInt())
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }

            val endCal = Calendar.getInstance().apply {
                val parts = closingTime.split(":")
                set(Calendar.HOUR_OF_DAY, parts[0].toInt())
                set(Calendar.MINUTE, parts[1].toInt())
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }

            val tempCal = startCal.clone() as Calendar
            while (tempCal.timeInMillis + slotDurationMinutes * 60 * 1000 <= endCal.timeInMillis) {
                val startStr = timeFormat.format(tempCal.time)
                tempCal.add(Calendar.MINUTE, slotDurationMinutes)
                val endStr = timeFormat.format(tempCal.time)
                slots.add(Pair(startStr, endStr))
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return slots
    }

    fun isSlotInPast(dateString: String, startTimeString: String): Boolean {
        return try {
            val slotDateTimeStr = "$dateString $startTimeString"
            val fullFormat = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault())
            val slotDate = fullFormat.parse(slotDateTimeStr)
            slotDate != null && slotDate.before(Date())
        } catch (e: Exception) {
            false
        }
    }

    fun isTimeOverlapping(
        start1: String, end1: String,
        start2: String, end2: String
    ): Boolean {
        return try {
            val s1 = parseTimeToMinutes(start1)
            val e1 = parseTimeToMinutes(end1)
            val s2 = parseTimeToMinutes(start2)
            val e2 = parseTimeToMinutes(end2)

            s1 < e2 && s2 < e1
        } catch (e: Exception) {
            false
        }
    }

    private fun parseTimeToMinutes(timeStr: String): Int {
        val parts = timeStr.split(":")
        return parts[0].toInt() * 60 + parts[1].toInt()
    }
}
