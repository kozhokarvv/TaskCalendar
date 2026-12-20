package ru.tksu.taskcalendar

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.floatingactionbutton.FloatingActionButton
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class MainActivity : AppCompatActivity() {

    private lateinit var tvMonth: TextView
    private lateinit var tvSelectedDateLabel: TextView
    private lateinit var tvEmpty: TextView
    private lateinit var rvCalendar: RecyclerView
    private lateinit var rvTasks: RecyclerView
    private lateinit var calendarAdapter: CalendarAdapter
    private lateinit var taskAdapter: TaskAdapter

    private val viewModel: TaskViewModel by viewModels()

    private val displayedMonth: Calendar = Calendar.getInstance().apply {
        set(Calendar.DAY_OF_MONTH, 1)
    }

    private var datesWithTasksSet: Set<String> = emptySet()
    private var selectedDate: String = DateUtils.toDbDate(Calendar.getInstance().time)

    private val notificationPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
            if (!granted) {
                Toast.makeText(
                    this,
                    "Без разрешения напоминания не будут показаны",
                    Toast.LENGTH_LONG
                ).show()
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
            != PackageManager.PERMISSION_GRANTED
        ) {
            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }

        tvMonth = findViewById(R.id.tvMonth)
        tvSelectedDateLabel = findViewById(R.id.tvSelectedDateLabel)
        rvCalendar = findViewById(R.id.rvCalendar)
        rvTasks = findViewById(R.id.rvTasks)
        tvEmpty = findViewById(R.id.tvEmpty)

        calendarAdapter = CalendarAdapter { day ->
            day.date?.let { onDaySelected(it) }
        }
        rvCalendar.layoutManager = GridLayoutManager(this, 7)
        rvCalendar.adapter = calendarAdapter

        taskAdapter = TaskAdapter(
            onDoneChanged = { task, isChecked ->
                viewModel.updateTask(task.copy(isDone = isChecked))
            }
        ) { task ->
            val intent = Intent(this, AddEditTaskActivity::class.java)
            intent.putExtra("taskId", task.id)
            startActivity(intent)
        }

        rvTasks.layoutManager = LinearLayoutManager(this)
        rvTasks.adapter = taskAdapter

        findViewById<Button>(R.id.btnPrevMonth).setOnClickListener {
            displayedMonth.add(Calendar.MONTH, -1)
            rebuildCalendar()
        }
        findViewById<Button>(R.id.btnNextMonth).setOnClickListener {
            displayedMonth.add(Calendar.MONTH, 1)
            rebuildCalendar()
        }

        viewModel.datesWithTasks.observe(this) { dates ->
            datesWithTasksSet = dates.toSet()
            rebuildCalendar()
        }

        viewModel.selectedDate.observe(this) { date ->
            selectedDate = date
            tvSelectedDateLabel.text = "Задачи на ${DateUtils.toUiDate(date)}"
            rebuildCalendar()
        }

        viewModel.tasksForSelectedDate.observe(this) { tasks ->
            taskAdapter.updateData(tasks)
            tvEmpty.visibility = if (tasks.isEmpty()) View.VISIBLE else View.GONE
        }

        findViewById<FloatingActionButton>(R.id.fabAdd).setOnClickListener {
            val intent = Intent(this, AddEditTaskActivity::class.java)
            intent.putExtra("extraDate", selectedDate)
            startActivity(intent)
        }

        val itemTouchHelper = ItemTouchHelper(
            object : ItemTouchHelper.SimpleCallback(0, ItemTouchHelper.LEFT or ItemTouchHelper.RIGHT) {
                override fun onMove(
                    recyclerView: RecyclerView,
                    viewHolder: RecyclerView.ViewHolder,
                    target: RecyclerView.ViewHolder
                ): Boolean = false

                override fun onSwiped(viewHolder: RecyclerView.ViewHolder, direction: Int) {
                    val position = viewHolder.bindingAdapterPosition
                    val task = taskAdapter.getItemAt(position) ?: return

                    AlertDialog.Builder(this@MainActivity)
                        .setTitle("Удалить задачу?")
                        .setMessage("Удалить «${task.title}»?")
                        .setPositiveButton("Удалить") { _, _ -> viewModel.deleteTask(task) }
                        .setNegativeButton("Отмена") { _, _ -> taskAdapter.notifyItemChanged(position) }
                        .setOnCancelListener { taskAdapter.notifyItemChanged(position) }
                        .show()
                }
            }
        )
        itemTouchHelper.attachToRecyclerView(rvTasks)

        viewModel.selectDate(selectedDate)
        rebuildCalendar()
    }

    private fun onDaySelected(date: String) {
        selectedDate = date
        viewModel.selectDate(date)
    }

    private fun rebuildCalendar() {
        tvMonth.text = SimpleDateFormat("LLLL yyyy", Locale("ru")).format(displayedMonth.time)
            .replaceFirstChar { it.uppercase() }

        val days = mutableListOf<CalendarDay>()

        val firstDayCal = displayedMonth.clone() as Calendar
        val mondayFirstOffset = (firstDayCal.get(Calendar.DAY_OF_WEEK) + 5) % 7
        repeat(mondayFirstOffset) {
            days.add(CalendarDay(null, null, false, false))
        }

        val daysInMonth = displayedMonth.getActualMaximum(Calendar.DAY_OF_MONTH)
        val cal = displayedMonth.clone() as Calendar

        for (day in 1..daysInMonth) {
            cal.set(Calendar.DAY_OF_MONTH, day)
            val dateStr = DateUtils.toDbDate(cal.time)
            days.add(
                CalendarDay(
                    dayOfMonth = day,
                    date = dateStr,
                    hasTasks = datesWithTasksSet.contains(dateStr),
                    isSelected = dateStr == selectedDate
                )
            )
        }

        calendarAdapter.submitDays(days)
    }
}