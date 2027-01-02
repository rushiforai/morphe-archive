package app.morphe.extension.tiktok.theme;

import android.app.Activity;
import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.android.controller.ActivityController;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.LooperMode;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.Map;

import app.morphe.extension.shared.Utils;

import static org.junit.Assert.*;

/** Regressions reported on dev.19 and dev.20; exercises actual Android Views, not source-text matching. */
@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE, sdk = 28, qualifiers = "w400dp-h800dp-night-mdpi")
@LooperMode(LooperMode.Mode.PAUSED)
public class ThemeRuntimeRegressionTest {
    private ActivityController<Activity> controller;
    private Activity activity;
    private ViewGroup decor;
    private FrameLayout host;
    private FrameLayout profile;
    private FrameLayout drawer;

    @Before
    public void setUp() {
        controller = Robolectric.buildActivity(Activity.class).setup().visible();
        activity = controller.get();
        Utils.setContext(activity);
        ThemeStateStore.saveUserPreset(activity, "arctic_blue");
        host = new FrameLayout(activity);
        profile = new FrameLayout(activity);
        drawer = new FrameLayout(activity);
        host.addView(profile, new FrameLayout.LayoutParams(400, 700));
        host.addView(drawer, new FrameLayout.LayoutParams(320, 700));
        activity.setContentView(host);
        decor = (ViewGroup) activity.getWindow().getDecorView();
        decor.measure(View.MeasureSpec.makeMeasureSpec(400, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(800, View.MeasureSpec.EXACTLY));
        decor.layout(0, 0, 400, 800);
        host.layout(0, 0, 400, 700);
        profile.layout(0, 0, 400, 700);
        drawer.layout(400, 0, 720, 700);
    }

    @After
    public void tearDown() {
        controller.pause().stop().destroy();
    }

    @Test
    public void legacyPageTokenUsesBackgroundEvenInNightConfiguration() {
        // bx was logged as role=text on dev.19 despite being a background in the exact APK.
        assertEquals(Integer.valueOf(ThemeEngine.backgroundColor(activity)),
                ThemeColorResolver.resolve(0x7f06001c, activity, "default"));
        assertNotEquals(Integer.valueOf(ThemeEngine.textColor(activity)),
                ThemeColorResolver.resolve(0x7f06001c, activity, "default"));
        ThemeStateStore.saveUserPreset(activity, "default");
        assertNull(ThemeColorResolver.resolve(0x7f06001c, activity, "arctic_blue"));
    }

    @Test
    public void sameNumericAttrIsNotAlwaysTheLegacyBackground() throws Exception {
        Class<?>[] params = {int.class, String.class};
        assertEquals(1, invoke(ThemeColorResolver.class, "nameRole", params, 0x7f06001c, "bx"));
        assertEquals(-1, invoke(ThemeColorResolver.class, "nameRole", params, 0x7f06001c, "ex"));
        assertEquals(-1, invoke(ThemeColorResolver.class, "nameRole", params, 0x7f06039b, "a34"));
        assertEquals(0, invoke(ThemeColorResolver.class, "nameRole", params, 1, "TuxColorImageOverlay"));
    }

    @Test
    public void neutralColorsFollowTheAppThemeEvenInSystemNightMode() throws Exception {
        Context light = new android.view.ContextThemeWrapper(activity, android.R.style.Theme_Material_Light);
        Context dark = new android.view.ContextThemeWrapper(activity, android.R.style.Theme_Material);
        Class<?>[] params = {Integer.class, Context.class};
        assertEquals(3, invoke(ThemeColorResolver.class, "classifyStockColor", params, 0xff161823, light));
        assertEquals(1, invoke(ThemeColorResolver.class, "classifyStockColor", params, Color.WHITE, light));
        assertEquals(3, invoke(ThemeColorResolver.class, "classifyStockColor", params, Color.WHITE, dark));
    }

    @Test
    public void captionRestoresOnDefaultAndUnrelatedTitlesAreUntouched() {
        FrameLayout caption = new FrameLayout(activity);
        caption.setId(0x7f0a1a0a);
        android.widget.TextView label = new android.widget.TextView(activity);
        label.setId(0x7f0a1fcf);
        label.setTextColor(Color.BLACK);
        caption.addView(label);
        host.addView(caption);
        android.widget.TextView unrelated = new android.widget.TextView(activity);
        unrelated.setId(0x7f0a8605);
        unrelated.setTextColor(Color.BLACK);
        host.addView(unrelated);
        FeedOverlayContrast.refresh(host);
        assertEquals(Color.WHITE, label.getCurrentTextColor());
        assertTrue(label.getShadowRadius() > 0);
        assertEquals(Color.BLACK, unrelated.getCurrentTextColor());
        ThemeStateStore.saveUserPreset(activity, "default");
        FeedOverlayContrast.refresh(host);
        assertEquals(Color.BLACK, label.getCurrentTextColor());
    }

    @Test
    public void feedRestylesFrameworkTabTitlesAndAnonymousActionsButLeavesBadgesAlone() {
        FrameLayout tabs = block(block(profile, 0x7f0a8624), 0x7f0a6d86);
        android.widget.TextView tab = new android.widget.TextView(activity);
        tab.setId(android.R.id.text1);
        tab.setTextColor(Color.BLACK);
        tabs.addView(tab);
        android.widget.TextView counter = new android.widget.TextView(activity);
        counter.setId(0x7f0a1111);
        counter.setTextColor(Color.MAGENTA);
        tabs.addView(counter);
        android.widget.TextView action = new android.widget.TextView(activity);
        action.setTextColor(Color.BLACK);
        block(block(profile, 0x7f0a8843), 0x7f0a1a04).addView(action);
        FeedOverlayContrast.refresh(profile);
        assertEquals(Color.WHITE, tab.getCurrentTextColor());
        assertEquals(Color.WHITE, action.getCurrentTextColor());
        assertEquals(Color.MAGENTA, counter.getCurrentTextColor());
        assertNull(tabs.getBackground());
        assertTrue(tab.getShadowRadius() > 0f);
        ThemeStateStore.saveUserPreset(activity, "default");
        FeedOverlayContrast.refresh(profile);
        assertNull(tabs.getBackground());
        assertEquals(Color.BLACK, tab.getCurrentTextColor());
        assertEquals(Color.BLACK, action.getCurrentTextColor());
    }

    @Test
    public void commentDialogMatchesOnlyTheDirectOuterColumnAndRestoresItsControlLayers() throws Exception {
        FrameLayout sheet = new FrameLayout(activity);
        FrameLayout column = new FrameLayout(activity);
        FrameLayout content = new FrameLayout(activity);
        FrameLayout nested = new FrameLayout(activity);
        FrameLayout nestedColumn = new FrameLayout(activity);
        sheet.setId(0x7f0a2d2e);
        nested.setId(0x7f0a2d2e);
        column.setId(0x7f0a4a85);
        nestedColumn.setId(0x7f0a4a85);
        content.setId(0x7f0a18b1);
        profile.addView(sheet);
        sheet.addView(column);
        column.addView(content);
        content.addView(nested);
        nested.addView(nestedColumn);
        FrameLayout controls = new FrameLayout(activity);
        controls.setId(0x7f0a1823);
        sheet.addView(controls);
        assertEquals(true, invoke(ThemePanelContrast.class, "commentSheet", new Class<?>[]{ViewGroup.class}, sheet));
        assertEquals(false, invoke(ThemePanelContrast.class, "commentSheet", new Class<?>[]{ViewGroup.class}, nested));
        sheet.setAlpha(0f);
        assertEquals(false, invoke(ThemePanelContrast.class, "commentSheet", new Class<?>[]{ViewGroup.class}, sheet));
        sheet.setAlpha(1f);
        column.setBackgroundColor(Color.WHITE);
        sheet.layout(0, 100, 400, 700);
        column.layout(0, 0, 400, 600);
        content.layout(0, 0, 400, 600);
        ThemePanelContrast.recognizeDialog(profile);
        decor.getViewTreeObserver().dispatchOnPreDraw();
        assertNull(controls.getBackground());
        assertEquals(ThemeEngine.surfaceColor(activity) | Color.BLACK, ((ColorDrawable) column.getBackground()).getColor());
        sheet.setVisibility(View.GONE);
        decor.getViewTreeObserver().dispatchOnPreDraw();
        assertEquals(Color.WHITE, ((ColorDrawable) column.getBackground()).getColor());
        assertNull(column.getBackgroundTintList());
    }

    private static final class InteractLinearLayout extends FrameLayout {
        InteractLinearLayout(Context context) { super(context); }
    }

    @Test
    public void detailControlsUseTheSamePlayerAndLeaveOtherPagesAndMediaAlone() throws Exception {
        Field cache = ThemePanelContrast.class.getDeclaredField("NAMES");
        cache.setAccessible(true);
        @SuppressWarnings("unchecked")
        android.util.SparseArray<String> names = (android.util.SparseArray<String>) cache.get(null);
        int key = 0x7f0afe90;
        String[] parts = {"video_seek_bar", "q9k", "q9m", "tv_bar_search", "oim",
                "wvs", "sn9", "hdd", "ev1", "mp1"};
        for (int i = 0; i < parts.length; i++) names.put(key + i, parts[i]);
        try {
            FrameLayout shell = block(block(profile, 0x7f0a6dd0), View.NO_ID);
            FrameLayout feed = block(shell, 0x7f0a69fc);
            FrameLayout author = new InteractLinearLayout(activity);
            author.setId(0x7f0a6dd0);
            feed.addView(author);
            author.layout(0, 0, 320, 48);
            android.widget.TextView creator = contrastLabel(author, 0x7f0a8605);
            android.widget.TextView caption = contrastLabel(block(feed, 0x7f0a1a0a), 0x7f0a1fcf);
            android.widget.TextView unrelated = contrastLabel(profile, 0x7f0a922b);
            android.widget.ImageView picture = contrastImage(feed, View.NO_ID);
            FrameLayout search = block(block(shell, 0x7f0a2f67), key + 1);
            FrameLayout query = block(search, key + 2);
            android.widget.TextView suggestion = contrastLabel(query, 0x7f0a922b);
            android.widget.TextView action = contrastLabel(search, key + 3);
            android.widget.ImageView lens = contrastImage(query, key + 4);
            FrameLayout footer = block(shell, 0x7f0a0dae);
            FrameLayout strip = block(block(block(block(footer, key + 5), key + 6), key + 7), key + 8);
            android.widget.EditText field = commentInput(block(strip, 0x7f0a184c));
            android.widget.ImageView tools = contrastImage(block(strip, key + 9), 0x7f0a3ec0);
            FrameLayout seek = block(shell, 0x7f0a71f8);
            ThemePanelContrast.visible(decor);
            assertEquals(Color.BLACK, suggestion.getCurrentTextColor());
            assertEquals(Color.BLACK, creator.getCurrentTextColor());
            assertEquals(Color.DKGRAY, field.getCurrentHintTextColor());

            block(seek, key);
            ThemePanelContrast.visible(decor);
            assertEquals(Color.WHITE, creator.getCurrentTextColor());
            assertEquals(Color.WHITE, caption.getCurrentTextColor());
            assertEquals(Color.WHITE, suggestion.getCurrentTextColor());
            assertEquals(Color.WHITE, action.getCurrentTextColor());
            assertTrue(suggestion.getShadowRadius() > 0);
            assertEquals(Color.WHITE, lens.getImageTintList().getDefaultColor());
            assertEquals(ThemeEngine.secondaryTextColor(activity), field.getCurrentHintTextColor());
            assertEquals(ThemeEngine.textColor(activity), tools.getImageTintList().getDefaultColor());
            assertEquals(Color.BLACK, unrelated.getCurrentTextColor());
            assertNull(picture.getColorFilter());
            assertNull(feed.getBackground());
            assertNull(footer.getBackground());
            assertNull(seek.getBackground());

            ThemeStateStore.saveUserPreset(activity, "default");
            ThemePanelContrast.visible(decor);
            FeedOverlayContrast.refresh(feed);
            assertEquals(Color.BLACK, creator.getCurrentTextColor());
            assertEquals(Color.BLACK, caption.getCurrentTextColor());
            assertEquals(Color.BLACK, suggestion.getCurrentTextColor());
            assertEquals(Color.DKGRAY, field.getCurrentHintTextColor());
            assertNull(tools.getColorFilter());
        } finally {
            for (int i = 0; i < parts.length; i++) names.remove(key + i);
        }
    }

    @Test
    public void searchPlayerUsesTheMeasuredCollapsedBarWithoutResourceNameLookup() {
        FrameLayout player = block(profile, 0x7f0a6dd0);
        player.layout(0, 0, 400, 700);
        FrameLayout feed = block(player, 0x7f0a69fc);
        FrameLayout footer = block(player, 0x7f0a0dae);
        FrameLayout strip = block(block(block(block(footer, 0x7f0a6d92), 0x7f0a56f2), 0x7f0a1ab4), 0x7f0a0dba);
        strip.layout(0, 0, 350, 50);
        FrameLayout box = block(block(block(strip, 0x7f0a4223), 0x7f0a1833), 0x7f0a184c);
        block(box, 0x7f0a4329);
        android.widget.EditText field = commentInput(box);
        android.widget.ImageView picture = contrastImage(block(box, 0x7f0a3720), 0x7f0a3f88);
        block(block(block(player, 0x7f0a71f8), View.NO_ID), 0x7f0a993f);
        ThemePanelContrast.visible(decor);
        assertTrue(ThemePanelContrast.ownsPlane(strip));
        assertEquals(ThemeEngine.secondaryTextColor(activity), field.getCurrentHintTextColor());
        assertEquals(ThemeEngine.textColor(activity), picture.getImageTintList().getDefaultColor());
        assertNull(footer.getBackground());
        assertNull(feed.getBackground());
        ThemeStateStore.saveUserPreset(activity, "default");
        ThemePanelContrast.visible(decor);
        assertNull(strip.getBackground());
        assertEquals(Color.DKGRAY, field.getCurrentHintTextColor());
        assertNull(picture.getColorFilter());
    }

    @Test
    public void foregroundPublicProfileWinsOverARetainedPlayerWithoutTouchingTheGrid() throws Exception {
        Field cache = ThemePanelContrast.class.getDeclaredField("NAMES");
        cache.setAccessible(true);
        @SuppressWarnings("unchecked")
        android.util.SparseArray<String> names = (android.util.SparseArray<String>) cache.get(null);
        int key = 0x7f0afec0;
        names.put(key, "video_seek_bar");
        names.put(key + 1, "q9k");
        names.put(key + 2, "q9m");
        try {
            FrameLayout player = block(block(profile, 0x7f0a6dd0), View.NO_ID);
            block(player, 0x7f0a69fc);
            block(player, 0x7f0a0dae);
            block(block(player, 0x7f0a71f8), key);
            FrameLayout query = block(block(block(player, 0x7f0a2f67), key + 1), key + 2);
            android.widget.TextView suggestion = contrastLabel(query, 0x7f0a922b);

            FrameLayout page = block(profile, 0x7f0a64fe);
            FrameLayout shell = block(page, View.NO_ID);
            FrameLayout status = block(shell, 0x7f0a7b2e);
            status.setBackgroundColor(Color.WHITE);
            TuxNavBar header = new TuxNavBar(activity);
            header.setId(0x7f0a5249);
            header.setBackgroundColor(Color.WHITE);
            shell.addView(header);
            header.layout(0, 0, 350, 50);
            FrameLayout content = block(header, 0x7f0a5268);
            android.widget.ImageView back = contrastImage(content, View.NO_ID);
            FrameLayout body = block(shell, 0x7f0a1ab4);
            FrameLayout info = block(block(body, 0x7f0a69fc), 0x7f0a64fe);
            FrameLayout identity = block(info, 0x7f0a6501);
            TuxTextView label = new TuxTextView(activity);
            label.setTextColor(Color.BLACK);
            block(identity, 0x7f0a6553).addView(label);
            label.layout(0, 0, 120, 40);
            android.widget.TextView handle = contrastLabel(identity, 0x7f0a651c);
            android.widget.ImageView avatar = contrastImage(identity, 0x7f0a0939);
            android.widget.TextView grid = contrastLabel(block(info, 0x7f0a647f), 0x7f0a651c);

            ThemePanelContrast.visible(decor);
            assertEquals(Color.BLACK, suggestion.getCurrentTextColor());
            assertEquals(ThemeEngine.backgroundColor(activity), ((ColorDrawable) header.getBackground()).getColor());
            assertEquals(ThemeEngine.backgroundColor(activity), ((ColorDrawable) status.getBackground()).getColor());
            assertNotNull(back.getColorFilter());
            assertEquals(ThemeEngine.textColor(activity), label.getCurrentTextColor());
            assertEquals(ThemeEngine.secondaryTextColor(activity), handle.getCurrentTextColor());
            assertNull(avatar.getColorFilter());
            assertEquals(Color.BLACK, grid.getCurrentTextColor());

            // The profile remains attached while it slides out of the viewport.
            page.layout(400, 0, 750, 300);
            ThemePanelContrast.visible(decor);
            assertEquals(Color.WHITE, suggestion.getCurrentTextColor());
            ThemeStateStore.saveUserPreset(activity, "default");
            ThemePanelContrast.visible(decor);
            ThemeNativeTargets.header(header);
            assertEquals(Color.WHITE, ((ColorDrawable) header.getBackground()).getColor());
            assertNull(back.getColorFilter());
            assertEquals(Color.BLACK, label.getCurrentTextColor());
            assertEquals(Color.BLACK, handle.getCurrentTextColor());
        } finally {
            for (int i = 0; i < 3; i++) names.remove(key + i);
        }
    }

    @Test
    public void detailInsetIsConfinedToTheNavigationGapAndNeverCoversTheIme() {
        assertEquals(135, ThemePanelContrast.detailBarHeight(2340, 2205, 135, false));
        assertEquals(0, ThemePanelContrast.detailBarHeight(2340, 2205, 135, true));
        assertEquals(0, ThemePanelContrast.detailBarHeight(2340, 2340, 135, false));
        assertEquals(0, ThemePanelContrast.detailBarHeight(2340, 1600, 135, false));
        assertEquals(0, ThemePanelContrast.detailBarHeight(2340, 2205, 0, false));
        assertEquals(64, ThemePanelContrast.detailBarHeight(2340, 2276, 135, false));
    }

    @Test
    public void searchCommentsUseTheNestedOverlayAndRestoreTabsListAndNavigationSpace() {
        FrameLayout outer = block(profile, 0x7f0a6ea3); // x36
        FrameLayout detail = block(outer, 0x7f0a6ea3); // search player adds a second x36
        FrameLayout player = block(detail, 0x7f0a2094); // ih1
        FrameLayout footer = block(player, 0x7f0a0dae);
        FrameLayout overlay = block(detail, 0x7f0a187f); // gz4
        FrameLayout body = block(block(block(overlay, 0x7f0a1ab4), 0x7f0a6dd0), 0x7f0a52cf);
        FrameLayout sheet = block(body, 0x7f0a2d2e);
        FrameLayout column = block(sheet, 0x7f0a4a85);
        column.setBackgroundColor(Color.WHITE); // extends below h0g into the navigation inset
        FrameLayout tabs = block(block(block(column, 0x7f0a18af), 0x7f0a18ae), 0x7f0a802b);
        android.widget.TextView first = contrastLabel(tabs, android.R.id.text1);
        android.widget.TextView second = contrastLabel(tabs, android.R.id.text1);
        FrameLayout content = block(column, 0x7f0a18b1);
        content.layout(0, 40, 350, 260);
        FrameLayout inner = block(block(content, 0x7f0a2d2e), 0x7f0a4a85);
        FrameLayout list = block(block(inner, 0x7f0a2d2f), 0x7f0a69be);
        android.widget.TextView comment = contrastLabel(block(list, 0x7f0a1abb), 0x7f0a1b1d);
        android.widget.ImageView close = contrastImage(block(sheet, 0x7f0a1823), 0x7f0a09f7);
        Drawable originalClose = close.getDrawable();
        // Another complete sheet under the retained pager is not a live overlay.
        FrameLayout retained = block(block(player, 0x7f0a2d2e), 0x7f0a4a85);
        block(retained, 0x7f0a18b1);
        block(outer, 0x7f0a187f); // empty sibling must not hide the nested overlay
        CommentSurface.watch(decor);
        decor.getViewTreeObserver().dispatchOnPreDraw();
        int surface = ThemeEngine.surfaceColor(activity) | Color.BLACK;
        assertEquals(surface, ((ColorDrawable) column.getBackground()).getColor());
        assertEquals(surface, ((ColorDrawable) list.getBackground()).getColor());
        assertEquals(surface, ((ColorDrawable) tabs.getBackground()).getColor());
        assertEquals(ThemeEngine.textColor(activity), first.getCurrentTextColor());
        assertEquals(ThemeEngine.textColor(activity), second.getCurrentTextColor());
        assertEquals(ThemeEngine.textColor(activity), comment.getCurrentTextColor());
        assertNotSame(originalClose, close.getDrawable());
        assertNull(footer.getBackground());
        assertNull(retained.getBackground());
        assertNull(outer.getBackground());
        overlay.setVisibility(View.GONE);
        decor.getViewTreeObserver().dispatchOnPreDraw();
        assertEquals(Color.WHITE, ((ColorDrawable) column.getBackground()).getColor());
        assertNull(tabs.getBackground());
        assertNull(list.getBackground());
        assertEquals(Color.BLACK, comment.getCurrentTextColor());
        assertSame(originalClose, close.getDrawable());
        assertNull(retained.getBackground());
    }

    private FrameLayout visibleCommentList() {
        FrameLayout column = block(block(profile, 0x7f0a2d2e), 0x7f0a4a85);
        block(column, 0x7f0a18b1);
        column.setBackgroundColor(Color.WHITE);
        CommentSurface.watch(decor);
        return column;
    }

    private FrameLayout voiceBubble(FrameLayout parent) {
        FrameLayout bubble = new FrameLayout(activity) {
            @Override public boolean isHardwareAccelerated() { return true; }
        };
        bubble.setId(0x7f0a1818); // gwb
        parent.addView(bubble);
        bubble.layout(0, 0, 300, 120);
        FrameLayout player = block(bubble, 0x7f0a1817);
        player.setBackgroundColor(Color.WHITE);
        FrameLayout row = block(player, 0x7f0a181b);
        contrastImage(block(row, 0x7f0a1819), 0x7f0a0f50);
        block(row, 0x7f0a9c92);
        contrastLabel(row, 0x7f0a8ccd);
        contrastLabel(bubble, 0x7f0a181c).setBackgroundColor(Color.WHITE);
        return bubble;
    }

    @Test
    public void voiceBubbleMapsPlayerAndTranscriptTogetherUntilRecycledOrClosed() {
        FrameLayout column = visibleCommentList();
        FrameLayout comment = block(column, 0x7f0a1abb);
        FrameLayout attachment = block(comment, 0x7f0a1866);
        FrameLayout bubble = voiceBubble(comment);
        android.widget.TextView time = bubble.findViewById(0x7f0a8ccd);
        android.widget.TextView transcript = bubble.findViewById(0x7f0a181c);
        android.widget.ImageView play = bubble.findViewById(0x7f0a0f50);
        decor.getViewTreeObserver().dispatchOnPreDraw();
        assertEquals(View.LAYER_TYPE_HARDWARE, bubble.getLayerType());
        assertEquals(View.LAYER_TYPE_NONE, comment.getLayerType());
        assertEquals(View.LAYER_TYPE_NONE, attachment.getLayerType());
        assertEquals(Color.BLACK, time.getCurrentTextColor());
        assertEquals(Color.BLACK, transcript.getCurrentTextColor());
        assertNull(play.getColorFilter());
        time.setTextColor(Color.WHITE); // native dark bubble after a rebind
        decor.getViewTreeObserver().dispatchOnPreDraw();
        assertEquals(View.LAYER_TYPE_NONE, bubble.getLayerType());
        time.setTextColor(Color.BLACK);
        decor.getViewTreeObserver().dispatchOnPreDraw();
        assertEquals(View.LAYER_TYPE_HARDWARE, bubble.getLayerType());
        comment.removeView(bubble);
        assertEquals(View.LAYER_TYPE_NONE, bubble.getLayerType());
        FrameLayout next = voiceBubble(comment);
        decor.getViewTreeObserver().dispatchOnPreDraw();
        assertEquals(View.LAYER_TYPE_HARDWARE, next.getLayerType());
        ((View) column.getParent()).setVisibility(View.GONE);
        decor.getViewTreeObserver().dispatchOnPreDraw();
        assertEquals(View.LAYER_TYPE_NONE, next.getLayerType());
    }

    @Test
    public void voiceBubbleSkipsRecorderMissingWaveAndForeignLayersAndRestoresOnDefault() {
        FrameLayout column = visibleCommentList();
        FrameLayout comment = block(column, 0x7f0a1abb);
        FrameLayout recorder = voiceBubble(block(column, 0x7f0a2a01));
        FrameLayout missingWave = voiceBubble(comment);
        missingWave.findViewById(0x7f0a9c92).setId(View.NO_ID);
        FrameLayout hardware = voiceBubble(comment);
        hardware.setLayerType(View.LAYER_TYPE_HARDWARE, new android.graphics.Paint());
        FrameLayout software = voiceBubble(comment);
        software.setLayerType(View.LAYER_TYPE_SOFTWARE, null);
        FrameLayout owned = voiceBubble(comment);
        decor.getViewTreeObserver().dispatchOnPreDraw();
        assertEquals(View.LAYER_TYPE_NONE, recorder.getLayerType());
        assertEquals(View.LAYER_TYPE_NONE, missingWave.getLayerType());
        assertEquals(View.LAYER_TYPE_HARDWARE, owned.getLayerType());
        ThemeStateStore.saveUserPreset(activity, "default");
        decor.getViewTreeObserver().dispatchOnPreDraw();
        assertEquals(View.LAYER_TYPE_NONE, owned.getLayerType());
        assertEquals(View.LAYER_TYPE_HARDWARE, hardware.getLayerType());
        assertEquals(View.LAYER_TYPE_SOFTWARE, software.getLayerType());
    }

    private android.widget.EditText commentInput(FrameLayout parent) {
        android.widget.EditText field = new android.widget.EditText(activity);
        field.setId(0x7f0a184e);
        field.setTextColor(Color.BLACK);
        field.setHintTextColor(Color.DKGRAY);
        parent.addView(field);
        field.layout(0, 0, 160, 46);
        return field;
    }

    @Test
    public void expandedCommentPanelStopsBeforeTheImeAndRestoresWithoutClosingTheList() throws Exception {
        FrameLayout column = visibleCommentList();
        FrameLayout sibling = block(profile, View.NO_ID);
        FrameLayout panel = block(sibling, 0x7f0a2a01);
        panel.setBackgroundColor(Color.WHITE);
        Drawable originalPanel = panel.getBackground();
        FrameLayout spacer = block(sibling, View.NO_ID);
        spacer.setBackgroundColor(Color.CYAN);
        Drawable originalSpacer = spacer.getBackground();
        FrameLayout row = block(panel, 0x7f0a184c);
        FrameLayout round = block(row, 0x7f0a4329);
        GradientDrawable shape = new GradientDrawable();
        shape.setColor(Color.WHITE);
        shape.setCornerRadius(18);
        round.setBackground(shape);
        android.widget.EditText field = commentInput(row);
        FrameLayout tools = block(panel, 0x7f0a76a3);
        android.widget.ImageView icon = contrastImage(tools, 0x7f0a41a8);
        android.widget.ImageView preview = contrastImage(tools, 0x7f0affab);
        android.widget.TextView send = contrastLabel(tools, 0x7f0a106f);
        send.setTextColor(Color.MAGENTA);
        android.content.res.ColorStateList nativeIcon = icon.getImageTintList();

        Field cache = ThemePanelContrast.class.getDeclaredField("NAMES");
        cache.setAccessible(true);
        @SuppressWarnings("unchecked")
        android.util.SparseArray<String> names = (android.util.SparseArray<String>) cache.get(null);
        int emojiRow = 0x7f0affa0;
        names.put(emojiRow, "k95");
        try {
            FrameLayout emojis = block(panel, emojiRow);
            emojis.setBackgroundColor(Color.WHITE);
            android.widget.TextView emoji = contrastLabel(emojis, 0x7f0affa1);
            emoji.setTextColor(Color.YELLOW);
            int surface = ThemeEngine.surfaceColor(activity) | Color.BLACK;
            decor.getViewTreeObserver().dispatchOnPreDraw();
            assertEquals(surface, ((ColorDrawable) panel.getBackground()).getColor());
            assertEquals(surface, ((ColorDrawable) emojis.getBackground()).getColor());
            assertSame(shape, round.getBackground());
            assertEquals(18f, shape.getCornerRadius(), 0.1f);
            assertEquals(ThemeEngine.backgroundColor(activity) | Color.BLACK,
                    round.getBackgroundTintList().getDefaultColor());
            assertEquals(ThemeEngine.textColor(activity), field.getCurrentTextColor());
            assertEquals(ThemeEngine.secondaryTextColor(activity), field.getCurrentHintTextColor());
            assertEquals(ThemeEngine.textColor(activity), icon.getImageTintList().getDefaultColor());
            assertEquals(Color.MAGENTA, send.getCurrentTextColor());
            assertEquals(Color.YELLOW, emoji.getCurrentTextColor());
            assertNull(preview.getColorFilter());
            assertSame(originalSpacer, spacer.getBackground());
            icon.setActivated(true);
            decor.getViewTreeObserver().dispatchOnPreDraw();
            assertSame(nativeIcon, icon.getImageTintList());

            panel.setVisibility(View.GONE);
            decor.getViewTreeObserver().dispatchOnPreDraw();
            assertSame(originalPanel, panel.getBackground());
            assertNull(round.getBackgroundTintList());
            assertEquals(Color.BLACK, field.getCurrentTextColor());
            assertEquals(Color.DKGRAY, field.getCurrentHintTextColor());
            assertEquals(surface, ((ColorDrawable) column.getBackground()).getColor());
        } finally {
            names.remove(emojiRow);
        }
    }

    @Test
    public void expandedPanelRequiresTheInputChainAndSendControlAndRestoresOnDefault() {
        visibleCommentList();
        FrameLayout panel = block(profile, 0x7f0a2a01);
        GradientDrawable shape = new GradientDrawable();
        shape.setColor(Color.WHITE);
        shape.setCornerRadius(26);
        panel.setBackground(shape);
        FrameLayout row = block(panel, View.NO_ID);
        android.widget.EditText field = commentInput(row);
        decor.getViewTreeObserver().dispatchOnPreDraw();
        assertNull(panel.getBackgroundTintList());
        row.setId(0x7f0a184c);
        decor.getViewTreeObserver().dispatchOnGlobalLayout();
        decor.getViewTreeObserver().dispatchOnPreDraw();
        assertNull(panel.getBackgroundTintList());
        contrastLabel(panel, 0x7f0a106f).setVisibility(View.GONE);
        decor.getViewTreeObserver().dispatchOnGlobalLayout();
        decor.getViewTreeObserver().dispatchOnPreDraw();
        assertSame(shape, panel.getBackground());
        assertEquals(26f, shape.getCornerRadius(), 0.1f);
        assertEquals(ThemeEngine.surfaceColor(activity) | Color.BLACK,
                panel.getBackgroundTintList().getDefaultColor());
        assertEquals(ThemeEngine.textColor(activity), field.getCurrentTextColor());
        ThemeStateStore.saveUserPreset(activity, "default");
        decor.getViewTreeObserver().dispatchOnPreDraw();
        assertSame(shape, panel.getBackground());
        assertNull(panel.getBackgroundTintList());
        assertEquals(Color.BLACK, field.getCurrentTextColor());
        assertEquals(Color.DKGRAY, field.getCurrentHintTextColor());
    }

    private FrameLayout block(ViewGroup parent, int id) {
        FrameLayout view = new FrameLayout(activity);
        view.setId(id);
        parent.addView(view);
        view.layout(0, 0, 350, 300);
        return view;
    }

    private android.widget.TextView contrastLabel(ViewGroup parent, int id) {
        android.widget.TextView label = new android.widget.TextView(activity);
        label.setId(id);
        label.setTextColor(Color.BLACK);
        parent.addView(label);
        label.layout(0, 0, 120, 40);
        return label;
    }

    private android.widget.ImageView contrastImage(ViewGroup parent, int id) {
        android.widget.ImageView image = new android.widget.ImageView(activity);
        image.setId(id);
        image.setImageDrawable(new ColorDrawable(Color.BLACK));
        parent.addView(image);
        image.layout(0, 0, 40, 40);
        return image;
    }

    @Test
    public void searchSwitchesBetweenHistoryAndAutocompleteKeepingHighlightsAndPictures() {
        FrameLayout search = block(profile, 0x7f0a4b47);
        block(search, 0x7f0a0189);
        block(search, 0x7f0a8824);
        FrameLayout page = block(search, 0x7f0a2f54);
        FrameLayout history = block(page, 0x7f0a358b);
        history.setBackgroundColor(Color.WHITE);
        FrameLayout row = block(block(history, View.NO_ID), 0x7f0a70da);
        android.widget.TextView recent = contrastLabel(row, 0x7f0a93f2);
        ThemePanelContrast.visible(decor);
        assertTrue(ThemePanelContrast.ownsPlane(history));
        assertEquals(ThemeEngine.textColor(activity), recent.getCurrentTextColor());
        history.setVisibility(View.GONE);
        FrameLayout auto = block(page, 0x7f0a69c6);
        auto.setBackgroundColor(Color.WHITE);
        FrameLayout item = block(auto, 0x7f0a7ea1);
        android.widget.TextView label = contrastLabel(item, 0x7f0a93f4);
        android.text.SpannableString query = new android.text.SpannableString("example");
        query.setSpan(new android.text.style.ForegroundColorSpan(Color.CYAN), 0, 2, 33);
        label.setText(query);
        CharSequence original = label.getText();
        android.widget.ImageView picture = contrastImage(item, 0x7f0a3dc2);
        android.widget.ImageView arrow = contrastImage(item, 0x7f0a27e3);
        ThemePanelContrast.visible(decor);
        assertTrue(ThemePanelContrast.ownsPlane(auto));
        assertEquals(ThemeEngine.textColor(activity), label.getCurrentTextColor());
        assertSame(original, label.getText());
        assertNotNull(arrow.getColorFilter());
        assertNull(picture.getColorFilter());
        ThemePanelContrast.restore(decor);
        assertEquals(Color.WHITE, ((ColorDrawable) auto.getBackground()).getColor());
        assertEquals(Color.BLACK, label.getCurrentTextColor());
        assertNull(arrow.getColorFilter());
    }

    @Test
    public void searchUsersAndTopShareTheSameMetadataWithoutChangingActionColors() {
        FrameLayout search = block(profile, 0x7f0a4b47);
        block(search, 0x7f0a0189);
        android.widget.ImageView clear = contrastImage(block(search, 0x7f0a8824), 0x7f0a0f84);
        FrameLayout body = block(search, 0x7f0a2f54);
        FrameLayout gap = block(body, 0x7f0a330f);
        block(gap, 0x7f0a330b);
        block(gap, 0x7f0a3313);
        ThemePanelContrast.visible(decor);
        assertTrue(ThemePanelContrast.ownsPlane(gap));
        assertNotNull(clear.getColorFilter());
        gap.setVisibility(View.GONE);
        FrameLayout results = block(body, 0x7f0a43c9);
        FrameLayout tabs = block(results, 0x7f0a5358);
        android.widget.TextView unselected = contrastLabel(tabs, View.NO_ID);
        android.widget.TextView selected = contrastLabel(tabs, View.NO_ID);
        selected.setSelected(true);
        FrameLayout page = block(block(results, 0x7f0a9b13), 0x7f0a7098);
        FrameLayout list = block(page, 0x7f0a45e9);
        FrameLayout card = block(list, 0x7f0a7177);
        FrameLayout metadata = block(block(card, 0x7f0a1fec), 0x7f0a0863);
        contrastLabel(metadata, 0x7f0a0864);
        android.widget.TextView date = contrastLabel(metadata, 0x7f0a9232);
        android.widget.TextView unrelatedDate = contrastLabel(card, 0x7f0a9232);
        FrameLayout top = block(list, 0x7f0a70eb);
        android.widget.TextView heading = contrastLabel(top, 0x7f0a70ea);
        FrameLayout nested = block(top, 0x7f0a70e8);
        FrameLayout item = block(nested, View.NO_ID);
        FrameLayout user = block(item, 0x7f0a7033);
        FrameLayout names = block(user, 0x7f0a4321);
        android.widget.TextView title = contrastLabel(names, 0x7f0a939a);
        android.widget.TextView detail = contrastLabel(names, 0x7f0a8e13);
        android.widget.TextView follow = contrastLabel(user, 0x7f0a6a49);
        android.widget.ImageView photo = contrastImage(user, 0x7f0a2cfe);
        ThemePanelContrast.visible(decor);
        assertEquals(ThemeEngine.secondaryTextColor(activity), date.getCurrentTextColor());
        assertEquals(Color.BLACK, unrelatedDate.getCurrentTextColor());
        assertEquals(ThemeEngine.textColor(activity), selected.getCurrentTextColor());
        assertEquals(ThemeEngine.secondaryTextColor(activity), unselected.getCurrentTextColor());
        assertEquals(ThemeEngine.textColor(activity), heading.getCurrentTextColor());
        assertEquals(ThemeEngine.secondaryTextColor(activity), detail.getCurrentTextColor());
        assertFalse(ThemePanelContrast.ownsPlane(list));
        selected.setSelected(false);
        unselected.setSelected(true);
        ThemePanelContrast.visible(decor);
        assertEquals(ThemeEngine.secondaryTextColor(activity), selected.getCurrentTextColor());
        assertEquals(ThemeEngine.textColor(activity), unselected.getCurrentTextColor());
        unselected.setSelected(false);
        unselected.setTextColor(Color.BLACK);
        ThemePanelContrast.visible(decor);
        assertEquals(ThemeEngine.textColor(activity), unselected.getCurrentTextColor());
        selected.setActivated(true);
        ThemePanelContrast.visible(decor);
        assertEquals(ThemeEngine.secondaryTextColor(activity), unselected.getCurrentTextColor());
        assertEquals(ThemeEngine.textColor(activity), selected.getCurrentTextColor());
        nested.removeView(item);
        list.removeView(top);
        list.addView(item);
        title.setTextColor(Color.BLACK);
        ThemePanelContrast.visible(decor);
        assertTrue(ThemePanelContrast.ownsPlane(list));
        assertEquals(ThemeEngine.textColor(activity), title.getCurrentTextColor());
        assertEquals(Color.BLACK, follow.getCurrentTextColor());
        assertNull(photo.getColorFilter());
        ThemePanelContrast.restore(decor);
        assertEquals(Color.BLACK, date.getCurrentTextColor());
        assertNull(clear.getColorFilter());
        assertEquals(Color.BLACK, title.getCurrentTextColor());
    }

    @Test
    public void profileActionUsesItsOwnFillAndRestoresAfterRebinding() {
        FrameLayout root = block(profile, 0x7f0a64fe);
        block(block(root, 0x7f0a5249), 0x7f0a5268);
        FrameLayout content = block(block(block(root, 0x7f0a1ab4), 0x7f0a69fc), 0x7f0a6f4e);
        block(content, 0x7f0a6501);
        FrameLayout pill = block(content, 0x7f0a1dce);
        GradientDrawable fill = new GradientDrawable();
        fill.setColor(0xff6edbff);
        pill.setBackground(fill);
        android.widget.TextView action = contrastLabel(block(pill, 0x7f0a1dd6), 0x7f0a1dd4);
        action.setTextColor(Color.WHITE);
        android.widget.TextView other = contrastLabel(content, 0x7f0a1dd4);
        android.widget.ImageView icon = contrastImage(block(block(content, 0x7f0a1dce),
                0x7f0a1dd3), 0x7f0a1dd0);
        ProfileContrast.observe(decor, false);
        decor.getViewTreeObserver().dispatchOnPreDraw();
        assertEquals(Color.BLACK, action.getCurrentTextColor());
        // A late relation refresh may reset just the label, with no global layout.
        action.setTextColor(Color.WHITE);
        decor.getViewTreeObserver().dispatchOnPreDraw();
        assertEquals(Color.BLACK, action.getCurrentTextColor());
        assertSame(fill, pill.getBackground());
        assertNull(icon.getColorFilter());
        pill.setBackgroundColor(0xff14212a);
        decor.getViewTreeObserver().dispatchOnGlobalLayout();
        decor.getViewTreeObserver().dispatchOnPreDraw();
        assertEquals(ThemeEngine.textColor(activity), action.getCurrentTextColor());
        assertEquals(Color.BLACK, other.getCurrentTextColor());
        ThemeStateStore.saveUserPreset(activity, "default");
        decor.getViewTreeObserver().dispatchOnGlobalLayout();
        decor.getViewTreeObserver().dispatchOnPreDraw();
        assertEquals(Color.WHITE, action.getCurrentTextColor());
    }

    @Test
    public void profileMenuArrowRestoresWithoutTintingAnUnrelatedTitle() {
        FrameLayout nav = block(block(profile, 0x7f0a5249), 0x7f0a5268);
        android.widget.TextView title = contrastLabel(block(nav, 0x7f0a5259), 0x7f0a5257);
        title.setCompoundDrawablesRelative(null, null, new ColorDrawable(Color.BLACK), null);
        android.widget.TextView other = contrastLabel(nav, 0x7f0a5257);
        other.setCompoundDrawablesRelative(null, null, new ColorDrawable(Color.BLACK), null);
        ThemeNavigation palette = new ThemeNavigation();
        palette.refresh(activity, "arctic_blue");
        palette.header(nav);
        assertEquals(ThemeEngine.textColor(activity), title.getCompoundDrawableTintList().getDefaultColor());
        assertNull(other.getCompoundDrawableTintList());
        palette.restore();
        assertNull(title.getCompoundDrawableTintList());
    }

    private static final class TuxNavBar extends FrameLayout {
        TuxNavBar(Context context) { super(context); }
    }

    private static final class TuxTextView extends android.widget.TextView {
        TuxTextView(Context context) { super(context); }
    }

    @Test
    public void swipingFromAnAlreadyBoundTabPrioritizesTheVisiblePublicProfile() {
        FrameLayout pager = block(block(profile, 0x7f0a31fa), 0x7f0a9b0f);
        FrameLayout own = block(block(block(pager, 0x7f0a800e), 0x7f0a64fe), 0x7f0a6f4e);
        block(own, 0x7f0a6501);
        for (int i = 0; i < 200; i++) block(pager, View.NO_ID);
        FrameLayout side = block(pager, 0x7f0a1ab4);
        side.layout(350, 0, 700, 300);
        FrameLayout root = block(side, 0x7f0a64fe);
        View status = block(root, 0x7f0a7b2e);
        status.setBackgroundColor(Color.WHITE);
        TuxNavBar bar = new TuxNavBar(activity);
        bar.setId(0x7f0a5249);
        bar.setBackgroundColor(Color.WHITE);
        root.addView(bar);
        bar.layout(0, 0, 350, 50);
        FrameLayout header = block(bar, 0x7f0a5268);
        android.widget.ImageView avatar = contrastImage(block(header, 0x7f0a5259), View.NO_ID);
        FrameLayout content = block(block(block(root, 0x7f0a1ab4), 0x7f0a69fc), 0x7f0a6f4e);
        TuxTextView name = new TuxTextView(activity);
        name.setTextColor(Color.BLACK);
        FrameLayout bio = block(content, 0x7f0a6501);
        block(bio, 0x7f0a6553).addView(name);
        FrameLayout highlight = block(bio, View.NO_ID);
        FrameLayout cover = block(block(highlight, View.NO_ID), 0x7f0a1cdf);
        cover.setBackgroundColor(Color.RED);
        android.widget.TextView caption = contrastLabel(highlight, 0x7f0a933b);
        android.widget.TextView other = contrastLabel(bio, 0x7f0a933b);
        FrameLayout list = block(block(block(content, 0x7f0a2b98), 0x7f0a3cd2), 0x7f0a6261);
        FrameLayout chip = block(block(list, View.NO_ID), 0x7f0a5b14);
        android.widget.ImageView symbol = contrastImage(chip, 0x7f0a5b13);
        android.widget.TextView title = contrastLabel(chip, 0x7f0a5b15);
        ProfileContrast.observe(decor, false);
        decor.getViewTreeObserver().dispatchOnPreDraw();
        assertEquals(Color.WHITE, ((ColorDrawable) bar.getBackground()).getColor());
        assertEquals(Color.BLACK, name.getCurrentTextColor());
        pager.scrollTo(350, 0);
        decor.getViewTreeObserver().dispatchOnPreDraw();
        assertEquals(ThemeEngine.backgroundColor(activity), ((ColorDrawable) bar.getBackground()).getColor());
        assertEquals(ThemeEngine.backgroundColor(activity), ((ColorDrawable) status.getBackground()).getColor());
        assertEquals(ThemeEngine.textColor(activity), name.getCurrentTextColor());
        assertEquals(ThemeEngine.textColor(activity), title.getCurrentTextColor());
        assertEquals(ThemeEngine.textColor(activity), caption.getCurrentTextColor());
        assertEquals(Color.RED, ((ColorDrawable) cover.getBackground()).getColor());
        assertEquals(Color.BLACK, other.getCurrentTextColor());
        assertNotNull(symbol.getColorFilter());
        assertNull(avatar.getColorFilter());
        pager.scrollTo(0, 0);
        decor.getViewTreeObserver().dispatchOnPreDraw();
        assertEquals(Color.BLACK, title.getCurrentTextColor());
        assertEquals(Color.BLACK, caption.getCurrentTextColor());
        assertNull(symbol.getColorFilter());
        ThemeStateStore.saveUserPreset(activity, "default");
        decor.getViewTreeObserver().dispatchOnGlobalLayout();
        decor.getViewTreeObserver().dispatchOnPreDraw();
        assertEquals(Color.WHITE, ((ColorDrawable) bar.getBackground()).getColor());
    }

    @Test
    public void otherProfileRestoresEmptyPageAndSkipsHeaderPhoto() {
        FrameLayout root = block(profile, 0x7f0a64fe);
        FrameLayout nav = block(block(root, 0x7f0a5249), 0x7f0a5268);
        android.widget.ImageView avatar = contrastImage(block(nav, 0x7f0a5259), View.NO_ID);
        ThemeNavigation palette = new ThemeNavigation();
        palette.refresh(activity, "arctic_blue");
        palette.header(nav);
        assertNull(avatar.getColorFilter());
        FrameLayout content = block(block(block(root, 0x7f0a1ab4), 0x7f0a69fc), 0x7f0a6f4e);
        block(content, 0x7f0a6501);
        FrameLayout tabs = block(content, 0x7f0a847b);
        android.widget.ImageView grid = contrastImage(tabs, 0x7f0a36a5);
        FrameLayout empty = block(block(content, 0x7f0a647f), 0x7f0a7b66);
        android.widget.TextView title = contrastLabel(empty, 0x7f0a8692);
        android.widget.TextView details = contrastLabel(empty, 0x7f0a4e40);
        android.widget.TextView unrelated = contrastLabel(content, 0x7f0a8692);
        ProfileContrast.observe(decor, false);
        decor.getViewTreeObserver().dispatchOnPreDraw();
        assertNotNull(grid.getColorFilter());
        assertEquals(ThemeEngine.textColor(activity), title.getCurrentTextColor());
        assertEquals(ThemeEngine.secondaryTextColor(activity), details.getCurrentTextColor());
        assertEquals(Color.BLACK, unrelated.getCurrentTextColor());
        ThemeStateStore.saveUserPreset(activity, "default");
        decor.getViewTreeObserver().dispatchOnGlobalLayout();
        decor.getViewTreeObserver().dispatchOnPreDraw();
        assertEquals(Color.BLACK, title.getCurrentTextColor());
        assertNull(grid.getColorFilter());
    }

    private static final class RelationButton extends android.widget.TextView {
        RelationButton(Context context) { super(context); }
    }

    @Test
    public void dynamicListKeepsTheNativeRelationColorOnEveryBind() throws Exception {
        android.widget.TextView first = contrastLabel(profile, 0x7f0a7fff);
        FrameLayout pager = block(profile, 0x7f0a4e0e);
        RelationButton action = new RelationButton(activity);
        action.setId(0x7f0a6a49);
        action.setTextColor(Color.BLACK);
        action.setTextSize(12);
        pager.addView(action);
        action.layout(0, 0, 100, 40);
        // The pre-draw guard runs after the leaf pass and after every recycler bind.
        first.setText("Aktivität");
        Method detect = ThemeDynamicListGuardV3.class.getDeclaredMethod("detectScreen", View.class);
        detect.setAccessible(true);
        Object screen = detect.invoke(null, decor);
        Method draw = ThemeDynamicListGuardV3.class.getDeclaredMethod("style", View.class, screen.getClass());
        draw.setAccessible(true);
        android.widget.TextView subtitle = contrastLabel(pager, 0x7f0a6a54);
        subtitle.setTextSize(12);
        draw.invoke(null, decor, screen);
        assertEquals(ThemeEngine.secondaryTextColor(activity), subtitle.getCurrentTextColor());
        assertEquals(Color.BLACK, action.getCurrentTextColor());
        action.setTextColor(Color.WHITE);
        draw.invoke(null, decor, screen);
        assertEquals(Color.WHITE, action.getCurrentTextColor());
    }

    @Test
    public void activityHeaderRequiresBothTabsAndRespectsNativeFollowInk() throws Exception {
        FrameLayout hostPage = block(profile, 0x7f0a625f);
        FrameLayout page = block(hostPage, View.NO_ID);
        page.setBackgroundColor(Color.WHITE);
        FrameLayout scroll = block(page, 0x7f0a4e0d);
        FrameLayout tabs = block(scroll, 0x7f0a4e0c);
        FrameLayout activityTab = block(tabs, 0x7f0a7ffd);
        android.widget.TextView first = contrastLabel(activityTab, 0x7f0a7fff);
        android.widget.ImageView icon = contrastImage(activityTab, 0x7f0a7ffb);
        View marker = block(activityTab, 0x7f0a7ffe);
        marker.setBackgroundColor(Color.BLACK);
        android.widget.ImageView back = contrastImage(block(page, 0x7f0a4e09), 0x7f0a4e08);
        FrameLayout pager = block(page, 0x7f0a4e0e);
        ThemePanelContrast.settingsInsets(decor);
        assertFalse(ThemePanelContrast.ownsPlane(page));
        android.widget.TextView second = contrastLabel(block(tabs, 0x7f0a8014), 0x7f0a8016);
        RelationButton action = new RelationButton(activity);
        action.setId(0x7f0a6a49);
        action.setTextColor(Color.BLACK);
        action.setBackgroundColor(0xff6edbff);
        pager.addView(action);
        Method style = ThemeSurfaceStyler.class.getDeclaredMethod("styleLeaf",
                View.class, int.class, int.class, int.class, int.class);
        style.setAccessible(true);
        style.invoke(null, action, Color.CYAN, Color.WHITE, Color.GRAY, Color.GRAY);
        assertEquals(Color.BLACK, action.getCurrentTextColor());
        ThemePanelContrast.settingsInsets(decor);
        assertTrue(ThemePanelContrast.ownsPlane(page));
        assertTrue(ThemePanelContrast.ownsPlane(scroll));
        assertFalse(ThemePanelContrast.ownsPlane(pager));
        assertEquals(ThemeEngine.textColor(activity), first.getCurrentTextColor());
        assertEquals(ThemeEngine.textColor(activity), second.getCurrentTextColor());
        assertEquals(ThemeEngine.textColor(activity), marker.getBackgroundTintList().getDefaultColor());
        assertNotNull(back.getColorFilter());
        assertNotNull(icon.getColorFilter());
        assertEquals(Color.BLACK, action.getCurrentTextColor());
        ThemePanelContrast.restore(decor);
        assertNull(back.getColorFilter());
        assertNull(marker.getBackgroundTintList());
        assertEquals(Color.WHITE, ((ColorDrawable) page.getBackground()).getColor());
    }

    @Test
    public void profileViewersStyleBothEmptyAndPopulatedPagesWithoutRecoloringActions() {
        FrameLayout frame = block(profile, 0x7f0a625f);
        FrameLayout page = block(frame, View.NO_ID);
        block(page, 0x7f0a865c);
        FrameLayout empty = block(page, 0x7f0a7b66);
        android.widget.TextView title = contrastLabel(empty, 0x7f0a8692);
        android.widget.TextView detail = contrastLabel(empty, 0x7f0a4e40);
        ThemePanelContrast.settingsInsets(decor);
        assertFalse(ThemePanelContrast.ownsPlane(frame));
        contrastImage(empty, 0x7f0a3731);
        ThemePanelContrast.settingsInsets(decor);
        assertTrue(ThemePanelContrast.ownsPlane(empty));
        assertEquals(ThemeEngine.textColor(activity), title.getCurrentTextColor());
        assertEquals(ThemeEngine.secondaryTextColor(activity), detail.getCurrentTextColor());
        empty.setVisibility(View.GONE);
        FrameLayout list = block(page, 0x7f0a9ab9);
        FrameLayout row = block(list, 0x7f0a655a);
        android.widget.TextView name = contrastLabel(row, 0x7f0a9072);
        android.widget.TextView action = contrastLabel(row, 0x7f0a6a49);
        android.widget.ImageView avatar = contrastImage(row, 0x7f0a0938);
        ThemePanelContrast.settingsInsets(decor);
        assertTrue(ThemePanelContrast.ownsPlane(list));
        assertEquals(ThemeEngine.textColor(activity), name.getCurrentTextColor());
        assertEquals(Color.BLACK, action.getCurrentTextColor());
        assertNull(avatar.getColorFilter());
        ThemePanelContrast.restore(decor);
        assertEquals(Color.BLACK, name.getCurrentTextColor());
    }

    @Test
    public void largeAvatarStylesOnlyBackdropAndShareCaptions() {
        FrameLayout frame = block(profile, 0x7f0a284f);
        frame.setBackgroundColor(Color.WHITE);
        android.widget.ImageView photo = contrastImage(frame, 0x7f0a284e);
        FrameLayout share = block(frame, 0x7f0a284b);
        FrameLayout row = block(block(share, 0x7f0a14fa), View.NO_ID);
        android.widget.ImageView logo = contrastImage(row, 0x7f0a392f);
        android.widget.TextView title = contrastLabel(row, 0x7f0a7470);
        ThemePanelContrast.avatarPreview(decor);
        assertTrue(ThemePanelContrast.ownsPlane(frame));
        assertNull(photo.getColorFilter());
        assertNull(logo.getColorFilter());
        assertEquals(ThemeEngine.textColor(activity), title.getCurrentTextColor());
        ThemePanelContrast.restore(decor);
        assertEquals(Color.WHITE, ((ColorDrawable) frame.getBackground()).getColor());
    }

    @Test
    public void chatInkOnlyAffectsKnownMetadataAndComposerAndRestores() {
        FrameLayout chat = block(block(profile, 0x7f0a1523), 0x7f0a1517);
        FrameLayout list = block(chat, 0x7f0a69bc);
        FrameLayout input = block(block(chat, 0x7f0a9471), 0x7f0a3b65);
        android.widget.EditText field = new android.widget.EditText(activity);
        field.setTextColor(Color.BLACK);
        field.setHintTextColor(Color.DKGRAY);
        input.addView(field);
        android.widget.TextView stamp = new android.widget.TextView(activity);
        stamp.setId(0x7f0a501c);
        stamp.setTextColor(Color.BLACK);
        list.addView(stamp);
        android.widget.TextView bubble = new android.widget.TextView(activity);
        bubble.setId(0x7f0a386b);
        bubble.setTextColor(Color.MAGENTA);
        list.addView(bubble);
        ThemePanelContrast.visible(decor);
        assertEquals(ThemeEngine.secondaryTextColor(activity), stamp.getCurrentTextColor());
        assertEquals(ThemeEngine.secondaryTextColor(activity), field.getCurrentHintTextColor());
        assertEquals(ThemeEngine.textColor(activity), field.getCurrentTextColor());
        assertEquals(Color.MAGENTA, bubble.getCurrentTextColor());
        ThemeStateStore.saveUserPreset(activity, "default");
        ThemePanelContrast.visible(decor);
        assertEquals(Color.BLACK, stamp.getCurrentTextColor());
        assertEquals(Color.DKGRAY, field.getCurrentHintTextColor());
        assertEquals(Color.BLACK, field.getCurrentTextColor());
    }

    @Test
    public void friendsTitleSearchAndNavigationInsetAreIndependentOfStoryImages() {
        FrameLayout header = block(profile, 0x7f0a2f69);
        FrameLayout tabs = block(header, 0x7f0a802b);
        FrameLayout stories = block(header, 0x7f0a1627);
        android.widget.TextView label = new android.widget.TextView(activity);
        label.setId(0x7f0a8046);
        label.setTextColor(Color.BLACK);
        tabs.addView(label);
        android.widget.ImageView search = new android.widget.ImageView(activity);
        search.setId(0x7f0a36ff);
        block(header, 0x7f0a165a).addView(search);
        View nav = block(profile, 0x7f0a4c3e);
        View inset = block(profile, 0x7f0a23f8);
        inset.layout(0, decor.getHeight() - 48, nav.getWidth(), decor.getHeight());
        inset.setBackgroundColor(Color.WHITE);
        ThemePanelContrast.visible(decor);
        assertEquals(Color.WHITE, label.getCurrentTextColor());
        assertTrue(label.getShadowRadius() > 0);
        assertNotNull(search.getColorFilter());
        assertTrue(ThemePanelContrast.ownsPlane(inset));
        assertNull(stories.getBackground());
        assertEquals(Color.TRANSPARENT, ((ColorDrawable) header.getBackground()).getColor());
        ThemeStateStore.saveUserPreset(activity, "default");
        ThemePanelContrast.visible(decor);
        FeedOverlayContrast.refresh(profile);
        assertEquals(Color.BLACK, label.getCurrentTextColor());
        assertNull(search.getColorFilter());
        assertNull(header.getBackground());
        assertEquals(Color.WHITE, ((ColorDrawable) inset.getBackground()).getColor());
    }

    @Test
    public void invitationActionAndSiblingCloseUseIndependentColorsAndRestore() {
        FrameLayout inbox = block(profile, 0x7f0a2ef2);
        FrameLayout row = block(inbox, View.NO_ID);
        FrameLayout notice = block(row, 0x7f0a21f0);
        android.widget.Button action = new android.widget.Button(activity);
        action.setId(0x7f0a21eb);
        action.setTextColor(Color.WHITE);
        notice.addView(action);
        ThemePanelContrast.visible(decor);
        assertEquals(ThemeEngine.textColor(activity), action.getCurrentTextColor());
        android.widget.ImageView close = new android.widget.ImageView(activity);
        close.setId(0x7f0a21ec);
        block(row, 0x7f0a21ed).addView(close);
        ThemePanelContrast.visible(decor);
        assertNotNull(close.getColorFilter());
        ThemePanelContrast.restore(decor);
        assertEquals(Color.WHITE, action.getCurrentTextColor());
        assertNull(close.getColorFilter());
    }

    @Test
    public void bottomInsetRecoversAfterSearchWithoutFriendsMounted() {
        View nav = block(profile, 0x7f0a4c3e);
        View inset = block(profile, 0x7f0a23f8);
        inset.layout(0, decor.getHeight() - 48, nav.getWidth(), decor.getHeight());
        inset.setBackgroundColor(Color.WHITE);
        ThemePanelContrast.visible(decor);
        assertTrue(ThemePanelContrast.ownsPlane(inset));
        inset.setBackground(new ColorDrawable(Color.WHITE));
        ThemePanelContrast.visible(decor);
        assertTrue(ThemePanelContrast.ownsPlane(inset));
        ThemePanelContrast.restore(decor);
        assertEquals(Color.WHITE, ((ColorDrawable) inset.getBackground()).getColor());
    }

    @Test
    public void centerUsesDarkInsetsWithoutOverwritingTheWebRenderer() {
        FrameLayout frame = block(profile, 0x7f0a6dd0);
        FrameLayout body = block(frame, 0x7f0a0180);
        frame.setBackgroundColor(Color.WHITE);
        ThemePanelContrast.sparkInsets(decor, body);
        assertTrue(ThemePanelContrast.ownsPlane(frame));
        assertNull(body.getBackground());
        ThemePanelContrast.restore(decor);
        assertEquals(Color.WHITE, ((ColorDrawable) frame.getBackground()).getColor());
    }

    @Test
    public void feedSearchRequiresTheMagnifierAndOnlyTouchesTheSearchStrip() {
        FrameLayout container = block(block(profile, 0x7f0a3be4), 0x7f0a19d9);
        FrameLayout strip = block(container, 0x7f0a2b85);
        FrameLayout row = block(strip, 0x7f0a70cb);
        android.widget.TextView caption = contrastLabel(row, 0x7f0a70ca);
        android.widget.TextView unrelated = contrastLabel(container, 0x7f0a70ca);
        ThemePanelContrast.visible(decor);
        assertEquals(Color.BLACK, caption.getCurrentTextColor());
        android.widget.ImageView lens = contrastImage(row, 0x7f0a19d1);
        android.widget.ImageView arrow = contrastImage(strip, 0x7f0a7003);
        ThemePanelContrast.visible(decor);
        assertTrue(ThemePanelContrast.ownsPlane(strip));
        assertEquals(ThemeEngine.textColor(activity), caption.getCurrentTextColor());
        assertEquals(Color.BLACK, unrelated.getCurrentTextColor());
        assertNotNull(lens.getColorFilter());
        assertNotNull(arrow.getColorFilter());
        ThemePanelContrast.restore(decor);
        assertNull(strip.getBackground());
        assertNull(lens.getColorFilter());
        assertEquals(Color.BLACK, caption.getCurrentTextColor());
    }

    @Test
    public void playlistNeedsTheFullStripBeforeRecoloringAnonymousLabels() {
        FrameLayout strip = block(block(block(profile, 0x7f0a3be4), 0x7f0a19d9), 0x7f0a6dc1);
        android.widget.TextView label = new android.widget.TextView(activity);
        label.setTextColor(Color.BLACK);
        block(strip, View.NO_ID).addView(label);
        ThemePanelContrast.visible(decor);
        assertEquals(Color.BLACK, label.getCurrentTextColor());
        FrameLayout play = block(strip, 0x7f0a19d7);
        android.widget.TextView all = contrastLabel(block(play, View.NO_ID), 0x7f0a125d);
        ThemePanelContrast.visible(decor);
        assertTrue(Color.alpha(((ColorDrawable) strip.getBackground()).getColor()) < 255);
        assertEquals(ThemeEngine.textColor(activity), all.getCurrentTextColor());
        assertTrue(ThemePanelContrast.ownsPlane(strip));
        assertEquals(ThemeEngine.textColor(activity), label.getCurrentTextColor());
        ThemePanelContrast.restore(decor);
        assertNull(strip.getBackground());
        assertEquals(Color.BLACK, label.getCurrentTextColor());
    }

    @Test
    public void communityTargetsTheGutterAndFooterWhileLeavingThumbnailsAlone() {
        FrameLayout page = block(profile, 0x7f0a29ed);
        View gap = block(page, 0x7f0a29ec);
        gap.setBackgroundColor(Color.WHITE);
        FrameLayout grid = block(block(page, 0x7f0a69fc), 0x7f0a29c6);
        FrameLayout tile = block(grid, 0x7f0a61df);
        tile.setBackgroundColor(Color.WHITE);
        View poster = block(tile, 0x7f0a39ca);
        android.widget.TextView description = new android.widget.TextView(activity);
        description.setId(0x7f0a93f8);
        description.setTextColor(Color.BLACK);
        block(tile, 0x7f0a29df).addView(description);
        page.setAlpha(0f);
        ThemePanelContrast.visible(decor);
        assertEquals(Color.BLACK, description.getCurrentTextColor());
        page.setAlpha(1f);
        ThemePanelContrast.visible(decor);
        assertEquals(ThemeEngine.textColor(activity), description.getCurrentTextColor());
        assertTrue(ThemePanelContrast.ownsPlane(gap));
        assertNull(poster.getBackground());
        assertNotNull(tile.getBackgroundTintList());
        ThemePanelContrast.restore(decor);
        assertNull(tile.getBackgroundTintList());
        assertEquals(Color.WHITE, ((ColorDrawable) gap.getBackground()).getColor());
        assertEquals(Color.BLACK, description.getCurrentTextColor());
    }

    @Test
    public void preferenceEndsOnlyTintWideStripsInsideKnownRows() throws Exception {
        FrameLayout list = new FrameLayout(activity);
        FrameLayout row = new FrameLayout(activity);
        FrameLayout wrapper = new FrameLayout(activity);
        View cell = new View(activity);
        View strip = new View(activity);
        View narrow = new View(activity);
        list.setId(0x7f0a45d0);
        row.setId(0x7f0a1495);
        cell.setId(0x7f0a1498);
        profile.addView(list);
        list.addView(row);
        row.addView(wrapper);
        row.addView(strip);
        row.addView(narrow);
        wrapper.addView(cell);
        strip.setBackgroundColor(Color.WHITE);
        narrow.setBackgroundColor(Color.WHITE);
        list.layout(0, 0, 400, 180);
        row.layout(0, 0, 400, 150);
        wrapper.layout(8, 6, 392, 150);
        cell.layout(0, 0, 384, 144);
        strip.layout(8, 0, 392, 6);
        narrow.layout(8, 0, 18, 6);
        java.lang.reflect.Constructor<ThemePanelContrast> ctor =
                ThemePanelContrast.class.getDeclaredConstructor(Context.class);
        ctor.setAccessible(true);
        Method applyEnds = ThemePanelContrast.class.getDeclaredMethod("preferenceEnds", ViewGroup.class);
        applyEnds.setAccessible(true);
        applyEnds.invoke(ctor.newInstance(activity), row);
        assertEquals(ThemeEngine.surfaceColor(activity), strip.getBackgroundTintList().getDefaultColor());
        assertNull(narrow.getBackgroundTintList());
        ThemePanelContrast.restore(profile);
        assertNull(strip.getBackgroundTintList());
    }

    @Test
    public void nativeBarCannotBecomeARoundedInboxRow() throws Exception {
        FrameLayout bar = new FrameLayout(activity);
        bar.setId(ThemeNavigation.BOTTOM);
        profile.addView(bar);
        bar.layout(0, 620, 400, 678);
        for (int i = 0; i < 4; i++) {
            android.widget.TextView tab = new android.widget.TextView(activity);
            tab.setText("Tab " + i);
            bar.addView(tab);
            tab.layout(i * 100, 0, i * 100 + 80, 52);
        }
        ThemeNativeTargets.navigation(bar);
        Drawable nativeBar = bar.getBackground();
        Class<?> info = Class.forName(ThemeDynamicListGuardV3.class.getName() + "$ScreenInfo");
        java.lang.reflect.Constructor<?> ctor = info.getDeclaredConstructor(int.class, int.class);
        ctor.setAccessible(true);
        invoke(ThemeDynamicListGuardV3.class, "style", new Class<?>[]{View.class, info},
                host, ctor.newInstance(1, 80));
        assertSame(nativeBar, bar.getBackground());
        assertFalse(bar.getClipToOutline());
    }

    @Test
    public void activityCenterRequiresItsOwnPressedMenuCell() {
        FrameLayout rows = block(drawer, 0x7f0a64c9);
        FrameLayout section = block(rows, View.NO_ID);
        FrameLayout row = block(section, View.NO_ID);
        FrameLayout parent = block(row, View.NO_ID);
        FrameLayout cell = block(parent, 0x7f0a1498);
        android.widget.TextView label = new android.widget.TextView(activity);
        label.setId(0x7f0a8692);
        label.setText("Aktivitätszentrum");
        cell.addView(label);
        assertFalse(SparkPanel.centerPressed(rows));
        row.setPressed(true);
        assertTrue(SparkPanel.centerPressed(rows));
        label.setText("Einstellungen und Datenschutz");
        assertFalse(SparkPanel.centerPressed(rows));
        row.setPressed(false);
        label.setText("Activity center");
        parent.setPressed(true);
        assertTrue(SparkPanel.centerPressed(rows));
        row.setVisibility(View.GONE);
        assertFalse(SparkPanel.centerPressed(rows));
    }

    @Test
    public void disclosureIsScopedToTheBottomOfTheVideoAndRestores() {
        FrameLayout video = block(profile, 0x7f0a8843);
        FrameLayout disclosure = block(block(video, 0x7f0a3bec), 0x7f0a19d4);
        android.widget.TextView label = new android.widget.TextView(activity);
        label.setTextColor(Color.BLACK);
        disclosure.addView(label);
        android.widget.TextView unrelated = new android.widget.TextView(activity);
        unrelated.setTextColor(Color.BLACK);
        block(video, 0x7f0a19d4).addView(unrelated);
        FeedOverlayContrast.refresh(profile);
        assertEquals(Color.WHITE, label.getCurrentTextColor());
        assertTrue(label.getShadowRadius() > 0);
        assertEquals(Color.BLACK, unrelated.getCurrentTextColor());
        ThemeStateStore.saveUserPreset(activity, "default");
        FeedOverlayContrast.refresh(profile);
        assertEquals(Color.BLACK, label.getCurrentTextColor());
    }

    @Test
    public void activityCenterRoutesIncludeTheSubmenusButExcludeOtherDestinations() {
        assertTrue(SparkPanel.centerRoute("https://www.tiktok.com/activity_center/index.html#/comments"));
        assertTrue(SparkPanel.centerRoute("https://a.tiktokcdn.com/obj/activity_center/search_history/"));
        assertFalse(SparkPanel.centerRoute("https://www.tiktok.com/unrelated?url=/activity_center/index.html"));
        assertFalse(SparkPanel.centerRoute("https://example.com/activity_center/index.html"));
        assertFalse(SparkPanel.centerRoute("https://www.tiktok.com/activity_center/../other"));
        assertFalse(SparkPanel.centerRoute("https://www.tiktok.com@other.example/activity_center/"));
    }

    private static final class WebKitView extends View {
        WebKitView(Context context) { super(context); }
    }

    private FrameLayout adPage(FrameLayout body) {
        FrameLayout owner = block(body, View.NO_ID);
        FrameLayout page = new FrameLayout(activity) {
            @Override public boolean isHardwareAccelerated() { return true; }
        };
        page.setId(0x7f0a0383);
        owner.addView(page);
        block(page, View.NO_ID).addView(new WebKitView(activity));
        return page;
    }

    @Test
    public void adReviewsAreThemedBehindAHiddenPageWithTheSameId() {
        FrameLayout screen = block(profile, 0x7f0a625f);
        FrameLayout container = block(screen, View.NO_ID);
        block(container, 0x7f0a524a);
        block(container, 0x7f0a8005);
        FrameLayout body = block(container, 0x7f0a2f57);
        FrameLayout history = adPage(body);
        FrameLayout reviews = adPage(body);
        ((View) history.getParent()).setVisibility(View.GONE);
        assertSame(history, body.findViewById(0x7f0a0383));
        ThemePanelContrast.settingsInsets(decor);
        assertEquals(View.LAYER_TYPE_NONE, history.getLayerType());
        assertEquals(View.LAYER_TYPE_HARDWARE, reviews.getLayerType());
        ((View) history.getParent()).setVisibility(View.VISIBLE);
        ((View) reviews.getParent()).setVisibility(View.GONE);
        ThemePanelContrast.settingsInsets(decor);
        assertEquals(View.LAYER_TYPE_HARDWARE, history.getLayerType());
        ThemePanelContrast.restore(decor);
        assertEquals(View.LAYER_TYPE_NONE, reviews.getLayerType());
        assertEquals(View.LAYER_TYPE_NONE, history.getLayerType());
    }

    @Test
    public void adHistoryUsesTheNativeHostAndOnlyStylesKnownLabels() {
        FrameLayout screen = block(profile, 0x7f0a625f);
        FrameLayout container = block(screen, View.NO_ID);
        block(container, 0x7f0a524a);
        FrameLayout body = block(container, 0x7f0a2f57);
        FrameLayout list = block(body, 0x7f0a6d5e);
        android.widget.TextView label = new android.widget.TextView(activity);
        label.setId(0x7f0a8f33);
        label.setTextColor(Color.BLACK);
        list.addView(label);
        ThemePanelContrast.settingsInsets(decor);
        assertFalse(ThemePanelContrast.ownsPlane(body));
        block(container, 0x7f0a8005);
        ThemePanelContrast.settingsInsets(decor);
        assertTrue(ThemePanelContrast.ownsPlane(body));
        assertEquals(ThemeEngine.textColor(activity), label.getCurrentTextColor());
        ThemePanelContrast.restore(decor);
        assertNull(body.getBackground());
        assertEquals(Color.BLACK, label.getCurrentTextColor());
    }

    @Test
    public void notificationInsetsCoverAnonymousWrapperAndRestoreNativeBackground() {
        FrameLayout column = new FrameLayout(activity);
        FrameLayout wrapper = new FrameLayout(activity);
        View compose = new View(activity);
        profile.setId(0x7f0a625f);
        column.setId(0x7f0a2f56);
        compose.setId(0x7f0a1a66);
        profile.addView(column);
        column.addView(wrapper);
        wrapper.addView(compose);
        Drawable white = new ColorDrawable(Color.WHITE);
        wrapper.setBackground(white);
        wrapper.setPadding(3, 4, 5, 6);
        ThemePanelContrast.settingsInsets(host);
        Drawable themed = wrapper.getBackground();
        assertEquals(ThemeEngine.surfaceColor(activity) | 0xff000000, ((ColorDrawable) themed).getColor());
        assertEquals(4, wrapper.getPaddingTop());
        ThemePanelContrast.settingsInsets(host);
        assertSame(themed, wrapper.getBackground());
        ThemePanelContrast.restore(host);
        assertSame(white, wrapper.getBackground());
        assertNull(column.getBackground());
    }

    @Test
    public void downloadDialogRestylesLateRecipientsWithoutTintingPhotosOrSharingApps() throws Exception {
        Field resourceNames = ThemePanelContrast.class.getDeclaredField("NAMES");
        resourceNames.setAccessible(true);
        @SuppressWarnings("unchecked")
        android.util.SparseArray<String> names = (android.util.SparseArray<String>) resourceNames.get(null);
        int key = 0x7f0aff00;
        String[] entries = {"yau","ybb","yay","yax","iud","y66","hd5","nsj","xv6","ipe","if1","hkb"};
        for (int i = 0; i < entries.length; i++) names.put(key + i, entries[i]);
        try {
            FrameLayout cached = block(profile, ThemeNavigation.CONTENT);
            android.widget.TextView stale = contrastLabel(cached, 0x7f0a5257);
            cached.setVisibility(View.GONE);
            FrameLayout scrim = block(profile, key + 11);
            scrim.setBackgroundColor(Color.BLACK);
            FrameLayout sheet = block(block(scrim, key + 10), key);
            FrameLayout bar = block(sheet, key + 1);
            bar.setBackgroundColor(Color.WHITE);
            Drawable originalBar = bar.getBackground();
            FrameLayout hidden = block(bar, ThemeNavigation.CONTENT);
            android.widget.TextView hiddenTitle = contrastLabel(hidden, 0x7f0a5257);
            hidden.setVisibility(View.GONE);
            FrameLayout header = block(block(bar, View.NO_ID), ThemeNavigation.CONTENT);
            FrameLayout slot = block(header, 0x7f0a5259);
            block(slot, View.NO_ID).setVisibility(View.GONE);
            android.widget.TextView heading = contrastLabel(slot, 0x7f0a5257);
            heading.setText("Teilen bei");
            heading.setBackgroundColor(Color.WHITE);
            Drawable originalTitle = heading.getBackground();
            FrameLayout inner = block(block(sheet, key + 2), key + 3);
            FrameLayout content = block(block(inner, View.NO_ID), key + 4);
            FrameLayout carousel = block(block(content, key + 5), 0x7f0a14fa);
            android.widget.ImageView logo = contrastImage(carousel, 0x7f0a746f);
            android.widget.TextView section = contrastLabel(content, key + 8);
            ThemePanelContrast.recognizeDialog(profile);
            assertFalse(ThemePanelContrast.ownsPlane(content));
            assertEquals(Color.BLACK, heading.getCurrentTextColor());
            FrameLayout gap = block(content, key + 9);
            gap.setBackgroundColor(Color.WHITE);
            ThemePanelContrast.recognizeDialog(profile);
            // The skeleton must be dark before the recipient adapter attaches.
            assertEquals(Color.BLACK, stale.getCurrentTextColor());
            assertTrue(ThemePanelContrast.ownsPlane(content));
            assertEquals(ThemeEngine.textColor(activity), heading.getCurrentTextColor());
            assertEquals(ThemeEngine.surfaceColor(activity) | Color.BLACK,
                    ((ColorDrawable) bar.getBackground()).getColor());
            assertEquals(Color.BLACK, hiddenTitle.getCurrentTextColor());
            assertNull(hiddenTitle.getBackground());
            // Switch the active child without replacing the bar. A plain
            // findViewById still returns the first, now invisible, title.
            header.setVisibility(View.GONE);
            hidden.setVisibility(View.VISIBLE);
            hiddenTitle.setText("Share to");
            ThemePanelContrast.visible(profile);
            assertEquals(ThemeEngine.textColor(activity), hiddenTitle.getCurrentTextColor());
            hidden.setVisibility(View.GONE);
            header.setVisibility(View.VISIBLE);
            heading.setTextColor(Color.BLACK);
            FrameLayout list = block(content, key + 6);
            list.setBackgroundColor(Color.WHITE);
            ThemePanelContrast.recognizeDialog(profile);
            assertTrue(ThemePanelContrast.ownsPlane(content));
            assertTrue(ThemePanelContrast.ownsPlane(gap));
            assertTrue(ThemePanelContrast.ownsPlane(list));
            assertEquals(ThemeEngine.textColor(activity), heading.getCurrentTextColor());
            assertEquals(ThemeEngine.textColor(activity), section.getCurrentTextColor());
            assertEquals(Color.TRANSPARENT, ((ColorDrawable) heading.getBackground()).getColor());
            heading.setTextColor(Color.BLACK);
            FrameLayout row = block(list, key + 7);
            row.setBackgroundColor(Color.WHITE);
            android.widget.ImageView avatar = contrastImage(row, View.NO_ID);
            android.widget.TextView name = contrastLabel(row, 0x7f0a5240);
            android.widget.Button send = new android.widget.Button(activity);
            send.setId(0x7f0a106f);
            send.setBackgroundColor(Color.WHITE);
            send.setTextColor(Color.WHITE);
            row.addView(send);
            ThemePanelContrast.visible(profile);
            assertEquals(ThemeEngine.textColor(activity), name.getCurrentTextColor());
            assertEquals(ThemeEngine.textColor(activity), heading.getCurrentTextColor());
            assertEquals(ThemeEngine.surfaceColor(activity) | Color.BLACK, row.getBackgroundTintList().getDefaultColor());
            assertEquals(ThemeEngine.dividerColor(activity), send.getBackgroundTintList().getDefaultColor());
            assertEquals(ThemeEngine.textColor(activity), send.getCurrentTextColor());
            assertNull(avatar.getColorFilter());
            assertNull(logo.getColorFilter());
            assertNull(scrim.getBackgroundTintList());
            name.setTextColor(Color.RED);
            send.setBackgroundTintList(android.content.res.ColorStateList.valueOf(Color.CYAN));
            ThemePanelContrast.visible(profile);
            assertEquals(ThemeEngine.textColor(activity), name.getCurrentTextColor());
            assertEquals(Color.BLACK, send.getCurrentTextColor());
            ThemePanelContrast.restore(profile);
            assertEquals(Color.RED, name.getCurrentTextColor());
            assertSame(originalTitle, heading.getBackground());
            assertEquals(Color.BLACK, heading.getCurrentTextColor());
            assertEquals(Color.WHITE, send.getCurrentTextColor());
            assertEquals(Color.CYAN, send.getBackgroundTintList().getDefaultColor());
            assertEquals(Color.WHITE, ((ColorDrawable) list.getBackground()).getColor());
            assertNull(row.getBackgroundTintList());
            assertSame(originalBar, bar.getBackground());
            assertEquals(Color.BLACK, hiddenTitle.getCurrentTextColor());
            profile.removeView(cached);
            bar.removeView(hidden);
            inner.removeAllViews();
            heading.setText("Unrelated");
            ThemePanelContrast.recognizeDialog(profile);
            assertEquals(Color.BLACK, heading.getCurrentTextColor());
            heading.setText("Teilen bei");
            ThemePanelContrast.recognizeDialog(profile);
            assertEquals(ThemeEngine.textColor(activity), heading.getCurrentTextColor());
            ThemePanelContrast.restore(profile);
            assertSame(originalTitle, heading.getBackground());
        } finally {
            for (int i = 0; i < entries.length; i++) names.remove(key + i);
        }
    }

    @Test
    public void feedHeaderIsTransparentAndRestoresTikTokDrawables() {
        FrameLayout feed = block(profile, 0x7f0a2d3a);
        android.widget.ImageView shadow = contrastImage(feed, 0x7f0a867f);
        shadow.setAlpha(.65f);
        FrameLayout header = block(feed, 0x7f0a8624);
        View status = block(header, 0x7f0a7b2e);
        FrameLayout wrapper = block(header, View.NO_ID);
        FrameLayout tabs = block(wrapper, 0x7f0a6d86);
        android.widget.TextView label = contrastLabel(tabs, android.R.id.text1);
        for (View part : new View[]{tabs, wrapper, status}) part.setBackgroundColor(Color.BLACK);
        FeedOverlayContrast.refresh(feed);
        for (View part : new View[]{tabs, wrapper, status})
            assertEquals(Color.TRANSPARENT, ((ColorDrawable) part.getBackground()).getColor());
        assertEquals(0f, shadow.getAlpha(), .01f);
        assertEquals(Color.WHITE, label.getCurrentTextColor());
        assertTrue(label.getShadowRadius() > 0);
        ThemeStateStore.saveUserPreset(activity, "default");
        FeedOverlayContrast.refresh(feed);
        for (View part : new View[]{tabs, wrapper, status})
            assertEquals(Color.BLACK, ((ColorDrawable) part.getBackground()).getColor());
        assertEquals(.65f, shadow.getAlpha(), .01f);
    }

    @Test
    public void glassUsesTheVideoEdgeAndFindsLateRenderersOnlyInsideThePlayer() throws Exception {
        FeedGlass glass = new FeedGlass();
        FrameLayout slot = block(profile, 0x7f0a5c76);
        FrameLayout inner = block(slot, View.NO_ID);
        Method renderer = FeedGlass.class.getDeclaredMethod("renderer", ViewGroup.class, int.class);
        renderer.setAccessible(true);
        assertNull(renderer.invoke(glass, slot, 3));
        android.view.TextureView video = new android.view.TextureView(activity);
        inner.addView(video);
        video.layout(0, 0, 350, 240);
        assertSame(video, renderer.invoke(glass, slot, 3));
        video.setVisibility(View.GONE);
        assertNull(renderer.invoke(glass, slot, 3));

        android.graphics.Bitmap grid = android.graphics.Bitmap.createBitmap(8, 12,
                android.graphics.Bitmap.Config.ARGB_8888);
        Method shade = FeedGlass.class.getDeclaredMethod("shade", android.graphics.Bitmap.class);
        shade.setAccessible(true);
        Field colours = FeedGlass.class.getDeclaredField("colours");
        colours.setAccessible(true);
        grid.eraseColor(Color.RED);
        shade.invoke(glass, grid);
        int[] red = ((int[]) colours.get(glass)).clone();
        for (int y = 0; y < 10; y++) for (int x = 0; x < 8; x++) grid.setPixel(x, y, Color.BLUE);
        shade.invoke(glass, grid);
        assertArrayEquals(red, (int[]) colours.get(glass));
        grid.eraseColor(Color.BLUE);
        shade.invoke(glass, grid);
        int[] blue = (int[]) colours.get(glass);
        assertTrue(Color.red(red[3]) > Color.red(blue[3]));
        assertTrue(Color.blue(blue[3]) > Color.blue(red[3]));
    }

    @Test
    public void navigationGlassNeedsAVisiblePlayerAndRestoresOnDefault() {
        FrameLayout column = block(profile, 0x7f0a4c43);
        FrameLayout wrap = block(column, 0x7f0a9a2c);
        wrap.layout(0, 0, 350, 240);
        FrameLayout cell = block(block(wrap, 0x7f0a9b0f), 0x7f0a9a4f);
        block(cell, 0x7f0a8843);
        View player = block(cell, 0x7f0a5c76);
        FrameLayout nav = block(column, ThemeNavigation.BOTTOM);
        nav.layout(0, 240, 350, 300);
        nav.setBackgroundColor(Color.RED);
        Drawable original = nav.getBackground();
        ThemeNavigation palette = new ThemeNavigation();
        palette.refresh(activity, "arctic_blue");
        player.setVisibility(View.GONE);
        assertFalse(new FeedGlass().update(nav, palette));
        player.setVisibility(View.VISIBLE);
        ThemeNativeTargets.navigation(nav);
        assertFalse(nav.getBackground() instanceof ColorDrawable);
        assertNotNull(nav.getBackground());
        ThemeStateStore.saveUserPreset(activity, "default");
        ThemeNativeTargets.navigation(nav);
        assertSame(original, nav.getBackground());
    }

    @Test
    public void recognizedSheetRestoresNativeTintAndLabel() {
        android.widget.TextView label = new android.widget.TextView(activity);
        label.setText("Senden an");
        label.setTextColor(Color.BLACK);
        profile.addView(label);
        profile.setBackgroundColor(Color.WHITE);
        ThemePanelContrast.recognizeDialog(profile);
        assertEquals(ThemeEngine.textColor(activity), label.getCurrentTextColor());
        assertEquals(ThemeEngine.surfaceColor(activity), profile.getBackgroundTintList().getDefaultColor());
        ThemePanelContrast.restore(profile);
        assertEquals(Color.BLACK, label.getCurrentTextColor());
        assertNull(profile.getBackgroundTintList());
    }

    @Test
    public void nativeProfileFollowsDrawerScrollWithoutMovingAnUnrelatedView() {
        FrameLayout unrelated = new FrameLayout(activity);
        host.addView(unrelated);
        unrelated.layout(0, 0, 400, 700);
        ThemeNativeTargets.profilePage(profile);
        ThemeNativeTargets.sidebar(drawer);
        for (int scroll : new int[]{1, 23, 220, 280, 140, 0}) {
            host.scrollTo(scroll, 0);
            ThemeNativeTargets.profilePage(profile);
            assertEquals(0, screenX(profile));
            assertEquals(400 - scroll, screenX(drawer));
            assertEquals(0, unrelated.getTranslationX(), 0f);
            // A second observer pass must not briefly reset or accumulate translation.
            ThemeNativeTargets.profilePage(profile);
            assertEquals(0, screenX(profile));
        }
    }

    @Test
    public void pagerDrawCorrectsScrollAdvancedAfterPreDrawIncludingClosingFrame() {
        FrameLayout unrelatedPager = new FrameLayout(activity);
        host.addView(unrelatedPager);
        unrelatedPager.layout(0, 0, 400, 700);
        ThemeNativeTargets.profilePage(profile);
        ThemeNativeTargets.sidebar(drawer);
        int previousScroll = 0;
        for (int scroll : new int[]{1, 23, 220, 280, 140, 0}) {
            decor.getViewTreeObserver().dispatchOnPreDraw();
            host.scrollTo(scroll, 0); // Native computeScroll runs after the observer pass.
            assertEquals(previousScroll - scroll, screenX(profile));
            ThemeNativeTargets.beforePagerDraw(unrelatedPager);
            assertEquals(previousScroll - scroll, screenX(profile));
            ThemeNativeTargets.beforePagerDraw(host);
            assertEquals(0, screenX(profile));
            assertEquals(400 - scroll, screenX(drawer));
            assertEquals(0f, unrelatedPager.getTranslationX(), 0f);
            ThemeNativeTargets.beforePagerDraw(host);
            assertEquals(0, screenX(profile));
            previousScroll = scroll;
        }
        assertTrue(host.getClipChildren());
        assertTrue(host.getClipToPadding());

        host.scrollTo(180, 0);
        ThemeNativeTargets.beforePagerDraw(host);
        assertEquals(0, screenX(profile));
        ThemeStateStore.saveUserPreset(activity, "default");
        ThemeNativeTargets.beforePagerDraw(host);
        assertEquals(-180, screenX(profile));
        assertEquals(0f, profile.getTranslationX(), 0f);
        assertTrue(host.getClipChildren());
        assertTrue(host.getClipToPadding());
    }

    @Test
    public void nativeDirectClosingTranslationDoesNotResurrectAnOldOffset() {
        drawer.layout(80, 0, 400, 700);
        ThemeNativeTargets.sidebar(drawer);
        for (int translation : new int[]{-160, -80, 0}) {
            profile.setTranslationX(translation);
            ThemeNativeTargets.profilePage(profile);
            assertEquals(0, screenX(profile));
        }
        drawer.setVisibility(View.GONE);
        ThemeNativeTargets.profilePage(profile);
        assertEquals(0, screenX(profile));
    }

    @Test
    public void nestedProfilePageStaysVisibleWithoutMovingItsHostOrDrawer() {
        host.removeView(profile);
        FrameLayout page = new FrameLayout(activity);
        host.addView(page, 0, new FrameLayout.LayoutParams(400, 700));
        page.addView(profile, new FrameLayout.LayoutParams(400, 700));
        page.layout(0, 0, 400, 700);
        profile.layout(0, 0, 400, 700);
        profile.setPadding(7, 11, 13, 17);
        Drawable original = new ColorDrawable(Color.MAGENTA);
        profile.setBackground(original);
        drawer.layout(80, 0, 400, 700);
        ThemeNativeTargets.sidebar(drawer);
        page.setTranslationX(-160);
        ThemeNativeTargets.profilePage(profile);
        assertEquals(0, screenX(profile));
        assertEquals(-160f, page.getTranslationX(), 0f);
        assertEquals(80, screenX(drawer));
        assertFalse(page.getClipChildren());
        assertFalse(page.getClipToPadding());
        assertTrue(ThemeNativeTargets.isOwned(profile));
        assertSame(original, profile.getBackground());
        assertEquals(7, profile.getPaddingLeft());
        assertEquals(11, profile.getPaddingTop());
        drawer.setVisibility(View.GONE);
        page.setTranslationX(0);
        ThemeNativeTargets.profilePage(profile);
        assertEquals(0, screenX(profile));
        assertTrue(page.getClipChildren());
        assertTrue(page.getClipToPadding());
    }

    @Test
    public void sidebarHasOneTranslucentFillAndDefaultRestoresNativeDrawables() {
        FrameLayout filler = new FrameLayout(activity);
        drawer.addView(filler);
        Drawable nativeRoot = new ColorDrawable(Color.BLACK);
        Drawable nativeChild = new ColorDrawable(0xff121212);
        drawer.setBackground(nativeRoot);
        filler.setBackground(nativeChild);
        ThemeNativeTargets.sidebar(drawer);
        assertEquals(ThemeEngine.surfaceColor(activity), ((ColorDrawable) drawer.getBackground()).getColor());
        assertTrue(Color.alpha(((ColorDrawable) drawer.getBackground()).getColor()) < 255);
        assertEquals(Color.TRANSPARENT, ((ColorDrawable) filler.getBackground()).getColor());
        ThemeStateStore.saveUserPreset(activity, "default");
        ThemeNativeTargets.sidebar(drawer);
        assertSame(nativeRoot, drawer.getBackground());
        assertSame(nativeChild, filler.getBackground());
    }

    @Test
    public void nativeChatRootExcludesAllMessageRowsFromCardHeuristics() throws Exception {
        android.widget.TextView title = new android.widget.TextView(activity);
        title.setText("Einstellungen und Datenschutz");
        profile.addView(title);
        FrameLayout message = new FrameLayout(activity);
        profile.addView(message);
        message.layout(0, 100, 400, 190);
        Drawable nativeBubble = new ColorDrawable(Color.MAGENTA);
        message.setBackground(nativeBubble);
        ThemeNativeTargets.chat(profile);
        invoke(ThemeEngine.class, "applyActivity", new Class<?>[]{Activity.class}, activity);
        assertTrue(ThemeNativeTargets.hasChat(decor));
        assertSame(nativeBubble, message.getBackground());
    }

    @Test
    public void searchLateSuggestionFillMapsWhileMediaStaysUntouched() {
        ThemeNativeTargets.search(profile);
        FrameLayout suggestions = new FrameLayout(activity);
        suggestions.setBackgroundColor(0xff121212);
        profile.addView(suggestions);
        android.widget.ImageView media = new android.widget.ImageView(activity);
        Drawable image = new ColorDrawable(Color.BLACK);
        media.setBackground(image);
        suggestions.addView(media);
        ThemeNativeTargets.search(profile);
        assertEquals(ThemeEngine.backgroundColor(activity), ((ColorDrawable) suggestions.getBackground()).getColor());
        assertSame(image, media.getBackground());
    }

    @Test
    public void navigationNativeRepaintGetsThemeAlphaAndPreservesLatestDefault() {
        ThemeNativeTargets.navigation(drawer);
        Drawable repaint = new ColorDrawable(Color.BLACK);
        drawer.setBackground(repaint);
        ThemeNativeTargets.navigation(drawer);
        assertEquals(ThemeEngine.surfaceColor(activity), ((ColorDrawable) drawer.getBackground()).getColor());
        ThemeStateStore.saveUserPreset(activity, "default");
        ThemeNativeTargets.navigation(drawer);
        assertSame(repaint, drawer.getBackground());
    }

    @Test
    public void actualNavigationBarHasThemeFillAndSeparatorKeepsItsOwnRole() {
        View separator = new View(activity);
        separator.setBackgroundColor(Color.WHITE);
        host.addView(separator, new FrameLayout.LayoutParams(400, 1));
        drawer.setBackgroundColor(Color.BLACK);
        FrameLayout tabBackground = new FrameLayout(activity);
        tabBackground.setBackgroundColor(Color.BLACK);
        drawer.addView(tabBackground);
        ThemeNativeTargets.navigation(drawer);
        ThemeNativeTargets.navigationDivider(separator);
        assertEquals(ThemeEngine.surfaceColor(activity), ((ColorDrawable) drawer.getBackground()).getColor());
        assertTrue(Color.alpha(((ColorDrawable) drawer.getBackground()).getColor()) < 255);
        assertEquals(Color.TRANSPARENT, ((ColorDrawable) tabBackground.getBackground()).getColor());
        assertEquals(ThemeEngine.dividerColor(activity), ((ColorDrawable) separator.getBackground()).getColor());
        drawer.setBackgroundColor(Color.BLACK); // TikTok repaints when switching back to FYP.
        ThemeNativeTargets.navigation(drawer);
        assertEquals(ThemeEngine.surfaceColor(activity), ((ColorDrawable) drawer.getBackground()).getColor());
        ThemeStateStore.saveUserPreset(activity, "default");
        ThemeNativeTargets.navigation(drawer);
        ThemeNativeTargets.navigationDivider(separator);
        assertEquals(Color.BLACK, ((ColorDrawable) drawer.getBackground()).getColor());
        assertEquals(Color.BLACK, ((ColorDrawable) tabBackground.getBackground()).getColor());
        assertEquals(Color.WHITE, ((ColorDrawable) separator.getBackground()).getColor());
    }

    @Test
    public void inboxBindStylesBeforeMeasurementAndRebindDoesNotNeedVisibleTitle() throws Exception {
        FrameLayout row = new FrameLayout(activity);
        FrameLayout filler = new FrameLayout(activity);
        row.addView(filler);
        ThemeDynamicListGuardV3.onInboxRowBound(row);
        assertTrue(row.getBackground() instanceof GradientDrawable);

        host.addView(row);
        row.layout(0, 670, 400, 750); // Partially clipped at the bottom of the host.
        filler.layout(0, 0, 400, 80);
        row.setBackground(null); // A native recycler bind clears the holder's card.
        filler.setBackgroundColor(Color.WHITE);
        invoke(ThemeDynamicListGuardV3.class, "styleBoundInboxRows", new Class<?>[]{View.class}, decor);
        assertTrue(row.getBackground() instanceof GradientDrawable);
        assertEquals(Color.TRANSPARENT, ((ColorDrawable) filler.getBackground()).getColor());
    }

    @Test
    public void defaultPresetLeavesNativeInboxDrawableUntouched() {
        ThemeStateStore.saveUserPreset(activity, "default");
        FrameLayout row = new FrameLayout(activity);
        Drawable nativeBackground = new ColorDrawable(Color.MAGENTA);
        row.setBackground(nativeBackground);
        ThemeDynamicListGuardV3.onInboxRowBound(row);
        assertSame(nativeBackground, row.getBackground());
    }

    @Test
    public void secondaryActivityReceivesItsOwnGuards() throws Exception {
        ThemeEngine.onMainActivityCreated(activity);
        ActivityController<Activity> secondary = Robolectric.buildActivity(Activity.class).setup().visible();
        try {
            View secondaryDecor = secondary.get().getWindow().getDecorView();
            for (Class<?> type : new Class<?>[]{ThemeRealtimeUiGuard.class,
                    ThemeDynamicListGuardV3.class}) {
                Field field = type.getDeclaredField("GUARDS");
                field.setAccessible(true);
                assertTrue(type.getSimpleName(), ((Map<?, ?>) field.get(null)).containsKey(secondaryDecor));
            }
        } finally {
            secondary.pause().stop().destroy();
        }
    }

    @Test
    public void composePaletteStillMapsOnceAndRestoresExactNativeValues() {
        NativePalette palette = new NativePalette();
        long originalText = palette.text;
        long originalBackground = palette.background;
        long originalMedia = palette.media;
        assertSame(palette, ThemeComposeColorResolver.mapPalette(palette));
        assertEquals(Integer.toUnsignedLong(ThemeEngine.textColor(activity)) << 32, palette.text);
        assertEquals(Integer.toUnsignedLong(ThemeEngine.backgroundColor(activity)) << 32, palette.background);
        assertEquals(originalMedia, palette.media);
        long mappedText = palette.text;
        ThemeComposeColorResolver.mapPalette(palette);
        assertEquals(mappedText, palette.text);
        ThemeStateStore.saveUserPreset(activity, "default");
        ThemeComposeColorResolver.mapPalette(palette);
        assertEquals(originalText, palette.text);
        assertEquals(originalBackground, palette.background);
        assertEquals(originalMedia, palette.media);
    }

    public static final class NativePalette {
        public long text = 0xffffffff00000000L;
        public long background = 0xff00000000000000L;
        public long media = 0xff00ff0000000000L;
    }

    private static Object invoke(Class<?> type, String name, Class<?>[] parameters, Object... args)
            throws Exception {
        Method method = type.getDeclaredMethod(name, parameters);
        method.setAccessible(true);
        return method.invoke(null, args);
    }

    private static int screenX(View view) {
        int[] location = new int[2];
        view.getLocationOnScreen(location);
        return location[0];
    }
}
