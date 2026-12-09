package io.github.forsigh.waze

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.literal
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.string
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import io.github.forsigh.waze.WazeConstants.COMPATIBILITY_WAZE_529
import org.w3c.dom.Element

/**
 * Any app with an Android media browser service as a Waze audio partner.
 *
 * Waze normally only talks to apps that ship its own SDK and answer the `com.waze.sdk.audio.ACTION_INIT`
 * broadcast. This row skips that contract for the apps the user picks inside Waze:
 *
 *  1. the picked packages (kept in Waze's own storage by the extension) join the partner map with the
 *     audio-only scope `0x200000` (no transport flags, so Waze never asks for navigation data);
 *  2. Waze's "is this partner installed" checks answer yes for them;
 *  3. when Waze connects, the entry is registered straight away instead of waiting for a callback
 *     that will never come;
 *  4. a synthetic "Add app" tile sits in the audio panel and opens the picker;
 *  5. their icons come from the phone, not from Waze's server;
 *  6. the tile is ordered after every app;
 *  7. a picked app whose process died is reconnected (and so restarted) when its tile is tapped.
 *
 * Playback then rides on the app's own `MediaBrowserService`, the same path Android Auto uses, so the
 * app needs nothing from Waze.
 *
 * TECHNIQUE: the three-step approach is pomee4's (`pomee4/waze-audio-patches`, row "Add custom audio
 * app"). This is an independent implementation of it inside our own bundle; the fingerprints, the
 * register call assembly and the guards are ours.
 */

/** Accent Waze paints the entry with; a real value also avoids a resource lookup. */
private const val THEME_COLOR = 0xFF1DB954.toInt()

/**
 * Waze 5.29 names. 5.28's `SdkConfiguration` became the obfuscated `aw` (static partner map `d`,
 * roster rebuild `q()`, panel list `h(Context, boolean)`); the partner entry that was `aw` is now `av`
 * (package in field `a`) and its icon callback `as`.
 */
private const val PARTNER_MODEL = "Lcom/waze/sdk/aw;"
private const val PARTNER_ENTRY = "Lcom/waze/sdk/av;"
private const val ICON_CALLBACK = "Lcom/waze/sdk/as;"
/** The audio player panel shown over the map. */
private const val PLAYER_PANEL = "Lcom/waze/sdk/ae;"
/** The support library's MediaControllerCompat.TransportControls. */
private const val TRANSPORT_CONTROLS = "Landroid/support/v4/media/a/m;"
private const val PARTNER_MAP = "$PARTNER_MODEL->d:Ljava/util/Map;"

/** The runtime half, shipped as an extension dex (see `extensions/waze/audio-apps`). */
private const val AUDIO_APPS = "Lio/github/forsigh/waze/extension/audioapps/AudioApps;"
private const val PICKER_ACTIVITY = "io.github.forsigh.waze.extension.audioapps.AudioAppPickerActivity"

/**
 * Manifest half. Android 11+ package visibility: Waze cannot see, let alone browse, an app it has no
 * `<queries>` entry for. Declaring the media browser intent makes every media app on the phone visible
 * without naming any; the picker activity is declared here too since extensions ship no manifest.
 */
private val audioAppVisibilityPatch = resourcePatch {
    execute {
        // The partner list is gated on the audio-extension SDK flags server-side. Without them a
        // build whose server config says off renders an empty list even with the entry inserted.
        recordBoolean(
            "caa", true,
            "CONFIG_VALUE_AUDIO_EXTENSION_SDK_FEATURE_ENABLED",
            "CONFIG_VALUE_AUDIO_EXTENSION_SDK_ON",
        )
        document("AndroidManifest.xml").use { document ->
            val manifest = document.documentElement
            val queries = document.getElementsByTagName("queries").item(0) as Element?
                ?: document.createElement("queries").also { manifest.appendChild(it) }
            val intent = document.createElement("intent")
            intent.appendChild(document.createElement("action").apply {
                setAttribute("android:name", "android.media.browse.MediaBrowserService")
            })
            queries.appendChild(intent)

            val application = document.getElementsByTagName("application").item(0) as Element
            application.appendChild(document.createElement("activity").apply {
                setAttribute("android:name", PICKER_ACTIVITY)
                setAttribute("android:exported", "false")
                setAttribute("android:theme", "@android:style/Theme.Translucent.NoTitleBar")
            })
            println("customAudioAppPatch: media browser <queries> and the picker activity declared")
        }
    }
}

/**
 * Connects to an audio partner:
 *
 * ```java
 * final boolean e(String packageName, String token, Runnable onTimeout) {
 *     boolean spotify = "com.spotify.music".equals(packageName);
 *     Intent intent = g(packageName, token);
 *     ...
 *     handler.postDelayed(onTimeout, 15000L);
 * }
 * ```
 */
private object ConnectAudioPartnerFingerprint : Fingerprint(
    isStatic = false,
    returnType = "Z",
    parameters = listOf("Ljava/lang/String;", "Ljava/lang/String;", "Ljava/lang/Runnable;"),
    filters = listOf(
        string("com.spotify.music"),
        literal(15000L),
    ),
)

/** Same class: whether a partner answered the `ACTION_INIT` broadcast. */
private object IsAudioPartnerInstalledFingerprint : Fingerprint(
    classFingerprint = ConnectAudioPartnerFingerprint,
    isStatic = false,
    returnType = "Z",
    parameters = listOf("Ljava/lang/String;"),
    filters = listOf(
        methodCall(definingClass = "this", returnType = "Landroid/content/Intent;"),
        methodCall(
            definingClass = "this",
            parameters = listOf("Landroid/content/Intent;"),
            returnType = "Z",
        ),
    ),
)

/**
 * Called when a partner app binds to `com.waze.sdk.SdkService` and registers itself:
 * `boolean P(Resources, String packageName, String token, Bundle options, Messenger messenger)`.
 */
private object RegisterAudioPartnerFingerprint : Fingerprint(
    isStatic = false,
    returnType = "Z",
    parameters = listOf(
        "Landroid/content/res/Resources;",
        "Ljava/lang/String;",
        "Ljava/lang/String;",
        "Landroid/os/Bundle;",
        "Landroid/os/Messenger;",
    ),
    filters = listOf(
        // aw.c(String): the partner entry for this package; aw.w(int): whether its scope is set.
        methodCall(definingClass = PARTNER_MODEL, name = "c", returnType = PARTNER_ENTRY),
        methodCall(definingClass = PARTNER_MODEL, name = "w", returnType = "Z"),
    ),
)

/**
 * `av.g(Context)`: whether this partner is installed. The panel list `aw.h()` drops any entry that
 * answers false here, so a package without Waze's `ACTION_INIT` receiver never reaches the list even
 * when the roster arrays contain it.
 */
private object PartnerInstalledFingerprint : Fingerprint(
    definingClass = PARTNER_ENTRY,
    name = "g",
    isStatic = false,
    returnType = "Z",
    parameters = listOf("Landroid/content/Context;"),
    filters = listOf(string("com.spotify.music")),
)

/** `aw.h(Context, boolean)`: the list the audio partner screen renders. */
private object AudioAppsListFingerprint : Fingerprint(
    definingClass = PARTNER_MODEL,
    name = "h",
    isStatic = true,
    returnType = "Ljava/util/List;",
    parameters = listOf("Landroid/content/Context;", "Z"),
)

/** `av.d(Context, as)`: loads the partner icon from Waze's server; ours are drawn locally. */
private object AudioPartnerIconFingerprint : Fingerprint(
    definingClass = PARTNER_ENTRY,
    name = "d",
    isStatic = false,
    returnType = "V",
    parameters = listOf("Landroid/content/Context;", ICON_CALLBACK),
)

/** `u.onClick(View)`: a tap on a row of the audio panel; field `d` holds the row's package. */
private object PartnerRowClickFingerprint : Fingerprint(
    definingClass = "Lcom/waze/sdk/u;",
    name = "onClick",
    isStatic = false,
    returnType = "V",
    parameters = listOf("Landroid/view/View;"),
)

/** `d.a(d, av, av)`: the comparator that orders the audio panel (connected first, then by name). */
private object AudioPanelOrderFingerprint : Fingerprint(
    definingClass = "Lcom/waze/sdk/d;",
    name = "a",
    isStatic = true,
    returnType = "I",
    parameters = listOf("Lcom/waze/sdk/d;", PARTNER_ENTRY, PARTNER_ENTRY),
)

/** `j.compare(Object, Object)`: the comparator the audio panel sorts its tiles with. */
private object AudioPanelTileComparatorFingerprint : Fingerprint(
    definingClass = "Lcom/waze/sdk/j;",
    name = "compare",
    isStatic = false,
    returnType = "I",
    parameters = listOf("Ljava/lang/Object;", "Ljava/lang/Object;"),
)

/** `d.c()`: builds the list the settings page shows, straight from `aw.h(ctx, true)`. */
private object SettingsAudioListFingerprint : Fingerprint(
    definingClass = "Lcom/waze/sdk/d;",
    name = "c",
    isStatic = false,
    returnType = "V",
    parameters = listOf(),
)

/** `onConnected()` of the media browser callback Waze keeps per non-Spotify app (`com.waze.sdk.a.b`). */
private object MediaBrowserConnectedFingerprint : Fingerprint(
    name = "onConnected",
    isStatic = false,
    returnType = "V",
    parameters = listOf(),
    filters = listOf(string("WazeSdk: Connected to media browser service: ")),
)

/**
 * Same class: the app's media service went away (process killed). Waze only drops the media controller
 * here and keeps the dead browser, so it still counts as connected and is never reconnected:
 *
 * ```java
 * public final void onConnectionSuspended() {
 *     i connection = this.a;
 *     i.C(connection, null); // controller
 *     i.H(connection, null); // transport controls
 * }
 * ```
 */
private object MediaBrowserSuspendedFingerprint : Fingerprint(
    classFingerprint = MediaBrowserConnectedFingerprint,
    name = "onConnectionSuspended",
    isStatic = false,
    returnType = "V",
    parameters = listOf(),
)

/** The support library's media item, which Waze keeps unobfuscated. */
private const val MEDIA_ITEM = "Landroid/support/v4/media/MediaBrowserCompat\$MediaItem;"
/** The runtime half of the folder navigation (see `Folders`). */
private const val FOLDERS = "Lio/github/forsigh/waze/extension/audioapps/Folders;"

/**
 * The subscription callback of an app's top level (`com.waze.sdk.a.d.b(List)` on 5.29): each folder
 * becomes a group, the playable items go in an untitled group on top.
 */
private object TopChildrenFingerprint : Fingerprint(
    name = "b",
    isStatic = false,
    returnType = "V",
    parameters = listOf("Ljava/util/List;"),
    filters = listOf(string("WazeSdk: unexpected null item, skipping to avoid NPE")),
)

/** A row of the "Show list" (`com.waze.sdk.aa.onClick`): plays the row's item, then closes the list. */
private object ListRowClickFingerprint : Fingerprint(
    name = "onClick",
    isStatic = false,
    returnType = "V",
    parameters = listOf("Landroid/view/View;"),
    filters = listOf(
        methodCall(definingClass = MEDIA_ITEM, name = "getMediaId"),
        methodCall(name = "d", parameters = listOf("Ljava/lang/String;", "Landroid/os/Bundle;"), returnType = "V"),
    ),
)

private fun MethodReference.toSmali() =
    "$definingClass->$name(${parameterTypes.joinToString("")})$returnType"

private fun Method.isStaticMethod() = AccessFlags.STATIC.isSet(accessFlags)

/** Whether a branch lands on the instruction at [index]: code inserted before it would be skipped. */
private fun List<Instruction>.isBranchTarget(index: Int): Boolean {
    var address = 0
    val addresses = map { instruction -> address.also { address += instruction.codeUnits } }
    return indices.any { i ->
        (this[i] as? OffsetInstruction)?.let { addresses[i] + it.codeOffset == addresses[index] } == true
    }
}

@Suppress("unused")
val customAudioAppPatch = bytecodePatch(
    name = "Any audio app as a Waze audio partner",
    description = "Lets you add any music app to Waze's audio player from inside Waze: an \"Add app\" " +
        "tile in the player opens a list of the media apps on your phone. The app only needs a media " +
        "browser service, like Android Auto.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_WAZE_529)
    category("Audio & Partners")
    dependsOn(audioAppVisibilityPatch)
    dependsOn(configOverridesPatch)
    // The panel hides the whole AUDIO section unless the build says it carries this feature: the
    // flag is a manifest entry, so a build without the row shows no dead switches.
    dependsOn(featureFlagPatch("audio_apps"))

    extendWith("extensions/waze/audio-apps.mpe")

    execute {
        val modelClass = mutableClassDefBy(PARTNER_MODEL)

        // region 1: fill the partner map from the user's picks.

        // aw.q() rebuilds the map from the server roster, then saves every entry's scope:
        //     SharedPreferences.Editor e = lo.a().getSharedPreferences("com.waze.sdk.scopes", 0).edit();
        // Our entries go in just before that save, so they survive every roster refresh. The hook sits on
        // the "com.waze.sdk.scopes" constant, whose register it is about to overwrite: free there. Not on
        // the context getter one step earlier: the map loop exits by jumping to that getter, so code
        // inserted before it would only be reached by falling through from the loop's back-jump, never.
        val rebuildMethod = modelClass.methods.firstOrNull { method ->
            method.parameterTypes.isEmpty() && method.returnType == "V" &&
                method.implementation?.instructions?.any { instruction ->
                    (instruction as? ReferenceInstruction)?.reference?.toString() == "com.waze.sdk.scopes"
                } == true
        } ?: throw PatchException("customAudioAppPatch: no method of $PARTNER_MODEL saves the partner scopes")
        val rebuildInstructions = rebuildMethod.implementation!!.instructions.toList()
        val scopesIndex = rebuildInstructions.indexOfFirst { instruction ->
            (instruction as? ReferenceInstruction)?.reference?.toString() == "com.waze.sdk.scopes"
        }
        val contextIndex = scopesIndex - 2
        val contextCall = rebuildInstructions.getOrNull(contextIndex)
        val contextResult = rebuildInstructions.getOrNull(contextIndex + 1)
        if (contextCall?.opcode != Opcode.INVOKE_STATIC ||
            ((contextCall as ReferenceInstruction).reference as MethodReference).parameterTypes.isNotEmpty() ||
            contextResult?.opcode != Opcode.MOVE_RESULT_OBJECT
        ) throw PatchException("customAudioAppPatch: ${rebuildMethod.name}() no longer fetches the context before saving the scopes")
        // No branch may land on the constant itself, or the hook would be skipped the same way.
        if (rebuildInstructions.isBranchTarget(scopesIndex)) throw PatchException(
            "customAudioAppPatch: a branch lands on the scopes save in ${rebuildMethod.name}()"
        )
        val freeRegister = (rebuildInstructions[scopesIndex] as OneRegisterInstruction).registerA
        if (freeRegister > 15) throw PatchException(
            "customAudioAppPatch: the free register v$freeRegister in ${rebuildMethod.name}() is out of reach"
        )
        rebuildMethod.addInstructions(
            scopesIndex,
            """
                sget-object v$freeRegister, $PARTNER_MAP
                invoke-static { v$freeRegister }, $AUDIO_APPS->addTo(Ljava/util/Map;)V
            """.trimIndent(),
        )
        println("customAudioAppPatch: picked apps join the partner map after every roster refresh")

        // The list the screen renders. Filling the map here as well means the entries show even when
        // the roster rebuild has not run yet in this process.
        // h() is synchronized through an explicit monitor-enter on aw.class, so its first instruction
        // runs before the lock: a hook there would write the map while q() iterates it on another
        // thread. It goes on the first read of the map after the lock, inside the try block that
        // releases the lock, on the register that read is about to overwrite.
        val listMethod = AudioAppsListFingerprint.method
        val listImplementation = listMethod.implementation
            ?: throw PatchException("customAudioAppPatch: aw.h() has no body")
        val listInstructions = listImplementation.instructions.toList()
        val lockIndex = listInstructions.indexOfFirst { it.opcode == Opcode.MONITOR_ENTER }
        val mapReadIndex = listInstructions.indices.firstOrNull { index ->
            index > lockIndex && listInstructions[index].opcode == Opcode.SGET_OBJECT &&
                (listInstructions[index] as ReferenceInstruction).reference.toString() == PARTNER_MAP
        }
        if (lockIndex < 0 || mapReadIndex == null) throw PatchException(
            "customAudioAppPatch: aw.h() no longer reads the partner map under its lock"
        )
        if (listInstructions.isBranchTarget(mapReadIndex)) throw PatchException(
            "customAudioAppPatch: a branch lands on the partner map read in aw.h()"
        )
        val mapReadAddress = listInstructions.take(mapReadIndex).sumOf { it.codeUnits }
        if (listImplementation.tryBlocks.none { block ->
                mapReadAddress in block.startCodeAddress until block.startCodeAddress + block.codeUnitCount
            }
        ) throw PatchException("customAudioAppPatch: the partner map read in aw.h() is outside its lock's try block")
        val listFree = (listInstructions[mapReadIndex] as OneRegisterInstruction).registerA
        if (listFree > 15) throw PatchException(
            "customAudioAppPatch: the free register v$listFree in aw.h() is out of reach"
        )
        listMethod.addInstructionsWithLabels(
            mapReadIndex,
            """
                sget-object v$listFree, $PARTNER_MAP
                if-nez v$listFree, :hasMap
                new-instance v$listFree, Ljava/util/HashMap;
                invoke-direct { v$listFree }, Ljava/util/HashMap;-><init>()V
                sput-object v$listFree, $PARTNER_MAP
                :hasMap
                invoke-static { v$listFree }, $AUDIO_APPS->addTo(Ljava/util/Map;)V
            """.trimIndent(),
        )
        println("customAudioAppPatch: picked apps join the audio partner list itself")


        // endregion

        // region 2: answer "installed" for our packages without their ACTION_INIT receiver.

        // The mutable copy reports a padded frame; the original method carries the real one, and an
        // oversized register here is a VerifyError at class load, not a patch error.
        val installedFrame = IsAudioPartnerInstalledFingerprint.originalMethod.implementation?.registerCount
            ?: throw PatchException("customAudioAppPatch: installed check has no body")
        if (installedFrame < 2) throw PatchException(
            "customAudioAppPatch: installed check has only $installedFrame registers"
        )
        IsAudioPartnerInstalledFingerprint.method.apply {
            val thisRegister = installedFrame - 2
            val packageNameRegister = installedFrame - 1
            val freeRegister = if (thisRegister > 0) {
                0
            } else {
                val first = getInstruction<OneRegisterInstruction>(0)
                if (first.opcode !in listOf(Opcode.CONST_4, Opcode.CONST_16, Opcode.CONST) ||
                    first.registerA != thisRegister
                ) {
                    throw PatchException("customAudioAppPatch: no free register in the installed check")
                }
                thisRegister
            }
            addInstructionsWithLabels(
                0,
                """
                    invoke-static { v$packageNameRegister }, $AUDIO_APPS->isCustom(Ljava/lang/String;)Z
                    move-result v$freeRegister
                    if-eqz v$freeRegister, :original
                    return v$freeRegister
                """.trimIndent(),
                ExternalLabel("original", getInstruction(0)),
            )
        }
        println("customAudioAppPatch: picked apps report as installed")

        // endregion

        // region 2b: make the entries survive the list filter.

        // aw.h() drops a partner whose av.g(Context) is false, and that check looks for
        // the ACTION_INIT receiver. We bypass it for our packages.
        val installedFrameAw = PartnerInstalledFingerprint.originalMethod.implementation?.registerCount
            ?: throw PatchException("customAudioAppPatch: partner installed check has no body")
        if (installedFrameAw - 2 < 2) throw PatchException(
            "customAudioAppPatch: partner installed check has ${installedFrameAw - 2} local registers"
        )
        PartnerInstalledFingerprint.method.apply {
            addInstructionsWithLabels(
                0,
                """
                    iget-object v0, p0, $PARTNER_ENTRY->a:Ljava/lang/String;
                    invoke-static { v0 }, $AUDIO_APPS->isCustom(Ljava/lang/String;)Z
                    move-result v0
                    if-eqz v0, :original
                    const/4 v0, 0x1
                    return v0
                """.trimIndent(),
                ExternalLabel("original", getInstruction(0)),
            )
        }
        println("customAudioAppPatch: picked apps survive the audio partner list filter")

        // endregion

        // region 3: register the app on connect instead of waiting for the SDK callback.

        val registerMethod = RegisterAudioPartnerFingerprint.originalMethod
        val sdkManagerClass = RegisterAudioPartnerFingerprint.originalClassDef
        val sdkManagerGetter = sdkManagerClass.methods.singleOrNull { method ->
            method.isStaticMethod() && method.parameterTypes.isEmpty() &&
                method.returnType == sdkManagerClass.type
        } ?: throw PatchException("customAudioAppPatch: no SDK manager singleton getter")

        val connectClass = ConnectAudioPartnerFingerprint.originalClassDef
        if (AccessFlags.PRIVATE.isSet(registerMethod.accessFlags) &&
            sdkManagerClass.type.substringBeforeLast('/') != connectClass.type.substringBeforeLast('/')
        ) {
            throw PatchException("customAudioAppPatch: the register method is private to another package")
        }

        val connectFrame = ConnectAudioPartnerFingerprint.originalMethod.implementation?.registerCount
            ?: throw PatchException("customAudioAppPatch: connect has no body")
        ConnectAudioPartnerFingerprint.method.apply {
            val localCount = connectFrame - 4
            if (localCount < 2) throw PatchException(
                "customAudioAppPatch: not enough registers in the connect method"
            )
            val manager = localCount - 2
            val resources = localCount - 1
            val pkg = localCount
            val token = localCount + 1
            val options = localCount + 2
            val messenger = localCount + 3
            val packageNameParam = localCount + 1
            val tokenParam = localCount + 2
            if (messenger >= connectFrame) throw PatchException(
                "customAudioAppPatch: connect needs v$messenger but only has $connectFrame registers"
            )

            addInstructionsWithLabels(
                0,
                """
                    invoke-static { v$packageNameParam }, $AUDIO_APPS->isCustom(Ljava/lang/String;)Z
                    move-result v$manager
                    if-eqz v$manager, :original

                    move-object v$manager, v$packageNameParam
                    move-object v$resources, v$tokenParam
                    move-object v$pkg, v$manager
                    move-object v$token, v$resources

                    new-instance v$options, Landroid/os/Bundle;
                    invoke-direct { v$options }, Landroid/os/Bundle;-><init>()V
                    const-string v$messenger, "themeColor"
                    const v$manager, $THEME_COLOR
                    invoke-virtual { v$options, v$messenger, v$manager }, Landroid/os/Bundle;->putInt(Ljava/lang/String;I)V
                    const/4 v$messenger, 0x0

                    invoke-static { }, ${sdkManagerGetter.toSmali()}
                    move-result-object v$manager
                    invoke-static { }, Landroid/content/res/Resources;->getSystem()Landroid/content/res/Resources;
                    move-result-object v$resources

                    invoke-virtual/range { v$manager .. v$messenger }, ${registerMethod.toSmali()}
                    move-result v$manager
                    return v$manager
                """.trimIndent(),
                ExternalLabel("original", getInstruction(0)),
            )
        }
        println("customAudioAppPatch: picked apps register without the Waze SDK callback")

        // endregion

        // region 4: the "Add app" tile opens the picker instead of connecting.

        val clickFrame = PartnerRowClickFingerprint.originalMethod.implementation?.registerCount
            ?: throw PatchException("customAudioAppPatch: row click has no body")
        // this + one parameter sit above the locals.
        if (clickFrame - 2 < 1) throw PatchException("customAudioAppPatch: row click has no free register")
        PartnerRowClickFingerprint.method.apply {
            addInstructionsWithLabels(
                0,
                """
                    iget-object v0, p0, Lcom/waze/sdk/u;->d:Ljava/lang/String;
                    invoke-static { v0 }, $AUDIO_APPS->handleClick(Ljava/lang/String;)Z
                    move-result v0
                    if-eqz v0, :original
                    return-void
                """.trimIndent(),
                ExternalLabel("original", getInstruction(0)),
            )
        }
        println("customAudioAppPatch: the Add app tile opens the picker")

        // endregion

        // region 5: draw our icons locally instead of asking Waze's server, which has none for them.

        val iconFrame = AudioPartnerIconFingerprint.originalMethod.implementation?.registerCount
            ?: throw PatchException("customAudioAppPatch: icon loader has no body")
        // this + two parameters sit above the locals.
        if (iconFrame - 3 < 1) throw PatchException("customAudioAppPatch: icon loader has no free register")
        AudioPartnerIconFingerprint.method.apply {
            addInstructionsWithLabels(
                0,
                """
                    iget-object v0, p0, $PARTNER_ENTRY->a:Ljava/lang/String;
                    invoke-static { p1, v0 }, $AUDIO_APPS->iconFor(Landroid/content/Context;Ljava/lang/String;)Landroid/graphics/drawable/Drawable;
                    move-result-object v0
                    if-eqz v0, :original
                    invoke-interface { p2, v0 }, $ICON_CALLBACK->a(Landroid/graphics/drawable/Drawable;)V
                    return-void
                """.trimIndent(),
                ExternalLabel("original", getInstruction(0)),
            )
        }
        println("customAudioAppPatch: picked apps use their own icon")

        // endregion

        // region 5b: the settings page has no use for the Add app tile.

        // The caller (not aw.h() itself) is the place to drop it: that method reuses its
        // boolean parameter's register for other values, so the flag cannot be read back at the return.
        val settingsMethod = SettingsAudioListFingerprint.method
        val settingsInstructions = settingsMethod.implementation!!.instructions
        val partnersCall = settingsInstructions.indexOfFirst { instruction ->
            (instruction as? ReferenceInstruction)?.reference?.toString()
                ?.contains("$PARTNER_MODEL->h(Landroid/content/Context;Z)") == true
        }
        if (partnersCall < 0 || settingsInstructions[partnersCall + 1].opcode != Opcode.MOVE_RESULT_OBJECT) {
            throw PatchException("customAudioAppPatch: the settings list no longer comes from aw.h()")
        }
        val settingsList = settingsMethod.getInstruction<OneRegisterInstruction>(partnersCall + 1).registerA
        if (settingsList > 15) throw PatchException(
            "customAudioAppPatch: the settings list sits in v$settingsList, out of reach"
        )
        settingsMethod.addInstructions(
            partnersCall + 2,
            "invoke-static { v$settingsList }, $AUDIO_APPS->hideTile(Ljava/util/List;)V",
        )
        println("customAudioAppPatch: the Add app tile is hidden from the settings page")

        // endregion

        // region 6: the Add app tile always comes last in the panel.

        val orderFrame = AudioPanelOrderFingerprint.originalMethod.implementation?.registerCount
            ?: throw PatchException("customAudioAppPatch: panel order has no body")
        // Static, three parameters: everything above them is a free local.
        if (orderFrame - 3 < 2) throw PatchException("customAudioAppPatch: panel order has no free registers")
        AudioPanelOrderFingerprint.method.apply {
            addInstructionsWithLabels(
                0,
                """
                    iget-object v0, p1, $PARTNER_ENTRY->a:Ljava/lang/String;
                    iget-object v1, p2, $PARTNER_ENTRY->a:Ljava/lang/String;
                    invoke-static { v0, v1 }, $AUDIO_APPS->addTileOrder(Ljava/lang/String;Ljava/lang/String;)I
                    move-result v0
                    if-eqz v0, :original
                    return v0
                """.trimIndent(),
                ExternalLabel("original", getInstruction(0)),
            )
        }
        println("customAudioAppPatch: the Add app tile is ordered last in the hub list")

        // The panel itself sorts with its own comparator (this + two Object parameters above the locals).
        val tileOrderFrame = AudioPanelTileComparatorFingerprint.originalMethod.implementation?.registerCount
            ?: throw PatchException("customAudioAppPatch: panel tile comparator has no body")
        if (tileOrderFrame - 3 < 2) throw PatchException(
            "customAudioAppPatch: panel tile comparator has no free registers"
        )
        AudioPanelTileComparatorFingerprint.method.apply {
            addInstructionsWithLabels(
                0,
                """
                    move-object v0, p1
                    check-cast v0, $PARTNER_ENTRY
                    iget-object v0, v0, $PARTNER_ENTRY->a:Ljava/lang/String;
                    move-object v1, p2
                    check-cast v1, $PARTNER_ENTRY
                    iget-object v1, v1, $PARTNER_ENTRY->a:Ljava/lang/String;
                    invoke-static { v0, v1 }, $AUDIO_APPS->addTileOrder(Ljava/lang/String;Ljava/lang/String;)I
                    move-result v0
                    if-eqz v0, :original
                    return v0
                """.trimIndent(),
                ExternalLabel("original", getInstruction(0)),
            )
        }
        println("customAudioAppPatch: the Add app tile is ordered last in the panel")

        // endregion

        // region 7: reconnect a picked app whose process died.

        // An SDK partner comes back through its own ACTION_INIT broadcast; ours never would. When the
        // media service of a picked app dies, tear the browser down with Waze's own teardown: the
        // connection then reads as not connected, and the next time Waze asks for it (a tap on the
        // app's tile, below) it builds a fresh browser, whose bind starts the app again.
        val callbackClass = MediaBrowserSuspendedFingerprint.originalClassDef
        val connectionField = callbackClass.fields.singleOrNull { field ->
            !AccessFlags.STATIC.isSet(field.accessFlags)
        } ?: throw PatchException("customAudioAppPatch: the media callback no longer holds one connection")
        val connectionClass = mutableClassDefBy(connectionField.type)
        val packageField = connectionClass.fields.singleOrNull { field ->
            !AccessFlags.STATIC.isSet(field.accessFlags) && field.type == "Ljava/lang/String;"
        } ?: throw PatchException("customAudioAppPatch: the media connection no longer holds its package")
        // Waze's teardown: disconnects the browser, drops the controller and forgets the connection
        // through the cache's remove(String).
        val teardown = connectionClass.methods.singleOrNull { method ->
            !method.isStaticMethod() && method.parameterTypes.isEmpty() && method.returnType == "V" &&
                method.implementation?.instructions?.any { instruction ->
                    val reference = (instruction as? ReferenceInstruction)?.reference as? MethodReference
                    reference != null && reference.definingClass != connectionClass.type &&
                        reference.parameterTypes.map { it.toString() } == listOf("Ljava/lang/String;") &&
                        reference.returnType == "V"
                } == true
        } ?: throw PatchException("customAudioAppPatch: the media connection teardown is missing")
        if (AccessFlags.PRIVATE.isSet(connectionField.accessFlags) ||
            AccessFlags.PRIVATE.isSet(teardown.accessFlags)
        ) throw PatchException("customAudioAppPatch: the media connection members are private")
        // The package field is private; the callback sits in the same package, so package access is
        // enough to read it. Widening a field changes no existing access.
        packageField.accessFlags = packageField.accessFlags and AccessFlags.PRIVATE.value.inv()

        // Two registers: `iget-object p0, p0, a` loads the connection over `this`, then `const/4 v0, 0x0`
        // feeds the static setters that null the controller. The hook goes between the two: the
        // connection is in the first register, the second is still free.
        val suspendedInstructions = MediaBrowserSuspendedFingerprint.originalMethod.implementation
            ?.instructions?.toList()
            ?: throw PatchException("customAudioAppPatch: onConnectionSuspended has no body")
        val loadConnection = suspendedInstructions.getOrNull(0)
        val clearRegister = suspendedInstructions.getOrNull(1)
        if (loadConnection?.opcode != Opcode.IGET_OBJECT ||
            (loadConnection as ReferenceInstruction).reference.toString() !=
            "${callbackClass.type}->${connectionField.name}:${connectionField.type}" ||
            clearRegister?.opcode != Opcode.CONST_4 ||
            (clearRegister as OneRegisterInstruction).registerA ==
            (loadConnection as OneRegisterInstruction).registerA
        ) throw PatchException("customAudioAppPatch: onConnectionSuspended changed shape")
        val connection = loadConnection.registerA
        val free = clearRegister.registerA
        MediaBrowserSuspendedFingerprint.method.apply {
            addInstructionsWithLabels(
                1,
                """
                    iget-object v$free, v$connection, ${connectionClass.type}->${packageField.name}:Ljava/lang/String;
                    invoke-static { v$free }, $AUDIO_APPS->isCustom(Ljava/lang/String;)Z
                    move-result v$free
                    if-eqz v$free, :original
                    invoke-virtual { v$connection }, ${connectionClass.type}->${teardown.name}()V
                """.trimIndent(),
                ExternalLabel("original", getInstruction(1)),
            )
        }

        // Nothing in Waze asks for the connection again on its own: a tap on the app's tile does.
        // `bg.c()` hands out the current app's connection and, finding it torn down, rebuilds it. It
        // knows only the current app, so the tap must be on that app's tile: on another tile (or the
        // Add app tile) it would restart an app the user did not tap. `aw.g()` names the current app.
        val currentConnection = sdkManagerClass.methods.singleOrNull { method ->
            !method.isStaticMethod() && method.parameterTypes.isEmpty() &&
                method.returnType in connectionClass.interfaces
        } ?: throw PatchException("customAudioAppPatch: the SDK manager no longer hands out the connection")
        val currentPartner = modelClass.methods.singleOrNull { method ->
            method.isStaticMethod() && method.parameterTypes.isEmpty() && method.returnType == "Ljava/lang/String;" &&
                method.implementation?.instructions?.any { instruction ->
                    (instruction as? ReferenceInstruction)?.reference?.toString() == "lastConnectedAudioSdk"
                } == true
        } ?: throw PatchException("customAudioAppPatch: $PARTNER_MODEL no longer names the current audio app")
        // Region 4 already checked one free local; this hook needs two.
        if (clickFrame - 2 < 2) throw PatchException("customAudioAppPatch: row click has one free register")
        PartnerRowClickFingerprint.method.apply {
            addInstructionsWithLabels(
                0,
                """
                    iget-object v0, p0, Lcom/waze/sdk/u;->d:Ljava/lang/String;
                    invoke-static { }, ${currentPartner.toSmali()}
                    move-result-object v1
                    invoke-static { v0, v1 }, $AUDIO_APPS->isCurrent(Ljava/lang/String;Ljava/lang/String;)Z
                    move-result v0
                    if-eqz v0, :original
                    invoke-static { }, ${sdkManagerGetter.toSmali()}
                    move-result-object v0
                    invoke-virtual { v0 }, ${currentConnection.toSmali()}
                """.trimIndent(),
                ExternalLabel("original", getInstruction(0)),
            )
        }
        println("customAudioAppPatch: a picked app reconnects after its process dies")

        // endregion

        // region 8: the player buttons wake a picked app whose process died.

        // Region 7 reconnects on a tap of the app's tile, which means going through the app list. The
        // player's own buttons (play/pause, next, previous) call the connection's transport controls,
        // which a dead app no longer has, so they did nothing. Each button now checks the connection
        // first: a picked app that is not connected is reconnected like the tile does, the panel is
        // pointed at the connection that comes back (it may be a new object), and the press is replayed
        // once that connection has its transport controls back.
        val controllerType = currentConnection.returnType
        val controllerClass = mutableClassDefBy(controllerType)
        // ah.l(): whether the media browser is still bound (the teardown drops it).
        val isConnected = controllerClass.methods.singleOrNull { method ->
            method.parameterTypes.isEmpty() && method.returnType == "Z"
        } ?: throw PatchException("customAudioAppPatch: the audio controller no longer says whether it is connected")
        val panelClass = mutableClassDefBy(PLAYER_PANEL)
        val panelController = panelClass.fields.singleOrNull { field ->
            !AccessFlags.STATIC.isSet(field.accessFlags) && field.type == controllerType
        } ?: throw PatchException("customAudioAppPatch: the player panel no longer holds one audio controller")

        // The button handlers: static, one argument (the panel), calling no-argument controller commands.
        // Play/pause calls pause or play depending on the playing state, play last: that is what a press
        // means while the app is gone.
        val buttons = panelClass.methods.filter { method ->
            method.isStaticMethod() && method.returnType == "V" &&
                method.parameterTypes.map { it.toString() } == listOf(PLAYER_PANEL)
        }.mapNotNull { method ->
            val commands = method.implementation?.instructions?.mapNotNull { instruction ->
                if (instruction.opcode != Opcode.INVOKE_INTERFACE) return@mapNotNull null
                ((instruction as ReferenceInstruction).reference as? MethodReference)?.takeIf {
                    it.definingClass == controllerType && it.parameterTypes.isEmpty() && it.returnType == "V"
                }
            }.orEmpty()
            if (commands.isEmpty()) null else method.name to commands.last().name
        }
        if (buttons.size < 3) throw PatchException(
            "customAudioAppPatch: found ${buttons.size} player buttons, expected play/pause, next and previous",
        )
        buttons.forEach { (buttonName, command) ->
            panelClass.methods.single { method ->
                method.name == buttonName && method.isStaticMethod() &&
                    method.parameterTypes.map { it.toString() } == listOf(PLAYER_PANEL)
            }.apply {
                val body = implementation
                    ?: throw PatchException("customAudioAppPatch: player button $buttonName has no body")
                // Three locals below the panel argument: v0 controller, v1 current app, v2 command.
                if (body.registerCount - 1 < 3) throw PatchException(
                    "customAudioAppPatch: player button $buttonName has fewer than 3 free registers",
                )
                if (body.instructions.toList().isBranchTarget(0)) throw PatchException(
                    "customAudioAppPatch: a branch lands on the start of player button $buttonName",
                )
                addInstructionsWithLabels(
                    0,
                    """
                        iget-object v0, p0, $PLAYER_PANEL->${panelController.name}:$controllerType
                        if-eqz v0, :original
                        invoke-interface { v0 }, $controllerType->${isConnected.name}()Z
                        move-result v0
                        invoke-static { }, ${currentPartner.toSmali()}
                        move-result-object v1
                        const-string v2, "$command"
                        invoke-static { v1, v0, v2 }, $AUDIO_APPS->wake(Ljava/lang/String;ZLjava/lang/String;)Z
                        move-result v0
                        if-eqz v0, :original
                        invoke-static { }, ${sdkManagerGetter.toSmali()}
                        move-result-object v0
                        invoke-virtual { v0 }, ${currentConnection.toSmali()}
                        move-result-object v0
                        if-eqz v0, :done
                        iput-object v0, p0, $PLAYER_PANEL->${panelController.name}:$controllerType
                        :done
                        return-void
                    """.trimIndent(),
                    ExternalLabel("original", getInstruction(0)),
                )
            }
        }

        // Replay: right after onConnected gives the connection its transport controls (`i.H(i, m)`).
        val connectedMethod = MediaBrowserConnectedFingerprint.method
        val connectedInstructions = connectedMethod.implementation?.instructions?.toList()
            ?: throw PatchException("customAudioAppPatch: onConnected has no body")
        val transportType = connectionClass.fields.singleOrNull { field ->
            !AccessFlags.STATIC.isSet(field.accessFlags) && field.type == TRANSPORT_CONTROLS
        }?.type ?: throw PatchException("customAudioAppPatch: the media connection no longer holds transport controls")
        val setTransport = connectedInstructions.indexOfFirst { instruction ->
            val reference = (instruction as? ReferenceInstruction)?.reference as? MethodReference
            instruction.opcode == Opcode.INVOKE_STATIC && reference != null &&
                reference.definingClass == connectionClass.type &&
                reference.parameterTypes.map { it.toString() } == listOf(connectionClass.type, transportType)
        }
        if (setTransport < 0) throw PatchException("customAudioAppPatch: onConnected no longer sets the transport controls")
        val connectedConnection = (connectedInstructions[setTransport] as FiveRegisterInstruction).registerC
        // The package accessor onConnected itself uses for its log line.
        val packageAccessor = connectedInstructions.firstNotNullOfOrNull { instruction ->
            ((instruction as? ReferenceInstruction)?.reference as? MethodReference)?.takeIf {
                instruction.opcode == Opcode.INVOKE_STATIC && it.definingClass == connectionClass.type &&
                    it.parameterTypes.map { type -> type.toString() } == listOf(connectionClass.type) &&
                    it.returnType == "Ljava/lang/String;"
            }
        } ?: throw PatchException("customAudioAppPatch: onConnected no longer reads the package")
        // The next two instructions read the controller back into a register they then overwrite: that
        // register is free at this point.
        val next = connectedInstructions.getOrNull(setTransport + 1)
        val nextResult = connectedInstructions.getOrNull(setTransport + 2)
        if (next?.opcode != Opcode.INVOKE_STATIC || nextResult?.opcode != Opcode.MOVE_RESULT_OBJECT ||
            connectedInstructions.isBranchTarget(setTransport + 1)
        ) throw PatchException("customAudioAppPatch: onConnected changed shape after the transport controls")
        val connectedFree = (nextResult as OneRegisterInstruction).registerA
        if (connectedFree == connectedConnection) throw PatchException(
            "customAudioAppPatch: onConnected has no free register after the transport controls",
        )
        connectedMethod.addInstructions(
            setTransport + 1,
            """
                invoke-static { v$connectedConnection }, ${packageAccessor.toSmali()}
                move-result-object v$connectedFree
                invoke-static { v$connectedConnection, v$connectedFree }, $AUDIO_APPS->onTransportReady(Ljava/lang/Object;Ljava/lang/String;)V
            """.trimIndent(),
        )
        println(
            "customAudioAppPatch: the player buttons wake a picked app whose process died " +
                "(${buttons.joinToString { "${it.first}->${it.second}" }})",
        )

        // endregion

        // region 9: folders in the "Show list" of a picked app.

        // Waze lists two levels of an app's library and keeps only the playable items of the second, so
        // an app built for Android Auto (Library > Playlists > a playlist) showed empty groups. A
        // sub-folder now comes as a row; tapping it shows that folder in the list, under a Back row.
        val topMethod = TopChildrenFingerprint.method
        val topClass = mutableClassDefBy(topMethod.definingClass)
        val callbackType = topClass.superclass
            ?: throw PatchException("customAudioAppPatch: the list's top-level callback has no superclass")
        val topInstructions = TopChildrenFingerprint.originalMethod.implementation!!.instructions.toList()
        // The groups: `new h(connection, item)` for each folder of the top level.
        val groupType = topInstructions.firstNotNullOfOrNull { instruction ->
            ((instruction as? ReferenceInstruction)?.reference as? MethodReference)?.takeIf {
                instruction.opcode == Opcode.INVOKE_DIRECT && it.name == "<init>" &&
                    it.parameterTypes.map { type -> type.toString() } == listOf(connectionClass.type, MEDIA_ITEM)
            }?.definingClass
        } ?: throw PatchException("customAudioAppPatch: the list no longer builds a group per folder")
        val groupClass = mutableClassDefBy(groupType)
        // A group subscribes to its folder with its own callback, created in its constructor.
        val groupCallbackType = groupClass.methods.first { it.name == "<init>" && it.parameterTypes.size == 2 }
            .implementation!!.instructions.firstNotNullOfOrNull { instruction ->
                (instruction as? ReferenceInstruction)?.reference?.toString()?.takeIf {
                    instruction.opcode == Opcode.NEW_INSTANCE
                }
            } ?: throw PatchException("customAudioAppPatch: a group no longer creates its callback")
        val groupCallbackClass = mutableClassDefBy(groupCallbackType)
        if (groupCallbackClass.superclass != callbackType) throw PatchException(
            "customAudioAppPatch: the group callback is not a subscription callback",
        )
        val groupMethod = groupCallbackClass.methods.singleOrNull { method ->
            method.name == "b" && method.parameterTypes.map { it.toString() } == listOf("Ljava/util/List;") &&
                method.implementation?.instructions?.any { instruction ->
                    (instruction as? ReferenceInstruction)?.reference?.toString() == "$MEDIA_ITEM->isPlayable()Z"
                } == true
        } ?: throw PatchException("customAudioAppPatch: the group callback no longer keeps the playable items")

        fun connectionFieldOf(owner: app.morphe.patcher.util.proxy.mutableTypes.MutableClass, type: String) =
            owner.fields.singleOrNull { !AccessFlags.STATIC.isSet(it.accessFlags) && it.type == type }
                ?: throw PatchException("customAudioAppPatch: ${owner.type} no longer holds a single $type")
        val groupOfCallback = connectionFieldOf(groupCallbackClass, groupType)
        val connectionOfGroup = connectionFieldOf(groupClass, connectionClass.type)
        val connectionOfTop = connectionFieldOf(topClass, connectionClass.type)
        val topOfConnection = connectionFieldOf(connectionClass, callbackType)
        // The hooks read these fields from other classes of the same package: package access is enough,
        // and widening a private field changes no existing access.
        listOf(groupOfCallback, connectionOfGroup, connectionOfTop, topOfConnection).forEach { field ->
            field.accessFlags = field.accessFlags and AccessFlags.PRIVATE.value.inv()
        }
        // The row tap sits in the panel's package, one level above the connection's: it needs the
        // connection class and its top-level callback public.
        connectionClass.accessFlags = connectionClass.accessFlags or AccessFlags.PUBLIC.value
        topOfConnection.accessFlags = topOfConnection.accessFlags or AccessFlags.PUBLIC.value

        // Both callbacks: (this, List), with locals below; the first local is free at their start.
        for ((method, chain) in listOf(
            groupMethod to listOf(groupOfCallback, connectionOfGroup),
            topMethod to listOf(connectionOfTop),
        )) {
            val frame = method.implementation!!.registerCount
            if (frame - 2 < 1 || frame - 1 > 15) throw PatchException(
                "customAudioAppPatch: ${method.definingClass}.${method.name} has no free register in reach",
            )
            if (method.implementation!!.instructions.toList().isBranchTarget(0)) throw PatchException(
                "customAudioAppPatch: a branch lands on the start of ${method.definingClass}.${method.name}",
            )
            val hook = if (method === groupMethod) "folderRows" else "topLoaded"
            method.addInstructions(
                0,
                buildString {
                    var from = "p0"
                    chain.forEach { field ->
                        appendLine("iget-object v0, $from, ${field.definingClass}->${field.name}:${field.type}")
                        from = "v0"
                    }
                    appendLine("invoke-static { v0 }, ${packageAccessor.toSmali()}")
                    appendLine("move-result-object v0")
                    appendLine("invoke-static { v0, p1 }, $FOLDERS->$hook(Ljava/lang/String;Ljava/util/List;)Ljava/util/List;")
                    append("move-result-object p1")
                },
            )
        }

        // The row tap: a folder row or the Back row shows a new top level instead of playing. Waze's own
        // tap reaches the connection through holder > adapter > panel; the hook takes the same path.
        val rowMethod = ListRowClickFingerprint.method
        val rowInstructions = ListRowClickFingerprint.originalMethod.implementation!!.instructions.toList()
        val itemRead = rowInstructions.getOrNull(0)
        if (itemRead?.opcode != Opcode.IGET_OBJECT ||
            !(itemRead as ReferenceInstruction).reference.toString().endsWith(":$MEDIA_ITEM")
        ) throw PatchException("customAudioAppPatch: the list row no longer starts by reading its item")
        val panelGetter = rowInstructions.indexOfFirst { instruction ->
            val reference = (instruction as? ReferenceInstruction)?.reference as? MethodReference
            instruction.opcode == Opcode.INVOKE_STATIC && reference?.definingClass == PLAYER_PANEL &&
                reference.parameterTypes.map { it.toString() } == listOf(PLAYER_PANEL) &&
                reference.returnType != "Ljava/lang/String;" && reference.returnType.startsWith("Lcom/waze/sdk/")
        }
        // Holder, adapter, panel: the three reads before the first call that takes the panel.
        val firstPanelCall = rowInstructions.indexOfFirst { instruction ->
            val reference = (instruction as? ReferenceInstruction)?.reference as? MethodReference
            instruction.opcode == Opcode.INVOKE_STATIC && reference?.definingClass == PLAYER_PANEL &&
                reference.parameterTypes.map { it.toString() } == listOf(PLAYER_PANEL)
        }
        val chainReads = (firstPanelCall - 3 until firstPanelCall).map { rowInstructions.getOrNull(it) }
        if (panelGetter < 0 || firstPanelCall < 3 || chainReads.any { it?.opcode != Opcode.IGET_OBJECT } ||
            (chainReads.last() as ReferenceInstruction).reference.toString().substringAfterLast(':') != PLAYER_PANEL
        ) throw PatchException("customAudioAppPatch: the list row no longer reaches the panel's connection")
        val rowFrame = ListRowClickFingerprint.originalMethod.implementation!!.registerCount
        // this + the View above two locals; the View is passed to the hook first (to scroll its list
        // back up), then serves as a third register.
        // p1 goes into 4-bit operands (instance-of, invoke of two registers): it must be v15 or below.
        if (rowFrame - 2 < 2 || rowFrame - 1 > 15 || rowInstructions.isBranchTarget(0)) throw PatchException(
            "customAudioAppPatch: the list row tap has no room for the folder hook",
        )
        val chainSmali = chainReads.mapIndexed { index, instruction ->
            val field = (instruction as ReferenceInstruction).reference.toString()
            "iget-object v1, ${if (index == 0) "p0" else "v1"}, $field"
        }
        rowMethod.addInstructionsWithLabels(
            0,
            (
                listOf(
                    "iget-object v0, p0, ${(itemRead as ReferenceInstruction).reference}",
                    "invoke-static { v0, p1 }, $FOLDERS->tap(Ljava/lang/Object;Landroid/view/View;)Ljava/util/List;",
                    "move-result-object v0",
                    "if-eqz v0, :original",
                ) + chainSmali + listOf(
                    "invoke-static { v1 }, ${(rowInstructions[panelGetter] as ReferenceInstruction).reference}",
                    "move-result-object v1",
                    "instance-of p1, v1, ${connectionClass.type}",
                    "if-eqz p1, :original",
                    "check-cast v1, ${connectionClass.type}",
                    "iget-object v1, v1, ${connectionClass.type}->${topOfConnection.name}:$callbackType",
                    "invoke-virtual { v1, v0 }, $callbackType->b(Ljava/util/List;)V",
                    "return-void",
                )
            ).joinToString("\n"),
            ExternalLabel("original", rowMethod.getInstruction(0)),
        )
        println("customAudioAppPatch: the folders of a picked app open in Waze's list")

        // endregion
    }
}
