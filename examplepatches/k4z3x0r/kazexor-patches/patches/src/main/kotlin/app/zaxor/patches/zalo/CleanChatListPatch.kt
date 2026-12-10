/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.patches.zalo

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter

private const val NORMAL_MSG_VIEW = "Lcom/zing/zalo/ui/moduleview/message/NormalMsgModuleView;"
private const val COMMON_ITEM_VIEW = "Lcom/zing/zalo/ui/moduleview/message/TabMsgCommonItemModuleView;"

private object NormalMsgBindRowFingerprint : Fingerprint(
    definingClass = NORMAL_MSG_VIEW,
    name = "R",
    returnType = "V",
    parameters = listOf("Lxeq;", "Z"),
)

private object NormalMsgBindUnreadFingerprint : Fingerprint(
    definingClass = NORMAL_MSG_VIEW,
    name = "T",
    returnType = "V",
    parameters = listOf("Lxeq;", "Z", "I"),
)

private object NormalMsgUnreadHighlightFingerprint : Fingerprint(
    definingClass = NORMAL_MSG_VIEW,
    name = "Z",
    returnType = "Z",
    parameters = listOf("Lxeq;", "I"),
)

private object CommonItemUnreadHighlightFingerprint : Fingerprint(
    definingClass = COMMON_ITEM_VIEW,
    name = "Z",
    returnType = "Z",
    parameters = listOf("Lxeq;", "I"),
)

@Suppress("unused")
val cleanChatListPatch = patch(
    name = "Clean chat list",
    description = "Per-conversation privacy controls (hide preview, hide avatar, custom local display name, suppress unread badge/highlight) via long-press plus global toggles to hide timestamps, Draft labels, and preview emojis.",
    default = true,
) {
    compatibleWith(Compatibility(
        name = "Zalo",
        packageName = "com.zing.zalo",
        description = "Fast and reliable messaging, HD voice and video calls, file sharing, and social moments.",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x0068FF,
        targets = listOf(AppTarget(version = "26.12.01", minSdk = 32), AppTarget(version = null, minSdk = 26, isExperimental = true)),
    ))

    dependsOn(nativeSignaturePatch)
    extendWith("extensions/zalo.mpe")

    execute {
        registerApplied(PatchId.CLEAN_CHAT_LIST)
        installSharedConversationMenuHook(PatchId.CLEAN_CHAT_LIST)
        enableConversationMenuContributor("isCleanChatListPatchApplied")

        check(NormalMsgBindRowFingerprint.matchAll(1..1).size == 1)
        check(NormalMsgBindUnreadFingerprint.matchAll(1..1).size == 1)
        check(NormalMsgUnreadHighlightFingerprint.matchAll(1..1).size == 1)
        check(CommonItemUnreadHighlightFingerprint.matchAll(1..1).size == 1)

        val bindRow = NormalMsgBindRowFingerprint.method
        val bindUnread = NormalMsgBindUnreadFingerprint.method
        val normalHl = NormalMsgUnreadHighlightFingerprint.method
        val commonHl = CommonItemUnreadHighlightFingerprint.method

        // Structurally resolve the list-item module preview & title CharSequence setters and module visibility setter.
        val commonItemCls = classDefBy(COMMON_ITEM_VIEW)
        val listItemType = commonItemCls.methods.single { it.name == "getMListItemModule" }.returnType
        val listItemCls = classDefBy(listItemType)
        val charSeqSetters = listItemCls.methods
            .filter { it.returnType == "V" && it.parameterTypes.map(CharSequence::toString) == listOf("Ljava/lang/CharSequence;") }
            .map { it.name }
        check(charSeqSetters.size == 2) { "Expected 2 CharSequence setters on $listItemType, found $charSeqSetters" }

        val rowCalls = bindRow.implementation!!.instructions.mapNotNull {
            ((it as? ReferenceInstruction)?.reference as? MethodReference)
                ?.takeIf { ref -> ref.definingClass == listItemType && ref.name in charSeqSetters }
                ?.name
        }.distinct()
        check(rowCalls.size == 1) { "Expected 1 preview setter called in NormalMsgModuleView.R, found $rowCalls" }
        val previewSetter = rowCalls.single()
        val titleSetter = charSeqSetters.single { it != previewSetter }

        val visSetter = bindUnread.implementation!!.instructions.mapNotNull {
            ((it as? ReferenceInstruction)?.reference as? MethodReference)
                ?.takeIf { ref -> ref.returnType == "V" && ref.parameterTypes.map(CharSequence::toString) == listOf("I") }
                ?.name
        }.distinct().single()

        val previewSetterMethod = listItemCls.methods.single {
            it.name == previewSetter && it.returnType == "V" &&
                it.parameterTypes.map(CharSequence::toString) == listOf("Ljava/lang/CharSequence;")
        }
        val previewField = previewSetterMethod.implementation!!.instructions.firstNotNullOf { ins ->
            if (ins.opcode == Opcode.IGET_OBJECT) {
                ((ins as ReferenceInstruction).reference as? FieldReference)
                    ?.takeIf { it.definingClass == listItemType }?.name
            } else null
        }

        bakeStringStub(CLEAN_CHAT_LIST, "bakedListItemPreviewSetter", previewSetter)
        bakeStringStub(CLEAN_CHAT_LIST, "bakedListItemTitleSetter", titleSetter)
        bakeStringStub(CLEAN_CHAT_LIST, "bakedModuleVisibilitySetter", visSetter)
        bakeStringStub(CLEAN_CHAT_LIST, "bakedListItemPreviewField", previewField)

        // Helper to wrap a void instance method with a trampoline calling a private copy first,
        // preventing ART VerifyError when R8 reuses p0/p1 parameter registers inside the body.
        fun wrapVoidAfter(
            cls: MutableClass,
            orig: MutableMethod,
            copyName: String,
            postHookSmali: String,
        ): MutableMethod {
            val origImpl = checkNotNull(orig.implementation)
            val clonedParams = orig.parameters.map { ImmutableMethodParameter(it.type, it.annotations, it.name) }
            val origCopy = ImmutableMethod(
                orig.definingClass,
                copyName,
                clonedParams,
                "V",
                AccessFlags.PRIVATE.value or AccessFlags.FINAL.value,
                orig.annotations,
                orig.hiddenApiRestrictions,
                MutableMethodImplementation(origImpl),
            ).toMutable()
            val paramWords = 1 + orig.parameterTypes.sumOf { if (it == "J" || it == "D") 2 else 1 }
            val paramDesc = orig.parameterTypes.joinToString("")
            val wrapper = ImmutableMethod(
                orig.definingClass,
                orig.name,
                clonedParams,
                "V",
                orig.accessFlags,
                orig.annotations,
                orig.hiddenApiRestrictions,
                MutableMethodImplementation(paramWords),
            ).toMutable()
            wrapper.addInstructions(
                0,
                """
                    invoke-direct/range {p0 .. p${paramWords - 1}}, ${orig.definingClass}->$copyName($paramDesc)V
                    $postHookSmali
                    return-void
                """.trimIndent(),
            )
            cls.methods.remove(orig)
            cls.methods.add(origCopy)
            cls.methods.add(wrapper)
            return wrapper
        }

        val normalMsgCls = mutableClassDefBy(NORMAL_MSG_VIEW)

        // 1. Wrap NormalMsgModuleView.R(Lxeq;, Z)V via verifier-safe trampoline (p0=View, p1=Lxeq;).
        val bindRowWrapper = wrapVoidAfter(
            normalMsgCls,
            bindRow,
            "${bindRow.name}\$zaxorOrig",
            "invoke-static/range {p0 .. p1}, $CLEAN_CHAT_LIST->afterBindNormalRow(Landroid/view/View;Ljava/lang/Object;)V",
        )

        // 2. Wrap NormalMsgModuleView.T(Lxeq;, Z, I)V via verifier-safe trampoline (p0=View, p1=Lxeq;).
        val bindUnreadWrapper = wrapVoidAfter(
            normalMsgCls,
            bindUnread,
            "${bindUnread.name}\$zaxorOrig",
            "invoke-static/range {p0 .. p1}, $CLEAN_CHAT_LIST->afterBindUnreadBadge(Landroid/view/View;Ljava/lang/Object;)V",
        )

        // 3. Hook NormalMsgModuleView.Z & TabMsgCommonItemModuleView.Z to suppress unread highlight.
        // Verify structurally that v0 (p0) is never read before being written in either method so
        // reusing v0 as our scratch boolean register is 100% verifier-safe.
        for (hl in listOf(normalHl, commonHl)) {
            check(hl.implementation!!.registerCount >= 3)
            val hlInsns = hl.implementation!!.instructions.toList()
            val readsV0BeforeWrite = run {
                var v0Written = false
                var readBeforeWrite = false
                for (ins in hlInsns) {
                    val readsV0 = when (ins) {
                        is FiveRegisterInstruction -> (0 until ins.registerCount).any { idx ->
                            val r = when (idx) {
                                0 -> ins.registerC; 1 -> ins.registerD; 2 -> ins.registerE; 3 -> ins.registerF; else -> ins.registerG
                            }
                            r == 0
                        }
                        is RegisterRangeInstruction -> 0 in ins.startRegister until (ins.startRegister + ins.registerCount)
                        is TwoRegisterInstruction -> ins.registerB == 0 || (!ins.opcode.setsRegister() && ins.registerA == 0)
                        is OneRegisterInstruction -> !ins.opcode.setsRegister() && ins.registerA == 0
                        else -> false
                    }
                    if (readsV0 && !v0Written) {
                        readBeforeWrite = true
                        break
                    }
                    if (ins.opcode.setsRegister() && ins is OneRegisterInstruction && ins.registerA == 0) {
                        v0Written = true
                    }
                }
                readBeforeWrite
            }
            check(!readsV0BeforeWrite) { "${hl.definingClass}->${hl.name} reads p0 (v0); cannot reuse v0 safely" }
            val first = hlInsns.first()
            hl.addInstructionsWithLabels(
                0,
                """
                    invoke-static {p1}, $CLEAN_CHAT_LIST->shouldSuppressUnreadHighlight(Ljava/lang/Object;)Z
                    move-result v0
                    if-eqz v0, :zaxor_keep_unread_hl
                    const/4 v0, 0x0
                    return v0
                """.trimIndent(),
                ExternalLabel("zaxor_keep_unread_hl", first),
            )
        }

        registerHooks(PatchId.CLEAN_CHAT_LIST, bindRowWrapper, bindUnreadWrapper, normalHl, commonHl)
        attachZaxorSettings("attachCleanChatList")
    }
}
