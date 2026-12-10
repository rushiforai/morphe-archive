package app.morphe.patches.amnis

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

// O Amnis usa AdMob (banners na tela principal/lista e interstitial/rewarded no player) e tem
// uma única compra no Google Play Billing: "remove_ads". Tudo passa por dois métodos estáticos
// sem parâmetros (nomes ofuscados só para referência, 1.0.18):
//
//   Ll3;->a()Z   "mostrar anúncios?"  lê "show_ads" do config remoto e consulta rf.b().
//                Lk4;->a (3 banners) e Ld41;->e (interstitial/rewarded) só criam o anúncio
//                se este método devolver true.
//   Lrf;->b()Z   "comprou remove_ads?"  procura "remove_ads" nas compras do Play Billing.
//                MainActivity.w esconde a view de anúncio quando devolve true.
//
// Também há Ly4;->a(Activity, callback)V: roda o formulário de consentimento (UMP), inicializa
// o MobileAds e então chama o callback (que carrega os anúncios). Aqui só o callback é mantido.

// "show_ads" só aparece em um método do app (l3.a). A assinatura estática () -> boolean
// segue como segunda trava.
private object ShouldShowAdsFingerprint : Fingerprint(
    returnType = "Z",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    parameters = listOf(),
    strings = listOf("show_ads"),
)

// "remove_ads" também é citada por Lc7;->m, MainActivity.w e Llo0;->onClick, mas todos
// devolvem void. Só rf.b é estático, sem parâmetros e devolve boolean.
private object HasRemoveAdsFingerprint : Fingerprint(
    returnType = "Z",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    parameters = listOf(),
    strings = listOf("remove_ads"),
)

// Consentimento + init do AdMob: (Activity, callback)V que chama MobileAds.
private object ConsentAndAdsInitFingerprint : Fingerprint(
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL),
    parameters = listOf("Landroid/app/Activity;", "L"),
    filters = listOf(
        methodCall(definingClass = "Lcom/google/android/gms/ads/MobileAds;"),
    ),
)

// Sem `name`: dependência interna de "Enable Premium". Esconde da seleção mas mantém o
// comportamento (AGENTS.md, "Patch selection").
@Suppress("unused")
val amnisRemoveAdsPatch = bytecodePatch {
    compatibleWith(AMNIS_COMPATIBILITY)

    execute {
        // 1) Gate central: nunca mostrar anúncio. v0 está livre (.registers 8).
        ShouldShowAdsFingerprint.method.addInstructions(
            0,
            """
                const/4 v0, 0x0
                return v0
            """,
        )

        // 2) Consentimento/init do AdMob: pula tudo e só chama o callback, como no caminho
        // de sucesso. Falha-suave: se a estrutura mudar, os anúncios já estão desligados pelo (1).
        val consent = ConsentAndAdsInitFingerprint.methodOrNull ?: return@execute
        val callbackType = consent.parameterTypes[1].toString()

        // O callback é chamado por uma interface sem parâmetros que devolve Object
        // (Li90;->a()Ljava/lang/Object; nesta versão); lê a referência real do próprio método.
        val callRef = consent.instructions
            .filter { it.opcode == Opcode.INVOKE_INTERFACE }
            .map { (it as ReferenceInstruction).reference as MethodReference }
            .lastOrNull {
                it.definingClass == callbackType &&
                    it.parameterTypes.isEmpty() &&
                    it.returnType == "Ljava/lang/Object;"
            }
            ?: throw PatchException(
                "Amnis: chamada do callback ($callbackType) não encontrada em ConsentAndAdsInit.",
            )

        consent.addInstructions(
            0,
            """
                invoke-interface {p1}, ${callRef.definingClass}->${callRef.name}()${callRef.returnType}
                return-void
            """,
        )
    }
}

@Suppress("unused")
val amnisUnlockRemoveAdsPurchasePatch = bytecodePatch(
    name = "Enable Premium",
    description = "Unlocks Premium and blocks every ad — banners, full-screen and rewarded. Warning: some torrents may still fail to load or close the app.",
    default = true,
) {
    compatibleWith(AMNIS_COMPATIBILITY)

    // Os dois antigos patches viraram dependências internas: o usuário vê só "Enable Premium".
    dependsOn(amnisRemoveAdsPatch, amnisFixTorrentNativePatch)

    execute {
        // v0 está livre (.registers 3, sem parâmetros).
        HasRemoveAdsFingerprint.method.addInstructions(
            0,
            """
                const/4 v0, 0x1
                return v0
            """,
        )
    }
}
