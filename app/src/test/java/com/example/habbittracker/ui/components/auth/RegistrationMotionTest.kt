package com.example.habbittracker.ui.components.auth

import org.junit.Assert.*
import org.junit.Test

class RegistrationMotionTest {
    @Test fun liftBeforePeekingAndCloseOnReveal() {
        val rig = RegistrationMotion()
        fun advance(n: Int, pose: Reaction) = repeat(n) { rig.advance(pose, .5f, 1f/60) }
        advance(15, Reaction.Peek)
        assertTrue(rig.cover in .5f.. .85f)
        advance(26, Reaction.Peek)
        assertTrue(rig.leftLid > .99f && rig.rightLid > .99f)
        assertEquals(0f, rig.peek, .001f)
        advance(42, Reaction.Peek)
        assertTrue(rig.rightLid < .01f && rig.leftLid > .99f)
        advance(8, Reaction.Cover)
        assertTrue(rig.peek in .25f.. .8f)
        advance(38, Reaction.Cover)
        assertTrue(rig.leftLid > .99f && rig.rightLid > .99f)
        advance(60, Reaction.Name)
        assertTrue(rig.cover < .01f && rig.read > .99f)
    }

    @Test fun rapidReversalKeepsIntermediateFrames() {
        val rig = RegistrationMotion()
        repeat(96) { rig.advance(Reaction.Peek, .5f, 1f/60) }
        repeat(240) {
            val previous = rig.peek
            rig.advance(if (it/5%2 == 0) Reaction.Cover else Reaction.Peek, .5f, 1f/60)
            assertTrue(kotlin.math.abs(previous - rig.peek) < .09f)
            assertTrue(rig.peek in 0f..1f)
        }
    }

    @Test fun reducedMotionDoesNotLeaveAHalfOpenEye() {
        val rig = RegistrationMotion()
        rig.advance(Reaction.Peek,.4f,0f,true)
        assertEquals(0f,rig.rightLid,.001f)
        rig.advance(Reaction.Cover,.4f,0f,true)
        assertEquals(1f,rig.rightLid,.001f)
    }

    @Test fun followsEmailAndReturnsToRest() {
        val rig = RegistrationMotion()
        repeat(60) { rig.advance(Reaction.Email, .9f, 1f/60) }
        assertTrue(rig.gaze > .75f && rig.mail > .99f)
        repeat(60) { rig.advance(Reaction.Idle,.5f,1f/60) }
        assertTrue(rig.read < .001f && rig.mail < .001f)
    }
}
