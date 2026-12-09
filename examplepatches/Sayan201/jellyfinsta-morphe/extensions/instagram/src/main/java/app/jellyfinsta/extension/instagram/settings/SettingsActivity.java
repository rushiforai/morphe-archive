/*
 * Copyright (C) 2026 Jellyfinsta / piko <https://github.com/Sayan201/jellyfinsta-morphe>
 *
 * See the included NOTICE file for GPLv3 §7(b) terms that apply to this code.
 */

package app.jellyfinsta.extension.instagram.settings;

import static app.jellyfinsta.extension.instagram.utils.IgStr.str;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.Application;
import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.os.Build;
import android.os.Bundle;
import android.preference.PreferenceFragment;
import android.preference.PreferenceManager;
import android.preference.PreferenceScreen;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.WindowInsets;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.TextView;
import android.window.OnBackInvokedDispatcher;

import java.util.Map;
import java.util.WeakHashMap;

import app.jellyfinsta.extension.instagram.constants.Constants;
import app.jellyfinsta.extension.instagram.constants.UI;
import app.jellyfinsta.extension.instagram.settings.preference.Helper;
import app.jellyfinsta.extension.instagram.settings.preference.ScreenBuilder;
import app.jellyfinsta.extension.instagram.settings.preference.widgets.InstagramPreferenceStyle;
import app.morphe.extension.shared.Logger;

@SuppressWarnings("deprecation")
public final class SettingsActivity {
    private static final int FRAGMENT_CONTAINER_ID = 2001;
    private static final String STATE_FRAGMENT_NAME = "jellyfinsta_settings_fragment_name";
    private static final String STATE_DISPLAY_TITLE = "jellyfinsta_settings_display_title";

    private static final Map<Activity, Controller> sControllers = new WeakHashMap<>();

    private SettingsActivity() {}

    public static void refreshDependencies(Activity activity) {
        Controller controller = activity == null ? null : sControllers.get(activity);
        if (controller != null) {
            controller.refreshDependencies();
        }
    }

    @SuppressLint("ResourceType")
    public static void setupOnActivity(Activity activity, Bundle savedInstanceState) {
        Controller controller = new Controller(activity);
        sControllers.put(activity, controller);
        controller.setup(savedInstanceState);

        if (activity != null && activity.getApplication() != null) {
            activity.getApplication().registerActivityLifecycleCallbacks(new Application.ActivityLifecycleCallbacks() {
                @Override public void onActivityCreated(Activity a, Bundle b) {}
                @Override public void onActivityStarted(Activity a) {}
                @Override public void onActivityResumed(Activity a) {}
                @Override public void onActivityPaused(Activity a) {}
                @Override public void onActivityStopped(Activity a) {}
                @Override
                public void onActivitySaveInstanceState(Activity a, Bundle b) {
                    if (a == activity) controller.onSaveInstanceState(b);
                }
                @Override
                public void onActivityDestroyed(Activity a) {
                    if (a == activity) {
                        a.getApplication().unregisterActivityLifecycleCallbacks(this);
                        sControllers.remove(activity);
                    }
                }
            });
        }
    }

    public static boolean handleBackPressed(Activity activity) {
        Controller controller = activity == null ? null : sControllers.get(activity);
        if (controller != null && controller.isRootFragment()
                && SettingsRestart.promptRestartIfPending(activity)) {
            return true;
        }
        if (activity != null) {
            activity.finish();
            return true;
        }
        return false;
    }

    private static final class Controller {
        private final Activity activity;
        private String fragmentName = Constants.FRAGMENT_SETTINGS;
        private String displayTitle;
        private SettingsFragment fragment;

        Controller(Activity activity) {
            this.activity = activity;
        }

        boolean isRootFragment() {
            return Constants.FRAGMENT_SETTINGS.equals(fragmentName);
        }

        void setup(Bundle savedInstanceState) {
            Bundle extras = activity.getIntent() != null ? activity.getIntent().getExtras() : null;
            if (savedInstanceState != null && savedInstanceState.containsKey(STATE_FRAGMENT_NAME)) {
                fragmentName = savedInstanceState.getString(STATE_FRAGMENT_NAME, Constants.FRAGMENT_SETTINGS);
                displayTitle = savedInstanceState.getString(STATE_DISPLAY_TITLE);
            } else if (extras != null) {
                fragmentName = extras.getString(Constants.FRAGMENT_NAME, Constants.FRAGMENT_SETTINGS);
                String titleKey = extras.getString(Constants.FRAGMENT_TITLE);
                displayTitle = titleKey != null ? str(titleKey) : null;
            }
            if (displayTitle == null || displayTitle.isEmpty()) {
                displayTitle = str("jellyfinsta_title_settings");
            }

            InstagramPreferenceStyle.applySystemBarStyle(activity);
            if (activity.getWindow() != null) {
                activity.getWindow().setBackgroundDrawable(new ColorDrawable(UI.getBackgroundColor()));
            }

            LinearLayout root = new LinearLayout(activity);
            root.setOrientation(LinearLayout.VERTICAL);
            root.setBackgroundColor(UI.getBackgroundColor());
            root.setFitsSystemWindows(false);

            root.setOnApplyWindowInsetsListener((v, insets) -> {
                int top = insets.getSystemWindowInsetTop();
                int bottom = insets.getSystemWindowInsetBottom();
                v.setPadding(0, top, 0, bottom);
                return insets.consumeSystemWindowInsets();
            });

            LinearLayout header = new LinearLayout(activity);
            header.setOrientation(LinearLayout.HORIZONTAL);
            header.setGravity(Gravity.CENTER_VERTICAL);
            int padH = UI.dp(activity, 8);
            int padV = UI.dp(activity, 12);
            header.setPadding(padH, padV, UI.dp(activity, 16), padV);
            header.setBackgroundColor(UI.getBackgroundColor());

            ImageView backBtn = new ImageView(activity);
            int btnSize = UI.dp(activity, 40);
            int iconPad = UI.dp(activity, 8);
            backBtn.setPadding(iconPad, iconPad, iconPad, iconPad);
            UI.setThemedIcon(backBtn, UI.DRAWABLE_ARROW_BACK);
            backBtn.setOnClickListener(v -> handleBackPressed(activity));
            header.addView(backBtn, new LinearLayout.LayoutParams(btnSize, btnSize));

            TextView titleView = new TextView(activity);
            titleView.setText(displayTitle);
            titleView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 20);
            titleView.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
            titleView.setTextColor(UI.getThemedColour("igds_color_primary_text"));
            LinearLayout.LayoutParams titleLp = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
            titleLp.setMarginStart(UI.dp(activity, 8));
            header.addView(titleView, titleLp);

            root.addView(header, new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
            ));

            View divider = new View(activity);
            divider.setBackgroundColor(UI.getThemedColour("igds_color_separator"));
            root.addView(divider, new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 1));

            FrameLayout container = new FrameLayout(activity);
            container.setId(FRAGMENT_CONTAINER_ID);
            root.addView(container, new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    0,
                    1f
            ));

            activity.setContentView(root);

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                try {
                    activity.getOnBackInvokedDispatcher().registerOnBackInvokedCallback(
                            OnBackInvokedDispatcher.PRIORITY_DEFAULT,
                            () -> handleBackPressed(activity)
                    );
                } catch (Throwable ignored) {}
            }

            if (activity.getFragmentManager().findFragmentById(FRAGMENT_CONTAINER_ID) instanceof SettingsFragment) {
                fragment = (SettingsFragment) activity.getFragmentManager().findFragmentById(FRAGMENT_CONTAINER_ID);
            } else {
                fragment = new SettingsFragment();
                Bundle args = new Bundle();
                args.putString(Constants.FRAGMENT_NAME, fragmentName);
                fragment.setArguments(args);
                activity.getFragmentManager()
                        .beginTransaction()
                        .replace(FRAGMENT_CONTAINER_ID, fragment)
                        .commitAllowingStateLoss();
            }
        }

        void refreshDependencies() {
            if (fragment != null) {
                fragment.refreshDependencies();
            }
        }

        void onSaveInstanceState(Bundle outState) {
            outState.putString(STATE_FRAGMENT_NAME, fragmentName);
            outState.putString(STATE_DISPLAY_TITLE, displayTitle);
        }
    }

    public static final class SettingsFragment extends PreferenceFragment {
        private Helper helper;

        @Override
        public void onCreate(Bundle savedInstanceState) {
            super.onCreate(savedInstanceState);
            try {
                PreferenceManager pm = getPreferenceManager();
                pm.setSharedPreferencesName(Constants.SHARED_PREF_NAME);
                pm.setSharedPreferencesMode(Context.MODE_PRIVATE);

                Activity act = getActivity();
                PreferenceScreen screen = pm.createPreferenceScreen(act);
                helper = new Helper(act);
                setPreferenceScreen(screen);

                String fragName = getArguments() != null
                        ? getArguments().getString(Constants.FRAGMENT_NAME, Constants.FRAGMENT_SETTINGS)
                        : Constants.FRAGMENT_SETTINGS;
                new ScreenBuilder(act, screen, helper).buildFragment(fragName);
                helper.updateDependencies(screen);
            } catch (Exception e) {
                Logger.printException(() -> "SettingsFragment.onCreate failed", e);
            }
        }

        @Override
        public void onActivityCreated(Bundle savedInstanceState) {
            super.onActivityCreated(savedInstanceState);
            View root = getView();
            if (root != null) {
                root.setBackgroundColor(UI.getBackgroundColor());
                ListView list = root.findViewById(android.R.id.list);
                if (list != null) {
                    list.setDivider(new ColorDrawable(Color.TRANSPARENT));
                    list.setDividerHeight(0);
                    list.setSelector(new ColorDrawable(Color.TRANSPARENT));
                    list.setCacheColorHint(Color.TRANSPARENT);
                }
            }
        }

        void refreshDependencies() {
            if (helper != null && getPreferenceScreen() != null) {
                helper.updateDependencies(getPreferenceScreen());
            }
        }
    }
}
