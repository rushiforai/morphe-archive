// Based on dh6k/morphe-patches (GPL-3.0), https://github.com/dh6k/morphe-patches:
// patches/src/main/kotlin/app/morphe/patches/brave/MockBraveOriginPremiumPatch.kt.
// Modified for Heval's Morphe Patches on 2026-08-19: the preference defaults, switch list and gate changes,
// reworked since for newer versions with checked instruction helpers.

package app.template.patches.brave

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.StringComparisonType
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.removeInstruction
import app.morphe.patcher.extensions.InstructionExtensions.removeInstructions
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import app.morphe.patcher.string
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.getFreeRegisterProvider
import app.morphe.patcher.util.returnEarly
import app.template.patches.shared.Constants.COMPATIBILITY_BRAVE
import app.template.patches.shared.addInstructionsAtControlFlowLabelChecked
import app.template.patches.shared.addInstructionsChecked
import app.template.patches.shared.addInstructionsWithLabelsChecked
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableMethodReference
import org.w3c.dom.Element

// SharedPreferences key prefix for feature disable flags written by the preference change
// listener and read by the feature gatekeeper methods. Key: "brave_origin_off_<policyKey>",
// value: true = user disabled this feature.
private const val PREF_PREFIX = "brave_origin_off_"

// Sets XML defaultValue="true" on all Origin preference switches so they display as ON
// before the binder runs (the binder skips the native read, step 8). Fails when the
// preferences file or any switch is missing. Ported from dh6k's EnableBraveOriginResourcePatch.
private val braveOriginResourcePatch = resourcePatch(
    name = "Brave Origin Resource Defaults",
    description = "Turns the Brave Origin switches on by default.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_BRAVE)
    execute {
        val switches = listOf(
            "rewards_switch",
            "privacy_preserving_analytics_switch",
            "email_aliases_switch",
            "leo_ai_switch",
            "news_switch",
            "statistics_reporting_switch",
            "vpn_switch",
            "wallet_switch",
            "web_discovery_project_switch",
        )
        // The preferences XML filename is obfuscated and changes between Brave versions.
        // Find the correct file by scanning all res/xml/*.xml files for the rewards switch key.
        // morphe-patcher 2.0.0 decodes resources on request, so res/xml holds nothing until
        // decode() has decoded the files to scan. Exactly one file must hold it, and every
        // switch below must sit in it once: an upstream XML change fails here instead of
        // applying as a silent no-op.
        val rewardsKey = Regex("""\bkey="rewards_switch"""")
        val candidates = decode("res/xml/*.xml").filter { path -> rewardsKey.containsMatchIn(get(path).readText()) }.toList()
        val targetPath = candidates.singleOrNull()
            ?: throw PatchException(
                "Expected one res/xml file with key=\"rewards_switch\" (the Brave Origin preferences), " +
                    "found ${candidates.size}: $candidates",
            )

        document(targetPath).use { doc ->
            val elements = doc.getElementsByTagName("*")
            val byKey = (0 until elements.length)
                .mapNotNull { elements.item(it) as? Element }
                .groupBy { node ->
                    node.getAttribute("android:key").takeIf { it.isNotEmpty() } ?: node.getAttribute("key")
                }
            switches.forEach { key ->
                val node = byKey[key]?.singleOrNull()
                    ?: throw PatchException(
                        "$targetPath: expected one element with key \"$key\", found ${byKey[key]?.size ?: 0}",
                    )
                // A switch without a default is off, so a missing attribute is added as on too.
                val attribute = if (node.hasAttribute("defaultValue") && !node.hasAttribute("android:defaultValue")) {
                    "defaultValue"
                } else {
                    "android:defaultValue"
                }
                node.setAttribute(attribute, "true")
            }
        }
    }
}

// TwoStatePreference.setChecked(Z)V (renamed by R8; the switch class extends it directly or via
// SwitchPreferenceCompat): walking up from the switch class, the (Z)V method that first reads an
// own boolean field and later stores its argument into that same field (setDisableDependentsState
// only stores). Exactly one such method in the chain, or the patch fails.
private fun twoStateSetChecked(switchClass: String): MethodReference {
    val candidates = mutableListOf<MethodReference>()
    var type: String? = switchClass
    while (type != null && type != "Landroidx/preference/Preference;") {
        val classDef = classDefByOrNull(type) ?: break
        classDef.methods.filter { method ->
            method.returnType == "V" && method.parameterTypes.map(CharSequence::toString) == listOf("Z") &&
                AccessFlags.STATIC.isSet(method.accessFlags).not() && method.implementation != null
        }.forEach { method ->
            val instructions = method.implementation!!.instructions.toList()
            val argument = method.implementation!!.registerCount - 1
            val readField = ((instructions.firstOrNull() as? ReferenceInstruction)
                ?.takeIf { instructions.first().opcode == Opcode.IGET_BOOLEAN }?.reference as? FieldReference)
                ?.takeIf { it.definingClass == type }
                ?: return@forEach
            val storesArgument = instructions.any { instruction ->
                instruction.opcode == Opcode.IPUT_BOOLEAN &&
                    (instruction as TwoRegisterInstruction).registerA == argument &&
                    ((instruction as ReferenceInstruction).reference as FieldReference).let {
                        it.definingClass == readField.definingClass && it.name == readField.name
                    }
            }
            if (storesArgument) candidates += ImmutableMethodReference(type, method.name, listOf("Z"), "V")
        }
        type = classDef.superclass
    }
    return candidates.singleOrNull()
        ?: throw PatchException("Expected one setChecked(Z)V above $switchClass, found ${candidates.size}: $candidates")
}

@Suppress("unused")
val braveOriginPatch = bytecodePatch(
    name = "Brave Origin",
    description = "Unlocks Brave Origin.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_BRAVE)

    dependsOn(braveOriginResourcePatch)

    execute {
        // ── 1. ei2.c(Profile) → true (subscription active) ────────────────────────────
        // The log message is reworded between releases ("profile is null" in 1.95,
        // "prefs are unavailable" in 1.96); only its method-name prefix is stable. The prefix
        // also keeps this from matching the token check (step 2), which reads the same pref key.
        Fingerprint(
            returnType = "Z",
            parameters = listOf("Lorg/chromium/chrome/browser/profiles/Profile;"),
            strings = listOf(string("brave.origin.subscription_active_android", StringComparisonType.CONTAINS)),
            filters = listOf(string("getIsSubscriptionActive", StringComparisonType.STARTS_WITH)),
        ).method.returnEarly(true)

        // ── 2. ei2.d(Profile) → true (has valid subscription tokens) ─────────────────
        val hasValidSubscriptionTokensFingerprint = Fingerprint(
            returnType = "Z",
            parameters = listOf("Lorg/chromium/chrome/browser/profiles/Profile;"),
            strings = listOf(
                string("brave.origin.order_id_android", StringComparisonType.CONTAINS),
                string("brave.origin.purchase_token_android", StringComparisonType.CONTAINS),
            ),
        )
        hasValidSubscriptionTokensFingerprint.method.returnEarly(true)

        // ── 3. ei2.b() → true (credential summary cached) ───────────────────────────
        Fingerprint(
            returnType = "Z",
            parameters = emptyList(),
            strings = listOf(string("brave_origin_credential_summary_cached", StringComparisonType.CONTAINS)),
        ).method.returnEarly(true)

        // ── 4. a(Profile, String) / a(String, Profile) → skip (write package/product id) ─
        // 1.95.104 swapped the parameter order to (String, Profile); match either order and
        // let the fingerprint pick the method that holds both pref keys.
        Fingerprint(
            returnType = "V",
            parameters = listOf(
                "Ljava/lang/String;",
                "Lorg/chromium/chrome/browser/profiles/Profile;",
            ),
            strings = listOf(
                string("brave.origin.package_name_android", StringComparisonType.CONTAINS),
                string("brave.origin.product_id_android", StringComparisonType.CONTAINS),
            ),
        ).method.returnEarly()

        // ── 4b. showOriginSettingsForRestart() → no-op ──────────────────────────────
        Fingerprint(
            definingClass = "Lorg/chromium/chrome/browser/brave_origin/BraveOriginSettingsLauncherHelper;",
            name = "showOriginSettingsForRestart",
            returnType = "V",
            parameters = emptyList(),
        ).method.returnEarly()

        // ── 5. ei2.f(Profile, Callback) → fire TRUE immediately ─────────────────────
        // 1.96 reworded the null-profile log ("... profile is null or destroyed") and moved it
        // after the SkusService check, so match it by prefix and in any position.
        Fingerprint(
            returnType = "V",
            parameters = listOf(
                "Lorg/chromium/chrome/browser/profiles/Profile;",
                "Lorg/chromium/base/Callback;",
            ),
            strings = listOf(
                string("SkusService is null, cannot request credential summary", StringComparisonType.CONTAINS),
            ),
            filters = listOf(string("requestCredentialSummary profile is null", StringComparisonType.STARTS_WITH)),
        ).method.addInstructionsChecked(
            0,
            """
                sget-object p0, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;
                invoke-interface {p1, p0}, Lorg/chromium/base/Callback;->onResult(Ljava/lang/Object;)V
                return-void
            """,
        )

        // ── 6. Origin preferences setup: force ei2.d call-site result = false ────────
        val validSubscriptionClass = hasValidSubscriptionTokensFingerprint.originalClassDef.type
        val validSubscriptionMethod = hasValidSubscriptionTokensFingerprint.originalMethod?.name
            ?: error("Failed to resolve Brave Origin credential predicate")
        val q4Fingerprint = Fingerprint(
            definingClass = ORIGIN_PREFERENCES_CLASS,
            returnType = "V",
            parameters = listOf("Ljava/lang/String;", "Landroid/os/Bundle;"),
            filters = listOf(
                methodCall(
                    definingClass = validSubscriptionClass,
                    name = validSubscriptionMethod,
                    parameters = listOf("Lorg/chromium/chrome/browser/profiles/Profile;"),
                    returnType = "Z",
                ),
            ),
        )
        val validCheckIndex = q4Fingerprint.instructionMatches.first().index
        val resultReg = q4Fingerprint.method
            .getInstruction<OneRegisterInstruction>(validCheckIndex + 1).registerA
        q4Fingerprint.method.addInstructionsChecked(validCheckIndex + 2, "const/4 v$resultReg, 0x0")

        // ── 6b. Origin preferences setup: disable restart prompt loop ────────────────
        val q4RestartPromptFingerprint = Fingerprint(
            definingClass = ORIGIN_PREFERENCES_CLASS,
            returnType = "V",
            parameters = listOf("Ljava/lang/String;", "Landroid/os/Bundle;"),
            filters = listOf(
                string("show_restart_prompt"),
                opcode(Opcode.IPUT_BOOLEAN),
            ),
        )
        val j0PutIndex = q4RestartPromptFingerprint.instructionMatches[1].index
        val j0PutReg = q4RestartPromptFingerprint.method
            .getInstruction<TwoRegisterInstruction>(j0PutIndex).registerA
        q4RestartPromptFingerprint.method.addInstructionsChecked(j0PutIndex, "const/4 v$j0PutReg, 0x0")

        // ── 7. Preference change listener: persist toggle state + show snackbar ──────
        //
        //  Strategy: use Android SharedPreferences (SDK-only, no defpackage.* refs).
        //  Key: "brave_origin_off_<policyKey>", value: true = feature disabled.
        //  For *Disabled keys (Rewards/News/VPN/Wallet): store !switchValue
        //    → switch OFF means disabled = true.
        //  For *Enabled keys (P3A/Stats/WebDisc/AiChat): store !switchValue too
        //    → we normalize all keys as "off=true means feature disabled".
        //
        //  The 4 gatekeeper classes (hk2/ke2/rs2/vp2) are patched below to read
        //  these SharedPreferences values and return true when key is true.
        //
        //  Obfuscated method and field names change between Brave versions. Resolve
        //  them from stable switch/policy strings and the original listener bytecode.
        val policyKeyFingerprint = Fingerprint(
            definingClass = ORIGIN_PREFERENCES_CLASS,
            returnType = "Ljava/lang/String;",
            parameters = listOf("Ljava/lang/String;"),
            strings = listOf(
                string("rewards_switch", StringComparisonType.CONTAINS),
                string("BraveRewardsDisabled", StringComparisonType.CONTAINS),
                string("wallet_switch", StringComparisonType.CONTAINS),
                string("BraveWalletDisabled", StringComparisonType.CONTAINS),
            ),
        )
        val policyKeyMethod = policyKeyFingerprint.originalMethod

        val d1Fingerprint = Fingerprint(
            definingClass = ORIGIN_PREFERENCES_CLASS,
            returnType = "Z",
            parameters = listOf("Landroidx/preference/Preference;", "Ljava/lang/Object;"),
            filters = listOf(methodCall(policyKeyMethod)),
        )
        val d1Instructions = d1Fingerprint.originalMethod.implementation!!.instructions
        val lockField = d1Instructions
            .first { it.opcode == Opcode.IGET_BOOLEAN }
            .let { (it as ReferenceInstruction).reference as FieldReference }
        val preferenceKeyField = d1Instructions
            .first { instruction ->
                if (instruction.opcode != Opcode.IGET_OBJECT) return@first false
                val reference = (instruction as ReferenceInstruction).reference as? FieldReference
                    ?: return@first false
                reference.definingClass == "Landroidx/preference/Preference;" &&
                    reference.type == "Ljava/lang/String;"
            }
            .let { (it as ReferenceInstruction).reference as FieldReference }

        // The restart snackbar: p5()V up to 1.97, R4(II)V since 1.98 (title and message string
        // ids). R4 has other callers with other ids (the 1.98 "Ready to activate" snackbar), so
        // the ids are read from this method's own call site, never hard-coded: they change per
        // build.
        val restartPromptInstructions = OriginRestartPromptFingerprint.originalMethod
            .implementation!!.instructions.toList()
        val restartPromptCalls = restartPromptInstructions.withIndex().filter { (_, instruction) ->
            val call = (instruction as? ReferenceInstruction)?.reference as? MethodReference
            call?.definingClass == ORIGIN_PREFERENCES_CLASS && call.returnType == "V"
        }
        val (restartPromptCallIndex, restartPromptCall) = restartPromptCalls.singleOrNull()
            ?: throw PatchException(
                "Expected one $ORIGIN_PREFERENCES_CLASS void call next to \"Failed to set policy " +
                    "value for \", found ${restartPromptCalls.size}",
            )
        val restartPromptMethod = (restartPromptCall as ReferenceInstruction).reference as MethodReference
        val restartPromptParameters = restartPromptMethod.parameterTypes.map(CharSequence::toString)
        val restartPromptIds: List<Int> = when (restartPromptParameters) {
            emptyList<String>() -> emptyList()
            listOf("I", "I") -> {
                // invoke-virtual {this, title, message}: each argument register must be loaded
                // by one of the two literal loads right before the call.
                val invoke = restartPromptCall as FiveRegisterInstruction
                val loads = restartPromptInstructions
                    .subList(maxOf(0, restartPromptCallIndex - 2), restartPromptCallIndex)
                    .filterIsInstance<NarrowLiteralInstruction>()
                listOf(invoke.registerD, invoke.registerE).map { register ->
                    val id = loads.lastOrNull { (it as OneRegisterInstruction).registerA == register }
                        ?.narrowLiteral
                        ?: throw PatchException(
                            "$restartPromptMethod: argument v$register is not loaded by a const " +
                                "right before the restart-prompt call",
                        )
                    if (id ushr 24 != 0x7f) {
                        throw PatchException("$restartPromptMethod: argument 0x${id.toString(16)} is not a resource id")
                    }
                    id
                }
            }
            else -> throw PatchException(
                "Unsupported restart-prompt shape $restartPromptMethod (expected ()V or (II)V)",
            )
        }

        // P3A and the usage ping have no Java gatekeeper (they are native services), so for
        // those two switches the listener also writes the native local-state pref they read.
        // Web Discovery has no Java gatekeeper either, and its native pref is profile-scoped
        // (the Search engines screen's own "send_web_discovery" switch writes it too), so that
        // branch writes it through the profile's PrefService instead of LocalStatePrefs.
        // The listener then reads the pref back and refuses the tap (returns false, so the switch does
        // not move) when the pref did not take the value: "Disable telemetry" keeps the first two off.
        val localStateGetter = LocalStatePrefsGetterFingerprint.originalMethod
        val prefSetBoolean = PrefServiceSetBooleanFingerprint.originalMethod

        // The profile -> PrefService helper (owl.a here; renamed per build), resolved from the
        // Search engines screen's own web-discovery writer, which holds both strings.
        val webDiscoveryReads = Fingerprint(
            strings = listOf(
                string("send_web_discovery", StringComparisonType.CONTAINS),
                string(WEB_DISCOVERY_ENABLED_PREF, StringComparisonType.CONTAINS),
            ),
        ).matchAllOrNull().orEmpty()
        val profilePrefService = webDiscoveryReads.firstNotNullOfOrNull { match ->
            match.method.implementation?.instructions
                ?.mapNotNull { instruction ->
                    val call = (instruction as? ReferenceInstruction)?.reference as? MethodReference
                    if (call?.returnType == PREF_SERVICE_CLASS &&
                        call.parameterTypes.map(CharSequence::toString) == listOf(BROWSER_CONTEXT_HANDLE)
                    ) call else null
                }
                ?.singleOrNull()
        }
        if (webDiscoveryReads.isEmpty() || profilePrefService == null) {
            throw PatchException(
                "No ($BROWSER_CONTEXT_HANDLE)$PREF_SERVICE_CLASS helper next to " +
                    "\"$WEB_DISCOVERY_ENABLED_PREF\" and \"send_web_discovery\"",
            )
        }

        // PrefService has two (String)Z readers of the same shape: the pref's value and "is it managed". The
        // value is the one the Search engines screen shows: its result goes straight into a switch's (Z)V call.
        val prefGetBoolean = webDiscoveryReads.flatMap { match ->
            val code = match.method.implementation?.instructions?.toList().orEmpty()
            fun call(index: Int) = (code.getOrNull(index) as? ReferenceInstruction)?.reference as? MethodReference
            code.indices.mapNotNull { index ->
                val read = call(index)?.takeIf {
                    it.definingClass == PREF_SERVICE_CLASS && it.returnType == "Z" &&
                        it.parameterTypes.map(CharSequence::toString) == listOf("Ljava/lang/String;")
                } ?: return@mapNotNull null
                val result = code.getOrNull(index + 1)?.takeIf { it.opcode == Opcode.MOVE_RESULT } ?: return@mapNotNull null
                val shown = code.getOrNull(index + 2) as? FiveRegisterInstruction ?: return@mapNotNull null
                read.takeIf {
                    shown.opcode == Opcode.INVOKE_VIRTUAL && call(index + 2)?.returnType == "V" &&
                        call(index + 2)?.parameterTypes?.map(CharSequence::toString) == listOf("Z") &&
                        shown.registerD == (result as OneRegisterInstruction).registerA
                }
            }
        }.distinctBy { it.name }.let {
            it.singleOrNull() ?: throw PatchException(
                "Expected one $PREF_SERVICE_CLASS (String)Z whose result the Search engines screen shows, found $it",
            )
        }
        val getBoolean = "${prefGetBoolean.definingClass}->${prefGetBoolean.name}(Ljava/lang/String;)Z"

        // The fragment's Profile field (ChromeBaseSettingsFragment.H0 here; renamed per
        // build): the only Profile-typed field read anywhere on the Origin preferences class.
        val profileField = classDefBy(ORIGIN_PREFERENCES_CLASS).methods.asSequence()
            .flatMap { method -> method.implementation?.instructions?.asSequence() ?: emptySequence() }
            .mapNotNull { (it as? ReferenceInstruction)?.reference as? FieldReference }
            .filter { it.type == PROFILE }
            .distinctBy { "${it.definingClass}->${it.name}" }
            .singleOrNull()
            ?: throw PatchException("$ORIGIN_PREFERENCES_CLASS reads no $PROFILE field")

        d1Fingerprint.method.apply {
            removeInstructions(0, implementation!!.instructions.count())
            addInstructionsWithLabelsChecked(
                0,
                """
                    iget-boolean v0, p0, ${lockField.definingClass}->${lockField.name}:${lockField.type}
                    if-eqz v0, :not_locked
                    const/4 v0, 0x0
                    return v0
                    :not_locked
                    iget-object v0, p1, ${preferenceKeyField.definingClass}->${preferenceKeyField.name}:${preferenceKeyField.type}
                    invoke-static {v0}, ${policyKeyMethod.definingClass}->${policyKeyMethod.name}(Ljava/lang/String;)Ljava/lang/String;
                    move-result-object v0
                    if-eqz v0, :no_key
                    check-cast p2, Ljava/lang/Boolean;
                    invoke-virtual {p2}, Ljava/lang/Boolean;->booleanValue()Z
                    move-result v1
                    xor-int/lit8 v1, v1, 0x1
                    invoke-static {}, Landroid/app/ActivityThread;->currentApplication()Landroid/app/Application;
                    move-result-object v2
                    const-string v3, "$PREF_PREFIX"
                    invoke-virtual {v3, v0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;
                    move-result-object v3
                    invoke-static {v2}, Landroid/preference/PreferenceManager;->getDefaultSharedPreferences(Landroid/content/Context;)Landroid/content/SharedPreferences;
                    move-result-object v2
                    invoke-interface {v2}, Landroid/content/SharedPreferences;->edit()Landroid/content/SharedPreferences${'$'}Editor;
                    move-result-object v2
                    if-nez v1, :write_disabled
                    invoke-interface {v2, v3}, Landroid/content/SharedPreferences${'$'}Editor;->remove(Ljava/lang/String;)Landroid/content/SharedPreferences${'$'}Editor;
                    move-result-object v2
                    goto :write_done
                    :write_disabled
                    invoke-interface {v2, v3, v1}, Landroid/content/SharedPreferences${'$'}Editor;->putBoolean(Ljava/lang/String;Z)Landroid/content/SharedPreferences${'$'}Editor;
                    move-result-object v2
                    :write_done
                    invoke-interface {v2}, Landroid/content/SharedPreferences${'$'}Editor;->apply()V
                    const-string v2, "BraveP3AEnabled"
                    invoke-virtual {v2, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
                    move-result v2
                    if-eqz v2, :check_stats
                    const-string v3, "$P3A_ENABLED_PREF"
                    goto :write_local_state
                    :check_stats
                    const-string v2, "BraveStatsPingEnabled"
                    invoke-virtual {v2, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
                    move-result v2
                    if-eqz v2, :check_web_disc
                    const-string v3, "$STATS_REPORTING_ENABLED_PREF"
                    goto :write_local_state
                    :check_web_disc
                    const-string v2, "BraveWebDiscoveryEnabled"
                    invoke-virtual {v2, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
                    move-result v2
                    if-eqz v2, :native_done
                    iget-object v2, p0, ${profileField.definingClass}->${profileField.name}:${profileField.type}
                    if-eqz v2, :native_done
                    invoke-static {v2}, ${profilePrefService.definingClass}->${profilePrefService.name}($BROWSER_CONTEXT_HANDLE)$PREF_SERVICE_CLASS
                    move-result-object v2
                    if-eqz v2, :native_done
                    const-string v3, "$WEB_DISCOVERY_ENABLED_PREF"
                    goto :write_native
                    :write_local_state
                    invoke-static {}, ${localStateGetter.definingClass}->${localStateGetter.name}()${localStateGetter.returnType}
                    move-result-object v2
                    if-eqz v2, :native_done
                    :write_native
                    xor-int/lit8 v1, v1, 0x1
                    invoke-virtual {v2, v3, v1}, ${prefSetBoolean.definingClass}->${prefSetBoolean.name}(Ljava/lang/String;Z)V
                    invoke-virtual {v2, v3}, $getBoolean
                    move-result v0
                    if-eq v0, v1, :native_done
                    const/4 v0, 0x0
                    return v0
                    :native_done
                    nop
                    :no_key
                    const/4 v0, 0x1
                    return v0
                """,
            )

            // The restart-prompt call goes where the nop marks :native_done. The ids need two
            // free 4-bit locals there; a liveness check on the rewritten body finds them.
            val callIndex = implementation!!.instructions.indexOfFirst { it.opcode == Opcode.NOP }
            if (callIndex < 0) throw PatchException("$ORIGIN_PREFERENCES_CLASS listener: restart-prompt placeholder not found")
            val restartPromptArguments = if (restartPromptIds.isEmpty()) {
                emptyList()
            } else {
                // (Preference, Object)Z on an instance: the last three registers are p0..p2.
                val registerCount = implementation!!.registerCount
                val locals = registerCount - 3
                val freeRegisters = try {
                    getFreeRegisterProvider(
                        callIndex,
                        restartPromptIds.size,
                        (locals until registerCount).toList(),
                    ).let { provider ->
                        restartPromptIds.map { provider.getFreeRegister4Bit() }
                    }
                } catch (e: Exception) {
                    throw PatchException("$ORIGIN_PREFERENCES_CLASS listener has no free local for the restart-prompt ids", e)
                }
                if (freeRegisters.any { it !in 0 until minOf(locals, 16) } || freeRegisters.distinct().size != freeRegisters.size) {
                    throw PatchException("$ORIGIN_PREFERENCES_CLASS listener: $freeRegisters are not distinct free 4-bit locals")
                }
                freeRegisters.zip(restartPromptIds)
            }
            val restartPromptSignature = "${restartPromptMethod.definingClass}->${restartPromptMethod.name}" +
                "(${restartPromptParameters.joinToString("")})V"
            addInstructionsAtControlFlowLabelChecked(
                callIndex,
                restartPromptArguments.joinToString("") { (register, id) -> "const v$register, $id\n" } +
                    "invoke-virtual {${(listOf("p0") + restartPromptArguments.map { "v${it.first}" }).joinToString(", ")}}, " +
                    restartPromptSignature,
            )
            // The nop's label moved to the first inserted instruction; drop the bare nop.
            val nopIndex = callIndex + restartPromptArguments.size + 1
            if (getInstruction(nopIndex).opcode != Opcode.NOP) {
                throw PatchException("$ORIGIN_PREFERENCES_CLASS listener: restart-prompt placeholder moved")
            }
            removeInstruction(nopIndex)
        }

        // ── 8. Switch binder: retain listener assignment, show the real state, skip the policy read ──
        //
        //  The original method already assigns this listener with a valid in-DEX field
        //  reference. Right after that instruction the switch is set from the step-7 key
        //  (checked = feature not turned off) and the method returns, skipping the native
        //  policy read. Without the setChecked the page showed the XML default (on) again
        //  after leaving it, even though the feature stayed off (#263).
        //  The three switches with a native pref (P3A, usage ping, Web Discovery) show that pref instead:
        //  Brave's own Privacy and Search engines screens and "Disable telemetry" change it too. The stored
        //  state is only their fallback while the pref service is not there.
        val b5Fingerprint = Fingerprint(
            definingClass = ORIGIN_PREFERENCES_CLASS,
            returnType = "V",
            parameters = listOf("Ljava/lang/String;"),
            filters = listOf(
                opcode(Opcode.IPUT_OBJECT),
                methodCall(policyKeyMethod),
            ),
        )
        val listenerPutIndex = b5Fingerprint.instructionMatches[0].index
        val policyKeyCallIndex = b5Fingerprint.instructionMatches[1].index
        val binderInstructions = b5Fingerprint.originalMethod.implementation!!.instructions.toList()
        // iput-object listener, switch, Preference->listener: registerB holds the switch.
        val switchReg = (binderInstructions[listenerPutIndex] as TwoRegisterInstruction).registerB
        // The stock policy-key lookup takes the switch key; it must still hold it at the hook.
        val keyReg = (binderInstructions[policyKeyCallIndex] as FiveRegisterInstruction).registerC
        if (binderInstructions.subList(listenerPutIndex + 1, policyKeyCallIndex).any { instruction ->
                instruction.opcode.setsRegister() && (instruction as? OneRegisterInstruction)?.registerA == keyReg
            }
        ) {
            throw PatchException("$ORIGIN_PREFERENCES_CLASS switch binder: key register v$keyReg is overwritten before the policy lookup")
        }
        val setChecked = twoStateSetChecked(
            (binderInstructions.take(listenerPutIndex).lastOrNull {
                it.opcode == Opcode.CHECK_CAST && (it as OneRegisterInstruction).registerA == switchReg
            } as? ReferenceInstruction)
                ?.reference?.toString()
                ?: throw PatchException("$ORIGIN_PREFERENCES_CLASS switch binder: no switch check-cast before the listener store"),
        )
        // The Web Discovery pref hangs on the fragment's Profile: p0 must still be the fragment at the hook.
        val binderLocals = b5Fingerprint.originalMethod.implementation!!.registerCount - 2
        if (AccessFlags.STATIC.isSet(b5Fingerprint.originalMethod.accessFlags) ||
            binderInstructions.take(listenerPutIndex + 1).any { instruction ->
                instruction.opcode.setsRegister() && (instruction as? OneRegisterInstruction)?.registerA == binderLocals
            }
        ) {
            throw PatchException("$ORIGIN_PREFERENCES_CLASS switch binder: the fragment is not in p0 at the listener store")
        }
        // The method returns after the hook, so every local but the switch is dead there.
        val (prefsReg, prefKeyReg, valueReg) = (0 until minOf(16, binderLocals))
            .filter { it != switchReg && it != keyReg }
            .take(3)
            .also { if (it.size < 3) throw PatchException("$ORIGIN_PREFERENCES_CLASS switch binder: no three free 4-bit registers") }
        b5Fingerprint.method.addInstructionsWithLabelsChecked(
            listenerPutIndex + 1,
            """
                invoke-static {v$keyReg}, ${policyKeyMethod.definingClass}->${policyKeyMethod.name}(Ljava/lang/String;)Ljava/lang/String;
                move-result-object v$prefKeyReg
                if-eqz v$prefKeyReg, :binder_done
                const-string v$valueReg, "BraveP3AEnabled"
                invoke-virtual {v$valueReg, v$prefKeyReg}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
                move-result v$valueReg
                if-eqz v$valueReg, :binder_stats
                const-string v$valueReg, "$P3A_ENABLED_PREF"
                goto :binder_local_state
                :binder_stats
                const-string v$valueReg, "BraveStatsPingEnabled"
                invoke-virtual {v$valueReg, v$prefKeyReg}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
                move-result v$valueReg
                if-eqz v$valueReg, :binder_web_discovery
                const-string v$valueReg, "$STATS_REPORTING_ENABLED_PREF"
                :binder_local_state
                invoke-static {}, ${localStateGetter.definingClass}->${localStateGetter.name}()${localStateGetter.returnType}
                move-result-object v$prefsReg
                goto :binder_native
                :binder_web_discovery
                const-string v$valueReg, "BraveWebDiscoveryEnabled"
                invoke-virtual {v$valueReg, v$prefKeyReg}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
                move-result v$valueReg
                if-eqz v$valueReg, :binder_stored
                iget-object v$prefsReg, p0, ${profileField.definingClass}->${profileField.name}:${profileField.type}
                if-eqz v$prefsReg, :binder_stored
                invoke-static {v$prefsReg}, ${profilePrefService.definingClass}->${profilePrefService.name}($BROWSER_CONTEXT_HANDLE)$PREF_SERVICE_CLASS
                move-result-object v$prefsReg
                const-string v$valueReg, "$WEB_DISCOVERY_ENABLED_PREF"
                :binder_native
                if-eqz v$prefsReg, :binder_stored
                invoke-virtual {v$prefsReg, v$valueReg}, $getBoolean
                move-result v$valueReg
                goto :binder_show
                :binder_stored
                const-string v$valueReg, "$PREF_PREFIX"
                invoke-virtual {v$valueReg, v$prefKeyReg}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;
                move-result-object v$prefKeyReg
                invoke-static {}, Landroid/app/ActivityThread;->currentApplication()Landroid/app/Application;
                move-result-object v$prefsReg
                invoke-static {v$prefsReg}, Landroid/preference/PreferenceManager;->getDefaultSharedPreferences(Landroid/content/Context;)Landroid/content/SharedPreferences;
                move-result-object v$prefsReg
                const/4 v$valueReg, 0x0
                invoke-interface {v$prefsReg, v$prefKeyReg, v$valueReg}, Landroid/content/SharedPreferences;->getBoolean(Ljava/lang/String;Z)Z
                move-result v$valueReg
                xor-int/lit8 v$valueReg, v$valueReg, 0x1
                :binder_show
                invoke-virtual {v$switchReg, v$valueReg}, ${setChecked.definingClass}->${setChecked.name}(Z)V
                :binder_done
                return-void
            """,
        )

        // ── 9. Gatekeeper patches: read SharedPreferences to enforce feature state ────
        //
        //  hk2.a(Profile) = Rewards disabled check  → key: brave_origin_off_BraveRewardsDisabled
        //  ke2.a(Profile) = News    disabled check  → key: brave_origin_off_BraveNewsDisabled
        //  rs2.a(Profile) = Wallet  disabled check  → key: brave_origin_off_BraveWalletDisabled
        //  vp2.a(Profile) = VPN     disabled check  → key: brave_origin_off_BraveVPNDisabled
        //
        //  These methods are in split_chrome.apk but the wrapper stub in base.apk only
        //  uses Android SDK classes (PreferenceManager, SharedPreferences) — safe.
        //
        //  Original: returns true when the native policy pref is set (feature disabled).
        //  Patched:  returns SharedPreferences value for our key (default false = enabled).

        // Helper smali: reads from default SharedPreferences and returns the boolean.
        // Context obtained via ActivityThread.currentApplication() — pure AOSP API
        // available on all Android versions.
        fun gatekeeperSmali(prefKey: String) = """
                invoke-static {}, Landroid/app/ActivityThread;->currentApplication()Landroid/app/Application;
                move-result-object v0
                invoke-static {v0}, Landroid/preference/PreferenceManager;->getDefaultSharedPreferences(Landroid/content/Context;)Landroid/content/SharedPreferences;
                move-result-object v0
                const-string v1, "${PREF_PREFIX}${prefKey}"
                const/4 v2, 0x0
                invoke-interface {v0, v1, v2}, Landroid/content/SharedPreferences;->getBoolean(Ljava/lang/String;Z)Z
                move-result v0
                return v0
            """

        // Rewards disabled check
        Fingerprint(
            strings = listOf(string("brave.rewards.disabled_by_policy", StringComparisonType.CONTAINS)),
        ).method.apply {
            removeInstructions(0, implementation!!.instructions.count())
            addInstructionsChecked(0, gatekeeperSmali("BraveRewardsDisabled"))
        }

        // News disabled check
        // Shared with "Turn off Brave News", which forces it to true in its finalize step.
        BraveNewsPolicyFingerprint.method.apply {
            removeInstructions(0, implementation!!.instructions.count())
            addInstructionsChecked(0, gatekeeperSmali("BraveNewsDisabled"))
        }

        // Wallet disabled check
        Fingerprint(
            strings = listOf(string("brave.wallet.disabled_by_policy", StringComparisonType.CONTAINS)),
        ).method.apply {
            removeInstructions(0, implementation!!.instructions.count())
            addInstructionsChecked(0, gatekeeperSmali("BraveWalletDisabled"))
        }

        // VPN disabled check
        Fingerprint(
            strings = listOf(string("brave.brave_vpn.disabled_by_policy", StringComparisonType.CONTAINS)),
        ).method.apply {
            removeInstructions(0, implementation!!.instructions.count())
            addInstructionsChecked(0, gatekeeperSmali("BraveVPNDisabled"))
        }

        // Leo AI policy disabled check (e(key) && !b(key) = disabled).
        // We replace with the same SharedPreferences read pattern.
        Fingerprint(
            strings = listOf(string("brave.ai_chat.enabled_by_policy", StringComparisonType.CONTAINS)),
        ).method.apply {
            removeInstructions(0, implementation!!.instructions.count())
            addInstructionsChecked(0, gatekeeperSmali("BraveAIChatEnabled"))
        }

        // Leo AI feature flag check. Returns false when user disabled Leo — this stops
        // Leo from appearing in UI. Unique identifier: no Profile param + "AIChat" string.
        // Listener removes key on toggle ON and writes key on toggle OFF, so contains()
        // = true means Leo is disabled.
        Fingerprint(
            returnType = "Z",
            parameters = emptyList(),
            strings = listOf(string("AIChat", StringComparisonType.CONTAINS)),
        ).method.apply {
            removeInstructions(0, implementation!!.instructions.count())
            addInstructionsChecked(
                0,
                """
                    invoke-static {}, Landroid/app/ActivityThread;->currentApplication()Landroid/app/Application;
                    move-result-object v0
                    invoke-static {v0}, Landroid/preference/PreferenceManager;->getDefaultSharedPreferences(Landroid/content/Context;)Landroid/content/SharedPreferences;
                    move-result-object v0
                    const-string v1, "${PREF_PREFIX}BraveAIChatEnabled"
                    invoke-interface {v0, v1}, Landroid/content/SharedPreferences;->contains(Ljava/lang/String;)Z
                    move-result v0
                    if-nez v0, :leo_disabled
                    const/4 v0, 0x1
                    return v0
                    :leo_disabled
                    const/4 v0, 0x0
                    return v0
                """,
            )
        }
    }
}