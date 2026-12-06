package io.github.matthewriley05.machu.patches.unitywallpaper

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.literal
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.Opcode

internal const val BASE_SUPER_WALLPAPER =
    "Lcom/miui/miwallpaper/basesuperwallpaper/SuperWallpaper;"
internal const val BASE_SUPER_ENGINE =
    "Lcom/miui/miwallpaper/basesuperwallpaper/SuperWallpaper\$SuperWallpaperEngine;"
internal const val AOD_DELAY_HELPER =
    "Lcom/miui/miwallpaper/basesuperwallpaper/SuperWallpaperAodDelay;"

private const val DISPLAY_UTILS =
    "Lcom/miui/miwallpaper/baselib/utils/DisplayUtils;"
private const val HANDLER = "Landroid/os/Handler;"
private const val INTENT_FILTER = "Landroid/content/IntentFilter;"

// MIUI framework dependencies that do not exist on AOSP.
private const val MIUI_WALLPAPER_MANAGER =
    "Lcom/miui/miwallpaper/MiuiWallpaperManager;"
private const val WALLPAPER_AUTHORITY_UTILS =
    "Lcom/miui/miwallpaper/baselib/utils/WallpaperAuthorityUtils;"
private const val COMMON_UTILS =
    "Lcom/miui/miwallpaper/baselib/utils/CommonUtils;"
private const val AOD_UTILS =
    "Lcom/miui/miwallpaper/baselib/utils/AodUtils;"
internal const val MIUI_BUILD = "Lmiui/os/Build;"
private const val MIUI_FEATURE_PARSER = "Lmiui/util/FeatureParser;"
private const val MIUI_SETTINGS_SYSTEM = "Landroid/provider/MiuiSettings\$System;"
internal const val SETTINGS_GLOBAL = "Landroid/provider/Settings\$Global;"
private const val WEATHER_UTILS_ASYNC =
    "Lcom/miui/miwallpaper/baselib/utils/WeatherUtils\$1;"
private const val SUPER_WALLPAPER_UTILS =
    "Lcom/miui/miwallpaper/basesuperwallpaper/SuperWallpaperUtils;"
private const val DARK_MODE_CALLBACK =
    "Lcom/miui/miwallpaper/UIDarkModeHelper\$CallBack;"
private const val CONTEXT = "Landroid/content/Context;"

private val ON_RECEIVE_PARAMETERS = listOf(
    "Landroid/content/Context;",
    "Landroid/content/Intent;",
)

// ---------------------------------------------------------------------------
// Pause delays (Unity builds ALPHA-2.6.574)
// ---------------------------------------------------------------------------

internal object UnityDeskPauseDelayFingerprint : Fingerprint(
    definingClass = BASE_SUPER_WALLPAPER,
    name = "getDeskPauseDelay",
    returnType = "I",
    parameters = emptyList(),
    filters = listOf(literal(5000)),
)

internal object UnityAod2LockPauseDelayFingerprint : Fingerprint(
    definingClass = BASE_SUPER_WALLPAPER,
    name = "getWallPaperAod2LockPauseDelay",
    returnType = "I",
    parameters = emptyList(),
    filters = listOf(literal(5000)),
)

internal object UnityWallPaperOffsetDelayFingerprint : Fingerprint(
    definingClass = BASE_SUPER_WALLPAPER,
    name = "getWallPaperOffsetDelay",
    returnType = "I",
    parameters = emptyList(),
    filters = listOf(literal(5000)),
)

internal object UnitySendInitBlockPauseFingerprint : Fingerprint(
    definingClass = BASE_SUPER_WALLPAPER,
    name = "sendInitBlockPause",
    returnType = "V",
    parameters = emptyList(),
    filters = listOf(literal(5000)),
)

internal object UnityInitBlockRunnablePauseFingerprint : Fingerprint(
    interfaces = listOf("Ljava/lang/Runnable;"),
    name = "run",
    returnType = "V",
    parameters = emptyList(),
    filters = listOf(
        methodCall(
            definingClass = BASE_SUPER_WALLPAPER,
            name = "access\$3100",
            returnType = "Z",
        ),
        literal(5000),
    ),
)

internal object UnityDarkModeCallbackPauseFingerprint : Fingerprint(
    interfaces = listOf(DARK_MODE_CALLBACK),
    name = "onDarkModeChanged",
    returnType = "V",
    parameters = listOf("Z"),
    filters = listOf(literal(5000)),
)

internal object UnityActionLandPauseFingerprint : Fingerprint(
    definingClass = BASE_SUPER_ENGINE,
    name = "onCommand",
    returnType = "Landroid/os/Bundle;",
    parameters = listOf(
        "Ljava/lang/String;",
        "I",
        "I",
        "I",
        "Landroid/os/Bundle;",
        "Z",
    ),
    filters = listOf(
        string("action_land"),
        literal(5000),
    ),
)

// ---------------------------------------------------------------------------
// Unlock animation (USER_PRESENT on Android 14+)
// ---------------------------------------------------------------------------

internal object UnityUserPresentIntentFilterFingerprint : Fingerprint(
    definingClass = BASE_SUPER_WALLPAPER,
    name = "onCreate",
    returnType = "V",
    parameters = emptyList(),
    filters = listOf(
        string("miui.miwallpaper.action.AOD_PREVIEW"),
        methodCall(
            definingClass = INTENT_FILTER,
            name = "addAction",
            parameters = listOf("Ljava/lang/String;"),
            returnType = "V",
            location = MatchAfterImmediately(),
        ),
    ),
)

internal object UnityUserPresentBranchFingerprint : Fingerprint(
    superclass = "Landroid/content/BroadcastReceiver;",
    name = "onReceive",
    returnType = "V",
    parameters = ON_RECEIVE_PARAMETERS,
    filters = listOf(
        string("android.intent.action.USER_PRESENT"),
        methodCall(
            definingClass = BASE_SUPER_WALLPAPER,
            name = "access\$1400",
            returnType = "Z",
        ),
        opcode(Opcode.IF_NEZ),
        methodCall(
            definingClass = BASE_SUPER_WALLPAPER,
            name = "access\$000",
            returnType = "Z",
        ),
        opcode(Opcode.IF_EQZ),
    ),
)

internal object UnityDeskMessagePostFingerprint : Fingerprint(
    superclass = "Landroid/content/BroadcastReceiver;",
    name = "onReceive",
    returnType = "V",
    parameters = ON_RECEIVE_PARAMETERS,
    filters = listOf(
        methodCall(
            definingClass = BASE_SUPER_WALLPAPER,
            name = "getDeskPauseDelay",
            returnType = "I",
        ),
        string("Desk"),
        methodCall(
            definingClass = HANDLER,
            name = "postDelayed",
            returnType = "Z",
        ),
    ),
)

internal object UnityDisplayStateCheckFingerprint : Fingerprint(
    interfaces = listOf("Ljava/lang/Runnable;"),
    name = "run",
    returnType = "V",
    parameters = emptyList(),
    filters = listOf(
        methodCall(
            definingClass = DISPLAY_UTILS,
            name = "getDisplayState",
            returnType = "I",
        ),
        opcode(Opcode.MOVE_RESULT, MatchAfterImmediately()),
        literal(4, location = MatchAfterImmediately()),
        opcode(Opcode.IF_EQ, MatchAfterImmediately()),
        methodCall(
            definingClass = BASE_SUPER_WALLPAPER,
            name = "sendUnityMessage",
            returnType = "V",
        ),
    ),
)

// ---------------------------------------------------------------------------
// AOSP compatibility
// ---------------------------------------------------------------------------

internal object IsInternationalBuildFingerprint : Fingerprint(
    definingClass = WALLPAPER_AUTHORITY_UTILS,
    name = "<clinit>",
    returnType = "V",
    parameters = emptyList(),
    filters = listOf(
        fieldAccess(
            definingClass = MIUI_BUILD,
            name = "IS_INTERNATIONAL_BUILD",
            type = "Z",
        ),
    ),
)

internal object IsTabletFingerprint : Fingerprint(
    definingClass = COMMON_UTILS,
    name = "getScreenSize",
    returnType = "Landroid/graphics/Point;",
    parameters = listOf(CONTEXT),
    filters = listOf(
        fieldAccess(
            definingClass = MIUI_BUILD,
            name = "IS_TABLET",
            type = "Z",
        ),
    ),
)

internal object MiuiWallpaperManagerIsTabletFingerprint : Fingerprint(
    definingClass = MIUI_WALLPAPER_MANAGER,
    name = "getFitScreenWallpaperPreview",
    returnType = "Landroid/graphics/Bitmap;",
    parameters = listOf(CONTEXT, "I"),
    filters = listOf(
        fieldAccess(
            definingClass = MIUI_BUILD,
            name = "IS_TABLET",
            type = "Z",
        ),
    ),
)

internal object IsThemeLockLiveWallpaperFingerprint : Fingerprint(
    definingClass = WALLPAPER_AUTHORITY_UTILS,
    name = "isThemeLockLiveWallpaper",
    returnType = "Z",
    parameters = listOf(CONTEXT),
)

internal object IsAodOpenedFingerprint : Fingerprint(
    definingClass = AOD_UTILS,
    name = "isAodOpened",
    returnType = "Z",
    parameters = listOf(CONTEXT),
)

internal object IsAodUsingSuperWallpaperStyleFingerprint : Fingerprint(
    definingClass = AOD_UTILS,
    name = "isAodUsingSuperWallpaperStyle",
    returnType = "Z",
    parameters = listOf(CONTEXT),
)

internal object SupportAodFingerprint : Fingerprint(
    definingClass = AOD_UTILS,
    name = "supportAod",
    returnType = "Z",
    parameters = emptyList(),
    filters = listOf(
        methodCall(
            definingClass = MIUI_FEATURE_PARSER,
            name = "getBoolean",
            returnType = "Z",
        ),
    ),
)

internal object DarkModeMiuiSettingsFingerprint : Fingerprint(
    superclass = "Landroid/database/ContentObserver;",
    name = "onChange",
    returnType = "V",
    parameters = listOf("Z"),
    filters = listOf(
        methodCall(
            definingClass = MIUI_SETTINGS_SYSTEM,
            name = "getBoolean",
            returnType = "Z",
        ),
    ),
)

internal object SupportVideo24WallpaperFingerprint : Fingerprint(
    definingClass = WALLPAPER_AUTHORITY_UTILS,
    name = "supportVideo24Wallpaper",
    returnType = "Z",
    parameters = emptyList(),
)

// ---------------------------------------------------------------------------
// Weather/day-night settings & desk positions
// ---------------------------------------------------------------------------

internal object WeatherSettingsWritesFingerprint : Fingerprint(
    definingClass = WEATHER_UTILS_ASYNC,
    name = "onPostExecute",
    returnType = "V",
    parameters = listOf("Landroid/util/Pair;"),
)

internal object SuperWallpaperHomePositionFingerprint : Fingerprint(
    definingClass = SUPER_WALLPAPER_UTILS,
    name = "getSuperWallpaperHomePosition",
    returnType = "I",
    parameters = listOf(CONTEXT, "Ljava/lang/String;"),
)

// ---------------------------------------------------------------------------
// Engine lifecycle & AOD zoom-out
// ---------------------------------------------------------------------------

internal object AodStateMethodFingerprint : Fingerprint(
    definingClass = BASE_SUPER_ENGINE,
    name = "goToAodState",
    returnType = "V",
    parameters = listOf("I"),
)

internal object EngineCreateFingerprint : Fingerprint(
    definingClass = BASE_SUPER_ENGINE,
    name = "onCreate",
    returnType = "V",
    parameters = listOf("Landroid/view/SurfaceHolder;"),
)

internal object EngineOnCommandFingerprint : Fingerprint(
    definingClass = BASE_SUPER_ENGINE,
    name = "onCommand",
    returnType = "Landroid/os/Bundle;",
    parameters = listOf(
        "Ljava/lang/String;",
        "I",
        "I",
        "I",
        "Landroid/os/Bundle;",
        "Z",
    ),
)

internal object EngineOnVisibilityChangedFingerprint : Fingerprint(
    definingClass = BASE_SUPER_ENGINE,
    name = "onVisibilityChanged",
    returnType = "V",
    parameters = listOf("Z"),
)

internal object EngineOnOffsetsChangedFingerprint : Fingerprint(
    definingClass = BASE_SUPER_ENGINE,
    name = "onOffsetsChanged",
    returnType = "V",
    parameters = listOf("F", "F", "F", "F", "I", "I"),
)

internal object EngineOnAmbientModeChangedFingerprint : Fingerprint(
    definingClass = BASE_SUPER_ENGINE,
    name = "onAmbientModeChanged",
    returnType = "V",
    parameters = listOf("Z", "J"),
)

internal object EngineOnTouchEventFingerprint : Fingerprint(
    definingClass = BASE_SUPER_ENGINE,
    name = "onTouchEvent",
    returnType = "V",
    parameters = listOf("Landroid/view/MotionEvent;"),
)

internal object EngineOnSurfaceCreatedFingerprint : Fingerprint(
    definingClass = BASE_SUPER_ENGINE,
    name = "onSurfaceCreated",
    returnType = "V",
    parameters = listOf("Landroid/view/SurfaceHolder;"),
)

internal object EngineOnSurfaceChangedFingerprint : Fingerprint(
    definingClass = BASE_SUPER_ENGINE,
    name = "onSurfaceChanged",
    returnType = "V",
    parameters = listOf("Landroid/view/SurfaceHolder;", "I", "I", "I"),
)

internal object AodStateCallFingerprint : Fingerprint(
    definingClass = BASE_SUPER_ENGINE,
    name = "onGoingToSleep",
    returnType = "V",
    parameters = emptyList(),
    filters = listOf(
        methodCall(
            definingClass = BASE_SUPER_ENGINE,
            name = "goToAodState",
            returnType = "V",
        ),
    ),
)

internal object AodWakeUpFingerprint : Fingerprint(
    definingClass = BASE_SUPER_ENGINE,
    name = "onWakeUp",
    returnType = "V",
    parameters = listOf(CONTEXT),
)

internal object AodDestroyFingerprint : Fingerprint(
    definingClass = BASE_SUPER_ENGINE,
    name = "onDestroy",
    returnType = "V",
    parameters = emptyList(),
)
