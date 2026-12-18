package app.morphe.patches.lightroom

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.proxy.mutableTypes.encodedValue.MutableStringEncodedValue
import app.morphe.patcher.util.smali.toInstructions
import app.morphe.util.inputStreamFromBundledResource
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.immutable.value.ImmutableStringEncodedValue
import com.google.gson.JsonParser

// ============================================================================
// PATCH INTERNO (sem nome)
//
// O stock 12.0.11 guarda os metodos de entrada (onCreate das Activities,
// LrMobileApplication.onCreate, dois receivers) como stubs do PairIP que
// chamam VMRunner.invoke(). Sem o PairIP esses stubs nao executam nada, e e
// por isso que o app abria numa tela cinza sem navegar para a MainActivity.
//
// Aqui cada stub recebe de volta o corpo real desvirtualizado (tabela em
// resources/lightroom/1211/restore-methods.json, gerada a partir de um mod
// 12.0.11 conhecido e filtrada contra o loader do mod). O corpo e remontado
// com InlineSmaliCompiler sobre o MutableMethodImplementation existente:
// o registerCount sobe para o valor do corpo original e os try/catch sao
// recriados a partir dos indices gravados no JSON.
//
// Alem dos metodos, o PairIP guarda ~1400 strings em 32 classes "holder" sem
// nenhum metodo; no stock o campo nao tem valor inicial e e o VM nativo que o
// preenche. Sem o PairIP todo leitor recebe null (foi assim que o app morria em
// m80/a0.U com TZnWiBUelrwKwj.bekEztqKl == null). resources/lightroom/1211/
// holder-values.json devolve o valor de cada campo recuperado do mod, gravado
// como valor estatico do campo.
//
// Nao aparece no Manager; e puxado pelos patches visiveis via dependsOn
// (docs/patcher-notes.md secao 19).
// ============================================================================

private data class TryCatch(
    val type: String?,
    val start: Int,
    val end: Int,
    val handler: Int,
)

// registerCount e `val` no MutableMethodImplementation e nao existe setter
// publico no Patcher 1.14.1. Sem ele, o compilador inline gera um metodo com
// menos registradores do que o corpo desvirtualizado usa.
private fun MutableMethodImplementation.setRegisterCount(count: Int) {
    MutableMethodImplementation::class.java
        .getDeclaredField("registerCount")
        .apply { isAccessible = true }
        .setInt(this, count)
}

/** Troca o corpo inteiro do metodo pelo corpo desvirtualizado, mantendo a assinatura. */
private fun MutableMethod.restoreBody(registerCount: Int, body: String, catches: List<TryCatch>) {
    val impl = implementation
        ?: throw RuntimeException("Lightroom: $definingClass->$name sem implementacao")
    check(impl.tryBlocks.isEmpty()) { "Lightroom: $definingClass->$name ja tem try/catch" }

    // toInstructions() compila com o registerCount atual: sobe antes de compilar.
    impl.setRegisterCount(registerCount)
    while (impl.instructions.isNotEmpty()) impl.removeInstruction(0)
    impl.addInstructions(0, body.toInstructions(this))

    for (c in catches) {
        val start = impl.newLabelForIndex(c.start)
        val end = impl.newLabelForIndex(c.end)
        val handler = impl.newLabelForIndex(c.handler)
        if (c.type == null) {
            impl.addCatch(start, end, handler)
        } else {
            impl.addCatch(c.type, start, end, handler)
        }
    }
}

internal val lightroomPairipBytecodePatch = bytecodePatch {
    execute {
        // --- 1) Restaura os 20 corpos reais desvirtualizados ---
        val json = inputStreamFromBundledResource("lightroom", "1211/restore-methods.json")!!
        val data = JsonParser.parseString(json.bufferedReader().use { it.readText() }).asJsonObject

        for (entry in data.getAsJsonArray("restoredMethods")) {
            val obj = entry.asJsonObject
            val cls = obj.get("class").asString
            val name = obj.get("name").asString
            val desc = obj.get("descriptor").asString
            val registerCount = obj.get("registers").asInt
            val params = desc.substring(1, desc.lastIndexOf(')'))
            val returnType = desc.substring(desc.lastIndexOf(')') + 1)

            val classDef = mutableClassDefBy(cls)
                ?: throw RuntimeException("Lightroom: classe nao encontrada: $cls")
            val method = classDef.methods.firstOrNull {
                it.name == name &&
                    it.returnType == returnType &&
                    it.parameterTypes.joinToString("") == params
            } ?: throw RuntimeException("Lightroom: metodo nao encontrado: $cls->$name$desc")

            val catches = obj.getAsJsonArray("catches").map { c ->
                val catch = c.asJsonObject
                TryCatch(
                    type = if (catch.get("type").isJsonNull) null else catch.get("type").asString,
                    start = catch.get("start").asInt,
                    end = catch.get("end").asInt,
                    handler = catch.get("handler").asInt,
                )
            }
            val body = obj.getAsJsonArray("body").joinToString("\n") { it.asString }

            method.restoreBody(registerCount, body, catches)
        }

        // --- 1b) Devolve os valores das strings que o PairIP preenchia no VM ---
        val holderJson = inputStreamFromBundledResource("lightroom", "1211/holder-values.json")!!
        val holderData = JsonParser.parseString(holderJson.bufferedReader().use { it.readText() }).asJsonObject

        for (entry in holderData.getAsJsonArray("values")) {
            val obj = entry.asJsonObject
            val cls = obj.get("class").asString
            val name = obj.get("name").asString
            val value = obj.get("value").asString

            val classDef = mutableClassDefBy(cls)
            val field = classDef.staticFields.firstOrNull { it.name == name }
                ?: throw RuntimeException("Lightroom: campo nao encontrado: $cls->$name")

            check(field.type == "Ljava/lang/String;") {
                "Lightroom: campo $cls->$name nao e String (${field.type})"
            }
            field.initialValue = MutableStringEncodedValue(ImmutableStringEncodedValue(value))
        }

        // --- 1c) PresetsProfiles$b.b(): 183 strings "hoisted" nao foram
        // recuperadas do mod, incluindo FHPmsdKuiF.VOkcZQsSRhduio. Esse campo
        // e usado como chave em e.h(...) e volta null; o codigo chama .c() no
        // resultado e estoura NPE ao abrir qualquer foto no editor (LoupeActivity).
        // O handler so sincroniza a lista de favoritos do ACR — torna-lo no-op
        // evita o crash sem inventar o valor da string.
        val presetsCls = this.mutableClassDefBy("Lcom/adobe/lrmobile/thfoundation/library/profiles/PresetsProfiles\$b;")
        val presetsHandler = presetsCls.methods.first {
            it.name == "b" && it.returnType == "V"
        }
        presetsHandler.replaceInstruction(0, "return-void")

        // --- 2) Neutraliza VMRunner.<clinit> (evita System.loadLibrary("pairipcore")) ---
        val vmRunner = this.mutableClassDefBy("Lcom/pairip/VMRunner;")
            ?: throw RuntimeException("Lightroom: VMRunner nao encontrado")
        val vmClinit = vmRunner.methods.find { it.name == "<clinit>" }
            ?: throw RuntimeException("Lightroom: VMRunner.<clinit> nao encontrado")
        vmClinit.replaceInstruction(0, "return-void")

        // --- 3) Neutraliza VMRunner.invoke() (retorna vazio, nao chama native) ---
        val vmInvoke = vmRunner.methods.find { it.name == "invoke" }
            ?: throw RuntimeException("Lightroom: VMRunner.invoke() nao encontrado")
        if (vmInvoke.returnType == "V") {
            vmInvoke.replaceInstruction(0, "return-void")
        } else {
            vmInvoke.replaceInstruction(0, "const/4 v0, 0x0")
            vmInvoke.replaceInstruction(1, "new-array v0, v0, [B")
            vmInvoke.replaceInstruction(2, "return-object v0")
        }

        // --- 4) Neutraliza StartupLauncher.launch() ---
        val launcherLaunch = this.mutableClassDefBy("Lcom/pairip/StartupLauncher;")
            ?.methods?.find { it.name == "launch" && it.returnType == "V" }
            ?: throw RuntimeException("Lightroom: StartupLauncher.launch() nao encontrado")
        launcherLaunch.replaceInstruction(0, "return-void")

        // --- 5) Neutraliza SignatureCheck para bypass de assinatura no APK re-assinado ---
        val sigClass = this.mutableClassDefBy("Lcom/pairip/SignatureCheck;")
        if (sigClass != null) {
            for (m in sigClass.methods) {
                val impl = m.implementation
                if (impl != null && impl.instructions.isNotEmpty()) {
                    if (m.returnType == "Z") {
                        m.replaceInstruction(0, "const/4 v0, 0x1")
                        m.replaceInstruction(1, "return v0")
                    } else if (m.returnType == "V") {
                        m.replaceInstruction(0, "return-void")
                    } else {
                        m.replaceInstruction(0, "const/4 v0, 0x0")
                        m.replaceInstruction(1, "return-object v0")
                    }
                }
            }
        }

        // --- 6) Neutraliza FirebaseInitProvider.onCreate() ---
        val fpClass = this.mutableClassDefBy("Lcom/google/firebase/provider/FirebaseInitProvider;")
            ?: throw RuntimeException("Lightroom: FirebaseInitProvider nao encontrado")
        val fpMethod = fpClass.methods.find { it.name == "onCreate" && it.returnType == "Z" }
            ?: throw RuntimeException("Lightroom: FirebaseInitProvider.onCreate() nao encontrado")
        fpMethod.replaceInstruction(0, "const/4 v0, 0x0")
        fpMethod.replaceInstruction(1, "return v0")

        // --- 7) Neutraliza FirebaseAnalytics.connector.internal/b.<clinit> ---
        val fbClazz = this.mutableClassDefBy("Lcom/google/firebase/analytics/connector/internal/b;")
            ?: throw RuntimeException("Lightroom: com/google/firebase/analytics/connector/internal/b nao encontrado")
        val fbMethod = fbClazz.methods.find { it.name == "<clinit>" }
            ?: throw RuntimeException("Lightroom: internal/b.<clinit> nao encontrado")
        fbMethod.replaceInstruction(0, "return-void")

        // --- 8) Neutraliza FirebaseAnalytics.connector.internal/b.a() ---
        val aMethod = fbClazz.methods.find { it.name == "a" }
            ?: throw RuntimeException("Lightroom: internal/b.a() nao encontrado")
        if (aMethod.returnType == "V") {
            aMethod.replaceInstruction(0, "return-void")
        } else {
            aMethod.replaceInstruction(0, "const/4 v0, 0x0")
            aMethod.replaceInstruction(1, "return v0")
        }

        // --- 9) FacebookInitProvider.onCreate() NÃO neutralizado: necessário para o app funcionar.
        // O PairIP não exige neutralização aqui; o Facebook SDK é usado nas configurações e login.
        // Mantemos o provider funcionando normalmente.

        // --- 10) Neutraliza WorkManager ForceStopRunnable.run() ---
        val fsClass = this.mutableClassDefBy("Landroidx/work/impl/utils/ForceStopRunnable;")
            ?: throw RuntimeException("Lightroom: ForceStopRunnable nao encontrado")
        val fsMethod = fsClass.methods.find { it.name == "run" && it.returnType == "V" }
            ?: throw RuntimeException("Lightroom: ForceStopRunnable.run() nao encontrado")
        fsMethod.replaceInstruction(0, "return-void")
    }
}
