package com.norbury.taktu.sheet

import android.app.Activity
import android.view.Gravity
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.content.ContextCompat
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.button.MaterialButton
import com.norbury.taktu.R
import com.norbury.taktu.util.ButtonTuner

/**
 * 「间隔循环」的间隔选择（v3.34.148）。
 *
 * 以前弹窗里还有开始时刻 / 响到，和外面卡片的「开始时间 / 截止时间」重复配置同一个
 * 窗口 —— 现在窗口边界只在卡片上设，弹窗只管「每隔多少分钟」。
 *
 * @param onChanged (stepMin) —— 间隔变化时回调，调用方负责重绘
 */
class IntervalConfigSheet(
    private val activity: Activity,
    private var step: Int,
    private val onChanged: (Int) -> Unit
) : BottomSheetDialog(activity) {

    private val d = activity.resources.displayMetrics.density

    private lateinit var stepBtn: MaterialButton

    init {
        buildContent()
    }

    private fun buildContent() {
        val textSub = ContextCompat.getColor(activity, R.color.app_text_sub)

        val root = LinearLayout(activity).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.WRAP_CONTENT
            )
            setPadding((20 * d).toInt(), (4 * d).toInt(), (20 * d).toInt(), (14 * d).toInt())
        }

        root.addView(TextView(activity).apply {
            text = activity.getString(R.string.time_mode_interval)
            textSize = 19f
            gravity = Gravity.CENTER
            setTextColor(ContextCompat.getColor(activity, R.color.app_text))
        }, LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        ).apply { bottomMargin = (10 * d).toInt() })

        stepBtn = valueButton { pickStep() }
        root.addView(fieldRow(activity.getString(R.string.iv_step_label), stepBtn))

        root.addView(TextView(activity).apply {
            text = "从窗口开始时刻起，每隔这么久响一次；星期 / 日期规则照常生效"
            textSize = 12f
            setTextColor(textSub)
        }, LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        ).apply { topMargin = (6 * d).toInt() })

        val done = MaterialButton(activity).apply {
            text = activity.getString(R.string.sheet_action_ok)
        }
        done.setOnClickListener { dismiss() }
        root.addView(done, LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        ).apply { topMargin = (16 * d).toInt() })

        setContentView(Sheets.frost(activity, root))
        ButtonTuner.tune(root)
        refresh()

        setOnShowListener { Sheets.forceExpanded(it as BottomSheetDialog) }
    }

    private fun fieldRow(label: String, value: MaterialButton): LinearLayout =
        LinearLayout(activity).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(0, (6 * d).toInt(), 0, (6 * d).toInt())
            addView(TextView(activity).apply {
                text = label
                textSize = 14f
                setTextColor(ContextCompat.getColor(activity, R.color.app_text))
            }, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f))
            addView(value)
        }

    private fun valueButton(onClick: () -> Unit): MaterialButton =
        MaterialButton(
            activity, null,
            com.google.android.material.R.attr.materialButtonOutlinedStyle
        ).apply {
            isAllCaps = false
            insetTop = 0
            insetBottom = 0
            layoutParams = LinearLayout.LayoutParams(
                (110 * d).toInt(), (44 * d).toInt()
            )
            setOnClickListener { onClick() }
        }

    private fun pickStep() {
        IntervalSheet(activity, step) { m ->
            step = m
            refresh()
        }.show()
    }

    private fun refresh() {
        stepBtn.text = IntervalSheet.label(step)
        onChanged(step)
    }
}
