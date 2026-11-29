package com.example.lab08.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface TaskDao {
    @Query("SELECT * FROM tasks ORDER BY id")
    fun observeTasks(): Flow<List<Task>>

    @Insert
    suspend fun insertTask(task: Task)

    @Query("UPDATE tasks SET is_completed = NOT is_completed WHERE id = :id")
    suspend fun toggleCompletion(id: Int)

    @Query("DELETE FROM tasks")
    suspend fun deleteAllTasks()
}
