/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.hushtelegram.extension.telegram.misc;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;
import static org.robolectric.Shadows.shadowOf;

import android.content.Context;
import android.content.ServiceConnection;
import android.os.Binder;
import android.os.IBinder;
import android.os.Parcel;
import android.os.RemoteException;

import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.shadows.ShadowApplication;
import org.robolectric.shadows.ShadowBinder;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.function.BooleanSupplier;
import java.util.function.UnaryOperator;

import app.hushtelegram.extension.shared.Utils;
import app.hushtelegram.extension.shared.SettingsContextRule;

/** The Translator app as the translation service: what reaches it, whose answer counts, and what each failure says. */
@RunWith(RobolectricTestRunner.class)
public class InstalledTranslatorTest {
    @Rule public final SettingsContextRule context = new SettingsContextRule();

    private static final BooleanSupplier YES = () -> true;
    private final FakeApp fake = new FakeApp();
    private Context app;
    private ShadowApplication shadow;

    /** The app's side of the connection, answering on the spot unless told otherwise. */
    private static final class FakeApp extends Binder {
        UnaryOperator<String> translate = html -> html;
        String describes = InstalledTranslator.DESCRIPTOR;
        String html, from, to;
        int calls, error = -1;
        boolean old, silent;
        Runnable whenAsked = () -> {}, whenCalled = () -> {};
        IBinder callback;
        DeathRecipient watcher;

        @Override public String getInterfaceDescriptor() {
            whenAsked.run();
            return describes;
        }

        @Override public void linkToDeath(DeathRecipient recipient, int flags) { watcher = recipient; }

        @Override protected boolean onTransact(int code, Parcel data, Parcel reply, int flags) throws RemoteException {
            if (old || code != IBinder.FIRST_CALL_TRANSACTION + 1) return false;
            data.enforceInterface("dev.davidv.translator.ITranslationService");
            html = data.readString();
            from = data.readString();
            to = data.readString();
            callback = data.readStrongBinder();
            calls++;
            reply.writeNoException();
            whenCalled.run();
            if (!silent) answer();
            return true;
        }

        void answer() throws RemoteException {
            Parcel data = Parcel.obtain();
            data.writeInterfaceToken("dev.davidv.translator.ITranslationCallback");
            if (error < 0) {
                data.writeString(translate.apply(html));
            } else {
                data.writeInt(1);
                data.writeInt(32);
                data.writeByte((byte) error);
                data.writeString("de");
                data.writeString("secret words from the message");
            }
            callback.transact(IBinder.FIRST_CALL_TRANSACTION + (error < 0 ? 0 : 1), data, null, IBinder.FLAG_ONEWAY);
            data.recycle();
        }
    }

    @Before public void installed() throws Exception {
        app = RuntimeEnvironment.getApplication();
        shadow = shadowOf(RuntimeEnvironment.getApplication());
        shadow.setBindServiceCallsOnServiceConnectedDirectly(true);
        InstalledTranslatorForTests.install();
        InstalledTranslatorForTests.answers(fake);
        ShadowBinder.setCallingUid(InstalledTranslatorForTests.UID);
        InstalledTranslator.limitMs = 5_000;
    }

    @After public void forget() {
        InstalledTranslatorForTests.forget();
        InstalledTranslator.limitMs = 45_000;
        ShadowBinder.reset();
        OutsideTranslate.resetForTests();
        Utils.getContext().getSharedPreferences("hushtelegram_outside_translate", 0).edit().clear().commit();
    }

    private String translated(String text) throws Exception {
        return InstalledTranslator.fetch(app, "de", text, YES).text;
    }

    private InstalledTranslator.Why refused(String target, String text) {
        InstalledTranslator.Failed failed = assertThrows(InstalledTranslator.Failed.class,
                () -> InstalledTranslator.fetch(app, target, text, YES));
        assertFalse("the app's own words stay out", failed.getMessage().contains("secret"));
        return failed.why;
    }

    @Test public void eachLineGoesAsAParagraphAndComesBackWithItsTags() throws Exception {
        fake.translate = html -> html.replace("Hello", "Hallo").replace("big", "großes").replace("world", "Welt &quot;&#8364;&quot;");
        assertEquals("Hallo <b0>großes\n\n  Welt \"\u20ac\"</b0> & <x1/>!\n\ud83d\udc4d 12:30\n<x2/>",
                translated("Hello <b0>big\n\n  world</b0> & <x1/>!\n\ud83d\udc4d 12:30\n<x2/>"));
        assertEquals("<p>Hello <span id=\"b0\">big</span></p>"
                + "<p><span id=\"b0\">world</span> &amp; <span translate=\"no\" id=\"x1\">x</span>!</p>", fake.html);
        assertEquals("the app works the language out", "", fake.from);
        assertEquals("de", fake.to);
        assertEquals(1, shadow.getUnboundServiceConnections().size());
        assertTrue(shadow.getBoundServiceConnections().isEmpty());
    }

    @Test public void tagsInsideOneAnotherSurviveALineBreak() throws Exception {
        String text = "<q0>one <b1>two\nthree <i2>four</i2>\nfive</b1> six</q0> seven";
        assertEquals(text, translated(text));
        assertEquals("<p><span id=\"q0\">one <span id=\"b1\">two</span></span></p>"
                + "<p><span id=\"q0\"><span id=\"b1\">three <span id=\"i2\">four</span></span></span></p>"
                + "<p><span id=\"q0\"><span id=\"b1\">five</span> six</span> seven</p>", fake.html);
    }

    @Test public void whatSomebodyTypedLikeATagGoesAsWords() throws Exception {
        for (String text : new String[] {"a <b0> b", "a < b && c > d &amp; e", "</i3> x", "<b1>a</b2>"}) {
            assertEquals(text, translated(text));
            assertFalse(fake.html, fake.html.contains("<span"));
        }
    }

    @Test public void aLineWithNothingToTranslateNeverLeaves() throws Exception {
        GoogleTranslate.Result same = InstalledTranslator.fetch(app, "de", "\ud83d\udc4d\n12:30 <x0/>", YES);
        assertEquals("\ud83d\udc4d\n12:30 <x0/>", same.text);
        assertTrue(same.sameLanguageAs("de"));
        assertEquals(0, fake.calls);
    }

    @Test public void anAnswerThatIsNotTheSameParagraphsIsNoTranslation() {
        for (String answer : new String[] {"Hallo", "<p>Hallo</p><p>Welt</p>", "", "<p>Hallo", "<p>Hallo<script>x</script></p>", "<p>Hallo</span></p>",
                "<p>Hallo <span>Welt</span></p>"}) {
            fake.translate = html -> answer;
            assertEquals(answer, InstalledTranslator.Why.NO_ANSWER, refused("de", "Hello"));
        }
    }

    @Test public void onlyTheDevelopersAppIsConnectedTo() {
        InstalledTranslatorForTests.install(InstalledTranslatorForTests.SOMEBODY);
        assertEquals(InstalledTranslator.Why.UNKNOWN, refused("de", "Hello"));
        shadowOf(app.getPackageManager()).removePackage(InstalledTranslator.PACKAGE);
        assertEquals(InstalledTranslator.Why.MISSING, refused("de", "Hello"));
        assertTrue("it was never connected to", shadow.getUnboundServiceConnections().isEmpty());
        assertEquals(0, fake.calls);
    }

    @Test public void anAppReplacedAfterItWasConnectedToGetsNothing() {
        fake.whenAsked = () -> InstalledTranslatorForTests.install(InstalledTranslatorForTests.SOMEBODY);
        assertEquals(InstalledTranslator.Why.UNKNOWN, refused("de", "Hello"));
        assertEquals(0, fake.calls);
    }

    @Test public void anotherInterfaceGetsNothing() {
        fake.describes = "dev.davidv.translator.Something";
        assertEquals(InstalledTranslator.Why.UNKNOWN, refused("de", "Hello"));
        assertEquals(0, fake.calls);
    }

    @Test public void anAnswerFromAnotherAppIsIgnored() {
        InstalledTranslator.limitMs = 300;
        ShadowBinder.setCallingUid(InstalledTranslatorForTests.UID + 1);
        assertEquals(InstalledTranslator.Why.NO_ANSWER, refused("de", "Hello"));
        assertEquals(1, fake.calls);
    }

    @Test public void noAnswerEndsTheWaitAndALateOneIsThrownAway() throws Exception {
        InstalledTranslator.limitMs = 300;
        fake.silent = true;
        assertEquals(InstalledTranslator.Why.NO_ANSWER, refused("de", "Hello"));
        assertTrue(shadow.getBoundServiceConnections().isEmpty());
        fake.answer();
        fake.silent = false;
        fake.translate = html -> html.replace("Good", "Guten").replace("day", "Tag");
        assertEquals("Guten Tag", translated("Good day"));
    }

    @Test public void theAppDyingOrDisconnectingEndsTheWaitAtOnce() throws Exception {
        InstalledTranslator.limitMs = 60_000;
        fake.silent = true;
        fake.whenCalled = () -> fake.watcher.binderDied();
        assertEquals(InstalledTranslator.Why.NO_ANSWER, refused("de", "Hello"));
        fake.whenCalled = () -> {
            for (ServiceConnection connection : shadow.getBoundServiceConnections()) connection.onServiceDisconnected(null);
        };
        assertEquals(InstalledTranslator.Why.NO_ANSWER, refused("de", "Hello"));
        fake.silent = false;
        fake.whenCalled = () -> {};
        assertEquals("the next text connects again", "Hello", translated("Hello"));
    }

    @Test public void aCallTheAppNeverLetsGoOfHoldsTheNextTextBack() throws Exception {
        InstalledTranslator.limitMs = 300;
        CountDownLatch stuck = new CountDownLatch(1), left = new CountDownLatch(1);
        fake.whenCalled = () -> {
            try {
                stuck.await(30, TimeUnit.SECONDS);
            } catch (InterruptedException ended) {
                Thread.currentThread().interrupt();
            }
            left.countDown();
        };
        assertEquals(InstalledTranslator.Why.NO_ANSWER, refused("de", "Hello"));
        assertEquals(InstalledTranslator.Why.NO_ANSWER, refused("de", "Hello again"));
        assertEquals("the second never went", 1, fake.calls);
        stuck.countDown();
        assertTrue(left.await(5, TimeUnit.SECONDS));
        InstalledTranslator.limitMs = 5_000;
        assertEquals("Hello", translated("Hello"));
    }

    @Test public void eachRefusalOfTheAppsSaysWhatToDo() throws Exception {
        fake.error = InstalledTranslator.NOT_DETECTED;
        GoogleTranslate.Result same = InstalledTranslator.fetch(app, "de", "Hmm", YES);
        assertEquals("Hmm", same.text);
        assertTrue("it stays as it is", same.sameLanguageAs("de"));
        fake.error = InstalledTranslator.NOT_DOWNLOADED;
        assertEquals("Get both languages in the Translator app first", refused("de", "Hello").said());
        fake.error = 2;
        assertEquals("The Translator app didn't answer. Try again.", refused("de", "Hello").said());
        fake.old = true;
        assertEquals("Update the Translator app to 0.8.8 or newer", refused("de", "Hello").said());
        assertEquals("That's too much text. Shorten it and try again.",
                refused("de", new String(new char[InstalledTranslator.MAX_SENT]).replace('\0', 'a')).said());
    }

    /** The app turns a code it doesn't know into its own default language, so one is never sent. */
    @Test public void aLanguageTheAppLacksIsRefusedHere() throws Exception {
        assertEquals("he", InstalledTranslator.code("iw"));
        assertEquals("zh", InstalledTranslator.code("zh-CN"));
        assertEquals("zh_hant", InstalledTranslator.code("zh-TW"));
        assertEquals("pt", InstalledTranslator.code("pt-PT"));
        assertEquals("fr", InstalledTranslator.code("fr-CA"));
        assertEquals("sr", InstalledTranslator.code("sr"));
        assertNull("another script", InstalledTranslator.code("ms-Arab"));
        assertNull(InstalledTranslator.code("ku"));
        assertEquals("The Translator app doesn't have that language", refused("ku", "Hello").said());
        assertEquals(0, fake.calls);
    }

    @Test public void aTextNobodyWantsAnyMoreNeverLeaves() {
        assertThrows(InstalledTranslator.NotWanted.class, () -> InstalledTranslator.fetch(app, "de", "Hello", () -> false));
        assertEquals(0, fake.calls);
        assertTrue(shadow.getBoundServiceConnections().isEmpty());
    }

    @Test public void pickingTheAppSendsNothingToTheOthersAndKeepsTheKey() throws Exception {
        assertTrue(OutsideTranslate.saveService("https://openrouter.ai/api/v1", "m", "sk-1", "Casual"));
        assertTrue(OutsideTranslate.saveApp());
        OutsideTranslate.resetForTests();
        AiTranslate.Service saved = OutsideTranslate.service();
        assertTrue(saved.app);
        assertFalse(saved.enabled());
        assertEquals("Translator app", saved.name());
        assertEquals("sk-1", saved.key);
        fake.translate = html -> html.replace("Hello", "Hallo");
        assertEquals("Hallo", OutsideTranslate.fetcher.fetch(saved, "de", "Hello").text);
        assertEquals(1, fake.calls);
        // With the app gone there's a reason, and no other service gets the text instead.
        InstalledTranslatorForTests.forget();
        Exception failed = assertThrows(InstalledTranslator.Failed.class, () -> OutsideTranslate.fetcher.fetch(saved, "de", "Hello"));
        assertEquals("The Translator app isn't installed", OutsideTranslate.said(failed));

        assertTrue(OutsideTranslate.saveService(saved.address, saved.model, saved.key));
        OutsideTranslate.resetForTests();
        assertFalse(OutsideTranslate.service().app);
        assertTrue(OutsideTranslate.service().enabled());
        assertEquals("Casual", OutsideTranslate.service().style);
        assertTrue(OutsideTranslate.saveApp());
        assertTrue(OutsideTranslate.saveService(saved.address, saved.model, ""));
        OutsideTranslate.resetForTests();
        assertFalse("Use Google leaves the app too", OutsideTranslate.service().app);
        assertEquals("Google", OutsideTranslate.service().name());
    }
}
