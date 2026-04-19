package com.temurx.arindoornavigation.ui.ar

import android.content.Context
import android.hardware.display.DisplayManager
import android.view.WindowManager
import com.google.ar.core.Session

/**
 * Handles display rotation changes for ARCore.
 * Ensures the camera orientation stays correct when the screen rotates.
 */
class DisplayRotationHelper(private val context: Context) :
    DisplayManager.DisplayListener {

    private var viewportChanged = true
    private var viewportWidth = 0
    private var viewportHeight = 0

    private val displayManager =
        context.getSystemService(Context.DISPLAY_SERVICE) as DisplayManager

    init {
        displayManager.registerDisplayListener(this, null)
    }

    fun onSurfaceChanged(width: Int, height: Int) {
        viewportWidth = width
        viewportHeight = height
        viewportChanged = true
    }

    fun updateSessionIfNeeded(session: Session) {
        if (viewportChanged) {
            val windowManager =
                context.getSystemService(Context.WINDOW_SERVICE) as WindowManager
            @Suppress("DEPRECATION")
            val displayRotation = windowManager.defaultDisplay.rotation
            session.setDisplayGeometry(displayRotation, viewportWidth, viewportHeight)
            viewportChanged = false
        }
    }

    fun unregister() {
        displayManager.unregisterDisplayListener(this)
    }

    override fun onDisplayAdded(displayId: Int) {}
    override fun onDisplayRemoved(displayId: Int) {}
    override fun onDisplayChanged(displayId: Int) {
        viewportChanged = true
    }
}
