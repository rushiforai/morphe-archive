package app.morphe.patches.tinder.upsells

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patches.tinder.TinderCompatibility
import app.morphe.patches.tinder.signature.spoofSignaturePatch
import app.morphe.patches.tinder.findMethodsWithLiterals
import app.morphe.patches.tinder.mutable
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.resource.resourceId
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

/**
 * Banners e cards promocionais Gold/Platinum/Plus.
 *
 * 17.44.0: fingerprints legadas (`Lgi30;`, `Ll830;`, `Lng30;`, estado `Lq5v;`).
 * 17.46.1: descoberta dinâmica (âncoras do kazexor-patches):
 *  - Perfil: método estático V com as strings `controlla_banner`/`controlla_tier_banner`.
 *  - Configurações: leituras `iget-boolean` dos 3 primeiros campos (Z) do estado
 *    (`RevenueSettingsPurchaseView` binder) viram `const/4 0` nos consumidores.
 *  - Curtidas: método estático V que referencia `FastMatchTestTags.UPSELL_CTA_BUTTON`.
 *  - Discovery prefs: fragmento que infla `fragment_premium_discovery_preferences`
 *    (resolvido por id de recurso) ganha hook no `onViewCreated` chamando o helper
 *    da extensão, que esconde o `compose_preferences_banner` (padrão kazexor).
 *    Fallback 17.44.0: `Ll830;->d` com return-void.
 * Sem âncora na 17.46.1 (fica só na 17.44.0):
 *  - Paywall ao rolar a aba Likes (`GoldHomeRecsContentKt$MonitorPaywallScrollListener`): classe removida.
 */
private object ProfileGoldBannerFingerprint : Fingerprint(
    definingClass = "Lgi30;",
    name = "g",
    returnType = "V",
    parameters = listOf(
        "Ltq2;",
        "Lkotlin/jvm/functions/Function1;",
        "Lxll;",
        "Lm76;",
        "I",
    ),
)

private object SettingsTierCardsFingerprint : Fingerprint(
    definingClass = "Lcom/tinder/feature/revenuesettingspurchase/internal/RevenueSettingsPurchaseView;",
    name = "a",
    returnType = "V",
    parameters = listOf("Lq5v;"),
)

private object DiscoveryPrefsBannerFingerprint : Fingerprint(
    definingClass = "Ll830;",
    name = "d",
    returnType = "V",
    parameters = listOf(
        "I",
        "Lm76;",
        "Lxll;",
        "Lkotlin/jvm/functions/Function0;",
    ),
)

private object LikesUpsellCtaFingerprint : Fingerprint(
    definingClass = "Lng30;",
    name = "b",
    returnType = "V",
    parameters = listOf(
        "Lz4c;",
        "Lkotlin/jvm/functions/Function0;",
        "Lxll;",
        "Lm76;",
        "I",
    ),
)

@Suppress("unused")
val tinderRemovePlanBannersPatch = bytecodePatch(
    name = "Tinder Remove Plan Banners",
    description = "Removes the Gold/Platinum/Plus self-promotion banners and cards (profile, settings, discovery preferences), " +
        "the See All Likes button and the Gold paywall that opens when you scroll to the end of the Likes tab.",
    default = true,
) {
    compatibleWith(TinderCompatibility.TINDER_BOTH)
    dependsOn(spoofSignaturePatch)
    extendWith("extensions/extension.mpe")

    execute {
        fun containsString(method: Method, needle: String): Boolean =
            method.implementation?.instructions?.any { insn ->
                ((insn as? ReferenceInstruction)?.reference as? StringReference)?.string == needle
            } == true

        // --- Superfície 1: banner do perfil -----------------------------------
        val profileHits = mutableListOf<Pair<String, String>>()
        classDefForEach { cls ->
            if (cls.type.startsWith("Lapp/morphe/extension/")) return@classDefForEach
            cls.methods.forEach { m ->
                if (AccessFlags.STATIC.isSet(m.accessFlags) && m.returnType == "V" &&
                    containsString(m, "controlla_banner") && containsString(m, "controlla_tier_banner")
                ) {
                    profileHits += cls.type to m.name
                }
            }
        }
        if (profileHits.size == 1) {
            val (clsType, methodName) = profileHits.single()
            mutableClassDefBy(clsType).methods
                .first { it.name == methodName && it.returnType == "V" }
                .addInstructions(0, "return-void")
        } else {
            val legacy = ProfileGoldBannerFingerprint.methodOrNull
                ?: throw PatchException(
                    "Tinder Remove Plan Banners: banner do perfil não encontrado (dinâmico=${profileHits.size})"
                )
            legacy.addInstructions(0, "return-void")
        }

        // --- Superfície 4: CTA de upsell da aba Curtidas ----------------------
        val fastMatchTagsType = "Lcom/tinder/feature/fastmatch/internal/datamodels/FastMatchTestTags;"
        val likesHits = mutableListOf<Pair<String, String>>()
        classDefForEach { cls ->
            if (cls.type == fastMatchTagsType || cls.type.startsWith("Lapp/morphe/extension/")) return@classDefForEach
            cls.methods.forEach { m ->
                if (AccessFlags.STATIC.isSet(m.accessFlags) && m.name != "<clinit>" &&
                    m.parameterTypes.isNotEmpty() && m.returnType == "V" &&
                    m.implementation?.instructions?.any { insn ->
                        val ref = (insn as? ReferenceInstruction)?.reference as? FieldReference
                        ref?.definingClass == fastMatchTagsType && ref.name == "UPSELL_CTA_BUTTON"
                    } == true
                ) {
                    likesHits += cls.type to m.name
                }
            }
        }
        if (likesHits.size == 1) {
            val (clsType, methodName) = likesHits.single()
            mutableClassDefBy(clsType).methods
                .first { it.name == methodName && it.returnType == "V" }
                .addInstructions(0, "return-void")
        } else {
            val legacy = LikesUpsellCtaFingerprint.methodOrNull
                ?: throw PatchException(
                    "Tinder Remove Plan Banners: CTA de Curtidas não encontrado (dinâmico=${likesHits.size})"
                )
            legacy.addInstructions(0, "return-void")
        }

        // --- Superfície 2: cards de plano em Configurações --------------------
        // Descoberta do estado pelo binder da RevenueSettingsPurchaseView; os 3
        // primeiros campos Z do estado são as visibilidades Platinum/Gold/Plus.
        val revViewDef = classDefByOrNull(
            "Lcom/tinder/feature/revenuesettingspurchase/internal/RevenueSettingsPurchaseView;"
        )
        var settingsDone = false
        if (revViewDef != null) {
            val binders = revViewDef.methods.filter { m ->
                !AccessFlags.STATIC.isSet(m.accessFlags) &&
                    m.name != "<init>" && !m.name.startsWith("on") && !m.name.startsWith("dispatch") &&
                    m.returnType == "V" && m.parameterTypes.size == 1 &&
                    !m.parameterTypes[0].toString().startsWith("Landroid/") &&
                    !m.parameterTypes[0].toString().startsWith("Lkotlin/") &&
                    m.implementation != null
            }
            if (binders.size == 1) {
                val stateType = binders.single().parameterTypes[0].toString()
                val stateClass = classDefByOrNull(stateType)
                val fields = stateClass?.instanceFields?.toList().orEmpty()
                if (fields.size >= 3 && fields.take(3).all { it.type == "Z" }) {
                    val cardFlags = fields.take(3).map { it.name }.toSet()
                    var replaced = 0
                    classDefForEach { cls ->
                        if (cls.type == stateType) return@classDefForEach
                        cls.methods.forEach { m ->
                            val impl = m.implementation ?: return@forEach
                            val insns = impl.instructions.toList()
                            // Só torna a classe mutável se houver hit de verdade neste método.
                            val hits = insns.indices.filter { index ->
                                val insn = insns[index]
                                val ref = (insn as? ReferenceInstruction)?.reference as? FieldReference
                                insn.opcode == Opcode.IGET_BOOLEAN && ref != null &&
                                    ref.definingClass == stateType && ref.name in cardFlags
                            }
                            if (hits.isEmpty()) return@forEach
                            val mutableMethod = mutableClassDefBy(cls.type).methods
                                .first { it.name == m.name && it.parameterTypes == m.parameterTypes && it.returnType == m.returnType }
                            hits.forEach { index ->
                                val reg = (insns[index] as OneRegisterInstruction).registerA
                                check(reg <= 15) { "Tinder Remove Plan Banners: registrador v$reg fora de const/4" }
                                mutableMethod.replaceInstruction(index, "const/4 v$reg, 0x0")
                                replaced++
                            }
                        }
                    }
                    check(replaced >= 1) {
                        "Tinder Remove Plan Banners: nenhuma leitura dos cards (estado $stateType) encontrada"
                    }
                    settingsDone = true
                }
            }
        }
        if (!settingsDone) {
            // Fallback 17.44.0: cópia do estado com a/b/c=false (construtor de 7 args)
            val legacy = SettingsTierCardsFingerprint.methodOrNull
                ?: throw PatchException("Tinder Remove Plan Banners: binder de Configurações não encontrado")
            legacy.addInstructions(
                0,
                """
                    new-instance v0, Lq5v;
                    const/4 v1, 0x0
                    const/4 v2, 0x0
                    const/4 v3, 0x0
                    iget-object v4, p1, Lq5v;->d:Lfh30;
                    iget-object v5, p1, Lq5v;->e:Leh30;
                    iget-boolean v6, p1, Lq5v;->f:Z
                    iget-boolean v7, p1, Lq5v;->g:Z
                    invoke-direct/range {v0 .. v7}, Lq5v;-><init>(ZZZLfh30;Leh30;ZZ)V
                    move-object p1, v0
                """.trimIndent(),
            )
        }

        // --- Superfície 3: banner de discovery prefs --------------------------
        // 17.46.1: fragmento que infla fragment_premium_discovery_preferences
        // (Settings embute esse fragmento; o banner é o ComposeView
        // compose_preferences_banner dentro do layout). Hook no onViewCreated
        // chama o helper da extensão, que o coloca em GONE com retries.
        var discoveryDone = false
        try {
            val discLayoutId = resourceId(
                ResourceType.LAYOUT, "fragment_premium_discovery_preferences"
            ).toInt()
            val discHits = findMethodsWithLiterals(discLayoutId) { _, m -> m.name == "onCreateView" }
            if (discHits.size == 1) {
                val fragCls = mutableClassDefBy(discHits.single().classDef.type)
                val onViewCreated = fragCls.methods.firstOrNull { m ->
                    m.name == "onViewCreated" && m.returnType == "V" &&
                        m.parameterTypes.map(CharSequence::toString) ==
                        listOf("Landroid/view/View;", "Landroid/os/Bundle;") &&
                        m.implementation != null
                }
                if (onViewCreated != null) {
                    onViewCreated.addInstructions(
                        0,
                        "invoke-static/range { p0 .. p0 }, " +
                            "Lapp/morphe/extension/tinder/patches/TinderPlanBanners;" +
                            "->hideDiscoveryPrefsBanner(Ljava/lang/Object;)V",
                    )
                    discoveryDone = true
                }
            }
        } catch (_: Exception) {
            // Sem layout/fragmento nesta versão: cai para o legado abaixo.
        }
        if (!discoveryDone) {
            DiscoveryPrefsBannerFingerprint.methodOrNull?.addInstructions(0, "return-void")
        }

        // --- Superfície 5: banner Gold de My Preferences (premium discovery prefs) ---
        // 17.46.1: duas funções Compose estáticas V de 4 parâmetros emitem o banner — a
        // do título/subtítulo usa o literal de R.string.premium_preferences_subtitle; a do
        // card clicável (textos, avatares e botão Unlock) usa os literais de
        // get_better_matches_preferences + set_premium_preferences (no DEX os ids de
        // recurso entram como const, não como referência de campo). Corte com return-void
        // antes do startRestartGroup: o grupo nunca abre e nada é emitido.
        val subtitleId = resourceId(ResourceType.STRING, "premium_preferences_subtitle").toInt()
        val betterId = resourceId(ResourceType.STRING, "get_better_matches_preferences").toInt()
        val setPrefsId = resourceId(ResourceType.STRING, "set_premium_preferences").toInt()
        fun isPrefsBannerShape(m: Method): Boolean =
            AccessFlags.STATIC.isSet(m.accessFlags) && m.returnType == "V" &&
                m.parameterTypes.size == 4 && m.implementation != null
        val headerHits = findMethodsWithLiterals(subtitleId) { _, m -> isPrefsBannerShape(m) }
        val cardHits = findMethodsWithLiterals(betterId, setPrefsId) { _, m ->
            isPrefsBannerShape(m)
        }
        (headerHits + cardHits).distinctBy { "${it.classDef.type}->${it.method.name}" }
            .forEach { hit -> mutable(hit).addInstructions(0, "return-void") }
        classDefByOrNull(
            "Lcom/tinder/feature/fastmatch/internal/composables/" +
                "GoldHomeRecsContentKt\$MonitorPaywallScrollListener\$2\$1;"
        )?.let { listener ->
            mutableClassDefBy(listener.type).methods
                .firstOrNull { it.name == "invokeSuspend" }
                ?.addInstructions(
                    0,
                    """
                        sget-object p0, Lkotlin/Unit;->a:Lkotlin/Unit;
                        return-object p0
                    """.trimIndent(),
                )
        }
    }
}