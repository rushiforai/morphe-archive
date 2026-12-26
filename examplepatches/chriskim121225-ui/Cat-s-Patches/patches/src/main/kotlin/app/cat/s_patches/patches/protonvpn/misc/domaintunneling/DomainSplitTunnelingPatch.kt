package app.cat.s_patches.patches.protonvpn.misc.domaintunneling

import app.cat.s_patches.patches.protonvpn.misc.anchors.resourceFieldsPatch
import app.cat.s_patches.patches.protonvpn.misc.splittunneling.IncludedAppsRowFingerprint
import app.cat.s_patches.patches.shared.compat.AppCompatibilities
import app.cat.s_patches.patches.shared.misc.extension.protonSplitTunnelingRulesExtensionPatch
import app.cat.s_patches.patches.shared.misc.proton.SettingsRowIcon
import app.cat.s_patches.patches.shared.misc.proton.SettingsRowSpec
import app.cat.s_patches.patches.shared.misc.proton.SettingsRowSummary
import app.cat.s_patches.patches.shared.misc.proton.addSettingsRowMethod
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.resource.resourceId
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import java.util.logging.Logger

private const val HOOK_CLASS = "Lapp/hxreborn/extension/protonvpn/DomainTunnelHook;"
private const val MERGE_INCLUDED = "$HOOK_CLASS->mergeIncludedIps(Ljava/util/List;)Ljava/util/List;"
private const val MERGE_EXCLUDED = "$HOOK_CLASS->mergeExcludedIps(Ljava/util/List;)Ljava/util/List;"

private const val DOMAINS_ROW_TITLE = "Domains"
private const val DOMAINS_ROW_CLICK = "$HOOK_CLASS->domainsRowOnClick(Ljava/lang/Class;)Ljava/lang/Object;"
private const val DOMAINS_ROW_SUMMARY = "$HOOK_CLASS->domainsRowSummary()Ljava/lang/String;"
private const val DOMAINS_ROW_METHOD = "domainSplitTunnelingRow"
private const val ICON_PARAMETER = 1
private const val TITLE_PARAMETER = 2
private const val SUMMARY_PARAMETER = 3
private const val ON_CLICK_PARAMETER = 8
private const val COMPOSER_PARAMETER = 9

private val logger = Logger.getLogger("app.cat.s_patches.patches.protonvpn.misc.domaintunneling")

private fun MutableMethod.injectIpMerge(getterName: String, helperSignature: String) {
    val instructions = implementation?.instructions
        ?: throw PatchException("No implementation found in $this")

    val readIndices = instructions.withIndex()
        .filter { (_, insn) ->
            val ref = insn.getReference<MethodReference>()
            ref != null && ref.name == getterName && ref.returnType == "Ljava/util/List;"
        }
        .map { it.index }

    if (readIndices.isEmpty()) {
        throw PatchException("Could not find call to $getterName() in $this")
    }

    readIndices.asReversed().forEach { index ->
        val moveInsn = getInstruction(index + 1)
        if (moveInsn.opcode != Opcode.MOVE_RESULT_OBJECT) {
            throw PatchException("Expected move-result-object after $getterName() at $index in $this")
        }
        val listRegister = (moveInsn as OneRegisterInstruction).registerA
        addInstructions(
            index + 2,
            """
                invoke-static/range { v$listRegister .. v$listRegister }, $helperSignature
                move-result-object v$listRegister
            """,
        )
    }
}

private fun addDomainsRow() {
    val match = IncludedAppsRowFingerprint.match()
    val (_, _, rowCall) = match.instructionMatches
    val rowMethod = match.classDef.addSettingsRowMethod(
        match.method,
        rowCall.index,
        TITLE_PARAMETER,
        ON_CLICK_PARAMETER,
        SettingsRowIcon(ICON_PARAMETER, resourceId(ResourceType.DRAWABLE, "ic_proton_sliders")),
        COMPOSER_PARAMETER,
        SettingsRowSpec(
            title = DOMAINS_ROW_TITLE,
            onClickCall = DOMAINS_ROW_CLICK,
            methodName = DOMAINS_ROW_METHOD,
            summary = SettingsRowSummary(SUMMARY_PARAMETER, DOMAINS_ROW_SUMMARY),
            defaultModifier = true,
        ),
    )

    // 생성된 domainSplitTunnelingRow 메서드 내부에서 템플릿 행(ez4.j 등) 호출 직전을 찾아
    // v5(enabled 플래그)만 0x1(true)로 설정 (v11은 리컴포지션 인자 충돌 방지를 위해 건드리지 않음)
    val generatedMethod = match.classDef.methods.first { it.name == DOMAINS_ROW_METHOD }
    val insns = generatedMethod.implementation!!.instructions

    val rowInvokeIndex = insns.indexOfLast { insn ->
        val ref = insn.getReference<MethodReference>()
        insn.opcode == Opcode.INVOKE_STATIC_RANGE &&
            ref != null &&
            ref.parameterTypes.size >= 11 &&
            ref.parameterTypes[5].toString() == "Z" &&
            ref.parameterTypes[6].toString() == "Z" &&
            ref.parameterTypes[7].toString() == "Z"
    }

    if (rowInvokeIndex >= 0) {
        generatedMethod.addInstructions(
            rowInvokeIndex,
            "const/4 v5, 0x1",
        )
    } else {
        val fallbackIndex = insns.indexOfLast { it.opcode == Opcode.INVOKE_STATIC_RANGE }
        if (fallbackIndex >= 0) {
            generatedMethod.addInstructions(
                fallbackIndex,
                "const/4 v5, 0x1",
            )
        }
    }

    val row = match.method.getInstruction<RegisterRangeInstruction>(rowCall.index)
    val composer = row.startRegister + COMPOSER_PARAMETER
    match.method.addInstructions(
        rowCall.index + 1,
        "invoke-static/range { v$composer .. v$composer }, $rowMethod",
    )
}

@Suppress("unused")
val domainSplitTunnelingPatch: Patch = patch(
    name = "Domain split tunneling",
    description = "Adds domain-based split tunneling with Cloudflare DoH (1.1.1.1) resolution and UI management.",
) {
    compatibleWith(AppCompatibilities.PROTON_VPN, AppCompatibilities.PROTON_VPN_FDROID)
    dependsOn(
        resourceFieldsPatch,
        protonSplitTunnelingRulesExtensionPatch,
    )

    execute {
        val match = ipRoutesBuilderFingerprint.match()
        match.method.apply {
            injectIpMerge("getIncludedIps", MERGE_INCLUDED)
            injectIpMerge("getExcludedIps", MERGE_EXCLUDED)
        }

        try {
            addDomainsRow()
        } catch (ex: PatchException) {
            logger.warning("Skipped Domains row on split tunneling screen: ${ex.message}")
        }
    }
}