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
// Фингерпринты Plus Messenger 13.4.6.1 (22868), R8-обфускованная сборка.
// Якоря проверены непосредственно в DEX 13.4.3.0 (classes*.dex) с помощью
// сканера ссылок. Классы MessagesController/MessagesStorage/MessageObject
// обфускованы: Lco8 (MessagesController), Lqq8 (MessagesStorage),
// Lif8 (MessageObject), Ldp2 (ячейка сообщения), Lzpb (listener закрытия
// SecretMediaViewer), Lwzb (обработчик action сообщений), Lq25 (FileLoadOperation).
// ════════════════════════════════════════════════════════════════════════════════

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
// Lwo8.d3()Z — isSponsoredDisabled (читает UserFull.sponsored_enabled).
internal object IsSponsoredDisabledFingerprint : Fingerprint(
    definingClass = "Lwo8;",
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

// Lwo8.f2(J) — getSponsoredMessages (создает TL_messages_getSponsoredMessages).
internal object GetSponsoredMessagesFingerprint : Fingerprint(
    definingClass = "Lwo8;",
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

// Lwo8.W(Z)V — загрузка «промо» (TL_help_getPromoData).
internal object GetPromoDataFingerprint : Fingerprint(
    definingClass = "Lwo8;",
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

// gk8.run(TLObject, TL_error) — обработчик ответа TL_messages_sponsoredMessages.
// В stock-коде проверка messages.isEmpty() решает, показывать ли спонсорованные
// сообщения (рекламные посты); ручная правка заменяет её на const/4 0x1 —
// список всегда «пуст», реклама игнорируется.
internal object SponsoredMessagesResponseFingerprint : Fingerprint(
    definingClass = "Lgk8;",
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

// Ls09.H1(I)V — реклама в ленте/поиске (TL_feed_getSponsoredMessages).
internal object GetFeedSponsoredMessagesFingerprint : Fingerprint(
    definingClass = "Ls09;",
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
// оконные окна (диалоги, активити, центральный переключатель cad.b).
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

// ЧАСТЬ 4: центральный переключатель cad.b(Z)V — setSecure на SurfaceView
// и gg7 + управление FLAG_SECURE через Window.addFlags/clearFlags и
// LayoutParams.flags. В stock-смали 13.4.6.0 (v2.8.0) метод b(Z)V @3472.
internal object CadSecureSwitchFingerprint : Fingerprint(
    definingClass = "Lead;",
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
            definingClass = "Lgg7;",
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
// Находит 34 совпадения в 13.4.3.0 — основная часть патча.
internal object OrIntLit16SecureFlagFingerprint : Fingerprint(
    custom = { method, _ ->
        method.implementation?.instructions?.any {
            it.opcode == Opcode.OR_INT_LIT16 &&
                (it as? com.android.tools.smali.dexlib2.iface.instruction.formats.Instruction31i)?.narrowLiteral == 0x2000
        } == true
    },
)

// ─── Локальный премиум ───────────────────────────────────────────────────
// Lwo8.b3(TLRPC$User)Z — центральная проверка «премиум-пользователь».
// Возвращает true, только если User.premium и вспомогательная проверка g3.
// На него ссылаются все премиум-гейты (12 вызывающих точек).
internal object PremiumCheckFingerprint : Fingerprint(
    definingClass = "Lwo8;",
    name = "b3",
    returnType = "Z",
    parameters = listOf("Lorg/telegram/tgnet/TLRPC\$User;"),
    filters = listOf(
        fieldAccess(
            definingClass = "Lorg/telegram/tgnet/TLRPC\$User;",
            name = "premium",
            type = "Z",
        ),
    ),
)

// Lorg/telegram/tgnet/ConnectionsManager.<init>(I)V — при инициализации
// ConnectionsManager читает флаг премиум текущего пользователя
// (iget-boolean v0, v0, Lorg/telegram/tgnet/TLRPC$User;->premium:Z),
// результат уходит в :cond_7 → move/from16 v17, v0. Патч заменяет чтение
// премиум на const/4 v0, 0x1 — статус премиум форсится в true.
internal object ConnectionsManagerPremiumFingerprint : Fingerprint(
    definingClass = "Lorg/telegram/tgnet/ConnectionsManager;",
    name = "<init>",
    returnType = "V",
    parameters = listOf("I"),
    filters = listOf(
        fieldAccess(
            definingClass = "Lorg/telegram/tgnet/TLRPC\$User;",
            name = "premium",
            type = "Z",
            opcode = Opcode.IGET_BOOLEAN,
        ),
    ),
)

// ─── Удаление видеорекламы ───────────────────────────────────────────────
// Вызовы VideoAds.load()V, VideoAds.show()V и VideoAds.showPremium()V →
// замена на nop (комментарий). В stock-смали 13.4.6.0 (v2.8.0) все
// вызывающие точки внутри VideoAds.smali: load @303, show @2074,
// showPremium @319/521/654/1575.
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
