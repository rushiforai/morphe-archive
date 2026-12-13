/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/messenger/media/SaveAnyStoryPatch.kt
package app.zaxor.patches.messenger.media

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.mutableClassDefByOrNull
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.zaxor.patches.messenger.settings.messengerSettingsMenuPatch
import app.zaxor.patches.messenger.shared.MessengerConstants.CATEGORY_MEDIA
import app.zaxor.patches.messenger.shared.MessengerConstants.COMPATIBILITY_MESSENGER
import app.zaxor.patches.messenger.shared.MessengerConstants.EXTENSION_FILE
import app.zaxor.patches.messenger.shared.MessengerConstants.EXTENSION_PREFIX
import app.zaxor.patches.messenger.shared.MessengerConstants.VOICE_STORY_CLASS
import app.zaxor.patches.messenger.shared.MessengerFeatureId
import app.zaxor.patches.messenger.shared.branchTarget
import app.zaxor.patches.messenger.shared.hookId
import app.zaxor.patches.messenger.shared.invokeRegisters
import app.zaxor.patches.messenger.shared.markMessengerFeatureApplied
import app.zaxor.patches.messenger.shared.stringConstants
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter

@Suppress("unused")
val saveAnyStoryPatch = bytecodePatch(
    name = "Direct Story media saver",
    description = "Adds Messenger's native Save option to the More options menu AND a floating ↓ HD multi-quality Story downloader with live file-size estimation (Original / High / Compact SD / Cover) on photo and video stories. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_MEDIA)
    dependsOn(messengerSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markMessengerFeatureApplied(MessengerFeatureId.SAVE_ANY_STORY)

        // Find single method containing "toolbar_click_menu_button" (instance onClick OR 589 Redex-merged static dispatcher)
        var target: Pair<String, String>? = null
        classDefForEach { cls ->
            if (target != null || cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
            for (m in cls.methods) {
                if (m.implementation == null || m.returnType != "V") continue
                val pts = m.parameterTypes.map { it.toString() }
                val isClickLike = (m.name == "onClick" && pts == listOf("Landroid/view/View;")) ||
                    (AccessFlags.STATIC.isSet(m.accessFlags) && pts.size == 3 &&
                        pts[1] == "Landroid/view/View;" && pts[2] == "I")
                if (isClickLike && "toolbar_click_menu_button" in m.stringConstants()) {
                    target = cls.type to m.hookId()
                    break
                }
            }
        }
        val (clsType, methodId) = target
            ?: throw PatchException("Messenger saveAnyStory: Could not find story toolbar menu click handler")

        val mutCls = mutableClassDefBy(clsType)
        val m = mutCls.methods.first { it.hookId() == methodId }
        val code = m.implementation!!.instructions.toList()

        // Locate menu creation: invoke-static (Context)MenuType followed by move-result-object vMenu
        // and nearby isOwnStory ()Z + if-nez -> :own, iget-boolean + if-nez -> :own
        var hooked = false
        for (i in 0 until (code.size - 12).coerceAtLeast(0)) {
            if (code[i].opcode != Opcode.INVOKE_STATIC) continue
            val menuRef = (code[i] as ReferenceInstruction).reference as? MethodReference ?: continue
            if (menuRef.parameterTypes.map { it.toString() } != listOf("Landroid/content/Context;")) continue
            if (code.getOrNull(i + 1)?.opcode != Opcode.MOVE_RESULT_OBJECT) continue
            val menuReg = (code[i + 1] as OneRegisterInstruction).registerA
            val menuType = menuRef.returnType

            // Search ahead within 20 insns for two if-nez branches jumping to the same :own label
            var ownTarget = -1
            var othersIdx = -1
            var fragReg = -1
            var fragType: String? = null
            for (j in i + 2 until minOf(code.size - 4, i + 24)) {
                if (code[j].opcode == Opcode.INVOKE_VIRTUAL) {
                    val isOwnRef = (code[j] as ReferenceInstruction).reference as? MethodReference ?: continue
                    if (isOwnRef.returnType == "Z" && isOwnRef.parameterTypes.isEmpty() &&
                        code.getOrNull(j + 1)?.opcode == Opcode.MOVE_RESULT
                    ) {
                        val isOwnReg = (code[j + 1] as OneRegisterInstruction).registerA
                        val firstBranch = (j + 2 until minOf(code.size - 2, j + 10)).firstOrNull { b ->
                            code[b].opcode == Opcode.IF_NEZ &&
                                (code[b] as OneRegisterInstruction).registerA == isOwnReg
                        } ?: continue
                        val candOwn = code.branchTarget(firstBranch)
                        val secondBranch = (firstBranch + 1 until minOf(code.size, firstBranch + 10)).firstOrNull { k ->
                            code[k].opcode == Opcode.IF_NEZ && code.branchTarget(k) == candOwn
                        }
                        if (candOwn > firstBranch && secondBranch != null) {
                            ownTarget = candOwn
                            othersIdx = secondBranch + 1
                            fragReg = code[j].invokeRegisters().firstOrNull() ?: -1
                            fragType = isOwnRef.definingClass
                            break
                        }
                    }
                }
            }
            if (ownTarget < 0 || othersIdx < 0 || fragReg < 0 || fragType == null) continue

            // Parse the Save item addition inside :own block:
            // controller = getController(frag); canSave = ctrl.canSave(); id; label; str = labelOf(frag, label); icon; addItem(icon, frag, menu, str, id)
            var getCtrlRef: MethodReference? = null
            var canSaveRef: MethodReference? = null
            var labelOfRef: MethodReference? = null
            var addItemRef: MethodReference? = null
            var iconFieldRef: FieldReference? = null
            var saveId = 0
            var saveLabelId = 0

            val ownEnd = minOf(code.size, ownTarget + 35)
            for (k in ownTarget until ownEnd) {
                val ins = code[k]
                if (ins.opcode == Opcode.INVOKE_STATIC) {
                    val ref = (ins as ReferenceInstruction).reference as MethodReference
                    val pts = ref.parameterTypes.map { it.toString() }
                    if (getCtrlRef == null && pts == listOf(fragType) && ref.returnType.startsWith("L")) {
                        getCtrlRef = ref
                    } else if (labelOfRef == null && pts.size == 2 &&
                        (pts[0] == fragType || pts[0] == "Landroidx/fragment/app/Fragment;") &&
                        pts[1] == "I" && ref.returnType == "Ljava/lang/String;"
                    ) {
                        labelOfRef = ref
                        // Look back for const loading saveLabelId
                        val lblArgReg = ins.invokeRegisters().getOrNull(1)
                        for (b in (k - 1) downTo maxOf(ownTarget, k - 6)) {
                            if (code[b].opcode == Opcode.CONST &&
                                (code[b] as OneRegisterInstruction).registerA == lblArgReg
                            ) {
                                saveLabelId = (code[b] as NarrowLiteralInstruction).narrowLiteral
                                break
                            }
                        }
                    } else if (addItemRef == null && pts.size == 5 &&
                        pts[1] == fragType && pts[2] == menuType &&
                        pts[3] == "Ljava/lang/String;" && pts[4] == "I" && ref.returnType == "V"
                    ) {
                        addItemRef = ref
                        val idArgReg = ins.invokeRegisters().getOrNull(4)
                        val iconArgReg = ins.invokeRegisters().getOrNull(0)
                        for (b in (k - 1) downTo maxOf(ownTarget, k - 14)) {
                            if (saveId == 0 && code[b].opcode == Opcode.CONST &&
                                (code[b] as OneRegisterInstruction).registerA == idArgReg
                            ) {
                                saveId = (code[b] as NarrowLiteralInstruction).narrowLiteral
                            }
                            if (iconFieldRef == null && code[b].opcode == Opcode.SGET_OBJECT &&
                                (code[b] as OneRegisterInstruction).registerA == iconArgReg
                            ) {
                                iconFieldRef = (code[b] as ReferenceInstruction).reference as? FieldReference
                            }
                        }
                        break
                    }
                } else if (ins.opcode == Opcode.INVOKE_VIRTUAL && getCtrlRef != null && canSaveRef == null) {
                    val ref = (ins as ReferenceInstruction).reference as MethodReference
                    if (ref.definingClass == getCtrlRef.returnType && ref.parameterTypes.isEmpty() && ref.returnType == "Z") {
                        canSaveRef = ref
                    }
                }
            }

            if (getCtrlRef != null && labelOfRef != null && addItemRef != null && iconFieldRef != null &&
                saveId != 0 && saveLabelId != 0 && fragReg < 16 && menuReg < 16
            ) {
                val helperName = "zaxorAddStorySaveItem"
                if (mutCls.methods.none { it.name == helperName }) {
                    val impl = MutableMethodImplementation(7)
                    val helper = ImmutableMethod(
                        clsType,
                        helperName,
                        listOf(
                            ImmutableMethodParameter(fragType, null, null),
                            ImmutableMethodParameter(menuType, null, null),
                        ),
                        "V",
                        AccessFlags.PRIVATE.value or AccessFlags.STATIC.value,
                        null,
                        null,
                        impl,
                    ).toMutable()
                    val canSaveCheck = if (canSaveRef != null) {
                        """
                            invoke-static {p0}, $getCtrlRef
                            move-result-object v0
                            if-eqz v0, :done
                            invoke-virtual {v0}, $canSaveRef
                            move-result v0
                            if-eqz v0, :done
                        """.trimIndent()
                    } else ""
                    helper.addInstructions(
                        0,
                        """
                            invoke-static {}, $VOICE_STORY_CLASS->isSaveAnyStoryEnabled()Z
                            move-result v0
                            if-eqz v0, :done
                            $canSaveCheck
                            const v1, 0x${Integer.toHexString(saveLabelId)}
                            invoke-static {p0, v1}, $labelOfRef
                            move-result-object v2
                            sget-object v3, $iconFieldRef
                            const v4, 0x${Integer.toHexString(saveId)}
                            invoke-static {v3, p0, p1, v2, v4}, $addItemRef
                            :done
                            return-void
                        """.trimIndent(),
                    )
                    mutCls.methods.add(helper)
                }
                m.addInstruction(
                    othersIdx,
                    "invoke-static {v$fragReg, v$menuReg}, $clsType->$helperName($fragType$menuType)V",
                )
                // Also attach the floating "↓ HD" multi-quality Story downloader with live file-size picker
                // onto the dynamically discovered Story viewer fragment's onResume() (zero hardcoded LX/*!).
                val storyDlClass = "${EXTENSION_PREFIX}MessengerStoryQualityDownloader;"
                mutableClassDefByOrNull(fragType)?.methods
                    ?.firstOrNull { it.name == "onResume" && it.parameterTypes.isEmpty() && it.returnType == "V" && it.implementation != null }
                    ?.addInstructions(
                        0,
                        "invoke-static {p0}, $storyDlClass->onStoryFragmentActive(Ljava/lang/Object;)V",
                    )
                hooked = true
                break
            }
        }
        if (!hooked) {
            throw PatchException("Messenger saveAnyStory: Could not parse own-story Save item recipe")
        }
    }
}
