package ru.tksu.taskcalendar

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update

@Dao
interface TaskDao {

    @Insert
    suspend fun insert(task: Task): Long

    @Update
    suspend fun update(task: Task)

    @Delete
    suspend fun delete(task: Task)

    @Query("SELECT * FROM tasks ORDER BY date, time")
    fun getAll(): LiveData<List<Task>>

    @Query("SELECT * FROM tasks WHERE id = :id")
    suspend fun getById(id: Int): Task?

    @Query("SELECT * FROM tasks WHERE date = :date ORDER BY time")
    fun observeTasksByDate(date: String): LiveData<List<Task>>

    @Query("SELECT DISTINCT date FROM tasks")
    fun observeAllTaskDates(): LiveData<List<String>>

    @Query("SELECT COUNT(*) FROM tasks")
    suspend fun getCount(): Int
}