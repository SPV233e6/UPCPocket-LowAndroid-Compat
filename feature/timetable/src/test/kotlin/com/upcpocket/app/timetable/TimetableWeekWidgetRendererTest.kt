package com.upcpocket.app.timetable

import android.app.Activity
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.res.Configuration
import android.graphics.drawable.ColorDrawable
import android.graphics.drawable.GradientDrawable
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.RemoteViews
import android.widget.TextView
import androidx.compose.ui.graphics.toArgb
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.upcpocket.app.designsystem.R as DesignSystemR
import com.upcpocket.app.designsystem.WidgetAppearance
import com.upcpocket.app.feature.timetable.R
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZonedDateTime
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [28, 29, 30, 31])
class TimetableWeekWidgetRendererTest {
    @Test
    fun `course tile foregrounds meet contrast on their fill and on the night surface`() {
        fun luminance(color: Int): Double {
            fun component(shift: Int): Double {
                val c = ((color ushr shift) and 255) / 255.0
                return if (c <= 0.04045) c / 12.92 else Math.pow((c + 0.055) / 1.055, 2.4)
            }
            return 0.2126 * component(16) + 0.7152 * component(8) + 0.0722 * component(0)
        }
        fun contrast(foreground: Int, background: Int): Double {
            val a = luminance(foreground)
            val b = luminance(background)
            return (maxOf(a, b) + 0.05) / (minOf(a, b) + 0.05)
        }
        for (night in listOf(false, true)) {
            val host = hostContext(night)
            val surface = host.getColor(DesignSystemR.color.widget_surface)
            for (slot in 0 until COURSE_COLOR_CAPACITY) {
                val palette = widgetCourseTileColors(slot)
                val fill = host.getColor(palette.fill)
                assertEquals(255, fill ushr 24)
                for (textResource in listOf(palette.text, palette.error)) {
                    val text = host.getColor(textResource)
                    assertEquals(255, text ushr 24)
                    assertTrue("tile slot=$slot night=$night", contrast(text, fill) >= 4.5)
                    if (night) {
                        assertTrue("night surface slot=$slot", contrast(text, surface) >= 4.5)
                    }
                }
            }
        }
    }

    @Test
    fun `week agenda is aligned to selected date even without an account`() {
        val agenda = TimetableWidgetAgenda(TimetableAgendaStatus.READY, listOf(
            TimetableWidgetAgendaEntry(weekStart.plusDays(3), TimetableAgendaKind.SCHEDULE, "09:00", "样例日程"),
        ))
        val state = TimetableWeekWidgetSnapshot(TimetableWeekWidgetStatus.NO_ACCOUNT, weekStart, today)
        val views = TimetableWeekWidgetRenderer.render(context, state,
            actions = TimetableWeekWidgetActions(openApp = open), now = testNow, agenda = agenda)
        val root = views.apply(context, FrameLayout(context))
        assertEquals(View.VISIBLE, root.findViewById<View>(R.id.widget_timetable_week_agenda_row).visibility)
        assertTrue(root.findViewById<TextView>(R.id.widget_timetable_week_agenda_3).text.toString().contains("日程"))
        assertEquals("", root.findViewById<TextView>(R.id.widget_timetable_week_agenda_2).text.toString())
    }

    @Test
    @Config(sdk = [31])
    fun `course and heading colors are resolved again when the host reapplies`() {
        val day = hostContext(night = false)
        val dayConfig = Configuration(day.resources.configuration)
        val night = hostContext(night = true)
        val palette = widgetCourseTileColors(0)

        for (appearance in listOf(WidgetAppearance.SOLID, WidgetAppearance.FROSTED_GLASS)) {
            val views = rendered(appearance = appearance)
            val root = views.apply(day, FrameLayout(day))

            fun assertTheme(host: Context) {
                val title = root.findViewById<TextView>(R.id.widget_timetable_week_title)
                val tile = tile(root, 1)
                assertEquals(host.getColor(DesignSystemR.color.widget_primary), title.currentTextColor)
                assertEquals(host.getColor(palette.fill), (tile.background as ColorDrawable).color)
                assertEquals(host.getColor(palette.text), tile.findViewById<TextView>(R.id.week_lesson_name).currentTextColor)
                assertEquals(host.getColor(palette.text), tile.findViewById<TextView>(R.id.week_lesson_room).currentTextColor)
                assertTrue(tile.clipToOutline)
            }

            assertTheme(day)
            day.resources.updateConfiguration(night.resources.configuration, day.resources.displayMetrics)
            views.reapply(day, root)
            assertTheme(night)
            day.resources.updateConfiguration(dayConfig, day.resources.displayMetrics)
            views.reapply(day, root)
            assertTheme(day)
        }
    }

    @Test
    fun `status tile background resolves using launcher theme rather than producer theme`() {
        assertEquals(widgetStatusTileDrawable(false), widgetStatusTileDrawable(true))
        for (night in listOf(false, true)) {
            val host = hostContext(night)
            val drawable = host.getDrawable(widgetStatusTileDrawable(!night)) as GradientDrawable
            assertEquals(host.getColor(R.color.widget_timetable_status_surface), drawable.color?.defaultColor)
        }
    }

    private fun hostContext(night: Boolean): Context =
        context.createConfigurationContext(Configuration(context.resources.configuration).apply {
            uiMode = (uiMode and Configuration.UI_MODE_NIGHT_MASK.inv()) or
                if (night) Configuration.UI_MODE_NIGHT_YES else Configuration.UI_MODE_NIGHT_NO
        })

    private val context: Context = ApplicationProvider.getApplicationContext()
    private val zone = ZoneId.of("Asia/Shanghai")
    private val weekStart = LocalDate.parse("2026-10-25")
    private val today = LocalDate.parse("2026-10-28")
    private val testNow: ZonedDateTime = today.atTime(12, 0).atZone(zone)
    private val open = PendingIntent.getActivity(
        context,
        1,
        Intent(context, Activity::class.java),
        PendingIntent.FLAG_IMMUTABLE,
    )

    private fun course(
        name: String,
        start: Int,
        end: Int,
        location: String? = "南教204",
        colorSlot: Int = 0,
    ) = TimetableWeekWidgetCourse(
        name = name,
        startPeriod = start,
        endPeriod = end,
        location = location,
        colorSlot = colorSlot,
    )

    private fun day(
        offset: Int,
        state: TimetableWeekWidgetDayState,
        vararg courses: TimetableWeekWidgetCourse,
    ) = TimetableWeekWidgetDay(
        date = weekStart.plusDays(offset.toLong()),
        state = state,
        courses = courses.toList(),
    )

    private fun partialSnapshot() = TimetableWeekWidgetSnapshot(
        status = TimetableWeekWidgetStatus.PARTIAL,
        weekStart = weekStart,
        today = today,
        weekNumber = 9,
        weekOffset = 0,
        days = listOf(
            day(0, TimetableWeekWidgetDayState.EMPTY),
            day(1, TimetableWeekWidgetDayState.COURSES, course("操作系统", 1, 2, "南教204", 0)),
            day(
                2,
                TimetableWeekWidgetDayState.COURSES,
                course("文本解读", 3, 4, "南教401", 1),
                course("编译原理", 5, 6, "南教202", 3),
            ),
            day(
                3,
                TimetableWeekWidgetDayState.COURSES,
                course("软件工程", 5, 6, "南教202", 2),
                course("重叠实验", 5, 6, "南教301", 4),
            ),
            day(4, TimetableWeekWidgetDayState.UNSYNCED),
            day(5, TimetableWeekWidgetDayState.OUTSIDE_TERM),
            day(6, TimetableWeekWidgetDayState.EMPTY),
        ),
        fetchedAtEpochMillis = 1_700_000_000_000,
    )

    private fun rendered(
        snapshot: TimetableWeekWidgetSnapshot = partialSnapshot(),
        layout: TimetableWeekWidgetLayout = TimetableWeekWidgetLayout.forSize(300, 320, 1f),
        appearance: WidgetAppearance = WidgetAppearance.SOLID,
        now: ZonedDateTime = testNow,
    ): RemoteViews = TimetableWeekWidgetRenderer.render(
        context = context,
        snapshot = snapshot,
        layout = layout,
        openIntent = open,
        appearance = appearance,
        now = now,
    )

    private fun applied(
        views: RemoteViews,
        widthDp: Int = 300,
        heightDp: Int = 320,
        fontScale: Float = 1f,
    ): View {
        val configuration = Configuration(context.resources.configuration).apply {
            this.fontScale = fontScale
        }
        val ctx = context.createConfigurationContext(configuration)
        val root = views.apply(ctx, FrameLayout(ctx))
        val width = (widthDp * ctx.resources.displayMetrics.density).toInt()
        val height = (heightDp * ctx.resources.displayMetrics.density).toInt()
        root.measure(
            View.MeasureSpec.makeMeasureSpec(width, View.MeasureSpec.EXACTLY),
            View.MeasureSpec.makeMeasureSpec(height, View.MeasureSpec.EXACTLY),
        )
        root.layout(0, 0, width, height)
        return root
    }

    private fun column(root: View, day: Int) = root.findViewById<ViewGroup>(
        intArrayOf(R.id.week_column_0, R.id.week_column_1, R.id.week_column_2, R.id.week_column_3,
            R.id.week_column_4, R.id.week_column_5, R.id.week_column_6)[day],
    )

    private fun tile(root: View, day: Int, segment: Int = 0): View =
        column(root, day).getChildAt(segment).findViewById(R.id.week_lesson)

    private fun View.label(id: Int = R.id.week_lesson_name) = findViewById<TextView>(id).text.toString()

    private fun weights(root: View, day: Int): List<Int> {
        val parent = column(root, day)
        return (0 until parent.childCount).map {
            (parent.getChildAt(it).layoutParams as android.widget.LinearLayout.LayoutParams).weight.toInt()
        }
    }

    @Test
    fun adjacentSessionsStaySeparateEvenWithIdenticalNames() {
        val original = partialSnapshot()
        val days = original.days.toMutableList()
        days[1] = day(1, TimetableWeekWidgetDayState.COURSES, course("英语", 8, 9), course("数学", 6, 7))
        days[2] = day(2, TimetableWeekWidgetDayState.COURSES, course("同名", 5, 6), course("同名", 7, 8))
        val root = applied(rendered(original.copy(days = days), TimetableWeekWidgetLayout.forSize(224, 284, 1f)), 252, 308)
        assertEquals(listOf(5, 2, 2, 1), weights(root, 1))
        assertEquals(listOf("数学", "英语"), (1..2).map { tile(root, 1, it).label() })
        assertEquals(listOf(4, 2, 2, 2), weights(root, 2))
        assertEquals(listOf("同名", "同名"), (1..2).map { tile(root, 2, it).label() })
        for (day in 0..6) assertEquals(10, weights(root, day).sum())
    }

    @Test
    fun overlappingChainsShareOneSpanAndLateRowsResetOnReapply() {
        val original = partialSnapshot()
        val days = original.days.toMutableList()
        days[1] = day(1, TimetableWeekWidgetDayState.COURSES,
            course("数学", 6, 7), course("实验", 7, 8), course("英语", 8, 9), course("晚课", 13, 14))
        val root = applied(rendered(original.copy(days = days)))
        val periods = root.findViewById<ViewGroup>(R.id.week_periods)
        assertEquals(14, periods.childCount)
        for (day in 0..6) assertEquals(14, weights(root, day).sum())
        assertEquals(listOf(5, 4, 3, 2), weights(root, 1))
        val merged = tile(root, 1, 1)
        assertEquals("+2 数学", merged.label())
        assertEquals("6–9节", merged.label(R.id.week_lesson_period))
        assertTrue(merged.contentDescription.contains("实验"))
        assertTrue(merged.contentDescription.contains("英语"))
        assertEquals("晚课", tile(root, 1, 3).label())
        rendered().reapply(context, root)
        assertEquals(10, periods.childCount)
        assertEquals(listOf(2, 8), weights(root, 1))
        assertEquals("操作系统", tile(root, 1).label())
    }

    @Test
    fun shortSinglePeriodKeepsItsPositionAndDescriptionAfterResize() {
        val original = partialSnapshot()
        val days = original.days.toMutableList()
        days[1] = day(1, TimetableWeekWidgetDayState.COURSES, course("选修", 1, 1), course("晚课", 13, 14))
        val snapshot = original.copy(days = days)
        val root = applied(rendered(snapshot, TimetableWeekWidgetLayout.forSize(180, 180, 1f)), 180, 180)
        assertEquals(listOf(1, 11, 2), weights(root, 1))
        val short = tile(root, 1)
        assertNotNull(short.background)
        assertTrue(short.contentDescription.contains("选修"))
        assertEquals(View.GONE, short.findViewById<View>(R.id.week_lesson_name).visibility)
        rendered(snapshot).reapply(context, root)
        assertEquals("选修", tile(root, 1).label())
        assertEquals("13–14", tile(root, 1, 2).label(R.id.week_lesson_period))
    }

    @Test
    fun rendersSevenDaysWithPeriodRulerAndTodayBadge() {
        val root = applied(rendered())
        assertEquals("10月", root.findViewById<TextView>(R.id.widget_timetable_week_title).text.toString())
        assertEquals("第 9 周 · 本周", root.findViewById<TextView>(R.id.widget_timetable_week_range).text.toString())
        assertEquals(View.VISIBLE, root.findViewById<View>(R.id.widget_timetable_week_days).visibility)
        val ruler = root.findViewById<ViewGroup>(R.id.week_periods)
        assertEquals((1..10).map { it.toString() }, (0 until ruler.childCount).map { ruler.getChildAt(it).label(R.id.week_index) })
        assertNotNull(root.findViewById<TextView>(R.id.widget_timetable_week_col_date_3).background)
        assertNull(root.findViewById<TextView>(R.id.widget_timetable_week_col_date_1).background)
        assertEquals("操作系统", tile(root, 1).label())
        assertEquals("南教204", tile(root, 1).label(R.id.week_lesson_room))
        assertEquals("+1 软件工程", tile(root, 3, 1).label())
        assertEquals("南教202", tile(root, 3, 1).label(R.id.week_lesson_room))
        assertEquals("未同步", tile(root, 4).label())
        assertEquals("学期外", tile(root, 5).label())
    }

    @Test
    fun `cross month week formats month range and week offset labels`() {
        val crossMonthStart = LocalDate.parse("2026-11-29")
        val nextWeekSnapshot = TimetableWeekWidgetSnapshot(
            status = TimetableWeekWidgetStatus.EMPTY,
            weekStart = crossMonthStart,
            today = LocalDate.parse("2026-11-25"),
            weekNumber = 13,
            weekOffset = 1,
            days = (0..6).map { offset ->
                TimetableWeekWidgetDay(crossMonthStart.plusDays(offset.toLong()), TimetableWeekWidgetDayState.EMPTY)
            },
        )
        val root = applied(rendered(snapshot = nextWeekSnapshot))
        assertEquals("11月 - 12月", root.findViewById<TextView>(R.id.widget_timetable_week_title).text.toString())
        assertEquals("第 13 周 · 下周", root.findViewById<TextView>(R.id.widget_timetable_week_range).text.toString())
        assertEquals("全周无课 · 已同步", root.findViewById<TextView>(R.id.widget_timetable_week_footer).text.toString())
    }

    @Test
    fun `state screens hide grid and preserve header navigation`() {
        val snapshot = TimetableWeekWidgetSnapshot(
            status = TimetableWeekWidgetStatus.NEEDS_SYNC,
            weekStart = weekStart,
            today = today,
        )
        val root = applied(rendered(snapshot = snapshot))
        assertEquals(View.VISIBLE, root.findViewById<View>(R.id.widget_timetable_week_header).visibility)
        assertEquals(View.GONE, root.findViewById<View>(R.id.widget_timetable_week_days).visibility)
        assertEquals(View.VISIBLE, root.findViewById<View>(R.id.widget_timetable_week_state).visibility)
        assertEquals(
            context.getString(R.string.widget_timetable_week_state_needs_sync),
            root.findViewById<TextView>(R.id.widget_timetable_week_state_title).text.toString(),
        )
    }

    @Test
    fun `frosted glass appearance renders cleanly without crashing`() {
        val root = applied(rendered(appearance = WidgetAppearance.FROSTED_GLASS))
        assertEquals(View.VISIBLE, root.findViewById<View>(R.id.widget_timetable_week_days).visibility)
    }

    @Test
    fun `course tiles keep distinct per-slot fills without overwriting each other`() {
        val day = hostContext(night = false)
        val root = rendered().apply(day, FrameLayout(day))

        fun tileColor(drawable: android.graphics.drawable.Drawable) = when (drawable) {
            is ColorDrawable -> drawable.color
            is android.graphics.drawable.GradientDrawable -> drawable.color!!.defaultColor
            else -> error("Unexpected course tile")
        }
        val tileSlot0 = tile(root, 1, 0).background
        val tileSlot1 = tile(root, 2, 1).background
        val tileSlot2 = tile(root, 3, 1).background

        assertEquals(courseToneColors(0, dark = false).container.toArgb(), tileColor(tileSlot0))
        assertEquals(courseToneColors(1, dark = false).container.toArgb(), tileColor(tileSlot1))
        assertEquals(courseToneColors(2, dark = false).container.toArgb(), tileColor(tileSlot2))
    }

    @Test
    fun `all 20 course slots retain day colors and have distinct night fills`() {
        val day = hostContext(night = false)
        val night = hostContext(night = true)
        val nightFills = mutableSetOf<Int>()
        for (slot in 0 until COURSE_COLOR_CAPACITY) {
            val palette = widgetCourseTileColors(slot)
            val dayColors = courseToneColors(slot, dark = false)
            assertEquals("day fill slot=$slot", dayColors.container.toArgb(), day.getColor(palette.fill))
            assertEquals("day text slot=$slot", dayColors.content.toArgb(), day.getColor(palette.text))
            assertTrue("duplicate night fill slot=$slot", nightFills.add(night.getColor(palette.fill)))
        }
    }

    @Test
    fun `header keeps prev and next buttons without top-left or top-right icons`() {
        val root = applied(rendered())
        val header = root.findViewById<ViewGroup>(R.id.widget_timetable_week_header)
        assertEquals(3, header.childCount)
        assertNotNull(root.findViewById<View>(R.id.widget_timetable_week_btn_prev))
        assertNotNull(root.findViewById<View>(R.id.widget_timetable_week_title_box))
        assertNotNull(root.findViewById<View>(R.id.widget_timetable_week_btn_next))
    }
}
