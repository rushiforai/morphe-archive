package app.mcpengu.patches.sbrowser

import app.mcpengu.patches.sbrowser.Constants.SAMSUNG_BROWSER
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val LIBTERRACE = "lib/arm64-v8a/libterrace.so"
private const val SECURE_DNS_MANAGER = "Lapp/mcpengu/extension/sbrsecuredns/SecureDnsManager;"
private const val SECURE_DNS_PRIVACY_ROW = "Lapp/mcpengu/extension/sbrsecuredns/SecureDnsPrivacyRow;"

private val ARM64_NOP = intArrayOf(0x1f, 0x20, 0x03, 0xd5).map { it.toByte() }.toByteArray()

// ---------------------------------------------------------------------------------------------
// Native DoH layout in libterrace.so (31.0.2.63, Chrome/148.0.0.55, arm64-v8a)
//
// Samsung Internet compiles upstream Chromium's entire DNS-over-HTTPS stack into libterrace.so
// (StubResolverConfigReader::GetAndUpdateConfiguration, DnsOverHttpsConfig::FromStringLax,
// DohProviderEntry::GetList(), PrefChangeRegistrar watching "dns_over_https.mode" and
// "dns_over_https.templates" on local_state_, and NetworkService::ConfigureStubHostResolver),
// but disables and wipes it in two places:
//
//   1. features::kDnsOverHttps ("DnsOverHttps") has default_state = FEATURE_DISABLED_BY_DEFAULT
//      (0x00 at offset +8 of the base::Feature struct, VA 0xac100e8).
//      Setting default_state = 0x01 (FEATURE_ENABLED_BY_DEFAULT) matches upstream Chromium so
//      StubResolverConfigReader defaults dns_over_https.mode to "automatic".
//
//   2. TinStubResolverConfigReader's constructor (terrace/browser/net/
//      tin_stub_resolver_config_reader.cc) inspects "browser.enabled_labs_experiments" on every
//      startup: unless "dns-over-https@1" or "dns-over-https@2" is active, it calls
//      local_state_->ClearPref("dns_over_https.mode") (BL at VA 0x6a227e8), wiping any
//      user-configured DoH mode, or overwrites it via PrefService::SetString (BL at VA
//      0x6a22860). Replacing both 4-byte BL instructions with ARM64 NOP preserves Local State
//      prefs across browser restarts.
//
//   3. For live runtime changes without restarting Samsung Internet, the unused JNI entry point
//      TinWebsitePreferenceBridge.clearBannerData -> Java_J_N_MOI9juDK(JNIEnv*, jclass, jstring,
//      jboolean) (zero callers in DEX; non-ICF-folded, guard at VA 0x2199c50) is repurposed into:
//        if (auto* bp = g_browser_process)
//          if (auto* ls = bp->local_state())   // relative vtable +0x30
//            ls->SetString(isTemplates ? "dns_over_https.templates" : "dns_over_https.mode",
//                          ConvertJavaStringToUTF8(env, val));
//      Calling J.N.MOI9juDK on the UI thread fires TinStubResolverConfigReader's
//      PrefChangeRegistrar immediately -> NetworkService::ConfigureStubHostResolver, and commits
//      to app_sbrowser/Local State cleanly.
// ---------------------------------------------------------------------------------------------

private const val FEATURE_STATE_OFFSET = 24
private const val CLEAR_PREF_BL_OFFSET = 16
private const val SET_STRING_BL_OFFSET = 16

private val FEAT_GUARD = intArrayOf(
    0x0c, 0x45, 0x16, 0x00, 0x00, 0x00, 0x00, 0x00, 0x01, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00,
    0x1f, 0x98, 0x0c, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00,
    0x8c, 0x5a, 0x0c, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00,
).map { it.toByte() }.toByteArray()

private val CLEAR_PREF_GUARD = intArrayOf(
    0x60, 0x06, 0x40, 0xf9, 0x81, 0xe0, 0xfc, 0x90, 0x21, 0x78, 0x2c, 0x91, 0x62, 0x02, 0x80, 0x52,
    0xae, 0x5a, 0xfb, 0x97, 0x1e, 0x00, 0x00, 0x14, 0x48, 0x00, 0x00, 0x54, 0x7b, 0x23, 0x00, 0x91,
).map { it.toByte() }.toByteArray()

private val SET_STRING_GUARD = intArrayOf(
    0x43, 0xe0, 0xfc, 0xf0, 0x63, 0xf0, 0x05, 0x91, 0x62, 0x02, 0x80, 0x52, 0x24, 0x01, 0x80, 0x52,
    0x8d, 0xe9, 0xee, 0x97, 0xa1, 0x83, 0x5c, 0xf8, 0xa8, 0x03, 0x01, 0xd1, 0xe0, 0x83, 0x00, 0x91,
).map { it.toByte() }.toByteArray()

private val MOI_GUARD = intArrayOf(
    0x48, 0x5a, 0x04, 0xb0, 0xf5, 0x03, 0x00, 0xaa, 0xf3, 0x03, 0x03, 0x2a, 0x00, 0x39, 0x47, 0xf9,
    0xf4, 0x03, 0x02, 0xaa, 0xf6, 0x83, 0x01, 0x91, 0x08, 0x00, 0x40, 0xf9, 0x09, 0x21, 0x80, 0xb9,
    0x08, 0x01, 0x09, 0x8b, 0x00, 0x01, 0x3f, 0xd6, 0xe1, 0x03, 0x00, 0xaa, 0xf3, 0x00, 0x00, 0x36,
    0x28, 0x00, 0x40, 0xf9, 0xe0, 0x03, 0x01, 0xaa, 0x09, 0x8d, 0x80, 0xb9, 0x08, 0x01, 0x09, 0x8b,
    0x00, 0x01, 0x3f, 0xd6, 0xe1, 0x03, 0x00, 0xaa, 0x68, 0x5a, 0x04, 0x90, 0x00, 0xd5, 0x40, 0xf9,
    0x08, 0x00, 0x40, 0xf9, 0x09, 0x09, 0x80, 0xb9, 0x08, 0x01, 0x09, 0x8b, 0x00, 0x01, 0x3f, 0xd6,
    0xf3, 0x03, 0x00, 0xaa, 0xa2, 0x63, 0x02, 0xd1, 0xe0, 0x03, 0x15, 0xaa, 0xe1, 0x03, 0x14, 0xaa,
    0xbf, 0xff, 0x36, 0xa9, 0xb4, 0x63, 0x02, 0xd1, 0xbf, 0x83, 0x17, 0xf8, 0x62, 0x43, 0xb3, 0x94,
    0xa8, 0xf3, 0x97, 0x38, 0xa9, 0xab, 0x76, 0xa9, 0xa0, 0x03, 0x02, 0xd1, 0x1f, 0x01, 0x00, 0xf1,
    0x21, 0x41, 0x94, 0x9a, 0x1f, 0x01, 0x00, 0x71, 0x42, 0x41, 0x88, 0x9a, 0x20, 0x95, 0xb2, 0x94,
    0x00, 0xe6, 0x07, 0x6f, 0xff, 0x7f, 0x06, 0xa9, 0xff, 0xe3, 0x01, 0x39, 0xff, 0x3b, 0x00, 0xf9,
    0xff, 0x83, 0x01, 0x79, 0xe0, 0x23, 0x80, 0x3d, 0xc0, 0x82, 0x01, 0xad, 0xc0, 0x16, 0x80, 0x3d,
    0xff, 0xff, 0x0c, 0xa9,
).map { it.toByte() }.toByteArray()

private val MOI_PATCHED = intArrayOf(
    0x48, 0x5a, 0x04, 0xb0, 0xf5, 0x03, 0x00, 0xaa, 0xf3, 0x03, 0x03, 0x2a, 0x00, 0x39, 0x47, 0xf9,
    0xf4, 0x03, 0x02, 0xaa, 0xe0, 0x0c, 0x00, 0xb4, 0x08, 0x00, 0x40, 0xf9, 0x09, 0x31, 0x80, 0xb9,
    0x08, 0x01, 0x09, 0x8b, 0x00, 0x01, 0x3f, 0xd6, 0xf6, 0x03, 0x00, 0xaa, 0x36, 0x0c, 0x00, 0xb4,
    0xa2, 0x63, 0x02, 0xd1, 0xe0, 0x03, 0x15, 0xaa, 0xe1, 0x03, 0x14, 0xaa, 0xbf, 0xff, 0x36, 0xa9,
    0xb4, 0x63, 0x02, 0xd1, 0xbf, 0x83, 0x17, 0xf8, 0x6f, 0x43, 0xb3, 0x94, 0xa8, 0xf3, 0x97, 0x38,
    0xa9, 0xab, 0x76, 0xa9, 0x1f, 0x01, 0x00, 0xf1, 0x23, 0x41, 0x94, 0x9a, 0x1f, 0x01, 0x00, 0x71,
    0x44, 0x41, 0x88, 0x9a, 0xe0, 0x03, 0x16, 0xaa, 0xc1, 0x24, 0xff, 0xb0, 0x28, 0x78, 0x2c, 0x91,
    0x29, 0xc8, 0x2c, 0x91, 0x7f, 0x1e, 0x00, 0x72, 0x21, 0x11, 0x88, 0x9a, 0x68, 0x02, 0x80, 0x52,
    0x09, 0x03, 0x80, 0x52, 0x22, 0x11, 0x88, 0x1a, 0x6f, 0x0c, 0x11, 0x95, 0x43, 0x00, 0x00, 0x14,
    0x1f, 0x20, 0x03, 0xd5, 0x1f, 0x20, 0x03, 0xd5, 0x1f, 0x20, 0x03, 0xd5, 0x1f, 0x20, 0x03, 0xd5,
    0x1f, 0x20, 0x03, 0xd5, 0x1f, 0x20, 0x03, 0xd5, 0x1f, 0x20, 0x03, 0xd5, 0x1f, 0x20, 0x03, 0xd5,
    0x1f, 0x20, 0x03, 0xd5, 0x1f, 0x20, 0x03, 0xd5, 0x1f, 0x20, 0x03, 0xd5, 0x1f, 0x20, 0x03, 0xd5,
    0x1f, 0x20, 0x03, 0xd5,
).map { it.toByte() }.toByteArray()

private val configureSamsungSecureDnsNativePatch = resourcePatch {
    execute {
        val lib = get(LIBTERRACE, copy = true)
        if (!lib.isFile) {
            throw PatchException(
                "$LIBTERRACE not found in the APK; Use secure DNS only supports arm64-v8a builds.",
            )
        }

        check(MOI_GUARD.size == MOI_PATCHED.size) {
            "MOI9juDK patch size mismatch"
        }

        val matches = NativeLibPatcher.findUpToTwoEach(
            lib,
            listOf(MOI_PATCHED, FEAT_GUARD, CLEAR_PREF_GUARD, SET_STRING_GUARD, MOI_GUARD),
        )

        // Idempotent check if already patched.
        if (!matches[MOI_PATCHED].isNullOrEmpty()) {
            return@execute
        }

        val featIdx = NativeLibPatcher.requireUnique(
            matches,
            FEAT_GUARD,
            "features::kDnsOverHttps pattern not found in $LIBTERRACE.",
            "features::kDnsOverHttps pattern is not unique in $LIBTERRACE; refusing to patch.",
        )
        val clrIdx = NativeLibPatcher.requireUnique(
            matches,
            CLEAR_PREF_GUARD,
            "TinStubResolverConfigReader ClearPref pattern not found in $LIBTERRACE.",
            "TinStubResolverConfigReader ClearPref pattern is not unique in $LIBTERRACE; refusing to patch.",
        )
        val setIdx = NativeLibPatcher.requireUnique(
            matches,
            SET_STRING_GUARD,
            "TinStubResolverConfigReader SetString pattern not found in $LIBTERRACE.",
            "TinStubResolverConfigReader SetString pattern is not unique in $LIBTERRACE; refusing to patch.",
        )
        val moiIdx = NativeLibPatcher.requireUnique(
            matches,
            MOI_GUARD,
            "Java_J_N_MOI9juDK pattern not found in $LIBTERRACE.",
            "Java_J_N_MOI9juDK pattern is not unique in $LIBTERRACE; refusing to patch.",
        )

        NativeLibPatcher.patchInPlace(lib) { ch ->
            NativeLibPatcher.writeAt(ch, featIdx + FEATURE_STATE_OFFSET, byteArrayOf(0x01))
            NativeLibPatcher.writeAt(ch, clrIdx + CLEAR_PREF_BL_OFFSET, ARM64_NOP)
            NativeLibPatcher.writeAt(ch, setIdx + SET_STRING_BL_OFFSET, ARM64_NOP)
            NativeLibPatcher.writeAt(ch, moiIdx, MOI_PATCHED)
        }
    }
}

// --- DEX Fingerprints ---

private val initializePrivateDirectorySuffixFingerprint = Fingerprint(
    definingClass = "Lcom/sec/terrace/TerraceApplication;",
    name = "initializePrivateDirectorySuffix",
    returnType = "V",
    parameters = listOf(),
    filters = listOf(
        methodCall(
            definingClass = "Lorg/chromium/base/PathUtils;",
            name = "setPrivateDataDirectorySuffix",
        ),
    ),
)

private val initializeAfterBrowserStartupFingerprint = Fingerprint(
    definingClass = "Lcom/sec/terrace/TerraceHelper;",
    name = "initializeAfterBrowserStartupCompleted",
    returnType = "V",
    parameters = listOf("Landroid/content/Context;"),
)

private val privacyShowPreferenceOnReadyFingerprint = Fingerprint(
    definingClass = "Lcom/sec/android/app/sbrowser/settings/security_panel/PrivacyPreferenceFragment;",
    name = "showPreferenceOnReady",
    returnType = "V",
    parameters = listOf(),
    filters = listOf(
        string("pref_privacy_reset_settings"),
        methodCall(
            definingClass = "Lcom/sec/android/app/sbrowser/settings/FragmentCommonHelper;",
            name = "scrollToIfNeeded",
        ),
    ),
)

private val privacyOnResumeFingerprint = Fingerprint(
    definingClass = "Lcom/sec/android/app/sbrowser/settings/security_panel/PrivacyPreferenceFragment;",
    name = "onResume",
    returnType = "V",
    parameters = listOf(),
)

private val privacyResetAllSettingsFingerprint = Fingerprint(
    definingClass = "Lcom/sec/android/app/sbrowser/settings/security_panel/PrivacyPreferenceFragment;",
    name = "resetAllSettings",
    returnType = "V",
    parameters = listOf(),
    filters = listOf(
        string("block_popups"),
        string("safe_browsing"),
    ),
)

private val isBlockedFragmentFingerprint = Fingerprint(
    definingClass = "Lcom/sec/android/app/sbrowser/settings/utils/SettingsUtils;",
    name = "isBlockedFragment",
    returnType = "Z",
    parameters = listOf("Ljava/lang/String;"),
)

private val privacyOnPreferenceClickFingerprint = Fingerprint(
    definingClass = "Lcom/sec/android/app/sbrowser/settings/security_panel/PrivacyPreferenceFragment;",
    name = "onPreferenceClick",
    returnType = "Z",
    parameters = listOf("Landroidx/preference/Preference;"),
)

@Suppress("unused")
val samsungSecureDnsPatch = bytecodePatch(
    name = "Use secure DNS",
    description =
        "Adds Chromium's \"Use secure DNS\" (DNS-over-HTTPS) setting to More menu -> Settings -> " +
            "Security and privacy, with Automatic mode, built-in DoH providers (Cloudflare, " +
            "Google, Quad9, CleanBrowsing, OpenDNS, NextDNS, DNS.SB, DNS4EU, CZ.NIC, IIJ), and " +
            "custom RFC 8484 DoH server URL templates applied live without restarting the browser.",
    default = true,
) {
    compatibleWith(SAMSUNG_BROWSER)
    dependsOn(configureSamsungSecureDnsNativePatch)
    dependsOn(sharedExtensionPatch)

    execute {
        // 1. Pre-browser-startup sync of app_sbrowser/Local State before libterrace.so loads.
        //    Injected right at getPrivateDataDirectorySuffix() (after the once-guard, while p0
        //    still holds `this` before R8 reuses p0 for the returned String).
        val suffixMethod = initializePrivateDirectorySuffixFingerprint.match().method
        val suffixInsns = suffixMethod.implementation!!.instructions.toList()
        val getSuffixIdx = suffixInsns.indexOfFirst { insn ->
            insn.opcode == Opcode.INVOKE_VIRTUAL &&
                ((insn as ReferenceInstruction).reference as? MethodReference)?.name ==
                "getPrivateDataDirectorySuffix"
        }
        check(getSuffixIdx >= 0) { "initializePrivateDirectorySuffix getPrivateDataDirectorySuffix call not found" }
        suffixMethod.addInstructions(
            getSuffixIdx,
            """
                invoke-static/range {p0 .. p0}, $SECURE_DNS_MANAGER->onPreBrowserStartup(Ljava/lang/Object;)V
            """.trimIndent(),
        )

        // 2. Live sync into g_browser_process->local_state() once native startup completes.
        //    Injected at index 0 so p1 is guaranteed to be Context (mIsInitialized is already
        //    set to true before initializeAfterBrowserStartupCompleted is called).
        val startupMethod = initializeAfterBrowserStartupFingerprint.match().method
        startupMethod.addInstructions(
            0,
            """
                invoke-static/range {p1 .. p1}, $SECURE_DNS_MANAGER->onNativeReady(Landroid/content/Context;)V
            """.trimIndent(),
        )

        // 3. Inject "Use secure DNS" row in More menu -> Settings -> Security and privacy right
        //    before scrollToIfNeeded / addFillerPref (scrollToIfNeeded takes `this` in p0).
        val showReadyMethod = privacyShowPreferenceOnReadyFingerprint.match().method
        val showReadyInsns = showReadyMethod.implementation!!.instructions.toList()
        val scrollIdx = showReadyInsns.indexOfFirst { insn ->
            insn.opcode == Opcode.INVOKE_STATIC &&
                ((insn as ReferenceInstruction).reference as? MethodReference)?.let {
                    it.definingClass == "Lcom/sec/android/app/sbrowser/settings/FragmentCommonHelper;" &&
                        it.name == "scrollToIfNeeded"
                } == true
        }
        check(scrollIdx >= 0) { "PrivacyPreferenceFragment scrollToIfNeeded call not found" }
        showReadyMethod.addInstructions(
            scrollIdx,
            """
                invoke-static/range {p0 .. p0}, $SECURE_DNS_PRIVACY_ROW->onPreferencesReady(Ljava/lang/Object;)V
            """.trimIndent(),
        )

        // 4. Refresh summary & Reset button state when returning from the Use secure DNS screen.
        //    Injected immediately after super.onResume() while p0 still holds `this` (R8 reuses
        //    p0 for mBlockDeepLink later in the method).
        val onResumeMethod = privacyOnResumeFingerprint.match().method
        val onResumeInsns = onResumeMethod.implementation!!.instructions.toList()
        val superOnResumeIdx = onResumeInsns.indexOfFirst { insn ->
            insn.opcode == Opcode.INVOKE_SUPER &&
                ((insn as ReferenceInstruction).reference as? MethodReference)?.name == "onResume"
        }
        check(superOnResumeIdx >= 0) { "PrivacyPreferenceFragment super.onResume call not found" }
        onResumeMethod.addInstructions(
            superOnResumeIdx + 1,
            """
                invoke-static/range {p0 .. p0}, $SECURE_DNS_PRIVACY_ROW->onResume(Ljava/lang/Object;)V
            """.trimIndent(),
        )

        // 5. Reset Secure DNS to Automatic when "Reset security and privacy settings" runs.
        //    Injected at index 0 where p0 is guaranteed to be `this` (R8 reuses p0 for
        //    SettingPreference at the end of resetAllSettings).
        val resetMethod = privacyResetAllSettingsFingerprint.match().method
        resetMethod.addInstructions(
            0,
            """
                invoke-static/range {p0 .. p0}, $SECURE_DNS_PRIVACY_ROW->onReset(Ljava/lang/Object;)V
            """.trimIndent(),
        )

        // 6. Allow SettingsActivity to host SecureDnsFragment only (SettingsUtils.isBlockedFragment
        //    rejects fragments outside com.sec.android.app.sbrowser.* in 31.0.2.63; narrow allowlist
        //    preserves Samsung's blocklist for all other fragments).
        isBlockedFragmentFingerprint.match().method.addInstructionsWithLabels(
            0,
            """
                invoke-static/range {p0 .. p0}, $SECURE_DNS_PRIVACY_ROW->isAllowedCustomFragment(Ljava/lang/String;)Z
                move-result v0
                if-eqz v0, :sbr_dns_is_blocked_original
                const/4 v0, 0x0
                return v0
                :sbr_dns_is_blocked_original
                nop
            """.trimIndent(),
        )

        // 7. Also forward PrivacyPreferenceFragment.onPreferenceClick(Preference) as a fallback.
        privacyOnPreferenceClickFingerprint.match().method.addInstructionsWithLabels(
            0,
            """
                invoke-static/range {p0 .. p1}, $SECURE_DNS_PRIVACY_ROW->onPreferenceClick(Ljava/lang/Object;Ljava/lang/Object;)Z
                move-result v0
                if-eqz v0, :sbr_dns_pref_click_original
                const/4 v0, 0x1
                return v0
                :sbr_dns_pref_click_original
                nop
            """.trimIndent(),
        )
    }
}
