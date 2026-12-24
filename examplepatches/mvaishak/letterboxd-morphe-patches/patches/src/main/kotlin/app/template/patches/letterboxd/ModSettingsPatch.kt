package app.template.patches.letterboxd

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.patch.stringOption
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.template.patches.shared.Constants.COMPATIBILITY_LETTERBOXD
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.formats.Instruction35c
import org.w3c.dom.Element

/** First index in [this] of an `invoke-*` whose target method is named [methodName]. */
private fun MutableMethod.indexOfCall(methodName: String): Int =
    implementation!!.instructions.toList().indexOfFirst {
        (it as? ReferenceInstruction)?.reference?.toString()?.contains("->$methodName(") == true
    }

private const val SETTINGS_ACTIVITY = "app.template.extension.settings.ModSettingsActivity"
private const val LABEL_STRING = "morphe_mod_settings"

/**
 * Registers [SETTINGS_ACTIVITY] in the manifest, adds a launcher long-press shortcut that opens
 * it, and a string for the shortcut label. The activity class itself ships in the extension.
 */
internal val modSettingsResourcePatch = resourcePatch {
    execute {
        document("res/values/strings.xml").use { document ->
            val resources = document.documentElement
            val already = document.getElementsByTagName("string").let { nodes ->
                (0 until nodes.length).any { (nodes.item(it) as Element).getAttribute("name") == LABEL_STRING }
            }
            if (!already) {
                resources.appendChild(
                    document.createElement("string").apply {
                        setAttribute("name", LABEL_STRING)
                        textContent = "Letterboxd Mods"
                    },
                )
            }
        }

        document("AndroidManifest.xml").use { document ->
            val manifest = document.documentElement
            val hasVibrate = document.getElementsByTagName("uses-permission").let { nodes ->
                (0 until nodes.length).any {
                    (nodes.item(it) as Element).getAttribute("android:name") == "android.permission.VIBRATE"
                }
            }
            if (!hasVibrate) {
                manifest.appendChild(
                    document.createElement("uses-permission").apply {
                        setAttribute("android:name", "android.permission.VIBRATE")
                    },
                )
            }

            val application = document.getElementsByTagName("application").item(0) as Element
            application.appendChild(
                document.createElement("activity").apply {
                    setAttribute("android:name", SETTINGS_ACTIVITY)
                    setAttribute("android:exported", "false")
                    setAttribute("android:enableOnBackInvokedCallback", "true")
                    setAttribute("android:label", "@string/$LABEL_STRING")
                    // A platform theme: framework android.preference.* needs the
                    // ?android:attr/preference*Style chain that Theme.Material defines.
                    // The app's own Theme.Letterboxd is Material3/AppCompat and lacks it,
                    // which crashes the PreferenceFragment on inflation. NoActionBar —
                    // ModSettingsActivity draws its own header and applies insets.
                    setAttribute("android:theme", "@android:style/Theme.Material.NoActionBar")
                },
            )
        }

        val shortcuts = get("res/xml/shortcuts.xml")
        if (shortcuts.exists()) {
            document("res/xml/shortcuts.xml").use { document ->
                val intent = document.createElement("intent").apply {
                    setAttribute("android:action", "android.intent.action.VIEW")
                    setAttribute("android:targetPackage", "com.letterboxd.letterboxd")
                    setAttribute("android:targetClass", SETTINGS_ACTIVITY)
                }
                val shortcut = document.createElement("shortcut").apply {
                    setAttribute("android:shortcutId", "morphemods")
                    setAttribute("android:enabled", "true")
                    setAttribute("android:shortcutShortLabel", "@string/$LABEL_STRING")
                    appendChild(intent)
                }
                document.documentElement.appendChild(shortcut)
            }
        }
    }
}

internal object LetterboxdApplicationOnCreateFingerprint : Fingerprint(
    definingClass = "Lcom/letterboxd/letterboxd/LetterboxdApplication;",
    name = "onCreate",
    accessFlags = listOf(AccessFlags.PUBLIC),
    returnType = "V",
    parameters = emptyList(),
)

/**
 * `MeFragment.configure(MaterialToolbar, Member)` sets the "Me" tab toolbar's navigation icon to
 * the settings gear and its click to open Letterboxd's own `SettingsActivity`. We add a long-press
 * on the same toolbar that opens the mod settings screen.
 */
internal object MeFragmentConfigureFingerprint : Fingerprint(
    definingClass = "Lcom/letterboxd/letterboxd/ui/fragments/user/MeFragment;",
    name = "configure",
    accessFlags = listOf(AccessFlags.PRIVATE, AccessFlags.FINAL),
    returnType = "V",
    parameters = listOf(
        "Lcom/google/android/material/appbar/MaterialToolbar;",
        "Lcom/letterboxd/api/model/Member;",
    ),
)

/**
 * For the one-time welcome dialog. Hooked at `onResume` (protected, no args) rather than
 * `onCreate` so it fires after Letterboxd's splash / login flow.
 */
internal object MainActivityOnResumeFingerprint : Fingerprint(
    definingClass = "Lcom/letterboxd/letterboxd/MainActivity;",
    name = "onResume",
    accessFlags = listOf(AccessFlags.PROTECTED),
    returnType = "V",
    parameters = emptyList(),
)

/**
 * `PopularViewModel.UIState.MainView.getVideoStoreHomeData()` is read in exactly one place —
 * `SignedInPopularFilmsFragment$onViewCreated$3$1`, which shows the "Video Store" row on the
 * Films tab only when the value is non-null. Returning null there takes the branch that hides
 * the row (`videoStoreProductsLayout` → GONE) without touching the adapter, so nothing else about
 * the Video Store changes. Bundled directly into "Mod settings" (not its own patch) since it's
 * purely a Prefs-gated toggle now.
 */
internal object VideoStoreHomeDataFingerprint : Fingerprint(
    definingClass = "Lcom/letterboxd/letterboxd/ui/fragments/popular/PopularViewModel\$UIState\$MainView;",
    name = "getVideoStoreHomeData",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "Lcom/letterboxd/api/model/VideoStoreHomeResponse;",
    parameters = emptyList(),
)

/** For the "Hide Where to Watch" toggle — hides the section's own fragment root view. */
internal object WhereToWatchOnViewCreatedFingerprint : Fingerprint(
    definingClass = "Lcom/letterboxd/letterboxd/ui/fragments/film/WhereToWatchFragment;",
    name = "onViewCreated",
    accessFlags = listOf(AccessFlags.PUBLIC),
    returnType = "V",
    parameters = listOf("Landroid/view/View;", "Landroid/os/Bundle;"),
)

internal object FilmPageOnViewCreatedFingerprint : Fingerprint(
    definingClass = "Lcom/letterboxd/letterboxd/ui/fragments/film/FilmFragment;",
    name = "onViewCreated",
    returnType = "V",
    parameters = listOf("Landroid/view/View;", "Landroid/os/Bundle;"),
)

internal object FilmDetailsOnViewCreatedFingerprint : Fingerprint(
    definingClass = "Lcom/letterboxd/letterboxd/ui/fragments/film/FilmExtraDetailsFragment;",
    name = "onViewCreated",
    returnType = "V",
    parameters = listOf("Landroid/view/View;", "Landroid/os/Bundle;"),
)

private const val FILM_DETAIL_TAB = "Lcom/google/android/material/tabs/TabLayout\$Tab;"

private val filmDetailsSelectTabFingerprint = Fingerprint(
    definingClass = "Lcom/letterboxd/letterboxd/ui/fragments/film/FilmExtraDetailsFragment;",
    name = "selectTab",
    returnType = "V",
    parameters = listOf(FILM_DETAIL_TAB),
)

/** For "Open in player" — adds the Stremio/Nuvio button beside `trailer_button`. */
internal object FilmHeaderOnViewCreatedFingerprint : Fingerprint(
    definingClass = "Lcom/letterboxd/letterboxd/ui/fragments/film/FilmHeaderFragment;",
    name = "onViewCreated",
    accessFlags = listOf(AccessFlags.PUBLIC),
    returnType = "V",
    parameters = listOf("Landroid/view/View;", "Landroid/os/Bundle;"),
)

/**
 * `MemberWatchlistFragment.onViewCreated` sets up the screen's toolbar (back arrow + menu). When
 * the Watchlist bottom-nav item opened this screen, the extension strips the back arrow — it
 * navigates to Profile, which is wrong for something presented as a tab.
 */
internal object MemberWatchlistOnViewCreatedFingerprint : Fingerprint(
    definingClass = "Lcom/letterboxd/letterboxd/ui/fragments/member/MemberWatchlistFragment;",
    name = "onViewCreated",
    accessFlags = listOf(AccessFlags.PUBLIC),
    returnType = "V",
    parameters = listOf("Landroid/view/View;", "Landroid/os/Bundle;"),
)

/**
 * `FilmHeaderFragment.configureRuntime(Integer, FragmentFilmHeaderBinding)` sets the runtime line
 * with `getString(R.string.film_runtime_suffix /* "%d mins" */, minutes)`. For "Runtime as
 * 1h 47m" the extension writes its own text into the binding's `runtimeView` and the patch
 * returns early, so the "%d mins" path is skipped entirely.
 */
internal object FilmHeaderConfigureRuntimeFingerprint : Fingerprint(
    definingClass = "Lcom/letterboxd/letterboxd/ui/fragments/film/FilmHeaderFragment;",
    name = "configureRuntime",
    accessFlags = listOf(AccessFlags.PRIVATE, AccessFlags.FINAL),
    returnType = "V",
    parameters = listOf(
        "Ljava/lang/Integer;",
        "Lcom/letterboxd/letterboxd/databinding/FragmentFilmHeaderBinding;",
    ),
)

/**
 * `FilmRatingsHistogramFragment` hosts the community-ratings section on a film page; its root
 * view is `@id/ratingsViewWrapper`, and it can reach `FilmViewModel` (which exposes the viewing
 * relationship). The extension attaches a layout listener that hides the rating content until the
 * film is marked watched, replacing it with the chosen reveal style.
 */
internal object HistogramOnViewCreatedFingerprint : Fingerprint(
    definingClass = "Lcom/letterboxd/letterboxd/ui/fragments/film/FilmRatingsHistogramFragment;",
    name = "onViewCreated",
    accessFlags = listOf(AccessFlags.PUBLIC),
    returnType = "V",
    parameters = listOf("Landroid/view/View;", "Landroid/os/Bundle;"),
)

/**
 * `MainActivity.setup(BottomNavigationView, Tab)` configures the bottom navigation bar (menu,
 * tint, listeners) once at startup. Injecting there lets the extension paint the bar's background
 * from a preference instead of hard-coding it in `styles.xml`.
 */
internal object MainActivitySetupBottomNavFingerprint : Fingerprint(
    definingClass = "Lcom/letterboxd/letterboxd/MainActivity;",
    name = "setup",
    accessFlags = listOf(AccessFlags.PRIVATE, AccessFlags.FINAL),
    returnType = "V",
    parameters = listOf(
        "Lcom/google/android/material/bottomnavigation/BottomNavigationView;",
        "Lcom/letterboxd/letterboxd/MainActivity\$Tab;",
    ),
)

/**
 * `MainActivity.setup$lambda$0(MainActivity, BottomNavigationView, MenuItem)` is the bottom bar's
 * item-selected listener. Letterboxd's own body rejects any menu id its `Tab` enum doesn't know,
 * so the synthetic "Watchlist" id has to be handled at the head, before that check.
 */
internal object MainActivitySetupLambda0Fingerprint : Fingerprint(
    definingClass = "Lcom/letterboxd/letterboxd/MainActivity;",
    name = "setup\$lambda\$0",
    accessFlags = listOf(AccessFlags.STATIC, AccessFlags.FINAL),
    returnType = "Z",
    parameters = listOf(
        "Lcom/letterboxd/letterboxd/MainActivity;",
        "Lcom/google/android/material/bottomnavigation/BottomNavigationView;",
        "Landroid/view/MenuItem;",
    ),
)

/**
 * The home screen's four section tabs (Films / Reviews / Lists / Journal) are driven by
 * `PopularFragment$SectionsPagerAdapter`: `getItemCount` is a hard-coded 4 and
 * `createFragment(position)` does `PopularFragment$Tab.valueOf(position)` — a plain ordinal
 * lookup. For "Home tabs" the extension reports a shorter count and translates a visible slot
 * index back to the real ordinal.
 */
internal object PopularSectionsAdapterCountFingerprint : Fingerprint(
    definingClass = "Lcom/letterboxd/letterboxd/ui/fragments/popular/PopularFragment\$SectionsPagerAdapter;",
    name = "getItemCount",
    accessFlags = listOf(AccessFlags.PUBLIC),
    returnType = "I",
    parameters = emptyList(),
)

internal object PopularSectionsAdapterCreateFingerprint : Fingerprint(
    definingClass = "Lcom/letterboxd/letterboxd/ui/fragments/popular/PopularFragment\$SectionsPagerAdapter;",
    name = "createFragment",
    accessFlags = listOf(AccessFlags.PUBLIC),
    returnType = "Landroidx/fragment/app/Fragment;",
    parameters = listOf("I"),
)

/** `PopularFragment.configureTabs$lambda$0(PopularFragment, TabLayout.Tab, position)` titles each tab. */
internal object PopularConfigureTabsLambdaFingerprint : Fingerprint(
    definingClass = "Lcom/letterboxd/letterboxd/ui/fragments/popular/PopularFragment;",
    name = "configureTabs\$lambda\$0",
    accessFlags = listOf(AccessFlags.STATIC, AccessFlags.FINAL),
    returnType = "V",
    parameters = listOf(
        "Lcom/letterboxd/letterboxd/ui/fragments/popular/PopularFragment;",
        "Lcom/google/android/material/tabs/TabLayout\$Tab;",
        "I",
    ),
)

@Suppress("unused")
val modSettingsPatch = bytecodePatch(
    name = "Letterboxd Mods",
    description = "Open your Profile tab, then press and hold the settings gear at the top. " +
        "Includes list copying, app icons, smoother credits, and adjustable stars and rating haptics.",
    default = true,
) {
    compatibleWith(Compatibility(
        name = "Letterboxd", packageName = "com.letterboxd.letterboxd", apkFileType = ApkFileType.APK,
        targets = listOf(AppTarget(version = "3.6.7"), AppTarget(version = "3.6.9"),
            AppTarget(version = "3.6.14"), AppTarget(version = "3.6.15")),
    ))

    dependsOn(modSettingsResourcePatch, brighterWatchedByStarsPatch, smoothFilmCreditsTabsPatch,
        ratingHapticsPatch, copyListsPatch, changeAppIconPatch)

    extendWith("extensions/extension.mpe")

    val revealStyle by stringOption(
        key = "revealStyle",
        default = "panel",
        values = mapOf(
            "Frosted panel" to "panel",
            "Tap-to-show link" to "link",
            "Shimmer (Telegram-style)" to "shimmer",
            "Tap to burst" to "burst",
        ),
        title = "Cover",
        description = "Initial rating cover. You can change the cover and reveal animation later in Letterboxd Mods.",
    )

    execute {
        LetterboxdApplicationOnCreateFingerprint.method.addInstruction(
            0,
            "invoke-static { p0 }, Lapp/template/extension/settings/Prefs;->load(Landroid/content/Context;)V",
        )

        // In-app entry point: long-press the profile-tab settings icon. Optional — if the
        // fingerprint stops matching on a future app version the shortcut still works.
        runCatching {
            MeFragmentConfigureFingerprint.method.addInstruction(
                0,
                "invoke-static { p1 }, Lapp/template/extension/settings/ModEntryPoint;->attachToToolbar(Landroid/view/View;)V",
            )
        }

        // One-time welcome / changelog dialog. Optional.
        runCatching {
            MainActivityOnResumeFingerprint.method.addInstruction(
                0,
                "invoke-static { p0 }, Lapp/template/extension/settings/ModWelcome;->maybeShow(Landroid/app/Activity;)V",
            )
        }

        // "Hide Video Store on home" — off by default; Prefs.hideVideoStore() gates it.
        VideoStoreHomeDataFingerprint.method.addInstructionsWithLabels(
            0,
            """
                invoke-static {}, Lapp/template/extension/settings/Prefs;->hideVideoStore()Z
                move-result v0
                if-eqz v0, :keep
                const/4 v0, 0x0
                return-object v0
                :keep
                nop
            """,
        )

        // "Hide Where to Watch" — off by default.
        runCatching {
            WhereToWatchOnViewCreatedFingerprint.method.addInstruction(
                0,
                "invoke-static { p0 }, Lapp/template/extension/settings/HideSections;->enforceWhereToWatch(Landroidx/fragment/app/Fragment;)V",
            )
        }

        FilmPageOnViewCreatedFingerprint.method.addInstruction(
            0,
            "invoke-static { p1 }, Lapp/template/extension/settings/FilmSections;->bindPage(Landroid/view/View;)V",
        )
        FilmDetailsOnViewCreatedFingerprint.method.addInstruction(
            0,
            "invoke-static { p1 }, Lapp/template/extension/settings/FilmSections;->bindTabs(Landroid/view/View;)V",
        )

        // Store the native enum ordinal used when restoring tabs, independent of visual order.
        val selectDetailTab = filmDetailsSelectTabFingerprint.method
        val positionIndex = selectDetailTab.implementation!!.instructions.indexOfFirst {
            (it as? ReferenceInstruction)?.reference?.toString() == "$FILM_DETAIL_TAB->getPosition()I"
        }
        check(positionIndex >= 0)
        val positionCall = selectDetailTab.implementation!!.instructions.elementAt(positionIndex) as Instruction35c
        selectDetailTab.replaceInstruction(positionIndex,
            "invoke-static { v${positionCall.registerC} }, Lapp/template/extension/settings/FilmSections;->selectedTabPosition($FILM_DETAIL_TAB)I",
        )

        // "Open in player" — off by default.
        runCatching {
            FilmHeaderOnViewCreatedFingerprint.method.addInstruction(
                0,
                "invoke-static { p0 }, Lapp/template/extension/StreamingButton;->enforce(Landroidx/fragment/app/Fragment;)V",
            )
        }

        // "Runtime as 1h 47m" — on by default. On a true return the extension has already set the
        // runtime text, so skip the app's "%d mins" formatting.
        runCatching {
            FilmHeaderConfigureRuntimeFingerprint.method.addInstructionsWithLabels(
                0,
                """
                    invoke-static { p1, p2 }, Lapp/template/extension/RuntimeFormat;->applyIfEnabled(Ljava/lang/Integer;Ljava/lang/Object;)Z
                    move-result v0
                    if-eqz v0, :lb_runtime_default
                    return-void
                    :lb_runtime_default
                    nop
                """,
            )
        }

        // "Hide ratings until watched" — on by default; Prefs.hide_ratings_enabled/_style can
        // override the baked reveal style below at runtime.
        run {
            val style = revealStyle ?: "panel"
            HistogramOnViewCreatedFingerprint.method.addInstructions(
                0,
                """
                    const-string v0, "$style"
                    invoke-static { p0, v0 }, Lapp/template/extension/HideRatingUntilWatched;->enforce(Landroidx/fragment/app/Fragment;Ljava/lang/String;)V
                """,
            )
        }

        // "Match bottom nav to top bar color" — on by default; Prefs.match_bottom_nav gates it.
        MainActivitySetupBottomNavFingerprint.method.addInstruction(
            0,
            "invoke-static { p1 }, Lapp/template/extension/settings/ModChrome;->applyBottomNav(Landroid/view/View;)V",
        )

        // "Bottom navigation" — hide/add bar items just after the menu is inflated, and rewrite
        // the resolved start-tab id just before it's selected. Both positional so they sit at the
        // right point in `setup`; both fail open in the extension.
        runCatching {
            val setup = MainActivitySetupBottomNavFingerprint.method

            val selectIndex = setup.indexOfCall("setSelectedItemId")
            setup.addInstructions(
                selectIndex,
                """
                    invoke-static { p1, p2 }, Lapp/template/extension/settings/LaunchTab;->menuId(Landroid/view/View;I)I
                    move-result p2
                """,
            )

            val afterInflate = setup.indexOfCall("inflateMenu") + 1
            setup.addInstruction(
                afterInflate,
                "invoke-static { p1 }, Lapp/template/extension/settings/NavItems;->applyMenu(Landroid/view/View;)V",
            )
        }

        // "Watchlist" nav item — navigate to it and report the item selected (so it highlights
        // and the bottom bar stays), before Letterboxd's own handler rejects the unknown id.
        runCatching {
            MainActivitySetupLambda0Fingerprint.method.addInstructionsWithLabels(
                0,
                """
                    invoke-static { p0, p2 }, Lapp/template/extension/settings/NavItems;->onMenuSelected(Landroid/app/Activity;Landroid/view/MenuItem;)Z
                    move-result v0
                    if-eqz v0, :lb_nav_pass
                    const/4 v0, 0x1
                    return v0
                    :lb_nav_pass
                    nop
                """,
            )
        }

        // "Home tabs" — hide/reorder the home section tabs. The adapter and the tab strip both
        // address sections by position; the extension shortens the count and maps each visible
        // slot to the real section ordinal. Fails open to the stock four tabs.
        runCatching {
            PopularSectionsAdapterCountFingerprint.method.addInstructions(
                0,
                """
                    invoke-static {}, Lapp/template/extension/settings/HomeTabs;->count()I
                    move-result v0
                    return v0
                """,
            )
        }
        runCatching {
            PopularSectionsAdapterCreateFingerprint.method.addInstructions(
                0,
                """
                    invoke-static { p1 }, Lapp/template/extension/settings/HomeTabs;->realOrdinal(I)I
                    move-result p1
                """,
            )
        }
        runCatching {
            PopularConfigureTabsLambdaFingerprint.method.addInstructions(
                0,
                """
                    invoke-static { p2 }, Lapp/template/extension/settings/HomeTabs;->realOrdinal(I)I
                    move-result p2
                """,
            )
        }

        // Watchlist opened as a bottom-nav tab — drop its toolbar back arrow (it goes to Profile).
        runCatching {
            val ovc = MemberWatchlistOnViewCreatedFingerprint.method
            ovc.addInstruction(
                ovc.indexOfCall("setOnMenuItemClickListener") + 1,
                "invoke-static { p0 }, Lapp/template/extension/WatchlistNav;->tidyToolbar(Ljava/lang/Object;)V",
            )
        }
    }
}
