/*
 * Copyright 2026 HushGram contributors
 * https://github.com/SysAdminDoc/HushGram
 */
package app.hushgram.extension.instagram.misc;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import android.app.Activity;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorFilter;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.Shader;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.GraphicsMode;
import org.robolectric.shadows.ShadowLooper;

import java.io.File;
import java.io.FileOutputStream;

import app.hushgram.extension.instagram.settings.Settings;
import app.hushgram.extension.shared.SettingsContextRule;
import app.hushgram.extension.shared.diagnostics.HookStatus;
import app.hushgram.extension.shared.settings.BaseSettings;
import app.hushgram.extension.shared.settings.PauseForTests;

/** Fully clear sheets, on a share sheet laid out as Instagram's light one: what it wears, and that it's given back. */
@RunWith(RobolectricTestRunner.class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = 33)
public class ClearSheetTest {
    private static final int WIDE = 400;
    private static final int TALL = 860;
    private static final int MATCH = ViewGroup.LayoutParams.MATCH_PARENT;
    private static final int INK = 0xff0c1014;
    private static final int GREEN = 0xff25d366;

    @Rule public final SettingsContextRule settings = new SettingsContextRule();

    private Activity activity;
    private FrameLayout root;
    private FrameLayout holder;
    private FrameLayout sheet;
    private LinearLayout list;
    private LinearLayout apps;
    private LinearLayout bar;
    private EditText search;
    private ImageView searchIcon;

    @Before
    public void prepare() {
        reset();
        activity = Robolectric.buildActivity(Activity.class).setup().get();
        root = new FrameLayout(activity);
        activity.setContentView(root);
        View reel = new View(activity);
        reel.setBackground(new Reel());
        root.addView(reel, new FrameLayout.LayoutParams(MATCH, MATCH));
        build();
        layout();
        GlassScreens.sheetHolderForTests(holder);
        app.hushgram.extension.instagram.share.ShareSheet.searchBox(bar);
        Settings.GLASS_SHEETS.save(true);
        Settings.GLASS_SHEETS_CLEAR.save(true);
    }

    @After
    public void restore() {
        reset();
    }

    private static void reset() {
        Settings.GLASS_SHEETS.resetToDefault();
        Settings.GLASS_SHEETS_CLEAR.resetToDefault();
        BaseSettings.PAUSED.save(false);
        PauseForTests.resume();
        GlassScreens.resetForTests();
        CommentsShown.resetForTests();
        ShareShown.resetForTests();
        HookStatus.clear();
    }

    /** The sheet: a search bar over the list of people, and the row of apps pinned over the list's bottom. */
    private void build() {
        holder = new FrameLayout(activity);
        sheet = new FrameLayout(activity);
        sheet.setBackgroundColor(Color.WHITE);
        list = new LinearLayout(activity);
        list.setOrientation(LinearLayout.VERTICAL);
        bar = new LinearLayout(activity);
        bar.setGravity(Gravity.CENTER_VERTICAL);
        bar.setBackground(shape(0xffefefef, 12, false));
        searchIcon = new ImageView(activity);
        searchIcon.setImageDrawable(new Glyph(0xff6a717a, 0));
        search = new EditText(activity);
        search.setBackground(null);
        search.setHint("Search");
        search.setHintTextColor(0xff6a717a);
        search.setTextColor(INK);
        bar.addView(searchIcon, new LinearLayout.LayoutParams(40, 24));
        bar.addView(search, new LinearLayout.LayoutParams(0, MATCH, 1));
        LinearLayout.LayoutParams barAt = new LinearLayout.LayoutParams(350, 46);
        barAt.setMargins(16, 24, 16, 12);
        list.addView(bar, barAt);
        for (int row = 0; row < 4; row++) {
            LinearLayout people = new LinearLayout(activity);
            for (int i = 0; i < 3; i++) people.addView(person("Friend " + (row * 3 + i + 1), row == 1),
                    new LinearLayout.LayoutParams(0, MATCH, 1));
            list.addView(people, new LinearLayout.LayoutParams(MATCH, 132));
        }
        sheet.addView(list, new FrameLayout.LayoutParams(MATCH, MATCH));
        apps = new LinearLayout(activity);
        apps.setBackgroundColor(Color.WHITE);
        apps.setPadding(0, 10, 0, 0);
        apps.addView(app("Add to story", 0xffefefef, INK));
        apps.addView(app("WhatsApp", GREEN, Color.WHITE));
        apps.addView(app("Copy link", 0xffefefef, INK));
        // One app's disc and icon in one picture.
        LinearLayout share = app("Share", 0, INK);
        ((ImageView) share.getChildAt(0)).setImageDrawable(new Glyph(INK, 0xffefefef));
        apps.addView(share);
        sheet.addView(apps, new FrameLayout.LayoutParams(MATCH, 110, Gravity.BOTTOM));
        holder.addView(sheet, new FrameLayout.LayoutParams(MATCH, 540, Gravity.BOTTOM));
        root.addView(holder, new FrameLayout.LayoutParams(MATCH, MATCH));
    }

    private LinearLayout person(String name, boolean badge) {
        LinearLayout person = new LinearLayout(activity);
        person.setOrientation(LinearLayout.VERTICAL);
        person.setGravity(Gravity.CENTER_HORIZONTAL);
        FrameLayout photo = new FrameLayout(activity);
        ImageView face = new ImageView(activity);
        face.setImageDrawable(shape(0xffd5d8de, 38, false));
        photo.addView(face, new FrameLayout.LayoutParams(76, 76));
        if (badge) {
            TextView time = new TextView(activity);
            time.setText("109m");
            time.setTextSize(9);
            time.setTextColor(0xff18a030);
            time.setBackground(shape(Color.WHITE, 9, false));
            time.setPadding(6, 2, 6, 2);
            photo.addView(time, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.BOTTOM | Gravity.END));
        }
        person.addView(photo, new LinearLayout.LayoutParams(84, 78));
        TextView label = new TextView(activity);
        label.setText(name);
        label.setTextSize(13);
        label.setTextColor(INK);
        person.addView(label);
        return person;
    }

    private LinearLayout app(String name, int disc, int ink) {
        LinearLayout app = new LinearLayout(activity);
        app.setOrientation(LinearLayout.VERTICAL);
        app.setGravity(Gravity.CENTER_HORIZONTAL);
        ImageView button = new ImageView(activity);
        if (disc != 0) button.setBackground(shape(disc, 0, true));
        button.setImageDrawable(new Glyph(ink, 0));
        app.addView(button, new LinearLayout.LayoutParams(54, 54));
        TextView label = new TextView(activity);
        label.setText(name);
        label.setTextSize(12);
        label.setTextColor(INK);
        app.addView(label);
        app.setLayoutParams(new LinearLayout.LayoutParams(0, MATCH, 1));
        return app;
    }

    private static GradientDrawable shape(int color, float radius, boolean oval) {
        GradientDrawable shape = new GradientDrawable();
        shape.setColor(color);
        if (oval) shape.setShape(GradientDrawable.OVAL);
        else shape.setCornerRadius(radius);
        return shape;
    }

    private void layout() {
        ShadowLooper.idleMainLooper();
        root.measure(View.MeasureSpec.makeMeasureSpec(WIDE, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(TALL, View.MeasureSpec.EXACTLY));
        root.layout(0, 0, WIDE, TALL);
    }

    private TextView name(int row, int at) {
        return (TextView) ((ViewGroup) ((ViewGroup) list.getChildAt(row + 1)).getChildAt(at)).getChildAt(1);
    }

    private TextView badge(int row, int at) {
        return (TextView) ((ViewGroup) ((ViewGroup) ((ViewGroup) list.getChildAt(row + 1)).getChildAt(at)).getChildAt(0)).getChildAt(1);
    }

    private ImageView button(int at) {
        return (ImageView) ((ViewGroup) apps.getChildAt(at)).getChildAt(0);
    }

    private TextView label(int at) {
        return (TextView) ((ViewGroup) apps.getChildAt(at)).getChildAt(1);
    }

    private static boolean glass(View view) {
        Drawable background = view.getBackground();
        return background instanceof ClearSheet.Pane || (background != null && background.getAlpha() == 0);
    }

    @Test
    public void namesTurnWhiteAndTheBarAndGrayButtonsTurnToGlass() throws Exception {
        picture("clear-sheet-before.jpg");
        GlassScreens.sheetsForTests();
        picture("clear-sheet-after.jpg");

        for (int row = 0; row < 4; row++) {
            for (int i = 0; i < 3; i++) {
                assertEquals("a name", Color.WHITE, name(row, i).getCurrentTextColor());
                assertTrue("a shadow under it", name(row, i).getShadowRadius() > 0);
            }
        }
        assertEquals("an app's name", Color.WHITE, label(0).getCurrentTextColor());
        assertEquals("a badge on a fill of its own", 0xff18a030, badge(1, 0).getCurrentTextColor());

        assertTrue("the search bar", glass(bar));
        assertEquals(Color.WHITE, search.getCurrentTextColor());
        assertEquals(ClearSheet.HINT, search.getCurrentHintTextColor());
        assertNotNull("its icon", searchIcon.getColorFilter());

        assertTrue("the row of apps", glass(apps));
        assertTrue("a gray button", glass(button(0)));
        assertNotNull("its dark icon", button(0).getColorFilter());
        assertFalse("WhatsApp's keeps its color", glass(button(1)));
        assertNull(button(1).getColorFilter());
        assertTrue("a gray button drawn as one picture", glass(button(3)));
        assertNotNull(button(3).getColorFilter());
        assertEquals("a photo keeps its colors", null,
                ((ImageView) ((ViewGroup) ((ViewGroup) ((ViewGroup) list.getChildAt(1)).getChildAt(0)).getChildAt(0)).getChildAt(0)).getColorFilter());
    }

    /** With the row of apps clear, the people it used to hide end at its top, wherever the sheet moves it. */
    @Test
    public void theListEndsWhereTheRowOfAppsStarts() {
        GlassScreens.sheetsForTests();
        assertEquals(new Rect(0, 0, WIDE, 430), list.getClipBounds());
        apps.setTranslationY(-100);
        GlassScreens.sheetsForTests();
        assertEquals("moved up", new Rect(0, 0, WIDE, 330), list.getClipBounds());
        apps.setVisibility(View.GONE);
        GlassScreens.sheetsForTests();
        assertNull("the row gone", list.getClipBounds());
    }

    /** A row handed out again while the list scrolls gets white again, and an app's button for a colored one its color. */
    @Test
    public void whatInstagramSetsAgainIsDressedAgain() {
        GlassScreens.sheetsForTests();
        name(0, 0).setTextColor(0xff101010);
        button(0).setBackground(shape(GREEN, 0, true));
        button(0).setImageDrawable(new Glyph(Color.WHITE, 0));
        GlassScreens.sheetsForTests();
        assertEquals(Color.WHITE, name(0, 0).getCurrentTextColor());
        assertFalse("green now", glass(button(0)));

        // The phone showed WhatsApp's disc as glass: the row colored the gray disc it had, with the glass on already.
        button(2).getBackground().setTint(GREEN);
        GlassScreens.sheetsForTests();
        assertFalse("colored after it turned to glass", glass(button(2)));
        assertNull("its icon is its own again", button(2).getColorFilter());
        // And a disc that started out in a color and turned gray stayed white.
        button(1).getBackground().setTint(0xffefefef);
        GlassScreens.sheetsForTests();
        assertTrue("gray after it was green", glass(button(1)));
        assertNotNull(button(1).getColorFilter());

        sheet.setVisibility(View.GONE);
        GlassScreens.sheetsForTests();
        assertEquals("the last color Instagram set", 0xff101010, name(0, 0).getCurrentTextColor());
    }

    @Test
    public void everythingIsGivenBackOnceTheSheetGoes() {
        Drawable ownBar = bar.getBackground();
        Drawable ownApps = apps.getBackground();
        Drawable ownButton = button(0).getBackground();
        GlassScreens.sheetsForTests();
        GlassScreens.sheetsForTests();
        sheet.setVisibility(View.GONE);
        GlassScreens.sheetsForTests();

        assertFalse(ClearSheet.on());
        assertSame(ownBar, bar.getBackground());
        assertSame(ownApps, apps.getBackground());
        assertEquals(255, Color.alpha(((android.graphics.drawable.ColorDrawable) ownApps).getColor()));
        assertSame(ownButton, button(0).getBackground());
        assertEquals(255, ownButton.getAlpha());
        assertNull(button(3).getBackground());
        for (int i = 0; i < 4; i++) assertNull(button(i).getColorFilter());
        assertNull(searchIcon.getColorFilter());
        assertEquals(INK, name(2, 1).getCurrentTextColor());
        assertEquals(0f, name(2, 1).getShadowRadius(), 0f);
        assertEquals(0xff6a717a, search.getCurrentHintTextColor());
        assertNull(list.getClipBounds());
    }

    /** The screen and the tab bar under the row of apps blur there alone, where the row is, and get nothing once it goes. */
    @Test
    public void onlyWhatIsBehindTheRowOfAppsBlurs() {
        FrameLayout screen = new FrameLayout(activity);
        screen.addView(new View(activity), new FrameLayout.LayoutParams(MATCH, MATCH));
        FrameLayout tabs = new FrameLayout(activity);
        tabs.addView(new View(activity), new FrameLayout.LayoutParams(MATCH, MATCH));
        root.addView(screen, 1, new FrameLayout.LayoutParams(MATCH, MATCH));
        root.addView(tabs, 2, new FrameLayout.LayoutParams(MATCH, 60, Gravity.BOTTOM));
        layout();
        GlassScreens.gpuForTests = true;
        GlassScreens.sheetsForTests();
        assertEquals(ClearSheet.PANEL_FILL, ((ClearSheet.Pane) apps.getBackground()).color());
        assertEquals(new Rect(0, TALL - 110, WIDE, TALL), ClearBackdrop.placeForTests(screen));
        assertEquals(new Rect(0, -50, WIDE, 60), ClearBackdrop.placeForTests(tabs));
        apps.setTranslationY(-100);
        GlassScreens.sheetsForTests();
        assertEquals("moved with it", new Rect(0, TALL - 210, WIDE, TALL - 100), ClearBackdrop.placeForTests(screen));
        apps.setVisibility(View.GONE);
        GlassScreens.sheetsForTests();
        assertFalse(ClearBackdrop.on());
    }

    /** Before Android 12 nothing blurs, so the row is tinted firmer, and the texts keep shadows of their own. */
    @Test
    @Config(sdk = 30)
    public void withoutBlurTheRowIsTintedFirmer() {
        FrameLayout screen = new FrameLayout(activity);
        root.addView(screen, 1, new FrameLayout.LayoutParams(MATCH, MATCH));
        layout();
        GlassScreens.sheetsForTests();
        assertFalse(ClearBackdrop.blurs());
        assertEquals(ClearSheet.PANEL_FILL_UNBLURRED, ((ClearSheet.Pane) apps.getBackground()).color());
        assertTrue(name(0, 0).getShadowRadius() > 0);
        assertTrue(glass(button(0)));
    }

    /** A sheet of comments keeps Instagram's own look, told by its screen or by its box, and only while it's there. */
    @Test
    public void commentsKeepInstagramsLook() {
        CommentsShown.made(list);
        GlassScreens.sheetsForTests();
        assertFalse("nothing is dressed", ClearSheet.on());
        assertEquals(Color.WHITE, ((android.graphics.drawable.ColorDrawable) sheet.getBackground()).getColor());
        assertEquals(INK, name(0, 0).getCurrentTextColor());

        // The share sheet pushed over them in the same sheet is clear, and going back to them gives it all back.
        ShareShown.made(apps);
        list.setVisibility(View.GONE);
        GlassScreens.sheetsForTests();
        assertTrue(ClearSheet.on());
        assertEquals(0, Color.alpha(((android.graphics.drawable.ColorDrawable) sheet.getBackground()).getColor()));
        list.setVisibility(View.VISIBLE);
        GlassScreens.sheetsForTests();
        assertFalse(ClearSheet.on());
        assertEquals(Color.WHITE, ((android.graphics.drawable.ColorDrawable) sheet.getBackground()).getColor());
    }

    /**
     * A reel's menu, with Download and Remix, comes up in the same holder and keeps Instagram's background, or its
     * dark words couldn't be read over the reel. That holds right after the share sheet was clear there too.
     */
    @Test
    public void aMenuKeepsItsBackground() {
        GlassScreens.sheetsForTests();
        assertTrue("the share sheet is clear", ClearSheet.on());

        holder.removeView(sheet);
        LinearLayout menu = new LinearLayout(activity);
        menu.setOrientation(LinearLayout.VERTICAL);
        menu.setBackgroundColor(Color.WHITE);
        TextView download = new TextView(activity);
        download.setText("Download audio");
        download.setTextColor(INK);
        menu.addView(download, new LinearLayout.LayoutParams(MATCH, 56));
        holder.addView(menu, new FrameLayout.LayoutParams(MATCH, 300, Gravity.BOTTOM));
        layout();
        GlassScreens.sheetsForTests();
        assertFalse(ClearSheet.on());
        assertEquals(Color.WHITE, ((android.graphics.drawable.ColorDrawable) menu.getBackground()).getColor());
        assertEquals(INK, download.getCurrentTextColor());

        holder.removeView(menu);
        holder.addView(sheet, new FrameLayout.LayoutParams(MATCH, 540, Gravity.BOTTOM));
        layout();
        GlassScreens.sheetsForTests();
        assertTrue("the share sheet is clear again", ClearSheet.on());
    }

    /** The share sheet is still told with its search bar taken away. */
    @Test
    public void theShareSheetIsToldWithoutItsSearchBar() {
        bar.setVisibility(View.GONE);
        GlassScreens.sheetsForTests();
        assertTrue(ClearSheet.on());
    }

    /** With the clear switch off, the glass sheet is as it was: nothing on it changes color. */
    @Test
    public void theFrostedSheetKeepsItsText() {
        Settings.GLASS_SHEETS_CLEAR.save(false);
        GlassScreens.sheetsForTests();
        assertEquals(INK, name(0, 0).getCurrentTextColor());
        assertFalse(glass(bar));
        assertNull(list.getClipBounds());
    }

    /** Draws the screen to the build folder, to look over. */
    private void picture(String name) throws Exception {
        Bitmap picture = Bitmap.createBitmap(WIDE, TALL, Bitmap.Config.ARGB_8888);
        root.draw(new Canvas(picture));
        File folder = new File("build/pictures");
        assertTrue(folder.isDirectory() || folder.mkdirs());
        try (FileOutputStream out = new FileOutputStream(new File(folder, name))) {
            picture.compress(Bitmap.CompressFormat.JPEG, 80, out);
        }
    }

    /** Stands in for a reel: colors and a white band, the hardest to read over. */
    private static final class Reel extends Plain {
        @Override public void draw(Canvas canvas) {
            Rect at = getBounds();
            Paint paint = new Paint();
            paint.setShader(new LinearGradient(0, 0, at.right, at.bottom, 0xffb5533c, 0xff1b2a49, Shader.TileMode.CLAMP));
            canvas.drawRect(at, paint);
            paint.setShader(null);
            paint.setColor(0xffd8d4c8);
            canvas.drawRect(0, at.bottom * 0.6f, at.right, at.bottom * 0.7f, paint);
        }
    }

    /** An icon: a ring and a bar in [ink], on a disc in [disc] unless that's 0. */
    private static final class Glyph extends Plain {
        private final int ink;
        private final int disc;
        private ColorFilter filter;

        Glyph(int ink, int disc) {
            this.ink = ink;
            this.disc = disc;
        }

        @Override public void draw(Canvas canvas) {
            Rect at = getBounds();
            float half = Math.min(at.width(), at.height()) / 2f;
            Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
            paint.setColorFilter(filter);
            if (disc != 0) {
                paint.setColor(disc);
                canvas.drawCircle(at.exactCenterX(), at.exactCenterY(), half, paint);
            }
            paint.setColor(ink);
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(half * 0.14f);
            canvas.drawCircle(at.exactCenterX(), at.exactCenterY(), half * 0.4f, paint);
            canvas.drawLine(at.exactCenterX() - half * 0.2f, at.exactCenterY(), at.exactCenterX() + half * 0.2f, at.exactCenterY(), paint);
        }

        @Override public void setColorFilter(ColorFilter filter) {
            this.filter = filter;
            invalidateSelf();
        }
    }

    private abstract static class Plain extends Drawable {
        @Override public void setAlpha(int alpha) { }
        @Override public void setColorFilter(ColorFilter filter) { }
        @Override public int getOpacity() {
            return PixelFormat.TRANSLUCENT;
        }
    }
}
