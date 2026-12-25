package app.morphe.patches.lightroom

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.encodedValue.MutableStringEncodedValue
import app.morphe.util.inputStreamFromBundledResource
import com.android.tools.smali.dexlib2.immutable.value.ImmutableStringEncodedValue
import com.google.gson.JsonParser

// ============================================================================
// PATCH INTERNO (sem nome) — Lightroom 12.1.02 (711201400)
//
// Na 12.1.02 o PairIP mudou a forma: as strings hoisted estao espalhadas em
// ~36 classes holder SEM <clinit> (o valor e preenchido pelo VM nativo em
// runtime; recuperar esses valores do stock em execucao via heap dump —
// ver IA-Tools/docs/lightroom-notes.md). Aqui cada campo recebe o valor
// recuperado como valor estatico inicial, o mesmo mecanismo da 12.0.11.
//
// Os 22 metodos que chamam VMRunner.invoke na 12.1.02 sao, em sua maioria,
// onReceive de receivers de biblioteca e dois doInBackground. Sem mod limpo
// para restaurar os corpos reais, VMRunner.invoke e neutralizado para
// retornar null (esses metodos viram no-op; o nucleo do app nao depende
// deles). VMRunner.<clinit> e neutralizado para nao carregar o pairipcore
// via Java. SignatureCheck e o LicenseClient sao neutralizados no mesmo
// padrao do killPairIpFull de referencia (metodos ausentes sao pulados).
//
// Nao aparece no Manager; e puxado pelos patches visiveis via dependsOn.
// ============================================================================

internal val lightroom1202PairipBytecodePatch = bytecodePatch {
    compatibleWith(LightroomCompatibility.LIGHTROOM_12_1_02_SAMSUNG)

    execute {
        // --- 1) Valores das strings que o VM do PairIP preenchia em runtime ---
        // Recuperados do APK stock 12.1.02 em execucao (heap dump no emulador),
        // nao de nenhum mod. Campos nao inicializados na sessao (ex.: Lww2;)
        // ficam de fora e seguem null, como no stock ate o primeiro uso.
        val holderJson = inputStreamFromBundledResource("lightroom", "12102/holder-values.json")!!
        val holderData = JsonParser.parseString(holderJson.bufferedReader().use { it.readText() }).asJsonObject

        for (entry in holderData.getAsJsonArray("values")) {
            val obj = entry.asJsonObject
            val cls = obj.get("class").asString
            val name = obj.get("name").asString
            val value = obj.get("value").asString

            val classDef = mutableClassDefByOrNull(cls)
                ?: continue
            val field = classDef.staticFields.firstOrNull { it.name == name }
                ?: continue

            if (field.type != "Ljava/lang/String;") continue
            field.initialValue = MutableStringEncodedValue(ImmutableStringEncodedValue(value))
        }

        // --- 1b) CrossAppContentProvider.onCreate() usa um Method refletido
        // cujo campo PairIP-hoisted fica null sem o VM nativo -> NPE no boot
        // (FATAL: installProvider). Cross-app auth e opcional aqui: retorna
        // true para o provider inicializar sem crashar a app.
        val crossApp = this.mutableClassDefByOrNull(
            "Lcom/adobe/creativesdk/foundation/internal/auth/crossapp/CrossAppContentProvider;",
        )
        crossApp?.methods?.firstOrNull { it.name == "onCreate" && it.returnType == "Z" }?.apply {
            replaceInstruction(0, "const/4 v0, 0x1")
            replaceInstruction(1, "return v0")
        }

        // --- 2) Mantem VMRunner.<clinit> (System.loadLibrary("pairipcore")) ---
        // Na 12.1.02 o PairIP virtualiza ~60 slots GOT em multiplas libs
        // (libLiteRt.so, libadobe_c2pa.so etc.): o JNI_OnLoad do pairipcore
        // e quem preenche esses slots com enderecos deslizados. Neutralizar
        // o <clinit> deixa os slots no valor link-time de PLT0 -> SIGSEGV
        // absoluto no init_array. Neutralizamos apenas invoke() e as checagens
        // de integridade/licenca, mantendo a init nativa viva.
        // Build Samsung nao tem PairIP: sem VMRunner nada mais a fazer aqui.
        val vmRunner = this.mutableClassDefByOrNull("Lcom/pairip/VMRunner;")
            ?: return@execute

        // --- 3) Neutraliza VMRunner.invoke() (retorna null, nao chama native) ---
        val vmInvoke = vmRunner.methods.find { it.name == "invoke" }
            ?: throw RuntimeException("Lightroom 12.1.02: VMRunner.invoke() nao encontrado")
        vmInvoke.replaceInstruction(0, "const/4 v0, 0x0")
        vmInvoke.replaceInstruction(1, "return-object v0")

        // --- 4) Neutraliza StartupLauncher.launch() ---
        val launcherLaunch = this.mutableClassDefByOrNull("Lcom/pairip/StartupLauncher;")
            ?.methods?.find { it.name == "launch" && it.returnType == "V" }
        launcherLaunch?.replaceInstruction(0, "return-void")

        // --- 5) Neutraliza SignatureCheck (bypass de assinatura no APK re-assinado) ---
        val sigClass = this.mutableClassDefByOrNull("Lcom/pairip/SignatureCheck;")
        if (sigClass != null) {
            for (m in sigClass.methods) {
                val impl = m.implementation
                if (impl != null && impl.instructions.isNotEmpty()) {
                    if (m.returnType == "Z") {
                        m.replaceInstruction(0, "const/4 v0, 0x1")
                        m.replaceInstruction(1, "return v0")
                    } else if (m.returnType == "V") {
                        m.replaceInstruction(0, "return-void")
                    } else if (m.returnType == "Ljava/lang/String;") {
                        m.replaceInstruction(0, "const-string v0, \"\"")
                        m.replaceInstruction(1, "return-object v0")
                    }
                }
            }
        }

        // --- 6) Neutraliza o LicenseClient do PairIP (metodos ausentes sao pulados) ---
        val licClass = this.mutableClassDefByOrNull("Lcom/pairip/licensecheck/LicenseClient;")
        if (licClass != null) {
            val stateClass = "Lcom/pairip/licensecheck/LicenseClient\$LicenseCheckState;"
            val stateDef = this.mutableClassDefByOrNull(stateClass)
            val hasOkField = stateDef?.staticFields?.any { it.name == "LOCAL_CHECK_OK" } == true
            val stateField = licClass.staticFields.firstOrNull { it.name == "licenseCheckState" }
            licClass.methods.firstOrNull { it.name == "initializeLicenseCheck" }?.takeIf {
                hasOkField && stateField != null && stateField.type == stateClass
            }?.apply {
                addInstructions(
                    0,
                    """
                    sget-object v0, $stateClass->LOCAL_CHECK_OK:$stateClass
                    sput-object v0, Lcom/pairip/licensecheck/LicenseClient;->licenseCheckState:$stateClass
                    return-void
                    """.trimIndent(),
                )
            }
            for (name in listOf("connectToLicensingService", "lambda\$retryOrThrow\$0", "processResponse", "startPaywallActivity", "validateResponse")) {
                licClass.methods.firstOrNull { it.name == name && it.returnType == "V" }?.apply {
                    replaceInstruction(0, "return-void")
                }
            }
            licClass.methods.firstOrNull { it.name == "performLocalInstallerCheck" && it.returnType == "Z" }?.apply {
                replaceInstruction(0, "const/4 v0, 0x1")
                replaceInstruction(1, "return v0")
            }
            if (licClass.staticFields.any { it.name == "repeatedCheckEnabled" }) {
                licClass.methods.firstOrNull { it.name == "<clinit>" }?.apply {
                    addInstructions(
                        0,
                        """
                        const/4 v0, 0x0
                        sput-boolean v0, Lcom/pairip/licensecheck/LicenseClient;->repeatedCheckEnabled:Z
                        """.trimIndent(),
                    )
                }
            }
        }
        val rvClass = this.mutableClassDefByOrNull("Lcom/pairip/licensecheck/ResponseValidator;")
        rvClass?.methods?.firstOrNull { it.name == "validateResponse" }?.apply {
            if (returnType == "V") replaceInstruction(0, "return-void")
        }
    }
}
