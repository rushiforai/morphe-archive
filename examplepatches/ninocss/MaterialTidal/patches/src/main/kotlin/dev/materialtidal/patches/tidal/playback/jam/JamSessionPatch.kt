package dev.materialtidal.patches.tidal.playback.jam

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.mutableClassDefByOrNull
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.stringOption
import org.w3c.dom.Element
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.resource.resourceId
import app.morphe.patcher.util.addInstructionsAtControlFlowLabel
import app.morphe.patcher.util.matchSingle
import app.morphe.patcher.util.p0Register
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.morphe.patcher.util.returnEarly
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter
import dev.materialtidal.patches.shared.COMPATIBILITY_TIDAL
import dev.materialtidal.patches.shared.EXTENSION_PATH
import dev.materialtidal.patches.shared.JAM_BRIDGE_CLASS
import dev.materialtidal.patches.shared.JAM_CONFIG_CLASS
import dev.materialtidal.patches.shared.JAM_CONTEXT_MENU_ITEM_ADAPTER_CLASS
import dev.materialtidal.patches.shared.JAM_PLAYBACK_ADAPTER_CLASS
import dev.materialtidal.patches.shared.JAM_PLAY_QUEUE_ADAPTER_CLASS
import dev.materialtidal.patches.shared.MATERIAL_YOU_CONFIG_CLASS

@Suppress("unused")
val jamSessionPatch = patch(
    name = "Jam sessions (shared queue)",
    description = "Host or join shared listening sessions via Wi-Fi QR code, browser UI, or app-to-app relay.",
    default = true,
) {
    category("Integrations")
    compatibleWith(COMPATIBILITY_TIDAL)

    extendWith(EXTENSION_PATH)

    val hostNameOption by stringOption(
        key = "jamHostDisplayName",
        default = "",
        title = "Default Jam display name",
        description = "Name shown to guests when hosting or joining (empty uses your phone model).",
        required = false,
    )

    val allowPlaybackControlOption by booleanOption(
        key = "jamAllowGuestPlaybackControl",
        default = true,
        title = "Allow guests to control playback",
        description = "Allow guests to play, pause, skip, and seek.",
        required = true,
    )

    val allowQueueEditOption by booleanOption(
        key = "jamAllowGuestQueueEdit",
        default = true,
        title = "Allow guests to edit any queue item",
        description = "Allow guests to remove and reorder tracks in the Jam queue.",
        required = true,
    )

    val routeSwipesOption by booleanOption(
        key = "jamRouteSwipesToJam",
        default = true,
        title = "Route track swipes to Jam (when guest)",
        description = "While joined to a MaterialTidal Jam, queue swipe actions add tracks to the host queue.",
        required = true,
    )

    val relayUrlOption by stringOption(
        key = "jamRelayServerUrl",
        default = "",
        title = "Internet relay URL (optional)",
        description = "Optional wss:// relay for internet Jams; empty uses local Wi-Fi only.",
        required = false,
    )

    execute {
        // 1. Mark patch installed and apply build-time option defaults onto JamConfig.
        mutableClassDefBy(MATERIAL_YOU_CONFIG_CLASS)
            .methods.single { it.name == "isJamSessionPatchInstalled" }.returnEarly(true)
        mutableClassDefBy(JAM_CONFIG_CLASS).apply {
            methods.single { it.name == "defaultHostDisplayName" }.returnEarly(hostNameOption?.trim().orEmpty())
            methods.single { it.name == "defaultAllowGuestPlaybackControl" }.returnEarly(allowPlaybackControlOption ?: true)
            methods.single { it.name == "defaultAllowGuestQueueEdit" }.returnEarly(allowQueueEditOption ?: true)
            methods.single { it.name == "defaultRouteSwipesToJam" }.returnEarly(routeSwipesOption ?: true)
            methods.single { it.name == "defaultRelayServerUrl" }.returnEarly(relayUrlOption?.trim().orEmpty())
        }

        // 2. Match fingerprints and resolve obfuscated TIDAL runtime types dynamically.
        val appOnCreateMatch = JamAppOnCreateFingerprint.matchSingle()
        val musicDestroyMatch = JamMusicServiceOnDestroyFingerprint.matchSingle()
        val audioSingletonMatch = JamAudioPlayerSingletonFingerprint.matchSingle()
        val audioSwitchMatch = JamAudioPlayerSwitchPlaybackFingerprint.matchSingle()
        val playQueueImplMatch = JamLocalPlayQueueClassFingerprint.matchSingle()
        val itemUpdatedMatch = JamItemUpdatedNotifierFingerprint.matchSingle()
        val castCredsMatch = JamCastCredentialsHelperFingerprint.matchSingle()
        val mgrInitMatch = JamBroadcastProvidersManagerInitFingerprint.matchSingle()
        val trackMenuMatch = JamTrackContextMenuBuildFingerprint.matchSingle()
        val launcherOnCreateMatch = JamLauncherOnCreateFingerprint.matchSingle()
        val launcherOnNewIntentMatch = JamLauncherOnNewIntentFingerprint.matchSingle()
        val mainOnNewIntentMatch = JamMainOnNewIntentFingerprint.matchSingle()

        val audioSingletonMethod = audioSingletonMatch.method
        val audioPlayerClass = audioSwitchMatch.classDef
        val audioPlayerType = audioPlayerClass.type
        val itdType = audioPlayerClass.fields.single { it.name == "l" }.type
        val itdClass = mutableClassDefBy(itdType)
        val playbackStateProviderField = audioPlayerClass.fields.single { it.name == "a" }
        val progressTrackerField = audioPlayerClass.fields.single { it.name == "c" }
        val mapField = audioPlayerClass.fields.single { it.name == "d" }
        val lifecycleHolderField = audioPlayerClass.fields.single { it.name == "e" }
        val lockField = audioPlayerClass.fields.single { it.type == "Ljava/lang/Object;" }

        val playbackStateProviderClass = mutableClassDefBy(playbackStateProviderField.type)
        val notifyStateMethod = playbackStateProviderClass.methods.single {
            !it.name.startsWith("<") &&
                it.parameterTypes.map { p -> p.toString() } == listOf("Lcom/aspiro/wamp/enums/MusicServiceState;") &&
                it.returnType == "V"
        }

        val progressTrackerClass = mutableClassDefBy(progressTrackerField.type)
        val progressUpdateMethod = progressTrackerClass.methods.single {
            !it.name.startsWith("<") &&
                it.parameterTypes.map { p -> p.toString() } == listOf("I", "I") &&
                it.returnType == "V" &&
                it.instructions.none { insn -> insn.opcode == Opcode.NEW_INSTANCE }
        }
        val progressStartMethod = progressTrackerClass.methods.single {
            !it.name.startsWith("<") &&
                it.parameterTypes.map { p -> p.toString() } == listOf("I", "I") &&
                it.returnType == "V" &&
                it.instructions.any { insn -> insn.opcode == Opcode.NEW_INSTANCE }
        }
        val progressResetMethod = progressTrackerClass.methods.single {
            !it.name.startsWith("<") &&
                !AccessFlags.SYNCHRONIZED.isSet(it.accessFlags) &&
                it.parameterTypes.isEmpty() &&
                it.returnType == "V"
        }

        val hpdType = itdClass.methods.single { it.name == "getPlayQueue" }.returnType
        val hpdClass = mutableClassDefBy(hpdType)
        val hqjType = itdClass.methods.single { it.name == "getVideoPlayerController" }.returnType
        val uqdType = hpdClass.methods.single { it.name == "getCurrentItem" && it.parameterTypes.isEmpty() }.returnType
        val hpdAddFirstMethod = hpdClass.methods.single {
            it.name == "addAsFirstInActives" &&
                it.parameterTypes.map { p -> p.toString() } == listOf("Lcom/aspiro/wamp/playqueue/source/model/Source;")
        }
        val hpdAddLastMethod = hpdClass.methods.single {
            it.name == "addAsLastInActives" &&
                it.parameterTypes.map { p -> p.toString() } == listOf("Lcom/aspiro/wamp/playqueue/source/model/Source;")
        }
        val prepareMethod = hpdClass.methods.single { it.name == "prepare" && it.parameterTypes.size == 2 }
        val prepareParamsType = prepareMethod.parameterTypes[1].toString()
        val prepareParamsClass = mutableClassDefBy(prepareParamsType)
        val prepareParamsInit = prepareParamsClass.methods.single {
            it.name == "<init>" &&
                it.parameterTypes.map { p -> p.toString() } == listOf(
                    "I",
                    "Z",
                    "Lcom/aspiro/wamp/enums/ShuffleMode;",
                    "Lcom/aspiro/wamp/enums/RepeatMode;",
                    "Z",
                    "Z",
                )
        }
        val prepareStartIndexField = prepareParamsClass.fields.first { it.type == "I" }

        // LocalPlayQueue (Loz9; / Lsv9;), its backing store (Lird; / Lhpd;), event manager (Leqd; / Ldod;),
        // and concrete PlayQueueItem (Lpz9; / Ltv9;).
        val oz9Class = playQueueImplMatch.classDef
        val oz9Init = playQueueImplMatch.method
        val oz9OrderedFields = oz9Init.instructions
            .filter { it.opcode == Opcode.IPUT_OBJECT }
            .map { (it as ReferenceInstruction).reference as FieldReference }
            .take(6)
        if (oz9OrderedFields.size != 6) {
            throw PatchException("Expected 6 dependency fields in ${oz9Class.type}.<init>, found ${oz9OrderedFields.size}")
        }
        val eventMgrField = oz9OrderedFields[0]
        val eventMgrClass = mutableClassDefBy(eventMgrField.type)
        val eventMgrInvoke = if (AccessFlags.INTERFACE.isSet(eventMgrClass.accessFlags)) "invoke-interface" else "invoke-virtual"

        val bulkParamTypes = listOf(
            "Lcom/aspiro/wamp/playqueue/source/model/Source;",
            "Ljava/util/List;",
            "I",
            "Lcom/aspiro/wamp/enums/RepeatMode;",
            "Z",
        )
        val backingStoreField = oz9Class.fields.firstNotNullOfOrNull { f ->
            val cls = mutableClassDefByOrNull(f.type) ?: return@firstNotNullOfOrNull null
            if (cls.methods.any { m -> m.parameterTypes.map { it.toString() } == bulkParamTypes && m.returnType == "V" }) f else null
        } ?: throw PatchException("Could not resolve backing store field in ${oz9Class.type}")
        val backingStoreClass = mutableClassDefBy(backingStoreField.type)
        val bulkSetMethod = backingStoreClass.methods.single { m ->
            m.parameterTypes.map { it.toString() } == bulkParamTypes && m.returnType == "V"
        }

        val evInitFromCalls = oz9Class.methods.single { it.name == "initFrom" }.instructions
            .mapNotNull { (it as? ReferenceInstruction)?.reference as? MethodReference }
            .filter { it.definingClass == eventMgrClass.type }
        val evQueueChanged = evInitFromCalls.singleOrNull { it.parameterTypes.isEmpty() && it.returnType == "V" }
            ?: throw PatchException("Could not resolve queue-changed notifier in ${oz9Class.type}.initFrom")
        val evActiveChanged = oz9Class.methods.single { it.name == "addAsLastInActives" }.instructions
            .mapNotNull { (it as? ReferenceInstruction)?.reference as? MethodReference }
            .firstOrNull {
                it.definingClass == eventMgrClass.type &&
                    it.parameterTypes.isEmpty() &&
                    it.returnType == "V" &&
                    it.name != evQueueChanged.name
            } ?: throw PatchException("Could not resolve active-changed notifier in ${oz9Class.type}.addAsLastInActives")
        val evRepeatChanged = eventMgrClass.methods.single {
            it.parameterTypes.map { p -> p.toString() } == listOf("Lcom/aspiro/wamp/enums/RepeatMode;") &&
                it.returnType == "V"
        }
        val evShuffleChanged = oz9Class.methods.single { it.name == "toggleShuffle" }.instructions
            .mapNotNull { (it as? ReferenceInstruction)?.reference as? MethodReference }
            .singleOrNull {
                it.definingClass == eventMgrClass.type &&
                    it.parameterTypes.map { p -> p.toString() } == listOf("Z") &&
                    it.returnType == "V"
            } ?: throw PatchException("Could not resolve shuffle-changed notifier in ${oz9Class.type}.toggleShuffle")

        val pqItemInitParams = listOf(
            "Ljava/lang/String;",
            "Lcom/aspiro/wamp/model/MediaItemParent;",
            "Z",
            "Lcom/aspiro/wamp/playqueue/source/model/Source;",
            "I",
        )
        val pqItemImplClass = classDefByOrNull { cls ->
            cls.interfaces.contains(uqdType) &&
                cls.methods.any { m -> m.name == "<init>" && m.parameterTypes.map { it.toString() } == pqItemInitParams }
        } ?: throw PatchException("Could not resolve concrete PlayQueueItem implementing $uqdType")
        val pqItemImplInit = pqItemImplClass.methods.single {
            it.name == "<init>" && it.parameterTypes.map { p -> p.toString() } == pqItemInitParams
        }

        val itemUpdatedMethod = itemUpdatedMatch.method

        val itdInvoke = if (AccessFlags.INTERFACE.isSet(itdClass.accessFlags)) "invoke-interface" else "invoke-virtual"
        val hpdInvoke = if (AccessFlags.INTERFACE.isSet(hpdClass.accessFlags)) "invoke-interface" else "invoke-virtual"
        val uqdClass = mutableClassDefBy(uqdType)
        val uqdInvoke = if (AccessFlags.INTERFACE.isSet(uqdClass.accessFlags)) "invoke-interface" else "invoke-virtual"

        // Credentials & CountryCode via DI graph (same robust pattern as LinnDsmPlaybackPatch).
        val ha2Class = mgrInitMatch.classDef
        val hbaType = mgrInitMatch.method.instructions
            .filter { it.opcode == Opcode.CHECK_CAST }
            .map { ((it as ReferenceInstruction).reference as TypeReference).type }
            .firstOrNull { it != ha2Class.type }
            ?: throw PatchException("Could not resolve DI component type in ${ha2Class.type}")
        val hbaClass = mutableClassDefBy(hbaType)

        val castCredsMethod = castCredsMatch.method
        val hh4Type = castCredsMethod.parameterTypes[0].toString()
        val s81Type = castCredsMethod.returnType
        val s81UnwrapMethod = mutableClassDefBy(s81Type).methods.single {
            !AccessFlags.STATIC.isSet(it.accessFlags) &&
                !it.name.startsWith("<") &&
                it.parameterTypes.isEmpty() &&
                it.returnType == "Ljava/lang/Object;"
        }
        val hbaGetCredsMethod = hbaClass.methods.single {
            it.parameterTypes.isEmpty() && it.returnType == hh4Type
        }
        val hbaGetUserMgrMethod = hbaClass.methods.firstOrNull { m ->
            m.parameterTypes.isEmpty() &&
                m.returnType.startsWith("L") &&
                mutableClassDefByOrNull(m.returnType)?.methods?.any { it.name == "getSessionFromToken" } == true
        } ?: throw PatchException("Could not resolve UserManager getter in $hbaType")
        val tfjGetSessionMethod = mutableClassDefBy(hbaGetUserMgrMethod.returnType).methods.single {
            it.parameterTypes.isEmpty() && it.returnType == "Lcom/tidal/android/user/session/data/Session;"
        }
        val appGetDiMethod = mutableClassDefBy("Lcom/aspiro/wamp/App;").methods.singleOrNull { m ->
            m.parameterTypes.isEmpty() &&
                m.implementation?.instructions?.any { insn ->
                    ((insn as? ReferenceInstruction)?.reference as? StringReference)?.string == "applicationComponent"
                } == true
        } ?: throw PatchException("Could not resolve App.applicationComponent getter for Jam auth")

        // Context menu item base class (Lgs3;) & String wrapper subclass.
        val trackMenuBuildMethod = trackMenuMatch.method
        val gs3Type = trackMenuBuildMethod.instructions.firstNotNullOfOrNull { insn ->
            if (insn.opcode == Opcode.NEW_INSTANCE) {
                val t = ((insn as ReferenceInstruction).reference as TypeReference).type
                val sup = mutableClassDefByOrNull(t)?.superclass
                if (sup != null && sup != "Ljava/lang/Object;") sup else null
            } else {
                null
            }
        } ?: throw PatchException("Could not resolve ContextMenuItem base class in ${trackMenuMatch.classDef.type}")
        val gs3Class = mutableClassDefBy(gs3Type)
        val gs3Init = gs3Class.methods.single { it.name == "<init>" && it.parameterTypes.size == 8 }
        val gs3TextWrapperType = gs3Init.parameterTypes[0].toString()
        val gs3StringWrapperClass = classDefByOrNull { cls ->
            cls.superclass == gs3TextWrapperType &&
                cls.methods.any { m ->
                    m.name == "<init>" && m.parameterTypes.map { it.toString() } == listOf("Ljava/lang/String;")
                }
        } ?: throw PatchException("Could not resolve String title wrapper subclass of $gs3TextWrapperType")
        val gs3StringWrapperInit = gs3StringWrapperClass.methods.single {
            it.name == "<init>" && it.parameterTypes.map { p -> p.toString() } == listOf("Ljava/lang/String;")
        }
        val gs3OnClickMethod = gs3Class.methods.single {
            it.parameterTypes.map { p -> p.toString() } == listOf("Landroidx/fragment/app/FragmentActivity;") &&
                it.returnType == "V"
        }

        val drawableBroadcast = resourceId(ResourceType.DRAWABLE, "ic_broadcast_audio")
        val colorDefaultMenu = resourceId(ResourceType.COLOR, "context_menu_default_color")

        // 3. Wire JamContextMenuItemAdapter superclass (Lgs3;), constructor, and onClick forwarder.
        mutableClassDefBy(JAM_CONTEXT_MENU_ITEM_ADAPTER_CLASS).apply {
            setSuperClass(gs3Type)
            val oldInit = methods.single { it.name == "<init>" }
            val newInit = ImmutableMethod(
                type,
                "<init>",
                oldInit.parameters.map { ImmutableMethodParameter(it.type, it.annotations, it.name) },
                "V",
                oldInit.accessFlags,
                oldInit.annotations,
                oldInit.hiddenApiRestrictions,
                MutableMethodImplementation(12),
            ).toMutable()
            // p0=this, p1=titleWrapper, p2=icon, p3=analyticsId, p4=contentMeta, p5=arg5, p6=color, p7=arg7, p8=flags, p9=trackObj, p10=mode
            newInit.addInstructions(
                0,
                """
                    check-cast p1, $gs3TextWrapperType
                    check-cast p4, Lcom/aspiro/wamp/eventtracking/model/ContentMetadata;
                    invoke-direct/range { p0 .. p8 }, $gs3Init
                    iput-object p9, p0, $type->trackObj:Ljava/lang/Object;
                    iput p10, p0, $type->mode:I
                    return-void
                """.trimIndent(),
            )
            methods.remove(oldInit)
            methods.add(newInit)

            addForwardingMethod(
                name = gs3OnClickMethod.name,
                params = listOf("Landroidx/fragment/app/FragmentActivity;"),
                returnType = "V",
                implName = "onClickedImpl",
                implParams = listOf("Ljava/lang/Object;"),
            )
        }

        // 3b. Idempotently inject AudioPlayer.switchToExternalPlayback so Jam works with or without Linn patch.
        injectJamAudioPlayerSwitchMethod(
            audioPlayerClass = audioPlayerClass,
            itdType = itdType,
            lifecycleHolderField = lifecycleHolderField,
            progressTrackerField = progressTrackerField,
            progressResetMethod = progressResetMethod,
        )

        // 3c. Wire JamGuestPlaybackAdapter to implement Playback (Litd; / Lird;).
        mutableClassDefBy(JAM_PLAYBACK_ADAPTER_CLASS).apply {
            addInterface(itdType)
            addTypedForwardingMethod("getPlayQueue", emptyList(), hpdType, "getPlayQueueImpl", emptyList(), "Ljava/lang/Object;")
            addTypedForwardingMethod("getState", emptyList(), "Lcom/aspiro/wamp/enums/MusicServiceState;", "getStateImpl", emptyList(), "Ljava/lang/Object;")
            addTypedForwardingMethod("getVideoPlayerController", emptyList(), hqjType, "getVideoPlayerControllerImpl", emptyList(), "Ljava/lang/Object;")
            addTypedForwardingMethod("getVolumeProvider", emptyList(), "Landroidx/media/VolumeProviderCompat;", "getVolumeProviderImpl", emptyList(), "Ljava/lang/Object;")
            addTypedForwardingMethod("onActionStop", listOf("Lcom/aspiro/wamp/player/PlaybackEndReason;"), "V", "onActionStopImpl", listOf("Ljava/lang/Object;"), "V")
            addTypedForwardingMethod("onActivated", listOf("I", itdType), "V", "onActivatedImpl", listOf("I", "Ljava/lang/Object;"), "V")
        }

        // 3d. Wire JamGuestPlayQueueAdapter to implement PlayQueue (Lhpd; / Lfnd;).
        mutableClassDefBy(JAM_PLAY_QUEUE_ADAPTER_CLASS).apply {
            addInterface(hpdType)
            val pqAdapterClass = this
            val delegateFieldRef = "$JAM_PLAY_QUEUE_ADAPTER_CLASS->delegateQueue:Ljava/lang/Object;"
            val intercepted = mapOf<Pair<String, Int>, Pair<String, List<String>>>(
                ("addAsLastInActives" to 1) to ("addAsLastInActivesImpl" to listOf("Ljava/lang/Object;")),
                ("addAsFirstInActives" to 1) to ("addAsFirstInActivesImpl" to listOf("Ljava/lang/Object;")),
                ("append" to 1) to ("appendImpl" to listOf("Ljava/util/List;")),
                ("prepare" to 2) to ("prepareImpl" to listOf("Ljava/lang/Object;", "Ljava/lang/Object;")),
                ("removeIfNotCurrent" to 1) to ("removeIfNotCurrentImpl" to listOf("I")),
                ("removeByIdIfNotCurrent" to 1) to ("removeByIdIfNotCurrentImpl" to listOf("Ljava/lang/String;")),
                ("reorder" to 2) to ("reorderImpl" to listOf("Ljava/util/List;", "I")),
                ("toggleShuffle" to 0) to ("toggleShuffleImpl" to emptyList()),
                ("cycleRepeat" to 0) to ("cycleRepeatImpl" to emptyList()),
                ("setRepeatMode" to 1) to ("setRepeatModeImpl" to listOf("Ljava/lang/Object;")),
                ("hasNext" to 0) to ("hasNextImpl" to emptyList()),
                ("hasPrevious" to 0) to ("hasPreviousImpl" to emptyList()),
                ("canSeekBackOrForward" to 0) to ("canSeekBackOrForwardImpl" to emptyList()),
                ("canSkipToPreviousOrRewind" to 0) to ("canSkipToPreviousOrRewindImpl" to emptyList()),
                ("isShuffleSupported" to 0) to ("isShuffleSupportedImpl" to emptyList()),
                ("isMixesSupported" to 0) to ("isMixesSupportedImpl" to emptyList()),
                ("goTo" to 1) to ("goToImpl" to listOf("I")),
                ("goTo" to 2) to ("goToImpl" to listOf("I", "Z")),
                ("clear" to 1) to ("clearImpl" to listOf("Z")),
                ("clearActives" to 0) to ("clearActivesImpl" to emptyList()),
                ("clearAllExceptCurrentItem" to 0) to ("clearAllExceptCurrentItemImpl" to emptyList()),
                ("initFrom" to 2) to ("initFromImpl" to listOf("Ljava/lang/Object;", "I")),
                ("filter" to 1) to ("filterImpl" to listOf("Ljava/lang/Object;")),
                ("filter" to 3) to ("filterImpl" to listOf("Ljava/util/List;", "Ljava/lang/Object;", "Ljava/lang/Object;")),
                ("filterForOffline" to 0) to ("filterForOfflineImpl" to emptyList()),
                ("logToCrashlytics" to 4) to ("logToCrashlyticsImpl" to listOf("Ljava/lang/Object;", "Ljava/lang/String;", "Ljava/lang/String;", "Ljava/lang/Object;")),
                ("updateItemProgress" to 1) to ("updateItemProgressImpl" to listOf("Ljava/lang/Object;")),
                ("startAutoPlay" to 0) to ("startAutoPlayImpl" to emptyList()),
            )
            val hpdAbstractMethods = hpdClass.methods.filter { !AccessFlags.STATIC.isSet(it.accessFlags) && !it.name.startsWith("<") }
            for (m in hpdAbstractMethods) {
                val params = m.parameterTypes.map { it.toString() }
                val ret = m.returnType
                val key = m.name to params.size
                val mapped = intercepted[key]
                if (mapped != null) {
                    val (implName, implParams) = mapped
                    val implMethod = pqAdapterClass.methods.firstOrNull {
                        it.name == implName && it.parameterTypes.map { p -> p.toString() } == implParams
                    } ?: throw PatchException("Missing JamGuestPlayQueueAdapter.$implName$implParams for ${hpdClass.type}.${m.name}")
                    pqAdapterClass.addTypedForwardingMethod(
                        name = m.name,
                        params = params,
                        returnType = ret,
                        implName = implName,
                        implParams = implParams,
                        implReturnType = implMethod.returnType,
                    )
                } else {
                    pqAdapterClass.addDelegatePassthroughMethod(
                        name = m.name,
                        params = params,
                        returnType = ret,
                        delegateFieldRef = delegateFieldRef,
                        delegateType = hpdType,
                        delegateInvoke = hpdInvoke,
                    )
                }
            }
        }

        // 4. Populate JamTidalBridge native* stub bodies.
        val bridgeClass = mutableClassDefBy(JAM_BRIDGE_CLASS)

        replaceBridgeMethod(
            bridgeClass,
            "nativeParseAudioMode",
            """
                if-nez p0, :non_null
                const/4 v0, 0x0
                return-object v0
                :non_null
                invoke-static { p0 }, Lcom/tidal/android/playback/audiomode/AudioMode;->getOrNull(Ljava/lang/String;)Lcom/tidal/android/playback/audiomode/AudioMode;
                move-result-object v0
                return-object v0
            """,
            localRegs = 2,
        )

        replaceBridgeMethod(
            bridgeClass,
            "nativeParseMediaMetadataTag",
            """
                if-nez p0, :non_null
                const/4 v0, 0x0
                return-object v0
                :non_null
                invoke-static { p0 }, Lcom/tidal/android/playback/mediametadata/MediaMetadata${'$'}Tag;->getOrNull(Ljava/lang/String;)Lcom/tidal/android/playback/mediametadata/MediaMetadata${'$'}Tag;
                move-result-object v0
                return-object v0
            """,
            localRegs = 2,
        )

        replaceBridgeMethod(
            bridgeClass,
            "nativeGetAppContext",
            """
                invoke-static {}, Lcom/aspiro/wamp/App${'$'}a;->a()Lcom/aspiro/wamp/App;
                move-result-object v0
                return-object v0
            """,
        )

        replaceBridgeMethod(
            bridgeClass,
            "nativeGetAuthTokens",
            """
                const/4 v0, 0x2
                new-array v0, v0, [Ljava/lang/String;
                invoke-static {}, Lcom/aspiro/wamp/App${'$'}a;->a()Lcom/aspiro/wamp/App;
                move-result-object v1
                invoke-virtual { v1 }, $appGetDiMethod
                move-result-object v1
                check-cast v1, $hbaType
                invoke-virtual { v1 }, $hbaGetCredsMethod
                move-result-object v1
                invoke-static { v1 }, $castCredsMethod
                move-result-object v1
                if-eqz v1, :no_creds
                invoke-virtual { v1 }, $s81UnwrapMethod
                move-result-object v1
                check-cast v1, Lcom/tidal/sdk/auth/model/Credentials;
                if-eqz v1, :no_creds
                iget-object v2, v1, Lcom/tidal/sdk/auth/model/Credentials;->g:Ljava/lang/String;
                const/4 v3, 0x0
                aput-object v2, v0, v3
                iget-object v2, v1, Lcom/tidal/sdk/auth/model/Credentials;->a:Ljava/lang/String;
                const/4 v3, 0x1
                aput-object v2, v0, v3
                :no_creds
                return-object v0
            """,
        )

        replaceBridgeMethod(
            bridgeClass,
            "nativeGetCountryCode",
            """
                invoke-static {}, Lcom/aspiro/wamp/App${'$'}a;->a()Lcom/aspiro/wamp/App;
                move-result-object v0
                invoke-virtual { v0 }, $appGetDiMethod
                move-result-object v0
                check-cast v0, $hbaType
                invoke-virtual { v0 }, $hbaGetUserMgrMethod
                move-result-object v0
                if-eqz v0, :no_session
                invoke-interface { v0 }, $tfjGetSessionMethod
                move-result-object v0
                if-eqz v0, :no_session
                invoke-virtual { v0 }, Lcom/tidal/android/user/session/data/Session;->getCountryCode()Ljava/lang/String;
                move-result-object v0
                return-object v0
                :no_session
                const/4 v0, 0x0
                return-object v0
            """,
        )

        replaceBridgeMethod(
            bridgeClass,
            "nativeGetUserId",
            """
                invoke-static {}, Lcom/aspiro/wamp/App${'$'}a;->a()Lcom/aspiro/wamp/App;
                move-result-object v0
                invoke-virtual { v0 }, $appGetDiMethod
                move-result-object v0
                check-cast v0, $hbaType
                invoke-virtual { v0 }, $hbaGetUserMgrMethod
                move-result-object v0
                if-eqz v0, :no_session
                invoke-interface { v0 }, $tfjGetSessionMethod
                move-result-object v0
                if-eqz v0, :no_session
                invoke-virtual { v0 }, Lcom/tidal/android/user/session/data/Session;->getUserId()I
                move-result v0
                return v0
                :no_session
                const/4 v0, 0x0
                return v0
            """,
        )

        replaceBridgeMethod(
            bridgeClass,
            "nativeGetAudioPlayerLock",
            """
                invoke-static {}, $audioSingletonMethod
                move-result-object v0
                iget-object v0, v0, $lockField
                return-object v0
            """,
        )

        replaceBridgeMethod(
            bridgeClass,
            "nativePerformSwitchToJamPlayback",
            """
                check-cast p0, $itdType
                invoke-static {}, $audioSingletonMethod
                move-result-object v0
                invoke-virtual { v0, p0 }, $audioPlayerType->switchToExternalPlayback($itdType)V
                return-void
            """,
        )

        replaceBridgeMethod(
            bridgeClass,
            "nativePerformSwitchToLocalPlayback",
            """
                invoke-static {}, $audioSingletonMethod
                move-result-object v0
                sget-object v1, Lcom/aspiro/wamp/player/PlaybackType;->Local:Lcom/aspiro/wamp/player/PlaybackType;
                invoke-virtual { v0, v1 }, ${audioSwitchMatch.method}
                return-void
            """,
        )

        replaceBridgeMethod(
            bridgeClass,
            "nativeCreateLocalPlayQueue",
            """
                invoke-static {}, $audioSingletonMethod
                move-result-object v0
                iget-object v1, v0, $mapField
                sget-object v2, Lcom/aspiro/wamp/player/PlaybackType;->Local:Lcom/aspiro/wamp/player/PlaybackType;
                invoke-interface { v1, v2 }, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;
                move-result-object v1
                check-cast v1, $itdType
                if-eqz v1, :try_active
                $itdInvoke { v1 }, $itdType->getPlayQueue()$hpdType
                move-result-object v7
                goto :got_queue
                :try_active
                iget-object v7, v0, $audioPlayerType->l:$itdType
                if-eqz v7, :fail
                $itdInvoke { v7 }, $itdType->getPlayQueue()$hpdType
                move-result-object v7
                :got_queue
                instance-of v0, v7, ${oz9Class.type}
                if-eqz v0, :fail
                check-cast v7, ${oz9Class.type}
                new-instance v0, ${oz9Class.type}
                iget-object v1, v7, ${oz9OrderedFields[0]}
                iget-object v2, v7, ${oz9OrderedFields[1]}
                iget-object v3, v7, ${oz9OrderedFields[2]}
                iget-object v4, v7, ${oz9OrderedFields[3]}
                iget-object v5, v7, ${oz9OrderedFields[4]}
                iget-object v6, v7, ${oz9OrderedFields[5]}
                invoke-direct/range { v0 .. v6 }, $oz9Init
                return-object v0
                :fail
                const/4 v0, 0x0
                return-object v0
            """,
        )

        replaceBridgeMethod(
            bridgeClass,
            "nativeCreateJamSource",
            """
                move-object v2, p0
                if-nez v2, :has_title
                const-string v2, "Jam"
                :has_title
                new-instance v0, Lcom/aspiro/wamp/playqueue/source/model/ItemSource;
                const-string v1, "jam"
                sget-object v3, Lcom/aspiro/wamp/playqueue/source/model/ItemSource${'$'}NavigationType${'$'}None;->INSTANCE:Lcom/aspiro/wamp/playqueue/source/model/ItemSource${'$'}NavigationType${'$'}None;
                const/4 v4, 0x0
                invoke-direct/range { v0 .. v4 }, Lcom/aspiro/wamp/playqueue/source/model/ItemSource;-><init>(Ljava/lang/String;Ljava/lang/String;Lcom/aspiro/wamp/playqueue/source/model/ItemSource${'$'}NavigationType;Lcom/tidal/android/navigation/NavigationInfo${'$'}Node;)V
                return-object v0
            """,
            localRegs = 6,
        )

        replaceBridgeMethod(
            bridgeClass,
            "nativeCreatePlayQueueItem",
            """
                if-eqz p0, :fail
                if-eqz p1, :fail
                instance-of v0, p1, Lcom/aspiro/wamp/model/MediaItem;
                if-nez v0, :is_mi
                :fail
                const/4 v0, 0x0
                return-object v0
                :is_mi
                check-cast p1, Lcom/aspiro/wamp/model/MediaItem;
                new-instance v2, Lcom/aspiro/wamp/model/MediaItemParent;
                invoke-direct { v2, p1 }, Lcom/aspiro/wamp/model/MediaItemParent;-><init>(Lcom/aspiro/wamp/model/MediaItem;)V
                new-instance v0, ${pqItemImplClass.type}
                move-object v1, p0
                move v3, p2
                move-object v4, p3
                check-cast v4, Lcom/aspiro/wamp/playqueue/source/model/Source;
                const/4 v5, 0x0
                invoke-direct/range { v0 .. v5 }, $pqItemImplInit
                return-object v0
            """,
            localRegs = 7,
        )

        replaceBridgeMethod(
            bridgeClass,
            "nativeBulkSetLocalPlayQueue",
            """
                instance-of v0, p0, ${oz9Class.type}
                if-nez v0, :ok
                return-void
                :ok
                check-cast p0, ${oz9Class.type}
                iget-object v0, p0, $backingStoreField
                move-object v1, p1
                check-cast v1, Lcom/aspiro/wamp/playqueue/source/model/Source;
                move-object v2, p2
                move v3, p3
                if-eqz p4, :repeat_off
                invoke-static { p4 }, Lcom/aspiro/wamp/enums/RepeatMode;->valueOf(Ljava/lang/String;)Lcom/aspiro/wamp/enums/RepeatMode;
                move-result-object v4
                goto :have_repeat
                :repeat_off
                sget-object v4, Lcom/aspiro/wamp/enums/RepeatMode;->OFF:Lcom/aspiro/wamp/enums/RepeatMode;
                :have_repeat
                move v5, p5
                invoke-virtual/range { v0 .. v5 }, $bulkSetMethod
                return-void
            """,
            localRegs = 7,
        )

        replaceBridgeMethod(
            bridgeClass,
            "nativeNotifyQueueChanged",
            """
                instance-of v0, p0, ${oz9Class.type}
                if-nez v0, :ok
                return-void
                :ok
                check-cast p0, ${oz9Class.type}
                iget-object v0, p0, $eventMgrField
                if-nez v0, :has_em
                return-void
                :has_em
                $eventMgrInvoke { v0 }, $evQueueChanged
                $eventMgrInvoke { v0 }, $evActiveChanged
                if-eqz p1, :skip_rep
                invoke-static { p1 }, Lcom/aspiro/wamp/enums/RepeatMode;->valueOf(Ljava/lang/String;)Lcom/aspiro/wamp/enums/RepeatMode;
                move-result-object v1
                $eventMgrInvoke { v0, v1 }, $evRepeatChanged
                :skip_rep
                $eventMgrInvoke { v0, p2 }, $evShuffleChanged
                return-void
            """,
            localRegs = 4,
        )

        replaceBridgeMethod(
            bridgeClass,
            "nativeNotifyItemUpdated",
            """
                invoke-static {}, $itemUpdatedMethod
                return-void
            """,
        )

        replaceBridgeMethod(
            bridgeClass,
            "nativeNotifyPlaybackState",
            """
                invoke-static { p0 }, Lcom/aspiro/wamp/enums/MusicServiceState;->valueOf(Ljava/lang/String;)Lcom/aspiro/wamp/enums/MusicServiceState;
                move-result-object v0
                invoke-static {}, $audioSingletonMethod
                move-result-object v1
                iget-object v1, v1, $playbackStateProviderField
                invoke-virtual { v1, v0 }, $notifyStateMethod
                return-void
            """,
        )

        replaceBridgeMethod(
            bridgeClass,
            "nativeMapStateNameToEnum",
            """
                if-nez p0, :has_name
                sget-object v0, Lcom/aspiro/wamp/enums/MusicServiceState;->IDLE:Lcom/aspiro/wamp/enums/MusicServiceState;
                return-object v0
                :has_name
                invoke-static { p0 }, Lcom/aspiro/wamp/enums/MusicServiceState;->valueOf(Ljava/lang/String;)Lcom/aspiro/wamp/enums/MusicServiceState;
                move-result-object v0
                return-object v0
            """,
        )

        replaceBridgeMethod(
            bridgeClass,
            "nativeMapRepeatModeNameToEnum",
            """
                if-nez p0, :has_name
                sget-object v0, Lcom/aspiro/wamp/enums/RepeatMode;->OFF:Lcom/aspiro/wamp/enums/RepeatMode;
                return-object v0
                :has_name
                invoke-static { p0 }, Lcom/aspiro/wamp/enums/RepeatMode;->valueOf(Ljava/lang/String;)Lcom/aspiro/wamp/enums/RepeatMode;
                move-result-object v0
                return-object v0
            """,
        )

        replaceBridgeMethod(
            bridgeClass,
            "nativeStartProgress",
            """
                invoke-static {}, $audioSingletonMethod
                move-result-object v0
                iget-object v0, v0, $progressTrackerField
                invoke-virtual { v0, p0, p1 }, $progressStartMethod
                return-void
            """,
        )

        replaceBridgeMethod(
            bridgeClass,
            "nativeUpdateProgress",
            """
                invoke-static {}, $audioSingletonMethod
                move-result-object v0
                iget-object v0, v0, $progressTrackerField
                invoke-virtual { v0, p0, p1 }, $progressUpdateMethod
                return-void
            """,
        )

        replaceBridgeMethod(
            bridgeClass,
            "nativeResetProgress",
            """
                invoke-static {}, $audioSingletonMethod
                move-result-object v0
                iget-object v0, v0, $progressTrackerField
                invoke-virtual { v0 }, $progressResetMethod
                return-void
            """,
        )

        replaceBridgeMethod(
            bridgeClass,
            "nativeQueueGetCurrentItem",
            """
                if-nez p0, :non_null
                const/4 v0, 0x0
                return-object v0
                :non_null
                check-cast p0, $hpdType
                $hpdInvoke { p0 }, $hpdType->getCurrentItem()$uqdType
                move-result-object v0
                return-object v0
            """,
        )

        replaceBridgeMethod(
            bridgeClass,
            "nativeCreateEmptyObservable",
            """
                invoke-static {}, Lio/reactivex/Observable;->empty()Lio/reactivex/Observable;
                move-result-object v0
                return-object v0
            """,
        )

        replaceBridgeMethod(
            bridgeClass,
            "nativeExtractTracksFromSource",
            """
                new-instance v0, Ljava/util/ArrayList;
                invoke-direct { v0 }, Ljava/util/ArrayList;-><init>()V
                instance-of v1, p0, Lcom/aspiro/wamp/playqueue/source/model/Source;
                if-nez v1, :is_src
                return-object v0
                :is_src
                check-cast p0, Lcom/aspiro/wamp/playqueue/source/model/Source;
                invoke-virtual { p0 }, Lcom/aspiro/wamp/playqueue/source/model/Source;->getItems()Ljava/util/List;
                move-result-object v1
                if-nez v1, :has_list
                return-object v0
                :has_list
                invoke-interface { v1 }, Ljava/util/List;->iterator()Ljava/util/Iterator;
                move-result-object v1
                :loop
                invoke-interface { v1 }, Ljava/util/Iterator;->hasNext()Z
                move-result v2
                if-eqz v2, :done
                invoke-interface { v1 }, Ljava/util/Iterator;->next()Ljava/lang/Object;
                move-result-object v2
                instance-of v3, v2, Lcom/aspiro/wamp/model/MediaItemParent;
                if-eqz v3, :check_direct
                check-cast v2, Lcom/aspiro/wamp/model/MediaItemParent;
                invoke-virtual { v2 }, Lcom/aspiro/wamp/model/MediaItemParent;->getMediaItem()Lcom/aspiro/wamp/model/MediaItem;
                move-result-object v2
                :check_direct
                instance-of v3, v2, Lcom/aspiro/wamp/model/Track;
                if-eqz v3, :loop
                invoke-virtual { v0, v2 }, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z
                goto :loop
                :done
                return-object v0
            """,
            localRegs = 5,
        )

        replaceBridgeMethod(
            bridgeClass,
            "nativeReadPrepareStartIndex",
            """
                if-nez p0, :non_null
                const/4 v0, 0x0
                return v0
                :non_null
                check-cast p0, $prepareParamsType
                iget v0, p0, $prepareStartIndexField
                return v0
            """,
            localRegs = 2,
        )

        replaceBridgeMethod(
            bridgeClass,
            "nativeGetPlaybackSnapshot",
            """
                const/16 v0, 0x8
                new-array v0, v0, [Ljava/lang/Object;
                const-string v1, "IDLE"
                const/4 v2, 0x0
                aput-object v1, v0, v2
                invoke-static { v2 }, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;
                move-result-object v1
                const/4 v2, 0x1
                aput-object v1, v0, v2
                const/4 v2, 0x2
                aput-object v1, v0, v2
                const/4 v2, -0x1
                invoke-static { v2 }, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;
                move-result-object v1
                const/4 v2, 0x3
                aput-object v1, v0, v2
                sget-object v1, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;
                const/4 v2, 0x5
                aput-object v1, v0, v2
                const-string v1, "OFF"
                const/4 v2, 0x6
                aput-object v1, v0, v2
                const/4 v1, 0x0
                invoke-static { v1 }, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;
                move-result-object v1
                const/4 v2, 0x7
                aput-object v1, v0, v2
                invoke-static {}, $audioSingletonMethod
                move-result-object v1
                if-eqz v1, :done
                iget-object v1, v1, Lcom/aspiro/wamp/player/a;->l:$itdType
                if-eqz v1, :done
                $itdInvoke { v1 }, $itdType->getState()Lcom/aspiro/wamp/enums/MusicServiceState;
                move-result-object v2
                if-eqz v2, :skip_state
                invoke-virtual { v2 }, Lcom/aspiro/wamp/enums/MusicServiceState;->name()Ljava/lang/String;
                move-result-object v2
                const/4 v3, 0x0
                aput-object v2, v0, v3
                :skip_state
                $itdInvoke { v1 }, $itdType->getCurrentMediaPosition()I
                move-result v2
                invoke-static { v2 }, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;
                move-result-object v2
                const/4 v3, 0x1
                aput-object v2, v0, v3
                $itdInvoke { v1 }, $itdType->getCurrentMediaDuration()I
                move-result v2
                invoke-static { v2 }, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;
                move-result-object v2
                const/4 v3, 0x2
                aput-object v2, v0, v3
                $itdInvoke { v1 }, $itdType->getPlayQueue()$hpdType
                move-result-object v1
                if-eqz v1, :done
                $hpdInvoke { v1 }, $hpdType->getCurrentItemPosition()I
                move-result v2
                invoke-static { v2 }, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;
                move-result-object v2
                const/4 v3, 0x3
                aput-object v2, v0, v3
                $hpdInvoke { v1 }, $hpdType->getItems()Ljava/util/List;
                move-result-object v2
                const/4 v3, 0x4
                aput-object v2, v0, v3
                $hpdInvoke { v1 }, $hpdType->isShuffled()Z
                move-result v2
                invoke-static { v2 }, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;
                move-result-object v2
                const/4 v3, 0x5
                aput-object v2, v0, v3
                $hpdInvoke { v1 }, $hpdType->getRepeatMode()Lcom/aspiro/wamp/enums/RepeatMode;
                move-result-object v2
                if-eqz v2, :skip_rep
                invoke-virtual { v2 }, Lcom/aspiro/wamp/enums/RepeatMode;->name()Ljava/lang/String;
                move-result-object v2
                const/4 v3, 0x6
                aput-object v2, v0, v3
                :skip_rep
                const/4 v2, 0x0
                $hpdInvoke { v1 }, $hpdType->hasPrevious()Z
                move-result v3
                if-eqz v3, :no_prev
                or-int/lit8 v2, v2, 0x1
                :no_prev
                $hpdInvoke { v1 }, $hpdType->hasNext()Z
                move-result v3
                if-eqz v3, :no_next
                or-int/lit8 v2, v2, 0x2
                :no_next
                invoke-static { v2 }, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;
                move-result-object v2
                const/4 v3, 0x7
                aput-object v2, v0, v3
                :done
                return-object v0
            """,
        )

        replaceBridgeMethod(
            bridgeClass,
            "nativeExtractQueueItem",
            """
                if-nez p0, :non_null
                const/4 v0, 0x0
                return-object v0
                :non_null
                const/16 v0, 0x9
                new-array v0, v0, [Ljava/lang/String;
                check-cast p0, $uqdType
                $uqdInvoke { p0 }, $uqdType->getUid()Ljava/lang/String;
                move-result-object v1
                const/4 v2, 0x0
                aput-object v1, v0, v2
                $uqdInvoke { p0 }, $uqdType->isActive()Z
                move-result v1
                if-eqz v1, :inactive
                const-string v1, "1"
                goto :put_active
                :inactive
                const-string v1, "0"
                :put_active
                const/16 v2, 0x8
                aput-object v1, v0, v2
                $uqdInvoke { p0 }, $uqdType->getMediaItem()Lcom/aspiro/wamp/model/MediaItem;
                move-result-object v1
                if-eqz v1, :done
                invoke-virtual { v1 }, Lcom/aspiro/wamp/model/MediaItem;->getIdAsString()Ljava/lang/String;
                move-result-object v2
                const/4 v3, 0x1
                aput-object v2, v0, v3
                invoke-virtual { v1 }, Lcom/aspiro/wamp/model/MediaItem;->getDisplayTitle()Ljava/lang/String;
                move-result-object v2
                if-eqz v2, :fb_title
                invoke-virtual { v2 }, Ljava/lang/String;->isEmpty()Z
                move-result v3
                if-eqz v3, :put_title
                :fb_title
                invoke-virtual { v1 }, Lcom/aspiro/wamp/model/MediaItem;->getTitle()Ljava/lang/String;
                move-result-object v2
                :put_title
                const/4 v3, 0x2
                aput-object v2, v0, v3
                invoke-virtual { v1 }, Lcom/aspiro/wamp/model/MediaItem;->getArtistNames()Ljava/lang/String;
                move-result-object v2
                const/4 v3, 0x3
                aput-object v2, v0, v3
                invoke-virtual { v1 }, Lcom/aspiro/wamp/model/MediaItem;->getAlbum()Lcom/aspiro/wamp/model/Album;
                move-result-object v2
                if-eqz v2, :no_album
                invoke-virtual { v2 }, Lcom/aspiro/wamp/model/Album;->getTitle()Ljava/lang/String;
                move-result-object v3
                const/4 v4, 0x4
                aput-object v3, v0, v4
                invoke-virtual { v2 }, Lcom/aspiro/wamp/model/Album;->getCover()Ljava/lang/String;
                move-result-object v3
                const/4 v4, 0x5
                aput-object v3, v0, v4
                :no_album
                invoke-virtual { v1 }, Lcom/aspiro/wamp/model/MediaItem;->getDuration()I
                move-result v2
                invoke-static { v2 }, Ljava/lang/String;->valueOf(I)Ljava/lang/String;
                move-result-object v2
                const/4 v3, 0x6
                aput-object v2, v0, v3
                invoke-virtual { v1 }, Lcom/aspiro/wamp/model/MediaItem;->isExplicit()Z
                move-result v2
                if-eqz v2, :not_exp
                const-string v2, "1"
                goto :put_exp
                :not_exp
                const-string v2, "0"
                :put_exp
                const/4 v3, 0x7
                aput-object v2, v0, v3
                :done
                return-object v0
            """,
        )

        replaceBridgeMethod(
            bridgeClass,
            "nativeExtractTrackMetadata",
            """
                instance-of v0, p0, Lcom/aspiro/wamp/model/Track;
                if-nez v0, :is_track
                const/4 v0, 0x0
                return-object v0
                :is_track
                check-cast p0, Lcom/aspiro/wamp/model/Track;
                const/16 v0, 0xc
                new-array v0, v0, [Ljava/lang/String;
                invoke-virtual { p0 }, Lcom/aspiro/wamp/model/MediaItem;->getIdAsString()Ljava/lang/String;
                move-result-object v1
                const/4 v2, 0x0
                aput-object v1, v0, v2
                invoke-virtual { p0 }, Lcom/aspiro/wamp/model/MediaItem;->getTitle()Ljava/lang/String;
                move-result-object v1
                const/4 v2, 0x1
                aput-object v1, v0, v2
                invoke-virtual { p0 }, Lcom/aspiro/wamp/model/Track;->getVersion()Ljava/lang/String;
                move-result-object v1
                const/4 v2, 0x2
                aput-object v1, v0, v2
                invoke-virtual { p0 }, Lcom/aspiro/wamp/model/MediaItem;->getArtistNames()Ljava/lang/String;
                move-result-object v1
                const/4 v2, 0x3
                aput-object v1, v0, v2
                invoke-virtual { p0 }, Lcom/aspiro/wamp/model/MediaItem;->getAlbum()Lcom/aspiro/wamp/model/Album;
                move-result-object v1
                if-eqz v1, :no_album
                invoke-virtual { v1 }, Lcom/aspiro/wamp/model/Album;->getTitle()Ljava/lang/String;
                move-result-object v2
                const/4 v3, 0x4
                aput-object v2, v0, v3
                invoke-virtual { v1 }, Lcom/aspiro/wamp/model/Album;->getCover()Ljava/lang/String;
                move-result-object v2
                const/4 v3, 0x5
                aput-object v2, v0, v3
                invoke-virtual { v1 }, Lcom/aspiro/wamp/model/Album;->getId()I
                move-result v1
                invoke-static { v1 }, Ljava/lang/String;->valueOf(I)Ljava/lang/String;
                move-result-object v1
                const/16 v2, 0x8
                aput-object v1, v0, v2
                :no_album
                invoke-virtual { p0 }, Lcom/aspiro/wamp/model/MediaItem;->getDuration()I
                move-result v1
                invoke-static { v1 }, Ljava/lang/String;->valueOf(I)Ljava/lang/String;
                move-result-object v1
                const/4 v2, 0x6
                aput-object v1, v0, v2
                invoke-virtual { p0 }, Lcom/aspiro/wamp/model/MediaItem;->isExplicit()Z
                move-result v1
                if-eqz v1, :not_exp
                const-string v1, "1"
                goto :put_exp
                :not_exp
                const-string v1, "0"
                :put_exp
                const/4 v2, 0x7
                aput-object v1, v0, v2
                invoke-virtual { p0 }, Lcom/aspiro/wamp/model/MediaItem;->getArtist()Lcom/aspiro/wamp/model/Artist;
                move-result-object v1
                if-eqz v1, :no_artist
                invoke-virtual { v1 }, Lcom/aspiro/wamp/model/Artist;->getId()I
                move-result v1
                invoke-static { v1 }, Ljava/lang/String;->valueOf(I)Ljava/lang/String;
                move-result-object v1
                const/16 v2, 0x9
                aput-object v1, v0, v2
                :no_artist
                invoke-virtual { p0 }, Lcom/aspiro/wamp/model/MediaItem;->getTrackNumber()I
                move-result v1
                invoke-static { v1 }, Ljava/lang/String;->valueOf(I)Ljava/lang/String;
                move-result-object v1
                const/16 v2, 0xa
                aput-object v1, v0, v2
                invoke-virtual { p0 }, Lcom/aspiro/wamp/model/MediaItem;->getVolumeNumber()I
                move-result v1
                invoke-static { v1 }, Ljava/lang/String;->valueOf(I)Ljava/lang/String;
                move-result-object v1
                const/16 v2, 0xb
                aput-object v1, v0, v2
                return-object v0
            """,
        )

        replaceBridgeMethod(
            bridgeClass,
            "nativeBuildTrack",
            """
                new-instance v0, Lcom/aspiro/wamp/model/Track;
                invoke-direct { v0 }, Lcom/aspiro/wamp/model/Track;-><init>()V

                const/4 v1, 0x0
                aget v2, p1, v1
                invoke-virtual { v0, v2 }, Lcom/aspiro/wamp/model/MediaItem;->setId(I)V
                aget-object v2, p0, v1
                invoke-virtual { v0, v2 }, Lcom/aspiro/wamp/model/MediaItem;->setTitle(Ljava/lang/String;)V

                const/4 v1, 0x1
                aget v2, p1, v1
                invoke-virtual { v0, v2 }, Lcom/aspiro/wamp/model/MediaItem;->setDuration(I)V
                aget-object v2, p0, v1
                if-eqz v2, :skip_ver
                invoke-virtual { v2 }, Ljava/lang/String;->isEmpty()Z
                move-result v3
                if-nez v3, :skip_ver
                invoke-virtual { v0, v2 }, Lcom/aspiro/wamp/model/Track;->setVersion(Ljava/lang/String;)V
                :skip_ver

                const/4 v1, 0x2
                aget v2, p1, v1
                invoke-virtual { v0, v2 }, Lcom/aspiro/wamp/model/MediaItem;->setTrackNumber(I)V
                const/4 v1, 0x3
                aget v2, p1, v1
                invoke-virtual { v0, v2 }, Lcom/aspiro/wamp/model/MediaItem;->setVolumeNumber(I)V

                invoke-virtual { v0, p2 }, Lcom/aspiro/wamp/model/MediaItem;->setExplicit(Z)V
                const/4 v1, 0x1
                invoke-virtual { v0, v1 }, Lcom/aspiro/wamp/model/MediaItem;->setStreamReady(Z)V
                invoke-virtual { v0, v1 }, Lcom/aspiro/wamp/model/MediaItem;->setAllowStreaming(Z)V

                new-instance v2, Lcom/aspiro/wamp/model/Artist;
                invoke-direct { v2 }, Lcom/aspiro/wamp/model/Artist;-><init>()V
                const/4 v3, 0x5
                aget v3, p1, v3
                invoke-virtual { v2, v3 }, Lcom/aspiro/wamp/model/Artist;->setId(I)V
                const/4 v3, 0x4
                aget-object v3, p0, v3
                invoke-virtual { v2, v3 }, Lcom/aspiro/wamp/model/Artist;->setName(Ljava/lang/String;)V
                const-string v3, "MAIN"
                invoke-virtual { v2, v3 }, Lcom/aspiro/wamp/model/Artist;->setType(Ljava/lang/String;)V
                invoke-virtual { v0, v2 }, Lcom/aspiro/wamp/model/MediaItem;->setArtist(Lcom/aspiro/wamp/model/Artist;)V
                invoke-static { v2 }, Ljava/util/Collections;->singletonList(Ljava/lang/Object;)Ljava/util/List;
                move-result-object v3
                invoke-virtual { v0, v3 }, Lcom/aspiro/wamp/model/MediaItem;->setArtists(Ljava/util/List;)V

                new-instance v3, Lcom/aspiro/wamp/model/Album;
                invoke-direct { v3 }, Lcom/aspiro/wamp/model/Album;-><init>()V
                const/4 v4, 0x4
                aget v4, p1, v4
                invoke-virtual { v3, v4 }, Lcom/aspiro/wamp/model/Album;->setId(I)V
                const/4 v4, 0x2
                aget-object v4, p0, v4
                invoke-virtual { v3, v4 }, Lcom/aspiro/wamp/model/Album;->setTitle(Ljava/lang/String;)V
                const/4 v4, 0x3
                aget-object v4, p0, v4
                invoke-virtual { v3, v4 }, Lcom/aspiro/wamp/model/Album;->setCover(Ljava/lang/String;)V
                invoke-static { v2 }, Ljava/util/Collections;->singletonList(Ljava/lang/Object;)Ljava/util/List;
                move-result-object v4
                invoke-virtual { v3, v4 }, Lcom/aspiro/wamp/model/Album;->setArtists(Ljava/util/List;)V
                invoke-virtual { v3, v1 }, Lcom/aspiro/wamp/model/Album;->setStreamReady(Z)V
                invoke-virtual { v3, v1 }, Lcom/aspiro/wamp/model/Album;->setAllowStreaming(Z)V
                invoke-virtual { v0, v3 }, Lcom/aspiro/wamp/model/MediaItem;->setAlbum(Lcom/aspiro/wamp/model/Album;)V

                if-eqz p3, :skip_modes
                invoke-interface { p3 }, Ljava/util/List;->isEmpty()Z
                move-result v4
                if-nez v4, :skip_modes
                invoke-virtual { v0, p3 }, Lcom/aspiro/wamp/model/Track;->setAudioModes(Ljava/util/List;)V
                :skip_modes

                if-eqz p4, :skip_tags
                invoke-interface { p4 }, Ljava/util/List;->isEmpty()Z
                move-result v4
                if-nez v4, :skip_tags
                new-instance v4, Lcom/tidal/android/playback/mediametadata/MediaMetadata;
                invoke-direct { v4, p4 }, Lcom/tidal/android/playback/mediametadata/MediaMetadata;-><init>(Ljava/util/List;)V
                invoke-virtual { v0, v4 }, Lcom/aspiro/wamp/model/Track;->setMediaMetadata(Lcom/tidal/android/playback/mediametadata/MediaMetadata;)V
                :skip_tags

                return-object v0
            """,
            localRegs = 7,
        )

        val addLastResultSmali = if (hpdAddLastMethod.returnType == "Z") {
            """
                $hpdInvoke { v0, v2 }, $hpdAddLastMethod
                move-result v0
                return v0
            """.trimIndent()
        } else {
            """
                $hpdInvoke { v0, v2 }, $hpdAddLastMethod
                const/4 v0, 0x1
                return v0
            """.trimIndent()
        }

        replaceBridgeMethod(
            bridgeClass,
            "nativeEnqueueTrack",
            """
                instance-of v0, p0, Lcom/aspiro/wamp/model/Track;
                if-nez v0, :ok_track
                const/4 v0, 0x0
                return v0
                :ok_track
                check-cast p0, Lcom/aspiro/wamp/model/Track;
                invoke-static {}, $audioSingletonMethod
                move-result-object v0
                if-eqz v0, :fail
                iget-object v0, v0, Lcom/aspiro/wamp/player/a;->l:$itdType
                if-eqz v0, :fail
                $itdInvoke { v0 }, $itdType->getPlayQueue()$hpdType
                move-result-object v0
                if-eqz v0, :fail

                invoke-virtual { p0 }, Lcom/aspiro/wamp/model/MediaItem;->getId()I
                move-result v1
                invoke-static { v1 }, Ljava/lang/String;->valueOf(I)Ljava/lang/String;
                move-result-object v3
                invoke-virtual { p0 }, Lcom/aspiro/wamp/model/Track;->getDisplayTitle()Ljava/lang/String;
                move-result-object v4
                if-nez v4, :has_title
                const-string v4, ""
                :has_title
                new-instance v2, Lcom/aspiro/wamp/playqueue/source/model/ItemSource;
                sget-object v5, Lcom/aspiro/wamp/playqueue/source/model/ItemSource${'$'}NavigationType${'$'}None;->INSTANCE:Lcom/aspiro/wamp/playqueue/source/model/ItemSource${'$'}NavigationType${'$'}None;
                const/4 v6, 0x0
                invoke-direct/range { v2 .. v6 }, Lcom/aspiro/wamp/playqueue/source/model/ItemSource;-><init>(Ljava/lang/String;Ljava/lang/String;Lcom/aspiro/wamp/playqueue/source/model/ItemSource${'$'}NavigationType;Lcom/tidal/android/navigation/NavigationInfo${'$'}Node;)V
                invoke-virtual { v2, p0 }, Lcom/aspiro/wamp/playqueue/source/model/Source;->addSourceItem(Lcom/aspiro/wamp/model/MediaItem;)V

                $hpdInvoke { v0 }, $hpdType->getItems()Ljava/util/List;
                move-result-object v1
                if-eqz v1, :prepare_empty
                invoke-interface { v1 }, Ljava/util/List;->isEmpty()Z
                move-result v1
                if-nez v1, :prepare_empty
                if-eqz p1, :add_last
                $hpdInvoke { v0, v2 }, $hpdAddFirstMethod
                const/4 v0, 0x1
                return v0
                :add_last
                $addLastResultSmali

                :prepare_empty
                new-instance v1, $prepareParamsType
                move-object v9, v2
                const/4 v2, 0x0
                const/4 v3, 0x0
                sget-object v4, Lcom/aspiro/wamp/enums/ShuffleMode;->KEEP_CURRENT_STATE:Lcom/aspiro/wamp/enums/ShuffleMode;
                sget-object v5, Lcom/aspiro/wamp/enums/RepeatMode;->OFF:Lcom/aspiro/wamp/enums/RepeatMode;
                const/4 v6, 0x0
                const/4 v7, 0x1
                move-object v8, v1
                invoke-direct/range { v1 .. v7 }, $prepareParamsInit
                $hpdInvoke { v0, v9, v8 }, $prepareMethod
                const/4 v0, 0x1
                return v0

                :fail
                const/4 v0, 0x0
                return v0
            """,
            localRegs = 10,
        )

        replaceBridgeMethod(
            bridgeClass,
            "nativeEnqueueTracks",
            """
                if-eqz p0, :fail
                invoke-interface { p0 }, Ljava/util/List;->isEmpty()Z
                move-result v0
                if-eqz v0, :non_empty
                :fail
                const/4 v0, 0x0
                return v0
                :non_empty
                invoke-static {}, $audioSingletonMethod
                move-result-object v0
                if-eqz v0, :fail
                iget-object v0, v0, Lcom/aspiro/wamp/player/a;->l:$itdType
                if-eqz v0, :fail
                $itdInvoke { v0 }, $itdType->getPlayQueue()$hpdType
                move-result-object v0
                if-eqz v0, :fail

                new-instance v2, Lcom/aspiro/wamp/playqueue/source/model/ItemSource;
                const-string v3, "jam_batch"
                const-string v4, "Jam"
                sget-object v5, Lcom/aspiro/wamp/playqueue/source/model/ItemSource${'$'}NavigationType${'$'}None;->INSTANCE:Lcom/aspiro/wamp/playqueue/source/model/ItemSource${'$'}NavigationType${'$'}None;
                const/4 v6, 0x0
                invoke-direct/range { v2 .. v6 }, Lcom/aspiro/wamp/playqueue/source/model/ItemSource;-><init>(Ljava/lang/String;Ljava/lang/String;Lcom/aspiro/wamp/playqueue/source/model/ItemSource${'$'}NavigationType;Lcom/tidal/android/navigation/NavigationInfo${'$'}Node;)V
                const/4 v3, 0x0
                invoke-interface { p0 }, Ljava/util/List;->iterator()Ljava/util/Iterator;
                move-result-object v4
                :loop
                invoke-interface { v4 }, Ljava/util/Iterator;->hasNext()Z
                move-result v5
                if-eqz v5, :after_loop
                invoke-interface { v4 }, Ljava/util/Iterator;->next()Ljava/lang/Object;
                move-result-object v5
                instance-of v6, v5, Lcom/aspiro/wamp/model/Track;
                if-eqz v6, :loop
                check-cast v5, Lcom/aspiro/wamp/model/MediaItem;
                invoke-virtual { v2, v5 }, Lcom/aspiro/wamp/playqueue/source/model/Source;->addSourceItem(Lcom/aspiro/wamp/model/MediaItem;)V
                add-int/lit8 v3, v3, 0x1
                goto :loop
                :after_loop
                if-nez v3, :has_items
                const/4 v0, 0x0
                return v0
                :has_items
                $hpdInvoke { v0 }, $hpdType->getItems()Ljava/util/List;
                move-result-object v1
                if-eqz v1, :prepare_empty
                invoke-interface { v1 }, Ljava/util/List;->isEmpty()Z
                move-result v1
                if-nez v1, :prepare_empty
                if-eqz p1, :add_last
                $hpdInvoke { v0, v2 }, $hpdAddFirstMethod
                const/4 v0, 0x1
                return v0
                :add_last
                $addLastResultSmali

                :prepare_empty
                new-instance v1, $prepareParamsType
                move-object v9, v2
                const/4 v2, 0x0
                const/4 v3, 0x0
                sget-object v4, Lcom/aspiro/wamp/enums/ShuffleMode;->KEEP_CURRENT_STATE:Lcom/aspiro/wamp/enums/ShuffleMode;
                sget-object v5, Lcom/aspiro/wamp/enums/RepeatMode;->OFF:Lcom/aspiro/wamp/enums/RepeatMode;
                const/4 v6, 0x0
                const/4 v7, 0x1
                move-object v8, v1
                invoke-direct/range { v1 .. v7 }, $prepareParamsInit
                $hpdInvoke { v0, v9, v8 }, $prepareMethod
                const/4 v0, 0x1
                return v0
            """,
            localRegs = 10,
        )

        replaceBridgeMethod(
            bridgeClass,
            "nativeReorderQueue",
            """
                if-nez p0, :non_null
                const/4 v0, 0x0
                return v0
                :non_null
                invoke-static {}, $audioSingletonMethod
                move-result-object v0
                if-eqz v0, :fail
                iget-object v0, v0, Lcom/aspiro/wamp/player/a;->l:$itdType
                if-eqz v0, :fail
                $itdInvoke { v0 }, $itdType->getPlayQueue()$hpdType
                move-result-object v0
                if-eqz v0, :fail
                $hpdInvoke { v0, p0, p1 }, $hpdType->reorder(Ljava/util/List;I)V
                const/4 v0, 0x1
                return v0
                :fail
                const/4 v0, 0x0
                return v0
            """,
            localRegs = 4,
        )

        replaceBridgeMethod(
            bridgeClass,
            "nativeRemoveQueueItem",
            """
                invoke-static {}, $audioSingletonMethod
                move-result-object v0
                if-eqz v0, :fail
                iget-object v0, v0, Lcom/aspiro/wamp/player/a;->l:$itdType
                if-eqz v0, :fail
                $itdInvoke { v0 }, $itdType->getPlayQueue()$hpdType
                move-result-object v0
                if-eqz v0, :fail
                $hpdInvoke { v0, p0 }, $hpdType->removeIfNotCurrent(I)V
                const/4 v0, 0x1
                return v0
                :fail
                const/4 v0, 0x0
                return v0
            """,
        )

        replaceBridgeMethod(
            bridgeClass,
            "nativePlayQueuePosition",
            """
                invoke-static {}, $audioSingletonMethod
                move-result-object v0
                if-eqz v0, :fail
                iget-object v0, v0, Lcom/aspiro/wamp/player/a;->l:$itdType
                if-eqz v0, :fail
                const/4 v1, 0x1
                const/4 v2, 0x1
                $itdInvoke { v0, p0, v1, v2 }, $itdType->onActionPlayPosition(IZZ)V
                const/4 v0, 0x1
                return v0
                :fail
                const/4 v0, 0x0
                return v0
            """,
        )

        replaceBridgeMethod(
            bridgeClass,
            "nativePlaybackAction",
            """
                invoke-static {}, $audioSingletonMethod
                move-result-object v0
                if-eqz v0, :fail
                iget-object v0, v0, Lcom/aspiro/wamp/player/a;->l:$itdType
                if-eqz v0, :fail
                packed-switch p0, :pswitch_data
                const/4 v0, 0x0
                return v0

                :do_play
                $itdInvoke { v0 }, $itdType->onActionPlay()V
                const/4 v0, 0x1
                return v0

                :do_pause
                $itdInvoke { v0 }, $itdType->onActionPause()V
                const/4 v0, 0x1
                return v0

                :do_toggle
                $itdInvoke { v0 }, $itdType->onActionTogglePlayback()V
                const/4 v0, 0x1
                return v0

                :do_next
                $itdInvoke { v0 }, $itdType->onActionNext()V
                const/4 v0, 0x1
                return v0

                :do_prev
                const/4 v1, 0x0
                $itdInvoke { v0, v1 }, $itdType->onActionPrevious(Z)V
                const/4 v0, 0x1
                return v0

                :do_seek
                $itdInvoke { v0, p1 }, $itdType->onActionSeekTo(I)V
                const/4 v0, 0x1
                return v0

                :do_shuffle
                $itdInvoke { v0 }, $itdType->getPlayQueue()$hpdType
                move-result-object v0
                if-eqz v0, :fail
                $hpdInvoke { v0 }, $hpdType->toggleShuffle()V
                const/4 v0, 0x1
                return v0

                :do_cycle_repeat
                $itdInvoke { v0 }, $itdType->getPlayQueue()$hpdType
                move-result-object v0
                if-eqz v0, :fail
                $hpdInvoke { v0 }, $hpdType->cycleRepeat()Lcom/aspiro/wamp/enums/RepeatMode;
                const/4 v0, 0x1
                return v0

                :do_repeat_off
                $itdInvoke { v0 }, $itdType->getPlayQueue()$hpdType
                move-result-object v0
                if-eqz v0, :fail
                sget-object v1, Lcom/aspiro/wamp/enums/RepeatMode;->OFF:Lcom/aspiro/wamp/enums/RepeatMode;
                $hpdInvoke { v0, v1 }, $hpdType->setRepeatMode(Lcom/aspiro/wamp/enums/RepeatMode;)V
                const/4 v0, 0x1
                return v0

                :do_repeat_all
                $itdInvoke { v0 }, $itdType->getPlayQueue()$hpdType
                move-result-object v0
                if-eqz v0, :fail
                sget-object v1, Lcom/aspiro/wamp/enums/RepeatMode;->ALL:Lcom/aspiro/wamp/enums/RepeatMode;
                $hpdInvoke { v0, v1 }, $hpdType->setRepeatMode(Lcom/aspiro/wamp/enums/RepeatMode;)V
                const/4 v0, 0x1
                return v0

                :do_repeat_one
                $itdInvoke { v0 }, $itdType->getPlayQueue()$hpdType
                move-result-object v0
                if-eqz v0, :fail
                sget-object v1, Lcom/aspiro/wamp/enums/RepeatMode;->ONE:Lcom/aspiro/wamp/enums/RepeatMode;
                $hpdInvoke { v0, v1 }, $hpdType->setRepeatMode(Lcom/aspiro/wamp/enums/RepeatMode;)V
                const/4 v0, 0x1
                return v0

                :fail
                const/4 v0, 0x0
                return v0

                :pswitch_data
                .packed-switch 0x0
                    :do_play
                    :do_pause
                    :do_toggle
                    :do_next
                    :do_prev
                    :do_seek
                    :do_shuffle
                    :do_cycle_repeat
                    :do_repeat_off
                    :do_repeat_all
                    :do_repeat_one
                .end packed-switch
            """,
        )

        replaceBridgeMethod(
            bridgeClass,
            "nativeCreateContextMenuItem",
            """
                if-nez p0, :has_track
                const/4 v0, 0x0
                return-object v0
                :has_track
                check-cast p0, Lcom/aspiro/wamp/model/MediaItem;
                invoke-virtual { p0 }, Lcom/aspiro/wamp/model/MediaItem;->getId()I
                move-result v0
                invoke-static { v0 }, Ljava/lang/String;->valueOf(I)Ljava/lang/String;
                move-result-object v0
                new-instance v4, Lcom/aspiro/wamp/eventtracking/model/ContentMetadata;
                const-string v1, "track"
                invoke-direct { v4, v1, v0 }, Lcom/aspiro/wamp/eventtracking/model/ContentMetadata;-><init>(Ljava/lang/String;Ljava/lang/String;)V
                new-instance v1, ${gs3StringWrapperClass.type}
                invoke-direct { v1, p1 }, $gs3StringWrapperInit
                move v2, p2
                if-nez v2, :has_icon
                const v2, $drawableBroadcast
                :has_icon
                move v6, p3
                if-nez v6, :has_color
                const v6, $colorDefaultMenu
                :has_color
                const-string v3, "materialtidal_jam"
                const/4 v5, 0x0
                const/4 v7, 0x0
                const/16 v8, 0x50
                move-object v9, p0
                move v10, p4
                new-instance v0, $JAM_CONTEXT_MENU_ITEM_ADAPTER_CLASS
                invoke-direct/range { v0 .. v10 }, $JAM_CONTEXT_MENU_ITEM_ADAPTER_CLASS-><init>(Ljava/lang/Object;ILjava/lang/String;Ljava/lang/Object;IIIILjava/lang/Object;I)V
                return-object v0
            """,
            localRegs = 11,
        )

        // 5. Hook App.onCreate() to track foreground Activity for JamBottomSheet.
        appOnCreateMatch.method.let { m ->
            val p0 = m.p0Register
            val sputIdx = m.instructions.indexOfFirst { insn ->
                insn.opcode == Opcode.SPUT_OBJECT &&
                    ((insn as ReferenceInstruction).reference as FieldReference).definingClass == "Lcom/aspiro/wamp/App;"
            }
            if (sputIdx < 0) {
                throw PatchException("Could not find App sput-object in App.onCreate")
            }
            m.addInstructions(
                sputIdx + 1,
                "invoke-static/range { v$p0 .. v$p0 }, $JAM_BRIDGE_CLASS->initApplication(Landroid/app/Application;)V",
            )
        }

        // 6. Hook MusicService.onDestroy() to stop hosting cleanly if service shuts down.
        musicDestroyMatch.method.addInstructions(
            0,
            "invoke-static {}, $JAM_BRIDGE_CLASS->onMusicServiceDestroyed()V",
        )

        // 7. Hook TrackContextMenu.b() to inject Jam actions (coexists cleanly with CrossfadePlaybackPatch).
        trackMenuBuildMethod.let { m ->
            val insns = m.instructions
            val fCallIdx = insns.indexOfFirst { insn ->
                insn.opcode == Opcode.INVOKE_STATIC &&
                    ((insn as? ReferenceInstruction)?.reference as? MethodReference)?.let { ref ->
                        ref.definingClass == trackMenuMatch.classDef.type &&
                            ref.parameterTypes.map { it.toString() } == listOf("Lcom/aspiro/wamp/model/Track;") &&
                            ref.returnType == "Z"
                    } == true
            }
            if (fCallIdx < 0) {
                throw PatchException("Could not find TrackContextMenu.f(Track)Z in ${m.definingClass}.${m.name}")
            }
            val trackReg = (m.getInstruction(fCallIdx) as FiveRegisterInstruction).registerC
            val prevAddIdx = (fCallIdx - 1 downTo maxOf(0, fCallIdx - 40)).firstOrNull { idx ->
                val ref = (insns[idx] as? ReferenceInstruction)?.reference as? MethodReference
                insns[idx].opcode == Opcode.INVOKE_VIRTUAL &&
                    ref?.definingClass == "Ljava/util/ArrayList;" &&
                    ref.name == "add"
            } ?: throw PatchException("Could not find preceding ArrayList.add in ${m.definingClass}.${m.name}")
            val listReg = (m.getInstruction(prevAddIdx) as FiveRegisterInstruction).registerC

            m.addInstructionsAtControlFlowLabel(
                fCallIdx,
                "invoke-static { v$listReg, v$trackReg }, $JAM_BRIDGE_CLASS->addTrackContextMenuItems(Ljava/util/List;Ljava/lang/Object;)V",
            )
        }

        // 8. Intercept materialtidal://jam and tidal://jam deep links in LauncherActivity & MainActivity.
        launcherOnCreateMatch.method.let { m ->
            val p0 = m.p0Register
            m.addInstructions(
                0,
                "invoke-static/range { v$p0 .. v$p0 }, $JAM_BRIDGE_CLASS->onActivityCreatedIntent(Landroid/app/Activity;)V",
            )
        }
        launcherOnNewIntentMatch.method.let { m ->
            val p0 = m.p0Register
            val p1 = p0 + 1
            m.addInstructions(
                0,
                "invoke-static/range { v$p0 .. v$p1 }, $JAM_BRIDGE_CLASS->onActivityIntent(Landroid/app/Activity;Landroid/content/Intent;)V",
            )
        }
        mainOnNewIntentMatch.method.let { m ->
            val p0 = m.p0Register
            val p1 = p0 + 1
            m.addInstructions(
                0,
                "invoke-static/range { v$p0 .. v$p1 }, $JAM_BRIDGE_CLASS->onActivityIntent(Landroid/app/Activity;Landroid/content/Intent;)V",
            )
        }

        // 9. Register materialtidal://jam intent-filter on the main launcher alias in AndroidManifest.xml.
        val androidNs = "http://schemas.android.com/apk/res/android"
        document("AndroidManifest.xml").use { doc ->
            var targetEl: Element? = null
            val aliases = doc.getElementsByTagName("activity-alias")
            for (i in 0 until aliases.length) {
                val el = aliases.item(i) as? Element ?: continue
                val name = el.getAttributeNS(androidNs, "name").ifEmpty { el.getAttribute("android:name") }
                if (name == "com.aspiro.wamp.LoginFragmentActivity") {
                    targetEl = el
                    break
                }
            }
            if (targetEl == null) {
                val activities = doc.getElementsByTagName("activity")
                for (i in 0 until activities.length) {
                    val el = activities.item(i) as? Element ?: continue
                    val name = el.getAttributeNS(androidNs, "name").ifEmpty { el.getAttribute("android:name") }
                    if (name == "com.aspiro.wamp.launcher.LauncherActivity") {
                        targetEl = el
                        break
                    }
                }
            }
            val hostNode = targetEl
                ?: throw PatchException("Could not find LoginFragmentActivity alias or LauncherActivity in AndroidManifest.xml")

            var alreadyRegistered = false
            val filters = hostNode.getElementsByTagName("intent-filter")
            for (i in 0 until filters.length) {
                val f = filters.item(i) as? Element ?: continue
                val datas = f.getElementsByTagName("data")
                for (j in 0 until datas.length) {
                    val d = datas.item(j) as? Element ?: continue
                    val scheme = d.getAttributeNS(androidNs, "scheme").ifEmpty { d.getAttribute("android:scheme") }
                    if (scheme == "materialtidal") {
                        alreadyRegistered = true
                        break
                    }
                }
                if (alreadyRegistered) break
            }

            if (!alreadyRegistered) {
                val filter = doc.createElement("intent-filter")
                val action = doc.createElement("action")
                action.setAttributeNS(androidNs, "android:name", "android.intent.action.VIEW")
                filter.appendChild(action)

                val catDefault = doc.createElement("category")
                catDefault.setAttributeNS(androidNs, "android:name", "android.intent.category.DEFAULT")
                filter.appendChild(catDefault)

                val catBrowsable = doc.createElement("category")
                catBrowsable.setAttributeNS(androidNs, "android:name", "android.intent.category.BROWSABLE")
                filter.appendChild(catBrowsable)

                val data = doc.createElement("data")
                data.setAttributeNS(androidNs, "android:scheme", "materialtidal")
                data.setAttributeNS(androidNs, "android:host", "jam")
                filter.appendChild(data)

                hostNode.appendChild(filter)
            }

            // Register JamForegroundService so Jam survives app minimization & device sleep.
            val appNode = doc.getElementsByTagName("application").item(0) as? Element
                ?: throw PatchException("Missing <application> in AndroidManifest.xml")
            val serviceName = "dev.materialtidal.extension.tidal.jam.JamForegroundService"
            var serviceExists = false
            val services = appNode.getElementsByTagName("service")
            for (i in 0 until services.length) {
                val s = services.item(i) as? Element ?: continue
                val name = s.getAttributeNS(androidNs, "name").ifEmpty { s.getAttribute("android:name") }
                if (name == serviceName) {
                    serviceExists = true
                    break
                }
            }
            if (!serviceExists) {
                val service = doc.createElement("service")
                service.setAttributeNS(androidNs, "android:name", serviceName)
                service.setAttributeNS(androidNs, "android:exported", "false")
                service.setAttributeNS(androidNs, "android:foregroundServiceType", "mediaPlayback")
                appNode.appendChild(service)
            }
        }
    }
}

private fun MutableClass.addInterface(interfaceType: String) {
    if (!interfaces.contains(interfaceType)) {
        interfaces.add(interfaceType)
    }
}

private fun injectJamAudioPlayerSwitchMethod(
    audioPlayerClass: MutableClass,
    itdType: String,
    lifecycleHolderField: FieldReference,
    progressTrackerField: FieldReference,
    progressResetMethod: MethodReference,
) {
    if (audioPlayerClass.methods.any { it.name == "switchToExternalPlayback" }) {
        return
    }
    val newMethod = ImmutableMethod(
        audioPlayerClass.type,
        "switchToExternalPlayback",
        listOf(ImmutableMethodParameter(itdType, null, "newPlayback")),
        "V",
        AccessFlags.PUBLIC.value or AccessFlags.FINAL.value,
        null,
        null,
        MutableMethodImplementation(8),
    ).toMutable()

    newMethod.addInstructionsWithLabels(
        0,
        """
            if-nez p1, :not_null
            return-void
            :not_null
            iget-object v0, p0, ${audioPlayerClass.type}->l:$itdType
            if-ne v0, p1, :do_switch
            return-void
            :do_switch
            invoke-interface { v0 }, $itdType->getCurrentMediaPosition()I
            move-result v1
            invoke-interface { v0 }, $itdType->onDeactivated()V
            iget-object v2, p0, $lifecycleHolderField
            sget-object v3, Lcom/aspiro/wamp/player/PlaybackLifecycleHolder${'$'}State;->INACTIVE:Lcom/aspiro/wamp/player/PlaybackLifecycleHolder${'$'}State;
            iput-object v3, v2, Lcom/aspiro/wamp/player/PlaybackLifecycleHolder;->a:Lcom/aspiro/wamp/player/PlaybackLifecycleHolder${'$'}State;
            iget-object v2, p0, $progressTrackerField
            invoke-virtual { v2 }, $progressResetMethod
            invoke-interface { p1, v1, v0 }, $itdType->onActivated(I$itdType)V
            iget-object v0, p0, $lifecycleHolderField
            sget-object v1, Lcom/aspiro/wamp/player/PlaybackLifecycleHolder${'$'}State;->ACTIVE:Lcom/aspiro/wamp/player/PlaybackLifecycleHolder${'$'}State;
            iput-object v1, v0, Lcom/aspiro/wamp/player/PlaybackLifecycleHolder;->a:Lcom/aspiro/wamp/player/PlaybackLifecycleHolder${'$'}State;
            iput-object p1, p0, ${audioPlayerClass.type}->l:$itdType
            return-void
        """.trimIndent(),
    )
    audioPlayerClass.methods.add(newMethod)
}

private fun MutableClass.addTypedForwardingMethod(
    name: String,
    params: List<String>,
    returnType: String,
    implName: String,
    implParams: List<String>,
    implReturnType: String,
) {
    val paramList = params.mapIndexed { idx, t -> ImmutableMethodParameter(t, null, "p$idx") }
    val implSig = "${this.type}->$implName(${implParams.joinToString("")})$implReturnType"
    val paramWords = params.sumOf { if (it == "J" || it == "D") 2 else 1 }
    val totalWords = 1 + paramWords
    val invokeOp = if (totalWords > 5) "invoke-virtual/range" else "invoke-virtual"
    val regs = if (totalWords > 5) {
        val lastIdx = params.size
        "p0 .. p$lastIdx"
    } else {
        (0..params.size).joinToString(", ") { "p$it" }
    }

    val body = buildString {
        appendLine("$invokeOp { $regs }, $implSig")
        when (returnType) {
            "V" -> appendLine("return-void")
            "Z", "B", "S", "C", "I", "F" -> {
                appendLine("move-result v0")
                appendLine("return v0")
            }
            "J", "D" -> {
                appendLine("move-result-wide v0")
                appendLine("return-wide v0")
            }
            else -> {
                appendLine("move-result-object v0")
                if (implReturnType != returnType) {
                    appendLine("check-cast v0, $returnType")
                }
                appendLine("return-object v0")
            }
        }
    }

    val totalRegs = 2 + totalWords + 1
    val newMethod = ImmutableMethod(
        this.type,
        name,
        paramList,
        returnType,
        AccessFlags.PUBLIC.value or AccessFlags.FINAL.value,
        null,
        null,
        MutableMethodImplementation(maxOf(4, totalRegs)),
    ).toMutable()

    newMethod.addInstructionsWithLabels(0, body.trimIndent())
    methods.removeAll { it.name == name && it.parameterTypes.map { p -> p.toString() } == params }
    methods.add(newMethod)
}

private fun MutableClass.addDelegatePassthroughMethod(
    name: String,
    params: List<String>,
    returnType: String,
    delegateFieldRef: String,
    delegateType: String,
    delegateInvoke: String,
) {
    val paramList = params.mapIndexed { idx, t -> ImmutableMethodParameter(t, null, "p$idx") }
    val paramWords = params.sumOf { if (it == "J" || it == "D") 2 else 1 }
    val totalWords = 1 + paramWords
    val targetSig = "$delegateType->$name(${params.joinToString("")})$returnType"
    val invokeExpr = if (totalWords > 5) {
        val lastReg = paramWords
        buildString {
            appendLine("iget-object v0, p0, $delegateFieldRef")
            appendLine("check-cast v0, $delegateType")
            var dst = 1
            for (i in params.indices) {
                val p = "p${i + 1}"
                val t = params[i]
                when (t) {
                    "J", "D" -> {
                        appendLine("move-wide/from16 v$dst, $p")
                        dst += 2
                    }
                    "Z", "B", "S", "C", "I", "F" -> {
                        appendLine("move/from16 v$dst, $p")
                        dst += 1
                    }
                    else -> {
                        appendLine("move-object/from16 v$dst, $p")
                        dst += 1
                    }
                }
            }
            appendLine("$delegateInvoke/range { v0 .. v$lastReg }, $targetSig")
        }
    } else {
        val regList = buildList {
            add("v0")
            for (i in params.indices) {
                add("p${i + 1}")
            }
        }.joinToString(", ")
        buildString {
            appendLine("iget-object v0, p0, $delegateFieldRef")
            appendLine("check-cast v0, $delegateType")
            appendLine("$delegateInvoke { $regList }, $targetSig")
        }
    }

    val retSmali = when (returnType) {
        "V" -> "return-void"
        "Z", "B", "S", "C", "I", "F" -> "move-result v0\nreturn v0"
        "J", "D" -> "move-result-wide v0\nreturn-wide v0"
        else -> "move-result-object v0\nreturn-object v0"
    }

    val localRegs = if (totalWords > 5) totalWords + 1 else 2
    val newMethod = ImmutableMethod(
        this.type,
        name,
        paramList,
        returnType,
        AccessFlags.PUBLIC.value or AccessFlags.FINAL.value,
        null,
        null,
        MutableMethodImplementation(maxOf(4, localRegs + totalWords)),
    ).toMutable()

    newMethod.addInstructionsWithLabels(0, (invokeExpr + retSmali).trimIndent())
    methods.removeAll { it.name == name && it.parameterTypes.map { p -> p.toString() } == params }
    methods.add(newMethod)
}

private fun MutableClass.addForwardingMethod(
    name: String,
    params: List<String>,
    returnType: String,
    implName: String,
    implParams: List<String>,
) {
    val paramList = params.mapIndexed { idx, t -> ImmutableMethodParameter(t, null, "p$idx") }
    val implSig = "${this.type}->$implName(${implParams.joinToString("")})V"
    val paramRegs = (0..params.size).joinToString(", ") { "p$it" }
    val totalRegs = 2 + params.sumOf { if (it == "J" || it == "D") 2 else 1 } + 1

    val newMethod = ImmutableMethod(
        this.type,
        name,
        paramList,
        returnType,
        AccessFlags.PUBLIC.value or AccessFlags.FINAL.value,
        null,
        null,
        MutableMethodImplementation(maxOf(4, totalRegs)),
    ).toMutable()
    newMethod.addInstructionsWithLabels(
        0,
        """
            invoke-virtual { $paramRegs }, $implSig
            return-void
        """.trimIndent(),
    )
    methods.removeAll { it.name == name && it.parameterTypes.map { p -> p.toString() } == params }
    methods.add(newMethod)
}

private fun replaceBridgeMethod(
    bridgeClass: MutableClass,
    methodName: String,
    smali: String,
    localRegs: Int = 10,
) {
    val oldMethod = bridgeClass.methods.singleOrNull { it.name == methodName }
        ?: throw PatchException("Bridge method not found: ${bridgeClass.type}->$methodName")

    val paramWords = oldMethod.parameters.sumOf { if (it.type == "J" || it.type == "D") 2 else 1 }
    val newMethod = ImmutableMethod(
        bridgeClass.type,
        oldMethod.name,
        oldMethod.parameters.map { ImmutableMethodParameter(it.type, it.annotations, it.name) },
        oldMethod.returnType,
        oldMethod.accessFlags,
        oldMethod.annotations,
        oldMethod.hiddenApiRestrictions,
        MutableMethodImplementation(localRegs + paramWords),
    ).toMutable()

    newMethod.addInstructionsWithLabels(0, smali.trimIndent())

    bridgeClass.methods.remove(oldMethod)
    bridgeClass.methods.add(newMethod)
}
