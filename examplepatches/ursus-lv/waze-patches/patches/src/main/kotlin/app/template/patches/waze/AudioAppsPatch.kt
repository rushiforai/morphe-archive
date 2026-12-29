package app.template.patches.waze

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import org.w3c.dom.Element

private const val APPS_CLASS = "Lapp/template/extension/waze/AudioApps;"
private const val FOLDERS_CLASS = "Lapp/template/extension/waze/AudioFolders;"
private const val ACTIVITY = "app.template.extension.waze.AudioAppsActivity"

private const val OBJECT = "Ljava/lang/Object;"
private const val STRING = "Ljava/lang/String;"
private const val LIST = "Ljava/util/List;"
private const val VIEW = "Landroid/view/View;"

/** An audio app that Waze can control. The field a is its package. */
private const val PARTNER = "Lcom/waze/sdk/av;"
/** All audio apps, by package in the field d. */
private const val PARTNERS = "Lcom/waze/sdk/aw;"
private const val PARTNERS_MAP = "$PARTNERS->d:Ljava/util/Map;"
/** Asks audio apps to connect. */
private const val CONNECTOR = "Lcom/waze/sdk/aq;"
/** An app in the audio player. The field d is its package. */
private const val APP_BUTTON = "Lcom/waze/sdk/u;"
/** The connection to the media browser service of an app. */
private const val CONNECTION = "Lcom/waze/sdk/a/i;"
private const val CONNECTION_CALLBACK = "Lcom/waze/sdk/a/b;"

private const val AUDIO_ENABLED_CONFIG = "Lcom/waze/config/ConfigValues;->" +
    "CONFIG_VALUE_AUDIO_EXTENSION_SDK_FEATURE_ENABLED:Lcom/waze/config/b;"

private val COMPATIBILITY_WAZE = Compatibility(
    name = "Waze",
    packageName = "com.waze",
    apkFileType = ApkFileType.APKM,
    appIconColor = 0x34CCFF,
    // The class names used here are minified, so other versions need to be checked first.
    targets = listOf(AppTarget(version = "5.29.5.0"))
)

/**
 * Makes the map of audio apps from the list of Waze's server, and saves their rights.
 */
internal object MakePartnersFingerprint : Fingerprint(
    definingClass = PARTNERS,
    name = "q",
    returnType = "V",
    parameters = listOf(),
    strings = listOf("com.waze.sdk.scopes"),
)

/**
 * Returns the audio apps to show.
 */
internal object ShownPartnersFingerprint : Fingerprint(
    definingClass = PARTNERS,
    name = "h",
    returnType = LIST,
    parameters = listOf("Landroid/content/Context;", "Z"),
)

/**
 * Downloads the icon of an audio app from Waze's server.
 */
internal object PartnerIconFingerprint : Fingerprint(
    definingClass = PARTNER,
    name = "h",
    returnType = "V",
    parameters = listOf("Landroid/content/Context;"),
)

/**
 * Checks if an app contains Waze's SDK.
 */
internal object HasSdkFingerprint : Fingerprint(
    definingClass = CONNECTOR,
    name = "d",
    returnType = "Z",
    parameters = listOf(STRING),
)

/**
 * Asks an app to connect, and waits 15 seconds for that.
 */
internal object ConnectFingerprint : Fingerprint(
    definingClass = CONNECTOR,
    name = "e",
    returnType = "Z",
    parameters = listOf(STRING, STRING, "Ljava/lang/Runnable;"),
    strings = listOf("com.spotify.music"),
)

/**
 * The adapter for the apps in the audio player.
 */
internal object AppButtonsFingerprint : Fingerprint(
    definingClass = "Lcom/waze/sdk/v;",
    name = "<init>",
    returnType = "V",
    parameters = listOf("Lcom/waze/sdk/ae;", LIST),
)

internal object AppButtonTapFingerprint : Fingerprint(
    definingClass = APP_BUTTON,
    name = "onClick",
    returnType = "V",
    parameters = listOf(VIEW),
)

/**
 * A tap on an item in the list of an app.
 */
internal object ItemTapFingerprint : Fingerprint(
    definingClass = "Lcom/waze/sdk/aa;",
    name = "onClick",
    returnType = "V",
    parameters = listOf(VIEW),
)

/**
 * Gets the top of an app.
 */
internal object TopItemsFingerprint : Fingerprint(
    definingClass = "Lcom/waze/sdk/a/d;",
    name = "b",
    returnType = "V",
    parameters = listOf(LIST),
)

/**
 * Gets what is in a folder of an app.
 */
internal object FolderItemsFingerprint : Fingerprint(
    definingClass = "Lcom/waze/sdk/a/f;",
    name = "b",
    returnType = "V",
    parameters = listOf(LIST),
)

internal object ConnectedFingerprint : Fingerprint(
    definingClass = CONNECTION_CALLBACK,
    name = "onConnected",
    returnType = "V",
    parameters = listOf(),
)

internal object ConnectionFailedFingerprint : Fingerprint(
    definingClass = CONNECTION_CALLBACK,
    name = "onConnectionFailed",
    returnType = "V",
    parameters = listOf(),
)

internal object PlayItemFingerprint : Fingerprint(
    definingClass = CONNECTION,
    name = "d",
    returnType = "V",
    parameters = listOf(STRING, "Landroid/os/Bundle;"),
)

/** A button of the player, without parameters. */
internal open class PlayerButtonFingerprint(name: String) : Fingerprint(
    definingClass = CONNECTION,
    name = name,
    returnType = "V",
    parameters = listOf(),
)

internal object PauseFingerprint : PlayerButtonFingerprint("g")
internal object PlayFingerprint : PlayerButtonFingerprint("h")
internal object NextFingerprint : PlayerButtonFingerprint("j")
internal object PreviousFingerprint : PlayerButtonFingerprint("k")

private fun Method.references() = implementation!!.instructions.map {
    (it as? ReferenceInstruction)?.reference?.toString()
}

/**
 * Lets Waze find the media apps on the phone, and adds the page to choose from them.
 */
private val audioAppsManifestPatch = patch {
    execute {
        document("AndroidManifest.xml").use { manifest ->
            val application = manifest.getElementsByTagName("application").item(0) as Element
            val queries = manifest.getElementsByTagName("queries").item(0)
                ?: manifest.createElement("queries").also {
                    manifest.documentElement.insertBefore(it, application)
                }
            queries.appendChild(
                manifest.createElement("intent").apply {
                    appendChild(
                        manifest.createElement("action").apply {
                            setAttribute("android:name", "android.media.browse.MediaBrowserService")
                        }
                    )
                }
            )
            application.appendChild(
                manifest.createElement("activity").apply {
                    setAttribute("android:name", ACTIVITY)
                    setAttribute("android:exported", "false")
                }
            )
        }
    }
}

/*
 * The idea to answer for apps without Waze's SDK is from "Add custom audio app" of
 * https://github.com/pomee4/waze-audio-patches. Choosing apps inside Waze, folders and the connection
 * to a stopped app follow https://github.com/Forsigh/waze-patches. Both are licensed under GPLv3.
 */
@Suppress("unused")
val audioAppsPatch = patch(
    name = "Any audio app",
    description = "Needs \"Patch settings\", which is added automatically if it is not selected.\n\n" +
        "Lets Waze's audio player control almost any audio app that works with Android Auto. Choose " +
        "the apps with \"Add app\" in the audio player, or on the \"Audio Apps\" page in " +
        "\"Ursus patch settings\".",
    default = true
) {
    category("Audio")

    compatibleWith(COMPATIBILITY_WAZE)

    dependsOn(patchSettingsPatch, audioAppsManifestPatch)

    extendWith("extensions/extension.mpe")

    execute {
        // region List of apps

        MakePartnersFingerprint.method.apply {
            // The map is complete here, and the register is free until this instruction sets it.
            val index = references().indexOf("com.waze.sdk.scopes")
            if (index < 0) throw PatchException("Could not find where Waze saves the audio apps")
            val free = (implementation!!.instructions.elementAt(index) as OneRegisterInstruction).registerA
            addInstructions(
                index,
                """
                    sget-object v$free, $PARTNERS_MAP
                    invoke-static { v$free }, $APPS_CLASS->addTo(Ljava/util/Map;)V
                """
            )
        }

        ShownPartnersFingerprint.method.apply {
            val instructions = implementation!!.instructions.toList()
            val configIndex = references().indexOf(AUDIO_ENABLED_CONFIG)
            val valueIndex = configIndex + instructions.drop(configIndex.coerceAtLeast(0))
                .indexOfFirst { it.opcode == Opcode.MOVE_RESULT }
            // Waze holds the lock for the map from the start of the method.
            val mapIndex = references().indexOf(PARTNERS_MAP)
            if (mapIndex < 0 || configIndex < mapIndex || valueIndex < configIndex) {
                throw PatchException("Could not find where Waze reads the audio apps")
            }

            // Show the apps, also when Waze's server turns them off.
            val value = (instructions[valueIndex] as OneRegisterInstruction).registerA
            addInstruction(valueIndex + 1, "const/4 v$value, 0x1")

            val free = (instructions[mapIndex] as OneRegisterInstruction).registerA
            addInstructions(
                mapIndex,
                """
                    sget-object v$free, $PARTNERS_MAP
                    invoke-static { v$free }, $APPS_CLASS->addTo(Ljava/util/Map;)V
                """
            )
        }

        PartnerIconFingerprint.method.addInstructions(
            0,
            """
                iget-object v0, p0, $PARTNER->a:$STRING
                invoke-static { v0 }, $APPS_CLASS->isActive($STRING)Z
                move-result v0
                if-eqz v0, :original
                return-void
                :original
                nop
            """
        )

        AppButtonsFingerprint.method.addInstruction(
            0,
            "invoke-static { p2 }, $APPS_CLASS->addButton($LIST)V"
        )

        AppButtonTapFingerprint.method.addInstructions(
            0,
            """
                iget-object v0, p0, $APP_BUTTON->d:$STRING
                invoke-static { p1, v0 }, $APPS_CLASS->openPage($VIEW$STRING)Z
                move-result v0
                if-eqz v0, :original
                return-void
                :original
                nop
            """
        )

        // endregion

        // region Connection

        // The only free register is the one for "this", which Waze does not use here.
        HasSdkFingerprint.method.addInstructions(
            0,
            """
                invoke-static { p1 }, $APPS_CLASS->isActive($STRING)Z
                move-result p0
                if-eqz p0, :original
                return p0
                :original
                nop
            """
        )

        ConnectFingerprint.method.addInstructions(
            0,
            """
                invoke-static { p1 }, $APPS_CLASS->isActive($STRING)Z
                move-result v0
                if-eqz v0, :original
                invoke-static { p1, p2 }, $APPS_CLASS->connect($STRING$STRING)Z
                move-result v0
                return v0
                :original
                nop
            """
        )

        mapOf(
            ConnectedFingerprint to "onConnected",
            ConnectionFailedFingerprint to "onRefused",
            PauseFingerprint to "onPause",
            PlayFingerprint to "onPlay",
            NextFingerprint to "onNext",
            PreviousFingerprint to "onPrevious",
        ).forEach { (fingerprint, hook) ->
            fingerprint.method.addInstruction(0, "invoke-static { p0 }, $APPS_CLASS->$hook($OBJECT)V")
        }

        PlayItemFingerprint.method.addInstruction(
            0,
            "invoke-static { p0, p1, p2 }, $APPS_CLASS->onPlayItem($OBJECT${STRING}Landroid/os/Bundle;)V"
        )

        // endregion

        // region Folders

        TopItemsFingerprint.method.addInstruction(
            0,
            "invoke-static { p0, p1 }, $FOLDERS_CLASS->onTop($OBJECT$LIST)V"
        )

        FolderItemsFingerprint.method.addInstructions(
            0,
            """
                invoke-static { p0, p1 }, $FOLDERS_CLASS->onFolder($OBJECT$LIST)$LIST
                move-result-object p1
            """
        )

        ItemTapFingerprint.method.addInstructions(
            0,
            """
                invoke-static { p0, p1 }, $FOLDERS_CLASS->open($OBJECT$VIEW)Z
                move-result v0
                if-eqz v0, :original
                return-void
                :original
                nop
            """
        )

        // endregion
    }
}
