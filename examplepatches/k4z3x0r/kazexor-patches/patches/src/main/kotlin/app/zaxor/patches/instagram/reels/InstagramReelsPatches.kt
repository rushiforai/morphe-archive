// patches/src/main/kotlin/app/zaxor/patches/instagram/reels/InstagramReelsPatches.kt
// Kotlin / Morphe Patcher 2.7 / 8 Reels Controls & Conscious Gate patches for Instagram X0R

package app.zaxor.patches.instagram.reels

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import app.zaxor.patches.instagram.settings.instagramSettingsMenuPatch
import app.zaxor.patches.instagram.shared.InstagramConstants.APPEARANCE_CLASS
import app.zaxor.patches.instagram.shared.InstagramConstants.CATEGORY_REELS
import app.zaxor.patches.instagram.shared.InstagramConstants.COMPATIBILITY_INSTAGRAM
import app.zaxor.patches.instagram.shared.InstagramConstants.EXTENSION_FILE
import app.zaxor.patches.instagram.shared.InstagramConstants.EXTENSION_PREFIX
import app.zaxor.patches.instagram.shared.InstagramConstants.USER_SESSION
import app.zaxor.patches.instagram.shared.InstagramFeatureId
import app.zaxor.patches.instagram.shared.ensureFeedItemJsonFilterHook
import app.zaxor.patches.instagram.shared.ensureReelPagerHook
import app.zaxor.patches.instagram.shared.ensureTabListHook
import app.zaxor.patches.instagram.shared.ensureTigonNetworkBlockedHook
import app.zaxor.patches.instagram.shared.igAddInstructionsAtControlFlowLabel
import app.zaxor.patches.instagram.shared.igBranchesToEntry
import app.zaxor.patches.instagram.shared.igFieldRef
import app.zaxor.patches.instagram.shared.igFindPlayInternal
import app.zaxor.patches.instagram.shared.igIndexInTryBlock
import app.zaxor.patches.instagram.shared.igLoadsString
import app.zaxor.patches.instagram.shared.igLocalCount
import app.zaxor.patches.instagram.shared.igMakeMethodPublic
import app.zaxor.patches.instagram.shared.igMethodRef
import app.zaxor.patches.instagram.shared.igParamVReg
import app.zaxor.patches.instagram.shared.igRegisterList
import app.zaxor.patches.instagram.shared.igWrittenRegs
import app.zaxor.patches.instagram.shared.markInstagramFeatureApplied
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

// ── 53. Disable Reels Completely ─────────────────────────────────────────────

@Suppress("unused")
val disableReelsCompletelyPatch = bytecodePatch(
    name = "Disable Reels completely",
    description = "Blocks Reels discovery streams, removes Reels from the tab bar and Home feed, and locks Reels swiping. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_REELS)
    dependsOn(instagramSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markInstagramFeatureApplied(InstagramFeatureId.DISABLE_REELS_COMPLETELY)
        ensureTigonNetworkBlockedHook()
        ensureFeedItemJsonFilterHook()
        ensureTabListHook()
        ensureReelPagerHook()
    }
}

// ── 54. Stop Endless Reels Vertical Scrolling ────────────────────────────────

@Suppress("unused")
val disableEndlessReelsScrollPatch = bytecodePatch(
    name = "Stop endless Reels scrolling",
    description = "Disables vertical swiping to the next Reel so you can watch linked Reels without doomscrolling. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_REELS)
    dependsOn(instagramSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markInstagramFeatureApplied(InstagramFeatureId.DISABLE_ENDLESS_REELS_SCROLL)
        ensureReelPagerHook()
    }
}

// ── 55. Keep Screen On While Playing Video ───────────────────────────────────

@Suppress("unused")
val keepScreenOnVideoPatch = bytecodePatch(
    name = "Keep screen on while playing video",
    description = "Routes View.setKeepScreenOn(boolean) through a register-safe static bridge to keep displays awake during active video playback. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_REELS)
    dependsOn(instagramSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markInstagramFeatureApplied(InstagramFeatureId.KEEP_SCREEN_ON_VIDEO)

        classDefForEach { cls ->
            if (cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
            val hits = cls.methods.any { m ->
                m.implementation?.instructions?.any { ins ->
                    (ins.opcode == Opcode.INVOKE_VIRTUAL || ins.opcode == Opcode.INVOKE_VIRTUAL_RANGE) &&
                        ins.igMethodRef()?.let { r ->
                            r.definingClass == "Landroid/view/View;" && r.name == "setKeepScreenOn" &&
                                r.parameterTypes.map(Any::toString) == listOf("Z")
                        } == true
                } == true
            }
            if (!hits) return@classDefForEach
            mutableClassDefBy(cls).methods.forEach { m ->
                val insns = m.implementation?.instructions?.toList() ?: return@forEach
                insns.forEachIndexed { idx, ins ->
                    if (ins.opcode != Opcode.INVOKE_VIRTUAL && ins.opcode != Opcode.INVOKE_VIRTUAL_RANGE) return@forEachIndexed
                    val r = ins.igMethodRef() ?: return@forEachIndexed
                    if (r.definingClass == "Landroid/view/View;" && r.name == "setKeepScreenOn" &&
                        r.parameterTypes.map(Any::toString) == listOf("Z")
                    ) {
                        val isRange = ins.opcode == Opcode.INVOKE_VIRTUAL_RANGE
                        val regList = ins.igRegisterList()
                        m.replaceInstruction(
                            idx,
                            "invoke-static${if (isRange) "/range" else ""} { $regList }, $APPEARANCE_CLASS->setKeepScreenOnBridge(Landroid/view/View;Z)V",
                        )
                    }
                }
            }
        }

        // Also hook Instagram's Reels keep-awake Window helper (calls Window.clearFlags + getWindow + 0x80)
        var sleepHelper: com.android.tools.smali.dexlib2.iface.Method? = null
        classDefForEach { cls ->
            if (sleepHelper != null || cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
            for (m in cls.methods) {
                if (AccessFlags.STATIC.isSet(m.accessFlags) || m.returnType != "V" ||
                    m.parameterTypes.map(Any::toString) != listOf("Z")
                ) continue
                val code = m.implementation?.instructions?.toList() ?: continue
                val hasClear = code.any { it.igMethodRef()?.toString() == "Landroid/view/Window;->clearFlags(I)V" }
                val hasGetWin = code.count { it.igMethodRef()?.toString() == "Landroid/app/Activity;->getWindow()Landroid/view/Window;" } == 1
                val hasFlag = code.any { (it as? NarrowLiteralInstruction)?.narrowLiteral == 0x80 }
                if (hasClear && hasGetWin && hasFlag) {
                    sleepHelper = m
                    break
                }
            }
        }
        sleepHelper?.let { sh ->
            val mut = mutableClassDefBy(sh.definingClass).methods.single {
                it.name == sh.name && it.parameterTypes == sh.parameterTypes && it.returnType == sh.returnType
            }
            val code = mut.instructions.toList()
            val getWinIdx = code.indexOfFirst {
                it.igMethodRef()?.toString() == "Landroid/app/Activity;->getWindow()Landroid/view/Window;"
            }
            val moveIdx = if (getWinIdx >= 0 && code.getOrNull(getWinIdx + 1)?.opcode == Opcode.MOVE_RESULT_OBJECT) getWinIdx + 1 else -1
            if (moveIdx >= 0) {
                val winReg = (code[moveIdx] as OneRegisterInstruction).registerA
                val p1v = mut.igParamVReg(0)
                val p1Overwritten = (0..moveIdx).any { j -> p1v in code[j].igWrittenRegs() }
                if (winReg < 16 && p1v < 16 && winReg != p1v && !p1Overwritten) {
                    mut.addInstructions(
                        moveIdx + 1,
                        "invoke-static { v$winReg, v$p1v }, $APPEARANCE_CLASS->onKeepScreenOnHelper(Landroid/view/Window;Z)V",
                    )
                }
            }
        }
    }
}

// ── 56. Conscious Scroll Gate & 24h Focus Lock ───────────────────────────────

@Suppress("unused")
val consciousScrollGatePatch = bytecodePatch(
    name = "Conscious Gate and Focus Lock",
    description = "Enforces a configurable daily scroll-time budget with a crisp gate overlay, 15-minute snooze, and optional 24-hour cooling-off Focus Lock. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_REELS)
    dependsOn(instagramSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markInstagramFeatureApplied(InstagramFeatureId.CONSCIOUS_SCROLL_GATE)
    }
}

// ── 57. Stop Video Looping ───────────────────────────────────────────────────

@Suppress("unused")
val stopVideoLoopingPatch = bytecodePatch(
    name = "Stop video looping",
    description = "Intercepts IgVideoPlayerImpl looping flags so Reels and Feed videos stop cleanly after playing once instead of looping endlessly. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_REELS)
    dependsOn(instagramSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markInstagramFeatureApplied(InstagramFeatureId.STOP_VIDEO_LOOPING)

        val (playerCls, _) = igFindPlayInternal() ?: return@execute
        // 1) Find core setLooping(Z)V methods loading "setLooping: %s"
        val coreLoopKeys = HashSet<String>()
        classDefForEach { cls ->
            if (cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
            for (m in cls.methods) {
                if (!AccessFlags.STATIC.isSet(m.accessFlags) && m.returnType == "V" &&
                    m.parameterTypes.map(Any::toString) == listOf("Z") &&
                    m.igLoadsString("setLooping: %s")
                ) {
                    coreLoopKeys.add("${m.definingClass}->${m.name}(Z)V")
                }
            }
        }
        if (coreLoopKeys.isEmpty()) return@execute

        // 2) Find engine wrapper (Z)V called by IgVideoPlayerImpl that invokes core setLooping
        val candidateWrappers = HashSet<String>()
        for (m in playerCls.methods) {
            for (ins in m.implementation?.instructions?.toList().orEmpty()) {
                if (ins.opcode != Opcode.INVOKE_VIRTUAL && ins.opcode != Opcode.INVOKE_INTERFACE) continue
                val r = ins.igMethodRef() ?: continue
                if (r.returnType == "V" && r.parameterTypes.map(Any::toString) == listOf("Z")) {
                    candidateWrappers.add(r.toString())
                }
            }
        }
        val engineLoopTargets = HashSet<String>(coreLoopKeys)
        for (sig in candidateWrappers) {
            val clsDesc = sig.substringBefore("->")
            val mName = sig.substringAfter("->").substringBefore("(")
            val targetCls = classDefByOrNull(clsDesc) ?: continue
            val m = targetCls.methods.firstOrNull {
                it.name == mName && it.returnType == "V" && it.parameterTypes.map(Any::toString) == listOf("Z")
            } ?: continue
            if (m.implementation?.instructions?.any { it.igMethodRef()?.toString() in coreLoopKeys } == true) {
                engineLoopTargets.add(sig)
            }
        }

        // 3) Hook entry of each concrete setLooping(Z)V method on p1 (avoids mutating coalesced kRegTypeZero registers at call sites)
        for (sig in engineLoopTargets) {
            val clsDesc = sig.substringBefore("->")
            val mName = sig.substringAfter("->").substringBefore("(")
            val mutCls = mutableClassDefByOrNull(clsDesc) ?: continue
            val m = mutCls.methods.firstOrNull {
                !AccessFlags.STATIC.isSet(it.accessFlags) && it.name == mName &&
                    it.returnType == "V" && it.parameterTypes.map(Any::toString) == listOf("Z") &&
                    it.implementation != null
            } ?: continue
            if (!m.igBranchesToEntry() && m.igParamVReg(0) < 256) {
                m.addInstructions(
                    0,
                    """
                        invoke-static/range { p1 .. p1 }, $APPEARANCE_CLASS->filterVideoLooping(Z)Z
                        move-result p1
                    """.trimIndent(),
                )
            }
        }
    }
}

// ── 58. Disable Video Autoplay (Tap to Play) ─────────────────────────────────

@Suppress("unused")
val disableVideoAutoplayPatch = bytecodePatch(
    name = "Disable video autoplay",
    description = "Prevents videos from autoplaying as you scroll via VideoAutoplayChecker and IgVideoPlayerImpl tap-window gating so videos start only when you tap. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_REELS)
    dependsOn(instagramSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markInstagramFeatureApplied(InstagramFeatureId.DISABLE_VIDEO_AUTOPLAY)

        // 1) VideoAutoplayChecker: wrap every RETURN with filterVideoAutoplay(Z)Z
        Fingerprint(
            returnType = "Z",
            parameters = emptyList(),
            strings = listOf("VideoAutoplayChecker", "zero_rating_or_data_saver"),
            custom = { m, _ -> !AccessFlags.STATIC.isSet(m.accessFlags) },
        ).methodOrNull?.apply {
            val code = instructions.toList()
            for (idx in code.indices.filter { code[it].opcode == Opcode.RETURN }.reversed()) {
                val reg = (code[idx] as OneRegisterInstruction).registerA
                replaceInstruction(idx, "invoke-static/range { v$reg .. v$reg }, $APPEARANCE_CLASS->filterVideoAutoplay(Z)Z")
                addInstructions(idx + 1, "move-result v$reg\nreturn v$reg")
            }
        }

        // 2) Tap clock on IgFragmentActivity.dispatchTouchEvent(MotionEvent)Z
        mutableClassDefByOrNull("Lcom/instagram/base/activity/IgFragmentActivity;")?.methods?.firstOrNull {
            it.name == "dispatchTouchEvent" && it.returnType == "Z" &&
                it.parameterTypes.map(Any::toString) == listOf("Landroid/view/MotionEvent;") &&
                it.implementation != null
        }?.addInstructions(
            0,
            "invoke-static/range { p1 .. p1 }, $APPEARANCE_CLASS->onTouchDispatch(Landroid/view/MotionEvent;)V",
        )

        // 3) Gate IgVideoPlayerImpl.playInternal(owner, String reason, Z, Z)V
        igFindPlayInternal()?.second?.apply {
            if (igLocalCount() >= 1 && !igBranchesToEntry()) {
                addInstructionsWithLabels(
                    0,
                    """
                        invoke-static/range { p1 .. p1 }, $APPEARANCE_CLASS->shouldHoldAutoplayStart(Ljava/lang/String;)Z
                        move-result v0
                        if-eqz v0, :ig_orig_play_int
                        return-void
                    """.trimIndent(),
                    ExternalLabel("ig_orig_play_int", getInstruction(0)),
                )
            }
        }
    }
}

// ── 59. Start Reels & Stories With Sound ─────────────────────────────────────

private data class AudioStateAnchors(
    val factory: MethodReference,
    val getter: MethodReference,
    val setter: MethodReference,
    val setterTakesTwoBools: Boolean,
)

@Suppress("unused")
val startMediaWithSoundPatch = bytecodePatch(
    name = "Start Reels and Stories with sound",
    description = "Automatically unmutes Reels and Stories when media volume is turned up and cleanly restores mute when you leave the viewer. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_REELS)
    dependsOn(instagramSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markInstagramFeatureApplied(InstagramFeatureId.START_MEDIA_WITH_SOUND)

        // Discover account audio state (factory(UserSession)->State, get()Z, xor-int/lit8 1, set(Z or Z,Z)V)
        var audio: AudioStateAnchors? = null
        classDefForEach { cls ->
            if (audio != null || cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
            if (!cls.methods.any { it.igLoadsString("ClipsVideoPlayerController.pauseCurrentPlayer pauseReason=") }) {
                return@classDefForEach
            }
            for (m in cls.methods) {
                val code = m.implementation?.instructions?.toList() ?: continue
                for (i in 0 until code.size - 5) {
                    if (code[i].opcode != Opcode.INVOKE_STATIC) continue
                    val fac = code[i].igMethodRef() ?: continue
                    if (fac.parameterTypes.map(Any::toString) != listOf(USER_SESSION) || !fac.returnType.startsWith("L")) continue
                    if (code[i + 1].opcode != Opcode.MOVE_RESULT_OBJECT) continue
                    val stateType = fac.returnType
                    val getIdx = (i + 2 until minOf(i + 8, code.size)).firstOrNull { j ->
                        code[j].opcode == Opcode.INVOKE_VIRTUAL && code[j].igMethodRef()?.let { r ->
                            r.definingClass == stateType && r.returnType == "Z" && r.parameterTypes.isEmpty()
                        } == true
                    } ?: continue
                    val xorIdx = (getIdx + 1 until minOf(getIdx + 5, code.size)).firstOrNull { j ->
                        code[j].opcode == Opcode.XOR_INT_LIT8 && (code[j] as? NarrowLiteralInstruction)?.narrowLiteral == 1
                    } ?: continue
                    val setIdx = (xorIdx + 1 until minOf(xorIdx + 6, code.size)).firstOrNull { j ->
                        code[j].opcode == Opcode.INVOKE_VIRTUAL && code[j].igMethodRef()?.let { r ->
                            r.definingClass == stateType && r.returnType == "V" &&
                                (r.parameterTypes.map(Any::toString) == listOf("Z") ||
                                    r.parameterTypes.map(Any::toString) == listOf("Z", "Z"))
                        } == true
                    } ?: continue
                    val setRef = code[setIdx].igMethodRef()!!
                    audio = AudioStateAnchors(
                        factory = fac,
                        getter = code[getIdx].igMethodRef()!!,
                        setter = setRef,
                        setterTakesTwoBools = setRef.parameterTypes.size == 2,
                    )
                    break
                }
                if (audio != null) break
            }
        }
        val state = audio ?: return@execute

        fun findSessionGetter(clsDesc: String): MethodReference? {
            var cur: String? = clsDesc
            var depth = 0
            while (cur != null && cur.startsWith("L") && depth++ < 12) {
                val c = classDefByOrNull(cur) ?: break
                val getter = c.methods.singleOrNull { m ->
                    !AccessFlags.STATIC.isSet(m.accessFlags) && AccessFlags.PUBLIC.isSet(m.accessFlags) &&
                        !AccessFlags.BRIDGE.isSet(m.accessFlags) &&
                        m.parameterTypes.isEmpty() && m.returnType == USER_SESSION
                }
                if (getter != null) return getter
                cur = c.superclass
            }
            return null
        }

        fun hookViewerSoundLifecycle(clsDesc: String) {
            val mutCls = mutableClassDefByOrNull(clsDesc) ?: return
            val sessionGetter = findSessionGetter(clsDesc) ?: return
            val onCreate = mutCls.methods.singleOrNull {
                it.name == "onCreate" && it.returnType == "V" &&
                    it.parameterTypes.map(Any::toString) == listOf("Landroid/os/Bundle;") &&
                    it.implementation != null
            }
            val onPause = mutCls.methods.singleOrNull {
                it.name == "onPause" && it.returnType == "V" && it.parameterTypes.isEmpty() && it.implementation != null
            }
            val onResume = mutCls.methods.singleOrNull {
                it.name == "onResume" && it.returnType == "V" && it.parameterTypes.isEmpty() && it.implementation != null
            }

            if (!igMakeMethodPublic(state.factory) || !igMakeMethodPublic(state.getter) || !igMakeMethodPublic(state.setter)) {
                return
            }
            val setTail = if (state.setterTakesTwoBools) {
                "const/4 v2, 0x0\ninvoke-virtual { v0, v1, v2 }, ${state.setter}"
            } else {
                "invoke-virtual { v0, v1 }, ${state.setter}"
            }

            if (onCreate != null && onCreate.igLocalCount() >= 3) {
                val code = onCreate.instructions.toList()
                val retSites = code.indices.filter {
                    code[it].opcode == Opcode.RETURN_VOID && !onCreate.igIndexInTryBlock(it)
                }
                // Hook at RETURN_VOID exits AFTER super.onCreate() & userSession initialization so getSession() is always ready
                for (retIdx in retSites.reversed()) {
                    onCreate.igAddInstructionsAtControlFlowLabel(
                        retIdx,
                        """
                            invoke-static { }, $APPEARANCE_CLASS->shouldStartWithSound()Z
                            move-result v0
                            if-eqz v0, :ig_skip_sound_open
                            invoke-virtual/range { p0 .. p0 }, $sessionGetter
                            move-result-object v0
                            if-eqz v0, :ig_skip_sound_open
                            invoke-static { v0 }, ${state.factory}
                            move-result-object v0
                            if-eqz v0, :ig_skip_sound_open
                            invoke-virtual { v0 }, ${state.getter}
                            move-result v1
                            move-object/from16 v2, p0
                            invoke-static { v2, v1 }, $APPEARANCE_CLASS->onMediaSoundOpened(Ljava/lang/Object;Z)Z
                            move-result v1
                            $setTail
                            :ig_skip_sound_open
                            nop
                        """.trimIndent(),
                    )
                }
            }
            if (onPause != null && onPause.igLocalCount() >= 3 && !onPause.igBranchesToEntry()) {
                val muteTail = if (state.setterTakesTwoBools) {
                    "const/4 v1, 0x0\nconst/4 v2, 0x0\ninvoke-virtual { v0, v1, v2 }, ${state.setter}"
                } else {
                    "const/4 v1, 0x0\ninvoke-virtual { v0, v1 }, ${state.setter}"
                }
                onPause.addInstructionsWithLabels(
                    0,
                    """
                        invoke-virtual/range { p0 .. p0 }, $sessionGetter
                        move-result-object v0
                        if-eqz v0, :ig_skip_sound_pause
                        invoke-static { v0 }, ${state.factory}
                        move-result-object v0
                        if-eqz v0, :ig_skip_sound_pause
                        invoke-virtual { v0 }, ${state.getter}
                        move-result v1
                        move-object/from16 v2, p0
                        invoke-static { v2, v1 }, $APPEARANCE_CLASS->onMediaSoundPaused(Ljava/lang/Object;Z)Z
                        move-result v1
                        if-eqz v1, :ig_skip_sound_pause
                        $muteTail
                    """.trimIndent(),
                    ExternalLabel("ig_skip_sound_pause", onPause.getInstruction(0)),
                )
            }
            if (onResume != null && onResume.igLocalCount() >= 3 && !onResume.igBranchesToEntry()) {
                val unmuteTail = if (state.setterTakesTwoBools) {
                    "const/4 v1, 0x1\nconst/4 v2, 0x0\ninvoke-virtual { v0, v1, v2 }, ${state.setter}"
                } else {
                    "const/4 v1, 0x1\ninvoke-virtual { v0, v1 }, ${state.setter}"
                }
                onResume.addInstructionsWithLabels(
                    0,
                    """
                        invoke-static/range { p0 .. p0 }, $APPEARANCE_CLASS->shouldRestoreSoundOnResume(Ljava/lang/Object;)Z
                        move-result v0
                        if-eqz v0, :ig_skip_sound_resume
                        invoke-virtual/range { p0 .. p0 }, $sessionGetter
                        move-result-object v0
                        if-eqz v0, :ig_skip_sound_resume
                        invoke-static { v0 }, ${state.factory}
                        move-result-object v0
                        if-eqz v0, :ig_skip_sound_resume
                        $unmuteTail
                    """.trimIndent(),
                    ExternalLabel("ig_skip_sound_resume", onResume.getInstruction(0)),
                )
            }
        }

        // Hook ClipsViewerFragment (Reels)
        Fingerprint(
            name = "onCreate",
            returnType = "V",
            parameters = listOf("Landroid/os/Bundle;"),
            strings = listOf("ClipsViewerFragment.onCreate"),
        ).classDefOrNull?.type?.let(::hookViewerSoundLifecycle)

        // Hook ReelViewerFragment (Stories)
        hookViewerSoundLifecycle("Linstagram/features/stories/fragment/ReelViewerFragment;")
    }
}
