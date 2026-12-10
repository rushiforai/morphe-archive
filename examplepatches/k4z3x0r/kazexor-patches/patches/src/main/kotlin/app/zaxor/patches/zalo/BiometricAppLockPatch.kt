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
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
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

private object BiometricChatViewCreatedFingerprint : Fingerprint(
    definingClass = "Lcom/zing/zalo/ui/chat/ChatView;",
    returnType = "V",
    parameters = listOf("Landroid/view/View;", "Landroid/os/Bundle;"),
)

@Suppress("unused")
val biometricAppLockPatch = patch(
    name = "Biometric app lock",
    description = "Opt-in fingerprint, face, and device PIN lock for Zalo app launch/resume and/or individual conversations with configurable grace timeout. Starts OFF in Zaxor Settings.",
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

    dependsOn(nativeSignaturePatch, chatInfoRowsPatch, notificationPrivacyShieldPatch)
    extendWith("extensions/zalo.mpe")

    execute {
        registerApplied(PatchId.BIOMETRIC_APP_LOCK, selfReportedHook = true)

        // 1. Add android.permission.USE_BIOMETRIC to AndroidManifest.xml if absent.
        document("AndroidManifest.xml").use { doc ->
            val manifest = doc.documentElement
            val perms = manifest.getElementsByTagName("uses-permission")
            val exists = (0 until perms.length).any { i ->
                (perms.item(i) as? Element)?.getAttribute("android:name") == "android.permission.USE_BIOMETRIC"
            }
            if (!exists) {
                val perm = doc.createElement("uses-permission")
                perm.setAttribute("android:name", "android.permission.USE_BIOMETRIC")
                manifest.appendChild(perm)
            }
        }

        // 2. Install ActivityLifecycleCallbacks in MainApplication.attachBaseContext.
        val attach = mainApplicationAttachBaseContext()
        var insertIdx = attachBaseContextSuperIndex(attach) + 1
        if ((attach.implementation!!.instructions.getOrNull(insertIdx) as? ReferenceInstruction)
                ?.reference?.toString() == "$ZAXOR_LOG->install(Landroid/content/Context;)V") {
            insertIdx++
        }
        attach.addInstructions(
            insertIdx,
            "invoke-static {p0}, $BIOMETRIC_LOCK->install(Landroid/content/Context;)V",
        )
        registerTouched(PatchId.BIOMETRIC_APP_LOCK, attach)

        // 3. Shared conversation long-press menu + ChatInfo row hooks for per-chat biometric lock.
        installSharedConversationMenuHook(PatchId.BIOMETRIC_APP_LOCK)
        enableConversationMenuContributor("isBiometricPatchApplied")
        registerChatInfoRowFeature(PatchId.BIOMETRIC_APP_LOCK, BIOMETRIC_LOCK)

        // 4. Structurally resolve ChatView presenter field & conversation-ID getter (zero hardcoded field names).
        val chatViewCls = classDefBy("Lcom/zing/zalo/ui/chat/ChatView;")
        val resolved = chatViewCls.fields.mapNotNull { field ->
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
        check(resolved.size == 1) { "Expected 1 ChatView presenter field with Conversation.b getter, found ${resolved.size}" }
        val (presenterField, convIdMethod) = resolved.single()
        bakeStringStub(BIOMETRIC_LOCK, "bakedChatPresenterField", presenterField.name)
        bakeStringStub(BIOMETRIC_LOCK, "bakedPresenterConvIdMethod", convIdMethod.name)

        // Hook ChatView.onViewCreated right after super.I5(View, Bundle) where both p0 (ChatView)
        // and p1 (root View) are guaranteed untouched by R8 register reuse (same proven site as
        // ChatQuickRename, MessageShield, ChatOptions, and ChatWallpaper).
        check(BiometricChatViewCreatedFingerprint.matchAll(1..1).size == 1)
        val chatViewCreated = BiometricChatViewCreatedFingerprint.method
        val insns = chatViewCreated.implementation!!.instructions.toList()
        val superIdx = insns.indexOfFirst { ins ->
            ins.opcode == Opcode.INVOKE_SUPER &&
                ((ins as ReferenceInstruction).reference as? MethodReference)?.name == chatViewCreated.name
        }
        check(superIdx >= 0) { "ChatView.onViewCreated missing invoke-super" }
        chatViewCreated.addInstructions(
            superIdx + 1,
            "invoke-static/range {p0 .. p1}, $BIOMETRIC_LOCK->guardChatView(Ljava/lang/Object;Landroid/view/View;)V",
        )
        registerTouched(PatchId.BIOMETRIC_APP_LOCK, chatViewCreated)

        attachZaxorSettings("attachBiometricAppLock")
    }
}
