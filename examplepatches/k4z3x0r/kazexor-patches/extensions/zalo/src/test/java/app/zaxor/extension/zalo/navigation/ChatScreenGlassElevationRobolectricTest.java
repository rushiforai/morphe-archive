package app.zaxor.extension.zalo.navigation;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotSame;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Canvas;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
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
