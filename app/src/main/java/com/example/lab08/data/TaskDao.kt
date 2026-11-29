package com.example.lab08.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface TaskDao {
    @Query("SELECT * FROM tasks ORDER BY id DESC")
    fun observeTasks(): Flow<List<Task>>

    @Insert
    suspend fun insertTask(task: Task)

    @Query("UPDATE tasks SET is_completed = NOT is_completed WHERE id = :id")
    suspend fun toggleCompletion(id: Int)

    @Query("UPDATE tasks SET description = :description WHERE id = :id")
    suspend fun updateTask(id: Int, description: String)

    @Query("DELETE FROM tasks WHERE id = :id")
    suspend fun deleteTask(id: Int)

    @Query("DELETE FROM tasks")
    suspend fun deleteAllTasks()
}
