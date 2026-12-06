/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.hushtelegram.extension.telegram.misc;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import java.util.Arrays;

import app.hushtelegram.extension.shared.SettingsContextRule;
import app.hushtelegram.extension.shared.diagnostics.HookStatus;
import app.hushtelegram.extension.shared.settings.HushTelegramPause;
import app.hushtelegram.extension.shared.settings.PauseForTests;
import app.hushtelegram.extension.shared.settings.SettingReadsForTests;
import app.hushtelegram.extension.telegram.settings.Settings;

/** Open links without asking (#154): Telegram's Open this link? question, skipped for plain web addresses. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 30)
public class LinkConfirmTest {
    @Rule public final SettingsContextRule settingsContext = new SettingsContextRule();

    private static final String MASKED = "https://example.com/docs?page=2";

    @Before public void setUp() {
        Settings.SKIP_LINK_CONFIRM.resetToDefault();
        HookStatus.clear();
    }

    @After public void tearDown() {
        PauseForTests.resume();
        SettingReadsForTests.mend(Settings.SKIP_LINK_CONFIRM);
        Settings.SKIP_LINK_CONFIRM.resetToDefault();
        HookStatus.clear();
    }

    @Test public void offByDefaultTelegramAsksWhereItMeansTo() {
        assertFalse(Settings.SKIP_LINK_CONFIRM.get());
        assertTrue(LinkConfirm.ask(MASKED, 1, 1, 1));
        assertFalse("a link Telegram opens straight away still does", LinkConfirm.ask(MASKED, 0, 1, 0));
        assertFalse(HookStatus.report().toString(), HookStatus.report().toString().contains("Counted:"));
    }

    @Test public void onAPlainWebAddressOpensOnTheFirstTap() {
        Settings.SKIP_LINK_CONFIRM.save(true);
        for (String url : Arrays.asList(MASKED, "http://bit.ly/3xYz", "HTTPS://Example.COM", " https://t.co/abc ",
                "https://sub.example.co.uk:8443/a/b#top", "https://192.168.1.10/admin")) {
            assertFalse(url, LinkConfirm.ask(url, 1, 1, 1));
        }
        assertFalse("nothing to skip when Telegram wasn't asking", LinkConfirm.ask(MASKED, 0, 0, 0));
        assertTrue(HookStatus.report().toString(), HookStatus.report().toString().contains("link opened without asking 6"));
    }

    @Test public void anAddressThatCouldPassForAnotherSiteStillAsks() {
        Settings.SKIP_LINK_CONFIRM.save(true);
        for (String url : Arrays.asList(
                "https://ex" + (char) 0x0430 + "mple.com/login",  // a Cyrillic a in a Latin name
                "https://" + (char) 0x0430 + (char) 0x0440 + (char) 0x0440 + (char) 0x04cf + (char) 0x0435 + ".com",  // all lookalike letters
                "https://xn--80ak6aa92e.com/",       // the same written in punycode
                "https://www.XN--80ak6aa92e.com/",
                "https://paypal.com@evil.example/",  // a user name dressed as the site
                "https://user:pass@example.com/",
                "mailto:someone@example.com",
                "tg://resolve?domain=example",
                "intent://scan/#Intent;scheme=zxing;end",
                "javascript:alert(1)",
                "example.com/no-scheme",
                "https://",
                "",
                null)) {
            assertTrue(String.valueOf(url), LinkConfirm.ask(url, 1, 1, 1));
        }
        assertFalse(HookStatus.report().toString(), HookStatus.report().toString().contains("Counted:"));
    }

    @Test public void pauseMissingContextAndBrokenReadsKeepTheQuestion() {
        Settings.SKIP_LINK_CONFIRM.save(true);
        for (HushTelegramPause.Reason reason : HushTelegramPause.Reason.values()) {
            if (reason == HushTelegramPause.Reason.NONE) continue;
            PauseForTests.pause(reason);
            assertTrue(reason.name(), LinkConfirm.ask(MASKED, 1, 1, 1));
            PauseForTests.resume();
        }
        SettingsContextRule.withoutContext(() -> assertTrue(LinkConfirm.ask(MASKED, 1, 1, 1)));
        SettingReadsForTests.breakReads(Settings.SKIP_LINK_CONFIRM);
        assertTrue(LinkConfirm.ask(MASKED, 1, 1, 1));
        String report = HookStatus.report().toString();
        assertTrue(report, report.contains("link question switch"));
        assertFalse(report, report.contains("Counted:"));
        assertEquals(false, LinkConfirm.ask(MASKED, 1, 1, 0));
    }
}
