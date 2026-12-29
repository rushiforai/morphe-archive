package dev.materialtidal.patches.tidal.playback.scrobble

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.intOption
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.stringOption
import app.morphe.patcher.util.matchSingle
import app.morphe.patcher.util.p0Register
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.morphe.patcher.util.returnEarly
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter
import dev.materialtidal.patches.shared.COMPATIBILITY_TIDAL
import dev.materialtidal.patches.shared.EXTENSION_PATH
import dev.materialtidal.patches.shared.SCROBBLE_BRIDGE_CLASS
import dev.materialtidal.patches.shared.SCROBBLE_CONFIG_CLASS

private val SCROBBLE_THRESHOLD_CHOICES = mapOf(
    "50% (Standard, recommended)" to 50,
    "75%" to 75,
    "90%" to 90,
)

@Suppress("unused")
val scrobblePatch = patch(
    name = "Last.fm & ListenBrainz scrobbling",
    description = "Built-in Last.fm and ListenBrainz scrobbling with Now Playing updates and an offline queue.",
    default = true,
) {
    category("Integrations")
    compatibleWith(COMPATIBILITY_TIDAL)

    extendWith(EXTENSION_PATH)

    val scrobbleEnabledOption by booleanOption(
        key = "scrobbleEnabled",
        default = true,
        title = "Enable scrobbling",
        description = "Track playback and submit scrobbles to enabled accounts.",
        required = true,
    )

    val scrobbleNowPlayingOption by booleanOption(
        key = "scrobbleNowPlaying",
        default = true,
        title = "Send Now Playing updates",
        description = "Update your Now Playing status when a track starts.",
        required = true,
    )

    val scrobbleThresholdOption by intOption(
        key = "scrobbleThresholdPercent",
        default = 50,
        values = SCROBBLE_THRESHOLD_CHOICES,
        title = "Scrobble threshold",
        description = "Track percentage required before scrobbling (cap 4 min; min track length 30 s).",
        required = true,
    )

    val listenBrainzUrlOption by stringOption(
        key = "listenBrainzServerUrl",
        default = "https://api.listenbrainz.org",
        title = "ListenBrainz server URL",
        description = "ListenBrainz API endpoint; can be changed to a self-hosted server.",
        required = false,
    )

    execute {
        val cleanLbUrl = listenBrainzUrlOption?.trim().takeUnless { it.isNullOrEmpty() }
            ?: "https://api.listenbrainz.org"

        mutableClassDefBy(SCROBBLE_CONFIG_CLASS).apply {
            methods.single { it.name == "isPatchInstalled" }.returnEarly(true)
            methods.single { it.name == "defaultScrobbleEnabled" }.returnEarly(scrobbleEnabledOption ?: true)
            methods.single { it.name == "defaultNowPlayingEnabled" }.returnEarly(scrobbleNowPlayingOption ?: true)
            methods.single { it.name == "defaultThresholdPercent" }.returnEarly(scrobbleThresholdOption ?: 50)
            methods.single { it.name == "defaultListenBrainzUrl" }.returnEarly(cleanLbUrl)
        }

        // 1. Resolve obfuscated audio player / queue symbols dynamically.
        val appOnCreate = ScrobbleAppOnCreateFingerprint.matchSingle().method
        val audioSingletonMethod = ScrobbleAudioPlayerSingletonFingerprint.matchSingle().method
        val broadcastClinit = ScrobbleBroadcastDispatcherClinitFingerprint.matchSingle()

        val audioPlayerClass = mutableClassDefBy("Lcom/aspiro/wamp/player/a;")
        val playerCtrlField = audioPlayerClass.fields.singleOrNull { it.name == "l" }
            ?: throw PatchException("Missing field 'l' on Lcom/aspiro/wamp/player/a;")
        val itdType = playerCtrlField.type
        val itdClass = mutableClassDefBy(itdType)
        val itdInvoke = if (AccessFlags.INTERFACE.isSet(itdClass.accessFlags)) "invoke-interface" else "invoke-virtual"

        val hpdType = itdClass.methods.singleOrNull {
            it.name == "getPlayQueue" && it.parameterTypes.isEmpty()
        }?.returnType ?: throw PatchException("Missing getPlayQueue() on $itdType")
        val hpdClass = mutableClassDefBy(hpdType)
        val hpdInvoke = if (AccessFlags.INTERFACE.isSet(hpdClass.accessFlags)) "invoke-interface" else "invoke-virtual"

        val uqdType = hpdClass.methods.singleOrNull {
            it.name == "getCurrentItem" && it.parameterTypes.isEmpty()
        }?.returnType ?: throw PatchException("Missing getCurrentItem() on $hpdType")
        val uqdClass = mutableClassDefBy(uqdType)
        val uqdInvoke = if (AccessFlags.INTERFACE.isSet(uqdClass.accessFlags)) "invoke-interface" else "invoke-virtual"

        val artistClass = mutableClassDefBy("Lcom/aspiro/wamp/model/Artist;")
        val hasArtistGetName = artistClass.methods.any {
            it.name == "getName" && it.parameterTypes.isEmpty() && it.returnType == "Ljava/lang/String;"
        }

        val albumArtistSnippet = if (hasArtistGetName) {
            """
                invoke-virtual { v1 }, Lcom/aspiro/wamp/model/MediaItem;->getArtist()Lcom/aspiro/wamp/model/Artist;
                move-result-object v2
                if-eqz v2, :mt_no_aa
                invoke-virtual { v2 }, Lcom/aspiro/wamp/model/Artist;->getName()Ljava/lang/String;
                move-result-object v2
                const/4 v3, 0x4
                aput-object v2, v0, v3
                :mt_no_aa
            """.trimIndent()
        } else {
            ""
        }

        // 2. Replace ScrobbleTidalBridge.nativeGetCurrentPlaybackState()
        val bridgeClass = mutableClassDefBy(SCROBBLE_BRIDGE_CLASS)
        replaceBridgeMethod(
            bridgeClass = bridgeClass,
            methodName = "nativeGetCurrentPlaybackState",
            smaliBody = """
                invoke-static {}, $audioSingletonMethod
                move-result-object v1
                if-nez v1, :mt_have_singleton
                const/4 v0, 0x0
                return-object v0
                :mt_have_singleton
                iget-object v1, v1, Lcom/aspiro/wamp/player/a;->l:$itdType
                if-nez v1, :mt_have_ctrl
                const/4 v0, 0x0
                return-object v0
                :mt_have_ctrl
                $itdInvoke { v1 }, $itdType->getPlayQueue()$hpdType
                move-result-object v2
                if-nez v2, :mt_have_q
                const/4 v0, 0x0
                return-object v0
                :mt_have_q
                $hpdInvoke { v2 }, $hpdType->getCurrentItem()$uqdType
                move-result-object v2
                if-nez v2, :mt_have_item
                const/4 v0, 0x0
                return-object v0
                :mt_have_item
                $uqdInvoke { v2 }, $uqdType->getMediaItem()Lcom/aspiro/wamp/model/MediaItem;
                move-result-object v2
                if-nez v2, :mt_have_media
                const/4 v0, 0x0
                return-object v0
                :mt_have_media
                const/16 v0, 0x9
                new-array v0, v0, [Ljava/lang/Object;
                move-object v4, v1
                move-object v1, v2
                invoke-virtual { v1 }, Lcom/aspiro/wamp/model/MediaItem;->getIdAsString()Ljava/lang/String;
                move-result-object v2
                const/4 v3, 0x0
                aput-object v2, v0, v3
                invoke-virtual { v1 }, Lcom/aspiro/wamp/model/MediaItem;->getDisplayTitle()Ljava/lang/String;
                move-result-object v2
                if-eqz v2, :mt_fb_title
                invoke-virtual { v2 }, Ljava/lang/String;->isEmpty()Z
                move-result v3
                if-eqz v3, :mt_put_title
                :mt_fb_title
                invoke-virtual { v1 }, Lcom/aspiro/wamp/model/MediaItem;->getTitle()Ljava/lang/String;
                move-result-object v2
                :mt_put_title
                const/4 v3, 0x1
                aput-object v2, v0, v3
                invoke-virtual { v1 }, Lcom/aspiro/wamp/model/MediaItem;->getArtistNames()Ljava/lang/String;
                move-result-object v2
                const/4 v3, 0x2
                aput-object v2, v0, v3
                invoke-virtual { v1 }, Lcom/aspiro/wamp/model/MediaItem;->getAlbum()Lcom/aspiro/wamp/model/Album;
                move-result-object v2
                if-eqz v2, :mt_no_album
                invoke-virtual { v2 }, Lcom/aspiro/wamp/model/Album;->getTitle()Ljava/lang/String;
                move-result-object v2
                const/4 v3, 0x3
                aput-object v2, v0, v3
                :mt_no_album
                $albumArtistSnippet
                invoke-virtual { v1 }, Lcom/aspiro/wamp/model/MediaItem;->getDuration()I
                move-result v2
                invoke-static { v2 }, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;
                move-result-object v2
                const/4 v3, 0x5
                aput-object v2, v0, v3
                invoke-virtual { v1 }, Lcom/aspiro/wamp/model/MediaItem;->getTrackNumber()I
                move-result v2
                invoke-static { v2 }, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;
                move-result-object v2
                const/4 v3, 0x6
                aput-object v2, v0, v3
                $itdInvoke { v4 }, $itdType->getState()Lcom/aspiro/wamp/enums/MusicServiceState;
                move-result-object v2
                sget-object v3, Lcom/aspiro/wamp/enums/MusicServiceState;->PLAYING:Lcom/aspiro/wamp/enums/MusicServiceState;
                if-ne v2, v3, :mt_not_playing
                const/4 v2, 0x1
                goto :mt_put_playing
                :mt_not_playing
                const/4 v2, 0x0
                :mt_put_playing
                invoke-static { v2 }, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;
                move-result-object v2
                const/4 v3, 0x7
                aput-object v2, v0, v3
                $itdInvoke { v4 }, $itdType->getCurrentMediaPosition()I
                move-result v2
                invoke-static { v2 }, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;
                move-result-object v2
                const/16 v3, 0x8
                aput-object v2, v0, v3
                return-object v0
            """,
            localRegs = 6,
        )

        // 3. Hook App.onCreate() right after the static App instance sput-object (before R8
        //    reuses p0 for unrelated locals, which caused VerifyError at return-void).
        val appP0 = appOnCreate.p0Register
        val sputIdx = appOnCreate.instructions.indexOfFirst { insn ->
            insn.opcode == Opcode.SPUT_OBJECT &&
                ((insn as ReferenceInstruction).reference as FieldReference).definingClass == "Lcom/aspiro/wamp/App;"
        }
        if (sputIdx < 0) {
            throw PatchException("Could not find App sput-object in App.onCreate")
        }
        appOnCreate.addInstructions(
            sputIdx + 1,
            "invoke-static/range { v$appP0 .. v$appP0 }, $SCROBBLE_BRIDGE_CLASS->onAppCreated(Landroid/app/Application;)V",
        )

        // 4. Hook playback broadcast dispatcher static (String)V method.
        val dispatcherClass = mutableClassDefBy(broadcastClinit.classDef.type)
        val dispatchMethod = dispatcherClass.methods.singleOrNull {
            AccessFlags.STATIC.isSet(it.accessFlags) &&
                it.parameterTypes.map { p -> p.toString() } == listOf("Ljava/lang/String;") &&
                it.returnType == "V"
        } ?: throw PatchException("Missing static (String)V method on ${dispatcherClass.type}")
        hookAfterStaticStringVoid(
            dispatchMethod,
            "$SCROBBLE_BRIDGE_CLASS->onBroadcastAction(Ljava/lang/String;)V",
        )
    }
}

private fun replaceBridgeMethod(
    bridgeClass: MutableClass,
    methodName: String,
    smaliBody: String,
    localRegs: Int,
) {
    val oldMethod = bridgeClass.methods.single { it.name == methodName }
    val newMethod = ImmutableMethod(
        oldMethod.definingClass,
        oldMethod.name,
        oldMethod.parameters.map { ImmutableMethodParameter(it.type, it.annotations, it.name) },
        oldMethod.returnType,
        oldMethod.accessFlags,
        oldMethod.annotations,
        oldMethod.hiddenApiRestrictions,
        MutableMethodImplementation(localRegs),
    ).toMutable()
    newMethod.addInstructionsWithLabels(0, smaliBody.trimIndent())
    bridgeClass.methods.remove(oldMethod)
    bridgeClass.methods.add(newMethod)
}

private fun hookAfterStaticStringVoid(method: MutableMethod, targetSignature: String) {
    val p0 = method.p0Register
    // Hook at index 0 before R8 can reuse p0 for other types; onBroadcastAction posts to MAIN_HANDLER.
    method.addInstructions(
        0,
        "invoke-static/range { v$p0 .. v$p0 }, $targetSignature",
    )
}
