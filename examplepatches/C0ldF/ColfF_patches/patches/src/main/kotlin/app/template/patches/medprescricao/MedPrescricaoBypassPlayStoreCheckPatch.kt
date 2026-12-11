package app.template.patches.medprescricao

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructionsOrNull
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.bytecodePatch
import app.template.patches.shared.Constants.MEDPRESCRICAO_COMPATIBILITY
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

// Bypass da verificação de instalação pela Play Store (PairIP, 26.11.0).
//
// O app usa PairIP: Application.attachBaseContext chama
// SignatureCheck.verifyIntegrity() + LicenseClient.checkLicense() antes de
// qualquer código do app. Com o APK reassinado pelo Morphe:
//  - verifyIntegrity lança SignatureTamperedException (certificado diferente);
//  - LicenseClient.performLocalInstallerCheck() compara
//    InstallSourceInfo.getInstallingPackageName() com "com.android.vending"
//    e, falhando, o fluxo mostra o paywall/erro "não foi instalada pelo
//    Google Play" (string invalid_installation_error) e fecha o app.
//
// Técnica: inserir retorno no início de cada método-alvo (o corpo original
// fica inalcançável, try-blocks intactos). Inspirado nos patches universais
// "Disable PairIP license check"/"Spoof install source" de
// rushiforai/morphe-patches — aqui só os hooks cirúrgicos, SEM desativar o
// VMRunner (o app depende da VM do PairIP na inicialização).

private const val SIG_CHECK = "Lcom/pairip/SignatureCheck;"
private const val LIC_CLIENT = "Lcom/pairip/licensecheck/LicenseClient;"
private const val LIC_STATE = "Lcom/pairip/licensecheck/LicenseClient\$LicenseCheckState;"

private fun pairIpFingerprint(
    definingClass: String,
    name: String,
    returnType: String,
    parameters: List<String>,
    accessFlags: List<AccessFlags>,
) = Fingerprint(
    definingClass = definingClass,
    name = name,
    returnType = returnType,
    parameters = parameters,
    accessFlags = accessFlags,
)

private val VerifyIntegrityFingerprint = pairIpFingerprint(
    SIG_CHECK, "verifyIntegrity", "V",
    listOf("Landroid/content/Context;"),
    listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
)

private val VerifySignatureMatchesFingerprint = pairIpFingerprint(
    SIG_CHECK, "verifySignatureMatches", "Z",
    listOf("Ljava/lang/String;"),
    listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
)

private val PerformLocalInstallerCheckFingerprint = pairIpFingerprint(
    LIC_CLIENT, "performLocalInstallerCheck", "Z",
    emptyList(),
    listOf(AccessFlags.PRIVATE),
)

private val InitializeLicenseCheckFingerprint = pairIpFingerprint(
    LIC_CLIENT, "initializeLicenseCheck", "V",
    emptyList(),
    listOf(AccessFlags.PUBLIC),
)

private val ProcessResponseFingerprint = pairIpFingerprint(
    LIC_CLIENT, "processResponse", "V",
    listOf("I", "Landroid/os/Bundle;"),
    listOf(AccessFlags.PRIVATE),
)

private val StartPaywallActivityFingerprint = pairIpFingerprint(
    LIC_CLIENT, "startPaywallActivity", "V",
    listOf("Landroid/app/PendingIntent;"),
    listOf(AccessFlags.PRIVATE),
)

private val PairIpAttachBaseContextFingerprint = Fingerprint(
    definingClass = "Lcom/pairip/application/Application;",
    name = "attachBaseContext",
    returnType = "V",
    parameters = listOf("Landroid/content/Context;"),
    accessFlags = listOf(AccessFlags.PROTECTED),
)

private val LicenseClientClinitFingerprint = pairIpFingerprint(
    LIC_CLIENT, "<clinit>", "V",
    emptyList(),
    listOf(AccessFlags.STATIC, AccessFlags.CONSTRUCTOR),
)

@Suppress("unused")
val medPrescricaoBypassPlayStoreCheckPatch = bytecodePatch(
    name = "Bypass Play Store install check",
    description = "Bypasses the PairIP check that requires the app to be installed from Google Play " +
        "(signature + installer verification), which otherwise blocks the re-signed app.",
    default = true,
) {
    compatibleWith(MEDPRESCRICAO_COMPATIBILITY)

    extendWith("extensions/extension.mpe")

    execute {
        // 0a) Proxy binder do IPackageManager (extensão): intercepta TODAS as
        // chamadas a PackageManager no processo — inclusive as feitas via JNI
        // pelo programa VM do PairIP, que o spoof em DEX não alcança.
        // Instalado como primeira instrução do attachBaseContext (invoke
        // sem registradores: o método só tem 2 registradores).
        PairIpAttachBaseContextFingerprint.method.addInstructions(
            0,
            "invoke-static {}, Lapp/template/extension/PairIpSpoofHelper;->init()V",
        )

        // NOTA: NÃO neutralizar StartupLauncher.launch()/VMRunner — o app
        // depende da inicialização da VM (o no-op fazia o app nem abrir).
        // 0b) Spoof da fonte de instalação (camada DEX, adaptado de
        // rushiforai/morphe-patches, GPLv3): todo getter de instalador do
        // PackageManager/InstallSourceInfo passa a retornar "com.android.vending".
        fun Instruction.installerGetter(): MethodReference? =
            (this as? ReferenceInstruction)?.reference as? MethodReference

        fun MethodReference.isInstallerGetter() =
            (definingClass == "Landroid/content/pm/PackageManager;" &&
                name == "getInstallerPackageName" &&
                returnType == "Ljava/lang/String;") ||
                (definingClass == "Landroid/content/pm/InstallSourceInfo;" &&
                    name in setOf(
                        "getInitiatingPackageName", "getInstallingPackageName",
                        "getOriginatingPackageName", "getUpdateOwnerPackageName",
                    ) && returnType == "Ljava/lang/String;")

        fun Method.hasInstallerGetter() = instructionsOrNull?.any { insn ->
            insn.opcode in setOf(Opcode.INVOKE_VIRTUAL, Opcode.INVOKE_VIRTUAL_RANGE) &&
                insn.installerGetter()?.isInstallerGetter() == true
        } == true

        classDefForEach { classDef ->
            if (classDef.methods.none { it.hasInstallerGetter() }) return@classDefForEach
            mutableClassDefBy(classDef).methods.forEach { method ->
                if (!method.hasInstallerGetter()) return@forEach
                val instructions = method.instructionsOrNull?.toList() ?: return@forEach
                instructions.forEachIndexed { index, instruction ->
                    if (instruction.opcode !in setOf(Opcode.INVOKE_VIRTUAL, Opcode.INVOKE_VIRTUAL_RANGE)) return@forEachIndexed
                    if (instruction.installerGetter()?.isInstallerGetter() != true) return@forEachIndexed
                    val moveResult = instructions.getOrNull(index + 1) as? OneRegisterInstruction ?: return@forEachIndexed
                    if (moveResult.opcode != Opcode.MOVE_RESULT_OBJECT) return@forEachIndexed
                    method.replaceInstruction(index + 1, "const-string v${moveResult.registerA}, \"com.android.vending\"")
                }
            }
        }

        // 1) Certificado: ignora a verificação de assinatura do próprio APK.
        VerifyIntegrityFingerprint.method.addInstructions(0, "return-void")
        VerifySignatureMatchesFingerprint.method.addInstructions(
            0,
            """
                const/4 v0, 0x1
                return v0
            """.trimIndent(),
        )

        // 2) Instalador: finge que foi instalado pela Play Store.
        PerformLocalInstallerCheckFingerprint.method.addInstructions(
            0,
            """
                const/4 v0, 0x1
                return v0
            """.trimIndent(),
        )

        // 3) Licença: marca como OK localmente e não contata o serviço de
        // licenciamento; resposta/paywall viram no-op (checks repetidos off).
        InitializeLicenseCheckFingerprint.method.addInstructions(
            0,
            """
                sget-object v0, $LIC_STATE->LOCAL_CHECK_OK:$LIC_STATE
                sput-object v0, $LIC_CLIENT->licenseCheckState:$LIC_STATE
                return-void
            """.trimIndent(),
        )
        ProcessResponseFingerprint.method.addInstructions(0, "return-void")
        StartPaywallActivityFingerprint.method.addInstructions(0, "return-void")
        LicenseClientClinitFingerprint.method.addInstructions(
            0,
            """
                const/4 v0, 0x0
                sput-boolean v0, $LIC_CLIENT->repeatedCheckEnabled:Z
            """.trimIndent(),
        )
    }
}
