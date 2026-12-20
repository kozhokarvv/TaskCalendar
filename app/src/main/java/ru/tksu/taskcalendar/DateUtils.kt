package ru.tksu.taskcalendar

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object DateUtils {

    fun toDbDate(date: Date): String =
        SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(date)

    fun toUiDate(dbDate: String): String = try {
        val parsed = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).parse(dbDate)
        if (parsed != null) SimpleDateFormat("dd.MM.yyyy", Locale.getDefault()).format(parsed)
        else dbDate
    } catch (e: Exception) {
        dbDate
    }

    fun parseDbDate(dbDate: String): Date? = try {
        SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).parse(dbDate)
    } catch (e: Exception) {
        null
    }
}