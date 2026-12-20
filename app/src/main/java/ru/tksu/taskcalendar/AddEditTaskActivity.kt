package ru.tksu.taskcalendar

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.os.Bundle
import android.widget.Button
import android.widget.CheckBox
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class AddEditTaskActivity : AppCompatActivity() {

    private val viewModel: TaskViewModel by viewModels()

    private lateinit var tilTitle: TextInputLayout
    private lateinit var tilDate: TextInputLayout
    private lateinit var tilTime: TextInputLayout
    private lateinit var etTitle: TextInputEditText
    private lateinit var etDescription: TextInputEditText
    private lateinit var etDate: TextInputEditText
    private lateinit var etTime: TextInputEditText
    private lateinit var btnSave: Button
    private lateinit var cbDone: CheckBox

    private var currentTask: Task? = null
    private val calendar: Calendar = Calendar.getInstance()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add_edit_task)

        tilTitle = findViewById(R.id.tilTitle)
        tilDate = findViewById(R.id.tilDate)
        tilTime = findViewById(R.id.tilTime)
        etTitle = findViewById(R.id.etTitle)
        etDescription = findViewById(R.id.etDescription)
        etDate = findViewById(R.id.etDate)
        etTime = findViewById(R.id.etTime)
        btnSave = findViewById(R.id.btnSave)
        cbDone = findViewById(R.id.cbDone)

        // Если пришли из календаря с выбранной датой — предзаполняем
        intent.getStringExtra("extraDate")?.let { dbDate ->
            DateUtils.parseDbDate(dbDate)?.let { calendar.time = it }
        }

        updateDateField()
        updateTimeField()

        etDate.setOnClickListener { showDatePicker() }
        etTime.setOnClickListener { showTimePicker() }
        btnSave.setOnClickListener { saveTask() }

        val taskId = intent.getIntExtra("taskId", -1)
        if (taskId != -1) {
            title = "Редактировать задачу"
            btnSave.text = "Обновить"
            viewModel.getTaskById(taskId) { task ->
                if (task != null) {
                    currentTask = task
                    fillFields(task)
                }
            }
        } else {
            title = "Новая задача"
        }
    }

    private fun fillFields(task: Task) {
        etTitle.setText(task.title)
        etDescription.setText(task.description)
        cbDone.isChecked = task.isDone   // ← ДОБАВЛЕНО: ставим галочку по состоянию задачи

        DateUtils.parseDbDate(task.date)?.let {
            val tmp = Calendar.getInstance().apply { time = it }
            calendar.set(Calendar.YEAR, tmp.get(Calendar.YEAR))
            calendar.set(Calendar.MONTH, tmp.get(Calendar.MONTH))
            calendar.set(Calendar.DAY_OF_MONTH, tmp.get(Calendar.DAY_OF_MONTH))
        }

        val timeParts = task.time.split(":")
        if (timeParts.size == 2) {
            timeParts[0].toIntOrNull()?.let { calendar.set(Calendar.HOUR_OF_DAY, it) }
            timeParts[1].toIntOrNull()?.let { calendar.set(Calendar.MINUTE, it) }
        }

        updateDateField()
        updateTimeField()
    }

    private fun showDatePicker() {
        DatePickerDialog(
            this,
            { _, year, month, dayOfMonth ->
                calendar.set(Calendar.YEAR, year)
                calendar.set(Calendar.MONTH, month)
                calendar.set(Calendar.DAY_OF_MONTH, dayOfMonth)
                updateDateField()
                tilDate.error = null
            },
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH),
            calendar.get(Calendar.DAY_OF_MONTH)
        ).show()
    }

    private fun showTimePicker() {
        TimePickerDialog(
            this,
            { _, hourOfDay, minute ->
                calendar.set(Calendar.HOUR_OF_DAY, hourOfDay)
                calendar.set(Calendar.MINUTE, minute)
                updateTimeField()
                tilTime.error = null
            },
            calendar.get(Calendar.HOUR_OF_DAY),
            calendar.get(Calendar.MINUTE),
            true
        ).show()
    }

    private fun updateDateField() {
        etDate.setText(SimpleDateFormat("dd.MM.yyyy", Locale.getDefault()).format(calendar.time))
    }

    private fun updateTimeField() {
        etTime.setText(SimpleDateFormat("HH:mm", Locale.getDefault()).format(calendar.time))
    }

    private fun saveTask() {
        val titleText = etTitle.text?.toString()?.trim().orEmpty()
        val descText = etDescription.text?.toString()?.trim().orEmpty()

        var valid = true
        if (titleText.isEmpty()) {
            tilTitle.error = "Введите название задачи"
            valid = false
        } else tilTitle.error = null

        if (!valid) return

        val dbDate = DateUtils.toDbDate(calendar.time)
        val timeText = SimpleDateFormat("HH:mm", Locale.getDefault()).format(calendar.time)

        val existing = currentTask
        if (existing == null) {
            viewModel.addTask(
                Task(
                    title = titleText,
                    description = descText,
                    date = dbDate,
                    time = timeText,
                    isDone = cbDone.isChecked   // ← ИЗМЕНЕНО: берём состояние чекбокса
                )
            )
        } else {
            viewModel.updateTask(
                existing.copy(
                    title = titleText,
                    description = descText,
                    date = dbDate,
                    time = timeText,
                    isDone = cbDone.isChecked   // ← ДОБАВЛЕНО: обновляем состояние чекбокса
                )
            )
        }

        finish()
    }
}