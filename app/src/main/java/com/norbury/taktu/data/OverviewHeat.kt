package com.norbury.taktu.data

import java.time.DayOfWeek
import java.time.LocalDate
import java.time.temporal.TemporalAdjusters

/** 以周日为列首；最后一列包含今天，未来格不着色。 */
object OverviewHeat {
    const val WEEKS = 26
    const val NO_TASK = -1
    const val FUTURE = -2

    /** 取含本周在内的 26 周，而不是从 181 天前再向前取整周。 */
    fun start(today: LocalDate): LocalDate =
        today.with(TemporalAdjusters.previousOrSame(DayOfWeek.SUNDAY)).minusWeeks(WEEKS - 1L)

    /** 沿用统计页的任务保留规则与完成记录口径，按列输出每日完成件数。 */
    fun counts(today: LocalDate, tasks: List<Task>, records: List<TaskRecord>): List<Int> {
        val first = start(today)
        val active = tasks.filter { StatsRetention.keepInStats(it, today.toString()) }
        val completed = records.filter { it.completed }.groupBy { it.dateKey }
            .mapValues { (_, rows) -> rows.mapTo(HashSet()) { it.taskId } }
        return List(WEEKS * 7) { i ->
            val day = first.plusDays(i.toLong())
            if (day > today) return@List FUTURE
            val key = day.toString()
            val dow = i % 7 + 1
            var count = NO_TASK
            for (task in active) {
                if (!RepeatRule.shouldTriggerTask(task, key, dow)) continue
                if (count == NO_TASK) count = 0
                if (completed[key]?.contains(task.id) == true) count++
            }
            count
        }
    }
}
