package com.lebediev.deadlinetracker

import com.lebediev.deadlinetracker.data.model.Course
import com.lebediev.deadlinetracker.data.model.Deadline
import com.lebediev.deadlinetracker.ui.DeadlineEditViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import java.time.LocalDate
import java.time.ZoneId
import java.util.Date

class DeadlineEditViewModelTest {
    @get:Rule val mainDispatcherRule = MainDispatcherRule()

    private val repo = FakeDeadlineRepository()
    private val zone = ZoneId.systemDefault()
    private val now = LocalDate.of(2026, 6, 1).atStartOfDay(zone).toInstant().toEpochMilli()
    private val course = Course("c1", "Mobile Applications", "MOB101", 5)

    private fun newVm(id: String? = null) = DeadlineEditViewModel(id, repo, now = { now })

    @Test fun save_withEmptyTitle_showsError_andDoesNotWrite() {
        val vm = newVm()
        vm.onCourse(course)
        vm.onDate("2026-06-15")

        vm.save()

        assertEquals("Title is required", vm.state.value.errors.title)
        assertTrue(repo.added.isEmpty())
    }

    @Test fun save_withValidInput_callsRepository_andReportsSuccess() {
        val vm = newVm()
        vm.onTitle("Report")
        vm.onCourse(course)
        vm.onDate("2026-06-15")

        vm.save()

        assertEquals(1, repo.added.size)
        assertEquals("Report", repo.added[0].title)
        assertTrue(vm.state.value.saved)
    }

    @Test fun save_whenRepositoryFails_showsReadableMessage() {
        repo.failWrites = true
        val vm = newVm()
        vm.onTitle("Report")
        vm.onCourse(course)
        vm.onDate("2026-06-15")

        vm.save()

        assertEquals("Could not save. Please try again", vm.state.value.message)
        assertFalse(vm.state.value.saved)
    }

    @Test fun save_inEditMode_updatesTheExistingDeadline() {
        repo.stored = Deadline(
            id = "d1", ownerId = "u1", courseId = "c1", courseName = "Mobile Applications",
            title = "Old", priority = "medium", done = false,
            dueDate = Date.from(LocalDate.of(2026, 6, 15).atTime(12, 0).atZone(zone).toInstant())
        )
        val vm = newVm("d1")
        vm.onTitle("New")

        vm.save()

        assertEquals(1, repo.updated.size)
        assertEquals("d1", repo.updated[0].first)
        assertEquals("New", repo.updated[0].second.title)
        assertTrue(repo.added.isEmpty())
    }
}