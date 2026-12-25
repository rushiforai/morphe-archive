package app.morphe.patches.solidexplorer

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

/**
 * Enable Pro para Solid Explorer 3.7.2b.
 *
 * Origem: porte do patch "Enable Pro" do hyzor (GPLv3), que parte do patch de hoo-dles/morphe-patches
 * (GPLv3). A condição isPro() segue o "Unlock Pro" de BholeyKaBhakt/android-patches-xtra (GPLv3).
 *
 * Como funciona:
 *  1. No fim do construtor de LicenseDetails, se isPro() for falso, o estado vira PREMIUM_PRO.
 *     Isso cobre ads (que leem o campo) e paywalls.
 *  2. No <clinit> de LicensingManager, o flag isInitialized é ligado. Sem isso, o estado forjado
 *     faz o start-up pular a inicialização e os recursos pagos ficam ocultos, não só bloqueados.
 *
 * Nomes de campo e método são derivados do dex em tempo de patch, não fixados, para o build não
 * quebrar quando o R8 renomear. Se algo não for encontrado, o patch falha com mensagem explícita.
 */
val enableProPatch = bytecodePatch(
    name = "Enable Pro",
    description = "Enables the features locked behind the Solid Explorer Pro subscription.",
    default = true,
) {
    compatibleWith(SolidExplorerCompatibility.SOLID_EXPLORER)

    execute {
        val constructor = LicenseDetailsCtorFingerprint.method

        val stateFields = constructor.instructions
            .filter { it.opcode == Opcode.IPUT_OBJECT }
            .mapNotNull { (it as? ReferenceInstruction)?.reference as? FieldReference }
            .filter { it.type == LICENSE_STATE }
            .distinctBy { it.name }

        if (stateFields.size != 1) {
            throw PatchException(
                "Solid Explorer: LicenseDetails.<init> deveria gravar exatamente um campo " +
                    "LicenseState, achei ${stateFields.size} (${stateFields.joinToString { it.name }})."
            )
        }
        val stateField = stateFields.single().name
        val isProName = LicenseDetailsIsProFingerprint.method.name

        // Campo PREMIUM_PRO: o primeiro sput-object de LicenseState depois da string "PREMIUM_PRO".
        val licenseStateClinit = mutableClassDefBy(LICENSE_STATE).methods.singleOrNull {
            it.name == "<clinit>"
        } ?: throw PatchException("Solid Explorer: LicenseState não tem <clinit>.")
        val clinitInstructions = licenseStateClinit.implementation?.instructions?.toList()
            ?: throw PatchException("Solid Explorer: LicenseState.<clinit> sem implementação.")
        val premiumProAt = clinitInstructions.indexOfFirst {
            ((it as? ReferenceInstruction)?.reference as? StringReference)?.string == "PREMIUM_PRO"
        }
        if (premiumProAt < 0) {
            throw PatchException("Solid Explorer: string \"PREMIUM_PRO\" não encontrada em LicenseState.")
        }
        val premiumProField = clinitInstructions.drop(premiumProAt).firstNotNullOfOrNull { ins ->
            ((ins as? ReferenceInstruction)?.reference as? FieldReference)?.takeIf { field ->
                ins.opcode == Opcode.SPUT_OBJECT &&
                    field.definingClass == LICENSE_STATE &&
                    field.type == LICENSE_STATE
            }?.name
        } ?: throw PatchException("Solid Explorer: campo PREMIUM_PRO não derivado.")

        // O hook usa v0, então precisa existir um registrador local livre.
        val parameterRegisters = 1 + constructor.parameterTypes.sumOf {
            if (it.toString() == "J" || it.toString() == "D") 2 else 1
        }
        val freeRegisters = (constructor.implementation?.registerCount ?: 0) - parameterRegisters
        if (freeRegisters < 1) {
            throw PatchException(
                "Solid Explorer: LicenseDetails.<init> sem registrador livre para o hook ($freeRegisters)."
            )
        }

        val returnInstruction = constructor.instructions.last()
        if (returnInstruction.opcode != Opcode.RETURN_VOID) {
            throw PatchException(
                "Solid Explorer: LicenseDetails.<init> não termina em return-void (${returnInstruction.opcode})."
            )
        }

        constructor.addInstructionsWithLabels(
            constructor.instructions.size - 1,
            """
                invoke-virtual {p0}, $LICENSE_DETAILS->$isProName()Z
                move-result v0
                if-nez v0, :keep
                sget-object v0, $LICENSE_STATE->$premiumProField:$LICENSE_STATE
                iput-object v0, p0, $LICENSE_DETAILS->$stateField:$LICENSE_STATE
            """.trimIndent(),
            ExternalLabel("keep", returnInstruction),
        )

        // Flag isInitialized do LicensingManager, derivado do sput-boolean de initialize().
        val initializedFields = LicensingManagerInitializeFingerprint.method.instructions
            .filter { it.opcode == Opcode.SPUT_BOOLEAN }
            .mapNotNull { (it as? ReferenceInstruction)?.reference as? FieldReference }
            .filter { it.definingClass == LICENSING_MANAGER && it.type == "Z" }
            .distinctBy { it.name }

        if (initializedFields.size != 1) {
            throw PatchException(
                "Solid Explorer: initialize() deveria gravar um flag booleano, achei " +
                    "${initializedFields.size} (${initializedFields.joinToString { it.name }})."
            )
        }
        val initializedField = initializedFields.single().name

        val managerClinit = LicensingManagerClinitFingerprint.method
        if (managerClinit.instructions.last().opcode != Opcode.RETURN_VOID) {
            throw PatchException("Solid Explorer: LicensingManager.<clinit> não termina em return-void.")
        }
        if ((managerClinit.implementation?.registerCount ?: 0) < 1) {
            throw PatchException("Solid Explorer: LicensingManager.<clinit> sem registrador para o flag.")
        }

        managerClinit.addInstructions(
            managerClinit.instructions.size - 1,
            """
                const/4 v0, 0x1
                sput-boolean v0, $LICENSING_MANAGER->$initializedField:Z
            """.trimIndent(),
        )
    }
}
