package app.morphe.extension.tiktok.plus.editor;

import android.app.Activity;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.TextView;

import org.json.JSONException;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.android.controller.ActivityController;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.LooperMode;

import java.util.ArrayList;
import java.util.LinkedHashMap;

import app.morphe.extension.shared.Utils;
import app.morphe.extension.tiktok.theme.ThemeEngine;
import app.morphe.extension.tiktok.theme.ThemeNativeTargets;
import app.morphe.extension.tiktok.theme.ThemeStateStore;
import fixtures.tiktok.NativeTab;

import static org.junit.Assert.*;

@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE, sdk = 28, qualifiers = "w400dp-h800dp-night-mdpi")
@LooperMode(LooperMode.Mode.PAUSED)
public class ThemeEditorTest {
    private ActivityController<Activity> controller;
    private Activity activity;
    private ViewGroup root;
    private FrameLayout first, second;
    private TextView title;
    private String scope;
    private final LinkedHashMap<String, ThemeRule> rules = new LinkedHashMap<>();

    @Before public void create() {
        controller = Robolectric.buildActivity(Activity.class).setup().visible();
        activity = controller.get();
        ThemeEditor.clear(activity);
        FrameLayout screen = new FrameLayout(activity);
        first = container(screen, 0x7f0a0201);
        second = container(screen, 0x7f0a0202);
        title = title(first);
        activity.setContentView(screen);
        root = (ViewGroup) activity.getWindow().getDecorView();
        root.measure(View.MeasureSpec.makeMeasureSpec(400, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(800, View.MeasureSpec.EXACTLY));
        root.layout(0, 0, 400, 800);
        first.layout(0, 0, 350, 240);
        second.layout(0, 300, 350, 540);
        title.layout(10, 10, 310, 120);
        scope = EditorSurface.scope(activity, root);
    }

    @After public void destroy() {
        ThemeEditor.clear(activity);
        controller.pause().stop().destroy();
    }

    private FrameLayout container(FrameLayout host, int id) {
        FrameLayout row = new FrameLayout(activity);
        row.setId(id);
        row.setBackgroundColor(Color.BLACK);
        host.addView(row);
        return row;
    }

    private TextView title(FrameLayout row) {
        TextView view = new TextView(activity);
        view.setId(0x7f0a5257);
        view.setTextColor(Color.BLACK);
        view.setBackgroundColor(Color.WHITE);
        row.addView(view);
        return view;
    }

    private void register(View view, String fill, String ink) {
        String key = EditorSurface.key(scope, root, view);
        rules.put(key, new ThemeRule(key, fill, ink, 100, 14));
        EditorSurface.index(rules);
    }

    @Test public void keysAreScopedAndContainNoViewContent() throws Exception {
        title.setText("personal comment");
        title.setContentDescription("sensitive description");
        title.setTag("custom tag");
        register(title, "#011122", "auto");
        String data = ThemeRule.encode(rules);
        assertFalse(data.contains("personal"));
        assertFalse(data.contains("sensitive"));
        assertFalse(data.contains("custom tag"));
        assertTrue(data.contains("7f0a5257"));
        LinkedHashMap<String, ThemeRule> loaded = ThemeRule.decode(data);
        assertEquals(1, loaded.size());
        title.setText("some other content");
        assertTrue(loaded.containsKey(EditorSurface.key(scope, root, title)));
        assertFalse(loaded.containsKey(EditorSurface.key(scope.replace("/screen", "/dialog"), root, title)));
        assertFalse(loaded.containsKey(EditorSurface.key(scope, root, title(second))));
    }

    @Test public void appliesToMatchingPathOnlyAndRestoresWithoutLosingPadding() {
        TextView other = title(second);
        title.setPadding(3, 5, 6, 9);
        Drawable original = title.getBackground();
        ColorStateList nativeText = title.getTextColors();
        ColorStateList tint = ColorStateList.valueOf(Color.WHITE);
        title.setBackgroundTintList(tint);
        register(title, "#061320", "auto");
        EditorSurface.apply(activity, root, rules);
        assertEquals(Color.WHITE, title.getCurrentTextColor());
        assertNull(title.getBackgroundTintList());
        Drawable custom = title.getBackground();
        assertTrue(custom instanceof GradientDrawable);
        assertEquals(14f, ((GradientDrawable) custom).getCornerRadius(), 0.1f);
        assertEquals(Color.BLACK, other.getCurrentTextColor());
        assertTrue(other.getBackground() instanceof ColorDrawable);
        EditorSurface.apply(activity, root, rules);
        assertSame(custom, title.getBackground());
        ThemeEditor.disable();
        assertSame(original, title.getBackground());
        assertSame(nativeText, title.getTextColors());
        assertEquals(Color.WHITE, title.getBackgroundTintList().getDefaultColor());
        assertEquals(3, title.getPaddingLeft());
        assertEquals(9, title.getPaddingBottom());
    }

    @Test public void rebindingAndRecyclingPreserveTheLatestNativeStyle() {
        register(title, "#232323", "#F8F8F8");
        EditorSurface.apply(activity, root, rules);
        title.setTextColor(Color.MAGENTA);
        ColorDrawable nativeBackground = new ColorDrawable(Color.YELLOW);
        title.setBackground(nativeBackground);
        EditorSurface.apply(activity, root, rules);
        assertEquals(0xfff8f8f8, title.getCurrentTextColor());
        first.removeView(title);
        assertSame(nativeBackground, title.getBackground());
        assertEquals(Color.MAGENTA, title.getCurrentTextColor());
        second.addView(title);
        EditorSurface.apply(activity, root, rules);
        assertEquals(Color.MAGENTA, title.getCurrentTextColor());
    }

    @Test public void partialOverridesAndLateNativeChangesAreNotOverwrittenOnReset() {
        Drawable original = title.getBackground();
        register(title, "", "#CC00FF");
        EditorSurface.apply(activity, root, rules);
        assertSame(original, title.getBackground());
        assertEquals(0xffcc00ff, title.getCurrentTextColor());
        title.setTextColor(Color.GREEN);
        EditorSurface.restore();
        assertEquals(Color.GREEN, title.getCurrentTextColor());
        register(title, "#101010", "");
        EditorSurface.apply(activity, root, rules);
        assertEquals(Color.GREEN, title.getCurrentTextColor());
        Drawable replacement = new ColorDrawable(Color.YELLOW);
        title.setBackground(replacement);
        EditorSurface.restore();
        assertSame(replacement, title.getBackground());
    }

    private void installTab() {
        Utils.setContext(activity);
        first.setId(0x7f0a4c3e);
        first.removeView(title);
        NativeTab tab = new NativeTab(activity);
        tab.setId(0x7f0a4c36);
        first.addView(tab);
        tab.addView(title);
        tab.setSelected(true);
    }

    @Test public void presetRedrawAndDefaultDoNotDisplaceEditorOrRetainItAfterUndo() {
        installTab();
        Drawable nativeBar = first.getBackground();
        ColorStateList nativeText = title.getTextColors();
        ColorStateList nativeTint = ColorStateList.valueOf(Color.RED);
        first.setBackgroundTintList(nativeTint);
        ThemeStateStore.saveUserPreset(activity, "arctic_blue");
        ThemeNativeTargets.navigation(first);
        assertEquals(ThemeEngine.textColor(activity), title.getCurrentTextColor());
        assertNull(first.getBackgroundTintList());

        register(first, "#123456", "");
        register(title, "", "#FF00FF");
        EditorSurface.apply(activity, root, rules);
        Drawable custom = first.getBackground();
        assertTrue(custom instanceof GradientDrawable);
        for (int i = 0; i < 3; i++) {
            ThemeNativeTargets.navigation(first);
            assertSame(custom, first.getBackground());
            assertEquals(Color.MAGENTA, title.getCurrentTextColor());
        }

        ThemeStateStore.saveUserPreset(activity, "default");
        ThemeNativeTargets.navigation(first);
        assertSame(custom, first.getBackground());
        assertNull(first.getBackgroundTintList());
        assertEquals(Color.MAGENTA, title.getCurrentTextColor());
        EditorSurface.restore();
        assertSame(nativeBar, first.getBackground());
        assertSame(nativeTint, first.getBackgroundTintList());
        assertSame(nativeText, title.getTextColors());
    }

    @Test public void backgroundOnlyRuleAllowsPresetInkAndUndoRevealsCurrentPreset() {
        installTab();
        Drawable nativeBar = first.getBackground();
        Drawable nativeLabel = title.getBackground();
        register(first, "#113355", "");
        register(title, "#882255", "");
        EditorSurface.apply(activity, root, rules);
        Drawable customBar = first.getBackground();
        Drawable customLabel = title.getBackground();
        ThemeStateStore.saveUserPreset(activity, "arctic_blue");
        ThemeNativeTargets.navigation(first);
        assertSame(customBar, first.getBackground());
        assertSame(customLabel, title.getBackground());
        assertEquals(ThemeEngine.textColor(activity), title.getCurrentTextColor());

        EditorSurface.restore();
        assertSame(nativeLabel, title.getBackground());
        assertEquals(ThemeEngine.surfaceColor(activity), ((ColorDrawable) first.getBackground()).getColor());
        assertEquals(ThemeEngine.textColor(activity), title.getCurrentTextColor());
        ThemeStateStore.saveUserPreset(activity, "default");
        ThemeNativeTargets.navigation(first);
        assertSame(nativeBar, first.getBackground());
        assertEquals(Color.BLACK, title.getCurrentTextColor());
    }

    @Test public void nativeTabRebindBecomesTheNewDefaultBehindATextRule() {
        installTab();
        ThemeStateStore.saveUserPreset(activity, "arctic_blue");
        ThemeNativeTargets.navigation(first);
        register(title, "", "#FF00FF");
        EditorSurface.apply(activity, root, rules);
        assertEquals(Color.MAGENTA, title.getCurrentTextColor());
        title.setTextColor(Color.GREEN);
        ThemeNativeTargets.navigation(first);
        assertEquals(ThemeEngine.textColor(activity), title.getCurrentTextColor());
        EditorSurface.apply(activity, root, rules);
        ThemeStateStore.saveUserPreset(activity, "default");
        ThemeNativeTargets.navigation(first);
        assertEquals(Color.MAGENTA, title.getCurrentTextColor());
        EditorSurface.restore();
        assertEquals(Color.GREEN, title.getCurrentTextColor());
    }

    @Test public void manualAndAutomaticContrastHandleAlpha() {
        String key = EditorSurface.key(scope, root, title);
        ThemeRule rule = new ThemeRule(key, "#000000", "auto", 50, 0);
        assertEquals(128, Color.alpha(rule.background()));
        assertEquals(0xff7f7f7f, ThemeRule.over(rule.background(), Color.WHITE));
        assertEquals(Color.WHITE, rule.ink(0xff062031));
        assertEquals(Color.BLACK, rule.ink(0xffdfffff));
        assertEquals(21.0, ThemeRule.ratio(Color.WHITE, Color.BLACK), 0.001);
        assertEquals(Color.CYAN, new ThemeRule(key, "", "#00ffff", 100, 12).ink(Color.WHITE));
    }

    @Test public void pickUsesVisibleLayersAndNeverClicksTheTarget() {
        final boolean[] clicked = {false};
        title.setOnClickListener(v -> clicked[0] = true);
        int[] point = new int[2];
        title.getLocationOnScreen(point);
        ArrayList<EditorSurface.Hit> hits = EditorSurface.pick(activity, root, point[0] + 30, point[1] + 10);
        assertTrue(hits.size() >= 2);
        assertSame(title, hits.get(0).view);
        assertSame(first, hits.get(1).view);
        assertFalse(clicked[0]);
        title.setVisibility(View.GONE);
        assertNull(EditorSurface.key(scope, root, title));
        EditText input = new EditText(activity);
        input.setId(0x7f0a1010);
        first.addView(input);
        assertNull(EditorSurface.key(scope, root, input));
        assertNull(EditorSurface.key(scope, root, root));
    }

    @Test public void transparentFullSizeHostDefersToVisibleLabelsButKeepsItsOwnFallback() {
        TextView other = title(first);
        other.setId(0x7f0a5258);
        other.layout(10, 125, 310, 210);
        FrameLayout host = new FrameLayout(activity);
        host.setWillNotDraw(true);
        first.addView(host);
        host.layout(0, 0, first.getWidth(), first.getHeight());
        int[] point = new int[2];
        first.getLocationOnScreen(point);
        int x = point[0] + 30, y = point[1] + 30;
        ArrayList<EditorSurface.Hit> hits = EditorSurface.pick(activity, root, x, y);
        assertSame(title, hits.get(0).view);
        assertSame(first, hits.get(1).view);
        assertSame(other, EditorSurface.pick(activity, root, x, point[1] + 160).get(0).view);
        assertSame(host, EditorSurface.pick(activity, root, x, point[1] + 220).get(0).view);

        host.setClickable(true);
        assertSame(host, EditorSurface.pick(activity, root, x, y).get(0).view);
        host.setClickable(false);
        host.setBackgroundColor(Color.BLACK);
        assertSame(host, EditorSurface.pick(activity, root, x, y).get(0).view);
    }

    @Test public void fullHeightSearchFooterOnlyYieldsAboveItsVisibleInputRow() {
        TextView creator = title(first);
        creator.setId(0x7f0a5258);
        creator.layout(10, 125, 310, 210);
        FrameLayout host = new FrameLayout(activity);
        host.setId(0x7f0a0dae);
        first.addView(host);
        host.setWillNotDraw(true);
        host.layout(0, 0, 350, 240);
        android.widget.RelativeLayout wrap = new android.widget.RelativeLayout(activity);
        wrap.setId(0x7f0a6d92);
        wrap.setWillNotDraw(true);
        host.addView(wrap);
        wrap.layout(0, 0, 350, 240);
        FrameLayout row = new FrameLayout(activity);
        row.setId(0x7f0a56f2);
        wrap.addView(row);
        row.layout(0, 216, 350, 240);
        int[] p = new int[2];
        first.getLocationOnScreen(p);
        int x = p[0] + 30;
        assertSame(title, EditorSurface.pick(activity, root, x, p[1] + 30).get(0).view);
        assertSame(creator, EditorSurface.pick(activity, root, x, p[1] + 160).get(0).view);
        assertSame(row, EditorSurface.pick(activity, root, x, p[1] + 220).get(0).view);
        wrap.setClickable(true);
        assertSame(wrap, EditorSurface.pick(activity, root, x, p[1] + 30).get(0).view);
        wrap.setClickable(false);
        row.layout(0, 100, 350, 240);
        assertSame(wrap, EditorSurface.pick(activity, root, x, p[1] + 30).get(0).view);
    }

    @Test public void namedEmptyPlayerLayerDoesNotInterceptSearchAndCreatorLabels() {
        TextView creator = title(first);
        creator.setId(0x7f0a5258);
        creator.layout(10, 125, 310, 210);
        FrameLayout layer = new FrameLayout(activity);
        layer.setId(0x7f0a0421);
        layer.setWillNotDraw(true);
        first.addView(layer);
        layer.layout(0, 0, first.getWidth(), first.getHeight());
        int[] p = new int[2];
        first.getLocationOnScreen(p);
        int x = p[0] + 30;
        assertSame(title, EditorSurface.pick(activity, root, x, p[1] + 30).get(0).view);
        assertSame(creator, EditorSurface.pick(activity, root, x, p[1] + 160).get(0).view);
        assertSame(layer, EditorSurface.pick(activity, root, x, p[1] + 220).get(0).view);
        layer.setContentDescription("Player controls");
        assertSame(layer, EditorSurface.pick(activity, root, x, p[1] + 30).get(0).view);
        layer.setContentDescription(null);
        layer.setBackgroundColor(Color.BLACK);
        assertSame(layer, EditorSurface.pick(activity, root, x, p[1] + 30).get(0).view);
    }

    @Test public void searchCellMaskYieldsOnlyToItsVisibleCreatorAndDate() {
        first.setId(0x7f0a9a4f); // view_rootview
        FrameLayout widgets = container(first, 0x7f0a9cf2);
        widgets.layout(0, 0, 350, 240);
        FrameLayout row = container(widgets, 0x7f0a6dd0);
        row.layout(10, 200, 240, 230);
        TextView creator = title(row);
        creator.setId(0x7f0a8605);
        creator.layout(0, 0, 90, 30);
        TextView date = title(row);
        date.setId(0x7f0a9133);
        date.layout(95, 0, 220, 30);
        // The real layout also has a custom full-size sibling before the row.
        android.widget.LinearLayout spacer = new android.widget.LinearLayout(activity);
        spacer.setId(0x7f0a2fe6);
        widgets.addView(spacer);
        spacer.layout(0, 0, 350, 240);
        FrameLayout layer = new FrameLayout(activity);
        layer.setId(0x7f0a5ab1);
        first.addView(layer);
        layer.setWillNotDraw(true);
        layer.layout(0, 0, 350, 240);
        android.widget.RelativeLayout wrap = new android.widget.RelativeLayout(activity);
        layer.addView(wrap);
        wrap.setWillNotDraw(true);
        wrap.layout(0, 0, 350, 240);
        android.widget.LinearLayout mask = new android.widget.LinearLayout(activity);
        mask.setId(0x7f0a6d34);
        wrap.addView(mask);
        mask.setWillNotDraw(true);
        mask.layout(0, 0, 350, 240);

        int[] p = new int[2];
        first.getLocationOnScreen(p);
        int x = p[0] + 30, y = p[1] + 215;
        ArrayList<EditorSurface.Hit> hits = EditorSurface.pick(activity, root, x, y);
        assertSame(creator, hits.get(0).view);
        assertSame(row, hits.get(1).view);
        assertSame(widgets, hits.get(2).view);
        assertSame(first, hits.get(3).view);
        assertSame(date, EditorSurface.pick(activity, root, p[0] + 150, y).get(0).view);
        assertSame(mask, EditorSurface.pick(activity, root, x, p[1] + 40).get(0).view);

        row.setVisibility(View.INVISIBLE);
        assertSame(mask, EditorSurface.pick(activity, root, x, y).get(0).view);
        row.setVisibility(View.VISIBLE);
        mask.setClickable(true);
        assertSame(mask, EditorSurface.pick(activity, root, x, y).get(0).view);
        mask.setClickable(false);
        android.widget.ImageView panel = new android.widget.ImageView(activity);
        mask.addView(panel);
        assertSame(mask, EditorSurface.pick(activity, root, x, y).get(0).view);
        panel.setVisibility(View.GONE);
        layer.setBackgroundColor(Color.BLACK);
        assertSame(mask, EditorSurface.pick(activity, root, x, y).get(0).view);
    }

    @Test public void searchStatusOnlyYieldsToTheVisiblePlayerByline() {
        first.setId(0x7f0a4b01); // qem
        FrameLayout pager = container(first, 0x7f0a9b12);
        pager.layout(0, 0, 350, 240);
        FrameLayout cell = container(pager, 0x7f0a9a4f);
        cell.layout(0, 0, 350, 225);
        FrameLayout widgets = container(cell, 0x7f0a9cf2);
        widgets.layout(0, 0, 350, 225);
        FrameLayout row = container(widgets, 0x7f0a6dd0);
        row.layout(10, 190, 245, 210);
        TextView creator = title(row);
        creator.setId(0x7f0a8605);
        creator.layout(0, 0, 90, 20);
        TextView date = title(row);
        date.setId(0x7f0a9133);
        date.layout(95, 0, 220, 20);
        android.widget.LinearLayout intervening = feedHost(0x7f0a2113);
        android.widget.LinearLayout status = new android.widget.LinearLayout(activity);
        status.setId(0x7f0a8baf);
        first.addView(status);
        status.setWillNotDraw(true);
        // A56 status bounds 315..1882 within a 2205 px player, not full height.
        status.layout(0, 34, 350, 205);
        int[] p = new int[2];
        first.getLocationOnScreen(p);
        int x = p[0] + 50, y = p[1] + 195;
        ArrayList<EditorSurface.Hit> hits = EditorSurface.pick(activity, root, x, y);
        assertSame(creator, hits.get(0).view);
        assertSame(row, hits.get(1).view);
        assertSame(pager, hits.get(4).view);
        assertSame(first, hits.get(5).view);
        assertSame(date, EditorSurface.pick(activity, root, p[0] + 174, y).get(0).view);
        // The lower edge of the same byline can extend below the status layer.
        assertSame(creator, EditorSurface.pick(activity, root, x, p[1] + 208).get(0).view);
        assertSame(status, EditorSurface.pick(activity, root, x, p[1] + 130).get(0).view);

        cell.setVisibility(View.INVISIBLE);
        assertSame(status, EditorSurface.pick(activity, root, x, y).get(0).view);
        cell.setVisibility(View.VISIBLE);
        pager.setId(0x7f0a0101);
        assertSame(status, EditorSurface.pick(activity, root, x, y).get(0).view);
        pager.setId(0x7f0a9b12);
        intervening.setClickable(true);
        assertSame(status, EditorSurface.pick(activity, root, x, y).get(0).view);
        intervening.setClickable(false);
        android.widget.ImageView spinner = new android.widget.ImageView(activity);
        status.addView(spinner);
        assertSame(status, EditorSurface.pick(activity, root, x, y).get(0).view);
        spinner.setVisibility(View.GONE);
        status.setClickable(true);
        assertSame(status, EditorSurface.pick(activity, root, x, y).get(0).view);
        status.setClickable(false);
        status.setBackgroundColor(Color.BLACK);
        assertSame(status, EditorSurface.pick(activity, root, x, y).get(0).view);
    }

    private android.widget.LinearLayout feedHost(int id) {
        android.widget.LinearLayout layer = new android.widget.LinearLayout(activity);
        layer.setId(id);
        layer.setWillNotDraw(true);
        first.addView(layer);
        layer.layout(0, 0, first.getWidth(), first.getHeight());
        FrameLayout panel = new FrameLayout(activity);
        panel.setVisibility(View.GONE);
        layer.addView(panel);
        return layer;
    }

    @Test public void stackedDormantFeedHostsDeferToLabelsButProtectActivePanels() {
        TextView creator = title(first);
        creator.setId(0x7f0a5258);
        creator.layout(10, 125, 310, 210);
        android.widget.LinearLayout ikg = feedHost(0x7f0a2113);
        android.widget.LinearLayout gxl = feedHost(0x7f0a1847);
        int[] p = new int[2];
        first.getLocationOnScreen(p);
        int x = p[0] + 30, y = p[1] + 30;
        assertSame(title, EditorSurface.pick(activity, root, x, y).get(0).view);
        assertSame(creator, EditorSurface.pick(activity, root, x, p[1] + 160).get(0).view);
        assertSame(gxl, EditorSurface.pick(activity, root, x, p[1] + 220).get(0).view);

        // A fresh panel may be visible before its first layout. It must still
        // block selection of the player underneath, even for excluded children.
        android.widget.ImageView photo = new android.widget.ImageView(activity);
        ikg.addView(photo);
        assertSame(ikg, EditorSurface.pick(activity, root, x, y).get(0).view);
        photo.setVisibility(View.GONE);
        gxl.setClickable(true);
        assertSame(gxl, EditorSurface.pick(activity, root, x, y).get(0).view);
        gxl.setClickable(false);
        gxl.setBackgroundColor(Color.BLACK);
        assertSame(gxl, EditorSurface.pick(activity, root, x, y).get(0).view);
        gxl.setBackground(null);
        gxl.setWillNotDraw(true);
        gxl.setId(0x7f0a3eee);
        assertSame(gxl, EditorSurface.pick(activity, root, x, y).get(0).view);
    }

    @Test public void untrustedImportsAreBoundedAndAtomic() throws Exception {
        register(title, "#011122", "auto");
        String good = ThemeRule.encode(rules);
        assertEquals(1, ThemeRule.decode(good).size());
        String entry = good.substring(good.indexOf('[') + 1, good.lastIndexOf(']'));
        for (String invalid : new String[]{good + " trailing", good.replace("011122", "bad"),
                good.replace("\"opacity\":100", "\"opacity\":101"),
                good.replace("\"radius\":14", "\"radius\":\"14\""),
                good.replace("\"target\"", "\"extra\":0,\"target\""),
                good.replace(entry, entry + "," + entry),
                good.replace("7f0a5257", "bad"), good.replace("blueitTheme", "unsupported"),
                "[[[[[]]]]]", new String(new char[ThemeRule.MAX_LENGTH + 1])}) {
            assertThrows(JSONException.class, () -> ThemeRule.decode(invalid));
        }
        assertEquals(good, ThemeRule.encode(rules));
    }
}
