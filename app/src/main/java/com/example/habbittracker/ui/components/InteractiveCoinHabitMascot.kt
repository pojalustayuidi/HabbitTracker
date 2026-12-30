package com.example.habbittracker.ui.components

import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp

/**
 * Interactive day-screen sample. Use a square surface.
 * For a login screen use CoinHabitMascot directly, driven by field focus.
 */
@Composable
fun InteractiveCoinHabitMascot(
    modifier: Modifier = Modifier.size(208.dp),
    reduceMotion: Boolean = false
) {
    var pose by remember { mutableStateOf(CoinPose.Idle) }
    var sequence by remember { mutableStateOf(0L) }
    var pos by remember { mutableStateOf(0.5f) }

    fun react(next: CoinPose) {
        sequence += 1
        pose = next
    }
    fun release() {
        if (pose == CoinPose.Stroke) react(CoinPose.Idle)
    }

    Box(modifier) {
        CoinHabitMascot(
            pose = pose,
            modifier = Modifier.matchParentSize(),
            eventId = sequence,
            strokeX = if (reduceMotion) 0.5f else pos,
            reduceMotion = reduceMotion
        )
        Box(
            Modifier
                .matchParentSize()
                .semantics {
                    contentDescription = "Монетка CoinHabit"
                    onClick(label = "Погладить росток") {
                        react(CoinPose.Pet)
                        true
                    }
                }
                .pointerInput(Unit) {
                    detectTapGestures { point ->
                        val x = point.x / size.width
                        val y = point.y / size.height
                        react(when {
                            x in 0.23f..0.72f && y in 0.115f..0.34f -> CoinPose.Butterfly
                            (x-0.55f)*(x-0.55f) + (y-0.66f)*(y-0.66f) < 0.009f -> CoinPose.Wish
                            (x-0.52f)*(x-0.52f) + (y-0.47f)*(y-0.47f) < 0.021f -> CoinPose.Heart
                            else -> CoinPose.HighFive
                        })
                    }
                }
                .pointerInput(Unit) {
                    var active = false
                    detectHorizontalDragGestures(
                        onDragStart = { point ->
                            val x = point.x / size.width
                            val y = point.y / size.height
                            active = x in 0.19f..0.78f && y in 0.09f..0.38f
                            if (active) {
                                pos = ((x - 0.27f) / 0.42f).coerceIn(0f, 1f)
                                react(CoinPose.Stroke)
                            }
                        },
                        onDragEnd = {
                            active = false
                            release()
                        },
                        onDragCancel = {
                            active = false
                            release()
                        }
                    ) { change, _ ->
                        if (active) {
                            pos = ((change.position.x / size.width - 0.27f) / 0.42f).coerceIn(0f, 1f)
                        }
                    }
                }
        )
    }
}
