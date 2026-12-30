package app.template.patches.waze

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableMethodReference
import org.w3c.dom.Element

private const val APPS_CLASS = "Lapp/template/extension/waze/AudioApps;"
private const val FOLDERS_CLASS = "Lapp/template/extension/waze/AudioFolders;"
private const val ACTIVITY = "app.template.extension.waze.AudioAppsActivity"

private const val AUDIO_ENABLED_CONFIG =
    "$CONFIG_VALUES->CONFIG_VALUE_AUDIO_EXTENSION_SDK_FEATURE_ENABLED:"

private const val CONTEXT = "Landroid/content/Context;"
private const val BUNDLE = "Landroid/os/Bundle;"
private const val TAP_LISTENER = "Landroid/view/View\$OnClickListener;"
private const val MEDIA_ITEM = "Landroid/support/v4/media/MediaBrowserCompat\$MediaItem;"
private const val TRANSPORT_CONTROLS = "Landroid/media/session/MediaController\$TransportControls;"

/**
 * Makes the map of audio apps from the list of Waze's server, and saves their rights.
 */
internal object MakePartnersFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf(),
    strings = listOf(
        "com.waze.sdk.scopes",
        "updateAppList: at least one of the sdkConfigs is not initialized",
    ),
)

/** The class with the list of all audio apps. */
private fun partners() = MakePartnersFingerprint.originalClassDef

/** All audio apps, by package. */
private fun partnersMap() = MakePartnersFingerprint.originalMethod.instructions
    .filter { it.opcode == Opcode.SPUT_OBJECT && it.fieldReference!!.type == "Ljava/util/Map;" }
    .map { it.fieldReference.toString() }.distinct().only("the map of audio apps")

/** An audio app that Waze can control. The list returns the one with a package. */
private fun partner() = classDefBy(
    partners().methods.filter {
        it.isStatic && it.typeList == listOf(STRING) && it.returnType.startsWith("L") &&
            !it.returnType.startsWith("Ljava/")
    }.only("the method that returns an audio app").returnType
)

/** The constructor with the package, name, rights and link of an app. It needs one that is not private. */
private fun partnerConstructor() = partner().methods.filter {
    it.name == "<init>" && it.typeList == listOf(STRING, STRING, "I", STRING)
}.only("the constructor of an audio app")

private fun partnerPackage() = partnerConstructor().parameterFields().getValue(0)

/**
 * Returns the audio apps to show.
 */
internal object ShownPartnersFingerprint : Fingerprint(
    definingClass = { partners().type },
    isStatic = true,
    returnType = LIST,
    parameters = listOf(CONTEXT, "Z"),
)

/**
 * Downloads the icon of an audio app from Waze's server.
 */
internal object PartnerIconFingerprint : Fingerprint(
    definingClass = { partner().type },
    isStatic = false,
    returnType = "V",
    parameters = listOf(CONTEXT),
)

/** Makes the intent that asks an app to connect. */
private object ConnectorFingerprint : Fingerprint(
    returnType = "Landroid/content/Intent;",
    parameters = listOf(STRING, STRING),
    strings = listOf("com.waze.sdk.audio.ACTION_INIT"),
)

/**
 * Checks if an app contains Waze's SDK.
 */
internal object HasSdkFingerprint : Fingerprint(
    definingClass = { ConnectorFingerprint.originalClassDef.type },
    isStatic = false,
    returnType = "Z",
    parameters = listOf(STRING),
)

/**
 * Asks an app to connect, and waits 15 seconds for that.
 */
internal object ConnectFingerprint : Fingerprint(
    definingClass = { ConnectorFingerprint.originalClassDef.type },
    returnType = "Z",
    parameters = listOf(STRING, STRING, "Ljava/lang/Runnable;"),
    strings = listOf("com.spotify.music"),
)

/**
 * A tap on an item in the list of an app.
 */
internal object ItemTapFingerprint : Fingerprint(
    interfaces = listOf(TAP_LISTENER),
    name = "onClick",
    returnType = "V",
    parameters = listOf(VIEW),
    filters = listOf(methodCall(definingClass = MEDIA_ITEM, name = "getMediaId")),
)

/** The fields that lead from a tapped item to its connection. */
private class ItemPath {
    private val listener = ItemTapFingerprint.originalClassDef
    val item = listener.fieldOfType(MEDIA_ITEM)

    /** The view of the item, its list, the player and the connection. */
    val steps: List<FieldReference>

    init {
        val found = mutableListOf<FieldReference>()
        val connection = connection().interfaces.only("the interface of a connection")
        ItemTapFingerprint.originalMethod.instructions.mapNotNull { it.fieldReference }.forEach {
            val owner = found.lastOrNull()?.type ?: listener.type
            if (it.definingClass == owner && it.type != MEDIA_ITEM && found.size < 3) found += it
        }
        found += classDefBy(found.last().type).fieldOfType(connection)
        steps = found
        if (steps.size != 4) throw PatchException("Could not find the connection of a tapped item")
    }

    val player get() = steps[2].type
}

/**
 * The adapter for the apps in the audio player.
 */
internal object AppButtonsFingerprint : Fingerprint(
    name = "<init>",
    returnType = "V",
    parameters = { listOf(ItemPath().player, LIST) },
)

/** A tap on an app in the audio player. */
internal object AppButtonTapFingerprint : Fingerprint(
    interfaces = listOf(TAP_LISTENER),
    name = "onClick",
    returnType = "V",
    parameters = listOf(VIEW),
    filters = listOf(methodCall(reference = { ConnectFingerprint.originalMethod })),
)

/** The field with the package of the tapped app, which is the first argument of the call to connect. */
private fun tappedPackage(): FieldReference {
    val fields = mutableListOf<FieldReference>()
    AppButtonTapFingerprint.originalMethod.trace { instruction, values ->
        if (instruction.methodReference?.toString() == ConnectFingerprint.originalMethod.smali) {
            (values[instruction.argumentRegisters()[1]] as? FieldReference)?.let { fields += it }
        }
    }
    return fields.only("the package of a tapped audio app")
}

/** Waze's log text for an error, in the class that gets the top of an app. */
private object TopItemsErrorFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf(STRING),
    strings = listOf("WazeSdk: rootSubscriptionCallback.onError for parentId: "),
)

/** As above, for what is in a folder. */
private object FolderItemsErrorFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf(STRING),
    strings = listOf("WazeSdk: subscriptionCallback.onError for parentId: "),
)

/**
 * Gets the top of an app.
 */
internal object TopItemsFingerprint : Fingerprint(
    definingClass = { TopItemsErrorFingerprint.originalClassDef.type },
    returnType = "V",
    parameters = listOf(LIST),
)

/**
 * Gets what is in a folder of an app.
 */
internal object FolderItemsFingerprint : Fingerprint(
    definingClass = { FolderItemsErrorFingerprint.originalClassDef.type },
    returnType = "V",
    parameters = listOf(LIST),
)

internal object ConnectedFingerprint : Fingerprint(
    name = "onConnected",
    returnType = "V",
    parameters = listOf(),
    strings = listOf("WazeSdk: Connected to media browser service: "),
)

internal object ConnectionFailedFingerprint : Fingerprint(
    name = "onConnectionFailed",
    returnType = "V",
    parameters = listOf(),
    strings = listOf("WazeSdk: Cannot connect to media browser service: "),
)

/** The connection to the media browser service of an app. The callback has it in its only field. */
private fun connection() =
    classDefBy(ConnectedFingerprint.originalClassDef.fields.only("the connection of a callback").type)

internal object PlayItemFingerprint : Fingerprint(
    definingClass = { connection().type },
    returnType = "V",
    parameters = listOf(STRING, BUNDLE),
)

/** The field with the media controls, which play an item. */
private fun controls() = PlayItemFingerprint.originalMethod.instructions
    .mapNotNull { it.fieldReference }.filter { it.definingClass == connection().type }
    .distinctBy { it.name }.only("the media controls of a connection")

/** The method of the media controls that calls the one of Android with this name. */
private class MediaControlFingerprint(name: String) : Fingerprint(
    superclass = { controls().type },
    returnType = "V",
    parameters = listOf(),
    filters = listOf(methodCall(definingClass = TRANSPORT_CONTROLS, name = name)),
)

/** A button of the player, which passes a tap on to the media controls. */
internal open class PlayerButtonFingerprint(control: Fingerprint) : Fingerprint(
    definingClass = { connection().type },
    returnType = "V",
    parameters = listOf(),
    filters = listOf(
        methodCall(
            reference = {
                ImmutableMethodReference(
                    controls().type, control.originalMethod.name, listOf<String>(), "V"
                )
            }
        )
    ),
)

internal object PauseFingerprint : PlayerButtonFingerprint(MediaControlFingerprint("pause"))
internal object PlayFingerprint : PlayerButtonFingerprint(MediaControlFingerprint("play"))
internal object NextFingerprint : PlayerButtonFingerprint(MediaControlFingerprint("skipToNext"))
internal object PreviousFingerprint : PlayerButtonFingerprint(MediaControlFingerprint("skipToPrevious"))

/** Closes the connection, and clears the media controls. */
private object DisconnectFingerprint : Fingerprint(
    definingClass = { connection().type },
    isStatic = false,
    returnType = "V",
    parameters = listOf(),
    custom = { method, _ ->
        method.instructions.any {
            it.opcode == Opcode.IPUT_OBJECT && it.fieldReference?.toString() == controls().toString()
        }
    },
)

/** Opens the connection, on the main thread. */
private object OpenConnectionFingerprint : Fingerprint(
    definingClass = { connection().type },
    isStatic = false,
    returnType = "V",
    parameters = listOf(),
    filters = listOf(methodCall(definingClass = "Landroid/os/Handler;", name = "post")),
)

/** Waze's manager of the connected apps. */
private object ManagerFingerprint : Fingerprint(
    strings = listOf("WazeSdk: On new app bound: "),
)

/** Hears that an audio app was installed or removed, and lets the manager show the list again. */
private object PackageReceiverFingerprint : Fingerprint(
    superclass = "Landroid/content/BroadcastReceiver;",
    name = "onReceive",
    filters = listOf(
        methodCall(definingClass = { ManagerFingerprint.originalClassDef.type }, returnType = "V"),
    ),
)

/** The names that the extension needs for the audio apps. */
internal fun audioNames(): Map<String, String> {
    val partner = partner()
    val partnerFields = partnerConstructor().parameterFields()
    val manager = ManagerFingerprint.originalClassDef
    val connection = connection()
    val top = TopItemsFingerprint.originalClassDef
    val folder = classDefBy(FolderItemsFingerprint.originalClassDef.fields.only("the folder of a callback").type)
    val path = ItemPath()

    return mapOf(
        "Partner" to partner.type.className,
        "Partner.package" to partnerFields.getValue(0).name,
        "Partner.rights" to partnerFields.getValue(2).name,
        "Partner.icon" to partner.fieldOfType("Landroid/graphics/drawable/Drawable;").name,
        "Partner.isInstalled" to partner.method("Z", CONTEXT).name,
        "Partner.disconnect" to partner.method("V").name,
        "Partners" to partners().type.className,
        "Partners.isShown" to partners().method("Z", "I", STRING, isStatic = true).name,
        "Partners.get" to partners().method(partner.type, STRING, isStatic = true).name,
        "Manager" to manager.type.className,
        "Manager.instance" to manager.method(manager.type, isStatic = true).name,
        "Manager.connect" to manager.method(
            "Z", "Landroid/content/res/Resources;", STRING, STRING, BUNDLE, "Landroid/os/Messenger;"
        ).name,
        "Manager.refresh" to PackageReceiverFingerprint.instructionMatches.single()
            .instruction.methodReference!!.name,
        "Connection.package" to connection.fieldOfType(STRING).name,
        "Connection.browser" to DisconnectFingerprint.originalMethod.instructions
            .first { it.opcode == Opcode.IGET_OBJECT }.fieldReference!!.name,
        "Connection.controls" to controls().name,
        "Connection.topCallback" to connection.methods.filter { it.name == "<init>" }
            .only("the constructor of a connection").fieldOfNew(top.type).name,
        "Connection.open" to OpenConnectionFingerprint.originalMethod.name,
        "Connection.close" to DisconnectFingerprint.originalMethod.name,
        "Connection.play" to PlayFingerprint.originalMethod.name,
        "Connection.next" to NextFingerprint.originalMethod.name,
        "Connection.previous" to PreviousFingerprint.originalMethod.name,
        "Connection.playItem" to PlayItemFingerprint.originalMethod.name,
        "ConnectionCallback.connection" to ConnectedFingerprint.originalClassDef.fieldOfType(connection.type).name,
        "TopCallback.connection" to top.fieldOfType(connection.type).name,
        "TopCallback.onItems" to TopItemsFingerprint.originalMethod.name,
        "FolderCallback.folder" to FolderItemsFingerprint.originalClassDef.fieldOfType(folder.type).name,
        "Folder.connection" to folder.fieldOfType(connection.type).name,
        "ItemTap.item" to path.item.name,
        "ItemTap.view" to path.steps[0].name,
        "ItemView.list" to path.steps[1].name,
        "ItemList.player" to path.steps[2].name,
        "Player.connection" to path.steps[3].name,
    )
}

private fun Method.references() = instructions.map {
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
        addNames(audioNames())
        val partnersMap = partnersMap()
        val partnerPackage = partnerPackage()
        val tappedPackage = tappedPackage()

        // region List of apps

        MakePartnersFingerprint.method.apply {
            // The map is complete here, and the register is free until this instruction sets it.
            val index = references().indexOf("com.waze.sdk.scopes")
            if (index < 0) throw PatchException("Could not find where Waze saves the audio apps")
            val free = (implementation!!.instructions.elementAt(index) as OneRegisterInstruction).registerA
            addInstructions(
                index,
                """
                    sget-object v$free, $partnersMap
                    invoke-static { v$free }, $APPS_CLASS->addTo(Ljava/util/Map;)V
                """
            )
        }

        ShownPartnersFingerprint.method.apply {
            val instructions = implementation!!.instructions.toList()
            val configIndex = references().indexOfFirst { it?.startsWith(AUDIO_ENABLED_CONFIG) == true }
            val valueIndex = configIndex + instructions.drop(configIndex.coerceAtLeast(0))
                .indexOfFirst { it.opcode == Opcode.MOVE_RESULT }
            // Waze holds the lock for the map from the start of the method.
            val mapIndex = references().indexOf(partnersMap)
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
                    sget-object v$free, $partnersMap
                    invoke-static { v$free }, $APPS_CLASS->addTo(Ljava/util/Map;)V
                """
            )
        }

        PartnerIconFingerprint.method.addInstructions(
            0,
            """
                iget-object v0, p0, $partnerPackage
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
                iget-object v0, p0, $tappedPackage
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
            "invoke-static { p0, p1, p2 }, $APPS_CLASS->onPlayItem($OBJECT$STRING$BUNDLE)V"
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
