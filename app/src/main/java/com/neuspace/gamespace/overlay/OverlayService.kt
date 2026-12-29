package com.neuspace.gamespace.overlay

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.graphics.Color
import android.graphics.PixelFormat
import android.graphics.drawable.GradientDrawable
import android.os.Build
import android.os.IBinder
import android.provider.Settings
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import android.widget.TextView
import androidx.core.app.ContextCompat
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.neuspace.gamespace.R

class OverlayService : Service() {

    private var windowManager: WindowManager? = null
    private var bubbleView: View? = null

    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
        startForegroundServiceNotification()
        addBubble()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        return START_STICKY
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onDestroy() {
        removeBubble()
        super.onDestroy()
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "NeuSpace Overlay",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Dịch vụ overlay NeuSpace"
            }
            val manager = getSystemService(NotificationManager::class.java)
            manager?.createNotificationChannel(channel)
        }
    }

    private fun buildNotification(): Notification {
        val builder = NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle(getString(R.string.app_name))
            .setContentText(getString(R.string.overlay_notification_text))
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setOngoing(true)
        return builder.build()
    }

    private fun startForegroundServiceNotification() {
        val notification = buildNotification()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            startForeground(
                NOTIFICATION_ID,
                notification,
                ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE
            )
        } else {
            startForeground(NOTIFICATION_ID, notification)
        }
    }

    private fun addBubble() {
        if (!canDrawOverlays(this)) return

        val bubble = TextView(this).apply {
            text = "N"
            textSize = 20f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
            contentDescription = "NeuSpace"
            background = GradientDrawable().apply {
                shape = GradientDrawable.OVAL
                setColor(Color.parseColor("#5B8CFF"))
                setStroke(dpToPx(1), Color.argb(80, 255, 255, 255))
            }
        }

        val params = WindowManager.LayoutParams(
            dpToPx(BUBBLE_SIZE_DP),
            dpToPx(BUBBLE_SIZE_DP),
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = dpToPx(16)
            y = dpToPx(120)
        }

        bubble.setOnTouchListener { _, event ->
            onBubbleTouch(bubble, params, event)
        }

        val wm = getSystemService(WINDOW_SERVICE) as WindowManager
        windowManager = wm
        bubbleView = bubble
        try {
            wm.addView(bubble, params)
        } catch (e: Exception) {
            bubbleView = null
        }
    }

    private fun onBubbleTouch(
        view: View,
        params: WindowManager.LayoutParams,
        event: MotionEvent
    ): Boolean {
        return when (event.action) {
            MotionEvent.ACTION_DOWN -> {
                initialX = params.x
                initialY = params.y
                touchDownX = event.rawX
                touchDownY = event.rawY
                touchDownTime = System.currentTimeMillis()
                true
            }
            MotionEvent.ACTION_MOVE -> {
                params.x = initialX + (event.rawX - touchDownX).toInt()
                params.y = initialY + (event.rawY - touchDownY).toInt()
                try {
                    windowManager?.updateViewLayout(view, params)
                } catch (e: Exception) {
                    // view đã bị gỡ; bỏ qua lỗi cập nhật
                }
                true
            }
            MotionEvent.ACTION_UP -> {
                val movedX = kotlin.math.abs(event.rawX - touchDownX)
                val movedY = kotlin.math.abs(event.rawY - touchDownY)
                val elapsed = System.currentTimeMillis() - touchDownTime
                val isShortTap = movedX < dpToPx(SLOP_DP).toFloat() &&
                    movedY < dpToPx(SLOP_DP).toFloat() &&
                    elapsed < TAP_TIMEOUT_MS
                if (isShortTap) {
                    openAppAndStop()
                }
                true
            }
            MotionEvent.ACTION_CANCEL -> true
            else -> false
        }
    }

    private fun openAppAndStop() {
        val launchIntent = packageManager.getLaunchIntentForPackage(packageName)
        if (launchIntent != null) {
            launchIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            try {
                startActivity(launchIntent)
            } catch (e: Exception) {
                // Không mở được app; vẫn dừng service để bubble không kẹt
            }
        }
        stopSelf()
    }

    private fun removeBubble() {
        val bubble = bubbleView ?: return
        try {
            windowManager?.removeView(bubble)
        } catch (e: Exception) {
            // view đã bị gỡ bởi hệ thống; bỏ qua
        } finally {
            bubbleView = null
            windowManager = null
        }
    }

    private fun dpToPx(dp: Int): Int {
        val density = resources.displayMetrics.density
        return (dp * density).toInt()
    }

    private var initialX: Int = 0
    private var initialY: Int = 0
    private var touchDownX: Float = 0f
    private var touchDownY: Float = 0f
    private var touchDownTime: Long = 0L

    companion object {
        private const val CHANNEL_ID = "neuspace_overlay"
        private const val NOTIFICATION_ID = 1
        private const val BUBBLE_SIZE_DP = 48
        private const val SLOP_DP = 12
        private const val TAP_TIMEOUT_MS = 300L

        fun start(context: Context) {
            val intent = Intent(context, OverlayService::class.java)
            ContextCompat.startForegroundService(context, intent)
        }

        fun stop(context: Context) {
            val intent = Intent(context, OverlayService::class.java)
            context.stopService(intent)
        }

        fun canDrawOverlays(context: Context): Boolean =
            Settings.canDrawOverlays(context)
    }
}
