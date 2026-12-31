/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */

package app.morphe.extension.youtube.visualeditor;

import android.app.Activity;
import android.content.Context;
import android.preference.Preference;
import android.preference.PreferenceFragment;
import android.preference.PreferenceScreen;
import android.preference.SwitchPreference;
import android.view.View;

import androidx.annotation.Nullable;

import java.lang.ref.WeakReference;

import app.morphe.extension.shared.Logger;
import app.morphe.extension.shared.Utils;

/**
 * Where the editor joins the regular Morphe settings. The patch calls {@link #onSettingsInitializing}
 * at the start of the Morphe settings fragment's initialize(); the rows are added right after
 * Morphe has built, translated and sorted its own list. Nothing in Morphe's code or resources is changed: one row, the switch,
 * is added to the top of the live list, above About (the old "Open visual editor"
 * row beside it did nothing useful and was removed; the switch opens the editor).
 */
@SuppressWarnings({"deprecation", "unused"})
public final class VisualEditorEntry {
    static final String KEY_SWITCH = "morphe_visual_editor_entry_switch";

    /** The live, translated Morphe settings list. The editor reads titles and entries from it. */
    private static WeakReference<PreferenceScreen> liveRoot = new WeakReference<>(null);
    /** Activity the editor last opened by itself in, so a fragment rebuilt in it doesn't reopen it. */
    private static WeakReference<Activity> autoOpenedIn = new WeakReference<>(null);
    /** Set when this device's WebView is too old for the editor: no more automatic opening until YouTube restarts. */
    static volatile boolean webViewTooOld;
    /**
     * The settings screen, hidden before its first frame when the editor is about to open by itself
     * (the regular menu showed for a moment before the redesign took over). The editor
     * takes it over and shows it again when it closes; if no editor takes it, it is shown again.
     */
    private static WeakReference<View> preHidden = new WeakReference<>(null);
    /** The window whose background preHide coloured, and the background it had (put back if no editor opens). */
    private static WeakReference<View> preHiddenBg = new WeakReference<>(null);
    @Nullable private static android.graphics.drawable.Drawable preHiddenOldBg;
    /** Key of the settings screen the next editor opens at; null: its main menu. */
    @Nullable private static String requestedScreen;

    private VisualEditorEntry() {
    }

    @Nullable
    static PreferenceScreen liveRoot() {
        return liveRoot.get();
    }

    /** Injection point: Morphe notes the activity YouTube shows. Must never throw either. */
    public static void onActivity(Activity activity) {
        try {
            EngineWarmup.soon(activity);
            EarlyPage.watch(activity);
        } catch (Throwable ex) {
            Logger.printDebug(() -> "Visual editor: nothing made ready ahead");
        }
    }

    /**
     * Injection point, the first instruction of the settings fragment's initialize(). Runs the
     * real work once initialize() (and the fragment's onCreate) have finished building the list.
     * Must never throw: the regular settings have to keep working regardless.
     */
    public static void onSettingsInitializing(PreferenceFragment fragment) {
        try {
            EarlyPage.watch(fragment.getActivity()); // (YouTube came back at its settings: onActivity did not run)
            takeRequestedScreen(fragment.getActivity());
            preHide(fragment.getActivity());
        } catch (Throwable ex) {
            Logger.printException(() -> "Visual editor: could not hide the list before opening", ex);
        }
        try {
            Utils.runOnMainThread(() -> onSettingsCreated(fragment));
        } catch (Throwable ex) {
            Logger.printException(() -> "Visual editor: could not schedule its entry", ex);
        }
    }

    /** The editor opening now goes to the requested screen; one opened later by its switch does not. */
    @Nullable
    static String openAt() {
        String screen = requestedScreen;
        requestedScreen = null;
        return screen;
    }

    /** The editor could not open: the screen asked for opens in Morphe's own list. */
    static void openInList(@Nullable String screen) {
        PreferenceScreen root = liveRoot.get();
        if (screen != null && root != null && root.findPreference(screen) instanceof PreferenceScreen s) LiveSettings.click(s);
    }

    private static boolean opensBySelf(@Nullable Activity activity) {
        return activity != null && !activity.isFinishing() && !webViewTooOld && autoOpenedIn.get() != activity
                && VisualEditorSettings.ENABLED.get();
    }

    /**
     * The settings screen a button in YouTube asked for (Niconico comments' and Ghost mode's "All settings"), as Morphe's
     * YouTubeActivityHook.EXTRA_SCREEN_KEY names it. The editor opens there, so Morphe must not open its own over it.
     */
    private static void takeRequestedScreen(@Nullable Activity activity) {
        requestedScreen = null;
        if (!opensBySelf(activity) || activity.getIntent() == null) return;
        String screen = activity.getIntent().getStringExtra("morphe_settings_screen_key");
        if (screen == null || !WebEditorDialog.available()) return;
        activity.getIntent().removeExtra("morphe_settings_screen_key");
        requestedScreen = screen;
    }

    /** Hides the settings screen now, synchronously, when the editor will open by itself in this activity. */
    private static void preHide(@Nullable Activity activity) {
        if (!opensBySelf(activity)) return;
        View content = activity.findViewById(android.R.id.content);
        if (content == null || content.getVisibility() != View.VISIBLE) return;
        content.setVisibility(View.INVISIBLE);
        preHidden = new WeakReference<>(content);
        // What shows instead while the settings screen slides in and the editor loads is the window's own background,
        // which is black on a light YouTube (a black flash on entering). It takes YouTube's background.
        try {
            android.view.Window w = activity.getWindow();
            if (w != null) {
                View decor = w.getDecorView();
                preHiddenBg = new WeakReference<>(decor);
                preHiddenOldBg = decor.getBackground();
                decor.setBackgroundColor(WebEditorDialog.themeBackground(activity));
                if (requestedScreen == null) MenuPicture.show(activity); // better than a colour: the menu itself, as it was last seen
            }
        } catch (Throwable ex) {
            Logger.printDebug(() -> "Visual editor: could not colour the screen behind the editor");
        }
        // never left hidden: shown again if no editor has taken it over by then
        content.postDelayed(VisualEditorEntry::restorePreHidden, 4000);
    }

    /** The editor takes the hidden screen over (it shows it again when it closes). */
    @Nullable
    static View takePreHidden() {
        View v = preHidden.get();
        preHidden = new WeakReference<>(null);
        return v;
    }

    static void restorePreHidden() {
        View v = takePreHidden();
        if (v != null) {
            v.setVisibility(View.VISIBLE);
            // the editor did not open: the window gets its own background back
            MenuPicture.takeOff(0);
            View decor = preHiddenBg.get();
            if (decor != null) decor.setBackground(preHiddenOldBg);
        }
        preHiddenBg = new WeakReference<>(null);
        preHiddenOldBg = null;
    }

    static void onSettingsCreated(PreferenceFragment fragment) {
        try {
            onSettingsCreatedInner(fragment);
        } finally {
            restorePreHidden(); // the editor did not open (or failed): the regular list shows
        }
    }

    private static void onSettingsCreatedInner(PreferenceFragment fragment) {
        try {
            PreferenceScreen root = fragment.getPreferenceScreen();
            if (root == null) return;
            liveRoot = new WeakReference<>(root);
            if (root.findPreference(KEY_SWITCH) != null) return; // initialize() ran again

            Context context = root.getContext();
            int top = Integer.MAX_VALUE;
            Preference model = null;
            for (int i = 0, n = root.getPreferenceCount(); i < n; i++) {
                Preference p = root.getPreference(i);
                if (p.getOrder() < top) {
                    top = p.getOrder();
                    model = p;
                }
            }
            if (top == Integer.MAX_VALUE) top = 0;

            SwitchPreference toggle = new EntrySwitch(context);
            toggle.setKey(KEY_SWITCH);
            toggle.setPersistent(false);
            toggle.setTitle("Visual settings editor");
            toggle.setSummaryOn("On: settings open in the visual editor");
            toggle.setSummaryOff("Off: settings open as the regular list");
            toggle.setChecked(VisualEditorSettings.ENABLED.get());
            toggle.setOrder(top - 1);

            if (model != null) {
                // Same row look as the entry it now sits above (icon layout or not).
                // Same row as About: EntrySwitch adds the switch beside it when that row has no
                // widget frame (test 3 showed no switch; borrowing a switch row misaligned it).
                toggle.setLayoutResource(model.getLayoutResource());
                if (model.getIcon() != null) toggle.setIcon(model.getIcon());
            }

            toggle.setOnPreferenceChangeListener((p, value) -> {
                boolean on = Boolean.TRUE.equals(value);
                VisualEditorSettings.ENABLED.save(on);
                if (on) show(fragment.getActivity());
                return true;
            });

            root.addPreference(toggle);

            Activity activity = fragment.getActivity();
            if (VisualEditorSettings.ENABLED.get() && !webViewTooOld && activity != null && autoOpenedIn.get() != activity) {
                autoOpenedIn = new WeakReference<>(activity);
                // Already posted after onCreate, so closing the editor lands on the settings list.
                show(activity);
            }
        } catch (Throwable ex) {
            Logger.printException(() -> "Visual editor: could not add its entry", ex);
            openInList(openAt());
        }
    }

    /**
     * A switch row in any row layout. Morphe's icon rows have no widget frame, so when the row
     * has none the switch is put at its end, with the id SwitchPreference binds to.
     */
    static final class EntrySwitch extends SwitchPreference {
        EntrySwitch(Context context) {
            super(context);
        }

        @Override
        protected android.view.View onCreateView(android.view.ViewGroup parent) {
            android.view.View row = super.onCreateView(parent);
            try {
                if (row.findViewById(android.R.id.widget_frame) != null) return row;
                int id = android.content.res.Resources.getSystem().getIdentifier("switch_widget", "id", "android");
                if (id == 0) return row;
                Context c = getContext();
                android.widget.LinearLayout box = new android.widget.LinearLayout(c);
                box.setOrientation(android.widget.LinearLayout.HORIZONTAL);
                box.setGravity(android.view.Gravity.CENTER_VERTICAL);
                box.setLayoutParams(new android.widget.AbsListView.LayoutParams(
                        android.view.ViewGroup.LayoutParams.MATCH_PARENT, android.view.ViewGroup.LayoutParams.WRAP_CONTENT));
                // The entry it copies may be a section header, whose title has more room above than below:
                // the same room on both sides centers it beside the switch.
                if (row.findViewById(android.R.id.title) instanceof android.widget.TextView title) {
                    int room = (title.getPaddingTop() + title.getPaddingBottom()) / 2;
                    title.setPadding(title.getPaddingLeft(), room, title.getPaddingRight(), room);
                }
                box.setMinimumHeight(row.getMinimumHeight());
                box.addView(row, new android.widget.LinearLayout.LayoutParams(0,
                        android.view.ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
                android.widget.Switch sw = new android.widget.Switch(c);
                sw.setId(id);
                sw.setFocusable(false);
                sw.setClickable(false);
                android.widget.LinearLayout.LayoutParams lp = new android.widget.LinearLayout.LayoutParams(
                        android.view.ViewGroup.LayoutParams.WRAP_CONTENT, android.view.ViewGroup.LayoutParams.WRAP_CONTENT);
                lp.setMarginEnd((int) (16 * c.getResources().getDisplayMetrics().density));
                box.addView(sw, lp);
                return box;
            } catch (Throwable ex) {
                Logger.printException(() -> "Visual editor: could not add the entry switch", ex);
                return row;
            }
        }
    }

    /** Updates the switch after the editor changed its own on setting. */
    static void syncRows() {
        try {
            PreferenceScreen root = liveRoot.get();
            if (root == null) return;
            boolean on = VisualEditorSettings.ENABLED.get();
            Preference sw = root.findPreference(KEY_SWITCH);
            if (sw instanceof SwitchPreference toggle) toggle.setChecked(on);
        } catch (Throwable ex) {
            Logger.printException(() -> "Visual editor: could not update its rows", ex);
        }
    }

    static final String UNSUPPORTED = "Redesign unsupported on this device";
    private static WeakReference<Activity> unsupportedShownIn = new WeakReference<>(null);

    /**
     * Says why the regular settings list opened instead of the redesign. Every fallback path calls
     * it (no WebView, the WebView failing to start or load, a WebView too old for the page); it
     * shows once per visit to Morphe settings.
     */
    static void unsupported(@Nullable Activity activity) {
        if (activity != null && unsupportedShownIn.get() == activity) return;
        unsupportedShownIn = new WeakReference<>(activity);
        Utils.showToastShort(UNSUPPORTED);
    }

    static void show(@Nullable Activity activity) {
        String screen = openAt();
        if (activity == null || activity.isFinishing()) return;
        // Fail safe: if anything in the editor goes wrong on this YouTube or Morphe build, the
        // regular Morphe settings are still right there and nothing else is affected.
        try {
            if (WebEditorDialog.available()) {
                try {
                    WebEditorDialog d = new WebEditorDialog(activity, screen);
                    try { d.show(); } catch (Throwable t) { d.dismiss(); throw t; } // (its page is already loading: not left running unseen)
                    return;
                } catch (Throwable ex) {
                    Logger.printException(() -> "Visual editor: WebView editor failed, showing the regular list", ex);
                }
            }
            unsupported(activity); // no WebView, or it failed to start: the regular Morphe list stays
        } catch (Throwable ex) {
            Logger.printException(() -> "Visual editor could not open", ex);
            unsupported(activity);
        }
        openInList(screen);
    }
}
