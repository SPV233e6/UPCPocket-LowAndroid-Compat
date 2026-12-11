package com.upcpocket.app.ui.nav

import android.app.Application
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.click
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [28, 29, 30], application = Application::class)
class CompatDockGestureTest {
    @get:Rule val rule = createComposeRule()
    private val navigations = mutableListOf<Int>()
    private val ticks = mutableListOf<Unit>()

    private fun content(rtl: Boolean = false) {
        rule.setContent {
            CompositionLocalProvider(
                LocalLayoutDirection provides if (rtl) LayoutDirection.Rtl else LayoutDirection.Ltr,
            ) {
                Row(Modifier.width(300.dp).height(56.dp).testTag("dock").compatDockGesture(3, 0, onTick = { ticks += Unit }) { navigations += it }) {
                    repeat(3) { index ->
                        Box(Modifier.weight(1f).fillMaxHeight().selectable(selected = index == 0) { navigations += index })
                    }
                }
            }
        }
    }

    @Test fun dragTicksAcrossSlotsAndCommitsOnlyOnceOnRelease() {
        content()
        val dock = rule.onNodeWithTag("dock")
        dock.performTouchInput {
            down(Offset(width / 6f, centerY))
            moveTo(Offset(width / 2f, centerY), 200)
            moveTo(Offset(width * 5f / 6f, centerY), 200)
        }
        rule.runOnIdle {
            assertEquals(emptyList<Int>(), navigations)
            assertEquals(List(2) { Unit }, ticks)
        }
        dock.performTouchInput { up() }
        rule.runOnIdle { assertEquals(listOf(2), navigations) }
    }

    @Test fun tapIsStillOwnedByChildAndCancelledDragDoesNotNavigate() {
        content()
        val dock = rule.onNodeWithTag("dock")
        dock.performTouchInput { click(Offset(width / 2f, centerY)) }
        rule.runOnIdle { assertEquals(listOf(1), navigations); navigations.clear() }
        dock.performTouchInput {
            down(Offset(width / 6f, centerY))
            moveTo(Offset(width * 5f / 6f, centerY), 200)
            cancel()
        }
        rule.runOnIdle { assertEquals(emptyList<Int>(), navigations) }
    }

    @Test fun supportedTickDoesNotAlsoRequestFallback() {
        val calls = mutableListOf<Int>()
        performCompatDockHaptic { calls += it; true }
        assertEquals(listOf(android.view.HapticFeedbackConstants.CLOCK_TICK), calls)
    }

    @Test fun rejectedTickTriesVirtualKeyOnceWithoutForcingFeedback() {
        val calls = mutableListOf<Int>()
        performCompatDockHaptic { calls += it; false }
        assertEquals(listOf(android.view.HapticFeedbackConstants.CLOCK_TICK, android.view.HapticFeedbackConstants.VIRTUAL_KEY), calls)
    }

    @Test fun rtlDragMapsPhysicalPositionToLogicalTab() {
        content(rtl = true)
        rule.onNodeWithTag("dock").performTouchInput {
            down(Offset(width * 5f / 6f, centerY))
            moveTo(Offset(width / 6f, centerY), 200)
            up()
        }
        rule.runOnIdle { assertEquals(listOf(2), navigations) }
    }
}
