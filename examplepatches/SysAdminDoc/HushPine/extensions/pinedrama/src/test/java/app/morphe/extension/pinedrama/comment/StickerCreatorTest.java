/*
 * Copyright 2026 Hushfeed contributors
 * https://github.com/SysAdminDoc/hushfeed
 */
package app.morphe.extension.pinedrama.comment;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;

import android.content.Context;
import android.content.Intent;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.TextView;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import app.morphe.extension.shared.settings.PausedProcess;
import app.morphe.extension.pinedrama.SettingsContextRule;

import org.junit.After;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

/** Create on the comment panel's saved stickers page (#156): the button, its place and the photo's size. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 28)
public class StickerCreatorTest {
    @Rule public final SettingsContextRule settingsContext = new SettingsContextRule();

    /**
     * Stands in for the panel's lists and the page's sticker grid, which StickerCreator finds by
     * class name, with the ViewHolder lookup RecyclerView keeps its name for.
     */
    static final class RecyclerView extends FrameLayout {
        final Map<View, Object> holders = new HashMap<>();
        boolean scrolled;

        RecyclerView(Context context) {
            super(context);
        }

        @Override
        public boolean canScrollVertically(int direction) {
            return direction < 0 && scrolled;
        }

        public Object getChildViewHolder(View child) {
            return holders.get(child);
        }

        void addHeld(View child, Object holder) {
            addView(child);
            holders.put(child, holder);
        }
    }

    /** The full panel's cells, by the names the feature module keeps. */
    static final class FavStickerPageCell {
    }

    static final class SectionTitleCell {
    }

    static final class StickerPageCell {
    }

    @After public void tearDown() {
        PausedProcess.set(false);
        StickerRecents.rowsAboveForTests(0);
    }

    @Test public void fitKeepsTheShapeWithNeitherSideOverTheMax() {
        assertArrayEquals(new int[]{512, 256}, StickerCreator.fit(2048, 1024, 512));
        assertArrayEquals(new int[]{288, 512}, StickerCreator.fit(1080, 1920, 512));
        assertArrayEquals(new int[]{300, 200}, StickerCreator.fit(300, 200, 512));
        assertArrayEquals(new int[]{512, 1}, StickerCreator.fit(6000, 3, 512));
        assertArrayEquals(new int[]{0, 0}, StickerCreator.fit(0, 400, 512));
    }

    @Test public void theSavedPageGetsOneCreateButton() {
        FrameLayout page = page();
        StickerCreator.onFavouritesPage(page);
        StickerCreator.onFavouritesPage(page);
        int buttons = 0;
        for (int index = 0; index < page.getChildCount(); index++) {
            if (StickerCreator.PILL_TAG.equals(page.getChildAt(index).getTag())) buttons++;
        }
        assertEquals(1, buttons);
        TextView pill = page.findViewWithTag(StickerCreator.PILL_TAG);
        assertEquals("Create", pill.getText().toString());
        assertEquals("Make a sticker from a photo", pill.getContentDescription().toString());
    }

    @Test public void aPageWithNoGridOrAPausedHushPineGetsNone() {
        FrameLayout empty = new FrameLayout(context());
        StickerCreator.onFavouritesPage(empty);
        assertNull(empty.findViewWithTag(StickerCreator.PILL_TAG));

        PausedProcess.set(true);
        FrameLayout page = page();
        StickerCreator.onFavouritesPage(page);
        assertNull(page.findViewWithTag(StickerCreator.PILL_TAG));
    }

    @Test public void createSitsLevelWithTheHeadingAndHidesOnceItScrollsAway() {
        RecyclerView grid = new RecyclerView(context());
        View heading = new View(context());
        grid.addView(heading);
        grid.layout(0, 100, 1000, 1100);
        heading.layout(0, 0, 1000, 120);
        TextView pill = new TextView(context());
        pill.layout(0, 0, 200, 60);

        StickerCreator.place(grid, pill);
        assertEquals(800f, pill.getTranslationX(), 0f);
        assertEquals(130f, pill.getTranslationY(), 0f);
        assertEquals(View.VISIBLE, pill.getVisibility());

        grid.scrolled = true;
        StickerCreator.place(grid, pill);
        assertEquals(View.INVISIBLE, pill.getVisibility());
        grid.scrolled = false;
        StickerCreator.place(grid, pill);
        assertEquals(View.VISIBLE, pill.getVisibility());
    }

    @Test public void createSkipsRecentlyUsedForTheSavedHeading() {
        RecyclerView grid = new RecyclerView(context());
        View recentHeading = new View(context());
        View recent = new View(context());
        View savedHeading = new View(context());
        grid.addView(recentHeading);
        grid.addView(recent);
        grid.layout(0, 100, 1000, 1100);
        recentHeading.layout(0, 0, 1000, 120);
        recent.layout(0, 120, 250, 370);
        TextView pill = new TextView(context());
        pill.layout(0, 0, 200, 60);

        StickerRecents.rowsAboveForTests(2);
        StickerCreator.place(grid, pill);
        assertEquals("the Saved heading isn't drawn yet", View.INVISIBLE, pill.getVisibility());

        grid.addView(savedHeading);
        savedHeading.layout(0, 370, 1000, 490);
        StickerCreator.place(grid, pill);
        assertEquals(500f, pill.getTranslationY(), 0f);
        assertEquals(View.VISIBLE, pill.getVisibility());
    }

    /** 48.0.4's full panel (#14): the Saved page is the list item held by FavStickerPageCell. */
    @Test public void theSavedPageIsTheItemTheListHoldsWithItsCell() {
        FrameLayout slot = new FrameLayout(context());
        RecyclerView pages = new RecyclerView(context());
        FrameLayout stickers = page();
        FrameLayout saved = page();
        pages.addHeld(stickers, new StickerPageCell());
        pages.addHeld(saved, new FavStickerPageCell());
        slot.addView(pages);

        assertEquals(Collections.singletonList(saved), StickerCreator.savedPages(slot));
        assertEquals("FavStickerPageCell", StickerCreator.holderName(pages, saved));
        assertNull("a layout with no holder lookup", StickerCreator.holderName(slot, pages));

        StickerCreator.scan(slot);
        StickerCreator.scan(slot);
        assertNotNull(saved.findViewWithTag(StickerCreator.PILL_TAG));
        assertNull(stickers.findViewWithTag(StickerCreator.PILL_TAG));
        int buttons = 0;
        for (int index = 0; index < saved.getChildCount(); index++) {
            if (StickerCreator.PILL_TAG.equals(saved.getChildAt(index).getTag())) buttons++;
        }
        assertEquals(1, buttons);
    }

    @Test public void createLinesUpWithTheFullPanelsSectionHeading() {
        RecyclerView grid = new RecyclerView(context());
        View recent = new View(context());
        View title = new View(context());
        grid.addHeld(recent, new StickerPageCell());
        grid.addHeld(title, new SectionTitleCell());
        assertSame(title, StickerCreator.heading(grid, 0));

        RecyclerView basic = new RecyclerView(context());
        View recentRow = new View(context());
        View savedRow = new View(context());
        basic.addView(recentRow);
        basic.addView(savedRow);
        assertSame("no heading cell: the row under Recently used", savedRow, StickerCreator.heading(basic, 1));
    }

    /** A build the patch gave no save never adds Create, so it never shows a button that does nothing (#14). */
    @Test public void anUnpatchedBuildWatchesNoPanel() {
        assertFalse(StickerCreator.canSave());
        FrameLayout slot = new FrameLayout(context());
        RecyclerView pages = new RecyclerView(context());
        FrameLayout saved = page();
        pages.addHeld(saved, new FavStickerPageCell());
        slot.addView(pages);
        StickerCreator.onStickerPanel(slot);
        assertNull(saved.findViewWithTag(StickerCreator.PILL_TAG));
    }

    @Test public void thePickerAsksForImagesBeforeAndroid13() {
        Intent intent = StickerCreator.pickIntent();
        assertEquals(Intent.ACTION_GET_CONTENT, intent.getAction());
        assertEquals("image/*", intent.getType());
    }

    /** What a suspend call finished with comes out of Kotlin's one-field boxes, and a failure is nothing. */
    @Test public void unboxOpensResultsAndDropsFailures() {
        Object answer = new Object();
        assertSame(answer, StickerCreator.unbox(new Box(new Box(answer)), value -> value == answer));
        assertNull(StickerCreator.unbox(new Box(new IllegalStateException("no")), value -> false));
        assertNull(StickerCreator.unbox(new Box(new Object()), value -> false));
    }

    @Test public void anUnpatchedBuildMakesNoSuspendCall() throws InterruptedException {
        assertNull(StickerCreator.continuationType());
        assertNull(StickerCreator.await(continuation -> {
            throw new AssertionError("called without a continuation type");
        }));
    }

    @Test public void bridgesAnswerNothingUnpatched() {
        assertNull(StickerCreator.uploadConfig(null));
        assertNull(StickerCreator.uploadServerParameter());
        assertNull(StickerCreator.saveApi());
        assertNull(StickerCreator.saveSticker(StickerCreator.PHOTO_STICKER, "key", 1, 1, null, null, null, null, null));
        StickerCreator.addToSaved(new Object());
    }

    /** A save the server turns down logs its status, read from the response's base fields. */
    @Test public void aRefusedSaveLogsTheServersStatus() {
        assertEquals("Refused status 2190 Not allowed", StickerCreator.refusal(new Refused(2190, "Not allowed")));
        assertEquals("Refused status 7", StickerCreator.refusal(new Refused(7, null)));
    }

    static class Status {
        final int status_code;
        final String status_msg;

        Status(int code, String message) {
            status_code = code;
            status_msg = message;
        }
    }

    static final class Refused extends Status {
        Refused(int code, String message) {
            super(code, message);
        }
    }

    static final class Box {
        final Object value;

        Box(Object value) {
            this.value = value;
        }
    }

    private FrameLayout page() {
        FrameLayout page = new FrameLayout(context());
        FrameLayout holder = new FrameLayout(context());
        holder.addView(new RecyclerView(context()));
        page.addView(holder);
        return page;
    }

    private static Context context() {
        return RuntimeEnvironment.getApplication();
    }
}
