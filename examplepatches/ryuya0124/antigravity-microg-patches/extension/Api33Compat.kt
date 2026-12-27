@file:JvmName("Api33Compat")

package app.antigravitypatch

import android.app.ActivityOptions
import android.app.BroadcastOptions
import android.app.PendingIntent
import android.app.job.JobScheduler
import android.content.Context
import android.content.Intent
import android.content.res.ColorStateList
import android.content.res.Resources
import android.graphics.Bitmap
import android.graphics.Gainmap
import android.graphics.Rect
import android.graphics.Typeface
import android.hardware.camera2.CameraCharacteristics
import android.hardware.camera2.CaptureRequest
import android.media.AudioTrack
import android.os.Build
import android.os.Bundle
import android.service.quicksettings.TileService
import android.util.TypedValue
import android.view.MotionEvent
import android.view.SurfaceView
import android.view.VelocityTracker
import android.view.ViewConfiguration
import android.view.WindowInsets
import android.view.WindowMetrics
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityManager
import android.view.accessibility.AccessibilityNodeInfo
import android.view.inputmethod.CursorAnchorInfo
import android.widget.TextView
import java.util.concurrent.Executor
import java.util.function.IntConsumer

fun forNamespace(scheduler: JobScheduler, namespace: String): JobScheduler =
    if (Build.VERSION.SDK_INT >= 34) scheduler.forNamespace(namespace) else scheduler

fun makeBasicBroadcastOptions(): BroadcastOptions? =
    if (Build.VERSION.SDK_INT >= 34) BroadcastOptions.makeBasic() else null

fun setShareIdentityEnabled(options: BroadcastOptions?, share: Boolean): BroadcastOptions? =
    if (Build.VERSION.SDK_INT >= 34) options?.setShareIdentityEnabled(share) else options

fun broadcastOptionsToBundle(options: BroadcastOptions?): Bundle? =
    if (Build.VERSION.SDK_INT >= 34) options?.toBundle() else null

fun sendBroadcast(context: Context, intent: Intent, receiverPermission: String?, options: Bundle?) {
    if (Build.VERSION.SDK_INT >= 34) context.sendBroadcast(intent, receiverPermission, options)
    else context.sendBroadcast(intent, receiverPermission)
}

fun setPendingIntentBackgroundActivityStartMode(options: ActivityOptions, mode: Int): ActivityOptions =
    if (Build.VERSION.SDK_INT >= 34) options.setPendingIntentBackgroundActivityStartMode(mode) else options

fun setShareIdentityEnabled(options: ActivityOptions, share: Boolean): ActivityOptions =
    if (Build.VERSION.SDK_INT >= 34) options.setShareIdentityEnabled(share) else options

fun sendPendingIntent(intent: PendingIntent, options: Bundle?) {
    // 呼び出し元が取り消しを処理するため、例外はそのまま伝える。
    if (Build.VERSION.SDK_INT >= 34) intent.send(options) else intent.send()
}

fun getDeviceId(context: Context): Int =
    if (Build.VERSION.SDK_INT >= 34) context.deviceId else 0

fun getColor(context: Context, id: Int): Int {
    val mapped = systemColorForSdk(id, Build.VERSION.SDK_INT)
    return if (isLiteralColor(id, mapped)) mapped else context.getColor(mapped)
}

fun getColor(resources: Resources, id: Int, theme: Resources.Theme?): Int {
    val mapped = systemColorForSdk(id, Build.VERSION.SDK_INT)
    return if (isLiteralColor(id, mapped)) mapped else resources.getColor(mapped, theme)
}

fun getColorStateList(context: Context, id: Int): ColorStateList {
    val mapped = systemColorForSdk(id, Build.VERSION.SDK_INT)
    return if (isLiteralColor(id, mapped)) ColorStateList.valueOf(mapped) else context.getColorStateList(mapped)
}

fun getColorStateList(resources: Resources, id: Int, theme: Resources.Theme?): ColorStateList {
    val mapped = systemColorForSdk(id, Build.VERSION.SDK_INT)
    return if (isLiteralColor(id, mapped)) ColorStateList.valueOf(mapped) else resources.getColorStateList(mapped, theme)
}

fun createDeviceContext(context: Context, deviceId: Int): Context =
    if (Build.VERSION.SDK_INT >= 34) context.createDeviceContext(deviceId) else context

fun registerDeviceIdChangeListener(context: Context, executor: Executor, listener: IntConsumer) {
    if (Build.VERSION.SDK_INT >= 34) context.registerDeviceIdChangeListener(executor, listener)
}

fun unregisterDeviceIdChangeListener(context: Context, listener: IntConsumer) {
    if (Build.VERSION.SDK_INT >= 34) context.unregisterDeviceIdChangeListener(listener)
}

fun getWindowMetricsDensity(metrics: WindowMetrics): Float =
    if (Build.VERSION.SDK_INT >= 34) metrics.density else Resources.getSystem().displayMetrics.density

fun systemOverlaysInsetsType(): Int =
    if (Build.VERSION.SDK_INT >= 34) WindowInsets.Type.systemOverlays() else 0

fun actionScrollInDirection(): AccessibilityNodeInfo.AccessibilityAction? =
    if (Build.VERSION.SDK_INT >= 34) AccessibilityNodeInfo.AccessibilityAction.ACTION_SCROLL_IN_DIRECTION else null

fun controlAvailableSettingsOverrides(): CameraCharacteristics.Key<*>? =
    if (Build.VERSION.SDK_INT >= 34) CameraCharacteristics.CONTROL_AVAILABLE_SETTINGS_OVERRIDES else null

fun requestAvailableColorSpaceProfiles(): CameraCharacteristics.Key<*>? =
    if (Build.VERSION.SDK_INT >= 34) CameraCharacteristics.REQUEST_AVAILABLE_COLOR_SPACE_PROFILES else null

fun controlSettingsOverride(): CaptureRequest.Key<*>? =
    if (Build.VERSION.SDK_INT >= 34) CaptureRequest.CONTROL_SETTINGS_OVERRIDE else null

fun extensionStrength(): CaptureRequest.Key<*>? =
    if (Build.VERSION.SDK_INT >= 34) CaptureRequest.EXTENSION_STRENGTH else null

fun setAccessibilityDataSensitive(event: AccessibilityEvent, sensitive: Boolean) {
    if (Build.VERSION.SDK_INT >= 34) event.isAccessibilityDataSensitive = sensitive
}

fun isRequestFromAccessibilityTool(manager: AccessibilityManager): Boolean =
    if (Build.VERSION.SDK_INT >= 34) manager.isRequestFromAccessibilityTool else false

fun isAccessibilityDataSensitive(info: AccessibilityNodeInfo): Boolean =
    if (Build.VERSION.SDK_INT >= 34) info.isAccessibilityDataSensitive else false

fun setAccessibilityDataSensitive(info: AccessibilityNodeInfo, sensitive: Boolean) {
    if (Build.VERSION.SDK_INT >= 34) info.isAccessibilityDataSensitive = sensitive
}

private const val NODE_EXTRAS = "androidx.view.accessibility.AccessibilityNodeInfoCompat."

fun getContainerTitle(info: AccessibilityNodeInfo): CharSequence? =
    if (Build.VERSION.SDK_INT >= 34) info.containerTitle
    else info.extras.getCharSequence("${NODE_EXTRAS}CONTAINER_TITLE_KEY")

fun getBoundsInWindow(info: AccessibilityNodeInfo, bounds: Rect) {
    if (Build.VERSION.SDK_INT >= 34) {
        info.getBoundsInWindow(bounds)
        return
    }
    val saved = info.extras.getParcelable("${NODE_EXTRAS}BOUNDS_IN_WINDOW_KEY", Rect::class.java)
    if (saved != null) bounds.set(saved)
}

fun addVisibleLineBounds(
    builder: CursorAnchorInfo.Builder, left: Float, top: Float, right: Float, bottom: Float
): CursorAnchorInfo.Builder =
    if (Build.VERSION.SDK_INT >= 34) builder.addVisibleLineBounds(left, top, right, bottom) else builder

fun getSystemFontFamilyName(typeface: Typeface): String? =
    if (Build.VERSION.SDK_INT >= 34) typeface.systemFontFamilyName else null

fun setLineHeight(view: TextView, unit: Int, lineHeight: Float) {
    if (!handleSetLineHeightBelow34(view, unit, lineHeight)) view.setLineHeight(unit, lineHeight)
}

// オーバーライド元からの呼び出しでは、Android 14 以降の処理を元の invoke-super に任せる。
fun handleSetLineHeightBelow34(view: TextView, unit: Int, lineHeight: Float): Boolean {
    if (Build.VERSION.SDK_INT >= 34) return false
    view.setLineHeight(Math.round(TypedValue.applyDimension(unit, lineHeight, view.resources.displayMetrics)))
    return true
}

fun getScaledHandwritingSlop(config: ViewConfiguration): Int =
    if (Build.VERSION.SDK_INT >= 34) config.scaledHandwritingSlop else config.scaledTouchSlop

fun getScaledHandwritingGestureLineMargin(config: ViewConfiguration): Int =
    if (Build.VERSION.SDK_INT >= 34) config.scaledHandwritingGestureLineMargin else 0

fun getScaledMinimumFlingVelocity(config: ViewConfiguration, inputDeviceId: Int, axis: Int, source: Int): Int =
    if (Build.VERSION.SDK_INT >= 34) config.getScaledMinimumFlingVelocity(inputDeviceId, axis, source)
    else config.scaledMinimumFlingVelocity

fun getScaledMaximumFlingVelocity(config: ViewConfiguration, inputDeviceId: Int, axis: Int, source: Int): Int =
    if (Build.VERSION.SDK_INT >= 34) config.getScaledMaximumFlingVelocity(inputDeviceId, axis, source)
    else config.scaledMaximumFlingVelocity

fun getAxisVelocity(tracker: VelocityTracker, axis: Int): Float {
    if (Build.VERSION.SDK_INT >= 34) return tracker.getAxisVelocity(axis)
    return when (axis) {
        MotionEvent.AXIS_X -> tracker.xVelocity
        MotionEvent.AXIS_Y -> tracker.yVelocity
        else -> 0f
    }
}

// SDK の非 null 宣言に合わせる。拡張のビルドでは Kotlin の引数検査を挿入せず、
// 配列は元の DEX と同じ型のままフレームワークへ渡す。
fun obtainMotionEvent(
    downTime: Long, eventTime: Long, action: Int, pointerCount: Int,
    pointerProperties: Array<MotionEvent.PointerProperties>, pointerCoords: Array<MotionEvent.PointerCoords>,
    metaState: Int, buttonState: Int, xPrecision: Float, yPrecision: Float,
    deviceId: Int, edgeFlags: Int, source: Int, displayId: Int, flags: Int, classification: Int
): MotionEvent? {
    if (Build.VERSION.SDK_INT >= 34) {
        return MotionEvent.obtain(
            downTime, eventTime, action, pointerCount, pointerProperties, pointerCoords, metaState, buttonState,
            xPrecision, yPrecision, deviceId, edgeFlags, source, displayId, flags, classification
        )
    }
    // Android 13 では displayId を取る 15 引数版の利用が制限されるため、公開 API の既定画面を使う。
    return MotionEvent.obtain(
        downTime, eventTime, action, pointerCount, pointerProperties, pointerCoords, metaState, buttonState,
        xPrecision, yPrecision, deviceId, edgeFlags, source, flags
    )
}

fun setSurfaceLifecycle(view: SurfaceView, lifecycle: Int) {
    if (Build.VERSION.SDK_INT >= 34) view.setSurfaceLifecycle(lifecycle)
}

fun setAudioTrackContext(builder: AudioTrack.Builder, context: Context): AudioTrack.Builder =
    if (Build.VERSION.SDK_INT >= 34) builder.setContext(context) else builder

fun hasGainmap(bitmap: Bitmap): Boolean =
    if (Build.VERSION.SDK_INT >= 34) bitmap.hasGainmap() else false

fun getGainmap(bitmap: Bitmap): Gainmap? =
    if (Build.VERSION.SDK_INT >= 34) bitmap.gainmap else null

fun startActivityAndCollapse(service: TileService, pendingIntent: PendingIntent) {
    if (Build.VERSION.SDK_INT >= 34) {
        service.startActivityAndCollapse(pendingIntent)
        return
    }
    try {
        pendingIntent.send()
    } catch (_: PendingIntent.CanceledException) {
        // 取り消された操作は実行しない。
    }
}
