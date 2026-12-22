package com.poketlinux.probe.diagnostics

import android.content.Context
import android.content.pm.PackageManager
import android.opengl.GLES20
import android.view.Display
import android.view.WindowManager
import com.poketlinux.probe.model.CheckResult
import com.poketlinux.probe.model.Status
import javax.microedition.khronos.egl.EGL10
import javax.microedition.khronos.egl.EGLConfig
import javax.microedition.khronos.egl.EGLContext
import javax.microedition.khronos.egl.EGLDisplay
import javax.microedition.khronos.egl.EGLSurface

object GraphicsChecks {
    fun run(context: Context): List<CheckResult> {
        val pc = DiagnosticsUtils.processContext()
        val now = DiagnosticsUtils.now()
        val list = mutableListOf<CheckResult>()

        // OpenGL ES via EGL (read-only queries, no rendering, no ioctl)
        var glVendor = "no disponible"
        var glRenderer = "no disponible"
        var glVersion = "no disponible"
        var glError: String? = null
        var eglDisplay: EGLDisplay? = null
        var eglContext: EGLContext? = null
        var eglSurface: EGLSurface? = null
        try {
            val egl = EGLContext.getEGL() as EGL10
            val display: EGLDisplay = egl.eglGetDisplay(EGL10.EGL_DEFAULT_DISPLAY)
            eglDisplay = display
            egl.eglInitialize(display, IntArray(2))
            val configAttr = intArrayOf(
                EGL10.EGL_RENDERABLE_TYPE, 4, // EGL_OPENGL_ES2_BIT
                EGL10.EGL_SURFACE_TYPE, EGL10.EGL_PBUFFER_BIT,
                EGL10.EGL_NONE
            )
            val configs = arrayOfNulls<EGLConfig>(1)
            val numConfigs = IntArray(1)
            egl.eglChooseConfig(display, configAttr, configs, 1, numConfigs)
            if (configs[0] == null) {
                // Fallback: try without pbuffer
                val fallbackAttr = intArrayOf(
                    EGL10.EGL_RENDERABLE_TYPE, 4,
                    EGL10.EGL_NONE
                )
                egl.eglChooseConfig(display, fallbackAttr, configs, 1, numConfigs)
            }
            val ctxAttr = intArrayOf(0x3098, 2, EGL10.EGL_NONE) // EGL_CONTEXT_CLIENT_VERSION
            val ctx = egl.eglCreateContext(display, configs[0], EGL10.EGL_NO_CONTEXT, ctxAttr)
            eglContext = ctx
            // Create a 1x1 pbuffer surface for makeCurrent
            val pbufferAttr = intArrayOf(
                EGL10.EGL_WIDTH, 1,
                EGL10.EGL_HEIGHT, 1,
                EGL10.EGL_NONE
            )
            val surface = egl.eglCreatePbufferSurface(display, configs[0], pbufferAttr)
            eglSurface = surface
            egl.eglMakeCurrent(display, surface, surface, ctx)
            glVendor = GLES20.glGetString(GLES20.GL_VENDOR) ?: "null"
            glRenderer = GLES20.glGetString(GLES20.GL_RENDERER) ?: "null"
            glVersion = GLES20.glGetString(GLES20.GL_VERSION) ?: "null"
            egl.eglMakeCurrent(display, EGL10.EGL_NO_SURFACE, EGL10.EGL_NO_SURFACE, EGL10.EGL_NO_CONTEXT)
        } catch (e: Exception) {
            glError = "${e.javaClass.simpleName}: ${e.message}"
        } finally {
            try {
                val egl = EGLContext.getEGL() as EGL10
                if (eglSurface != null) egl.eglDestroySurface(eglDisplay, eglSurface)
                if (eglContext != null) egl.eglDestroyContext(eglDisplay, eglContext)
                if (eglDisplay != null) egl.eglTerminate(eglDisplay)
            } catch (_: Exception) {
            }
        }

        list += CheckResult("gfx.gl.vendor", "OpenGL ES - fabricante", glVendor,
            if (glError == null) Status.CONFIRMED else Status.ERROR, "EGL/GLES20", pc, now, glError)
        list += CheckResult("gfx.gl.renderer", "OpenGL ES - renderer", glRenderer,
            if (glError == null) Status.CONFIRMED else Status.ERROR, "EGL/GLES20", pc, now, glError)
        list += CheckResult("gfx.gl.version", "OpenGL ES - version", glVersion,
            if (glError == null) Status.CONFIRMED else Status.ERROR, "EGL/GLES20", pc, now, glError)

        // Vulkan via PackageManager (no driver init, no rendering)
        val pm = context.packageManager
        val availableFeatures = pm.systemAvailableFeatures ?: emptyArray()
        val vulkanFeatures = availableFeatures.filter { it.name != null && it.name.contains("vulkan", ignoreCase = true) }
        val vulkanSummary = if (vulkanFeatures.isEmpty()) "sin features Vulkan anunciadas" else vulkanFeatures.joinToString { "${it.name}=${it.version}" }
        list += CheckResult("gfx.vulkan.features", "Vulkan - features del sistema", vulkanSummary, Status.CONFIRMED, "PackageManager.systemAvailableFeatures", pc, now)

        val hasVulkanHw = pm.hasSystemFeature(PackageManager.FEATURE_VULKAN_HARDWARE_LEVEL)
        list += CheckResult("gfx.vulkan.hw_level", "Vulkan - nivel de hardware anunciado",
            hasVulkanHw.toString(), Status.CONFIRMED, "PackageManager.hasSystemFeature", pc, now)

        // Screen
        val wm = context.getSystemService(Context.WINDOW_SERVICE) as WindowManager
        val disp: Display = wm.defaultDisplay
        val refreshRate = disp.refreshRate
        list += CheckResult("gfx.screen.refresh", "Frecuencia de refresco (Hz)", refreshRate.toString(), Status.CONFIRMED, "Display.getRefreshRate", pc, now)
        val mode = disp.mode
        list += CheckResult("gfx.screen.mode", "Modo de pantalla", "${mode.physicalWidth}x${mode.physicalHeight} @ ${mode.refreshRate}Hz", Status.CONFIRMED, "Display.Mode", pc, now)

        val metrics = android.util.DisplayMetrics()
        disp.getMetrics(metrics)
        list += CheckResult("gfx.screen.density", "Densidad (dpi)", metrics.densityDpi.toString(), Status.CONFIRMED, "DisplayMetrics", pc, now)
        list += CheckResult("gfx.screen.size", "Resolucion (px)", "${metrics.widthPixels}x${metrics.heightPixels}", Status.CONFIRMED, "DisplayMetrics", pc, now)

        // Vendor properties from build (not runtime driver)
        list += CheckResult("gfx.note", "Nota sobre PanVK", "PanVK no se evalua en esta sonda. Android anuncia Vulkan del fabricante (Mali), no PanVK.", Status.CONFIRMED, "documentacion del proyecto", pc, now)

        return list
    }
}
