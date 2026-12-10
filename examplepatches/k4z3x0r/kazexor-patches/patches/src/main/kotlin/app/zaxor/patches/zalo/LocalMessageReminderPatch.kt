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
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import org.w3c.dom.Element

private object ReminderChatViewCreatedFingerprint : Fingerprint(
    definingClass = "Lcom/zing/zalo/ui/chat/ChatView;",
    returnType = "V",
    parameters = listOf("Landroid/view/View;", "Landroid/os/Bundle;"),
)

private object ReminderLauncherNewIntentFingerprint : Fingerprint(
    definingClass = "Lcom/zing/zalo/ui/ZaloLauncherActivity;",
    name = "onNewIntent",
    returnType = "V",
    parameters = listOf("Landroid/content/Intent;"),
)

private val localMessageReminderManifestPatch = patch {
    execute {
        document("AndroidManifest.xml").use { doc ->
            val application = doc.documentElement.getElementsByTagName("application").item(0) as Element
            val receivers = application.getElementsByTagName("receiver")
            val exists = (0 until receivers.length).any { i ->
                (receivers.item(i) as? Element)?.getAttribute("android:name") == REMINDER_RECEIVER_CLASS
            }
            if (!exists) {
                val receiver = doc.createElement("receiver")
                receiver.setAttribute("android:name", REMINDER_RECEIVER_CLASS)
                receiver.setAttribute("android:exported", "false")
                application.appendChild(receiver)
            }
        }
    }
}

@Suppress("unused")
val localMessageReminderPatch = patch(
    name = "Local message reminders",
    description = "Schedule per-conversation local message reminders with draft text via Chat Info, Conversation menu, or Zaxor Settings; tapping the reminder notification opens the chat and auto-fills the composer.",
    default = true,
) {
    compatibleWith(Compatibility(
        name = "Zalo",
        packageName = "com.zing.zalo",
        description = "Fast and reliable messaging, HD voice and video calls, file sharing, and social moments.",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x0068FF,
        targets = listOf(
            AppTarget(version = "26.12.01", minSdk = 32),
            AppTarget(version = null, minSdk = 26, isExperimental = true),
        ),
    ))

    dependsOn(nativeSignaturePatch, chatInfoRowsPatch, localMessageReminderManifestPatch)
    extendWith("extensions/zalo.mpe")

    execute {
        registerApplied(PatchId.LOCAL_MESSAGE_REMINDERS, selfReportedHook = true)

        // 1. Install alarm rescheduler & reminder intent observer on MainApplication.attachBaseContext.
        val attach = mainApplicationAttachBaseContext()
        var insertIdx = attachBaseContextSuperIndex(attach) + 1
        if ((attach.implementation!!.instructions.getOrNull(insertIdx) as? ReferenceInstruction)
                ?.reference?.toString() == "$ZAXOR_LOG->install(Landroid/content/Context;)V") {
            insertIdx++
        }
        attach.addInstructions(
            insertIdx,
            "invoke-static {p0}, $MESSAGE_REMINDERS->install(Landroid/content/Context;)V",
        )
        registerTouched(PatchId.LOCAL_MESSAGE_REMINDERS, attach)

        // 2. Structurally resolve ChatView's presenter field, convId getter, and ActionEditText composer field.
        val chatViewCls = classDefBy("Lcom/zing/zalo/ui/chat/ChatView;")
        val resolvedPresenter = chatViewCls.fields.mapNotNull { field ->
            if (!field.type.startsWith("L") || field.type.startsWith("Lcom/zing/zalo/")
                || field.type.startsWith("Landroid/") || field.type.startsWith("Ljava/")) {
                return@mapNotNull null
            }
            val cls = classDefByOrNull(field.type) ?: return@mapNotNull null
            val getter = cls.methods.singleOrNull { m ->
                m.parameterTypes.isEmpty() && m.returnType == "Ljava/lang/String;" &&
                    m.implementation?.instructions?.any { ins ->
                        ins.opcode == Opcode.IGET_OBJECT &&
                            ((ins as ReferenceInstruction).reference as? FieldReference)?.let { ref ->
                                ref.definingClass == "Lcom/zing/zalo/data/chat/model/tabmessage/Conversation;" && ref.name == "b"
                            } == true
                    } == true &&
                    m.implementation?.instructions?.none { ins ->
                        (ins as? ReferenceInstruction)?.reference?.toString()?.contains("substring") == true
                    } == true
            } ?: return@mapNotNull null
            field to getter
        }
        check(resolvedPresenter.size == 1) {
            "LocalMessageReminder: expected 1 ChatView presenter field, found ${resolvedPresenter.size}"
        }
        val (presenterField, convIdGetter) = resolvedPresenter.single()
        val composerField = chatViewCls.fields.single {
            it.type == "Lcom/zing/zalo/uicontrol/ActionEditText;"
        }
        bakeStringStub(MESSAGE_REMINDERS, "bakedChatPresenterField", presenterField.name)
        bakeStringStub(MESSAGE_REMINDERS, "bakedPresenterConvIdMethod", convIdGetter.name)
        bakeStringStub(MESSAGE_REMINDERS, "bakedComposerEditTextField", composerField.name)

        // 3. Hook ChatView.onViewCreated right after super.I5(View, Bundle) for automatic composer pre-fill.
        check(ReminderChatViewCreatedFingerprint.matchAll(1..1).size == 1)
        val chatViewCreated = ReminderChatViewCreatedFingerprint.method
        val insns = chatViewCreated.implementation!!.instructions.toList()
        val superIdx = insns.indexOfFirst { ins ->
            ins.opcode == Opcode.INVOKE_SUPER &&
                ((ins as ReferenceInstruction).reference as? MethodReference)?.name == chatViewCreated.name
        }
        check(superIdx >= 0) { "ChatView.onViewCreated missing invoke-super" }
        chatViewCreated.addInstructions(
            superIdx + 1,
            "invoke-static/range {p0 .. p1}, $MESSAGE_REMINDERS->onChatViewCreated(Ljava/lang/Object;Landroid/view/View;)V",
        )
        registerTouched(PatchId.LOCAL_MESSAGE_REMINDERS, chatViewCreated)

        // 4. Hook ZaloLauncherActivity.onNewIntent(Intent) so tapping a reminder notification while
        //    Zalo is already open (FLAG_ACTIVITY_SINGLE_TOP) always delivers EXTRA_REMINDER_ID.
        check(ReminderLauncherNewIntentFingerprint.matchAll(1..1).size == 1)
        val onNewIntent = ReminderLauncherNewIntentFingerprint.method
        val newIntentInsns = onNewIntent.implementation!!.instructions.toList()
        val newIntentSuperIdx = newIntentInsns.indexOfFirst { ins ->
            ins.opcode == Opcode.INVOKE_SUPER &&
                ((ins as ReferenceInstruction).reference as? MethodReference)?.name == "onNewIntent"
        }
        check(newIntentSuperIdx >= 0) { "ZaloLauncherActivity.onNewIntent missing invoke-super" }
        onNewIntent.addInstructions(
            newIntentSuperIdx + 1,
            "invoke-static/range {p0 .. p1}, $MESSAGE_REMINDERS->onLauncherNewIntent(Landroid/app/Activity;Landroid/content/Intent;)V",
        )
        registerTouched(PatchId.LOCAL_MESSAGE_REMINDERS, onNewIntent)

        installSharedConversationMenuHook(PatchId.LOCAL_MESSAGE_REMINDERS)
        enableConversationMenuContributor("isRemindersPatchApplied")
        registerChatInfoRowFeature(PatchId.LOCAL_MESSAGE_REMINDERS, MESSAGE_REMINDERS)
        attachZaxorSettings("attachLocalMessageReminders")
    }
}
