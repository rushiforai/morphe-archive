package app.aqua.patches.locket

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.util.matchSingle
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction

private const val SETTINGS_ROW_METHOD =
    "Liag;->c(Lc9g;IFFLkotlin/jvm/functions/Function1;Ljava/lang/String;" +
        "Ljava/lang/String;JZZLso6;II)V"

internal fun registerLocketSetting(flagMethodName: String) {
    val settingsClass = mutableClassDefBy(LOCKET_SETTINGS)
    settingsClass.methods.single { it.name == flagMethodName }.replaceInstructions(
        0,
        """
            const/4 v0, 0x1
            return v0
        """.trimIndent(),
    )
}

/**
 * Core Locket 2.5.2 foundation patch:
 * 1. Initializes LocketSettings in LocketApplication.onCreate()
 * 2. Wires MainActivity lifecycle for Aqua Settings & Camera HUD overlays
 * 3. Hooks native feature-configuration snapshot (Lx95.<init>) via LocketConfigBridge
 * 4. Adds "Aqua Settings" row in Profile -> Support section
 */
internal val locketSettingsCorePatch = bytecodePatch(
    description = "Core Locket 2.5.2 Aqua Settings hub and native Remote Config bridge.",
) {
    extendWith("extensions/extension.mpe")

    execute {
        val appOnCreate = LocketMainApplicationOnCreateFingerprint.matchSingle().method
        val initCall = "$LOCKET_SETTINGS->init(Landroid/content/Context;)V"
        if (appOnCreate.instructions.none {
                (it as? ReferenceInstruction)?.reference?.toString() == initCall
            }
        ) {
            appOnCreate.addInstruction(0, "invoke-static {p0}, $initCall")
        }

        val onCreate = LocketMainActivityOnCreateFingerprint.matchSingle().method
        val createCall = "$LOCKET_MENU_ENTRY->onActivityCreate(Landroid/app/Activity;)V"
        if (onCreate.instructions.none {
                (it as? ReferenceInstruction)?.reference?.toString() == createCall
            }
        ) {
            val retIndices = onCreate.instructions.withIndex()
                .filter { it.value.opcode == Opcode.RETURN_VOID }
                .map { it.index }
            if (retIndices.isNotEmpty()) {
                retIndices.asReversed().forEach { idx ->
                    onCreate.addInstruction(idx, "invoke-static {p0}, $createCall")
                }
            } else {
                onCreate.addInstruction(1, "invoke-static {p0}, $createCall")
            }
        }

        val onResume = LocketMainActivityOnResumeFingerprint.matchSingle().method
        val resumeCall = "$LOCKET_MENU_ENTRY->onActivityResume(Landroid/app/Activity;)V"
        if (onResume.instructions.none {
                (it as? ReferenceInstruction)?.reference?.toString() == resumeCall
            }
        ) {
            onResume.addInstruction(1, "invoke-static {p0}, $resumeCall")
        }

        val onNewIntent = LocketMainActivityOnNewIntentFingerprint.matchSingle().method
        val newIntentCall = "$LOCKET_MENU_ENTRY->onNewIntent(Landroid/app/Activity;Landroid/content/Intent;)V"
        if (onNewIntent.instructions.none {
                (it as? ReferenceInstruction)?.reference?.toString() == newIntentCall
            }
        ) {
            onNewIntent.addInstruction(0, "invoke-static {p0, p1}, $newIntentCall")
        }

        // Hook native Remote Config snapshot before Lx95.<init>(J, Map)
        val configMethod = LocketConfigSnapshotFingerprint.matchSingle().method
        val bridgeCall = "$LOCKET_CONFIG_BRIDGE->applyConfigConstants(Ljava/util/Map;)V"
        if (configMethod.instructions.none {
                (it as? ReferenceInstruction)?.reference?.toString() == bridgeCall
            }
        ) {
            val insns = configMethod.instructions.toList()
            var constructorIndex = -1
            var mapRegister = -1
            for ((index, insn) in insns.withIndex()) {
                val ref = (insn as? ReferenceInstruction)?.reference?.toString() ?: continue
                if (ref.contains("Lla5;-><init>(JLjava/util/Map;)V")) {
                    constructorIndex = index
                    mapRegister = (insn as FiveRegisterInstruction).registerF
                    break
                }
            }
            if (constructorIndex < 0) {
                throw PatchException("Could not locate Lla5.<init>(J, Map) in config snapshot.")
            }
            configMethod.addInstruction(
                constructorIndex,
                "invoke-static {v$mapRegister}, $bridgeCall",
            )
        }

        // Add "Aqua Settings" row in Profile -> Support section
        val supportMethod = LocketProfileSupportSectionFingerprint.matchSingle().method
        val menuActionCall = "$LOCKET_MENU_ENTRY->menuAction()Lkotlin/jvm/functions/Function1;"
        if (supportMethod.instructions.none {
                (it as? ReferenceInstruction)?.reference?.toString() == menuActionCall
            }
        ) {
            val rowCall = supportMethod.instructions.toList().indexOfLast { insn ->
                insn.opcode == Opcode.INVOKE_STATIC_RANGE &&
                    (insn as? ReferenceInstruction)?.reference?.toString() == SETTINGS_ROW_METHOD
            }
            if (rowCall < 0) {
                throw PatchException("Could not locate Support row composable in profile menu.")
            }
            // The preceding row already has its Composer in v19. v0 holds a boolean
            // on this branch of r79.invoke, and cannot be passed as a Composer.
            val row = supportMethod.instructions.toList()[rowCall] as RegisterRangeInstruction
            if (row.startRegister != 8 || row.registerCount != 14) {
                throw PatchException("Unexpected Locket profile row register layout")
            }
            supportMethod.addInstructions(
                rowCall + 1,
                """
                    sget-object v8, Lc9g;->C0:Lc9g;
                    const v9, 0x7f0701c1
                    const v10, 0x41a347ae
                    const v11, 0x41a347ae
                    invoke-static {}, $menuActionCall
                    move-result-object v12
                    const/4 v13, 0x0
                    const-string v14, "Aqua Settings"
                    const-wide/16 v15, 0x0
                    const/16 v17, 0x0
                    const/16 v18, 0x0
                    const/16 v20, 0xd86
                    const/16 v21, 0x3e0
                    invoke-static/range {v8 .. v21}, Liag;->c(Lc9g;IFFLkotlin/jvm/functions/Function1;Ljava/lang/String;Ljava/lang/String;JZZLso6;II)V
                """.trimIndent(),
            )
        }

        // Spoof original Locket signing certificate SHA-1 for Firebase Auth requests
        LocketCertDigestFingerprint.matchSingle().method.addInstructions(
            0,
            """
                const-string v0, "187A27D3D7364A044307F56E66230F973DCCD5B7"
                invoke-static {v0}, $LOCKET_CONFIG_BRIDGE->sha1FromHex(Ljava/lang/String;)[B
                move-result-object v0
                return-object v0
            """.trimIndent(),
        )
    }
}
