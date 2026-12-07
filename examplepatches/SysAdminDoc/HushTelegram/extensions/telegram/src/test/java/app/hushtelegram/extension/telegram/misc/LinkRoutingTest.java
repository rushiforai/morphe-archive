/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.hushtelegram.extension.telegram.misc;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotSame;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.robolectric.Shadows.shadowOf;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.ActivityInfo;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.net.Uri;

import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.Implementation;
import org.robolectric.annotation.Implements;
import org.robolectric.shadows.ShadowPackageManager;

import app.hushtelegram.extension.shared.SettingsContextRule;
import app.hushtelegram.extension.shared.diagnostics.HookStatus;
import app.hushtelegram.extension.shared.settings.HushTelegramPause;
import app.hushtelegram.extension.shared.settings.PauseForTests;
import app.hushtelegram.extension.shared.settings.SettingReadsForTests;
import app.hushtelegram.extension.telegram.settings.Settings;

/** Real URI/intent behavior with the discovered account-domain policy replaced for the sandbox. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 30, shadows = LinkRoutingTest.HostProtection.class,
        instrumentedPackages = "app.hushtelegram.extension.telegram.misc")
public class LinkRoutingTest {
    @Rule public final SettingsContextRule settingsContext = new SettingsContextRule();
    private final Uri tracked = Uri.parse("https://example.com/p%2Fart?utm_source=a%2Bb&utm_campaign=c&fbclid=z#same%20anchor");
    private Context context;

    @Before public void setUp() {
        context = RuntimeEnvironment.getApplication();
        HostProtection.protectedLink = false;
        HostProtection.fail = false;
        Settings.OPEN_EXTERNAL_LINKS.resetToDefault();
        Settings.STRIP_LINK_TRACKING.resetToDefault();
        Settings.SKIP_AUTOLOGIN.resetToDefault();
        Settings.STRIP_LINK_COPY_PASTE.resetToDefault();
        Settings.CLEAN_SENT_LINKS.resetToDefault();
        Settings.CLEARURLS_RULES.resetToDefault();
        Settings.UNWRAP_REDIRECTS.resetToDefault();
        HookStatus.clear();
        while (shadowOf(RuntimeEnvironment.getApplication()).getNextStartedActivity() != null) { }
    }

    @After public void tearDown() {
        PauseForTests.resume();
        SettingReadsForTests.mend(Settings.OPEN_EXTERNAL_LINKS);
        SettingReadsForTests.mend(Settings.STRIP_LINK_TRACKING);
        SettingReadsForTests.mend(Settings.SKIP_AUTOLOGIN);
        Settings.OPEN_EXTERNAL_LINKS.resetToDefault();
        Settings.STRIP_LINK_TRACKING.resetToDefault();
        Settings.SKIP_AUTOLOGIN.resetToDefault();
        HookStatus.clear();
        Settings.STRIP_LINK_COPY_PASTE.resetToDefault();
        SettingReadsForTests.mend(Settings.CLEAN_SENT_LINKS);
        SettingReadsForTests.mend(Settings.CLEARURLS_RULES);
        SettingReadsForTests.mend(Settings.UNWRAP_REDIRECTS);
        Settings.CLEAN_SENT_LINKS.resetToDefault();
        Settings.CLEARURLS_RULES.resetToDefault();
        Settings.UNWRAP_REDIRECTS.resetToDefault();
    }

    // ---- The ClearURLs list, redirects and sent messages (#142) -------------------------------------

    @Test public void theClearUrlsListDecidesWhatOpenedSharedAndCopiedLinksLose() {
        String mixed = "https://example.com/a?id=7&utm_source=x";
        Uri uri = Uri.parse(mixed);
        Settings.STRIP_LINK_TRACKING.save(true);
        Settings.STRIP_LINK_COPY_PASTE.save(true);
        assertFalse(Settings.CLEARURLS_RULES.get());
        assertSame("the built-in list leaves a link with another tag", uri, LinkRouting.cleanOpenedUri(uri, false, new boolean[1]));
        Intent share = share(mixed);
        assertSame(share, LinkRouting.cleanShareIntent(share));
        assertSame(mixed, LinkRouting.cleanCopiedLink(mixed));
        assertNoCount();

        Settings.CLEARURLS_RULES.save(true);
        assertEquals("https://example.com/a?id=7", LinkRouting.cleanOpenedUri(uri, false, new boolean[1]).toString());
        assertEquals("https://example.com/a?id=7", LinkRouting.cleanShareIntent(share).getStringExtra(Intent.EXTRA_TEXT));
        assertEquals("https://example.com/a?id=7", LinkRouting.cleanCopiedLink(mixed).toString());
        assertEquals("a site's own tags go too", "https://www.youtube.com/watch?v=abc",
                LinkRouting.cleanOpenedUri(Uri.parse("https://www.youtube.com/watch?v=abc&si=XYZ"), false, new boolean[1]).toString());
        Uri exempt = Uri.parse("https://github.com/a/b?utm_source=x");
        assertSame("a site the list exempts keeps its tags", exempt, LinkRouting.cleanOpenedUri(exempt, false, new boolean[1]));
    }

    @Test public void redirectLinksBecomeWhereTheyLeadOnlyWithTheSwitch() {
        Settings.STRIP_LINK_TRACKING.save(true);
        Uri redirect = Uri.parse("https://www.google.com/url?q=https%3A%2F%2Fexample.com%2Fa%3Futm_source%3Dx&sa=D");
        assertSame(redirect, LinkRouting.cleanOpenedUri(redirect, false, new boolean[1]));
        Settings.UNWRAP_REDIRECTS.save(true);
        assertEquals("the redirect goes and so do the tags where it leads", "https://example.com/a",
                LinkRouting.cleanOpenedUri(redirect, false, new boolean[1]).toString());
        assertEquals("https://example.com/b", LinkRouting.cleanShareIntent(
                share("https://l.facebook.com/l.php?u=https%3A%2F%2Fexample.com%2Fb&h=AT0")).getStringExtra(Intent.EXTRA_TEXT));
        Uri toTelegram = Uri.parse("https://www.google.com/url?q=https://t.me/durov&sa=D");
        assertSame("a redirect into Telegram's own sites stays", toTelegram, LinkRouting.cleanOpenedUri(toTelegram, false, new boolean[1]));
        Uri notWeb = Uri.parse("https://www.youtube.com/redirect?q=intent%3A%2F%2Fx");
        assertSame(notWeb, LinkRouting.cleanOpenedUri(notWeb, false, new boolean[1]));
        HostProtection.protectedLink = true;
        Settings.CLEARURLS_RULES.save(true);
        assertSame("a link Telegram protects never changes", redirect, LinkRouting.cleanOpenedUri(redirect, false, new boolean[1]));
    }

    @Test public void theListAndRedirectSwitchesCleanNothingOnTheirOwn() {
        Settings.CLEARURLS_RULES.save(true);
        Settings.UNWRAP_REDIRECTS.save(true);
        assertStock();
        String mixed = "https://example.com/a?id=7&utm_source=x";
        assertSame(mixed, LinkRouting.cleanCopiedLink(mixed));
        Send send = new Send("see " + mixed);
        String typed = send.text;
        LinkRouting.cleanSent(send);
        assertSame(typed, send.text);
        assertNoCount();
    }

    @Test public void sentLinksKeepTheirTagsUntilTheSwitchIsOn() {
        Send send = new Send("look https://example.com/a?utm_source=x&fbclid=y now");
        String typed = send.text;
        assertFalse(Settings.CLEAN_SENT_LINKS.get());
        LinkRouting.cleanSent(send);
        assertSame(typed, send.text);
        assertNoCount();

        Settings.CLEAN_SENT_LINKS.save(true);
        LinkRouting.cleanSent(send);
        assertEquals("look https://example.com/a now", send.text);
        assertTrue(HookStatus.report().toString(), HookStatus.report().toString().contains("sent URLs cleaned 1"));
        Send twoLinks = new Send("https://example.com/a?gclid=1, then (https://example.org/b?utm_medium=m).");
        LinkRouting.cleanSent(twoLinks);
        assertEquals("punctuation after a link isn't part of it", "https://example.com/a, then (https://example.org/b).", twoLinks.text);
        Send plain = new Send("no links here, utm_source=x");
        typed = plain.text;
        LinkRouting.cleanSent(plain);
        assertSame(typed, plain.text);
    }

    @Test public void formattingMovesWithTheTextItCovers() {
        Settings.CLEAN_SENT_LINKS.save(true);
        String link = "https://example.com/a?utm_source=x";
        Send send = new Send("hi " + link + " bye");
        Bold before = send.add(new Bold(0, 2));
        Bold around = send.add(new Bold(3, link.length()));
        Bold after = send.add(new Bold(3 + link.length() + 1, 3));
        Bold whole = send.add(new Bold(0, send.text.length()));
        LinkRouting.cleanSent(send);
        assertEquals("hi https://example.com/a bye", send.text);
        int shrink = link.length() - "https://example.com/a".length();
        assertEquals(0, before.offset);
        assertEquals(2, before.length);
        assertEquals(3, around.offset);
        assertEquals("https://example.com/a".length(), around.length);
        assertEquals(3 + link.length() + 1 - shrink, after.offset);
        assertEquals(3, after.length);
        assertEquals("bye", send.text.substring(after.offset, after.offset + after.length));
        assertEquals(0, whole.offset);
        assertEquals(send.text.length(), whole.length);
    }

    @Test public void aFormatThatStartsOrEndsInsideALinkLeavesTheMessageAsTyped() {
        Settings.CLEAN_SENT_LINKS.save(true);
        String link = "https://example.com/a?utm_source=x";
        Send send = new Send("hi " + link + " bye");
        String typed = send.text;
        Bold inside = send.add(new Bold(10, 40));
        TL_messageEntityTextUrl hidden = send.add(new TL_messageEntityTextUrl(0, 2, "https://example.com/b?fbclid=1"));
        LinkRouting.cleanSent(send);
        assertSame(typed, send.text);
        assertEquals(10, inside.offset);
        assertEquals(40, inside.length);
        assertEquals("nothing is half done", "https://example.com/b?fbclid=1", hidden.url);
        assertNoCount();
    }

    @Test public void aLinkBehindWordsIsCleanedAndThePickedPreviewFollowsItsLink() {
        Settings.CLEAN_SENT_LINKS.save(true);
        Send send = new Send("click here");
        String typed = send.text;
        TL_messageEntityTextUrl hidden = send.add(new TL_messageEntityTextUrl(0, 5, "https://example.com/b?fbclid=1"));
        send.preview = "https://example.com/b?fbclid=1";
        LinkRouting.cleanSent(send);
        assertSame("the words stay as typed", typed, send.text);
        assertEquals("https://example.com/b", hidden.url);
        assertEquals("https://example.com/b", send.preview);

        Send other = new Send("see https://example.com/c?id=2&utm_medium=m");
        other.preview = "https://example.org/unrelated?utm_source=x";
        Settings.CLEARURLS_RULES.save(true);
        LinkRouting.cleanSent(other);
        assertEquals("see https://example.com/c?id=2", other.text);
        assertEquals("a preview of another link is left alone", "https://example.org/unrelated?utm_source=x", other.preview);
    }

    @Test public void pauseSettingsFailuresAndOtherSendsLeaveTheMessageAsTyped() {
        Settings.CLEAN_SENT_LINKS.save(true);
        Send send = new Send("https://example.com/a?utm_source=x");
        String typed = send.text;
        for (HushTelegramPause.Reason reason : HushTelegramPause.Reason.values()) {
            if (reason == HushTelegramPause.Reason.NONE) continue;
            PauseForTests.pause(reason);
            LinkRouting.cleanSent(send);
            assertSame(reason.name(), typed, send.text);
            PauseForTests.resume();
        }
        SettingsContextRule.withoutContext(() -> LinkRouting.cleanSent(send));
        assertSame(typed, send.text);
        SettingReadsForTests.breakReads(Settings.CLEAN_SENT_LINKS);
        LinkRouting.cleanSent(send);
        assertSame(typed, send.text);
        SettingReadsForTests.mend(Settings.CLEAN_SENT_LINKS);
        // A media send, a retry or a rich message has no text here, and anything else isn't a send.
        Send noText = new Send(null);
        LinkRouting.cleanSent(noText);
        LinkRouting.cleanSent(new Object());
        LinkRouting.cleanSent(null);
        assertEquals(null, noText.text);
        assertNoCount();
    }

    /** A send as LinkRouting's stubs read one. */
    static final class Send implements LinkRouting.Sent {
        String text;
        final java.util.ArrayList<Object> entities = new java.util.ArrayList<>();
        String preview;

        Send(String text) { this.text = text; }

        <T> T add(T entity) {
            entities.add(entity);
            return entity;
        }

        @Override public String text() { return text; }
        @Override public void text(String value) { text = value; }
        @Override public java.util.ArrayList<?> entities() { return entities; }
        @Override public String preview() { return preview; }
        @Override public void preview(String url) { preview = url; }
    }

    /** A format over part of the text, with Telegram's MessageEntity fields. */
    public static class Bold {
        public int offset;
        public int length;

        Bold(int offset, int length) {
            this.offset = offset;
            this.length = length;
        }
    }

    /** Words with a link behind them, named like Telegram's own. */
    public static class TL_messageEntityTextUrl extends Bold {
        public String url;

        TL_messageEntityTextUrl(int offset, int length, String url) {
            super(offset, length);
            this.url = url;
        }
    }

    @Test public void signInTokensStayAsTelegramAddsThemUntilTheSwitchIsOn() {
        assertFalse(Settings.SKIP_AUTOLOGIN.get());
        assertTrue(LinkRouting.addAutologinToken(true));
        assertFalse(LinkRouting.addAutologinToken(false));
        assertNoCount();

        Settings.SKIP_AUTOLOGIN.save(true);
        assertFalse("a listed site's link opens without the token", LinkRouting.addAutologinToken(true));
        assertFalse(LinkRouting.addAutologinToken(false));
        assertTrue(HookStatus.report().toString(), HookStatus.report().toString().contains("sign-in tokens left off 1"));
    }

    // The tracking switch is its own choice and says nothing about sign-in tokens.
    @Test public void removingTrackingTagsAloneKeepsSignInTokens() {
        Settings.STRIP_LINK_TRACKING.save(true);
        Settings.OPEN_EXTERNAL_LINKS.save(true);
        assertTrue(LinkRouting.addAutologinToken(true));
    }

    @Test public void pauseAndSettingsFailuresKeepSignInTokens() {
        Settings.SKIP_AUTOLOGIN.save(true);
        for (HushTelegramPause.Reason reason : HushTelegramPause.Reason.values()) {
            if (reason == HushTelegramPause.Reason.NONE) continue;
            PauseForTests.pause(reason);
            assertTrue(reason.name(), LinkRouting.addAutologinToken(true));
            PauseForTests.resume();
        }
        SettingsContextRule.withoutContext(() -> assertTrue(LinkRouting.addAutologinToken(true)));
        SettingReadsForTests.breakReads(Settings.SKIP_AUTOLOGIN);
        assertTrue(LinkRouting.addAutologinToken(true));
        assertNoCount();
    }

    @Test public void copiedLinksKeepTheirTagsUntilTheSwitchIsOn() {
        String link = "https://example.com/a?utm_source=x&fbclid=z";
        assertFalse(Settings.STRIP_LINK_COPY_PASTE.get());
        assertSame(link, LinkRouting.cleanCopiedLink(link));
        assertNoCount();
        Settings.STRIP_LINK_COPY_PASTE.save(true);
        assertEquals("https://example.com/a", LinkRouting.cleanCopiedLink(link).toString());
        String mixed = "https://example.com/a?utm_source=x&id=7";
        assertSame("a link with another parameter stays as it is", mixed, LinkRouting.cleanCopiedLink(mixed));
        assertTrue(HookStatus.report().toString(), HookStatus.report().toString().contains("copied URLs cleaned 1"));
    }

    @Test public void onlyATextThatIsOneLinkIsRewrittenOnCopy() {
        Settings.STRIP_LINK_COPY_PASTE.save(true);
        String words = "see https://example.com/a?utm_source=x now";
        assertSame(words, LinkRouting.cleanCopiedLink(words));
        String clean = "https://example.com/a?id=7";
        assertSame(clean, LinkRouting.cleanCopiedLink(clean));
        android.text.SpannableString styled = new android.text.SpannableString("https://example.com/a?utm_source=x");
        assertSame("styled text is left to Telegram", styled, LinkRouting.cleanCopiedLink(styled));
        assertEquals(null, LinkRouting.cleanCopiedLink(null));
        assertEquals("", LinkRouting.cleanCopiedLink(""));
        assertEquals(" https://example.com/a ", LinkRouting.cleanCopiedLink(" https://example.com/a?gclid=q "));
    }

    @Test public void pastedLinkIsCleanedAfterItLandsAndWordsAroundItStay() {
        Settings.STRIP_LINK_COPY_PASTE.save(true);
        android.widget.EditText editor = new android.widget.EditText(context);
        editor.setText("hi ");
        editor.setSelection(3);
        LinkRouting.watchPaste(editor, android.R.id.paste);
        editor.getText().insert(3, "https://example.com/a?utm_source=x&gclid=7");
        org.robolectric.shadows.ShadowLooper.idleMainLooper();
        assertEquals("hi https://example.com/a", editor.getText().toString());
        assertEquals(editor.getText().length(), editor.getSelectionStart());
        assertTrue(HookStatus.report().toString(), HookStatus.report().toString().contains("pasted URLs cleaned 1"));
    }

    @Test public void pasteWatchIgnoresOtherActionsOffSwitchAndPlainText() {
        android.widget.EditText editor = new android.widget.EditText(context);
        editor.setText("");
        LinkRouting.watchPaste(editor, android.R.id.paste);
        editor.getText().insert(0, "https://example.com/a?utm_source=x");
        org.robolectric.shadows.ShadowLooper.idleMainLooper();
        assertEquals("off by default", "https://example.com/a?utm_source=x", editor.getText().toString());

        Settings.STRIP_LINK_COPY_PASTE.save(true);
        editor.setText("");
        LinkRouting.watchPaste(editor, android.R.id.copy);
        editor.getText().insert(0, "https://example.com/a?utm_source=x");
        org.robolectric.shadows.ShadowLooper.idleMainLooper();
        assertEquals("only paste actions are watched", "https://example.com/a?utm_source=x", editor.getText().toString());

        editor.setText("");
        LinkRouting.watchPaste(editor, android.R.id.paste);
        editor.getText().insert(0, "just some words utm_source=x");
        org.robolectric.shadows.ShadowLooper.idleMainLooper();
        assertEquals("just some words utm_source=x", editor.getText().toString());
        LinkRouting.watchPaste(new android.view.View(context), android.R.id.paste);
    }

    @Test public void cleaningDefaultsOffAndRoutingDefaultsOn() {
        assertFalse(Settings.STRIP_LINK_TRACKING.get());
        assertTrue(Settings.OPEN_EXTERNAL_LINKS.get());
        assertSame(tracked, LinkRouting.cleanOpenedUri(tracked, false, new boolean[1]));
        Intent share = share(tracked.toString());
        assertSame(share, LinkRouting.cleanShareIntent(share));
        assertNoCount();
    }

    @Test public void cleaningKeepsPathFragmentBytesAndOriginalObjects() {
        Settings.STRIP_LINK_TRACKING.save(true);
        Uri result = LinkRouting.cleanOpenedUri(tracked, false, new boolean[1]);
        assertEquals("https://example.com/p%2Fart#same%20anchor", result.toString());
        assertEquals("https://example.com/p%2Fart?utm_source=a%2Bb&utm_campaign=c&fbclid=z#same%20anchor", tracked.toString());
        Intent original = share(tracked.toString()).putExtra("unchanged", "value");
        Intent copied = LinkRouting.cleanShareIntent(original);
        assertNotSame(original, copied);
        assertEquals(tracked.toString(), original.getStringExtra(Intent.EXTRA_TEXT));
        assertEquals(result.toString(), copied.getStringExtra(Intent.EXTRA_TEXT));
        assertEquals("value", copied.getStringExtra("unchanged"));
        assertTrue(HookStatus.report().toString().contains("opened URLs cleaned 1"));
        assertTrue(HookStatus.report().toString().contains("shared URLs cleaned 1"));
    }

    @Test public void onlyTheSevenExactKeysCanChangeAQuery() {
        Settings.STRIP_LINK_TRACKING.save(true);
        for (String key : new String[]{"utm_source", "utm_medium", "utm_campaign", "utm_term", "utm_content", "gclid", "fbclid"}) {
            assertEquals("https://example.com/", LinkRouting.cleanOpenedUri(Uri.parse("https://example.com/?" + key + "=x"), false, new boolean[1]).toString());
        }
        HookStatus.clear();
        for (String query : new String[]{"id=4&utm_source=x", "utm_source=x&unknown=preserved", "UTM_SOURCE=x",
                "%75tm_source=x", "utm_source=x;id=4", "sig=x&utm_source=x", "token=x&utm_source=x",
                "code=x&utm_source=x", "state=x&utm_source=x", "X-Amz-Signature=x&utm_source=x",
                "opaqueSignature=x&utm_source=x", "utm_source=x&%74oken=y"}) {
            // A semicolon may be a service's parameter delimiter; never remove a mixed segment.
            Uri uri = Uri.parse("https://example.com/?" + query);
            assertSame(query, uri, LinkRouting.cleanOpenedUri(uri, false, new boolean[1]));
        }
        assertNoCount();
    }

    @Test public void nativeLoginPaymentAndAuthenticatedLinksKeepBothStockPaths() {
        Settings.STRIP_LINK_TRACKING.save(true);
        registerBrowser("org.example.browser", null);
        for (String url : new String[]{"tg://resolve?domain=user", "https://t.me/+invite?utm_source=x",
                "https://telegram.org/login?utm_source=x", "https://fragment.com/item?utm_source=x",
                "tonsite://site.ton/?utm_source=x", "https://site.ton/?utm_source=x",
                "https://example.com/oauth/callback?utm_source=x", "https://example.com/auth?utm_source=x",
                "https://example.com/login?utm_source=x", "https://example.com/%6cogin?utm_source=x",
                "https://example.com/payment?utm_source=x", "https://example.com/payments/start?utm_source=x",
                "https://example.com/checkout?utm_source=x", "https://example.com/?autologin_token=x&utm_source=y",
                "https://user:pass@example.com/?utm_source=x", "https://example.com/?utm_source=x#token=secret",
                "https://example.com/?utm_source=x#/auth", "https://example.com/?utm_source=x#code%3Dsecret"}) {
            Uri uri = Uri.parse(url);
            assertSame(url, uri, LinkRouting.cleanOpenedUri(uri, false, new boolean[1]));
            Intent originalShare = shareUri(uri);
            assertSame(url, originalShare, LinkRouting.cleanShareIntent(originalShare));
            assertFalse(url, LinkRouting.tryOpenExternal(context, uri, false, new boolean[1], null));
        }
        assertNoCount();
        assertEquals(null, shadowOf(RuntimeEnvironment.getApplication()).getNextStartedActivity());
    }

    @Test public void messagesMultiUrlSharesFilesAndOtherActionsStayIdentical() {
        Settings.STRIP_LINK_TRACKING.save(true);
        for (Intent intent : new Intent[]{share("Read " + tracked), share(tracked + "\nhttps://example.org/"),
                share(" " + tracked), share(tracked.toString()).putExtra(Intent.EXTRA_STREAM, Uri.parse("content://test/file")),
                share(tracked.toString()).putExtra(Intent.EXTRA_HTML_TEXT, "<a>link</a>"),
                share(tracked.toString()).setPackage("org.telegram.messenger"),
                share(tracked.toString()).setAction(Intent.ACTION_SEND_MULTIPLE),
                share(tracked.toString()).setType("text/html")}) {
            assertSame(intent, LinkRouting.cleanShareIntent(intent));
        }
        assertNoCount();
    }

    @Test public void nativeClassifierFlagsAndAccountDomainGuardFailOpen() {
        Settings.STRIP_LINK_TRACKING.save(true);
        assertSame(tracked, LinkRouting.cleanOpenedUri(tracked, true, new boolean[1]));
        assertSame(tracked, LinkRouting.cleanOpenedUri(tracked, false, new boolean[]{true}));
        assertSame(tracked, LinkRouting.cleanOpenedUri(tracked, false, null));
        assertFalse(LinkRouting.tryOpenExternal(context, tracked, true, new boolean[1], null));
        HostProtection.protectedLink = true;
        assertStock();
        HostProtection.protectedLink = false;
        HostProtection.fail = true;
        assertStock();
        assertNoCount();
    }

    @Test public void switchOffEveryPauseAndSettingsFailureRetainStockObjectsAndLaunchNothing() {
        registerBrowser("org.example.browser", null);
        Settings.OPEN_EXTERNAL_LINKS.save(false);
        Settings.STRIP_LINK_TRACKING.save(false);
        assertStock();
        Settings.OPEN_EXTERNAL_LINKS.save(true);
        Settings.STRIP_LINK_TRACKING.save(true);
        for (HushTelegramPause.Reason reason : HushTelegramPause.Reason.values()) {
            if (reason == HushTelegramPause.Reason.NONE) continue;
            PauseForTests.pause(reason);
            assertStock();
            PauseForTests.resume();
        }
        SettingsContextRule.withoutContext(this::assertStock);
        SettingReadsForTests.breakReads(Settings.OPEN_EXTERNAL_LINKS);
        SettingReadsForTests.breakReads(Settings.STRIP_LINK_TRACKING);
        assertStock();
        assertNoCount();
    }

    @Test public void browsersAreResolvedLocallyAndDomainBoundAppsAreExcluded() {
        registerBrowser("org.example.browser", null);
        registerBrowser("org.example.verifiedapp", "example.com");
        assertTrue(LinkRouting.tryOpenExternal(context, tracked, false, new boolean[1], "org.example.browser"));
        Intent launched = shadowOf(RuntimeEnvironment.getApplication()).getNextStartedActivity();
        assertEquals(Intent.ACTION_VIEW, launched.getAction());
        assertEquals("org.example.browser", launched.getPackage());
        assertEquals(tracked, launched.getData());
        assertTrue((launched.getFlags() & Intent.FLAG_ACTIVITY_NEW_TASK) != 0);
        assertFalse(LinkRouting.tryOpenExternal(context, tracked, false, new boolean[1], "org.example.verifiedapp"));
        assertFalse(LinkRouting.tryOpenExternal(context, tracked, false, new boolean[1], "missing.browser"));
        assertEquals(null, shadowOf(RuntimeEnvironment.getApplication()).getNextStartedActivity());
    }

    @Test public void missingBrowserRetainsStockAndMultipleBrowsersUseOnlyExplicitBrowserIntents() {
        assertFalse(LinkRouting.tryOpenExternal(context, tracked, false, new boolean[1], null));
        registerBrowser("org.example.first", null);
        registerBrowser("org.example.second", null);
        assertTrue(LinkRouting.tryOpenExternal(context, tracked, false, new boolean[1], null));
        Intent chooser = shadowOf(RuntimeEnvironment.getApplication()).getNextStartedActivity();
        assertEquals(Intent.ACTION_CHOOSER, chooser.getAction());
        Intent target = chooser.getParcelableExtra(Intent.EXTRA_INTENT);
        assertTrue(target.getPackage().startsWith("org.example."));
        android.os.Parcelable[] additional = chooser.getParcelableArrayExtra(Intent.EXTRA_INITIAL_INTENTS);
        assertEquals(1, additional.length);
        assertTrue(((Intent) additional[0]).getPackage().startsWith("org.example."));
        assertEquals(tracked, target.getData());
    }

    @Test public void runtimeEnabledAliasRemainsEligibleWithDisabledManifestDefault() {
        PackageManager packages = context.getPackageManager();
        ShadowPackageManager manager = shadowOf(packages);
        ComponentName alias = new ComponentName("org.example.aliasbrowser", "org.example.aliasbrowser.BrowserAlias");
        ActivityInfo activity = manager.addActivityIfNotPresent(alias);
        activity.enabled = false;
        activity.exported = true;
        activity.targetActivity = "org.example.aliasbrowser.BrowserActivity";
        manager.addOrUpdateActivity(activity);
        IntentFilter filter = new IntentFilter(Intent.ACTION_VIEW);
        filter.addCategory(Intent.CATEGORY_DEFAULT);
        filter.addCategory(Intent.CATEGORY_BROWSABLE);
        filter.addDataScheme("http");
        filter.addDataScheme("https");
        manager.addIntentFilterForActivity(alias, filter);
        packages.setComponentEnabledSetting(alias, PackageManager.COMPONENT_ENABLED_STATE_ENABLED, PackageManager.DONT_KILL_APP);
        Intent probe = new Intent(Intent.ACTION_VIEW, Uri.parse("https://")).addCategory(Intent.CATEGORY_BROWSABLE);
        java.util.List<ResolveInfo> resolved = packages.queryIntentActivities(probe,
                PackageManager.MATCH_DEFAULT_ONLY | PackageManager.GET_RESOLVED_FILTER);
        assertEquals(1, resolved.size());
        assertFalse("The resolver retains the manifest default", resolved.get(0).activityInfo.enabled);
        assertTrue(LinkRouting.tryOpenExternal(context, tracked, false, new boolean[1], alias.getPackageName()));
        assertEquals(alias.getPackageName(), shadowOf(RuntimeEnvironment.getApplication()).getNextStartedActivity().getPackage());
        for (int state : new int[]{PackageManager.COMPONENT_ENABLED_STATE_DEFAULT,
                PackageManager.COMPONENT_ENABLED_STATE_DISABLED, PackageManager.COMPONENT_ENABLED_STATE_DISABLED_USER,
                PackageManager.COMPONENT_ENABLED_STATE_DISABLED_UNTIL_USED}) {
            packages.setComponentEnabledSetting(alias, state, PackageManager.DONT_KILL_APP);
            assertTrue(packages.queryIntentActivities(probe, PackageManager.MATCH_DEFAULT_ONLY).isEmpty());
            assertFalse(LinkRouting.tryOpenExternal(context, tracked, false, new boolean[1], alias.getPackageName()));
            assertEquals(null, shadowOf(RuntimeEnvironment.getApplication()).getNextStartedActivity());
        }
    }

    @Test public void chooserExcludesPrivateAndOwnComponentsAndKeepsUniqueResolverOrder() {
        registerBrowser(context.getPackageName(), null);
        registerBrowser("android", null);
        registerBrowser("org.example.private", null).activityInfo.exported = false;
        registerBrowser("org.example.first", null);
        registerBrowser("org.example.first", null);
        registerBrowser("org.example.second", null);
        for (String excluded : new String[]{context.getPackageName(), "android", "org.example.private"}) {
            assertFalse(LinkRouting.tryOpenExternal(context, tracked, false, new boolean[1], excluded));
            assertEquals(null, shadowOf(RuntimeEnvironment.getApplication()).getNextStartedActivity());
        }
        assertTrue(LinkRouting.tryOpenExternal(context, tracked, false, new boolean[1], null));
        Intent chooser = shadowOf(RuntimeEnvironment.getApplication()).getNextStartedActivity();
        assertEquals(Intent.ACTION_CHOOSER, chooser.getAction());
        Intent target = chooser.getParcelableExtra(Intent.EXTRA_INTENT);
        assertEquals("org.example.first", target.getPackage());
        android.os.Parcelable[] additional = chooser.getParcelableArrayExtra(Intent.EXTRA_INITIAL_INTENTS);
        assertEquals(1, additional.length);
        assertEquals("org.example.second", ((Intent) additional[0]).getPackage());
        // A chooser result isn't required, and cancelling it doesn't trigger another launch.
        assertEquals(null, shadowOf(RuntimeEnvironment.getApplication()).getNextStartedActivity());
    }

    private ResolveInfo registerBrowser(String packageName, String authority) {
        ResolveInfo info = new ResolveInfo();
        info.activityInfo = new ActivityInfo();
        info.activityInfo.packageName = packageName;
        info.activityInfo.name = packageName + ".BrowserActivity";
        info.activityInfo.enabled = true;
        info.activityInfo.exported = true;
        info.filter = new IntentFilter(Intent.ACTION_VIEW);
        info.filter.addCategory(Intent.CATEGORY_DEFAULT);
        info.filter.addCategory(Intent.CATEGORY_BROWSABLE);
        info.filter.addDataScheme("http");
        info.filter.addDataScheme("https");
        if (authority != null) info.filter.addDataAuthority(authority, null);
        ShadowPackageManager manager = shadowOf(context.getPackageManager());
        for (String scheme : new String[]{"http", "https"}) manager.addResolveInfoForIntent(
                new Intent(Intent.ACTION_VIEW, Uri.parse(scheme + "://")).addCategory(Intent.CATEGORY_BROWSABLE), info);
        return info;
    }

    private void assertStock() {
        assertSame(tracked, LinkRouting.cleanOpenedUri(tracked, false, new boolean[1]));
        Intent intent = share(tracked.toString());
        assertSame(intent, LinkRouting.cleanShareIntent(intent));
        assertFalse(LinkRouting.tryOpenExternal(context, tracked, false, new boolean[1], null));
    }

    private void assertNoCount() { assertFalse(HookStatus.report().toString(), HookStatus.report().toString().contains("Counted:")); }
    private static Intent share(String text) { return new Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT, text); }
    private static Intent shareUri(Uri uri) { return share(uri.toString()); }

    @Implements(value = LinkRouting.class, isInAndroidSdk = false)
    public static class HostProtection {
        static boolean protectedLink;
        static boolean fail;
        @Implementation protected static boolean protectedByTelegram(Uri uri) {
            if (fail) throw new IllegalStateException("unavailable account-domain policy");
            return protectedLink;
        }
    }
}
