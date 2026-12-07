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
import app.zaxor.patches.instagram.shared.InstagramConstants.MEDIA_CLASS
import app.zaxor.patches.instagram.shared.InstagramConstants.NETWORK_FEED_CLASS
import app.zaxor.patches.instagram.shared.InstagramFeatureId
import app.zaxor.patches.instagram.shared.ensureStorySwipeUpHook
import app.zaxor.patches.instagram.shared.ensureTigonNetworkBlockedHook
import app.zaxor.patches.instagram.shared.igArgRegs
import app.zaxor.patches.instagram.shared.igFieldRef
import app.zaxor.patches.instagram.shared.igLoadsString
import app.zaxor.patches.instagram.shared.igLocalCount
import app.zaxor.patches.instagram.shared.igMethodRef
import app.zaxor.patches.instagram.shared.igReadRegs
import app.zaxor.patches.instagram.shared.igReturnVoidIf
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
    description = "Inspects active Story bound items at ReelViewerFragment.onCurrentActiveItemBound to log hidden @mentions locally. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_STORIES)
    dependsOn(instagramSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markInstagramFeatureApplied(InstagramFeatureId.STORY_MENTION_INDICATOR)
        Fingerprint(
            strings = listOf("ReelViewerFragment.onCurrentActiveItemBound"),
            custom = { m, _ ->
                !com.android.tools.smali.dexlib2.AccessFlags.STATIC.isSet(m.accessFlags) &&
                    m.parameterTypes.firstOrNull()?.toString()?.startsWith("L") == true
            },
        ).methodOrNull?.apply {
            addInstructions(
                0,
                "invoke-static/range { p1 .. p1 }, $MEDIA_CLASS->onStoryBound(Ljava/lang/Object;)V",
            )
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

        // Client-side ProfileHeaderBinderGroup ITEM_TYPE_REEL_TRAY row skip (clean zero-spinner removal)
        val headerBinderCls = Fingerprint(
            name = "bindView",
            strings = listOf("ProfileHeaderBinderGroup.bindView"),
            custom = { _, cls -> cls.methods.any { it.igLoadsString("ProfileHeaderBinderGroup.createView") } },
        ).classDefOrNull
        var trayEnumField: com.android.tools.smali.dexlib2.iface.reference.FieldReference? = null
        classDefForEach { cls ->
            if (trayEnumField != null || cls.superclass != "Ljava/lang/Enum;") return@classDefForEach
            val clinit = cls.methods.singleOrNull { it.name == "<clinit>" } ?: return@classDefForEach
            val code = clinit.implementation?.instructions?.toList() ?: return@classDefForEach
            val strIdx = code.indexOfFirst { it.igStringRef() == "ITEM_TYPE_REEL_TRAY" }
            if (strIdx >= 0) {
                val putIdx = (strIdx + 1 until minOf(strIdx + 12, code.size)).firstOrNull {
                    code[it].opcode == Opcode.SPUT_OBJECT && code[it].igFieldRef()?.definingClass == cls.type
                }
                if (putIdx != null) trayEnumField = code[putIdx].igFieldRef()
            }
        }
        val trayField = trayEnumField
        if (headerBinderCls != null && trayField != null) {
            for (m in mutableClassDefBy(headerBinderCls).methods) {
                val code = m.implementation?.instructions?.toList() ?: continue
                val trayIdx = code.indices.singleOrNull { i ->
                    i + 2 < code.size &&
                        code[i].opcode == Opcode.SGET_OBJECT &&
                        code[i].igFieldRef()?.toString() == trayField.toString() &&
                        code[i + 1].opcode == Opcode.IGET &&
                        (code[i + 1] as TwoRegisterInstruction).registerB == (code[i] as OneRegisterInstruction).registerA &&
                        (code[i + 1] as TwoRegisterInstruction).registerA in code[i + 2].igArgRegs() &&
                        code[i + 2].igMethodRef()?.let { r ->
                            r.returnType == "V" && r.parameterTypes.map(Any::toString) == listOf("I")
                        } == true
                } ?: continue
                val reg = (code[trayIdx] as OneRegisterInstruction).registerA
                val regDeadAfter = (trayIdx + 3 until code.size).none { reg in code[it].igReadRegs() }
                val checkReg = if (reg < 16 && regDeadAfter) {
                    reg
                } else {
                    (0 until minOf(m.igLocalCount(), 16)).firstOrNull { r ->
                        r != reg && (trayIdx + 3 until code.size).none { r in code[it].igReadRegs() }
                    } ?: -1
                }
                if (checkReg in 0..15 && trayIdx + 3 < code.size) {
                    m.replaceInstruction(trayIdx, "invoke-static { }, $NETWORK_FEED_CLASS->shouldKeepProfileHighlights()Z")
                    m.addInstructionsWithLabels(
                        trayIdx + 1,
                        """
                            move-result v$checkReg
                            if-eqz v$checkReg, :ig_skip_hl_row
                            sget-object v$reg, $trayField
                        """.trimIndent(),
                        ExternalLabel("ig_skip_hl_row", m.getInstruction(trayIdx + 3)),
                    )
                    break
                }
            }
        }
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
