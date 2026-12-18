package com.lebediev.deadlinetracker

import com.lebediev.deadlinetracker.data.DeadlineRepository
import com.lebediev.deadlinetracker.data.model.Course
import com.lebediev.deadlinetracker.data.model.Deadline
import com.lebediev.deadlinetracker.data.model.DeadlineInput
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow

class FakeDeadlineRepository : DeadlineRepository {
    val deadlines = MutableStateFlow<List<Deadline>>(emptyList())
    var courses = listOf(Course("c1", "Mobile Applications", "MOB101", 5))
    var stored: Deadline? = null
    var failWrites = false

    val added = mutableListOf<DeadlineInput>()
    val updated = mutableListOf<Pair<String, DeadlineInput>>()
    val deleted = mutableListOf<String>()

    override fun observeMyDeadlines(): Flow<List<Deadline>> = deadlines

    override suspend fun getDeadline(id: String): Result<Deadline> {
        val d = stored
        return if (d != null) Result.success(d) else Result.failure(IllegalStateException("none"))
    }

    override suspend fun getCourses(): Result<List<Course>> = Result.success(courses)

    override suspend fun addDeadline(input: DeadlineInput): Result<String> {
        if (failWrites) return Result.failure(IllegalStateException("fail"))
        added.add(input)
        return Result.success("new-id")
    }

    override suspend fun updateDeadline(id: String, input: DeadlineInput): Result<Unit> {
        if (failWrites) return Result.failure(IllegalStateException("fail"))
        updated.add(id to input)
        return Result.success(Unit)
    }

    override suspend fun deleteDeadline(id: String): Result<Unit> {
        if (failWrites) return Result.failure(IllegalStateException("fail"))
        deleted.add(id)
        return Result.success(Unit)
    }
}