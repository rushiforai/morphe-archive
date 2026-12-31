package arpit.morphe.patches.dayone.premium

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode

/**
 * Matches `SyncAccountInfo.User.FeatureBundle.getSubscriptionType()` — the single
 * translation of the server-issued `FeatureBundle.bundleName` into the app's premium
 * tier enum.
 *
 * Every tier gate in Day One funnels through this method:
 * - `AppPrefsWrapper` (`com.dayoneapp.dayone.utils.e.a()`) reads the cached
 *   `"premium_account"` bundle and calls this getter;
 * - the live account-status flow (`we1$b`) calls it through the bundled model;
 * - `SyncAccountInfo.User.isBasicUser()`, `FeatureRepository.p()` (true iff
 *   SILVER/GOLD), `SyncConfig.g()` and `SubscriptionStatusUseCase` (Superwall
 *   `Entitlement("gold")`) all consume its result.
 *
 * The class, method name and enums are app-owned model types kept by R8 (Gson,
 * `@SerializedName`, Kotlin metadata), so they are stable anchors. The `$` inner-class
 * separators are escaped in the Kotlin string literals.
 *
 * Verified against `analysis/dayone/smali/classes/com/dayoneapp/dayone/domain/models/account/SyncAccountInfo$User$FeatureBundle.smali:4034`:
 *
 * ```smali
 * .method public final getSubscriptionType()Lcom/dayoneapp/dayone/main/subscriptions/SubscriptionType;
 *     .registers 2
 *     iget-object p0, p0, Lcom/dayoneapp/dayone/domain/models/account/SyncAccountInfo$User$FeatureBundle;->bundleName:Ljava/lang/String;
 *     ...
 *     sparse-switch v0, :sswitch_data_6c   # "silver", "grandfathered", "premium", "free", "gold", "plus", "basic", "free_active_device"
 *     ...
 *     sget-object p0, Lcom/dayoneapp/dayone/main/subscriptions/SubscriptionType;->GOLD:...
 *     return p0
 * ```
 *
 * The 8 `bundleName` literals are the wire protocol values of the server bundle
 * (`basic`, `free`, `free_active_device`, `silver`, `gold`, `plus`, `premium`,
 * `grandfathered`) and appear as `const-string` only in this method's switch. Only one
 * other method shares the `getSubscriptionType()` name (`x1z`, an R8-shortened product-id
 * enum) and it does not switch on these literals. `strings` is unordered, so a rebuild
 * may reorder the `sparse-switch` cases freely.
 */
object FeatureBundleGetSubscriptionTypeFingerprint : Fingerprint(
    definingClass = "Lcom/dayoneapp/dayone/domain/models/account/SyncAccountInfo\$User\$FeatureBundle;",
    name = "getSubscriptionType",
    // Exact smali bitmask: `.method public final getSubscriptionType()` — no static.
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "Lcom/dayoneapp/dayone/main/subscriptions/SubscriptionType;",
    parameters = emptyList(),
    strings = listOf(
        "free_active_device",
        "basic",
        "plus",
        "gold",
        "free",
        "premium",
        "grandfathered",
        "silver",
    ),
)

/**
 * Locates the R8-obfuscated `Feature` value class (`Lw4g;` in 2026.25, source
 * `FeatureRepository.kt`) through the literals of its Kotlin data-class `toString()`.
 *
 * No obfuscated class, method or field name is referenced: the class is identified by
 * the exact literals `"Feature(type="`, `", limit="`, `", isEnabled="`, `", canUpgrade="`
 * and `", upgradeModalHint="`, which only ever co-occur in this class's `toString()`.
 * (The sync-service DTO `com.dayoneapp.syncservice.models.Feature` uses `"Feature(name="`
 * and adds `", trial="`; the DB model `DbFeature` has no `toString()`.)
 *
 * Verified against `analysis/dayone/smali/classes3/w4g.smali:860`:
 *
 * ```smali
 * .method public final toString()Ljava/lang/String;
 *     const-string v1, "Feature(type="
 *     const-string v1, ", limit="
 *     const-string v1, ", isEnabled="
 *     const-string v2, ", canUpgrade="
 *     const-string v1, ", upgradeModalHint="
 * ```
 */
object FeatureValueClassFingerprint : Fingerprint(
    // Exact smali bitmask: `.method public final toString()Ljava/lang/String;`.
    name = "toString",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "Ljava/lang/String;",
    parameters = emptyList(),
    strings = listOf(
        "Feature(type=",
        ", limit=",
        ", isEnabled=",
        ", canUpgrade=",
        ", upgradeModalHint=",
    ),
)

/**
 * Matches the constructor of the `Feature` value class located by
 * [FeatureValueClassFingerprint]: `(n7g, long, boolean, boolean, String)`.
 *
 * Every `Feature` instance is built through this constructor — the DB mapper
 * (`o6g.a(DbFeature, n7g)`), the default-entitlement path (`z6g.m(n7g)`, via the
 * synthetic `(Ln7g;JZ)V` constructor which delegates here) and the copy helper
 * (`w4g.a(w4g)`). Patching the constructor (instead of the tiny getters `e()`/`c()`/
 * `b()`, which R8 may inline) covers features that have no DB row yet.
 *
 * Field map from the smali: `a:Ln7g` = type, `b:J` = limit (`c()`), `c:Z` = isEnabled
 * (`e()`), `d:Z` = canUpgrade (`b()`), `e:Ljava/lang/String;` = upgradeModalHint.
 *
 * Verified against `analysis/dayone/smali/classes3/w4g.smali:40`:
 *
 * ```smali
 * .method public constructor <init>(Ln7g;JZZLjava/lang/String;)V
 *     .registers 7
 *     invoke-virtual {p1}, Ljava/lang/Object;->getClass()Ljava/lang/Class;
 *     invoke-direct {p0}, Ljava/lang/Object;-><init>()V
 *     iput-object p1, p0, Lw4g;->a:Ln7g;
 *     iput-wide p2, p0, Lw4g;->b:J
 *     iput-boolean p4, p0, Lw4g;->c:Z
 *     iput-boolean p5, p0, Lw4g;->d:Z
 *     iput-object p6, p0, Lw4g;->e:Ljava/lang/String;
 *     return-void
 * .end method
 * ```
 *
 * The `n7g` enum parameter is R8-obfuscated, so `parameters` matches it as `"L"` (any
 * object type). The ordered instructions filters reproduce the exact field-store
 * sequence (`iput-wide J`, `iput-boolean Z`, `iput-boolean Z`, `iput-object String`),
 * which excludes the synthetic `(Ln7g;JZ)V` constructor and every other constructor in
 * the class.
 */
object FeatureValueCtorFingerprint : Fingerprint(
    classFingerprint = FeatureValueClassFingerprint,
    name = "<init>",
    // Exact smali bitmask: `.method public constructor <init>(...)V`.
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.CONSTRUCTOR),
    returnType = "V",
    // `n7g` is R8-obfuscated: match any object type ("L" -> STARTS_WITH).
    parameters = listOf("L", "J", "Z", "Z", "Ljava/lang/String;"),
    filters = listOf(
        // Ordered: constructor body — limit, isEnabled, canUpgrade, upgradeModalHint.
        fieldAccess(opcode = Opcode.IPUT_WIDE, definingClass = "this", type = "J"),
        fieldAccess(opcode = Opcode.IPUT_BOOLEAN, definingClass = "this", type = "Z"),
        fieldAccess(opcode = Opcode.IPUT_BOOLEAN, definingClass = "this", type = "Z"),
        fieldAccess(
            opcode = Opcode.IPUT_OBJECT,
            definingClass = "this",
            type = "Ljava/lang/String;",
        ),
    ),
)

/**
 * Locates the R8-obfuscated `FeatureFlag` value class (`Ll5g;` in 2026.25, source
 * `FeatureFlag.kt`) through the literals of its Kotlin data-class `toString()`.
 *
 * No obfuscated name is referenced: the class is identified by the exact literals
 * `"FeatureFlag(feature="`, `", title="`, `", isLabsFeature="`, `", enabled="`,
 * `", helpUrl="` and `", isFull="`, which only co-occur in this class's `toString()`.
 * (`DbFeatureFlag.toString()` is `public` without `final`, starts with `"DbFeatureFlag(id="`
 * and has no `", enabled="`; `ToggleFeatureFlag(feature=` differs at the start of the
 * literal; `RemoteFeatureFlag(id=` has no `", enabled="`/`", isFull="`.)
 *
 * Verified against `analysis/dayone/smali/classes/l5g.smali:1179`:
 *
 * ```smali
 * .method public final toString()Ljava/lang/String;
 *     const-string v1, "FeatureFlag(feature="
 *     const-string v1, ", title="
 *     const-string v1, ", isLabsFeature="
 *     const-string v1, ", enabled="
 *     const-string v1, ", helpUrl="
 *     const-string v1, ", isFull="
 * ```
 */
object FeatureFlagClassFingerprint : Fingerprint(
    // Exact smali bitmask: `.method public final toString()Ljava/lang/String;`.
    name = "toString",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "Ljava/lang/String;",
    parameters = emptyList(),
    strings = listOf(
        "FeatureFlag(feature=",
        ", title=",
        ", isLabsFeature=",
        ", enabled=",
        ", helpUrl=",
        ", isFull=",
    ),
)

/**
 * Matches `FeatureFlag.isEnabled()` — the effective boolean of a Day One remote feature
 * flag (`enabled` override when non-null, otherwise `feature.enabledDefault`).
 *
 * Every `m5g.d(u4g)` / `m5g.c(u4g)` (parent-aware) / `m5g.f(u4g)` (Flow) check resolves
 * an `l5g` from the `p5g` map and calls this method (`m5g.e(u4g, l5g)`:
 * `l5g.e() && (parent == null || !l5g.g() || c(parent))`). The map contains an entry for
 * every `u4g` enum value (built from `u4g.getEntries()` and rebuilt from the DB table),
 * so forcing this to `true` turns on every flag, including `AI_FEATURES`, the `AI_*`
 * flags, and `SUPERWALL_GRANULAR_ENTITLEMENTS`.
 *
 * Within the class, `e()Z` is distinguished from `g()Z` (which is also `public final
 * ()Z` but only reads the `isLabsFeature` `Z` field) by the ordered shape of its body:
 * `iget-object ...->Ljava/lang/Boolean;` → `Boolean.booleanValue()` → `move-result`
 * → `u4g.getEnabledDefault()`.
 *
 * Verified against `analysis/dayone/smali/classes/l5g.smali:759`:
 *
 * ```smali
 * .method public final e()Z
 *     .registers 2
 *     iget-object v0, p0, Ll5g;->d:Ljava/lang/Boolean;
 *     if-eqz v0, :cond_9
 *     invoke-virtual {v0}, Ljava/lang/Boolean;->booleanValue()Z
 *     move-result p0
 *     return p0
 *     :cond_9
 *     iget-object p0, p0, Ll5g;->a:Lu4g;
 *     invoke-virtual {p0}, Lu4g;->getEnabledDefault()Z
 *     move-result p0
 *     return p0
 * .end method
 * ```
 */
object FeatureFlagEnabledFingerprint : Fingerprint(
    classFingerprint = FeatureFlagClassFingerprint,
    // Exact smali bitmask: `.method public final e()Z`.
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "Z",
    parameters = emptyList(),
    filters = listOf(
        // Ordered: the `enabled` override field, its Boolean.booleanValue() branch,
        // then the enum default getter (`getEnabledDefault` is a readable u4g getter).
        fieldAccess(
            opcode = Opcode.IGET_OBJECT,
            definingClass = "this",
            type = "Ljava/lang/Boolean;",
        ),
        methodCall(definingClass = "Ljava/lang/Boolean;", name = "booleanValue"),
        opcode(Opcode.MOVE_RESULT, InstructionLocation.MatchAfterImmediately()),
        methodCall(name = "getEnabledDefault"),
    ),
)

/**
 * Matches the app's cached subscription-tier getter (`AppPrefsWrapper.a()`; the class
 * name `com.dayoneapp.dayone.utils.e` and the method name `a` are R8-shortened, so
 * neither is used as an anchor).
 *
 * The method reads the `"premium_account"` SharedPreferences entry, Gson-decodes the
 * stored `SyncAccountInfo$User$FeatureBundle` and returns its
 * `getSubscriptionType()`, falling back to `SubscriptionType.UNKNOWN` when the pref is
 * absent. Patching it to `GOLD` covers the pre-login / no-account state where no
 * bundle exists and the [FeatureBundleGetSubscriptionTypeFingerprint] patch would
 * otherwise never run (`e.a() == SubscriptionType.GOLD` gates such as `ck10`,
 * `t0`, `t9o`/`StartSheetItem` would stay closed).
 *
 * Anchors: `public static ()` returning `SubscriptionType`, the `"premium_account"`
 * literal and the call to the readable `FeatureBundle.getSubscriptionType()`. The only
 * other static no-arg method with that return type and that literal is in the same
 * class (`G0`/`Z1`/`s2`/`d4`/`P4` do not call `getSubscriptionType()`); `xpm.b` also
 * touches `"premium_account"` but is an instance `final` method with two parameters.
 *
 * Verified against `analysis/dayone/smali/classes/com/dayoneapp/dayone/utils/e.smali:7216`:
 *
 * ```smali
 * .method public static a()Lcom/dayoneapp/dayone/main/subscriptions/SubscriptionType;
 *     .registers 3
 *     invoke-static {}, Lcom/dayoneapp/dayone/utils/e;->G0()Lcom/dayoneapp/dayone/utils/b;
 *     move-result-object v0
 *     const-string v1, "premium_account"
 *     invoke-virtual {v0, v1}, Lcom/dayoneapp/dayone/utils/b;->H(Ljava/lang/String;)Ljava/lang/String;
 *     ...
 *     invoke-virtual {v0}, Lcom/dayoneapp/dayone/domain/models/account/SyncAccountInfo$User$FeatureBundle;->getSubscriptionType()Lcom/dayoneapp/dayone/main/subscriptions/SubscriptionType;
 *     move-result-object v0
 *     ...
 *     sget-object v0, Lcom/dayoneapp/dayone/main/subscriptions/SubscriptionType;->UNKNOWN:...
 *     return-object v0
 * .end method
 * ```
 */
object CurrentSubscriptionTypeFingerprint : Fingerprint(
    // Exact smali bitmask: `.method public static a()` — no final.
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "Lcom/dayoneapp/dayone/main/subscriptions/SubscriptionType;",
    parameters = emptyList(),
    filters = listOf(
        // Ordered: the "premium_account" preference read, then the bundle's tier getter.
        string("premium_account"),
        methodCall(
            definingClass = "Lcom/dayoneapp/dayone/domain/models/account/SyncAccountInfo\$User\$FeatureBundle;",
            name = "getSubscriptionType",
        ),
    ),
)
