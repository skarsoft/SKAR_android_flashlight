package com.skar.flashlight

import android.content.Context
import android.hardware.camera2.CameraAccessException
import android.hardware.camera2.CameraCharacteristics
import android.hardware.camera2.CameraManager
import android.os.Handler
import android.os.Looper

/** Controls the rear camera flash LED in torch mode. Needs no CAMERA permission. */
class TorchController(context: Context) {
    private val cameraManager = context.getSystemService(Context.CAMERA_SERVICE) as CameraManager
    private val cameraId: String? = findFlashCamera()
    private var listener: ((Boolean) -> Unit)? = null
    private var registered = false

    val isAvailable: Boolean get() = cameraId != null

    var isOn: Boolean = false
        private set

    private val callback = object : CameraManager.TorchCallback() {
        override fun onTorchModeChanged(id: String, enabled: Boolean) {
            if (id == cameraId) {
                isOn = enabled
                listener?.invoke(enabled)
            }
        }

        override fun onTorchModeUnavailable(id: String) {
            if (id == cameraId) {
                isOn = false
                listener?.invoke(false)
            }
        }
    }

    /** Returns false if the torch could not be switched (no flash, camera busy, ...). */
    fun setOn(on: Boolean): Boolean {
        val id = cameraId ?: return false
        return try {
            cameraManager.setTorchMode(id, on)
            isOn = on
            true
        } catch (e: CameraAccessException) {
            false
        } catch (e: IllegalArgumentException) {
            false
        }
    }

    fun toggle(): Boolean = setOn(!isOn)

    /** Starts listening for torch changes (also from the system or other apps). Fires once with the current state. */
    fun register(listener: (Boolean) -> Unit) {
        this.listener = listener
        if (!registered && cameraId != null) {
            cameraManager.registerTorchCallback(callback, Handler(Looper.getMainLooper()))
            registered = true
        }
    }

    fun unregister() {
        listener = null
        if (registered) {
            cameraManager.unregisterTorchCallback(callback)
            registered = false
        }
    }

    private fun findFlashCamera(): String? = try {
        val ids = cameraManager.cameraIdList
        ids.firstOrNull { id ->
            val c = cameraManager.getCameraCharacteristics(id)
            c.get(CameraCharacteristics.FLASH_INFO_AVAILABLE) == true &&
                c.get(CameraCharacteristics.LENS_FACING) == CameraCharacteristics.LENS_FACING_BACK
        } ?: ids.firstOrNull { id ->
            cameraManager.getCameraCharacteristics(id).get(CameraCharacteristics.FLASH_INFO_AVAILABLE) == true
        }
    } catch (e: CameraAccessException) {
        null
    }
}
