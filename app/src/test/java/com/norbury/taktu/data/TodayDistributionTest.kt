package com.norbury.taktu.data

import org.junit.Assert.assertEquals
import org.junit.Test
import java.util.Calendar

class TodayDistributionTest {
    private val day = "2026-12-01"
    private val task = Task(id = 1, name = "训练", repeatType = RepeatRule.TYPE_ONCE,
        anchorDate = day, timeSpec = "480,1080")
    private val record = TaskRecord(taskId = 1, dateKey = day, completed = false, checkedItems = "t0")

    /** 多时刻任务只算一项，早间确认后要等到晚间目标才标红。 */
    @Test fun partialTaskMovesAtNextTarget() {
        val counts = TodayDistribution.from(listOf(task), mapOf(1L to record), day, Calendar.TUESDAY)
        assertEquals(listOf(1080), counts.pendingMinutes)
        assertEquals(0, counts.dueAt(1079))
        assertEquals(1, counts.dueAt(1080))
    }

    /** 择一确认直接归完成，其他日期的任务不占图表份额。 */
    @Test fun doneAndOutsideSchedule() {
        val future = task.copy(id = 2, anchorDate = "2026-12-02")
        val counts = TodayDistribution.from(listOf(task.copy(eitherMode = true), future),
            mapOf(1L to record), day, Calendar.TUESDAY)
        assertEquals(TodayDistribution(1, emptyList()), counts)
        assertEquals(TodayDistribution(0, emptyList()),
            TodayDistribution.from(listOf(future), emptyMap(), day, Calendar.TUESDAY))
    }
}
