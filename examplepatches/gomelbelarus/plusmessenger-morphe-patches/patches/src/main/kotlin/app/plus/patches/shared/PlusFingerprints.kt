// Plus Messenger Morphe patches — автор: Айфона нет
// 4PDA: https://4pda.to/forum/index.php?showuser=1696789 · Telegram: https://t.me/DroidModded

package app.plus.patches.shared

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.Opcode

// ════════════════════════════════════════════════════════════════════════════════
// Фингерпринты Plus Messenger 13.4.6.0 (22828), R8-обфускованная сборка.
// Якоря проверены непосредственно в DEX 13.4.3.0 (classes*.dex) с помощью
// сканера ссылок. Классы MessagesController/MessagesStorage/MessageObject
// обфускованы: Lco8 (MessagesController), Lqq8 (MessagesStorage),
// Lif8 (MessageObject), Ldp2 (ячейка сообщения), Lzpb (listener закрытия
// SecretMediaViewer), Lwzb (обработчик action сообщений), Lq25 (FileLoadOperation).
// ════════════════════════════════════════════════════════════════════════════════

// ─── Anti-screenshot notification ──────────────────────────────────────────
// Lb2c.m0 — обработка действий сообщений; в ветке TL_messageActionScreenshotTaken
// строит запрос TL_messages_sendScreenshotNotification (уведомление о снимке).
internal object ScreenshotNotificationSenderFingerprint : Fingerprint(
    definingClass = "Lb2c;",
    name = "m0",
    returnType = "Z",
    parameters = listOf("J", "Lag8;", "Z"),
    filters = listOf(
        methodCall(
            definingClass = "Lorg/telegram/tgnet/TLRPC\$TL_messages_sendScreenshotNotification;",
            name = "<init>",
            returnType = "V",
        ),
    ),
)

// ─── Bypass integrity check ─────────────────────────────────────────────────
// Lojd.a(File)Z — проверка подписи APK (SHA-256 сертификата, «APK has more than one signature»).
internal object ApkSignatureVerificationFingerprint : Fingerprint(
    definingClass = "Lojd;",
    name = "a",
    returnType = "Z",
    parameters = listOf("Ljava/io/File;"),
    filters = listOf(
        string("SHA-256"),
        string("APK has more than one signature."),
    ),
)

// Lso7.u1 — SafetyNet: JSONObject.optBoolean("basicIntegrity"/"ctsProfileMatch").
internal object SafetyNetCheckFingerprint : Fingerprint(
    definingClass = "Lso7;",
    name = "u1",
    returnType = "V",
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
// Lto8.d3()Z — isSponsoredDisabled (читает UserFull.sponsored_enabled).
internal object IsSponsoredDisabledFingerprint : Fingerprint(
    definingClass = "Lto8;",
    name = "d3",
    returnType = "Z",
    filters = listOf(
        fieldAccess(
            definingClass = "Lorg/telegram/tgnet/TLRPC\$UserFull;",
            name = "sponsored_enabled",
            type = "Z",
        ),
    ),
)

// Lto8.f2(J) — getSponsoredMessages (создает TL_messages_getSponsoredMessages).
internal object GetSponsoredMessagesFingerprint : Fingerprint(
    definingClass = "Lto8;",
    name = "f2",
    returnType = "Lqo8;",
    parameters = listOf("J"),
    filters = listOf(
        methodCall(
            definingClass = "Lorg/telegram/tgnet/TLRPC\$TL_messages_getSponsoredMessages;",
            name = "<init>",
            returnType = "V",
        ),
    ),
)

// Lto8.W(Z)V — загрузка «промо» (TL_help_getPromoData).
internal object GetPromoDataFingerprint : Fingerprint(
    definingClass = "Lto8;",
    name = "W",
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

// Lto8.U3(JILorg/telegram/tgnet/TLRPC$InputChannel;IJZ)V — отправка
// спонсорского сообщения (сборка TL_messages_sendSponsoredMessage).
// Ручная правка мода удаляет тело метода (return-void) — спонсорские
// сообщения не отправляются.
internal object SponsoredMessageSendFingerprint : Fingerprint(
    definingClass = "Lto8;",
    name = "U3",
    returnType = "V",
    parameters = listOf(
        "J",
        "I",
        "Lorg/telegram/tgnet/TLRPC\$InputChannel;",
        "I",
        "J",
        "Z",
    ),
)

// dk8.run(TLObject, TL_error) — обработчик ответа TL_messages_sponsoredMessages.
// В stock-коде проверка messages.isEmpty() решает, показывать ли спонсорованные
// сообщения (рекламные посты); ручная правка заменяет её на const/4 0x1 —
// список всегда «пуст», реклама игнорируется.
internal object SponsoredMessagesResponseFingerprint : Fingerprint(
    definingClass = "Ldk8;",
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

// Lp09.H1(I)V — реклама в ленте/поиске (TL_feed_getSponsoredMessages).
internal object GetFeedSponsoredMessagesFingerprint : Fingerprint(
    definingClass = "Lp09;",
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
// ЧАСТЬ 1: Window.addFlags/setFlags с флагом 0x2000 (FLAG_SECURE).
// Поиск: 0x2000 + invoke-virtual Window.addFlags/setFlags → замена на 0x0.
// В 13.4.3.0 SecureHelper уже стрижит 0x2000, поэтому совпадений может быть 0.
internal object WindowSecureFlagFingerprint : Fingerprint(
    filters = listOf(
        methodCall(
            definingClass = "Landroid/view/Window;",
            name = "addFlags",
            parameters = listOf("I"),
            returnType = "V",
        ),
        methodCall(
            definingClass = "Landroid/view/Window;",
            name = "setFlags",
            parameters = listOf("I", "I"),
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
// Находит 34 совпадения в 13.4.3.0 — основная часть патча.
internal object OrIntLit16SecureFlagFingerprint : Fingerprint(
    custom = { method, _ ->
        method.implementation?.instructions?.any {
            it.opcode == Opcode.OR_INT_LIT16 &&
                (it as? com.android.tools.smali.dexlib2.iface.instruction.formats.Instruction31i)?.narrowLiteral == 0x2000
        } == true
    },
)

// ─── Удаление видеорекламы ───────────────────────────────────────────────
// Вызовы VideoAds.load()V и VideoAds.show()V → замена на nop (комментарий).
// В 13.4.3.0 оба вызова находятся внутри VideoAds.smali (classes5.dex).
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
