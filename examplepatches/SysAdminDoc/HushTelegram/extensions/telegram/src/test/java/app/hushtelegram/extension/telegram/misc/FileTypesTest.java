/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.hushtelegram.extension.telegram.misc;

import static org.junit.Assert.*;
import static org.robolectric.Shadows.shadowOf;

import android.app.Activity;
import android.content.Context;
import android.graphics.Color;
import android.os.Looper;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.FrameLayout;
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

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import app.hushtelegram.extension.shared.SettingsContextRule;
import app.hushtelegram.extension.shared.diagnostics.HookStatus;
import app.hushtelegram.extension.shared.settings.PauseForTests;
import app.hushtelegram.extension.shared.settings.SettingReadsForTests;
import app.hushtelegram.extension.telegram.settings.PatchFamily;
import app.hushtelegram.extension.telegram.settings.PatchFamilyForTests;
import app.hushtelegram.extension.telegram.settings.Settings;

/** File types and search on shared media's Files tab (#103). */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 30)
public class FileTypesTest {
    @Rule public final SettingsContextRule settingsContext = new SettingsContextRule();

    private static final int PAGE = 50;
    private static final int FILES = FileTypes.FILES;
    private static final int LINKS = 3;
    private static final int PADDING = 400;

    /** A file somebody sent. */
    private static final class Sent {
        final String name;
        final String mime;

        Sent(String name, String mime) {
            this.name = name;
            this.mime = mime;
        }
    }

    /** One of shared media's two pages: a list with room for the tabs over it and an empty view. */
    private static final class Page extends FrameLayout {
        final View list;
        final LinearLayout empty;
        final TextView title;
        final TextView subtitle;
        int tab;

        Page(Context context, int tab) {
            super(context);
            this.tab = tab;
            list = new View(context);
            list.setPadding(0, PADDING, 0, 0);
            addView(list, new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT));
            empty = new LinearLayout(context);
            title = new TextView(context);
            subtitle = new TextView(context);
            empty.addView(title);
            empty.addView(subtitle);
            addView(empty, new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT));
            title.setTextColor(Color.BLACK);
        }
    }

    /** One of the search's result lists. */
    private static final class Results {
        final int tab;
        final ArrayList<Object> local = new ArrayList<>();
        final ArrayList<Object> server = new ArrayList<>();
        final List<String> asked = new ArrayList<>();
        int pending;

        Results(int tab) {
            this.tab = tab;
        }
    }

    /** Shared media the way Telegram keeps it, with a chat whose files it loads fifty at a time. */
    private static final class FakeTelegram implements FileTypes.Host {
        final FrameLayout layout;
        final Page[] pages;
        final Object files = new Object();
        final Object voice = new Object();
        final Results links = new Results(LINKS);
        final Results results = new Results(FILES);
        final List<Object> chat = new ArrayList<>();
        final ArrayList<Object> loaded = new ArrayList<>();
        final EditText header;
        int start;
        int loads;
        int refreshes;
        int settled;
        int redrawn;
        int topped;
        boolean open;
        boolean typed;
        RuntimeException broken;

        FakeTelegram(Context context) {
            layout = new FrameLayout(context);
            pages = new Page[] {new Page(context, FILES), new Page(context, LINKS)};
            for (Page page : pages) layout.addView(page);
            header = new EditText(context);
            header.setVisibility(View.GONE);
            layout.addView(header);
        }

        void load() {
            loads++;
            int from = start + loaded.size();
            loaded.addAll(chat.subList(from, Math.min(chat.size(), from + PAGE)));
        }

        /** Telegram's own count for its scroll check. */
        int total() {
            return start + loaded.size();
        }

        /** The list laid out on a screen of [screen] rows, and the pages its scroll check then loads. */
        void layOut(int screen) {
            while (true) {
                int rows = FileTypes.rows(files);
                if (rows < 0) rows = total() + (moreIn(layout) ? 1 : 0);
                if (Math.min(screen, rows) <= FileTypes.loaded(layout, pages[0], total()) - 6 || !moreIn(layout)) return;
                load();
            }
        }

        /** What Telegram's setup of page [index] runs through the hooks. */
        void switchTo(int index) {
            FileTypes.leaving(layout, index);
            pages[index].title.setText("No shared files");
            pages[index].subtitle.setText("Files from this chat show up here");
            dated = FileTypes.shown(layout, pages[index]) == 0;
        }

        boolean dated;

        @Override public int tabOf(Object adapter) {
            if (broken != null) throw broken;
            return adapter == files ? FILES : 2;
        }
        @Override public Object layoutOf(Object adapter) { return layout; }
        @Override public List<?> messagesOf(Object given) { return loaded; }
        @Override public int startOf(Object given) { return start; }
        @Override public boolean moreIn(Object given) { return start + loaded.size() < chat.size(); }
        @Override public Object documentOf(Object message) { return message; }
        @Override public String nameOf(Object document) { return ((Sent) document).name; }
        @Override public String mimeOf(Object document) { return ((Sent) document).mime; }
        @Override public Object[] pagesOf(Object given) { return pages; }
        @Override public int typeOf(Object page) { return ((Page) page).tab; }
        @Override public View listOf(Object page) { return ((Page) page).list; }
        @Override public View emptyOf(Object page) { return ((Page) page).empty; }
        @Override public void settled(View empty) { settled++; }
        @Override public void redraw(View list) { redrawn++; }
        @Override public void top(View list) { topped++; }
        @Override public void refresh(Object given) {
            refreshes++;
            switchTo(0);
        }
        @Override public boolean isFinding(Object given) { return open && typed; }
        @Override public void setSearching(Object given, int nowOpen, int nowTyped) {
            open = nowOpen != 0;
            typed = nowTyped != 0;
        }
        @Override public View headerSearchOf(Object given) { return header; }
        @Override public Object[] searchAdaptersOf(Object given) { return new Object[] {links, null, results}; }
        @Override public int searchTabOf(Object adapter) { return ((Results) adapter).tab; }
        @Override public Object searchLayoutOf(Object adapter) { return layout; }
        @Override public List<?> localOf(Object adapter) { return ((Results) adapter).local; }
        @Override public List<?> serverOf(Object adapter) { return ((Results) adapter).server; }
        @Override public int busyIn(Object adapter) { return ((Results) adapter).pending; }
        @Override public void search(Object adapter, String text) { ((Results) adapter).asked.add(text); }
    }

    private FakeTelegram telegram;

    @Before public void setUp() {
        restore();
        PatchFamilyForTests.installed(PatchFamily.Capability.FILE_TYPES);
        Settings.FILE_TYPES.save(true);
        Activity activity = Robolectric.buildActivity(Activity.class).setup().get();
        telegram = new FakeTelegram(activity);
        activity.setContentView(telegram.layout);
        FileTypes.host = telegram;
        shadowOf(Looper.getMainLooper()).idle();
    }

    @After public void restore() {
        FileTypes.host = FileTypes.TELEGRAM;
        PauseForTests.resume();
        SettingReadsForTests.mend(Settings.FILE_TYPES);
        Settings.FILE_TYPES.resetToDefault();
        PatchFamilyForTests.resetCapabilities();
        HookStatus.clear();
    }

    private static Sent sent(String name) {
        return new Sent(name, null);
    }

    private FileTypeRow row() {
        FileTypes.State state = FileTypes.known(telegram.layout);
        assertNotNull(state);
        assertNotNull(state.row);
        return state.row;
    }

    /** Opens the Files tab on a chat with [files], the first page of them loaded. */
    private void open(Object... files) {
        telegram.chat.addAll(Arrays.asList(files));
        telegram.load();
        telegram.switchTo(0);
    }

    private void pick(FileTypes.Type type) {
        assertTrue(row().chips.get(type).performClick());
        shadowOf(Looper.getMainLooper()).idle();
    }

    private List<String> listed() {
        List<String> names = new ArrayList<>();
        int rows = FileTypes.rows(telegram.files);
        assertTrue("Telegram's own rows are showing", rows >= 0);
        for (int i = 0; i < rows; i++) {
            int place = FileTypes.place(telegram.files, i) - telegram.start;
            names.add(place >= 0 && place < telegram.loaded.size() ? ((Sent) telegram.loaded.get(place)).name : "loading");
        }
        return names;
    }

    // ---- Types ---------------------------------------------------------------------------------

    @Test public void theNamesLastExtensionPicksTheType() {
        String[][] names = {
                {}, {"a.pdf", "a.doc", "a.docx", "a.odt", "a.txt", "a.rtf"},
                {"a.epub", "a.mobi", "a.azw3", "a.fb2", "a.djvu"},
                {"a.zip", "a.rar", "a.7z", "a.tar", "a.gz", "a.tgz"},
                {"a.apk", "a.apks", "a.xapk"}, {"a.m3u", "a.m3u8", "a.pls"}, {"a.exe", "a.srt", "a.mp4"}};
        for (FileTypes.Type type : FileTypes.Type.values()) {
            for (String name : names[type.ordinal()]) {
                assertEquals(name, type, FileTypes.type(name, null));
                assertEquals(name, type, FileTypes.type(name.toUpperCase(java.util.Locale.ROOT), "application/octet-stream"));
            }
        }
        assertEquals("the name wins over the mime type", FileTypes.Type.EBOOKS, FileTypes.type("book.epub", "application/zip"));
        assertEquals(FileTypes.Type.ARCHIVES, FileTypes.type("backup.tar.gz", null));
        assertEquals(FileTypes.Type.ARCHIVES, FileTypes.type("notes.pdf.zip", null));
        assertEquals("a zipped FictionBook is still a book", FileTypes.Type.EBOOKS, FileTypes.type("Book.FB2.ZIP", "application/zip"));
        assertEquals(FileTypes.Type.DOCUMENTS, FileTypes.type("  My notes.TXT ", null));
    }

    @Test public void aNameThatSaysNothingFallsBackToTheMimeType() {
        assertEquals(FileTypes.Type.DOCUMENTS, FileTypes.type("scan", "application/pdf"));
        assertEquals(FileTypes.Type.DOCUMENTS, FileTypes.type(null, "Text/Plain; charset=utf-8"));
        assertEquals(FileTypes.Type.EBOOKS, FileTypes.type("Volume 1.5", "application/epub+zip"));
        assertEquals(FileTypes.Type.ARCHIVES, FileTypes.type("", "application/x-7z-compressed"));
        assertEquals(FileTypes.Type.APKS, FileTypes.type("release.", "application/vnd.android.package-archive"));
        assertEquals(FileTypes.Type.PLAYLISTS, FileTypes.type("radio", "audio/x-mpegurl"));
        assertEquals(FileTypes.Type.OTHER, FileTypes.type("radio", "audio/mpeg"));
        assertEquals(FileTypes.Type.OTHER, FileTypes.type("README", null));
        assertEquals(FileTypes.Type.OTHER, FileTypes.type(null, null));
    }

    // ---- The list ------------------------------------------------------------------------------

    @Test public void allIsTelegramsOwnList() {
        open(sent("a.pdf"), sent("b.epub"));
        assertEquals(-1, FileTypes.rows(telegram.files));
        assertEquals(1, FileTypes.place(telegram.files, 1));
        assertEquals(2, FileTypes.loaded(telegram.layout, telegram.pages[0], 2));
        assertTrue("the date scroller stays", telegram.dated);
        assertTrue(row().chips.get(FileTypes.Type.ALL).isSelected());
    }

    @Test public void aChipLeavesOnlyItsFilesAndAllBringsTheRestBack() {
        open(sent("a.pdf"), sent("b.epub"), sent("c.apk"), sent("d.m3u"), sent("e.fb2"));
        pick(FileTypes.Type.EBOOKS);
        assertEquals(Arrays.asList("b.epub", "e.fb2"), listed());
        assertFalse("the date scroller works in the whole list", telegram.dated);
        assertTrue(row().chips.get(FileTypes.Type.EBOOKS).isSelected());
        assertFalse(row().chips.get(FileTypes.Type.ALL).isSelected());
        assertEquals(1, telegram.redrawn);
        assertEquals(1, telegram.topped);
        // A file that arrives while the type is picked shows up in its place.
        telegram.loaded.add(0, sent("new.mobi"));
        telegram.chat.add(0, telegram.loaded.get(0));
        assertEquals(Arrays.asList("new.mobi", "b.epub", "e.fb2"), listed());
        pick(FileTypes.Type.PLAYLISTS);
        assertEquals(Arrays.asList("d.m3u"), listed());
        pick(FileTypes.Type.ALL);
        assertEquals(-1, FileTypes.rows(telegram.files));
        assertTrue(telegram.dated);
        assertEquals("the empty view has Telegram's own words again", "No shared files", telegram.pages[0].title.getText().toString());
    }

    @Test public void otherTabsKeepTheirRows() {
        open(sent("a.pdf"), sent("b.epub"));
        pick(FileTypes.Type.EBOOKS);
        assertEquals("voice messages and music use the same adapter", -1, FileTypes.rows(telegram.voice));
        assertEquals(1, FileTypes.place(telegram.voice, 1));
        assertEquals(-1, FileTypes.found(telegram.links));
        assertEquals(1, FileTypes.foundAt(telegram.links, 1));
        assertEquals(7, FileTypes.loaded(telegram.layout, telegram.pages[1], 7));
        assertEquals(0, FileTypes.height(telegram.layout, LINKS));
        assertEquals(FileTypeRow.height(), FileTypes.height(telegram.layout, FILES));
    }

    @Test public void olderFilesLoadUntilTheTypeFillsTheScreen() {
        // An ebook every ten files, on a screen that holds eight.
        for (int i = 0; i < 1000; i++) telegram.chat.add(sent(i % 10 == 9 ? "book" + i + ".epub" : "file" + i + ".zip"));
        telegram.load();
        telegram.switchTo(0);
        telegram.layOut(8);
        assertEquals("Telegram's own list needs one page", 1, telegram.loads);
        pick(FileTypes.Type.EBOOKS);
        telegram.layOut(8);
        assertEquals("fifteen books are the first six past the screen", 3, telegram.loads);
        assertEquals(16, listed().size());
        assertEquals("the last row loads more as it comes up", "loading", listed().get(15));
        assertEquals("nothing more loads while the screen is full", 15, FileTypes.loaded(telegram.layout, telegram.pages[0], 150));
        telegram.layOut(12);
        assertEquals("scrolling on loads the next page", 4, telegram.loads);
    }

    @Test public void aTypeWithNothingLoadsToTheEndThenSaysSo() {
        for (int i = 0; i < 230; i++) telegram.chat.add(sent("file" + i + ".zip"));
        telegram.load();
        telegram.switchTo(0);
        pick(FileTypes.Type.PLAYLISTS);
        assertEquals("one loading row until the chat runs out", Arrays.asList("loading"), listed());
        assertEquals(0, telegram.settled);
        telegram.layOut(8);
        shadowOf(Looper.getMainLooper()).idle();
        assertEquals(5, telegram.loads);
        assertEquals(0, FileTypes.rows(telegram.files));
        assertTrue(telegram.settled > 0);
        assertEquals("No files found", telegram.pages[0].title.getText().toString());
        assertEquals("", telegram.pages[0].subtitle.getText().toString());
    }

    @Test public void aListThatStartsPartwayDownKeepsALoadingRowOnTop() {
        for (int i = 0; i < 300; i++) telegram.chat.add(sent(i % 2 == 0 ? "a" + i + ".apk" : "b" + i + ".pdf"));
        telegram.start = 100;
        telegram.load();
        telegram.switchTo(0);
        pick(FileTypes.Type.APKS);
        List<String> rows = listed();
        assertEquals("loading", rows.get(0));
        assertEquals("a100.apk", rows.get(1));
        assertEquals("a148.apk", rows.get(25));
        assertEquals("loading", rows.get(26));
        assertEquals(27, rows.size());
        assertEquals("the place on top is before the loaded files", 0, FileTypes.place(telegram.files, 0));
        assertEquals("the place at the end is after them", 150, FileTypes.place(telegram.files, 26));
        assertEquals(26, FileTypes.loaded(telegram.layout, telegram.pages[0], 150));
        // The third loaded file is the second APK, under the loading row.
        assertEquals(2, FileTypes.restored(telegram.layout, 0, 102));
        assertEquals("another page keeps its place", 102, FileTypes.restored(telegram.layout, 1, 102));
    }

    @Test public void aChatWithoutFilesIsTelegramsOwnEmptyTab() {
        telegram.switchTo(0);
        pick(FileTypes.Type.APKS);
        assertEquals(-1, FileTypes.rows(telegram.files));
        assertEquals(0, FileTypes.loaded(telegram.layout, telegram.pages[0], 0));
        assertEquals("No shared files", telegram.pages[0].title.getText().toString());
    }

    // ---- The row -------------------------------------------------------------------------------

    @Test public void offLeavesTheTabAlone() {
        Settings.FILE_TYPES.save(false);
        open(sent("a.pdf"));
        assertEquals(0, FileTypes.height(telegram.layout, FILES));
        assertEquals("only Telegram's own list and empty view", 2, telegram.pages[0].getChildCount());
        assertEquals(-1, FileTypes.rows(telegram.files));
        // The room over the list is already laid out, so turning it on waits for the next screen.
        Settings.FILE_TYPES.save(true);
        telegram.switchTo(0);
        assertEquals(2, telegram.pages[0].getChildCount());
        assertFalse("the switch starts off", Settings.FILE_TYPES.defaultValue);
    }

    @Test public void aBuildWithoutTheHooksShowsNothing() {
        PatchFamilyForTests.resetCapabilities();
        open(sent("a.pdf"));
        assertEquals(0, FileTypes.height(telegram.layout, FILES));
        assertEquals(2, telegram.pages[0].getChildCount());
    }

    @Test public void theRowSitsUnderTheTabsAndFollowsThem() {
        open(sent("a.pdf"));
        FileTypeRow row = row();
        assertSame(telegram.pages[0], row.getParent());
        row.onPreDraw();
        assertEquals(PADDING - FileTypeRow.height(), row.getTranslationY(), 0);
        telegram.pages[0].list.setPadding(0, 700, 0, 0);
        row.onPreDraw();
        assertEquals(700 - FileTypeRow.height(), row.getTranslationY(), 0);
        List<String> labels = new ArrayList<>();
        for (TextView chip : row.chips.values()) labels.add(chip.getText().toString());
        assertEquals(Arrays.asList("All", "Documents", "Ebooks", "Archives", "APKs", "Playlists", "Other"), labels);
        assertEquals("Search files", row.box.getHint().toString());
        assertEquals("Clear search", row.clear.getContentDescription().toString());
    }

    @Test public void theRowGoesWithTheFilesTab() {
        open(sent("a.pdf"));
        FileTypeRow row = row();
        // Links slides in on the other page, then the page Files was on turns into another tab.
        telegram.switchTo(1);
        assertEquals(View.VISIBLE, row.getVisibility());
        telegram.pages[0].tab = LINKS;
        telegram.switchTo(0);
        assertEquals(View.GONE, row.getVisibility());
        // Files comes back on the other page.
        telegram.pages[1].tab = FILES;
        telegram.switchTo(1);
        assertSame(row, row());
        assertSame(telegram.pages[1], row.getParent());
        assertEquals(View.VISIBLE, row.getVisibility());
    }

    @Test public void theRowTakesItsColorsFromThePage() {
        open(sent("a.pdf"));
        telegram.layout.setBackgroundColor(Color.WHITE);
        FileTypeRow row = row();
        row.onPreDraw();
        TextView all = row.chips.get(FileTypes.Type.ALL);
        TextView books = row.chips.get(FileTypes.Type.EBOOKS);
        assertEquals("the picked chip is the text color turned around", Color.WHITE, all.getCurrentTextColor());
        assertEquals(Color.BLACK, books.getCurrentTextColor());
        // The theme turns dark while the screen is open.
        telegram.pages[0].title.setTextColor(0xFFF0F0F0);
        telegram.layout.setBackgroundColor(0xFF101820);
        row.onPreDraw();
        assertEquals(0xFF101820, all.getCurrentTextColor());
        assertEquals(0xFFF0F0F0, books.getCurrentTextColor());
        assertEquals(0xFFF0F0F0, row.box.getCurrentTextColor());
        // A light color left behind a dark page would hide its light text.
        telegram.layout.setBackgroundColor(Color.WHITE);
        row.onPreDraw();
        assertEquals(0xFF1C1C1E, all.getCurrentTextColor());
        assertEquals(0xFF808080, FileTypeRow.mix(0xFF000000, 0xFFFFFFFF, 0.5f));
    }

    // ---- Search --------------------------------------------------------------------------------

    @Test public void theBoxRunsTheTabsOwnSearchAndTheChipNarrowsIt() {
        open(sent("a.pdf"), sent("b.epub"));
        row().box.setText(" sea ");
        assertTrue(telegram.open && telegram.typed);
        assertEquals(1, telegram.refreshes);
        assertEquals(Arrays.asList("sea"), telegram.results.asked);
        row().box.setText("seaside");
        assertEquals("the tab is already on its results", 1, telegram.refreshes);
        assertEquals(Arrays.asList("sea", "seaside"), telegram.results.asked);
        telegram.results.local.add(sent("seaside.pdf"));
        telegram.results.server.addAll(Arrays.asList(sent("seaside.epub"), sent("seaside.zip"), sent("seaside2.epub")));
        assertEquals(-1, FileTypes.found(telegram.results));
        pick(FileTypes.Type.EBOOKS);
        assertEquals("a search only redraws", 1, telegram.refreshes);
        assertEquals(2, FileTypes.found(telegram.results));
        assertEquals(1, FileTypes.foundAt(telegram.results, 0));
        assertEquals(3, FileTypes.foundAt(telegram.results, 1));
        assertEquals("links aren't narrowed", -1, FileTypes.found(telegram.links));
        assertTrue(row().clear.performClick());
        assertFalse(telegram.open || telegram.typed);
        assertEquals(2, telegram.refreshes);
        assertNull(telegram.results.asked.get(telegram.results.asked.size() - 1));
        assertEquals("the type stays picked", Arrays.asList("b.epub"), listed());
    }

    @Test public void aSearchWithNothingOfTheTypeSaysSoOnceBothHalvesAnswered() {
        open(sent("a.pdf"));
        row().box.setText("sea");
        telegram.results.local.add(sent("sea.pdf"));
        telegram.results.pending = 1;
        pick(FileTypes.Type.APKS);
        assertEquals(0, telegram.settled);
        telegram.results.pending = 0;
        pick(FileTypes.Type.EBOOKS);
        assertEquals(1, telegram.settled);
        assertEquals("No files found", telegram.pages[0].title.getText().toString());
        pick(FileTypes.Type.DOCUMENTS);
        assertEquals(1, telegram.settled);
    }

    @Test public void anotherTabEndsTheBoxsSearch() {
        open(sent("a.pdf"));
        row().box.setText("sea");
        telegram.switchTo(1);
        assertFalse(telegram.open || telegram.typed);
        assertEquals("", row().box.getText().toString());
        assertEquals("the page sliding away is back on its own list", 2, telegram.refreshes);
        assertNull(telegram.results.asked.get(1));
        // The header's own search isn't the box's to end.
        telegram.setSearching(telegram.layout, 1, 1);
        telegram.switchTo(1);
        assertTrue(telegram.open && telegram.typed);
    }

    @Test public void theHeadersSearchTakesOverFromTheBox() {
        open(sent("a.pdf"), sent("b.epub"));
        row().box.setText("sea");
        telegram.header.setVisibility(View.VISIBLE);
        row().onPreDraw();
        shadowOf(Looper.getMainLooper()).idle();
        assertEquals("", row().box.getText().toString());
        assertFalse(row().box.isEnabled());
        assertTrue("the header's search stays open", telegram.open);
        assertFalse("with nothing typed in it yet", telegram.typed);
        // The chips narrow what the header's search finds too.
        telegram.typed = true;
        telegram.results.server.addAll(Arrays.asList(sent("x.pdf"), sent("x.apk")));
        pick(FileTypes.Type.APKS);
        assertEquals(1, FileTypes.found(telegram.results));
        telegram.header.setVisibility(View.GONE);
        row().onPreDraw();
        assertTrue(row().box.isEnabled());
    }

    @Test public void selectAllTakesOnlyWhatsListed() {
        open(sent("a.pdf"), sent("b.epub"), sent("c.epub"));
        ArrayList<Object> all = telegram.loaded;
        assertSame(all, FileTypes.only(telegram.layout, FILES, all));
        pick(FileTypes.Type.EBOOKS);
        assertEquals(all.subList(1, 3), FileTypes.only(telegram.layout, FILES, all));
        assertSame("other tabs are whole", all, FileTypes.only(telegram.layout, LINKS, all));
        row().box.setText("sea");
        telegram.results.local.add(sent("sea.pdf"));
        telegram.results.server.add(sent("sea.epub"));
        assertEquals(telegram.results.server, FileTypes.only(telegram.layout, FILES, all));
        pick(FileTypes.Type.ALL);
        assertEquals(Arrays.asList(telegram.results.local.get(0), telegram.results.server.get(0)),
                FileTypes.only(telegram.layout, FILES, all));
    }

    @Test public void aFailurePutsTelegramsTabBackAndIsReported() {
        open(sent("a.pdf"), sent("b.epub"));
        row().box.setText("sea");
        pick(FileTypes.Type.EBOOKS);
        telegram.broken = new IllegalStateException("a changed adapter");
        // The adapter can't even say which screen it's on, so the row count is Telegram's.
        assertEquals(-1, FileTypes.rows(telegram.files));
        assertTrue(String.join("\n", HookStatus.report()).contains("file types rows"));
        telegram.broken = null;
        telegram.loaded.set(1, "not a file");
        assertEquals(1, FileTypes.place(telegram.files, 1));
        assertEquals(View.GONE, row().getVisibility());
        assertFalse(telegram.open || telegram.typed);
        assertEquals(-1, FileTypes.rows(telegram.files));
        assertEquals(0, FileTypes.shown(telegram.layout, telegram.pages[0]));
    }
}
