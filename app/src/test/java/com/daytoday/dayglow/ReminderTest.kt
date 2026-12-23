package com.daytoday.dayglow

import com.daytoday.dayglow.data.mlAfter
import com.daytoday.dayglow.reminder.nextSlot
import com.daytoday.dayglow.reminder.shouldNotify
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDateTime

class ReminderTest {
    private fun at(day: Int, hour: Int, minute: Int = 0) = LocalDateTime.of(2026, 12, day, hour, minute)

    @Test
    fun slotsRunEveryTwoHoursFromNineToNine() {
        assertEquals(at(23, 9), nextSlot(at(23, 6)))
        assertEquals(at(23, 11), nextSlot(at(23, 9)))
        assertEquals(at(23, 21), nextSlot(at(23, 20, 59)))
        assertEquals(at(24, 9), nextSlot(at(23, 21)))
    }

    @Test
    fun intakeResetsOnANewDayAndNeverGoesNegative() {
        assertEquals(750, mlAfter(storedDay = 5, storedMl = 500, today = 5, deltaMl = 250))
        assertEquals(250, mlAfter(storedDay = 4, storedMl = 500, today = 5, deltaMl = 250))
        assertEquals(0, mlAfter(storedDay = 5, storedMl = 0, today = 5, deltaMl = -250))
    }

    @Test
    fun notifiesOnlyInWakingHoursBelowGoal() {
        assertTrue(shouldNotify(goalReached = false, hour = 9))
        assertTrue(shouldNotify(goalReached = false, hour = 21))
        assertFalse(shouldNotify(goalReached = false, hour = 22))
        assertFalse(shouldNotify(goalReached = true, hour = 12))
    }
}
