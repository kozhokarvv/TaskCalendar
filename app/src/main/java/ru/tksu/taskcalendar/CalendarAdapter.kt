package ru.tksu.taskcalendar

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView

class CalendarAdapter(
    private val onDayClick: (CalendarDay) -> Unit
) : RecyclerView.Adapter<CalendarAdapter.DayViewHolder>() {

    private val days = mutableListOf<CalendarDay>()

    class DayViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvDay: TextView = itemView.findViewById(R.id.tvDay)
        val dot: View = itemView.findViewById(R.id.dot)
    }

    fun submitDays(newDays: List<CalendarDay>) {
        days.clear()
        days.addAll(newDays)
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): DayViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_calendar_day, parent, false)
        return DayViewHolder(view)
    }

    override fun onBindViewHolder(holder: DayViewHolder, position: Int) {
        val day = days[position]

        if (day.dayOfMonth == null) {
            holder.itemView.visibility = View.INVISIBLE
            return
        }

        holder.itemView.visibility = View.VISIBLE
        holder.tvDay.text = day.dayOfMonth.toString()
        holder.dot.visibility = if (day.hasTasks) View.VISIBLE else View.INVISIBLE

        if (day.isSelected) {
            holder.tvDay.background = ContextCompat.getDrawable(holder.itemView.context, R.drawable.circle_selected)
            holder.tvDay.setTextColor(0xFFFFFFFF.toInt())
        } else {
            holder.tvDay.background = null
            holder.tvDay.setTextColor(0xFF000000.toInt())
        }

        holder.itemView.setOnClickListener { onDayClick(day) }
    }

    override fun getItemCount(): Int = days.size
}