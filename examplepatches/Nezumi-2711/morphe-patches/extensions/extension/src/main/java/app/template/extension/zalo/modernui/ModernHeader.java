package app.template.extension.zalo.modernui;

import android.content.Context;
import android.text.TextUtils;
import android.util.AttributeSet;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.Map;
import java.util.WeakHashMap;

import app.template.extension.zalo.buglog.NezumiLog;
import app.template.extension.zalo.buglog.Patch;
import app.template.extension.zalo.settings.NezumiPrefs;
import app.template.extension.zalo.ui.ZaloUi;

/**
 * Modern main-screen header: flat theme background, the Zalo wordmark on
 * Messages and the tab name elsewhere, and a search pill under the title row on Messages and
 * Contacts that folds away once the list scrolls and comes back at the top.
 *
 * <p>Hooks, all on the main thread:
 * <ul>
 *   <li>{@link #install} at the end of MainTabView's onCreateView: adds the background (below the
 *   ActionBar) and the search row (above it) to MainTabFrameLayout.</li>
 *   <li>{@link #pagerHeight} in MainTabFrameLayout.onMeasure (through {@link MainScreen}): the
 *   pager gets the action bar height back and is shifted up by it, so content can scroll behind the
 *   header; each page is padded down by the header height instead.</li>
 *   <li>{@link #restyleSearchBox} at the end of SearchSettingView.f6: the Settings search box built in
 *   code for a blue header takes the white header's colors ({@link SearchBoxStyle}).</li>
 *   <li>{@link #defaultLightStatusBar} where the launcher picks the default status bar icons
 *   (through {@link MainScreen}): dark icons over the light header.</li>
 * </ul>
 * Zalo builds the title row itself (C5: search button + MainTabSearchBar in a LinearLayout); it is
 * rearranged on the first layout pass after it exists. The search pill and the moved search button
 * only call the original button's click, so search opens exactly as before. Whether a screen is
 * modernised is decided once, when it is created; every hook is a no-op for other screens.
 */
public final class ModernHeader {
    private ModernHeader() { }

    private static final String TAG = "ModernHeader";

    /** Page kinds: only Messages and Contacts get the search pill; Messages shows the wordmark. */
    static final int KIND_OTHER = 0;
    static final int KIND_MESSAGES = 1;
    static final int KIND_CONTACTS = 2;

    private static final Map<View, ModernHeaderScreen> SCREENS = new WeakHashMap<>();

    // ==================== pure logic ====================

    /** The pill shows on a pill page while its list is at the top (or the page does not scroll behind the header). */
    static boolean showPill(int kind, boolean listAtTop) {
        return kind != KIND_OTHER && listAtTop;
    }

    /** Header background height: the action bar plus the shown part ({@code 0..1}) of the pill row. */
    static int headerHeight(int bar, int pillRow, float shown) {
        return bar + Math.round(pillRow * Math.max(0f, Math.min(1f, shown)));
    }

    /** Top padding a page's content needs to start below the header. */
    static int overlap(int bar, int pillRow, int kind) {
        return bar + (kind == KIND_OTHER ? 0 : pillRow);
    }

    // ==================== hooks ====================

    /** Set once the main screen hook has run: the patch is in this build. */
    private static volatile boolean patched;

    /** Pages built by Nezumi (settings and its sub-pages) take the flat header too while it is on. */
    public static boolean pagesUseFlatHeader(Context context) {
        return patched && NezumiPrefs.modernUi(context);
    }

    /** End of MainTabView.onCreateView; {@code root} is the inflated MainTabFrameLayout. */
    public static void install(View root) {
        try {
            patched = true;
            if (!(root instanceof ViewGroup) || SCREENS.containsKey(root)) return;
            Context context = root.getContext();
            if (!NezumiPrefs.modernUi(context)) return;
            ViewGroup frame = (ViewGroup) root;
            View bar = HeaderViews.directChild(frame, HeaderViews.id(root, "zalo_action_bar"));
            View pager = HeaderViews.directChild(frame, HeaderViews.id(root, "pager"));
            if (!(bar instanceof ViewGroup) || pager == null) {
                NezumiLog.w(Patch.MODERN_UI, TAG, "action bar or pager not found, keeping the original header");
                return;
            }
            ModernHeaderScreen screen = new ModernHeaderScreen(frame, (ViewGroup) bar, pager);
            screen.install();
            SCREENS.put(root, screen);
        } catch (RuntimeException | LinkageError failure) {
            NezumiLog.e(Patch.MODERN_UI, TAG, "install failed, keeping the original header", failure);
        }
    }

    /**
     * MessagesView.J7: Zalo re-pads its list to the label tab height on every tab update. A list this
     * header pads keeps the header's share on top, so it does not jump up for a frame and back.
     */
    public static void messagesListPadding(View list, int left, int top, int right, int bottom) {
        try {
            for (ModernHeaderScreen screen : SCREENS.values()) {
                if (screen.pages.repad(list, left, top, right, bottom)) return;
            }
        } catch (RuntimeException | LinkageError failure) {
            NezumiLog.swallowedOnce(Patch.MODERN_UI, TAG, "list padding passthrough failed", failure);
        }
        list.setPadding(left, top, right, bottom);
    }

    /** MainTabFrameLayout.onMeasure: a modernised screen's pager also covers the action bar. */
    public static int pagerHeight(View frame, int height) {
        ModernHeaderScreen screen = SCREENS.get(frame);
        return screen == null ? height : height + screen.pagerExtra();
    }

    /** Launcher default (no explicit request): dark status bar icons while a light modern header is shown. */
    public static boolean defaultLightStatusBar(boolean original) {
        try {
            for (ModernHeaderScreen screen : new ArrayList<>(SCREENS.values())) {
                if (screen.wantsLightStatusBar()) return true;
            }
        } catch (RuntimeException | LinkageError failure) {
            NezumiLog.swallowedOnce(Patch.MODERN_UI, TAG, "status bar default failed", failure);
        }
        return original;
    }

    // ==================== secondary-screen headers ====================

    /** ZdsActionBar backgroundType / actionbarType enum values (a2w.BLUE, b2w.WEB_TYPE). */
    private static final int ZDS_BLUE_BACKGROUND = 0;
    private static final int ZDS_WEB_TYPE = 1;

    /**
     * End of ZdsActionBar(Context, AttributeSet): Zalo's own white header style for a blue header
     * inflated from a layout (settings, profile and other sub-screens), or 0 to keep it. Headers built
     * in code pass no attributes and stay as they are: the chat screen's header is left alone for now.
     * The patch applies the style with ZdsActionBar's restyle method, then calls {@link #restyleZdsButtons}.
     */
    public static int zdsHeaderStyle(View bar, AttributeSet attrs) {
        try {
            if (attrs == null) return 0;
            Context context = bar.getContext();
            if (!NezumiPrefs.modernUi(context)) return 0;
            if ((Integer) bar.getClass().getMethod("getBackgroundType").invoke(bar) != ZDS_BLUE_BACKGROUND) return 0;
            int actionBarType = (Integer) bar.getClass().getMethod("getActionBarType").invoke(bar);
            String name = actionBarType == ZDS_WEB_TYPE ? "WhiteZdsActionBar.WebType" : "WhiteZdsActionBar.AppType";
            return context.getResources().getIdentifier(name, "style", context.getPackageName());
        } catch (ReflectiveOperationException | RuntimeException | LinkageError failure) {
            NezumiLog.swallowedOnce(Patch.MODERN_UI, TAG, "sub-screen header style failed", failure);
            return 0;
        }
    }

    /**
     * The back and trailing buttons already made from the blue style keep its white icons; they take
     * the white header's button styles here. Only existing buttons: the getters create missing ones.
     */
    public static void restyleZdsButtons(View bar) {
        try {
            Context context = bar.getContext();
            String[][] buttons = {
                { "actionbar_btn_leading", "setLeadingButtonStyle" },
                { "actionbar_btn_trailing_1", "setTrailingButton1Style" },
                { "actionbar_btn_trailing_2", "setTrailingButton2Style" },
                { "actionbar_btn_trailing_3", "setTrailingButton3Style" },
            };
            for (String[] button : buttons) {
                View view = bar.findViewById(HeaderViews.id(bar, button[0]));
                if (view == null) continue;
                boolean text = view instanceof TextView && !TextUtils.isEmpty(((TextView) view).getText());
                int style = context.getResources().getIdentifier(
                    text ? "ButtonLarge.Tertiary" : "ButtonLarge.TertiaryNeutral", "style", context.getPackageName());
                if (style != 0) bar.getClass().getMethod(button[1], int.class).invoke(bar, style);
            }
        } catch (ReflectiveOperationException | RuntimeException | LinkageError failure) {
            NezumiLog.swallowedOnce(Patch.MODERN_UI, TAG, "sub-screen header buttons failed", failure);
        }
    }

    /**
     * End of SearchSettingView.f6 (the Settings search screen builds its white-on-blue search box in code
     * after the header was restyled white): recolors the box for the white header. {@code view} is the
     * SearchSettingView.
     */
    public static void restyleSearchBox(Object view) {
        try {
            SearchBoxStyle.restyle(view);
        } catch (ReflectiveOperationException | RuntimeException | LinkageError failure) {
            NezumiLog.swallowedOnce(Patch.MODERN_UI, TAG, "settings search box style failed", failure);
        }
    }

    /** The flat header's fill: Zalo's primary background, opaque (shared with the chat header). */
    static int surfaceColor(Context context, boolean dark) {
        return ZaloUi.attrColor(context, "PrimaryBackgroundColor", dark ? 0xFF121212 : 0xFFFFFFFF) | 0xFF000000;
    }
}
