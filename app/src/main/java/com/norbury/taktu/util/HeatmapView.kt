package com.norbury.taktu.util

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.util.AttributeSet
import android.view.View
import androidx.core.content.ContextCompat
import androidx.core.graphics.ColorUtils
import com.norbury.taktu.R
import com.norbury.taktu.data.OverviewHeat

/**
 * GitHub 风格贡献热力图（v3.34.72）：7 行（周日→周六）× 26 列（周），
 * 一格 = 一天，红色深浅 = 当天完成度（该做的任务里完成了几件）。
 * 纯 onDraw 自绘——182 个格子没必要上 RecyclerView。
 */
class HeatmapView(context: Context, attrs: AttributeSet? = null) : View(context, attrs) {

    private var values: List<Int> = emptyList()

    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)

    /** 分钟更新不改变历史数据，避免无意义的重绘。 */
    fun setData(counts: List<Int>) {
        if (counts == values) return
        values = counts
        contentDescription = context.getString(R.string.overview_heat_desc, counts.count { it > 0 })
        invalidate()
    }

    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()

    override fun onMeasure(widthSpec: Int, heightSpec: Int) {
        val w = MeasureSpec.getSize(widthSpec)
        val gap = dp(2)
        setMeasuredDimension(w, 7 * cell(w, gap) + 6 * gap)
    }

    private fun cell(width: Int, gap: Int): Int =
        ((width - gap * 25) / 26).coerceIn(1, dp(14))

    override fun onDraw(canvas: Canvas) {
        val gap = dp(2).toFloat()
        val c = cell(width, dp(2)).toFloat()
        val accent = ContextCompat.getColor(context, R.color.accent_on)
        values.forEachIndexed { i, count ->
            if (count == OverviewHeat.FUTURE) return@forEachIndexed
            val alpha = when {
                count < 0 -> 0x21
                count == 0 -> 0x49
                count == 1 -> 0x8C
                count == 2 -> 0xBF
                else -> 0xFF
            }
            paint.color = ColorUtils.setAlphaComponent(accent, alpha)
            val l = (i / 7) * (c + gap)
            val t = (i % 7) * (c + gap)
            canvas.drawRoundRect(l, t, l + c, t + c, dp(3).toFloat(), dp(3).toFloat(), paint)
        }
    }
}
