/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.hushtelegram.extension.telegram.misc;

import static org.junit.Assert.assertEquals;

import app.hushtelegram.extension.shared.SettingsContextRule;
import app.hushtelegram.extension.shared.settings.HushTelegramPause;
import app.hushtelegram.extension.shared.settings.PauseForTests;
import app.hushtelegram.extension.telegram.settings.PatchFamily;
import app.hushtelegram.extension.telegram.settings.PatchFamilyForTests;
import app.hushtelegram.extension.telegram.settings.Settings;
import java.io.IOException;
import java.net.InetAddress;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

/** IPv4 or IPv6 first: what each choice makes of Telegram's own pick, by the addresses the phone has. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 30)
public class IpFirstTest {
    @Rule public final SettingsContextRule settingsContext = new SettingsContextRule();

    /** Telegram's third pick, either kind at random, which it makes where IPv4 only works through a translator. */
    private static final byte RANDOM = 2;

    private static final String HOME = "192.168.1.20";
    private static final String TRANSLATED = "192.0.0.4";
    private static final String SIX = "2001:db8::20";

    @Before public void set() {
        PatchFamilyForTests.inBuild(PatchFamily.FREE_PROXIES);
    }

    @After public void restore() {
        IpFirst.network = IpFirst.PHONE;
        Settings.IP_FIRST.resetToDefault();
        PauseForTests.resume();
        PatchFamilyForTests.reset();
    }

    private static void has(String... addresses) {
        List<InetAddress> found = new ArrayList<>();
        try {
            for (String address : addresses) found.add(InetAddress.getByName(address));
        } catch (IOException notAnAddress) {
            throw new AssertionError(notAnAddress);
        }
        IpFirst.network = () -> found;
    }

    private static List<Byte> answers() {
        return Arrays.asList(IpFirst.strategy(IpFirst.USE_IPV4), IpFirst.strategy(IpFirst.USE_IPV6), IpFirst.strategy(RANDOM));
    }

    private static final List<Byte> STOCK = Arrays.asList(IpFirst.USE_IPV4, IpFirst.USE_IPV6, RANDOM);

    @Test public void withNoChoiceTelegramsPickGoesThroughAndNothingIsRead() {
        IpFirst.network = () -> {
            throw new AssertionError("the addresses were read with no choice made");
        };
        assertEquals("", Settings.IP_FIRST.get());
        assertEquals(STOCK, answers());
    }

    @Test public void aChoiceAnswersWhereTheNetworkHasThatKind() {
        has(HOME, SIX);
        Settings.IP_FIRST.save(IpFirst.IPV6);
        assertEquals(Arrays.asList(IpFirst.USE_IPV6, IpFirst.USE_IPV6, IpFirst.USE_IPV6), answers());
        Settings.IP_FIRST.save(IpFirst.IPV4);
        assertEquals(Arrays.asList(IpFirst.USE_IPV4, IpFirst.USE_IPV4, IpFirst.USE_IPV4), answers());
        // A phone network with IPv6 only hands apps an IPv4 of its own that works through a translator.
        has(TRANSLATED, SIX);
        assertEquals(Arrays.asList(IpFirst.USE_IPV4, IpFirst.USE_IPV4, IpFirst.USE_IPV4), answers());
    }

    @Test public void aNetworkWithoutThatKindKeepsTelegramsPick() {
        Settings.IP_FIRST.save(IpFirst.IPV6);
        // Every phone has these two, whatever its network: they reach nothing outside.
        has(HOME, "fe80::1", "::1");
        assertEquals(STOCK, answers());
        Settings.IP_FIRST.save(IpFirst.IPV4);
        has(SIX, "127.0.0.1", "169.254.7.7");
        assertEquals(STOCK, answers());
        has();
        assertEquals(STOCK, answers());
    }

    @Test public void pausedWithoutItsPatchOrWithNoAnswerTelegramsPickGoesThrough() {
        has(HOME, SIX);
        Settings.IP_FIRST.save(IpFirst.IPV6);
        PauseForTests.pause(HushTelegramPause.Reason.SWITCH);
        assertEquals("paused", STOCK, answers());
        PauseForTests.resume();
        PatchFamilyForTests.inBuild();
        assertEquals("a build without the patch", STOCK, answers());
        PatchFamilyForTests.inBuild(PatchFamily.FREE_PROXIES);
        IpFirst.network = () -> {
            throw new IOException("no list");
        };
        assertEquals("the phone wouldn't say", STOCK, answers());
        IpFirst.network = IpFirst.PHONE;
        Settings.IP_FIRST.save("ipv5");
        assertEquals("a value no row saves", STOCK, answers());
    }

    /** Telegram's account slots: the first and the third are signed in. */
    public static final class Slots {
        public static final int MAX_ACCOUNT_COUNT = 4;
        private final int index;

        private Slots(int index) {
            this.index = index;
        }

        public static Slots getInstance(int index) {
            return new Slots(index);
        }

        public boolean isClientActivated() {
            return index % 2 == 0;
        }

        public Object getCurrentUser() {
            return null;
        }
    }

    /** An account's connections, which count Telegram's own checks of the network. */
    public static final class Connections {
        int checks;

        public void checkConnection() {
            checks++;
        }
    }

    @Test public void aNewChoiceHasEverySignedInAccountPickAgainOnce() throws Exception {
        List<Connections> all = Arrays.asList(new Connections(), new Connections(), new Connections(), new Connections());
        IpFirst.pickAgain(Slots.class, all::get);
        List<Integer> checks = new ArrayList<>();
        for (Connections each : all) checks.add(each.checks);
        assertEquals(Arrays.asList(1, 0, 1, 0), checks);
        IpFirst.pickAgain(Slots.class, index -> null);
    }

    @Test public void onlyTheThreeChoicesAreSaved() {
        assertEquals(Arrays.asList("", "ipv4", "ipv6"), IpFirst.CHOICES);
    }
}
