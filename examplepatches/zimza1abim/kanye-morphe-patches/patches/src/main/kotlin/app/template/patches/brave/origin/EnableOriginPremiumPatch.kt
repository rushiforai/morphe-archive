package app.template.patches.brave.origin

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.template.patches.brave.braveCompatibility
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.MethodParameter
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation

private const val LOCAL_STATE_PREFS =
    "Lorg/chromium/chrome/browser/prefs/LocalStatePrefs;"
private const val PREF_SERVICE = "Lorg/chromium/components/prefs/PrefService;"
private const val PROFILE = "Lorg/chromium/chrome/browser/profiles/Profile;"
private const val CALLBACK = "Lorg/chromium/base/Callback;"
private const val ORIGIN_PURCHASE_VALIDATED_PREF = "brave.origin.purchase_validated"
private const val ORIGIN_POLICIES_WERE_ENFORCED_PREF = "brave.origin.policies_were_enforced"
private const val ORIGIN_SUBSCRIPTION_ACTIVE_PREF = "brave.origin.subscription_active_android"
private const val ORIGIN_CACHE_BOOL = "brave_origin_credential_summary_cached"
private const val ORIGIN_HELPER = "morpheEnableOriginPremium"

/** LocalStatePrefs.a(): the local-state PrefService, or null until native prefs are loaded. */
internal object OriginLocalStatePrefsGetterFingerprint : Fingerprint(
    definingClass = LOCAL_STATE_PREFS,
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = PREF_SERVICE,
    parameters = emptyList(),
)

/** PrefService setBoolean(String, boolean): the only (String, Z)V method on the class. */
internal object OriginPrefServiceSetBooleanFingerprint : Fingerprint(
    definingClass = PREF_SERVICE,
    returnType = "V",
    parameters = listOf("Ljava/lang/String;", "Z"),
)

/** LocalStatePrefs.setNativePrefsLoaded(): called once native local-state prefs are ready. */
internal object OriginLocalStatePrefsLoadedFingerprint : Fingerprint(
    definingClass = LOCAL_STATE_PREFS,
    name = "setNativePrefsLoaded",
    returnType = "V",
    parameters = emptyList(),
)

/**
 * getIsCredentialSummaryActiveCached(): the synchronous "Origin is active" cache read from
 * SharedPreferences. Only this no-arg boolean reader spells the cache key.
 */
internal object OriginCredentialSummaryCachedFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "Z",
    parameters = emptyList(),
    strings = listOf(ORIGIN_CACHE_BOOL),
)

/**
 * getIsSubscriptionActive(Profile): reads the Play Store subscription flag. The sibling
 * isFetchingCredentials has the same signature and pref, so pin the method's own log message.
 */
internal object OriginSubscriptionActiveFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "Z",
    parameters = listOf(PROFILE),
    strings = listOf(ORIGIN_SUBSCRIPTION_ACTIVE_PREF, "getIsSubscriptionActive prefs are unavailable"),
)

/**
 * requestCredentialSummary(Profile, Callback): asks the native SKUs store for the Origin
 * credential summary and reports whether the subscription is active.
 */
internal object OriginRequestCredentialSummaryFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "V",
    parameters = listOf(PROFILE, CALLBACK),
    strings = listOf("requestCredentialSummary profile is null or destroyed"),
)

@Suppress("unused")
val braveEnableOriginPremiumPatch = bytecodePatch(
    name = "Brave enable Origin premium",
    description = "Unlocks Brave Origin without a subscription and applies its policies.",
    default = true,
) {
    compatibleWith(braveCompatibility())

    execute {
        // ── 1. Native purchase state ─────────────────────────────────────────────────────
        // BraveOriginPolicyManager::IsPurchased() falls back to the local-state
        // `brave.origin.purchase_validated` pref, which gates policy loading and the native
        // settings handler (get/set policy value). Marking it validated (and policies as
        // previously enforced) at the moment native local-state prefs become available makes
        // Origin active from browser start, before the async SKU check runs.
        val getter = OriginLocalStatePrefsGetterFingerprint.matchAll(1..1).single().method
        val setter = OriginPrefServiceSetBooleanFingerprint.matchAll(1..1).single().method
        val setBoolean = "$PREF_SERVICE->${setter.name}(Ljava/lang/String;Z)V"
        val loaded = OriginLocalStatePrefsLoadedFingerprint.matchAll(1..1).single()
        if (loaded.classDef.methods.any { it.name == ORIGIN_HELPER }) {
            throw PatchException("Brave Origin helper already present")
        }

        val helper = MutableMethod(
            ImmutableMethod(
                loaded.classDef.type,
                ORIGIN_HELPER,
                emptyList<MethodParameter>(),
                "V",
                AccessFlags.PRIVATE.value or AccessFlags.STATIC.value,
                null,
                null,
                ImmutableMethodImplementation(3, emptyList(), emptyList(), emptyList()),
            ),
        )
        helper.addInstructions(
            0,
            """
                invoke-static {}, ${getter.definingClass}->${getter.name}()${getter.returnType}
                move-result-object v0
                if-eqz v0, :done
                const/4 v2, 0x1
                const-string v1, "$ORIGIN_PURCHASE_VALIDATED_PREF"
                invoke-virtual {v0, v1, v2}, $setBoolean
                const-string v1, "$ORIGIN_POLICIES_WERE_ENFORCED_PREF"
                invoke-virtual {v0, v1, v2}, $setBoolean
                :done
                return-void
            """,
        )
        loaded.classDef.methods.add(helper)

        val loadedMethod = loaded.method
        val loadedImpl = loadedMethod.implementation
            ?: throw PatchException("LocalStatePrefs.setNativePrefsLoaded has no implementation")
        // On 1.101.x the method first sets its loaded flag, which LocalStatePrefs.a() checks.
        // Run after that store so the getter returns the PrefService instead of null.
        var insertIndex = 0
        for ((index, instruction) in loadedImpl.instructions.withIndex()) {
            val field = ((instruction as? ReferenceInstruction)?.reference as? FieldReference)
            if (instruction.opcode == Opcode.SPUT_BOOLEAN &&
                field?.definingClass == loaded.classDef.type
            ) {
                insertIndex = index + 1
                break
            }
        }
        loadedMethod.addInstructions(
            insertIndex,
            "invoke-static {}, ${loaded.classDef.type}->$ORIGIN_HELPER()V",
        )

        // ── 2. Java subscription checks ───────────────────────────────────────────────────
        // The settings entry and Origin prefs screen branch on the Java-side subscription
        // state. Report an active subscription and a cached credential summary so they open
        // the Origin settings instead of the purchase plans activity.
        val cached = OriginCredentialSummaryCachedFingerprint.matchAll(1..1).single().method
        requireReturnRegister(cached, "credential summary cache")
        cached.addInstructions(
            0,
            """
                const/4 v0, 0x1
                return v0
            """,
        )

        val active = OriginSubscriptionActiveFingerprint.matchAll(1..1).single().method
        requireReturnRegister(active, "subscription active")
        active.addInstructions(
            0,
            """
                const/4 v0, 0x1
                return v0
            """,
        )

        val summary = OriginRequestCredentialSummaryFingerprint.matchAll(1..1).single().method
        val summaryImpl = summary.implementation
            ?: throw PatchException("Origin credential summary request has no code")
        if (!AccessFlags.STATIC.isSet(summary.accessFlags)) {
            throw PatchException("Origin credential summary request is not static")
        }
        if (summaryImpl.registerCount < 1) {
            throw PatchException("Origin credential summary request has no local register")
        }
        summary.addInstructions(
            0,
            """
                if-eqz p1, :origin_done
                sget-object v0, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;
                invoke-interface {p1, v0}, $CALLBACK->onResult(Ljava/lang/Object;)V
                :origin_done
                return-void
            """,
        )
    }
}

private fun requireReturnRegister(method: MutableMethod, label: String) {
    val impl = method.implementation ?: throw PatchException("$label has no implementation")
    if (impl.registerCount < 1) {
        throw PatchException("$label has no register")
    }
}
