package app.mcpengu.patches.sbrowser

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.string
import app.mcpengu.patches.sbrowser.Constants.SAMSUNG_BROWSER
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import org.w3c.dom.Element

private const val SBX_INIT_PROVIDER =
    "app.mcpengu.extension.sbrextensions.SbxInitProvider"
private const val SBX_INSTALL_ACTIVITY =
    "app.mcpengu.extension.sbrextensions.ExtensionsInstallActivity"
private const val SBX_PICKER_ACTIVITY =
    "app.mcpengu.extension.sbrextensions.SbxPickerActivity"
private const val SBX_RESTART_ACTIVITY =
    "app.mcpengu.extension.sbrextensions.SbxRestartActivity"
private const val SBX_PROVIDER_AUTHORITY =
    "com.sec.android.app.sbrowser.app.mcpengu.sixextensions.init"
private const val SBX_MANAGER =
    "Lapp/mcpengu/extension/sbrextensions/SbxManager;"
private const val SBX_DETAILS_ROWS =
    "Lapp/mcpengu/extension/sbrextensions/SbxDetailsRows;"
private const val SBX_DETAILS_ANIM =
    "Lapp/mcpengu/extension/sbrextensions/SbxDetailsAnim;"
private const val SBX_DETAILS_NAV =
    "Lapp/mcpengu/extension/sbrextensions/SbxDetailsNav;"
private const val SBX_EXTENSIONS_PAGE =
    "Lapp/mcpengu/extension/sbrextensions/SbxExtensionsPage;"
private const val SBX_ADDONS_MENU =
    "Lapp/mcpengu/extension/sbrextensions/SbxAddonsMenu;"
private const val SBX_EXTENSION_POPUP =
    "Lapp/mcpengu/extension/sbrextensions/SbxExtensionPopupAnim;"

/**
 * Registers the SIX extension helper's components in Samsung Internet's manifest.
 *
 * The provider must have its own authority; the install activity is exported so .crx/.zip
 * files can be opened from file managers.
 */
@Suppress("unused")
internal val addSamsungExtensionsManifestPatch = resourcePatch(
    description =
        "Registers the Samsung Browser SIX extension helper components."
) {
    compatibleWith(SAMSUNG_BROWSER)

    execute {
        document("AndroidManifest.xml").use { document ->
            val application =
                document.getElementsByTagName("application").item(0) as Element

            val providers = application.getElementsByTagName("provider")
            val old = (0 until providers.length)
                .map { providers.item(it) as Element }
                .filter { it.getAttribute("android:name") == SBX_INIT_PROVIDER }
            old.forEach(application::removeChild)

            application.appendChild(document.createElement("provider").apply {
                setAttribute("android:name", SBX_INIT_PROVIDER)
                setAttribute("android:authorities", SBX_PROVIDER_AUTHORITY)
                setAttribute("android:exported", "false")
                setAttribute("android:initOrder", "1999999995")
            })

            val existingActivities = application.getElementsByTagName("activity")
            val existingNames = (0 until existingActivities.length)
                .map { (existingActivities.item(it) as Element).getAttribute("android:name") }
                .toSet()

            fun addActivity(
                name: String,
                label: String,
                exported: Boolean = false,
                theme: String = resolveBrowserTheme(application),
            ) {
                if (name in existingNames) return
                application.appendChild(document.createElement("activity").apply {
                    setAttribute("android:name", name)
                    setAttribute("android:label", label)
                    setAttribute("android:exported", exported.toString())
                    setAttribute("android:theme", theme)
                })
            }

            addActivity(SBX_INSTALL_ACTIVITY, "Install extension", exported = true)
            // Invisible host for the extensions page's system pickers.
            addActivity(
                SBX_PICKER_ACTIVITY,
                "Extensions",
                theme = "@android:style/Theme.Translucent.NoTitleBar",
            )

            // Relaunches the browser after the page's Restart: its own process and task,
            // so it outlives the browser process it waits for.
            if (SBX_RESTART_ACTIVITY !in existingNames) {
                application.appendChild(document.createElement("activity").apply {
                    setAttribute("android:name", SBX_RESTART_ACTIVITY)
                    setAttribute("android:exported", "false")
                    setAttribute("android:process", ":sbxrestart")
                    setAttribute("android:taskAffinity", "")
                    setAttribute("android:excludeFromRecents", "true")
                    setAttribute("android:noHistory", "true")
                    setAttribute("android:theme", "@android:style/Theme.Translucent.NoTitleBar")
                })
            }

            val installActivities = application.getElementsByTagName("activity")
            val installActivity = (0 until installActivities.length)
                .map { installActivities.item(it) as Element }
                .firstOrNull { it.getAttribute("android:name") == SBX_INSTALL_ACTIVITY }

            installActivity?.let { activity ->
                val filters = activity.getElementsByTagName("intent-filter")
                val hasView = (0 until filters.length).any { filterIndex ->
                    val filter = filters.item(filterIndex) as Element
                    val actions = filter.getElementsByTagName("action")
                    (0 until actions.length).any {
                        (actions.item(it) as Element).getAttribute("android:name") ==
                                "android.intent.action.VIEW"
                    }
                }
                if (!hasView) {
                    activity.appendChild(document.createElement("intent-filter").apply {
                        appendChild(document.createElement("action").apply {
                            setAttribute("android:name", "android.intent.action.VIEW")
                        })
                        appendChild(document.createElement("category").apply {
                            setAttribute("android:name", "android.intent.category.DEFAULT")
                        })
                        appendChild(document.createElement("data").apply {
                            setAttribute("android:mimeType", "application/x-chrome-extension")
                        })
                        appendChild(document.createElement("data").apply {
                            setAttribute("android:mimeType", "application/zip")
                        })
                    })
                }
            }
        }
    }
}

/**
 * Resolves the theme of the browser's launcher activity, so the helper activities open in
 * the same window style as the browser's own screens.
 */
private fun resolveBrowserTheme(application: Element): String {
    val activities = application.getElementsByTagName("activity")
    val launcher = (0 until activities.length)
        .asSequence()
        .map { activities.item(it) as Element }
        .firstOrNull { element ->
            val filters = element.getElementsByTagName("intent-filter")
            (0 until filters.length).any { filterIndex ->
                val filter = filters.item(filterIndex) as Element
                val categories = filter.getElementsByTagName("category")
                val actions = filter.getElementsByTagName("action")
                val hasLauncher = (0 until categories.length).any {
                    (categories.item(it) as Element).getAttribute("android:name") ==
                            "android.intent.category.LAUNCHER"
                }
                val hasMain = (0 until actions.length).any {
                    (actions.item(it) as Element).getAttribute("android:name") ==
                            "android.intent.action.MAIN"
                }
                hasLauncher && hasMain
            }
        }
    launcher?.getAttribute("android:theme")?.takeIf { it.isNotBlank() }?.let { return it }
    application.getAttribute("android:theme").takeIf { it.isNotBlank() }?.let { return it }
    return "@android:style/Theme.Material.Light.NoActionBar"
}

/**
 * Matches SixStatus.isSupportedByConfig(), the single flag gating the whole SIX runtime.
 *
 * It returns a field Samsung only ever sets from a server-provided global config
 * ("sixSupported", fetched by SixGlobalConfigFetcher) or from the CSC blocklist. When the
 * config never arrives - offline, blocked region, or a device whose config omits SIX - the
 * flag stays false, and that silently disables everything downstream:
 *   - SixStatus.isEnabled()               -> false, so SixManager.initialize() never runs
 *                                             and TabEventHandler.isExtensionSupported()
 *                                             reports no extension support
 *   - SixStatus.isDefaultExtEnabled(false) -> false, so the Add-ons switch is created with
 *                                             setEnabled(false) and cannot be toggled
 * The runtime itself is compiled into the build and works (Samsung ships its own extensions
 * with it), so the flag is pinned to true and the switch works offline like Samsung's own
 * bundled extensions do.
 */
private val sixStatusConfigFingerprint = Fingerprint(
    definingClass = "Lcom/sec/android/app/sbrowser/common/extensions/SixStatus;",
    name = "isSupportedByConfig",
    accessFlags = listOf(AccessFlags.PRIVATE),
    returnType = "Z",
    parameters = listOf()
)

/**
 * Matches SixAppDataCommon.isCrxOnlyExt(), which decides whether an extension is treated as
 * a self-contained CRX (kept) or as a broken third-party package (uninstalled at boot).
 *
 * The native runtime reports every CRX it loads through `launchInstallCrx` as
 * `is_through_six_pkg = 1`, and SixPkgUpdater turns that into the install source
 * "3rd_party" - a value isCrxOnlyExt() rejects. SixPkgUpdater.checkUpdate() then routes the
 * extension to handleUninstallExt() and deletes it on the next launch, which is why a
 * sideloaded extension's options page stops loading and reports ERR_BLOCKED_BY_CLIENT
 * ("... is blocked / This page has been blocked by Chromium"). Racing our own install-source
 * tag against that boot pass is unreliable: the pass runs as soon as the runtime is ready.
 *
 * An extension with no backing package is by definition CRX-only, so the method is widened
 * to accept that case. The original source-string checks still run first, keeping Samsung's
 * own bundled extensions on their existing paths.
 */
private val sixCrxOnlyFingerprint = Fingerprint(
    definingClass = "Lcom/sec/android/app/sbrowser/common/extensions/SixAppDataCommon;",
    name = "isCrxOnlyExt",
    accessFlags = listOf(AccessFlags.PUBLIC),
    returnType = "Z",
    parameters = listOf()
)

/**
 * Matches the anonymous OnPreferenceClickListener that SixDetailsFragment.updateGoAddonSettings()
 * installs on the "Add-on settings" row, whose onPreferenceClick() builds an explicit-activity
 * Intent for the extension's chrome-extension:// options URL.
 *
 * This runtime rejects that navigation: the renderer commits ERR_BLOCKED_BY_CLIENT and
 * Chromium renders "This page has been blocked by Chromium". The identical URL loaded through
 * the browser's own tab API works, so the click is serviced in-process and the Intent is never
 * built. The listener also finishes its activity afterwards, which the helper reproduces by
 * returning true from the click.
 */
private val sixDetailsAddonClickFingerprint = Fingerprint(
    definingClass = "Lcom/sec/android/app/sbrowser/extensions/SixDetailsFragment$3;",
    name = "onPreferenceClick",
    returnType = "Z",
    parameters = listOf("Landroidx/preference/Preference;")
)

private val tabLoadFailedFingerprint = Fingerprint(
    definingClass = "Lcom/sec/android/app/sbrowser/sbrowser_tab/SBrowserTabBaseImpl;",
    name = "onLoadFailed",
    returnType = "V",
    parameters = listOf("Z", "Z", "I", "Ljava/lang/String;")
)

@Suppress("unused")
internal val samsungSixOptionsNavigationPatch = bytecodePatch(
    description =
        "Opens an extension's settings page through the browser's own tab API instead of an " +
                "explicit-activity Intent, which this runtime rejects with ERR_BLOCKED_BY_CLIENT " +
                "(\"This page has been blocked by Chromium\").",
    default = true
) {
    compatibleWith(SAMSUNG_BROWSER)
    dependsOn(sharedExtensionPatch)

    execute {
        tabLoadFailedFingerprint.match().method.addInstructions(
            0,
            "invoke-static {p0, p2, p3, p4}, $SBX_MANAGER->retryRestoredOptions(Ljava/lang/Object;ZILjava/lang/String;)V"
        )

        val method = sixDetailsAddonClickFingerprint.match().method

        // The listener captures both the fragment and the resolved options URL, so the helper
        // reads them from the instance; only one scratch register is used and v0 is free at
        // method entry.
        method.addInstructionsWithLabels(
            0,
            """
                invoke-static {p0}, ${SBX_MANAGER}->openOptionsPage(Ljava/lang/Object;)Z
                move-result v0
                if-eqz v0, :sbx_original_nav
                const/4 v0, 0x1
                return v0
                :sbx_original_nav
                nop
            """.trimIndent()
        )
    }
}

@Suppress("unused")
internal val samsungSixCrxOnlyPatch = bytecodePatch(
    description =
        "Keeps sideloaded CRX extensions installed across browser restarts instead of letting " +
                "Samsung's extension updater classify them as broken third-party packages and " +
                "uninstall them (which blocks their options pages).",
    default = true
) {
    compatibleWith(SAMSUNG_BROWSER)

    execute {
        val method = sixCrxOnlyFingerprint.match().method
        method.addInstructionsWithLabels(
            0,
            """
                # Package-less extensions are always CRX-only, whatever install source the
                # native runtime reported; package-backed ones fall through to the original
                # checks.
                invoke-virtual {p0}, Lcom/sec/android/app/sbrowser/common/extensions/SixAppDataCommon;->getPkgName()Ljava/lang/String;
                move-result-object v0
                if-nez v0, :sbx_original
                const/4 v0, 0x1
                return v0
                :sbx_original
                nop
            """.trimIndent()
        )
    }
}

@Suppress("unused")
internal val samsungSixEnablePatch = bytecodePatch(
    description =
        "Keeps Samsung Browser's SIX extension runtime enabled independently of the " +
                "server-provided global config, so the Add-ons switch works and installed " +
                "extensions load on pages even when the config cannot be fetched.",
    default = true
) {
    compatibleWith(SAMSUNG_BROWSER)
    dependsOn(sharedExtensionPatch)

    execute {
        val method = sixStatusConfigFingerprint.match().method
        method.addInstructions(
            0,
            """
                const/4 v0, 0x1
                return v0
            """.trimIndent()
        )
    }
}

/**
 * Matches the details-transaction block inside SixPreferencesManager.runPreferenceClick.
 * The block is REPLACED by the Ad-blockers navigation (SbxDetailsNav): instead of the
 * in-place fragment transaction (which hides the pill and rebuilds the list visibly on
 * every pop), the details fragment opens in a sub ExtensionsActivity exactly the way the
 * Ad-blockers row opens ContentBlockPreferenceFragment. The injection point is the same
 * location the old SESL anim-id injection used, so every stock guard (secret mode,
 * default-ext dialog, limited, not-installed) has already run.
 */
private val sixDetailsTransactionFingerprint = Fingerprint(
    definingClass = "Lcom/sec/android/app/sbrowser/extensions/SixPreferencesManager;",
    name = "runPreferenceClick",
    returnType = "Z",
    parameters = listOf(
        "Landroidx/preference/Preference;",
        "Lcom/sec/android/app/sbrowser/common/extensions/SixAppData;",
        "Z"
    ),
    filters = listOf(
        methodCall(
            definingClass = "LQd/o0;",
            name = "f"
        ),
        methodCall(
            definingClass = "Landroidx/fragment/app/a;",
            name = "l"
        )
    )
)

private val sixUpdateInstalledListFingerprint = Fingerprint(
    definingClass = "Lcom/sec/android/app/sbrowser/extensions/SixPreferencesManager;",
    name = "updateSixInstalledList",
    returnType = "V",
    parameters = emptyList()
)

/**
 * Matches SixDetailsFragment.onCreateView(), whose return value is the details view. The
 * row is injected before each return so every path (including the early one taken when the
 * fragment has no SixAppData) gets the switch.
 */
private val sixDetailsCreateViewFingerprint = Fingerprint(
    definingClass = "Lcom/sec/android/app/sbrowser/extensions/SixDetailsFragment;",
    name = "onCreateView",
    parameters = listOf(
        "Landroid/view/LayoutInflater;",
        "Landroid/view/ViewGroup;",
        "Landroid/os/Bundle;"
    )
)

/**
 * Matches the Add-ons list fragment's onResume, where Samsung refreshes the list and
 * re-shows the floating "Get more add-ons" button. In the sub-activity flow this resume
 * happens behind the sliding window, so no pill work is needed any more. The hook keeps
 * only the CRX-cache prewarm and the duplicate-pill prune + toolbar highlight clear.
 */
private val extensionsFragmentResumeFingerprint = Fingerprint(
    definingClass = "Lcom/sec/android/app/sbrowser/extensions/ExtensionsFragment;",
    name = "onResume",
    returnType = "V",
    parameters = listOf()
)

/**
 * Adds an "Allow User Scripts" switch to Samsung's extension details screen.
 *
 * MV3 extensions that implement the userScripts API (Violentmonkey, Tampermonkey) show an
 * "Allow User Scripts" link on their options page that points at chrome://extensions.
 * Samsung Internet ships no such page, so the link dead-ends in "This site can't be
 * reached" and the grant can never be given. The switch is added where Chromium exposes it,
 * only for extensions whose manifest declares the permission, and records the full grant in
 * the profile before browser startup: the per-extension {@code user_scripts_enabled}
 * preference, the {@code userScripts} runtime-granted API permission, and the
 * {@code extensions.ui.developer_mode} flag (see SbxPrefs).
 *
 * The userScripts handlers and renderer schema ship in this build's libterrace.so, so the
 * grant makes {@code chrome.userScripts} available after the next browser start.
 */
@Suppress("unused")
internal val samsungSixUserScriptsRowPatch = bytecodePatch(
    description =
        "Ports the internet://extensions details onto Samsung's extension details " +
                "screen: the 'Allow User Scripts' switch (granted by writing the " +
                "user_scripts_enabled preference, the runtime-granted userScripts " +
                "permission and the developer-mode flag into the profile before browser " +
                "startup), site access, file URL access, the Chrome Web Store link and " +
                "the about rows (description, version, size, ID, source, manifest " +
                "version, optional permissions).",
    default = true
) {
    compatibleWith(SAMSUNG_BROWSER)
    dependsOn(sharedExtensionPatch)

    execute {
        // Details navigation, copied from the Ad-blockers row (user request: "copy the
        // transition from Add-ons -> Ad blockers"): instead of Samsung's in-place
        // fragment transaction — which hides the pill before the push (the "no button
        // colour" report) and visibly rebuilds the list on every pop — the extension
        // rows open SixDetailsFragment in a sub ExtensionsActivity through the SAME
        // ExtensionsActivity.startFragment call the Ad-blockers row's
        // onPreferenceStartFragment uses. The window transition, the pill riding it and
        // the invisible list refresh are then Samsung's own, unmodified.
        //
        // Injection point: immediately BEFORE the newInstance + transaction block, right
        // after the appBarLayout.setExpanded collapse — the same spot every stock guard
        // (secret mode, default-ext dialog, limited, not-installed) has already run, and
        // the same one the previous SESL anim-id injection used.
        //
        // Neutralize SixManager.isRunningSecretMode in runPreferenceClick and
        // updateSixInstalledList so Manage add-ons allows toggling switches and opening
        // SixDetailsFragment (which hosts "Allow in Secret mode") in Secret Mode.
        listOf(
            sixDetailsTransactionFingerprint.match().method,
            sixUpdateInstalledListFingerprint.match().method
        ).forEach { targetMethod ->
            val impl = targetMethod.implementation!!
            val secretCheckIndices = impl.instructions.mapIndexedNotNull { index, insn ->
                if (insn is ReferenceInstruction && insn.reference.toString().contains(
                        "Lcom/sec/android/app/sbrowser/extensions/SixManager;->isRunningSecretMode(Landroid/app/Activity;)Z"
                    )
                ) index else null
            }
            check(secretCheckIndices.isNotEmpty()) {
                "isRunningSecretMode not found in ${targetMethod.name}"
            }
            secretCheckIndices.sortedDescending().forEach { callIdx ->
                val moveIdx = impl.instructions.indexOfFirst {
                    it.opcode == Opcode.MOVE_RESULT && it.location.index > callIdx
                }
                check(moveIdx > callIdx) {
                    "move-result after isRunningSecretMode not found in ${targetMethod.name}"
                }
                val reg = (impl.instructions[moveIdx] as OneRegisterInstruction).registerA
                val constInsn = if (reg < 16) "const/4 v$reg, 0x0" else "const/16 v$reg, 0x0"
                targetMethod.replaceInstruction(moveIdx, constInsn)
            }
        }

        // The injected block carries one internal forward label (:sbx_details_stock_nav),
        // so it goes through addInstructionsWithLabels — plain addInstructions resolves a
        // compiled label to an ABSOLUTE instruction index in the destination method
        // (patcher-label-injection rule), which at this non-zero insertion point would
        // branch into Samsung's logging code. addInstructionsWithLabels rebases internal
        // labels onto the insertion index; no external labels are needed.
        run {
            val method = sixDetailsTransactionFingerprint.match().method
            val implementation = method.implementation!!
            val callIndex = implementation.instructions.indexOfFirst {
                it is ReferenceInstruction && it.reference.toString().let { r ->
                    // R8 renames shift per release (31.0.2.63: LQd/o0;->f).
                    r.contains("LQd/o0;->f") && r.contains("Landroidx/fragment/app/a;")
                }
            }
            check(callIndex >= 0) { "details transaction creation not found in runPreferenceClick" }
            val moveResultIndex = implementation.instructions.indexOfFirst {
                it.opcode == Opcode.MOVE_RESULT_OBJECT && it.location.index > callIndex
            }
            check(moveResultIndex > callIndex) { "transaction move-result not found" }
            // At this point Samsung has just produced the transaction object and is about
            // to configure it. navigate() reads the manager (p0) for the list activity and
            // the row's SixAppData (p2) for the id; on false it falls through to Samsung's
            // own transaction (navigation always works, only the transition degrades).
            // v0 is scratch at this point and every fall-through instruction after the
            // insertion re-initializes what it reads.
            method.addInstructionsWithLabels(
                moveResultIndex + 1,
                """
                    invoke-static {p0, p2}, ${SBX_DETAILS_NAV}->navigate(Ljava/lang/Object;Ljava/lang/Object;)Z
                    move-result v0
                    if-eqz v0, :sbx_details_stock_nav
                    const/4 v0, 0x1
                    return v0
                    :sbx_details_stock_nav
                    nop
                """.trimIndent()
            )
        }

        // The app bar is left entirely to Samsung on the pop side too: stock's
        // ExtensionsFragment.onViewCreated collapses it unconditionally and nothing in
        // the stock code path ever expands it again, so "restore the large header" was
        // our own invention — remove it to match the original APK's behaviour.
        // onResume runs when the Add-ons list resumes — behind the sliding window on the
        // pop now (the sub-activity flow), and on first show. It warms SbxExtensionInfo's
        // CRX cache on a background thread (the ~180 ms of main-thread work in
        // SixDetailsFragment.onCreateView that would otherwise stall frame 0 of the
        // sub-activity's window animation) and prunes the duplicate pill copies Samsung
        // inflates on every list rebuild. No pill animation: the pill rides its own
        // window's activity transition, Samsung-managed, full colour.
        run {
            val method = extensionsFragmentResumeFingerprint.match().method
            method.addInstructions(
                0,
                """
                    invoke-static {p0}, ${SBX_DETAILS_ROWS}->prewarmInfo(Ljava/lang/Object;)V
                    invoke-static {p0}, ${SBX_DETAILS_ANIM}->pruneFloatingButtons(Ljava/lang/Object;)V
                """.trimIndent()
            )
        }

        val method = sixDetailsCreateViewFingerprint.match().method
        val implementation = method.implementation!!
        val instructions = implementation.instructions.toList()
        // The frame the caller can still read at this point is the view being returned;
        // getView() is null while onCreateView() runs because the framework assigns mView
        // only after the call, so the return register is what the helper receives.
        val returnIndices = instructions.indices.filter { instructions[it].opcode == Opcode.RETURN_OBJECT }
        check(returnIndices.isNotEmpty()) { "onCreateView does not return an object" }
        // Everything that has to happen to the finished details view, in ONE block per
        // return site. Separate addInstructions passes cannot be used here: each one
        // reuses the return indices captured from the original instruction list, so after
        // the first pass shifts the list the later ones land early - which split
        // TerraceExtensionUtil.getInstance() from its move-result-object and the verifier
        // rejected the whole method (VerifyError at 0x11D, SixDetailsFragment.onCreateView).
        //
        // The view register is the one the method is about to return; getView() is still
        // null here because the framework assigns mView only after onCreateView returns.
        //
        // The details fragment now lives in its own sub ExtensionsActivity (the
        // Ad-blockers flow), so there is no pane to paint opaque, no draw-order to fix
        // and no pill to animate out — the old makeOpaque/prepareView/hideFloatingButton
        // hooks are gone. The row injection stays.
        for (returnIndex in returnIndices.sortedDescending()) {
            val viewRegister = (instructions[returnIndex] as OneRegisterInstruction).registerA
            method.addInstructions(
                returnIndex,
                """
                    invoke-static {p0, v$viewRegister}, ${SBX_DETAILS_ROWS}->inject(Ljava/lang/Object;Landroid/view/View;)Z
                """.trimIndent()
            )
        }
    }
}

/**
 * Matches Terrace.loadUrl(TerraceLoadUrlParams), the funnel every Java-initiated
 * navigation passes through before the native load: the omnibox, in-app links,
 * chrome.tabs.create/update and VIEW intents all arrive here.
 *
 * This is where the browser rewrites chrome:// to http:// (which is why a typed
 * chrome://extensions never reaches the renderer as a WebUI URL) and whitelists
 * internet:// hosts against TerraceConstants.WEB_UI_URLS.
 */
private val terraceLoadUrlFingerprint = Fingerprint(
    definingClass = "Lcom/sec/terrace/Terrace;",
    name = "loadUrl",
    returnType = "V",
    parameters = listOf("Lcom/sec/terrace/browser/TerraceLoadUrlParams;"),
    filters = listOf(
        methodCall(
            definingClass = "Lcom/sec/terrace/TerraceJni;",
            name = "get"
        )
    )
)

/**
 * Matches InterceptNavigationDelegateImpl.shouldIgnoreNavigation, which sees every
 * renderer-initiated navigation that bypasses the loadUrl funnel (a link on a page, an
 * extension's own tab). Returning true cancels the navigation - the same mechanism
 * Samsung's external-intent handling uses.
 */
private val shouldIgnoreNavigationFingerprint = Fingerprint(
    definingClass =
        "Lcom/sec/android/app/sbrowser/externalnav/external_intents/InterceptNavigationDelegateImpl;",
    name = "shouldIgnoreNavigation",
    returnType = "Z",
    parameters = listOf(
        "Lcom/sec/terrace/navigation_interception/TerraceNavigationParams;",
        "Ljava/lang/String;",
        "Z",
        "Z"
    ),
    filters = listOf(
        methodCall(
            definingClass = "Lcom/sec/terrace/navigation_interception/TerraceNavigationParams;",
            name = "isInPrimaryMainFrame"
        )
    )
)

/**
 * Matches the anonymous HashMap initializer backing TerraceConstants.WEB_UI_URLS.
 * Inserting {@code put("extensions", TRUE)} registers the host on the browser's own
 * internet:// scheme: loadUrl stops rewriting it to chrome://urls, and the omnibox
 * starts suggesting internet://extensions, exactly like internet://version.
 */
private val webUiUrlsInitFingerprint = Fingerprint(
    definingClass = "Lcom/sec/terrace/TerraceConstants\$1;",
    name = "<init>",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.CONSTRUCTOR),
    strings = listOf("serviceworker-internals")
)

/**
 * Matches Terrace.didFinishLoad(int, String, boolean), the native page-load-finished callback.
 * Restored tabs never pass through loadUrl, so this is where the extensions page's bridge is
 * re-added after session restore.
 */
private val terraceDidFinishLoadFingerprint = Fingerprint(
    definingClass = "Lcom/sec/terrace/Terrace;",
    name = "didFinishLoad",
    returnType = "V",
    parameters = listOf("I", "Ljava/lang/String;", "Z")
)

/**
 * Matches Terrace.notifyDidStartNavigation(NavigationHandle), called for every primary
 * main-frame navigation before it commits. The extensions page switches its tab's
 * force-dark exemption on and off here.
 */
private val terraceDidStartNavigationFingerprint = Fingerprint(
    definingClass = "Lcom/sec/terrace/Terrace;",
    name = "notifyDidStartNavigation",
    returnType = "V",
    parameters = listOf("Lorg/chromium/content_public/browser/NavigationHandle;")
)

/**
 * Matches TerraceSecurityStateModel.getSecurityLevelForWebContents(Terrace), the one
 * funnel the omnibox security button and the Privacy info sheet read the page's
 * Chromium ConnectionSecurityLevel through.
 */
private val terraceSecurityLevelFingerprint = Fingerprint(
    definingClass = "Lcom/sec/terrace/TerraceSecurityStateModel;",
    name = "getSecurityLevelForWebContents",
    returnType = "I",
    parameters = listOf("Lcom/sec/terrace/Terrace;")
)

/**
 * Matches UrlUtils' static initializer, whose ACCEPTED_SCHEMES set gates every external
 * VIEW intent. The stock list admits internet-native but not internet, so an
 * internet:// URL from adb, a shortcut or another app is dropped as an invalid address
 * (onNewIntent logs "shouldIgnoreIntent") before any loadUrl hook can see it.
 */
private val urlUtilsClinitFingerprint = Fingerprint(
    definingClass = "Lcom/sec/android/app/sbrowser/common/utils/UrlUtils;",
    name = "<clinit>",
    strings = listOf("internet-native")
)

private val summaryPageControllerInitFingerprint = Fingerprint(
    definingClass = "Lcom/sec/android/app/sbrowser/artificial_intelligence/common/SummaryPageController;",
    name = "init",
    returnType = "V",
    parameters = listOf(
        "Landroid/content/Context;",
        "Lcom/sec/android/app/sbrowser/common/model/sbrowser_tab/JavascriptDelegate;",
        "Lcom/sec/android/app/sbrowser/artificial_intelligence/common/SummaryPageController\$Callback;",
        "I"
    )
)

private val summaryPageControllerRobotsFingerprint = Fingerprint(
    definingClass = "Lcom/sec/android/app/sbrowser/artificial_intelligence/common/SummaryPageController;",
    name = "isRobotsIndexBlocked",
    returnType = "V",
    parameters = listOf(
        "Lcom/sec/android/app/sbrowser/common/model/sbrowser_tab/JavascriptDelegate;",
        "Lcom/sec/android/app/sbrowser/artificial_intelligence/common/SummaryPageController\$Callback;"
    )
)
/**
 * Gives Samsung Internet a working chrome://extensions page.
 *
 * This build ships no extensions WebUI and rewrites typed chrome:// URLs to http://, so
 * MV3 extensions' "Allow user scripts" links (Violentmonkey, Tampermonkey) dead-end.
 * The patch:
 *  1. registers {@code extensions} in TerraceConstants.WEB_UI_URLS, so the browser's own
 *     internet://extensions URL is valid and the omnibox suggests it;
 *  2. intercepts both navigation funnels (loadUrl for Java-initiated, shouldIgnoreNavigation
 *     for renderer-initiated) and renders the extensions page into the tab itself with
 *     Terrace.loadDataWithBaseURL under the internet://extensions URL (SbxPageBridge) - a
 *     real document in the tab and not a loopback server. The helper only ever consumes
 *     the two exact page literals; every other URL falls through untouched, so normal
 *     browsing cannot be affected (a previous Tab.loadUrl attempt with a wider matcher
 *     broke all navigation and was reverted).
 *
 * {@code ?id=<extension-id>} is honoured and highlights that extension, matching
 * Chromium's details-view deep link.
 */
@Suppress("unused")
internal val samsungSixExtensionsPagePatch = bytecodePatch(
    description =
        "Adds an internet://extensions page (the chrome://extensions equivalent) rendered " +
                "in a tab, with the extension list, enable toggles, details links and the " +
                "user scripts grant, so MV3 extensions' Allow User Scripts links work and " +
                "the page is suggested by the omnibox. Adds Install from file to the Add-ons screen.",
    default = true
) {
    compatibleWith(SAMSUNG_BROWSER)
    dependsOn(sharedExtensionPatch)
    dependsOn(addSamsungExtensionsManifestPatch)

    execute {
        extensionsFragmentResumeFingerprint.match().method.addInstructions(
            0,
            "invoke-static {p0}, ${SBX_DETAILS_ROWS}->bindAddons(Ljava/lang/Object;)V"
        )

        // 1. Register the host so internet://extensions survives the WebUI whitelist
        //    (and is suggested by the omnibox). Inserted before the constructor's
        //    return, where v0 already holds the FALSE and v1 the key Boolean constants.
        val init = webUiUrlsInitFingerprint.match().method
        val initImpl = init.implementation!!
        val initInstructions = initImpl.instructions.toList()
        val returnIndex = initInstructions.indexOfLast { it.opcode == Opcode.RETURN_VOID }
        check(returnIndex > 0) { "WEB_UI_URLS <init> has no return" }
        init.addInstructions(
            returnIndex,
            """
                const-string v1, "extensions"
                sget-object v0, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;
                invoke-virtual {p0, v1, v0}, Ljava/util/AbstractMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
            """.trimIndent()
        )

        // 2a. Java-initiated funnel. Inserted at method entry, mirroring the verified
        //     options-page patch shape (label directly before the trailing nop): labels
        //     anchored at non-zero insert positions mis-assemble in this patcher, so the
        //     hook is a self-contained prologue that re-reads the URL itself - getUrl()
        //     is a pure getter, so calling it twice is harmless. The method's parameters
        //     sit in registers above v15, hence invoke-virtual/range and the move of the
        //     receiver (the Terrace the page is rendered into) into v1.
        // addInstructionsWithLabels: the DevTools patch injects its own prologue into this
        // same method, and a label compiled by plain addInstructions resolves to an absolute
        // index, so the block inserted second would branch into the first one's body.
        val loadUrl = terraceLoadUrlFingerprint.match().method
        loadUrl.addInstructionsWithLabels(
            0,
            """
                invoke-virtual/range {p1 .. p1}, Lcom/sec/terrace/browser/TerraceLoadUrlParams;->getUrl()Ljava/lang/String;
                move-result-object v0
                move-object/from16 v1, p0
                invoke-static {v0, v1}, ${SBX_EXTENSIONS_PAGE}->handleLoadUrl(Ljava/lang/String;Ljava/lang/Object;)Z
                move-result v1
                if-eqz v1, :sbx_ext_page_original
                return-void
                :sbx_ext_page_original
                nop
            """.trimIndent()
        )

        // 2b. Renderer-initiated funnel, same entry-prologue shape. p2 is the URL and
        //     lives above v15, so it is moved into a low register first - the original
        //     body's own identical move follows and stays harmless. The receiver goes to
        //     v3 so the helper can re-issue the load through its client. v0/v2/v3 are
        //     written by the original body before any read, so clobbering them at entry
        //     is safe.
        val ignoreNav = shouldIgnoreNavigationFingerprint.match().method
        ignoreNav.addInstructionsWithLabels(
            0,
            """
                move-object/from16 v2, p2
                move-object/from16 v3, p0
                invoke-static {v2, v3}, ${SBX_EXTENSIONS_PAGE}->shouldIgnoreNavigation(Ljava/lang/String;Ljava/lang/Object;)Z
                move-result v0
                if-eqz v0, :sbx_ext_page_original
                const/4 v0, 0x1
                return v0
                :sbx_ext_page_original
                nop
            """.trimIndent()
        )

        // 2c. Session restore replays the page without loadUrl, so the bridge is missing;
        //     the helper re-adds it once the page finishes. .locals 2 keeps every parameter
        //     in a low register, so a plain invoke reaches them without moves.
        terraceDidFinishLoadFingerprint.match().method.addInstructions(
            0,
            """
                invoke-static {p0, p2, p3}, ${SBX_EXTENSIONS_PAGE}->onPageFinished(Ljava/lang/Object;Ljava/lang/String;Z)V
            """.trimIndent()
        )

        // 2c'. "Force Dark mode for web content" auto-darkens every page, ours included.
        //      The helper sets the Terrace's should_apply_pcs flag (native: the site's own
        //      theme) for navigations to the page and clears it for the next one
        //      elsewhere. .locals 1, so p0/p1 are low registers.
        terraceDidStartNavigationFingerprint.match().method.addInstructions(
            0,
            """
                invoke-static {p0, p1}, ${SBX_EXTENSIONS_PAGE}->onNavigationStarted(Ljava/lang/Object;Ljava/lang/Object;)V
            """.trimIndent()
        )

        // 2d. The page is committed from inline HTML, which Chromium rates WARNING (6):
        //     the omnibox shows the unlocked icon and Privacy info says "Unsecure
        //     connection". Report NONE (0) for the extensions page, the level Samsung's
        //     own internal pages have, which hides the security icon. Same entry-prologue
        //     shape; .locals 1 and the original body writes v0 before reading it.
        terraceSecurityLevelFingerprint.match().method.addInstructionsWithLabels(
            0,
            """
                invoke-static {p0}, ${SBX_EXTENSIONS_PAGE}->isPageTerrace(Ljava/lang/Object;)Z
                move-result v0
                if-eqz v0, :sbx_ext_page_original
                const/4 v0, 0x0
                return v0
                :sbx_ext_page_original
                nop
            """.trimIndent()
        )

        // 3. Admit the internet scheme in UrlUtils.ACCEPTED_SCHEMES so external VIEW
        //    intents (adb, shortcuts, other apps) reach loadUrl instead of being
        //    dropped as an invalid web address. Read the exact sput-object register.
        val clinit = urlUtilsClinitFingerprint.match().method
        val clinitImpl = clinit.implementation!!
        val clinitInstructions = clinitImpl.instructions.toList()
        val sputIndex = clinitInstructions.indexOfFirst {
            it.opcode == Opcode.SPUT_OBJECT &&
                    (it as ReferenceInstruction).reference.toString()
                        .contains("UrlUtils;->ACCEPTED_SCHEMES")
        }
        check(sputIndex > 0) { "UrlUtils <clinit> ACCEPTED_SCHEMES sput not found" }
        val setReg = (clinitInstructions[sputIndex] as OneRegisterInstruction).registerA
        val strReg = if (setReg == 0) 1 else 0
        clinit.addInstructions(
            sputIndex + 1,
            """
                const-string v$strReg, "internet"
                invoke-virtual {v$setReg, v$strReg}, Ljava/util/HashSet;->add(Ljava/lang/Object;)Z
            """.trimIndent()
        )

        // 4. Skip Browsing Assist's summarize_controller.js injection & SiTextIsRobotsIndexBlocked()
        //    check on extension/internal pages (which otherwise throws Uncaught ReferenceError on
        //    Violentmonkey's options page). Both blocks carry internal labels and use
        //    addInstructionsWithLabels.
        summaryPageControllerInitFingerprint.match().method.addInstructionsWithLabels(
            0,
            """
                invoke-static {p1}, ${SBX_EXTENSIONS_PAGE}->shouldSkipSummaryScript(Ljava/lang/Object;)Z
                move-result v0
                if-eqz v0, :sbx_summary_init_original
                if-eqz p2, :sbx_summary_init_ret
                sget-object v0, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;
                invoke-interface {p2, v0}, Lcom/sec/android/app/sbrowser/artificial_intelligence/common/SummaryPageController${'$'}Callback;->onResult(Ljava/lang/Object;)V
                :sbx_summary_init_ret
                return-void
                :sbx_summary_init_original
                nop
            """.trimIndent()
        )

        summaryPageControllerRobotsFingerprint.match().method.addInstructionsWithLabels(
            0,
            """
                invoke-static {p0}, ${SBX_EXTENSIONS_PAGE}->shouldSkipSummaryScript(Ljava/lang/Object;)Z
                move-result v0
                if-eqz v0, :sbx_summary_robots_original
                if-eqz p1, :sbx_summary_robots_ret
                sget-object v0, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;
                invoke-interface {p1, v0}, Lcom/sec/android/app/sbrowser/artificial_intelligence/common/SummaryPageController${'$'}Callback;->onResult(Ljava/lang/Object;)V
                :sbx_summary_robots_ret
                return-void
                :sbx_summary_robots_original
                nop
            """.trimIndent()
        )
    }
}

// ---------------------------------------------------------------------------
// Add-ons flow: the per-extension rows are stripped out of the More menu popup
// (and saved); tapping the Add-ons row (action_extensions) opens a compact
// OneUI SESL floating popup listing the enabled user extensions plus a
// "Manage add-ons" entry that launches Samsung's ExtensionsActivity. Samsung's
// ExtensionContainerBottomSheet (SixStatus.isSupportedExtContainer) is
// deliberately NOT used - it is an ugly full-screen sheet with broken rows.
// ---------------------------------------------------------------------------

private val appMenuMoreOnExtensionFingerprint = Fingerprint(
    definingClass = "Lcom/sec/android/app/sbrowser/main_view/menu/AppMenuMore;",
    name = "onExtension",
    returnType = "V",
    parameters = listOf(),
    filters = listOf(
        methodCall(
            definingClass = "Lcom/sec/android/app/sbrowser/main_view/menu/AppMenuHidden;",
            name = "launchExtensionsActivity",
            parameters = listOf(),
            returnType = "V",
            opcode = Opcode.INVOKE_VIRTUAL,
        )
    )
)

/** Matches ExtensionActionPopupContents.launchExtensionView - the
 * CalledByNative entry the runtime uses to (re)launch the extension action
 * popup. Registers the live contents so a tab change or a main-frame
 * navigation can dismiss it (fix 3). */
private val extensionPopupLaunchFingerprint = Fingerprint(
    definingClass = "Lcom/sec/terrace/browser/extensions/ExtensionActionPopupContents;",
    name = "launchExtensionView",
    returnType = "Z",
    parameters = listOf("Lorg/chromium/content_public/browser/WebContents;", "I", "I")
)

/** Matches ExtensionActionPopupContents.dismissPopup - the full close: the
 * PopupWindow, the native popup and the render view. Unregisters the
 * contents; the auto-dismiss helper calls this method reflectively. */
private val extensionPopupDismissFingerprint = Fingerprint(
    definingClass = "Lcom/sec/terrace/browser/extensions/ExtensionActionPopupContents;",
    name = "dismissPopup",
    returnType = "V",
    parameters = listOf()
)

/** Matches TabManager.onCurrentTabChanged - fires when the current tab
 * selection changes (auto-dismiss trigger, fix 3). */
private val tabCurrentChangedFingerprint = Fingerprint(
    definingClass = "Lcom/sec/android/app/sbrowser/tab_manager/TabManager;",
    name = "onCurrentTabChanged",
    returnType = "V",
    parameters = listOf("Lcom/sec/android/app/sbrowser/sbrowser_tab/SBrowserTab;")
)

/** Matches TabManager.onBackgroundTabOpened - fires when a new background tab
 * is created (the settings-gear-in-popup scenario, fix 3). */
private val tabBackgroundOpenedFingerprint = Fingerprint(
    definingClass = "Lcom/sec/android/app/sbrowser/tab_manager/TabManager;",
    name = "onBackgroundTabOpened",
    returnType = "V",
    parameters = listOf("I")
)

/** Matches MoreMenuHandler.updateMenuItems() — the popup's item assembly. The strip
 * call lands after Samsung's onPrepareOptionsMenu and before the emptiness check
 * counts the lists. */
private val moreMenuUpdateItemsFingerprint = Fingerprint(
    definingClass = "Lcom/sec/android/app/sbrowser/toolbar/MoreMenuHandler;",
    name = "updateMenuItems",
    returnType = "Z",
    parameters = listOf(),
    filters = listOf(
        methodCall(
            definingClass = "Lcom/sec/android/app/sbrowser/toolbar/MoreMenuInterface;",
            name = "onPrepareOptionsMenu"
        )
    )
)

/**
 * Matches CustomizeMenuModel.menuInflate — where Samsung appends one row per installed
 * extension (group extensions_menu_group) into the shared menu model the More menu
 * popup copies from. Nothing hooks it here on 31.x: the strip happens at popup time
 * (step 2) so the Layout-and-menus editor and the toolbar keep working. This
 * fingerprint only pins the group id the popup strip uses is still the one Samsung's
 * own code removes-and-rebuilds (fail fast if Samsung moves the group).
 */
private val customizeMenuInflateFingerprint = Fingerprint(
    definingClass = "Lcom/sec/android/app/sbrowser/common/customize_toolbar/CustomizeMenuModel;",
    name = "menuInflate",
    returnType = "V",
    parameters = listOf()
)

/**
 * Matches ExtensionActionPopupContents.<init> — computes initial max width/height
 * (800dp x 600dp) and passes them to ExtensionActionPopupContentsJni.init, which
 * calls native EnableAutoResize(min, max). Clamping the max height to the available
 * vertical band (below the top toolbar in landscape) lets Blink enable vertical
 * scrollbars inside the extension popup when its content overflows.
 */
private val extensionPopupInitFingerprint = Fingerprint(
    definingClass = "Lcom/sec/terrace/browser/extensions/ExtensionActionPopupContents;",
    name = "<init>",
    returnType = "V",
    parameters = listOf(
        "J",
        "Lorg/chromium/content_public/browser/WebContents;",
        "Ljava/lang/String;",
        "Z"
    )
)

/**
 * Matches ExtensionActionPopupContents.updatePopupSize(II) — clamps the requested popup
 * height to the available vertical band and synchronizes mThinWebView.resizeWebContents.
 */
private val extensionPopupUpdateSizeFingerprint = Fingerprint(
    definingClass = "Lcom/sec/terrace/browser/extensions/ExtensionActionPopupContents;",
    name = "updatePopupSize",
    returnType = "V",
    parameters = listOf("I", "I")
)

private val extensionPopupLaunchContentFingerprint = Fingerprint(
    definingClass = "Lcom/sec/terrace/browser/extensions/ExtensionActionPopupContents;",
    name = "launchExtensionContent",
    returnType = "Landroid/widget/FrameLayout;",
    parameters = listOf("I", "I")
)

private val extensionPopupBoundsChangedFingerprint = Fingerprint(
    definingClass = "Lcom/sec/terrace/browser/extensions/ExtensionActionPopupContents;",
    name = "onPopupBoundsChanged",
    returnType = "V",
    parameters = listOf("I", "I")
)

private val floatingPopupShowFingerprint = Fingerprint(
    definingClass = "Lcom/sec/terrace/browser/extensions/ExtensionActionPopup\$FloatingPopupPresenter;",
    name = "show",
    returnType = "Z",
    parameters = listOf("Landroid/view/View;", "I", "I")
)

private val floatingPopupUpdatePosFingerprint = Fingerprint(
    definingClass = "Lcom/sec/terrace/browser/extensions/ExtensionActionPopup\$FloatingPopupPresenter;",
    name = "updatePopupPosition",
    returnType = "V",
    parameters = listOf()
)

private val floatingPopupDismissFingerprint = Fingerprint(
    definingClass = "Lcom/sec/terrace/browser/extensions/ExtensionActionPopup\$FloatingPopupPresenter;",
    name = "dismiss",
    returnType = "V",
    parameters = listOf()
)

private val floatingPopupOnDismissedFingerprint = Fingerprint(
    definingClass = "Lcom/sec/terrace/browser/extensions/ExtensionActionPopup\$FloatingPopupPresenter;",
    name = "onPopupDismissed",
    returnType = "V",
    parameters = listOf()
)

private val floatingPopupUpdateBgFingerprint = Fingerprint(
    definingClass = "Lcom/sec/terrace/browser/extensions/ExtensionActionPopup\$FloatingPopupPresenter;",
    name = "updateBackgroundColor",
    returnType = "V",
    parameters = listOf("I")
)

@Suppress("unused")
internal val samsungAddonsSubMenuPatch = bytecodePatch(
    description =
        "Replaces the per-extension rows in the More menu popup with a compact OneUI " +
                "sub-menu: the popup keeps only the Add-ons entry (the Layout-and-menus " +
                "editor and the toolbar are untouched), and tapping it opens a floating " +
                "SESL popup styled like the More menu itself, listing the enabled user " +
                "extensions (icon + name; tapping one runs its extension action popup) " +
                "with a Manage add-ons entry that launches the Add-ons activity. With no " +
                "user extensions the Add-ons row keeps launching the activity directly. " +
                "Adds background dim, scrollbars, phone-size layout/scale optimization, " +
                "safe-area clamping, and auto-dismiss on tab/navigation changes.",
    default = true
) {
    compatibleWith(SAMSUNG_BROWSER)
    dependsOn(sharedExtensionPatch)

    execute {
        // 1. More-menu popup: strip every extensions_menu_group item from the
        //    popup-local lists right after Samsung's onPrepareOptionsMenu ran, before
        //    the emptiness check counts them. The helper SAVES the stripped rows (and
        //    the Add-ons row's icon) for the sub-menu, and the MoreMenuHandler instance
        //    for its private getXOffset/getYOffset anchors. Only the popup reads these
        //    lists — the customize editor and toolbar build from the model directly.
        run {
            val method = moreMenuUpdateItemsFingerprint.match().method
            val impl = method.implementation!!
            val instructions = impl.instructions.toList()
            val prepareIndex = instructions.indexOfFirst {
                it is ReferenceInstruction && it.reference.toString()
                    .contains("MoreMenuInterface;->onPrepareOptionsMenu")
            }
            check(prepareIndex >= 0) { "updateMenuItems onPrepareOptionsMenu call not found" }
            val next = instructions.getOrNull(prepareIndex + 1)
            val afterResult = if (next != null && next.opcode == Opcode.MOVE_RESULT_OBJECT) 2 else 1
            method.addInstructions(
                prepareIndex + afterResult,
                "invoke-static {p0}, $SBX_ADDONS_MENU->stripMoreMenuExtensions(Ljava/lang/Object;)V\n"
            )
        }

        // 2. Fail fast if Samsung moved the extension menu group out of the model that
        //    updateExtensionMenuIfNeeded feeds: the strip removes by group id, so a
        //    renamed group would silently stop stripping. menuInflate's body calls
        //    updateMenuItems -> updateExtensionMenuIfNeeded; its presence here pins the
        //    structure. (No code change; match-only.)
        customizeMenuInflateFingerprint.match()

        // 3a. Clamp initial max width and max height in ExtensionActionPopupContents.<init>
        //     before they are stored in mPendingPopupWidth / mPendingPopupHeight and passed
        //     to ExtensionActionPopupContentsJni.init (native EnableAutoResize). Insert
        //     higher index (height) first so lower index (width) does not shift.
        run {
            val method = extensionPopupInitFingerprint.match().method
            val instructions = method.implementation!!.instructions.toList()
            val heightIndex = instructions.indexOfLast {
                it is ReferenceInstruction && it.reference.toString()
                    .contains("ExtensionActionPopupContents;->mPendingPopupHeight:I")
            }
            val widthIndex = instructions.indexOfLast {
                it is ReferenceInstruction && it.reference.toString()
                    .contains("ExtensionActionPopupContents;->mPendingPopupWidth:I")
            }
            check(heightIndex > 0) { "ExtensionActionPopupContents.<init> mPendingPopupHeight iput not found" }
            check(widthIndex > 0) { "ExtensionActionPopupContents.<init> mPendingPopupWidth iput not found" }

            fun injectClamp(idx: Int, fnName: String) {
                val insn = instructions[idx] as TwoRegisterInstruction
                val valReg = insn.registerA
                val thisReg = insn.registerB
                method.addInstructions(
                    idx,
                    "invoke-static {v$thisReg, v$valReg}, $SBX_EXTENSION_POPUP->$fnName(Ljava/lang/Object;I)I\n" +
                            "move-result v$valReg\n"
                )
            }
            if (heightIndex > widthIndex) {
                injectClamp(heightIndex, "clampMaxHeight")
                injectClamp(widthIndex, "clampMaxWidth")
            } else {
                injectClamp(widthIndex, "clampMaxWidth")
                injectClamp(heightIndex, "clampMaxHeight")
            }
        }

        // 3b. Clamp requested popup width/height and synchronize mThinWebView.resizeWebContents
        //     at the head of ExtensionActionPopupContents.updatePopupSize(II).
        run {
            val method = extensionPopupUpdateSizeFingerprint.match().method
            method.addInstructions(
                0,
                "invoke-static {p0, p1, p2}, $SBX_EXTENSION_POPUP->onBeforeUpdatePopupSize(Ljava/lang/Object;II)I\n" +
                        "move-result p2\n"
            )
        }

        // 3c. Attach scrollbar overlay and unlock native scrollbars right after
        //     mExtensionView is assigned in launchExtensionContent(II) (before p0 is
        //     overwritten with mThinWebView).
        run {
            val method = extensionPopupLaunchContentFingerprint.match().method
            val instructions = method.implementation!!.instructions.toList()
            val iputIdx = instructions.indexOfLast {
                it is ReferenceInstruction && it.reference.toString()
                    .contains("ExtensionActionPopupContents;->mExtensionView:Landroid/widget/FrameLayout;")
            }
            check(iputIdx >= 0) { "launchExtensionContent mExtensionView iput-object not found" }
            val insn = instructions[iputIdx] as TwoRegisterInstruction
            val viewReg = insn.registerA
            val thisReg = insn.registerB
            method.addInstructions(
                iputIdx + 1,
                "invoke-static {v$thisReg, v$viewReg}, $SBX_EXTENSION_POPUP->onContentViewCreated(Ljava/lang/Object;Landroid/widget/FrameLayout;)V\n"
            )
        }

        // 3d. FloatingPopupPresenter.show(View, II): insert onFloatingPopupShown after
        //     rememberPopupBounds first (higher index), then adjustPopupBounds after
        //     calculatePopupBounds (lower index).
        run {
            val method = floatingPopupShowFingerprint.match().method
            val instructions = method.implementation!!.instructions.toList()
            val rememberIdx = instructions.indexOfFirst {
                it is ReferenceInstruction && it.reference.toString()
                    .contains("FloatingPopupPresenter;->rememberPopupBounds([I)V")
            }
            val calcIdx = instructions.indexOfFirst {
                it is ReferenceInstruction && it.reference.toString()
                    .contains("FloatingPopupPresenter;->calculatePopupBounds()[I")
            }
            check(rememberIdx >= 0) { "FloatingPopupPresenter.show rememberPopupBounds call not found" }
            check(calcIdx >= 0 && calcIdx + 1 < instructions.size) {
                "FloatingPopupPresenter.show calculatePopupBounds call not found"
            }
            val moveInsn = instructions[calcIdx + 1]
            check(moveInsn.opcode == Opcode.MOVE_RESULT_OBJECT) {
                "FloatingPopupPresenter.show expected move-result-object after calculatePopupBounds"
            }
            val remThisReg = (instructions[rememberIdx] as FiveRegisterInstruction).registerC
            val calcThisReg = (instructions[calcIdx] as FiveRegisterInstruction).registerC
            val boundsReg = (moveInsn as OneRegisterInstruction).registerA

            if (rememberIdx > calcIdx + 1) {
                method.addInstructions(
                    rememberIdx + 1,
                    "invoke-static {v$remThisReg}, $SBX_EXTENSION_POPUP->onFloatingPopupShown(Ljava/lang/Object;)V\n"
                )
                method.addInstructions(
                    calcIdx + 2,
                    "invoke-static {v$calcThisReg, v$boundsReg}, $SBX_EXTENSION_POPUP->adjustPopupBounds(Ljava/lang/Object;[I)[I\n" +
                            "move-result-object v$boundsReg\n"
                )
            } else {
                method.addInstructions(
                    calcIdx + 2,
                    "invoke-static {v$calcThisReg, v$boundsReg}, $SBX_EXTENSION_POPUP->adjustPopupBounds(Ljava/lang/Object;[I)[I\n" +
                            "move-result-object v$boundsReg\n"
                )
                method.addInstructions(
                    rememberIdx + 1,
                    "invoke-static {v$remThisReg}, $SBX_EXTENSION_POPUP->onFloatingPopupShown(Ljava/lang/Object;)V\n"
                )
            }
        }

        // 3e. FloatingPopupPresenter.updatePopupPosition(): adjust calculated bounds.
        run {
            val method = floatingPopupUpdatePosFingerprint.match().method
            val instructions = method.implementation!!.instructions.toList()
            val calcIdx = instructions.indexOfFirst {
                it is ReferenceInstruction && it.reference.toString()
                    .contains("FloatingPopupPresenter;->calculatePopupBounds()[I")
            }
            check(calcIdx >= 0 && calcIdx + 1 < instructions.size) {
                "FloatingPopupPresenter.updatePopupPosition calculatePopupBounds call not found"
            }
            val moveInsn = instructions[calcIdx + 1]
            check(moveInsn.opcode == Opcode.MOVE_RESULT_OBJECT) {
                "FloatingPopupPresenter.updatePopupPosition expected move-result-object"
            }
            val calcThisReg = (instructions[calcIdx] as FiveRegisterInstruction).registerC
            val boundsReg = (moveInsn as OneRegisterInstruction).registerA
            method.addInstructions(
                calcIdx + 2,
                "invoke-static {v$calcThisReg, v$boundsReg}, $SBX_EXTENSION_POPUP->adjustPopupBounds(Ljava/lang/Object;[I)[I\n" +
                        "move-result-object v$boundsReg\n"
            )
        }

        // 3f. Dim dismiss, scrollbar refresh/color sync, and page-load phone-fit hooks.
        floatingPopupDismissFingerprint.match().method.addInstructions(
            0,
            "invoke-static {p0}, $SBX_EXTENSION_POPUP->onFloatingPopupDismissed(Ljava/lang/Object;)V\n"
        )
        floatingPopupOnDismissedFingerprint.match().method.addInstructions(
            0,
            "invoke-static {p0}, $SBX_EXTENSION_POPUP->onFloatingPopupDismissed(Ljava/lang/Object;)V\n"
        )
        floatingPopupUpdateBgFingerprint.match().method.addInstructions(
            0,
            "invoke-static {p0, p1}, $SBX_EXTENSION_POPUP->onContentBackgroundColorChanged(Ljava/lang/Object;I)V\n"
        )
        extensionPopupBoundsChangedFingerprint.match().method.addInstructions(
            0,
            "invoke-static {p0, p1, p2}, $SBX_EXTENSION_POPUP->onPopupBoundsChanged(Ljava/lang/Object;II)V\n"
        )
        terraceDidFinishLoadFingerprint.match().method.addInstructions(
            0,
            "invoke-static {p0}, $SBX_EXTENSION_POPUP->onTerraceDidFinishLoad(Ljava/lang/Object;)V\n"
        )

        // 4. onExtension has only p0. A boolean result in v0 would overwrite the menu receiver.
        appMenuMoreOnExtensionFingerprint.match().apply {
            method.replaceInstruction(
                instructionMatches.single().index,
                "invoke-static {p0}, $SBX_ADDONS_MENU->onAddonsClicked(Ljava/lang/Object;)V"
            )
        }

        // 5. Auto-dismiss the extension action popup (fix 3). Registration: the
        //    CalledByNative launchExtensionView entry marks the live contents;
        //    dismissPopup unregisters them. Triggers: current-tab selection change and
        //    background tab creation (both TabManager observers) and every main-frame
        //    navigation on a Terrace that is not the popup's own web view. All
        //    injections are label-free single calls at index 0, so they compose with
        //    the existing hooks on Terrace.notifyDidStartNavigation (DevTools +
        //    extensions page hooks live on the same method).
        extensionPopupLaunchFingerprint.match().method.addInstructions(
            0,
            "invoke-static {p0}, $SBX_EXTENSION_POPUP->popupShown(Ljava/lang/Object;)V\n"
        )
        // dismissPopup gets a LABEL-BEARING prologue: the helper returns a boolean —
        // true = the close animation is playing and the stock body must NOT run now
        // (it is re-invoked reflectively after the animation; that pass goes through
        // the same prologue and falls through). No other patch injects into this
        // method, so addInstructionsWithLabels at index 0 is safe (patcher rule: two
        // label-bearing prologues on one method only compose via addInstructionsWithLabels).
        extensionPopupDismissFingerprint.match().method.addInstructionsWithLabels(
            0,
            """
                invoke-static {p0}, $SBX_EXTENSION_POPUP->popupDismissed(Ljava/lang/Object;)Z
                move-result v0
                if-eqz v0, :sbx_close_original
                return-void
                :sbx_close_original
                nop
            """.trimIndent()
        )
        tabCurrentChangedFingerprint.match().method.addInstructions(
            0,
            "invoke-static {p1}, $SBX_EXTENSION_POPUP->onTabChanged(Ljava/lang/Object;)V\n"
        )
        tabBackgroundOpenedFingerprint.match().method.addInstructions(
            0,
            "invoke-static {p1}, $SBX_EXTENSION_POPUP->onBackgroundTabOpened(I)V\n"
        )
        terraceDidStartNavigationFingerprint.match().method.addInstructions(
            0,
            "invoke-static {p0, p1}, $SBX_EXTENSION_POPUP->onNavigationStarted(Ljava/lang/Object;Ljava/lang/Object;)V\n"
        )
    }
}
