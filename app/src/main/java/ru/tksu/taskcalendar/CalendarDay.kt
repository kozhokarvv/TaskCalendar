package ru.tksu.taskcalendar

data class CalendarDay(
    val dayOfMonth: Int?,
    val date: String?,
    val hasTasks: Boolean,
    val isSelected: Boolean
)