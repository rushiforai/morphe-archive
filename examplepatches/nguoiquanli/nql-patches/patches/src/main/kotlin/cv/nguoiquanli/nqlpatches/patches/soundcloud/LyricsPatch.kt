package cv.nguoiquanli.nqlpatches.patches.soundcloud

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction35c
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction3rc
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableMethodReference
import cv.nguoiquanli.nqlpatches.patches.shared.uniqueMatch

private const val SC_ROOT = "Lcom/soundcloud/android/"
private const val EXT_PKG = "Lcv/nguoiquanli/nqlpatches/extension/soundcloud/lyrics/"
private const val BRIDGE = "${EXT_PKG}LyricsBridge;"

@Suppress("unused")
val syncedLyricsPatch = bytecodePatch(
    name = "Synced Lyrics Overlay",
    description = "Swipe up on the player to open interactive synced lyrics (LRCLIB + Lyrically) with cover blur, waveform animation, Google romanization, 0.1s sync offset, slowed/speed-up sync, and built-in LRC editor.",
    default = true,
) {
    compatibleWith(soundcloud)
    category(PLAYBACK)
    dependsOn(soundCloudExtension)

    execute {
        // 1. BaseExoPlayer instance & seek bridge
        val baseExoCls = "${SC_ROOT}exoplayer/BaseExoPlayer;"
        val playbackItemCls = "${SC_ROOT}playback/core/PlaybackItem;"
        Fingerprint(
            definingClass = baseExoCls,
            returnType = "V",
            parameters = listOf(playbackItemCls),
        ).uniqueMatch().method.addInstruction(
            0,
            "invoke-static/range { p0 .. p0 }, $BRIDGE->onExoPlayerActive(Ljava/lang/Object;)V",
        )

        val exoSeekMethod = Fingerprint(
            definingClass = baseExoCls,
            returnType = "V",
            parameters = listOf("J"),
            strings = listOf("seek("),
        ).uniqueMatch().method

        // 2. LocalPlayback progress & seek bridge
        val localPlaybackCls = "${SC_ROOT}playback/players/playback/local/LocalPlayback;"
        val progressEventCls = "${SC_ROOT}playback/core/event/ProgressChangeEvent;"

        val localSeekMethod = Fingerprint(
            definingClass = localPlaybackCls,
            returnType = "V",
            parameters = listOf("J"),
            strings = listOf("seek("),
        ).uniqueMatch().method

        val progressToString = Fingerprint(
            definingClass = progressEventCls,
            name = "toString",
            returnType = "Ljava/lang/String;",
            parameters = emptyList(),
        ).uniqueMatch().method

        val (posField, durField) = resolveProgressFields(progressToString, progressEventCls)

        val progressMethod = Fingerprint(
            definingClass = localPlaybackCls,
            returnType = "V",
            parameters = listOf(progressEventCls),
        ).uniqueMatch().method

        if (progressMethod.localRegisterCount() < 6) {
            throw PatchException("LocalPlayback progress method lacks >=6 local registers")
        }
        progressMethod.addInstructions(
            0,
            """
                move-object/from16 v0, p0
                move-object/from16 v1, p1
                iget-wide v2, v1, $progressEventCls->${posField.name}:J
                iget-wide v4, v1, $progressEventCls->${durField.name}:J
                move-object v1, v0
                invoke-static/range { v1 .. v5 }, $BRIDGE->onLocalProgress(Ljava/lang/Object;JJ)V
            """.trimIndent(),
        )

        replaceStubMethod(
            "invokeLocalSeek",
            registerCount = 4,
            smaliBody = """
                instance-of v0, p0, $localPlaybackCls
                if-eqz v0, :done
                check-cast p0, $localPlaybackCls
                invoke-virtual { p0, p1, p2 }, $localPlaybackCls->${localSeekMethod.name}(J)V
                :done
                return-void
            """,
        )
        replaceStubMethod(
            "invokeExoSeek",
            registerCount = 4,
            smaliBody = """
                instance-of v0, p0, $baseExoCls
                if-eqz v0, :done
                check-cast p0, $baseExoCls
                invoke-virtual { p0, p1, p2 }, $baseExoCls->${exoSeekMethod.name}(J)V
                :done
                return-void
            """,
        )

        // 3. Intercept Android SDK MediaSession.setMetadata & setPlaybackState
        interceptPlatformMediaSession()

        // 4. Resolve PlayerTrackState & TrackItem accessors dynamically
        val playerTrackStateCls = "${SC_ROOT}playback/ui/PlayerTrackState;"
        val trackItemCls = "${SC_ROOT}foundation/domain/tracks/TrackItem;"
        val stateClassDef = mutableClassDefBy(playerTrackStateCls)
        val trackItemField = stateClassDef.fields.singleOrNull { it.type == trackItemCls }
            ?: throw PatchException("TrackItem field not found in PlayerTrackState")
        val stateToString = Fingerprint(
            definingClass = playerTrackStateCls,
            name = "toString",
            returnType = "Ljava/lang/String;",
            parameters = emptyList(),
        ).uniqueMatch().method
        val isCurrentField = resolveFirstBooleanFieldAfterString(stateToString, playerTrackStateCls, ", isCurrentTrack=")

        replaceStubMethod(
            "extractTrackItem",
            registerCount = 3,
            smaliBody = """
                instance-of v0, p0, $playerTrackStateCls
                if-eqz v0, :ret_null
                check-cast p0, $playerTrackStateCls
                iget-object v0, p0, $playerTrackStateCls->${trackItemField.name}:$trackItemCls
                return-object v0
                :ret_null
                const/4 v0, 0x0
                return-object v0
            """,
        )
        replaceStubMethod(
            "extractIsCurrentTrack",
            registerCount = 3,
            smaliBody = """
                instance-of v0, p0, $playerTrackStateCls
                if-eqz v0, :ret_false
                check-cast p0, $playerTrackStateCls
                iget-boolean v0, p0, $playerTrackStateCls->${isCurrentField.name}:Z
                return v0
                :ret_false
                const/4 v0, 0x0
                return v0
            """,
        )

        val urnCls = "${SC_ROOT}foundation/domain/TrackUrn;"
        replaceStubMethod(
            "extractTrackTitle",
            registerCount = 3,
            smaliBody = """
                instance-of v0, p0, $trackItemCls
                if-eqz v0, :ret_null
                check-cast p0, $trackItemCls
                invoke-virtual { p0 }, $trackItemCls->getTitle()Ljava/lang/String;
                move-result-object v0
                return-object v0
                :ret_null
                const/4 v0, 0x0
                return-object v0
            """,
        )
        replaceStubMethod(
            "extractTrackArtist",
            registerCount = 3,
            smaliBody = """
                instance-of v0, p0, $trackItemCls
                if-eqz v0, :ret_null
                check-cast p0, $trackItemCls
                invoke-virtual { p0 }, $trackItemCls->getCreatorName()Ljava/lang/String;
                move-result-object v0
                return-object v0
                :ret_null
                const/4 v0, 0x0
                return-object v0
            """,
        )
        replaceStubMethod(
            "extractTrackDuration",
            registerCount = 4,
            smaliBody = """
                instance-of v0, p0, $trackItemCls
                if-eqz v0, :ret_zero
                check-cast p0, $trackItemCls
                invoke-virtual { p0 }, $trackItemCls->getFullDuration()J
                move-result-wide v0
                return-wide v0
                :ret_zero
                const-wide/16 v0, 0x0
                return-wide v0
            """,
        )
        replaceStubMethod(
            "extractTrackUrn",
            registerCount = 3,
            smaliBody = """
                instance-of v0, p0, $trackItemCls
                if-eqz v0, :ret_null
                check-cast p0, $trackItemCls
                invoke-virtual { p0 }, $trackItemCls->getUrn()$urnCls
                move-result-object v0
                if-eqz v0, :ret_null
                invoke-virtual { v0 }, Ljava/lang/Object;->toString()Ljava/lang/String;
                move-result-object v0
                return-object v0
                :ret_null
                const/4 v0, 0x0
                return-object v0
            """,
        )

        // 5. Hook TrackPagePresenter lifecycle
        val presenterCls = "${SC_ROOT}playback/ui/TrackPagePresenter;"
        val playerItemCls = "${SC_ROOT}playback/ui/PlayerItem;"
        val playQueueItemCls = "${SC_ROOT}foundation/playqueue/PlayQueueItem;"
        val presenterMut = mutableClassDefBy(presenterCls)

        presenterMut.methods.singleOrNull { m ->
            m.implementation != null &&
                AccessFlags.PUBLIC.isSet(m.accessFlags) &&
                m.returnType == "V" &&
                m.parameterTypes.map(CharSequence::toString) == listOf("Landroid/view/View;", playerItemCls)
        }?.addInstruction(
            0,
            "invoke-static/range { p1 .. p2 }, $BRIDGE->onBindPlayerPage(Landroid/view/View;Ljava/lang/Object;)V",
        ) ?: throw PatchException("TrackPagePresenter bind(View, PlayerItem) not found")

        val selectMethod = presenterMut.methods.singleOrNull { m ->
            m.implementation != null &&
                AccessFlags.PUBLIC.isSet(m.accessFlags) &&
                m.returnType == "V" &&
                m.parameterTypes.map(CharSequence::toString) == listOf("Landroid/view/View;", playQueueItemCls)
        } ?: throw PatchException("TrackPagePresenter select(View, PlayQueueItem) not found")
        selectMethod.insertBeforeEveryReturnVoid(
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
        ) ?: throw PatchException("TrackPagePresenter deselect(View) not found")

        val slideMethod = presenterMut.methods.singleOrNull { m ->
            m.implementation != null &&
                AccessFlags.PUBLIC.isSet(m.accessFlags) &&
                m.returnType == "V" &&
                m.parameterTypes.map(CharSequence::toString) == listOf("Landroid/view/View;", "F")
        } ?: throw PatchException("TrackPagePresenter slide(View, float) not found")
        slideMethod.insertBeforeEveryReturnVoid(
            "invoke-static/range { p1 .. p2 }, $BRIDGE->onPlayerSlide(Landroid/view/View;F)V",
        )

        // 6. Guard ALL 5 LockableBottomSheetBehavior entry points (touch + nested scroll + fling)
        val behaviorCls = "${SC_ROOT}playback/ui/LockableBottomSheetBehavior;"
        val behaviorMut = mutableClassDefBy(behaviorCls)

        Fingerprint(
            definingClass = behaviorCls,
            returnType = "Z",
            strings = listOf("Cannot handle onInterceptTouchEvent"),
        ).uniqueMatch().method.insertBooleanCollapseGuard()

        Fingerprint(
            definingClass = behaviorCls,
            returnType = "Z",
            strings = listOf("Cannot handle onTouchEvent"),
        ).uniqueMatch().method.insertBooleanCollapseGuard()

        // onStartNestedScroll(CoordinatorLayout, View, View, View, int, int)Z
        behaviorMut.methods.singleOrNull { m ->
            m.implementation != null &&
                m.returnType == "Z" &&
                m.parameterTypes.map(CharSequence::toString) == listOf(
                    "Landroidx/coordinatorlayout/widget/CoordinatorLayout;",
                    "Landroid/view/View;",
                    "Landroid/view/View;",
                    "Landroid/view/View;",
                    "I",
                    "I",
                )
        }?.insertBooleanCollapseGuard()
            ?: throw PatchException("LockableBottomSheetBehavior onStartNestedScroll not found")

        // onNestedPreFling(CoordinatorLayout, View, View, float, float)Z
        behaviorMut.methods.singleOrNull { m ->
            m.implementation != null &&
                m.returnType == "Z" &&
                m.parameterTypes.map(CharSequence::toString) == listOf(
                    "Landroidx/coordinatorlayout/widget/CoordinatorLayout;",
                    "Landroid/view/View;",
                    "Landroid/view/View;",
                    "F",
                    "F",
                )
        }?.insertBooleanCollapseGuard()
            ?: throw PatchException("LockableBottomSheetBehavior onNestedPreFling not found")

        // onNestedPreScroll(int, int, int, View, View, CoordinatorLayout, int[])V
        behaviorMut.methods.singleOrNull { m ->
            m.implementation != null &&
                m.returnType == "V" &&
                m.parameterTypes.map(CharSequence::toString) == listOf(
                    "I",
                    "I",
                    "I",
                    "Landroid/view/View;",
                    "Landroid/view/View;",
                    "Landroidx/coordinatorlayout/widget/CoordinatorLayout;",
                    "[I",
                )
        }?.insertVoidCollapseGuard()
            ?: throw PatchException("LockableBottomSheetBehavior onNestedPreScroll not found")

        // 7. Guard PlayerTrackDetailsNestedScrollView (BelowThisTrack)
        val detailsScrollCls = "${SC_ROOT}playback/ui/trackdetails/PlayerTrackDetailsNestedScrollView;"
        mutableClassDefByOrNull(detailsScrollCls)?.let { scrollMut ->
            val motionEvent = "Landroid/view/MotionEvent;"
            val existing = scrollMut.methods.firstOrNull {
                !AccessFlags.STATIC.isSet(it.accessFlags) &&
                    it.name == "onInterceptTouchEvent" &&
                    it.parameterTypes.map(CharSequence::toString) == listOf(motionEvent) &&
                    it.returnType == "Z" &&
                    it.implementation != null
            }
            if (existing != null) {
                if (existing.localRegisterCount() < 1) {
                    throw PatchException("PlayerTrackDetailsNestedScrollView.onInterceptTouchEvent lacks local register")
                }
                val first = existing.getInstruction(0)
                existing.addInstructionsWithLabels(
                    0,
                    """
                        invoke-static/range { p0 .. p1 }, $BRIDGE->shouldBlockDetailsScroll(Landroid/view/View;$motionEvent)Z
                        move-result v0
                        if-eqz v0, :allow_details_scroll
                        const/4 v0, 0x0
                        return v0
                    """.trimIndent(),
                    ExternalLabel("allow_details_scroll", first),
                )
            } else {
                val superCls = scrollMut.superclass ?: "Landroidx/core/widget/NestedScrollView;"
                val synth = ImmutableMethod(
                    scrollMut.type,
                    "onInterceptTouchEvent",
                    listOf(ImmutableMethodParameter(motionEvent, null, "ev")),
                    "Z",
                    AccessFlags.PUBLIC.value,
                    null,
                    null,
                    MutableMethodImplementation(3),
                ).toMutable()
                synth.addInstructionsWithLabels(
                    0,
                    """
                        invoke-static/range { p0 .. p1 }, $BRIDGE->shouldBlockDetailsScroll(Landroid/view/View;$motionEvent)Z
                        move-result v0
                        if-eqz v0, :allow_details_scroll
                        const/4 v0, 0x0
                        return v0
                        :allow_details_scroll
                        invoke-super { p0, p1 }, $superCls->onInterceptTouchEvent($motionEvent)Z
                        move-result v0
                        return v0
                    """.trimIndent(),
                )
                scrollMut.methods.add(synth)
            }
        }
    }
}

// ---------------------------------------------------------------- Helpers

private fun MutableMethod.insertBooleanCollapseGuard() {
    if (localRegisterCount() < 1) {
        throw PatchException("$definingClass->$name lacks a local register")
    }
    val firstInsn = getInstruction(0)
    addInstructionsWithLabels(
        0,
        """
            invoke-static {}, $BRIDGE->shouldBlockPlayerCollapse()Z
            move-result v0
            if-eqz v0, :allow_collapse_check
            const/4 v0, 0x0
            return v0
        """.trimIndent(),
        ExternalLabel("allow_collapse_check", firstInsn),
    )
}

private fun MutableMethod.insertVoidCollapseGuard() {
    if (localRegisterCount() < 1) {
        throw PatchException("$definingClass->$name lacks a local register")
    }
    val firstInsn = getInstruction(0)
    addInstructionsWithLabels(
        0,
        """
            invoke-static {}, $BRIDGE->shouldBlockPlayerCollapse()Z
            move-result v0
            if-eqz v0, :allow_collapse_void
            return-void
        """.trimIndent(),
        ExternalLabel("allow_collapse_void", firstInsn),
    )
}

private fun MutableMethod.insertBeforeEveryReturnVoid(callSmali: String) {
    val indices = instructions.withIndex()
        .filter { it.value.opcode == Opcode.RETURN_VOID }
        .map { it.index }
        .sortedDescending()
    if (indices.isEmpty()) {
        throw PatchException("return-void not found in $definingClass->$name")
    }
    for (idx in indices) {
        replaceInstruction(idx, callSmali)
        addInstruction(idx + 1, "return-void")
    }
}

private fun Instruction.methodRefOrNull(): MethodReference? =
    (this as? ReferenceInstruction)?.reference as? MethodReference

private fun Instruction.fieldRefOrNull(): FieldReference? =
    (this as? ReferenceInstruction)?.reference as? FieldReference

private fun Instruction.stringRefOrNull(): String? =
    ((this as? ReferenceInstruction)?.reference as? StringReference)?.string

private fun MutableMethod.localRegisterCount(): Int {
    val impl = implementation ?: return 0
    val thisSlot = if (AccessFlags.STATIC.isSet(accessFlags)) 0 else 1
    val paramWords = parameterTypes.sumOf { p ->
        val s = p.toString()
        if (s == "J" || s == "D") 2 else 1
    }
    return (impl.registerCount - (thisSlot + paramWords)).coerceAtLeast(0)
}

private fun resolveProgressFields(toStringMethod: MutableMethod, owner: String): Pair<FieldReference, FieldReference> {
    val insns = toStringMethod.instructions.toList()
    var posField: FieldReference? = null
    var durField: FieldReference? = null
    var expectPos = false
    var expectDur = false
    for (insn in insns) {
        val str = insn.stringRefOrNull()
        if (str != null) {
            if (str.contains("position=")) expectPos = true
            else if (str.contains("duration=")) expectDur = true
        }
        if (insn.opcode == Opcode.IGET_WIDE) {
            val f = insn.fieldRefOrNull()
            if (f != null && f.definingClass == owner && f.type == "J") {
                if (expectPos && posField == null) {
                    posField = f
                    expectPos = false
                } else if (expectDur && durField == null) {
                    durField = f
                    expectDur = false
                }
            }
        }
    }
    if (posField != null && durField != null) return posField to durField
    throw PatchException("Could not resolve position/duration fields in $owner->toString()")
}

private fun resolveFirstBooleanFieldAfterString(
    method: MutableMethod,
    owner: String,
    marker: String,
): FieldReference {
    var armed = false
    for (insn in method.instructions) {
        if (insn.stringRefOrNull()?.contains(marker) == true) armed = true
        if (armed && insn.opcode == Opcode.IGET_BOOLEAN) {
            val f = insn.fieldRefOrNull()
            if (f != null && f.definingClass == owner && f.type == "Z") return f
        }
    }
    throw PatchException("Could not resolve boolean field after '$marker' in $owner")
}

private fun app.morphe.patcher.patch.BytecodePatchContext.replaceStubMethod(
    methodName: String,
    registerCount: Int,
    smaliBody: String,
) {
    val mutCls = mutableClassDefBy(BRIDGE)
    val orig = mutCls.methods.singleOrNull { it.name == methodName }
        ?: throw PatchException("LyricsBridge stub not found: $methodName")
    val newMethod = ImmutableMethod(
        orig.definingClass,
        orig.name,
        orig.parameterTypes.map { ImmutableMethodParameter(it.toString(), null, null) },
        orig.returnType,
        AccessFlags.PUBLIC.value or AccessFlags.STATIC.value,
        null,
        null,
        MutableMethodImplementation(registerCount),
    ).toMutable()
    newMethod.addInstructionsWithLabels(0, smaliBody.trimIndent())
    mutCls.methods.remove(orig)
    mutCls.methods.add(newMethod)
}

private fun app.morphe.patcher.patch.BytecodePatchContext.interceptPlatformMediaSession() {
    val sessionType = "Landroid/media/session/MediaSession;"
    val metadataType = "Landroid/media/MediaMetadata;"
    val stateType = "Landroid/media/session/PlaybackState;"

    val metaHook = ImmutableMethodReference(
        BRIDGE,
        "onPlatformSetMetadata",
        listOf(sessionType, metadataType),
        "V",
    )
    val stateHook = ImmutableMethodReference(
        BRIDGE,
        "onPlatformSetPlaybackState",
        listOf(sessionType, stateType),
        "V",
    )

    var metaSites = 0
    var stateSites = 0

    classDefForEach { cls ->
        if (cls.type.startsWith("Lcv/nguoiquanli/nqlpatches/extension/soundcloud/") ||
            cls.type.startsWith("Landroidx/") ||
            (cls.type.startsWith("Landroid/") && !cls.type.startsWith("Landroid/support/v4/media/"))
        ) {
            return@classDefForEach
        }
        val interesting = cls.methods.any { m ->
            m.implementation?.instructions?.any { insn ->
                val ref = insn.methodRefOrNull()
                ref?.definingClass == sessionType && (ref.name == "setMetadata" || ref.name == "setPlaybackState")
            } == true
        }
        if (!interesting) return@classDefForEach

        val mutCls = mutableClassDefBy(cls.type)
        for (method in mutCls.methods) {
            val insns = method.implementation?.instructions?.toList() ?: continue
            for (i in insns.lastIndex downTo 0) {
                val insn = insns[i]
                if (insn.opcode != Opcode.INVOKE_VIRTUAL && insn.opcode != Opcode.INVOKE_VIRTUAL_RANGE) continue
                val ref = insn.methodRefOrNull() ?: continue
                if (ref.definingClass != sessionType) continue
                val target = when {
                    ref.name == "setMetadata" && ref.parameterTypes.map(CharSequence::toString) == listOf(metadataType) -> {
                        metaSites++
                        metaHook
                    }
                    ref.name == "setPlaybackState" && ref.parameterTypes.map(CharSequence::toString) == listOf(stateType) -> {
                        stateSites++
                        stateHook
                    }
                    else -> null
                } ?: continue

                val replacement = when (insn) {
                    is FiveRegisterInstruction -> BuilderInstruction35c(
                        Opcode.INVOKE_STATIC,
                        insn.registerCount,
                        insn.registerC,
                        insn.registerD,
                        insn.registerE,
                        insn.registerF,
                        insn.registerG,
                        target,
                    )
                    is RegisterRangeInstruction -> BuilderInstruction3rc(
                        Opcode.INVOKE_STATIC_RANGE,
                        insn.startRegister,
                        insn.registerCount,
                        target,
                    )
                    else -> null
                }
                if (replacement != null) method.addInstruction(i + 1, replacement)
            }
        }
    }

    if (metaSites == 0 && stateSites == 0) {
        throw PatchException("MediaSession.setMetadata/setPlaybackState call sites not found")
    }
}
