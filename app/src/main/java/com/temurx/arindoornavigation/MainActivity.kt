package com.temurx.arindoornavigation

import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.temurx.arindoornavigation.data.models.NavigationMode
import com.temurx.arindoornavigation.databinding.ActivityMainBinding
import com.temurx.arindoornavigation.ui.common.PermissionHandler
import com.temurx.arindoornavigation.ui.destination.DestinationSelectionActivity
import com.temurx.arindoornavigation.ui.start.StartSelectionActivity
import com.temurx.arindoornavigation.utils.ARCoreHelper
import com.temurx.arindoornavigation.utils.Logger

class MainActivity : AppCompatActivity() {

    companion object {
        private const val TAG = "MainActivity"
        const val EXTRA_NAVIGATION_MODE = "navigation_mode"
    }

    private lateinit var binding: ActivityMainBinding
    private lateinit var permissionHandler: PermissionHandler
    private lateinit var arCoreHelper: ARCoreHelper

    private var isARCoreReady = false
    private var hasPermission = false
    private var arCoreStatus: ARCoreHelper.ARCoreStatus = ARCoreHelper.ARCoreStatus.UNKNOWN

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        permissionHandler = PermissionHandler(this)
        arCoreHelper = ARCoreHelper(this)

        setupUI()
        checkRequirements()
    }

    private fun setupUI() {
        // AR Mode button
        binding.btnStartNavigation.setOnClickListener {
            if (isARCoreReady && hasPermission) {
                startNavigation(NavigationMode.AR_MODE)
            }
        }

        // Map Mode button (fallback for non-AR devices)
        binding.btnMapMode.setOnClickListener {
            startNavigation(NavigationMode.MAP_MODE)
        }

        // Request permission button
        binding.btnRequestPermission.setOnClickListener {
            permissionHandler.requestCameraPermission()
        }
    }

    private fun startNavigation(mode: NavigationMode) {
        Logger.i(TAG, "Starting navigation in $mode")

        val intent = Intent(this, StartSelectionActivity::class.java).apply {
            putExtra(EXTRA_NAVIGATION_MODE, mode.name)
        }
        startActivity(intent)
    }

    private fun checkRequirements() {
        // Check ARCore
        arCoreStatus = arCoreHelper.checkARCoreAvailability()
        checkARCore()

        // Check permissions
        checkPermissions()

        // Update UI
        updateUIState()
    }

    private fun checkARCore() {
        when (arCoreStatus) {
            ARCoreHelper.ARCoreStatus.READY -> {
                isARCoreReady = arCoreHelper.requestInstall()
                binding.tvARCoreStatus.text = "✓ ARCore is ready"
                binding.tvARCoreStatus.setTextColor(getColor(android.R.color.holo_green_dark))
                binding.tvARModeDescription.text = "Your device supports full AR navigation"
                Logger.i(TAG, "ARCore is ready")
            }
            ARCoreHelper.ARCoreStatus.NEEDS_INSTALL -> {
                isARCoreReady = false
                binding.tvARCoreStatus.text = "⚠ ARCore needs installation"
                binding.tvARCoreStatus.setTextColor(getColor(android.R.color.holo_orange_dark))
                binding.tvARModeDescription.text = "Attempting to install ARCore..."
                arCoreHelper.requestInstall()
                Logger.w(TAG, "ARCore installation required")
            }
            ARCoreHelper.ARCoreStatus.UNSUPPORTED -> {
                isARCoreReady = false
                binding.tvARCoreStatus.text = "✗ AR not available on this device"
                binding.tvARCoreStatus.setTextColor(getColor(android.R.color.holo_red_dark))
                binding.tvARModeDescription.text = "Use Map Mode for 2D navigation"
                binding.btnStartNavigation.isEnabled = false
                binding.btnMapMode.visibility = View.VISIBLE
                Logger.w(TAG, "Device does not support ARCore - enabling fallback mode")
            }
            else -> {
                isARCoreReady = false
                binding.tvARCoreStatus.text = "⚠ AR status unknown"
                binding.tvARCoreStatus.setTextColor(getColor(android.R.color.holo_orange_dark))
                binding.tvARModeDescription.text = "Use Map Mode for 2D navigation"
                binding.btnMapMode.visibility = View.VISIBLE
                Logger.w(TAG, "ARCore status unknown - enabling fallback mode")
            }
        }
    }

    private fun checkPermissions() {
        hasPermission = permissionHandler.hasCameraPermission()

        if (hasPermission) {
            binding.tvPermissionStatus.text = "✓ Camera permission granted"
            binding.tvPermissionStatus.setTextColor(getColor(android.R.color.holo_green_dark))
            binding.btnRequestPermission.visibility = View.GONE
            Logger.i(TAG, "Camera permission granted")
        } else {
            // Only show permission requirement if AR is available
            if (arCoreStatus == ARCoreHelper.ARCoreStatus.READY ||
                arCoreStatus == ARCoreHelper.ARCoreStatus.NEEDS_INSTALL) {
                binding.tvPermissionStatus.text = "⚠ Camera permission required for AR"
                binding.tvPermissionStatus.setTextColor(getColor(android.R.color.holo_orange_dark))
                binding.btnRequestPermission.visibility = View.VISIBLE
            } else {
                binding.tvPermissionStatus.text = "ℹ Camera not needed for Map Mode"
                binding.tvPermissionStatus.setTextColor(getColor(android.R.color.darker_gray))
                binding.btnRequestPermission.visibility = View.GONE
            }
            Logger.w(TAG, "Camera permission not granted")
        }
    }

    private fun updateUIState() {
        val arReady = isARCoreReady && hasPermission
        binding.btnStartNavigation.isEnabled = arReady

        // Always enable map mode as fallback
        binding.btnMapMode.isEnabled = true

        // Show map mode button if AR is not fully ready
        if (!arReady) {
            binding.btnMapMode.visibility = View.VISIBLE
        }

        if (arReady) {
            Logger.i(TAG, "AR mode ready")
        } else {
            Logger.i(TAG, "AR mode not ready - Map mode available")
        }
    }

    private fun showToast(message: String) {
        android.widget.Toast.makeText(this, message, android.widget.Toast.LENGTH_SHORT).show()
    }

    override fun onResume() {
        super.onResume()
        checkRequirements()
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)

        when (requestCode) {
            PermissionHandler.CAMERA_PERMISSION_CODE -> {
                if (grantResults.isNotEmpty() &&
                    grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                    Logger.i(TAG, "Camera permission granted by user")
                    checkPermissions()
                    updateUIState()
                } else {
                    Logger.w(TAG, "Camera permission denied - map mode still available")
                    if (permissionHandler.shouldShowPermissionRationale()) {
                        showPermissionRationaleDialog()
                    }
                    // Still allow map mode
                    updateUIState()
                }
            }
        }
    }

    private fun showPermissionRationaleDialog() {
        AlertDialog.Builder(this)
            .setTitle("Camera Permission")
            .setMessage("Camera is needed for AR navigation. You can still use Map Mode without camera access.")
            .setPositiveButton("Grant") { _, _ ->
                permissionHandler.requestCameraPermission()
            }
            .setNegativeButton("Use Map Mode") { _, _ ->
                binding.btnMapMode.visibility = View.VISIBLE
            }
            .show()
    }
}