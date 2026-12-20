package ru.tksu.taskcalendar

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.switchMap
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch
import java.util.Calendar

class TaskViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: TaskRepository

    val tasks: LiveData<List<Task>>
    val datesWithTasks: LiveData<List<String>>

    private val _selectedDate = MutableLiveData<String>()
    val selectedDate: LiveData<String> = _selectedDate

    val tasksForSelectedDate: LiveData<List<Task>> = _selectedDate.switchMap { date ->
        repository.tasksByDate(date)
    }

    init {
        val dao = AppDatabase.getInstance(application).taskDao()
        repository = TaskRepository(dao)
        tasks = repository.allTasks
        datesWithTasks = repository.allTaskDates

        // По умолчанию выбран сегодняшний день
        _selectedDate.value = DateUtils.toDbDate(Calendar.getInstance().time)

        seedIfEmpty()
    }

    fun selectDate(date: String) {
        _selectedDate.value = date
    }

    private fun seedIfEmpty() {
        viewModelScope.launch {
            if (repository.getCount() > 0) return@launch

            Log.d("TaskCalendarDB", "DB is empty, inserting seed tasks...")

            fun offsetDate(days: Int): String {
                val cal = Calendar.getInstance()
                cal.add(Calendar.DAY_OF_MONTH, days)
                return DateUtils.toDbDate(cal.time)
            }

            val seed = listOf(
                Task(title = "Купить продукты", description = "Молоко, хлеб, яйца", date = offsetDate(0), time = "10:00", isDone = false),
                Task(title = "Сделать ДЗ", description = "Этап 6 по Android", date = offsetDate(0), time = "14:30", isDone = true),
                Task(title = "Позвонить маме", description = "Обсудить выходные", date = offsetDate(1), time = "18:00", isDone = false),
                Task(title = "Спортзал", description = "Тренировка", date = offsetDate(2), time = "19:00", isDone = false),
                Task(title = "Прочитать главу", description = "Android Calendar", date = offsetDate(4), time = "20:00", isDone = true),
                Task(title = "Оплатить интернет", description = "До 20 числа", date = offsetDate(7), time = "09:00", isDone = false)
            )

            seed.forEach {
                val newId = repository.insert(it)
                Log.d("TaskCalendarDB", "Inserted '${it.title}' with id=$newId on ${it.date}")
            }
        }
    }

    fun getTaskById(id: Int, onResult: (Task?) -> Unit) {
        viewModelScope.launch { onResult(repository.getById(id)) }
    }

    fun addTask(task: Task) {
        viewModelScope.launch {
            val newId = repository.insert(task)
            val saved = task.copy(id = newId.toInt())
            if (!saved.isDone) {
                ReminderScheduler.schedule(getApplication(), saved)
            }
        }
    }

    fun updateTask(task: Task) {
        viewModelScope.launch {
            ReminderScheduler.cancel(getApplication(), task.id)
            repository.update(task)
            if (!task.isDone) {
                ReminderScheduler.schedule(getApplication(), task)
            }
        }
    }

    fun deleteTask(task: Task) {
        viewModelScope.launch {
            ReminderScheduler.cancel(getApplication(), task.id)
            repository.delete(task)
        }
    }
}