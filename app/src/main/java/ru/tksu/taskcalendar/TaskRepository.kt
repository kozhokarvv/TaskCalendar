package ru.tksu.taskcalendar

import androidx.lifecycle.LiveData

class TaskRepository(private val taskDao: TaskDao) {

    val allTasks: LiveData<List<Task>> = taskDao.getAll()
    val allTaskDates: LiveData<List<String>> = taskDao.observeAllTaskDates()

    fun tasksByDate(date: String): LiveData<List<Task>> = taskDao.observeTasksByDate(date)

    suspend fun insert(task: Task): Long = taskDao.insert(task)
    suspend fun update(task: Task) = taskDao.update(task)
    suspend fun delete(task: Task) = taskDao.delete(task)
    suspend fun getById(id: Int): Task? = taskDao.getById(id)
    suspend fun getCount(): Int = taskDao.getCount()
}