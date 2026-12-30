package com.example.habbittracker.ui.components

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Color
import android.util.Base64
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView

enum class CoinPose(internal val js: String) {
    Idle("idle"), TrackName("track"), CoverEyes("cover"), Peek("peek"),
    Loading("loading"), Error("error"), Unlocked("unlock"),
    Streak("streak"), Garden("garden"), Alarm("alarm"), Bloom("bloom"), HighFive("five"),
    CheckIn("checkin"), Pet("pet"), Stroke("stroke"),
    Deposit("deposit"), Support("support"),
    Welcome("welcome"), Butterfly("butterfly"), Wish("wish"),
    Hello("hello"), Win("win"), Heart("love"), Idea("idea"),
    Focus("focus"), Reward("reward"), Dance("dance"), Sleep("nap")
}

// The component receives an animation state and an optional public username
// cursor position or a normalized position on the sprout. There is deliberately no field for credentials.
@Composable
fun CoinHabitMascot(
    pose: CoinPose,
    modifier: Modifier = Modifier.size(208.dp),
    nameCursor: Float = 0.5f,
    eventId: Long = 0L,
    reduceMotion: Boolean = false,
    strokeX: Float = 0.5f
) {
    AndroidView(
        modifier = modifier,
        factory = { context -> MascotSurface(context) },
        onReset = null,
        onRelease = { it.destroy() },
        update = { it.show(pose, if (pose == CoinPose.Stroke) strokeX else nameCursor, eventId, reduceMotion) }
    )
}

@SuppressLint("SetJavaScriptEnabled")
private class MascotSurface(context: Context) : WebView(context) {
    private var ready = false
    private var desired = ""
    private var lastEvent: Long? = null

    init {
        setBackgroundColor(Color.TRANSPARENT)
        isFocusable = false
        isFocusableInTouchMode = false
        isVerticalScrollBarEnabled = false
        isHorizontalScrollBarEnabled = false
        importantForAccessibility = IMPORTANT_FOR_ACCESSIBILITY_NO
        settings.apply {
            javaScriptEnabled = true
            blockNetworkLoads = true
            allowFileAccess = false
            allowContentAccess = false
            domStorageEnabled = false
        }
        webViewClient = object : WebViewClient() {
            override fun onPageFinished(view: WebView, url: String?) {
                ready = true
                applyPose()
            }
        }
        val bytes = context.assets.open("coinhabit/mascot.html")
            .use { it.readBytes() }
        loadData(Base64.encodeToString(bytes, Base64.NO_WRAP), "text/html", "base64")
    }

    fun show(pose: CoinPose, cursor: Float, eventId: Long, reduceMotion: Boolean) {
        val x = if ((pose == CoinPose.TrackName || pose == CoinPose.Stroke) && cursor.isFinite())
            cursor.coerceIn(0f, 1f) else 0.5f
        val code = "window.reactToInput('${pose.js}', $x, $reduceMotion)"
        if (code == desired && eventId == lastEvent) return
        desired = code
        lastEvent = eventId
        applyPose()
    }

    private fun applyPose() {
        if (ready && desired.isNotEmpty()) evaluateJavascript(desired, null)
    }
}
