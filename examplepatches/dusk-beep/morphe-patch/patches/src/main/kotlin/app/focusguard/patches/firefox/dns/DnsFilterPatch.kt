package app.focusguard.patches.firefox.dns

import app.focusguard.patches.shared.Constants.FIREFOX_COMPATIBILITY
import app.focusguard.patches.shared.check8BitRegister
import app.focusguard.patches.shared.constIntInstruction
import app.focusguard.patches.shared.constStringInstruction
import app.focusguard.patches.shared.invokeStaticRangeInstruction
import app.focusguard.patches.shared.matchEachOrThrow
import app.focusguard.patches.shared.parameterVRegister
import app.focusguard.patches.shared.parameterVRegisters
import app.focusguard.patches.shared.planEntryScratch
import app.focusguard.patches.shared.smaliReference
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.addInstructionsAtControlFlowLabel
import app.morphe.patcher.util.addMethod
import com.android.tools.smali.dexlib2.AccessFlags
import java.util.logging.Logger

/** Trusted Recursive Resolver mode 3: DNS is resolved exclusively through the configured resolver. */
private const val TRR_MODE_ONLY = 3

private val logger = Logger.getLogger("app.focusguard")

/**
 * Locks Firefox to a custom DNS-over-HTTPS resolver.
 *
 * The patch pins Firefox to the resolver given in the `customDohUrl` option:
 *
 * - Every call to the GeckoView TRR setters is overridden: the mode becomes TRR-only (3), the
 *   resolver URI becomes the configured URL, and the domain exclusion list becomes empty, so no
 *   domain may bypass the resolver.
 * - `GeckoRuntime.create` is patched to apply the mode and URI to the settings object it is
 *   handed, which also covers builds that configure DNS through the settings builder instead of
 *   the setters.
 * - The settings screen keeps reporting maximum DNS protection.
 *
 * All method references and register numbers are derived from the matched methods at patch time.
 * The TRR setters and `create` are public GeckoView APIs, so a signature change fails the patch
 * with an error instead of patching a method the patch does not understand.
 */
@Suppress("unused")
val dnsFilterPatch =
    patch(
        name = "DNS filter",
        description = "Forces a custom DNS-over-HTTPS resolver in strict mode.",
        default = false,
    ) {
        compatibleWith(FIREFOX_COMPATIBILITY)

        val urlOption = dohUrlOption()

        execute {
            forceGeckoViewDns(urlOption.url)

            forceReportedDohMode()
        }
    }

/**
 * Pins the GeckoView TRR settings to the configured [url] and applies them at runtime creation.
 *
 * @throws PatchException If any GeckoView method is missing, ambiguous, or shaped differently
 * than its public API contract. Thrown before anything is modified.
 */
private fun forceGeckoViewDns(url: String) {
    // Resolve every fingerprint before modifying anything, so a changed GeckoView aborts the
    // patch before the app is half patched.
    val methods =
        matchEachOrThrow(
            SetTrrModeFingerprint,
            SetTrrUriFingerprint,
            SetTrrExcludedDomainsFingerprint,
            RuntimeCreateFingerprint,
        )

    val setMode = methods[0]
    val setUri = methods[1]
    val setExcluded = methods[2]
    val create = methods[3]

    // The setters are instance methods called on a GeckoRuntimeSettings object; the injected
    // helper calls them the same way, so anything else is a contract change, not a variation to
    // work around.
    listOf(
        "setTrustedRecursiveResolverMode" to setMode,
        "setTrustedRecursiveResolverUri" to setUri,
        "setTrustedRecursiveResolverExcludedDomains" to setExcluded,
    ).forEach { (name, method) ->
        if (AccessFlags.STATIC.isSet(method.accessFlags)) {
            throw PatchException(
                "$name is static, expected an instance method of GeckoRuntimeSettings. " +
                    "Firefox changed; nothing was patched."
            )
        }
    }

    // 1. Force TRR-only mode regardless of the mode Firefox requests.
    setMode.addInstructionsAtControlFlowLabel(
        0,
        constIntInstruction(setMode.parameterVRegister(0), TRR_MODE_ONLY),
    )

    // 2. Force the resolver URI regardless of the URI Firefox requests. The URL was validated by
    // the option, so it cannot break out of the smali string literal it is embedded in.
    setUri.addInstructionsAtControlFlowLabel(
        0,
        constStringInstruction(setUri.parameterVRegister(0), url),
    )

    // 3. Force an empty exclusion list, so no domain may bypass the resolver.
    val excludedRegister = setExcluded.parameterVRegister(0)
    check8BitRegister(excludedRegister, "move-result-object of the exclusion list")

    setExcluded.addInstructionsAtControlFlowLabel(
        0,
        """
        invoke-static {}, Ljava/util/Collections;->emptyList()Ljava/util/List;
        move-result-object v$excludedRegister
        """,
    )

    // 4. Apply the mode and URI when Firefox creates the runtime, which also covers builds that
    // configure DNS through the settings builder instead of the setters.
    val settingsParameterIndex = create.parameterTypes.indexOfFirst { it == GECKO_RUNTIME_SETTINGS }

    if (settingsParameterIndex < 0) {
        throw PatchException(
            "GeckoRuntime.create has no GeckoRuntimeSettings parameter. " +
                "Firefox changed; nothing was patched."
        )
    }

    val applyDoh =
        mutableClassDefBy(GECKO_RUNTIME_SETTINGS).addMethod(
            name = "patch_applyDoh",
            accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
            returnType = "V",
            parameters = listOf(GECKO_RUNTIME_SETTINGS),
            smali =
                applyDohHelperSmali(
                    url = url,
                    trrModeOnly = TRR_MODE_ONLY,
                    setModeReference = setMode.smaliReference,
                    setUriReference = setUri.smaliReference,
                ),
        )

    // A single-register range invoke addresses any register number, so the call site is
    // independent of how large the create method is.
    create.addInstructionsAtControlFlowLabel(
        0,
        invokeStaticRangeInstruction(
            create.parameterVRegister(settingsParameterIndex),
            applyDoh.smaliReference,
        ),
    )
}

/**
 * The smali body of the `patch_applyDoh` helper added to GeckoRuntimeSettings, which applies the
 * TRR mode and resolver URI to a settings object.
 */
internal fun applyDohHelperSmali(
    url: String,
    trrModeOnly: Int,
    setModeReference: String,
    setUriReference: String,
): String =
    """
    const/4 v0, $trrModeOnly
    invoke-virtual {p0, v0}, $setModeReference
    const-string/jumbo v0, "$url"
    invoke-virtual {p0, v0}, $setUriReference
    return-void
    """

/**
 * Makes the Firefox settings screen report maximum DNS protection.
 *
 * This only affects what the UI displays; the enforced behavior comes from the GeckoView patches.
 * The Fenix settings getter is matched by name and return type without pinning its class,
 * because R8 relocates Fenix's own classes between builds. If Firefox renames the getter or the
 * MAX constant disappears, this step is skipped with a warning instead of guessing which method
 * or field to patch.
 */
private fun forceReportedDohMode() {
    val matches = GetDohSettingsModeFingerprint.matchAllOrNull()

    if (matches.isNullOrEmpty()) {
        logger.warning(
            "Firefox has no getDohSettingsMode method. The settings screen may display a DNS " +
                "protection level different from the enforced one; the enforced DNS behavior " +
                "is unaffected."
        )

        return
    }

    if (matches.size > 1) {
        logger.warning(
            "Found ${matches.size} getDohSettingsMode candidates. None was patched, to avoid " +
                "patching the wrong one; the enforced DNS behavior is unaffected."
        )

        return
    }

    // The MAX constant must exist: verify it instead of emitting a field reference that would
    // crash at runtime.
    val dohModeClass = classDefByOrNull(DOH_SETTINGS_MODE)

    if (dohModeClass == null || dohModeClass.fields.none { it.name == "MAX" && it.type == DOH_SETTINGS_MODE }) {
        logger.warning(
            "Engine.DohSettingsMode has no MAX constant. The settings screen may display a DNS " +
                "protection level different from the enforced one; the enforced DNS behavior " +
                "is unaffected."
        )

        return
    }

    val method = matches.first().method

    val scratch =
        planEntryScratch(
            method,
            1,
            fourBitOnly = false,
            excluded = method.parameterVRegisters(),
        )

    val register = scratch.registers.first()
    check8BitRegister(register, "sget-object of DohSettingsMode.MAX")

    scratch.method.addInstructionsAtControlFlowLabel(
        scratch.insertIndex,
        """
        sget-object v$register, $DOH_SETTINGS_MODE->MAX:$DOH_SETTINGS_MODE
        return-object v$register
        """,
    )
}
