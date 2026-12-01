package com.norbury.taktu.data

import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Test

class OverviewHeatTest {
    /** 本周从周日起占最后一列，今天之后的格不冒充零完成。 */
    @Test fun lastColumnContainsTodayForAnyWeekday() {
        val sunday = LocalDate.parse("2026-11-29")
        for (i in 0..6) {
            val day = sunday.plusDays(i.toLong())
            assertEquals(sunday.minusWeeks(25), OverviewHeat.start(day))
            val cells = OverviewHeat.counts(day, emptyList(), emptyList())
            assertEquals(182, cells.size)
            assertEquals(OverviewHeat.NO_TASK, cells[175 + i])
            assertEquals(6 - i, cells.count { it == OverviewHeat.FUTURE })
        }
    }

    /** 只统计当天计划内的完成件数，不把未完成或孤立记录算进去。 */
    @Test fun countsOnlyScheduledCompletions() {
        val day = LocalDate.parse("2026-12-01")
        val task = Task(id = 1, name = "练习", repeatType = RepeatRule.TYPE_ONCE, anchorDate = day.toString())
        val tasks = listOf(task, task.copy(id = 2), task.copy(id = 3))
        val rec = TaskRecord(taskId = 1, dateKey = day.toString(), completed = true)
        val records = listOf(rec, rec.copy(taskId = 2), rec.copy(taskId = 3, completed = false), rec.copy(taskId = 4))
        assertEquals(2, OverviewHeat.counts(day, tasks, records)[177])
        assertEquals(0, OverviewHeat.counts(day, tasks, emptyList())[177])
    }
}
