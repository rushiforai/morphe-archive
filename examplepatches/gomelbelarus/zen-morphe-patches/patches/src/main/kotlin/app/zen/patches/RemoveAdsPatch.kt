package app.zen.patches

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.mutableClassDefByOrNull
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.returnEarly
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

private val YANDEX_AD_LOADERS = listOf(
    "Lcom/yandex/mobile/ads/nativeads/NativeAdLoader;",
    "Lcom/yandex/mobile/ads/nativeads/SliderAdLoader;",
    "Lcom/yandex/mobile/ads/interstitial/InterstitialAdLoader;",
    "Lcom/yandex/mobile/ads/instream/InstreamAdLoader;",
    "Lcom/yandex/mobile/ads/banner/BannerAdView;",
    "Lcom/yandex/mobile/ads/rewarded/RewardedAdLoader;",
    "Lcom/yandex/mobile/ads/appopenad/AppOpenAdLoader;",
)

@Suppress("unused")
val removeAdsPatch = patch(
    name = "Remove ads",
    description = "Убирает рекламу: карточки в ленте и статьях, баннеры, межстраничную " +
        "и видеорекламу (pre/mid-roll), а также рекламу Яндекса (РСЯ, ADFOX) на веб-страницах внутри " +
        "приложения (m.dzen.ru во встроенном браузере, вкладка «Главное»). Запросы к рекламным сетям " +
        "не отправляются.",
    default = true,
) {
    compatibleWith(ZEN_COMPATIBILITY)

    execute {
        // 1. AdsInteractorImpl получает пустую карту провайдеров (Yandex Direct, myTarget, ...).
        //    Все его методы уже умеют корректно обрабатывать «провайдер не поддерживается»:
        //    карточки/слоты в статьях, interstitial и прочее просто не загружаются.
        AdsInteractorConstructorFingerprint.method.addInstructions(
            0,
            """
                new-instance p1, Ljava/util/HashMap;
                invoke-direct {p1}, Ljava/util/HashMap;-><init>()V
            """,
        )

        // 2. Видео: делегат instream-рекламы = null -> AdsVideoController сразу играет контент.
        AdsDelegateProviderFingerprint.method.returnEarly(null)

        // 3. Старый AdsManager: ничего не кэширует и не отдаёт.
        mutableClassDefByOrNull("Lcom/yandex/zenkit/common/ads/AdsManagerImpl;")?.methods?.forEach { m ->
            when (m.name) {
                "getAdsForPlace" -> m.addInstructions(
                    0,
                    """
                        invoke-static {}, Ljava/util/Collections;->emptyList()Ljava/util/List;
                        move-result-object v0
                        return-object v0
                    """,
                )
                "preCacheIfNeeded" -> m.returnEarly()
            }
        }

        // 4. Старая лента: AdsFilter возвращает Drop для элементов типа "ad".
        AdsFilterFingerprint.method.apply {
            val resultType = returnType
            val dropField = classDefBy(resultType).methods.first { it.name == "<clinit>" }.let { clinit ->
                val list = clinit.implementation!!.instructions.toList()
                val idx = list.indexOfFirst { it.getReference<StringReference>()?.string == "Drop" }
                if (idx < 0) fail("Drop enum constant not found in $resultType")
                list.drop(idx).first { it.opcode == Opcode.SPUT_OBJECT }.getReference<FieldReference>()!!
            }
            val typeField = instructions.first {
                it.opcode == Opcode.IGET_OBJECT && it.getReference<FieldReference>()?.type == "Ljava/lang/String;"
            }.getReference<FieldReference>()!!

            addInstructions(
                0,
                """
                    iget-object v0, p1, ${typeField.smali()}
                    const-string v1, "ad"
                    invoke-virtual {v1, v0}, Ljava/lang/Object;->equals(Ljava/lang/Object;)Z
                    move-result v0
                    if-eqz v0, :keep
                    sget-object v0, ${dropField.smali()}
                    return-object v0
                """,
                ExternalLabel("keep", getInstruction(0)),
            )
        }

        // 5. Новая лента: мапперы рекламных типов карточек (AD_*) не регистрируются,
        //    такие элементы ленты просто пропускаются.
        MapperRegistryPutFingerprint.method.apply {
            val mapField = instructions.first {
                it.opcode == Opcode.IGET_OBJECT && it.getReference<FieldReference>()?.type?.endsWith("Map;") == true
            }.getReference<FieldReference>()!!
            val returnIndex = instructions.indexOfLast { it.opcode == Opcode.RETURN_VOID }

            addInstructions(
                returnIndex,
                """
                    invoke-virtual {p1}, Ljava/lang/Enum;->name()Ljava/lang/String;
                    move-result-object p2
                    const-string v0, "AD_"
                    invoke-virtual {p2, v0}, Ljava/lang/String;->startsWith(Ljava/lang/String;)Z
                    move-result p2
                    if-eqz p2, :skip
                    iget-object v0, p0, ${mapField.smali()}
                    invoke-interface {v0, p1}, Ljava/util/Map;->remove(Ljava/lang/Object;)Ljava/lang/Object;
                """,
                ExternalLabel("skip", getInstruction(returnIndex)),
            )
        }

        // 6. Веб-страницы внутри приложения (m.dzen.ru во встроенном браузере, вкладка «Главное»,
        //    лонгриды, виджеты): запросы к РСЯ, ADFOX, VK Рекламе и т. п. получают пустой ответ.
        val webClients = blockWebViewAds()
        println("INFO: Remove ads: web ad blocking added to $webClients WebViewClient classes")

        // 7. Подстраховка на уровне SDK Яндекс Рекламы: loadAd ничего не делает.
        YANDEX_AD_LOADERS.forEach { type ->
            mutableClassDefByOrNull(type)?.methods
                ?.filter { it.name == "loadAd" && it.returnType == "V" && it.implementation != null }
                ?.forEach { it.returnEarly() }
        }
    }
}
