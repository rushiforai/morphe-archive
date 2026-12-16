package app.template.patches.infranote

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.AccessFlags

// ── Type constants ────────────────────────────────────────────────────────────

private const val PACK_BILLING = "Lcom/infranote/packbilling;"
private const val PACK_BILLING_RESUME =
    "Lcom/infranote/packbilling\$ResumableSub_RestorePurchases;"
private const val STATEMANAGER = "Lcom/infranote/statemanager;"

// ── Targets ─────────────────────────────────────────────────────────────────
//
// 1. PackBillingInitializeFingerprint
//    Class:   com.infranote.packbilling (B4A class, never obfuscated)
//    Method:  _initialize(BA)Ljava/lang/String;
//    Public, non-static, unique in packbilling (ordinary B4A Initialize sub).
//    Patch:   return "" at offset 0, skipping the BillingClientWrapper init and the
//             RestorePurchases resumable sub. Every B4A activity that touches
//             packbilling calls BuildBilling._initialize(), so this single hook
//             also stops the billing client from connecting to Google Play.
//
// 2. RestorePurchasesFingerprint
//    Class:   com.infranote.packbilling$ResumableSub_RestorePurchases
//    Method:  resume(BA;[Ljava/lang/Object;)V (generated in the constructor of the
//             resumable sub, so there is no manifest name for it).
//    Patch:   clear() the try blocks + drop the body, leaving the method as a no-op;
//             the sub is entered from PackBillingInitializeFingerprint which is now
//             never reached, so this is a defensive second layer for other entry
//             points that may still construct the sub class directly.
//
// 3. StatemanagerGetFingerprint
//    Class:   com.infranote.statemanager (B4A code module — static methods)
//    Method:  _vvvvvvvvvvvvvvvvvv1(BA;Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;
//             (encrypted settings read — reads settings_propertiesEncrypted and
//             returns the stored string, default if missing).
//    Fingerprint anchors: returnType String, STATIC, 3 params (BA, String, String),
//             string("settings_propertiesEncrypted").
//    Patch:   swap the return type to always answer the B4A setter sub instead of
//             the reader: when B4A reads a known premium key inside the app's
//             own statemanager readers (main._process_globals, comprepacote,
//             codigo_infracao, controle, buscar_placas, incluir) it gets
//             "true". This is the persisted store, so it must be the last gate.
//    Note:    The method returns BA.ObjectToString(_vvvvvvvvvvvvvvvvv3.GetDefault(...))
//             — we inject BEFORE the return an override only for the five
//             premium keys, leaving every other settings key untouched.

// ── Fingerprint 1: packbilling._initialize ──────────────────────────────────
internal val PackBillingInitializeFingerprint = Fingerprint(
    definingClass = PACK_BILLING,
    name = "_initialize",
    returnType = "Ljava/lang/String;",
    accessFlags = listOf(AccessFlags.PUBLIC),
    parameters = listOf("Lanywheresoftware/b4a/BA;"),
    filters = listOf(
        // B4A billing wrapper init is the stable anchor of this method.
        methodCall(
            definingClass = "Lanywheresoftware/b4a/objects/BillingClientWrapper;",
            name = "Initialize",
        ),
    ),
)

// ── Fingerprint 2: packbilling ResumableSub_RestorePurchases.resume ─────────
internal val RestorePurchasesFingerprint = Fingerprint(
    definingClass = PACK_BILLING_RESUME,
    name = "resume",
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC),
    parameters = listOf(
        "Lanywheresoftware/b4a/BA;",
        "[Ljava/lang/Object;",
    ),
    filters = listOf(
        // The resumable sub sets main._var_remove_anuncios after the SKU loop,
        // anchoring the class without depending on generated SKU literals.
        string("VAR_REMOVE_ANUNCIOS"),
    ),
)

// ── Fingerprint 3: statemanager._vvvvvvvvvvvvvvvvvv1 (encrypted read, 3 args, 19 v) ─
// Returns default when the encrypted settings file is missing (cold start), so
// it cannot be the single gate: the Caller uses _vvvvvvvvvvvvvvvvv0 (2 args).
// NOTE: B4A leaves two methods with near-identical names — 18 v (map reader) and
// 19 v (encrypted reader). This fingerprint pins the 19 v one by exact name.
internal val StatemanagerGetFingerprint = Fingerprint(
    definingClass = STATEMANAGER,
    name = "_vvvvvvvvvvvvvvvvvv1",
    returnType = "Ljava/lang/String;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    parameters = listOf(
        "Lanywheresoftware/b4a/BA;",
        "Ljava/lang/String;",
        "Ljava/lang/String;",
    ),
    filters = listOf(
        // Stable file name of the encrypted settings map.
        string("settings_propertiesEncrypted"),
    ),
)

// ── Fingerprint 4: statemanager._vvvvvvvvvvvvvvvvv0 (map read, 3 args, 18 v) ──
// The B4A map reader used by _vvvvvvvvvvvvvvvvv7 (18 v) — called by the
// Activity_Create/Resume of codigo_infracao, buscar_placas, controle, incluir,
// codigo_municipios, painelaviso, placasveiculos, restricoescnh, velocidade,
// menuprincipal. Reads the settings.properties map via GetDefault.
//
// It has NO string filter (the map is read through _vvvvvvvvvvvvvvvvv2, the
// file-name field is not a literal in this method), so it is anchored by its
// exact name (18 v's + 0), 3 args (BA,String,String), STATIC and the map call.
internal val StatemanagerMapReadFingerprint = Fingerprint(
    definingClass = STATEMANAGER,
    name = "_vvvvvvvvvvvvvvvvv0",
    returnType = "Ljava/lang/String;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    parameters = listOf(
        "Lanywheresoftware/b4a/BA;",
        "Ljava/lang/String;",
        "Ljava/lang/String;",
    ),
    filters = listOf(
        methodCall(
            definingClass = "Lanywheresoftware/b4a/objects/collections/Map;",
            name = "GetDefault",
        ),
    ),
)

// ── Fingerprint 5: statemanager._vvvvvvvvvvvvvvvvvvv3 (encrypted write, 3 args, 20 v) ─────
// The only persisted writer: statemanager._vvvvvvvvvvvvvvvvvvv3(BA,key,value)
// encrypts the value into settings_propertiesEncrypted. If the app / a purchase
// sync writes "false" for a premium key, the reader prelude would be bypassed on
// the next process start (the reader returns the stored value). Forcing the
// premium values on write keeps the persisted state premium too.
//
// Layout (.registers 7: v0..v3 + p0,p1,p2): p0=BA p1=key p2=value.
// Force p2 = "true" BEFORE the original body encrypts it. Only the five premium
// keys are touched; every other setting keeps its incoming value.
internal val StatemanagerWriteFingerprint = Fingerprint(
    definingClass = STATEMANAGER,
    name = "_vvvvvvvvvvvvvvvvvvv3",
    returnType = "Ljava/lang/String;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    parameters = listOf(
        "Lanywheresoftware/b4a/BA;",
        "Ljava/lang/String;",
        "Ljava/lang/String;",
    ),
    filters = listOf(
        methodCall(
            definingClass = "Lcom/infranote/encryptation;",
            name = "_vvvvvvvvvvvvvvvvvvvvvvvvvvvvvvvvvvvvvvvvvvvvvvvvv5",
        ),
    ),
)
