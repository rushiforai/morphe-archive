package patches.soundcloud

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.TryBlock
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.SwitchPayload
import com.android.tools.smali.dexlib2.iface.instruction.ThreeRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter
import org.w3c.dom.Element
import java.io.File
import javax.xml.parsers.DocumentBuilderFactory

private const val SC_ROOT = "Lcom/soundcloud/android/"
private const val TRACK_MENU_ITEM = "${SC_ROOT}features/bottomsheet/track/TrackMenuItem;"
private const val ADD_TO_PLAYLIST_ITEM = "${SC_ROOT}features/bottomsheet/track/TrackMenuItem\$AddToPlaylist;"
private const val REMOVE_FROM_PLAYLIST_ITEM = "${SC_ROOT}features/bottomsheet/track/TrackMenuItem\$RemoveFromPlaylist;"
private const val ADV_MENU_ITEM = "Lnl/johninnl/soundcloud/AdvancedAudioMenuItem;"
private const val BRIDGE = "Lnl/johninnl/soundcloud/audio/PlaybackBridge;"
private const val AB_OVERLAY = "Lnl/johninnl/soundcloud/audio/AbLoopWaveformOverlay;"
private const val WSOLA_BRIDGE = "Lnl/johninnl/soundcloud/audio/WsolaBridge;"

private const val STRING_NAME = "morphe_advanced_audio_settings"
private const val ICON_NAME = "morphe_advanced_audio_icon"

private const val OBJECT = "Ljava/lang/Object;"
private const val STRING = "Ljava/lang/String;"
private const val COLLECTION = "Ljava/util/Collection;"
private const val KOTLIN_COLLECTIONS = "Lkotlin/collections/CollectionsKt;"

private val SLIDERS_VERTICAL_ICON_XML = """<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24"
    android:tint="?android:attr/textColorPrimary">
    <path
        android:pathData="M6,4V8M6,12V20"
        android:strokeWidth="1.6"
        android:strokeLineCap="round"
        android:strokeColor="#FFFFFFFF" />
    <path
        android:pathData="M4.2,10a1.8,1.8 0,1 1,3.6 0a1.8,1.8 0,1 1,-3.6 0z"
        android:strokeWidth="1.6"
        android:strokeColor="#FFFFFFFF" />
    <path
        android:pathData="M12,4V13M12,17V20"
        android:strokeWidth="1.6"
        android:strokeLineCap="round"
        android:strokeColor="#FFFFFFFF" />
    <path
        android:pathData="M10.2,15a1.8,1.8 0,1 1,3.6 0a1.8,1.8 0,1 1,-3.6 0z"
        android:strokeWidth="1.6"
        android:strokeColor="#FFFFFFFF" />
    <path
        android:pathData="M18,4V6M18,10V20"
        android:strokeWidth="1.6"
        android:strokeLineCap="round"
        android:strokeColor="#FFFFFFFF" />
    <path
        android:pathData="M16.2,8a1.8,1.8 0,1 1,3.6 0a1.8,1.8 0,1 1,-3.6 0z"
        android:strokeWidth="1.6"
        android:strokeColor="#FFFFFFFF" />
</vector>
"""

private var advLauncherActivity: String? = null
private var advApplicationClass: String? = null

internal val advancedAudioResourcePatch = resourcePatch {
    dependsOn(originalInput)
    execute {
        if (!get("res/values/strings.xml").isFile) {
            throw PatchException("SoundCloud res/values/strings.xml not found")
        }
        document("res/values/strings.xml").use { doc ->
            val strings = doc.getElementsByTagName("string")
            var present = false
            for (i in 0 until strings.length) {
                val el = strings.item(i) as? Element ?: continue
                if (el.getAttribute("name") == STRING_NAME) {
                    present = true
                    break
                }
            }
            if (!present) {
                val el = doc.createElement("string")
                el.setAttribute("name", STRING_NAME)
                el.textContent = "Advanced audio settings"
                doc.documentElement.appendChild(el)
            }
        }

        val icon = get("res/drawable/$ICON_NAME.xml", false)
        icon.parentFile.mkdirs()
        icon.writeText(SLIDERS_VERTICAL_ICON_XML)

        val manifest = get("AndroidManifest.xml")
        advApplicationClass = parseApplicationClass(manifest)
        advLauncherActivity = parseLauncherActivity(manifest)
    }
}

@Suppress("unused")
val advancedAudioSettingsPatch = bytecodePatch(
    name = "Advanced audio settings",
    description = "Adds a studio audio panel to track menus with a 10-band EQ, real-time logarithmic FFT spectrum, preset carousel, independent Speed & Pitch, stereo/reverb DSP, overlapping crossfade, A-B loop with waveform handles, lossless/MP3 export, loudness normalization, enhancement chain, and A/B comparison.",
    default = true,
) {
    compatibleWith(soundcloud)
    category(PLAYBACK)
    dependsOn(originalInput, advancedAudioResourcePatch)
    extendWith("extensions/soundcloud.mpe")

    execute {
        val appName = advApplicationClass
            ?: throw PatchException("SoundCloud <application android:name> not found in AndroidManifest.xml")
        val appOnCreate = findAppMethod("L${appName.replace('.', '/')};", "onCreate", emptyList(), "V")
            ?: throw PatchException("SoundCloud Application.onCreate not found")
        appOnCreate.addInstruction(
            0,
            "invoke-static/range { p0 .. p0 }, $BRIDGE->attachApplication(Landroid/app/Application;)V",
        )

        advLauncherActivity?.let { launcher ->
            findAppMethod(
                "L${launcher.replace('.', '/')};",
                "onCreate",
                listOf("Landroid/os/Bundle;"),
                "V",
            )?.addInstruction(
                0,
                "invoke-static/range { p0 .. p0 }, $BRIDGE->attachActivity(Landroid/app/Activity;)V",
            )
        }

        hookTrackBottomSheetMenu()

        val processorChainCls = findAudioProcessorChainClass()
        val audioProcessorType = resolveAudioProcessorType(processorChainCls)
        val audioFormatType = resolveAudioFormatType(audioProcessorType)

        val chainCtor = processorChainCls.methods.singleOrNull {
            it.name == "<init>" &&
                it.implementation != null &&
                it.parameterTypes.map(CharSequence::toString) == listOf("[$audioProcessorType")
        } ?: throw PatchException("DefaultAudioProcessorChain constructor not found")

        chainCtor.addInstructions(
            0,
            """
                invoke-static { p1 }, $BRIDGE->prependDspProcessor([Ljava/lang/Object;)[Ljava/lang/Object;
                move-result-object p1
                check-cast p1, [$audioProcessorType
            """.trimIndent(),
        )

        val bridgeCls = mutableClassDefBy(BRIDGE)
        rewriteAudioProcessorStubs(bridgeCls, audioProcessorType, audioFormatType)
        rewriteExoAndPlaybackStubs(bridgeCls)
        rewriteStreamAndCacheStubs(bridgeCls)
        rewriteTrackPageStubs(bridgeCls)
        rewriteQueueStubs(bridgeCls)
        rewriteOnlineStreamFallbackStubs(bridgeCls)
        rewriteTrackMenuTargetStubs(bridgeCls)
        hookSonicWithWsola(processorChainCls, audioFormatType)

        hookBaseExoPlayer()
        hookLocalPlaybackProgress()
        hookPlayQueueManager()
        hookPlaybackItemOperations()
        hookMediaMetadata()
        hookTrackPagePresenterForAbLoop()
        hookWaveformViewGrayMask()
    }
}

private fun BytecodePatchContext.hookTrackBottomSheetMenu() {
    val mapperCls = mutableClassDefBy("${SC_ROOT}features/bottomsheet/track/TrackBottomSheetDataMapper\$from\$1\$3;")
    val mapper = mapperCls.methods.singleOrNull { m ->
        m.implementation != null &&
            m.returnType == OBJECT &&
            m.parameterTypes.size == 5 &&
            m.instructions.any {
                it.opcode == Opcode.NEW_INSTANCE &&
                    ((it as? ReferenceInstruction)?.reference as? TypeReference)?.type == ADD_TO_PLAYLIST_ITEM
            }
    } ?: throw PatchException("TrackBottomSheetDataMapper mapper method not found")

    val insns = mapper.instructions.toList()
    val addAnchorIdx = insns.indexOfFirst {
        it.opcode == Opcode.NEW_INSTANCE &&
            ((it as? ReferenceInstruction)?.reference as? TypeReference)?.type == ADD_TO_PLAYLIST_ITEM
    }
    val freeReg = (insns[addAnchorIdx] as OneRegisterInstruction).registerA

    var addCallIdx = -1
    for (i in addAnchorIdx + 1..minOf(addAnchorIdx + 12, insns.lastIndex)) {
        val cand = insns[i]
        val ref = (cand as? ReferenceInstruction)?.reference as? MethodReference ?: continue
        if (cand.opcode == Opcode.INVOKE_STATIC &&
            ref.definingClass == KOTLIN_COLLECTIONS &&
            ref.parameterTypes.map(CharSequence::toString) == listOf(OBJECT, COLLECTION) &&
            cand is FiveRegisterInstruction &&
            cand.registerC == freeReg
        ) {
            addCallIdx = i
            break
        }
    }
    if (addCallIdx < 0) throw PatchException("Track menu 'add item' CollectionsKt call not found")
    val addCall = insns[addCallIdx] as FiveRegisterInstruction
    val addRef = (addCall as ReferenceInstruction).reference as MethodReference
    val listReg = addCall.registerD

    val removeIdx = (addCallIdx + 1 until insns.size).firstOrNull { idx ->
        insns[idx].opcode == Opcode.NEW_INSTANCE &&
            ((insns[idx] as? ReferenceInstruction)?.reference as? TypeReference)?.type == REMOVE_FROM_PLAYLIST_ITEM
    } ?: throw PatchException("Track menu RemoveFromPlaylist anchor after AddToPlaylist not found")

    val removeReg = (insns[removeIdx] as OneRegisterInstruction).registerA
    if (removeReg > 15 || listReg > 15) {
        throw PatchException("Track menu registers out of 4-bit range")
    }

    val addSmali = "${addRef.definingClass}->${addRef.name}(${addRef.parameterTypes.joinToString("")})${addRef.returnType}"

    mapper.replaceInstruction(removeIdx, "new-instance v$removeReg, $ADV_MENU_ITEM")
    mapper.addInstructions(
        removeIdx + 1,
        """
            invoke-direct {v$removeReg}, $ADV_MENU_ITEM-><init>()V
            invoke-static {v$removeReg, v$listReg}, $addSmali
            move-result-object v$listReg
            new-instance v$removeReg, $REMOVE_FROM_PLAYLIST_ITEM
        """.trimIndent(),
    )

    val hapticType = "Landroidx/compose/ui/hapticfeedback/HapticFeedback;"
    val fragmentType = "${SC_ROOT}features/bottomsheet/track/TrackBottomSheetFragment;"
    fun castType(insn: Instruction): String? =
        if (insn.opcode == Opcode.CHECK_CAST) ((insn as? ReferenceInstruction)?.reference as? TypeReference)?.type else null

    val matches = mutableListOf<Pair<String, Int>>()
    classDefForEach { cls ->
        for (m in cls.methods) {
            if (m.name != "invoke" || m.parameterTypes.isNotEmpty() || m.returnType != OBJECT) continue
            val mInsns = m.implementation?.instructions?.toList() ?: continue
            for (i in 0 until mInsns.size - 4) {
                if (castType(mInsns[i]) == TRACK_MENU_ITEM &&
                    mInsns[i + 1].opcode == Opcode.IGET_OBJECT &&
                    castType(mInsns[i + 2]) == hapticType &&
                    mInsns[i + 3].opcode == Opcode.IGET_OBJECT &&
                    castType(mInsns[i + 4]) == fragmentType
                ) {
                    matches.add(cls.type to i)
                }
            }
        }
    }

    val (clickClassType, menuCastIndex) = matches.singleOrNull()
        ?: throw PatchException("Track menu handler branch not found or ambiguous (${matches.size})")

    val handler = mutableClassDefBy(clickClassType).methods.single {
        it.name == "invoke" && it.parameterTypes.isEmpty() && it.returnType == OBJECT
    }
    val hInsns = handler.instructions.toList()
    val fragmentCastIndex = menuCastIndex + 4
    val itemReg = (hInsns[menuCastIndex] as OneRegisterInstruction).registerA
    val hapticReg = (hInsns[menuCastIndex + 2] as OneRegisterInstruction).registerA
    val fragmentReg = (hInsns[fragmentCastIndex] as OneRegisterInstruction).registerA
    if (itemReg > 15 || fragmentReg > 15) {
        throw PatchException("Track menu click handler registers out of 4-bit range")
    }

    val impl = handler.implementation ?: throw PatchException("Missing implementation in $clickClassType->invoke()")
    val scratchReg = findFree4BitRegister(
        instructions = hInsns,
        registerCount = impl.registerCount,
        accessFlags = handler.accessFlags,
        tryBlocks = impl.tryBlocks,
        startIndex = fragmentCastIndex + 1,
        excluded = setOf(itemReg, hapticReg, fragmentReg),
    ) ?: throw PatchException("No free 4-bit register found in $clickClassType->invoke()")

    val unitField = hInsns.firstNotNullOfOrNull { insn ->
        if (insn.opcode == Opcode.SGET_OBJECT) {
            val ref = (insn as? ReferenceInstruction)?.reference as? FieldReference
            if (ref?.definingClass == "Lkotlin/Unit;" && ref.type == "Lkotlin/Unit;") {
                "${ref.definingClass}->${ref.name}:${ref.type}"
            } else null
        } else null
    } ?: "Lkotlin/Unit;->a:Lkotlin/Unit;"

    handler.addInstructionsWithLabels(
        fragmentCastIndex + 1,
        """
            instance-of v$scratchReg, v$itemReg, $ADV_MENU_ITEM
            if-eqz v$scratchReg, :morphe_not_adv_audio
            invoke-static {v$fragmentReg}, $BRIDGE->openAudioPanelForFragment($OBJECT)V
            invoke-virtual {v$fragmentReg}, Lcom/google/android/material/bottomsheet/BottomSheetDialogFragment;->dismissAllowingStateLoss()V
            sget-object v$scratchReg, $unitField
            return-object v$scratchReg
        """.trimIndent(),
        ExternalLabel("morphe_not_adv_audio", handler.getInstruction(fragmentCastIndex + 1)),
    )
}

private fun BytecodePatchContext.findAudioProcessorChainClass(): MutableClass {
    val exact = mutableClassDefByOrNull("Landroidx/media3/exoplayer/audio/DefaultAudioSink\$DefaultAudioProcessorChain;")
    if (exact != null) return exact

    var foundType: String? = null
    classDefForEach { cls ->
        if (foundType == null && cls.type.contains("DefaultAudioProcessorChain")) {
            foundType = cls.type
        }
    }
    return mutableClassDefBy(foundType ?: throw PatchException("Media3 DefaultAudioProcessorChain not found"))
}

private fun resolveAudioProcessorType(chainCls: MutableClass): String {
    val ctor = chainCls.methods.firstOrNull {
        it.name == "<init>" && it.parameterTypes.size == 1 && it.parameterTypes[0].startsWith("[L")
    } ?: throw PatchException("AudioProcessor[] constructor parameter not found in ${chainCls.type}")
    return ctor.parameterTypes[0].toString().removePrefix("[")
}

private fun BytecodePatchContext.resolveAudioFormatType(audioProcessorType: String): String {
    val iface = mutableClassDefByOrNull(audioProcessorType)
        ?: throw PatchException("AudioProcessor class not found: $audioProcessorType")
    val cfg = iface.methods.firstOrNull { m ->
        m.parameterTypes.size == 1 &&
            m.returnType == m.parameterTypes[0].toString() &&
            m.parameterTypes[0].toString() != "J" &&
            m.parameterTypes[0].toString() != "Ljava/nio/ByteBuffer;"
    } ?: throw PatchException("AudioProcessor.configure(AudioFormat) not found")
    return cfg.returnType
}

private fun BytecodePatchContext.rewriteAudioProcessorStubs(
    bridgeCls: MutableClass,
    audioProcessorType: String,
    audioFormatType: String,
) {
    val procDef = mutableClassDefByOrNull(audioProcessorType)
        ?: throw PatchException("Missing AudioProcessor: $audioProcessorType")
    val emptyBufField = procDef.fields.singleOrNull {
        AccessFlags.STATIC.isSet(it.accessFlags) && it.type == "Ljava/nio/ByteBuffer;"
    } ?: throw PatchException("AudioProcessor EMPTY_BUFFER field not found")

    val fmtDef = mutableClassDefByOrNull(audioFormatType)
        ?: throw PatchException("Missing AudioFormat: $audioFormatType")
    val notSetField = fmtDef.fields.singleOrNull {
        AccessFlags.STATIC.isSet(it.accessFlags) && it.type == audioFormatType
    } ?: throw PatchException("AudioFormat.NOT_SET field not found")

    val toStrMethod = fmtDef.methods.firstOrNull {
        it.name == "toString" && it.implementation != null
    } ?: throw PatchException("AudioFormat.toString() not found")

    val toStrInsns = toStrMethod.implementation!!.instructions.toList()
    fun findIgetAfterString(marker: String): FieldReference {
        val strIdx = toStrInsns.indexOfFirst {
            it.opcode == Opcode.CONST_STRING &&
                ((it as? ReferenceInstruction)?.reference as? StringReference)?.string?.contains(marker) == true
        }
        if (strIdx < 0) throw PatchException("AudioFormat.toString() marker '$marker' not found")
        for (i in strIdx + 1..minOf(strIdx + 8, toStrInsns.lastIndex)) {
            if (toStrInsns[i].opcode == Opcode.IGET) {
                return (toStrInsns[i] as ReferenceInstruction).reference as FieldReference
            }
        }
        throw PatchException("AudioFormat IGET after '$marker' not found")
    }

    val srField = findIgetAfterString("sampleRate=")
    val chField = findIgetAfterString("channelCount=")
    val encField = findIgetAfterString("encoding=")

    bridgeCls.replaceMethodWith(
        name = "getAudioProcessorClass",
        params = emptyList(),
        ret = "Ljava/lang/Class;",
        registerCount = 1,
        smali = """
            const-class v0, $audioProcessorType
            return-object v0
        """.trimIndent(),
    )

    bridgeCls.replaceMethodWith(
        name = "getEmptyByteBuffer",
        params = emptyList(),
        ret = "Ljava/nio/ByteBuffer;",
        registerCount = 1,
        smali = """
            sget-object v0, $audioProcessorType->${emptyBufField.name}:Ljava/nio/ByteBuffer;
            return-object v0
        """.trimIndent(),
    )

    bridgeCls.replaceMethodWith(
        name = "getNotSetAudioFormat",
        params = emptyList(),
        ret = OBJECT,
        registerCount = 1,
        smali = """
            sget-object v0, $audioFormatType->${notSetField.name}:$audioFormatType
            return-object v0
        """.trimIndent(),
    )

    bridgeCls.replaceMethodWith(
        name = "readAudioFormat",
        params = listOf(OBJECT, "[I"),
        ret = "V",
        registerCount = 5,
        smali = """
            check-cast p0, $audioFormatType
            const/4 v0, 0x0
            iget v1, p0, ${srField.definingClass}->${srField.name}:I
            aput v1, p1, v0
            const/4 v0, 0x1
            iget v1, p0, ${chField.definingClass}->${chField.name}:I
            aput v1, p1, v0
            const/4 v0, 0x2
            iget v1, p0, ${encField.definingClass}->${encField.name}:I
            aput v1, p1, v0
            return-void
        """.trimIndent(),
    )

    bridgeCls.replaceMethodWith(
        name = "newAudioFormat",
        params = listOf("I", "I", "I"),
        ret = OBJECT,
        registerCount = 4,
        smali = """
            new-instance v0, $audioFormatType
            invoke-direct {v0, p0, p1, p2}, $audioFormatType-><init>(III)V
            return-object v0
        """.trimIndent(),
    )
}

private fun BytecodePatchContext.rewriteExoAndPlaybackStubs(bridgeCls: MutableClass) {
    val baseType = "${SC_ROOT}exoplayer/BaseExoPlayer;"
    val baseDef = mutableClassDefByOrNull(baseType) ?: throw PatchException("BaseExoPlayer not found")
    val playbackItemType = "${SC_ROOT}playback/core/PlaybackItem;"
    val fadeOutType = "${SC_ROOT}playback/core/PlaybackItem\$FadeOut;"
    val adItemType = "${SC_ROOT}playback/core/ads/AdPlaybackItem;"
    val exoPlayerType = "Landroidx/media3/exoplayer/ExoPlayer;"
    val playerType = "Landroidx/media3/common/Player;"
    val listenerType = "Landroidx/media3/common/Player\$Listener;"
    val paramsType = "Landroidx/media3/common/PlaybackParameters;"
    val mediaItemType = "Landroidx/media3/common/MediaItem;"

    val createMethod = baseDef.methods.single {
        AccessFlags.ABSTRACT.isSet(it.accessFlags) && it.returnType == exoPlayerType && it.parameterTypes.isEmpty()
    }
    val getExoMethod = baseDef.methods.single {
        !AccessFlags.ABSTRACT.isSet(it.accessFlags) && it.returnType == exoPlayerType && it.parameterTypes.isEmpty()
    }
    val itemField = baseDef.fields.single { it.type == playbackItemType }
    val eventListenerClsType = "${SC_ROOT}exoplayer/BaseExoPlayer\$exoPlayerEventListener\$1;"
    val listenerField = baseDef.fields.single { it.type == eventListenerClsType }

    val eventListenerDef = mutableClassDefByOrNull(eventListenerClsType)
        ?: throw PatchException("BaseExoPlayer\$exoPlayerEventListener\$1 not found")
    val listenerBaseField = eventListenerDef.fields.single { it.type == baseType }

    val baseCtor = baseDef.methods.first { it.name == "<init>" && it.implementation != null }
    val baseCtorInsns = baseCtor.implementation!!.instructions.toList()
    val lazyLambdaInvoke = baseCtorInsns.indices
        .filter { baseCtorInsns[it].opcode == Opcode.NEW_INSTANCE }
        .mapNotNull { idx ->
            val type = ((baseCtorInsns[idx] as ReferenceInstruction).reference as TypeReference).type
            mutableClassDefByOrNull(type)?.methods?.firstOrNull { m ->
                m.name == "invoke" && m.parameterTypes.isEmpty() && m.returnType == OBJECT &&
                    m.implementation?.instructions?.any { insn ->
                        val mr = (insn as? ReferenceInstruction)?.reference as? MethodReference
                        mr?.definingClass == baseType && mr.name == createMethod.name
                    } == true
            }
        }
        .firstOrNull() ?: throw PatchException("BaseExoPlayer lazy lambda invoke() not found")

    val lazyInsns = lazyLambdaInvoke.implementation!!.instructions.toList()
    val addListenerRef = lazyInsns.firstNotNullOf { insn ->
        val mr = (insn as? ReferenceInstruction)?.reference as? MethodReference
        if (mr != null && mr.definingClass == playerType && mr.parameterTypes.map(CharSequence::toString) == listOf(listenerType)) mr else null
    }
    val analyticsGetterRef = lazyInsns.firstNotNullOfOrNull { insn ->
        val mr = (insn as? ReferenceInstruction)?.reference as? MethodReference
        if (mr != null && mr.definingClass == exoPlayerType && mr.parameterTypes.isEmpty() && mr.returnType.contains("AnalyticsCollector")) mr else null
    }
    val eventLoggerType = lazyInsns.firstNotNullOfOrNull { insn ->
        if (insn.opcode == Opcode.NEW_INSTANCE) {
            val tr = (insn as ReferenceInstruction).reference as TypeReference
            if (tr.type.contains("BaseExoPlayer\$player")) tr.type else null
        } else null
    }
    val addAnalyticsRef = lazyInsns.firstNotNullOfOrNull { insn ->
        val mr = (insn as? ReferenceInstruction)?.reference as? MethodReference
        if (mr != null && mr.definingClass.contains("AnalyticsCollector") && mr.returnType == "V" && mr.parameterTypes.size == 1) mr else null
    }

    val playerDef = mutableClassDefByOrNull(playerType) ?: throw PatchException("Media3 Player not found")
    val removeListenerRef = playerDef.methods.single {
        it.parameterTypes.map(CharSequence::toString) == listOf(listenerType) &&
            it.returnType == "V" &&
            it.name != addListenerRef.name
    }
    val setPlaybackParamsMethod = playerDef.methods.single {
        it.returnType == "V" && it.parameterTypes.map(CharSequence::toString) == listOf(paramsType)
    }
    val getMediaItemMethod = playerDef.methods.single {
        it.returnType == mediaItemType && it.parameterTypes.isEmpty()
    }
    val setMediaItemPosMethod = playerDef.methods.single {
        it.returnType == "V" && it.parameterTypes.map(CharSequence::toString) == listOf(mediaItemType, "J")
    }
    val prepareRef = baseDef.methods.firstNotNullOf { m ->
        val mInsns = m.implementation?.instructions?.toList() ?: return@firstNotNullOf null
        val setIdx = mInsns.indexOfFirst {
            (it as? ReferenceInstruction)?.reference?.let { r ->
                r is MethodReference && r.definingClass == playerType && r.name == setMediaItemPosMethod.name
            } == true
        }
        if (setIdx >= 0 && setIdx + 1 < mInsns.size) {
            (mInsns[setIdx + 1] as? ReferenceInstruction)?.reference as? MethodReference
        } else null
    }

    val pauseMethod = baseDef.methods.single { it.name == "pause" && it.parameterTypes.isEmpty() }
    val setPlayWhenReadyRef = pauseMethod.implementation!!.instructions.firstNotNullOfOrNull { insn ->
        val mr = (insn as? ReferenceInstruction)?.reference as? MethodReference
        if (mr != null && mr.definingClass == playerType && mr.returnType == "V" &&
            mr.parameterTypes.map(CharSequence::toString) == listOf("Z")
        ) mr else null
    } ?: throw PatchException("Player.setPlayWhenReady(Z)V not found in BaseExoPlayer.pause()")

    val baseSeekMethod = baseDef.methods.single { m ->
        m.returnType == "V" && m.parameterTypes.map(CharSequence::toString) == listOf("J") &&
            m.implementation?.instructions?.any {
                ((it as? ReferenceInstruction)?.reference as? StringReference)?.string?.contains("seek(") == true
            } == true
    }
    val seekToRef = baseSeekMethod.implementation!!.instructions.firstNotNullOfOrNull { insn ->
        val mr = (insn as? ReferenceInstruction)?.reference as? MethodReference
        if (mr != null && mr.definingClass == playerType && mr.returnType == "V" &&
            mr.parameterTypes.map(CharSequence::toString) == listOf("J")
        ) mr else null
    } ?: throw PatchException("Player.seekTo(J)V not found in BaseExoPlayer.seek()")

    val playMethod = baseDef.methods.single {
        it.returnType == "V" && it.parameterTypes.map(CharSequence::toString) == listOf(playbackItemType)
    }
    val getPlaybackStateRef = playMethod.implementation!!.instructions.firstNotNullOfOrNull { insn ->
        val mr = (insn as? ReferenceInstruction)?.reference as? MethodReference
        if (mr != null && mr.definingClass == playerType && mr.returnType == "I" && mr.parameterTypes.isEmpty()) mr else null
    } ?: throw PatchException("Player.getPlaybackState()I not found in BaseExoPlayer.play()")

    val exoDef = mutableClassDefByOrNull(exoPlayerType) ?: throw PatchException("Media3 ExoPlayer not found")
    val releaseExoMethod = exoDef.methods.single { it.name == "release" && it.parameterTypes.isEmpty() }

    val piDef = mutableClassDefByOrNull(playbackItemType) ?: throw PatchException("PlaybackItem not found")
    val urnType = "${SC_ROOT}foundation/domain/Urn;"
    val getUrnMethod = piDef.methods.single { it.returnType == urnType && it.parameterTypes.isEmpty() }
    val getDurationMethod = piDef.methods.single {
        AccessFlags.ABSTRACT.isSet(it.accessFlags) && it.returnType == "J" && it.parameterTypes.isEmpty()
    }
    val getFadeOutMethod = piDef.methods.single { it.returnType == fadeOutType && it.parameterTypes.isEmpty() }

    bridgeCls.replaceMethodWith(
        name = "getExoPlayerFromBase",
        params = listOf(OBJECT),
        ret = OBJECT,
        registerCount = 3,
        smali = """
            check-cast p0, $baseType
            invoke-virtual {p0}, $baseType->${getExoMethod.name}()$exoPlayerType
            move-result-object v0
            return-object v0
        """.trimIndent(),
    )

    val analyticsSmali = if (analyticsGetterRef != null && eventLoggerType != null && addAnalyticsRef != null) {
        """
            invoke-interface {v0}, $exoPlayerType->${analyticsGetterRef.name}()${analyticsGetterRef.returnType}
            move-result-object v1
            new-instance v2, $eventLoggerType
            invoke-direct {v2}, $eventLoggerType-><init>()V
            invoke-interface {v1, v2}, ${addAnalyticsRef.definingClass}->${addAnalyticsRef.name}(${addAnalyticsRef.parameterTypes.joinToString("")})V
        """.trimIndent()
    } else ""

    bridgeCls.replaceMethodWith(
        name = "createNewExoPlayer",
        params = listOf(OBJECT),
        ret = OBJECT,
        registerCount = 5,
        smali = """
            check-cast p0, $baseType
            invoke-virtual {p0}, $baseType->${createMethod.name}()$exoPlayerType
            move-result-object v0
            iget-object v1, p0, $baseType->${listenerField.name}:$eventListenerClsType
            invoke-interface {v0, v1}, $playerType->${addListenerRef.name}($listenerType)V
            $analyticsSmali
            return-object v0
        """.trimIndent(),
    )

    bridgeCls.replaceMethodWith(
        name = "createDetachedExoPlayer",
        params = listOf(OBJECT),
        ret = OBJECT,
        registerCount = 5,
        smali = """
            check-cast p0, $baseType
            invoke-virtual {p0}, $baseType->${createMethod.name}()$exoPlayerType
            move-result-object v0
            $analyticsSmali
            return-object v0
        """.trimIndent(),
    )

    bridgeCls.replaceMethodWith(
        name = "attachBaseListener",
        params = listOf(OBJECT, OBJECT),
        ret = "V",
        registerCount = 4,
        smali = """
            check-cast p0, $baseType
            check-cast p1, $playerType
            iget-object v0, p0, $baseType->${listenerField.name}:$eventListenerClsType
            invoke-interface {p1, v0}, $playerType->${addListenerRef.name}($listenerType)V
            return-void
        """.trimIndent(),
    )

    bridgeCls.replaceMethodWith(
        name = "detachBaseListener",
        params = listOf(OBJECT, OBJECT),
        ret = "V",
        registerCount = 4,
        smali = """
            check-cast p0, $baseType
            check-cast p1, $playerType
            iget-object v0, p0, $baseType->${listenerField.name}:$eventListenerClsType
            invoke-interface {p1, v0}, $playerType->${removeListenerRef.name}($listenerType)V
            return-void
        """.trimIndent(),
    )

    bridgeCls.replaceMethodWith(
        name = "getCurrentMediaItem",
        params = listOf(OBJECT),
        ret = OBJECT,
        registerCount = 3,
        smali = """
            check-cast p0, $playerType
            invoke-interface {p0}, $playerType->${getMediaItemMethod.name}()$mediaItemType
            move-result-object v0
            return-object v0
        """.trimIndent(),
    )

    bridgeCls.replaceMethodWith(
        name = "prepareExoAt",
        params = listOf(OBJECT, OBJECT, "J", "Z"),
        ret = "Z",
        registerCount = 7,
        smali = """
            if-eqz p0, :fail
            if-nez p1, :valid
            :fail
            const/4 v0, 0x0
            return v0
            :valid
            check-cast p0, $playerType
            check-cast p1, $mediaItemType
            invoke-interface {p0, p1, p2, p3}, $playerType->${setMediaItemPosMethod.name}(${mediaItemType}J)V
            invoke-interface {p0}, $playerType->${prepareRef.name}()V
            invoke-interface {p0, p4}, $playerType->${setPlayWhenReadyRef.name}(Z)V
            const/4 v0, 0x1
            return v0
        """.trimIndent(),
    )

    bridgeCls.replaceMethodWith(
        name = "seekExo",
        params = listOf(OBJECT, "J"),
        ret = "V",
        registerCount = 5,
        smali = """
            if-nez p0, :valid
            return-void
            :valid
            check-cast p0, $playerType
            invoke-interface {p0, p1, p2}, $playerType->${seekToRef.name}(J)V
            return-void
        """.trimIndent(),
    )

    bridgeCls.replaceMethodWith(
        name = "setExoPlayWhenReady",
        params = listOf(OBJECT, "Z"),
        ret = "V",
        registerCount = 4,
        smali = """
            if-nez p0, :valid
            return-void
            :valid
            check-cast p0, $playerType
            invoke-interface {p0, p1}, $playerType->${setPlayWhenReadyRef.name}(Z)V
            return-void
        """.trimIndent(),
    )

    bridgeCls.replaceMethodWith(
        name = "getExoPlaybackState",
        params = listOf(OBJECT),
        ret = "I",
        registerCount = 3,
        smali = """
            if-nez p0, :valid
            const/4 v0, 0x1
            return v0
            :valid
            check-cast p0, $playerType
            invoke-interface {p0}, $playerType->${getPlaybackStateRef.name}()I
            move-result v0
            return v0
        """.trimIndent(),
    )

    bridgeCls.replaceMethodWith(
        name = "setExoPlaybackParams",
        params = listOf(OBJECT, "F", "F"),
        ret = "V",
        registerCount = 5,
        smali = """
            check-cast p0, $playerType
            new-instance v0, $paramsType
            invoke-direct {v0, p1, p2}, $paramsType-><init>(FF)V
            invoke-interface {p0, v0}, $playerType->${setPlaybackParamsMethod.name}($paramsType)V
            return-void
        """.trimIndent(),
    )

    bridgeCls.replaceMethodWith(
        name = "setExoVolume",
        params = listOf(OBJECT, "F"),
        ret = "V",
        registerCount = 3,
        smali = """
            check-cast p0, $playerType
            invoke-interface {p0, p1}, $playerType->setVolume(F)V
            return-void
        """.trimIndent(),
    )

    bridgeCls.replaceMethodWith(
        name = "stopAndReleaseExo",
        params = listOf(OBJECT),
        ret = "V",
        registerCount = 2,
        smali = """
            check-cast p0, $exoPlayerType
            invoke-interface {p0}, $playerType->stop()V
            invoke-interface {p0}, $exoPlayerType->${releaseExoMethod.name}()V
            return-void
        """.trimIndent(),
    )

    bridgeCls.replaceMethodWith(
        name = "getExoPosition",
        params = listOf(OBJECT),
        ret = "J",
        registerCount = 4,
        smali = """
            check-cast p0, $playerType
            invoke-interface {p0}, $playerType->getCurrentPosition()J
            move-result-wide v0
            return-wide v0
        """.trimIndent(),
    )

    bridgeCls.replaceMethodWith(
        name = "getExoDuration",
        params = listOf(OBJECT),
        ret = "J",
        registerCount = 4,
        smali = """
            check-cast p0, $playerType
            invoke-interface {p0}, $playerType->getDuration()J
            move-result-wide v0
            return-wide v0
        """.trimIndent(),
    )

    bridgeCls.replaceMethodWith(
        name = "emitPlaybackEnded",
        params = listOf(OBJECT),
        ret = "V",
        registerCount = 4,
        smali = """
            check-cast p0, $baseType
            iget-object v0, p0, $baseType->${itemField.name}:$playbackItemType
            if-eqz v0, :skip_emit
            iget-object v0, p0, $baseType->${listenerField.name}:$eventListenerClsType
            const/4 v1, 0x1
            const/4 v2, 0x4
            invoke-virtual {v0, v1, v2}, $eventListenerClsType->onPlayerStateChanged(ZI)V
            :skip_emit
            return-void
        """.trimIndent(),
    )

    val progressHandlerType = "${SC_ROOT}utilities/android/ExoPlayerProgressHandler;"
    val progressHandlerField = baseDef.fields.firstOrNull { it.type == progressHandlerType }
    val phDef = mutableClassDefByOrNull(progressHandlerType)
    val phRunningField = phDef?.fields?.firstOrNull { it.type == "Z" }
    val phCtorParamType = phDef?.methods?.firstOrNull { it.name == "<init>" && it.parameterTypes.size == 1 }
        ?.parameterTypes?.firstOrNull()?.toString()
    val phCallbackField = phDef?.fields?.firstOrNull { it.type == "Lkotlin/jvm/functions/Function0;" }
        ?: phCtorParamType?.let { pt -> phDef.fields.firstOrNull { it.type == pt } }

    val kickProgressSmali = if (progressHandlerField != null && phRunningField != null && phCallbackField != null) {
        """
            iget-object v0, p0, $baseType->${progressHandlerField.name}:$progressHandlerType
            if-eqz v0, :skip_ph
            const/4 v1, 0x0
            invoke-virtual {v0, v1}, Landroid/os/Handler;->removeCallbacksAndMessages(Ljava/lang/Object;)V
            iput-boolean v1, v0, $progressHandlerType->${phRunningField.name}:Z
            iget-object v1, v0, $progressHandlerType->${phCallbackField.name}:${phCallbackField.type}
            instance-of v2, v1, Lkotlin/jvm/functions/Function0;
            if-eqz v2, :skip_ph
            check-cast v1, Lkotlin/jvm/functions/Function0;
            invoke-interface {v1}, Lkotlin/jvm/functions/Function0;->invoke()Ljava/lang/Object;
            :skip_ph
        """.trimIndent()
    } else ""

    bridgeCls.replaceMethodWith(
        name = "emitPlayerReady",
        params = listOf(OBJECT),
        ret = "V",
        registerCount = 4,
        smali = """
            check-cast p0, $baseType
            iget-object v0, p0, $baseType->${itemField.name}:$playbackItemType
            if-eqz v0, :skip_emit
            iget-object v0, p0, $baseType->${listenerField.name}:$eventListenerClsType
            const/4 v1, 0x1
            const/4 v2, 0x2
            invoke-virtual {v0, v1, v2}, $eventListenerClsType->onPlayerStateChanged(ZI)V
            $kickProgressSmali
            iget-object v0, p0, $baseType->${listenerField.name}:$eventListenerClsType
            const/4 v1, 0x1
            const/4 v2, 0x3
            invoke-virtual {v0, v1, v2}, $eventListenerClsType->onPlayerStateChanged(ZI)V
            :skip_emit
            return-void
        """.trimIndent(),
    )

    bridgeCls.replaceMethodWith(
        name = "setBasePlaybackItem",
        params = listOf(OBJECT, OBJECT),
        ret = "V",
        registerCount = 3,
        smali = """
            instance-of v0, p0, $baseType
            if-eqz v0, :done
            instance-of v0, p1, $playbackItemType
            if-eqz v0, :done
            check-cast p0, $baseType
            check-cast p1, $playbackItemType
            iput-object p1, p0, $baseType->${itemField.name}:$playbackItemType
            :done
            return-void
        """.trimIndent(),
    )

    bridgeCls.replaceMethodWith(
        name = "getBaseFromListener",
        params = listOf(OBJECT),
        ret = OBJECT,
        registerCount = 3,
        smali = """
            check-cast p0, $eventListenerClsType
            iget-object v0, p0, $eventListenerClsType->${listenerBaseField.name}:$baseType
            return-object v0
        """.trimIndent(),
    )

    bridgeCls.replaceMethodWith(
        name = "extractItemUrn",
        params = listOf(OBJECT),
        ret = STRING,
        registerCount = 3,
        smali = """
            if-eqz p0, :null_urn
            check-cast p0, $playbackItemType
            invoke-virtual {p0}, $playbackItemType->${getUrnMethod.name}()$urnType
            move-result-object v0
            if-eqz v0, :null_urn
            invoke-virtual {v0}, $urnType->getContent()$STRING
            move-result-object v0
            return-object v0
            :null_urn
            const/4 v0, 0x0
            return-object v0
        """.trimIndent(),
    )

    bridgeCls.replaceMethodWith(
        name = "extractItemDuration",
        params = listOf(OBJECT),
        ret = "J",
        registerCount = 4,
        smali = """
            check-cast p0, $playbackItemType
            invoke-virtual {p0}, $playbackItemType->${getDurationMethod.name}()J
            move-result-wide v0
            return-wide v0
        """.trimIndent(),
    )

    bridgeCls.replaceMethodWith(
        name = "hasItemBuiltInFade",
        params = listOf(OBJECT),
        ret = "Z",
        registerCount = 3,
        smali = """
            check-cast p0, $playbackItemType
            invoke-virtual {p0}, $playbackItemType->${getFadeOutMethod.name}()$fadeOutType
            move-result-object v0
            if-eqz v0, :no_fade
            const/4 v0, 0x1
            return v0
            :no_fade
            const/4 v0, 0x0
            return v0
        """.trimIndent(),
    )

    bridgeCls.replaceMethodWith(
        name = "isAdItem",
        params = listOf(OBJECT),
        ret = "Z",
        registerCount = 3,
        smali = """
            instance-of v0, p0, $adItemType
            return v0
        """.trimIndent(),
    )

    val progressEventType = "${SC_ROOT}playback/core/event/ProgressChangeEvent;"
    val peDef = mutableClassDefByOrNull(progressEventType)
        ?: throw PatchException("ProgressChangeEvent not found")
    val peInsns = peDef.methods.firstOrNull { it.name == "toString" && it.implementation != null }
        ?.implementation?.instructions?.toList().orEmpty()
    fun findPeLongField(marker: String): FieldReference? {
        val strIdx = peInsns.indexOfFirst {
            it.opcode == Opcode.CONST_STRING &&
                ((it as? ReferenceInstruction)?.reference as? StringReference)?.string?.contains(marker) == true
        }
        if (strIdx < 0) return null
        for (i in strIdx + 1..minOf(strIdx + 8, peInsns.lastIndex)) {
            if (peInsns[i].opcode == Opcode.IGET_WIDE) {
                return (peInsns[i] as ReferenceInstruction).reference as FieldReference
            }
        }
        return null
    }
    val longFields = peDef.fields.filter { it.type == "J" }.toList()
    val posFieldName = findPeLongField("position=")?.name ?: longFields.getOrNull(0)?.name
        ?: throw PatchException("ProgressChangeEvent position field not found")
    val durFieldName = findPeLongField("duration=")?.name ?: longFields.getOrNull(1)?.name
        ?: throw PatchException("ProgressChangeEvent duration field not found")

    bridgeCls.replaceMethodWith(
        name = "onProgressEvent",
        params = listOf(OBJECT),
        ret = "V",
        registerCount = 6,
        smali = """
            if-nez p0, :valid
            return-void
            :valid
            check-cast p0, $progressEventType
            iget-wide v0, p0, $progressEventType->$posFieldName:J
            iget-wide v2, p0, $progressEventType->$durFieldName:J
            invoke-static/range { v0 .. v3 }, $BRIDGE->onProgress(JJ)V
            return-void
        """.trimIndent(),
    )
}

private fun BytecodePatchContext.rewriteStreamAndCacheStubs(bridgeCls: MutableClass) {
    val baseType = "${SC_ROOT}exoplayer/BaseExoPlayer;"
    val playbackItemType = "${SC_ROOT}playback/core/PlaybackItem;"
    val preloaderIfaceType = "${SC_ROOT}exoplayer/ExoPlayerPreloader;"
    val defaultPreloaderType = "${SC_ROOT}exoplayer/DefaultExoPlayerPreloader;"
    val dsProviderType = "${SC_ROOT}exoplayer/DataSourceFactoryProvider;"
    val streamingCacheType = "${SC_ROOT}exoplayer/ExoStreamingCache;"
    val offlineCacheType = "${SC_ROOT}exoplayer/ExoHlsOfflineCache;"
    val streamType = "${SC_ROOT}playback/core/stream/Stream;"
    val fileStreamType = "${SC_ROOT}playback/core/stream/Stream\$FileStream;"
    val webStreamType = "${SC_ROOT}playback/core/stream/Stream\$WebStream;"
    val mediaItemType = "Landroidx/media3/common/MediaItem;"
    val localCfgType = "Landroidx/media3/common/MediaItem\$LocalConfiguration;"
    val drmCfgType = "Landroidx/media3/common/MediaItem\$DrmConfiguration;"
    val simpleCacheType = "Landroidx/media3/datasource/cache/SimpleCache;"
    val cacheDsFactoryType = "Landroidx/media3/datasource/cache/CacheDataSource\$Factory;"
    val cacheDsType = "Landroidx/media3/datasource/cache/CacheDataSource;"
    val dsType = "Landroidx/media3/datasource/DataSource;"
    val dataSpecType = "Landroidx/media3/datasource/DataSpec;"
    val dataSpecIsType = "Landroidx/media3/datasource/DataSourceInputStream;"
    val dsFactoryType = "Landroidx/media3/datasource/DataSource\$Factory;"
    val okHttpDsFactoryType = "${SC_ROOT}exoplayer/datasource/OkHttpDataSourceFactory;"
    val hlsCacheExtsType = "${SC_ROOT}exoplayer/HlsCacheExtsKt;"
    val contentMetaType = "Landroidx/media3/datasource/cache/DefaultContentMetadata;"

    val baseDef = mutableClassDefBy(baseType)
    val preloaderField = baseDef.fields.singleOrNull { it.type == preloaderIfaceType }
        ?: throw PatchException("BaseExoPlayer preloader field not unique/found")
    val baseStreamingCacheField = baseDef.fields.singleOrNull { it.type == streamingCacheType }
        ?: throw PatchException("BaseExoPlayer streamingCache field not unique/found")
    val selectStreamMethod = baseDef.methods.singleOrNull {
        AccessFlags.ABSTRACT.isSet(it.accessFlags) &&
            it.returnType == streamType &&
            it.parameterTypes.map(CharSequence::toString) == listOf(playbackItemType)
    } ?: throw PatchException("BaseExoPlayer.selectStream(PlaybackItem) not unique/found")

    val prepareMethod = baseDef.methods.singleOrNull {
        it.implementation != null && it.returnType == "V" &&
            it.parameterTypes.map(CharSequence::toString) == listOf("Landroidx/media3/exoplayer/ExoPlayer;", playbackItemType)
    } ?: throw PatchException("BaseExoPlayer.prepare(ExoPlayer, PlaybackItem) not unique/found")
    val prepInsns = prepareMethod.implementation!!.instructions.toList()

    val isDrmRef = prepInsns.firstNotNullOfOrNull { insn ->
        val mr = (insn as? ReferenceInstruction)?.reference as? MethodReference
        if (insn.opcode == Opcode.INVOKE_STATIC && mr != null &&
            mr.returnType == "Z" &&
            mr.parameterTypes.map(CharSequence::toString) == listOf(streamType)
        ) mr else null
    } ?: throw PatchException("StreamKt.isDrm(Stream)Z not found in BaseExoPlayer")

    val streamUrlRef = prepInsns.firstNotNullOfOrNull { insn ->
        val mr = (insn as? ReferenceInstruction)?.reference as? MethodReference
        if (mr != null && mr.definingClass == streamType &&
            mr.returnType == STRING && mr.parameterTypes.isEmpty()
        ) mr else null
    } ?: throw PatchException("Stream.getUrl()String not found in BaseExoPlayer")

    val fileStreamDef = mutableClassDefBy(fileStreamType)
    val fileEncryptedFieldName = prepInsns.firstNotNullOfOrNull { insn ->
        val fr = (insn as? ReferenceInstruction)?.reference as? FieldReference
        if (insn.opcode == Opcode.IGET_BOOLEAN && fr != null && fr.definingClass == fileStreamType && fr.type == "Z") fr.name else null
    } ?: fileStreamDef.fields.firstOrNull { it.type == "Z" }?.name
        ?: throw PatchException("Stream\$FileStream encrypted boolean field not found")

    val filePathField = prepInsns.firstNotNullOfOrNull { insn ->
        val fr = (insn as? ReferenceInstruction)?.reference as? FieldReference
        if (insn.opcode == Opcode.IGET_OBJECT && fr != null && fr.definingClass == fileStreamType && fr.type == STRING) fr else null
    } ?: fileStreamDef.fields.firstOrNull { it.type == STRING }
        ?: throw PatchException("Stream\$FileStream path field not found")

    val defPreloaderDef = mutableClassDefBy(defaultPreloaderType)
    val dsProviderField = defPreloaderDef.fields.firstOrNull { it.type == dsProviderType }
        ?: throw PatchException("DefaultExoPlayerPreloader DataSourceFactoryProvider field not found")

    val dsProviderDef = mutableClassDefBy(dsProviderType)
    val dspOfflineCacheField = dsProviderDef.fields.firstOrNull { it.type == offlineCacheType }
        ?: throw PatchException("DataSourceFactoryProvider ExoHlsOfflineCache field not found")
    val dspCreateFactoryMethod = dsProviderDef.methods.firstOrNull {
        it.implementation != null &&
            it.returnType == cacheDsFactoryType &&
            it.parameterTypes.map(CharSequence::toString) == listOf(mediaItemType)
    } ?: throw PatchException("DataSourceFactoryProvider.createFactory(MediaItem) not found")
    val dspCreateInsns = dspCreateFactoryMethod.implementation!!.instructions.toList()

    val dspCreateOfflineFactoryRef = dspCreateInsns.firstNotNullOfOrNull { insn ->
        val mr = (insn as? ReferenceInstruction)?.reference as? MethodReference
        if (mr != null && mr.definingClass == dsProviderType &&
            mr.returnType == cacheDsFactoryType && mr.parameterTypes.isEmpty()
        ) mr else null
    } ?: dsProviderDef.methods.firstOrNull {
        it.implementation != null &&
            it.returnType == cacheDsFactoryType &&
            it.parameterTypes.isEmpty()
    } ?: throw PatchException("DataSourceFactoryProvider.createOfflineFactory() not found")

    val dspDirectFactoryMethod = dsProviderDef.methods.firstOrNull {
        it.returnType == okHttpDsFactoryType && it.parameterTypes.isEmpty()
    } ?: dsProviderDef.methods.firstOrNull {
        it.returnType == dsFactoryType && it.parameterTypes.isEmpty()
    } ?: throw PatchException("DataSourceFactoryProvider.okHttpDataSourceFactory() not found")

    val dsFactoryDef = mutableClassDefBy(dsFactoryType)
    val createDsMethod = dsFactoryDef.methods.firstOrNull {
        it.returnType == dsType && it.parameterTypes.isEmpty() && !AccessFlags.STATIC.isSet(it.accessFlags)
    } ?: throw PatchException("DataSource\$Factory.createDataSource() not found")
      
    val stripQueryUriRef = dspCreateInsns.firstNotNullOfOrNull { insn ->
        val mr = (insn as? ReferenceInstruction)?.reference as? MethodReference
        if (insn.opcode == Opcode.INVOKE_STATIC && mr != null &&
            mr.returnType == "Landroid/net/Uri;" &&
            mr.parameterTypes.map(CharSequence::toString) == listOf("Landroid/net/Uri;")
        ) mr else null
    } ?: throw PatchException("UriExtKt.stripQuery(Uri)Uri not found in DataSourceFactoryProvider")

    val streamingCacheDef = mutableClassDefBy(streamingCacheType)
    val getStreamingSimpleCacheMethod = streamingCacheDef.methods.firstOrNull {
        it.returnType == simpleCacheType && it.parameterTypes.isEmpty()
    } ?: throw PatchException("ExoStreamingCache.getSimpleCache() not found")

    val offlineCacheDef = mutableClassDefBy(offlineCacheType)
    val getOfflineSimpleCacheMethod = offlineCacheDef.methods.firstOrNull {
        it.returnType == simpleCacheType && it.parameterTypes.isEmpty()
    } ?: throw PatchException("ExoHlsOfflineCache.getSimpleCache() not found")

    val hlsExtsDef = mutableClassDefBy(hlsCacheExtsType)

    val buildCacheDsRef: MethodReference = hlsExtsDef.methods.firstNotNullOfOrNull { m ->
        m.implementation?.instructions?.firstNotNullOfOrNull { insn ->
            val mr = (insn as? ReferenceInstruction)?.reference as? MethodReference
            if (mr != null && mr.definingClass == cacheDsFactoryType &&
                mr.returnType == cacheDsType && mr.parameterTypes.isEmpty()
            ) mr else null
        }
    } ?: mutableClassDefBy(cacheDsFactoryType).methods.firstOrNull {
        it.returnType == cacheDsType && it.parameterTypes.isEmpty() && !AccessFlags.STATIC.isSet(it.accessFlags)
    } ?: throw PatchException("CacheDataSource\$Factory.createDataSource() not found")

    val cacheInfoMethod = hlsExtsDef.methods.firstOrNull { m ->
        AccessFlags.STATIC.isSet(m.accessFlags) &&
            m.parameterTypes.map(CharSequence::toString) == listOf(simpleCacheType, STRING) &&
            m.implementation?.instructions?.any { insn ->
                val mr = (insn as? ReferenceInstruction)?.reference as? MethodReference
                mr != null && mr.definingClass == simpleCacheType &&
                    mr.returnType == "J" &&
                    mr.parameterTypes.map(CharSequence::toString) == listOf("J", "J", STRING)
            } == true
    } ?: throw PatchException("HlsCacheExtsKt cache info helper (SimpleCache, String) not found")
    val ciInsns = cacheInfoMethod.implementation!!.instructions.toList()

    val getContentMetaRef = ciInsns.firstNotNullOfOrNull { insn ->
        val mr = (insn as? ReferenceInstruction)?.reference as? MethodReference
        if (mr != null && mr.definingClass == simpleCacheType &&
            mr.returnType == contentMetaType &&
            mr.parameterTypes.map(CharSequence::toString) == listOf(STRING)
        ) mr else null
    } ?: throw PatchException("SimpleCache.getContentMetadata(String) not found")

    val getContentLengthRef = ciInsns.firstNotNullOfOrNull { insn ->
        val mr = (insn as? ReferenceInstruction)?.reference as? MethodReference
        if (mr != null && mr.definingClass == contentMetaType &&
            mr.returnType == "J" && mr.parameterTypes.isEmpty()
        ) mr else null
    } ?: throw PatchException("DefaultContentMetadata.getContentLength()J not found")

    val getCachedBytesRef = ciInsns.firstNotNullOfOrNull { insn ->
        val mr = (insn as? ReferenceInstruction)?.reference as? MethodReference
        if (mr != null && mr.definingClass == simpleCacheType &&
            mr.returnType == "J" &&
            mr.parameterTypes.map(CharSequence::toString) == listOf("J", "J", STRING)
        ) mr else null
    } ?: throw PatchException("SimpleCache.getCachedBytes(JJString)J not found")

    val localCfgField = dspCreateInsns.firstNotNullOfOrNull { insn ->
        val fr = (insn as? ReferenceInstruction)?.reference as? FieldReference
        if (insn.opcode == Opcode.IGET_OBJECT && fr != null &&
            fr.definingClass == mediaItemType && fr.type == localCfgType
        ) fr else null
    } ?: mutableClassDefBy(mediaItemType).fields.firstOrNull { it.type == localCfgType }
        ?: throw PatchException("MediaItem.localConfiguration field not found")

    val localCfgDef = mutableClassDefBy(localCfgType)
    val drmCfgField = localCfgDef.fields.firstOrNull { it.type == drmCfgType }
        ?: throw PatchException("MediaItem\$LocalConfiguration.drmConfiguration field not found")

    bridgeCls.replaceMethodWith(
        name = "isMediaItemDrm",
        params = listOf(OBJECT),
        ret = "Z",
        registerCount = 3,
        smali = """
            instance-of v0, p0, $mediaItemType
            if-eqz v0, :not_drm
            check-cast p0, $mediaItemType
            iget-object v0, p0, $mediaItemType->${localCfgField.name}:$localCfgType
            if-eqz v0, :not_drm
            iget-object v0, v0, $localCfgType->${drmCfgField.name}:$drmCfgType
            if-eqz v0, :not_drm
            const/4 v0, 0x1
            return v0
            :not_drm
            const/4 v0, 0x0
            return v0
        """.trimIndent(),
    )

    bridgeCls.replaceMethodWith(
        name = "getStreamDescriptor",
        params = listOf(OBJECT, OBJECT),
        ret = "[$STRING",
        registerCount = 7,
        smali = """
            const/4 v0, 0x4
            new-array v0, v0, [$STRING
            instance-of v1, p0, $baseType
            if-eqz v1, :ret_empty
            instance-of v1, p1, $playbackItemType
            if-eqz v1, :ret_empty
            check-cast p0, $baseType
            check-cast p1, $playbackItemType
            invoke-virtual {p0, p1}, $baseType->${selectStreamMethod.name}($playbackItemType)$streamType
            move-result-object v1
            if-nez v1, :has_stream
            :ret_empty
            return-object v0

            :has_stream
            invoke-static {v1}, ${isDrmRef.definingClass}->${isDrmRef.name}($streamType)Z
            move-result v2
            if-eqz v2, :not_drm
            const-string v2, "1"
            goto :set_drm
            :not_drm
            const-string v2, "0"
            :set_drm
            const/4 v3, 0x2
            aput-object v2, v0, v3

            instance-of v2, v1, $fileStreamType
            if-eqz v2, :check_web
            check-cast v1, $fileStreamType
            iget-object v2, v1, $fileStreamType->${filePathField.name}:$STRING
            const/4 v3, 0x0
            aput-object v2, v0, v3
            const/4 v3, 0x3
            aput-object v2, v0, v3
            iget-boolean v2, v1, $fileStreamType->$fileEncryptedFieldName:Z
            if-eqz v2, :plain_file
            const-string v2, "file_enc"
            goto :set_file_kind
            :plain_file
            const-string v2, "file"
            :set_file_kind
            const/4 v3, 0x1
            aput-object v2, v0, v3
            return-object v0

            :check_web
            instance-of v2, v1, $webStreamType
            if-eqz v2, :ret_empty
            invoke-virtual {v1}, $streamType->${streamUrlRef.name}()$STRING
            move-result-object v2
            const/4 v3, 0x0
            aput-object v2, v0, v3
            const/4 v3, 0x1
            const-string v4, "web"
            aput-object v4, v0, v3
            if-eqz v2, :ret_empty
            invoke-static {v2}, Landroid/net/Uri;->parse($STRING)Landroid/net/Uri;
            move-result-object v2
            invoke-static {v2}, ${stripQueryUriRef.definingClass}->${stripQueryUriRef.name}(Landroid/net/Uri;)Landroid/net/Uri;
            move-result-object v2
            invoke-virtual {v2}, Landroid/net/Uri;->toString()$STRING
            move-result-object v2
            const/4 v3, 0x3
            aput-object v2, v0, v3
            return-object v0
        """.trimIndent(),
    )

    bridgeCls.replaceMethodWith(
        name = "stripCacheKey",
        params = listOf(STRING),
        ret = STRING,
        registerCount = 3,
        smali = """
            if-nez p0, :valid
            const/4 v0, 0x0
            return-object v0
            :valid
            invoke-static {p0}, Landroid/net/Uri;->parse($STRING)Landroid/net/Uri;
            move-result-object v0
            invoke-static {v0}, ${stripQueryUriRef.definingClass}->${stripQueryUriRef.name}(Landroid/net/Uri;)Landroid/net/Uri;
            move-result-object v0
            invoke-virtual {v0}, Landroid/net/Uri;->toString()$STRING
            move-result-object v0
            return-object v0
        """.trimIndent(),
    )

    bridgeCls.replaceMethodWith(
        name = "getStreamCaches",
        params = listOf(OBJECT, OBJECT),
        ret = "[$OBJECT",
        registerCount = 6,
        smali = """
            const/4 v0, 0x5
            new-array v0, v0, [$OBJECT
            instance-of v1, p0, $baseType
            if-nez v1, :valid_base
            return-object v0
            :valid_base
            check-cast p0, $baseType
            iget-object v1, p0, $baseType->${baseStreamingCacheField.name}:$streamingCacheType
            if-eqz v1, :skip_sc
            invoke-virtual {v1}, $streamingCacheType->${getStreamingSimpleCacheMethod.name}()$simpleCacheType
            move-result-object v1
            const/4 v2, 0x0
            aput-object v1, v0, v2
            :skip_sc
            iget-object v1, p0, $baseType->${preloaderField.name}:$preloaderIfaceType
            instance-of v2, v1, $defaultPreloaderType
            if-eqz v2, :done
            check-cast v1, $defaultPreloaderType
            iget-object v1, v1, $defaultPreloaderType->${dsProviderField.name}:$dsProviderType
            if-eqz v1, :done
            iget-object v2, v1, $dsProviderType->${dspOfflineCacheField.name}:$offlineCacheType
            if-eqz v2, :skip_oc
            invoke-virtual {v2}, $offlineCacheType->${getOfflineSimpleCacheMethod.name}()$simpleCacheType
            move-result-object v2
            const/4 v3, 0x1
            aput-object v2, v0, v3
            :skip_oc
            instance-of v2, p1, $mediaItemType
            if-eqz v2, :skip_fac
            check-cast p1, $mediaItemType
            invoke-virtual {v1, p1}, $dsProviderType->${dspCreateFactoryMethod.name}($mediaItemType)$cacheDsFactoryType
            move-result-object v2
            const/4 v3, 0x2
            aput-object v2, v0, v3
            :skip_fac
            invoke-virtual {v1}, $dsProviderType->${dspCreateOfflineFactoryRef.name}()$cacheDsFactoryType
            move-result-object v2
            const/4 v3, 0x3
            aput-object v2, v0, v3
            invoke-virtual {v1}, $dsProviderType->${dspDirectFactoryMethod.name}()${dspDirectFactoryMethod.returnType}
            move-result-object v2
            const/4 v3, 0x4
            aput-object v2, v0, v3
            :done
            return-object v0
        """.trimIndent(),
    )

    bridgeCls.replaceMethodWith(
        name = "cacheContentLength",
        params = listOf(OBJECT, STRING),
        ret = "J",
        registerCount = 5,
        smali = """
            instance-of v0, p0, $simpleCacheType
            if-eqz v0, :unknown
            if-nez p1, :valid
            :unknown
            const-wide/16 v0, -0x1
            return-wide v0
            :valid
            check-cast p0, $simpleCacheType
            invoke-virtual {p0, p1}, $simpleCacheType->${getContentMetaRef.name}($STRING)$contentMetaType
            move-result-object v0
            if-nez v0, :has_meta
            const-wide/16 v0, -0x1
            return-wide v0
            :has_meta
            invoke-virtual {v0}, $contentMetaType->${getContentLengthRef.name}()J
            move-result-wide v0
            return-wide v0
        """.trimIndent(),
    )

    bridgeCls.replaceMethodWith(
        name = "cacheQuerySpan",
        params = listOf(OBJECT, STRING, "J", "J"),
        ret = "J",
        registerCount = 12,
        smali = """
            instance-of v0, p0, $simpleCacheType
            if-eqz v0, :zero
            if-nez p1, :valid
            :zero
            const-wide/16 v0, 0x0
            return-wide v0
            :valid
            check-cast p0, $simpleCacheType
            move-object v0, p0
            move-wide v1, p2
            move-wide v3, p4
            move-object v5, p1
            invoke-virtual/range { v0 .. v5 }, $simpleCacheType->${getCachedBytesRef.name}(JJ$STRING)J
            move-result-wide v0
            return-wide v0
        """.trimIndent(),
    )

    bridgeCls.replaceMethodWith(
        name = "openStreamInput",
        params = listOf(OBJECT, STRING, "J", "J"),
        ret = "Ljava/io/InputStream;",
        registerCount = 14,
        smali = """
            instance-of v0, p0, $cacheDsFactoryType
            if-eqz v0, :ret_null
            if-nez p1, :valid
            :ret_null
            const/4 v0, 0x0
            return-object v0
            :valid
            check-cast p0, $cacheDsFactoryType
            invoke-virtual {p0}, ${buildCacheDsRef.definingClass}->${buildCacheDsRef.name}()$cacheDsType
            move-result-object v0
            invoke-static {p1}, Landroid/net/Uri;->parse($STRING)Landroid/net/Uri;
            move-result-object v2
            new-instance v1, $dataSpecType
            move-wide v3, p2
            move-wide v5, p4
            invoke-direct/range { v1 .. v6 }, $dataSpecType-><init>(Landroid/net/Uri;JJ)V
            new-instance v2, $dataSpecIsType
            invoke-direct {v2, v0, v1}, $dataSpecIsType-><init>($dsType$dataSpecType)V
            return-object v2
        """.trimIndent(),
    )

      bridgeCls.replaceMethodWith(
        name = "openDirectStreamInput",
        params = listOf(OBJECT, STRING, "J", "J"),
        ret = "Ljava/io/InputStream;",
        registerCount = 14,
        smali = """
            instance-of v0, p0, $dsFactoryType
            if-eqz v0, :ret_null
            if-nez p1, :valid
            :ret_null
            const/4 v0, 0x0
            return-object v0
            :valid
            check-cast p0, $dsFactoryType
            invoke-interface {p0}, $dsFactoryType->${createDsMethod.name}()$dsType
            move-result-object v0
            invoke-static {p1}, Landroid/net/Uri;->parse($STRING)Landroid/net/Uri;
            move-result-object v2
            new-instance v1, $dataSpecType
            move-wide v3, p2
            move-wide v5, p4
            invoke-direct/range { v1 .. v6 }, $dataSpecType-><init>(Landroid/net/Uri;JJ)V
            new-instance v2, $dataSpecIsType
            invoke-direct {v2, v0, v1}, $dataSpecIsType-><init>($dsType$dataSpecType)V
            return-object v2
        """.trimIndent(),
    )

    // When active stream is an encrypted offline FileStream, inspect the alternate slot in PlaybackItem.getStreams()
    // for a non-offline WebStream URL (DRM flag is still preserved and strictly enforced).
    val streamsType = "${SC_ROOT}playback/core/stream/Streams;"
    val getStreamsMethod = mutableClassDefBy(playbackItemType).methods.firstOrNull {
        it.returnType == streamsType && it.parameterTypes.isEmpty()
    }
    val streamFields = mutableClassDefByOrNull(streamsType)?.fields
        ?.filter { it.type == streamType }.orEmpty()

    val fallbackBody = if (getStreamsMethod != null && streamFields.isNotEmpty()) {
        val sb = StringBuilder()
        sb.appendLine("instance-of v0, p0, $playbackItemType")
        sb.appendLine("if-eqz v0, :ret_null")
        sb.appendLine("check-cast p0, $playbackItemType")
        sb.appendLine("invoke-virtual {p0}, $playbackItemType->${getStreamsMethod.name}()$streamsType")
        sb.appendLine("move-result-object v0")
        sb.appendLine("if-eqz v0, :ret_null")
        streamFields.forEachIndexed { idx, field ->
            sb.appendLine("iget-object v1, v0, $streamsType->${field.name}:$streamType")
            sb.appendLine("instance-of v2, v1, $webStreamType")
            sb.appendLine("if-eqz v2, :next_$idx")
            sb.appendLine("invoke-virtual {v1}, $streamType->${streamUrlRef.name}()$STRING")
            sb.appendLine("move-result-object v2")
            sb.appendLine("if-eqz v2, :next_$idx")
            sb.appendLine("const/4 v3, 0x4")
            sb.appendLine("new-array v3, v3, [$STRING")
            sb.appendLine("const/4 v4, 0x0")
            sb.appendLine("aput-object v2, v3, v4")
            sb.appendLine("invoke-static {v1}, ${isDrmRef.definingClass}->${isDrmRef.name}($streamType)Z")
            sb.appendLine("move-result v4")
            sb.appendLine("if-eqz v4, :not_drm_$idx")
            sb.appendLine("const-string v1, \"1\"")
            sb.appendLine("goto :put_drm_$idx")
            sb.appendLine(":not_drm_$idx")
            sb.appendLine("const-string v1, \"0\"")
            sb.appendLine(":put_drm_$idx")
            sb.appendLine("const/4 v4, 0x2")
            sb.appendLine("aput-object v1, v3, v4")
            sb.appendLine("const-string v1, \"web\"")
            sb.appendLine("const/4 v4, 0x1")
            sb.appendLine("aput-object v1, v3, v4")
            sb.appendLine("invoke-static {v2}, Landroid/net/Uri;->parse($STRING)Landroid/net/Uri;")
            sb.appendLine("move-result-object v1")
            sb.appendLine("invoke-static {v1}, ${stripQueryUriRef.definingClass}->${stripQueryUriRef.name}(Landroid/net/Uri;)Landroid/net/Uri;")
            sb.appendLine("move-result-object v1")
            sb.appendLine("invoke-virtual {v1}, Landroid/net/Uri;->toString()$STRING")
            sb.appendLine("move-result-object v1")
            sb.appendLine("const/4 v4, 0x3")
            sb.appendLine("aput-object v1, v3, v4")
            sb.appendLine("return-object v3")
            sb.appendLine(":next_$idx")
        }
        sb.appendLine(":ret_null")
        sb.appendLine("const/4 v0, 0x0")
        sb.appendLine("return-object v0")
        sb.toString()
    } else {
        "const/4 v0, 0x0\nreturn-object v0"
    }

    bridgeCls.replaceMethodWith(
        name = "getWebStreamFallback",
        params = listOf(OBJECT),
        ret = "[$STRING",
        registerCount = 6,
        smali = fallbackBody,
    )

    val exoPlayerType = "Landroidx/media3/exoplayer/ExoPlayer;"
    val playerType = "Landroidx/media3/common/Player;"
    if (!AccessFlags.PUBLIC.isSet(prepareMethod.accessFlags)) {
        throw PatchException("BaseExoPlayer.prepare(ExoPlayer, PlaybackItem) is not public")
    }
    val pauseMethod = baseDef.methods.single { it.name == "pause" && it.parameterTypes.isEmpty() }
    val setPlayWhenReadyRef = pauseMethod.implementation!!.instructions.firstNotNullOfOrNull { insn ->
        val mr = (insn as? ReferenceInstruction)?.reference as? MethodReference
        if (mr != null && mr.definingClass == playerType && mr.returnType == "V" &&
            mr.parameterTypes.map(CharSequence::toString) == listOf("Z")
        ) mr else null
    } ?: throw PatchException("Player.setPlayWhenReady(Z)V not found")

    bridgeCls.replaceMethodWith(
        name = "prepareExoWithPlaybackItem",
        params = listOf(OBJECT, OBJECT, OBJECT),
        ret = "Z",
        registerCount = 6,
        smali = """
            instance-of v0, p0, $baseType
            if-eqz v0, :fail
            instance-of v0, p1, $exoPlayerType
            if-eqz v0, :fail
            instance-of v0, p2, $playbackItemType
            if-eqz v0, :fail
            check-cast p0, $baseType
            check-cast p1, $exoPlayerType
            check-cast p2, $playbackItemType
            invoke-virtual {p0, p2}, $baseType->${selectStreamMethod.name}($playbackItemType)$streamType
            move-result-object v0
            instance-of v1, v0, $webStreamType
            if-nez v1, :ok_stream
            instance-of v1, v0, $fileStreamType
            if-nez v1, :ok_stream
            :fail
            const/4 v0, 0x0
            return v0
            :ok_stream
            invoke-virtual {p0, p1, p2}, $baseType->${prepareMethod.name}($exoPlayerType$playbackItemType)V
            const/4 v0, 0x0
            invoke-interface {p1, v0}, $playerType->${setPlayWhenReadyRef.name}(Z)V
            const/4 v0, 0x1
            return v0
        """.trimIndent(),
    )
}

private fun BytecodePatchContext.rewriteOnlineStreamFallbackStubs(bridgeCls: MutableClass) {
    val playbackItemType = "${SC_ROOT}playback/core/PlaybackItem;"
    val playbackItemOpsCls = "${SC_ROOT}playback/PlaybackItemOperations;"
    val playbackItemOpsTrack1Cls = "${SC_ROOT}playback/PlaybackItemOperations\$playbackItemForTrack\$1;"
    val trackRepoCls = "${SC_ROOT}foundation/domain/tracks/TrackRepository;"
    val itemRepoCls = "${SC_ROOT}playback/PlaybackItemRepository;"
    val foundCls = "${SC_ROOT}foundation/domain/repository/SingleItemResponse\$Found;"
    val trackCls = "${SC_ROOT}foundation/domain/tracks/Track;"
    val trackUrnCls = "${SC_ROOT}foundation/domain/TrackUrn;"
    val urnCls = "${SC_ROOT}foundation/domain/Urn;"
    val sourceInfoCls = "${SC_ROOT}foundation/attribution/TrackSourceInfo;"
    val loadStrategyCls = "${SC_ROOT}foundation/domain/repository/LoadStrategy;"
    val obsCls = "Lio/reactivex/rxjava3/core/Observable;"
    val observerCls = "Lio/reactivex/rxjava3/core/Observer;"
    val maybeCls = "Lio/reactivex/rxjava3/core/Maybe;"
    val maybeObserverCls = "Lio/reactivex/rxjava3/core/MaybeObserver;"

    val opsDef = mutableClassDefByOrNull(playbackItemOpsCls)
        ?: throw PatchException("PlaybackItemOperations not found")
    val track1Def = mutableClassDefByOrNull(playbackItemOpsTrack1Cls)
        ?: throw PatchException("PlaybackItemOperations\$playbackItemForTrack\$1 not found")
    val piDef = mutableClassDefByOrNull(playbackItemType)
        ?: throw PatchException("PlaybackItem not found")
    val trackRepoDef = mutableClassDefByOrNull(trackRepoCls)
        ?: throw PatchException("TrackRepository not found")
    val obsDef = mutableClassDefByOrNull(obsCls)
        ?: throw PatchException("RxJava Observable not found")
    val maybeDef = mutableClassDefByOrNull(maybeCls)
        ?: throw PatchException("RxJava Maybe not found")

    val trackRepoField = opsDef.fields.firstOrNull { it.type == trackRepoCls }
        ?: throw PatchException("PlaybackItemOperations TrackRepository field not found")
    val itemRepoField = opsDef.fields.firstOrNull { it.type == itemRepoCls }
        ?: throw PatchException("PlaybackItemOperations PlaybackItemRepository field not found")

    val getUrnMethod = piDef.methods.firstOrNull { it.returnType == urnCls && it.parameterTypes.isEmpty() }
        ?: throw PatchException("PlaybackItem.getUrn() not found")
    val getSourceInfoMethod = piDef.methods.firstOrNull { it.returnType == sourceInfoCls && it.parameterTypes.isEmpty() }
        ?: throw PatchException("PlaybackItem.getTrackSourceInfo() not found")

    val trackMethod = trackRepoDef.methods.firstOrNull {
        it.parameterTypes.map(CharSequence::toString) == listOf(trackUrnCls, loadStrategyCls) &&
            it.returnType == obsCls
    } ?: throw PatchException("TrackRepository.track(TrackUrn, LoadStrategy) not found")

    val itemRepoOnlineMethod = track1Def.methods.firstNotNullOfOrNull { m ->
        m.implementation?.instructions?.firstNotNullOfOrNull { insn ->
            val mr = (insn as? ReferenceInstruction)?.reference as? MethodReference
            if (mr != null && mr.definingClass == itemRepoCls &&
                mr.parameterTypes.map(CharSequence::toString) == listOf("J", sourceInfoCls, trackCls) &&
                mr.returnType.contains("Maybe")
            ) mr else null
        }
    } ?: throw PatchException("PlaybackItemRepository.onlineItem(J, TrackSourceInfo, Track) not found")

    // Must be PUBLIC and non-ABSTRACT so we pick subscribe(...), never protected abstract subscribeActual(...).
    val obsSubscribeMethod = obsDef.methods.firstOrNull {
        AccessFlags.PUBLIC.isSet(it.accessFlags) &&
            !AccessFlags.ABSTRACT.isSet(it.accessFlags) &&
            it.parameterTypes.map(CharSequence::toString) == listOf(observerCls) &&
            it.returnType == "V"
    } ?: throw PatchException("Observable.subscribe(Observer) not found")

    val maybeSubscribeMethod = maybeDef.methods.firstOrNull {
        AccessFlags.PUBLIC.isSet(it.accessFlags) &&
            !AccessFlags.ABSTRACT.isSet(it.accessFlags) &&
            it.parameterTypes.map(CharSequence::toString) == listOf(maybeObserverCls) &&
            it.returnType == "V"
    } ?: throw PatchException("Maybe.subscribe(MaybeObserver) not found")

    bridgeCls.replaceMethodWith(
        name = "extractItemSourceInfo",
        params = listOf(OBJECT),
        ret = OBJECT,
        registerCount = 3,
        smali = """
            instance-of v0, p0, $playbackItemType
            if-eqz v0, :ret_null
            check-cast p0, $playbackItemType
            invoke-virtual {p0}, $playbackItemType->${getSourceInfoMethod.name}()$sourceInfoCls
            move-result-object v0
            return-object v0
            :ret_null
            const/4 v0, 0x0
            return-object v0
        """.trimIndent(),
    )

    bridgeCls.replaceMethodWith(
        name = "extractItemTrackUrn",
        params = listOf(OBJECT),
        ret = OBJECT,
        registerCount = 3,
        smali = """
            instance-of v0, p0, $playbackItemType
            if-eqz v0, :ret_null
            check-cast p0, $playbackItemType
            invoke-virtual {p0}, $playbackItemType->${getUrnMethod.name}()$urnCls
            move-result-object v0
            instance-of v1, v0, $trackUrnCls
            if-eqz v1, :ret_null
            return-object v0
            :ret_null
            const/4 v0, 0x0
            return-object v0
        """.trimIndent(),
    )

    bridgeCls.replaceMethodWith(
        name = "fetchTrackObservable",
        params = listOf(OBJECT, OBJECT),
        ret = OBJECT,
        registerCount = 4,
        smali = """
            instance-of v0, p0, $playbackItemOpsCls
            if-eqz v0, :ret_null
            instance-of v0, p1, $trackUrnCls
            if-eqz v0, :ret_null
            check-cast p0, $playbackItemOpsCls
            check-cast p1, $trackUrnCls
            iget-object v0, p0, $playbackItemOpsCls->${trackRepoField.name}:$trackRepoCls
            if-eqz v0, :ret_null
            sget-object v1, $loadStrategyCls->SYNC_MISSING:$loadStrategyCls
            invoke-interface {v0, p1, v1}, $trackRepoCls->${trackMethod.name}($trackUrnCls$loadStrategyCls)$obsCls
            move-result-object v0
            return-object v0
            :ret_null
            const/4 v0, 0x0
            return-object v0
        """.trimIndent(),
    )

    bridgeCls.replaceMethodWith(
        name = "unwrapFoundTrack",
        params = listOf(OBJECT),
        ret = OBJECT,
        registerCount = 3,
        smali = """
            instance-of v0, p0, $foundCls
            if-eqz v0, :ret_null
            check-cast p0, $foundCls
            invoke-virtual {p0}, $foundCls->getItem()$OBJECT
            move-result-object v0
            instance-of v1, v0, $trackCls
            if-eqz v1, :ret_null
            check-cast v0, $trackCls
            invoke-virtual {v0}, $trackCls->getBlocked()Z
            move-result v1
            if-nez v1, :ret_null
            return-object v0
            :ret_null
            const/4 v0, 0x0
            return-object v0
        """.trimIndent(),
    )

    bridgeCls.replaceMethodWith(
        name = "fetchOnlinePlaybackItemMaybe",
        params = listOf(OBJECT, OBJECT, OBJECT),
        ret = OBJECT,
        registerCount = 8,
        smali = """
            instance-of v0, p0, $playbackItemOpsCls
            if-eqz v0, :ret_null
            instance-of v0, p1, $sourceInfoCls
            if-eqz v0, :ret_null
            instance-of v0, p2, $trackCls
            if-eqz v0, :ret_null
            check-cast p0, $playbackItemOpsCls
            iget-object v0, p0, $playbackItemOpsCls->${itemRepoField.name}:$itemRepoCls
            if-eqz v0, :ret_null
            const-wide/16 v1, 0x0
            move-object v3, p1
            move-object v4, p2
            invoke-virtual/range { v0 .. v4 }, $itemRepoCls->${itemRepoOnlineMethod.name}(J$sourceInfoCls$trackCls)${itemRepoOnlineMethod.returnType}
            move-result-object v0
            return-object v0
            :ret_null
            const/4 v0, 0x0
            return-object v0
        """.trimIndent(),
    )

    bridgeCls.replaceMethodWith(
        name = "subscribeObservable",
        params = listOf(OBJECT, OBJECT),
        ret = "V",
        registerCount = 4,
        smali = """
            instance-of v0, p0, $obsCls
            if-eqz v0, :done
            instance-of v0, p1, $observerCls
            if-eqz v0, :done
            check-cast p0, $obsCls
            check-cast p1, $observerCls
            invoke-virtual {p0, p1}, $obsCls->${obsSubscribeMethod.name}($observerCls)V
            :done
            return-void
        """.trimIndent(),
    )

    bridgeCls.replaceMethodWith(
        name = "subscribeMaybe",
        params = listOf(OBJECT, OBJECT),
        ret = "V",
        registerCount = 4,
        smali = """
            instance-of v0, p0, $maybeCls
            if-eqz v0, :done
            instance-of v0, p1, $maybeObserverCls
            if-eqz v0, :done
            check-cast p0, $maybeCls
            check-cast p1, $maybeObserverCls
            invoke-virtual {p0, p1}, $maybeCls->${maybeSubscribeMethod.name}($maybeObserverCls)V
            :done
            return-void
        """.trimIndent(),
    )

    bridgeCls.replaceMethodWith(
        name = "getRxObserverClasses",
        params = emptyList(),
        ret = "[Ljava/lang/Class;",
        registerCount = 3,
        smali = """
            const/4 v0, 0x2
            new-array v0, v0, [Ljava/lang/Class;
            const/4 v1, 0x0
            const-class v2, $observerCls
            aput-object v2, v0, v1
            const/4 v1, 0x1
            const-class v2, $maybeObserverCls
            aput-object v2, v0, v1
            return-object v0
        """.trimIndent(),
    )
}

private fun BytecodePatchContext.hookPlaybackItemOperations() {
    val cls = mutableClassDefByOrNull("${SC_ROOT}playback/PlaybackItemOperations;") ?: return
    cls.methods.filter { it.name == "<init>" && it.implementation != null }.forEach { ctor ->
        ctor.insertBeforeEveryReturnVoid(
            "invoke-static/range { p0 .. p0 }, $BRIDGE->setPlaybackItemOperations($OBJECT)V",
        )
    }
}

private fun BytecodePatchContext.rewriteTrackPageStubs(bridgeCls: MutableClass) {
    val playerTrackStateCls = "${SC_ROOT}playback/ui/PlayerTrackState;"
    val trackItemCls = "${SC_ROOT}foundation/domain/tracks/TrackItem;"
    val stateDef = mutableClassDefByOrNull(playerTrackStateCls) ?: return
    val trackItemField = stateDef.fields.singleOrNull { it.type == trackItemCls } ?: return
    val stateToString = stateDef.methods.firstOrNull {
        it.name == "toString" && it.returnType == STRING && it.parameterTypes.isEmpty() && it.implementation != null
    } ?: return

    var armed = false
    var isCurrentField: FieldReference? = null
    for (insn in stateToString.implementation!!.instructions) {
        if (((insn as? ReferenceInstruction)?.reference as? StringReference)?.string?.contains(", isCurrentTrack=") == true) {
            armed = true
        }
        if (armed && insn.opcode == Opcode.IGET_BOOLEAN) {
            val f = (insn as? ReferenceInstruction)?.reference as? FieldReference
            if (f != null && f.definingClass == playerTrackStateCls && f.type == "Z") {
                isCurrentField = f
                break
            }
        }
    }
    if (isCurrentField == null) return

    bridgeCls.replaceMethodWith(
        name = "extractTrackItem",
        params = listOf(OBJECT),
        ret = OBJECT,
        registerCount = 3,
        smali = """
            instance-of v0, p0, $playerTrackStateCls
            if-eqz v0, :ret_null
            check-cast p0, $playerTrackStateCls
            iget-object v0, p0, $playerTrackStateCls->${trackItemField.name}:$trackItemCls
            return-object v0
            :ret_null
            const/4 v0, 0x0
            return-object v0
        """.trimIndent(),
    )

    bridgeCls.replaceMethodWith(
        name = "extractIsCurrentTrack",
        params = listOf(OBJECT),
        ret = "Z",
        registerCount = 3,
        smali = """
            instance-of v0, p0, $playerTrackStateCls
            if-eqz v0, :ret_false
            check-cast p0, $playerTrackStateCls
            iget-boolean v0, p0, $playerTrackStateCls->${isCurrentField.name}:Z
            return v0
            :ret_false
            const/4 v0, 0x0
            return v0
        """.trimIndent(),
    )

    bridgeCls.replaceMethodWith(
        name = "extractTrackDuration",
        params = listOf(OBJECT),
        ret = "J",
        registerCount = 4,
        smali = """
            instance-of v0, p0, $trackItemCls
            if-eqz v0, :ret_zero
            check-cast p0, $trackItemCls
            invoke-virtual {p0}, $trackItemCls->getFullDuration()J
            move-result-wide v0
            return-wide v0
            :ret_zero
            const-wide/16 v0, 0x0
            return-wide v0
        """.trimIndent(),
    )

    val urnCls = "${SC_ROOT}foundation/domain/TrackUrn;"
    bridgeCls.replaceMethodWith(
        name = "extractTrackUrn",
        params = listOf(OBJECT),
        ret = STRING,
        registerCount = 3,
        smali = """
            instance-of v0, p0, $trackItemCls
            if-eqz v0, :ret_null
            check-cast p0, $trackItemCls
            invoke-virtual {p0}, $trackItemCls->getUrn()$urnCls
            move-result-object v0
            if-eqz v0, :ret_null
            invoke-virtual {v0}, Ljava/lang/Object;->toString()$STRING
            move-result-object v0
            return-object v0
            :ret_null
            const/4 v0, 0x0
            return-object v0
        """.trimIndent(),
    )

    bridgeCls.replaceMethodWith(
        name = "extractTrackTitle",
        params = listOf(OBJECT),
        ret = STRING,
        registerCount = 3,
        smali = """
            instance-of v0, p0, $trackItemCls
            if-eqz v0, :ret_null
            check-cast p0, $trackItemCls
            invoke-virtual {p0}, $trackItemCls->getTitle()$STRING
            move-result-object v0
            return-object v0
            :ret_null
            const/4 v0, 0x0
            return-object v0
        """.trimIndent(),
    )
}

private fun BytecodePatchContext.rewriteQueueStubs(bridgeCls: MutableClass) {
    val qmType = "${SC_ROOT}features/playqueue/PlayQueueManager;"
    val pqType = "${SC_ROOT}foundation/playqueue/PlayQueue;"
    val repeatType = "${SC_ROOT}foundation/domain/playqueue/RepeatMode;"

    val qmDef = mutableClassDefByOrNull(qmType) ?: throw PatchException("PlayQueueManager not found")
    val getQueueMethod = qmDef.methods.single {
        it.returnType == pqType && it.parameterTypes.isEmpty() && !AccessFlags.STATIC.isSet(it.accessFlags)
    }

    bridgeCls.replaceMethodWith(
        name = "getPlayQueue",
        params = listOf(OBJECT),
        ret = OBJECT,
        registerCount = 3,
        smali = """
            check-cast p0, $qmType
            invoke-virtual {p0}, $qmType->${getQueueMethod.name}()$pqType
            move-result-object v0
            return-object v0
        """.trimIndent(),
    )

    bridgeCls.replaceMethodWith(
        name = "getQueuePosition",
        params = listOf(OBJECT),
        ret = "I",
        registerCount = 3,
        smali = """
            check-cast p0, $pqType
            invoke-virtual {p0}, $pqType->getCurrentPosition()I
            move-result v0
            return v0
        """.trimIndent(),
    )

    bridgeCls.replaceMethodWith(
        name = "getQueueSize",
        params = listOf(OBJECT),
        ret = "I",
        registerCount = 3,
        smali = """
            check-cast p0, $pqType
            invoke-virtual {p0}, $pqType->size()I
            move-result v0
            return v0
        """.trimIndent(),
    )

    bridgeCls.replaceMethodWith(
        name = "getQueueRepeatName",
        params = listOf(OBJECT),
        ret = STRING,
        registerCount = 3,
        smali = """
            check-cast p0, $pqType
            invoke-virtual {p0}, $pqType->getRepeatMode()$repeatType
            move-result-object v0
            invoke-virtual {v0}, Ljava/lang/Enum;->name()$STRING
            move-result-object v0
            return-object v0
        """.trimIndent(),
    )

    val urnType = "${SC_ROOT}foundation/domain/Urn;"
    val trackUrnType = "${SC_ROOT}foundation/domain/TrackUrn;"
    bridgeCls.replaceMethodWith(
        name = "getQueueTrackUrnAt",
        params = listOf(OBJECT, "I"),
        ret = OBJECT,
        registerCount = 5,
        smali = """
            instance-of v0, p0, $pqType
            if-eqz v0, :ret_null
            check-cast p0, $pqType
            if-ltz p1, :ret_null
            invoke-virtual {p0}, $pqType->size()I
            move-result v0
            if-ge p1, v0, :ret_null
            invoke-virtual {p0, p1}, $pqType->getUrn(I)$urnType
            move-result-object v0
            instance-of v1, v0, $trackUrnType
            if-eqz v1, :ret_null
            return-object v0
            :ret_null
            const/4 v0, 0x0
            return-object v0
        """.trimIndent(),
    )
}

private fun BytecodePatchContext.hookSonicWithWsola(
    processorChainCls: MutableClass,
    audioFormatType: String,
) {
    val sonicType = processorChainCls.fields.firstOrNull { it.type.contains("Sonic") }?.type
        ?: "Landroidx/media3/common/audio/SonicAudioProcessor;"
    val sonicCls = mutableClassDefByOrNull(sonicType)
        ?: throw PatchException("SonicAudioProcessor not found: $sonicType")

    val fmtDef = mutableClassDefByOrNull(audioFormatType)
        ?: throw PatchException("Missing AudioFormat: $audioFormatType")
    val toStrInsns = fmtDef.methods.first { it.name == "toString" && it.implementation != null }
        .implementation!!.instructions.toList()
    fun findFmtField(marker: String): FieldReference {
        val sIdx = toStrInsns.indexOfFirst {
            it.opcode == Opcode.CONST_STRING &&
                ((it as? ReferenceInstruction)?.reference as? StringReference)?.string?.contains(marker) == true
        }
        for (i in sIdx + 1..minOf(sIdx + 8, toStrInsns.lastIndex)) {
            if (toStrInsns[i].opcode == Opcode.IGET) {
                return (toStrInsns[i] as ReferenceInstruction).reference as FieldReference
            }
        }
        throw PatchException("AudioFormat field for '$marker' not found")
    }
    val srField = findFmtField("sampleRate=")
    val chField = findFmtField("channelCount=")
    val encField = findFmtField("encoding=")

    val wsolaCls = mutableClassDefBy(WSOLA_BRIDGE)
    wsolaCls.replaceMethodWith(
        name = "readFormatSampleRate",
        params = listOf(OBJECT),
        ret = "I",
        registerCount = 3,
        smali = """
            check-cast p0, $audioFormatType
            iget v0, p0, ${srField.definingClass}->${srField.name}:I
            return v0
        """.trimIndent(),
    )
    wsolaCls.replaceMethodWith(
        name = "readFormatChannels",
        params = listOf(OBJECT),
        ret = "I",
        registerCount = 3,
        smali = """
            check-cast p0, $audioFormatType
            iget v0, p0, ${chField.definingClass}->${chField.name}:I
            return v0
        """.trimIndent(),
    )
    wsolaCls.replaceMethodWith(
        name = "readFormatEncoding",
        params = listOf(OBJECT),
        ret = "I",
        registerCount = 3,
        smali = """
            check-cast p0, $audioFormatType
            iget v0, p0, ${encField.definingClass}->${encField.name}:I
            return v0
        """.trimIndent(),
    )

    val isActiveMethod = sonicCls.methods.single { it.name == "isActive" && it.parameterTypes.isEmpty() }
    val sonicFloatIgets = isActiveMethod.implementation!!.instructions
        .filter { it.opcode == Opcode.IGET }
        .map { (it as ReferenceInstruction).reference as FieldReference }
        .filter { it.definingClass == sonicType && it.type == "F" }
        .distinctBy { it.name }
    if (sonicFloatIgets.size < 2) {
        throw PatchException("SonicAudioProcessor speed/pitch fields not found")
    }
    val speedField = sonicFloatIgets[0].name
    val pitchField = sonicFloatIgets[1].name

    sonicCls.methods.single {
        it.parameterTypes.map(CharSequence::toString) == listOf(audioFormatType) && it.returnType == audioFormatType
    }.addInstruction(0, "invoke-static/range { p0 .. p1 }, $WSOLA_BRIDGE->onConfigure($OBJECT$OBJECT)V")

    sonicCls.methods.single {
        it.parameterTypes.size == 1 && it.returnType == "V" &&
            it.parameterTypes[0].startsWith("L") &&
            it.parameterTypes[0].toString() != "Ljava/nio/ByteBuffer;" &&
            it.parameterTypes[0].toString() != audioFormatType
    }.addInstructions(
        0,
        """
            move-object/from16 v0, p0
            iget v1, v0, $sonicType->$speedField:F
            invoke-static/range { v0 .. v1 }, $WSOLA_BRIDGE->onSetSpeed(${OBJECT}F)V
            iget v1, v0, $sonicType->$pitchField:F
            invoke-static/range { v0 .. v1 }, $WSOLA_BRIDGE->onSetPitch(${OBJECT}F)V
            invoke-static/range { v0 .. v0 }, $WSOLA_BRIDGE->onFlush($OBJECT)V
        """.trimIndent(),
    )

    sonicCls.methods.single { it.name == "reset" && it.parameterTypes.isEmpty() }
        .addInstruction(0, "invoke-static/range { p0 .. p0 }, $WSOLA_BRIDGE->onReset($OBJECT)V")

    sonicCls.methods.single {
        it.parameterTypes.map(CharSequence::toString) == listOf("Ljava/nio/ByteBuffer;") && it.returnType == "V"
    }.apply {
        addInstructionsWithLabels(
            0,
            """
                invoke-static/range { p0 .. p0 }, $WSOLA_BRIDGE->shouldIntercept($OBJECT)Z
                move-result v0
                if-eqz v0, :wsola_orig_queue
                invoke-static/range { p0 .. p1 }, $WSOLA_BRIDGE->queueInput(${OBJECT}Ljava/nio/ByteBuffer;)V
                return-void
            """.trimIndent(),
            ExternalLabel("wsola_orig_queue", getInstruction(0)),
        )
    }

    sonicCls.methods.single {
        it.parameterTypes.isEmpty() && it.returnType == "V" &&
            it.name != "reset" && it.name != "flush" && it.name != "<init>"
    }.apply {
        addInstructionsWithLabels(
            0,
            """
                invoke-static/range { p0 .. p0 }, $WSOLA_BRIDGE->shouldIntercept($OBJECT)Z
                move-result v0
                if-eqz v0, :wsola_orig_eos
                invoke-static/range { p0 .. p0 }, $WSOLA_BRIDGE->queueEndOfStream($OBJECT)V
                return-void
            """.trimIndent(),
            ExternalLabel("wsola_orig_eos", getInstruction(0)),
        )
    }

    sonicCls.methods.single {
        it.parameterTypes.isEmpty() && it.returnType == "Ljava/nio/ByteBuffer;"
    }.apply {
        addInstructionsWithLabels(
            0,
            """
                invoke-static/range { p0 .. p0 }, $WSOLA_BRIDGE->shouldIntercept($OBJECT)Z
                move-result v0
                if-eqz v0, :wsola_orig_out
                invoke-static/range { p0 .. p0 }, $WSOLA_BRIDGE->getOutput($OBJECT)Ljava/nio/ByteBuffer;
                move-result-object v0
                return-object v0
            """.trimIndent(),
            ExternalLabel("wsola_orig_out", getInstruction(0)),
        )
    }

    sonicCls.methods.single {
        it.parameterTypes.isEmpty() && it.returnType == "Z" && it.name != "isActive"
    }.apply {
        addInstructionsWithLabels(
            0,
            """
                invoke-static/range { p0 .. p0 }, $WSOLA_BRIDGE->shouldIntercept($OBJECT)Z
                move-result v0
                if-eqz v0, :wsola_orig_ended
                invoke-static/range { p0 .. p0 }, $WSOLA_BRIDGE->isEnded($OBJECT)Z
                move-result v0
                return v0
            """.trimIndent(),
            ExternalLabel("wsola_orig_ended", getInstruction(0)),
        )
    }

    sonicCls.methods.single { m ->
        m.parameterTypes.map(CharSequence::toString) == listOf("J") &&
            m.returnType == "J" &&
            m.implementation?.instructions?.any {
                it.opcode == Opcode.MUL_DOUBLE || it.opcode == Opcode.MUL_DOUBLE_2ADDR
            } == true
    }.apply {
        addInstructionsWithLabels(
            0,
            """
                invoke-static/range { p0 .. p0 }, $WSOLA_BRIDGE->shouldIntercept($OBJECT)Z
                move-result v0
                if-eqz v0, :wsola_orig_dur
                invoke-static/range { p0 .. p2 }, $WSOLA_BRIDGE->getMediaDuration(${OBJECT}J)J
                move-result-wide v0
                return-wide v0
            """.trimIndent(),
            ExternalLabel("wsola_orig_dur", getInstruction(0)),
        )
    }
}

private fun BytecodePatchContext.hookBaseExoPlayer() {
    val baseType = "${SC_ROOT}exoplayer/BaseExoPlayer;"
    val baseCls = mutableClassDefBy(baseType)
    val exoPlayerType = "Landroidx/media3/exoplayer/ExoPlayer;"
    val playbackItemType = "${SC_ROOT}playback/core/PlaybackItem;"

    val getExoMethod = baseCls.methods.single {
        !AccessFlags.ABSTRACT.isSet(it.accessFlags) && it.returnType == exoPlayerType && it.parameterTypes.isEmpty()
    }
    val lazyField = baseCls.fields.single { it.type == "Lkotlin/Lazy;" }
    baseCls.replaceMethodWith(
        name = getExoMethod.name,
        params = emptyList(),
        ret = exoPlayerType,
        accessFlags = getExoMethod.accessFlags,
        registerCount = 3,
        smali = """
            invoke-static {p0}, $BRIDGE->getExoPlayerOverride($OBJECT)$OBJECT
            move-result-object v0
            if-eqz v0, :use_lazy
            check-cast v0, $exoPlayerType
            return-object v0
            :use_lazy
            iget-object v0, p0, $baseType->${lazyField.name}:Lkotlin/Lazy;
            invoke-interface {v0}, Lkotlin/Lazy;->getValue()$OBJECT
            move-result-object v0
            check-cast v0, $exoPlayerType
            return-object v0
        """.trimIndent(),
    )

    val playMethod = baseCls.methods.single {
        it.returnType == "V" && it.parameterTypes.map(CharSequence::toString) == listOf(playbackItemType)
    }
    if (playMethod.implementation!!.registerCount < 3) {
        throw PatchException("BaseExoPlayer.play lacks a local register")
    }
    // Must run before the handoff check, so its early return-void skips onAfterPlay.
    playMethod.insertBeforeEveryReturnVoid("invoke-static/range { p0 .. p0 }, $BRIDGE->onAfterPlay($OBJECT)V")
    playMethod.addInstructionsWithLabels(
        0,
        """
            invoke-static/range { p0 .. p1 }, $BRIDGE->onPlayOrConsumeHandoff($OBJECT$OBJECT)Z
            move-result v0
            if-eqz v0, :morphe_run_play
            return-void
        """.trimIndent(),
        ExternalLabel("morphe_run_play", playMethod.getInstruction(0)),
    )

    baseCls.methods.singleOrNull {
        it.returnType == "V" && it.parameterTypes.map(CharSequence::toString) == listOf("F")
    }?.insertBeforeEveryReturnVoid("invoke-static/range { p0 .. p0 }, $BRIDGE->onNativeSetPlaybackSpeed($OBJECT)V")

    baseCls.methods.singleOrNull {
        it.returnType == "V" && it.parameterTypes.map(CharSequence::toString) == listOf("J")
    }?.addInstructions(
        0,
        """
            invoke-static/range { p0 .. p2 }, $BRIDGE->clampAndNotifySeek(${OBJECT}J)J
            move-result-wide p1
        """.trimIndent(),
    )

    baseCls.methods.singleOrNull { it.name == "pause" && it.parameterTypes.isEmpty() }?.addInstruction(
        0, "invoke-static/range { p0 .. p0 }, $BRIDGE->onPause($OBJECT)V",
    )
    baseCls.methods.singleOrNull { it.name == "resume" && it.parameterTypes.isEmpty() }?.addInstruction(
        0, "invoke-static/range { p0 .. p0 }, $BRIDGE->onResume($OBJECT)V",
    )
    baseCls.methods.singleOrNull { it.name == "stop" && it.parameterTypes.isEmpty() }?.addInstruction(
        0, "invoke-static/range { p0 .. p0 }, $BRIDGE->onStop($OBJECT)V",
    )
    baseCls.methods.singleOrNull { it.name == "destroy" && it.parameterTypes.isEmpty() }?.addInstruction(
        0, "invoke-static/range { p0 .. p0 }, $BRIDGE->onDestroy($OBJECT)V",
    )

    val listenerCls = mutableClassDefBy("${SC_ROOT}exoplayer/BaseExoPlayer\$exoPlayerEventListener\$1;")
    listenerCls.methods.single {
        it.name == "onPlayerStateChanged" && it.parameterTypes.map(CharSequence::toString) == listOf("Z", "I")
    }.addInstruction(
        0, "invoke-static/range { p0 .. p2 }, $BRIDGE->onPlayerStateChanged(${OBJECT}ZI)V",
    )
}

private fun BytecodePatchContext.hookLocalPlaybackProgress() {
    val lpCls = mutableClassDefBy("${SC_ROOT}playback/players/playback/local/LocalPlayback;")
    val peType = "${SC_ROOT}playback/core/event/ProgressChangeEvent;"
    lpCls.methods.single {
        it.implementation != null && it.returnType == "V" &&
            it.parameterTypes.map(CharSequence::toString) == listOf(peType)
    }.addInstruction(0, "invoke-static/range { p1 .. p1 }, $BRIDGE->onProgressEvent($OBJECT)V")
}

private fun BytecodePatchContext.hookPlayQueueManager() {
    val qmCls = mutableClassDefByOrNull("${SC_ROOT}features/playqueue/PlayQueueManager;") ?: return
    val ctor = qmCls.methods.firstOrNull { it.name == "<init>" && it.implementation != null } ?: return
    ctor.insertBeforeEveryReturnVoid("invoke-static/range { p0 .. p0 }, $BRIDGE->setQueueManager($OBJECT)V")
}

private fun BytecodePatchContext.hookMediaMetadata() {
    val metaCompat = "Landroid/support/v4/media/MediaMetadataCompat;"
    classDefForEach { cls ->
        if (!cls.type.startsWith("${SC_ROOT}playback/")) return@classDefForEach
        val hasMeta = cls.methods.any {
            !AccessFlags.STATIC.isSet(it.accessFlags) && it.implementation != null &&
                it.returnType == "V" && it.parameterTypes.map(CharSequence::toString) == listOf(metaCompat)
        }
        if (!hasMeta) return@classDefForEach

        mutableClassDefBy(cls.type).methods.filter {
            !AccessFlags.STATIC.isSet(it.accessFlags) && it.implementation != null &&
                it.returnType == "V" && it.parameterTypes.map(CharSequence::toString) == listOf(metaCompat)
        }.forEach { m ->
            m.addInstruction(0, "invoke-static/range { p1 .. p1 }, $BRIDGE->onMediaMetadata($OBJECT)V")
        }
    }
}

private fun BytecodePatchContext.hookTrackPagePresenterForAbLoop() {
    val presenterCls = "${SC_ROOT}playback/ui/TrackPagePresenter;"
    val playerItemCls = "${SC_ROOT}playback/ui/PlayerItem;"
    val playQueueItemCls = "${SC_ROOT}foundation/playqueue/PlayQueueItem;"
    val presenterMut = mutableClassDefByOrNull(presenterCls) ?: return

    presenterMut.methods.singleOrNull { m ->
        m.implementation != null &&
            AccessFlags.PUBLIC.isSet(m.accessFlags) &&
            m.returnType == "V" &&
            m.parameterTypes.map(CharSequence::toString) == listOf("Landroid/view/View;", playerItemCls)
    }?.addInstruction(
        0,
        "invoke-static/range { p1 .. p2 }, $BRIDGE->onBindPlayerPage(Landroid/view/View;$OBJECT)V",
    )

    presenterMut.methods.singleOrNull { m ->
        m.implementation != null &&
            AccessFlags.PUBLIC.isSet(m.accessFlags) &&
            m.returnType == "V" &&
            m.parameterTypes.map(CharSequence::toString) == listOf("Landroid/view/View;", playQueueItemCls)
    }?.addInstruction(
        0,
        "invoke-static/range { p1 .. p1 }, $BRIDGE->onPageSelected(Landroid/view/View;)V",
    )

    presenterMut.methods.singleOrNull { m ->
        m.implementation != null &&
            AccessFlags.PUBLIC.isSet(m.accessFlags) &&
            m.returnType == "V" &&
            m.parameterTypes.map(CharSequence::toString) == listOf("Landroid/view/View;") &&
            m.name != "onClick"
    }?.addInstruction(
        0,
        "invoke-static/range { p1 .. p1 }, $BRIDGE->onPageDeselected(Landroid/view/View;)V",
    )
}

private fun BytecodePatchContext.hookWaveformViewGrayMask() {
    val wfCls = "${SC_ROOT}player/progress/waveform/WaveformView;"
    val wfMut = mutableClassDefByOrNull(wfCls) ?: return
    val existing = wfMut.methods.firstOrNull {
        it.name == "drawChild" &&
            it.parameterTypes.map(CharSequence::toString) == listOf("Landroid/graphics/Canvas;", "Landroid/view/View;", "J") &&
            it.returnType == "Z"
    }
    if (existing != null) return

    val superCls = wfMut.superclass ?: "Landroid/widget/FrameLayout;"
    val method = ImmutableMethod(
        wfMut.type,
        "drawChild",
        listOf(
            ImmutableMethodParameter("Landroid/graphics/Canvas;", null, "canvas"),
            ImmutableMethodParameter("Landroid/view/View;", null, "child"),
            ImmutableMethodParameter("J", null, "drawingTime"),
        ),
        "Z",
        AccessFlags.PROTECTED.value,
        null,
        null,
        MutableMethodImplementation(10),
    ).toMutable()

    // Locals v0..v4, params p0=v5(this), p1=v6(canvas), p2=v7(child), p3..p4=v8..v9(drawingTime).
    method.addInstructionsWithLabels(
        0,
        """
            invoke-static { p0, p1, p2 }, $AB_OVERLAY->shouldGrayMaskChild(Landroid/view/View;Landroid/graphics/Canvas;Landroid/view/View;)Z
            move-result v0
            if-eqz v0, :normal_draw

            invoke-virtual { p1 }, Landroid/graphics/Canvas;->save()I
            move-result v1
            invoke-static { p0, p1 }, $AB_OVERLAY->clipInsideRange(Landroid/view/View;Landroid/graphics/Canvas;)V
            invoke-super/range { p0 .. p4 }, $superCls->drawChild(Landroid/graphics/Canvas;Landroid/view/View;J)Z
            move-result v2
            invoke-virtual { p1, v1 }, Landroid/graphics/Canvas;->restoreToCount(I)V

            const/4 v0, 0x1
            invoke-static { p0, p1, v0 }, $AB_OVERLAY->saveGrayLayer(Landroid/view/View;Landroid/graphics/Canvas;Z)I
            move-result v1
            if-ltz v1, :skip_left
            invoke-super/range { p0 .. p4 }, $superCls->drawChild(Landroid/graphics/Canvas;Landroid/view/View;J)Z
            invoke-virtual { p1, v1 }, Landroid/graphics/Canvas;->restoreToCount(I)V
            :skip_left

            const/4 v0, 0x0
            invoke-static { p0, p1, v0 }, $AB_OVERLAY->saveGrayLayer(Landroid/view/View;Landroid/graphics/Canvas;Z)I
            move-result v1
            if-ltz v1, :skip_right
            invoke-super/range { p0 .. p4 }, $superCls->drawChild(Landroid/graphics/Canvas;Landroid/view/View;J)Z
            invoke-virtual { p1, v1 }, Landroid/graphics/Canvas;->restoreToCount(I)V
            :skip_right

            return v2

            :normal_draw
            invoke-super/range { p0 .. p4 }, $superCls->drawChild(Landroid/graphics/Canvas;Landroid/view/View;J)Z
            move-result v0
            return v0
        """.trimIndent(),
    )
    wfMut.methods.add(method)
}

private fun BytecodePatchContext.rewriteTrackMenuTargetStubs(bridgeCls: MutableClass) {
    val fragCls = "${SC_ROOT}features/bottomsheet/track/TrackBottomSheetFragment;"
    val paramsCls = "${SC_ROOT}features/bottomsheet/track/TrackBottomSheetFragment\$Params;"
    val trackUrnCls = "${SC_ROOT}foundation/domain/TrackUrn;"
    val urnCls = "${SC_ROOT}foundation/domain/Urn;"
    val trackCls = "${SC_ROOT}foundation/domain/tracks/Track;"
    val trackItemCls = "${SC_ROOT}foundation/domain/tracks/TrackItem;"

    val fragDef = mutableClassDefByOrNull(fragCls) ?: return
    val paramsDef = mutableClassDefByOrNull(paramsCls) ?: return
    val getParamsMethod = fragDef.methods.firstOrNull {
        it.returnType == paramsCls && it.parameterTypes.isEmpty()
    } ?: return

    val urnField = paramsDef.fields.firstOrNull { it.type == trackUrnCls }
    val genericUrnField = paramsDef.fields.firstOrNull { it.type == urnCls }
    val trackField = paramsDef.fields.firstOrNull { it.type == trackCls }
    val trackItemField = paramsDef.fields.firstOrNull { it.type == trackItemCls }

    val urnBody = when {
        urnField != null -> """
            instance-of v0, p0, $fragCls
            if-eqz v0, :ret_null
            check-cast p0, $fragCls
            invoke-virtual {p0}, $fragCls->${getParamsMethod.name}()$paramsCls
            move-result-object v0
            if-eqz v0, :ret_null
            iget-object v0, v0, $paramsCls->${urnField.name}:$trackUrnCls
            return-object v0
            :ret_null
            const/4 v0, 0x0
            return-object v0
        """
        genericUrnField != null -> """
            instance-of v0, p0, $fragCls
            if-eqz v0, :ret_null
            check-cast p0, $fragCls
            invoke-virtual {p0}, $fragCls->${getParamsMethod.name}()$paramsCls
            move-result-object v0
            if-eqz v0, :ret_null
            iget-object v0, v0, $paramsCls->${genericUrnField.name}:$urnCls
            instance-of v1, v0, $trackUrnCls
            if-eqz v1, :ret_null
            return-object v0
            :ret_null
            const/4 v0, 0x0
            return-object v0
        """
        trackField != null -> """
            instance-of v0, p0, $fragCls
            if-eqz v0, :ret_null
            check-cast p0, $fragCls
            invoke-virtual {p0}, $fragCls->${getParamsMethod.name}()$paramsCls
            move-result-object v0
            if-eqz v0, :ret_null
            iget-object v0, v0, $paramsCls->${trackField.name}:$trackCls
            if-eqz v0, :ret_null
            invoke-virtual {v0}, $trackCls->getTrackUrn()$trackUrnCls
            move-result-object v0
            return-object v0
            :ret_null
            const/4 v0, 0x0
            return-object v0
        """
        trackItemField != null -> """
            instance-of v0, p0, $fragCls
            if-eqz v0, :ret_null
            check-cast p0, $fragCls
            invoke-virtual {p0}, $fragCls->${getParamsMethod.name}()$paramsCls
            move-result-object v0
            if-eqz v0, :ret_null
            iget-object v0, v0, $paramsCls->${trackItemField.name}:$trackItemCls
            if-eqz v0, :ret_null
            invoke-virtual {v0}, $trackItemCls->getUrn()$trackUrnCls
            move-result-object v0
            return-object v0
            :ret_null
            const/4 v0, 0x0
            return-object v0
        """
        else -> "const/4 v0, 0x0\nreturn-object v0"
    }

    bridgeCls.replaceMethodWith(
        name = "extractUrnFromTrackSheet",
        params = listOf(OBJECT),
        ret = OBJECT,
        registerCount = 4,
        smali = urnBody.trimIndent(),
    )

    val titleBody = if (trackItemField != null) {
        """
            instance-of v0, p0, $fragCls
            if-eqz v0, :ret_null
            check-cast p0, $fragCls
            invoke-virtual {p0}, $fragCls->${getParamsMethod.name}()$paramsCls
            move-result-object v0
            if-eqz v0, :ret_null
            iget-object v0, v0, $paramsCls->${trackItemField.name}:$trackItemCls
            if-eqz v0, :ret_null
            invoke-virtual {v0}, $trackItemCls->getTitle()$STRING
            move-result-object v0
            return-object v0
            :ret_null
            const/4 v0, 0x0
            return-object v0
        """
    } else {
        "const/4 v0, 0x0\nreturn-object v0"
    }

    bridgeCls.replaceMethodWith(
        name = "extractTitleFromTrackSheet",
        params = listOf(OBJECT),
        ret = STRING,
        registerCount = 3,
        smali = titleBody.trimIndent(),
    )
}

private fun MutableClass.replaceMethodWith(
    name: String,
    params: List<String>,
    ret: String,
    registerCount: Int,
    smali: String,
    accessFlags: Int = AccessFlags.PUBLIC.value or AccessFlags.STATIC.value,
) {
    methods.firstOrNull {
        it.name == name && it.parameterTypes.map(CharSequence::toString) == params && it.returnType == ret
    }?.let { methods.remove(it) }

    val built = ImmutableMethod(
        type,
        name,
        params.map { ImmutableMethodParameter(it, null, null) },
        ret,
        accessFlags,
        null,
        null,
        MutableMethodImplementation(registerCount),
    ).toMutable()
    built.addInstructionsWithLabels(0, smali)
    methods.add(built)
}

private fun MutableMethod.insertBeforeEveryReturnVoid(smaliLine: String) {
    val indices = instructions.withIndex()
        .filter { it.value.opcode == Opcode.RETURN_VOID }
        .map { it.index }
        .sortedDescending()
    for (idx in indices) {
        replaceInstruction(idx, smaliLine)
        addInstruction(idx + 1, "return-void")
    }
}

private fun BytecodePatchContext.findAppMethod(
    startDescriptor: String,
    name: String,
    params: List<String>,
    ret: String,
): MutableMethod? {
    var cursor: String? = startDescriptor
    var hops = 0
    while (cursor != null && hops++ < 6 &&
        !cursor.startsWith("Landroid/") && !cursor.startsWith("Landroidx/") && cursor != "Ljava/lang/Object;"
    ) {
        val cls = mutableClassDefByOrNull(cursor) ?: break
        val m = cls.methods.firstOrNull {
            it.name == name && it.parameterTypes.map(CharSequence::toString) == params &&
                it.returnType == ret && it.implementation != null
        }
        if (m != null) return m
        cursor = cls.superclass
    }
    return null
}

private fun findFree4BitRegister(
    instructions: List<Instruction>,
    registerCount: Int,
    accessFlags: Int,
    tryBlocks: List<TryBlock<*>>,
    startIndex: Int,
    excluded: Set<Int>,
): Int? {
    val paramRegs = if (AccessFlags.STATIC.isSet(accessFlags)) 0 else 1
    val maxCandidate = minOf(16, registerCount - paramRegs)
    if (maxCandidate <= 0) return null

    val indexByAddress = HashMap<Int, Int>(instructions.size)
    val addressByIndex = IntArray(instructions.size)
    var addr = 0
    for (i in instructions.indices) {
        addressByIndex[i] = addr
        indexByAddress[addr] = i
        addr += instructions[i].codeUnits
    }

    val nonFallthrough = setOf(
        Opcode.RETURN_VOID, Opcode.RETURN, Opcode.RETURN_WIDE, Opcode.RETURN_OBJECT,
        Opcode.THROW, Opcode.GOTO, Opcode.GOTO_16, Opcode.GOTO_32,
    )
    val oneRegWrite = setOf(
        Opcode.CONST_4, Opcode.CONST_16, Opcode.CONST, Opcode.CONST_HIGH16,
        Opcode.CONST_WIDE_16, Opcode.CONST_WIDE_32, Opcode.CONST_WIDE, Opcode.CONST_WIDE_HIGH16,
        Opcode.CONST_STRING, Opcode.CONST_STRING_JUMBO, Opcode.CONST_CLASS, Opcode.NEW_INSTANCE,
        Opcode.MOVE_RESULT, Opcode.MOVE_RESULT_WIDE, Opcode.MOVE_RESULT_OBJECT, Opcode.MOVE_EXCEPTION,
        Opcode.SGET, Opcode.SGET_WIDE, Opcode.SGET_OBJECT, Opcode.SGET_BOOLEAN, Opcode.SGET_BYTE,
        Opcode.SGET_CHAR, Opcode.SGET_SHORT,
    )
    val twoRegWrite = setOf(
        Opcode.MOVE, Opcode.MOVE_FROM16, Opcode.MOVE_16,
        Opcode.MOVE_WIDE, Opcode.MOVE_WIDE_FROM16, Opcode.MOVE_WIDE_16,
        Opcode.MOVE_OBJECT, Opcode.MOVE_OBJECT_FROM16, Opcode.MOVE_OBJECT_16,
        Opcode.IGET, Opcode.IGET_WIDE, Opcode.IGET_OBJECT, Opcode.IGET_BOOLEAN, Opcode.IGET_BYTE,
        Opcode.IGET_CHAR, Opcode.IGET_SHORT, Opcode.INSTANCE_OF, Opcode.ARRAY_LENGTH, Opcode.NEW_ARRAY,
    )

    fun isWide(op: Opcode) =
        op.name.contains("_WIDE") || op == Opcode.CMP_LONG || op == Opcode.CMPG_DOUBLE || op == Opcode.CMPL_DOUBLE

    fun addReg(set: MutableSet<Int>, r: Int, wide: Boolean) {
        set.add(r)
        if (wide) set.add(r + 1)
    }

    fun reads(insn: Instruction, target: Int): Boolean {
        val read = HashSet<Int>()
        val wide = isWide(insn.opcode)
        when (insn) {
            is FiveRegisterInstruction -> {
                if (insn.registerCount >= 1) read.add(insn.registerC)
                if (insn.registerCount >= 2) read.add(insn.registerD)
                if (insn.registerCount >= 3) read.add(insn.registerE)
                if (insn.registerCount >= 4) read.add(insn.registerF)
                if (insn.registerCount >= 5) read.add(insn.registerG)
            }
            is RegisterRangeInstruction -> {
                for (r in insn.startRegister until insn.startRegister + insn.registerCount) read.add(r)
            }
            is ThreeRegisterInstruction -> {
                if (insn.opcode.name.startsWith("APUT")) addReg(read, insn.registerA, wide)
                addReg(read, insn.registerB, wide)
                addReg(read, insn.registerC, wide)
            }
            is TwoRegisterInstruction -> {
                if (insn.opcode !in twoRegWrite) addReg(read, insn.registerA, wide)
                addReg(read, insn.registerB, wide)
            }
            is OneRegisterInstruction -> {
                if (insn.opcode !in oneRegWrite) addReg(read, insn.registerA, wide)
            }
        }
        return target in read
    }

    fun writes(insn: Instruction, target: Int): Boolean {
        val wide = isWide(insn.opcode)
        val written = when {
            insn is OneRegisterInstruction && insn.opcode in oneRegWrite -> insn.registerA
            insn is TwoRegisterInstruction && insn.opcode in twoRegWrite -> insn.registerA
            else -> return false
        }
        return target == written || (wide && target == written + 1)
    }

    fun successors(idx: Int): List<Int> {
        val insn = instructions[idx]
        val out = ArrayList<Int>(4)
        if (insn.opcode !in nonFallthrough && idx + 1 < instructions.size) out.add(idx + 1)
        val curAddr = addressByIndex[idx]
        if (insn is OffsetInstruction) {
            val tIdx = indexByAddress[curAddr + insn.codeOffset]
            if (tIdx != null) {
                if (insn.opcode == Opcode.PACKED_SWITCH || insn.opcode == Opcode.SPARSE_SWITCH) {
                    (instructions[tIdx] as? SwitchPayload)?.switchElements?.forEach { elem ->
                        indexByAddress[curAddr + elem.offset]?.let(out::add)
                    }
                } else {
                    out.add(tIdx)
                }
            }
        }
        for (tb in tryBlocks) {
            if (curAddr >= tb.startCodeAddress && curAddr < tb.startCodeAddress + tb.codeUnitCount) {
                for (eh in tb.exceptionHandlers) indexByAddress[eh.handlerCodeAddress]?.let(out::add)
            }
        }
        return out
    }

    for (candidate in (maxCandidate - 1) downTo 0) {
        if (candidate in excluded) continue
        val visited = BooleanArray(instructions.size)
        val stack = ArrayDeque<Int>()
        stack.addLast(startIndex)
        var safe = true
        while (stack.isNotEmpty()) {
            val idx = stack.removeLast()
            if (visited[idx]) continue
            visited[idx] = true
            val insn = instructions[idx]
            if (reads(insn, candidate)) {
                safe = false
                break
            }
            if (writes(insn, candidate)) continue
            for (next in successors(idx)) {
                if (!visited[next]) stack.addLast(next)
            }
        }
        if (safe) return candidate
    }
    return null
}

private fun parseApplicationClass(manifestFile: File): String? {
    val ns = "http://schemas.android.com/apk/res/android"
    val doc = DocumentBuilderFactory.newInstance().apply { isNamespaceAware = true }
        .newDocumentBuilder().parse(manifestFile)
    val pkg = doc.documentElement.getAttribute("package")
    val apps = doc.getElementsByTagName("application")
    if (apps.length == 0) return null
    val name = (apps.item(0) as? Element)?.getAttributeNS(ns, "name").orEmpty()
    return when {
        name.isEmpty() -> null
        name.startsWith(".") -> pkg + name
        '.' !in name -> "$pkg.$name"
        else -> name
    }
}

private fun parseLauncherActivity(manifestFile: File): String? {
    val ns = "http://schemas.android.com/apk/res/android"
    val doc = DocumentBuilderFactory.newInstance().apply { isNamespaceAware = true }
        .newDocumentBuilder().parse(manifestFile)
    val pkg = doc.documentElement.getAttribute("package")

    fun qualify(name: String): String? = when {
        name.isEmpty() -> null
        name.startsWith(".") -> pkg + name
        '.' !in name -> "$pkg.$name"
        else -> name
    }

    fun isLauncher(el: Element): Boolean {
        val filters = el.getElementsByTagName("intent-filter")
        for (f in 0 until filters.length) {
            val filter = filters.item(f) as? Element ?: continue
            fun has(tag: String, value: String): Boolean {
                val nodes = filter.getElementsByTagName(tag)
                for (n in 0 until nodes.length) {
                    val node = nodes.item(n) as? Element ?: continue
                    if (node.getAttributeNS(ns, "name") == value) return true
                }
                return false
            }
            if (has("action", "android.intent.action.MAIN") &&
                has("category", "android.intent.category.LAUNCHER")
            ) return true
        }
        return false
    }

    val activities = doc.getElementsByTagName("activity")
    for (i in 0 until activities.length) {
        val el = activities.item(i) as? Element ?: continue
        if (isLauncher(el)) qualify(el.getAttributeNS(ns, "name"))?.let { return it }
    }
    val aliases = doc.getElementsByTagName("activity-alias")
    for (i in 0 until aliases.length) {
        val el = aliases.item(i) as? Element ?: continue
        if (isLauncher(el)) qualify(el.getAttributeNS(ns, "targetActivity"))?.let { return it }
    }
    return null
}