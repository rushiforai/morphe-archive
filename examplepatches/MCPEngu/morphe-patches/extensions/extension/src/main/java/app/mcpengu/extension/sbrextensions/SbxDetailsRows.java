package app.mcpengu.extension.sbrextensions;

import android.content.Context;
import android.content.Intent;
import android.view.View;
import android.widget.EditText;
import android.widget.Toast;

import org.json.JSONArray;
import org.json.JSONObject;

import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.List;

/**
 * Ports the details of {@code internet://extensions#/details/<id>} onto Samsung's own
 * extension details screen ({@code SixDetailsFragment}, the Add-ons entry), as real
 * preferences appended to the fragment's preference screen so every row inherits
 * Samsung's layout, One UI switches, dividers and theming.
 *
 * Samsung's screen only shows Secret mode, a settings link, the permission list and
 * uninstall; everything below is what the extensions page adds, and only when the data
 * is available (a CRX in our store, profile prefs, or the native registry):
 *
 * - Allow user scripts (the Chromium userScripts grant, see {@link SbxUserScripts});
 * - Site access ("On click" / "On specific sites" / "On all sites") with per-site
 *   management, backed by {@link SbxExtSettings} and written into the profile at the
 *   next start by {@link SbxPrefs#applyPending};
 * - Allow access to file URLs (Chromium's newAllowFileAccess);
 * - View in Chrome Web Store;
 * - the About rows: description, version, size, ID, source and manifest version;
 * - optional permissions.
 *
 * <b>Everything visual is SESL's own machinery.</b> This file deliberately contains no
 * colours, no drawables and no painting:
 *
 * - section headers are real {@code androidx.preference.PreferenceCategory} rows, whose
 *   style ({@code Preference.Category} → {@code sesl_preference_category}) is the One UI
 *   caption over a {@code ?roundedCornerColor} band — exactly what Samsung's own settings
 *   screens show;
 * - per-card corners are the per-preference {@code seslSetRoundedBg} flag that SESL's
 *   divider decoration ({@code R1.v}) reads: 3 = the card's top edge, 12 = its bottom
 *   edge, 15 = a card that is a single row;
 * - the space below the last card is Samsung's own bottom filler row
 *   ({@code com.sec.android.app.sbrowser.settings.FillerPreferenceCategory}), the same
 *   class {@code FragmentCommonHelper.addFillerPref} appends to their settings screens.
 *   Its layout paints the page grey from {@code color_palette_settings_list_view_status_bar_bg_color},
 *   so the strip under the card is the page background, not a gap in it.
 *
 * There is deliberately no padding-based bottom spacing any more. The old
 * {@code paddingBottom = overhang + navInset} + {@code clipToPadding=false} scheme left
 * the list's own (card coloured) background exposed below the last row: that padding
 * region is painted by the list, not by a row, so it can never be page grey and it
 * stretched into a visible band during Android 12's stretch overscroll. The filler row is
 * real content, so it scrolls and stretches with the rows and is grey by construction.
 *
 * Everything is built through reflection: this module compiles against android.jar and
 * has no androidx dependency, and R8 renames androidx interfaces (the change/click
 * listener interfaces were {@code l}/{@code p} on 30.0.5.27), so listener types are
 * resolved from the setters' parameter types rather than by name.
 */
public final class SbxDetailsRows {
    private SbxDetailsRows() { }

    private static final String USER_SCRIPTS_KEY = "sbx_user_scripts";

    /**
     * Marker key that is present whenever our rows have been added, independent of which
     * optional rows an extension happens to get.
     *
     * The old guard tested {@link #USER_SCRIPTS_KEY} alone, but that row is only added
     * when the manifest declares the userScripts API. For every other extension the guard
     * never matched, so a repeat {@code onCreateView} (back from a sub-screen, a locale or
     * theme change, the activity being recreated) re-ran the whole injection: Samsung's
     * {@code six_uninstall}/{@code six_permissions} rows were detached and re-added, the
     * section headers were appended a second time, and the list visibly rebuilt itself —
     * the "reloads when going back and forward" bug.
     */
    private static final String MARKER_KEY = "sbx_details_rows";

    /** Samsung's bottom filler row (see {@link #addFiller}). */
    private static final String FILLER_KEY = "sbx_details_filler";

    /** Order of the invisible spacer that opens the standalone Uninstall card. */
    private static final String SPACER_KEY = "sbx_details_uninstall_spacer";

    /**
     * Keyed-tag id for the list's one filler layout listener. {@code View.setTag(int, …)}
     * only requires the package byte to be non-zero (it is not looked up in the resource
     * table), so this is a synthetic {@code 0x7f…} id that does not exist as a resource —
     * deliberately, so it cannot collide with an id the browser itself keys a tag with.
     */
    private static final int FILLER_LISTENER_TAG = 0x7f0b7e01;

    // Section orders. Samsung's own XML rows carry no order attribute, so they are
    // numbered 0..n by insertion; everything of ours sorts after them.
    private static final int MARKER_ORDER = 99;
    private static final int ACCESS_ORDER = 100;
    private static final int ABOUT_ORDER = 200;
    private static final int SPACER_ORDER = 299;
    private static final int UNINSTALL_ORDER = 300;
    private static final int FILLER_ORDER = 9999;

    /**
     * Parses the installed CRXs on a BACKGROUND thread so
     * {@link SbxExtensionInfo#get} is a hashtable hit when the user taps an add-on.
     *
     * {@code SixDetailsFragment.onCreateView} runs on frame 0 of
     * {@code sesl_fragment_open_enter}. {@code inject()} calls {@code SbxExtensionInfo.get},
     * which on a cold cache reads the whole CRX into memory and parses its manifest,
     * locales and commands — measured at ~180 ms on the main thread. That burns the
     * first ~20 frames of the 450 ms slide, so the pane stalls at x=100% and then jumps
     * almost all the way across in one step.
     *
     * The Add-ons list is shown (and its {@code onResume} runs) well before the tap, so
     * warming the cache there costs the transition nothing. {@code SbxExtensionInfo} is
     * already synchronized on its cache and keyed by file size+mtime, so a repeated
     * prewarm is cheap and a concurrently-installed CRX cannot produce a stale entry.
     */
    public static void prewarmInfo(Object fragment) {
        // Resolve the context here (cheap, and the fragment is attached at onResume),
        // then do the file I/O on the background thread.
        final Context context = contextOf(fragment);
        if (context == null) return;
        final Context app = context.getApplicationContext();
        new Thread(() -> {
            try {
                JSONArray ids = SbxStore.ids(app);
                for (int i = 0; i < ids.length(); i++) {
                    String id = ids.optString(i, "");
                    if (!id.isEmpty()) SbxExtensionInfo.get(app, id);
                }
            } catch (Throwable t) {
                log("details prewarm failed: " + t);
            }
        }, "sbx-details-prewarm").start();
    }

    public static void bindAddons(Object fragment) {
        try {
            Context context = contextOf(fragment);
            Object screen = invoke(fragment, "getPreferenceScreen");
            if (context == null || screen == null || findOnScreen(screen, "sbx_install_file") != null) return;

            // Samsung orders the description at 900 and Ad blockers at 1001.
            Object install = newPref(context);
            invoke(install, "setKey", "sbx_install_file");
            invoke(install, "setOrder", 990);
            invoke(install, "setTitle", "Install from file");
            invoke(install, "setSummary", "Choose a .crx or .zip extension file");
            setClickListener(install, () -> context.startActivity(
                    new Intent(context, SbxPickerActivity.class)
                            .putExtra(SbxPickerActivity.EXTRA_MODE, SbxPickerActivity.MODE_ADDONS_FILE)));
            addPref(screen, install);
            closeCard(new ArrayList<>(java.util.Collections.singletonList(install)));
            addSpacer(screen, context, 991);
        } catch (Throwable t) {
            log("Add-ons preferences failed: " + t);
        }
    }

    static void onFileInstalled(Context context, String id) {
        // Samsung caches the source before registration settles, disabling iconless CRX switches.
        repairStoredInstallSource(context, id);
        new android.os.Handler(android.os.Looper.getMainLooper()).post(() -> {
            android.app.Activity activity = SbxExtensionsPage.currentBrowser();
            if (activity == null || !activity.getClass().getName().endsWith(".ExtensionsActivity")) return;
            try {
                Object fragment = field(activity, "mCurrentFragment");
                if (fragment != null && fragment.getClass().getName().endsWith(".ExtensionsFragment")) {
                    invoke(field(fragment, "mSixPreferences"), "updatePreferences");
                }
            } catch (Exception e) {
                log("Add-ons refresh failed: " + e);
            }
        });
    }

    /**
     * Lets the host activity's AppBarLayout keep its One UI behavior, minus the hide state.
     *
     * <h2>What this replaces</h2>
     * The old approach pinned the bar collapsed by clearing the CollapsingToolbarLayout's
     * {@code scrollFlags} and disabling the list's nested scrolling. That severed the
     * RecyclerView from the CoordinatorLayout: pulling down at the top of the preference
     * list never dispatched nested scroll events to {@code AppBarLayout.BaseBehavior}, so
     * the One UI large header could never expand. And the flag clearing silently did
     * nothing anyway — R8 renamed {@code AppBarLayout.LayoutParams} (to {@code p171n6.d},
     * {@code scrollFlags} to {@code f23987a}), so {@code setScrollFlags} was never found.
     *
     * <h2>The fix: SESL's own hide-state gate</h2>
     * {@code seslSetAllowStateToHide(false)} on the AppBarLayout sets
     * {@code mAllowStateToHideAppRequestValue = false}, which permanently overrides
     * {@code FloatingToolbarLayout$FloatingToolbarBehavior}'s
     * {@code seslInternalSetAllowStateToHide(true)} inside {@code seslCanChangeToHideState()}.
     * Samsung's own code sets that to true whenever the preference list is scrollable (which
     * our extra cards make it), and once {@code seslCanChangeToHideState()} is true the bar
     * may collapse past {@code seslGetCollapsedHeight()} (the pinned toolbar,
     * {@code STATE_COLLAPSED}) all the way to {@code -getHeight()} ({@code STATE_HIDE}).
     * At that point {@code ExtensionsActivity.onStartShowFloatingBackground} hides the
     * title, shows the floating back button, and the scrolling-view behavior shoves the
     * fragment container — including the On switch bar — up under the status bar.
     *
     * With the hide state disabled the bar's full shipped behavior stays intact (the
     * CollapsingToolbarLayout's {@code scroll | exitUntilCollapsed} flags are untouched):
     * <ul>
     * <li>scrolling up the list collapses the bar to the pinned toolbar
     *     ({@code BaseBehavior.E}, {@code onNestedPreScroll});</li>
     * <li>pulling down at the top of the list expands it back to the One UI large header
     *     ({@code BaseBehavior.l}, {@code onNestedScroll});</li>
     * <li>direct drags on the title bar and snap stop at the pinned toolbar too
     *     ({@code BaseBehavior.C}, which now returns
     *     {@code seslGetCollapsedHeight() - getHeight()} instead of {@code -getHeight()}).</li>
     * </ul>
     *
     * Runs on every build of the view (the marker check in {@link #inject} only guards the
     * row work) and again inside the posted runnable in {@link #fixListScrolling}, because
     * {@code ExtensionsActivity.onResume -> updateCurrentFragment} re-runs Samsung's own
     * scrollable-list wiring after our {@code onCreateView}.
     *
     * <p>If the bar is already in the hidden state (its bottom is above the collapsed
     * height), it is snapped back to the pinned toolbar ({@code setExpanded(false, false)})
     * and the activity's toolbar title made visible again.
     *
     * <p>Everything is reflective and best-effort: on any failure the bar keeps its stock
     * scroll behavior, never a broken screen.
     */
    private static void configureHostAppBar(Object fragment) {
        try {
            android.app.Activity activity = activityOf(fragment);
            if (activity == null) return;
            Object appBar = activity.getClass().getMethod("getAppBarLayout").invoke(activity);
            if (!(appBar instanceof android.view.View)) {
                // Not the material bar (different host or absent): leave it alone.
                return;
            }
            android.view.View bar = (android.view.View) appBar;
            try {
                bar.getClass().getMethod("seslSetAllowStateToHide", boolean.class)
                        .invoke(bar, false);
            } catch (Throwable t) {
                log("details app bar: seslSetAllowStateToHide unavailable: " + t);
            }
            // Recover a bar that is already hidden: snap to the pinned toolbar and
            // un-hide the title the hide state turned invisible.
            try {
                Object collapsed = bar.getClass().getMethod("seslGetCollapsedHeight").invoke(bar);
                if (collapsed instanceof Number && bar.getHeight() > 0
                        && bar.getBottom() < Math.round(((Number) collapsed).floatValue())) {
                    try {
                        bar.getClass().getMethod("setExpanded", boolean.class, boolean.class)
                                .invoke(bar, false, false);
                    } catch (Throwable ignored) {
                    }
                    showActivityTitle(activity);
                    log("details app bar: snapped a hidden bar back to collapsed");
                }
            } catch (Throwable t) {
                log("details app bar: hide-state check failed: " + t);
            }
            log("details app bar: state-to-hide disabled");
        } catch (Throwable t) {
            log("details app bar: configure failed: " + t);
        }
    }

    /** Restores the activity's toolbar title ({@code mTitle}) to visible after STATE_HIDE. */
    private static void showActivityTitle(android.app.Activity activity) {
        try {
            Object title = field(activity, "mTitle");
            if (title instanceof android.view.View) {
                ((android.view.View) title).setVisibility(View.VISIBLE);
            }
        } catch (Throwable t) {
            log("details app bar: title restore failed: " + t);
        }
    }

    /**
     * Occupies the keys Samsung's {@code ExtensionsActivity.addEmptyBottomSpace} checks, so
     * it becomes a complete no-op on this screen.
     *
     * <p>Stock, the sub activity's {@code onResume -> updateCurrentFragment} calls
     * {@code addEmptyBottomSpace(preferenceScreen)} for every preference fragment — after
     * our {@code onCreateView} injection. It adds an empty category (key
     * {@code empty_category_for_bottom_space}, order {@code add_ons_max_order} = 9999, the
     * SAME order our filler uses) and, when no row carries the key
     * {@code extension_bottom_filler_preference}, its own filler preference at order 10000
     * whose height resolves to {@code settings_floating_bottom_layout_padding_bottom_for_list}
     * (80dp ≈ 224px on this device) because the floating pill view it sizes against is null
     * in the sub activity. That row stacked BELOW our measured filler: the ~500px empty
     * grey band at the bottom of the details screen. Both its rows carry no content of
     * their own, so pre-creating two invisible preferences with the same keys makes its
     * two presence checks return early and it adds nothing.
     *
     * <p>Our own filler ({@link #addFiller}) stays the single bottom element; its height is
     * the measured overhang + inset as before.
     */
    private static void reserveSamsungBottomSpace(Object screen, Context context) {
        // MUST be a real PreferenceCategory: addEmptyBottomSpace casts its lookup to
        // PreferenceCategory before the null check, so a plain preference here would throw
        // ClassCastException inside onResume.
        try {
            Object category = newPreferenceCategory(context);
            if (category != null) {
                invoke(category, "setKey", (Object) "empty_category_for_bottom_space");
                invoke(category, "setPersistent", Boolean.FALSE);
                invoke(category, "setSelectable", Boolean.FALSE);
                invoke(category, "setOrder", 9988);
                invoke(category, "setTitle", (Object) "");
                invoke(category, "setVisible", Boolean.FALSE);
                addPref(screen, category);
            } else {
                log("reserve: no PreferenceCategory class, Samsung filler not pre-empted");
            }
        } catch (Throwable t) {
            log("reserve: empty_category failed: " + t);
        }
        // Plain preference is fine here: the second check is an untyped null comparison.
        addInvisibleRow(screen, context, "extension_bottom_filler_preference", 9989);
    }

    /** An invisible, non-selectable preference carrying a specific key and order. */
    private static void addInvisibleRow(Object screen, Context context, String key, int order) {
        try {
            Object pref = newPref(context);
            invoke(pref, "setKey", (Object) key);
            invoke(pref, "setPersistent", Boolean.FALSE);
            invoke(pref, "setSelectable", Boolean.FALSE);
            invoke(pref, "setOrder", order);
            invoke(pref, "setTitle", (Object) "");
            invoke(pref, "setSummary", (Object) "");
            invoke(pref, "setEnabled", Boolean.FALSE);
            invoke(pref, "setVisible", Boolean.FALSE);
            addPref(screen, pref);
        } catch (Throwable t) {
            log("reserve: " + key + " failed: " + t);
        }
    }

    /**
     * Invoked from the patch at the end of SixDetailsFragment.onCreateView() with the
     * fragment and the view the method is about to return. Returns true when rows were
     * added (or were already there).
     */
    public static boolean inject(Object fragment, View view) {
        if (fragment == null) return false;
        try {
            String extId = String.valueOf(field(fragment, "mExtId"));
            if (extId.isEmpty() || "null".equals(extId)) return false;
            Context context = contextOf(fragment);
            if (context == null) return false;
            // Configure the host activity's chrome before the user can scroll (see the
            // method doc): the bar keeps its One UI collapse/expand behavior but can never
            // enter the hide state, so the title never vanishes and the On switch bar never
            // slides under the status bar. Runs on EVERY build of the view (the marker
            // check below only guards the row work) because the host activity can be a
            // fresh instance each time.
            configureHostAppBar(fragment);
            Object screen = invoke(fragment, "getPreferenceScreen");
            if (screen == null) {
                log("details rows skipped: no preference screen");
                return false;
            }
            if (findOnScreen(screen, MARKER_KEY) != null) {
                // Rows already on this PreferenceScreen: nothing to re-add. The View-level
                // work is still per-View, though, so it is re-applied to the view this
                // onCreateView just built.
                android.view.ViewGroup existing = fixListScrolling(fragment, view);
                if (existing != null) {
                    Object filler = findOnScreen(screen, FILLER_KEY);
                    if (filler != null) syncFillerHeight(existing, filler);
                }
                return true;
            }

            JSONObject info = SbxExtensionInfo.get(context, extId);

            // Occupy Samsung's filler keys BEFORE its addEmptyBottomSpace runs (the sub
            // activity's onResume -> updateCurrentFragment calls it after this
            // onCreateView): with both keys present it early-returns without adding its
            // 80dp-tall filler row, which otherwise stacks below ours and opens the ~500px
            // grey gap at the bottom of the screen.
            reserveSamsungBottomSpace(screen, context);

            // Samsung's interactive rows (Secret mode, Add-on settings) stay in their
            // order at the top. Ours follow in cards: Access (toggles and the site list),
            // then About (read-only facts, including Samsung's Permissions row), then
            // Samsung's Uninstall row moved to the bottom, out of the middle.
            // Location goes through the fragment's own recursive findPreference (Samsung's
            // code uses it on these very keys); re-adding keeps the listeners Samsung
            // wired onto it. The screen sorts children by each preference's order.
            Object uninstall = detach(fragment, screen, "six_uninstall");
            Object permissions = detach(fragment, screen, "six_permissions");

            // Invisible marker row, added in the same pass as everything else: it makes
            // the guard above idempotent regardless of which optional rows this extension
            // qualified for. Order keeps it just above the Access caption.
            addMarker(screen, context);

            // A section header is only added when its card actually has rows: the orders
            // are explicit, so the header can be appended after the rows it captions and
            // still sort above them. That is what keeps an "Access" caption off an
            // extension that has neither hosts nor the userScripts API.
            boolean access = addSiteAccess(context, screen, extId, info, ACCESS_ORDER + 1);
            access |= addFileAccess(context, screen, extId, info, ACCESS_ORDER + 3);
            access |= addUserScriptsRow(context, screen, extId, info, ACCESS_ORDER + 4);
            if (access) addHeader(screen, context, "Access", ACCESS_ORDER);

            boolean about = addStoreLink(context, screen, extId, info, ABOUT_ORDER + 1);
            if (permissions != null) {
                invoke(permissions, "setOrder", ABOUT_ORDER + 2);
                addPref(screen, permissions);
                about = true;
            }
            about |= addAbout(context, screen, extId, info, ABOUT_ORDER + 10);
            if (about) addHeader(screen, context, "About", ABOUT_ORDER);

            // Repair Samsung's stored copy of the install source either way: it is what the
            // Add-ons list and Samsung's own row read, and it drifts back to "3rd_party"
            // whenever the extension is (re)installed through the native path. Off the UI
            // thread — it parses a JSON blob and commits SharedPreferences.
            new Thread(() -> repairStoredInstallSource(context, extId), "sbx-details-source")
                    .start();

            addUninstallCard(fragment, screen, context, extId, uninstall);

            // Samsung's own bottom filler, so the strip below the last card is page grey
            // and stays grey while the list is stretched at either end.
            addFiller(screen, context);

            // Each card gets its own rounded top/bottom edge and loses the divider under
            // its last row, the way One UI draws a card.
            applyCardCorners(screen);

            android.view.ViewGroup list = fixListScrolling(fragment, view);
            if (list != null) {
                Object filler = findOnScreen(screen, FILLER_KEY);
                if (filler != null) syncFillerHeight(list, filler);
            }

            log("details rows added for " + extId);
            return true;
        } catch (Throwable t) {
            log("details rows failed: " + t);
            return false;
        }
    }

    /**
     * The last card: Samsung's {@code six_uninstall} row when it survived, otherwise a row
     * we own, in both cases preceded by an empty {@code PreferenceCategory} that renders
     * as SESL's 20dp page-grey gap.
     *
     * <b>Why Samsung's row disappears.</b> {@code SixDetailsFragment.updateUninstallBtnIfNeeded}
     * keeps the row only while {@code SixAppData.isFromWebStore()} is true — the install
     * source stored in Samsung's {@code six_data} preferences must be {@code web_store} or
     * {@code web_store_from_six}. Our extensions are installed through the native
     * {@code launchInstallCrx} path, which records {@code 3rd_party}, and only the native
     * registry entry gets rewritten later by {@link SbxManager#tagAsCrxOnly}. Samsung reads
     * its own SharedPreferences copy, so the row is removed before this fragment ever sees
     * it. On a cold start where the tag pass loses the race the row can be missing from
     * the very first build of the screen; the log then reads
     * {@code updateUninstallBtnIfNeeded - No need to show uninstall button}.
     *
     * <b>Why not just repair the source and re-read?</b> {@code SixAppDataUpdater} caches
     * the parsed list in {@code mSixAppData} and only re-reads the preferences when that
     * cache is empty. Rewriting the blob alone therefore has no visible effect until the
     * process restarts. A row we own is deterministic: it exists exactly when the user can
     * uninstall, and it runs the same {@link SbxManager#uninstall} plus cleanup as the
     * extensions page. The source repair still runs (see {@link #inject}), so a later open
     * of Samsung's own row reads correctly.
     */
    private static void addUninstallCard(Object fragment, Object screen, Context context,
                                         String extId, Object uninstall) {
        // Built-in add-ons cannot be removed; Samsung hides its row for them too.
        String source = SbxManager.installSource(extId);
        if (source != null && source.startsWith("default_ext")) {
            if (uninstall != null) {
                log("uninstall: built-in extension, dropping Samsung's row");
            } else {
                log("uninstall: built-in extension, no row");
            }
            return;
        }

        // The spacer first: an empty PreferenceCategory is SESL's own page-grey gap, and
        // it is what makes the Uninstall row read as its own card.
        addSpacer(screen, context, SPACER_ORDER);

        if (uninstall != null) {
            invoke(uninstall, "setOrder", UNINSTALL_ORDER);
            addPref(screen, uninstall);
            // Samsung's click handler removes the CRX through SixPkgUpdater but knows
            // nothing about our per-extension state (userScripts grant, site/file access,
            // collected errors, shortcuts, stored CRX). Route it through the same path as
            // the row below instead, so the screen behaves identically whichever row the
            // session happens to build.
            setClickListener(uninstall, () -> confirmUninstall(fragment, context, extId));
            return;
        }

        Object pref = newPref(context);
        invoke(pref, "setKey", (Object) "sbx_uninstall");
        invoke(pref, "setPersistent", Boolean.FALSE);
        invoke(pref, "setOrder", UNINSTALL_ORDER);
        invoke(pref, "setTitle", (Object) "Uninstall");
        invoke(pref, "setEnabled", Boolean.TRUE);
        setClickListener(pref, () -> confirmUninstall(fragment, context, extId));
        addPref(screen, pref);
        log("uninstall: added our own row");
    }

    /**
     * Asks before removing, then runs the same steps the extensions page's uninstall
     * route does.
     *
     * {@code SbxPageBridge} is not reachable from here (the page bridge is token-checked
     * and bound to the page document), so the sequence is mirrored: native uninstall
     * first, then the per-extension state that would otherwise be left behind — the
     * userScripts grant, site/file access settings, collected errors, shortcuts, the
     * stored CRX and the cached manifest. Keep it in step with {@code SbxPageBridge}'s
     * {@code uninstall} route.
     */
    private static void confirmUninstall(Object fragment, Context context, String extId) {
        android.app.Activity activity = activityOf(fragment);
        if (activity == null || activity.isFinishing()) {
            toast(context, "Could not uninstall");
            return;
        }
        String name = extName(context, extId);
        Object builder = dialogBuilder(context);
        invoke(builder, "setTitle", (Object) "Uninstall extension");
        invoke(builder, "setMessage", (Object) ("Remove " + name + " from Samsung Browser?"));
        invoke(builder, "setNegativeButton", "Cancel", null);
        invoke(builder, "setPositiveButton", "Uninstall",
                (android.content.DialogInterface.OnClickListener) (d, which) -> {
                    new Thread(() -> {
                        boolean removed = SbxManager.uninstall(extId);
                        if (removed) forgetExtension(context, extId);
                        activity.runOnUiThread(() -> {
                            if (removed) {
                                SbxWebStore.showToast(context, "Removed " + name,
                                        Toast.LENGTH_SHORT);
                                // Samsung's own row does the same: pop back to the list.
                                // onBackPressed() is the only pop entry point R8 keeps
                                // here (popBackStack is renamed to a one-letter method).
                                if (!activity.isFinishing()) activity.onBackPressed();
                            } else {
                                toast(context, "Could not uninstall");
                            }
                        });
                        if (removed) {
                            for (int i = 0; i < 20 && SbxManager.isInstalled(extId); i++) {
                                try {
                                    Thread.sleep(250);
                                } catch (InterruptedException ignored) {
                                    return;
                                }
                            }
                            SbxWebStore.refreshInstalled();
                        }
                    }, "sbx-details-uninstall").start();
                });
        showDialog(builder);
    }

    /** The cleanup the extensions page runs after a successful uninstall. */
    private static void forgetExtension(Context context, String extId) {
        try {
            SbxUserScripts.forget(context, extId);
            SbxExtSettings.forget(context, extId);
            SbxDevTools.Errors.forget(context, extId);
            SbxShortcuts.invalidate();
            SbxStore.remove(context, extId);
            SbxExtensionInfo.invalidate(extId);
        } catch (Throwable t) {
            log("uninstall cleanup failed: " + t);
        }
    }

    /** The extension's display name, from the manifest we already parsed or the registry. */
    private static String extName(Context context, String extId) {
        try {
            JSONObject info = SbxExtensionInfo.get(context, extId);
            if (info != null) {
                String name = info.optString("name", "");
                if (!name.isEmpty()) return name;
            }
        } catch (Throwable ignored) {
        }
        try {
            JSONObject entry = SbxStore.entry(context, extId);
            if (entry != null) {
                String name = entry.optString("name", "");
                if (!name.isEmpty()) return name;
            }
        } catch (Throwable ignored) {
        }
        return "this extension";
    }

    /**
     * Rewrites {@code web_store} into Samsung's stored copy of the install source, both in
     * the {@code six_data} preferences and in the parsed list {@code SixAppDataUpdater}
     * caches for the session, so the Add-ons list and Samsung's own details row agree with
     * the native registry.
     *
     * Runs off the UI thread: it parses the whole JSON blob and commits SharedPreferences.
     * Every step is best-effort — the row we add does not depend on it.
     */
    private static void repairStoredInstallSource(Context context, String extId) {
        try {
            Class<?> dataClass = Class.forName(
                    "com.sec.android.app.sbrowser.common.extensions.SixAppData");
            java.util.List<?> list = null;
            Object updater = null;
            try {
                // Prefer the session cache: SixManager reads through it, so a hit is what
                // the screens actually consult.
                Class<?> updaterClass = Class.forName(
                        "com.sec.android.app.sbrowser.extensions.SixAppDataUpdater");
                updater = updaterClass.getMethod("getInstance").invoke(null);
                Object cached = updaterClass.getMethod("getSixAppDataList", Context.class)
                        .invoke(updater, context);
                if (cached instanceof java.util.List) list = (java.util.List<?>) cached;
            } catch (Throwable t) {
                log("uninstall: updater cache unavailable: " + t);
            }
            if (list == null) {
                Object stored = dataClass.getMethod("getSixAppDataList", Context.class)
                        .invoke(null, context);
                if (stored instanceof java.util.List) list = (java.util.List<?>) stored;
            }
            if (list == null) return;

            boolean changed = false;
            for (Object entry : list) {
                if (entry == null) continue;
                Object id = entry.getClass().getMethod("getExtensionId").invoke(entry);
                if (!extId.equals(id)) continue;
                Object src = entry.getClass().getMethod("getInstallSource").invoke(entry);
                if ("web_store".equals(src) || "web_store_from_six".equals(src)) return;
                entry.getClass().getMethod("setInstallSource", String.class)
                        .invoke(entry, "web_store");
                changed = true;
                log("uninstall: repaired install source (was " + src + ")");
            }
            if (!changed) return;

            // Persist. The updater owns the list it handed out, so its own setter is the
            // one that writes the cache and the preferences together.
            try {
                if (updater != null) {
                    updater.getClass().getMethod("setSixAppDataList", Context.class)
                            .invoke(updater, context);
                    return;
                }
            } catch (Throwable t) {
                log("uninstall: updater save failed: " + t);
            }
            if (list instanceof java.util.ArrayList) {
                //noinspection unchecked
                dataClass.getMethod("setSixAppData", Context.class, java.util.ArrayList.class)
                        .invoke(null, context, list);
            }
        } catch (Throwable t) {
            log("uninstall: source repair failed: " + t);
        }
    }

    /**
     * The invisible row that marks "our rows are on this screen". It carries
     * {@link #MARKER_KEY}, has no title or summary, and is never shown or clickable, so
     * it costs no pixels; it exists only so a repeat {@code onCreateView} can detect an
     * already-injected screen (see {@link #inject}).
     */
    private static void addMarker(Object screen, Context context) {
        Object pref = newPref(context);
        invoke(pref, "setKey", (Object) MARKER_KEY);
        invoke(pref, "setPersistent", Boolean.FALSE);
        invoke(pref, "setOrder", MARKER_ORDER);
        invoke(pref, "setTitle", (Object) "");
        invoke(pref, "setSummary", (Object) "");
        invoke(pref, "setEnabled", Boolean.FALSE);
        invoke(pref, "setVisible", Boolean.FALSE);
        addPref(screen, pref);
    }

    /**
     * A real One UI section header.
     *
     * This is an {@code androidx.preference.PreferenceCategory}, not a disabled
     * {@code Preference}: the category's style ({@code Preference.Category}) is SESL's own
     * caption layout — a {@code TextView} styled {@code ?android:listSeparatorTextViewStyle},
     * which is the bold 13sp grey caption on a {@code ?roundedCornerColor} band. A plain
     * preference would render as a flat row inside the card, which is what the screen used
     * to look like.
     *
     * {@code seslSetSubheaderRoundedBackground(15)} is what the adapter applies to every
     * category by itself ({@code PreferenceGroupAdapter.b()}: "if it is a category and its
     * rounding was not changed, set subheader rounding 15"); setting it explicitly keeps
     * that guarantee if Samsung ever stops doing it, and marks the flag as ours.
     */
    private static void addHeader(Object screen, Context context, String title, int order) {
        Object pref = newPreferenceCategory(context);
        if (pref == null) {
            // No PreferenceCategory on this build: fall back to a caption-shaped plain
            // preference rather than dropping the section title.
            pref = newPref(context);
            invoke(pref, "setPersistent", Boolean.FALSE);
            invoke(pref, "setTitle", (Object) title);
            invoke(pref, "setSummary", (Object) "");
            invoke(pref, "setEnabled", Boolean.FALSE);
            invoke(pref, "setOrder", order);
            addPref(screen, pref);
            log("header: PreferenceCategory unavailable, caption row used for " + title);
            return;
        }
        invoke(pref, "setKey", (Object) ("sbx_header_" + title.toLowerCase(java.util.Locale.US)));
        invoke(pref, "setPersistent", Boolean.FALSE);
        invoke(pref, "setSelectable", Boolean.FALSE);
        invoke(pref, "setOrder", order);
        invoke(pref, "setTitle", (Object) title);
        invoke(pref, "seslSetSubheaderRoundedBackground", 15);
        addPref(screen, pref);
    }

    /**
     * The page-grey gap that separates two cards.
     *
     * An empty {@code PreferenceCategory} is SESL's own spacer: the adapter swaps its
     * layout for {@code sesl_preference_category_empty} (a {@code sesl_list_subheader_min_height}
     * tall {@code TextView} on {@code ?roundedCornerColor}), which is exactly the strip
     * Samsung puts between cards. Nothing is drawn by us.
     */
    private static void addSpacer(Object screen, Context context, int order) {
        Object pref = newPreferenceCategory(context);
        if (pref == null) {
            log("spacer: no PreferenceCategory, gap left to the card edges");
            return;
        }
        invoke(pref, "setKey", (Object) SPACER_KEY);
        invoke(pref, "setPersistent", Boolean.FALSE);
        invoke(pref, "setSelectable", Boolean.FALSE);
        invoke(pref, "setOrder", order);
        invoke(pref, "setTitle", (Object) "");
        addPref(screen, pref);
    }

    /**
     * Samsung's own bottom filler, so the space under the last card is the page background.
     *
     * {@code FillerPreferenceCategory} is the class {@code FragmentCommonHelper.addFillerPref}
     * appends to Samsung's settings screens: its layout is a plain {@code FrameLayout}
     * painted {@code color_palette_settings_list_view_status_bar_bg_color} (which resolves
     * to {@code sesl_round_and_bgcolor_light}/{@code _dark}, i.e. the page grey of the
     * current mode), and {@link #syncFillerHeight} sets its height so the last real row
     * ends exactly at the top of the navigation bar.
     *
     * The filler is a real row, not padding: it is laid out, scrolled and stretched with
     * the rest of the content, so no gap can open between the card and the grey strip
     * (the old padding region belonged to the list, whose background is the card colour,
     * so any part of it that showed was white).
     *
     * Fallback: {@code ExtensionsActivity.addEmptyBottomSpace(PreferenceScreen)}, Samsung's
     * public helper for the same thing, which appends its own empty category and filler
     * row (grey, dividers hidden).
     */
    private static void addFiller(Object screen, Context context) {
        Object filler = null;
        try {
            filler = Class.forName(
                            "com.sec.android.app.sbrowser.settings.FillerPreferenceCategory")
                    .getConstructor(Context.class).newInstance(context);
        } catch (Throwable t) {
            log("filler: FillerPreferenceCategory unavailable: " + t);
        }
        if (filler == null) {
            // ExtensionsActivity.addEmptyBottomSpace(PreferenceScreen) is Samsung's public
            // helper for the same thing; it returns void, so success is detected by the
            // rows it appends rather than by its return value.
            try {
                android.app.Activity activity = activityFrom(context);
                if (activity != null) {
                    invoke(activity, "addEmptyBottomSpace", screen);
                    if (findOnScreen(screen, "extension_bottom_filler_preference") != null) {
                        log("filler: used ExtensionsActivity.addEmptyBottomSpace");
                        return;
                    }
                }
            } catch (Throwable t) {
                log("filler: addEmptyBottomSpace failed: " + t);
            }
            log("filler: no bottom filler available on this build");
            return;
        }
        invoke(filler, "setKey", (Object) FILLER_KEY);
        invoke(filler, "setPersistent", Boolean.FALSE);
        invoke(filler, "setSelectable", Boolean.FALSE);
        invoke(filler, "setOrder", FILLER_ORDER);
        // Seed the height SYNCHRONOUSLY, before the first draw of the push slide.
        // {@code setCustomHeight} is what makes the row tall; with no value the filler
        // binds at 0 px and the strip below the last card stays card-white for frame 0
        // and frame 1, then snaps to page grey when {@code syncFillerHeight} posts its
        // first measurement. The last height from the previous details screen (or
        // Samsung's own fallback dimen) is the best estimate available this early.
        int seed = sLastFillerHeight > 0 ? sLastFillerHeight : fallbackFillerHeight(context);
        if (seed > 0) invoke(filler, "setCustomHeight", seed);
        addPref(screen, filler);
    }

    /** Samsung's own height for the same filler, used when no measurement exists yet. */
    private static int fallbackFillerHeight(Context context) {
        try {
            int id = context.getResources().getIdentifier(
                    "settings_floating_bottom_layout_padding_bottom_for_list",
                    "dimen", context.getPackageName());
            return id == 0 ? 0 : context.getResources().getDimensionPixelSize(id);
        } catch (Throwable t) {
            return 0;
        }
    }

    private static int sLastFillerHeight = -1;

    /**
     * Sizes the filler so the last real row ends exactly at the navigation bar top.
     *
     * Two distances make up the strip below the card, both measured, never assumed:
     *
     * 1. <b>The container overhangs the window.</b> The {@code appbar_scrolling_view_behavior}
     *    child ({@code settings_linear_layout_compat}) is measured as
     *    {@code appBar.getTotalScrollRange() + windowHeight - appBar.getMeasuredHeight()},
     *    i.e. window + (bar height - scroll range). Collapsed, the bar keeps its 273px
     *    collapsed strip while the scroll range is the expanded remainder, so the container
     *    is laid out 273px past the window bottom (device-measured: container bottom 2613 on
     *    a 2340px window). Everything laid out in that tail is unreachable, so the filler
     *    has to be that much taller for its visible part to sit in the window.
     * 2. <b>The navigation bar is drawn over the list.</b> The activity makes it
     *    transparent, so the last row would sit under the gesture handle even once
     *    reachable; the stable bottom inset is the strip that has to stay grey.
     *
     * Because the filler is content and the list has no bottom padding, the visible grey
     * band is always the filler itself. {@link #overhangBelowWindow} is invariant to the
     * bar's live expansion (it always answers the collapsed-state overhang), so re-deriving
     * on layout cannot pick up a mid-animation offset;
     * {@code FillerPreferenceCategory.setCustomHeight} ignores a repeated value, so this
     * cannot loop.
     *
     * <b>None of the resizing runs during a push slide.</b> Its layout listener used to
     * recompute {@code overhangBelowWindow} on every frame while the app bar collapsed,
     * and every changed value called {@code setCustomHeight} → {@code notifyChanged()} —
     * a full list rebind in the middle of the 450 ms slide. All of it now goes through
     * {@link SbxDetailsAnim#runAfterSlide}, and the height is pre-seeded in
     * {@link #addFiller} so nothing has to jump from 0 px on frame 0.
     */
    private static void syncFillerHeight(android.view.ViewGroup list, Object filler) {
        // Only our own filler is sized from here; Samsung's fallback row
        // (extension_bottom_filler_preference) sizes itself in its onBindViewHolder.
        boolean ours = filler.getClass().getName()
                .equals("com.sec.android.app.sbrowser.settings.FillerPreferenceCategory");
        if (!ours) return;
        Runnable apply = () -> {
            try {
                int overhang = overhangBelowWindow(list);
                if (overhang < 0) return; // not laid out yet
                int want = overhang + bottomInset(list);
                if (want <= 0) want = fallbackFillerHeight(list.getContext());
                if (want <= 0) return;
                if (want == sLastFillerHeight) return; // no notifyChanged() on a repeat
                sLastFillerHeight = want;
                invoke(filler, "setCustomHeight", want);
                log("filler: height " + want + "px (overhang " + overhang + ")");
            } catch (Throwable t) {
                log("filler: height failed: " + t);
            }
        };
        // The first measurement (and every layout-driven one) waits until the fragment
        // slide is over. {@code onCreateView} runs at frame 0 of the push; measuring here
        // and calling {@code notifyChanged()} per app-bar frame is what made the filler
        // resize flash mid-slide. The pre-seed in {@link #addFiller} holds the strip grey
        // in the meantime.
        SbxDetailsAnim.runAfterSlide(apply);
        // One listener per list: a repeat onCreateView must not stack them.
        Object tagged = list.getTag(FILLER_LISTENER_TAG);
        if (tagged == null) {
            list.setTag(FILLER_LISTENER_TAG, Boolean.TRUE);
            list.addOnLayoutChangeListener((v, l, t, r, b, ol, ot, or, ob) ->
                    SbxDetailsAnim.runAfterSlide(apply));
        }
    }

    /**
     * Gives every card its own rounded top and bottom edge, and removes the divider under
     * the last row of each card.
     *
     * SESL's divider decoration ({@code R1.v.seslOnDispatchDraw}) walks the visible
     * children and, for each row whose preference carries a corner flag, draws a rounded
     * quad in the page colour: {@code 1}=top-left, {@code 2}=top-right, {@code 4}=bottom-left,
     * {@code 8}=bottom-right. So a card is expressed as {@code 3} on its first row and
     * {@code 12} on its last, and a one-row card as {@code 15}. The radius and the colour
     * are owned by the decoration ({@code sesl_rounded_corner_radius}, {@code ?roundedCornerColor});
     * this only sets the flag.
     *
     * A "card" here is a run of consecutive visible, non-category preferences in the order
     * the list actually shows them: the section headers and the spacers are
     * {@code PreferenceCategory} rows, which already paint their own page-grey band and
     * therefore delimit the runs. The invisible marker row is skipped because it is not
     * visible.
     *
     * The runs are taken in SORTED order, not insertion order: the screen sorts its
     * children by each preference's order, and the headers are appended after the rows they
     * caption, so walking the children as inserted would pair Samsung's top rows with our
     * Access rows into one run across the caption between them.
     *
     * The divider: for each row the decoration draws the line under it when that row allows
     * a divider below and the next one allows one above. One UI has no line at the bottom
     * of a card, so the last row of every run has {@code mAllowDividerBelow} cleared —
     * androidx's own per-preference switch, which changes nothing about the row's height,
     * layout or position.
     */
    private static void applyCardCorners(Object screen) {
        try {
            Class<?> category = preferenceCategoryClass();
            List<Object> visible = new ArrayList<>();
            int count = (Integer) invoke(screen, "getPreferenceCount");
            for (int i = 0; i < count; i++) {
                Object pref = invoke(screen, "getPreference", i);
                if (pref == null) continue;
                if (!Boolean.TRUE.equals(invoke(pref, "isVisible"))) continue;
                visible.add(pref);
            }
            // Pre-extract orders once before sorting to avoid O(N log N) reflection calls.
            final java.util.IdentityHashMap<Object, Integer> orders =
                    new java.util.IdentityHashMap<>(visible.size() * 2);
            for (Object pref : visible) {
                Object o = invoke(pref, "getOrder");
                orders.put(pref, o instanceof Integer ? (Integer) o : Integer.MAX_VALUE);
            }
            visible.sort((a, b) -> Integer.compare(orders.get(a), orders.get(b)));

            List<Object> run = new ArrayList<>();
            for (Object pref : visible) {
                if (isCategory(pref, category)) {
                    closeCard(run);
                    continue;
                }
                run.add(pref);
            }
            closeCard(run);
        } catch (Throwable t) {
            log("corners: failed: " + t);
        }
    }

    /** Rounds and closes one run of rows (see {@link #applyCardCorners}). */
    private static void closeCard(List<Object> run) {
        if (run.isEmpty()) return;
        try {
            if (run.size() == 1) {
                invoke(run.get(0), "seslSetRoundedBg", 15);
                suppressDividerBelow(run.get(0));
            } else {
                invoke(run.get(0), "seslSetRoundedBg", 3);
                Object last = run.get(run.size() - 1);
                invoke(last, "seslSetRoundedBg", 12);
                suppressDividerBelow(last);
            }
            log("corners: card of " + run.size() + " row(s) rounded");
        } catch (Throwable t) {
            log("corners: card failed: " + t);
        } finally {
            run.clear();
        }
    }

    /**
     * Clears {@code mAllowDividerBelow} on a preference, so the decoration skips the line
     * under it. The field survives R8 on 30.0.5.27 and 31.0.0.79
     * ({@code strings classes*.dex | grep -x mAllowDividerBelow}).
     */
    private static void suppressDividerBelow(Object pref) {
        Class<?> type = pref.getClass();
        while (type != null) {
            try {
                java.lang.reflect.Field f = type.getDeclaredField("mAllowDividerBelow");
                f.setAccessible(true);
                f.setBoolean(pref, false);
                return;
            } catch (NoSuchFieldException e) {
                type = type.getSuperclass();
            } catch (Throwable t) {
                log("divider: failed: " + t);
                return;
            }
        }
        log("divider: mAllowDividerBelow not found");
    }

    private static boolean isCategory(Object pref, Class<?> category) {
        if (category != null && category.isInstance(pref)) return true;
        for (Class<?> c = pref.getClass(); c != null; c = c.getSuperclass()) {
            if (c.getName().endsWith(".PreferenceCategory")) return true;
        }
        return false;
    }

    /**
     * Whether this extension may use {@code chrome.userScripts}, read from the manifest
     * {@link SbxExtensionInfo} already parsed for this screen.
     *
     * Same rule as {@link SbxPrefs#declaresUserScripts(JSONObject)}: the permission is
     * manifest-version 3 only, and may be listed as required or optional. Doing it here
     * keeps the UI-thread work to two array scans — the CRX is already open and the native
     * registry is never touched.
     *
     * Falls back to the slower {@link SbxUserScripts#supported} path only when there is no
     * manifest at all (no CRX in the store, e.g. an add-on Samsung itself installed).
     */
    private static boolean declaresUserScripts(JSONObject info) {
        if (info == null) return false;
        if (info.optInt("manifestVersion", 0) != 3) return false;
        return listsPermission(info.optJSONArray("permissions"))
                || listsPermission(info.optJSONArray("optionalPermissions"));
    }

    private static boolean listsPermission(JSONArray list) {
        if (list == null) return false;
        for (int i = 0; i < list.length(); i++) {
            String p = list.optString(i);
            if ("userScripts".equalsIgnoreCase(p) || "user_scripts".equalsIgnoreCase(p)) {
                return true;
            }
        }
        return false;
    }

    /**
     * The Chromium userScripts grant, shown only when the manifest declares the API.
     *
     * The check reads the manifest {@code info} this screen already parsed, instead of
     * calling {@link SbxUserScripts#supported} — that one re-unzips the CRX and, when the
     * archive is missing, falls through to {@code SbxManager.permissions()}, a JNI call
     * into the native extension registry. On the UI thread inside {@code onCreateView}
     * that cost 171 ms per open (measured), which is the stall seen as the screen
     * "reloading" after a back navigation.
     *
     * With no parsed manifest at all (an add-on Samsung itself installed, so there is no
     * CRX in our store) the old path is still the only answer, and it runs exactly then.
     */
    private static boolean addUserScriptsRow(Context context, Object screen, String extId,
                                             JSONObject info, int order) {
        boolean supported = info != null ? declaresUserScripts(info)
                : SbxUserScripts.supported(context, extId);
        if (!supported) return false;
        Object pref = newSwitchPref(context);
        invoke(pref, "setKey", (Object) USER_SCRIPTS_KEY);
        invoke(pref, "setPersistent", Boolean.FALSE);
        invoke(pref, "setOrder", order);
        invoke(pref, "setTitle", (Object) "Allow user scripts");
        invoke(pref, "setSummary", (Object)
                "Grants Chromium's user scripts API to this extension "
                        + "(restart Samsung Browser to apply).");
        invoke(pref, "setChecked", SbxUserScripts.isAllowed(context, extId));
        setChangeListener(pref, (newValue) -> {
            boolean on = Boolean.TRUE.equals(newValue);
            if (!SbxUserScripts.setAllowed(context, extId, on)) return false;
            toast(context, on ? "User scripts allowed - restart Samsung Browser to apply"
                    : "User scripts blocked - restart Samsung Browser to apply");
            return true;
        });
        addPref(screen, pref);
        return true;
    }

    /** chrome://extensions' site access: the stored choice, else what the profile says. */
    private static boolean addSiteAccess(Context context, Object screen, String extId,
                                         JSONObject info, int order) {
        JSONArray hosts = info != null ? info.optJSONArray("hosts") : null;
        if (hosts == null || hosts.length() == 0) return false;

        final Object pref = newPref(context);
        invoke(pref, "setKey", (Object) "sbx_site_access");
        invoke(pref, "setPersistent", Boolean.FALSE);
        invoke(pref, "setOrder", order);
        invoke(pref, "setTitle", (Object) "Site access");
        final SiteState holder = new SiteState();
        refreshSiteState(context, extId, holder);
        invoke(pref, "setSummary", (Object) accessLabel(holder.access, holder.sites.length()));
        setClickListener(pref, () -> {
            // Re-read at open time: earlier dialogs may have changed the stored choice.
            refreshSiteState(context, extId, holder);
            showSiteAccessDialog(context, extId, pref, holder);
        });
        addPref(screen, pref);
        return true;
    }

    /** The current access mode and site list, from storage over the profile's state. */
    private static void refreshSiteState(Context context, String extId, SiteState holder) {
        JSONObject want = SbxExtSettings.get(context, extId);
        JSONObject now = SbxPrefs.readSettings(context, extId);
        boolean withholding = now != null && now.optBoolean("withholding");
        JSONArray nowSites = now != null ? now.optJSONArray("sites") : null;
        String access = want.optString("siteAccess", "");
        if (access.isEmpty()) {
            access = !withholding ? SbxExtSettings.ACCESS_ALL
                    : nowSites != null && nowSites.length() > 0
                    ? SbxExtSettings.ACCESS_SPECIFIC : SbxExtSettings.ACCESS_CLICK;
        }
        holder.access = access;
        JSONArray sites = want.has("sites") ? want.optJSONArray("sites") : nowSites;
        holder.sites = sites != null ? sites : new JSONArray();
    }

    private static class SiteState {
        String access = SbxExtSettings.ACCESS_ALL;
        JSONArray sites = new JSONArray();
    }

    private static void showSiteAccessDialog(Context context, String extId, Object pref,
                                             SiteState state) {
        String access = state.access;
        JSONArray sites = state.sites;
        String[] modes = {SbxExtSettings.ACCESS_CLICK, SbxExtSettings.ACCESS_SPECIFIC,
                SbxExtSettings.ACCESS_ALL};
        String[] labels = {"On click", "On specific sites", "On all sites"};
        int checked = 0;
        for (int i = 0; i < modes.length; i++) {
            if (modes[i].equals(access)) checked = i;
        }
        Object builder = dialogBuilder(context);
        invoke(builder, "setTitle", (Object) "Site access");
        invoke(builder, "setSingleChoiceItems", labels, checked,
                (android.content.DialogInterface.OnClickListener) (d, which) -> {
                    String mode = modes[which];
                    boolean done = SbxExtSettings.put(context, extId, "siteAccess", mode);
                    if (done && SbxExtSettings.ACCESS_SPECIFIC.equals(mode)) {
                        done = SbxExtSettings.put(context, extId, "sites", state.sites);
                    }
                    if (done) {
                        state.access = mode;
                        invoke(pref, "setSummary",
                                (Object) accessLabel(mode, state.sites.length()));
                        toast(context, "Restart Samsung Browser to apply");
                    } else {
                        toast(context, "Could not save the site access");
                    }
                    d.dismiss();
                    // Chaining into the manager keeps sites reachable from this screen.
                    if (done && SbxExtSettings.ACCESS_SPECIFIC.equals(mode)) {
                        showSitesDialog(context, extId, pref, state);
                    }
                });
        invoke(builder, "setNegativeButton", "Cancel", null);
        showDialog(builder);
    }

    /** Add/remove of the "On specific sites" list; tapping a site removes it. */
    private static void showSitesDialog(Context context, String extId, Object accessPref,
                                        SiteState state) {
        JSONArray sites = state.sites;
        String[] items = new String[sites.length() + 1];
        for (int i = 0; i < sites.length(); i++) items[i] = sites.optString(i);
        items[sites.length()] = "Add a site";
        Object builder = dialogBuilder(context);
        invoke(builder, "setTitle", (Object) "Sites");
        invoke(builder, "setItems", items,
                (android.content.DialogInterface.OnClickListener) (d, which) -> {
                    if (which == sites.length()) {
                        promptForSite(context, extId, accessPref, state);
                        return;
                    }
                    JSONArray remaining = new JSONArray();
                    for (int i = 0; i < sites.length(); i++) {
                        if (i != which) remaining.put(sites.optString(i));
                    }
                    if (SbxExtSettings.put(context, extId, "sites", remaining)) {
                        state.sites = remaining;
                        if (accessPref != null) {
                            invoke(accessPref, "setSummary", (Object) accessLabel(
                                    state.access, remaining.length()));
                        }
                        toast(context, "Restart Samsung Browser to apply");
                        showSitesDialog(context, extId, accessPref, state);
                    }
                });
        invoke(builder, "setNegativeButton", "Cancel", null);
        showDialog(builder);
    }

    private static void promptForSite(Context context, String extId, Object accessPref,
                                      SiteState state) {
        android.widget.LinearLayout box = new android.widget.LinearLayout(context);
        box.setOrientation(android.widget.LinearLayout.VERTICAL);
        int side = Math.round(24 * context.getResources().getDisplayMetrics().density);
        box.setPadding(side, side / 2, side, 0);
        final EditText input = new EditText(context);
        input.setHint("example.com");
        input.setSingleLine(true);
        box.addView(input);
        Object builder = dialogBuilder(context);
        invoke(builder, "setTitle", (Object) "Add a site");
        invoke(builder, "setView", box);
        invoke(builder, "setPositiveButton", "Add",
                (android.content.DialogInterface.OnClickListener) (d, which) -> {
                    String pattern = SbxExtSettings.sitePattern(input.getText().toString());
                    if (pattern == null) {
                        toast(context, "That is not a website");
                        return;
                    }
                    JSONArray sites = state.sites;
                    for (int i = 0; i < sites.length(); i++) {
                        if (pattern.equals(sites.optString(i))) return;
                    }
                    JSONArray updated = new JSONArray();
                    updated.put(pattern);
                    for (int i = 0; i < sites.length(); i++) updated.put(sites.optString(i));
                    if (SbxExtSettings.put(context, extId, "sites", updated)) {
                        state.sites = updated;
                        if (accessPref != null) {
                            invoke(accessPref, "setSummary", (Object) accessLabel(
                                    state.access, updated.length()));
                        }
                        toast(context, "Restart Samsung Browser to apply");
                    }
                });
        invoke(builder, "setNegativeButton", "Cancel", null);
        showDialog(builder);
    }

    private static String accessLabel(String access, int siteCount) {
        if (SbxExtSettings.ACCESS_CLICK.equals(access)) return "On click";
        if (SbxExtSettings.ACCESS_SPECIFIC.equals(access)) {
            return siteCount == 0 ? "On specific sites" : "On " + siteCount + " site(s)";
        }
        return "On all sites";
    }

    // --- dialogs -----------------------------------------------------------------

    /**
     * A One UI dialog builder.
     *
     * Preferred: {@code androidx.appcompat.app.AlertDialog$Builder}, which is what the
     * browser's own dialogs use where the build ships it (it inherits the activity theme's
     * {@code alertDialogTheme} and therefore One UI's dialog styling and dark mode).
     *
     * This build does not ship appcompat's {@code AlertDialog} at all (checked on
     * 30.0.5.27 and 31.0.0.79: the class is absent, only {@code AlertController$RecycleListView}
     * survives), so the platform builder is the one that runs — and it is already the right
     * one here, because {@code SettingsThemeBase} declares
     * {@code android:alertDialogTheme=@style/SettingsThemeForDialog}, which the framework
     * builder resolves from the activity theme by itself. {@link #showDialog} then applies
     * Samsung's own {@code DeviceLayoutUtil.setSEP10Dialog} (bottom-sheet gravity), the same
     * call their {@code SixDialog} makes.
     *
     * Never a bare framework dialog on a bare application context: every call site passes
     * the fragment's activity context.
     */
    private static Object dialogBuilder(Context context) {
        try {
            Class<?> builder = Class.forName("androidx.appcompat.app.AlertDialog$Builder");
            return builder.getConstructor(Context.class).newInstance(context);
        } catch (Throwable t) {
            if (!sAppcompatBuilderMissing) {
                sAppcompatBuilderMissing = true;
                log("dialog: appcompat builder absent on this build, platform builder used");
            }
        }
        return new android.app.AlertDialog.Builder(context);
    }

    private static boolean sAppcompatBuilderMissing;

    /** Creates the dialog, gives it One UI's bottom-sheet gravity, shows it. */
    private static void showDialog(Object builder) {
        try {
            Object dialog = invoke(builder, "create");
            if (dialog == null) {
                invoke(builder, "show");
                return;
            }
            try {
                Class.forName("com.sec.android.app.sbrowser.common.device.DeviceLayoutUtil")
                        .getMethod("setSEP10Dialog", android.app.Dialog.class)
                        .invoke(null, dialog);
            } catch (Throwable t) {
                log("dialog: bottom-sheet gravity unavailable: " + t);
            }
            invoke(dialog, "show");
        } catch (Throwable t) {
            log("dialog: show failed: " + t);
        }
    }

    // --- preference construction (all reflective) -------------------------------

    /**
     * A plain preference row built with Samsung's own SESL-styled class when available.
     *
     * {@code PreferenceCustom} is the base every One UI settings row in this app uses
     * ("Homepage", "Site access", "View in Chrome Web Store", …). It extends
     * {@code androidx.preference.Preference} but is inflated against Samsung's SESL
     * preference theme, so its row view carries the native
     * {@code sesl_list_choice_background} / {@code selectableItemBackground} ripple and
     * One UI pressed colour (#DCDCE1), and its switch/text colours come from the theme
     * rather than from us. Using bare {@code androidx.preference.Preference} here gave
     * our rows a different press highlight from Samsung's own rows in the same list.
     *
     * Falls back to the androidx class on a build that does not ship it (the hierarchy
     * is the same, so every reflective setter below still works).
     */
    private static Object newPref(Context context) {
        try {
            return Class.forName(
                            "com.sec.android.app.sbrowser.common.settings.PreferenceCustom")
                    .getConstructor(Context.class).newInstance(context);
        } catch (Throwable t) {
            try {
                Class<?> cls = Class.forName("androidx.preference.Preference");
                return cls.getConstructor(Context.class).newInstance(context);
            } catch (Throwable t2) {
                throw new IllegalStateException("no androidx Preference", t2);
            }
        }
    }

    /** {@code androidx.preference.PreferenceCategory}, null when the build has none. */
    private static Object newPreferenceCategory(Context context) {
        try {
            Class<?> cls = preferenceCategoryClass();
            if (cls == null) return null;
            return cls.getConstructor(Context.class).newInstance(context);
        } catch (Throwable t) {
            log("PreferenceCategory unavailable: " + t);
            return null;
        }
    }

    private static Class<?> sCategoryClass;
    private static boolean sCategoryResolved;

    private static Class<?> preferenceCategoryClass() {
        if (sCategoryResolved) return sCategoryClass;
        sCategoryResolved = true;
        try {
            sCategoryClass = Class.forName("androidx.preference.PreferenceCategory");
        } catch (Throwable t) {
            log("PreferenceCategory class missing: " + t);
        }
        return sCategoryClass;
    }

    private static Object newSwitchPref(Context context) {
        try {
            // Samsung's own switch preference (what "Allow in Secret mode" is): the row
            // inherits Sesl's One UI layout, switch drawable and divider. Its parent chain
            // reaches androidx.preference.SwitchPreferenceCompat, so the setters exist.
            return Class.forName(
                    "com.sec.android.app.sbrowser.common.settings.SwitchPreferenceCustom")
                    .getConstructor(Context.class).newInstance(context);
        } catch (Throwable t) {
            try {
                return Class.forName("androidx.preference.SwitchPreferenceCompat")
                        .getConstructor(Context.class).newInstance(context);
            } catch (Throwable t2) {
                try {
                    return Class.forName("androidx.preference.SwitchPreference")
                            .getConstructor(Context.class).newInstance(context);
                } catch (Throwable t3) {
                    throw new IllegalStateException("no switch preference class", t3);
                }
            }
        }
    }

    private static void addPref(Object screen, Object pref) {
        invoke(screen, "addPreference", pref);
    }

    /**
     * Keeps the preference list connected to the host activity's collapsing app bar.
     *
     * The details screen lives in {@code extended_appbar_layout}: a CoordinatorLayout whose
     * AppBarLayout holds a CollapsingToolbarLayout with scroll flags and the fragment
     * container as the {@code appbar_scrolling_view_behavior} child. The RecyclerView's
     * nested scrolling is what drives that bar: Samsung force-enables it in
     * {@code ExtensionsActivity.onResume} and {@code updateCurrentFragment} (both run after
     * our onCreateView injection), and it must stay enabled — disabling it severed the list
     * from the CoordinatorLayout, so pulling down at the top of the list never dispatched
     * nested scroll events to {@code AppBarLayout.BaseBehavior} and the One UI large header
     * could never expand from list scrolling.
     *
     * The hide-state glitch (the bar collapsing past the pinned toolbar, the title turning
     * invisible and the On switch bar sliding under the status bar) is prevented at its
     * source by {@link #configureHostAppBar}: {@code seslSetAllowStateToHide(false)} makes
     * {@code seslCanChangeToHideState()} false, so the bar stops at {@code STATE_COLLAPSED}.
     * The posted runnable re-applies it after the whole onCreate->onResume dispatch (it is
     * queued behind it on the same looper), so it wins over Samsung's own scrollable-list
     * wiring, which runs last in that dispatch.
     *
     * Do NOT re-add the old walk that converted MATCH_PARENT heights to WRAP_CONTENT:
     * it escaped the fragment into the activity's chrome, shrank the whole window to
     * content height (228px of black backdrop split top/bottom, visible mid-slide) and
     * left the app bar mostly above the window.
     *
     * Returns the list, null when not found.
     */
    private static android.view.ViewGroup fixListScrolling(Object fragment, View root) {
        android.view.ViewGroup list = findList(root);
        if (list == null) {
            log("scroll fix: preference list not found");
            return null;
        }
        list.setNestedScrollingEnabled(true);
        list.post(() -> {
            try {
                // Runs after ExtensionsActivity.onResume/updateCurrentFragment (queued
                // behind the lifecycle dispatch): our seslSetAllowStateToHide(false) is
                // the last writer. Samsung re-enables nested scrolling in that dispatch,
                // so re-affirm it here too.
                configureHostAppBar(fragment);
                list.setNestedScrollingEnabled(true);
                log("scroll fix: nested scrolling on, state-to-hide disabled");
            } catch (Throwable t) {
                log("scroll fix failed: " + t);
            }
        });
        return list;
    }

    /**
     * How far the list's bottom will sit past the window bottom once the AppBarLayout is
     * fully collapsed, in px; 0 when it does not overhang, -1 when it cannot be measured.
     *
     * The overhang comes from the AppBarLayout behavior's measurement rule, not from the
     * list's own height. But it must NOT be read from the list's live window position:
     * {@code getLocationInWindow} includes the bar's current offset, so a layout pass that
     * runs while the One UI large header is expanded (bar bottom ≈ 913px instead of
     * {@code seslGetCollapsedHeight()} ≈ 273px) reports an overhang that is too tall by the
     * whole expansion — and {@code syncFillerHeight} would fire
     * {@code setCustomHeight}/{@code notifyChanged()} mid-scroll with a huge value,
     * opening a giant bottom gap (the bar is always collapsed by the time the user
     * actually scrolls to the bottom of the list).
     *
     * Instead, when the host AppBarLayout is present, the list's bottom position at the
     * collapsed bar height is reconstructed: the distance from the bar's bottom to the
     * list's top (the MainSwitch bar height and any fixed chrome between them) is constant
     * across all bar offsets, so {@code collapsedBottom + offsetBelowBar + list height}
     * gives the same collapsed overhang whether the bar is expanded, mid-scroll or
     * collapsed. This makes the filler height stable across header animations.
     */
    private static int overhangBelowWindow(android.view.View list) {
        android.view.View root = list.getRootView();
        if (root == null || root.getHeight() <= 0) return -1;
        int[] loc = new int[2];
        list.getLocationInWindow(loc);
        try {
            android.app.Activity activity = activityFrom(list.getContext());
            if (activity != null) {
                Object barObj = activity.getClass().getMethod("getAppBarLayout").invoke(activity);
                if (barObj instanceof android.view.View) {
                    android.view.View bar = (android.view.View) barObj;
                    Object ch = bar.getClass().getMethod("seslGetCollapsedHeight").invoke(bar);
                    if (ch instanceof Number && bar.getHeight() > 0) {
                        int[] barLoc = new int[2];
                        bar.getLocationInWindow(barLoc);
                        int barBottomInWindow = barLoc[1] + bar.getHeight();
                        int offsetBelowBar = loc[1] - barBottomInWindow;
                        int collapsedBottom = Math.round(((Number) ch).floatValue());
                        int collapsedListBottom = collapsedBottom + offsetBelowBar
                                + list.getHeight();
                        return Math.max(0, collapsedListBottom - root.getHeight());
                    }
                }
            }
        } catch (Throwable ignored) {
        }
        return Math.max(0, (loc[1] + list.getHeight()) - root.getHeight());
    }

    /** The transparent gesture-navigation area, from the window's stable insets. */
    private static int bottomInset(android.view.View list) {
        try {
            Object insets = list.getRootWindowInsets();
            if (insets == null) return 0;
            Object value = insets.getClass().getMethod("getStableInsetBottom").invoke(insets);
            return value instanceof Integer ? (Integer) value : 0;
        } catch (Throwable t) {
            return 0;
        }
    }

    private static android.app.Activity activityOf(Object fragment) {
        Object a = invoke(fragment, "getActivity");
        return a instanceof android.app.Activity ? (android.app.Activity) a : null;
    }

    private static android.app.Activity activityFrom(Context context) {
        Context ctx = context;
        while (ctx instanceof android.content.ContextWrapper) {
            if (ctx instanceof android.app.Activity) return (android.app.Activity) ctx;
            ctx = ((android.content.ContextWrapper) ctx).getBaseContext();
        }
        return null;
    }

    /** The fragment's preference RecyclerView, found by class name; null when absent. */
    private static android.view.ViewGroup findList(View root) {
        if (root instanceof android.view.ViewGroup) {
            android.view.ViewGroup group = (android.view.ViewGroup) root;
            if (group.getClass().getName().contains("RecyclerView")) {
                return group;
            }
            for (int i = 0; i < group.getChildCount(); i++) {
                android.view.ViewGroup found = findList(group.getChildAt(i));
                if (found != null) return found;
            }
        }
        return null;
    }

    /** Marks a read-only row: Samsung's own Permissions row is disabled the same way. */
    private static void addInfoRow(Object screen, Context context,
                                   String title, String summary, int order) {
        Object pref = newPref(context);
        invoke(pref, "setPersistent", Boolean.FALSE);
        invoke(pref, "setOrder", order);
        invoke(pref, "setTitle", (Object) title);
        invoke(pref, "setSummary", (Object) summary);
        invoke(pref, "setEnabled", Boolean.FALSE);
        addPref(screen, pref);
    }

    private static boolean addStoreLink(Context context, Object screen, String extId,
                                        JSONObject info, int order) {
        String updateUrl = info != null ? info.optString("updateUrl", "") : "";
        String source = SbxManager.installSource(extId);
        boolean fromStore = isCwsUpdateUrl(updateUrl) || "webstore".equals(source);
        if (!fromStore) return false;
        Object pref = newPref(context);
        invoke(pref, "setKey", (Object) "sbx_store_link");
        invoke(pref, "setPersistent", Boolean.FALSE);
        invoke(pref, "setOrder", order);
        invoke(pref, "setTitle", (Object) "View in Chrome Web Store");
        setClickListener(pref, () -> {
            // currentBrowser() answers the foreground activity, which on this screen is
            // Samsung's ExtensionsActivity — it has no tab API (getTabManager exists only on
            // the browser window), so the createTab reflection failed with
            // NoSuchMethodException and the row only toasted (verified on device). The
            // browser window owning this screen is resolved the same way Samsung's own
            // Add-on settings row resolves it: MultiInstanceUtil.getOwnerMainActivity.
            android.app.Activity browser = SbxManager.browserWindow(SbxExtensionsPage.currentBrowser());
            // The tab is created in the browser window, which sits behind this screen in the
            // same task — move the browser forward or the new tab opens out of sight. The
            // details screen stays in the stack, so Back returns to it.
            if (browser == null || !SbxManager.openInTab(browser,
                    "https://chromewebstore.google.com/detail/" + extId, true)) {
                toast(context, "Could not open the page");
            } else {
                SbxManager.bringToFront(browser);
            }
        });
        addPref(screen, pref);
        return true;
    }

    /** The page's About card: description, version, size, ID, source, manifest version. */
    private static boolean addAbout(Context context, Object screen, String extId,
                                    JSONObject info, int firstOrder) {
        if (info == null) return false;
        addInfoRow(screen, context, "Description", info.optString("description", "No description"),
                firstOrder);
        addInfoRow(screen, context, "Version", orDash(info.optString("version", "")),
                firstOrder + 1);
        long size = info.optLong("size", -1);
        if (size >= 0) addInfoRow(screen, context, "Size", humanSize(size), firstOrder + 2);
        addInfoRow(screen, context, "ID", extId, firstOrder + 3);
        addInfoRow(screen, context, "Source", sourceLabel(extId,
                info.optString("updateUrl", "")), firstOrder + 4);
        int mv = info.optInt("manifestVersion", 0);
        if (mv > 0) {
            addInfoRow(screen, context, "Manifest version", String.valueOf(mv),
                    firstOrder + 5);
        }

        JSONArray optApis = info.optJSONArray("optionalPermissions");
        JSONArray optHosts = info.optJSONArray("optionalHosts");
        StringBuilder chips = new StringBuilder();
        appendAll(chips, optApis);
        appendAll(chips, optHosts);
        if (chips.length() > 0) {
            addInfoRow(screen, context, "Optional permissions", chips.toString(),
                    firstOrder + 6);
        }
        return true;
    }

    private static String orDash(String v) { return v.isEmpty() ? "-" : v; }

    private static String humanSize(long b) {
        if (b >= 1048576) return String.format(java.util.Locale.US, "%.1f MB", b / 1048576.0);
        if (b >= 1024) return (b / 1024) + " KB";
        return b + " B";
    }

    private static boolean isCwsUpdateUrl(String updateUrl) {
        if (updateUrl == null || updateUrl.isEmpty()) return false;
        try {
            android.net.Uri u = android.net.Uri.parse(updateUrl);
            if (!"https".equalsIgnoreCase(u.getScheme())) return false;
            String host = u.getHost();
            String path = u.getPath();
            return "clients2.google.com".equalsIgnoreCase(host)
                    && path != null && path.startsWith("/service/update");
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static String sourceLabel(String extId, String updateUrl) {
        if (isCwsUpdateUrl(updateUrl)) return "Chrome Web Store";
        String source = SbxManager.installSource(extId);
        if (source == null) return "Added outside this page";
        if (source.startsWith("default_ext")) return "Built into Samsung Browser";
        if (source.contains("webstore")) return "Chrome Web Store";
        if (source.contains("unpacked")) return "Unpacked extension";
        return "Not from Chrome Web Store";
    }

    private static void appendAll(StringBuilder out, JSONArray list) {
        if (list == null) return;
        for (int i = 0; i < list.length(); i++) {
            String v = list.optString(i);
            if (v.isEmpty()) continue;
            if (out.length() > 0) out.append(", ");
            out.append(v);
        }
    }

    /** Chromium's Extension::wants_file_access(): a host or script pattern covers file://. */
    private static boolean wantsFileAccess(JSONArray hosts) {
        if (hosts == null) return false;
        for (int i = 0; i < hosts.length(); i++) {
            String h = hosts.optString(i);
            if (h.equals("<all_urls>") || h.startsWith("file:") || h.startsWith("*:")) {
                return true;
            }
        }
        return false;
    }

    /** Chromium's newAllowFileAccess, applied to the profile at the next start. */
    private static boolean addFileAccess(Context context, Object screen, String extId,
                                         JSONObject info, int order) {
        if (!wantsFileAccess(info != null ? info.optJSONArray("hosts") : null)) return false;
        JSONObject want = SbxExtSettings.get(context, extId);
        JSONObject now = SbxPrefs.readSettings(context, extId);
        boolean current = want.has("fileAccess") ? want.optBoolean("fileAccess")
                : now != null && now.optBoolean("fileAccess");
        Object pref = newSwitchPref(context);
        invoke(pref, "setKey", (Object) "sbx_file_access");
        invoke(pref, "setPersistent", Boolean.FALSE);
        invoke(pref, "setOrder", order);
        invoke(pref, "setTitle", (Object) "Allow access to file URLs");
        invoke(pref, "setChecked", current);
        setChangeListener(pref, (newValue) -> {
            boolean on = Boolean.TRUE.equals(newValue);
            if (!SbxExtSettings.put(context, extId, "fileAccess", on)) return false;
            toast(context, "Restart Samsung Browser to apply");
            return true;
        });
        addPref(screen, pref);
        return true;
    }

    private interface ChangeHandler { boolean apply(Object newValue); }

    private interface ClickHandler { void run(); }

    /**
     * Installs the change handler through androidx's OnPreferenceChangeListener. R8
     * renames that interface, so it is resolved from the setter's parameter type.
     * Returning false leaves the switch where it was when the write fails.
     */
    private static void setChangeListener(Object pref, ChangeHandler handler) {
        Class<?> listener = setterParameterType(pref.getClass(),
                "setOnPreferenceChangeListener");
        if (listener == null || !listener.isInterface()) {
            log("change listener interface not found on " + pref.getClass().getName());
            return;
        }
        Object proxy = Proxy.newProxyInstance(listener.getClassLoader(),
                new Class<?>[]{listener}, (p, m, a) -> {
                    if (m.getDeclaringClass() == Object.class) {
                        switch (m.getName()) {
                            case "equals": return p == a[0];
                            case "hashCode": return System.identityHashCode(p);
                            case "toString": return "sbx_change_listener";
                            default: return null;
                        }
                    }
                    if (m.getName().endsWith("PreferenceChange") && a != null
                            && a.length == 2) {
                        return handler.apply(a[1]);
                    }
                    return null;
                });
        invoke(pref, "setOnPreferenceChangeListener", proxy);
    }

    /** Same for OnPreferenceClickListener. */
    private static void setClickListener(Object pref, ClickHandler handler) {
        Class<?> listener = setterParameterType(pref.getClass(),
                "setOnPreferenceClickListener");
        if (listener == null || !listener.isInterface()) {
            log("click listener interface not found on " + pref.getClass().getName());
            return;
        }
        Object proxy = Proxy.newProxyInstance(listener.getClassLoader(),
                new Class<?>[]{listener}, (p, m, a) -> {
                    if (m.getDeclaringClass() == Object.class) {
                        switch (m.getName()) {
                            case "equals": return p == a[0];
                            case "hashCode": return System.identityHashCode(p);
                            case "toString": return "sbx_click_listener";
                            default: return null;
                        }
                    }
                    if (m.getName().endsWith("PreferenceClick")) {
                        handler.run();
                        return Boolean.TRUE;
                    }
                    return null;
                });
        invoke(pref, "setOnPreferenceClickListener", proxy);
    }

    private static void toast(Context context, String text) {
        Toast.makeText(context, text, Toast.LENGTH_SHORT).show();
    }

    /** Finds a preference by key on the screen, null when absent. */
    private static Object findOnScreen(Object screen, String key) {
        Object count = invoke(screen, "getPreferenceCount");
        int n = count instanceof Integer ? (Integer) count : 0;
        for (int i = 0; i < n; i++) {
            Object pref = invoke(screen, "getPreference", i);
            if (pref != null && key.equals(invoke(pref, "getKey"))) return pref;
        }
        return null;
    }

    /**
     * Detaches a preference from wherever the key lives and returns it, null when absent.
     * The key is resolved with the fragment's recursive findPreference (these are Samsung's
     * own keys, resolved the same way for their click wiring), then the row is removed
     * from the group whose direct child list contains it.
     */
    private static Object detach(Object fragment, Object screen, String key) {
        Object pref = invoke(fragment, "findPreference", (Object) key);
        if (pref == null) {
            log("detach: " + key + " not found");
            return null;
        }
        if (removeFrom(pref, screen)) return pref;
        log("detach: " + key + " found but no group held it");
        return null;
    }

    /** Removes pref from group when the group's direct child list holds it. */
    private static boolean removeFrom(Object pref, Object group) {
        Object count = invoke(group, "getPreferenceCount");
        int n = count instanceof Integer ? (Integer) count : 0;
        for (int i = 0; i < n; i++) {
            Object child = invoke(group, "getPreference", i);
            if (child == pref) {
                Object done = invoke(group, "removePreference", pref);
                return Boolean.TRUE.equals(done) || done == null;
            }
        }
        for (int i = 0; i < n; i++) {
            Object child = invoke(group, "getPreference", i);
            if (child != null && child != pref && invoke(child, "getPreferenceCount") != null
                    && removeFrom(pref, child)) {
                return true;
            }
        }
        return false;
    }

    /** The single parameter type of a one-argument setter, found up the class hierarchy. */
    private static Class<?> setterParameterType(Class<?> type, String name) {
        while (type != null) {
            for (Method m : type.getDeclaredMethods()) {
                if (m.getName().equals(name) && m.getParameterCount() == 1
                        && m.getParameterTypes()[0].isInterface()) {
                    return m.getParameterTypes()[0];
                }
            }
            type = type.getSuperclass();
        }
        return null;
    }

    private static void log(String msg) {
        android.util.Log.i("app.mcpengu.sbx.US", msg);
    }

    private static Context contextOf(Object fragment) {
        Object required = invoke(fragment, "requireContext");
        if (required instanceof Context) return (Context) required;
        Object attached = invoke(fragment, "getContext");
        return attached instanceof Context ? (Context) attached : null;
    }

    private static Object field(Object target, String name) throws Exception {
        Class<?> type = target.getClass();
        while (type != null) {
            try {
                java.lang.reflect.Field f = type.getDeclaredField(name);
                f.setAccessible(true);
                return f.get(target);
            } catch (NoSuchFieldException e) {
                type = type.getSuperclass();
            }
        }
        throw new NoSuchFieldException(name);
    }

    private static final java.util.concurrent.ConcurrentHashMap<String, Method> METHOD_CACHE =
            new java.util.concurrent.ConcurrentHashMap<>();
    private static final Method MISSING_METHOD;
    static {
        Method m = null;
        try {
            m = SbxDetailsRows.class.getDeclaredMethod("orDash", String.class);
        } catch (Throwable ignored) {
        }
        MISSING_METHOD = m;
    }

    /** Reflective invoke that matches methods by name, arity and boxed parameter types. */
    private static Object invoke(Object target, String name, Object... args) {
        if (target == null) return null;
        Class<?> type = target.getClass();
        StringBuilder kb = new StringBuilder(type.getName()).append('#').append(name).append('/').append(args.length);
        for (Object a : args) {
            kb.append(',').append(a != null ? a.getClass().getName() : "null");
        }
        String key = kb.toString();
        Method cached = METHOD_CACHE.get(key);
        if (cached == MISSING_METHOD) return null;
        if (cached != null) {
            try {
                return cached.invoke(target, args);
            } catch (Throwable t) {
                return null;
            }
        }
        while (type != null) {
            for (Method m : type.getDeclaredMethods()) {
                if (!m.getName().equals(name) || m.getParameterCount() != args.length) continue;
                Class<?>[] params = m.getParameterTypes();
                boolean fits = true;
                for (int i = 0; i < params.length; i++) {
                    if (!accepts(params[i], args[i])) { fits = false; break; }
                }
                if (!fits) continue;
                m.setAccessible(true);
                METHOD_CACHE.putIfAbsent(key, m);
                try {
                    return m.invoke(target, args);
                } catch (Throwable t) {
                    return null;
                }
            }
            type = type.getSuperclass();
        }
        METHOD_CACHE.putIfAbsent(key, MISSING_METHOD);
        return null;
    }

    private static boolean accepts(Class<?> param, Object arg) {
        if (arg == null) return !param.isPrimitive();
        if (param.isPrimitive()) {
            param = param == boolean.class ? Boolean.class
                    : param == int.class ? Integer.class
                    : param == long.class ? Long.class
                    : param == float.class ? Float.class
                    : param == double.class ? Double.class
                    : param == short.class ? Short.class
                    : param == byte.class ? Byte.class
                    : Character.class;
        }
        return param.isInstance(arg);
    }
}
