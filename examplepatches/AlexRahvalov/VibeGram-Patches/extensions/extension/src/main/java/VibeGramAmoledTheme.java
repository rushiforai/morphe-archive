import android.app.Activity;
import android.content.Context;
import android.content.res.Configuration;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.os.Build;
import android.util.SparseArray;
import android.view.Window;
import app.vibegram.extension.settings.VibeGramDiagnostics;
import app.vibegram.extension.settings.VibeGramLog;
import app.vibegram.extension.settings.VibeGramSettingItem;
import app.vibegram.extension.settings.VibeGramSettingsCategory;
import app.vibegram.extension.settings.VibeGramSettingsRegistry;
import app.vibegram.extension.settings.VibeGramSettingsStore;
import app.vibegram.extension.settings.VibeGramStrings;
import java.util.HashMap;
import java.util.Map;
import org.telegram.ui.ActionBar.e;

/**
 * Full-app AMOLED theme runtime controller for Telegram Android 13.4.6 (build 74211).
 *
 * Registers the Level-1 "Оформление" category (opening VibeGramAppearanceGroupScreen)
 * with its "Тема" and "Состояние" sections, and shares its live AMOLED state with the
 * root screen subtitle and the "О патче" group screen.
 */
public final class VibeGramAmoledTheme implements
        VibeGramSettingItem.OnToggleListener,
        VibeGramSettingItem.ValueProvider,
        VibeGramSettingsCategory.ScreenFactory,
        VibeGramSettingsRegistry.ResetListener,
        VibeGramSettingsRegistry.ReloadListener,
        VibeGramSettingsRegistry.DiagnosticProvider {
    public static final String PREF_KEY = "amoled_theme";
    private static final boolean DEFAULT_ENABLED = true;

    private static final int PURE_BLACK = 0xFF000000;
    private static final int SECTION_CARD = 0xFF0E0E0E;
    private static final int ELEVATED_DARK = 0xFF0E0E0E;
    private static final int POPUP_DARK = 0xFF101010;
    private static final int BUBBLE_IN = 0xFF111111;
    private static final int BUBBLE_IN_SELECTED = 0xFF1D1D1D;
    private static final int SEARCH_DARK = 0xFF121212;
    private static final int CODE_DARK = 0xFF161616;
    private static final int PINNED_OVERLAY = 0xFF0A0A0A;
    private static final int ACTION_PILL = 0xFF121212;
    private static final int ACTION_PILL_PRESSED = 0xFF1E1E1E;
    private static final int UNDO_DARK = 0xFF141414;
    private static final int DIVIDER_DARK = 0xFF1A1A1A;
    private static final int SEPARATOR_DARK = 0xFF1E1E1E;
    private static final int SELECTOR_RIPPLE = 0x18FFFFFF;
    private static final int GLASS_BLACK = 0xCC000000;
    private static final int SERVICE_PILL_DARK = 0xB0121214;
    private static final int SERVICE_PILL_SELECTED = 0xCC1E1E22;

    // Neutral silver-charcoal gradient colors painted over a pure #000000 AMOLED canvas
    // when MotionBackgroundDrawable uses negative intensity (dark pattern mode).
    private static final int AMOLED_PATTERN_INTENSITY = -50;
    private static final int AMOLED_PATTERN_C1 = 0xFF424248;
    private static final int AMOLED_PATTERN_C2 = 0xFF34343A;
    private static final int AMOLED_PATTERN_C3 = 0xFF4A4A52;
    private static final int AMOLED_PATTERN_C4 = 0xFF2E2E34;

    private static final VibeGramAmoledTheme INSTANCE = new VibeGramAmoledTheme();
    private static final Object TABLE_LOCK = new Object();

    private static volatile boolean initialized;
    private static volatile boolean enabled = DEFAULT_ENABLED;
    private static volatile int[] overrides;

    private VibeGramAmoledTheme() {
    }

    public static void init(Context context) {
        if (initialized) {
            return;
        }
        initialized = true;
        VibeGramLocale.install();
        enabled = VibeGramSettingsStore.getBoolean(context, PREF_KEY, DEFAULT_ENABLED);

        VibeGramSettingsRegistry.registerPatchModule("amoled_theme");
        VibeGramSettingsRegistry.registerResetListener(INSTANCE);
        VibeGramSettingsRegistry.registerReloadListener(INSTANCE);
        VibeGramSettingsRegistry.registerDiagnosticProvider(INSTANCE);
        VibeGramSettingsRegistry.setThemeModeProvider(INSTANCE);
        VibeGramSettingsRegistry.ensureAppearanceCategory();
        VibeGramSettingsRegistry.registerSectionItem(
                VibeGramSettingsRegistry.CATEGORY_APPEARANCE,
                "vibegram_appearance_theme",
                10,
                VibeGramStrings.text("Тема", "Theme"),
                VibeGramStrings.text(
                        "Абсолютно чёрный фон (#000000), тёмные карточки и AMOLED-подложка чатов. В светлой теме Telegram отключается автоматически.",
                        "True-black (#000000) background, dark cards, and AMOLED chat wallpaper. Pauses automatically when a light Telegram theme is active."
                ),
                VibeGramSettingItem.toggle(
                        PREF_KEY,
                        VibeGramStrings.text("AMOLED-тема", "AMOLED theme"),
                        DEFAULT_ENABLED,
                        INSTANCE
                )
        );
    }

    @Override
    public void appendDiagnostics(Context context, StringBuilder sb) {
        boolean amoled = VibeGramSettingsStore.getBoolean(context, PREF_KEY, DEFAULT_ENABLED);
        sb.append('\n').append("amoled_theme: ").append(VibeGramDiagnostics.onOff(amoled));
    }

    @Override
    public e createScreen(String categoryId) {
        return new VibeGramAppearanceGroupScreen();
    }

    @Override
    public CharSequence getValue(Context context) {
        boolean active = context != null
                ? VibeGramSettingsStore.getBoolean(context, PREF_KEY, enabled)
                : enabled;
        return active
                ? "AMOLED"
                : VibeGramStrings.pick("Тема Telegram", "Telegram Theme");
    }

    @Override
    public void onToggle(Context context, boolean newValue) {
        enabled = newValue;
        applyThemeLive();
    }

    @Override
    public void onReset(Context context) {
        enabled = DEFAULT_ENABLED;
        applyThemeLive();
    }

    @Override
    public void onSettingsImported(Context context) {
        enabled = VibeGramSettingsStore.getBoolean(context, PREF_KEY, DEFAULT_ENABLED);
        applyThemeLive();
    }

    /**
     * Resolves an AMOLED color override for Theme.getColor(int, ResourcesProvider).
     * Returns 0 when no override applies (all AMOLED colors have non-zero alpha).
     */
    public static int resolveColor(int key, djb provider) {
        if (!enabled || key < 0) {
            return 0;
        }
        gjb current = hjb.I;
        if (current == null) {
            return 0;
        }
        int[] table = overrides;
        if (table == null) {
            table = loadOverrides();
        }
        if (key >= table.length) {
            return 0;
        }
        int color = table[key];
        if (color == 0) {
            return 0;
        }
        return isDark(provider, current) ? color : 0;
    }

    /**
     * Resolves an AMOLED color override for Theme.getColor(boolean[], int, boolean).
     */
    public static int resolveColorNoProvider(int key) {
        return resolveColor(key, null);
    }

    /**
     * Resolves the subtle elevated OLED card color for Telegram 13.4.6's rounded settings
     * cards (used in both Telegram Settings and VibeGram Settings) over a pure black canvas.
     */
    public static int resolveSectionCardColor(djb provider) {
        if (!enabled) {
            return 0;
        }
        gjb current = hjb.I;
        if (current == null) {
            return 0;
        }
        return isDark(provider, current) ? SECTION_CARD : 0;
    }

    /**
     * Paints the LaunchActivity window, status bar, and navigation bar pure #000000
     * during cold start when AMOLED is enabled and a dark Telegram theme (or system
     * night mode fallback before Theme initializes) is active.
     */
    public static void applyDarkSplashWindow(Activity activity) {
        if (!enabled || activity == null) {
            return;
        }
        try {
            boolean dark = isCurrentTelegramThemeDark();
            if (!dark) {
                gjb current = hjb.I;
                if (current == null) {
                    int nightMask = activity.getResources().getConfiguration().uiMode
                            & Configuration.UI_MODE_NIGHT_MASK;
                    dark = nightMask == Configuration.UI_MODE_NIGHT_YES;
                }
            }
            if (!dark) {
                return;
            }
            Window window = activity.getWindow();
            if (window == null) {
                return;
            }
            window.setBackgroundDrawable(new ColorDrawable(PURE_BLACK));
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
                window.setStatusBarColor(PURE_BLACK);
                window.setNavigationBarColor(PURE_BLACK);
            }
        } catch (Throwable t) {
            VibeGramLog.warn("amoled.applyDarkSplash", t);
        }
    }

    /**
     * Converts Telegram's dark chat MotionBackgroundDrawable (Lid7;) into a true-black
     * #000000 AMOLED canvas with a softly visible lighter pattern (negative intensity mode),
     * or pure #000000 when no pattern bitmap is attached.
     */
    public static void applyAmoledMotion(id7 motion) {
        if (!enabled || motion == null || !isCurrentTelegramThemeDark()) {
            return;
        }
        try {
            if (motion.t != null) {
                motion.s = AMOLED_PATTERN_INTENSITY;
                motion.u = true;
                motion.p(
                        true,
                        AMOLED_PATTERN_C1,
                        AMOLED_PATTERN_C2,
                        AMOLED_PATTERN_C3,
                        AMOLED_PATTERN_C4
                );
                motion.v(motion.e());
            } else {
                motion.p(true, PURE_BLACK, PURE_BLACK, PURE_BLACK, PURE_BLACK);
            }
        } catch (Throwable t) {
            VibeGramLog.warn("amoled.applyMotion", t);
        }
    }

    /**
     * Transforms chat wallpaper drawables returned by Theme.loadWallpaper / createDefaultWallpaper
     * into true-black AMOLED backgrounds while keeping light themes completely untouched.
     */
    public static Drawable applyAmoledWallpaper(Drawable drawable) {
        if (!enabled || drawable == null || !isCurrentTelegramThemeDark()) {
            return drawable;
        }
        try {
            if (drawable instanceof id7) {
                applyAmoledMotion((id7) drawable);
            } else if (drawable instanceof ColorDrawable) {
                ((ColorDrawable) drawable).setColor(PURE_BLACK);
            }
        } catch (Throwable t) {
            VibeGramLog.warn("amoled.applyWallpaper", t);
        }
        return drawable;
    }

    private static boolean isCurrentTelegramThemeDark() {
        try {
            gjb current = hjb.I;
            return current != null && current.o();
        } catch (Throwable t) {
            VibeGramLog.warn("amoled.isCurrentDark", t);
            return false;
        }
    }

    private static boolean isDark(djb provider, gjb current) {
        try {
            if (provider != null) {
                return provider.a();
            }
            return current.o();
        } catch (Throwable t) {
            VibeGramLog.warn("amoled.isDark", t);
            return false;
        }
    }

    private static void applyThemeLive() {
        try {
            gjb current = hjb.I;
            if (current != null) {
                boolean night = current == hjb.J;
                hjb.K1(current, night, current.Z, null);
                hjb.o1(true);
            }
        } catch (Throwable t) {
            VibeGramLog.warn("amoled.applyLive", t);
        }
    }

    private static int[] loadOverrides() {
        synchronized (TABLE_LOCK) {
            if (overrides != null) {
                return overrides;
            }
            int[] empty = new int[0];
            try {
                SparseArray names = cve.a();
                if (names == null || names.size() == 0) {
                    overrides = empty;
                    return empty;
                }
                Map<String, Integer> palette = buildPaletteByKeyName();
                int maxKey = 0;
                int size = names.size();
                for (int i = 0; i < size; i++) {
                    int k = names.keyAt(i);
                    if (k > maxKey) {
                        maxKey = k;
                    }
                }
                int[] table = new int[maxKey + 1];
                for (int i = 0; i < size; i++) {
                    int k = names.keyAt(i);
                    Object rawName = names.valueAt(i);
                    if (k >= 0 && rawName instanceof String) {
                        Integer color = palette.get(rawName);
                        if (color != null) {
                            table[k] = color.intValue();
                        }
                    }
                }
                overrides = table;
                return table;
            } catch (Throwable t) {
                VibeGramLog.warn("amoled.loadOverrides", t);
                return empty;
            }
        }
    }

    private static Map<String, Integer> buildPaletteByKeyName() {
        Map<String, Integer> map = new HashMap<String, Integer>(64);

        // Core pure-black canvases, bars, drawers, chat panels, and sheets
        map.put("windowBackgroundWhite", PURE_BLACK);
        map.put("windowBackgroundGray", PURE_BLACK);
        map.put("windowBackgroundUnchecked", PURE_BLACK);
        map.put("actionBarDefault", PURE_BLACK);
        map.put("actionBarDefaultArchived", PURE_BLACK);
        map.put("actionBarActionModeDefault", PURE_BLACK);
        map.put("actionBarActionModeDefaultTop", PURE_BLACK);
        map.put("chats_menuBackground", PURE_BLACK);
        map.put("chats_menuTopBackground", PURE_BLACK);
        map.put("chats_menuTopBackgroundCats", PURE_BLACK);
        map.put("chats_archivePullDownBackground", PURE_BLACK);
        map.put("chat_messagePanelBackground", PURE_BLACK);
        map.put("chat_topPanelBackground", PURE_BLACK);
        map.put("chat_emojiPanelBackground", PURE_BLACK);
        map.put("chat_wallpaper", PURE_BLACK);
        map.put("chat_wallpaper_gradient_to", PURE_BLACK);
        map.put("key_chat_wallpaper_gradient_to2", PURE_BLACK);
        map.put("key_chat_wallpaper_gradient_to3", PURE_BLACK);
        map.put("chat_compact_background", PURE_BLACK);
        map.put("chat_compact_backgroundGradient", PURE_BLACK);
        map.put("dialogBackground", PURE_BLACK);
        map.put("dialogTopBackground", PURE_BLACK);
        map.put("inappPlayerBackground", PURE_BLACK);
        map.put("player_background", PURE_BLACK);
        map.put("iv_background", PURE_BLACK);
        map.put("iv_navigationBackground", PURE_BLACK);
        map.put("voipgroup_listViewBackground", PURE_BLACK);
        map.put("voipgroup_listViewBackgroundUnscrolled", PURE_BLACK);
        map.put("voipgroup_dialogBackground", PURE_BLACK);

        // Elevated deep-OLED cards, popups, incoming bubbles, and secondary containers
        map.put("dialogBackgroundGray", ELEVATED_DARK);
        map.put("dialogSearchBackground", SEARCH_DARK);
        map.put("graySection", ELEVATED_DARK);
        map.put("table_background", ELEVATED_DARK);
        map.put("iv_backgroundGray", ELEVATED_DARK);
        map.put("actionBarDefaultSubmenuBackground", POPUP_DARK);
        map.put("chat_inBubble", BUBBLE_IN);
        map.put("chat_inBubbleSelected", BUBBLE_IN_SELECTED);
        map.put("chat_inCodeBackground", CODE_DARK);
        map.put("chat_inTableBackground", SEARCH_DARK);
        map.put("chat_inArticleCodeBackground", CODE_DARK);
        map.put("chat_serviceBackground", SERVICE_PILL_DARK);
        map.put("chat_serviceBackgroundSelected", SERVICE_PILL_SELECTED);
        map.put("chats_pinnedOverlay", PINNED_OVERLAY);
        map.put("profile_actionBackground", ACTION_PILL);
        map.put("profile_actionPressedBackground", ACTION_PILL_PRESSED);
        map.put("undo_background", UNDO_DARK);

        // Telegram 13.4.6 Liquid Glass bars
        map.put("glass_targetMainTabs", GLASS_BLACK);
        map.put("glass_targetMainTopPanel", GLASS_BLACK);

        // Hairline dividers and touch ripples
        map.put("divider", DIVIDER_DARK);
        map.put("actionBarDefaultSubmenuSeparator", SEPARATOR_DARK);
        map.put("listSelectorSDK21", SELECTOR_RIPPLE);
        map.put("actionBarDefaultSelector", SELECTOR_RIPPLE);
        map.put("actionBarDefaultArchivedSelector", SELECTOR_RIPPLE);

        return map;
    }
}
