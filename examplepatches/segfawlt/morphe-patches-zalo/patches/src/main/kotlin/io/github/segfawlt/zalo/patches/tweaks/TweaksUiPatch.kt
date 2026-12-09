// itemPrivacy View anchor adapted from Nezumi-2711/morphe-patches (GPL-3.0).
package io.github.segfawlt.zalo.patches.tweaks

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.addFreeRegisters
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import io.github.segfawlt.zalo.patches.messages.messagesListBuilderFingerprint
import io.github.segfawlt.zalo.patches.messages.messagesListRebuildFingerprint
import io.github.segfawlt.zalo.patches.shared.Constants.COMPATIBILITY_ZALO
import java.util.jar.Manifest

private const val TWEAKS_CLASS = "Lcom/zing/zalo/patch/ZaloTweaks;"
private const val UI_CLASS = "Lcom/zing/zalo/patch/ZaloTweaksUI;"
private const val BUILD_INFO_CLASS = "Lcom/zing/zalo/patch/ZaloBuildInfo;"
private const val BUG_LOG_CLASS = "Lcom/zing/zalo/patch/ZaloBugLog;"
private const val UPDATE_CHECKER_CLASS = "Lcom/zing/zalo/patch/ZaloUpdateChecker;"
private const val MAIN_APPLICATION_CLASS = "Lcom/zing/zalo/MainApplication;"

private val settingV2InitFingerprint = Fingerprint(
    definingClass = "Lcom/zing/zalo/ui/settings/SettingV2View;",
    returnType = "Landroid/view/View;",
    parameters = listOf(
        "Landroid/view/LayoutInflater;",
        "Landroid/widget/LinearLayout;",
        "Landroid/os/Bundle;",
    ),
    filters = listOf(
        fieldAccess(
            opcode = Opcode.SGET,
            name = "itemPrivacy",
        ),
    ),
)

@Suppress("unused")
val tweaksUiPatch = patch(
    name = "Zalo Tweaks settings",
    description = "Adds the 'Zalo Tweaks' / 'Tùy chỉnh Zalo' menu inside Zalo Settings, with update checker, restart prompt, and bug log export.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_ZALO)

    extendWith("extensions/zalo.mpe")

    execute {
        if (settingV2InitFingerprint.matchAll(1..1).size != 1) {
            throw PatchException("Expected unique SettingV2View fingerprint match")
        }
        val privacyIndex = settingV2InitFingerprint.instructionMatches.first().index
        val method = settingV2InitFingerprint.method
        val insns = method.instructions
        if (privacyIndex + 4 >= insns.size) {
            throw PatchException("SettingV2View itemPrivacy block ended unexpectedly")
        }

        val lookup = method.getInstruction(privacyIndex + 1)
        val moveResult = method.getInstruction(privacyIndex + 2)
        val checkCast = method.getInstruction(privacyIndex + 3)
        val nullCheck = method.getInstruction(privacyIndex + 4)

        val lookupRef = (lookup as? ReferenceInstruction)?.reference as? MethodReference
        if (lookup.opcode != Opcode.INVOKE_STATIC ||
            lookup !is FiveRegisterInstruction ||
            lookupRef?.returnType != "Landroid/view/View;" ||
            moveResult.opcode != Opcode.MOVE_RESULT_OBJECT ||
            moveResult !is OneRegisterInstruction ||
            checkCast.opcode != Opcode.CHECK_CAST ||
            nullCheck.opcode != Opcode.IF_EQZ ||
            (nullCheck as? OneRegisterInstruction)?.registerA != moveResult.registerA
        ) {
            throw PatchException("Unexpected SettingV2View itemPrivacy binding layout")
        }

        val privacyReg = moveResult.registerA
        val callInsn = if (privacyReg <= 15) {
            "invoke-static {v$privacyReg}, $UI_CLASS->attachNearPrivacy(Landroid/view/View;)V"
        } else {
            "invoke-static/range {v$privacyReg .. v$privacyReg}, $UI_CLASS->attachNearPrivacy(Landroid/view/View;)V"
        }
        method.addInstruction(privacyIndex + 5, callInsn)

        // Wire ZaloTweaks.refreshMessagesList() to the resolved singleton + rebuild method so
        // live toggles work across Zalo versions and in companion mode.
        if (messagesListBuilderFingerprint.matchAll(1..1).size != 1 ||
            messagesListRebuildFingerprint.matchAll(1..1).size != 1
        ) {
            throw PatchException("Expected unique Messages list builder/rebuild fingerprint matches")
        }
        val msgClass = messagesListBuilderFingerprint.classDef
        val msgClassType = msgClass.type
        val singletonMethod = msgClass.methods.singleOrNull { m ->
            (m.accessFlags and AccessFlags.STATIC.value) != 0 &&
                m.parameters.isEmpty() &&
                m.returnType == msgClassType
        } ?: throw PatchException("Missing static singleton getter on $msgClassType")
        val rebuildMethod = messagesListRebuildFingerprint.method

        val tweaksCls = mutableClassDefBy(TWEAKS_CLASS)
        val refreshOrig = tweaksCls.methods.singleOrNull { m ->
            m.name == "refreshMessagesList" && m.parameters.isEmpty() && m.returnType == "V"
        } ?: throw PatchException("Missing $TWEAKS_CLASS->refreshMessagesList()V")
        val (refreshMethod, added) = refreshOrig.addFreeRegisters(1)
        val origFirst = refreshMethod.getInstruction(added)
        refreshMethod.addInstructionsWithLabels(
            added,
            """
                invoke-static {}, $msgClassType->${singletonMethod.name}()$msgClassType
                move-result-object v0
                if-eqz v0, :tweaks_skip_refresh
                invoke-virtual {v0}, $msgClassType->${rebuildMethod.name}()V
            """.trimIndent(),
            ExternalLabel("tweaks_skip_refresh", origFirst),
        )

        // Bake bundle version into ZaloBuildInfo.version().
        val version = resolveBundleVersion().replace("\\", "\\\\").replace("\"", "\\\"")
        val buildInfoCls = mutableClassDefBy(BUILD_INFO_CLASS)
        val versionMethod = buildInfoCls.methods.singleOrNull { m ->
            m.name == "version" && m.parameters.isEmpty() && m.returnType == "Ljava/lang/String;"
        } ?: throw PatchException("Missing $BUILD_INFO_CLASS->version()Ljava/lang/String;")
        versionMethod.addInstructions(
            0,
            """
                const-string v0, "$version"
                return-object v0
            """.trimIndent(),
        )

        // Install bug log and update checker right after MainApplication.attachBaseContext super call.
        val mainAppCls = mutableClassDefBy(MAIN_APPLICATION_CLASS)
        val attachMethod = mainAppCls.methods.singleOrNull { m ->
            m.name == "attachBaseContext" &&
                m.parameterTypes == listOf("Landroid/content/Context;") &&
                m.returnType == "V"
        } ?: throw PatchException("Missing $MAIN_APPLICATION_CLASS->attachBaseContext(Context)V")
        val attachInsns = attachMethod.instructions
        val superIndex = attachInsns.indexOfFirst { insn ->
            insn.opcode == Opcode.INVOKE_SUPER &&
                ((insn as? ReferenceInstruction)?.reference as? MethodReference)?.name == "attachBaseContext"
        }
        if (superIndex < 0) {
            throw PatchException("Missing invoke-super attachBaseContext in $MAIN_APPLICATION_CLASS")
        }
        val bugLogInstallCall = "$BUG_LOG_CLASS->install(Landroid/content/Context;)V"
        val updateInstallCall = "$UPDATE_CHECKER_CLASS->install(Landroid/content/Context;)V"
        val hasBugLogInstall = attachInsns.any {
            (it as? ReferenceInstruction)?.reference?.toString() == bugLogInstallCall
        }
        val hasUpdateInstall = attachInsns.any {
            (it as? ReferenceInstruction)?.reference?.toString() == updateInstallCall
        }
        val startupCalls = buildString {
            if (!hasBugLogInstall) {
                append("invoke-static {p0}, $bugLogInstallCall\n")
            }
            if (!hasUpdateInstall) {
                append("invoke-static {p0}, $updateInstallCall\n")
            }
        }.trimEnd()
        if (startupCalls.isNotEmpty()) {
            attachMethod.addInstructions(superIndex + 1, startupCalls)
        }
    }
}

private fun resolveBundleVersion(): String = runCatching {
    val loader = TweaksUiPatchMarker::class.java.classLoader ?: return@runCatching null
    loader.getResources("META-INF/MANIFEST.MF").toList().firstNotNullOfOrNull { url ->
        url.openStream().use { stream ->
            val attrs = Manifest(stream).mainAttributes
            if (attrs.getValue("Name") == "Zalo Tweaks Patches") {
                attrs.getValue("Version")
            } else {
                null
            }
        }
    }
}.getOrNull()?.takeIf { it.isNotBlank() } ?: "1.0.0"

private object TweaksUiPatchMarker
