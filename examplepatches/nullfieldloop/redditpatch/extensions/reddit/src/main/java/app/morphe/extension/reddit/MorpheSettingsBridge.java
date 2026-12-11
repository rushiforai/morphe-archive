/*
 * Copyright 2026 nullfieldloop.
 *
 * Licensed under the GNU General Public License v3.0 (see LICENSE).
 */

package app.morphe.extension.reddit;

import android.app.Activity;
import android.app.Application;
import android.app.Fragment;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.preference.ListPreference;
import android.preference.Preference;
import android.preference.PreferenceCategory;
import android.preference.PreferenceFragment;
import android.preference.PreferenceGroup;
import android.preference.PreferenceScreen;
import android.preference.SwitchPreference;
import android.view.View;
import android.widget.ListAdapter;
import android.widget.ListView;

import java.lang.reflect.Method;

/**
 * Puts every redditpatch toggle on a "redditpatch" page inside the Morphe settings screen
 * (Reddit Settings → Morphe), so all patch settings live in one place.
 *
 * Morphe shows its settings as a dialog (RedditActivityHook.MorpheSettingsDialog) whose child
 * RedditPreferenceFragment builds the list; older builds used WebBrowserActivity with
 * initial_url "Morphe". Fragment lifecycle callbacks catch that fragment however the screen is opened
 * and add the page at runtime, so it works whichever patch bundle is applied first. Without the Morphe
 * bundle, {@link #openSettings} falls back to redditpatch's standalone {@link MorpheSettingsActivity}.
 */
public final class MorpheSettingsBridge {
    static final String PAGE_KEY = "redditpatch_settings_page";
    static final String EXTRA_OPEN_PAGE = "redditpatch_open_settings_page";
    private static final String WEB_BROWSER_ACTIVITY = "com.reddit.webembed.browser.WebBrowserActivity";
    private static final String EXTRA_INITIAL_URL = "com.reddit.extra.initial_url";
    private static final String MORPHE_SETTINGS_URL = "Morphe";
    private static final String MORPHE_HOOK_CLASS = "app.morphe.extension.reddit.settings.RedditActivityHook";
    private static final String MORPHE_FRAGMENT_CLASS =
        "app.morphe.extension.reddit.settings.preference.RedditPreferenceFragment";
    private static final String MORPHE_STYLE_CLASS =
        "app.morphe.extension.reddit.settings.preference.RedditSettingsStyle";

    private static volatile boolean registered;
    /** Set by {@link #openSettings}: jump straight to the redditpatch page once Morphe's list is shown. */
    private static volatile boolean openPageRequested;
    private static Handler handler;

    private MorpheSettingsBridge() {}

    private static Handler main() {
        if (handler == null) handler = new Handler(Looper.getMainLooper());
        return handler;
    }

    public static void init(Context context) {
        if (registered || context == null) return;
        Context app = context.getApplicationContext();
        if (!(app instanceof Application)) return;
        registered = true;
        ((Application) app).registerActivityLifecycleCallbacks(new Application.ActivityLifecycleCallbacks() {
            @Override
            public void onActivityResumed(Activity activity) {
                if (isMorpheSettingsActivity(activity)) inject(activity, 0);
            }

            @Override
            public void onActivityCreated(Activity a, Bundle b) {
                try {
                    a.getFragmentManager().registerFragmentLifecycleCallbacks(FRAGMENT_CALLBACKS, true);
                } catch (Throwable t) {
                    CrashLogHelper.logException("MorpheSettingsBridge", t);
                }
            }
            @Override public void onActivityStarted(Activity a) {}
            @Override public void onActivityPaused(Activity a) {}
            @Override public void onActivityStopped(Activity a) {}
            @Override public void onActivitySaveInstanceState(Activity a, Bundle b) {}
            @Override public void onActivityDestroyed(Activity a) {}
        });
    }

    @SuppressWarnings("deprecation")
    private static final android.app.FragmentManager.FragmentLifecycleCallbacks FRAGMENT_CALLBACKS =
        new android.app.FragmentManager.FragmentLifecycleCallbacks() {
            @Override
            public void onFragmentStarted(android.app.FragmentManager fm, Fragment f) {
                if (f instanceof PreferenceFragment && MORPHE_FRAGMENT_CLASS.equals(f.getClass().getName())) {
                    injectInto(f.getActivity(), (PreferenceFragment) f, 0);
                }
            }
        };

    static boolean isMorpheBundlePresent(Context context) {
        try {
            Class.forName(MORPHE_HOOK_CLASS, false, context.getClassLoader());
            return true;
        } catch (Throwable t) {
            return false;
        }
    }

    /** Opens the redditpatch settings page: inside Morphe settings when available, else the standalone screen. */
    public static void openSettings(Activity from) {
        try {
            if (isMorpheBundlePresent(from)) {
                openPageRequested = true;
                Class<?> hook = Class.forName(MORPHE_HOOK_CLASS, true, from.getClassLoader());
                hook.getMethod("openSettings", Activity.class).invoke(null, from);
                return;
            }
        } catch (Throwable t) {
            openPageRequested = false;
            CrashLogHelper.logException("MorpheSettingsBridge", t);
        }
        from.startActivity(new Intent(from, MorpheSettingsActivity.class));
    }

    private static boolean isMorpheSettingsActivity(Activity activity) {
        try {
            Intent intent = activity.getIntent();
            return WEB_BROWSER_ACTIVITY.equals(activity.getClass().getName()) && intent != null
                && MORPHE_SETTINGS_URL.equals(intent.getStringExtra(EXTRA_INITIAL_URL));
        } catch (Throwable t) {
            return false;
        }
    }

    /** Legacy route: Morphe settings hosted by WebBrowserActivity. */
    private static void inject(Activity activity, int attempt) {
        if (activity.isFinishing() || activity.isDestroyed()) return;
        try {
            for (Fragment f : activity.getFragmentManager().getFragments()) {
                if (f instanceof PreferenceFragment) {
                    Intent intent = activity.getIntent();
                    if (intent.getBooleanExtra(EXTRA_OPEN_PAGE, false)) {
                        intent.removeExtra(EXTRA_OPEN_PAGE);
                        openPageRequested = true;
                    }
                    injectInto(activity, (PreferenceFragment) f, 0);
                    return;
                }
            }
            if (attempt < 10) main().postDelayed(() -> inject(activity, attempt + 1), 100L);
        } catch (Throwable t) {
            CrashLogHelper.logException("MorpheSettingsBridge", t);
        }
    }

    private static void injectInto(Activity activity, PreferenceFragment fragment, int attempt) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed() || !fragment.isAdded()) return;
        try {
            PreferenceScreen root = fragment.getPreferenceScreen();
            if (root == null) {
                if (attempt < 10) main().postDelayed(() -> injectInto(activity, fragment, attempt + 1), 100L);
                return;
            }
            PreferenceScreen page = (PreferenceScreen) root.findPreference(PAGE_KEY);
            if (page == null) {
                page = buildPage(activity, fragment, root);
            } else {
                refreshPage(page);
            }
            if (openPageRequested) {
                openPageRequested = false;
                final PreferenceScreen target = page;
                main().postDelayed(() -> openPage(fragment, target, 0), 200L);
            }
        } catch (Throwable t) {
            CrashLogHelper.logException("MorpheSettingsBridge", t);
        }
    }

    private static PreferenceScreen buildPage(Activity ctx, PreferenceFragment fragment, PreferenceScreen root) {
        PreferenceScreen page = fragment.getPreferenceManager().createPreferenceScreen(ctx);
        page.setKey(PAGE_KEY);
        page.setTitle("redditpatch");
        page.setSummary("r/all, Incognito, RIF toolbar, feed & crash logs");
        root.addPreference(page);

        PreferenceCategory rall = category(ctx, page, "r/all");
        sw(ctx, rall, "rall_separate_tab", "Bring back Popular",
            "Keep the Popular tab and add r/all as its own tab (experimental). Restart Reddit to apply.",
            RAllFeedHelper.isSeparateTabEnabled(), RAllFeedHelper::setSeparateTabEnabled);
        sw(ctx, rall, "rall_open_inside", "Open posts inside r/all",
            "Comments, videos, images and voting without leaving r/all",
            RAllFeedHelper.isOpenPostsInsideEnabled(), RAllFeedHelper::setOpenPostsInsideEnabled);
        sw(ctx, rall, "rall_return", "Return to r/all after posts",
            "After closing a post opened in Reddit, go back to r/all",
            RAllFeedHelper.isReturnToRAllEnabled(), RAllFeedHelper::setReturnToRAllEnabled);
        sw(ctx, rall, "rall_profiles_inside", "Open user profiles inside r/all",
            "Tap u/name to see their posts without leaving r/all",
            RAllFeedHelper.isProfilesInsideEnabled(), RAllFeedHelper::setProfilesInsideEnabled);
        sw(ctx, rall, "rall_inline_media", "Show images & GIFs in comments and text posts",
            "Instead of bare links (i.redd.it, preview.redd.it, imgur, giphy)",
            RAllFeedHelper.isInlineMediaEnabled(), RAllFeedHelper::setInlineMediaEnabled);
        sw(ctx, rall, "rall_gif_autoplay", "Autoplay GIFs in r/all",
            "Off: GIFs show a still frame until tapped",
            RAllFeedHelper.isGifAutoplayEnabled(), RAllFeedHelper::setGifAutoplayEnabled);
        sw(ctx, rall, "rall_forward_bar", "\"Forward to r/all\" bar",
            "After leaving r/all, offer a bar on Reddit's home screen to jump back",
            RAllFeedHelper.isForwardBarEnabled(), RAllFeedHelper::setForwardBarEnabled);
        sw(ctx, rall, "rall_hide_forward_on_scroll", "Hide forward buttons when scrolling",
            "\"Back to where you were\" and \"Forward to r/all\" go away once you scroll",
            RAllFeedHelper.isHideForwardOnScrollEnabled(), RAllFeedHelper::setHideForwardOnScrollEnabled);
        ListPreference distance = new ListPreference(ctx);
        distance.setKey("redditpatch_rall_forward_hide_distance");
        distance.setPersistent(false);
        distance.setTitle("Scroll distance before they hide");
        distance.setDialogTitle("Hide forward buttons after scrolling");
        String[] values = new String[RAllFeedHelper.FORWARD_HIDE_SCROLL_CHOICES_DP.length];
        for (int i = 0; i < values.length; i++) values[i] = String.valueOf(RAllFeedHelper.FORWARD_HIDE_SCROLL_CHOICES_DP[i]);
        distance.setEntries(RAllFeedHelper.FORWARD_HIDE_SCROLL_LABELS);
        distance.setEntryValues(values);
        rall.addPreference(distance);
        distance.setValue(String.valueOf(RAllFeedHelper.getForwardHideScrollDp()));
        distance.setSummary(RAllFeedHelper.forwardHideScrollLabel(RAllFeedHelper.getForwardHideScrollDp()));
        distance.setOnPreferenceChangeListener((p, value) -> {
            int dp = Integer.parseInt(String.valueOf(value));
            RAllFeedHelper.setForwardHideScrollDp(dp);
            p.setSummary(RAllFeedHelper.forwardHideScrollLabel(dp));
            return true;
        });

        PreferenceCategory privacy = category(ctx, page, "Privacy");
        sw(ctx, privacy, "persistent_incognito", "Persistent Anonymous (Incognito) browsing",
            "Stay in Incognito until you turn it off yourself",
            RedditPatchSettings.isPersistentIncognitoEnabled(), RedditPatchSettings::setPersistentIncognitoEnabled);
        sw(ctx, privacy, "sanitize_share_links", "Sanitize share links",
            "Strip tracking parameters from shared links",
            RedditPatchSettings.isSanitizeShareLinksEnabled(), RedditPatchSettings::setSanitizeShareLinksEnabled);

        PreferenceCategory layout = category(ctx, page, "Layout");
        sw(ctx, layout, "rif_bottom_toolbar", "RIF bottom toolbar",
            "Refresh & Incognito tabs in the bottom bar",
            RedditPatchSettings.isRifBottomToolbarEnabled(), RedditPatchSettings::setRifBottomToolbarEnabled);
        sw(ctx, layout, "hide_drawer_clutter", "Hide drawer clutter",
            "Hide Games and Recently Visited in the side drawer",
            RedditPatchSettings.isHideDrawerClutterEnabled(), RedditPatchSettings::setHideDrawerClutterEnabled);
        sw(ctx, layout, "compact_feed", "Classic/Compact feed density", null,
            RedditPatchSettings.isCompactFeedEnabled(), RedditPatchSettings::setCompactFeedEnabled);
        sw(ctx, layout, "disable_autoplay", "Disable video & GIF autoplay", null,
            RedditPatchSettings.isDisableAutoplayEnabled(), RedditPatchSettings::setDisableAutoplayEnabled);

        PreferenceCategory diag = category(ctx, page, "Diagnostics");
        Preference logs = new Preference(ctx);
        logs.setKey("redditpatch_crash_logs");
        logs.setTitle("Crash & exception logs");
        logs.setSummary("View, copy or clear redditpatch logs");
        logs.setOnPreferenceClickListener(p -> {
            ctx.startActivity(new Intent(ctx, MorpheSettingsActivity.class));
            return true;
        });
        diag.addPreference(logs);

        decorate(fragment, root);
        return page;
    }

    private interface Setter {
        void set(boolean value);
    }

    private static PreferenceCategory category(Context ctx, PreferenceGroup parent, String title) {
        PreferenceCategory c = new PreferenceCategory(ctx);
        c.setTitle(title);
        parent.addPreference(c);
        return c;
    }

    private static void sw(Context ctx, PreferenceGroup parent, String key, String title, String summary,
                           boolean checked, Setter setter) {
        SwitchPreference s = new SwitchPreference(ctx);
        s.setKey("redditpatch_" + key);
        s.setPersistent(false);
        s.setTitle(title);
        if (summary != null) s.setSummary(summary);
        parent.addPreference(s);
        s.setChecked(checked);
        s.setOnPreferenceChangeListener((p, value) -> {
            setter.set(Boolean.TRUE.equals(value));
            return true;
        });
    }

    /** Re-reads values that may have been changed elsewhere (e.g. from the r/all ⋮ menu). */
    private static void refreshPage(PreferenceScreen page) {
        setChecked(page, "rall_separate_tab", RAllFeedHelper.isSeparateTabEnabled());
        setChecked(page, "rall_open_inside", RAllFeedHelper.isOpenPostsInsideEnabled());
        setChecked(page, "rall_return", RAllFeedHelper.isReturnToRAllEnabled());
        setChecked(page, "rall_profiles_inside", RAllFeedHelper.isProfilesInsideEnabled());
        setChecked(page, "rall_inline_media", RAllFeedHelper.isInlineMediaEnabled());
        setChecked(page, "rall_gif_autoplay", RAllFeedHelper.isGifAutoplayEnabled());
        setChecked(page, "rall_forward_bar", RAllFeedHelper.isForwardBarEnabled());
        setChecked(page, "rall_hide_forward_on_scroll", RAllFeedHelper.isHideForwardOnScrollEnabled());
        setChecked(page, "persistent_incognito", RedditPatchSettings.isPersistentIncognitoEnabled());
    }

    private static void setChecked(PreferenceScreen page, String key, boolean value) {
        Preference p = page.findPreference("redditpatch_" + key);
        if (p instanceof SwitchPreference) ((SwitchPreference) p).setChecked(value);
    }

    /** Gives the new sub-page Morphe's toolbar/styling, the same way Morphe decorates its own pages. */
    private static void decorate(PreferenceFragment fragment, PreferenceScreen root) {
        try {
            Class<?> style = Class.forName(MORPHE_STYLE_CLASS, true, fragment.getClass().getClassLoader());
            Object modern = style.getMethod("isModernStyle").invoke(null);
            if (!Boolean.TRUE.equals(modern)) return;
            for (Class<?> c = fragment.getClass(); c != null; c = c.getSuperclass()) {
                try {
                    Method m = c.getDeclaredMethod("addSubPageToolbars", PreferenceGroup.class);
                    m.setAccessible(true);
                    m.invoke(fragment, root);
                    return;
                } catch (NoSuchMethodException ignored) {
                }
            }
        } catch (Throwable t) {
            CrashLogHelper.logException("MorpheSettingsBridge", t);
        }
    }

    private static void openPage(PreferenceFragment fragment, PreferenceScreen page, int attempt) {
        try {
            View view = fragment.getView();
            ListView list = view == null ? null : view.findViewById(android.R.id.list);
            ListAdapter adapter = list == null ? null : list.getAdapter();
            if (adapter == null || adapter.getCount() == 0) {
                if (attempt < 10) main().postDelayed(() -> openPage(fragment, page, attempt + 1), 100L);
                return;
            }
            for (int i = 0; i < adapter.getCount(); i++) {
                if (adapter.getItem(i) == page) {
                    list.setSelection(i);
                    View child = list.getChildAt(i - list.getFirstVisiblePosition());
                    list.performItemClick(child, i, adapter.getItemId(i));
                    return;
                }
            }
        } catch (Throwable t) {
            CrashLogHelper.logException("MorpheSettingsBridge", t);
        }
    }
}
