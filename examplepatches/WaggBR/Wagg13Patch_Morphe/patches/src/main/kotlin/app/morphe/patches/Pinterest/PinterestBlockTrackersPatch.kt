package app.wagg.patches.pinterest.privacy

// ATENÇÃO: ajuste os imports/DSL à versão do Morphe patcher usada no seu repo.
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch

private const val APPSFLYER_LIB = "Lcom/appsflyer/AppsFlyerLib;"

/**
 * Firebase Analytics (versão "shim" do Pinterest): a classe pública só expõe setCurrentScreen para o
 * rastreio feito pelo app. Nome limpo, não ofuscado.
 */
private object FirebaseScreenFingerprint : Fingerprint(
    definingClass = "Lcom/google/firebase/analytics/FirebaseAnalytics;",
    name = "setCurrentScreen",
    returnType = "V",
    parameters = listOf("Landroid/app/Activity;", "Ljava/lang/String;", "Ljava/lang/String;"),
)

/**
 * AppsFlyer: a classe pública AppsFlyerLib é abstrata e o motor concreto fica numa classe interna
 * (AFa1tSDK nas versões 14.44 e 14.45). Acha-se pela superclasse, então não depende desse nome.
 * Os métodos públicos mantêm o nome porque implementam a API abstrata.
 */
private object AppsFlyerLogEventFingerprint : Fingerprint(
    custom = { method, classDef ->
        classDef.superclass == APPSFLYER_LIB && method.name == "logEvent" &&
            method.returnType == "V" &&
            method.parameterTypes.map { it.toString() }.take(3) ==
            listOf("Landroid/content/Context;", "Ljava/lang/String;", "Ljava/util/Map;")
    },
)

private object AppsFlyerAdRevenueFingerprint : Fingerprint(
    custom = { method, classDef ->
        classDef.superclass == APPSFLYER_LIB && method.name == "logAdRevenue" && method.returnType == "V"
    },
)

@Suppress("unused")
val pinterestBlockTrackersPatch = bytecodePatch(
    // Título e descrição visíveis ao usuário: sempre em inglês, simples e curtos.
    name = "Block usage tracking",
    description = "Stops the app sending information about what you do in it to outside marketing/analytics companies.",
) {
    compatibleWith("com.pinterest"("14.39.0", "14.40.0", "14.41.0", "14.44.0", "14.45.0", "14.46.0"))

    execute {
        var patched = 0

        FirebaseScreenFingerprint.methodOrNull?.let {
            it.addInstructions(0, "return-void")
            patched++
        }

        // logEvent tem duas versões (com e sem listener); o filtro casa as duas.
        AppsFlyerLogEventFingerprint.matchAllOrNull()?.forEach {
            it.method.addInstructions(0, "return-void")
            patched++
        }
        AppsFlyerAdRevenueFingerprint.matchAllOrNull()?.forEach {
            it.method.addInstructions(0, "return-void")
            patched++
        }

        // NÃO mexer em AppsFlyer.start(...): testes do Proteus mostraram que o app não abre sem ele.
        // Notificações push (Firebase Messaging) também ficam intactas.

        if (patched == 0) {
            throw PatchException("Nenhum ponto de rastreio encontrado: a estrutura do app mudou.")
        }
    }
}
