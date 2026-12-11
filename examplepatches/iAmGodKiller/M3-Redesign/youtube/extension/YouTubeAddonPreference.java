package app.morphe.extension.youtube.patches.fullscreen;

import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.content.ContextWrapper;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.drawable.ColorDrawable;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.preference.Preference;
import android.preference.PreferenceCategory;
import android.preference.PreferenceGroup;
import android.preference.PreferenceManager;
import android.preference.PreferenceScreen;
import android.preference.SwitchPreference;
import android.util.AttributeSet;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowInsets;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toolbar;

import androidx.annotation.Nullable;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import app.morphe.extension.shared.Logger;
import app.morphe.extension.shared.ResourceType;
import app.morphe.extension.shared.ResourceUtils;
import app.morphe.extension.shared.settings.BooleanSetting;
import app.morphe.extension.shared.settings.IntegerSetting;
import app.morphe.extension.shared.settings.StringSetting;
import app.morphe.extension.shared.settings.preference.AbstractPreferenceFragment;
import app.morphe.extension.shared.settings.preference.TitledPreferenceCategory;
import app.morphe.extension.shared.theme.ThemeUtils;
import app.morphe.extension.shared.ui.CustomDialog;
import app.morphe.extension.shared.ui.Dim;

/**
 * Unified native Morphe Settings preference builder for YouTube add-on patches.
 * Automatically relocates each entry into the exact matching official Morphe YouTube
 * submenu (General, Navigation, Player, Fullscreen, Feed) and exposes toggles, sliders,
 * choice pickers, availability greying-out, and Reset actions.
 */
@SuppressWarnings({"unused", "deprecation"})
public class YouTubeAddonPreference extends Preference {

    public static final String KEY_TRANSPARENT_STATUS_BAR = "morphe_yt_transparent_status_bar_entry";
    public static final String KEY_REMOVE_TOP_BLACK_BAR = "morphe_yt_remove_top_black_bar_entry";
    public static final String KEY_SCROLL_TOOLBAR = "morphe_yt_scroll_toolbar_entry";
    public static final String KEY_LIBRARY_ICON = "morphe_yt_library_icon_entry";
    public static final String KEY_TABLET_WATCH = "morphe_yt_tablet_watch_entry";
    public static final String KEY_SLEEP_TIMER = "morphe_yt_sleep_timer_entry";
    public static final String KEY_SUBS_SEARCH = "morphe_yt_subs_search_entry";
    public static final String KEY_UNIFIED_MENUS = "morphe_yt_unified_menus_entry";

    private boolean expanded = false;

    public YouTubeAddonPreference(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
    }

    public YouTubeAddonPreference(Context context, AttributeSet attrs) {
        super(context, attrs);
    }

    public YouTubeAddonPreference(Context context) {
        super(context);
    }

    @Override
    protected void onAttachedToActivity() {
        super.onAttachedToActivity();
        if (expanded) return;
        expanded = true;

        try {
            PreferenceManager pm = getPreferenceManager();
            if (pm == null) return;
            PreferenceGroup rootGroup = resolveRootPreferenceScreen(pm);
            PreferenceGroup currentParent = resolveParentGroup(rootGroup);
            if (currentParent == null) return;

            String entryKey = getKey();
            if (entryKey == null) return;

            PreferenceGroup targetParent = resolveTargetSubmenu(rootGroup, currentParent, entryKey);
            String screenKey = entryKey + "_screen";
            Preference existing = targetParent.findPreference(screenKey);
            PreferenceScreen nestedScreen;
            if (existing instanceof PreferenceScreen existingScreen) {
                nestedScreen = existingScreen;
            } else {
                nestedScreen = buildScreenForEntry(getContext(), pm, entryKey, screenKey);
                if (nestedScreen == null) return;
                if (targetParent == currentParent) {
                    nestedScreen.setOrder(getOrder());
                }
                targetParent.addPreference(nestedScreen);
            }

            new Handler(Looper.getMainLooper()).postAtFrontOfQueue(() -> {
                try {
                    currentParent.removePreference(this);
                    if (nestedScreen.getOnPreferenceClickListener() == null) {
                        nestedScreen.setOnPreferenceClickListener(pref -> {
                            styleSubScreenDialogWithToolbar(nestedScreen);
                            return false;
                        });
                    }
                } catch (Exception ex) {
                    Logger.printException(() -> "YouTubeAddonPreference attach runnable failure", ex);
                }
            });
        } catch (Exception ex) {
            Logger.printException(() -> "YouTubeAddonPreference.onAttachedToActivity failure", ex);
        }
    }

    private static PreferenceGroup resolveTargetSubmenu(
            @Nullable PreferenceGroup root,
            PreferenceGroup fallback,
            String entryKey
    ) {
        if (root == null) return fallback;
        String[] keyHints;
        String[] titleHints;
        if (KEY_SCROLL_TOOLBAR.equals(entryKey) || KEY_LIBRARY_ICON.equals(entryKey)) {
            keyHints = new String[]{"morphe_navigation_screen", "morphe_nav_bar_screen", "navigation_screen"};
            titleHints = new String[]{"navigation", "navigation bar"};
        } else if (KEY_REMOVE_TOP_BLACK_BAR.equals(entryKey)) {
            keyHints = new String[]{"morphe_fullscreen_screen", "morphe_player_fullscreen_screen", "morphe_player_screen"};
            titleHints = new String[]{"fullscreen", "player"};
        } else if (KEY_TABLET_WATCH.equals(entryKey)
                || KEY_SLEEP_TIMER.equals(entryKey)
                || KEY_UNIFIED_MENUS.equals(entryKey)) {
            keyHints = new String[]{"morphe_player_screen", "player_screen"};
            titleHints = new String[]{"player"};
        } else if (KEY_SUBS_SEARCH.equals(entryKey)) {
            keyHints = new String[]{"morphe_feed_screen", "feed_screen", "morphe_general_screen"};
            titleHints = new String[]{"feed", "general"};
        } else {
            keyHints = new String[]{"morphe_general_screen", "general_screen"};
            titleHints = new String[]{"general"};
        }
        PreferenceGroup matched = findSubmenuByHints(root, keyHints, titleHints);
        return (matched != null) ? matched : fallback;
    }

    @Nullable
    private static PreferenceGroup findSubmenuByHints(
            PreferenceGroup group,
            String[] keyHints,
            String[] titleHints
    ) {
        for (String hint : keyHints) {
            PreferenceGroup byKey = findScreenByKeyPrefix(group, hint);
            if (byKey != null) return byKey;
        }
        for (String titleHint : titleHints) {
            PreferenceGroup byTitle = findScreenByExactTitle(group, titleHint);
            if (byTitle != null) return byTitle;
        }
        return null;
    }

    @Nullable
    private static PreferenceGroup findScreenByKeyPrefix(PreferenceGroup group, String keyPrefix) {
        for (int i = 0, n = group.getPreferenceCount(); i < n; i++) {
            Preference child = group.getPreference(i);
            if (!(child instanceof PreferenceScreen screen)) continue;
            String key = screen.getKey();
            if (key != null) {
                String kl = key.toLowerCase(Locale.US);
                if (kl.equals(keyPrefix) || kl.startsWith(keyPrefix + "_sort_by")) {
                    return screen;
                }
            }
            PreferenceGroup deeper = findScreenByKeyPrefix(screen, keyPrefix);
            if (deeper != null) return deeper;
        }
        return null;
    }

    @Nullable
    private static PreferenceGroup findScreenByExactTitle(PreferenceGroup group, String lowerTitle) {
        for (int i = 0, n = group.getPreferenceCount(); i < n; i++) {
            Preference child = group.getPreference(i);
            if (!(child instanceof PreferenceScreen screen)) continue;
            CharSequence t = screen.getTitle();
            if (t != null && t.toString().trim().toLowerCase(Locale.US).equals(lowerTitle)) {
                return screen;
            }
            PreferenceGroup deeper = findScreenByExactTitle(screen, lowerTitle);
            if (deeper != null) return deeper;
        }
        return null;
    }

    @Nullable
    private static PreferenceScreen buildScreenForEntry(
            Context context,
            PreferenceManager pm,
            String entryKey,
            String screenKey
    ) {
        if (KEY_TRANSPARENT_STATUS_BAR.equals(entryKey)) {
            return buildTransparentStatusBarScreen(context, pm, screenKey);
        }
        if (KEY_REMOVE_TOP_BLACK_BAR.equals(entryKey)) {
            return buildFullscreenBlackBarScreen(context, pm, screenKey);
        }
        if (KEY_SCROLL_TOOLBAR.equals(entryKey)) {
            return buildScrollToolbarScreen(context, pm, screenKey);
        }
        if (KEY_LIBRARY_ICON.equals(entryKey)) {
            return buildLibraryIconScreen(context, pm, screenKey);
        }
        if (KEY_TABLET_WATCH.equals(entryKey)) {
            return buildTabletWatchScreen(context, pm, screenKey);
        }
        if (KEY_SLEEP_TIMER.equals(entryKey)) {
            return buildSleepTimerScreen(context, pm, screenKey);
        }
        if (KEY_SUBS_SEARCH.equals(entryKey)) {
            return buildSubsSearchScreen(context, pm, screenKey);
        }
        if (KEY_UNIFIED_MENUS.equals(entryKey)) {
            return buildUnifiedMenusScreen(context, pm, screenKey);
        }
        return null;
    }

    // =========================================================================
    // 1. Transparent Status Bar (YouTube) (Morphe -> General)
    // =========================================================================

    private static PreferenceScreen buildTransparentStatusBarScreen(
            Context context, PreferenceManager pm, String screenKey
    ) {
        PreferenceScreen screen = pm.createPreferenceScreen(context);
        screen.setKey(screenKey);
        screen.setTitle("Transparent status bar");
        screen.setSummary("Edge-to-edge transparent status bar across Home, Subscriptions, Shorts, and Library");

        List<Preference> dependents = new ArrayList<>();
        List<Runnable> syncCallbacks = new ArrayList<>();
        Runnable refresh = () -> setGroupEnabled(dependents, YouTubeAddonSettings.TSB_ENABLED.get());

        PreferenceCategory mainCat = createCategory(context, "Transparent status bar");
        screen.addPreference(mainCat);

        addSwitch(context, mainCat, syncCallbacks,
                YouTubeAddonSettings.TSB_ENABLED,
                "Enable transparent status bar",
                "Draw feeds and backdrops cleanly behind the system status bar",
                checked -> {
                    YouTubeTransparentStatusBarHelper.refreshFromSettings();
                    refresh.run();
                },
                true);

        dependents.add(addSwitch(context, mainCat, syncCallbacks,
                YouTubeAddonSettings.TSB_TRANSPARENT_TOP_BAR,
                "Transparent top toolbar",
                "Clear the top toolbar background so feeds bleed seamlessly underneath",
                checked -> YouTubeTransparentStatusBarHelper.refreshFromSettings(),
                false));

        dependents.add(addSwitch(context, mainCat, syncCallbacks,
                YouTubeAddonSettings.TSB_TRANSPARENT_SHORTS,
                "Transparent status bar on Shorts",
                "Keep the status bar transparent while watching Shorts",
                checked -> YouTubeTransparentStatusBarHelper.refreshFromSettings(),
                false));

        dependents.add(addSwitch(context, mainCat, syncCallbacks,
                YouTubeAddonSettings.TSB_SUPPRESS_SCRIMS,
                "Remove status bar scrims",
                "Suppress status bar color scrims and overlay bands",
                checked -> YouTubeTransparentStatusBarHelper.refreshFromSettings(),
                false));

        PreferenceCategory layoutCat = createCategory(context, "Insets & spacing");
        screen.addPreference(layoutCat);

        dependents.add(addSwitch(context, layoutCat, syncCallbacks,
                YouTubeAddonSettings.TSB_SEARCH_SAFE_PADDING,
                "Fix Search bar inset spacing",
                "Keep exactly one status bar inset on the Search bar so it never overlaps the clock or double-gaps",
                checked -> YouTubeTransparentStatusBarHelper.refreshFromSettings(),
                false));

        dependents.add(addSliderPreference(context, layoutCat, syncCallbacks,
                YouTubeAddonSettings.TSB_EXTRA_TOP_PADDING_DP,
                "Extra top bar padding",
                0, 24, "dp",
                YouTubeTransparentStatusBarHelper::refreshFromSettings));

        PreferenceCategory resetCat = createCategory(context, "Reset");
        screen.addPreference(resetCat);
        addResetPreference(context, resetCat, "Reset transparent status bar settings",
                "Restore transparent status bar defaults", () -> {
                    YouTubeAddonSettings.TSB_ENABLED.save(YouTubeAddonSettings.TSB_ENABLED.defaultValue);
                    YouTubeAddonSettings.TSB_TRANSPARENT_TOP_BAR.save(YouTubeAddonSettings.TSB_TRANSPARENT_TOP_BAR.defaultValue);
                    YouTubeAddonSettings.TSB_TRANSPARENT_SHORTS.save(YouTubeAddonSettings.TSB_TRANSPARENT_SHORTS.defaultValue);
                    YouTubeAddonSettings.TSB_SUPPRESS_SCRIMS.save(YouTubeAddonSettings.TSB_SUPPRESS_SCRIMS.defaultValue);
                    YouTubeAddonSettings.TSB_SEARCH_SAFE_PADDING.save(YouTubeAddonSettings.TSB_SEARCH_SAFE_PADDING.defaultValue);
                    YouTubeAddonSettings.TSB_EXTRA_TOP_PADDING_DP.save(YouTubeAddonSettings.TSB_EXTRA_TOP_PADDING_DP.defaultValue);
                    YouTubeTransparentStatusBarHelper.refreshFromSettings();
                    for (Runnable r : syncCallbacks) r.run();
                    refresh.run();
                });

        refresh.run();
        return screen;
    }

    // =========================================================================
    // 2. Remove Top Black Bar (Morphe -> Fullscreen)
    // =========================================================================

    private static PreferenceScreen buildFullscreenBlackBarScreen(
            Context context, PreferenceManager pm, String screenKey
    ) {
        PreferenceScreen screen = pm.createPreferenceScreen(context);
        screen.setKey(screenKey);
        screen.setTitle("Remove top black bar");
        screen.setSummary("Extend portrait fullscreen video into the status bar and camera cutout");

        List<Preference> dependents = new ArrayList<>();
        List<Runnable> syncCallbacks = new ArrayList<>();
        Runnable refresh = () -> setGroupEnabled(dependents, YouTubeAddonSettings.FULLSCREEN_BLACK_BAR_ENABLED.get());

        PreferenceCategory mainCat = createCategory(context, "Fullscreen display cutout");
        screen.addPreference(mainCat);

        addSwitch(context, mainCat, syncCallbacks,
                YouTubeAddonSettings.FULLSCREEN_BLACK_BAR_ENABLED,
                "Remove top black bar in fullscreen",
                "Eliminate the black status bar band above fullscreen videos",
                checked -> {
                    YouTubeFullscreenFilter.refreshFromSettings();
                    refresh.run();
                },
                false);

        dependents.add(addSwitch(context, mainCat, syncCallbacks,
                YouTubeAddonSettings.FULLSCREEN_PORTRAIT_ONLY,
                "Portrait fullscreen only",
                "Apply only in portrait fullscreen and leave landscape fullscreen untouched",
                checked -> YouTubeFullscreenFilter.refreshFromSettings(),
                false));

        dependents.add(addSwitch(context, mainCat, syncCallbacks,
                YouTubeAddonSettings.FULLSCREEN_COLLAPSE_SCRIM,
                "Hide status bar background scrim",
                "Prevent YouTube's status bar background view from drawing over fullscreen video",
                checked -> YouTubeFullscreenFilter.refreshFromSettings(),
                false));

        dependents.add(addChoicePreference(context, mainCat, syncCallbacks,
                YouTubeAddonSettings.FULLSCREEN_CUTOUT_MODE,
                "Display cutout mode",
                new String[]{"ALWAYS", "SHORT_EDGES"},
                new String[]{"Always extend into cutout (Recommended)", "Short edges only"},
                YouTubeFullscreenFilter::refreshFromSettings));

        PreferenceCategory resetCat = createCategory(context, "Reset");
        screen.addPreference(resetCat);
        addResetPreference(context, resetCat, "Reset fullscreen cutout settings",
                "Restore fullscreen black bar settings to defaults", () -> {
                    YouTubeAddonSettings.FULLSCREEN_BLACK_BAR_ENABLED.save(
                            YouTubeAddonSettings.FULLSCREEN_BLACK_BAR_ENABLED.defaultValue);
                    YouTubeAddonSettings.FULLSCREEN_PORTRAIT_ONLY.save(
                            YouTubeAddonSettings.FULLSCREEN_PORTRAIT_ONLY.defaultValue);
                    YouTubeAddonSettings.FULLSCREEN_COLLAPSE_SCRIM.save(
                            YouTubeAddonSettings.FULLSCREEN_COLLAPSE_SCRIM.defaultValue);
                    YouTubeAddonSettings.FULLSCREEN_CUTOUT_MODE.save(
                            YouTubeAddonSettings.FULLSCREEN_CUTOUT_MODE.defaultValue);
                    YouTubeFullscreenFilter.refreshFromSettings();
                    for (Runnable r : syncCallbacks) r.run();
                    refresh.run();
                });

        refresh.run();
        return screen;
    }

    // =========================================================================
    // 3. Scroll Away Home Toolbar (Morphe -> Navigation)
    // =========================================================================

    private static PreferenceScreen buildScrollToolbarScreen(
            Context context, PreferenceManager pm, String screenKey
    ) {
        PreferenceScreen screen = pm.createPreferenceScreen(context);
        screen.setKey(screenKey);
        screen.setTitle("Scroll away home toolbar");
        screen.setSummary("Let YouTube's top toolbar scroll away smoothly with feeds");

        List<Preference> dependents = new ArrayList<>();
        List<Runnable> syncCallbacks = new ArrayList<>();
        Runnable refresh = () -> setGroupEnabled(dependents, YouTubeAddonSettings.SCROLL_TOOLBAR_ENABLED.get());

        PreferenceCategory mainCat = createCategory(context, "Toolbar scroll behavior");
        screen.addPreference(mainCat);

        addSwitch(context, mainCat, syncCallbacks,
                YouTubeAddonSettings.SCROLL_TOOLBAR_ENABLED,
                "Enable scroll away toolbar",
                "Scroll YouTube's top toolbar off-screen smoothly with the feed",
                checked -> {
                    YouTubeScrollToolbarHelper.refreshFromSettings();
                    refresh.run();
                },
                false);

        dependents.add(addChoicePreference(context, mainCat, syncCallbacks,
                YouTubeAddonSettings.SCROLL_TOOLBAR_MODE,
                "Reappear behavior",
                new String[]{"SCROLL_ONLY", "ENTER_ALWAYS", "ENTER_ALWAYS_SNAP"},
                new String[]{
                        "Scroll away cleanly (returns at top of page)",
                        "Reappear immediately when scrolling up",
                        "Reappear on scroll up & snap cleanly"
                },
                YouTubeScrollToolbarHelper::refreshFromSettings));

        dependents.add(addSwitch(context, mainCat, syncCallbacks,
                YouTubeAddonSettings.SCROLL_CHIP_BAR,
                "Scroll filter chip bar too",
                "Scroll the category chip bar (All, Music, Gaming...) together with the toolbar",
                checked -> YouTubeScrollToolbarHelper.refreshFromSettings(),
                false));

        dependents.add(addSwitch(context, mainCat, syncCallbacks,
                YouTubeAddonSettings.SCROLL_SUBPAGES,
                "Apply on Subscriptions, Library & Channels",
                "Use the same scroll-away behavior across all browse pages, not just Home",
                checked -> YouTubeScrollToolbarHelper.refreshFromSettings(),
                false));

        dependents.add(addSwitch(context, mainCat, syncCallbacks,
                YouTubeAddonSettings.SCROLL_PAUSE_IN_SEARCH,
                "Keep toolbar pinned in Search",
                "Never scroll the Search bar away while typing or viewing Search suggestions",
                checked -> YouTubeScrollToolbarHelper.refreshFromSettings(),
                false));

        PreferenceCategory resetCat = createCategory(context, "Reset");
        screen.addPreference(resetCat);
        addResetPreference(context, resetCat, "Reset scroll toolbar settings",
                "Restore scroll away toolbar defaults", () -> {
                    YouTubeAddonSettings.SCROLL_TOOLBAR_ENABLED.save(
                            YouTubeAddonSettings.SCROLL_TOOLBAR_ENABLED.defaultValue);
                    YouTubeAddonSettings.SCROLL_TOOLBAR_MODE.save(
                            YouTubeAddonSettings.SCROLL_TOOLBAR_MODE.defaultValue);
                    YouTubeAddonSettings.SCROLL_CHIP_BAR.save(
                            YouTubeAddonSettings.SCROLL_CHIP_BAR.defaultValue);
                    YouTubeAddonSettings.SCROLL_SUBPAGES.save(
                            YouTubeAddonSettings.SCROLL_SUBPAGES.defaultValue);
                    YouTubeAddonSettings.SCROLL_PAUSE_IN_SEARCH.save(
                            YouTubeAddonSettings.SCROLL_PAUSE_IN_SEARCH.defaultValue);
                    YouTubeScrollToolbarHelper.refreshFromSettings();
                    for (Runnable r : syncCallbacks) r.run();
                    refresh.run();
                });

        refresh.run();
        return screen;
    }

    // =========================================================================
    // 4. Swap Profile Photo With Library Icon (Morphe -> Navigation)
    // =========================================================================

    private static PreferenceScreen buildLibraryIconScreen(
            Context context, PreferenceManager pm, String screenKey
    ) {
        PreferenceScreen screen = pm.createPreferenceScreen(context);
        screen.setKey(screenKey);
        screen.setTitle("Library tab icon");
        screen.setSummary("Replace the You tab profile photo with a clean adaptive vector icon");

        List<Preference> dependents = new ArrayList<>();
        List<Runnable> syncCallbacks = new ArrayList<>();
        Runnable refresh = () -> setGroupEnabled(dependents, YouTubeAddonSettings.LIBRARY_ICON_ENABLED.get());

        PreferenceCategory mainCat = createCategory(context, "You / Library tab icon");
        screen.addPreference(mainCat);

        addSwitch(context, mainCat, syncCallbacks,
                YouTubeAddonSettings.LIBRARY_ICON_ENABLED,
                "Swap profile photo with vector icon",
                "Replace the circular profile photo on the You tab with an outlined/filled vector icon",
                checked -> {
                    YouTubeLibraryIconHelper.refreshFromSettings();
                    refresh.run();
                },
                false);

        dependents.add(addChoicePreference(context, mainCat, syncCallbacks,
                YouTubeAddonSettings.LIBRARY_ICON_STYLE,
                "Icon style",
                new String[]{"PERSON", "LIBRARY", "FOLDER"},
                new String[]{"Person silhouette", "Video Library stack", "Library folder"},
                YouTubeLibraryIconHelper::refreshFromSettings));

        dependents.add(addSwitch(context, mainCat, syncCallbacks,
                YouTubeAddonSettings.LIBRARY_ICON_MATCH_SIZE,
                "Match sibling tab icon size",
                "Automatically scale the icon to match Home, Shorts, and Subscriptions tabs",
                checked -> YouTubeLibraryIconHelper.refreshFromSettings(),
                false));

        dependents.add(addSwitch(context, mainCat, syncCallbacks,
                YouTubeAddonSettings.LIBRARY_ICON_HIDE_RING,
                "Hide profile avatar border ring",
                "Remove YouTube's circular avatar ring around the replaced icon",
                checked -> YouTubeLibraryIconHelper.refreshFromSettings(),
                false));

        PreferenceCategory resetCat = createCategory(context, "Reset");
        screen.addPreference(resetCat);
        addResetPreference(context, resetCat, "Reset Library icon settings",
                "Restore Library tab icon defaults", () -> {
                    YouTubeAddonSettings.LIBRARY_ICON_ENABLED.save(
                            YouTubeAddonSettings.LIBRARY_ICON_ENABLED.defaultValue);
                    YouTubeAddonSettings.LIBRARY_ICON_STYLE.save(
                            YouTubeAddonSettings.LIBRARY_ICON_STYLE.defaultValue);
                    YouTubeAddonSettings.LIBRARY_ICON_MATCH_SIZE.save(
                            YouTubeAddonSettings.LIBRARY_ICON_MATCH_SIZE.defaultValue);
                    YouTubeAddonSettings.LIBRARY_ICON_HIDE_RING.save(
                            YouTubeAddonSettings.LIBRARY_ICON_HIDE_RING.defaultValue);
                    YouTubeLibraryIconHelper.refreshFromSettings();
                    for (Runnable r : syncCallbacks) r.run();
                    refresh.run();
                });

        refresh.run();
        return screen;
    }

    // =========================================================================
    // 5. Tablet Landscape Watch Layout (Morphe -> Player)
    // =========================================================================

    private static PreferenceScreen buildTabletWatchScreen(
            Context context, PreferenceManager pm, String screenKey
    ) {
        PreferenceScreen screen = pm.createPreferenceScreen(context);
        screen.setKey(screenKey);
        screen.setTitle("Tablet landscape watch layout");
        screen.setSummary("Dock Comments seamlessly below video info in tablet landscape watch view");

        List<Preference> dependents = new ArrayList<>();
        List<Runnable> syncCallbacks = new ArrayList<>();
        Runnable refresh = () -> setGroupEnabled(dependents, YouTubeAddonSettings.TABLET_WATCH_ENABLED.get());

        PreferenceCategory mainCat = createCategory(context, "Tablet landscape watch layout");
        screen.addPreference(mainCat);

        addSwitch(context, mainCat, syncCallbacks,
                YouTubeAddonSettings.TABLET_WATCH_ENABLED,
                "Enable tablet watch comments dock",
                "Show video info and Comments together beneath the player while keeping suggestions on the right",
                checked -> {
                    YouTubeTabletWatchLayout.refreshFromSettings();
                    refresh.run();
                },
                false);

        dependents.add(addSwitch(context, mainCat, syncCallbacks,
                YouTubeAddonSettings.TABLET_WATCH_AUTO_OPEN_COMMENTS,
                "Auto-open & dock Comments",
                "Automatically load and dock the Comments thread when a video starts",
                checked -> YouTubeTabletWatchLayout.refreshFromSettings(),
                false));

        dependents.add(addSwitch(context, mainCat, syncCallbacks,
                YouTubeAddonSettings.TABLET_WATCH_UNIFIED_SCROLL,
                "Unified info + comments scrolling",
                "Scroll title, channel, action chips, and Comments together as one column",
                checked -> YouTubeTabletWatchLayout.refreshFromSettings(),
                false));

        PreferenceCategory controlsCat = createCategory(context, "Toolbar & panel polish");
        screen.addPreference(controlsCat);

        dependents.add(addSwitch(context, controlsCat, syncCallbacks,
                YouTubeAddonSettings.TABLET_WATCH_SHOW_COMMENT_PILL,
                "Show Comment pill button",
                "Add a Comment pill button to the action row to quickly focus or reopen Comments",
                checked -> YouTubeTabletWatchLayout.refreshFromSettings(),
                false));

        dependents.add(addSwitch(context, controlsCat, syncCallbacks,
                YouTubeAddonSettings.TABLET_WATCH_HIDE_COMMENTS_HEADER,
                "Hide duplicate Comments title bar",
                "Remove the redundant Comments panel header when docked below the video",
                checked -> YouTubeTabletWatchLayout.refreshFromSettings(),
                false));

        dependents.add(addSwitch(context, controlsCat, syncCallbacks,
                YouTubeAddonSettings.TABLET_WATCH_COLLAPSE_COMPOSER,
                "Keep inline composer compact",
                "Collapse the inline add-comment bar until you tap it",
                checked -> YouTubeTabletWatchLayout.refreshFromSettings(),
                false));

        PreferenceCategory resetCat = createCategory(context, "Reset");
        screen.addPreference(resetCat);
        addResetPreference(context, resetCat, "Reset tablet watch layout settings",
                "Restore tablet landscape watch layout defaults", () -> {
                    YouTubeAddonSettings.TABLET_WATCH_ENABLED.save(
                            YouTubeAddonSettings.TABLET_WATCH_ENABLED.defaultValue);
                    YouTubeAddonSettings.TABLET_WATCH_AUTO_OPEN_COMMENTS.save(
                            YouTubeAddonSettings.TABLET_WATCH_AUTO_OPEN_COMMENTS.defaultValue);
                    YouTubeAddonSettings.TABLET_WATCH_SHOW_COMMENT_PILL.save(
                            YouTubeAddonSettings.TABLET_WATCH_SHOW_COMMENT_PILL.defaultValue);
                    YouTubeAddonSettings.TABLET_WATCH_HIDE_COMMENTS_HEADER.save(
                            YouTubeAddonSettings.TABLET_WATCH_HIDE_COMMENTS_HEADER.defaultValue);
                    YouTubeAddonSettings.TABLET_WATCH_COLLAPSE_COMPOSER.save(
                            YouTubeAddonSettings.TABLET_WATCH_COLLAPSE_COMPOSER.defaultValue);
                    YouTubeAddonSettings.TABLET_WATCH_UNIFIED_SCROLL.save(
                            YouTubeAddonSettings.TABLET_WATCH_UNIFIED_SCROLL.defaultValue);
                    YouTubeTabletWatchLayout.refreshFromSettings();
                    for (Runnable r : syncCallbacks) r.run();
                    refresh.run();
                });

        refresh.run();
        return screen;
    }

    // =========================================================================
    // 6. Sleep Timer Player Button (Morphe -> Player)
    // =========================================================================

    private static PreferenceScreen buildSleepTimerScreen(
            Context context, PreferenceManager pm, String screenKey
    ) {
        PreferenceScreen screen = pm.createPreferenceScreen(context);
        screen.setKey(screenKey);
        screen.setTitle("Sleep timer player button");
        screen.setSummary("Add a direct Sleep timer shortcut button to the video player overlay");

        List<Preference> dependents = new ArrayList<>();
        List<Runnable> syncCallbacks = new ArrayList<>();
        Runnable refresh = () -> setGroupEnabled(dependents, YouTubeAddonSettings.SLEEP_TIMER_ENABLED.get());

        PreferenceCategory mainCat = createCategory(context, "Sleep timer button");
        screen.addPreference(mainCat);

        addSwitch(context, mainCat, syncCallbacks,
                YouTubeAddonSettings.SLEEP_TIMER_ENABLED,
                "Show Sleep timer button",
                "Add a moon-and-clock shortcut button in the player top controls bar",
                checked -> {
                    YouTubeSleepTimerHelper.refreshFromSettings();
                    refresh.run();
                },
                false);

        dependents.add(addSwitch(context, mainCat, syncCallbacks,
                YouTubeAddonSettings.SLEEP_TIMER_SHOW_FULLSCREEN,
                "Show in fullscreen player",
                "Display the Sleep timer button while watching in fullscreen",
                checked -> YouTubeSleepTimerHelper.refreshFromSettings(),
                false));

        dependents.add(addSwitch(context, mainCat, syncCallbacks,
                YouTubeAddonSettings.SLEEP_TIMER_SHOW_INLINE,
                "Show in portrait player",
                "Display the Sleep timer button in the portrait / inline player overlay",
                checked -> YouTubeSleepTimerHelper.refreshFromSettings(),
                false));

        dependents.add(addSwitch(context, mainCat, syncCallbacks,
                YouTubeAddonSettings.SLEEP_TIMER_HAPTIC,
                "Haptic feedback",
                "Trigger haptic feedback when tapping or long-pressing the Sleep timer button",
                null,
                false));

        PreferenceCategory resetCat = createCategory(context, "Reset");
        screen.addPreference(resetCat);
        addResetPreference(context, resetCat, "Reset Sleep timer settings",
                "Restore Sleep timer button defaults", () -> {
                    YouTubeAddonSettings.SLEEP_TIMER_ENABLED.save(
                            YouTubeAddonSettings.SLEEP_TIMER_ENABLED.defaultValue);
                    YouTubeAddonSettings.SLEEP_TIMER_SHOW_FULLSCREEN.save(
                            YouTubeAddonSettings.SLEEP_TIMER_SHOW_FULLSCREEN.defaultValue);
                    YouTubeAddonSettings.SLEEP_TIMER_SHOW_INLINE.save(
                            YouTubeAddonSettings.SLEEP_TIMER_SHOW_INLINE.defaultValue);
                    YouTubeAddonSettings.SLEEP_TIMER_HAPTIC.save(
                            YouTubeAddonSettings.SLEEP_TIMER_HAPTIC.defaultValue);
                    YouTubeSleepTimerHelper.refreshFromSettings();
                    for (Runnable r : syncCallbacks) r.run();
                    refresh.run();
                });

        refresh.run();
        return screen;
    }

    // =========================================================================
    // 7. Subscriptions Tab Search (Morphe -> Feed)
    // =========================================================================

    private static PreferenceScreen buildSubsSearchScreen(
            Context context, PreferenceManager pm, String screenKey
    ) {
        PreferenceScreen screen = pm.createPreferenceScreen(context);
        screen.setKey(screenKey);
        screen.setTitle("Subscriptions tab search");
        screen.setSummary("Search videos and channels strictly within your Subscriptions feed");

        List<Preference> dependents = new ArrayList<>();
        List<Runnable> syncCallbacks = new ArrayList<>();
        Runnable refresh = () -> setGroupEnabled(dependents, YouTubeAddonSettings.SUBS_SEARCH_ENABLED.get());

        PreferenceCategory mainCat = createCategory(context, "Subscriptions search");
        screen.addPreference(mainCat);

        addSwitch(context, mainCat, syncCallbacks,
                YouTubeAddonSettings.SUBS_SEARCH_ENABLED,
                "Enable Subscriptions tab search",
                "Open scoped Subscriptions search when tapping the search icon on the Subscriptions tab",
                checked -> {
                    YouTubeSubscriptionsSearchHelper.refreshFromSettings();
                    refresh.run();
                },
                false);

        dependents.add(addChoicePreference(context, mainCat, syncCallbacks,
                YouTubeAddonSettings.SUBS_SEARCH_DEFAULT_MODE,
                "Default results filter",
                new String[]{"VIDEOS", "CHANNELS"},
                new String[]{"Videos first", "Channels first"},
                YouTubeSubscriptionsSearchHelper::refreshFromSettings));

        dependents.add(addSwitch(context, mainCat, syncCallbacks,
                YouTubeAddonSettings.SUBS_SEARCH_INCLUDE_SHORTS,
                "Include Shorts in results",
                "Show Shorts uploaded by subscribed channels in Subscriptions search results",
                checked -> YouTubeSubscriptionsSearchHelper.refreshFromSettings(),
                false));

        dependents.add(addSliderPreference(context, mainCat, syncCallbacks,
                YouTubeAddonSettings.SUBS_SEARCH_MAX_PAGES,
                "Max feed pages to index",
                2, 15, " pages",
                YouTubeSubscriptionsSearchRequest::clearSessionCache));

        PreferenceCategory resetCat = createCategory(context, "Reset");
        screen.addPreference(resetCat);
        addResetPreference(context, resetCat, "Reset Subscriptions search settings",
                "Restore Subscriptions search defaults", () -> {
                    YouTubeAddonSettings.SUBS_SEARCH_ENABLED.save(
                            YouTubeAddonSettings.SUBS_SEARCH_ENABLED.defaultValue);
                    YouTubeAddonSettings.SUBS_SEARCH_DEFAULT_MODE.save(
                            YouTubeAddonSettings.SUBS_SEARCH_DEFAULT_MODE.defaultValue);
                    YouTubeAddonSettings.SUBS_SEARCH_INCLUDE_SHORTS.save(
                            YouTubeAddonSettings.SUBS_SEARCH_INCLUDE_SHORTS.defaultValue);
                    YouTubeAddonSettings.SUBS_SEARCH_MAX_PAGES.save(
                            YouTubeAddonSettings.SUBS_SEARCH_MAX_PAGES.defaultValue);
                    YouTubeSubscriptionsSearchRequest.clearSessionCache();
                    YouTubeSubscriptionsSearchHelper.refreshFromSettings();
                    for (Runnable r : syncCallbacks) r.run();
                    refresh.run();
                });

        refresh.run();
        return screen;
    }

    // =========================================================================
    // 8. Unified Menus (Morphe -> Player)
    // =========================================================================

    private static PreferenceScreen buildUnifiedMenusScreen(
            Context context, PreferenceManager pm, String screenKey
    ) {
        PreferenceScreen screen = pm.createPreferenceScreen(context);
        screen.setKey(screenKey);
        screen.setTitle("Unified menus");
        screen.setSummary("Add player settings and More options directly into YouTube's existing three-dot menu");

        List<Preference> dependents = new ArrayList<>();
        List<Runnable> syncCallbacks = new ArrayList<>();
        Runnable refresh = () -> setGroupEnabled(dependents, YouTubeAddonSettings.UNIFIED_MENUS_ENABLED.get());

        PreferenceCategory mainCat = createCategory(context, "Unified watch menu");
        screen.addPreference(mainCat);

        addSwitch(context, mainCat, syncCallbacks,
                YouTubeAddonSettings.UNIFIED_MENUS_ENABLED,
                "Enable Unified menus",
                "Append player settings and More options directly inside the preexisting three-dot menu",
                checked -> {
                    YouTubeUnifiedMenusHelper.refreshFromSettings();
                    refresh.run();
                },
                false);

        dependents.add(addSwitch(context, mainCat, syncCallbacks,
                YouTubeAddonSettings.UNIFIED_MENUS_INCLUDE_PLAYER,
                "Include player settings",
                "Append Quality, Playback speed, Captions, Lock screen, and Morphe queue to the three-dot menu",
                checked -> YouTubeUnifiedMenusHelper.refreshFromSettings(),
                false));

        dependents.add(addSwitch(context, mainCat, syncCallbacks,
                YouTubeAddonSettings.UNIFIED_MENUS_FLATTEN_MORE,
                "Flatten 'More' submenu",
                "Append Loop video, Ambient mode, Stable volume, and Sleep timer directly instead of behind More",
                checked -> YouTubeUnifiedMenusHelper.refreshFromSettings(),
                false));

        dependents.add(addChoicePreference(context, mainCat, syncCallbacks,
                YouTubeAddonSettings.UNIFIED_MENUS_SECTION_ORDER,
                "Placement in three-dot menu",
                new String[]{"ACTIONS_FIRST", "PLAYER_FIRST"},
                new String[]{"Below existing items (Save, Report, then Player settings)", "Above existing items (Player settings, then Save, Report)"},
                YouTubeUnifiedMenusHelper::refreshFromSettings));

        PreferenceCategory gearCat = createCategory(context, "Player settings gear");
        screen.addPreference(gearCat);

        dependents.add(addSwitch(context, gearCat, syncCallbacks,
                YouTubeAddonSettings.UNIFIED_MENUS_UNIFY_PLAYER_GEAR,
                "Also unify player settings gear",
                "Open the flattened unified menu when tapping the gear icon inside the video player",
                checked -> YouTubeUnifiedMenusHelper.refreshFromSettings(),
                false));

        dependents.add(addSwitch(context, gearCat, syncCallbacks,
                YouTubeAddonSettings.UNIFIED_MENUS_HIDE_PLAYER_GEAR,
                "Hide player gear in portrait",
                "Hide the duplicate settings gear on the portrait player overlay (kept visible in landscape fullscreen)",
                checked -> YouTubeUnifiedMenusHelper.refreshFromSettings(),
                false));

        PreferenceCategory resetCat = createCategory(context, "Reset");
        screen.addPreference(resetCat);
        addResetPreference(context, resetCat, "Reset Unified menus settings",
                "Restore Unified menus defaults", () -> {
                    YouTubeAddonSettings.UNIFIED_MENUS_ENABLED.save(
                            YouTubeAddonSettings.UNIFIED_MENUS_ENABLED.defaultValue);
                    YouTubeAddonSettings.UNIFIED_MENUS_INCLUDE_PLAYER.save(
                            YouTubeAddonSettings.UNIFIED_MENUS_INCLUDE_PLAYER.defaultValue);
                    YouTubeAddonSettings.UNIFIED_MENUS_FLATTEN_MORE.save(
                            YouTubeAddonSettings.UNIFIED_MENUS_FLATTEN_MORE.defaultValue);
                    YouTubeAddonSettings.UNIFIED_MENUS_UNIFY_PLAYER_GEAR.save(
                            YouTubeAddonSettings.UNIFIED_MENUS_UNIFY_PLAYER_GEAR.defaultValue);
                    YouTubeAddonSettings.UNIFIED_MENUS_HIDE_PLAYER_GEAR.save(
                            YouTubeAddonSettings.UNIFIED_MENUS_HIDE_PLAYER_GEAR.defaultValue);
                    YouTubeAddonSettings.UNIFIED_MENUS_SECTION_ORDER.save(
                            YouTubeAddonSettings.UNIFIED_MENUS_SECTION_ORDER.defaultValue);
                    YouTubeUnifiedMenusHelper.refreshFromSettings();
                    for (Runnable r : syncCallbacks) r.run();
                    refresh.run();
                });

        refresh.run();
        return screen;
    }

    // =========================================================================
    // Shared Native Morphe Preference Builders
    // =========================================================================

    private static void setGroupEnabled(List<Preference> prefs, boolean enabled) {
        for (Preference p : prefs) {
            p.setEnabled(enabled);
        }
    }

    private static PreferenceCategory createCategory(Context context, String title) {
        PreferenceCategory cat = new TitledPreferenceCategory(context);
        cat.setTitle(title);
        return cat;
    }

    private interface BooleanCallback {
        void onChanged(boolean value);
    }

    private static SwitchPreference addSwitch(
            Context context,
            PreferenceGroup parent,
            List<Runnable> syncCallbacks,
            BooleanSetting setting,
            String title,
            String summary,
            @Nullable BooleanCallback onChanged,
            boolean promptRestart
    ) {
        SwitchPreference sp = new SwitchPreference(context);
        sp.setKey(setting.key);
        sp.setPersistent(false);
        sp.setTitle(title);
        sp.setSummary(summary);
        sp.setChecked(setting.get());
        sp.setOnPreferenceChangeListener((pref, newValue) -> {
            boolean checked = Boolean.TRUE.equals(newValue);
            setting.save(checked);
            if (onChanged != null) onChanged.onChanged(checked);
            if (promptRestart) {
                promptRestartDialog(context);
            }
            return true;
        });
        parent.addPreference(sp);
        syncCallbacks.add(() -> sp.setChecked(setting.get()));
        return sp;
    }

    private static Preference addSliderPreference(
            Context context,
            PreferenceGroup parent,
            List<Runnable> syncCallbacks,
            IntegerSetting setting,
            String title,
            int minVal,
            int maxVal,
            String unit,
            @Nullable Runnable onApplied
    ) {
        Preference pref = new Preference(context);
        pref.setKey(setting.key);
        pref.setPersistent(false);
        pref.setTitle(title);

        Runnable syncSummary = () -> {
            int cur = Math.max(minVal, Math.min(maxVal, setting.get()));
            pref.setSummary(cur + unit + "  (default: " + setting.defaultValue + unit + ")");
        };
        syncSummary.run();
        syncCallbacks.add(syncSummary);

        pref.setOnPreferenceClickListener(p -> {
            int currentVal = Math.max(minVal, Math.min(maxVal, setting.get()));
            int[] pendingVal = {currentVal};

            LinearLayout container = new LinearLayout(context);
            container.setOrientation(LinearLayout.VERTICAL);
            container.setPadding(Dim.dp8, Dim.dp8, Dim.dp8, Dim.dp4);

            TextView valueTv = new TextView(context);
            valueTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16f);
            valueTv.setTextColor(ThemeUtils.getAppForegroundColor());
            valueTv.setGravity(Gravity.CENTER_HORIZONTAL);
            valueTv.setText(currentVal + unit);
            container.addView(valueTv);

            SeekBar seekBar = new SeekBar(context);
            seekBar.setMax(maxVal - minVal);
            seekBar.setProgress(currentVal - minVal);
            LinearLayout.LayoutParams sbLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
            );
            sbLp.topMargin = Dim.dp10;
            seekBar.setLayoutParams(sbLp);
            seekBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
                @Override
                public void onProgressChanged(SeekBar sb, int progress, boolean fromUser) {
                    pendingVal[0] = minVal + progress;
                    valueTv.setText(pendingVal[0] + unit);
                }

                @Override public void onStartTrackingTouch(SeekBar sb) {}
                @Override public void onStopTrackingTouch(SeekBar sb) {}
            });
            container.addView(seekBar);

            new CustomDialog.Builder(context)
                    .setTitle(title)
                    .addContent(container)
                    .setOkButton(() -> {
                        setting.save(pendingVal[0]);
                        syncSummary.run();
                        if (onApplied != null) onApplied.run();
                    })
                    .setCancelButton()
                    .setNeutralButton("Reset", () -> {
                        int def = Math.max(minVal, Math.min(maxVal, setting.defaultValue));
                        pendingVal[0] = def;
                        seekBar.setProgress(def - minVal);
                        valueTv.setText(def + unit);
                    })
                    .keepOpenOnNeutralClick()
                    .show();
            return true;
        });
        parent.addPreference(pref);
        return pref;
    }

    private static Preference addChoicePreference(
            Context context,
            PreferenceGroup parent,
            List<Runnable> syncCallbacks,
            StringSetting setting,
            String title,
            String[] values,
            String[] labels,
            @Nullable Runnable onApplied
    ) {
        Preference pref = new Preference(context);
        pref.setKey(setting.key);
        pref.setPersistent(false);
        pref.setTitle(title);

        Runnable syncSummary = () -> {
            String cur = setting.get();
            String label = labels[0];
            for (int i = 0; i < values.length; i++) {
                if (values[i].equals(cur)) {
                    label = labels[i];
                    break;
                }
            }
            pref.setSummary(label);
        };
        syncSummary.run();
        syncCallbacks.add(syncSummary);

        pref.setOnPreferenceClickListener(p -> {
            String current = setting.get();
            int selectedIdx = 0;
            for (int i = 0; i < values.length; i++) {
                if (values[i].equals(current)) {
                    selectedIdx = i;
                    break;
                }
            }
            int[] pendingIdx = {selectedIdx};
            int fg = ThemeUtils.getAppForegroundColor();

            RadioGroup group = new RadioGroup(context);
            group.setOrientation(RadioGroup.VERTICAL);
            group.setPadding(Dim.dp4, Dim.dp4, Dim.dp4, Dim.dp4);
            RadioButton[] buttons = new RadioButton[values.length];
            for (int i = 0; i < values.length; i++) {
                RadioButton rb = new RadioButton(context);
                rb.setId(View.generateViewId());
                rb.setText(labels[i]);
                rb.setTextColor(fg);
                rb.setButtonTintList(ColorStateList.valueOf(fg));
                rb.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15f);
                rb.setPadding(Dim.dp8, Dim.dp8, Dim.dp8, Dim.dp8);
                int idx = i;
                rb.setOnCheckedChangeListener((btn, isChecked) -> {
                    if (isChecked) pendingIdx[0] = idx;
                });
                group.addView(rb);
                buttons[i] = rb;
            }
            buttons[selectedIdx].setChecked(true);

            new CustomDialog.Builder(context)
                    .setTitle(title)
                    .addContent(group)
                    .setOkButton(() -> {
                        setting.save(values[pendingIdx[0]]);
                        syncSummary.run();
                        if (onApplied != null) onApplied.run();
                    })
                    .setCancelButton()
                    .show();
            return true;
        });
        parent.addPreference(pref);
        return pref;
    }

    private static void addResetPreference(
            Context context,
            PreferenceGroup parent,
            String title,
            String summary,
            Runnable onConfirm
    ) {
        Preference resetPref = new Preference(context);
        resetPref.setPersistent(false);
        resetPref.setTitle(title);
        resetPref.setSummary(summary);
        resetPref.setOnPreferenceClickListener(p -> {
            new CustomDialog.Builder(context)
                    .setTitle(title)
                    .setMessage("Restore these settings back to their default values?")
                    .setOkButton(onConfirm)
                    .setCancelButton()
                    .show();
            return true;
        });
        parent.addPreference(resetPref);
    }

    private static void promptRestartDialog(Context context) {
        try {
            if (AbstractPreferenceFragment.instance.get() != null) {
                AbstractPreferenceFragment.setRestartNeeded();
                return;
            }
        } catch (RuntimeException ex) {
            Logger.printDebug(() -> "Deferred restart request fallback: " + ex.getMessage());
        }
        try {
            new CustomDialog.Builder(context)
                    .setTitle("Restart required")
                    .setMessage("Restart YouTube for this change to take full effect.")
                    .setOkButton("Restart", () -> restartApp(context))
                    .setCancelButton()
                    .show();
        } catch (RuntimeException ex) {
            Logger.printException(() -> "promptRestartDialog failure", ex);
        }
    }

    private static void restartApp(Context context) {
        try {
            Intent intent = context.getPackageManager()
                    .getLaunchIntentForPackage(context.getPackageName());
            if (intent != null && intent.getComponent() != null) {
                Intent restartIntent = Intent.makeRestartActivityTask(intent.getComponent());
                context.startActivity(restartIntent);
                Runtime.getRuntime().exit(0);
            }
        } catch (RuntimeException ex) {
            Logger.printException(() -> "restartApp failure", ex);
        }
    }

    @Nullable
    static PreferenceGroup resolveRootPreferenceScreen(PreferenceManager pm) {
        try {
            Method m = PreferenceManager.class.getDeclaredMethod("getPreferenceScreen");
            m.setAccessible(true);
            Object rootObj = m.invoke(pm);
            if (rootObj instanceof PreferenceGroup rootGroup) {
                return rootGroup;
            }
        } catch (Exception ex) {
            Logger.printException(() -> "resolveRootPreferenceScreen failure", ex);
        }
        return null;
    }

    @Nullable
    private PreferenceGroup resolveParentGroup(@Nullable PreferenceGroup rootGroup) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            PreferenceGroup p = getParent();
            if (p != null) return p;
        }
        if (rootGroup != null) {
            return findParentRecursive(rootGroup, this);
        }
        return null;
    }

    @Nullable
    static PreferenceGroup findParentRecursive(PreferenceGroup group, Preference target) {
        for (int i = 0, count = group.getPreferenceCount(); i < count; i++) {
            Preference child = group.getPreference(i);
            if (child == target) return group;
            if (child instanceof PreferenceGroup childGroup) {
                PreferenceGroup found = findParentRecursive(childGroup, target);
                if (found != null) return found;
            }
        }
        return null;
    }

    private static void styleSubScreenDialogWithToolbar(PreferenceScreen screen) {
        new Handler(Looper.getMainLooper()).post(() -> {
            try {
                Dialog dialog = screen.getDialog();
                if (dialog == null || !dialog.isShowing()) return;
                Window window = dialog.getWindow();
                if (window == null) return;
                Context ctx = dialog.getContext();
                int bgColor = ThemeUtils.getAppBackgroundColor() | 0xFF000000;
                int fgColor = ThemeUtils.getAppForegroundColor();
                window.setBackgroundDrawable(new ColorDrawable(bgColor));
                View decor = window.getDecorView();
                if (decor != null) decor.setBackgroundColor(bgColor);

                View list = dialog.findViewById(android.R.id.list);
                if (!(list instanceof ListView) || !(list.getParent() instanceof ViewGroup parent)) return;
                if (parent.findViewWithTag("morphe_yt_addon_toolbar") != null) return;

                int idx = parent.indexOfChild(list);
                ViewGroup.LayoutParams origLp = list.getLayoutParams();
                parent.removeView(list);

                LinearLayout wrapper = new LinearLayout(ctx);
                wrapper.setOrientation(LinearLayout.VERTICAL);
                wrapper.setBackgroundColor(bgColor);
                wrapper.setFitsSystemWindows(true);

                Toolbar toolbar = new Toolbar(ctx);
                toolbar.setTag("morphe_yt_addon_toolbar");
                toolbar.setTitle(screen.getTitle());
                toolbar.setTitleTextColor(fgColor);
                toolbar.setBackgroundColor(bgColor);
                toolbar.setNavigationContentDescription("Back");
                toolbar.setNavigationOnClickListener(v -> dialog.dismiss());
                int backRes = ResourceUtils.getIdentifier(ResourceType.DRAWABLE, "morphe_settings_toolbar_arrow_left");
                if (backRes != 0) {
                    toolbar.setNavigationIcon(backRes);
                }

                wrapper.addView(toolbar, new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, Dim.dp(56)
                ));
                wrapper.addView(list, new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f
                ));
                wrapper.setOnApplyWindowInsetsListener((v, insets) -> {
                    int top = (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R)
                            ? insets.getInsets(WindowInsets.Type.statusBars()).top
                            : insets.getSystemWindowInsetTop();
                    int bottom = (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R)
                            ? insets.getInsets(WindowInsets.Type.navigationBars()).bottom
                            : insets.getSystemWindowInsetBottom();
                    v.setPadding(0, top, 0, bottom);
                    return insets;
                });
                parent.addView(wrapper, idx, origLp);
            } catch (Exception ex) {
                Logger.printException(() -> "styleSubScreenDialogWithToolbar failure", ex);
            }
        });
    }
}
