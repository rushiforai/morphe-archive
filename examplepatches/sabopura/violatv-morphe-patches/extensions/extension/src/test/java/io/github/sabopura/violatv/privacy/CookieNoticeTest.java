package io.github.sabopura.violatv.privacy;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.Mockito.CALLS_REAL_METHODS;
import static org.mockito.Mockito.mockStatic;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.mockito.MockedStatic;

import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Guard;
import io.github.sabopura.violatv.core.Switches;

/** C5: the consent model comes back the same but without the notice; nothing is consented to. */
public class CookieNoticeTest {
    /** The consent's options as the bridges see them: underage, law, notice, settings page, dismiss button, skip DMA. */
    static final class Options {
        final Object[] values;

        Options(Object... values) {
            this.values = values;
        }
    }

    /** The consent model: options, vendors, GDPR, DMA. */
    static final class Model {
        final Object[] values;

        Model(Object... values) {
            this.values = values;
        }
    }

    @Before
    @After
    public void reset() {
        Switches.reset();
    }

    private Object consent(Object model) {
        try (MockedStatic<CookieNotice> notice = mockStatic(CookieNotice.class, CALLS_REAL_METHODS)) {
            notice.when(() -> CookieNotice.optionsOf(any())).thenAnswer(call -> {
                if ("broken".equals(call.getArgument(0))) throw new IllegalStateException("a newer Twitch");
                return call.getArgument(0) instanceof Model ? ((Model) call.getArgument(0)).values[0] : null;
            });
            notice.when(() -> CookieNotice.vendors(any())).thenAnswer(call -> ((Model) call.getArgument(0)).values[1]);
            notice.when(() -> CookieNotice.gdpr(any())).thenAnswer(call -> ((Model) call.getArgument(0)).values[2]);
            notice.when(() -> CookieNotice.dma(any())).thenAnswer(call -> ((Model) call.getArgument(0)).values[3]);
            notice.when(() -> CookieNotice.underage(any())).thenAnswer(call -> ((Options) call.getArgument(0)).values[0]);
            notice.when(() -> CookieNotice.law(any())).thenAnswer(call -> ((Options) call.getArgument(0)).values[1]);
            notice.when(() -> CookieNotice.notice(any())).thenAnswer(call -> ((Options) call.getArgument(0)).values[2]);
            notice.when(() -> CookieNotice.settingsPage(any())).thenAnswer(call -> ((Options) call.getArgument(0)).values[3]);
            notice.when(() -> CookieNotice.dismissButton(any())).thenAnswer(call -> ((Options) call.getArgument(0)).values[4]);
            notice.when(() -> CookieNotice.skipDma(any())).thenAnswer(call -> ((Options) call.getArgument(0)).values[5]);
            notice.when(() -> CookieNotice.options(anyBoolean(), any(), anyBoolean(), anyBoolean(), anyBoolean(), anyBoolean()))
                    .thenAnswer(call -> new Options(call.getArguments()));
            notice.when(() -> CookieNotice.model(any(), any(), any(), any())).thenAnswer(call -> new Model(call.getArguments()));
            return CookieNotice.consent(model);
        }
    }

    @Test
    public void theNoticeIsOffAndEverythingElseStays() {
        Model twitchs = new Model(new Options(false, "GDPR", true, true, false, true), "vendors", "gdpr", "dma");
        Model ours = (Model) consent(twitchs);
        Options options = (Options) ours.values[0];
        assertArrayEquals(new Object[] {false, "GDPR", false, true, false, true}, options.values);
        assertArrayEquals(new Object[] {"vendors", "gdpr", "dma"}, java.util.Arrays.copyOfRange(ours.values, 1, 4));
        Model quiet = new Model(new Options(false, "GDPR", false, true, false, true), "v", "g", "d");
        assertSame(quiet, consent(quiet));
        Model none = new Model(null, "v", "g", "d");
        assertSame(none, consent(none));
        assertNull(consent(null));
    }

    @Test
    public void offOrFailingTwitchsModelStays() {
        Model twitchs = new Model(new Options(false, "GDPR", true, true, false, true), "vendors", "gdpr", "dma");
        Switches.set(Features.PRIVACY_COOKIE_NOTICE, false);
        assertSame(twitchs, consent(twitchs));
        Switches.set(Features.PRIVACY_COOKIE_NOTICE, true);
        assertSame("broken", consent("broken"));
        assertTrue(Guard.failed(Features.PRIVACY_COOKIE_NOTICE));
        assertNull(CookieNotice.optionsOf(1));
        assertNull(CookieNotice.vendors(1));
        assertNull(CookieNotice.gdpr(1));
        assertNull(CookieNotice.dma(1));
        assertFalse(CookieNotice.underage(1));
        assertNull(CookieNotice.law(1));
        assertFalse(CookieNotice.notice(1));
        assertFalse(CookieNotice.settingsPage(1));
        assertFalse(CookieNotice.dismissButton(1));
        assertFalse(CookieNotice.skipDma(1));
        assertNull(CookieNotice.options(false, null, false, false, false, false));
        assertNull(CookieNotice.model(null, null, null, null));
    }
}
