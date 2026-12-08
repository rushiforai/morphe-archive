// patches/src/main/kotlin/app/zaxor/patches/instagram/stories/InstagramStoriesPatches.kt
// Kotlin / Morphe Patcher 2.7 / 7 Stories Controls patches for Instagram X0R

package app.zaxor.patches.instagram.stories

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.smali.ExternalLabel
import app.zaxor.patches.instagram.settings.instagramSettingsMenuPatch
import app.zaxor.patches.instagram.shared.InstagramConstants.APPEARANCE_CLASS
import app.zaxor.patches.instagram.shared.InstagramConstants.CATEGORY_STORIES
import app.zaxor.patches.instagram.shared.InstagramConstants.COMPATIBILITY_INSTAGRAM
import app.zaxor.patches.instagram.shared.InstagramConstants.EXTENSION_FILE
import app.zaxor.patches.instagram.shared.InstagramConstants.EXTENSION_PREFIX
import app.zaxor.patches.instagram.shared.InstagramConstants.MEDIA_CLASS
import app.zaxor.patches.instagram.shared.InstagramConstants.MEDIA_CLASS_IG
import app.zaxor.patches.instagram.shared.InstagramConstants.NETWORK_FEED_CLASS
import app.zaxor.patches.instagram.shared.InstagramConstants.USER_CLASS_IG
import app.zaxor.patches.instagram.shared.InstagramFeatureId
import app.zaxor.patches.instagram.shared.IG_REEL_ITEM
import app.zaxor.patches.instagram.shared.ensureStoryItemMediaBridge
import app.zaxor.patches.instagram.shared.ensureStorySwipeUpHook
import app.zaxor.patches.instagram.shared.ensureTigonNetworkBlockedHook
import app.zaxor.patches.instagram.shared.ensureTouchDispatchHook
import app.zaxor.patches.instagram.shared.ensureUserBridges
import app.zaxor.patches.instagram.shared.igArgRegs
import app.zaxor.patches.instagram.shared.igBranchesToEntry
import app.zaxor.patches.instagram.shared.igFieldRef
import app.zaxor.patches.instagram.shared.igLoadsString
import app.zaxor.patches.instagram.shared.igLocalCount
import app.zaxor.patches.instagram.shared.igMakeClassPublic
import app.zaxor.patches.instagram.shared.igMakeFieldPublic
import app.zaxor.patches.instagram.shared.igMakeMethodPublic
import app.zaxor.patches.instagram.shared.igMethodRef
import app.zaxor.patches.instagram.shared.igPandoGetter
import app.zaxor.patches.instagram.shared.igReadRegs
import app.zaxor.patches.instagram.shared.igReturnVoidIf
import app.zaxor.patches.instagram.shared.igRewriteCheckedObjectBridge
import app.zaxor.patches.instagram.shared.igRewriteStaticStub
import app.zaxor.patches.instagram.shared.igSkipProfileHeaderItemType
import app.zaxor.patches.instagram.shared.igStringLoadedAt
import app.zaxor.patches.instagram.shared.igStringRef
import app.zaxor.patches.instagram.shared.markInstagramFeatureApplied
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

// ── 57. Disable Story Swipe-Up Reply Gesture ─────────────────────────────────

@Suppress("unused")
val disableStorySwipeUpPatch = bytecodePatch(
    name = "Disable Story swipe-up reply",
    description = "Blocks the accidental swipe-up reply gesture on Stories while keeping the reply composer clickable. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_STORIES)
    dependsOn(instagramSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markInstagramFeatureApplied(InstagramFeatureId.DISABLE_STORY_SWIPE_UP)
        ensureStorySwipeUpHook()
    }
}

// ── 58. Inspect Hidden Story Mentions ────────────────────────────────────────

@Suppress("unused")
val storyMentionIndicatorPatch = bytecodePatch(
    name = "Inspect hidden Story mentions",
    description = "Extracts real @mentions from each Story's reel_mentions model at ReelViewerItemBinder.bindMedia, shows a clickable @N badge in the Story header, and logs @usernames locally. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_STORIES)
    dependsOn(instagramSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markInstagramFeatureApplied(InstagramFeatureId.STORY_MENTION_INDICATOR)
        ensureUserBridges()
        ensureStoryItemMediaBridge()

        val reelViewGroup = "Lcom/instagram/reels/viewer/common/ReelViewGroup;"
        fun com.android.tools.smali.dexlib2.iface.Method.isStringPool(): Boolean =
            AccessFlags.STATIC.isSet(accessFlags) && returnType == "Ljava/lang/String;" &&
                parameterTypes.map(Any::toString) == listOf("I")

        // 1) Wire Media -> reel_mentions and mention interface -> User bridges
        val mentionsGetter = igPandoGetter(MEDIA_CLASS_IG, "reel_mentions", "Ljava/util/List;")
        if (mentionsGetter != null && igMakeMethodPublic(mentionsGetter)) {
            igRewriteCheckedObjectBridge(
                MEDIA_CLASS, "mediaReelMentions", "Ljava/util/List;", MEDIA_CLASS_IG,
                "invoke-virtual { p0 }, $MEDIA_CLASS_IG->${mentionsGetter.name}()Ljava/util/List;",
            )
            val mentionTypes = mentionsGetter.implementation?.instructions?.toList().orEmpty()
                .filter { it.opcode == Opcode.CONST_CLASS }
                .mapNotNull { ((it as? ReferenceInstruction)?.reference as? TypeReference)?.type }
                .distinct()
            val mentionCls = mentionTypes.singleOrNull()?.let { classDefByOrNull(it) }
            val userHolder = mentionCls?.interfaces?.mapNotNull { ifaceName ->
                val iface = classDefByOrNull(ifaceName) ?: return@mapNotNull null
                if (!AccessFlags.INTERFACE.isSet(iface.accessFlags)) return@mapNotNull null
                val userGetter = iface.methods.filter { gm ->
                    gm.parameterTypes.isEmpty() && gm.returnType == USER_CLASS_IG &&
                        AccessFlags.ABSTRACT.isSet(gm.accessFlags) && !AccessFlags.STATIC.isSet(gm.accessFlags)
                }.singleOrNull() ?: return@mapNotNull null
                iface to userGetter
            }?.singleOrNull()
            if (userHolder != null) {
                val (iface, userGetter) = userHolder
                igRewriteCheckedObjectBridge(
                    MEDIA_CLASS, "storyMentionUser", "Ljava/lang/Object;", iface.type,
                    "invoke-interface { p0 }, ${iface.type}->${userGetter.name}()$USER_CLASS_IG",
                )
            }
        }

        // 2) Hook ReelViewerItemBinder.bindMedia binders (main & catch-up viewers)
        data class StoryBindHit(val cls: String, val name: String, val params: List<String>, val putIdx: Int, val pageReg: Int, val itemReg: Int, val pageType: String)
        val binds = ArrayList<StoryBindHit>()
        classDefForEach { cls ->
            if (cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
            for (m in cls.methods) {
                if (m.isStringPool() || !m.igLoadsString("ReelViewerItemBinder.bindMedia")) continue
                val code = m.implementation?.instructions?.toList() ?: continue
                val namedAt = code.indices.firstOrNull { igStringLoadedAt(code, it) == "ReelViewerItemBinder.bindMedia" } ?: continue
                val putIdx = (namedAt + 1 until code.size).singleOrNull { i ->
                    code[i].opcode == Opcode.IPUT_OBJECT && code[i].igFieldRef()?.type == IG_REEL_ITEM
                } ?: continue
                val ins = code[putIdx] as TwoRegisterInstruction
                val pageType = code[putIdx].igFieldRef()!!.definingClass
                binds += StoryBindHit(cls.type, m.name, m.parameterTypes.map(Any::toString), putIdx, ins.registerB, ins.registerA, pageType)
            }
        }
        val pageType = binds.map { it.pageType }.distinct().singleOrNull()
        val viewField = pageType?.let { pt ->
            classDefByOrNull(pt)?.fields?.singleOrNull { !AccessFlags.STATIC.isSet(it.accessFlags) && it.type == reelViewGroup }
        }
        if (pageType != null && viewField != null) {
            igMakeClassPublic(pageType)
            igMakeFieldPublic(viewField)
            igRewriteStaticStub(
                MEDIA_CLASS, "storyPageView", listOf("Ljava/lang/Object;"), "Landroid/view/View;", 1,
                """
                    instance-of v0, p0, $pageType
                    if-eqz v0, :null_ret
                    check-cast p0, $pageType
                    iget-object v0, p0, $viewField
                    return-object v0
                    :null_ret
                    const/4 v0, 0x0
                    return-object v0
                """,
            )
            for (b in binds) {
                val mutM = mutableClassDefBy(b.cls).methods.single {
                    it.name == b.name && it.parameterTypes.map(Any::toString) == b.params
                }
                mutM.addInstructions(
                    b.putIdx + 1,
                    "invoke-static { v${b.pageReg}, v${b.itemReg} }, $MEDIA_CLASS->onStoryPageBound(Ljava/lang/Object;Ljava/lang/Object;)V",
                )
            }
        }
    }
}

// ── 59. Hide Profile Story Highlights ────────────────────────────────────────

@Suppress("unused")
val disableHighlightsPatch = bytecodePatch(
    name = "Hide profile Story Highlights",
    description = "Suppresses Story Highlights trays on user profiles at the network layer. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_STORIES)
    dependsOn(instagramSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markInstagramFeatureApplied(InstagramFeatureId.DISABLE_HIGHLIGHTS)
        ensureTigonNetworkBlockedHook()
        igSkipProfileHeaderItemType("ITEM_TYPE_REEL_TRAY", "shouldKeepProfileHighlights")
    }
}

// ── 60. Stop Story Auto-Advance ──────────────────────────────────────────────

@Suppress("unused")
val stopStoryAutoAdvancePatch = bytecodePatch(
    name = "Stop Story auto-advance",
    description = "Holds the current Story when its timer runs out instead of automatically advancing to the next slide. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_STORIES)
    dependsOn(instagramSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markInstagramFeatureApplied(InstagramFeatureId.STOP_STORY_AUTO_ADVANCE)

        val viewerCls = mutableClassDefByOrNull("Linstagram/features/stories/fragment/ReelViewerFragment;") ?: return@execute
        val reelItem = "Lcom/instagram/model/reels/ReelItem;"
        // Direct BRIDGE (Object)V or (ReelItem)V forwarded from a 3-insn BRIDGE (Object)V
        val target = viewerCls.methods.firstOrNull { m ->
            !AccessFlags.STATIC.isSet(m.accessFlags) && m.returnType == "V" && m.igLoadsString("userSession") && (
                (AccessFlags.BRIDGE.isSet(m.accessFlags) && m.parameterTypes.map(Any::toString) == listOf("Ljava/lang/Object;")) ||
                    (!AccessFlags.BRIDGE.isSet(m.accessFlags) && m.parameterTypes.map(Any::toString) == listOf(reelItem) &&
                        viewerCls.methods.any { br ->
                            AccessFlags.BRIDGE.isSet(br.accessFlags) &&
                                br.returnType == "V" &&
                                br.parameterTypes.map(Any::toString) == listOf("Ljava/lang/Object;") &&
                                br.implementation?.instructions?.toList()?.let { insns ->
                                    insns.size == 3 &&
                                        insns[0].opcode == Opcode.CHECK_CAST &&
                                        ((insns[0] as? ReferenceInstruction)?.reference as? TypeReference)?.type == reelItem &&
                                        insns[1].igMethodRef()?.let { r ->
                                            r.definingClass == viewerCls.type && r.name == m.name &&
                                                r.parameterTypes.map(Any::toString) == listOf(reelItem)
                                        } == true &&
                                        insns[2].opcode == Opcode.RETURN_VOID
                                } == true
                        })
                )
        }
        target?.igReturnVoidIf(APPEARANCE_CLASS, "shouldHoldStoryAdvance")
    }
}

// ── 61. Keep Stories Playing While Zooming (HushGram GPL-3.0 parity) ─────────

@Suppress("unused")
val keepStoriesPlayingOnZoomPatch = bytecodePatch(
    name = "Keep stories playing while zooming",
    description = "Keeps a Story playing while you pinch to zoom it instead of pausing, while leaving long-pressed Stories paused. Starts off in X0R Settings. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_STORIES)
    dependsOn(instagramSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markInstagramFeatureApplied(InstagramFeatureId.KEEP_STORIES_PLAYING_ON_ZOOM)
        ensureTouchDispatchHook()

        val storyViewer = "Linstagram/features/stories/fragment/ReelViewerFragment;"
        val strType = "Ljava/lang/String;"
        val pinchReason = "paused_for_pinch_to_zoom"
        val pauseMark = "pause_story"
        val resumeMark = "resume_story_request_skipped"
        val gestureField = "mGestureController"

        // 1) Locate pinch pause runnable: instance run()V loading "paused_for_pinch_to_zoom"
        val pinchRuns = ArrayList<com.android.tools.smali.dexlib2.iface.Method>()
        classDefForEach { cls ->
            if (cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
            for (m in cls.methods) {
                if (m.name == "run" && m.returnType == "V" && m.parameterTypes.isEmpty() &&
                    !AccessFlags.STATIC.isSet(m.accessFlags) && m.igLoadsString(pinchReason)
                ) {
                    pinchRuns += m
                }
            }
        }
        val pinchRo = pinchRuns.singleOrNull() ?: return@execute
        val viewerField = pinchRo.implementation?.instructions?.toList().orEmpty()
            .filter { it.opcode == Opcode.IGET_OBJECT }
            .mapNotNull { it.igFieldRef() }
            .filter { it.type == storyViewer }
            .map { "${it.definingClass}->${it.name}:${it.type}" }
            .distinct()
            .singleOrNull() ?: return@execute

        // 2) Locate ReelViewerFragment's pause (viewer, String)V / (String)V and resume (viewer, String, Z)V / (String, Z)V
        val viewerCls = classDefByOrNull(storyViewer) ?: return@execute
        fun findViewerMethod(mark: String, baseParams: List<String>): com.android.tools.smali.dexlib2.iface.Method? {
            return viewerCls.methods.filter { m ->
                val isStatic = AccessFlags.STATIC.isSet(m.accessFlags)
                val expected = if (isStatic) listOf(storyViewer) + baseParams else baseParams
                m.returnType == "V" && m.parameterTypes.map(Any::toString) == expected && m.igLoadsString(mark)
            }.singleOrNull()
        }
        val pauseRo = findViewerMethod(pauseMark, listOf(strType)) ?: return@execute
        val resumeRo = findViewerMethod(resumeMark, listOf(strType, "Z")) ?: return@execute

        // 3) Locate mGestureController drag check in resume
        val rCode = resumeRo.implementation?.instructions?.toList().orEmpty()
        val gestureReadIdx = rCode.indices.filter { i ->
            rCode[i].opcode == Opcode.IGET_OBJECT &&
                rCode[i].igFieldRef()?.let { it.definingClass == storyViewer && it.name == gestureField } == true
        }.singleOrNull() ?: return@execute
        val dragCheckIdx = (gestureReadIdx + 1..minOf(gestureReadIdx + 4, rCode.size - 2)).firstOrNull { i ->
            rCode[i].opcode == Opcode.INVOKE_VIRTUAL &&
                rCode[i].igMethodRef()?.let { it.returnType == "Z" && it.parameterTypes.isEmpty() } == true
        } ?: return@execute
        if (rCode[dragCheckIdx + 1].opcode != Opcode.MOVE_RESULT) return@execute
        val dragAnsIdx = dragCheckIdx + 1

        // Ensure resume method is callable from pinch runnable's class
        igMakeMethodPublic(resumeRo)

        val mutViewer = mutableClassDefBy(storyViewer)
        val mutPause = mutViewer.methods.single {
            it.name == pauseRo.name && it.returnType == pauseRo.returnType && it.parameterTypes == pauseRo.parameterTypes
        }
        val mutResume = mutViewer.methods.single {
            it.name == resumeRo.name && it.returnType == resumeRo.returnType && it.parameterTypes == resumeRo.parameterTypes
        }
        val mutPinch = mutableClassDefBy(pinchRo.definingClass).methods.single {
            it.name == pinchRo.name && it.returnType == pinchRo.returnType && it.parameterTypes == pinchRo.parameterTypes
        }

        val pinchLocals = mutPinch.igLocalCount()
        val pinchRegCount = mutPinch.implementation?.registerCount ?: 0
        if (pinchLocals < 2 || mutPinch.igBranchesToEntry()) return@execute

        // Hook pause(reason in p1)
        mutPause.addInstructions(
            0,
            "invoke-static/range { p1 .. p1 }, $APPEARANCE_CLASS->onStoryViewerPaused($strType)V",
        )

        // Hook resume drag answer BEFORE prepending index-0 notification so dragAnsIdx stays exact
        val ansReg = (mutResume.getInstruction(dragAnsIdx) as OneRegisterInstruction).registerA
        mutResume.addInstructions(
            dragAnsIdx + 1,
            """
                invoke-static/range { v$ansReg .. v$ansReg }, $APPEARANCE_CLASS->filterStoryZoomDragging(I)I
                move-result v$ansReg
            """.trimIndent(),
        )
        mutResume.addInstructions(
            0,
            "invoke-static { }, $APPEARANCE_CLASS->onStoryViewerResumed()V",
        )

        // Hook pinch runnable: when enabled and story isn't held still, invoke viewer resume("resume", true) and skip pause
        val resumeIsStatic = AccessFlags.STATIC.isSet(resumeRo.accessFlags)
        val resumeInvoke = if (resumeIsStatic) "invoke-static" else "invoke-virtual"
        val resumeDesc = "${resumeRo.definingClass}->${resumeRo.name}(${resumeRo.parameterTypes.joinToString("")})${resumeRo.returnType}"
        val resumeSnippet = if (pinchLocals >= 3) {
            """
                invoke-static { }, $APPEARANCE_CLASS->shouldKeepStoryPlayingOnZoom()Z
                move-result v0
                if-eqz v0, :ig_zoom_pause
                move-object/from16 v0, p0
                iget-object v0, v0, $viewerField
                const-string v1, "resume"
                const/4 v2, 0x1
                $resumeInvoke { v0, v1, v2 }, $resumeDesc
                invoke-static { }, $APPEARANCE_CLASS->onStoryPinchResumed()V
                return-void
            """.trimIndent()
        } else if (pinchRegCount <= 16) {
            """
                invoke-static { }, $APPEARANCE_CLASS->shouldKeepStoryPlayingOnZoom()Z
                move-result v0
                if-eqz v0, :ig_zoom_pause
                iget-object v0, p0, $viewerField
                const-string v1, "resume"
                const/4 p0, 0x1
                $resumeInvoke { v0, v1, p0 }, $resumeDesc
                invoke-static { }, $APPEARANCE_CLASS->onStoryPinchResumed()V
                return-void
            """.trimIndent()
        } else {
            return@execute
        }

        mutPinch.addInstructionsWithLabels(
            0,
            resumeSnippet,
            ExternalLabel("ig_zoom_pause", mutPinch.getInstruction(0)),
        )
    }
}
