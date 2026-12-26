package app.zaxor.extension.zalo.navigation;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNotSame;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.ColorStateList;
import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffColorFilter;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import app.zaxor.extension.zalo.appearance.ChatTextColor;
import app.zaxor.extension.zalo.messages.InboxFilter;
import app.zaxor.extension.zalo.navigation.liquidglass.LiquidGlassView;
import app.zaxor.extension.zalo.settings.ZaxorPrefs;
import app.zaxor.extension.zalo.ui.ZaloUi;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.android.controller.ActivityController;
import org.robolectric.annotation.Config;
import org.robolectric.shadows.ShadowLooper;
import org.robolectric.util.ReflectionHelpers;

/**
 * When the chat header and composer are styled directly (the glass strips are not installed), the
 * glass sets no elevation on them: the composer is a direct child of Zalo's {@code ChatFrameLayout},
 * and a raised child draws above the compose panel with the gallery picker that comes after it.
 * The header keeps the elevation Zalo gives it, and the search bar is still raised. In a test,
 * Zalo's view ids do not resolve, so the strips are never installed and the direct styling always
 * runs.
 */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 35)
public class ChatScreenGlassElevationRobolectricTest {
    /** Found by class-name suffix, like Zalo's header (a {@code LinearLayout}). */
    public static final class ZdsActionBar extends LinearLayout {
        public ZdsActionBar(Context context) { super(context); }
    }

    /** Found by class-name suffix, like Zalo's composer (a {@code FrameLayout}). */
    public static final class ChatInputBar extends FrameLayout {
        public ChatInputBar(Context context) { super(context); }
    }

    public static class ClassicTabs extends FrameLayout {
        public final TextView[] c;
        public final View k;
        public final View e;

        public ClassicTabs(Context context) {
            super(context);
            c = new TextView[] { new TextView(context) };
            k = new View(context);
            e = new View(context);
        }
    }

    public static final class ClassicTabsWithScroll extends ClassicTabs {
        public final View d;

        public ClassicTabsWithScroll(Context context) {
            super(context);
            d = new View(context);
        }
    }

    private ActivityController<Activity> controller;
    private Activity activity;
    private ViewGroup root;
    private ZdsActionBar header;
    private ChatInputBar composer;
    private Drawable headerBackground;
    private Drawable composerBackground;
    private float zaloHeaderElevation;

    @Test
    public void switchingDockStylePreservesIndependentPreferences() {
        SharedPreferences prefs = ZaxorPrefs.of(activity);
        prefs.edit()
            .putBoolean(ZaxorPrefs.LIQUID_GLASS_NAV, false)
            .putBoolean(ZaxorPrefs.LIQUID_GLASS_DROP, false)
            .putBoolean(ZaxorPrefs.LIQUID_GLASS_DRAG, false)
            .putBoolean(ZaxorPrefs.LIQUID_GLASS_PRESS, false)
            .putBoolean(ZaxorPrefs.LIQUID_GLASS_HIDE_TAB_LABELS, true)
            .apply();

        LiquidGlassNav.applyDesignStyle(activity, LiquidGlassNav.DESIGN_STYLE_ANDROID18_M3);
        assertTrue(LiquidGlassNav.isAndroid18M3Style(activity));
        assertEquals(LiquidGlassNav.GlassConfig.PRESET_ANDROID18_M3,
            LiquidGlassNav.GlassConfig.fromPrefs(activity).preset());

        LiquidGlassNav.applyDesignStyle(activity, LiquidGlassNav.DESIGN_STYLE_IOS27_GLASS);
        assertFalse(LiquidGlassNav.isAndroid18M3Style(activity));
        assertEquals(LiquidGlassNav.GlassConfig.PRESET_IOS27_RC,
            LiquidGlassNav.GlassConfig.fromPrefs(activity).preset());
        assertFalse(LiquidGlassNav.isEnabled(activity));
        assertFalse(prefs.getBoolean(ZaxorPrefs.LIQUID_GLASS_DROP, true));
        assertFalse(prefs.getBoolean(ZaxorPrefs.LIQUID_GLASS_DRAG, true));
        assertFalse(prefs.getBoolean(ZaxorPrefs.LIQUID_GLASS_PRESS, true));
        assertTrue(prefs.getBoolean(ZaxorPrefs.LIQUID_GLASS_HIDE_TAB_LABELS, false));
    }

    @Test
    public void malformedDockStyleFallsBackToLiquidGlassWithoutWriting() {
        SharedPreferences prefs = ZaxorPrefs.of(activity);
        prefs.edit().putString(ZaxorPrefs.UI_DESIGN_STYLE, "legacy").apply();
        assertEquals(LiquidGlassNav.DESIGN_STYLE_IOS27_GLASS, LiquidGlassNav.designStyle(activity));
        assertEquals("legacy", prefs.getString(ZaxorPrefs.UI_DESIGN_STYLE, ""));
        prefs.edit().putInt(ZaxorPrefs.UI_DESIGN_STYLE, 99).apply();
        assertEquals(LiquidGlassNav.DESIGN_STYLE_IOS27_GLASS, LiquidGlassNav.designStyle(activity));
        assertEquals(99, prefs.getInt(ZaxorPrefs.UI_DESIGN_STYLE, 0));
    }

    @Test
    public void classicSearchKeepsNativeTabsWhenScrollFieldIsMissing() {
        ClassicTabs tabs = new ClassicTabs(activity);
        ColorDrawable tabsBackground = new ColorDrawable(0xFF112233);
        ColorDrawable rowBackground = new ColorDrawable(0xFF445566);
        tabs.setBackground(tabsBackground);
        tabs.e.setBackground(rowBackground);
        tabs.k.setAlpha(0.8f);
        tabs.setLayoutParams(new FrameLayout.LayoutParams(320, 92));

        SearchScreenGlass.installTabs(tabs, new View(activity));

        assertEquals(0.8f, tabs.k.getAlpha(), 0f);
        assertSame(tabsBackground, tabs.getBackground());
        assertSame(rowBackground, tabs.e.getBackground());
        assertEquals(92, tabs.getLayoutParams().height);
        assertEquals(0, tabs.getChildCount());
    }

    @Test
    public void compatibleClassicSearchInstallsOneLens() {
        ClassicTabsWithScroll tabs = new ClassicTabsWithScroll(activity);
        View pager = new View(activity);

        SearchScreenGlass.installTabs(tabs, pager);
        SearchScreenGlass.installTabs(tabs, pager);

        assertEquals(0f, tabs.k.getAlpha(), 0f);
        assertEquals(View.OVER_SCROLL_NEVER, tabs.d.getOverScrollMode());
        assertEquals(1, tabs.getChildCount());
    }

    @Test
    public void classicSearchRestoresOwnedTabStylesAndLeavesHostUpdatesAlone() {
        ClassicTabsWithScroll tabs = new ClassicTabsWithScroll(activity);
        View pager = new View(activity);
        Drawable original = new ColorDrawable(0xFF112233);
        Drawable updated = new ColorDrawable(0xFF445566);
        tabs.setBackground(original);
        tabs.k.setAlpha(0.8f);
        tabs.d.setOverScrollMode(View.OVER_SCROLL_ALWAYS);
        tabs.setLayoutParams(new FrameLayout.LayoutParams(320, 92));

        SearchScreenGlass.TabStyle style = SearchScreenGlass.installTabs(tabs, pager);
        assertNotNull(style);
        assertEquals(92, tabs.getLayoutParams().height);
        tabs.e.setBackground(updated);
        style.restore();
        style.restore();

        assertSame(original, tabs.getBackground());
        assertSame(updated, tabs.e.getBackground());
        assertEquals(0.8f, tabs.k.getAlpha(), 0f);
        assertEquals(View.OVER_SCROLL_ALWAYS, tabs.d.getOverScrollMode());
        assertEquals(92, tabs.getLayoutParams().height);
        assertEquals(0, tabs.getChildCount());
        SearchScreenGlass.installTabs(tabs, pager);
        assertEquals(1, tabs.getChildCount());
        assertEquals(92, tabs.getLayoutParams().height);
    }

    @Test
    public void searchHeaderKeepsLatestHostBackgroundAndRelativePadding() {
        View headerView = new View(activity);
        View editorView = new View(activity);
        Drawable before = new ColorDrawable(0xFF112233);
        Drawable themeUpdate = new ColorDrawable(0xFF445566);
        Drawable hostOverride = new ColorDrawable(0xFF778899);
        headerView.setBackground(before);
        headerView.setPaddingRelative(5, 6, 7, 8);
        editorView.setBackground(new ColorDrawable(0xFF112233));
        SearchScreenGlass.SearchBackgrounds backgrounds = new SearchScreenGlass.SearchBackgrounds();

        backgrounds.clear(headerView);
        backgrounds.clear(editorView);
        assertNull(headerView.getBackground());
        headerView.setBackground(themeUpdate);
        backgrounds.clear(headerView);
        backgrounds.clear(headerView);
        editorView.setBackground(hostOverride);
        backgrounds.restore();
        backgrounds.restore();

        assertSame(themeUpdate, headerView.getBackground());
        assertSame(hostOverride, editorView.getBackground());
        assertTrue(headerView.isPaddingRelative());
        assertEquals(5, headerView.getPaddingStart());
        assertEquals(7, headerView.getPaddingEnd());
    }

    @Test
    public void composerEditorRestoresStockGeometryWithoutAccumulatingPadding() {
        TextView editor = new TextView(activity);
        editor.setPadding(5, 6, 7, 8);
        editor.setCursorVisible(false);
        View scroller = new View(activity);
        scroller.setOverScrollMode(View.OVER_SCROLL_ALWAYS);
        ChatScreenGlass.ComposerEditorStyle style = new ChatScreenGlass.ComposerEditorStyle(editor, scroller);

        style.apply();
        int glassStart = editor.getPaddingStart();
        assertTrue(glassStart > 5);
        assertFalse(editor.isCursorVisible());
        assertEquals(View.OVER_SCROLL_NEVER, scroller.getOverScrollMode());
        style.apply();
        assertEquals(glassStart, editor.getPaddingStart());
        style.restore();
        style.restore();

        assertFalse(editor.isPaddingRelative());
        assertFalse(editor.isCursorVisible());
        assertEquals(5, editor.getPaddingLeft());
        assertEquals(7, editor.getPaddingRight());
        assertEquals(View.OVER_SCROLL_ALWAYS, scroller.getOverScrollMode());
        style.apply();
        assertEquals(glassStart, editor.getPaddingStart());
        style.restore();
    }

    @Test
    public void composerEditorRetainsNewHostPaddingAndOverscroll() {
        TextView editor = new TextView(activity);
        editor.setPaddingRelative(4, 5, 6, 7);
        View scroller = new View(activity);
        scroller.setOverScrollMode(View.OVER_SCROLL_ALWAYS);
        ChatScreenGlass.ComposerEditorStyle style = new ChatScreenGlass.ComposerEditorStyle(editor, scroller);

        style.apply();
        editor.setPaddingRelative(editor.getPaddingStart(), 13, 47, 17);
        scroller.setOverScrollMode(View.OVER_SCROLL_IF_CONTENT_SCROLLS);
        style.restore();
        assertTrue(editor.isPaddingRelative());
        assertEquals(4, editor.getPaddingStart());
        assertEquals(13, editor.getPaddingTop());
        assertEquals(47, editor.getPaddingEnd());
        assertEquals(17, editor.getPaddingBottom());
        assertEquals(View.OVER_SCROLL_IF_CONTENT_SCROLLS, scroller.getOverScrollMode());
    }

    @Test
    public void composerActionsRestoreOriginalWidthAndTranslation() {
        View voice = new View(activity);
        LinearLayout.LayoutParams nativeParams = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, 72);
        nativeParams.setMarginStart(9);
        voice.setLayoutParams(nativeParams);
        voice.setTranslationX(2.5f);
        View send = new View(activity);
        send.setTranslationX(-3f);
        ChatScreenGlass.ComposerActionStyle style = new ChatScreenGlass.ComposerActionStyle();

        style.compact(voice, send);
        assertTrue(nativeParams.width > 0);
        assertEquals(9, nativeParams.getMarginStart());
        style.shift(voice, 8);
        style.shift(voice, 8);
        assertEquals(10.5f, voice.getTranslationX(), 0f);
        style.shift(send, 6);
        assertEquals(2.5f, voice.getTranslationX(), 0f);
        assertEquals(3f, send.getTranslationX(), 0f);
        style.compact(send);
        assertEquals(ViewGroup.LayoutParams.WRAP_CONTENT, nativeParams.width);
        style.restore();
        assertEquals(-3f, send.getTranslationX(), 0f);
    }

    /** A padded mic narrowed to 40dp would have almost no room left for its icon. */
    @Test
    public void composerActionsKeepRoomForPaddedIcons() {
        ImageView voice = new ImageView(activity);
        ColorDrawable icon = new ColorDrawable(0xFFFFFFFF) {
            @Override public int getIntrinsicWidth() { return 72; }
        };
        voice.setImageDrawable(icon);
        voice.setPadding(51, 0, 51, 0);
        voice.setLayoutParams(new LinearLayout.LayoutParams(400, 60));

        new ChatScreenGlass.ComposerActionStyle().compact(voice);

        int room = voice.getLayoutParams().width - voice.getPaddingLeft() - voice.getPaddingRight();
        assertTrue("icon squeezed to " + room + "px", room >= 72);
    }

    @Test
    public void composerActionsDoNotUndoHostRebinding() {
        View button = new View(activity);
        button.setLayoutParams(new LinearLayout.LayoutParams(120, 60));
        ChatScreenGlass.ComposerActionStyle style = new ChatScreenGlass.ComposerActionStyle();
        style.compact(button);
        style.shift(button, 10);
        LinearLayout.LayoutParams newParams = new LinearLayout.LayoutParams(96, 53);
        button.setLayoutParams(newParams);
        button.setTranslationX(21f);

        style.restore();
        assertSame(newParams, button.getLayoutParams());
        assertEquals(96, newParams.width);
        assertEquals(21f, button.getTranslationX(), 0f);
    }

    @Test
    public void chatHeaderRestoresOwnedTextAndLeavesNewHostStylingAlone() {
        TextView title = new TextView(activity);
        ColorStateList stockTitle = ColorStateList.valueOf(0xff784626);
        title.setTextColor(stockTitle);
        title.setShadowLayer(3f, 1f, 2f, 0xFF224466);
        ImageView icon = new ImageView(activity);
        icon.setImageDrawable(new ColorDrawable(0xFFFFFFFF));
        ColorFilter stockFilter = new PorterDuffColorFilter(0xFF135790, PorterDuff.Mode.SRC_IN);
        ColorFilter hostUpdate = new PorterDuffColorFilter(0xFF246801, PorterDuff.Mode.SRC_IN);
        icon.setColorFilter(stockFilter);
        ChatScreenGlass.HeaderGlassStyle style = new ChatScreenGlass.HeaderGlassStyle();

        style.title(title, 2f, false);
        style.tint(icon, 0xff121314);
        assertNotSame(stockTitle, title.getTextColors());
        assertNotSame(stockFilter, icon.getColorFilter());
        assertEquals(1.5f, title.getShadowRadius(), 0f);
        style.restore();
        assertSame(stockTitle, title.getTextColors());
        assertSame(stockFilter, icon.getColorFilter());
        assertEquals(3f, title.getShadowRadius(), 0f);
        assertEquals(1f, title.getShadowDx(), 0f);
        assertEquals(2f, title.getShadowDy(), 0f);

        style.title(title, 2f, false);
        style.tint(icon, 0xff121314);
        title.setShadowLayer(6f, 4f, 2f, 0xFFAACCEE);
        icon.setColorFilter(hostUpdate);
        style.restore();
        assertEquals(6f, title.getShadowRadius(), 0f);
        assertSame(hostUpdate, icon.getColorFilter());
    }

    @Test
    public void v3SearchGlassTracksAllTabsWithoutReplacingHostActions() {
        FrameLayout host = new FrameLayout(activity);
        LinearLayout row = new LinearLayout(activity);
        host.addView(row);
        for (int i = 0; i < 4; i++) row.addView(new View(activity));
        SearchScreenGlass.SearchTabPieces pieces = new SearchScreenGlass.SearchTabPieces(row, host);
        host.addView(pieces, 0);
        assertEquals(4, pieces.getChildCount());

        View contacts = new View(activity);
        row.addView(contacts);
        int[] clicks = {0};
        contacts.setOnClickListener(view -> clicks[0]++);
        contacts.setSelected(true);
        pieces.layout(0, 0, 400, 64);
        pieces.onPreDraw();
        assertEquals(5, pieces.getChildCount());
        assertSame(row, contacts.getParent());
        assertTrue(contacts.isSelected());
        assertTrue(contacts.performClick());
        assertEquals(1, clicks[0]);

        row.removeViewAt(0);
        pieces.onPreDraw();
        assertEquals(4, pieces.getChildCount());
        assertEquals(4, row.getChildCount());
    }

    @Test
    public void searchTextRestoresStatefulColorsWithoutOverwritingHostTheme() {
        TextView editor = new TextView(activity);
        ColorStateList stockText = new ColorStateList(
            new int[][] { new int[] { android.R.attr.state_focused }, new int[0] },
            new int[] { 0xFF112233, 0xFF445566 });
        ColorStateList stockHint = ColorStateList.valueOf(0xFF778899);
        ColorStateList themeHint = ColorStateList.valueOf(0xFF123456);
        editor.setTextColor(stockText);
        editor.setHintTextColor(stockHint);
        SearchScreenGlass.SearchTextColors colors = new SearchScreenGlass.SearchTextColors();

        colors.setText(editor, 0xFF010203);
        colors.setText(editor, 0xFF030201);
        colors.setHint(editor, 0xFF112233);
        editor.setHintTextColor(themeHint);
        colors.restore();
        colors.restore();

        assertSame(stockText, editor.getTextColors());
        assertSame(themeHint, editor.getHintTextColors());
    }

    @Before
    public void setUp() {
        // The simulated host hook is process-wide; Robolectric can reuse the sandbox.
        ReflectionHelpers.setStaticField(ChatBubbleGlass.class, "chatHookSeen", false);
        controller = Robolectric.buildActivity(Activity.class).setup();
        activity = controller.get();
    }

    @After
    public void tearDown() {
        // Detaches this test's views, so later refreshes skip them.
        controller.pause().stop().destroy();
        ReflectionHelpers.setStaticField(ChatBubbleGlass.class, "chatHookSeen", false);
    }

    /** A chat root like Zalo's: the header in its own wrapper, raised by Zalo, then the composer. */
    private void buildChat(boolean withChatList) {
        root = new FrameLayout(activity);
        if (withChatList) {
            root.addView(new ScrollView(activity), new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        }
        FrameLayout headerWrapper = new FrameLayout(activity);
        header = new ZdsActionBar(activity);
        headerBackground = new ColorDrawable(0xFFFFFFFF);
        header.setBackground(headerBackground);
        // Zalo uses 3dp; 2dp is a value the glass never sets, so a raised header would show.
        zaloHeaderElevation = ZaloUi.px(activity, 2);
        header.setElevation(zaloHeaderElevation);
        headerWrapper.addView(header, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 120));
        root.addView(headerWrapper);
        composer = new ChatInputBar(activity);
        composerBackground = new ColorDrawable(0xFFF0F0F0);
        composer.setBackground(composerBackground);
        root.addView(composer, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 140));
        root.addView(new FrameLayout(activity)); // the compose panel that holds the gallery picker
        activity.setContentView(root);
    }

    private void attachChat() {
        ChatScreenGlass.attachChat(root);
        ShadowLooper.idleMainLooper();
    }

    private void refreshAll() {
        ChatScreenGlass.refreshAll(activity);
        ShadowLooper.idleMainLooper();
    }

    private void turnGlassOn() {
        assertTrue(ZaxorPrefs.of(activity).edit()
            .putBoolean(ZaxorPrefs.LIQUID_GLASS_NAV, true)
            .putBoolean(ZaxorPrefs.CHAT_SCREEN_GLASS, true)
            .commit());
    }

    private void turnGlassOff() {
        ZaxorPrefs.of(activity).edit().putBoolean(ZaxorPrefs.CHAT_SCREEN_GLASS, false).commit();
    }

    @Test
    public void glassSurfacesInheritTheDockAndRespectSavedOverridesAndPause() {
        SharedPreferences prefs = ZaxorPrefs.of(activity);
        // Robolectric uses the unpatched extension: the suite's baked default is absent.
        assertFalse(LiquidGlassNav.isEnabled(activity));
        assertFalse(InboxFilter.isGlassBarEnabled(activity));
        assertFalse(ChatBubbleGlass.isEnabled(activity));

        assertTrue(prefs.edit().putBoolean(ZaxorPrefs.LIQUID_GLASS_NAV, true).commit());
        assertTrue(LiquidGlassNav.isFullBleedEnabled(activity));
        assertTrue(ChatScreenGlass.isChatScreenGlassEnabled(activity));
        assertTrue(ChatScreenGlass.isStatusBarGlassEnabled(activity));
        assertTrue(InboxFilter.isGlassBarEnabled(activity));
        assertFalse(ChatScreenGlass.isSoftBlurEnabled(activity));
        assertFalse(LiquidGlassNav.isDockX0rShortcutEnabled(activity));
        assertFalse(ChatBubbleGlass.isEnabled(activity));

        assertTrue(prefs.edit().putBoolean(ZaxorPrefs.CHAT_BUBBLE_GLASS, true).commit());
        ChatTextColor.syncFromPrefs(activity);
        assertFalse("An imported preference must not activate an unhooked patch",
            ChatTextColor.isBubbleGlassCachedEnabled());
        assertFalse(ChatBubbleGlass.isEnabled(activity));

        ChatScreenGlass.attachChat(new View(activity));
        assertTrue(prefs.edit()
            .putBoolean(ZaxorPrefs.INBOX_FILTER_GLASS, false)
            .putBoolean(ZaxorPrefs.MASTER_PAUSE, true).commit());
        assertFalse(LiquidGlassNav.isFullBleedEnabled(activity));
        assertFalse(ChatScreenGlass.isStatusBarGlassEnabled(activity));
        assertFalse(ChatBubbleGlass.isEnabled(activity));

        assertTrue(prefs.edit().putBoolean(ZaxorPrefs.MASTER_PAUSE, false).commit());
        assertTrue(ChatBubbleGlass.isEnabled(activity));
        assertFalse(InboxFilter.isGlassBarEnabled(activity));
        assertTrue(prefs.edit().putBoolean(ZaxorPrefs.LIQUID_GLASS_FULL_BLEED, false).commit());
        assertTrue(LiquidGlassNav.isEnabled(activity));
        assertFalse(LiquidGlassNav.isFullBleedEnabled(activity));
        assertTrue(prefs.edit().putBoolean(ZaxorPrefs.LIQUID_GLASS_NAV, false).commit());
        assertTrue(ChatBubbleGlass.isEnabled(activity));
        assertFalse(ChatScreenGlass.isChatScreenGlassEnabled(activity));
    }

    private static boolean hasGlassUnderlay(ViewGroup parent) {
        return parent.getChildCount() > 0 && parent.getChildAt(0) instanceof LiquidGlassView;
    }

    @Test
    public void composerIsNotRaisedWhenStyledWithADrawable() {
        turnGlassOn();
        buildChat(false);
        attachChat();

        assertTrue(composer.getBackground() instanceof ChatScreenGlass.LiquidGlassSurfaceDrawable);
        assertFalse(hasGlassUnderlay(composer));
        assertTrue(header.getBackground() instanceof ChatScreenGlass.LiquidGlassSurfaceDrawable);
        assertEquals(0f, composer.getElevation(), 0f);
        assertEquals(zaloHeaderElevation, header.getElevation(), 0f);
    }

    @Test
    public void composerIsNotRaisedWhenStyledWithALiveGlassLayer() {
        turnGlassOn();
        buildChat(true);
        attachChat();

        assertTrue(hasGlassUnderlay(composer));
        assertEquals(0f, composer.getElevation(), 0f);
        assertEquals(zaloHeaderElevation, header.getElevation(), 0f);
    }

    @Test
    public void refreshingTheGlassKeepsTheComposerUnraised() {
        turnGlassOn();
        buildChat(false);
        attachChat();
        Drawable attached = composer.getBackground();
        refreshAll();

        assertNotSame(attached, composer.getBackground());
        assertEquals(0f, composer.getElevation(), 0f);
        assertEquals(zaloHeaderElevation, header.getElevation(), 0f);
    }

    @Test
    public void turningTheGlassOffGivesZaloItsHeaderBack() {
        turnGlassOn();
        buildChat(false);
        attachChat();
        turnGlassOff();
        refreshAll();

        assertSame(headerBackground, header.getBackground());
        assertSame(composerBackground, composer.getBackground());
        assertEquals(zaloHeaderElevation, header.getElevation(), 0f);
        assertEquals(0f, composer.getElevation(), 0f);
    }

    @Test
    public void searchGlassRestoresTheStockElevationWhenTurnedOff() {
        turnGlassOn();
        root = new FrameLayout(activity);
        ZdsActionBar bar = new ZdsActionBar(activity);
        Drawable barBackground = new ColorDrawable(0xFFFFFFFF);
        bar.setBackground(barBackground);
        float stockElevation = 31f;
        bar.setElevation(stockElevation);
        root.addView(bar, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 120));
        activity.setContentView(root);

        ChatScreenGlass.attachSearch(root);
        ShadowLooper.idleMainLooper();
        assertNotSame(barBackground, bar.getBackground());
        assertTrue(bar.getElevation() > 0f);
        assertTrue(bar.getElevation() != stockElevation);

        // A refresh raises it again.
        bar.setElevation(0f);
        refreshAll();
        assertTrue(bar.getElevation() > 0f);

        turnGlassOff();
        refreshAll();
        assertSame(barBackground, bar.getBackground());
        assertEquals(stockElevation, bar.getElevation(), 0f);
    }

    @Test
    public void deferredAttachChatRootAppliesBubbleGlassImmediatelyWithoutRotation() {
        ZaxorPrefs.of(activity).edit()
            .putBoolean(ZaxorPrefs.LIQUID_GLASS_NAV, false)
            .putBoolean(ZaxorPrefs.CHAT_BUBBLE_GLASS, true)
            .commit();

        // Simulate Mini Chat / ChatView.o5 returning root BEFORE attaching to window (#78).
        root = new FrameLayout(activity);
        ScrollView list = new ScrollView(activity);
        FrameLayout row = new FrameLayout(activity);
        View bubble = new View(activity);
        GradientDrawable stockBubble = new GradientDrawable();
        bubble.setBackground(stockBubble);
        row.addView(bubble, new FrameLayout.LayoutParams(420, 140));
        list.addView(row, new FrameLayout.LayoutParams(1000, 180));
        root.addView(list, new FrameLayout.LayoutParams(1000, 800));

        // Attach hook while detached — previously dropped forever until screen rotation.
        ChatScreenGlass.attachChat(root);
        ShadowLooper.idleMainLooper();

        // Now attach root to the Activity window and lay it out.
        activity.setContentView(root);
        root.measure(
            View.MeasureSpec.makeMeasureSpec(1000, View.MeasureSpec.EXACTLY),
            View.MeasureSpec.makeMeasureSpec(800, View.MeasureSpec.EXACTLY));
        root.layout(0, 0, 1000, 800);
        ShadowLooper.idleMainLooper();

        assertTrue("ChatTextColor cache must reflect Bubble Glass immediately on attach",
            ChatTextColor.isBubbleGlassCachedEnabled());
        assertTrue("Bubble must be frosted immediately on window attach without rotation",
            bubble.getBackground() instanceof ChatBubbleGlass.GlassBubbleDrawable);
    }

    @Test
    public void togglingBubbleGlassLiveUpdatesOpenChatAndNeverStaysStuckFrosted() {
        ZaxorPrefs.of(activity).edit()
            .putBoolean(ZaxorPrefs.LIQUID_GLASS_NAV, false)
            .putBoolean(ZaxorPrefs.CHAT_SCREEN_GLASS, false)
            .putBoolean(ZaxorPrefs.CHAT_BUBBLE_GLASS, false)
            .commit();

        root = new FrameLayout(activity);
        ScrollView list = new ScrollView(activity);
        FrameLayout row = new FrameLayout(activity);
        View bubble = new View(activity);
        final int[] stockDraws = new int[] { 0 };
        GradientDrawable stockBubble = new GradientDrawable() {
            @Override public void draw(Canvas canvas) {
                stockDraws[0]++;
                super.draw(canvas);
            }
        };
        bubble.setBackground(stockBubble);
        row.addView(bubble, new FrameLayout.LayoutParams(420, 140));
        list.addView(row, new FrameLayout.LayoutParams(1000, 180));
        root.addView(list, new FrameLayout.LayoutParams(1000, 800));
        activity.setContentView(root);
        root.measure(
            View.MeasureSpec.makeMeasureSpec(1000, View.MeasureSpec.EXACTLY),
            View.MeasureSpec.makeMeasureSpec(800, View.MeasureSpec.EXACTLY));
        root.layout(0, 0, 1000, 800);

        // Chat opened while BOTH ChatScreenGlass and BubbleGlass were OFF.
        attachChat();
        assertSame(stockBubble, bubble.getBackground());
        assertFalse(ChatTextColor.isBubbleGlassCachedEnabled());

        // Turn Bubble Glass ON live and refreshAll -> must frost immediately without rotation.
        ZaxorPrefs.of(activity).edit().putBoolean(ZaxorPrefs.CHAT_BUBBLE_GLASS, true).commit();
        refreshAll();
        assertTrue(ChatTextColor.isBubbleGlassCachedEnabled());
        assertTrue(bubble.getBackground() instanceof ChatBubbleGlass.GlassBubbleDrawable);
        // The independent bubble setting must survive an actual dock ON -> OFF transition.
        ZaxorPrefs.of(activity).edit().putBoolean(ZaxorPrefs.LIQUID_GLASS_NAV, true).commit();
        refreshAll();
        ZaxorPrefs.of(activity).edit().putBoolean(ZaxorPrefs.LIQUID_GLASS_NAV, false).commit();
        refreshAll();
        assertTrue(ChatTextColor.isBubbleGlassCachedEnabled());
        assertTrue(bubble.getBackground() instanceof ChatBubbleGlass.GlassBubbleDrawable);
        ChatBubbleGlass.GlassBubbleDrawable wrapped = (ChatBubbleGlass.GlassBubbleDrawable) bubble.getBackground();

        // Turn Bubble Glass OFF -> restored on live view AND even a stale wrapped drawable delegates to stock!
        ZaxorPrefs.of(activity).edit().putBoolean(ZaxorPrefs.CHAT_BUBBLE_GLASS, false).commit();
        refreshAll();
        assertFalse(ChatTextColor.isBubbleGlassCachedEnabled());
        assertSame(stockBubble, bubble.getBackground());
        wrapped.setBounds(0, 0, 420, 140);
        wrapped.draw(new Canvas());
        assertTrue("Disabled GlassBubbleDrawable must delegate directly to stock original", stockDraws[0] > 0);
    }
}
