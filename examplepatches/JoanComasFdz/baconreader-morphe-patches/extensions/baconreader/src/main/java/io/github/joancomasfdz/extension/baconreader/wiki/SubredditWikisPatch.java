// SPDX-FileCopyrightText: 2026 JoanComasFdz
// SPDX-License-Identifier: GPL-3.0-only

package io.github.joancomasfdz.extension.baconreader.wiki;

import static app.morphe.extension.shared.StringRef.str;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.Drawable;
import android.net.Uri;
import android.util.TypedValue;
import android.view.KeyEvent;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.webkit.JavascriptInterface;
import android.webkit.WebView;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.onelouder.baconreader.BrowserActivity;
import com.onelouder.baconreader.LinkProcessor;
import com.onelouder.baconreader.reddit.Subreddit;

import java.lang.ref.WeakReference;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

import app.morphe.extension.shared.ResourceType;
import app.morphe.extension.shared.ResourceUtils;
import io.github.joancomasfdz.extension.baconreader.errors.ErrorDialog;

/**
 * A subreddit's wiki, on Reddit's website in BaconReader's own browser, which BaconReader already opens for links to
 * a wiki. Reddit serves wikis to apps only with a login that has the wikiread scope.
 */
@SuppressWarnings("unused")
public final class SubredditWikisPatch {
    private static final int WIKI_ITEM_ID = 0x00574b49;
    private static final int FIND_ITEM_ID = 0x00574b46;
    private static final String WIKI_ROW_TAG = "baconreader_patches_wiki";
    private static final String ICON = "baconreader_patches_wiki";
    private static final String BRIDGE = "BaconReaderWikiLinks";
    /**
     * Reddit's website, where wikis are. A whole address in the code, so the e2e tests' "E2E fake Reddit" moves it to
     * the fake Reddit, as it moves the app's own.
     */
    private static final String SITE = "https://www.reddit.com";

    /** The WebView of each open BaconReader browser, which the activity keeps in a private field. */
    private static final Map<Activity, WeakReference<WebView>> BROWSERS = new WeakHashMap<>();

    /**
     * Sends taps on links that aren't to a wiki page, on Reddit or on the page's own site, to the bridge, before
     * Reddit's website opens them itself. Links inside Reddit's web components are found through the event's composed
     * path.
     */
    private static final String LINK_SCRIPT = "(function () {"
            + "if (window.baconReaderWikiLinks) return; window.baconReaderWikiLinks = true;"
            + "document.addEventListener('click', function (event) {"
            + "  if (event.defaultPrevented || event.button !== 0 || event.metaKey || event.ctrlKey || event.shiftKey) return;"
            + "  var path = event.composedPath ? event.composedPath() : [event.target];"
            + "  for (var i = 0; i < path.length; i++) {"
            + "    var node = path[i];"
            + "    if (!node || node.tagName !== 'A' || !node.href) continue;"
            + "    var url; try { url = new URL(node.href, location.href); } catch (e) { return; }"
            + "    if (url.protocol !== 'https:' && url.protocol !== 'http:') return;"
            + "    if ((/(^|\\.)reddit\\.com$/i.test(url.hostname) || url.hostname === location.hostname)"
            + "        && /^\\/r\\/[^\\/]+\\/wiki(\\/|$)/i.test(url.pathname)) return;"
            + "    event.preventDefault(); event.stopImmediatePropagation();"
            + "    " + BRIDGE + ".open(url.href);"
            + "    return;"
            + "  }"
            + "}, true);"
            + "})();";

    /**
     * Closes Reddit's "View in Reddit App" bar, which Reddit's website shows logged-in visitors at the bottom of the
     * page, over the wiki. It's a sheet component (#xpromo-bottom-sheet) whose shadow root holds a fixed backdrop over
     * the whole page and the bar's panel, with the bar's text and buttons slotted in from the page. It's found by its
     * text, through the components and slots around it. Its close button, anywhere in the sheet, is tapped, so Reddit
     * closes it and remembers. Without one, or if the bar or its backdrop stays, the sheet is hidden and the page's
     * scroll unlocked. Reddit adds it after the page loads, so the page is watched for its first 30 seconds.
     */
    private static final String APP_BAR_SCRIPT = "(function () {"
            + "if (window.baconReaderWikiAppBar) return; window.baconReaderWikiAppBar = true;"
            + "var TEXT = /^\\s*View in Reddit App\\s*$/i;"
            + "function up(node) { return node.assignedSlot || node.parentNode || node.host; }"
            + "function all(root, selector, found) {"
            + "  var nodes = root.querySelectorAll('*');"
            + "  for (var i = 0; i < nodes.length; i++) {"
            + "    if (nodes[i].matches(selector)) found.push(nodes[i]);"
            + "    if (nodes[i].shadowRoot) all(nodes[i].shadowRoot, selector, found);"
            + "  }"
            + "  if (root.shadowRoot) all(root.shadowRoot, selector, found);"
            + "  return found;"
            + "}"
            + "function texts(root, found) {"
            + "  var nodes = root.querySelectorAll('*');"
            + "  for (var i = 0; i < nodes.length; i++) {"
            + "    if (nodes[i].shadowRoot) texts(nodes[i].shadowRoot, found);"
            + "    for (var c = nodes[i].firstChild; c; c = c.nextSibling) {"
            + "      if (c.nodeType === 3 && TEXT.test(c.textContent)) found.push(nodes[i]);"
            + "    }"
            + "  }"
            + "  return found;"
            + "}"
            + "function visible(node) {"
            + "  for (var n = node; n && n.nodeType === 1; n = up(n)) { if (getComputedStyle(n).display === 'none') return false; }"
            + "  return node.getClientRects().length > 0;"
            + "}"
            + "function isClose(button) {"
            + "  var label = (button.getAttribute('aria-label') || '') + ' ' + (button.getAttribute('title') || '');"
            + "  if (/close|dismiss/i.test(label)) return true;"
            + "  if (button.textContent.trim()) return false;"
            + "  return /close/i.test(button.innerHTML);"
            + "}"
            + "function handle(text) {"
            + "  var node = text, hops = 0, dialog = null, sheet = null, topFixed = null, bottom = null;"
            + "  while (node && hops++ < 40) {"
            + "    if (node.nodeType === 1 && node !== document.body && node !== document.documentElement && node.tagName.toLowerCase() !== 'shreddit-app') {"
            + "      var tag = node.tagName.toLowerCase(), style = getComputedStyle(node), r = node.getBoundingClientRect();"
            + "      var name = tag + ' ' + node.id + ' ' + (typeof node.className === 'string' ? node.className : '');"
            + "      if (!dialog && tag === 'dialog') dialog = node;"
            + "      if (!sheet && /bottom-sheet|xpromo|^rpl-\\S*(sheet|dialog|modal)/i.test(name)) sheet = node;"
            + "      if (style.position === 'fixed' || style.position === 'sticky') topFixed = node;"
            + "      if (r.height > 0 && r.height < innerHeight / 3 && r.bottom >= innerHeight - 4) bottom = node;"
            + "    }"
            + "    node = up(node);"
            + "  }"
            + "  var root = topFixed && topFixed.getRootNode(), drawnBy = root && root.host && root.host !== document.body ? root.host : null;"
            + "  var container = sheet || drawnBy || dialog || topFixed || bottom;"
            + "  if (!container) return;"
            + "  var buttons = all(container, 'button, [role=button]', []);"
            + "  for (var i = 0; i < buttons.length; i++) {"
            + "    if (isClose(buttons[i])) { buttons[i].click(); break; }"
            + "  }"
            + "  setTimeout(function () {"
            + "    var dimmed = topFixed && topFixed.isConnected && topFixed.getClientRects().length > 0 && visible(topFixed);"
            + "    if (!visible(text) && !dimmed && !(dialog && dialog.open)) return;"
            + "    if (dialog && dialog.open) dialog.close();"
            + "    container.style.setProperty('display', 'none', 'important');"
            + "    if (!document.querySelector('dialog[open]')) document.body.classList.remove('rpl-scroll-lock');"
            + "  }, 400);"
            + "}"
            + "var handled = [];"
            + "function scan() {"
            + "  texts(document, []).forEach(function (text) {"
            + "    if (handled.indexOf(text) < 0 && visible(text)) { handled.push(text); handle(text); }"
            + "  });"
            + "}"
            + "var timer = setInterval(scan, 500);"
            + "setTimeout(function () { clearInterval(timer); }, 30000);"
            + "scan();"
            + "})();";

    private SubredditWikisPatch() {
    }

    /** Called when the overflow menu of the post list is prepared: View Wiki, after View Sidebar. */
    public static void addWikiItem(Menu menu, Object linksetKey) {
        try {
            MenuItem item = menu.findItem(WIKI_ITEM_ID);
            if (item == null) {
                item = menu.add(Menu.NONE, WIKI_ITEM_ID, Menu.NONE, str("revanced_baconreader_wiki_view"));
                item.setShowAsAction(MenuItem.SHOW_AS_ACTION_NEVER);
            }
            item.setEnabled(subredditName(linksetKey) != null);
        } catch (Exception ex) {
            ErrorDialog.printException(() -> "Could not add View Wiki to the menu", ex);
        }
    }

    /** Called first when an item of the post list's menu is tapped. Whether it was View Wiki. */
    public static boolean onMenuItem(Activity activity, MenuItem item, Object linksetKey) {
        if (item == null || item.getItemId() != WIKI_ITEM_ID) return false;
        try {
            String name = subredditName(linksetKey);
            if (name != null) openWiki(activity, name);
        } catch (Exception ex) {
            ErrorDialog.printException(() -> "Could not open the wiki", ex);
        }
        return true;
    }

    /**
     * The app prepares its menu again only on rotation. Called when another feed is opened and when its posts are
     * loaded (Random is then resolved to its subreddit).
     */
    public static void refreshMenu(Activity activity) {
        if (activity != null) activity.runOnUiThread(activity::invalidateOptionsMenu);
    }

    /** Called when the sidebar screen shows a subreddit: Wiki, in a row under Moderators and Multireddits. */
    public static void addWikiButton(View multireddits, Subreddit subreddit) {
        try {
            if (!(multireddits instanceof TextView) || subreddit == null || subreddit.display_name == null) return;
            String name = subreddit.display_name;
            if (!(multireddits.getParent() instanceof ViewGroup)) return;
            ViewGroup row = (ViewGroup) multireddits.getParent();
            if (!(row.getParent() instanceof ViewGroup)) return;
            ViewGroup card = (ViewGroup) row.getParent();

            View wikiRow = card.findViewWithTag(WIKI_ROW_TAG);
            if (wikiRow == null) {
                wikiRow = wikiRow((TextView) multireddits, card.getChildAt(card.indexOfChild(row) - 1));
                card.addView(wikiRow, card.indexOfChild(row) + 1);
            }
            wikiRow.findViewWithTag(WIKI_ROW_TAG + "_button")
                    .setOnClickListener(view -> openWiki(view.getContext(), name));
        } catch (Exception ex) {
            ErrorDialog.printException(() -> "Could not add Wiki to the sidebar", ex);
        }
    }

    /** Called when BaconReader's browser sets up its WebView, before its first page. */
    @SuppressLint({"JavascriptInterface", "AddJavascriptInterface"})
    public static void setUpBrowser(WebView view) {
        if (view == null) return;
        try {
            if (view.getContext() instanceof BrowserActivity) {
                BROWSERS.put((Activity) view.getContext(), new WeakReference<>(view));
            }
            view.addJavascriptInterface(new WikiLinks(view), BRIDGE);
        } catch (Exception ex) {
            ErrorDialog.printException(() -> "Could not set up the browser for wikis", ex);
        }
    }

    /**
     * Called when a page of BaconReader's browser has loaded: on a wiki, taps on Reddit links go to the bridge, and
     * Find in page is in the menu.
     */
    public static void onPageFinished(WebView view, String url) {
        if (view == null) return;
        updateFind(view, url);
        if (!isWikiPage(url)) return;
        try {
            view.evaluateJavascript(LINK_SCRIPT, null);
            view.evaluateJavascript(APP_BAR_SCRIPT, null);
        } catch (Exception ex) {
            ErrorDialog.printException(() -> "Could not watch the links of " + url, ex);
        }
    }

    /**
     * Called first when a page in BaconReader's browser opens a link the WebView sees. On a wiki page, a link that
     * isn't to a wiki page opens as from a comment. Whether it was opened outside the page.
     */
    public static boolean openFromWiki(WebView view, String url) {
        try {
            if (view == null || !isWikiPage(view.getUrl()) || !isWebLink(url) || isWikiPage(url)) return false;
            return openAsFromComment(view.getContext(), url);
        } catch (Exception ex) {
            ErrorDialog.printException(() -> "Could not open " + url + " from the wiki", ex);
            return false;
        }
    }

    /**
     * Opens a link as BaconReader opens one in a comment: a Reddit link in its screen for it, another site in a browser
     * screen of its own, or in the browser or app the settings send it to, whose "Open in Browser" opens that site.
     * Whether it was opened: a Reddit page BaconReader has no screen for stays in the wiki's browser.
     */
    private static boolean openAsFromComment(Context context, String url) {
        Intent intent = new LinkProcessor(context, url).getIntent();
        if (intent == null) return false;
        ComponentName component = intent.getComponent();
        boolean browser = component == null || BrowserActivity.class.getName().equals(component.getClassName());
        if (browser && LinkProcessor.isReddit(url)) return false;
        if (!(context instanceof Activity)) intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        context.startActivity(intent);
        return true;
    }

    /** Called when BaconReader's browser has made its menu: Find in page, in the overflow menu, on a wiki page. */
    public static void addFindItem(Activity activity, Menu menu) {
        try {
            WebView view = browser(activity);
            MenuItem item = menu.findItem(FIND_ITEM_ID);
            if (item == null) {
                item = menu.add(Menu.NONE, FIND_ITEM_ID, Menu.NONE, str("revanced_baconreader_wiki_find"));
                item.setShowAsAction(MenuItem.SHOW_AS_ACTION_NEVER);
            }
            item.setVisible(view != null && isWikiPage(view.getUrl()));
        } catch (Exception ex) {
            ErrorDialog.printException(() -> "Could not add Find in page to the menu", ex);
        }
    }

    /** Called first when an item of BaconReader's browser's menu is tapped. Whether it was Find in page. */
    public static boolean onBrowserMenuItem(Activity activity, MenuItem item) {
        if (item == null || item.getItemId() != FIND_ITEM_ID) return false;
        try {
            WebView view = browser(activity);
            WikiFindBar findBar = view == null ? null : WikiFindBar.of(activity, view);
            if (findBar != null) findBar.open();
        } catch (Exception ex) {
            ErrorDialog.printException(() -> "Could not open Find in page", ex);
        }
        return true;
    }

    /** Called first when BaconReader's browser gets a key. Whether it was Back, and it closed the find bar. */
    public static boolean onBrowserKeyDown(Activity activity, int keyCode) {
        if (keyCode != KeyEvent.KEYCODE_BACK) return false;
        WikiFindBar findBar = WikiFindBar.existing(activity);
        if (findBar == null || !findBar.isOpen()) return false;
        try {
            findBar.close();
        } catch (Exception ex) {
            ErrorDialog.printException(() -> "Could not close Find in page", ex);
        }
        return true;
    }

    /** Find in page follows the page: in the menu only on a wiki page, and its matches found in each new page. */
    private static void updateFind(WebView view, String url) {
        if (!(view.getContext() instanceof BrowserActivity)) return;
        Activity activity = (Activity) view.getContext();
        try {
            activity.invalidateOptionsMenu();
            WikiFindBar findBar = WikiFindBar.existing(activity);
            if (findBar == null) return;
            if (isWikiPage(url)) findBar.onPageFinished();
            else if (findBar.isOpen()) findBar.close();
        } catch (Exception ex) {
            ErrorDialog.printException(() -> "Could not update Find in page for " + url, ex);
        }
    }

    private static WebView browser(Activity activity) {
        WeakReference<WebView> view = BROWSERS.get(activity);
        return view == null ? null : view.get();
    }

    /** What the wiki's script calls, on a thread of the WebView's, for a tap on a link that isn't to a wiki page. */
    private static final class WikiLinks {
        private final WebView view;

        WikiLinks(WebView view) {
            this.view = view;
        }

        @JavascriptInterface
        public void open(String url) {
            view.post(() -> {
                try {
                    // Any page can call this: only a wiki page's links leave its browser, as a tap on them would.
                    if (!isWebLink(url)) return;
                    if (!isWikiPage(view.getUrl()) || isWikiPage(url) || !openAsFromComment(view.getContext(), url)) {
                        view.loadUrl(url);
                    }
                } catch (Exception ex) {
                    ErrorDialog.printException(() -> "Could not open " + url + " from the wiki", ex);
                }
            });
        }
    }

    private static void openWiki(Context context, String subreddit) {
        Uri wiki = Uri.parse(SITE).buildUpon()
                .appendPath("r")
                .appendPath(subreddit)
                .appendPath("wiki")
                .appendPath("index")
                .build();
        context.startActivity(new Intent(context, BrowserActivity.class).setData(wiki));
    }

    private static boolean isWebLink(String url) {
        if (url == null) return false;
        String scheme = Uri.parse(url).getScheme();
        return "https".equalsIgnoreCase(scheme) || "http".equalsIgnoreCase(scheme);
    }

    /** Whether the link is a page of a subreddit's wiki, as LinkProcessor tells wiki links apart. */
    private static boolean isWikiPage(String url) {
        if (url == null) return false;
        Uri uri = Uri.parse(url);
        String host = uri.getHost();
        if (host == null) return false;
        boolean reddit = host.equals("reddit.com") || host.endsWith(".reddit.com")
                || host.equalsIgnoreCase(Uri.parse(SITE).getHost());
        if (!reddit) return false;
        List<String> segments = uri.getPathSegments();
        return segments.size() >= 3 && "r".equals(segments.get(0)) && "wiki".equals(segments.get(2));
    }

    /** The subreddit the post list shows, or null for a feed that isn't one, as View Sidebar finds it. */
    private static String subredditName(Object linksetKey) throws Exception {
        if (linksetKey == null) return null;
        // Random is resolved to its subreddit once the posts are loaded.
        Object redditId = Class.forName("com.onelouder.baconreader.data.LinksetManager")
                .getMethod("getResolvedRedditId", linksetKey.getClass())
                .invoke(null, linksetKey);
        if (redditId == null) return null;
        if (!Boolean.TRUE.equals(redditId.getClass().getMethod("isPureSubreddit").invoke(redditId))) return null;
        Object name = redditId.getClass().getMethod("getName").invoke(redditId);
        // The app counts Popular as a subreddit, but it has no wiki.
        if (name == null || "popular".equalsIgnoreCase(name.toString())) return null;
        return name.toString();
    }

    /** A row like the one of Moderators and Multireddits, with Wiki under Moderators. */
    private static View wikiRow(TextView multireddits, View divider) {
        Context context = multireddits.getContext();
        LinearLayout wrapper = new LinearLayout(context);
        wrapper.setOrientation(LinearLayout.VERTICAL);
        wrapper.setTag(WIKI_ROW_TAG);
        if (divider != null && divider.getBackground() != null && divider.getBackground().getConstantState() != null) {
            View line = new View(context);
            line.setBackground(divider.getBackground().getConstantState().newDrawable());
            wrapper.addView(line, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, divider.getLayoutParams().height));
        }

        LinearLayout row = new LinearLayout(context);
        row.setOrientation(LinearLayout.HORIZONTAL);
        Button wiki = new Button(context);
        wiki.setTag(WIKI_ROW_TAG + "_button");
        wiki.setText(str("revanced_baconreader_wiki_button"));
        wiki.setTextColor(multireddits.getTextColors());
        wiki.setTextSize(TypedValue.COMPLEX_UNIT_PX, multireddits.getTextSize());
        wiki.setTypeface(multireddits.getTypeface());
        wiki.setGravity(multireddits.getGravity());
        wiki.setMinHeight(multireddits.getMinHeight());
        wiki.setMinimumHeight(multireddits.getMinimumHeight());
        if (multireddits.getBackground() != null && multireddits.getBackground().getConstantState() != null) {
            wiki.setBackground(multireddits.getBackground().getConstantState().newDrawable());
        }
        wiki.setPadding(multireddits.getPaddingLeft(), multireddits.getPaddingTop(),
                multireddits.getPaddingRight(), multireddits.getPaddingBottom());
        wiki.setCompoundDrawablePadding(multireddits.getCompoundDrawablePadding());
        int icon = ResourceUtils.getIdentifier(ResourceType.DRAWABLE, ICON);
        if (icon != 0) {
            Drawable drawable = context.getDrawable(icon);
            if (drawable != null) {
                drawable = drawable.mutate();
                drawable.setTint(isDark(context) ? Color.WHITE : 0xFF757575);
                wiki.setCompoundDrawablesWithIntrinsicBounds(drawable, null, null, null);
            }
        }
        row.addView(wiki, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        row.addView(new View(context), new LinearLayout.LayoutParams(0, 0, 1f));
        wrapper.addView(row, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        return wrapper;
    }

    /** Whether BaconReader's theme is a dark one, whose icons are white. */
    private static boolean isDark(Context context) {
        TypedValue value = new TypedValue();
        if (!context.getTheme().resolveAttribute(android.R.attr.colorBackground, value, true)
                || value.type < TypedValue.TYPE_FIRST_COLOR_INT || value.type > TypedValue.TYPE_LAST_COLOR_INT) {
            return false;
        }
        int color = value.data;
        double luminance = (0.299 * Color.red(color) + 0.587 * Color.green(color) + 0.114 * Color.blue(color)) / 255;
        return luminance < 0.5;
    }
}
