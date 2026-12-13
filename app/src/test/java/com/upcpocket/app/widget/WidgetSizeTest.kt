package com.upcpocket.app.widget

import android.app.Application
import android.appwidget.AppWidgetManager
import android.os.Bundle
import android.util.SizeF
import android.widget.FrameLayout
import android.widget.RemoteViews
import android.widget.TextView
import com.upcpocket.app.timetable.TimetableTodayTomorrowWidgetLayout
import com.upcpocket.app.timetable.TimetableWeekWidgetLayout
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

/** Both calendar grids must use the height paired with each orientation. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [31], application = android.app.Application::class)
class WidgetSizeTest {

    @Test
    @Config(sdk = [28, 29], application = Application::class)
    fun `today tomorrow renders both orientations using the legacy host bounds`() {
        val options = Bundle().apply {
            putInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH, 180)
            putInt(AppWidgetManager.OPTION_APPWIDGET_MAX_WIDTH, 320)
            putInt(AppWidgetManager.OPTION_APPWIDGET_MIN_HEIGHT, 110)
            putInt(AppWidgetManager.OPTION_APPWIDGET_MAX_HEIGHT, 300)
        }
        val views = WidgetUpdates.calendarRemoteViews(options) { size ->
            RemoteViews("android", android.R.layout.simple_list_item_1).apply {
                setTextViewText(android.R.id.text1, "${size?.width} x ${size?.height}")
            }
        }
        fun renderedText(orientation: String): String {
            RuntimeEnvironment.setQualifiers(orientation)
            val context = RuntimeEnvironment.getApplication()
            val root = views.apply(context, FrameLayout(context))
            return root.findViewById<TextView>(android.R.id.text1).text.toString()
        }
        assertEquals("180.0 x 300.0", renderedText("port"))
        assertEquals("320.0 x 110.0", renderedText("land"))
    }

    @Test
    fun `week grid uses the tall portrait area and short landscape area independently`() {
        val sizes = WidgetUpdates.calendarWidgetSizeCandidates(null, 224, 304, 206, 282)
        assertEquals(listOf(SizeF(224f, 282f), SizeF(304f, 206f)), sizes)
        val layouts = sizes.map { TimetableWeekWidgetLayout.forSize(it.width.toInt(), it.height.toInt(), 1f) }
        assertTrue(layouts.first().showLocation)
        assertEquals(185, layouts.first().gridHeightDp)
        assertTrue(!layouts.last().showLocation)
    }

    @Test
    fun `missing lower bounds retain a safe layout`() {
        val sizes = WidgetUpdates.calendarWidgetSizeCandidates(null, 0, 250, 0, 250)
        assertTrue(sizes.any { it.width == 250f && it.height <= 140f })
    }

    @Test
    fun `unknown options stay zero and are handled by the layout defaults`() {
        assertTrue(WidgetUpdates.calendarWidgetSizeCandidates(null, 0, 0, 0, 0).isEmpty())
    }

    @Test
    fun `today tomorrow widget prefers supplied sizes and removes invalid duplicates`() {
        val sizes = WidgetUpdates.calendarWidgetSizeCandidates(
            reportedSizes = listOf(
                SizeF(180f, 140f),
                null,
                SizeF(0f, 140f),
                SizeF(320f, 200f),
                SizeF(180f, 140f),
                SizeF(-1f, 140f),
            ),
            minWidth = 180,
            maxWidth = 320,
            minHeight = 140,
            maxHeight = 200,
        )

        assertEquals(listOf(SizeF(180f, 140f), SizeF(320f, 200f)), sizes)
    }

    @Test
    fun `today tomorrow widget builds portrait and landscape candidates from bounds`() {
        val expected = listOf(SizeF(180f, 300f), SizeF(320f, 110f))
        val fromMissingOption = WidgetUpdates.calendarWidgetSizeCandidates(
            reportedSizes = null,
            minWidth = 180,
            maxWidth = 320,
            minHeight = 110,
            maxHeight = 300,
        )
        val fromEmptyOption = WidgetUpdates.calendarWidgetSizeCandidates(
            reportedSizes = emptyList(),
            minWidth = 180,
            maxWidth = 320,
            minHeight = 110,
            maxHeight = 300,
        )

        assertEquals(expected, fromMissingOption)
        assertEquals(expected, fromEmptyOption)
    }

    @Test
    fun `today tomorrow widget deduplicates equal or one-sided orientation bounds`() {
        val sameBounds = WidgetUpdates.calendarWidgetSizeCandidates(
            reportedSizes = null,
            minWidth = 240,
            maxWidth = 240,
            minHeight = 140,
            maxHeight = 140,
        )
        val oneUsableOrientation = WidgetUpdates.calendarWidgetSizeCandidates(
            reportedSizes = null,
            minWidth = 180,
            maxWidth = 0,
            minHeight = 0,
            maxHeight = 340,
        )

        assertEquals(listOf(SizeF(240f, 140f)), sameBounds)
        assertEquals(listOf(SizeF(180f, 140f)), oneUsableOrientation)
    }

    @Test
    fun `one supplied size keeps both legacy orientation candidates`() {
        val sizes = WidgetUpdates.calendarWidgetSizeCandidates(
            reportedSizes = listOf(SizeF(210f, 150f)),
            minWidth = 180,
            maxWidth = 320,
            minHeight = 110,
            maxHeight = 300,
        )

        assertEquals(
            listOf(
                SizeF(210f, 150f),
                SizeF(180f, 300f),
                SizeF(320f, 110f),
            ),
            sizes,
        )
        assertTrue(
            TimetableTodayTomorrowWidgetLayout.forSize(320, 110, 1f).maxCoursesPerDay <
                TimetableTodayTomorrowWidgetLayout.forSize(180, 300, 1f).maxCoursesPerDay,
        )
    }

    @Test
    fun `single tall reported size gets an additional safe height candidate`() {
        val sizes = WidgetUpdates.calendarWidgetSizeCandidates(
            reportedSizes = listOf(SizeF(210f, 300f)),
            minWidth = 0,
            maxWidth = 0,
            minHeight = 0,
            maxHeight = 0,
        )

        assertEquals(listOf(SizeF(210f, 300f), SizeF(210f, 140f)), sizes)
        assertTrue(
            TimetableTodayTomorrowWidgetLayout.forSize(210, 140, 1f).maxCoursesPerDay <
                TimetableTodayTomorrowWidgetLayout.forSize(210, 300, 1f).maxCoursesPerDay,
        )
    }

    @Test
    fun `single tall reported size adds safe height when legacy bounds add another tall candidate`() {
        val sizes = WidgetUpdates.calendarWidgetSizeCandidates(
            reportedSizes = listOf(SizeF(210f, 300f)),
            minWidth = 180,
            maxWidth = 0,
            minHeight = 0,
            maxHeight = 300,
        )

        assertEquals(
            listOf(
                SizeF(210f, 300f),
                SizeF(180f, 300f),
                SizeF(180f, 140f),
            ),
            sizes,
        )
        assertTrue(
            TimetableTodayTomorrowWidgetLayout.forSize(180, 140, 1f).maxCoursesPerDay <
                TimetableTodayTomorrowWidgetLayout.forSize(180, 300, 1f).maxCoursesPerDay,
        )
    }

    @Test
    fun `incomplete height bounds stay conservative`() {
        val cappedMissingMinimum = WidgetUpdates.calendarWidgetSizeCandidates(
            reportedSizes = null,
            minWidth = 180,
            maxWidth = 320,
            minHeight = 0,
            maxHeight = 340,
        )
        val keepsKnownMinimum = WidgetUpdates.calendarWidgetSizeCandidates(
            reportedSizes = emptyList(),
            minWidth = 180,
            maxWidth = 320,
            minHeight = 120,
            maxHeight = 0,
        )

        assertEquals(
            listOf(SizeF(180f, 140f), SizeF(320f, 140f)),
            cappedMissingMinimum,
        )
        assertEquals(listOf(SizeF(320f, 120f)), keepsKnownMinimum)
    }

    @Test
    fun `today tomorrow widget returns no candidates when every bound is missing`() {
        val sizes = WidgetUpdates.calendarWidgetSizeCandidates(
            reportedSizes = null,
            minWidth = 0,
            maxWidth = 0,
            minHeight = 0,
            maxHeight = 0,
        )

        assertEquals(emptyList<SizeF>(), sizes)
        // An empty candidate list selects the single RemoteViews path; zero dimensions let
        // forSize use its standard 250×140dp default.
        assertEquals(
            TimetableTodayTomorrowWidgetLayout.forSize(250, 140, 1f).maxCoursesPerDay,
            TimetableTodayTomorrowWidgetLayout.forSize(0, 0, 1f).maxCoursesPerDay,
        )
    }

    @Test
    fun `today tomorrow widget caps responsive options at the platform limit`() {
        val reported = (1..20).map { index ->
            SizeF((100 + index).toFloat(), (120 + index).toFloat())
        }
        val sizes = WidgetUpdates.calendarWidgetSizeCandidates(
            reportedSizes = reported,
            minWidth = 0,
            maxWidth = 0,
            minHeight = 0,
            maxHeight = 0,
        )

        assertEquals(16, sizes.size)
        assertEquals(reported.take(16), sizes)
    }
}
