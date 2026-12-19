package app.cat.s_patches.patches.protonvpn.misc.settings

import app.cat.s_patches.patches.protonvpn.misc.restrictions.keepUserSetting
import app.cat.s_patches.patches.protonvpn.misc.restrictions.restrictionGuardFingerprint
import app.cat.s_patches.patches.shared.compat.AppCompatibilities
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.resource.resourceId
import app.morphe.patcher.util.getReference
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

internal object VpnAcceleratorItemFingerprint : Fingerprint(
    name = "invokeSuspend",
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Ljava/lang/Object;"),
    custom = { method, _ ->
        val titleId = resourceId(ResourceType.STRING, "settings_vpn_accelerator_title").toInt()
        method.implementation?.instructions?.any { inst ->
            (inst as? NarrowLiteralInstruction)?.narrowLiteral == titleId
        } == true
    },
)

internal object VpnAcceleratorToggleUpdateFingerprint : Fingerprint(
    returnType = "Lcom/protonvpn/android/settings/data/LocalUserSettings;",
    parameters = listOf(
        "Lcom/protonvpn/android/settings/data/LocalUserSettings;",
        "Lfeb;",
        "Z",
        "Ly09;",
    ),
    custom = { method, classDef ->
        classDef.type == "Lkb0;" && method.name == "a"
    },
)

@Suppress("unused")
val unlockVpnAcceleratorPatch = patch(
    name = "Unlock VPN Accelerator",
    description = "Unlocks the VPN Accelerator setting and removes free-plan restrictions.",
) {
    compatibleWith(AppCompatibilities.PROTON_VPN, AppCompatibilities.PROTON_VPN_FDROID)

    execute {
        val titleId = resourceId(ResourceType.STRING, "settings_vpn_accelerator_title").toInt()
        val match = VpnAcceleratorItemFingerprint.match()
        val method = match.method
        val instructions = method.implementation?.instructions
            ?: throw PatchException("No implementation found in $method")

        // 삽입할 (인덱스, Smali 코드) 쌍을 모은 뒤 인덱스 내림차순(역순)으로 한 번에 삽입하여 인덱스 밀림 방지
        val patchesToInsert = mutableListOf<Pair<Int, String>>()

        // 1. p59.invokeSuspend 내부의 Lfeb;->c() (무료 유저 판별) 결과를 false(0x0)로 강제
        instructions.forEachIndexed { idx, inst ->
            val ref = inst.getReference<MethodReference>()
            if (ref != null && ref.definingClass == "Lfeb;" &&
                ref.name == "c" && ref.returnType == "Z"
            ) {
                val moveInsn = method.getInstruction(idx + 1)
                if (moveInsn.opcode == Opcode.MOVE_RESULT) {
                    val reg = (moveInsn as OneRegisterInstruction).registerA
                    patchesToInsert.add((idx + 2) to "const/16 v$reg, 0x0")
                }
            }
        }

        // 2. Lu49.<init>의 잠금 플래그(Z, 2번 슬롯)도 0x0으로 설정
        val titleIndex = instructions.indexOfFirst { inst ->
            (inst as? NarrowLiteralInstruction)?.narrowLiteral == titleId
        }
        if (titleIndex >= 0) {
            val initIndex = (titleIndex until minOf(titleIndex + 20, instructions.size)).firstOrNull { idx ->
                val ref = instructions[idx].getReference<MethodReference>()
                ref != null && ref.name == "<init>" &&
                    ref.parameterTypes.size >= 3 &&
                    ref.parameterTypes[0].toString() == "Ljava/io/Serializable;" &&
                    ref.parameterTypes[1].toString() == "Z" &&
                    ref.parameterTypes[2].toString() == "I"
            }
            if (initIndex != null) {
                val initInsn = method.getInstruction(initIndex)
                val args = when (initInsn) {
                    is RegisterRangeInstruction -> List(initInsn.registerCount) { initInsn.startRegister + it }
                    is FiveRegisterInstruction -> listOf(
                        initInsn.registerC,
                        initInsn.registerD,
                        initInsn.registerE,
                        initInsn.registerF,
                        initInsn.registerG,
                    ).take(initInsn.registerCount)
                    else -> emptyList()
                }
                if (args.size >= 3) {
                    patchesToInsert.add(initIndex to "const/16 v${args[2]}, 0x0")
                }
            }
        }

        patchesToInsert.sortedByDescending { it.first }.forEach { (idx, smali) ->
            method.addInstructions(idx, smali)
        }

        // 3. Lkb0;->a(LocalUserSettings, Lfeb;, Z, Ly09;) 내부의 Lfeb;->d() (maxTier >= 2 체크) 결과를 true(0x1)로 강제
        val updateMethod = VpnAcceleratorToggleUpdateFingerprint.method
        val updateInsns = updateMethod.implementation?.instructions
            ?: throw PatchException("No implementation found in $updateMethod")

        updateInsns.withIndex()
            .filter { (_, inst) ->
                val ref = inst.getReference<MethodReference>()
                ref != null && ref.definingClass == "Lfeb;" &&
                    ref.name == "d" && ref.returnType == "Z"
            }
            .map { it.index }
            .asReversed()
            .forEach { idx ->
                val moveInsn = updateMethod.getInstruction(idx + 1)
                if (moveInsn.opcode == Opcode.MOVE_RESULT) {
                    val reg = (moveInsn as OneRegisterInstruction).registerA
                    updateMethod.addInstructions(idx + 2, "const/16 v$reg, 0x1")
                }
            }

        // 4. 무료 유저 설정 초기화 방지
        keepUserSetting(restrictionGuardFingerprint("getVpnAccelerator"))
    }
}