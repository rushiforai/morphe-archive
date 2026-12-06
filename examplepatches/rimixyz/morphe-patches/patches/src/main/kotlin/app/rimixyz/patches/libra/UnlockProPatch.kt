package app.rimixyz.patches.libra

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.patch
import app.rimixyz.patches.shared.Constants.COMPATIBILITY_LIBRA
import app.rimixyz.patches.shared.verifyTarget
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

private const val PURCHASES_HELPER = "Lapp/rimixyz/extension/LibraPurchases;"

/**
 * Desbloqueia o Pro do Libra Weight Manager 4.9.17.
 *
 * O estado premium vem do RevenueCat e é serializado para o Dart por
 * EntitlementInfosMapperKt.map, que devolve
 * {"all": {id: {...}}, "active": {id: {...}}, "verification": "..."}.
 * O Dart consome:
 *  - Profile.isPro          = entitlements["pro"]
 *  - Profile.areAdsDisabled = entitlements["remove_ads"]
 *  - SubscriptionProvider._init só ativa quando entitlements["pro"] != null.
 *
 * Este patch substitui o mapa devolvido pelo mapper por uma cópia com os
 * entitlements "pro" e "remove_ads" ativos em "all" e em "active". O valor tem
 * o formato exigido por EntitlementInfo.fromJson do purchases_flutter.
 *
 * Limite: não fabrica recibo nem altera o servidor RevenueCat; apenas o estado
 * local lido pelo app. A compra e o restore reais continuam funcionando.
 */
@Suppress("unused")
val unlockProInLibraPatch = patch(
    name = "Unlock Pro",
    description = "Grants the Pro entitlement locally (including ad-free) by marking the RevenueCat entitlements as active.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LIBRA)
    extendWith("extensions/extension.mpe")

    execute {
        verifyTarget(COMPATIBILITY_LIBRA)

        val method = EntitlementInfosMapperFingerprint.method
        val instructionList = method.instructions
        val returnIndex = instructionList.indexOfLast { it.opcode == Opcode.RETURN_OBJECT }
        require(returnIndex >= 0) { "EntitlementInfosMapperKt.map sem return-object" }

        // Registrador do mapa externo {"all", "active", "verification"} que está sendo devolvido.
        val mapRegister = (instructionList[returnIndex] as OneRegisterInstruction).registerA

        // Duas instruções inseridas antes do return; reutiliza o próprio registrador do retorno.
        method.addInstructions(
            returnIndex,
            """
                invoke-static { v$mapRegister }, $PURCHASES_HELPER->withProEntitlements(Ljava/util/Map;)Ljava/util/Map;
                move-result-object v$mapRegister
            """.trimIndent(),
        )
    }
}
