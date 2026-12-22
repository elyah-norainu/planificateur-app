package com.planificateur.app.data

import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SubjectRepository @Inject constructor(private val dao: SubjectDao) {
    val subjects = dao.observeAll()
    val progress = dao.observeProgress()
    suspend fun save(subject: Subject) = dao.upsert(subject)
    suspend fun delete(subject: Subject) = dao.delete(subject)
}

@Singleton
class TaskRepository @Inject constructor(private val dao: TaskDao) {
    val tasks = dao.observeAll()
    suspend fun get(id: Long) = dao.getById(id)
    suspend fun save(task: StudyTask) = dao.upsert(task)
    suspend fun delete(task: StudyTask) = dao.delete(task)
    suspend fun setStatus(id: Long, status: Status) = dao.updateStatus(id, status)
}
