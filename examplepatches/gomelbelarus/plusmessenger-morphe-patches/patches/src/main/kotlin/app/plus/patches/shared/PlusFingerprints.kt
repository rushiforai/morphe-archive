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
// Фингерпринты Plus Messenger 13.4.6.2, R8-обфускованная сборка.
// 13.4.6.2 — полная R8-переобфусковка: имена классов полностью переshuffled.
// Все anchor-классы пересчитаны непосредственно из stock-смали 13.4.6.2.
// ════════════════════════════════════════════════════════════════════════════════

// ─── Bypass integrity check ─────────────────────────────────────────────────
// Lzjd.a(File)Z — проверка подписи APK (SHA-256 сертификата, «APK has more than one signature»).
internal object ApkSignatureVerificationFingerprint : Fingerprint(
    definingClass = "Lzjd;",
    name = "a",
    returnType = "Z",
    parameters = listOf("Ljava/io/File;"),
    filters = listOf(
        string("SHA-256"),
        string("APK has more than one signature."),
    ),
)

// Lzo7.u1 — SafetyNet: JSONObject.optBoolean("basicIntegrity"/"ctsProfileMatch").
// В 13.4.6.2 signature метода расширился: u1(String, auth_SentCode, Bundle, Z, tmb)V.
internal object SafetyNetCheckFingerprint : Fingerprint(
    definingClass = "Lzo7;",
    name = "u1",
    returnType = "V",
    parameters = listOf(
        "Ljava/lang/String;",
        "Lorg/telegram/tgnet/TLRPC\$auth_SentCode;",
        "Landroid/os/Bundle;",
        "Z",
        "Ltmb;",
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

// ─── Remove ads ───────────────────────────────────────────────────────────
// Lxo8.h3()Z — isSponsoredDisabled (читает UserFull.sponsored_enabled).
internal object IsSponsoredDisabledFingerprint : Fingerprint(
    definingClass = "Lxo8;",
    name = "h3",
    returnType = "Z",
    filters = listOf(
        fieldAccess(
            definingClass = "Lorg/telegram/tgnet/TLRPC\$UserFull;",
            name = "sponsored_enabled",
            type = "Z",
        ),
    ),
)

// Lxo8.i2(J)Luo8; — getSponsoredMessages (создает TL_messages_getSponsoredMessages).
internal object GetSponsoredMessagesFingerprint : Fingerprint(
    definingClass = "Lxo8;",
    name = "i2",
    returnType = "Luo8;",
    parameters = listOf("J"),
    filters = listOf(
        methodCall(
            definingClass = "Lorg/telegram/tgnet/TLRPC\$TL_messages_getSponsoredMessages;",
            name = "<init>",
            returnType = "V",
        ),
    ),
)

// Lxo8.X(Z)V — загрузка «промо» (TL_help_getPromoData).
internal object GetPromoDataFingerprint : Fingerprint(
    definingClass = "Lxo8;",
    name = "X",
    returnType = "V",
    parameters = listOf("Z"),
    filters = listOf(
        methodCall(
            definingClass = "Lorg/telegram/tgnet/TLRPC\$TL_help_getPromoData;",
            name = "<init>",
            returnType = "V",
        ),
    ),
)

// Lik8.run(TLObject, TL_error)V — обработчик ответа TL_messages_sponsoredMessages.
// В stock-коде проверка messages.isEmpty() решает, показывать ли спонсорованные
// сообщения (рекламные посты); ручная правка заменяет её на const/4 0x1 —
// список всегда «пуст», реклама игнорируется.
internal object SponsoredMessagesResponseFingerprint : Fingerprint(
    definingClass = "Lik8;",
    name = "run",
    returnType = "V",
    parameters = listOf(
        "Lorg/telegram/tgnet/TLObject;",
        "Lorg/telegram/tgnet/TLRPC\$TL_error;",
    ),
    filters = listOf(
        fieldAccess(
            definingClass = "Lorg/telegram/tgnet/TLRPC\$messages_SponsoredMessages;",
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

// Lw09.H1(I)V — реклама в ленте/поиске (TL_feed_getSponsoredMessages).
internal object GetFeedSponsoredMessagesFingerprint : Fingerprint(
    definingClass = "Lw09;",
    name = "H1",
    returnType = "V",
    filters = listOf(
        methodCall(
            definingClass = "Lorg/telegram/tgnet/tl/TL_feed\$TL_feed_getSponsoredMessages;",
            name = "<init>",
            returnType = "V",
        ),
    ),
)

// Lorg/telegram/messenger/video/VideoAds.load(V) — загрузка видео-рекламы.
internal object VideoAdsLoadFingerprint : Fingerprint(
    definingClass = "Lorg/telegram/messenger/video/VideoAds;",
    name = "load",
    returnType = "V",
    filters = listOf(
        methodCall(
            definingClass = "Lorg/telegram/tgnet/TLRPC\$TL_messages_getSponsoredMessages;",
            name = "<init>",
            returnType = "V",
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
// Поиск: const 0x2000, регистр которого попадает в аргументы addFlags/setFlags
// → замена на 0x0. Проверка по использованию регистра — покрывает все
// оконные окна (диалоги, активити, центральный переключатель nad.b).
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

// ЧАСТЬ 4: центральный переключатель nad.b(Z)V — setSecure на SurfaceView
// и jg7 + управление FLAG_SECURE через Window.addFlags/clearFlags и
// LayoutParams.flags. В stock-смали 13.4.6.2 метод b(Z)V @3472.
internal object CadSecureSwitchFingerprint : Fingerprint(
    definingClass = "Lnad;",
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
            definingClass = "Ljg7;",
            name = "setSecure",
            parameters = listOf("Z"),
            returnType = "V",
        ),
    ),
)

// ЧАСТЬ 2: iput в LayoutParams.flags после const vX, -0x7ffe...ef8.
// В 13.4.3.0 SecureHelper.strip уже стрижит 0x2000 — совпадений может быть 0.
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
// Вызовы VideoAds.load()V, VideoAds.show()V и VideoAds.showPremium()V →
// замена на nop (комментарий). VideoAds — публичный класс, не обфускован.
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
        methodCall(
            definingClass = "Lorg/telegram/messenger/video/VideoAds;",
            name = "showPremium",
            parameters = emptyList(),
            returnType = "V",
        ),
    ),
)
