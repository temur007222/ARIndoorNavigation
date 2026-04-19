package com.temurx.arindoornavigation.utils

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import com.google.ar.core.ArCoreApk
import com.google.ar.core.Config
import com.google.ar.core.Session
import com.google.ar.core.exceptions.*

class ARCoreHelper(private val activity: Activity) {

    companion object {
        private const val TAG = "ARCoreHelper"
    }

    private var installRequested = false
    private var session: Session? = null

    /**
     * Check if ARCore is available and handle gracefully
     */
    fun checkARCoreAvailability(): ARCoreStatus {
        return try {
            val availability = ArCoreApk.getInstance().checkAvailability(activity)

            Logger.d(TAG, "ARCore availability: $availability")

            when (availability) {
                ArCoreApk.Availability.SUPPORTED_INSTALLED -> {
                    ARCoreStatus.READY
                }
                ArCoreApk.Availability.SUPPORTED_APK_TOO_OLD,
                ArCoreApk.Availability.SUPPORTED_NOT_INSTALLED -> {
                    ARCoreStatus.NEEDS_INSTALL
                }
                ArCoreApk.Availability.UNSUPPORTED_DEVICE_NOT_CAPABLE -> {
                    Logger.w(TAG, "Device does not support ARCore")
                    ARCoreStatus.UNSUPPORTED
                }
                ArCoreApk.Availability.UNKNOWN_CHECKING,
                ArCoreApk.Availability.UNKNOWN_ERROR,
                ArCoreApk.Availability.UNKNOWN_TIMED_OUT -> {
                    Logger.w(TAG, "ARCore status unknown: $availability")
                    ARCoreStatus.UNSUPPORTED // Treat as unsupported to allow fallback
                }
                else -> {
                    Logger.w(TAG, "Unexpected ARCore availability: $availability")
                    ARCoreStatus.UNSUPPORTED
                }
            }
        } catch (e: Exception) {
            Logger.e(TAG, "Error checking ARCore availability", e)
            ARCoreStatus.UNSUPPORTED // Allow app to continue in fallback mode
        }
    }

    /**
     * Request ARCore installation - returns true if should continue
     */
    fun requestInstall(): Boolean {
        return try {
            when (ArCoreApk.getInstance().requestInstall(activity, !installRequested)) {
                ArCoreApk.InstallStatus.INSTALL_REQUESTED -> {
                    installRequested = true
                    false // Installation started, wait for result
                }
                ArCoreApk.InstallStatus.INSTALLED -> {
                    true // Already installed
                }
            }
        } catch (e: Exception) {
            Logger.e(TAG, "Error requesting ARCore install", e)
            false
        }
    }

    /**
     * Create ARCore session with error handling
     */
    fun createSession(): Session? {
        return try {
            session = Session(activity)

            val config = Config(session).apply {
                planeFindingMode = Config.PlaneFindingMode.HORIZONTAL_AND_VERTICAL
                depthMode = Config.DepthMode.AUTOMATIC
                instantPlacementMode = Config.InstantPlacementMode.LOCAL_Y_UP
                lightEstimationMode = Config.LightEstimationMode.AMBIENT_INTENSITY
                updateMode = Config.UpdateMode.LATEST_CAMERA_IMAGE
            }

            session?.configure(config)
            Logger.d(TAG, "ARCore session created successfully")
            session

        } catch (e: UnavailableArcoreNotInstalledException) {
            Logger.w(TAG, "ARCore not installed - will use fallback mode")
            null
        } catch (e: UnavailableApkTooOldException) {
            Logger.w(TAG, "ARCore APK too old - will use fallback mode")
            null
        } catch (e: UnavailableSdkTooOldException) {
            Logger.w(TAG, "Android SDK too old - will use fallback mode")
            null
        } catch (e: UnavailableDeviceNotCompatibleException) {
            Logger.w(TAG, "Device not compatible - will use fallback mode")
            null
        } catch (e: Exception) {
            Logger.e(TAG, "Error creating ARCore session - will use fallback mode", e)
            null
        }
    }

    /**
     * Resume session with error handling
     */
    fun resumeSession(): Boolean {
        return try {
            session?.resume()
            Logger.d(TAG, "ARCore session resumed")
            true
        } catch (e: CameraNotAvailableException) {
            Logger.e(TAG, "Camera not available", e)
            false
        } catch (e: Exception) {
            Logger.e(TAG, "Error resuming session", e)
            false
        }
    }

    fun pauseSession() {
        session?.pause()
        Logger.d(TAG, "ARCore session paused")
    }

    fun closeSession() {
        session?.close()
        session = null
        Logger.d(TAG, "ARCore session closed")
    }

    fun getSession(): Session? = session

    /**
     * Convenience method: returns true if ARCore is ready to use.
     */
    fun isARCoreAvailable(): Boolean {
        return checkARCoreAvailability() == ARCoreStatus.READY
    }

    fun openAppSettings() {
        val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
            data = Uri.fromParts("package", activity.packageName, null)
        }
        activity.startActivity(intent)
    }

    enum class ARCoreStatus {
        READY,
        NEEDS_INSTALL,
        UNSUPPORTED,
        UNKNOWN,
        ERROR
    }
}