/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.hushtelegram.extension.telegram.misc;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import android.content.Context;
import android.webkit.WebView;
import app.hushtelegram.extension.shared.SettingsContextRule;
import app.hushtelegram.extension.shared.settings.HushTelegramPause;
import app.hushtelegram.extension.shared.settings.PauseForTests;
import app.hushtelegram.extension.telegram.settings.PatchFamily;
import app.hushtelegram.extension.telegram.settings.PatchFamilyForTests;
import app.hushtelegram.extension.telegram.settings.Settings;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.TimeUnit;
import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;
import org.robolectric.shadows.ShadowLooper;

/** Open links in Instant View: which pages of Telegram's browser it opens as one, and that it does it once. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 30)
public class InstantViewLinksTest {
    @Rule public final SettingsContextRule settingsContext = new SettingsContextRule();

    private static final String NEWS = "https://news.example/story";
    private static final List<String> NOTHING = Collections.emptyList();

    private final Telegram telegram = new Telegram();
    private Web web;

    @Before public void set() {
        PatchFamilyForTests.inBuild(PatchFamily.OPEN_EXTERNAL_LINKS);
        PatchFamilyForTests.installed(PatchFamily.Capability.INSTANT_VIEW_LINKS);
        web = new Web(RuntimeEnvironment.getApplication());
        telegram.web = web;
        InstantViewLinks.browser = telegram;
        Settings.INSTANT_VIEW_LINKS.save(true);
    }

    @After public void restore() {
        InstantViewLinks.browser = InstantViewLinks.TELEGRAM;
        Settings.INSTANT_VIEW_LINKS.resetToDefault();
        PauseForTests.resume();
        PatchFamilyForTests.resetCapabilities();
        PatchFamilyForTests.reset();
    }

    /** A page the way TLRPC keeps it: what was built is under cached_page, in blocks named after their kind. */
    public static class Page {
        public Article cached_page;

        Page(Object... blocks) {
            cached_page = new Article();
            cached_page.blocks.addAll(Arrays.asList(blocks));
        }
    }

    public static class Article {
        public ArrayList<Object> blocks = new ArrayList<>();
    }

    public static class TL_pageBlockTitle {
    }

    public static class TL_pageBlockParagraph {
    }

    private static Page article() {
        return new Page(new TL_pageBlockTitle(), new TL_pageBlockParagraph());
    }

    private static final class Web extends WebView {
        String url = NEWS;
        boolean back;

        Web(Context context) {
            super(context);
        }

        @Override public String getUrl() {
            return url;
        }

        @Override public boolean canGoBack() {
            return back;
        }
    }

    /** Telegram's browser with one tab. The page is built when the test says so. */
    private static final class Telegram implements InstantViewLinks.Browser {
        final List<String> asked = new ArrayList<>();
        final List<Runnable> waiting = new ArrayList<>();
        WebView web;
        Object page = article();
        boolean front = true;
        boolean ordinary = true;
        boolean menuHasOne;

        @Override public Object tab(Object container) {
            return container;
        }

        @Override public boolean front(Object tab) {
            return front;
        }

        @Override public WebView web(Object tab) {
            return web;
        }

        @Override public boolean ordinary(String link) {
            return ordinary;
        }

        @Override public boolean build(Object tab, Runnable done) {
            if (menuHasOne) return false;
            asked.add("build " + web.getUrl());
            waiting.add(done);
            return true;
        }

        @Override public Object built(Object tab) {
            return page;
        }

        @Override public boolean open(Object tab) {
            asked.add("open");
            return true;
        }

        @Override public void drop(Object tab) {
            asked.add("drop");
        }

        /** Runs everyone who ever waited, as Telegram's loader does each time it has built a page. */
        void finishBuilding() {
            for (Runnable done : new ArrayList<>(waiting)) done.run();
        }

        void forget() {
            asked.clear();
            waiting.clear();
        }
    }

    private void loads(String url) {
        web.url = url;
        InstantViewLinks.pageLoaded("tab");
    }

    private static void settles() {
        ShadowLooper.idleMainLooper(InstantViewLinks.SETTLES_MS, TimeUnit.MILLISECONDS);
    }

    /** What the browser was asked for once a page at [url] has loaded, settled and been built. */
    private List<String> opening(String url) {
        loads(url);
        settles();
        telegram.finishBuilding();
        return telegram.asked;
    }

    @Test public void anArticleOpensInInstantViewOnce() {
        List<String> once = Arrays.asList("build " + NEWS, "open");
        assertEquals(once, opening(NEWS));
        assertEquals("going back and loading it again", once, opening(NEWS));
        assertEquals("a page the user went on to", once, opening("https://news.example/next"));
    }

    @Test public void offOrPausedAsksTheBrowserNothing() {
        Settings.INSTANT_VIEW_LINKS.save(false);
        assertEquals("off", NOTHING, opening(NEWS));

        Settings.INSTANT_VIEW_LINKS.save(true);
        PauseForTests.pause(HushTelegramPause.Reason.SWITCH);
        assertEquals("paused", NOTHING, opening(NEWS));
        PauseForTests.resume();

        PatchFamilyForTests.installed();
        assertEquals("a build without it", NOTHING, opening(NEWS));
    }

    @Test public void onlyTheLastPageOfARedirectIsBuilt() {
        loads("https://short.example/a");
        loads("https://short.example/b");
        ShadowLooper.idleMainLooper(InstantViewLinks.SETTLES_MS - 1, TimeUnit.MILLISECONDS);
        loads(NEWS);
        ShadowLooper.idleMainLooper(InstantViewLinks.SETTLES_MS - 1, TimeUnit.MILLISECONDS);
        assertEquals("the last page still has to stay put as long as any other", NOTHING, telegram.asked);
        settles();
        telegram.finishBuilding();
        assertEquals(Arrays.asList("build " + NEWS, "open"), telegram.asked);
    }

    @Test public void aPageThatIsNoArticleStaysAWebPage() {
        telegram.page = null;
        assertEquals("nothing found, so the menu starts over", Arrays.asList("build " + NEWS, "drop"), opening(NEWS));

        telegram.forget();
        telegram.page = new Page(new TL_pageBlockTitle());
        String shop = "https://shop.example/";
        assertEquals("a heading alone stays in the menu", Collections.singletonList("build " + shop), opening(shop));

        telegram.forget();
        Page none = new Page();
        none.cached_page = null;
        telegram.page = none;
        String empty = "https://empty.example/";
        assertEquals("nothing cached", Collections.singletonList("build " + empty), opening(empty));
    }

    @Test public void onlyTheLinksOwnPageInFrontIsBuilt() {
        web.back = true;
        assertEquals("a page picked in the browser", NOTHING, opening(NEWS));
        web.back = false;
        telegram.front = false;
        assertEquals("a tab behind", NOTHING, opening(NEWS));
        telegram.front = true;
        telegram.ordinary = false;
        assertEquals("a page Telegram signs in or pays through", NOTHING, opening(NEWS));
        telegram.ordinary = true;
        assertEquals("no page", NOTHING, opening(null));
        telegram.menuHasOne = true;
        assertEquals("the menu got there first", NOTHING, opening(NEWS));
    }

    @Test public void aPageLeftBehindWhileItWasBuiltDoesntOpen() {
        List<String> builtOnly = Collections.singletonList("build " + NEWS);
        loads(NEWS);
        settles();
        web.url = "https://news.example/elsewhere";
        telegram.finishBuilding();
        assertEquals("the page moved on", builtOnly, telegram.asked);

        web.url = NEWS;
        telegram.front = false;
        telegram.finishBuilding();
        assertEquals("another tab came forward", builtOnly, telegram.asked);

        telegram.front = true;
        Settings.INSTANT_VIEW_LINKS.save(false);
        telegram.finishBuilding();
        assertEquals("switched off meanwhile", builtOnly, telegram.asked);
    }

    @Test public void withoutTheirPatchTheStubsDoNothing() {
        InstantViewLinks.browser = InstantViewLinks.TELEGRAM;
        InstantViewLinks.pageLoaded(new Object());
        settles();
        assertFalse(InstantViewLinks.TELEGRAM.build(new Object(), () -> { }));
        assertFalse(InstantViewLinks.TELEGRAM.open(new Object()));
        assertTrue(telegram.asked.isEmpty());
    }
}
