package io.github.matthewriley05.machu.patches.snowmountainwallpaper

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.literal
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.Opcode

internal const val SNOWMOUNTAIN_SUPER_WALLPAPER =
    "Lcom/miui/miwallpaper/snowmountain/superwallpaper/SnowmountainSuperWallpaper;"
internal const val SNOWMOUNTAIN_BASE_WALLPAPER =
    "Lcom/miui/miwallpaper/snowmountain/superwallpaper/a;"
internal const val SNOWMOUNTAIN_BASE_ENGINE =
    "Lcom/miui/miwallpaper/snowmountain/superwallpaper/a\$a;"
internal const val BASE_SUPER_WALLPAPER =
    "Lcom/miui/miwallpaper/basesuperwallpaper/SuperWallpaper;"
internal const val BASE_SUPER_ENGINE =
    "Lcom/miui/miwallpaper/basesuperwallpaper/SuperWallpaper\$SuperWallpaperEngine;"
internal const val DELAYED_AOD_TRANSITION =
    "Lio/github/matthewriley05/machu/extension/snowmountain/DelayedAodTransition;"
internal const val DELAYED_AOD_TARGET =
    "Lio/github/matthewriley05/machu/extension/snowmountain/DelayedAodTransition\$Target;"

private const val CONTEXT = "Landroid/content/Context;"
private const val MIUI_BUILD = "Lmiui/os/Build;"
private const val MIUI_USER_HANDLE = "Lmiui/os/UserHandle;"
private const val MIUI_SETTINGS_SYSTEM = "Landroid/provider/MiuiSettings\$System;"
internal const val SETTINGS_GLOBAL = "Landroid/provider/Settings\$Global;"

// ---------------------------------------------------------------------------
// AOSP compatibility
// ---------------------------------------------------------------------------

internal object UserHandleMyUserIdFingerprint : Fingerprint(
    name = "<clinit>",
    returnType = "V",
    parameters = emptyList(),
    filters = listOf(
        methodCall(
            definingClass = MIUI_USER_HANDLE,
            name = "myUserId",
            returnType = "I",
        ),
    ),
)

internal object DarkModeMiuiSettingsFingerprint : Fingerprint(
    name = "onChange",
    returnType = "V",
    parameters = listOf("Z"),
    filters = listOf(
        string("dark_wallpaper_mode_enable"),
        methodCall(
            definingClass = MIUI_SETTINGS_SYSTEM,
            name = "getBoolean",
            returnType = "Z",
            parameters = listOf("Landroid/content/ContentResolver;", "Ljava/lang/String;", "Z"),
        ),
    ),
)

internal object DisplayUtilsIsTabletFingerprint : Fingerprint(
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

internal object IsInternationalBuildFingerprint : Fingerprint(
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

internal object WallpaperAuthorityDeviceFingerprint : Fingerprint(
    returnType = "Z",
    parameters = emptyList(),
    filters = listOf(
        fieldAccess(
            definingClass = MIUI_BUILD,
            name = "DEVICE",
            type = "Ljava/lang/String;",
        ),
        string("cepheus"),
    ),
)

internal object IsThemeLockLiveWallpaperFingerprint : Fingerprint(
    returnType = "Z",
    parameters = listOf(CONTEXT),
    filters = listOf(
        string("com.android.thememanager.theme_lock_live_wallpaper"),
    ),
)

internal object IsAodOpenedFingerprint : Fingerprint(
    returnType = "Z",
    parameters = listOf(CONTEXT),
    filters = listOf(
        string("doze_always_on"),
    ),
)

internal object IsAodUsingSuperWallpaperStyleFingerprint : Fingerprint(
    returnType = "Z",
    parameters = listOf(CONTEXT),
    filters = listOf(
        string("aod_using_super_wallpaper"),
    ),
)

internal object WeatherSettingsWritesFingerprint : Fingerprint(
    name = "onPostExecute",
    returnType = "V",
    parameters = listOf("Ljava/lang/Object;"),
    filters = listOf(
        string("sunrise"),
        string("sunset"),
        string("sunrise_update"),
    ),
)

internal object SunTimeSettingsWritesFingerprint : Fingerprint(
    name = "accept",
    returnType = "V",
    parameters = listOf("Ljava/lang/Object;", "Ljava/lang/Object;"),
    filters = listOf(
        string("SunTime_"),
        string("wallpaper_sunrise"),
        string("wallpaper_sunset"),
    ),
)

// ---------------------------------------------------------------------------
// Preview engine isolation
// ---------------------------------------------------------------------------

internal object EngineCreateFingerprint : Fingerprint(
    definingClass = BASE_SUPER_ENGINE,
    name = "onCreate",
    returnType = "V",
    parameters = listOf("Landroid/view/SurfaceHolder;"),
)

internal object BaseEngineCreateFingerprint : Fingerprint(
    definingClass = SNOWMOUNTAIN_BASE_ENGINE,
    name = "onCreate",
    returnType = "V",
    parameters = listOf("Landroid/view/SurfaceHolder;"),
)

internal object BaseEngineDestroyFingerprint : Fingerprint(
    definingClass = SNOWMOUNTAIN_BASE_ENGINE,
    name = "onDestroy",
    returnType = "V",
    parameters = emptyList(),
)

internal object EngineOnCommandFingerprint : Fingerprint(
    definingClass = BASE_SUPER_ENGINE,
    name = "onCommand",
    returnType = "Landroid/os/Bundle;",
    parameters = listOf("Ljava/lang/String;", "I", "I", "I", "Landroid/os/Bundle;", "Z"),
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

internal object EngineOnDestroyFingerprint : Fingerprint(
    definingClass = BASE_SUPER_ENGINE,
    name = "onDestroy",
    returnType = "V",
    parameters = emptyList(),
)

// ---------------------------------------------------------------------------
// Unlock animation & pause timers
// ---------------------------------------------------------------------------

internal object UserPresentBranchFingerprint : Fingerprint(
    superclass = "Landroid/content/BroadcastReceiver;",
    name = "onReceive",
    returnType = "V",
    parameters = listOf(CONTEXT, "Landroid/content/Intent;"),
    filters = listOf(
        string("android.intent.action.USER_PRESENT"),
        literal(0x64),
        string("Desk"),
        opcode(Opcode.INVOKE_VIRTUAL, MatchAfterImmediately()),
        opcode(Opcode.MOVE_RESULT, MatchAfterImmediately()),
        opcode(Opcode.IF_NEZ, MatchAfterImmediately()),
    ),
)

internal object DisplayStateCheckFingerprint : Fingerprint(
    interfaces = listOf("Ljava/lang/Runnable;"),
    name = "run",
    returnType = "V",
    parameters = emptyList(),
    filters = listOf(
        string("current state is not desk, discard to desk message"),
    ),
)

internal object DisplayStateBranchFingerprint : Fingerprint(
    interfaces = listOf("Ljava/lang/Runnable;"),
    name = "run",
    returnType = "V",
    parameters = emptyList(),
    filters = listOf(
        literal(4),
        opcode(Opcode.IF_EQ, MatchAfterImmediately()),
        string("current state is not desk, discard to desk message"),
    ),
)

internal object BaseSuperDeskPauseDelayFingerprint : Fingerprint(
    definingClass = BASE_SUPER_WALLPAPER,
    name = "k",
    returnType = "I",
    parameters = emptyList(),
)

internal object BaseSuperWakePauseDelayFingerprint : Fingerprint(
    definingClass = BASE_SUPER_WALLPAPER,
    name = "m",
    returnType = "I",
    parameters = emptyList(),
)

internal object BaseSuperOffsetPauseDelayFingerprint : Fingerprint(
    definingClass = BASE_SUPER_WALLPAPER,
    name = "n",
    returnType = "I",
    parameters = emptyList(),
)

internal object SnowmountainBaseDeskPauseDelayFingerprint : Fingerprint(
    definingClass = SNOWMOUNTAIN_BASE_WALLPAPER,
    name = "k",
    returnType = "I",
    parameters = emptyList(),
)

internal object SnowmountainBaseWakePauseDelayFingerprint : Fingerprint(
    definingClass = SNOWMOUNTAIN_BASE_WALLPAPER,
    name = "m",
    returnType = "I",
    parameters = emptyList(),
)

internal object SnowmountainBaseOffsetPauseDelayFingerprint : Fingerprint(
    definingClass = SNOWMOUNTAIN_BASE_WALLPAPER,
    name = "n",
    returnType = "I",
    parameters = emptyList(),
)

internal object SnowmountainDeskWakePauseDelayFingerprint : Fingerprint(
    definingClass = SNOWMOUNTAIN_SUPER_WALLPAPER,
    name = "m",
    returnType = "I",
    parameters = emptyList(),
)

internal object EngineActionLandPauseFingerprint : Fingerprint(
    definingClass = BASE_SUPER_ENGINE,
    name = "onCommand",
    returnType = "Landroid/os/Bundle;",
    parameters = listOf("Ljava/lang/String;", "I", "I", "I", "Landroid/os/Bundle;", "Z"),
    filters = listOf(
        string("action_land"),
        literal(5000L),
    ),
)

internal object EngineVisiblePauseFingerprint : Fingerprint(
    definingClass = BASE_SUPER_ENGINE,
    name = "onVisibilityChanged",
    returnType = "V",
    parameters = listOf("Z"),
    filters = listOf(
        literal(5000L),
    ),
)

internal object DarkModeCallbackPauseFingerprint : Fingerprint(
    definingClass = "Lcom/miui/miwallpaper/basesuperwallpaper/SuperWallpaper\$a;",
    name = "c",
    returnType = "V",
    parameters = listOf("Z"),
    filters = listOf(
        literal(5000L),
    ),
)

internal object InitRunnablePauseFingerprint : Fingerprint(
    interfaces = listOf("Ljava/lang/Runnable;"),
    name = "run",
    returnType = "V",
    parameters = emptyList(),
    filters = listOf(
        fieldAccess(
            definingClass = BASE_SUPER_WALLPAPER,
            name = "K",
            type = "Ljava/util/concurrent/locks/Condition;",
        ),
        literal(5000L),
    ),
)

// ---------------------------------------------------------------------------
// AOD delay
// ---------------------------------------------------------------------------

internal object GoingToSleepCommandFingerprint : Fingerprint(
    definingClass = BASE_SUPER_ENGINE,
    name = "onCommand",
    returnType = "Landroid/os/Bundle;",
    parameters = listOf("Ljava/lang/String;", "I", "I", "I", "Landroid/os/Bundle;", "Z"),
    filters = listOf(
        string("goToAodState resetAodYPos="),
        string("show_aod"),
    ),
)

internal object WakingUpCommandFingerprint : Fingerprint(
    definingClass = BASE_SUPER_ENGINE,
    name = "onCommand",
    returnType = "Landroid/os/Bundle;",
    parameters = listOf("Ljava/lang/String;", "I", "I", "I", "Landroid/os/Bundle;", "Z"),
    filters = listOf(
        string("android.wallpaper.wakingup"),
        methodCall(
            definingClass = "Ljava/lang/String;",
            name = "equals",
            returnType = "Z",
        ),
        opcode(Opcode.MOVE_RESULT, MatchAfterImmediately()),
        opcode(Opcode.IF_EQZ, MatchAfterImmediately()),
    ),
)

// ---------------------------------------------------------------------------
// Unused MIUIX / AndroidX-compat framework reference cleanups (DexVerifier)
// ---------------------------------------------------------------------------

internal object PlatformConstantsCheckVersionFingerprint : Fingerprint(
    definingClass = "Lmiuix/view/PlatformConstants;",
    name = "checkVersion",
    returnType = "I",
    parameters = emptyList(),
)

internal object LinearVibratorInitFingerprint : Fingerprint(
    definingClass = "Lmiuix/view/LinearVibrator;",
    name = "initialize",
    returnType = "V",
    parameters = emptyList(),
    filters = listOf(
        methodCall(
            definingClass = "Lmiui/util/HapticFeedbackUtil;",
            name = "isSupportLinearMotorVibrate",
        ),
    ),
)

internal object LinearVibratorPerformFingerprint : Fingerprint(
    definingClass = "Lmiuix/view/LinearVibrator;",
    name = "performHapticFeedback",
    returnType = "Z",
    filters = listOf(
        methodCall(
            definingClass = "Lmiui/util/HapticFeedbackUtil;",
            name = "isSupportLinearMotorVibrate",
        ),
    ),
)

internal object LinearVibratorSupportFingerprint : Fingerprint(
    definingClass = "Lmiuix/view/LinearVibrator;",
    name = "supportLinearMotor",
    returnType = "Z",
    parameters = listOf("I"),
    filters = listOf(
        methodCall(
            definingClass = "Lmiui/util/HapticFeedbackUtil;",
            name = "isSupportLinearMotorVibrate",
        ),
    ),
)

internal object HapticFeedbackCompatInitFingerprint : Fingerprint(
    name = "<init>",
    returnType = "V",
    parameters = listOf(CONTEXT, "Z"),
    filters = listOf(
        string("HapticFeedbackCompat"),
    ),
)

internal object HapticFeedbackCompatPerformExtFingerprint : Fingerprint(
    returnType = "Z",
    parameters = listOf("I"),
    filters = listOf(
        methodCall(
            definingClass = "Lmiui/util/HapticFeedbackUtil;",
            name = "performExtHapticFeedback",
            returnType = "Z",
        ),
    ),
)

internal object MiuiViewParentCompatFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("Landroid/view/ViewParent;", "Landroid/view/View;", "I", "I", "[I", "I"),
    filters = listOf(
        string("method onNestedPreScroll"),
    ),
)
