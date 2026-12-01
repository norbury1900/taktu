package com.norbury.taktu.data

/** 今日每项任务只占一份；未完成任务保留最早未确认时刻，方便随时钟更新。 */
data class TodayDistribution(val done: Int, val pendingMinutes: List<Int>) {
    /** 目标分钟一到便计入，不把提前提醒当作到点。 */
    fun dueAt(minute: Int): Int = pendingMinutes.count { it <= minute }

    companion object {
        /** 使用首页相同的计划日过滤，并沿用任务自身的完成规则。 */
        fun from(tasks: List<Task>, records: Map<Long, TaskRecord>, day: String, weekday: Int): TodayDistribution {
            var done = 0
            val pending = mutableListOf<Int>()
            for (task in tasks) {
                if (!RepeatRule.shouldTriggerTask(task, day, weekday)) continue
                val record = records[task.id]
                if (task.allTimesConfirmed(record)) {
                    done++
                } else {
                    pending += task.timesOn(day)[task.earliestUnconfirmed(record)]
                }
            }
            return TodayDistribution(done, pending)
        }
    }
}
