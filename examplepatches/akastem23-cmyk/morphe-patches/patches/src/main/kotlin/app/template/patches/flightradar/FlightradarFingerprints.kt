package app.template.patches.flightradar

import app.morphe.patcher.Fingerprint
import com.android.tools.smali.dexlib2.AccessFlags

// ════════════════════════════════════════════════════════════════════════════════
// Flightradar24 Fingerprints — verified against 11.16.1 (versionCode 111610000)
//
// Stability guide:
//   STABLE     — uses only non-obfuscated SDK/app class names or literal anchors
//   OBFUSCATED — references a name that changes on every R8 run; review on update
//
// Update history:
//   11.13.0 → 11.16.1:
//     - User tier checks moved to UserContainerImpl (l3j in 11.16.1). They are
//       still no-arg public final Z methods comparing the tier string to a literal,
//       so the string-based fingerprints are unchanged.
//     - UserFeatures is now R8-obfuscated (u3j in 11.16.1): class name, field names
//       and getters are gone. The generated data-class toString() still contains
//       "UserFeatures(" plus the source property labels, so that string is the
//       stable anchor used to locate the class. The full constructor is patched
//       with premium values instead of the removed getters.
//     - UserFeatures string flags ("enabled"/"disabled"/"limited") became Booleans;
//       mapInfoAircraft became isMapInfoAircraftFull.
//     - Tier mapper moved to UserContainer.kt (m3j.b in 11.16.1). The enum
//       SubscriptionLevel (hhh) maps Business to field h. Patching the tier string
//       mapper also fixes the enum mapper, which delegates to it.
//     - UserData / UserSessionData model classes were removed; session mocking is gone.
// ════════════════════════════════════════════════════════════════════════════════

// ─── Subscription tier checks (UserContainerImpl) ────────────────────────────
//
// [OBFUSCATED class, STABLE anchors]
// Each check is a no-arg PUBLIC FINAL instance method that compares the tier
// string against a literal:
//
//   const-string v0, "Gold"
//   invoke-virtual {v0, p0}, Ljava/lang/Object;->equals(Ljava/lang/Object;)Z
//   return v0
//
// Anchors: strings=[TierName] + returnType=Z + PUBLIC FINAL + no params.
// Unique across all DEX files in 11.16.1.

// l3j.M()Z — tier string == "Gold"
val UserIsGoldFingerprint = Fingerprint(
    returnType = "Z",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    strings = listOf("Gold"),
)

// l3j.k()Z — tier string == "Business"
val UserIsBusinessFingerprint = Fingerprint(
    returnType = "Z",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    strings = listOf("Business"),
)

// l3j.x()Z — tier string == "Silver" (patched false → Gold check takes precedence)
val UserIsSilverFingerprint = Fingerprint(
    returnType = "Z",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    strings = listOf("Silver"),
)

// l3j.c()Z — tier string == "Basic" (patched false — Basic = unauthenticated/free)
val UserIsBasicFingerprint = Fingerprint(
    returnType = "Z",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    strings = listOf("Basic"),
)

// ─── Subscription tier mapper ─────────────────────────────────────────────────
//
// [OBFUSCATED class, STABLE anchors]
// m3j.b(UserData)String maps the subscription item to a tier name and defaults
// to "Basic". m3j.a(UserData)SubscriptionLevel delegates to it, so forcing this
// method to "Business" also fixes the enum mapper.

// [STABLE] anchors: PUBLIC STATIC FINAL + String return + "Basic" + one parameter
val EcfGetSubscriptionTierFingerprint = Fingerprint(
    returnType = "Ljava/lang/String;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL),
    strings = listOf("Basic"),
    custom = { method, _ -> method.parameterTypes.size == 1 },
)

// ─── Application bootstrap ────────────────────────────────────────────────────

// [STABLE] Non-obfuscated class and method name.
val FR24ApplicationOnCreateFingerprint = Fingerprint(
    definingClass = "Lcom/flightradar24free/FR24Application;",
    name = "onCreate",
    returnType = "V",
)

// ─── UserFeatures ─────────────────────────────────────────────────────────────
//
// [OBFUSCATED class] R8 renamed the class (u3j in 11.16.1) and every field, and
// inlined the property getters. The generated toString() is the only stable
// anchor: it keeps the source class name and the property labels.
val UserFeaturesToStringFingerprint = Fingerprint(
    returnType = "Ljava/lang/String;",
    name = "toString",
    strings = listOf("UserFeatures(isMapInfoAircraftFull="),
)

// ─── ClickhandlerExtendedFlightInfo — all stable ──────────────────────────────

val ClickhandlerEmsFingerprint = Fingerprint(
    definingClass = "Lcom/flightradar24free/models/clickhandler/ClickhandlerExtendedFlightInfo;",
    name = "getEms",
    returnType = "Lcom/flightradar24free/models/entity/EmsData;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
)

val ClickhandlerSquawkFingerprint = Fingerprint(
    definingClass = "Lcom/flightradar24free/models/clickhandler/ClickhandlerExtendedFlightInfo;",
    name = "getSquawkAvailability",
    returnType = "Ljava/lang/Boolean;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
)

val ClickhandlerAirspaceFingerprint = Fingerprint(
    definingClass = "Lcom/flightradar24free/models/clickhandler/ClickhandlerExtendedFlightInfo;",
    name = "getAirspaceAvailability",
    returnType = "Ljava/lang/Boolean;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
)

val ClickhandlerVspeedFingerprint = Fingerprint(
    definingClass = "Lcom/flightradar24free/models/clickhandler/ClickhandlerExtendedFlightInfo;",
    name = "getVspeedAvailability",
    returnType = "Ljava/lang/Boolean;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
)
