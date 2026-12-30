====================================================================================================
 APK SCOUT — GOOGLE BILLING & ADS ANALYSIS REPORT (Stage 1)
====================================================================================================
Target        : /tmp/spec-fixture
Source root   : /tmp/spec-fixture
Generated     : 2026-12-24 18:37:39
Source files  : 3  (.java 3)
Methods mined : 5
Mode          : all
Scan time     : 0.0s

This is Stage 1 (analysis). Stage 2 is the interactive TUI: it shows only matching functions per
search profile and builds copyable Morphe fingerprints. Every fingerprint below uses returnType,
parameters and strings only.

----------------------------------------------------------------------------------------------------
 PART A — ANALYSIS: QUESTIONS AND ANSWERS
----------------------------------------------------------------------------------------------------

Q1. Does the app use Google Play Billing (billingclient)?
A1. NO — no BillingClient / billingclient references were found.
    Interpretation: the app may use another payment SDK, server-side purchases, or no in-app purchases.

Q2. Is purchase success actually checked? How?
A2. YES — 4 method candidate(s) deal with purchase success / state.
    Boolean-returning candidates (best for a returnType "Z" fingerprint):
      - M.D()  @ K0/M.java:3  [score 22, MED]
      - M.DX()  @ K0/M.java:4  [score 22, MED]
      - MExtra.D()  @ K0/MExtra.java:3  [score 22, MED]
      - M.D()  @ K1/M.java:3  [score 22, MED]
    Top ranked candidates:
      - M.D()  @ K0/M.java:3  [score 22, MED]  via pref boolean getter (getBoolean, key='premium', default=false)
      - M.DX()  @ K0/M.java:4  [score 22, MED]  via pref boolean getter (getBoolean, key='premium_x', default=false)
      - MExtra.D()  @ K0/MExtra.java:3  [score 22, MED]  via pref boolean getter (getBoolean, key='premium_extra', default=false)
      - M.D()  @ K1/M.java:3  [score 22, MED]  via pref boolean getter (getBoolean, key='premium_k1', default=false)
    How the check is done (evidence inside matching methods):
      - pref boolean getter (getBoolean, key='premium', default=false): found in 1 method(s)
      - pref boolean getter (getBoolean, key='premium_x', default=false): found in 1 method(s)
      - pref boolean getter (getBoolean, key='premium_extra', default=false): found in 1 method(s)
      - pref boolean getter (getBoolean, key='premium_k1', default=false): found in 1 method(s)

Q3. Is there a premium / pro / subscribed check?
A3. YES — 4 method candidate(s) reference premium / pro / subscription / entitlement.
    Boolean-returning premium checks:
      - M.D()  @ K0/M.java:3  [score 30, MED]
      - M.DX()  @ K0/M.java:4  [score 22, MED]
      - MExtra.D()  @ K0/MExtra.java:3  [score 22, MED]
      - M.D()  @ K1/M.java:3  [score 22, MED]
    Top ranked candidates:
      - M.D()  @ K0/M.java:3  [score 30, MED]
      - M.DX()  @ K0/M.java:4  [score 22, MED]
      - MExtra.D()  @ K0/MExtra.java:3  [score 22, MED]
      - M.D()  @ K1/M.java:3  [score 22, MED]
    Premium-related string literals found in candidate bodies:
      "premium", "premium_x", "premium_extra", "premium_k1"

Q4. How does the app start a purchase (BillingClient / launchBillingFlow)?
A4. NO — 0 method candidate(s) touch BillingClient / the purchase flow.
    Interpretation: No direct launchBillingFlow call found — look for a wrapper method that builds
    BillingFlowParams.

Q5. How are purchases acknowledged or consumed?
A5. NOT FOUND — no acknowledgePurchase / consumeAsync / ConsumeParams patterns matched.

Q6. Which ad SDKs are present?
A6. Google Mobile Ads / AdMob: NOT FOUND.
    Other ad SDK / mediation signatures: none found.

Q7. How are ads loaded or shown?
A7. NOT FOUND — no loadAd/show methods matched.

Q8. Is the purchase verified (signature / token / receipt / server)?
A8. NOT FOUND — no obvious verifyPurchase/validatePurchase/signature check patterns.

Q9. Which product / subscription IDs and SKU logic are used?
A9. NOT FOUND — no subscription/SKU/product detail patterns matched.

Q10. Is there ads consent / UMP / request configuration?
A10. NOT FOUND — no UMP / consent / test-device patterns matched.

Q11. Are other billing SDKs (RevenueCat, Huawei, Amazon, Samsung, AIDL) present?
A11. NOT FOUND — no other billing SDK signatures.

Q12. Are third-party ad SDKs / mediation (AppLovin, Unity, Meta, ironSource, ...) present?
A12. NOT FOUND — no third-party ad SDK signatures.

Q13. Which functions are the best fingerprint targets?
A13. Ranked targets per profile (full objects are in Part C and in the .fingerprints.kt file):
    [Is purchase successful?]
      - PurchaseSuccessFingerprint       M.D()  @ K0/M.java:3  [score 22, MED]
      - PurchaseSuccessFingerprint2      M.DX()  @ K0/M.java:4  [score 22, MED]
      - PurchaseSuccessFingerprint3      MExtra.D()  @ K0/MExtra.java:3  [score 22, MED]
    [Purchase state & Pro check]
      - PurchaseStateProFingerprint      M.D()  @ K0/M.java:3  [score 25, MED]
      - PurchaseStateProFingerprint2     M.DX()  @ K0/M.java:4  [score 22, MED]
      - PurchaseStateProFingerprint3     MExtra.D()  @ K0/MExtra.java:3  [score 22, MED]
    [Is premium / is pro?]
      - IsPremiumFingerprint             M.D()  @ K0/M.java:3  [score 30, MED]
      - IsPremiumFingerprint2            M.DX()  @ K0/M.java:4  [score 22, MED]
      - IsPremiumFingerprint3            MExtra.D()  @ K0/MExtra.java:3  [score 22, MED]
    [LoadAds / loadAd] no candidates
    [BillingClient / launchBillingFlow] no candidates
    [Google Ads / AdMob] no candidates
    [Acknowledge / consume purchase] no candidates
    [Verify purchase / signature / token] no candidates
    [Subscription / SKU / product IDs] no candidates
    [Ads consent / UMP / test devices] no candidates
    [Other billing SDKs (RevenueCat, Huawei, Amazon)] no candidates
    [Other ad SDKs / mediation] no candidates

Q14. Are there unclear / obfuscated areas?
A14. 4 candidate method(s); 4 have obfuscated/short names, 0 have readable names.
    Interpretation: for obfuscated names rely on returnType + parameters + strings. For readable names
    you may additionally add name = "..." to the fingerprint if needed, but it is not included by
    default.

----------------------------------------------------------------------------------------------------
 PART B — SIGNATURE INVENTORY (ALL HITS)
----------------------------------------------------------------------------------------------------

### Google Billing — 0 hit(s)

### Billing SDK — 0 hit(s)

### Google Ads — 0 hit(s)

### Ad SDK — 0 hit(s)

----------------------------------------------------------------------------------------------------
 PART C — METHOD CANDIDATES (FUNCTIONS + FINGERPRINTS)
----------------------------------------------------------------------------------------------------

----------------------------------------------------------------------------------------------------
 C-001  M.D()
----------------------------------------------------------------------------------------------------
Class      : M
File       : K0/M.java:3-3
Language   : java
Kind       : method
Confidence : HIGH  (combined score 77)
Tags       : -
Return     : Z  <- 'boolean' (java primitive)
Params     : (none)
Strings    : 'premium'
Matched    :
  - Is purchase successful?: score 22 via pref boolean getter (getBoolean, key='premium', default=false) (+22, body@L3)
  - Purchase state & Pro check: score 25 via pref boolean getter (getBoolean, key='premium', default=false) (+22, body@L3), pro/subscription/purchase keyword (+3, name@L3)
  - Is premium / is pro?: score 30 via pref boolean getter (getBoolean, key='premium', default=false) (+22, body@L3), premium keyword (+8, name@L3)

Fingerprint [IsPremiumFingerprint]:
```kotlin
object IsPremiumFingerprint : Fingerprint(
    returnType = "Z",
    parameters = listOf(),
    strings = listOf("premium"),
)
```
Fingerprint hints:
  - returnType "Z" — from declaration type 'boolean' (java primitive).
  - string "premium" — billing/ads keyword literal in body.
Warnings:
  ! method name 'D' looks obfuscated — the fingerprint uses structure only (good).

Full method body:
    public boolean D() { return prefs.getBoolean("premium", false); }

----------------------------------------------------------------------------------------------------
 C-002  M.DX()
----------------------------------------------------------------------------------------------------
Class      : M
File       : K0/M.java:4-4
Language   : java
Kind       : method
Confidence : HIGH  (combined score 66)
Tags       : -
Return     : Z  <- 'boolean' (java primitive)
Params     : (none)
Strings    : 'premium_x'
Matched    :
  - Is purchase successful?: score 22 via pref boolean getter (getBoolean, key='premium_x', default=false) (+22, body@L4)
  - Purchase state & Pro check: score 22 via pref boolean getter (getBoolean, key='premium_x', default=false) (+22, body@L4)
  - Is premium / is pro?: score 22 via pref boolean getter (getBoolean, key='premium_x', default=false) (+22, body@L4)

Fingerprint [PurchaseSuccessFingerprint]:
```kotlin
object PurchaseSuccessFingerprint : Fingerprint(
    returnType = "Z",
    parameters = listOf(),
    strings = listOf("premium_x"),
)
```
Fingerprint hints:
  - returnType "Z" — from declaration type 'boolean' (java primitive).
  - string "premium_x" — billing/ads keyword literal in body.
Warnings:
  ! method name 'DX' looks obfuscated — the fingerprint uses structure only (good).

Full method body:
    public boolean DX() { return prefs.getBoolean("premium_x", false); }

----------------------------------------------------------------------------------------------------
 C-003  MExtra.D()
----------------------------------------------------------------------------------------------------
Class      : MExtra
File       : K0/MExtra.java:3-3
Language   : java
Kind       : method
Confidence : HIGH  (combined score 66)
Tags       : -
Return     : Z  <- 'boolean' (java primitive)
Params     : (none)
Strings    : 'premium_extra'
Matched    :
  - Is purchase successful?: score 22 via pref boolean getter (getBoolean, key='premium_extra', default=false) (+22, body@L3)
  - Purchase state & Pro check: score 22 via pref boolean getter (getBoolean, key='premium_extra', default=false) (+22, body@L3)
  - Is premium / is pro?: score 22 via pref boolean getter (getBoolean, key='premium_extra', default=false) (+22, body@L3)

Fingerprint [PurchaseSuccessFingerprint2]:
```kotlin
object PurchaseSuccessFingerprint2 : Fingerprint(
    returnType = "Z",
    parameters = listOf(),
    strings = listOf("premium_extra"),
)
```
Fingerprint hints:
  - returnType "Z" — from declaration type 'boolean' (java primitive).
  - string "premium_extra" — billing/ads keyword literal in body.
Warnings:
  ! method name 'D' looks obfuscated — the fingerprint uses structure only (good).

Full method body:
    public boolean D() { return prefs.getBoolean("premium_extra", false); }

----------------------------------------------------------------------------------------------------
 C-004  M.D()
----------------------------------------------------------------------------------------------------
Class      : M
File       : K1/M.java:3-3
Language   : java
Kind       : method
Confidence : HIGH  (combined score 66)
Tags       : -
Return     : Z  <- 'boolean' (java primitive)
Params     : (none)
Strings    : 'premium_k1'
Matched    :
  - Is purchase successful?: score 22 via pref boolean getter (getBoolean, key='premium_k1', default=false) (+22, body@L3)
  - Purchase state & Pro check: score 22 via pref boolean getter (getBoolean, key='premium_k1', default=false) (+22, body@L3)
  - Is premium / is pro?: score 22 via pref boolean getter (getBoolean, key='premium_k1', default=false) (+22, body@L3)

Fingerprint [PurchaseSuccessFingerprint3]:
```kotlin
object PurchaseSuccessFingerprint3 : Fingerprint(
    returnType = "Z",
    parameters = listOf(),
    strings = listOf("premium_k1"),
)
```
Fingerprint hints:
  - returnType "Z" — from declaration type 'boolean' (java primitive).
  - string "premium_k1" — billing/ads keyword literal in body.
Warnings:
  ! method name 'D' looks obfuscated — the fingerprint uses structure only (good).

Full method body:
    public boolean D() { return prefs.getBoolean("premium_k1", false); }

----------------------------------------------------------------------------------------------------
 PART C2 — MATCHES OUTSIDE METHODS (fields, annotations, comments)
----------------------------------------------------------------------------------------------------

  (no matches outside methods)

----------------------------------------------------------------------------------------------------
 PART D — NOTES / CAVEATS
----------------------------------------------------------------------------------------------------
JADX output is decompiled Java, not original source; types, names and line numbers can differ from
bytecode. Fingerprint descriptors are resolved from imports, the same package and java.lang, and are
marked as guessed when unknown. Verify guessed types in smali/bytecode before applying a patch.
Strings are literals found inside the method body; pick stable ones. The tool is heuristic: it helps
you find targets quickly, it does not prove correctness.

