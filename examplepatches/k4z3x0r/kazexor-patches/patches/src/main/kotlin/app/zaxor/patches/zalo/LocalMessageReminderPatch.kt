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
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import org.w3c.dom.Element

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

internal val localMessageReminderPatch = patch {
    compatibleWith(ZALO_COMPATIBILITY)

    dependsOn(nativeSignaturePatch, chatInfoRowsPatch, localMessageReminderManifestPatch)
    extendWith(ZALO_EXTENSION_FILE)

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
        val (presenterField, convIdGetter) = ZaloChatViewAnchor.resolvePresenterConvIdGetter("LocalMessageReminder")
        val chatViewCls = classDefBy(ZALO_CHAT_VIEW)
        val composerField = chatViewCls.fields.single {
            it.type == "Lcom/zing/zalo/uicontrol/ActionEditText;"
        }
        bakeStringStub(MESSAGE_REMINDERS, "bakedChatPresenterField", presenterField.name)
        bakeStringStub(MESSAGE_REMINDERS, "bakedPresenterConvIdMethod", convIdGetter.name)
        bakeStringStub(MESSAGE_REMINDERS, "bakedComposerEditTextField", composerField.name)

        // 3. Hook ChatView.onViewCreated right after invoke-super for automatic composer pre-fill.
        val chatViewCreated = ZaloChatViewAnchor.hookAfterSuper(
            invokeSmali = "invoke-static/range {p0 .. p1}, $MESSAGE_REMINDERS->onChatViewCreated(Ljava/lang/Object;Landroid/view/View;)V",
            matchSameMethodSuper = true,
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
