package com.upcpocket.app.ui.nav

import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import android.view.HapticFeedbackConstants
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import kotlin.math.abs

/** Keep dock gestures independent of AGSL support; taps remain owned by the tab. */
internal fun Modifier.compatDockGesture(
    count: Int,
    selected: Int,
    onTick: (() -> Unit)? = null,
    onSelect: (Int) -> Unit,
): Modifier = composed {
    val select by rememberUpdatedState(onSelect)
    val current by rememberUpdatedState(selected)
    val view = LocalView.current
    val tick by rememberUpdatedState(onTick ?: { performCompatDockHaptic { view.performHapticFeedback(it) } })
    val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    var dragX by remember { mutableFloatStateOf(Float.NaN) }
    this.drawWithContent {
        if (dragX.isFinite() && count > 0) {
            val width = size.width / count
            drawRoundRect(
                color = Color.Gray.copy(alpha = 0.24f),
                topLeft = Offset((dragX - width / 2).coerceIn(0f, (size.width - width).coerceAtLeast(0f)), 4f),
                size = Size(width, (size.height - 8f).coerceAtLeast(0f)),
                cornerRadius = CornerRadius(size.height / 2),
            )
        }
        drawContent()
    }.pointerInput(count, rtl) {
        if (count < 2) return@pointerInput
        fun slot(x: Float): Int {
            val physical = (x / (size.width.toFloat() / count)).toInt().coerceIn(0, count - 1)
            return if (rtl) count - 1 - physical else physical
        }
        awaitEachGesture {
            val down = awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
            val eligible = slot(down.position.x) == current
            var dragging = false
            var ticked = current
            try {
                while (true) {
                    val change = awaitPointerEvent(PointerEventPass.Initial).changes.firstOrNull { it.id == down.id } ?: break
                    if (change.isConsumed) break
                    val delta = change.position - down.position
                    if (eligible && !dragging && abs(delta.x) > viewConfiguration.touchSlop && abs(delta.x) > abs(delta.y)) dragging = true
                    if (dragging) {
                        change.consume()
                        dragX = change.position.x.coerceIn(0f, size.width.toFloat())
                        val target = slot(dragX)
                        repeat(abs(target - ticked)) {
                            tick()
                        }
                        ticked = target
                        if (!change.pressed) {
                            if (target != current) select(target)
                            break
                        }
                    }
                    if (!change.pressed) break
                }
            } finally {
                dragX = Float.NaN
            }
        }
    }
}

/** Some OEMs reject TEXT_HANDLE_MOVE even with touch feedback enabled. */
internal fun performCompatDockHaptic(perform: (Int) -> Boolean) {
    // View applies system/user settings; never use IGNORE_* flags or force vibration.
    if (!perform(HapticFeedbackConstants.CLOCK_TICK)) {
        perform(HapticFeedbackConstants.VIRTUAL_KEY)
    }
}
