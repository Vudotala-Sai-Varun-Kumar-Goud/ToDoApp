package com.example.todoapplication.data.repo

import com.example.todoapplication.data.local.TaskDao
import com.example.todoapplication.data.local.TaskEntity
import kotlinx.coroutines.flow.Flow

//class TaskRepository(private val dao: TaskDao) {
//    fun active(): Flow<List<TaskEntity>> = dao.observeActive()
//    fun completed(): Flow<List<TaskEntity>> = dao.observeCompleted()
//
//    suspend fun add(title: String, description: String) {
//       // dao.insert(TaskEntity(title = title.trim(), description = description.trim()))
//
//        val id = dao.insert(TaskEntity(title = title.trim(), description = description.trim()))
//        android.util.Log.d("DB_DEBUG", "Inserted Task rowId=$id")
//
//    }
//
//    suspend fun toggle(task: TaskEntity) {
//        dao.update(task.copy(isDone = !task.isDone))
//    }
//
//    suspend fun delete(task: TaskEntity) {
//        dao.delete(task)
//    }
//
//    suspend fun debugReadAll(): List<TaskEntity> = dao.getAllOnce()
//}
class TaskRepository(private val dao: TaskDao) {

    fun active(): Flow<List<TaskEntity>> = dao.observeActive()
    fun completed(): Flow<List<TaskEntity>> = dao.observeCompleted()

    suspend fun add(title: String, description: String): Long {
        val id = dao.insert(TaskEntity(title = title.trim(), description = description.trim()))
        android.util.Log.d("DB_DEBUG", "Inserted rowId=$id")
        return id
    }


    suspend fun count(): Int = dao.countTasks()

    suspend fun debugReadAll(): List<TaskEntity> = dao.getAllOnce()

    suspend fun toggle(task: TaskEntity) {
        dao.update(task.copy(isDone = !task.isDone))
    }

    suspend fun delete(task: TaskEntity) {
        dao.delete(task)
    }

//    suspend fun debugReadAll(): List<TaskEntity> = dao.getAllOnce()
//
//    suspend fun count(): Int = dao.countTasks()
}