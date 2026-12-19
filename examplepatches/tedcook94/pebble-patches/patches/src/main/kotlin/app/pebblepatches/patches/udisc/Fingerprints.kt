package app.pebblepatches.patches.udisc

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import com.android.tools.smali.dexlib2.Opcode

private const val WATCH_SCORECARD_MANAGER_IMPL =
    "Lcom/udisc/android/data/wearables/sync/WatchScorecardManagerImpl;"

// The Application class is declared in the manifest, so its name survives obfuscation.
internal object UDiscApplicationOnCreateFingerprint : Fingerprint(
    definingClass = "Lcom/udisc/android/application/UDiscApplication;",
    name = "onCreate",
    returnType = "V",
    parameters = listOf(),
)

/**
 * WatchScorecardManagerImpl.transferScorecardToCompanionApps(), which checks UDisc Pro and then sends the
 * scorecard to each connected watch platform. Matches the start of that platform loop.
 */
internal object TransferScorecardToCompanionAppsFingerprint : Fingerprint(
    definingClass = WATCH_SCORECARD_MANAGER_IMPL,
    returnType = "V",
    parameters = listOf(
        "Landroid/content/Context;",
        "Lcom/udisc/android/data/wearables/sync/ScorecardMessageExt;",
        "Lcom/udisc/udiscwearlibrary/WearMessageType;",
        "Ljava/util/Set;",
    ),
    filters = listOf(
        methodCall(
            opcode = Opcode.INVOKE_INTERFACE,
            smali = "Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;",
        ),
    ),
)

/**
 * WatchScorecardManagerImpl.sendHoleUpdate(holeIndex), called when the current hole changes on the phone.
 */
internal object SendHoleUpdateFingerprint : Fingerprint(
    definingClass = WATCH_SCORECARD_MANAGER_IMPL,
    returnType = "V",
    parameters = listOf("I"),
    filters = listOf(
        fieldAccess(
            opcode = Opcode.SGET_OBJECT,
            definingClass = "Lcom/udisc/udiscwearlibrary/WearMessageType;",
            name = "PHONE_HOLE_UPDATE_MESSAGE",
        ),
    ),
)

/**
 * WatchScorecardManagerImpl.isWearOsDetected(): connectedWatchPlatforms.contains(WatchPlatform.WearOs).
 * UDisc offers to install its Wear OS app when this is true and the Wear OS app isn't detected.
 */
internal object IsWearOsDetectedFingerprint : Fingerprint(
    definingClass = WATCH_SCORECARD_MANAGER_IMPL,
    returnType = "Z",
    parameters = listOf(),
    filters = listOf(
        fieldAccess(
            opcode = Opcode.SGET_OBJECT,
            definingClass = "Lcom/udisc/android/data/wearables/sync/WatchScorecardManager\$WatchPlatform;",
            name = "WearOs",
        ),
        methodCall(smali = "Ljava/util/Set;->contains(Ljava/lang/Object;)Z"),
    ),
)

internal object IsAutoOpenEnabledFingerprint : Fingerprint(
    definingClass = "Lapp/pebblepatches/extension/udisc/PebbleBridge;",
    name = "isAutoOpenEnabled",
    returnType = "Z",
    parameters = listOf(),
)
