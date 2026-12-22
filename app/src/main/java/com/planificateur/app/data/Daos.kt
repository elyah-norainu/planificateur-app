package com.planificateur.app.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface SubjectDao {
    @Query("SELECT * FROM subjects ORDER BY name COLLATE NOCASE")
    fun observeAll(): Flow<List<Subject>>

    @Query(
        """SELECT s.id AS id, s.name AS name, COUNT(t.id) AS total,
           COALESCE(SUM(CASE WHEN t.status = 'DONE' THEN 1 ELSE 0 END), 0) AS done
           FROM subjects s LEFT JOIN tasks t ON t.subjectId = s.id
           GROUP BY s.id ORDER BY s.name COLLATE NOCASE"""
    )
    fun observeProgress(): Flow<List<SubjectProgress>>

    @Upsert suspend fun upsert(subject: Subject)
    @Delete suspend fun delete(subject: Subject)
}

@Dao
interface TaskDao {
    @Transaction
    @Query("SELECT * FROM tasks")
    fun observeAll(): Flow<List<TaskWithSubject>>

    @Query("SELECT * FROM tasks WHERE id = :id")
    suspend fun getById(id: Long): StudyTask?

    @Query("UPDATE tasks SET status = :status WHERE id = :id")
    suspend fun updateStatus(id: Long, status: Status)

    @Upsert suspend fun upsert(task: StudyTask)
    @Delete suspend fun delete(task: StudyTask)
}
