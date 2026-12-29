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
        assertNotNull(tabs.getBackground());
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

    private FrameLayout block(ViewGroup parent, int id) {
        FrameLayout view = new FrameLayout(activity);
        view.setId(id);
        parent.addView(view);
        view.layout(0, 0, 350, 300);
        return view;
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
    public void playlistNeedsTheFullStripBeforeRecoloringAnonymousLabels() {
        FrameLayout strip = block(block(block(profile, 0x7f0a3be4), 0x7f0a19d9), 0x7f0a6dc1);
        android.widget.TextView label = new android.widget.TextView(activity);
        label.setTextColor(Color.BLACK);
        block(strip, View.NO_ID).addView(label);
        ThemePanelContrast.visible(decor);
        assertEquals(Color.BLACK, label.getCurrentTextColor());
        block(strip, 0x7f0a19d7);
        ThemePanelContrast.visible(decor);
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
