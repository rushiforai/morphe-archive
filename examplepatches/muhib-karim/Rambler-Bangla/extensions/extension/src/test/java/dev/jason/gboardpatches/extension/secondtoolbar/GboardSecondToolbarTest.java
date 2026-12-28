package dev.jason.gboardpatches.extension.secondtoolbar;
import static dev.jason.gboardpatches.extension.secondtoolbar.GboardSecondToolbarConfig.*;
import dev.jason.gboardpatches.extension.settings.GboardPatchesSettingsContract.*;
import java.util.function.*;
import static org.junit.Assert.*;
import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.Resources;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.inputmethodservice.InputMethodService;
import android.os.Looper;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.inputmethod.EditorInfo;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import org.junit.*;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.Shadows;
import org.robolectric.annotation.Config;
import java.util.*;
import java.util.concurrent.TimeUnit;
import dev.jason.gboardpatches.extension.secondtoolbar.GboardSecondToolbarConfig.CatalogEntry;
import dev.jason.gboardpatches.extension.secondtoolbar.GboardSecondToolbarRuntime.ToolbarButton;
import dev.jason.gboardpatches.extension.secondtoolbar.GboardSecondToolbarRuntime.ToolbarState;
import dev.jason.gboardpatches.extension.settings.GboardPatchesSettings;
import dev.jason.gboardpatches.extension.accesspointvisibility.GboardAccessPointVisibilityRuntime;
@RunWith(RobolectricTestRunner.class) @Config(sdk = 35) public final class GboardSecondToolbarTest {
    private static final int FAKE_HEADER_ID = 0x7f0b05ea;
    @After public void tearDown() { GboardSecondToolbarRuntime.resetForTests(); }
    @Test public void defaultsAndSettingsScreenMatchExpectedConfiguration() {
        assertFalse(DEFAULT_ENABLED); assertTrue(DEFAULT_TOOLBAR_TOGGLE_ENABLED); assertEquals(POSITION_ABOVE, DEFAULT_POSITION);
        assertEquals(7, DEFAULT_VISIBLE_COUNT); GboardSecondToolbarSettings.Snapshot nullSnapshot = GboardSecondToolbarSettings.read(null);
        assertFalse(nullSnapshot.enabled); assertTrue(nullSnapshot.toolbarToggleEnabled); assertTrue(nullSnapshot.positionAbove);
        assertEquals(POSITION_ABOVE, nullSnapshot.position); assertEquals(DEFAULT_VISIBLE_COUNT, nullSnapshot.visibleCount);
        TestImeService service = Robolectric.buildService(TestImeService.class).create().get();
        GboardSecondToolbarSettingsFeature feature = new GboardSecondToolbarSettingsFeature(service);
        Screen screen = feature.buildScreen(new FeatureHost() {
            @Override public Context getContext() { return service; }
            @Override public void submit(Intent intent) { }
        });
        List<Section> sections = screen.getSections(); assertEquals(2, sections.size()); List<Row> generalRows = sections.get(0).getItems();
        assertEquals(3, generalRows.size()); assertEquals("", generalRows.get(0).getSummary());
        assertFalse(generalRows.get(2).getSummary().isEmpty());
        List<Row> layoutRows = sections.get(1).getItems(); assertEquals(5, layoutRows.size()); assertTrue(layoutRows.get(0) instanceof SelectorRow);
        assertTrue(layoutRows.get(1) instanceof SelectorRow); assertTrue(layoutRows.get(2) instanceof SliderRow);
        assertTrue(layoutRows.get(3) instanceof SliderRow); assertTrue(layoutRows.get(4) instanceof SliderRow);
        SliderRow visibleCountSlider = (SliderRow) layoutRows.get(2);
        assertEquals(GboardSecondToolbarSettingsFeature.SLIDER_SYNC_PRIMARY_VALUE, visibleCountSlider.getMin());
        assertEquals(GboardSecondToolbarConfig.MAX_VISIBLE_COUNT, visibleCountSlider.getMax()); assertEquals(1, visibleCountSlider.getStep());
        assertEquals(Integer.valueOf(DEFAULT_VISIBLE_COUNT), visibleCountSlider.getDefaultValue()); assertEquals("5", visibleCountSlider.formatValue(5));
        assertTrue(visibleCountSlider.formatValue(7).contains("7"));
        assertFalse(visibleCountSlider.formatValue(GboardSecondToolbarSettingsFeature.SLIDER_SYNC_PRIMARY_VALUE).isEmpty());
        assertEquals(GboardSecondToolbarSettingsFeature.SLIDER_SYNC_PRIMARY_VALUE, GboardSecondToolbarSettingsFeature.toVisibleCountSliderValue(VISIBLE_COUNT_MATCH_PRIMARY));
        assertEquals(VISIBLE_COUNT_MATCH_PRIMARY, GboardSecondToolbarSettingsFeature.fromVisibleCountSliderValue(GboardSecondToolbarSettingsFeature.SLIDER_SYNC_PRIMARY_VALUE));
        assertEquals(8, GboardSecondToolbarSettingsFeature.fromVisibleCountSliderValue(8));
    }
    @Test public void configCodecRoundTripsTokensAndCatalog() {
        assertTrue(GboardSecondToolbarConfig.defaultTokens().contains("textediting"));
        assertFalse(GboardSecondToolbarConfig.defaultTokens().contains("text_editing"));
        List<String> tokens = List.of("clipboard", "translate", "text_editing", "clipboard", " ", "settings");
        String json = GboardSecondToolbarConfig.serializeTokensJson(tokens);
        assertEquals(List.of("clipboard", "translate", "textediting", "settings"), GboardSecondToolbarConfig.parseTokensJson(json));
        assertEquals(List.of("textediting"), GboardSecondToolbarConfig.parseTokensJson("[\"text_editing\",\"textediting\"]"));
        List<CatalogEntry> catalog = List.of(new CatalogEntry("clipboard", "Clipboard", 123, "ic_clip", 777), new CatalogEntry("translate", "Translate", 456, "ic_trans", 888), new CatalogEntry("clipboard", "Dup", 999, "ic_dup", 999));
        String catalogJson = GboardSecondToolbarConfig.serializeCatalogJson(catalog);
        List<CatalogEntry> decoded = GboardSecondToolbarConfig.parseCatalogJson(catalogJson); assertEquals(2, decoded.size());
        assertEquals("clipboard", decoded.get(0).token); assertEquals("Clipboard", decoded.get(0).label); assertEquals(123, decoded.get(0).iconResId);
        assertEquals("ic_clip", decoded.get(0).iconResName); assertEquals(777, decoded.get(0).labelResId); assertEquals("translate", decoded.get(1).token);
        assertEquals(888, decoded.get(1).labelResId);
    }
    @Test public void hiddenAccessPointTokensAreRemovedFromSecondToolbarSelection() {
        Context context = RuntimeEnvironment.getApplication();
        SharedPreferences prefs = GboardPatchesSettings.preferences(context);
        prefs.edit().clear().commit();
        List<String> selected = List.of("clipboard", "translate", "settings");
        assertEquals(selected, GboardSecondToolbarLifecycleRuntime.visibleTokens(prefs, selected));
        GboardAccessPointVisibilityRuntime.setHidden(prefs, "clipboard", true);
        assertEquals(List.of("translate", "settings"), GboardSecondToolbarLifecycleRuntime.visibleTokens(prefs, selected));
        GboardAccessPointVisibilityRuntime.setHidden(prefs, "translate", true);
        GboardAccessPointVisibilityRuntime.setHidden(prefs, "settings", true);
        assertTrue(GboardSecondToolbarLifecycleRuntime.visibleTokens(prefs, selected).isEmpty());
        prefs.edit().clear().commit();
    }
    @Test public void onRowReorderPersistsOnlyVisibleSlotsAndKeepsHiddenTokens() {
        Context context = RuntimeEnvironment.getApplication();
        SharedPreferences prefs = GboardPatchesSettings.preferences(context);
        prefs.edit().clear().commit();
        GboardSecondToolbarSettings.writeEnabled(context, true);
        List<String> selected = List.of("clipboard", "translate", "hidden_button", "settings");
        GboardSecondToolbarSettings.writeSelectedTokens(context, selected);
        GboardAccessPointVisibilityRuntime.setHidden(prefs, "hidden_button", true);

        assertTrue(GboardSecondToolbarLifecycleRuntime.persistVisibleOrder(context,
                List.of("settings", "clipboard", "translate")));
        assertEquals(List.of("settings", "clipboard", "hidden_button", "translate"),
                GboardSecondToolbarSettings.readRuntime(prefs, null).selectedTokens);

        assertFalse(GboardSecondToolbarLifecycleRuntime.persistVisibleOrder(context,
                List.of("settings", "clipboard")));
        assertFalse(GboardSecondToolbarLifecycleRuntime.persistVisibleOrder(context,
                List.of("settings", "clipboard", "not_selected")));
        prefs.edit().clear().commit();
    }
    @Test public void nativeDragDropPlacesAndRemovesTokensWhilePreservingHiddenSlots() {
        Context context = RuntimeEnvironment.getApplication();
        SharedPreferences prefs = GboardPatchesSettings.preferences(context);
        prefs.edit().clear().commit();
        GboardSecondToolbarSettings.writeEnabled(context, true);
        GboardSecondToolbarSettings.writeSelectedTokens(context,
                List.of("clipboard", "translate", "hidden_button", "settings"));
        GboardAccessPointVisibilityRuntime.setHidden(prefs, "hidden_button", true);

        assertTrue(GboardSecondToolbarLifecycleRuntime.persistPlacedToken(context, "more", 2));
        assertEquals(List.of("clipboard", "translate", "hidden_button", "more", "settings"),
                GboardSecondToolbarSettings.readRuntime(prefs, null).selectedTokens);
        assertEquals(List.of("clipboard", "translate", "more", "settings"),
                GboardSecondToolbarLifecycleRuntime.visibleTokens(prefs,
                        GboardSecondToolbarSettings.readRuntime(prefs, null).selectedTokens));

        assertTrue(GboardSecondToolbarLifecycleRuntime.persistRemovedToken(context, "translate"));
        assertEquals(List.of("clipboard", "hidden_button", "more", "settings"),
                GboardSecondToolbarSettings.readRuntime(prefs, null).selectedTokens);
        assertFalse(GboardSecondToolbarLifecycleRuntime.persistRemovedToken(context, "translate"));
        prefs.edit().clear().commit();
    }
    @Test public void nativeDragTokenIsReadFromGboardDragSession() {
        DragItem item = new DragItem();
        item.b = "clipboard";
        DragSource source = new DragSource();
        source.item = item;
        DragManager manager = new DragManager();
        manager.j = source;
        assertEquals("clipboard", GboardSecondToolbarRuntime.resolveNativeDragToken(manager));
    }
    @Test public void reorderOverlayMatchesGboardLiftedDragPill() {
        Context context = RuntimeEnvironment.getApplication();
        FrameLayout source = new FrameLayout(context);
        source.setContentDescription("Clipboard");
        ImageView icon = new ImageView(context);
        icon.setImageDrawable(whiteIcon());
        source.addView(icon, new FrameLayout.LayoutParams(22, 22, android.view.Gravity.CENTER));
        source.measure(View.MeasureSpec.makeMeasureSpec(50, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(44, View.MeasureSpec.EXACTLY));
        source.layout(0, 0, 50, 44);

        View overlay = GboardSecondToolbarRuntime.buildReorderOverlayView(context, source);
        assertNotNull(overlay);
        assertEquals(48, overlay.getHeight());
        assertTrue(overlay.getBackground() instanceof GradientDrawable);
        assertEquals(Color.WHITE, ((GradientDrawable) overlay.getBackground()).getColor().getDefaultColor());
        assertNotNull(findOverlayLabel(overlay, "Clipboard"));
        assertNotNull(findOverlayIcon(overlay));
    }
    @Test public void reorderOverlayLiftsFromSourceAndFollowsThePointer() {
        Activity activity = Robolectric.buildActivity(Activity.class).setup().get();
        FrameLayout host = new FrameLayout(activity);
        activity.setContentView(host);
        LinearLayout row = new LinearLayout(activity);
        FrameLayout source = new FrameLayout(activity);
        source.setContentDescription("Clipboard");
        ImageView icon = new ImageView(activity);
        icon.setImageDrawable(whiteIcon());
        source.addView(icon, new FrameLayout.LayoutParams(22, 22, android.view.Gravity.CENTER));
        row.addView(source, new LinearLayout.LayoutParams(50, 44));
        FrameLayout.LayoutParams rowLp = new FrameLayout.LayoutParams(400, 44);
        rowLp.leftMargin = 30; rowLp.topMargin = 100;
        host.addView(row, rowLp);
        host.measure(View.MeasureSpec.makeMeasureSpec(400, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(800, View.MeasureSpec.EXACTLY));
        host.layout(0, 0, 400, 800);

        int[] rowLoc = new int[2]; row.getLocationOnScreen(rowLoc);
        int[] srcLoc = new int[2]; source.getLocationOnScreen(srcLoc);
        assertTrue("row needs a real window position", rowLoc[1] > 0);
        assertEquals(rowLoc[0], srcLoc[0]);
        assertEquals(rowLoc[1], srcLoc[1]);

        GboardSecondToolbarRuntime.showReorderOverlay(row, source);
        assertTrue(GboardSecondToolbarRuntime.isReorderOverlayShowing());
        View overlay = GboardSecondToolbarRuntime.reorderOverlayForTests();
        assertNotNull(overlay);
        int[] hostLoc = new int[2]; source.getRootView().getLocationOnScreen(hostLoc);
        float liftX = srcLoc[0] + source.getWidth() * 0.5f - hostLoc[0] - overlay.getWidth() * 0.5f;
        float liftY = srcLoc[1] + source.getHeight() * 0.5f - hostLoc[1] - overlay.getHeight() * 0.5f;
        assertEquals(liftX, overlay.getX(), 1f);
        assertEquals(liftY, overlay.getY(), 1f);
        // ACTION_DRAG_STARTED's row-local coordinates seed the grip point.
        GboardSecondToolbarRuntime.moveReorderOverlay(row, 25f, 22f);
        assertEquals(liftX, overlay.getX(), 1f);
        assertEquals(liftY, overlay.getY(), 1f);
        GboardSecondToolbarRuntime.moveReorderOverlay(row, 65f, 32f);
        assertEquals(liftX + 40f, overlay.getX(), 1f);
        assertEquals(liftY + 10f, overlay.getY(), 1f);
        GboardSecondToolbarRuntime.clearReorderOverlay();
        assertFalse(GboardSecondToolbarRuntime.isReorderOverlayShowing());
    }
    @Test public void nativeDragMovesALiveGapAndExistingSecondToolbarTokens() {
        Context context = RuntimeEnvironment.getApplication();
        LinearLayout row = new LinearLayout(context);
        row.setOrientation(LinearLayout.HORIZONTAL);
        for (String token : List.of("clipboard", "translate", "settings")) {
            View child = new View(context);
            child.setTag(token);
            child.setLayoutParams(new LinearLayout.LayoutParams(50, 44));
            row.addView(child);
        }
        row.measure(View.MeasureSpec.makeMeasureSpec(400, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(44, View.MeasureSpec.EXACTLY));
        row.layout(0, 0, 400, 44);

        GboardSecondToolbarRuntime.updateNativeDropPlaceholder(row, "more", 1);
        assertEquals(4, row.getChildCount());
        assertNull(row.getChildAt(1).getTag());
        assertEquals("clipboard", row.getChildAt(0).getTag());
        assertEquals("translate", row.getChildAt(2).getTag());
        assertEquals("settings", row.getChildAt(3).getTag());

        GboardSecondToolbarRuntime.updateNativeDropPlaceholder(row, "more", 3);
        assertEquals(4, row.getChildCount());
        assertNull(row.getChildAt(3).getTag());
        assertEquals("clipboard", row.getChildAt(0).getTag());
        assertEquals("translate", row.getChildAt(1).getTag());
        assertEquals("settings", row.getChildAt(2).getTag());
        GboardSecondToolbarRuntime.clearNativeDropPreview(false);
        assertEquals(3, row.getChildCount());

        row.measure(View.MeasureSpec.makeMeasureSpec(400, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(44, View.MeasureSpec.EXACTLY));
        row.layout(0, 0, 400, 44);
        assertTrue(GboardSecondToolbarRuntime.prepareNativeDropPlaceholder(row, "translate"));
        assertEquals(View.INVISIBLE, row.getChildAt(1).getVisibility());
        assertEquals(1, GboardSecondToolbarRuntime.nativeDropTargetIndex(row, 0f, 110f));
        assertFalse(GboardSecondToolbarRuntime.prepareNativeDropPlaceholder(row, "translate"));

        GboardSecondToolbarRuntime.updateNativeDropPlaceholder(row, "translate", 2);
        assertEquals(3, row.getChildCount());
        assertEquals(View.INVISIBLE, row.getChildAt(2).getVisibility());
        assertEquals("translate", row.getChildAt(2).getTag());
        GboardSecondToolbarRuntime.clearNativeDropPreview(true);
        assertEquals(3, row.getChildCount());
        assertEquals("clipboard", row.getChildAt(0).getTag());
        assertEquals("translate", row.getChildAt(1).getTag());
        assertEquals(View.VISIBLE, row.getChildAt(1).getVisibility());
        assertEquals("settings", row.getChildAt(2).getTag());
    }
    @Test public void editorLocalizesBothPatchesSyntheticAndGboardOfficialLabels() {
        TestImeService service = Robolectric.buildService(TestImeService.class).create().get(); Resources base = service.getResources();
        Resources fakeLocalizedGboardResources = new Resources(base.getAssets(), base.getDisplayMetrics(), base.getConfiguration()) {
            @Override public String getString(int id) throws NotFoundException {
                if (id == 0x7f140123) { return "Translate (Localized)"; }
                return super.getString(id);
            }
        };
        CatalogEntry officialWithZhFallback = new CatalogEntry("translate", "翻譯", 0, "", 0x7f140123);
        assertEquals("Translate (Localized)", GboardSecondToolbarEditorDialog.resolveLabel(service, fakeLocalizedGboardResources, officialWithZhFallback, "translate"));
        CatalogEntry syntheticWithZhFallback = new CatalogEntry("text_edit_paste_plain_text", "純文字貼上", 0, "", 0);
        String resolvedSynthetic = GboardSecondToolbarEditorDialog.resolveLabel(service, fakeLocalizedGboardResources, syntheticWithZhFallback, "text_edit_paste_plain_text");
        assertFalse("Synthetic label should follow Patches language, not stale zh-TW catalog text", "純文字貼上".equals(resolvedSynthetic));
    }
    @Test public void mountsAboveAndBelowHeaderHolderAndTriggersAccessPoints() {
        TestImeService service = Robolectric.buildService(TestImeService.class).create().get(); service.installKeyboardHierarchy();
        List<String> triggered = new ArrayList<>();
        boolean[] positionAbove = {
            true
        };
        int[] syncCalls = {
            0
        };
        setHost(() -> new ToolbarState(true, positionAbove[0], true, List.of(btn("clipboard", "Clipboard", whiteIcon(), false), btn("translate", "Translate", whiteIcon(), false))), triggered, () -> {
            syncCalls[0]++;
        }, null);
        GboardSecondToolbarRuntime.onInputViewStarted(service); assertTrue(GboardSecondToolbarRuntime.isAttached()); assertEquals(1, syncCalls[0]);
        assertEquals(3, service.keyboardHolder.getChildCount()); View injectedAbove = service.keyboardHolder.getChildAt(0);
        assertEquals(GboardSecondToolbarRuntime.TOOLBAR_TAG, injectedAbove.getTag());
        assertEquals(service.headerHolder, service.keyboardHolder.getChildAt(1));
        LinearLayout buttons = injectedAbove.findViewWithTag(GboardSecondToolbarRuntime.BUTTONS_CONTAINER_TAG); assertNotNull(buttons);
        assertEquals(2, buttons.getChildCount()); buttons.getChildAt(0).performClick(); buttons.getChildAt(1).performClick();
        assertEquals(List.of("clipboard", "translate"), triggered);
        // Switch position to BELOW headerHolder.
        positionAbove[0] = false; GboardSecondToolbarRuntime.onInputViewStarted(service); assertEquals(3, service.keyboardHolder.getChildCount());
        assertEquals(service.headerHolder, service.keyboardHolder.getChildAt(0));
        assertEquals(GboardSecondToolbarRuntime.TOOLBAR_TAG, service.keyboardHolder.getChildAt(1).getTag()); GboardSecondToolbarRuntime.onSessionEnded();
        assertFalse(GboardSecondToolbarRuntime.isAttached()); assertEquals(2, service.keyboardHolder.getChildCount());
    }
    @Test public void mirrorsOfficialHeaderHeightAndAccessPointIconSize() {
        TestImeService service = Robolectric.buildService(TestImeService.class).create().get(); FrameLayout header = new FrameLayout(service);
        header.setLayoutParams(new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 48)); header.layout(0, 0, 400, 48);
        android.widget.ImageView officialIcon = new android.widget.ImageView(service); officialIcon.setTag(".icon.for-access-point-icon.non-linear-scale");
        officialIcon.setImageDrawable(whiteIcon()); officialIcon.setLayoutParams(new FrameLayout.LayoutParams(22, 22)); officialIcon.layout(0, 0, 22, 22);
        header.addView(officialIcon); GboardSecondToolbarRuntime.HeaderMetrics metrics = GboardSecondToolbarRuntime.measureHeaderMetrics(service, header);
        assertEquals(48, metrics.barHeightPx); assertEquals(22, metrics.iconSizePx);
        GboardSecondToolbarRuntime.HeaderMetrics flush = GboardSecondToolbarRuntime.measureHeaderMetrics(service, header, 100, 0);
        assertEquals(22, flush.iconSizePx); assertEquals(22, flush.barHeightPx);
        GboardSecondToolbarRuntime.HeaderMetrics ultraCompact = GboardSecondToolbarRuntime.measureHeaderMetrics(service, header, 50, 0);
        assertEquals(11, ultraCompact.iconSizePx); assertEquals(14, ultraCompact.barHeightPx);
        GboardSecondToolbarRuntime.HeaderMetrics compact = GboardSecondToolbarRuntime.measureHeaderMetrics(service, header, 80, 50);
        assertEquals(18, compact.iconSizePx); assertEquals(33, compact.barHeightPx);
        GboardSecondToolbarRuntime.HeaderMetrics enlarged = GboardSecondToolbarRuntime.measureHeaderMetrics(service, header, 150, 150);
        assertEquals(33, enlarged.iconSizePx); assertEquals(72, enlarged.barHeightPx);
        android.graphics.Bitmap smallBitmap = android.graphics.Bitmap.createBitmap(20, 20, android.graphics.Bitmap.Config.ARGB_8888);
        officialIcon.setScaleType(android.widget.ImageView.ScaleType.CENTER_INSIDE);
        officialIcon.setImageDrawable(new BitmapDrawable(service.getResources(), smallBitmap));
        officialIcon.setLayoutParams(new FrameLayout.LayoutParams(28, 28)); officialIcon.layout(0, 0, 28, 28);
        GboardSecondToolbarRuntime.HeaderMetrics centerInsideMetrics = GboardSecondToolbarRuntime.measureHeaderMetrics(service, header);
        assertEquals(20, centerInsideMetrics.iconSizePx);
    }
    @Test public void alignmentCenterAndEvenHandleFitAndOverflowCleanly() {
        TestImeService service = Robolectric.buildService(TestImeService.class).create().get(); service.installKeyboardHierarchy();
        service.headerHolder.layout(0, 0, 400, 48);
        for (int index = 0; index < 7; index++) {
            android.widget.ImageView official = new android.widget.ImageView(service); official.setTag(".icon.for-access-point-icon.non-linear-scale");
            official.setImageDrawable(whiteIcon()); int centerX = 28 + index * 56; official.layout(centerX - 11, 13, centerX + 11, 35);
            service.headerHolder.addView(official);
        }
        String[] alignmentMode = {
            GboardSecondToolbarConfig.ALIGNMENT_CENTER
        };
        int[] buttonCount = {
            3
        };
        setHost(() -> {
            List<ToolbarButton> buttons = new ArrayList<>(); for (int i = 0; i < buttonCount[0]; i++) {
                buttons.add(btn("btn_" + i, "Btn " + i, whiteIcon(), false));
            }
            return new ToolbarState(true, true, alignmentMode[0], 85, 80, true, buttons);
        }, null);
        GboardSecondToolbarRuntime.onInputViewStarted(service); View injected = service.keyboardHolder.getChildAt(0);
        android.widget.HorizontalScrollView scroll = injected.findViewWithTag(GboardSecondToolbarRuntime.SURFACE_TAG);
        LinearLayout buttonsRow = injected.findViewWithTag(GboardSecondToolbarRuntime.BUTTONS_CONTAINER_TAG); assertTrue(scroll.isFillViewport());
        assertEquals(android.view.Gravity.CENTER, buttonsRow.getGravity()); assertEquals(56, buttonsRow.getChildAt(0).getLayoutParams().width);
        assertEquals(42, injected.getLayoutParams().height); buttonCount[0] = 10; GboardSecondToolbarRuntime.onInputViewStarted(service);
        injected = service.keyboardHolder.getChildAt(0); scroll = injected.findViewWithTag(GboardSecondToolbarRuntime.SURFACE_TAG);
        buttonsRow = injected.findViewWithTag(GboardSecondToolbarRuntime.BUTTONS_CONTAINER_TAG); assertFalse(scroll.isFillViewport());
        assertEquals(56, buttonsRow.getChildAt(0).getLayoutParams().width); alignmentMode[0] = GboardSecondToolbarConfig.ALIGNMENT_EVEN;
        buttonCount[0] = 3; GboardSecondToolbarRuntime.onInputViewStarted(service); injected = service.keyboardHolder.getChildAt(0);
        scroll = injected.findViewWithTag(GboardSecondToolbarRuntime.SURFACE_TAG);
        buttonsRow = injected.findViewWithTag(GboardSecondToolbarRuntime.BUTTONS_CONTAINER_TAG); assertTrue(scroll.isFillViewport());
        LinearLayout.LayoutParams lp0 = (LinearLayout.LayoutParams) buttonsRow.getChildAt(0).getLayoutParams(); assertEquals(0, lp0.width);
        assertEquals(1f, lp0.weight, 0.001f);
    }
    @Test public void syncsHeaderAreaBackgroundWithoutDivider() {
        TestImeService service = Robolectric.buildService(TestImeService.class).create().get(); service.installKeyboardHierarchy();
        ColorDrawable holderBg = new ColorDrawable(0xFF1A1C1E); service.headerHolder.setBackground(holderBg);
        FrameLayout headerArea = new FrameLayout(service); headerArea.setTag(".keyboard-header-area");
        ColorDrawable headerAreaBg = new ColorDrawable(0xFF282B30); headerAreaBg.setAlpha(220); headerArea.setBackground(headerAreaBg);
        ((FrameLayout) service.headerHolder).addView(headerArea);
        setHost(() -> new ToolbarState(true, true, true, List.of(btn("clipboard", "Clipboard", whiteIcon(), false))), null);
        GboardSecondToolbarRuntime.onInputViewStarted(service); View injected = service.keyboardHolder.getChildAt(0);
        assertEquals(GboardSecondToolbarRuntime.TOOLBAR_TAG, injected.getTag()); assertEquals(1, ((ViewGroup) injected).getChildCount());
        assertTrue(injected.getBackground() instanceof ColorDrawable); assertEquals(0xFF1A1C1E, ((ColorDrawable) injected.getBackground()).getColor());
        assertFalse(injected.getBackground() == holderBg); View surface = injected.findViewWithTag(GboardSecondToolbarRuntime.SURFACE_TAG);
        assertNotNull(surface); assertTrue(surface.getBackground() instanceof ColorDrawable);
        assertEquals(headerAreaBg.getColor(), ((ColorDrawable) surface.getBackground()).getColor()); assertEquals(220, surface.getBackground().getAlpha());
        assertFalse(surface.getBackground() == headerAreaBg);
    }
    @Test public void alignsColumnsAndSyncsThemedIconTintFromOfficialHeader() {
        TestImeService service = Robolectric.buildService(TestImeService.class).create().get(); service.installKeyboardHierarchy();
        // Simulate 400px header with 8 official icons spaced 50px apart, first center at 22px
        // (startOffset = 22 - 25 = -3px, exercising the negative-offset exact-alignment branch).
        service.headerHolder.layout(0, 0, 400, 48); int customBlue = 0xFF2E86C1;
        for (int index = 0; index < 8; index++) {
            android.widget.ImageView official = new android.widget.ImageView(service);
            official.setTag(index == 0 ? ".icon.for-access-point-icon.entry.non-linear-scale" : ".icon.for-access-point-icon.non-linear-scale");
            official.setImageDrawable(whiteIcon());
            // Entry icon is white/gray; regular toolbar icons are custom theme blue.
            official.setImageTintList(android.content.res.ColorStateList.valueOf(index == 0 ? 0xFFE8EAED : customBlue)); int centerX = 22 + index * 50;
            official.layout(centerX - 12, 12, centerX + 12, 36); service.headerHolder.addView(official);
        }
        setHost(() -> {
            List<ToolbarButton> buttons = new ArrayList<>(); for (int i = 0; i < 10; i++) { buttons.add(btn("btn_" + i, "Btn " + i, whiteIcon(), false)); }
            return new ToolbarState(true, true, ALIGNMENT_LEFT, VISIBLE_COUNT_MATCH_PRIMARY, DEFAULT_ICON_SCALE_PERCENT, DEFAULT_ROW_HEIGHT_PERCENT, true, buttons.size(), buttons);
        }, null);
        GboardSecondToolbarRuntime.onInputViewStarted(service); View injected = service.keyboardHolder.getChildAt(0);
        LinearLayout buttonsRow = injected.findViewWithTag(GboardSecondToolbarRuntime.BUTTONS_CONTAINER_TAG); assertNotNull(buttonsRow);
        assertEquals(0, buttonsRow.getPaddingLeft());
        // Slot 0 width = 50 - 3 = 47 with right padding 3 -> content center = (47 - 3) / 2 = 22px!
        View slot0 = buttonsRow.getChildAt(0); View slot1 = buttonsRow.getChildAt(1); assertEquals(47, slot0.getLayoutParams().width);
        assertEquals(3, slot0.getPaddingRight()); assertEquals(50, slot1.getLayoutParams().width); assertEquals(0, slot1.getPaddingRight());
        // Extracted official icon tint should pick the blue toolbar icon (skipping .entry icon).
        Integer extracted = GboardSecondToolbarRuntime.extractOfficialIconTint(service.headerHolder); assertNotNull(extracted);
        assertEquals(Integer.valueOf(customBlue), extracted);
    }
    @Test public void configSanitizesVisibleCountBounds() {
        assertEquals(0, GboardSecondToolbarConfig.sanitizeVisibleCount(-5)); assertEquals(0, GboardSecondToolbarConfig.sanitizeVisibleCount(0));
        assertEquals(3, GboardSecondToolbarConfig.sanitizeVisibleCount(1)); assertEquals(3, GboardSecondToolbarConfig.sanitizeVisibleCount(2));
        assertEquals(3, GboardSecondToolbarConfig.sanitizeVisibleCount(3)); assertEquals(7, GboardSecondToolbarConfig.sanitizeVisibleCount(7));
        assertEquals(10, GboardSecondToolbarConfig.sanitizeVisibleCount(10)); assertEquals(10, GboardSecondToolbarConfig.sanitizeVisibleCount(15));
    }
    @Test public void independentVisibleCountDecouplesSecondRowFromPrimaryToolbarCount() {
        TestImeService service = Robolectric.buildService(TestImeService.class).create().get(); service.installKeyboardHierarchy();
        // Simulate 400px header with only 5 wide-spaced primary icons (pitch = 88px),
        // matching the 4-access-point + menu primary toolbar scenario.
        service.headerHolder.layout(0, 0, 400, 48);
        for (int index = 0; index < 5; index++) {
            android.widget.ImageView official = new android.widget.ImageView(service); official.setTag(".icon.for-access-point-icon.non-linear-scale");
            official.setImageDrawable(whiteIcon()); int centerX = 24 + index * 88; official.layout(centerX - 11, 13, centerX + 11, 35);
            service.headerHolder.addView(official);
        }
        String[] alignmentMode = {
            GboardSecondToolbarConfig.ALIGNMENT_CENTER
        };
        int[] visibleCount = {
            DEFAULT_VISIBLE_COUNT
        };
        int[] buttonCount = {
            7
        };
        setHost(() -> {
            List<ToolbarButton> buttons = new ArrayList<>(); for (int i = 0; i < buttonCount[0]; i++) {
                buttons.add(btn("btn_" + i, "Btn " + i, whiteIcon(), false));
            }
            return new ToolbarState(true, true, alignmentMode[0], visibleCount[0], DEFAULT_ICON_SCALE_PERCENT, DEFAULT_ROW_HEIGHT_PERCENT, true, buttons.size(), buttons);
        }, null);
        // Default visibleCount=7 in CENTER mode: all 7 buttons fit cleanly (56px each, 7*56=392 <= 400).
        GboardSecondToolbarRuntime.onInputViewStarted(service); View injected = service.keyboardHolder.getChildAt(0);
        android.widget.HorizontalScrollView scroll = injected.findViewWithTag(GboardSecondToolbarRuntime.SURFACE_TAG);
        LinearLayout buttonsRow = injected.findViewWithTag(GboardSecondToolbarRuntime.BUTTONS_CONTAINER_TAG); assertTrue(scroll.isFillViewport());
        assertEquals(android.view.Gravity.CENTER, buttonsRow.getGravity()); assertEquals(56, buttonsRow.getChildAt(0).getLayoutParams().width);
        // Default visibleCount=7 in LEFT mode: independent 56px width, all 7 fit without 88px cutoff.
        alignmentMode[0] = ALIGNMENT_LEFT; GboardSecondToolbarRuntime.onInputViewStarted(service); injected = service.keyboardHolder.getChildAt(0);
        buttonsRow = injected.findViewWithTag(GboardSecondToolbarRuntime.BUTTONS_CONTAINER_TAG); assertEquals(4, buttonsRow.getPaddingStart());
        assertEquals(56, buttonsRow.getChildAt(0).getLayoutParams().width); assertEquals(0, buttonsRow.getChildAt(0).getPaddingEnd());
        // Custom visibleCount=5 with 7 buttons in EVEN mode: overflows into scroll with 78px slots (not 88px).
        alignmentMode[0] = GboardSecondToolbarConfig.ALIGNMENT_EVEN; visibleCount[0] = 5; GboardSecondToolbarRuntime.onInputViewStarted(service);
        injected = service.keyboardHolder.getChildAt(0); scroll = injected.findViewWithTag(GboardSecondToolbarRuntime.SURFACE_TAG);
        buttonsRow = injected.findViewWithTag(GboardSecondToolbarRuntime.BUTTONS_CONTAINER_TAG); assertFalse(scroll.isFillViewport());
        assertEquals(78, buttonsRow.getChildAt(0).getLayoutParams().width);
        // Custom visibleCount=10 with 10 buttons in CENTER mode: all 10 fit centered at 39px each.
        alignmentMode[0] = GboardSecondToolbarConfig.ALIGNMENT_CENTER; visibleCount[0] = 10; buttonCount[0] = 10;
        GboardSecondToolbarRuntime.onInputViewStarted(service); injected = service.keyboardHolder.getChildAt(0);
        scroll = injected.findViewWithTag(GboardSecondToolbarRuntime.SURFACE_TAG);
        buttonsRow = injected.findViewWithTag(GboardSecondToolbarRuntime.BUTTONS_CONTAINER_TAG); assertTrue(scroll.isFillViewport());
        assertEquals(39, buttonsRow.getChildAt(0).getLayoutParams().width);
        // Explicit Sync mode (0) with 7 buttons: follows primary toolbar's 88px pitch and scrolls.
        visibleCount[0] = VISIBLE_COUNT_MATCH_PRIMARY; buttonCount[0] = 7; GboardSecondToolbarRuntime.onInputViewStarted(service);
        injected = service.keyboardHolder.getChildAt(0); scroll = injected.findViewWithTag(GboardSecondToolbarRuntime.SURFACE_TAG);
        buttonsRow = injected.findViewWithTag(GboardSecondToolbarRuntime.BUTTONS_CONTAINER_TAG); assertFalse(scroll.isFillViewport());
        assertEquals(88, buttonsRow.getChildAt(0).getLayoutParams().width);
        // Narrow keyboard enforces minimum slot width floor (32px) even when visibleCount=10.
        assertEquals(32, GboardSecondToolbarRuntime.resolveIndependentSlotWidthPx(service, 240, 22, 10));
        // Direct callers passing unsanitized visibleCount (1 -> 3) or negative iconSizePx stay safe.
        assertEquals(130, GboardSecondToolbarRuntime.resolveIndependentSlotWidthPx(service, 400, -10, 1));
        assertEquals(51, GboardSecondToolbarRuntime.resolveIndependentSlotWidthPx(service, 0, 22, 0));
        // Independent mode still lays out LEFT buttons cleanly even when header has no official icons.
        service.headerHolder.removeAllViews(); alignmentMode[0] = ALIGNMENT_LEFT; visibleCount[0] = 7;
        GboardSecondToolbarRuntime.onInputViewStarted(service); injected = service.keyboardHolder.getChildAt(0);
        buttonsRow = injected.findViewWithTag(GboardSecondToolbarRuntime.BUTTONS_CONTAINER_TAG);
        assertEquals(56, buttonsRow.getChildAt(0).getLayoutParams().width);
        // Degenerate zero/negative stepPx must not collapse button widths to 0.
        GboardSecondToolbarRuntime.applyHeaderAlignment(injected, new GboardSecondToolbarRuntime.HeaderAlignment(400, 0f, 0), 22, GboardSecondToolbarConfig.ALIGNMENT_CENTER, 7);
        assertEquals(56, buttonsRow.getChildAt(0).getLayoutParams().width);
    }
    @Test public void staleRetryDoesNotDetachNewerLiveSessionAndRespectsDisabledButton() {
        TestImeService service = Robolectric.buildService(TestImeService.class).create().get(); service.installKeyboardHierarchy();
        List<String> triggered = new ArrayList<>();
        setHost(() -> new ToolbarState(true, true, true, List.of(btn("undo", "Undo", whiteIcon(), true), btn("clipboard", "Clipboard", whiteIcon(), false))), triggered);
        GboardSecondToolbarRuntime.onInputViewStarted(service); assertTrue(GboardSecondToolbarRuntime.isAttached());
        // Simulate a stale retry callback from an older generation arriving now.
        GboardSecondToolbarRuntime.attachIfReady(service, service.editorInfo, 0L, 1);
        assertTrue("Stale retry must not detach live toolbar", GboardSecondToolbarRuntime.isAttached());
        View injected = service.keyboardHolder.getChildAt(0);
        LinearLayout buttons = injected.findViewWithTag(GboardSecondToolbarRuntime.BUTTONS_CONTAINER_TAG); assertNotNull(buttons);
        assertFalse(buttons.getChildAt(0).isEnabled()); assertTrue(buttons.getChildAt(1).isEnabled()); buttons.getChildAt(0).performClick();
        buttons.getChildAt(1).performClick(); assertEquals(List.of("clipboard"), triggered);
    }
    @Test public void toggleLiveShowsAndHidesInstantlyWithoutReopeningKeyboard() {
        TestImeService service = Robolectric.buildService(TestImeService.class).create().get(); service.installKeyboardHierarchy();
        boolean[] enabled = {
            false
        };
        List<Boolean> persistedWrites = new ArrayList<>();
        setHost(() -> new ToolbarState(enabled[0], true, true, List.of(btn("clipboard", "Clipboard", whiteIcon(), false))), null, null, newEnabled -> {
            enabled[0] = newEnabled; persistedWrites.add(newEnabled);
        });
        // Keyboard opens while Second Toolbar is OFF -> stays hidden.
        GboardSecondToolbarRuntime.onInputViewStarted(service); assertFalse(GboardSecondToolbarRuntime.isAttached());
        assertEquals(2, service.keyboardHolder.getChildCount());
        // Tap row-1 toggle button -> expands INSTANTLY without reopening keyboard.
        assertTrue(GboardSecondToolbarRuntime.toggleLive()); assertTrue(GboardSecondToolbarRuntime.isAttached());
        assertEquals(3, service.keyboardHolder.getChildCount()); assertEquals(List.of(Boolean.TRUE), persistedWrites);
        // Tap again -> collapses INSTANTLY.
        assertTrue(GboardSecondToolbarRuntime.toggleLive()); assertFalse(GboardSecondToolbarRuntime.isAttached());
        assertEquals(2, service.keyboardHolder.getChildCount()); assertEquals(List.of(Boolean.TRUE, Boolean.FALSE), persistedWrites);
    }
    @Test public void refreshesDisabledAndMissingButtonsAfterColdStartAndStopsWhenReady() {
        TestImeService service = Robolectric.buildService(TestImeService.class).create().get(); service.installKeyboardHierarchy();
        boolean[] ready = {
            false
        };
        int[] loadCalls = {
            0
        };
        int[] syncCalls = {
            0
        };
        List<String> triggered = new ArrayList<>();
        setHost(() -> {
            loadCalls[0]++; if (!ready[0]) {
                return new ToolbarState(true, true, DEFAULT_ALIGNMENT, DEFAULT_ICON_SCALE_PERCENT, DEFAULT_ROW_HEIGHT_PERCENT, true, 3, List.of(btn("clipboard", "Clipboard", whiteIcon(), true), btn("translate", "Translate", whiteIcon(), false)));
            }
            return new ToolbarState(true, true, DEFAULT_ALIGNMENT, DEFAULT_ICON_SCALE_PERCENT, DEFAULT_ROW_HEIGHT_PERCENT, true, 3, List.of(btn("clipboard", "Clipboard", whiteIcon(), false), btn("translate", "Translate", whiteIcon(), false), btn("textediting", "Text editing", whiteIcon(), false)));
        }, triggered, () -> {
            syncCalls[0]++;
        }, null);
        GboardSecondToolbarRuntime.onInputViewStarted(service); assertTrue(GboardSecondToolbarRuntime.isAttached());
        View mountedBar = service.keyboardHolder.getChildAt(0);
        LinearLayout buttons = mountedBar.findViewWithTag(GboardSecondToolbarRuntime.BUTTONS_CONTAINER_TAG); assertEquals(2, buttons.getChildCount());
        assertFalse(buttons.getChildAt(0).isEnabled()); assertEquals(1, syncCalls[0]); ready[0] = true;
        Shadows.shadowOf(Looper.getMainLooper()).idleFor(200L, TimeUnit.MILLISECONDS); assertEquals(mountedBar, service.keyboardHolder.getChildAt(0));
        assertEquals(3, buttons.getChildCount()); assertTrue(buttons.getChildAt(0).isEnabled()); assertTrue(buttons.getChildAt(2).isEnabled());
        assertEquals(2, syncCalls[0]); buttons.getChildAt(0).performClick(); buttons.getChildAt(2).performClick();
        assertEquals(List.of("clipboard", "textediting"), triggered); int callsOnceReady = loadCalls[0];
        Shadows.shadowOf(Looper.getMainLooper()).idleFor(5000L, TimeUnit.MILLISECONDS); assertEquals(callsOnceReady, loadCalls[0]);
    }
    @Test public void refreshesOnHeaderLayoutChangeAndCancelsOnSessionEnd() {
        TestImeService service = Robolectric.buildService(TestImeService.class).create().get(); service.installKeyboardHierarchy();
        boolean[] ready = {
            false
        };
        int[] loadCalls = {
            0
        };
        setHost(() -> {
            loadCalls[0]++; if (!ready[0]) {
                return new ToolbarState(true, true, DEFAULT_ALIGNMENT, DEFAULT_ICON_SCALE_PERCENT, DEFAULT_ROW_HEIGHT_PERCENT, true, 2, List.of(btn("clipboard", "Clipboard", whiteIcon(), true)));
            }
            return new ToolbarState(true, true, DEFAULT_ALIGNMENT, DEFAULT_ICON_SCALE_PERCENT, DEFAULT_ROW_HEIGHT_PERCENT, true, 2, List.of(btn("clipboard", "Clipboard", whiteIcon(), false), btn("settings", "Settings", whiteIcon(), false)));
        }, null);
        GboardSecondToolbarRuntime.onInputViewStarted(service); View mountedBar = service.keyboardHolder.getChildAt(0);
        LinearLayout buttons = mountedBar.findViewWithTag(GboardSecondToolbarRuntime.BUTTONS_CONTAINER_TAG); assertEquals(1, buttons.getChildCount());
        assertFalse(buttons.getChildAt(0).isEnabled()); ready[0] = true; service.headerHolder.layout(0, 0, 420, 48);
        assertEquals(2, buttons.getChildCount()); assertTrue(buttons.getChildAt(0).isEnabled()); assertTrue(buttons.getChildAt(1).isEnabled());
        ready[0] = false; GboardSecondToolbarRuntime.onInputViewStarted(service); GboardSecondToolbarRuntime.onSessionEnded();
        int callsAfterEnd = loadCalls[0]; Shadows.shadowOf(Looper.getMainLooper()).idleFor(5000L, TimeUnit.MILLISECONDS);
        assertEquals(callsAfterEnd, loadCalls[0]); assertFalse(GboardSecondToolbarRuntime.isAttached());
    }
    @Test public void refreshFailureBoundaryKeepsMountedToolbarIntact() {
        TestImeService service = Robolectric.buildService(TestImeService.class).create().get(); service.installKeyboardHierarchy();
        boolean[] failLoad = {
            false
        };
        setHost(() -> {
            if (failLoad[0]) { throw new IllegalStateException("refresh failed"); }
            return new ToolbarState(true, true, DEFAULT_ALIGNMENT, DEFAULT_ICON_SCALE_PERCENT, DEFAULT_ROW_HEIGHT_PERCENT, true, 2, List.of(btn("clipboard", "Clipboard", whiteIcon(), true)));
        }, null);
        GboardSecondToolbarRuntime.onInputViewStarted(service); assertTrue(GboardSecondToolbarRuntime.isAttached()); failLoad[0] = true;
        Shadows.shadowOf(Looper.getMainLooper()).idleFor(5000L, TimeUnit.MILLISECONDS);
        assertTrue("Refresh failure must not crash or detach mounted toolbar", GboardSecondToolbarRuntime.isAttached());
    }
    @Test public void refreshUpdatesLocalizedButtonLabelAndAvoidsDuplicateTimersOnPositionFlip() {
        TestImeService service = Robolectric.buildService(TestImeService.class).create().get(); service.installKeyboardHierarchy();
        int[] loadCalls = {
            0
        };
        setHost(() -> {
            int call = ++loadCalls[0]; if (call == 1) {
                return new ToolbarState(true, true, DEFAULT_ALIGNMENT, DEFAULT_ICON_SCALE_PERCENT, DEFAULT_ROW_HEIGHT_PERCENT, true, 1, List.of(btn("clipboard", "clipboard", whiteIcon(), true)));
            }
            if (call == 2 || call == 3) {
                return new ToolbarState(true, false, DEFAULT_ALIGNMENT, DEFAULT_ICON_SCALE_PERCENT, DEFAULT_ROW_HEIGHT_PERCENT, true, 1, List.of(btn("clipboard", "Clipboard", whiteIcon(), true)));
            }
            return new ToolbarState(true, false, DEFAULT_ALIGNMENT, DEFAULT_ICON_SCALE_PERCENT, DEFAULT_ROW_HEIGHT_PERCENT, true, 1, List.of(btn("clipboard", "Clipboard Ready", whiteIcon(), false)));
        }, null);
        GboardSecondToolbarRuntime.onInputViewStarted(service);
        assertEquals(0, service.keyboardHolder.indexOfChild(service.keyboardHolder.findViewWithTag(GboardSecondToolbarRuntime.TOOLBAR_TAG)));
        Shadows.shadowOf(Looper.getMainLooper()).idleFor(150L, TimeUnit.MILLISECONDS);
        assertEquals(1, service.keyboardHolder.indexOfChild(service.keyboardHolder.findViewWithTag(GboardSecondToolbarRuntime.TOOLBAR_TAG)));
        assertEquals(3, loadCalls[0]); Shadows.shadowOf(Looper.getMainLooper()).idleFor(150L, TimeUnit.MILLISECONDS);
        View mountedBar = service.keyboardHolder.findViewWithTag(GboardSecondToolbarRuntime.TOOLBAR_TAG);
        LinearLayout buttons = mountedBar.findViewWithTag(GboardSecondToolbarRuntime.BUTTONS_CONTAINER_TAG);
        assertEquals("Clipboard Ready", buttons.getChildAt(0).getContentDescription()); assertTrue(buttons.getChildAt(0).isEnabled());
        assertEquals(4, loadCalls[0]); Shadows.shadowOf(Looper.getMainLooper()).idleFor(5000L, TimeUnit.MILLISECONDS); assertEquals(4, loadCalls[0]);
        ToolbarState beforeLabel = new ToolbarState(true, true, true, List.of(btn("clipboard", "clipboard", whiteIcon(), false)));
        ToolbarState afterLabel = new ToolbarState(true, true, true, List.of(btn("clipboard", "Clipboard", whiteIcon(), false)));
        assertFalse(GboardSecondToolbarRuntime.buttonStateSignature(beforeLabel).equals(GboardSecondToolbarRuntime.buttonStateSignature(afterLabel)));
    }
    @Test public void editorResolvesCustomDrawnIconsForSyntheticAccessPoints() {
        TestImeService service = Robolectric.buildService(TestImeService.class).create().get();
        List<String> customTokens = List.of("text_edit_copy", "text_edit_home", "text_edit_end", "text_edit_paste", "text_edit_paste_plain_text", "text_edit_select_all", "custom_top_row_panel", TOOLBAR_TOGGLE_TOKEN);
        for (String token : customTokens) {
            CatalogEntry entry = new CatalogEntry(token, token, 0, "");
            Drawable icon = GboardSecondToolbarEditorDialog.resolveIcon(service, null, entry, token, Color.WHITE);
            assertNotNull("Expected custom icon for " + token, icon);
            assertTrue("Expected custom-rendered BitmapDrawable for " + token, icon instanceof BitmapDrawable);
        }
    }
    private static TextView findOverlayLabel(View root, String expected) {
        if (root instanceof TextView tv && expected.contentEquals(tv.getText())) return tv;
        if (root instanceof ViewGroup g) for (int i = 0; i < g.getChildCount(); i++) {
            TextView hit = findOverlayLabel(g.getChildAt(i), expected);
            if (hit != null) return hit;
        }
        return null;
    }
    private static ImageView findOverlayIcon(View root) {
        if (root instanceof ImageView iv && iv.getDrawable() != null) return iv;
        if (root instanceof ViewGroup g) for (int i = 0; i < g.getChildCount(); i++) {
            ImageView hit = findOverlayIcon(g.getChildAt(i));
            if (hit != null) return hit;
        }
        return null;
    }
    private static Drawable whiteIcon() { return new ColorDrawable(Color.WHITE); }
    private static ToolbarButton btn(String token, String label, Drawable icon, boolean disabled) { return new ToolbarButton(token, label, icon, disabled); }
    private static void setHost(Supplier<ToolbarState> loader, List<String> triggered) { setHost(loader, triggered, null, null); }
    private static void setHost(Supplier<ToolbarState> loader, List<String> triggered, Runnable onSync, Consumer<Boolean> onEnable) {
        GboardSecondToolbarRuntime.setToolbarHost(new GboardSecondToolbarRuntime.ToolbarHost() {
            @Override public ToolbarState loadState(Context context) { return loader.get(); }
            @Override public boolean triggerButton(InputMethodService s, String token) { if (triggered != null) triggered.add(token); return true; }
            @Override public void maybeSyncCatalog(Context context) { if (onSync != null) onSync.run(); }
            @Override public void setEnabled(Context context, boolean en) { if (onEnable != null) onEnable.accept(en); }
        });
    }
    public static final class TestImeService extends InputMethodService {
        final EditorInfo editorInfo = new EditorInfo(); Dialog dialog; LinearLayout keyboardHolder; FrameLayout headerHolder;
        void installKeyboardHierarchy() {
            dialog = new Dialog(this); FrameLayout inputArea = new FrameLayout(this); inputArea.setId(android.R.id.inputArea);
            keyboardHolder = new LinearLayout(this); keyboardHolder.setOrientation(LinearLayout.VERTICAL);
            headerHolder = new NamedIdFrameLayout(this, FAKE_HEADER_ID, "keyboard_header_view_holder"); View bodyHolder = new View(this);
            keyboardHolder.addView(headerHolder, new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 120));
            keyboardHolder.addView(bodyHolder, new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 600));
            inputArea.addView(keyboardHolder); Window window = dialog.getWindow(); assertNotNull(window); window.setContentView(inputArea);
        }
        @Override public Dialog getWindow() { return dialog; }
        @Override public EditorInfo getCurrentInputEditorInfo() { return editorInfo; }
    }
    private static final class NamedIdFrameLayout extends FrameLayout {
        private final Resources fakeResources;
        NamedIdFrameLayout(Context context, int fixedId, String entryName) {
            super(context); setId(fixedId); Resources base = context.getResources();
            this.fakeResources = new Resources(base.getAssets(), base.getDisplayMetrics(), base.getConfiguration()) {
                @Override public String getResourceEntryName(int resid) throws NotFoundException {
                    if (resid == fixedId) { return entryName; }
                    return super.getResourceEntryName(resid);
                }
            };
        }
        @Override public Resources getResources() { return fakeResources; }
    }
    private static final class DragManager { Object j; }
    private static final class DragSource {
        DragItem item;
        public Object e() { return item; }
    }
    private static final class DragItem { String b; }
}
