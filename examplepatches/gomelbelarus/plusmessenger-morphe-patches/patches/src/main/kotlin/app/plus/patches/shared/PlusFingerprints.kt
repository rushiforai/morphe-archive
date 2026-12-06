// Plus Messenger Morphe patches — автор: Айфона нет
// 4PDA: https://4pda.to/forum/index.php?showuser=1696789 · Telegram: https://t.me/DroidModded

package app.plus.patches.shared

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.Opcode

// ════════════════════════════════════════════════════════════════════════════════
// Фингерпринты Plus Messenger 13.4.3.0 (22791), R8-обфускованная сборка.
// Якоря проверены непосредственно в DEX 13.4.3.0 (classes*.dex) с помощью
// сканера ссылок. Классы MessagesController/MessagesStorage/MessageObject
// обфускованы: Lco8 (MessagesController), Lqq8 (MessagesStorage),
// Lif8 (MessageObject), Ldp2 (ячейка сообщения), Lzpb (listener закрытия
// SecretMediaViewer), Lwzb (обработчик action сообщений), Lq25 (FileLoadOperation).
// ════════════════════════════════════════════════════════════════════════════════

// ─── Anti-disappearing media ─────────────────────────────────────────────────
// Lzpb.onAnimationEnd — закрывающая анимация SecretMediaViewer: по окончании
// вызывает Runnable D0 (callback уничтожения секретного медиа).
internal object SecretMediaCloseListenerFingerprint : Fingerprint(
    definingClass = "Lzpb;",
    name = "onAnimationEnd",
    returnType = "V",
    parameters = listOf("Landroid/animation/Animator;"),
    filters = listOf(
        fieldAccess(
            definingClass = "Lorg/telegram/ui/SecretMediaViewer;",
            name = "D0",
            type = "Ljava/lang/Runnable;",
        ),
        methodCall(
            definingClass = "Ljava/lang/Runnable;",
            name = "run",
            returnType = "V",
        ),
    ),
)

// ─── Anti-screenshot notification ──────────────────────────────────────────
// Lwzb.l0 — обработка действий сообщений; в ветке TL_messageActionScreenshotTaken
// строит запрос TL_messages_sendScreenshotNotification (уведомление о снимке).
internal object ScreenshotNotificationSenderFingerprint : Fingerprint(
    definingClass = "Lwzb;",
    name = "l0",
    returnType = "Z",
    parameters = listOf("J", "Lif8;", "Z"),
    filters = listOf(
        methodCall(
            definingClass = "Lorg/telegram/tgnet/TLRPC\$TL_messages_sendScreenshotNotification;",
            name = "<init>",
            returnType = "V",
        ),
    ),
)

// ─── Bypass channel restrictions ───────────────────────────────────────────
// Lco8.W1(ArrayList)String — getRestrictionReason (читает restriction_reason).
internal object GetRestrictionReasonFingerprint : Fingerprint(
    definingClass = "Lco8;",
    name = "W1",
    returnType = "Ljava/lang/String;",
    parameters = listOf("Ljava/util/ArrayList;"),
    filters = listOf(string("sensitive")),
)

// Lco8.b3(ArrayList)Z — isSensitive (проверка RestrictionReason: reason/platform).
internal object MessagesControllerIsSensitiveFingerprint : Fingerprint(
    definingClass = "Lco8;",
    name = "b3",
    returnType = "Z",
    parameters = listOf("Ljava/util/ArrayList;"),
    filters = listOf(
        fieldAccess(
            definingClass = "Lorg/telegram/tgnet/TLRPC\$RestrictionReason;",
            name = "reason",
            type = "Ljava/lang/String;",
        ),
    ),
)

// Lif8.t4()Z — MessageObject.isSensitive (читает message.restriction_reason).
internal object MessageObjectIsSensitiveFingerprint : Fingerprint(
    definingClass = "Lif8;",
    name = "t4",
    returnType = "Z",
    filters = listOf(
        fieldAccess(
            definingClass = "Lorg/telegram/tgnet/TLRPC\$Message;",
            name = "restriction_reason",
            type = "Ljava/util/ArrayList;",
        ),
        string("sensitive"),
    ),
)

// Lco8.F5()Z — showSensitiveContent (читает contentSettings.sensitive_enabled).
internal object ShowSensitiveContentFingerprint : Fingerprint(
    definingClass = "Lco8;",
    name = "F5",
    returnType = "Z",
    filters = listOf(
        fieldAccess(
            definingClass = "Lorg/telegram/tgnet/tl/TL_account\$contentSettings;",
            name = "sensitive_enabled",
            type = "Z",
        ),
        string("sensitive"),
    ),
)

// Lco8.D5(String, ActionBar/e)V — showCantOpenAlert (окно «ChannelCantOpenBannedByAdmin»).
internal object ShowCantOpenAlertFingerprint : Fingerprint(
    definingClass = "Lco8;",
    name = "D5",
    returnType = "V",
    parameters = listOf("Ljava/lang/String;", "Lorg/telegram/ui/ActionBar/e;"),
    filters = listOf(string("ChannelCantOpenBannedByAdmin")),
)

// Lco8.M(Bundle, ActionBar/e, Lif8, Le22)Z — checkCanOpenChat.
internal object CheckCanOpenChatFingerprint : Fingerprint(
    definingClass = "Lco8;",
    name = "M",
    returnType = "Z",
    parameters = listOf(
        "Landroid/os/Bundle;",
        "Lorg/telegram/ui/ActionBar/e;",
        "Lif8;",
        "Le22;",
    ),
    filters = listOf(
        fieldAccess(
            definingClass = "Lorg/telegram/tgnet/TLRPC\$Chat;",
            name = "restriction_reason",
            type = "Ljava/util/ArrayList;",
        ),
    ),
)

// ─── Bypass content restrictions (no-forwards) ─────────────────────────────
// Lco8.F2(Chat)Z — isChatNoForwards.
internal object IsChatNoForwardsFingerprint : Fingerprint(
    definingClass = "Lco8;",
    name = "F2",
    returnType = "Z",
    parameters = listOf("Lorg/telegram/tgnet/TLRPC\$Chat;"),
    filters = listOf(
        fieldAccess(
            definingClass = "Lorg/telegram/tgnet/TLRPC\$Chat;",
            name = "noforwards",
            type = "Z",
        ),
    ),
)

// Lco8.j3(UserFull)Z — isUserNoForwards.
internal object IsUserNoForwardsFingerprint : Fingerprint(
    definingClass = "Lco8;",
    name = "j3",
    returnType = "Z",
    parameters = listOf("Lorg/telegram/tgnet/TLRPC\$UserFull;"),
    filters = listOf(
        fieldAccess(
            definingClass = "Lorg/telegram/tgnet/TLRPC\$UserFull;",
            name = "noforwards_peer_enabled",
            type = "Z",
        ),
    ),
)

// Lif8.v5()Z / Lif8.w()Z — MessageObject-level noforwards predicates.
internal object MessageObjectNoForwardsV5Fingerprint : Fingerprint(
    definingClass = "Lif8;",
    name = "v5",
    returnType = "Z",
    filters = listOf(
        fieldAccess(
            definingClass = "Lorg/telegram/tgnet/TLRPC\$Message;",
            name = "noforwards",
            type = "Z",
        ),
    ),
)

internal object MessageObjectNoForwardsWFingerprint : Fingerprint(
    definingClass = "Lif8;",
    name = "w",
    returnType = "Z",
    filters = listOf(
        fieldAccess(
            definingClass = "Lorg/telegram/tgnet/TLRPC\$Message;",
            name = "noforwards",
            type = "Z",
        ),
    ),
)

// Lafb.T0()Z — читает Message.noforwards.
internal object MessageNoForwardsReaderFingerprint : Fingerprint(
    definingClass = "Lafb;",
    name = "T0",
    returnType = "Z",
    filters = listOf(
        fieldAccess(
            definingClass = "Lorg/telegram/tgnet/TLRPC\$Message;",
            name = "noforwards",
            type = "Z",
        ),
    ),
)

// ─── Bypass integrity check ─────────────────────────────────────────────────
// Lfhd.c(File)Z — проверка подписи APK (SHA-256 сертификата, «APK has more than one signature»).
internal object ApkSignatureVerificationFingerprint : Fingerprint(
    definingClass = "Lfhd;",
    name = "c",
    returnType = "Z",
    parameters = listOf("Ljava/io/File;"),
    filters = listOf(
        string("SHA-256"),
        string("APK has more than one signature."),
    ),
)

// Lfo7.u1 — SafetyNet: JSONObject.optBoolean("basicIntegrity"/"ctsProfileMatch").
internal object SafetyNetCheckFingerprint : Fingerprint(
    definingClass = "Lfo7;",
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

// ─── Download speed boost ──────────────────────────────────────────────────
// Lq25.r()V — FileLoadOperation.updateParams: задаёт размер чанка (n:I),
// flags (o:B, p:B) и maxCdnParts (q:I).
internal object FileLoadOperationUpdateParamsFingerprint : Fingerprint(
    definingClass = "Lq25;",
    name = "r",
    returnType = "V",
    filters = listOf(
        fieldAccess(definingClass = "Lq25;", name = "n", type = "I"),
        fieldAccess(definingClass = "Lq25;", name = "q", type = "I"),
    ),
)

// ─── Remove ads ───────────────────────────────────────────────────────────
// Lco8.c3()Z — isSponsoredDisabled (читает UserFull.sponsored_enabled).
internal object IsSponsoredDisabledFingerprint : Fingerprint(
    definingClass = "Lco8;",
    name = "c3",
    returnType = "Z",
    filters = listOf(
        fieldAccess(
            definingClass = "Lorg/telegram/tgnet/TLRPC\$UserFull;",
            name = "sponsored_enabled",
            type = "Z",
        ),
    ),
)

// Lco8.f2(J) — getSponsoredMessages (создает TL_messages_getSponsoredMessages).
internal object GetSponsoredMessagesFingerprint : Fingerprint(
    definingClass = "Lco8;",
    name = "f2",
    returnType = "Lzn8;",
    parameters = listOf("J"),
    filters = listOf(
        methodCall(
            definingClass = "Lorg/telegram/tgnet/TLRPC\$TL_messages_getSponsoredMessages;",
            name = "<init>",
            returnType = "V",
        ),
    ),
)

// Lco8.W(Z)V — загрузка «промо» (TL_help_getPromoData).
internal object GetPromoDataFingerprint : Fingerprint(
    definingClass = "Lco8;",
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

// Lsz8.e1(V) — реклама в ленте/поиске (TL_feed_getSponsoredMessages).
internal object GetFeedSponsoredMessagesFingerprint : Fingerprint(
    definingClass = "Lsz8;",
    name = "e1",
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
