package app.lowmist.extension.telegramx.theme;

import android.content.ComponentCallbacks;
import android.content.Context;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.os.Build;

import androidx.annotation.Nullable;
import androidx.annotation.RequiresApi;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

import app.lowmist.extension.telegramx.settings.Settings;
import app.morphe.extension.shared.Logger;
import app.morphe.extension.shared.Utils;

/**
 * Replaces the colors of the themes of the app with the colors of the wallpaper.
 * <p>
 * A theme of the app returns a color for an id. Each color has a name that is not obfuscated, and {@link #bindColors}
 * decides what it is used for. Colors that have a meaning keep their original color, such as errors, avatars, file types
 * and code. If the theme is light or dark is still decided by the theme that is selected in the app.
 * <p>
 * Called for everything that is drawn, so this must be fast.
 */
@SuppressWarnings("unused")
public final class MonetThemePatch {

    private static final boolean ENABLED = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && Settings.MONET_THEME.get();
    private static final boolean BLACK = Settings.MONET_BLACK_BACKGROUND.get();

    private static final int RGB = 0x00FFFFFF;
    private static final int ALPHA = 0xFF000000;

    /**
     * For each color id the role, or -1 to use the original color.
     */
    private static final int[] ROLES;
    /**
     * For each color id if the transparency of the original color is used.
     */
    private static final boolean[] KEEP_ALPHA;
    private static final int LIGHT_STATUS_BAR_ID;

    /**
     * The color of each role. Null if the colors must be loaded again.
     */
    @Nullable
    private static volatile int[] lightColors;
    @Nullable
    private static volatile int[] darkColors;

    static {
        int[] roles = {};
        boolean[] keepAlpha = {};
        int lightStatusBarId = -1;

        if (ENABLED) {
            try {
                Map<String, Binding> bindings = bindColors();
                Map<String, Integer> ids = getColorIds();

                int highestId = 0;
                for (int id : ids.values()) highestId = Math.max(highestId, id);
                roles = new int[highestId + 1];
                keepAlpha = new boolean[highestId + 1];
                Arrays.fill(roles, -1);

                for (Map.Entry<String, Binding> entry : bindings.entrySet()) {
                    Integer id = ids.get(entry.getKey());
                    if (id == null) {
                        // Not an error. A newer version of the app can remove a color.
                        Logger.printInfo(() -> "Unknown color: " + entry.getKey());
                        continue;
                    }
                    roles[id] = entry.getValue().role.ordinal();
                    keepAlpha[id] = entry.getValue().keepAlpha;
                }

                Integer id = getPropertyIds().get("lightStatusBar");
                if (id != null) lightStatusBarId = id;

                listenForChanges();
            } catch (Exception ex) {
                Logger.printException(() -> "Could not load the theme", ex);
            }
        }

        ROLES = roles;
        KEEP_ALPHA = keepAlpha;
        LIGHT_STATUS_BAR_ID = lightStatusBarId;
    }

    private MonetThemePatch() {
    }

    /**
     * @return The id of each color name.
     */
    private static Map<String, Integer> getColorIds() {
        throw new IllegalStateException("Modified during patching");
    }

    /**
     * @return The id of each property name. A property is something of a theme that is not a color.
     */
    private static Map<String, Integer> getPropertyIds() {
        throw new IllegalStateException("Modified during patching");
    }

    /**
     * Injection point.
     */
    public static boolean overrideColor(int colorId) {
        return colorId >= 0 && colorId < ROLES.length && ROLES[colorId] >= 0;
    }

    /**
     * Injection point. Only called if {@link #overrideColor} is true.
     *
     * @param original The color of the theme.
     * @param isDark   If the theme is dark.
     */
    public static int getColor(int original, int colorId, boolean isDark) {
        int[] colors = getColors(isDark);
        if (colors == null) return original;

        int alpha = KEEP_ALPHA[colorId] ? original & ALPHA : ALPHA;
        return alpha | colors[ROLES[colorId]];
    }

    /**
     * Injection point.
     */
    public static boolean overrideProperty(int propertyId) {
        return propertyId == LIGHT_STATUS_BAR_ID;
    }

    /**
     * Injection point. Only called if {@link #overrideProperty} is true.
     *
     * @return 1 if the icons of the status bar must be dark. The header has the color of the surface, and not the blue
     * the original icons are made for.
     */
    public static float getProperty(float original, int propertyId, boolean isDark) {
        return isDark ? 0 : 1;
    }

    @Nullable
    private static int[] getColors(boolean isDark) {
        int[] colors = isDark ? darkColors : lightColors;
        if (colors == null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            try {
                colors = loadColors(Utils.getContext(), isDark, BLACK);
                if (isDark) darkColors = colors;
                else lightColors = colors;
            } catch (Resources.NotFoundException ex) {
                Logger.printException(() -> "Could not load the colors", ex);
            }
        }
        return colors;
    }

    @RequiresApi(Build.VERSION_CODES.S)
    private static int[] loadColors(Context context, boolean isDark, boolean black) {
        MonetRole[] roles = MonetRole.values();
        int[] colors = new int[roles.length];
        for (MonetRole role : roles) {
            colors[role.ordinal()] = context.getColor(isDark ? role.dark : role.light) & RGB;
        }

        if (isDark) {
            int page = MonetRole.PAGE.ordinal();
            colors[page] = darken(colors[page]);
            if (black) {
                colors[page] = 0;
                colors[MonetRole.SURFACE.ordinal()] = 0;
            }
        }
        return colors;
    }

    /**
     * @return A color with the same tint and about half of the brightness.
     */
    static int darken(int color) {
        int red = (color >> 16 & 0xFF) * 6 / 10;
        int green = (color >> 8 & 0xFF) * 6 / 10;
        int blue = (color & 0xFF) * 6 / 10;
        return red << 16 | green << 8 | blue;
    }

    /**
     * Android changes the configuration and creates the activity again when the wallpaper changes, so it's enough to
     * load the colors again.
     */
    private static void listenForChanges() {
        Utils.getContext().getApplicationContext().registerComponentCallbacks(new ComponentCallbacks() {
            @Override
            public void onConfigurationChanged(Configuration configuration) {
                lightColors = null;
                darkColors = null;
            }

            @Override
            public void onLowMemory() {
            }
        });
    }

    private static final class Binding {
        final MonetRole role;
        final boolean keepAlpha;

        Binding(MonetRole role, boolean keepAlpha) {
            this.role = role;
            this.keepAlpha = keepAlpha;
        }
    }

    private static void bind(Map<String, Binding> bindings, MonetRole role, boolean keepAlpha, String... names) {
        for (String name : names) {
            bindings.put(name, new Binding(role, keepAlpha));
        }
    }

    /**
     * The names are in colors-and-properties.xml of the source code of Telegram X.
     */
    private static Map<String, Binding> bindColors() {
        Map<String, Binding> bindings = new HashMap<>();

        bind(bindings, MonetRole.PAGE, false,
                "background", "chatBackground", "passcode");

        bind(bindings, MonetRole.SURFACE, false,
                "filling", "overlayFilling", "headerBackground", "headerLightBackground", "headerPickerBackground",
                "chatKeyboard", "iv_chatLinkBackground");
        // These are drawn on top of the header or the chat.
        bind(bindings, MonetRole.SURFACE, true,
                "bubble_chatBackground", "previewBackground", "statusBar", "statusBarLegacy");

        bind(bindings, MonetRole.RAISED, false,
                "fillingPressed", "playerCoverPlaceholder", "circleButtonOverlay", "circleButtonChat",
                "iv_preBlockBackground", "iv_textCodeBackground", "iv_textReferenceBackground", "badgeMuted");

        bind(bindings, MonetRole.BUBBLE, false,
                "bubbleIn_background");

        bind(bindings, MonetRole.CONTAINER, false,
                "bubbleOut_background", "chatKeyboardButton", "unread", "togglerActiveBackground",
                "togglerPositiveBackground", "headerButton");

        bind(bindings, MonetRole.ON_CONTAINER, false,
                "bubbleOut_text", "bubbleOut_fillingActiveContent", "bubbleOut_blockQuoteText", "unreadText",
                "headerButtonIcon");
        bind(bindings, MonetRole.ON_CONTAINER, true,
                "bubbleOut_time", "bubbleOut_progress");

        bind(bindings, MonetRole.PRIMARY, false,
                "controlActive", "checkActive", "sliderActive", "togglerActive", "togglerPositive", "inputActive",
                "iconActive", "progress", "seekDone", "textLink", "textNeutral", "textSearchQueryHighlight",
                "inlineText", "inlineOutline", "inlineIcon",
                "circleButtonRegular", "circleButtonActive", "circleButtonTheme", "circleButtonNewChat",
                "circleButtonNewGroup", "circleButtonNewChannel", "circleButtonNewSecret",
                "headerTabActive", "headerTabActiveText", "headerBadge", "profileSectionActive",
                "profileSectionActiveContent", "introSectionActive", "playerButtonActive", "promo", "online",
                "chatSendButton", "chatListAction", "chatListVerify", "badge", "ticks", "ticksRead",
                "messageAuthor", "messageVerticalLine", "messageSwipeBackground", "blockQuoteLine", "waveformActive",
                "file", "snackbarUpdate",
                "bubbleIn_progress", "bubbleIn_textLink", "bubbleIn_blockQuoteLine",
                "bubbleOut_textLink", "bubbleOut_inlineText", "bubbleOut_inlineOutline", "bubbleOut_inlineIcon",
                "bubbleOut_messageAuthor", "bubbleOut_chatVerticalLine", "bubbleOut_blockQuoteLine", "bubbleOut_ticks",
                "bubbleOut_ticksRead", "bubbleOut_waveformActive", "bubbleOut_file",
                "iv_textLink", "iv_textMarkedLink", "iv_blockQuoteLine",
                "notification", "notificationLink", "notificationPlayer");
        bind(bindings, MonetRole.PRIMARY, true,
                "textSelectionHighlight", "textLinkPressHighlight", "fillingActive", "messageSelection",
                "bubble_messageSelection", "bubble_messageSelectionNoWallpaper",
                "bubbleIn_textLinkPressHighlight", "bubbleIn_fillingActive",
                "bubbleOut_textLinkPressHighlight", "bubbleOut_fillingActive",
                "iv_textLinkPressHighlight", "iv_textMarkedLinkPressHighlight");

        bind(bindings, MonetRole.ON_PRIMARY, false,
                "controlContent", "checkContent", "inlineContentActive", "togglerPositiveContent", "badgeText",
                "circleButtonRegularIcon", "circleButtonActiveIcon", "circleButtonThemeIcon", "circleButtonNewChatIcon",
                "circleButtonNewGroupIcon", "circleButtonNewChannelIcon", "circleButtonNewSecretIcon",
                "fileContent", "bubbleOut_fileContent", "messageSwipeContent", "promoContent", "snackbarUpdateText",
                "snackbarUpdateAction");

        bind(bindings, MonetRole.TEXT, false,
                "text", "headerText", "headerIcon", "headerLightText", "headerLightIcon", "headerPickerText", "icon",
                "playerButton", "fillingActiveContent", "blockQuoteText", "badgeMutedText", "passcodeText",
                "passcodeIcon", "statusBarContent", "statusBarLegacyContent",
                "bubbleIn_text", "bubbleIn_fillingActiveContent", "bubbleIn_blockQuoteText",
                "iv_text", "iv_header", "iv_pageTitle", "iv_blockQuote", "iv_pullQuote", "iv_textReference",
                "iv_textCode", "iv_icon", "ivHeader", "ivHeaderIcon");
        bind(bindings, MonetRole.TEXT, true,
                "headerTabInactiveText");

        bind(bindings, MonetRole.SECONDARY_TEXT, false,
                "textLight", "textPlaceholder", "background_text", "background_textLight", "background_icon",
                "iconLight", "controlInactive", "inputInactive", "chatListIcon", "chatListMute",
                "circleButtonOverlayIcon", "circleButtonChatIcon", "bubbleIn_time",
                "iv_caption", "iv_pageAuthor", "iv_pageFooter", "iv_pageSubtitle");

        bind(bindings, MonetRole.OUTLINE, false,
                "separator", "chatSeparator", "sliderInactive", "seekEmpty", "togglerInactive",
                "togglerInactiveBackground", "introSection", "waveformInactive", "bubbleOut_waveformInactive",
                "bubbleIn_separator", "bubbleIn_outline", "bubbleOut_separator", "bubbleOut_outline", "iv_separator");
        bind(bindings, MonetRole.OUTLINE, true,
                "bubble_chatSeparator", "shareSeparator", "bubbleIn_pressed", "bubbleOut_pressed");

        return bindings;
    }
}
