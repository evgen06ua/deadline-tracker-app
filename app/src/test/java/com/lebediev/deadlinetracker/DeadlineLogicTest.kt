package com.lebediev.deadlinetracker

import com.lebediev.deadlinetracker.data.model.Deadline
import com.lebediev.deadlinetracker.logic.DeadlineFilter
import com.lebediev.deadlinetracker.logic.DeadlineStatsCalculator
import com.lebediev.deadlinetracker.logic.StatusFilter
import org.junit.Assert.assertEquals
import org.junit.Test
import java.util.Date

class DeadlineLogicTest {
    private fun d(title: String, course: String, done: Boolean = false, due: Date? = null) =
        Deadline(id = title, title = title, courseName = course, done = done, dueDate = due)

    @Test fun search_ignoresLetterCase_andMatchesTitle() {
        val list = listOf(d("Final Report", "Databases"), d("Quiz", "Web"))
        val result = DeadlineFilter.search(list, "REPORT")
        assertEquals(1, result.size)
        assertEquals("Final Report", result[0].title)
    }

    @Test fun search_matchesCourseName() {
        val list = listOf(d("A", "Databases"), d("B", "Web Development"))
        assertEquals(1, DeadlineFilter.search(list, "web").size)
    }

    @Test fun search_withEmptyQuery_returnsAll() {
        val list = listOf(d("A", "X"), d("B", "Y"))
        assertEquals(2, DeadlineFilter.search(list, "  ").size)
    }

    @Test fun stats_countsUpcomingOverdueAndDone() {
        val now = Date()
        val list = listOf(
            d("done", "X", done = true, due = Date(now.time - 86_400_000)),
            d("late", "X", due = Date(now.time - 86_400_000)),
            d("soon", "X", due = Date(now.time + 86_400_000))
        )
        val stats = DeadlineStatsCalculator.compute(list, now)
        assertEquals(1, stats.upcoming)
        assertEquals(1, stats.overdue)
        assertEquals(1, stats.done)
    }

    @Test fun statusFilter_whenHidingDone_removesDoneItems() {
        val list = listOf(d("A", "X", done = true), d("B", "X"))
        val result = StatusFilter.visible(list, hideDone = true)
        assertEquals(1, result.size)
        assertEquals("B", result[0].title)
    }

    @Test fun statusFilter_whenNotHiding_keepsEverything() {
        val list = listOf(d("A", "X", done = true), d("B", "X"))
        assertEquals(2, StatusFilter.visible(list, hideDone = false).size)
    }
}