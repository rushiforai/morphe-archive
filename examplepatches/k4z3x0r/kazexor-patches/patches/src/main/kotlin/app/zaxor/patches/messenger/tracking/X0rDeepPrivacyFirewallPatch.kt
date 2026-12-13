/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/messenger/tracking/X0rDeepPrivacyFirewallPatch.kt
// Kotlin / Morphe Patcher 2.7 / Clean-room Wi-Fi nearby scan & Advertising ID telemetry firewall

package app.zaxor.patches.messenger.tracking

import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.mutableClassDefByOrNull
import app.zaxor.patches.messenger.settings.messengerSettingsMenuPatch
import app.zaxor.patches.messenger.shared.MessengerConstants.CATEGORY_TRACKING
import app.zaxor.patches.messenger.shared.MessengerConstants.COMPATIBILITY_MESSENGER
import app.zaxor.patches.messenger.shared.MessengerConstants.EXTENSION_FILE
import app.zaxor.patches.messenger.shared.MessengerConstants.WAVE7_CLASS
import app.zaxor.patches.messenger.shared.MessengerFeatureId
import app.zaxor.patches.messenger.shared.markMessengerFeatureApplied
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val AD_ID_CLIENT = "Lcom/google/android/gms/ads/identifier/AdvertisingIdClient;"
private const val AD_ID_INFO = "Lcom/google/android/gms/ads/identifier/AdvertisingIdClient\$Info;"

@Suppress("unused")
val x0rDeepPrivacyFirewallPatch = bytecodePatch(
    name = "X0R Deep telemetry & Wi-Fi scan firewall",
    description = "Blocks Messenger from reading nearby Wi-Fi scan results and returns a zeroed, limit-ad-tracking advertising ID. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_TRACKING)
    dependsOn(messengerSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markMessengerFeatureApplied(MessengerFeatureId.X0R_DEEP_PRIVACY_FIREWALL)
        var hooks = 0

        // 1. Structurally locate and guard any method invoking WifiManager.getScanResults() returning ArrayList/List
        classDefForEach { cls ->
            val hasWifiScan = cls.methods.any { m ->
                (m.returnType == "Ljava/util/ArrayList;" || m.returnType == "Ljava/util/List;") &&
                    m.implementation?.instructions?.any { ins ->
                        val ref = (ins as? ReferenceInstruction)?.reference as? MethodReference
                        ref?.definingClass == "Landroid/net/wifi/WifiManager;" && ref.name == "getScanResults"
                    } == true
            }
            if (hasWifiScan) {
                val mCls = mutableClassDefBy(cls.type)
                mCls.methods.filter { m ->
                    (m.returnType == "Ljava/util/ArrayList;" || m.returnType == "Ljava/util/List;") &&
                        m.implementation?.instructions?.any { ins ->
                            val ref = (ins as? ReferenceInstruction)?.reference as? MethodReference
                            ref?.definingClass == "Landroid/net/wifi/WifiManager;" && ref.name == "getScanResults"
                        } == true
                }.forEach { m ->
                    m.addInstructionsWithLabels(
                        0,
                        """
                            invoke-static {}, $WAVE7_CLASS->shouldBlockDeepTelemetry()Z
                            move-result v0
                            if-eqz v0, :zaxor_allow_wifi
                            new-instance v0, Ljava/util/ArrayList;
                            invoke-direct {v0}, Ljava/util/ArrayList;-><init>()V
                            return-object v0
                            :zaxor_allow_wifi
                            nop
                        """.trimIndent(),
                    )
                    hooks++
                }
            }
        }

        // 2. Guard AdvertisingIdClient static (Context)Info getter with zeroed opt-out ID
        mutableClassDefByOrNull(AD_ID_CLIENT)?.methods?.firstOrNull { m ->
            AccessFlags.STATIC.isSet(m.accessFlags) &&
                m.parameterTypes.size == 1 &&
                m.parameterTypes[0] == "Landroid/content/Context;" &&
                m.returnType == AD_ID_INFO &&
                m.implementation != null
        }?.let { m ->
            m.addInstructionsWithLabels(
                0,
                """
                    invoke-virtual {p0}, Landroid/content/Context;->getClassLoader()Ljava/lang/ClassLoader;
                    move-result-object v0
                    invoke-static {v0}, $WAVE7_CLASS->maybeCreateRedactedAdIdInfo(Ljava/lang/ClassLoader;)Ljava/lang/Object;
                    move-result-object v0
                    if-eqz v0, :zaxor_allow_adid
                    check-cast v0, $AD_ID_INFO
                    return-object v0
                    :zaxor_allow_adid
                    nop
                """.trimIndent(),
            )
            hooks++
        }

        if (hooks == 0) {
            throw PatchException("X0R Deep privacy firewall: no Wi-Fi scan or AdvertisingIdClient hooks matched")
        }
    }
}
