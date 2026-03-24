package com.matte.ui.overlay

import android.content.Context
import android.graphics.PixelFormat
import android.view.Gravity
import android.view.WindowManager
import android.widget.FrameLayout
import android.widget.ProgressBar

class FloatingIndicator(private val context: Context) {

    private val windowManager = context.getSystemService(Context.WINDOW_SERVICE) as WindowManager
    private var indicatorView: FrameLayout? = null

    private val layoutParams = WindowManager.LayoutParams(
        WindowManager.LayoutParams.WRAP_CONTENT,
        WindowManager.LayoutParams.WRAP_CONTENT,
        WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
        WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
            WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE,
        PixelFormat.TRANSLUCENT,
    ).apply {
        gravity = Gravity.BOTTOM or Gravity.END
        x = 48
        y = 200
    }

    fun show() {
        if (indicatorView != null) return

        val container = FrameLayout(context).apply {
            val size = (40 * context.resources.displayMetrics.density).toInt()
            val spinner = ProgressBar(context).apply {
                layoutParams = FrameLayout.LayoutParams(size, size)
            }
            addView(spinner)
            val padding = (8 * context.resources.displayMetrics.density).toInt()
            setPadding(padding, padding, padding, padding)
        }

        indicatorView = container
        try {
            windowManager.addView(container, layoutParams)
        } catch (_: Exception) {
            indicatorView = null
        }
    }

    fun hide() {
        indicatorView?.let { view ->
            try {
                windowManager.removeView(view)
            } catch (_: Exception) {
                // View may already be removed
            }
            indicatorView = null
        }
    }
}
