// patches/src/main/kotlin/app/zaxor/patches/instagram/stories/InstagramStoriesReelsSupersetPatches.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / 6 Wave M Stories & Reels Superset patches for Instagram X0R
// Adapted from SysAdminDoc/HushGram (GPL-3.0) with zero hardcoded obfuscated class names.

package app.zaxor.patches.instagram.stories

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.util.smali.ExternalLabel
import app.zaxor.patches.instagram.settings.instagramSettingsMenuPatch
import app.zaxor.patches.instagram.shared.IG_REEL_ITEM
import app.zaxor.patches.instagram.shared.InstagramConstants.CATEGORY_REELS
import app.zaxor.patches.instagram.shared.InstagramConstants.CATEGORY_STORIES
import app.zaxor.patches.instagram.shared.InstagramConstants.COMPATIBILITY_INSTAGRAM
import app.zaxor.patches.instagram.shared.InstagramConstants.EXTENSION_FILE
import app.zaxor.patches.instagram.shared.InstagramConstants.EXTENSION_PREFIX
import app.zaxor.patches.instagram.shared.InstagramConstants.SUPERSET_HOOKS_CLASS
import app.zaxor.patches.instagram.shared.InstagramConstants.USER_SESSION
import app.zaxor.patches.instagram.shared.InstagramFeatureId
import app.zaxor.patches.instagram.shared.igAnswerFlagLoads
import app.zaxor.patches.instagram.shared.igArgRegs
import app.zaxor.patches.instagram.shared.igFindFlagLoads
import app.zaxor.patches.instagram.shared.igFindFreeLocalsAt
import app.zaxor.patches.instagram.shared.igJumpTargets
import app.zaxor.patches.instagram.shared.igLoadsString
import app.zaxor.patches.instagram.shared.igMethodRef
import app.zaxor.patches.instagram.shared.igParamVReg
import app.zaxor.patches.instagram.shared.markInstagramFeatureApplied
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction

// ==================== 1. Loop a Story ====================

@Suppress("unused")
val loopStoryPatch = bytecodePatch(
    name = "Loop a story",
    description = "Replays the current story from the beginning when it finishes instead of advancing to the next story.",
    default = false,
) {
    category(CATEGORY_STORIES)
    dependsOn(instagramSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    compatibleWith(COMPATIBILITY_INSTAGRAM)

    execute {
        val flag = 0x810f4a00015588L
        val storyViewer = "Linstagram/features/stories/fragment/ReelViewerFragment;"
        val all = igFindFlagLoads("Loop a story", flag, "Z")
        val reads = all.filter { it.type == storyViewer }.ifEmpty { all }
        val read = reads.singleOrNull()
            ?: throw PatchException("Instagram Loop Story: Expected 1 story loop flag read in $storyViewer, found ${reads.size}.")
        val hook = "$SUPERSET_HOOKS_CLASS->loopStoryFlag(I)Z"
        igAnswerFlagLoads(listOf(read to hook))
        markInstagramFeatureApplied(InstagramFeatureId.LOOP_STORY)
    }
}

// ==================== 2. Smooth Story Opening ====================

@Suppress("unused")
val smoothStoryOpenPatch = bytecodePatch(
    name = "Smooth story opening",
    description = "Softens the story reveal spring stiffness and critically damps bounce for a gentler zoom transition when opening stories.",
    default = false,
) {
    category(CATEGORY_STORIES)
    dependsOn(instagramSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    compatibleWith(COMPATIBILITY_INSTAGRAM)

    execute {
        val animateReveal = "ReelViewerAnimator.animateReveal"
        val stiffnessCheck = "Spring stiffness constant must be positive."
        val dampingCheck = "Damping ratio must be non-negative"

        val stiffnessSetters = hashSetOf<String>()
        val dampingSetters = hashSetOf<String>()
        val revealHolders = mutableListOf<ClassDef>()

        classDefForEach { cd ->
            if (cd.type.startsWith(EXTENSION_PREFIX) || cd.type.startsWith("Lapp/zaxor/")) return@classDefForEach
            var hasReveal = false
            for (m in cd.methods) {
                if (m.implementation == null) continue
                if (m.returnType == "V" && m.parameterTypes.map(CharSequence::toString) == listOf("F")) {
                    if (m.igLoadsString(stiffnessCheck)) stiffnessSetters += "${cd.type}->${m.name}"
                    if (m.igLoadsString(dampingCheck)) dampingSetters += "${cd.type}->${m.name}"
                }
                if (!hasReveal && m.igLoadsString(animateReveal)) hasReveal = true
            }
            if (hasReveal) revealHolders += cd
        }
        if (stiffnessSetters.isEmpty() || dampingSetters.isEmpty()) {
            throw PatchException("Instagram Smooth Story Open: Spring setters not found (stiff=${stiffnessSetters.size}, damp=${dampingSetters.size}).")
        }

        fun callsTo(m: Method, setters: Set<String>): List<Int> {
            val code = m.implementation?.instructions?.toList() ?: return emptyList()
            return code.indices.filter { idx ->
                val insn = code[idx]
                val ref = insn.igMethodRef()
                (insn.opcode == Opcode.INVOKE_VIRTUAL || insn.opcode == Opcode.INVOKE_VIRTUAL_RANGE) &&
                    ref != null &&
                    "${ref.definingClass}->${ref.name}" in setters &&
                    ref.returnType == "V" &&
                    ref.parameterTypes.map(CharSequence::toString) == listOf("F")
            }
        }

        val animator = revealHolders.filter { cd -> cd.methods.any { callsTo(it, stiffnessSetters).isNotEmpty() } }
            .singleOrNull()
            ?: throw PatchException("Instagram Smooth Story Open: Expected 1 ReelViewerAnimator class.")

        data class CallSite(val method: Method, val at: Int, val reg: Int, val hook: String)
        fun pick(setters: Set<String>, label: String, hook: String): CallSite {
            val found = animator.methods.flatMap { m -> callsTo(m, setters).map { m to it } }
            val (m, at) = found.singleOrNull()
                ?: throw PatchException("Instagram Smooth Story Open: Expected 1 $label setter call, found ${found.size}.")
            if (at in m.igJumpTargets()) throw PatchException("Instagram Smooth Story Open: $label call is a jump target.")
            val insn = m.implementation!!.instructions.elementAt(at)
            val reg = when (insn) {
                is FiveRegisterInstruction -> insn.registerD
                is RegisterRangeInstruction -> insn.startRegister + 1
                else -> throw PatchException("Instagram Smooth Story Open: Unsupported $label call form.")
            }
            return CallSite(m, at, reg, hook)
        }

        val stiffSite = pick(stiffnessSetters, "stiffness", "$SUPERSET_HOOKS_CLASS->easeStoryStiffness(F)F")
        val dampSite = pick(dampingSetters, "damping", "$SUPERSET_HOOKS_CLASS->easeStoryDamping(F)F")

        val mutAnim = mutableClassDefBy(animator.type)
        for (site in listOf(stiffSite, dampSite).sortedByDescending { it.at }) {
            val mut = mutAnim.methods.single {
                it.name == site.method.name && it.returnType == site.method.returnType &&
                    it.parameterTypes.map(CharSequence::toString) == site.method.parameterTypes.map(CharSequence::toString)
            }
            mut.addInstructions(
                site.at,
                """
                    invoke-static/range { v${site.reg} .. v${site.reg} }, ${site.hook}
                    move-result v${site.reg}
                """.trimIndent(),
            )
        }

        markInstagramFeatureApplied(InstagramFeatureId.SMOOTH_STORY_OPEN)
    }
}

// ==================== 3. Show a Story's Exact Time ====================

@Suppress("unused")
val showStoryExactTimePatch = bytecodePatch(
    name = "Show a story's exact time",
    description = "Replaces relative story age text (e.g. '3h') with the exact localized posting date and time.",
    default = false,
) {
    category(CATEGORY_STORIES)
    dependsOn(instagramSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    compatibleWith(COMPATIBILITY_INSTAGRAM)

    execute {
        val relativeHeaderFlag = 0x8113a700016d88L
        val reelItemClass = classDefByOrNull(IG_REEL_ITEM)
            ?: throw PatchException("Instagram Show Story Exact Time: $IG_REEL_ITEM not found.")

        val labelMethods = reelItemClass.methods.filter { m ->
            !AccessFlags.STATIC.isSet(m.accessFlags) &&
                m.returnType == "Ljava/lang/String;" &&
                m.parameterTypes.map(CharSequence::toString) == listOf("Landroid/content/Context;") &&
                m.implementation != null
        }
        val label = labelMethods.singleOrNull()
            ?: throw PatchException("Instagram Show Story Exact Time: Expected 1 (Context)String time label on $IG_REEL_ITEM, found ${labelMethods.size}.")

        val code = label.implementation!!.instructions.toList()
        val convIdx = code.indices.filter { code[it].opcode == Opcode.LONG_TO_DOUBLE }.singleOrNull()
            ?: throw PatchException("Instagram Show Story Exact Time: Expected 1 long-to-double in ${label.name}.")
        val conv = code[convIdx] as TwoRegisterInstruction
        val secReg = conv.registerB
        if (convIdx in label.igJumpTargets()) {
            throw PatchException("Instagram Show Story Exact Time: long-to-double is a jump target.")
        }
        val answerReg = igFindFreeLocalsAt(label, convIdx, 1, highest = 255)?.single()
            ?: throw PatchException("Instagram Show Story Exact Time: No free local register at $convIdx.")

        val headerLoads = igFindFlagLoads("Show a story's exact time", relativeHeaderFlag, "Z")

        val mutLabel = mutableClassDefBy(IG_REEL_ITEM).methods.single {
            it.name == label.name && it.returnType == "Ljava/lang/String;" &&
                it.parameterTypes.map(CharSequence::toString) == listOf("Landroid/content/Context;")
        }
        val convInsn = mutLabel.getInstruction(convIdx)
        mutLabel.addInstructionsWithLabels(
            convIdx,
            """
                invoke-static/range { v$secReg .. v${secReg + 1} }, $SUPERSET_HOOKS_CLASS->storyExactTimeLabel(J)Ljava/lang/String;
                move-result-object v$answerReg
                if-eqz v$answerReg, :zaxor_story_time_stock
                return-object v$answerReg
            """.trimIndent(),
            ExternalLabel("zaxor_story_time_stock", convInsn),
        )

        if (headerLoads.isNotEmpty()) {
            val hook = "$SUPERSET_HOOKS_CLASS->storyRelativeHeaderFlag(I)Z"
            igAnswerFlagLoads(headerLoads.map { it to hook })
        }

        markInstagramFeatureApplied(InstagramFeatureId.SHOW_STORY_EXACT_TIME)
    }
}

// ==================== 4. Pinch to Zoom on Reels ====================

@Suppress("unused")
val pinchZoomReelsPatch = bytecodePatch(
    name = "Pinch to zoom on Reels",
    description = "Enables two-finger pinch-to-zoom gestures on playing Reels via MobileConfig flag override (restart required).",
    default = false,
) {
    category(CATEGORY_REELS)
    dependsOn(instagramSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    compatibleWith(COMPATIBILITY_INSTAGRAM)

    execute {
        val zoomableFlag = 0x8105b700011aa5L
        val gestureFlag = 0x208105b700021aa6L
        val zoomableLoads = igFindFlagLoads("Pinch to zoom on Reels", zoomableFlag, "Z")
        val gestureLoads = igFindFlagLoads("Pinch to zoom on Reels", gestureFlag, "Z")
        if (zoomableLoads.isEmpty() || gestureLoads.isEmpty()) {
            throw PatchException("Instagram Pinch Zoom Reels: Missing MobileConfig reads (zoomable=${zoomableLoads.size}, gesture=${gestureLoads.size}).")
        }
        val hook = "$SUPERSET_HOOKS_CLASS->enableReelPinchZoom(I)Z"
        igAnswerFlagLoads((zoomableLoads + gestureLoads).map { it to hook })
        markInstagramFeatureApplied(InstagramFeatureId.PINCH_ZOOM_REELS)
    }
}

// ==================== 5. Keep the Reels Top Bar ====================

@Suppress("unused")
val keepReelsTopBarPatch = bytecodePatch(
    name = "Keep the Reels top bar",
    description = "Keeps the Reels header title and top action buttons visible while scrolling through Reels.",
    default = false,
) {
    category(CATEGORY_REELS)
    dependsOn(instagramSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    compatibleWith(COMPATIBILITY_INSTAGRAM)

    execute {
        val actionBarDesc = "Linstagram/features/clips/viewer/actionbar/ClipsViewerActionBar;"
        val actionBar = classDefByOrNull(actionBarDesc)
            ?: throw PatchException("Instagram Keep Reels Top Bar: $actionBarDesc not found.")

        val scrolls = actionBar.methods.filter { m ->
            val p = m.parameterTypes.map(CharSequence::toString)
            !AccessFlags.STATIC.isSet(m.accessFlags) &&
                m.returnType == "V" &&
                m.implementation != null &&
                p.size == 9 &&
                p[0] == USER_SESSION &&
                p.subList(2, 4) == listOf("I", "I") &&
                p.subList(4, 9).all { it == "Z" }
        }
        val scroll = scrolls.singleOrNull()
            ?: throw PatchException("Instagram Keep Reels Top Bar: Expected 1 scroll method on $actionBarDesc, found ${scrolls.size}.")

        val mut = mutableClassDefBy(actionBarDesc).methods.single {
            it.name == scroll.name && it.returnType == "V" &&
                it.parameterTypes.map(CharSequence::toString) == scroll.parameterTypes.map(CharSequence::toString)
        }
        val flagReg = mut.igParamVReg(5)
        mut.addInstructions(
            0,
            """
                invoke-static/range { v$flagReg .. v$flagReg }, $SUPERSET_HOOKS_CLASS->keepReelsTopBarInPlace(I)Z
                move-result v$flagReg
            """.trimIndent(),
        )

        markInstagramFeatureApplied(InstagramFeatureId.KEEP_REELS_TOP_BAR)
    }
}

// ==================== 6. Hide the 2x Popup on Reels ====================

@Suppress("unused")
val hideReelFastPlayLabelPatch = bytecodePatch(
    name = "Hide the 2x popup on Reels",
    description = "Hides the floating 2x speed-hold overlay and speed-lock toast messages on Reels while keeping 2x playback working.",
    default = false,
) {
    category(CATEGORY_REELS)
    dependsOn(instagramSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    compatibleWith(COMPATIBILITY_INSTAGRAM)

    execute {
        val swipeIndicator = "swipe_indicator"
        val activeIcon = "2x_active_icon"
        val toastDesc = "Landroid/widget/Toast;"
        val lockGravity = 0x31
        val narrowConsts = setOf(Opcode.CONST_4, Opcode.CONST_16, Opcode.CONST)

        fun Instruction.callsToast(name: String, paramSig: String): Boolean {
            if (opcode != Opcode.INVOKE_VIRTUAL && opcode != Opcode.INVOKE_VIRTUAL_RANGE) return false
            val ref = igMethodRef() ?: return false
            return ref.definingClass == toastDesc && ref.name == name && ref.returnType == "V" &&
                ref.parameterTypes.joinToString("") { it.toString() } == paramSig
        }

        val renders = mutableListOf<Method>()
        val toastMatches = mutableListOf<Triple<Method, List<Instruction>, List<Int>>>()

        classDefForEach { cd ->
            if (cd.type.startsWith(EXTENSION_PREFIX) || cd.type.startsWith("Lapp/zaxor/")) return@classDefForEach
            for (m in cd.methods) {
                val impl = m.implementation ?: continue
                if (!AccessFlags.STATIC.isSet(m.accessFlags) &&
                    m.parameterTypes.size == 1 &&
                    m.returnType.startsWith("L") &&
                    m.igLoadsString(swipeIndicator)
                ) {
                    renders += m
                }
                val code = impl.instructions.toList()
                val shows = code.indices.filter { at ->
                    if (!code[at].callsToast("show", "")) return@filter false
                    val toastReg = code[at].igArgRegs().singleOrNull() ?: return@filter false
                    val setGrav = code.getOrNull(at - 1)?.takeIf { it.callsToast("setGravity", "III") }?.igArgRegs()
                        ?: return@filter false
                    if (setGrav.size != 4 || setGrav[0] != toastReg) return@filter false
                    val lit = code.getOrNull(at - 2)?.takeIf { it.opcode in narrowConsts } ?: return@filter false
                    (lit as OneRegisterInstruction).registerA == setGrav[1] &&
                        (lit as NarrowLiteralInstruction).narrowLiteral == lockGravity
                }
                if (shows.isNotEmpty()) toastMatches += Triple(m, code, shows)
            }
        }

        val render = renders.singleOrNull()
            ?: throw PatchException("Instagram Hide 2x Popup: Expected 1 fast-play render loading $swipeIndicator, found ${renders.size}.")
        val owner = classDefByOrNull(render.definingClass)!!
        val rCode = render.implementation!!.instructions.toList()
        val labelCallIdx = rCode.indices.filter { at ->
            val ref = rCode[at].igMethodRef() ?: return@filter false
            (rCode[at].opcode == Opcode.INVOKE_DIRECT || rCode[at].opcode == Opcode.INVOKE_DIRECT_RANGE) &&
                ref.definingClass == render.definingClass &&
                owner.methods.any { m ->
                    m.name == ref.name && m.returnType == ref.returnType &&
                        m.parameterTypes.map(Any::toString) == ref.parameterTypes.map(Any::toString) &&
                        m.igLoadsString(activeIcon)
                }
        }.singleOrNull()
            ?: throw PatchException("Instagram Hide 2x Popup: Expected 1 label builder call loading $activeIcon.")

        val moveRes = rCode.getOrNull(labelCallIdx + 1)
        val retObj = rCode.getOrNull(labelCallIdx + 2)
        if (moveRes?.opcode != Opcode.MOVE_RESULT_OBJECT || retObj?.opcode != Opcode.RETURN_OBJECT ||
            (moveRes as OneRegisterInstruction).registerA != (retObj as OneRegisterInstruction).registerA ||
            (labelCallIdx + 2) in render.igJumpTargets()
        ) {
            throw PatchException("Instagram Hide 2x Popup: Unexpected return sequence after 2x label builder.")
        }
        val retReg = (retObj as OneRegisterInstruction).registerA
        val mutRender = mutableClassDefBy(render.definingClass).methods.single {
            it.name == render.name && it.returnType == render.returnType &&
                it.parameterTypes.map(Any::toString) == render.parameterTypes.map(Any::toString)
        }
        val returnCastType = mutRender.returnType
        mutRender.replaceInstruction(
            labelCallIdx + 2,
            "invoke-static/range { v$retReg .. v$retReg }, $SUPERSET_HOOKS_CLASS->filterReelFastPlayLabel(Ljava/lang/Object;)Ljava/lang/Object;",
        )
        mutRender.addInstructions(
            labelCallIdx + 3,
            """
                move-result-object v$retReg
                check-cast v$retReg, $returnCastType
                return-object v$retReg
            """.trimIndent(),
        )

        toastMatches.singleOrNull()?.let { (tMethod, tCode, shows) ->
            val mutToast = mutableClassDefBy(tMethod.definingClass).methods.single {
                it.name == tMethod.name && it.returnType == tMethod.returnType &&
                    it.parameterTypes.map(Any::toString) == tMethod.parameterTypes.map(Any::toString)
            }
            for (at in shows.sortedDescending()) {
                val reg = tCode[at].igArgRegs().single()
                mutToast.replaceInstruction(
                    at,
                    "invoke-static/range { v$reg .. v$reg }, $SUPERSET_HOOKS_CLASS->filterReelSpeedLockToast($toastDesc)V",
                )
            }
        }

        markInstagramFeatureApplied(InstagramFeatureId.HIDE_REEL_FAST_PLAY_LABEL)
    }
}
