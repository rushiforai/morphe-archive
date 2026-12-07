package app.zen.patches

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableField.Companion.toMutable
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.immutable.ImmutableField
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter

private const val WEB_VIEW_CLIENT = "Landroid/webkit/WebViewClient;"
private const val WEB_VIEW = "Landroid/webkit/WebView;"
private const val WEB_REQUEST = "Landroid/webkit/WebResourceRequest;"
private const val WEB_RESPONSE = "Landroid/webkit/WebResourceResponse;"
private const val STRING = "Ljava/lang/String;"

private const val BLOCK_HELPER = "zenBlockAd"
private const val HIDE_HELPER = "zenHideAds"
private const val PATTERN_FIELD = "zenAdPattern"

/**
 * Адреса рекламы и рекламной статистики, которые грузят веб-страницы Дзена и Яндекса
 * (m.dzen.ru во встроенном браузере, вкладки-веб-страницы, статьи-лонгриды, встраиваемые виджеты):
 * Рекламная сеть Яндекса (yandex.ru/ads/system/context.js, an.yandex.ru, yabs), ADFOX
 * (в т. ч. полноэкранный adfox_fullscreen), VK Реклама / myTarget, Яндекс Метрика и прочие сети.
 * Совпадение — с начала URL (Matcher.lookingAt), без учёта регистра.
 * Точка записана как [.], чтобы в строке не было обратных слэшей (строка вставляется в smali как есть).
 */
private val AD_URL_REGEX = listOf(
    // Рекламные хосты (и любые их поддомены).
    "^https?://(?:[^/?#]*[.])?(?:" + listOf(
        "an[.]yandex[.](?:ru|by|kz|uz|com|net)",
        "yabs[.]yandex[.](?:ru|by|kz|uz|com|net)",
        "bs[.]yandex[.](?:ru|by|kz|uz|com|net)",
        "adsdk[.]yandex[.](?:ru|net)",
        "adfstat[.]yandex[.](?:ru|net)",
        "mc[.]yandex[.](?:ru|by|kz|uz|com|net)",
        "mc[.]admetrica[.]ru",
        "yandexadexchange[.]net",
        "adfox[.](?:ru|yandex[.]ru)",
        "ads[.]vk[.]com",
        "ad[.]mail[.]ru",
        "r3[.]mail[.]ru",
        "rs[.]mail[.]ru",
        "top-fwz1[.]mail[.]ru",
        "mytopf[.]com",
        "adriver[.]ru",
        "betweendigital[.]com",
        "otm-r[.]com",
        "buzzoola[.]com",
        "relap[.]io",
        "doubleclick[.]net",
        "googlesyndication[.]com",
        "googleadservices[.]com",
        "criteo[.](?:com|net)",
        // Из CSP m.dzen.ru: туннели антиадблока РСЯ, сети верификации и прочие рекламные домены.
        "tun[.]si[.]dzen[.]ru",
        "tunneler-si[.]dzen[.]ru",
        "awaps[.]yandex[.](?:ru|net)",
        "amc[.]yandex[.]ru",
        "webvisor[.](?:com|org)",
        "ymetrica1[.]com",
        "mradx[.]net",
        "adsafeprotected[.]com",
        "moatads[.]com",
        "doubleverify[.]com",
        "adlooxtracking[.](?:com|ru)",
        "serving-sys[.](?:com|ru)",
        "admon[.]pro",
        "telecid[.]ru",
        "adplay[.]ru",
        "adhigh[.]net",
        "adserv[.]ai",
        "bumlam[.]com",
        "aidata[.]io",
        "ad-score[.]com",
        "sape[.]ru",
        "adjust[.]com",
    ).joinToString("|") + ")(?:[:/?#]|$)",
    // Скрипт и фреймы РСЯ на основном домене Яндекса: yandex.ru/ads/system/context.js, yandex.ru/an/...
    "^https?://(?:www[.])?yandex[.](?:ru|by|kz|uz|com|net)/(?:ads|an|adfox)/",
    // Рекламный код на CDN Яндекса.
    "^https?://yastatic[.]net/(?:pcode|pcode-native|partner-code|partner-code-bundles|safeframe|safeframe-bundles|awaps-ad-sdk-js)",
).joinToString("|")

/**
 * CSS для страниц Дзена: прячет рекламные карточки ленты (card-rtb, «Карточка рекламы»), их серые
 * заглушки-скелетоны, контейнеры ADFOX и полноэкранной рекламы. Без кавычек (значения — идентификаторы).
 */
private const val AD_CSS =
    "#card-rtb,[data-testid=card-rtb],[data-testid=card-rtb-ad],[data-ad-type]," +
        "[class*=card-rtb__],[class*=feed-one-column-ad],[class*=zenad-],[class*=adfox]," +
        "[id^=adfox_],[id*=adfox-],[class*=fullscreen-ad],[class*=FullscreenAd],[class*=ad-fullscreen]" +
        "{display:none!important}"

/** JS: один раз добавляет на страницу элемент style с AD_CSS. Без двойных кавычек и обратных слэшей. */
private const val HIDE_JS =
    "(function(){try{if(document.getElementById('zen-noads'))return;" +
        "var s=document.createElement('style');s.id='zen-noads';s.textContent='$AD_CSS';" +
        "(document.head||document.documentElement).appendChild(s);}catch(e){}})()"

/**
 * Блокирует рекламу на веб-страницах внутри приложения. Во всех наследниках android.webkit.WebViewClient:
 *  - shouldInterceptRequest(WebView, WebResourceRequest): запрос к рекламному адресу получает пустой
 *    ответ, поэтому скрипт РСЯ/ADFOX не загружается и рекламный блок не появляется;
 *  - onPageCommitVisible / onPageFinished: на страницу добавляется CSS, скрывающий рекламные
 *    карточки и их серые заглушки.
 * Вспомогательные статические методы и кэш Pattern добавляются в ZenWebViewClient.
 *
 * @return число изменённых методов.
 */
internal fun blockWebViewAds(): Int {
    // 1. Все классы приложения, унаследованные (напрямую или через цепочку) от WebViewClient.
    val superOf = HashMap<String, String?>()
    val sourceOf = HashMap<String, String?>()
    classDefForEach { classDef ->
        superOf[classDef.type] = classDef.superclass
        sourceOf[classDef.type] = classDef.sourceFile
    }

    fun isWebViewClient(type: String): Boolean {
        var current: String? = type
        var depth = 0
        while (current != null && depth++ < 32) {
            val parent = superOf[current] ?: return false
            if (parent == WEB_VIEW_CLIENT) return true
            current = parent
        }
        return false
    }

    val clients = superOf.keys.filter(::isWebViewClient).sorted()
    if (clients.isEmpty()) fail("No WebViewClient subclasses found")

    // 2. Класс-хозяин вспомогательных методов: ZenWebViewClient (публичный, напрямую от WebViewClient).
    val hostType = clients.firstOrNull { sourceOf[it] == "ZenWebViewClient.kt" }
        ?: fail("ZenWebViewClient not found")
    val classes = HashMap<String, MutableClass>()
    fun mutable(type: String) = classes.getOrPut(type) { mutableClassDefBy(type) }
    val host = mutable(hostType)
    if (!AccessFlags.PUBLIC.isSet(host.accessFlags)) fail("ZenWebViewClient is not public")
    if (AD_URL_REGEX.any { it == '\\' || it == '"' }) fail("Ad URL regex must not contain backslashes or quotes")
    if (HIDE_JS.any { it == '\\' || it == '"' }) fail("Hide JS must not contain backslashes or double quotes")

    host.fields.add(
        ImmutableField(
            hostType,
            PATTERN_FIELD,
            "Ljava/util/regex/Pattern;",
            AccessFlags.PUBLIC.value or AccessFlags.STATIC.value or AccessFlags.VOLATILE.value,
            null,
            null,
            null,
        ).toMutable(),
    )

    // zenBlockAd(request): пустой ответ для рекламного адреса, иначе null.
    host.methods.add(
        staticMethod(hostType, BLOCK_HELPER, listOf(WEB_REQUEST), WEB_RESPONSE, registers = 5).apply {
            addInstructions(
                0,
                """
                    const/4 v3, 0x0
                    if-eqz p0, :pass
                    invoke-interface {p0}, $WEB_REQUEST->getUrl()Landroid/net/Uri;
                    move-result-object v0
                    if-eqz v0, :pass
                    invoke-virtual {v0}, Landroid/net/Uri;->toString()$STRING
                    move-result-object v0
                    if-eqz v0, :pass
                    sget-object v1, $hostType->$PATTERN_FIELD:Ljava/util/regex/Pattern;
                    if-nez v1, :compiled
                    const-string v1, "$AD_URL_REGEX"
                    const/4 v2, 0x2
                    invoke-static {v1, v2}, Ljava/util/regex/Pattern;->compile(${STRING}I)Ljava/util/regex/Pattern;
                    move-result-object v1
                    sput-object v1, $hostType->$PATTERN_FIELD:Ljava/util/regex/Pattern;
                    :compiled
                    invoke-virtual {v1, v0}, Ljava/util/regex/Pattern;->matcher(Ljava/lang/CharSequence;)Ljava/util/regex/Matcher;
                    move-result-object v0
                    invoke-virtual {v0}, Ljava/util/regex/Matcher;->lookingAt()Z
                    move-result v0
                    if-eqz v0, :pass
                    const/4 v0, 0x0
                    new-array v0, v0, [B
                    new-instance v2, Ljava/io/ByteArrayInputStream;
                    invoke-direct {v2, v0}, Ljava/io/ByteArrayInputStream;-><init>([B)V
                    const-string v0, "text/plain"
                    const-string v1, "utf-8"
                    new-instance v3, $WEB_RESPONSE
                    invoke-direct {v3, v0, v1, v2}, $WEB_RESPONSE-><init>($STRING${STRING}Ljava/io/InputStream;)V
                    :pass
                    return-object v3
                """,
            )
        },
    )

    // zenHideAds(webView): добавляет на страницу CSS, скрывающий рекламные блоки.
    // Вызывается из onPageCommitVisible/onPageFinished, т. е. в UI-потоке, как требует evaluateJavascript.
    host.methods.add(
        staticMethod(hostType, HIDE_HELPER, listOf(WEB_VIEW), "V", registers = 3).apply {
            addInstructions(
                0,
                """
                    if-eqz p0, :done
                    const-string v0, "$HIDE_JS"
                    const/4 v1, 0x0
                    invoke-virtual {p0, v0, v1}, $WEB_VIEW->evaluateJavascript(${STRING}Landroid/webkit/ValueCallback;)V
                    :done
                    return-void
                """,
            )
        },
    )

    // 3. Перехват запросов. Форма /range: в больших методах p2 может быть регистром > v15.
    val blockCall = "invoke-static/range {p2 .. p2}, $hostType->$BLOCK_HELPER($WEB_REQUEST)$WEB_RESPONSE"
    var patched = hookClients(
        clients, superOf, ::mutable,
        name = "shouldInterceptRequest", params = listOf(WEB_VIEW, WEB_REQUEST), returnType = WEB_RESPONSE,
        prepend = """
            $blockCall
            move-result-object v0
            if-eqz v0, :zen_pass
            return-object v0
        """,
        prependNeedsLocal = true,
        override = """
            $blockCall
            move-result-object v0
            if-nez v0, :done
            invoke-super {p0, p1, p2}, $WEB_VIEW_CLIENT->shouldInterceptRequest($WEB_VIEW$WEB_REQUEST)$WEB_RESPONSE
            move-result-object v0
            :done
            return-object v0
        """,
        overrideRegisters = 4,
    )

    // 4. CSS после загрузки страницы (и как только она стала видимой).
    val hideCall = "invoke-static/range {p1 .. p1}, $hostType->$HIDE_HELPER($WEB_VIEW)V"
    listOf("onPageCommitVisible", "onPageFinished").forEach { name ->
        patched += hookClients(
            clients, superOf, ::mutable,
            name = name, params = listOf(WEB_VIEW, STRING), returnType = "V",
            prepend = hideCall,
            prependNeedsLocal = false,
            override = """
                $hideCall
                invoke-super {p0, p1, p2}, $WEB_VIEW_CLIENT->$name($WEB_VIEW$STRING)V
                return-void
            """,
            overrideRegisters = 3,
        )
    }
    return patched
}

/**
 * В каждом наследнике WebViewClient: если метод объявлен с телом — вставляет [prepend] в начало
 * (метка :zen_pass указывает на исходную первую инструкцию); если это прямой наследник без своего
 * метода — добавляет переопределение [override]. Непрямые наследники без своего метода наследуют
 * поведение родителя.
 */
private fun hookClients(
    clients: List<String>,
    superOf: Map<String, String?>,
    mutable: (String) -> MutableClass,
    name: String,
    params: List<String>,
    returnType: String,
    prepend: String,
    prependNeedsLocal: Boolean,
    override: String,
    overrideRegisters: Int,
): Int {
    fun Method.matches() = this.name == name && this.returnType == returnType &&
        parameterTypes.map { it.toString() } == params && !AccessFlags.STATIC.isSet(accessFlags)

    var count = 0
    clients.forEach { type ->
        val clazz = mutable(type)
        val declared = clazz.methods.firstOrNull { it.matches() }
        when {
            declared != null && declared.implementation != null -> {
                val impl = declared.implementation!!
                val paramRegs = 1 + params.size
                if (prependNeedsLocal && impl.registerCount - paramRegs < 1) {
                    println("WARNING: Remove ads: no free register in $type.$name, skipped")
                    return@forEach
                }
                if (":zen_pass" in prepend) {
                    declared.addInstructions(0, prepend, ExternalLabel("zen_pass", declared.getInstruction(0)))
                } else {
                    declared.addInstructions(0, prepend)
                }
                count++
            }
            declared == null && superOf[type] == WEB_VIEW_CLIENT -> {
                clazz.methods.add(
                    ImmutableMethod(
                        type,
                        name,
                        params.map { ImmutableMethodParameter(it, null, null) },
                        returnType,
                        AccessFlags.PUBLIC.value,
                        null,
                        null,
                        MutableMethodImplementation(overrideRegisters),
                    ).toMutable().apply { addInstructions(0, override) },
                )
                count++
            }
        }
    }
    return count
}

private fun staticMethod(
    definingClass: String,
    name: String,
    params: List<String>,
    returnType: String,
    registers: Int,
) = ImmutableMethod(
    definingClass,
    name,
    params.map { ImmutableMethodParameter(it, null, null) },
    returnType,
    AccessFlags.PUBLIC.value or AccessFlags.STATIC.value,
    null,
    null,
    MutableMethodImplementation(registers),
).toMutable()
