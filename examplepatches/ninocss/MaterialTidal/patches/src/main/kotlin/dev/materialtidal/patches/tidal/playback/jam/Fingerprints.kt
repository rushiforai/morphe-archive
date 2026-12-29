package dev.materialtidal.patches.tidal.playback.jam

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.AccessFlags

internal object JamAppOnCreateFingerprint : Fingerprint(
    definingClass = "Lcom/aspiro/wamp/App;",
    name = "onCreate",
    parameters = emptyList(),
    returnType = "V",
)

internal object JamMusicServiceOnDestroyFingerprint : Fingerprint(
    definingClass = "Lcom/aspiro/wamp/player/MusicService;",
    name = "onDestroy",
    parameters = emptyList(),
    returnType = "V",
)

internal object JamAudioPlayerSingletonFingerprint : Fingerprint(
    definingClass = "Lcom/aspiro/wamp/player/a\$c;",
    parameters = emptyList(),
    returnType = "Lcom/aspiro/wamp/player/a;",
    custom = { method, _ -> AccessFlags.STATIC.isSet(method.accessFlags) },
)

internal object JamCastCredentialsHelperFingerprint : Fingerprint(
    definingClass = "Lcom/aspiro/wamp/cast/a;",
    custom = { method, _ ->
        AccessFlags.STATIC.isSet(method.accessFlags) &&
            method.parameterTypes.size == 1 &&
            !method.name.startsWith("<")
    },
)

internal object JamBroadcastProvidersManagerInitFingerprint : Fingerprint(
    name = "<init>",
    returnType = "V",
    filters = listOf(
        methodCall(
            definingClass = "Lcom/aspiro/wamp/sonos/SonosBroadcastProviderFactory;",
            name = "<init>",
        ),
        methodCall(
            name = "init",
            parameters = emptyList(),
            returnType = "V",
        ),
    ),
)

internal object JamTrackContextMenuBuildFingerprint : Fingerprint(
    definingClass = "Lcom/aspiro/wamp/contextmenu/menu/track/TrackContextMenu;",
    parameters = emptyList(),
    returnType = "Ljava/util/List;",
    filters = listOf(
        string("track"),
    ),
)

internal object JamLauncherOnCreateFingerprint : Fingerprint(
    definingClass = "Lcom/aspiro/wamp/launcher/LauncherActivity;",
    name = "onCreate",
    parameters = listOf("Landroid/os/Bundle;"),
    returnType = "V",
)

internal object JamLauncherOnNewIntentFingerprint : Fingerprint(
    definingClass = "Lcom/aspiro/wamp/launcher/LauncherActivity;",
    name = "onNewIntent",
    parameters = listOf("Landroid/content/Intent;"),
    returnType = "V",
)

internal object JamMainOnNewIntentFingerprint : Fingerprint(
    definingClass = "Lcom/aspiro/wamp/MainActivity;",
    name = "onNewIntent",
    parameters = listOf("Landroid/content/Intent;"),
    returnType = "V",
)

internal object JamAudioPlayerSwitchPlaybackFingerprint : Fingerprint(
    definingClass = "Lcom/aspiro/wamp/player/a;",
    parameters = listOf("Lcom/aspiro/wamp/player/PlaybackType;"),
    returnType = "V",
    custom = { method, _ -> !method.name.startsWith("<") },
)

internal object JamLocalPlayQueueClassFingerprint : Fingerprint(
    name = "<init>",
    returnType = "V",
    custom = { method, classDef ->
        method.parameterTypes.size == 6 &&
            classDef.interfaces.size == 1 &&
            classDef.methods.any { it.name == "initFrom" }
    },
)

internal object JamItemUpdatedNotifierFingerprint : Fingerprint(
    definingClass = "Lcom/aspiro/wamp/player/c;",
    parameters = emptyList(),
    returnType = "V",
    custom = { method, _ ->
        AccessFlags.STATIC.isSet(method.accessFlags) && !method.name.startsWith("<")
    },
)
