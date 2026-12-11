package com.upcpocket.app.weizhen

import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [28, 29, 30])
class WeizhenCompatWireTest {
    @Test fun preservesValidCourseSummaryIncludingUnknownTotal() {
        val rows = listOf(ObservedCourseSummary("course_1", "课程", 2, 4), ObservedCourseSummary("course_2","另一课程",0,null))
        assertEquals(rows, WeizhenCompatWire.decode(WeizhenCompatWire.encode(rows)))
    }
    @Test fun rejectsDuplicateInvalidAndOversizedBatches() {
        val row = ObservedCourseSummary("course", "课程", 2, 4)
        assertNull(WeizhenCompatWire.decode(WeizhenCompatWire.encode(listOf(row,row))))
        assertNull(WeizhenCompatWire.decode(WeizhenCompatWire.encode(listOf(row.copy(unfinished = -1)))))
        assertNull(WeizhenCompatWire.decode(WeizhenCompatWire.encode(listOf(row.copy(observedTotal = 1)))))
        assertNull(WeizhenCompatWire.decode(WeizhenCompatWire.encode((1..81).map { row.copy(courseId="c$it") })))
        assertNull(WeizhenCompatWire.decode(" ".repeat(64001)))
        assertNull(WeizhenCompatWire.decode("[]")); assertNull(WeizhenCompatWire.decode("broken"))
    }
}
