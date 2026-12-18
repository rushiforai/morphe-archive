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

private const val STRING_NAME = "morphe_advanced_audio_settings"
private const val ICON_NAME = "morphe_advanced_audio_icon"

private const val OBJECT = "Ljava/lang/Object;"
private const val STRING = "Ljava/lang/String;"
private const val COLLECTION = "Ljava/util/Collection;"
private const val KOTLIN_COLLECTIONS = "Lkotlin/collections/CollectionsKt;"

private const val WSOLA_BRIDGE = "Lnl/johninnl/soundcloud/audio/WsolaBridge;"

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
    description = "Adds a studio audio panel to track menus with a 10-band EQ, real-time logarithmic FFT spectrum, preset carousel, independent Speed & Pitch, stereo/reverb DSP, overlapping crossfade, loudness normalization, resampling, enhancement chain, and A/B comparison.",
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
        rewriteQueueStubs(bridgeCls)
        hookSonicWithWsola(processorChainCls, audioFormatType)

        hookBaseExoPlayer()
        hookLocalPlaybackProgress()
        hookPlayQueueManager()
        hookMediaMetadata()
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
            invoke-static {}, $BRIDGE->openAudioPanel()V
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
        name = "reprepareCurrentExo",
        params = listOf(OBJECT, "J"),
        ret = "Z",
        registerCount = 5,
        smali = """
            check-cast p0, $playerType
            invoke-interface {p0}, $playerType->${getMediaItemMethod.name}()$mediaItemType
            move-result-object v0
            if-nez v0, :has_item
            const/4 v0, 0x0
            return v0
            :has_item
            invoke-interface {p0, v0, p1, p2}, $playerType->${setMediaItemPosMethod.name}(${mediaItemType}J)V
            invoke-interface {p0}, $playerType->${prepareRef.name}()V
            const/4 v0, 0x1
            return v0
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
}

private fun BytecodePatchContext.hookSonicWithWsola(
    processorChainCls: MutableClass,
    audioFormatType: String,
) {
    val sonicType = processorChainCls.fields.firstOrNull { it.type.contains("Sonic") }?.type
        ?: "Landroidx/media3/common/audio/SonicAudioProcessor;"
    val sonicCls = mutableClassDefByOrNull(sonicType)
        ?: throw PatchException("SonicAudioProcessor not found: $sonicType")

    // Resolve AudioFormat fields dynamically (same logic as AudioProcessor stubs)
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

    // Resolve SonicAudioProcessor speed (c:F) and pitch (d:F) dynamically from isActive()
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

    // 1. configure(AudioFormat)AudioFormat
    sonicCls.methods.single {
        it.parameterTypes.map(CharSequence::toString) == listOf(audioFormatType) && it.returnType == audioFormatType
    }.addInstruction(0, "invoke-static/range { p0 .. p1 }, $WSOLA_BRIDGE->onConfigure($OBJECT$OBJECT)V")

    // 2. flush(StreamMetadata)V -> sync speed & pitch fields and flush WSOLA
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

    // 3. reset()V
    sonicCls.methods.single { it.name == "reset" && it.parameterTypes.isEmpty() }
        .addInstruction(0, "invoke-static/range { p0 .. p0 }, $WSOLA_BRIDGE->onReset($OBJECT)V")

    // 4. queueInput(ByteBuffer)V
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

    // 5. queueEndOfStream()V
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

    // 6. getOutput()ByteBuffer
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

    // 7. isEnded()Z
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

    // 8. getMediaDuration(J)J (MUL_DOUBLE или MUL_DOUBLE_2ADDR для speed * playoutDuration)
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
    playMethod.addInstruction(0, "invoke-static/range { p0 .. p1 }, $BRIDGE->onPlay($OBJECT$OBJECT)V")
    playMethod.insertBeforeEveryReturnVoid("invoke-static/range { p0 .. p0 }, $BRIDGE->onAfterPlay($OBJECT)V")

    baseCls.methods.singleOrNull {
        it.returnType == "V" && it.parameterTypes.map(CharSequence::toString) == listOf("F")
    }?.insertBeforeEveryReturnVoid("invoke-static/range { p0 .. p0 }, $BRIDGE->onNativeSetPlaybackSpeed($OBJECT)V")

    baseCls.methods.singleOrNull {
        it.returnType == "V" && it.parameterTypes.map(CharSequence::toString) == listOf("J")
    }?.addInstruction(0, "invoke-static/range { p0 .. p2 }, $BRIDGE->onSeek(${OBJECT}J)V")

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
