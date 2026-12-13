/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/messenger/setup/SkipPasskeyLoginPatch.kt
package app.zaxor.patches.messenger.setup

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.zaxor.patches.messenger.settings.messengerSettingsMenuPatch
import app.zaxor.patches.messenger.shared.MessengerConstants.CATEGORY_SETUP
import app.zaxor.patches.messenger.shared.MessengerConstants.COMPATIBILITY_MESSENGER
import app.zaxor.patches.messenger.shared.MessengerConstants.EXTENSION_FILE
import app.zaxor.patches.messenger.shared.MessengerConstants.EXTENSION_PREFIX
import app.zaxor.patches.messenger.shared.MessengerConstants.PRIVACY_SAFETY_CLASS
import app.zaxor.patches.messenger.shared.MessengerFeatureId
import app.zaxor.patches.messenger.shared.hookId
import app.zaxor.patches.messenger.shared.injectStaticGuard
import app.zaxor.patches.messenger.shared.markMessengerFeatureApplied
import com.android.tools.smali.dexlib2.AccessFlags

private const val PLAY_CREDENTIAL_PROVIDER =
    "Landroidx/credentials/playservices/CredentialProviderPlayServicesImpl;"

@Suppress("unused")
val skipPasskeyLoginPatch = bytecodePatch(
    name = "Bypass forced passkey login nag",
    description = "Skips passkey prompts during sign-in so re-signed builds avoid attestation loops and fall back to password or device approval. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_SETUP)
    dependsOn(messengerSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markMessengerFeatureApplied(MessengerFeatureId.SKIP_PASSKEY_LOGIN)

        val candidates = mutableListOf<Pair<String, String>>()
        val ifaceSets = mutableListOf<Set<String>>()
        classDefForEach { cls ->
            if (cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
            val isAvail = cls.methods.firstOrNull { m ->
                !AccessFlags.STATIC.isSet(m.accessFlags) &&
                    !AccessFlags.ABSTRACT.isSet(m.accessFlags) &&
                    m.name == "isAvailableOnDevice" &&
                    m.parameterTypes.isEmpty() &&
                    m.returnType == "Z" &&
                    m.implementation != null
            } ?: return@classDefForEach
            if (cls.methods.none { it.name == "onGetCredential" }) return@classDefForEach
            candidates.add(cls.type to isAvail.hookId())
            ifaceSets.add(cls.interfaces.toSet())
        }

        if (candidates.none { it.first == PLAY_CREDENTIAL_PROVIDER }) {
            throw PatchException("Messenger skipPasskeyLogin: Missing $PLAY_CREDENTIAL_PROVIDER")
        }
        val commonIface = ifaceSets.reduce { acc, set -> acc.intersect(set) }.singleOrNull()
            ?: throw PatchException("Messenger skipPasskeyLogin: Expected single shared credential provider interface")

        // Ensure no other concrete provider implementing commonIface was missed
        classDefForEach { cls ->
            if (cls.type.startsWith(EXTENSION_PREFIX) || commonIface !in cls.interfaces) return@classDefForEach
            if (candidates.none { it.first == cls.type }) {
                val m = cls.methods.firstOrNull {
                    it.name == "isAvailableOnDevice" && it.parameterTypes.isEmpty() &&
                        it.returnType == "Z" && it.implementation != null
                }
                if (m != null) candidates.add(cls.type to m.hookId())
            }
        }

        for ((clsType, methodId) in candidates) {
            val m = mutableClassDefBy(clsType).methods.first { it.hookId() == methodId }
            m.injectStaticGuard(PRIVACY_SAFETY_CLASS, "shouldSkipPasskeyLogin", "const/4 v0, 0x0\nreturn v0")
        }
    }
}
