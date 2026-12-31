package com.bxk.cubeguide.ui

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.ImageFormat
import android.hardware.camera2.*
import android.media.ImageReader
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.view.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import kotlin.math.abs

/** Watches the front camera for a hand sweeping across. Frames are never saved. */
@SuppressLint("MissingPermission")
@Composable
fun CameraSwipe(onSwipe: (String) -> Unit, onError: () -> Unit, preview: Surface? = null) {
    val context = LocalContext.current
    val swipe by rememberUpdatedState(onSwipe)
    val error by rememberUpdatedState(onError)
    DisposableEffect(preview) {
        val handler = Handler(Looper.getMainLooper())
        var device: CameraDevice? = null
        var reader: ImageReader? = null
        var closed = false
        try {
            val manager = context.getSystemService(Context.CAMERA_SERVICE) as CameraManager
            val id = manager.cameraIdList.first {
                manager.getCameraCharacteristics(it).get(CameraCharacteristics.LENS_FACING) == CameraCharacteristics.LENS_FACING_FRONT
            }
            val info = manager.getCameraCharacteristics(id)
            val turn = info.get(CameraCharacteristics.SENSOR_ORIENTATION) ?: 270
            val size = info.get(CameraCharacteristics.SCALER_STREAM_CONFIGURATION_MAP)!!
                .getOutputSizes(ImageFormat.YUV_420_888).minByOrNull { abs(it.width - 320) }!!
            val r = ImageReader.newInstance(size.width, size.height, ImageFormat.YUV_420_888, 2)
            reader = r
            var previous: IntArray? = null
            var first: Pair<Float, Float>? = null
            var last: Pair<Float, Float>? = null
            var quietUntil = 0L
            r.setOnImageAvailableListener({ source ->
                val image = source.acquireLatestImage() ?: return@setOnImageAvailableListener
                val plane = image.planes[0]
                val w = image.width / 4
                val h = image.height / 4
                val now = IntArray(w * h) {
                    plane.buffer.get((it / w) * 4 * plane.rowStride + (it % w) * 4 * plane.pixelStride).toInt() and 255
                }
                image.close()
                val old = previous
                previous = now
                if (old == null || SystemClock.elapsedRealtime() < quietUntil) return@setOnImageAvailableListener
                var count = 0
                var sx = 0f
                var sy = 0f
                for (i in now.indices) if (abs(now[i] - old[i]) > 30) {
                    count++
                    sx += (i % w).toFloat() / w
                    sy += (i / w).toFloat() / h
                }
                if (count > now.size / 25) {
                    val x = sx / count
                    val y = sy / count
                    // Turn upright, then mirror so right means the user's right.
                    val (ux, uy) = when (turn) {
                        90 -> 1 - y to x
                        270 -> y to 1 - x
                        180 -> 1 - x to 1 - y
                        else -> x to y
                    }
                    last = 1 - ux to uy
                    if (first == null) first = last
                } else {
                    val a = first
                    val b = last
                    first = null
                    if (a != null && b != null) {
                        val dx = b.first - a.first
                        val dy = b.second - a.second
                        if (maxOf(abs(dx), abs(dy)) > 0.2f) {
                            quietUntil = SystemClock.elapsedRealtime() + 1200
                            swipe(if (abs(dx) > abs(dy)) (if (dx > 0) "right" else "left") else (if (dy > 0) "down" else "up"))
                        }
                    }
                }
            }, handler)
            manager.openCamera(id, object : CameraDevice.StateCallback() {
                override fun onOpened(camera: CameraDevice) {
                    if (closed) return camera.close()
                    device = camera
                    try {
                        val targets = listOfNotNull(r.surface, preview)
                        val request = camera.createCaptureRequest(CameraDevice.TEMPLATE_PREVIEW).apply { targets.forEach { addTarget(it) } }
                        @Suppress("DEPRECATION")
                        camera.createCaptureSession(targets, object : CameraCaptureSession.StateCallback() {
                            override fun onConfigured(session: CameraCaptureSession) {
                                if (!closed) runCatching { session.setRepeatingRequest(request.build(), null, handler) }.onFailure { error() }
                            }
                            override fun onConfigureFailed(session: CameraCaptureSession) = error()
                        }, handler)
                    } catch (e: Exception) { error() }
                }
                override fun onDisconnected(camera: CameraDevice) = camera.close()
                override fun onError(camera: CameraDevice, code: Int) { camera.close(); error() }
            }, handler)
        } catch (e: Exception) { error() }
        onDispose {
            closed = true
            device?.close()
            reader?.close()
        }
    }
}
