package ru.tksu.taskcalendar

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.CheckBox
import android.widget.TextView
import androidx.cardview.widget.CardView
import androidx.recyclerview.widget.RecyclerView

class TaskAdapter(
    initialTasks: List<Task> = emptyList(),
    private val onDoneChanged: (Task, Boolean) -> Unit = { _, _ -> },
    private val onItemClick: (Task) -> Unit
) : RecyclerView.Adapter<TaskAdapter.TaskViewHolder>() {

    private val tasks: MutableList<Task> = initialTasks.toMutableList()

    class TaskViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val card: CardView = itemView.findViewById(R.id.cardTask)
        val tvTitle: TextView = itemView.findViewById(R.id.tvTitle)
        val tvDescription: TextView = itemView.findViewById(R.id.tvDescription)
        val tvDate: TextView = itemView.findViewById(R.id.tvDate)
        val cbDone: CheckBox = itemView.findViewById(R.id.cbDone)
    }

    fun updateData(newTasks: List<Task>) {
        tasks.clear()
        tasks.addAll(newTasks)
        notifyDataSetChanged()
    }

    fun getItemAt(position: Int): Task? = tasks.getOrNull(position)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TaskViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_task, parent, false)
        return TaskViewHolder(view)
    }

    override fun onBindViewHolder(holder: TaskViewHolder, position: Int) {
        val task = tasks[position]

        holder.tvTitle.text = task.title
        holder.tvDescription.text = task.description
        holder.tvDate.text = "${DateUtils.toUiDate(task.date)} ${task.time}"

        // Важно: сначала выставляем состояние, потом вешаем слушатель
        holder.cbDone.isChecked = task.isDone
        holder.card.alpha = if (task.isDone) 0.6f else 1f

        // Используем OnClickListener, а не OnCheckedChangeListener —
        // чтобы присваивание isChecked не вызывало ложных срабатываний при переиспользовании
        holder.cbDone.setOnClickListener {
            onDoneChanged(task, holder.cbDone.isChecked)
        }

        holder.itemView.setOnClickListener { onItemClick(task) }
    }

    override fun getItemCount(): Int = tasks.size
}