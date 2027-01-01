// Plus Messenger Morphe patches — автор: Айфона нет
// 4PDA: https://4pda.to/forum/index.php?showuser=1696789 · Telegram: https://t.me/DroidModded

package app.plus.patches.shared

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

// ════════════════════════════════════════════════════════════════════════════════
// Фингерпринты Plus Messenger 13.5.0.0 (build 22908), R8-обфускованная сборка.
// Якоря пересчитаны непосредственно из stock-смали 13.5.0.0.
// Способ модификации обновлён: удаление рекламы теперь через прокси-спонсоры,
// посты в каналах/ботах и anti-TTL (вместо старого getPromoData/sponsored/feed).
// ════════════════════════════════════════════════════════════════════════════════

// ─── Bypass integrity check ─────────────────────────────────────────────────
// Luol.y2(File)Z — проверка подписи APK (SHA-256 сертификата, «APK has more than one signature»).
internal object ApkSignatureVerificationFingerprint : Fingerprint(
    definingClass = "Luol;",
    name = "y2",
    returnType = "Z",
    parameters = listOf("Ljava/io/File;"),
    filters = listOf(
        string("SHA-256"),
        string("APK has more than one signature."),
    ),
)

// Lar7.K1 — SafetyNet: JSONObject.optBoolean("basicIntegrity"/"ctsProfileMatch").
internal object SafetyNetCheckFingerprint : Fingerprint(
    definingClass = "Lar7;",
    name = "K1",
    returnType = "V",
    parameters = listOf(
        "Ljava/lang/String;",
        "Llxe;",
        "Landroid/os/Bundle;",
        "Z",
        "Lsmb;",
    ),
    filters = listOf(
        string("basicIntegrity"),
        string("ctsProfileMatch"),
        methodCall(
            definingClass = "Lorg/json/JSONObject;",
            name = "optBoolean",
            returnType = "Z",
        ),
    ),
)

// ─── Remove ads (новый способ: прокси-спонсоры + посты в каналах + anti-TTL) ──
// Lxp8.X(Z)V — загрузка прокси-спонсоров (строки «proxy_ip» + «nextPromoInfoCheckTime»).
// Переписывается в return-void — прокси-спонсоры никогда не загружаются.
internal object ProxySponsorsFingerprint : Fingerprint(
    definingClass = "Lxp8;",
    name = "X",
    returnType = "V",
    parameters = listOf("Z"),
    filters = listOf(
        string("proxy_ip"),
        string("nextPromoInfoCheckTime"),
    ),
)

// Lol8.run(TLObject, TL_error)V — обработчик ответа, в котором читается
// Lp5f;->messages и проверяется isEmpty. Рекламенные посты в каналах/ботах:
// move-result после isEmpty переписывается/переопределяется в const/16 0x1 —
// список всегда «не пуст», рекламные посты игнорируются.
internal object ChannelBotAdPostsFingerprint : Fingerprint(
    definingClass = "Lol8;",
    name = "run",
    returnType = "V",
    parameters = listOf(
        "Lorg/telegram/tgnet/TLObject;",
        "Lorg/telegram/tgnet/TLRPC\$TL_error;",
    ),
    filters = listOf(
        fieldAccess(
            definingClass = "Lp5f;",
            name = "messages",
            type = "Ljava/util/ArrayList;",
        ),
        methodCall(
            definingClass = "Ljava/util/ArrayList;",
            name = "isEmpty",
            returnType = "Z",
        ),
    ),
)

// Lxp8.a4(JIJ)V — отправка отчёта об удалении TTL-медиа. После posting zc4.b
// убирается условие отправки отчёта (fjf/Litf), остаётся return-void.
internal object AntiTtlReportFingerprint : Fingerprint(
    definingClass = "Lxp8;",
    name = "a4",
    returnType = "V",
    parameters = listOf("J", "I", "J"),
    filters = listOf(
        methodCall(
            definingClass = "Lzc4;",
            name = "b",
            parameters = listOf("Ljava/lang/Runnable;"),
            returnType = "V",
        ),
    ),
)

// Lgh8.C4()Z — anti-TTL проверка TTL-сообщений.
// В новой версии мода метод полностью переписан в
// iget-object v0, p0, Lgh8;->k:...; const/4 v0, 0x0; return v0 —
// анти-TTL подавлен: C4 всегда возвращает false.
internal object AntiTtlC4Fingerprint : Fingerprint(
    definingClass = "Lgh8;",
    name = "C4",
    returnType = "Z",
    filters = listOf(
        fieldAccess(
            definingClass = "Lgh8;",
            name = "k",
            type = "Lorg/telegram/tgnet/TLRPC\$Message;",
        ),
    ),
)

// ─── Bypass integrity check: cert hash ───────────────────────────────────────
// ConnectionsManager.<init> вычисляет SHA-256 хэш сертификата через
// Utilities.g([B)String (hex-энкодер). Результат используется как fingerprint
// сертификата при входе в аккаунт.
internal object ConnectionsManagerCertHashFingerprint : Fingerprint(
    definingClass = "Lorg/telegram/tgnet/ConnectionsManager;",
    name = "<init>",
    returnType = "V",
    parameters = listOf("I"),
    filters = listOf(
        methodCall(
            definingClass = "Lorg/telegram/messenger/Utilities;",
            name = "g",
            parameters = listOf("[B"),
            returnType = "Ljava/lang/String;",
        ),
    ),
)

// ─── Разрешение скроншотов и записи экрана ─────────────────────────────────
// ЧАСТЬ 1: методы с вызовами Window.addFlags/setFlags (FLAG_SECURE 0x2000).
internal object WindowSecureFlagFingerprint : Fingerprint(
    custom = { method, _ ->
        method.implementation?.instructions?.any { instr ->
            instr.opcode == Opcode.INVOKE_VIRTUAL &&
                (instr as? ReferenceInstruction)?.reference is MethodReference &&
                (instr.reference as MethodReference).let { ref ->
                    ref.definingClass == "Landroid/view/Window;" &&
                        (ref.name == "addFlags" || ref.name == "setFlags")
                }
        } == true
    },
)

// ЧАСТЬ 4: центральный переключатель z9d.b(Z)V — setSecure на SurfaceView
// и hi7 + управление FLAG_SECURE через Window.addFlags/clearFlags и
// LayoutParams.flags. В stock-смали 13.5.0.0 метод b(Z)V @3448.
internal object CadSecureSwitchFingerprint : Fingerprint(
    definingClass = "Lz9d;",
    name = "b",
    returnType = "V",
    parameters = listOf("Z"),
    filters = listOf(
        methodCall(
            definingClass = "Landroid/view/SurfaceView;",
            name = "setSecure",
            parameters = listOf("Z"),
            returnType = "V",
        ),
        methodCall(
            definingClass = "Lhi7;",
            name = "setSecure",
            parameters = listOf("Z"),
            returnType = "V",
        ),
    ),
)

// ЧАСТЬ 2: iput в LayoutParams.flags после const vX, -0x7ffe...ef8.
internal object LayoutParamsFlagsFingerprint : Fingerprint(
    filters = listOf(
        fieldAccess(
            definingClass = "Landroid/view/WindowManager\$LayoutParams;",
            name = "flags",
            type = "I",
            opcode = Opcode.IPUT,
        ),
    ),
)

// ЧАСТЬ 3: or-int/lit16 vX, vY, 0x2000 → or-int/lit16 vX, vY, 0x0.
internal object OrIntLit16SecureFlagFingerprint : Fingerprint(
    custom = { method, _ ->
        method.implementation?.instructions?.any {
            it.opcode == Opcode.OR_INT_LIT16 &&
                (it as? com.android.tools.smali.dexlib2.iface.instruction.formats.Instruction31i)?.narrowLiteral == 0x2000
        } == true
    },
)

// ─── Удаление видеорекламы ───────────────────────────────────────────────
// Вызовы VideoAds.load()V и VideoAds.show()V → замена на nop.
// (showPremium в 13.5.0.0 не трогается — способ модификации изменился.)
internal object VideoAdsCallFingerprint : Fingerprint(
    filters = listOf(
        methodCall(
            definingClass = "Lorg/telegram/messenger/video/VideoAds;",
            name = "load",
            parameters = emptyList(),
            returnType = "V",
        ),
        methodCall(
            definingClass = "Lorg/telegram/messenger/video/VideoAds;",
            name = "show",
            parameters = emptyList(),
            returnType = "V",
        ),
    ),
)
