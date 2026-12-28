/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.patches.zalo

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import org.w3c.dom.Element

internal val biometricAppLockPatch = patch {
    compatibleWith(ZALO_COMPATIBILITY)

    dependsOn(nativeSignaturePatch, chatInfoRowsPatch, notificationPrivacyShieldPatch)
    extendWith(ZALO_EXTENSION_FILE)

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
        val (presenterField, convIdMethod) = ZaloChatViewAnchor.resolvePresenterConvIdGetter("BiometricAppLock")
        bakeStringStub(BIOMETRIC_LOCK, "bakedChatPresenterField", presenterField.name)
        bakeStringStub(BIOMETRIC_LOCK, "bakedPresenterConvIdMethod", convIdMethod.name)

        // Hook ChatView.onViewCreated right after invoke-super where p0 (ChatView) and p1 (root View) are intact.
        val chatViewCreated = ZaloChatViewAnchor.hookAfterSuper(
            invokeSmali = "invoke-static/range {p0 .. p1}, $BIOMETRIC_LOCK->guardChatView(Ljava/lang/Object;Landroid/view/View;)V",
            verifyP1Untouched = true,
            matchSameMethodSuper = true,
        )
        registerTouched(PatchId.BIOMETRIC_APP_LOCK, chatViewCreated)

        // Locked chats are not offered as Share / Forward targets.
        val (shareList, shareFields, shareUidField) = resolveShareTargetList()
        bakeStringStub(BIOMETRIC_LOCK, "bakedShareListFields", shareFields.joinToString(","))
        bakeStringStub(BIOMETRIC_LOCK, "bakedShareProfileUidField", shareUidField)
        shareList.addInstructions(
            0,
            "invoke-static/range {p0 .. p0}, $BIOMETRIC_LOCK->hideLockedShareTargets(Ljava/lang/Object;)V",
        )
        registerTouched(PatchId.BIOMETRIC_APP_LOCK, shareList)

        attachZaxorSettings("attachBiometricAppLock")
    }
}
