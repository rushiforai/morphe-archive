package app.morphe.extension.music.patches.navigation;

import static app.morphe.extension.shared.utils.StringRef.str;
import static app.morphe.extension.shared.utils.Utils.hideViewUnderCondition;

import android.annotation.SuppressLint;
import android.graphics.Color;
import android.text.Spanned;
import android.view.View;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.util.ArrayList;
import java.util.List;

import app.morphe.extension.music.patches.utils.MusicLightTheme;
import app.morphe.extension.music.patches.utils.PatchStatus;
import app.morphe.extension.music.settings.Settings;
import app.morphe.extension.music.utils.ExtendedUtils;
import app.morphe.extension.shared.patches.NavigationSwipe;
import app.morphe.extension.shared.settings.BooleanSetting;
import app.morphe.extension.shared.utils.Logger;
import app.morphe.extension.shared.utils.ResourceUtils;
import app.morphe.extension.shared.utils.Utils;

@SuppressWarnings("unused")
public class NavigationPatch {
    /** Implemented by the stock pivot-tab model at patch time. */
    public interface PivotTab {
        String rvxPivotBrowseId();
    }

    private static final int colorGrey12 = PatchStatus.DarkTheme()
            ? ResourceUtils.getColor("ytm_color_grey_12")
            : ResourceUtils.getColor("revanced_color_grey_12");

    @NonNull
    private static String lastYTNavigationEnumName = "";

    /** The icon type of the tab the app binds next, or none when the app has no icon type for the tab. */
    public static void setLastAppNavigationEnum(@Nullable Enum<?> ytNavigationEnumName) {
        lastYTNavigationEnumName = ytNavigationEnumName != null ? ytNavigationEnumName.name() : "";
    }

    public static int enableCustomNavigationBarColor() {
        try {
            if (Settings.ENABLE_CUSTOM_NAVIGATION_BAR_COLOR.get()) {
                return Color.parseColor(Settings.ENABLE_CUSTOM_NAVIGATION_BAR_COLOR_VALUE.get());
            }
        } catch (Exception ex) {
            Utils.showToastShort(str("revanced_custom_navigation_bar_color_value_invalid_invalid_toast"));
            Utils.showToastShort(str("revanced_reset_to_default_toast"));
            Settings.ENABLE_CUSTOM_NAVIGATION_BAR_COLOR_VALUE.resetToDefault();
        }

        return resolveLightNavigationBarDefault(colorGrey12);
    }

    /** Replaces only the native default; user-specified colors are resolved separately. */
    public static int resolveLightNavigationBarDefault(int stockColor) {
        return MusicLightTheme.isEnabled() ? MusicLightTheme.SURFACE : stockColor;
    }

    public static void hideNavigationLabel(TextView textview) {
        hideViewUnderCondition(Settings.HIDE_NAVIGATION_LABEL.get(), textview);
    }

    @SuppressLint("ClickableViewAccessibility")
    public static void hideNavigationButton(@NonNull View view) {
        // The Settings button has no page to swipe to, so the swipe never lands on it.
        boolean settingsButton = SettingsTab.isSettingsTab(lastYTNavigationEnumName);
        if (Settings.SWIPE_NAVIGATION.get() && !settingsButton) {
            NavigationSwipe.register(view);
        }
        if (Settings.HIDE_NAVIGATION_BAR.get() && view.getParent() != null) {
            hideViewUnderCondition(true, (View) view.getParent());
            return;
        }
        if (settingsButton) {
            SettingsTab.bind(view);
            return;
        }

        for (NavigationButton button : NavigationButton.values()) {
            if (button.ytEnumNames.contains(lastYTNavigationEnumName)) {
                if (button.isReplaced()) {
                    Runnable onClickAction = button.onClickAction;
                    if (onClickAction != null) {
                        View.OnTouchListener touchListener = (v, event) -> {
                            int action = event.getAction();
                            if (action == android.view.MotionEvent.ACTION_DOWN) {
                                v.setPressed(true);
                            } else if (action == android.view.MotionEvent.ACTION_UP) {
                                v.setPressed(false);
                                float x = event.getX();
                                float y = event.getY();
                                if (x >= 0 && x <= v.getWidth() && y >= 0 && y <= v.getHeight()) {
                                    onClickAction.run();
                                }
                            } else if (action == android.view.MotionEvent.ACTION_CANCEL) {
                                v.setPressed(false);
                            }
                            return true;
                        };
                        view.setOnTouchListener(touchListener);
                        Utils.runOnMainThreadDelayed(() -> view.setOnTouchListener(touchListener), 500);
                    }
                }
                hideViewUnderCondition(button.hidden.get(), view);
            }
        }
    }

    /**
     * Called before assigning the modern pivot list used by the tab bar and toolbar presence check. The Search tab
     * may leave the list, and a Samples tab and a Settings tab may enter it.
     */
    public static List<?> filterSearchTab(List<?> tabs) {
        return SettingsTab.add(SamplesTab.restore(filterSearchTab(tabs, "FEsearch")));
    }

    /** Older Music clients recognize a different native pivot ID. */
    public static List<?> filterLegacySearchTab(List<?> tabs) {
        return SettingsTab.add(SamplesTab.restore(filterSearchTab(tabs, "FEmusic_search")));
    }

    private static List<?> filterSearchTab(@Nullable List<?> tabs, String searchId) {
        if (tabs == null || !Settings.HIDE_NAVIGATION_SEARCH_TAB.get()) {
            return tabs;
        }

        List<Object> visibleTabs = null;
        int size = tabs.size();
        for (int index = 0; index < size; index++) {
            Object tab = tabs.get(index);
            if (tab instanceof PivotTab pivotTab && searchId.equals(pivotTab.rvxPivotBrowseId())) {
                if (visibleTabs == null) {
                    visibleTabs = new ArrayList<>(size - 1);
                    for (int previous = 0; previous < index; previous++) {
                        visibleTabs.add(tabs.get(previous));
                    }
                }
            } else if (visibleTabs != null) {
                visibleTabs.add(tab);
            }
        }

        return visibleTabs == null ? tabs : visibleTabs;
    }

    public static String replaceBrowseId(Object component, String browseId, String fieldName) {
        return browseId;
    }

    /**
     * The icon type the tab bar draws for a tab whose button the user replaced: Search for Samples and Settings for
     * Upgrade. Only the code that draws and reselects the tabs asks, so the original type keeps its own icon on every
     * other screen, such as the Samples button of an artist page.
     */
    @Nullable
    public static Enum<?> replaceNavigationIconType(@Nullable Enum<?> iconType) {
        if (iconType == null) {
            return null;
        }

        String name = iconType.name();
        for (NavigationButton button : NavigationButton.values()) {
            String replacement = button.replacementIconType;
            if (replacement != null && button.isReplaced() && button.ytEnumNames.contains(name)) {
                return iconTypeNamed(iconType, replacement);
            }
        }

        return iconType;
    }

    public static Spanned replaceNavigationLabel(@NonNull Spanned sourceStyle) {
        for (NavigationButton button : NavigationButton.values()) {
            if (button.ytEnumNames.contains(lastYTNavigationEnumName) && button.isReplaced()) {
                String label = button.label;
                if (!label.isEmpty()) {
                    return Utils.newSpanUsingStylingOfAnotherSpan(sourceStyle, label);
                }
            }
        }

        return sourceStyle;
    }

    /** The constant of the enum of [sibling] with the given name, or [sibling] itself when there is none. */
    @SuppressWarnings({"unchecked", "rawtypes"})
    private static Enum<?> iconTypeNamed(@NonNull Enum<?> sibling, @NonNull String name) {
        try {
            return Enum.valueOf((Class) sibling.getDeclaringClass(), name);
        } catch (IllegalArgumentException ex) {
            Logger.printException(() -> "No icon type named " + name, ex);
            return sibling;
        }
    }

    private enum NavigationButton {
        HOME(
                List.of("TAB_HOME"),
                Settings.HIDE_NAVIGATION_HOME_BUTTON,
                "FEmusic_home"
        ),
        SAMPLES(
                List.of("TAB_SAMPLES"),
                Settings.HIDE_NAVIGATION_SAMPLES_BUTTON,
                Settings.REPLACE_NAVIGATION_SAMPLES_BUTTON,
                "FEmusic_immersive",
                "search",
                "SEARCH",
                ExtendedUtils::openSearch
        ),
        EXPLORE(
                List.of("TAB_EXPLORE"),
                Settings.HIDE_NAVIGATION_EXPLORE_BUTTON,
                "FEmusic_explore"
        ),
        LIBRARY(
                List.of(
                        "LIBRARY_MUSIC",
                        "TAB_BOOKMARK" // YouTube Music 8.24+
                ),
                Settings.HIDE_NAVIGATION_LIBRARY_BUTTON,
                "FEmusic_library_landing"
        ),
        UPGRADE(
                List.of("TAB_MUSIC_PREMIUM"),
                Settings.HIDE_NAVIGATION_UPGRADE_BUTTON,
                Settings.REPLACE_NAVIGATION_UPGRADE_BUTTON,
                "SPunlimited",
                "settings",
                "SETTINGS",
                ExtendedUtils::openSetting
        );

        private final List<String> ytEnumNames;
        private final BooleanSetting hidden;
        @Nullable
        private final BooleanSetting replace;
        @NonNull
        private final String browseId;
        @NonNull
        private final String label;
        /** The name of the icon type the tab bar draws while the button is replaced. */
        @Nullable
        private final String replacementIconType;
        @Nullable
        private final Runnable onClickAction;

        NavigationButton(@NonNull List<String> ytEnumNames, @NonNull BooleanSetting hidden,
                         @NonNull String browseId) {
            this(ytEnumNames, hidden, null, browseId, null, null, null);
        }

        NavigationButton(@NonNull List<String> ytEnumNames, @NonNull BooleanSetting hidden,
                         @Nullable BooleanSetting replace, @NonNull String browseId, @Nullable String label,
                         @Nullable String replacementIconType, @Nullable Runnable onClickAction) {
            this.ytEnumNames = ytEnumNames;
            this.hidden = hidden;
            this.replace = replace;
            this.browseId = browseId;
            this.label = label != null ? ResourceUtils.getString(label) : "";
            this.replacementIconType = replacementIconType;
            this.onClickAction = onClickAction;
        }

        private boolean isReplaced() {
            return replace != null && replace.get();
        }
    }
}
