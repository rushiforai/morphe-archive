/*
 * Copyright (C) 2026 piko <https://github.com/crimera/piko>
 *
 * See the included NOTICE file for GPLv3 §7(b) terms that apply to this code.
 */

package app.morphe.extension.newx.misc;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import app.morphe.extension.crimera.settings.SettingsRegistry;
import app.morphe.extension.shared.settings.BooleanSetting;

public final class CustomDeepLinkRouterTest {
    @Before
    public void clearSettingsBefore() throws ReflectiveOperationException {
        settings().remove(CustomDeepLinkRouter.HANDLE_CUSTOM_DOMAINS_SETTING);
    }

    @After
    public void clearSettingsAfter() throws ReflectiveOperationException {
        settings().remove(CustomDeepLinkRouter.HANDLE_CUSTOM_DOMAINS_SETTING);
    }

    @Test
    public void rewritesAllSupportedCustomDomainsToXCom() {
        String[] hosts = {
                "fxtwitter.com",
                "vxtwitter.com",
                "fixupx.com",
                "fixvx.com",
                "twittpr.com",
                "xcancel.com",
                "girlcockx.com",
                "cunnyx.com",
                "stupidpenisx.com",
        };
        for (String host : hosts) {
            assertTrue("Expected custom host: " + host, CustomDeepLinkRouter.isCustomHost(host));
            assertEquals(
                    "https://x.com/jack/status/20",
                    CustomDeepLinkRouter.rewriteUrl("https://" + host + "/jack/status/20")
            );
        }
    }

    @Test
    public void rewritesSubdomainsCaseInsensitivelyAndPreservesSchemePathQueryAndFragment() {
        assertEquals(
                "https://x.com/user/status/123456789/photo/1?s=20&q=hello%20world&raw=a|b#reply-1",
                CustomDeepLinkRouter.rewriteUrl(
                        "https://d.FXTWITTER.COM/user/status/123456789/photo/1?s=20&q=hello%20world&raw=a|b#reply-1"
                )
        );
        assertEquals(
                "http://x.com/elonmusk?tab=replies#top",
                CustomDeepLinkRouter.rewriteUrl("http://www.vxtwitter.com/elonmusk?tab=replies#top")
        );
        assertEquals(
                "https://x.com/user/status/99",
                CustomDeepLinkRouter.rewriteUrl("https://g.fixupx.com:443/user/status/99")
        );
    }

    @Test
    public void leavesNonMatchingHostsAndNonHttpSchemesUnchanged() {
        String[] unchanged = {
                "https://x.com/jack/status/20?s=20#m",
                "https://twitter.com/jack/status/20",
                "https://example.com/user/status/20",
                "https://notfxtwitter.com/user/status/20",
                "https://fxtwitter.com.evil.org/user/status/20",
                "x://status/20",
                "mailto:user@fxtwitter.com",
                "https://[::1]/status/20",
                "",
        };
        for (String url : unchanged) {
            assertEquals(url, CustomDeepLinkRouter.rewriteUrl(url));
        }
        assertNull(CustomDeepLinkRouter.rewriteUrl(null));
        assertFalse(CustomDeepLinkRouter.isCustomHost(null));
        assertFalse(CustomDeepLinkRouter.isCustomHost(""));
        assertFalse(CustomDeepLinkRouter.isCustomHost("notvxtwitter.com"));
        assertFalse(CustomDeepLinkRouter.isCustomHost("x.com"));
    }

    @Test
    public void respectsHandleCustomDomainsSettingToggle() throws ReflectiveOperationException {
        String input = "https://fxtwitter.com/jack/status/20?ref=share#top";

        // Default is enabled (true).
        assertEquals("https://x.com/jack/status/20?ref=share#top", CustomDeepLinkRouter.rewriteUrlIfEnabled(input));

        BooleanSetting toggle = new BooleanSetting(CustomDeepLinkRouter.HANDLE_CUSTOM_DOMAINS_SETTING, true, false);
        settings().put(CustomDeepLinkRouter.HANDLE_CUSTOM_DOMAINS_SETTING, toggle);
        toggle.save(false);

        assertEquals(input, CustomDeepLinkRouter.rewriteUrlIfEnabled(input));

        toggle.save(true);
        assertEquals("https://x.com/jack/status/20?ref=share#top", CustomDeepLinkRouter.rewriteUrlIfEnabled(input));
    }

    @SuppressWarnings("unchecked")
    private static Map<String, Object> settings() throws ReflectiveOperationException {
        Field field = SettingsRegistry.class.getDeclaredField("SETTINGS");
        field.setAccessible(true);
        return (Map<String, Object>) field.get(null);
    }
}
