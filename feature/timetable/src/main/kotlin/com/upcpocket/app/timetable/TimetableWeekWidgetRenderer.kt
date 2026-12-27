package com.upcpocket.app.timetable

import android.app.PendingIntent
import android.content.Context
import android.content.res.Configuration
import android.util.TypedValue
import android.view.View
import android.widget.RemoteViews
import com.upcpocket.app.designsystem.R as DesignSystemR
import com.upcpocket.app.designsystem.WidgetAppearance
import com.upcpocket.app.designsystem.WidgetRenderSupport
import com.upcpocket.app.feature.timetable.R
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZonedDateTime

data class TimetableWeekWidgetActions(
    val openApp: PendingIntent,
    val prevWeek: PendingIntent? = null,
    val nextWeek: PendingIntent? = null,
    val jumpToday: PendingIntent? = null,
)

/**
 * 「本周课表」RemoteViews 渲染器（4×4 日历网格）。
 *
 * 只接收七日日期/课程名/地点/色槽/节次和显式 PendingIntent；不读账号、不联网、不写缓存。
 * 顶部展示月份与周次并支持本地周切换；7 列（周日–周六）× 每节一行，今日日期带实心圆徽标。
 * 缺日、冲突、学期外、读取失败、无账号、恢复与清理分别呈现，绝不把缺数据伪装成“全周无课”。
 */
object TimetableWeekWidgetRenderer {

    private val ZONE: ZoneId = TIMETABLE_ZONE

    private val WEEKDAY_IDS = intArrayOf(
        R.id.widget_timetable_week_col_weekday_0,
        R.id.widget_timetable_week_col_weekday_1,
        R.id.widget_timetable_week_col_weekday_2,
        R.id.widget_timetable_week_col_weekday_3,
        R.id.widget_timetable_week_col_weekday_4,
        R.id.widget_timetable_week_col_weekday_5,
        R.id.widget_timetable_week_col_weekday_6,
    )

    private val DATE_IDS = intArrayOf(
        R.id.widget_timetable_week_col_date_0,
        R.id.widget_timetable_week_col_date_1,
        R.id.widget_timetable_week_col_date_2,
        R.id.widget_timetable_week_col_date_3,
        R.id.widget_timetable_week_col_date_4,
        R.id.widget_timetable_week_col_date_5,
        R.id.widget_timetable_week_col_date_6,
    )

    private val columns = intArrayOf(
        R.id.week_column_0,
        R.id.week_column_1,
        R.id.week_column_2,
        R.id.week_column_3,
        R.id.week_column_4,
        R.id.week_column_5,
        R.id.week_column_6,
    )
    private val spans = intArrayOf(
        R.layout.week_span_1,
        R.layout.week_span_2,
        R.layout.week_span_3,
        R.layout.week_span_4,
        R.layout.week_span_5,
        R.layout.week_span_6,
        R.layout.week_span_7,
        R.layout.week_span_8,
        R.layout.week_span_9,
        R.layout.week_span_10,
        R.layout.week_span_11,
        R.layout.week_span_12,
        R.layout.week_span_13,
        R.layout.week_span_14,
    )

    private val WEEKDAY_LABELS = arrayOf("日", "一", "二", "三", "四", "五", "六")

    fun render(
        context: Context,
        snapshot: TimetableWeekWidgetSnapshot,
        layout: TimetableWeekWidgetLayout = TimetableWeekWidgetLayout(),
        openIntent: PendingIntent,
        appearance: WidgetAppearance = WidgetAppearance.SOLID,
        now: ZonedDateTime = ZonedDateTime.now(ZONE),
    ): RemoteViews = render(
        context = context,
        snapshot = snapshot,
        layout = layout,
        actions = TimetableWeekWidgetActions(openApp = openIntent),
        appearance = appearance,
        now = now,
    )

    fun render(
        context: Context,
        snapshot: TimetableWeekWidgetSnapshot,
        layout: TimetableWeekWidgetLayout = TimetableWeekWidgetLayout(),
        actions: TimetableWeekWidgetActions,
        appearance: WidgetAppearance = WidgetAppearance.SOLID,
        now: ZonedDateTime = ZonedDateTime.now(ZONE),
        agenda: TimetableWidgetAgenda? = null,
    ): RemoteViews {
        val views = timetableViews(context, R.layout.widget_timetable_week, R.id.widget_timetable_week_root)
        WidgetRenderSupport.applyAppearance(views, R.id.widget_timetable_week_root, appearance)
        views.setOnClickPendingIntent(R.id.widget_timetable_week_root, actions.openApp)
        val agendaIds = intArrayOf(R.id.widget_timetable_week_agenda_0, R.id.widget_timetable_week_agenda_1,
            R.id.widget_timetable_week_agenda_2, R.id.widget_timetable_week_agenda_3,
            R.id.widget_timetable_week_agenda_4, R.id.widget_timetable_week_agenda_5, R.id.widget_timetable_week_agenda_6)
        var hasAgenda = false
        agendaIds.forEachIndexed { index, id ->
            val date = snapshot.weekStart.plusDays(index.toLong())
            val fullLabel = agenda?.label(date)
            val count = agenda?.on(date)?.size ?: 0
            val label = if (layout.compactAgenda && count > 0) "日程$count" else fullLabel
            views.setContentDescription(id, fullLabel.orEmpty())
            views.setTextViewTextSize(id, TypedValue.COMPLEX_UNIT_DIP, if (layout.compact) 7.5f else 9f)
            if (label != null) hasAgenda = true
            views.setTextViewText(id, label.orEmpty())
            WidgetRenderSupport.setTextColor(context, views, id, appearance.textColorResource(DesignSystemR.color.widget_primary))
        }
        views.setViewVisibility(R.id.widget_timetable_week_agenda_row, if (hasAgenda) View.VISIBLE else View.GONE)
        views.setOnClickPendingIntent(
            R.id.widget_timetable_week_title_box,
            if (snapshot.weekOffset != 0) (actions.jumpToday ?: actions.openApp) else actions.openApp,
        )
        views.setOnClickPendingIntent(
            R.id.widget_timetable_week_btn_prev,
            actions.prevWeek ?: actions.openApp,
        )
        views.setOnClickPendingIntent(
            R.id.widget_timetable_week_btn_next,
            actions.nextWeek ?: actions.openApp,
        )

        val primary = appearance.textColorResource(DesignSystemR.color.widget_primary)
        val secondary = appearance.textColorResource(DesignSystemR.color.widget_secondary)
        val tertiary = appearance.textColorResource(DesignSystemR.color.widget_tertiary)
        val error = appearance.textColorResource(DesignSystemR.color.widget_error)
        val todayBadgeText = R.color.widget_timetable_today_badge_text
        val dark = appearance != WidgetAppearance.FROSTED_GLASS &&
            (context.resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK) ==
            Configuration.UI_MODE_NIGHT_YES

        views.setViewVisibility(
            R.id.widget_timetable_week_header,
            if (layout.showHeader) View.VISIBLE else View.GONE,
        )
        if (android.os.Build.VERSION.SDK_INT >= 31) views.setColorStateList(R.id.widget_timetable_week_btn_prev, "setImageTintList", primary)
        if (android.os.Build.VERSION.SDK_INT >= 31) views.setColorStateList(R.id.widget_timetable_week_btn_next, "setImageTintList", primary)

        views.setTextViewText(R.id.widget_timetable_week_title, formatMonthTitle(snapshot.weekStart))
        WidgetRenderSupport.setTextColor(context, views, R.id.widget_timetable_week_title, primary)
        views.setTextViewTextSize(
            R.id.widget_timetable_week_title,
            TypedValue.COMPLEX_UNIT_SP,
            (if (layout.compact) 14f else 16f) * layout.textScale,
        )
        views.setViewVisibility(
            R.id.widget_timetable_week_range,
            if (layout.showHeader && layout.showSubtitle) View.VISIBLE else View.GONE,
        )
        views.setTextViewText(R.id.widget_timetable_week_range, formatWeekSubtitle(snapshot))
        WidgetRenderSupport.setTextColor(context, views, R.id.widget_timetable_week_range, secondary)
        views.setTextViewTextSize(
            R.id.widget_timetable_week_range,
            TypedValue.COMPLEX_UNIT_SP,
            11f * layout.textScale,
        )

        val today = now.withZoneSameInstant(ZONE).toLocalDate()
        for (col in 0 until 7) {
            val date = snapshot.weekStart.plusDays(col.toLong())
            val isToday = date == today
            views.setTextViewText(WEEKDAY_IDS[col], WEEKDAY_LABELS[col])
            WidgetRenderSupport.setTextColor(context, views, WEEKDAY_IDS[col], secondary)
            views.setTextViewTextSize(
                WEEKDAY_IDS[col],
                TypedValue.COMPLEX_UNIT_SP,
                (if (layout.dense) 9.5f else 10.5f) * layout.textScale,
            )
            views.setTextViewText(DATE_IDS[col], date.dayOfMonth.toString())
            views.setTextViewTextSize(
                DATE_IDS[col],
                TypedValue.COMPLEX_UNIT_SP,
                (if (layout.dense) 11f else 12f) * layout.textScale,
            )
            if (isToday) {
                views.setInt(DATE_IDS[col], "setBackgroundResource", R.drawable.widget_timetable_today_circle)
                WidgetRenderSupport.setTextColor(context, views, DATE_IDS[col], todayBadgeText)
            } else {
                views.setInt(DATE_IDS[col], "setBackgroundResource", 0)
                WidgetRenderSupport.setTextColor(context, views, DATE_IDS[col], primary)
            }
        }

        views.removeAllViews(R.id.week_periods)
        columns.forEach { views.removeAllViews(it) }
        views.setViewVisibility(R.id.widget_timetable_week_days, View.GONE)
        views.setViewVisibility(R.id.widget_timetable_week_state, View.GONE)
        views.setViewVisibility(R.id.widget_timetable_week_footer, View.GONE)

        if (snapshot.days.size != 7 ||
            snapshot.status == TimetableWeekWidgetStatus.NEEDS_SYNC ||
            snapshot.status == TimetableWeekWidgetStatus.CONFLICT ||
            snapshot.status == TimetableWeekWidgetStatus.READ_ERROR ||
            snapshot.status == TimetableWeekWidgetStatus.OUTSIDE_TERM ||
            snapshot.status == TimetableWeekWidgetStatus.NO_ACCOUNT ||
            snapshot.status == TimetableWeekWidgetStatus.ACCOUNT_LOADING ||
            snapshot.status == TimetableWeekWidgetStatus.CLEANUP ||
            snapshot.status == TimetableWeekWidgetStatus.READING
        ) {
            showState(context, views, snapshot, secondary, error)
            return views
        }

        // One row per lesson period. Drop only unused late-evening rows.
        val last = snapshot.days.maxOf { day -> day.courses.maxOfOrNull { it.endPeriod } ?: 0 }
        val count = maxOf(10, last)
        val body = layout.gridHeightDp - (if (hasAgenda) 15 else 0) -
            (if (footerText(context, snapshot, layout) != null) 17 else 0)
        for (i in 1..count) {
            val rule = RemoteViews(context.packageName, R.layout.week_period)
            rule.setTextViewText(R.id.week_index, i.toString())
            rule.setTextViewTextSize(R.id.week_index, TypedValue.COMPLEX_UNIT_DIP,
                (body.toFloat() / count * .72f).coerceIn(4.5f, 9.5f))
            WidgetRenderSupport.setTextColor(context, rule, R.id.week_index, secondary)
            views.addView(R.id.week_periods, rule)
        }
        snapshot.days.forEachIndexed { index, day ->
            fun block(periods: Int, configure: RemoteViews.() -> Unit = {}) {
                if (periods <= 0) return
                val block = RemoteViews(context.packageName, spans[periods - 1])
                block.configure()
                views.addView(columns[index], block)
            }
            val label = when (day.state) {
                TimetableWeekWidgetDayState.UNSYNCED -> R.string.widget_timetable_week_day_unsynced
                TimetableWeekWidgetDayState.OUTSIDE_TERM -> R.string.widget_timetable_week_day_outside_term
                TimetableWeekWidgetDayState.CONFLICT -> R.string.widget_timetable_week_day_conflict
                else -> null
            }
            if (label != null) {
                block(3) {
                    setInt(R.id.week_lesson, "setBackgroundResource", widgetStatusTileDrawable(dark))
                    setViewVisibility(R.id.week_lesson_period, View.GONE)
                    setViewVisibility(R.id.week_lesson_room, View.GONE)
                    setInt(R.id.week_lesson_name, "setMaxLines", 2)
                    setTextViewText(R.id.week_lesson_name, context.getString(label))
                    WidgetRenderSupport.setTextColor(context, this, R.id.week_lesson_name,
                        if (day.state == TimetableWeekWidgetDayState.CONFLICT) error else secondary)
                }
                block(count - 3)
                return@forEachIndexed
            }
            // Adjacent, independent lessons stay separate. Only actual overlaps share a tile.
            val events = day.courses.sortedBy { it.startPeriod }
            var cursor = 1
            var k = 0
            while (k < events.size) {
                val first = k
                val course = events[k++]
                var end = course.endPeriod
                while (k < events.size && events[k].startPeriod <= end) {
                    end = maxOf(end, events[k++].endPeriod)
                }
                block(course.startPeriod - cursor)
                val n = end - course.startPeriod + 1
                val extra = k - first - 1
                val h = n * body / count
                val palette = widgetCourseTileColors(course.colorSlot)
                block(n) {
                    setCourseTileBackground(R.id.week_lesson, palette.fill)
                    setContentDescription(R.id.week_lesson, events.subList(first, k).joinToString("；") {
                        listOfNotNull(it.name, it.periodLabel, it.location).joinToString("，")
                    })
                    val period = if (extra == 0) course.compactPeriodLabel else
                        if (n == 1) "${course.startPeriod}节" else "${course.startPeriod}–${end}节"
                    val title = if (extra > 0) "+$extra " + course.name else course.name
                    val room = if (h >= 32 && layout.showLocation) course.location.orEmpty() else ""
                    val small = layout.compact || h < 35
                    val onlyTitle = h < 21
                    val twoLines = h >= 37
                    val titleSize = when {
                        h < 14 -> ((h - 3) * .8f).coerceIn(5.5f, 7.5f)
                        h >= 48 -> 9f
                        twoLines -> if (layout.compact) 7.1f else 7.4f
                        small -> 8.1f
                        else -> 8.5f
                    }
                    val range = if (period.length > 4 || layout.compact && h < 28)
                        period.removeSuffix("节") else period
                    fun text(id: Int, value: String, dp: Float) {
                        setTextViewText(id, value)
                        setViewVisibility(id, if (value.isEmpty()) View.GONE else View.VISIBLE)
                        setTextViewTextSize(id, TypedValue.COMPLEX_UNIT_DIP, dp)
                        WidgetRenderSupport.setTextColor(context, this, id, palette.text)
                    }
                    val rangeSize = when {
                        layout.compact && range.length >= 5 -> 6.5f
                        small || h < 48 -> 7.2f
                        else -> 8f
                    }
                    text(R.id.week_lesson_period, if (onlyTitle) "" else range, rangeSize)
                    // Below one readable line, retain the coloured span, ruler and full description.
                    text(R.id.week_lesson_name, if (h < 10) "" else title, titleSize)
                    setInt(R.id.week_lesson_name, "setMaxLines", if (twoLines) 2 else 1)
                    text(R.id.week_lesson_room, room, if (small || h < 48) 7f else 7.7f)
                }
                cursor = end + 1
            }
            block(count - cursor + 1)
        }

        views.setViewVisibility(R.id.widget_timetable_week_days, View.VISIBLE)

        val footer = footerText(context, snapshot, layout)
        if (footer != null) {
            views.setTextViewText(R.id.widget_timetable_week_footer, footer)
            WidgetRenderSupport.setTextColor(context, views, R.id.widget_timetable_week_footer, if (footerIsError(snapshot)) error else tertiary)
            views.setViewVisibility(R.id.widget_timetable_week_footer, View.VISIBLE)
        }
        return views
    }

    private fun showState(
        context: Context,
        views: RemoteViews,
        snapshot: TimetableWeekWidgetSnapshot,
        secondary: Int,
        error: Int,
    ) {
        val (titleRes, hintRes, isError) = when (snapshot.status) {
            TimetableWeekWidgetStatus.NO_ACCOUNT -> Triple(
                R.string.widget_timetable_week_state_no_account,
                R.string.widget_timetable_week_state_no_account_hint,
                true,
            )
            TimetableWeekWidgetStatus.ACCOUNT_LOADING -> Triple(
                R.string.widget_timetable_week_state_loading,
                R.string.widget_timetable_week_state_loading_hint,
                false,
            )
            TimetableWeekWidgetStatus.CLEANUP -> Triple(
                R.string.widget_timetable_week_state_cleanup,
                R.string.widget_timetable_week_state_cleanup_hint,
                true,
            )
            TimetableWeekWidgetStatus.READING -> Triple(
                R.string.widget_timetable_week_state_reading,
                R.string.widget_timetable_week_state_reading_hint,
                false,
            )
            TimetableWeekWidgetStatus.CONFLICT -> Triple(
                R.string.widget_timetable_week_state_conflict,
                R.string.widget_timetable_week_state_conflict_hint,
                true,
            )
            TimetableWeekWidgetStatus.READ_ERROR -> Triple(
                R.string.widget_timetable_week_state_read_error,
                R.string.widget_timetable_week_state_read_error_hint,
                true,
            )
            TimetableWeekWidgetStatus.OUTSIDE_TERM -> Triple(
                R.string.widget_timetable_week_state_outside_term,
                R.string.widget_timetable_week_state_outside_term_hint,
                false,
            )
            TimetableWeekWidgetStatus.OK,
            TimetableWeekWidgetStatus.EMPTY,
            TimetableWeekWidgetStatus.PARTIAL,
            TimetableWeekWidgetStatus.NEEDS_SYNC,
            -> Triple(
                R.string.widget_timetable_week_state_needs_sync,
                R.string.widget_timetable_week_state_needs_sync_hint,
                true,
            )
        }
        views.setTextViewText(R.id.widget_timetable_week_state_title, context.getString(titleRes))
        WidgetRenderSupport.setTextColor(context, views, R.id.widget_timetable_week_state_title, if (isError) error else secondary)
        views.setTextViewText(R.id.widget_timetable_week_state_hint, context.getString(hintRes))
        WidgetRenderSupport.setTextColor(context, views, R.id.widget_timetable_week_state_hint, secondary)
        views.setViewVisibility(R.id.widget_timetable_week_state, View.VISIBLE)
    }

    private fun footerText(
        context: Context,
        snapshot: TimetableWeekWidgetSnapshot,
        layout: TimetableWeekWidgetLayout,
    ): String? {
        if (!layout.showFooter) return null
        return when (snapshot.status) {
            TimetableWeekWidgetStatus.EMPTY ->
                context.getString(R.string.widget_timetable_week_empty_footer)
            TimetableWeekWidgetStatus.PARTIAL -> when {
                snapshot.days.any { it.state == TimetableWeekWidgetDayState.CONFLICT } ->
                    context.getString(R.string.widget_timetable_week_conflict_footer)
                snapshot.fetchedAtEpochMillis == null &&
                    snapshot.days.any { it.state == TimetableWeekWidgetDayState.COURSES } ->
                    context.getString(R.string.widget_timetable_week_custom_only_footer)
                snapshot.days.any { it.state == TimetableWeekWidgetDayState.UNSYNCED } ->
                    context.getString(R.string.widget_timetable_week_partial_footer)
                else -> null
            }
            else -> null
        }
    }

    private fun footerIsError(snapshot: TimetableWeekWidgetSnapshot): Boolean =
        snapshot.status == TimetableWeekWidgetStatus.PARTIAL &&
            snapshot.days.any { it.state == TimetableWeekWidgetDayState.CONFLICT }

    private fun formatMonthTitle(weekStart: LocalDate): String {
        val weekEnd = weekStart.plusDays(6)
        return if (weekStart.monthValue == weekEnd.monthValue) {
            "${weekStart.monthValue}月"
        } else {
            "${weekStart.monthValue}月 - ${weekEnd.monthValue}月"
        }
    }

    private fun formatWeekSubtitle(snapshot: TimetableWeekWidgetSnapshot): String {
        val weekPrefix = snapshot.weekNumber?.let { "第 $it 周" }
        val offsetTag = when (snapshot.weekOffset) {
            0 -> "本周"
            1 -> "下周"
            -1 -> "上周"
            else -> {
                val end = snapshot.weekStart.plusDays(6)
                "${snapshot.weekStart.monthValue}/${snapshot.weekStart.dayOfMonth}–${end.monthValue}/${end.dayOfMonth}"
            }
        }
        return if (weekPrefix != null) "$weekPrefix · $offsetTag" else offsetTag
    }
}
