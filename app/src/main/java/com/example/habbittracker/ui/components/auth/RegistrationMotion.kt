package com.example.habbittracker.ui.components.auth

import kotlin.math.*

internal enum class Reaction { Idle, Name, Email, Cover, Peek, Loading, Error }

internal fun ramp(x: Float, lo: Float, hi: Float): Float {
    val t = ((x - lo) / (hi - lo)).coerceIn(0f, 1f)
    return t * t * (3 - 2 * t)
}

// Closed-form critically damped spring. Retain velocity on a reversal, even mid-gesture.
private class Joint(initial: Float = 0f) {
    var value = initial
    var velocity = 0f
    fun follow(target: Float, rate: Float, dt: Float, snap: Boolean) {
        val delta = value - target
        val b = velocity + rate * delta
        val decay = if (snap) 0f else exp(-rate * dt)
        velocity = (velocity - rate * b * dt) * decay
        value = target + (delta + b * dt) * decay
    }
}

internal class RegistrationMotion {
    private val hands = Joint()
    private val gap = Joint()
    private val reading = Joint()
    private val envelope = Joint()
    private val look = Joint(.5f)
    private val greet = Joint(1f)
    private val busy = Joint()
    private val sad = Joint()
    private var privacyTime = 0f
    var time = 0f
        private set
    val cover get() = hands.value
    val peek get() = gap.value * ramp(cover, .45f, .98f)
    val read get() = reading.value
    val mail get() = envelope.value
    val gaze get() = (look.value * 2 - 1) * read
    val loading get() = busy.value
    val worry get() = sad.value
    val wave get() = greet.value * ramp(time, .05f, .53f) * (1 - ramp(time, 1.24f, 1.87f))
    val blink get() = 1 - ramp(abs(time % 3.64f - 2.45f), .015f, .135f)
    val leftLid get() = max(blink, ramp(cover, .1f, .65f))
    val rightLid get() = max(blink, ramp(cover, .1f, .65f) * (1 - ramp(peek, .32f, .85f)))

    fun advance(pose: Reaction, cursor: Float, seconds: Float, snap: Boolean = false) {
        val dt = seconds.coerceIn(0f, .08f)
        time += dt
        val password = pose == Reaction.Peek || pose == Reaction.Cover
        privacyTime = if (password) privacyTime + dt else 0f
        fun Joint.move(active: Boolean, rate: Float) = follow(if (active) 1f else 0f, rate, dt, snap)
        // First lift both hands, then peek only while the text remains masked.
        hands.move(password, 10.6f)
        gap.move(pose == Reaction.Peek && (snap || privacyTime > .72f), 12f)
        reading.move(pose == Reaction.Name || pose == Reaction.Email, 13f)
        envelope.move(pose == Reaction.Email, 12f)
        look.follow(cursor.coerceIn(0f, 1f), 17f, dt, snap)
        if (pose != Reaction.Idle || time >= 1.9f || greet.value < 1f) greet.move(false, 13f)
        busy.move(pose == Reaction.Loading, 12f)
        sad.move(pose == Reaction.Error, 12f)
    }
}
