package com.lebediev.deadlinetracker

import com.lebediev.deadlinetracker.validation.DeadlineValidator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.LocalDate
import java.time.ZoneId

class DeadlineValidatorTest {
    private val now = LocalDate.of(2026, 6, 1).atStartOfDay(ZoneId.systemDefault())
        .toInstant().toEpochMilli()

    @Test fun validate_withValidInput_hasNoErrors() {
        val e = DeadlineValidator.validate("Report", "c1", "2026-06-15", "high", false, now)
        assertFalse(e.hasErrors())
    }

    @Test fun validateTitle_whenBlank_returnsError() {
        assertEquals("Title is required", DeadlineValidator.validateTitle("   "))
    }

    @Test fun validateTitle_with100Characters_isAccepted() {
        assertNull(DeadlineValidator.validateTitle("a".repeat(100)))
    }

    @Test fun validateTitle_with101Characters_returnsError() {
        assertEquals("Maximum 100 characters", DeadlineValidator.validateTitle("a".repeat(101)))
    }

    @Test fun validateCourse_whenEmpty_returnsError() {
        assertEquals("Pick a course", DeadlineValidator.validateCourse(""))
    }

    @Test fun validateDueDate_withWrongFormat_returnsError() {
        assertEquals("Use the format yyyy-mm-dd", DeadlineValidator.validateDueDate("15.06.2026", false, now))
    }

    @Test fun validateDueDate_inThePastAndNotDone_returnsError() {
        val result = DeadlineValidator.validateDueDate("2026-05-31", false, now)
        assertEquals("Date is in the past. Pick a later date or mark it done", result)
    }

    @Test fun validateDueDate_inThePastButDone_isAccepted() {
        assertNull(DeadlineValidator.validateDueDate("2026-05-31", true, now))
    }

    @Test fun validatePriority_withUnknownValue_returnsError() {
        assertEquals("Pick a priority", DeadlineValidator.validatePriority("urgent"))
    }
}