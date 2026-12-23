/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.hushtelegram.extension.telegram.misc;

import android.net.Uri;
import android.view.View;
import android.webkit.WebView;

import java.util.Map;
import java.util.WeakHashMap;

import app.hushtelegram.extension.shared.Utils;
import app.hushtelegram.extension.shared.diagnostics.HookStatus;
import app.hushtelegram.extension.telegram.settings.FamilyNames;
import app.hushtelegram.extension.telegram.settings.PatchFamily;
import app.hushtelegram.extension.telegram.settings.Settings;

/**
 * Open links in Instant View. Telegram's in-app browser can already turn the page it shows into an
 * Instant View on the phone, from a row in its menu. With the switch on, a link that opens in that
 * browser takes the row's way by itself once its page has loaded and turns out to be an article.
 * Going back shows the web page, and it stays the web page from then on. The menu also asks
 * Telegram's server about the page's address, and this never does. Off by default.
 */
public final class InstantViewLinks {
    private static final String FAMILY = FamilyNames.OPEN_EXTERNAL_LINKS;
    private static final String PARAGRAPH = "pageBlockParagraph";

    /** How long a loaded page has to stay put. A link that goes through a redirect loads more than one. */
    static final long SETTLES_MS = 400;

    private InstantViewLinks() {
    }

    /** What this asks of Telegram's browser, so the tests can stand in for it. A tab is one page of the browser. */
    interface Browser {
        Object tab(Object container);

        /** Whether [tab] is the one on screen, and shows a web page. */
        boolean front(Object tab);

        WebView web(Object tab);

        /** Whether [link] is an ordinary web address, not one Telegram signs in or pays through. */
        boolean ordinary(String link);

        /** Has Telegram build the page [tab] shows, then runs [done]. False when its menu got there first. */
        boolean build(Object tab, Runnable done);

        /** The page Telegram built, or null when it found no article. */
        Object built(Object tab);

        boolean open(Object tab);

        void drop(Object tab);
    }

    static final Browser TELEGRAM = new Browser() {
        @Override public Object tab(Object container) {
            return tabOf(container);
        }

        @Override public boolean front(Object tab) {
            return ((View) tab).isShown() && inFront(tab);
        }

        @Override public WebView web(Object tab) {
            return (WebView) webOf(tab);
        }

        @Override public boolean ordinary(String link) {
            return LinkRouting.ordinary(Uri.parse(link));
        }

        @Override public boolean build(Object tab, Runnable done) {
            return buildHere(tab, done);
        }

        @Override public Object built(Object tab) {
            return builtPage(tab);
        }

        @Override public boolean open(Object tab) {
            return openBuilt(tab);
        }

        @Override public void drop(Object tab) {
            dropBuilt(tab);
        }
    };

    static volatile Browser browser = TELEGRAM;

    /** What a web view has been through. Only the main thread touches these. */
    private static final class Seen {
        /** Goes up with each page it loads, so only the last of a chain of redirects counts. */
        int loads;
        /** The address last tried, which isn't tried again: not after going back to it, and not after a reload. */
        String tried;
        boolean opened;
    }

    private static final Map<WebView, Seen> SEEN = new WeakHashMap<>();

    /** Called first thing each time a page has loaded in Telegram's browser, on the main thread. */
    public static void pageLoaded(Object container) {
        if (!on()) return;
        HookStatus.invoked(FAMILY);
        try {
            Object tab = browser.tab(container);
            WebView web = tab == null ? null : browser.web(tab);
            if (web == null) return;
            Seen seen = SEEN.computeIfAbsent(web, made -> new Seen());
            int load = ++seen.loads;
            Utils.runOnMainThreadDelayed(() -> {
                try {
                    if (load == seen.loads) build(tab, web, seen);
                } catch (Throwable failure) {
                    HookStatus.threw(FAMILY, "Instant View build", failure);
                }
            }, SETTLES_MS);
        } catch (Throwable failure) {
            HookStatus.threw(FAMILY, "Instant View page", failure);
        }
    }

    static boolean on() {
        try {
            return PatchFamily.Capability.INSTANT_VIEW_LINKS.installed() && Utils.settingsReady() && Settings.INSTANT_VIEW_LINKS.get();
        } catch (Throwable failure) {
            HookStatus.threw(FAMILY, "Instant View switch", failure);
            return false;
        }
    }

    /** Has Telegram build the page, when it's the one the link opened and nothing was opened from it yet. */
    private static void build(Object tab, WebView web, Seen seen) {
        if (!on() || seen.opened || !browser.front(tab) || browser.web(tab) != web) return;
        // A page reached from the link's own page is one the user picked in the browser, so it stays there.
        String link = web.getUrl();
        if (link == null || link.equals(seen.tried) || web.canGoBack() || !browser.ordinary(link)) return;
        seen.tried = link;
        browser.build(tab, () -> {
            try {
                built(tab, web, seen, link);
            } catch (Throwable failure) {
                HookStatus.threw(FAMILY, "Instant View open", failure);
            }
        });
    }

    /** Telegram's builder is done. It keeps whoever waits for it, so a later build of its own lands here too. */
    private static void built(Object tab, WebView web, Seen seen, String link) throws ReflectiveOperationException {
        if (seen.opened || !link.equals(seen.tried)) return;
        Object page = browser.built(tab);
        if (page == null) {
            // Not an article. The menu starts over with a loader of its own if it's opened.
            browser.drop(tab);
            HookStatus.counted(FAMILY, "link left as a web page");
            return;
        }
        // The page moved on, or the user did. What was built stays in the menu.
        if (!on() || !hasText(page) || !browser.front(tab) || browser.web(tab) != web || !link.equals(web.getUrl())) return;
        seen.opened = browser.open(tab);
        if (seen.opened) HookStatus.counted(FAMILY, "link opened in Instant View");
    }

    /** Whether Telegram found something to read in [page], a TLRPC.WebPage: a heading and pictures alone are no article. */
    static boolean hasText(Object page) throws ReflectiveOperationException {
        Object article = HostNames.field(page.getClass(), "cached_page").get(page);
        if (article == null) return false;
        Object blocks = HostNames.field(article.getClass(), "blocks").get(article);
        if (!(blocks instanceof Iterable)) return false;
        for (Object block : (Iterable<?>) blocks) {
            if (block != null && block.getClass().getSimpleName().endsWith(PARAGRAPH)) return true;
        }
        return false;
    }

    // Written by the patch from the build's own browser. Each keeps its answer below without it.

    public static Object tabOf(Object container) {
        return null;
    }

    public static boolean inFront(Object tab) {
        return false;
    }

    public static Object webOf(Object tab) {
        return null;
    }

    public static boolean buildHere(Object tab, Runnable done) {
        return false;
    }

    public static Object builtPage(Object tab) {
        return null;
    }

    public static boolean openBuilt(Object tab) {
        return false;
    }

    public static void dropBuilt(Object tab) {
    }
}
