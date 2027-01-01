package dev.jason.gboardpatches.patches.gboard.features.immersive

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.Opcode

/*
 * Fingerprints for the ported Immersive Keyboard patches
 * (JacksonJones2003/immersive-keyboard-patches, GPLv3).
 */

/**
 * The runtime extension the ported patches hook into. It is the extension dex of upstream release
 * v1.21.3, bundled unchanged: its classes live in `app.immersivekeyboard.extension`.
 */
internal const val IMMERSIVE_KEYBOARD_EXTENSION = "extensions/immersive-keyboard.mpe"

/**
 * Static initializer that declares Gboard's display cutout flags, in this order and all defaulting
 * to false through one shared register: enable_display_cutout_customization,
 * config_ignore_display_cutout_area, auto_edge_to_edge_keyboard.
 */
internal object DisplayCutoutFlagsFingerprint : Fingerprint(
    name = "<clinit>",
    filters = listOf(
        string("enable_display_cutout_customization"),
        opcode(Opcode.INVOKE_STATIC),
        string("config_ignore_display_cutout_area"),
        string("auto_edge_to_edge_keyboard"),
    ),
)

/** Any method of DisplayCutoutModule. Used only to find the class. */
internal object DisplayCutoutModuleFingerprint : Fingerprint(
    strings = listOf("com/google/android/libraries/inputmethod/displaycutout/DisplayCutoutModule"),
)

/**
 * DisplayCutoutModule's check for whether the keyboard window should ignore the cutout. Its result
 * is passed to the method that sets layoutInDisplayCutoutMode to ALWAYS or DEFAULT.
 */
internal object ShouldIgnoreDisplayCutoutFingerprint : Fingerprint(
    classFingerprint = DisplayCutoutModuleFingerprint,
    returnType = "Z",
    parameters = listOf(),
    filters = listOf(
        methodCall(
            definingClass = "Landroid/text/TextUtils;",
            name = "isEmpty",
        ),
    ),
)

/** InputView.onDraw, which paints a solid strip behind the system navigation bar on Android 16+. */
internal object InputViewOnDrawFingerprint : Fingerprint(
    definingClass = "Lcom/google/android/libraries/inputmethod/inputview/InputView;",
    name = "onDraw",
    returnType = "V",
    parameters = listOf("Landroid/graphics/Canvas;"),
    filters = listOf(
        methodCall(
            definingClass = "Landroid/graphics/Paint;",
            name = "setColor",
        ),
    ),
)

/** Applies the navigation bar color Gboard computed from the keyboard theme to the IME window. */
internal object ApplyNavigationBarColorFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("Landroid/view/Window;", "L"),
    filters = listOf(
        methodCall(
            definingClass = "Landroid/view/Window;",
            name = "getNavigationBarColor",
        ),
        methodCall(
            definingClass = "Landroid/view/Window;",
            name = "setNavigationBarColor",
        ),
    ),
    custom = { method, _ -> !method.definingClass.startsWith("Ldev/jason/gboardpatches/") },
)

/** InputView.dispatchDraw, which draws the whole keyboard through its super call. */
internal object InputViewDispatchDrawFingerprint : Fingerprint(
    definingClass = "Lcom/google/android/libraries/inputmethod/inputview/InputView;",
    name = "dispatchDraw",
    returnType = "V",
    parameters = listOf("Landroid/graphics/Canvas;"),
    filters = listOf(
        methodCall(name = "dispatchDraw"),
    ),
)

/** InputView.dispatchTouchEvent, which receives every touch on the keyboard. */
internal object InputViewDispatchTouchFingerprint : Fingerprint(
    definingClass = "Lcom/google/android/libraries/inputmethod/inputview/InputView;",
    name = "dispatchTouchEvent",
    returnType = "Z",
    parameters = listOf("Landroid/view/MotionEvent;"),
)

/**
 * ThemeListingFragment.onCreateView, which inflates the Themes screen: a FrameLayout with the theme
 * list as its first child.
 */
internal object ThemeListingCreateViewFingerprint : Fingerprint(
    definingClass = "Lcom/google/android/apps/inputmethod/libs/theme/listing/ThemeListingFragment;",
    returnType = "Landroid/view/View;",
    parameters = listOf(
        "Landroid/view/LayoutInflater;",
        "Landroid/view/ViewGroup;",
        "Landroid/os/Bundle;",
    ),
)

/**
 * Places a floating popup, such as the hardware keyboard switcher, by moving its container to a
 * screen position relative to the popup layer: getLocationOnScreen, setClipChildren(false), then
 * setX and setY on the container.
 */
internal object FloatingPopupPositionFingerprint : Fingerprint(
    returnType = "V",
    filters = listOf(
        methodCall(name = "getLocationOnScreen"),
        methodCall(name = "setClipChildren"),
        methodCall(name = "setX"),
        methodCall(name = "setY"),
    ),
)

/**
 * The floating popup layer's dispatchTouchEvent, which checks touches against each popup's visible
 * area before passing them on.
 */
internal object FloatingPopupTouchFingerprint : Fingerprint(
    name = "dispatchTouchEvent",
    returnType = "Z",
    parameters = listOf("Landroid/view/MotionEvent;"),
    filters = listOf(
        methodCall(name = "getGlobalVisibleRect"),
        methodCall(name = "getChildAt"),
    ),
)
