package com.example.todoapplication.data.repo

import com.example.todoapplication.data.local.TaskDao
import com.example.todoapplication.data.local.TaskEntity
import kotlinx.coroutines.flow.Flow

class TaskRepository(private val dao: TaskDao) {

    fun active(): Flow<List<TaskEntity>> = dao.observeActive()
    fun completed(): Flow<List<TaskEntity>> = dao.observeCompleted()

    suspend fun add(
        title: String,
        description: String,
        priority: String,
        dueDateTimeMillis: Long?,
        reminderEnabled: Boolean
    ): Long {
        val id = dao.insert(
            TaskEntity(
                title = title.trim(),
                description = description.trim(),
                priority = priority,
                dueDateTimeMillis = dueDateTimeMillis,
                reminderEnabled = reminderEnabled
            )
        )
        android.util.Log.d("DB_DEBUG", "Inserted rowId=$id")
        return id
    }

    suspend fun update(task: TaskEntity) = dao.update(task)

    suspend fun getById(id: Long): TaskEntity? = dao.getById(id)

    suspend fun count(): Int = dao.countTasks()
    suspend fun debugReadAll(): List<TaskEntity> = dao.getAllOnce()

    suspend fun toggle(task: TaskEntity) {
        dao.update(task.copy(isDone = !task.isDone))
    }

    suspend fun delete(task: TaskEntity) {
        dao.delete(task)
    }

    suspend fun deleteByIds(ids: List<Long>) {
        if (ids.isNotEmpty()) {
            dao.deleteByIds(ids)
        }
    }

    suspend fun deleteAllActive() {
        dao.deleteAllActive()
    }

    suspend fun deleteAllCompleted() {
        dao.deleteAllCompleted()
    }
}