package com.d0r4nn.mergenv1.patches.tiktok

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.d0r4nn.mergenv1.patches.shared.Constants.COMPATIBILITY_TIKTOK
import com.d0r4nn.mergenv1.patches.shared.Constants.COMPATIBILITY_TIKTOK_ASIA

private const val BOOTSTRAP_CLASS = "Lcom/sarp/tiktokliquidglass/LiquidGlassBootstrap;"

@Suppress("unused")
val mergenV1Patch = patch(
    name = "MergenV1 UI Enhancer",
    description = "Modern UI & interaction enhancer for stock TikTok and TikTok You (47.9.3 / 47.4.3, Android 13+): 120Hz spring animations, customizable 6-slot radial menu, swipe gestures, quick controls, camera-notch alerts, kinetic seekbar, Danmaku comments, Mergen Studio Cloud Sync, 6-char Preset Hub, and switchable Obsidian & Liquid Glass themes.",
    default = true
) {
    compatibleWith(
        COMPATIBILITY_TIKTOK,
        COMPATIBILITY_TIKTOK_ASIA
    )

    extendWith("extensions/mergenv1.mpe")

    execute {
        val method = AwemeHostApplicationOnCreateFingerprint.method
        val superOnCreateIndices = method.implementation!!.instructions.mapIndexedNotNull { index, insn ->
            if (insn.opcode != Opcode.INVOKE_SUPER) return@mapIndexedNotNull null
            val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference
                ?: return@mapIndexedNotNull null
            if (ref.definingClass == "Landroid/app/Application;" &&
                ref.name == "onCreate" &&
                ref.parameterTypes.isEmpty() &&
                ref.returnType == "V"
            ) {
                index
            } else {
                null
            }
        }

        val targetIndices = if (superOnCreateIndices.isNotEmpty()) {
            superOnCreateIndices
        } else {
            listOf(AwemeHostApplicationOnCreateFingerprint.instructionMatches.last().index)
        }

        for (index in targetIndices.asReversed()) {
            method.addInstruction(
                index + 1,
                "invoke-static/range { p0 .. p0 }, $BOOTSTRAP_CLASS->init(Landroid/app/Application;)V"
            )
        }

        // Best-effort compile-time resolution of TikTok's obfuscated player singleton (survives 47.4.3 -> 47.9.3 -> 48.x)
        try {
            val playerClassDef = PlayerControllerGetPositionFingerprint.classDef
            val iface = playerClassDef.interfaces.firstOrNull()
            val getterMethod = playerClassDef.methods.firstOrNull { m ->
                (m.accessFlags and 0x0008) != 0 &&
                    m.parameterTypes.isEmpty() &&
                    (m.returnType == playerClassDef.type || (iface != null && m.returnType == iface))
            }
            if (getterMethod != null) {
                val className = playerClassDef.type
                    .removePrefix("L")
                    .removeSuffix(";")
                    .replace('/', '.')
                val holderBridge = BootstrapPlayerHolderFingerprint.method
                holderBridge.addInstruction(0, "return-object v0")
                holderBridge.addInstruction(0, "const-string v0, \"$className\"")

                val getterBridge = BootstrapPlayerGetterFingerprint.method
                getterBridge.addInstruction(0, "return-object v0")
                getterBridge.addInstruction(0, "const-string v0, \"${getterMethod.name}\"")
            }
        } catch (_: Throwable) {
            // Falls back gracefully to defaults or native seekbar telemetry
        }
    }
}
