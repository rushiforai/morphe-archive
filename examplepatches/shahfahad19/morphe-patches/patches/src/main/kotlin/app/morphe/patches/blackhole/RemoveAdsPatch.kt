package app.morphe.patches.blackhole

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.fingerprint
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ThreeRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference

val COMPATIBILITY_BLACKHOLE = Compatibility(
    name = "BlackHole",
    packageName = "com.fawazapp.blackhole",
)

// 1. Home->A()Z (blocks banners and interstitials)
private val isSubscribedFingerprint = fingerprint {
    returns("Z")
    parameters()
    strings("MyPreferences", "expiryTime")
    custom { _, classDef ->
        classDef.type == "Lcom/fawazapp/blackhole/Home;"
    }
}

// 2. cu2->run()V (forces active state on initial load)
private val removeAdsUiFingerprint = fingerprint {
    returns("V")
    parameters()
    strings(
        "No purchasable subscription offer for remove_ads",
        "MyPreferences",
        "expiryTime",
    )
}

// 3. vz1->run()V (skips clearing expiryTime on billing result)
private val restoreSubscriptionFingerprint = fingerprint {
    returns("V")
    parameters()
    strings(
        "Error restoring subscription",
        "remove_ads",
        "expiryTime",
    )
}

// 4. RemoveAds->C()V (prevents resetting active labels back to buy price)
private val refreshSubscriptionUiFingerprint = fingerprint {
    returns("V")
    parameters()
    custom { method, classDef ->
        classDef.type == "Lcom/fawazapp/blackhole/RemoveAds;" &&
            method.name == "C"
    }
}

@Suppress("unused")
val removeAdsPatch = bytecodePatch(
    name = "Unlock Premium",
    description = "Disables ads and marks the subscription as active.",
) {
    compatibleWith(COMPATIBILITY_BLACKHOLE)

    execute {
        // 1. Always return true in Home->A()Z
        isSubscribedFingerprint.method.addInstructions(
            0,
            """
                const/4 v0, 0x1
                return v0
            """.trimIndent(),
        )

        // 2. Force cmp-long result to 0 in cu2 so it takes the active branch
        removeAdsUiFingerprint.method.apply {
            val cmpIndex = implementation!!.instructions.indexOfFirst {
                it.opcode == Opcode.CMP_LONG
            }
            if (cmpIndex >= 0) {
                val cmpReg = (implementation!!.instructions.elementAt(cmpIndex) as ThreeRegisterInstruction).registerA
                replaceInstruction(cmpIndex, "const/4 v$cmpReg, 0x0")
            }
        }

        // 3. Skip removing expiryTime in vz1
        restoreSubscriptionFingerprint.method.apply {
            val instructions = implementation!!.instructions.toList()
            val prefStringIndex = instructions.indexOfFirst {
                it.opcode == Opcode.CONST_STRING &&
                    ((it as? ReferenceInstruction)?.reference as? StringReference)?.string == "MyPreferences"
            }
            if (prefStringIndex >= 0) {
                val ifNezIndex = (prefStringIndex downTo 0).firstOrNull {
                    instructions[it].opcode == Opcode.IF_NEZ
                }
                if (ifNezIndex != null) {
                    replaceInstruction(ifNezIndex, "nop")
                }
            }
        }

        // 4. Keep RemoveAds->C()V from overwriting active status with price text
        refreshSubscriptionUiFingerprint.method.addInstructions(
            0,
            """
                return-void
            """.trimIndent(),
        )
    }
}
