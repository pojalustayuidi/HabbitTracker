package com.example.habbittracker.ui.components.auth

import android.animation.ValueAnimator
import android.content.Context
import android.graphics.*
import android.os.Build
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import com.example.habbittracker.R
import kotlin.math.*

@Composable
internal fun RegistrationMascot(pose: Reaction, cursor: Float) {
    val context = LocalContext.current
    val owner = LocalLifecycleOwner.current
    val painter = remember(context) { CoinPainter(context) }
    val motion = remember { RegistrationMotion() }
    val currentPose by rememberUpdatedState(pose)
    val currentCursor by rememberUpdatedState(cursor)
    var frame by remember { mutableIntStateOf(0) }
    val still = LocalInspectionMode.current ||
        (Build.VERSION.SDK_INT >= 26 && !ValueAnimator.areAnimatorsEnabled())
    if (still) {
        LaunchedEffect(pose, cursor) {
            motion.advance(pose, cursor, 0f, true)
            frame++
        }
    } else {
        LaunchedEffect(owner) {
            owner.lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
                var last = 0L
                while (true) {
                    withFrameNanos { now ->
                        val elapsed = if (last == 0L) 0f else (now - last) / 1e9f
                        last = now
                        motion.advance(currentPose, currentCursor, elapsed)
                        frame++
                    }
                }
            }
        }
    }
    Canvas(Modifier.fillMaxSize()) {
        // Only the tiny portrait is invalidated on a frame, never the input form.
        @Suppress("UNUSED_EXPRESSION")
        frame
        if (size.minDimension > 0) painter.render(drawContext.canvas.nativeCanvas, size.minDimension, motion)
    }
}

// Local coordinates match the original CoinHabit HTML paths. The four vector details
// are fixed across all reactions. The lids, pupils, fingers and arms are drawn live.
private class CoinPainter(private val context: Context) {
    private fun layer(id: Int, x: Int, y: Int, w: Int, h: Int) =
        requireNotNull(context.getDrawable(id)).mutate().apply { setBounds(x, y, x + w, y + h) }
    private val coin = layer(R.drawable.reg_coin, -272, -192, 472, 384)
    private val sprout = layer(R.drawable.reg_leaves, -184, -312, 288, 160)
    private val cape = layer(R.drawable.reg_cape, -208, 0, 408, 184)
    private val cuff = layer(R.drawable.reg_cuff, -36, -24, 72, 48)
    private val ink = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
    }
    private val path = Path()
    private val dark = 0xff45182d.toInt()
    private val white = 0xfffffdf5.toInt()
    private val gold = 0xffffb320.toInt()
    private val violet = 0xff743eab.toInt()
    private val iris = LinearGradient(0f,-30f,0f,34f,
        intArrayOf(0xff291026.toInt(),0xff381837.toInt(),0xff7f3443.toInt(),0xffffac4b.toInt()),
        floatArrayOf(0f,.65f,.85f,1f),Shader.TileMode.CLAMP)
    private val satin = LinearGradient(-6f,-38f,4f,30f,
        intArrayOf(white,0xfffff2e3.toInt(),0xffefc6bf.toInt(),0xffbe88a0.toInt()),
        null,Shader.TileMode.CLAMP)
    private val blush = RadialGradient(0f,0f,39f,0xeaff7363.toInt(),0x00ff5038,Shader.TileMode.CLAMP)
    private fun fill(tint: Int, shader: Shader? = null): Paint = ink.apply {
        style = Paint.Style.FILL
        color = tint
        this.shader = shader
    }
    private fun stroke(tint: Int, width: Float): Paint = fill(tint).apply {
        style = Paint.Style.STROKE
        strokeWidth = width
    }
    private inline fun Canvas.at(x: Float, y: Float, angle: Float = 0f, block: Canvas.() -> Unit) {
        save()
        translate(x,y)
        if (angle != 0f) rotate(angle)
        block()
        restore()
    }
    fun render(canvas: Canvas, size: Float, m: RegistrationMotion) = with(canvas) {
        val t = m.time
        val wave = m.wave
        val beat = sin(t * 2f)
        val lift = sin(PI.toFloat() * ramp(t, 0f, .68f))
        val lean = 4*m.gaze - 4*m.cover + 10*m.peek - 6*wave - 5*m.mail + 1.65f*beat
        save()
        scale(size/522f,size/522f)
        at(262f + 9*m.gaze - 8*wave, 310f + 5*beat + 7*m.read - 14*lift, lean) {
            scale(1f - .009f*beat,1f + .015f*beat)
            save()
            rotate(4*sin(t*4 - .8f) - 7*wave + 6*sin(m.cover*3.14f),-10f,-170f)
            sprout.draw(this)
            restore()
            coin.draw(this)
            face(m)
            at(0f,2*beat) { cape.draw(this) }
            arm(m, -1f)
            arm(m, 1f)
        }
        spark(420f,145f, (17f + 3*beat) * max(wave,m.peek))
        spark(449f,161f, 9f * max(wave,m.peek))
        if (m.mail > .001f) at(390f,142f - 28*m.mail + 6*beat, 14f - 9*m.mail) {
            scale(m.mail,m.mail)
            drawRoundRect(-42f,-30f,42f,30f,10f,10f,fill(white))
            drawRoundRect(-42f,-30f,42f,30f,10f,10f,stroke(violet,6f))
            path.rewind()
            path.moveTo(-38f,-22f); path.lineTo(0f,5f); path.lineTo(38f,-22f)
            drawPath(path,stroke(violet,6f))
            spark(39f,-25f,13f)
        }
        if (m.loading > .01f) at(420f,120f,t*260f) {
            scale(m.loading,m.loading)
            drawCircle(0f,0f,32f,fill(white))
            drawArc(-22f,-22f,22f,22f,0f,250f,false,stroke(violet,8f))
        }
        restore()
    }

    private fun Canvas.spark(x: Float, y: Float, r: Float) {
        if (r < .1f) return
        at(x,y) {
            path.rewind()
            path.moveTo(0f,-r*1.35f)
            path.quadTo(0f,0f,r,0f); path.quadTo(0f,0f,0f,r*1.35f)
            path.quadTo(0f,0f,-r,0f); path.quadTo(0f,0f,0f,-r*1.35f)
            drawPath(path,fill(gold))
        }
    }

    private fun Canvas.face(m: RegistrationMotion) {
        val glance = sin(m.time*1.85f)*(1-m.read)*.25f
        val gaze = m.gaze + glance + .42f*m.mail
        at(19f + 15*gaze - 7*m.cover + 9*m.peek,-38f + 15*m.read + 5*m.cover,-3f+2*gaze) {
            eye(m,-1f,m.leftLid,gaze)
            eye(m,1f,m.rightLid,gaze)
            val smile = .76f*m.wave + .46f*m.peek + .16f*m.read
            val w = 22f + 7*smile
            val mid = 16f - 30*m.worry - 14*smile
            at(0f,20 + 10*m.worry) {
                path.rewind()
                path.moveTo(-w,0f)
                path.cubicTo(-w*.56f,mid,w*.56f,mid,w,0f)
                path.cubicTo(w*.55f,mid+48*smile,-w*.55f,mid+48*smile,-w,0f)
                drawPath(path,fill(dark))
                if (smile > .05f) {
                    save()
                    clipPath(path)
                    val h = .75f*(mid+48*smile)
                    drawOval(-16f,h-14*smile,16f,h+5f,fill(0xffff7581.toInt()))
                    restore()
                }
                drawPath(path,stroke(dark,7f-2*smile))
            }
        }
    }

    private fun Canvas.eye(m: RegistrationMotion, side: Float, lid: Float, gaze: Float) {
        at(94*side,31f,side*7) {
            scale(1f,.68f)
            drawCircle(0f,0f,39f,fill(white,blush))
            for (i in -1..1) drawLine(i*10f-2,-4f,i*10f+2,4f,stroke(0x99ffedb7.toInt(),3f))
        }
        at(64*side,2*lid) {
            at(0f,-46 - 6*m.wave - 8*m.peek + 4*lid, side*(8-28*m.worry)) {
                path.rewind(); path.moveTo(-14f,0f); path.quadTo(0f,-9f,14f,0f)
                drawPath(path,stroke(0xff95421c.toInt(),7f))
            }
            val h = 33f*(1-lid)
            val w = 26f-4*lid
            val bend = 12f*lid
            path.rewind()
            path.moveTo(-w,0f)
            path.cubicTo(-w,-1.34f*h+bend,w,-1.34f*h+bend,w,0f)
            path.cubicTo(w,1.34f*h+bend,-w,1.34f*h+bend,-w,0f)
            if (h > 1f) {
                drawPath(path,fill(0xfffff5db.toInt()))
                save()
                clipPath(path)
                translate(gaze*10 - side, 7*m.read - 13*m.mail - 2*m.wave)
                drawOval(-24f,-33f,24f,33f,fill(white,iris))
                drawOval(-16f,-23f,1f,-4f,fill(white))
                drawCircle(7f,-6f,3.8f,fill(white))
                drawCircle(-10f,15f,2.7f,fill(0xffffd4bb.toInt()))
                restore()
            }
            drawPath(path,stroke(dark,4f+4*lid))
            if (side > 0 && lid < .1f) spark(8f,12f,7*m.peek)
        }
    }

    private fun Canvas.arm(m: RegistrationMotion, side: Float) {
        val wave = if (side > 0) m.wave else 0f
        val peek = if (side > 0) m.peek else 0f
        val lift = (m.cover - .055f*side*sin(PI.toFloat()*m.cover)).coerceIn(0f,1f)
        val arc = 4*lift*(1-lift)
        val restX = side * 141f
        val targetX = if (side < 0) -51f else 88f + 82*peek
        val x = restX + (targetX-restX)*lift + side*29*arc + 46*wave
        val y = 89f - 118*lift - 29*arc + 58*peek - 150*wave + 3*sin(m.time*2 + side)
        val rotation = side*(151 + 186*lift - 56*peek + wave*(205 + 19*sin(m.time*14)))
        val radians = rotation * PI.toFloat()/180
        val wristX = x - 22*sin(radians)
        val wristY = y + 22*cos(radians)
        val shoulder = side*148
        path.rewind()
        path.moveTo(shoulder,73f)
        path.quadTo(side*(196 + 12*peek),100 - 56*wave,wristX,wristY)
        drawPath(path,stroke(0xff35172f.toInt(),53f))
        drawPath(path,stroke(0xff542b44.toInt(),43f))
        drawPath(path,stroke(0xff49243d.toInt(),27f))
        at(wristX,wristY,rotation) {
            scale(side,1f)
            cuff.draw(this)
            translate(0f,-22f)
            scale(1+.18f*lift,1+.08f*lift)
            glove(.85f*lift - .32f*peek + wave)
        }
    }

    // One closed contour. The three fingertips unfold with a slight stagger.
    private fun Canvas.glove(open: Float) {
        val a = ramp(open,0f,.81f)
        val b = ramp(open,.06f,.93f)
        val c = ramp(open,.16f,1f)
        val l = -15-6*a
        val ly = -28-9*a
        val r = 12+4*b
        val ry = -30-12*b
        path.rewind()
        path.moveTo(-25f,23f)
        path.cubicTo(-33f,17f,-39f,7f,-39f,-9f)
        path.cubicTo(-39f,-18f,-40-10*a,-28-21*a,-33-7*a,-34-22*a)
        path.cubicTo(-26-5*a,-41-21*a,-20-4*a,-38-21*a,l,ly)
        path.cubicTo(-16-3*b,-48-33*b,12+4*b,-49-34*b,r,ry)
        path.cubicTo(19+5*c,-40-24*c,38+10*c,-34-20*c,37+10*c,-17-19*c)
        path.cubicTo(37+9*c,-7-8*c,38f,14f,24f,24f)
        path.quadTo(4f,40f,-25f,23f)
        path.close()
        drawPath(path,fill(white,satin))
        drawPath(path,stroke(dark,4.7f))
        drawLine(l,ly,l+1,ly+8,stroke(0x99c68184.toInt(),3f))
        drawLine(r,ry,r-3,ry+8,stroke(0x99c68184.toInt(),3f))
        drawOval(-10f,-35-21*b,3f,-29-21*b,fill(white))
    }
}
