package io.github.sabopura.violatv.chat;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.CALLS_REAL_METHODS;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import android.content.Context;
import android.text.Spanned;
import android.view.View;
import android.widget.TextView;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.mockito.MockedStatic;

import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Guard;
import io.github.sabopura.violatv.core.Switches;
import io.github.sabopura.violatv.emotes.Emotes;

/** chat.translate: which messages are translated and how, the line under a message, and what the settings say. */
public class TranslateTest {
    private final View row = mock(View.class);
    private final TextView text = mock(TextView.class);
    private final Context context = mock(Context.class);
    private final List<Runnable> later = new ArrayList<>();
    private final List<String> sent = new ArrayList<>();
    private CharSequence shown = "sora: hola amigos";
    /** What the stand-ins answer: the phone's language, the message's, and each way's answer. */
    private String phone = "ja";
    private String[] told = {"es", "classifier"};
    private Translators.Answer onPhone = new Translators.Answer(Translators.DONE, "やあ、みんな", "es");
    private Translators.Answer online = new Translators.Answer(Translators.DONE, "やあ、みんな（外部）", "es");
    private boolean unreachable;

    @Before
    public void fresh() {
        Switches.reset();
        Switches.set(Features.CHAT_TRANSLATE, true);
        forget();
        Translate.worker = Runnable::run;
        Translate.main = Runnable::run;
        when(row.findViewById(anyInt())).thenReturn(text);
        when(row.getContext()).thenReturn(context);
        when(context.getApplicationContext()).thenReturn(context);
        when(text.getText()).thenAnswer(call -> shown);
        when(text.isAttachedToWindow()).thenReturn(true);
        // The text Twitch's TextView keeps: what was set, a line drawn standing for ViolaTV's (its builder is a stub here).
        org.mockito.Mockito.doAnswer(call -> {
            CharSequence set = call.getArgument(0);
            String base = Translate.base(shown);
            shown = set instanceof String ? set : marked(base + "\n" + Translate.ARROW + "drawn", base.length());
            return null;
        }).when(text).setText(any(CharSequence.class), any(TextView.BufferType.class));
    }

    private static int anyInt() {
        return org.mockito.ArgumentMatchers.anyInt();
    }

    @After
    public void back() {
        Switches.reset();
        forget();
        Translate.worker = Runnable::run;
        Translate.main = Runnable::run;
    }

    private static void forget() {
        Translate.KEPT_RESULTS.clear();
        Translate.JOBS.clear();
        Translate.QUEUED.clear();
        Translate.REVEALED.clear();
        Translate.ONLINE.clear();
        Translate.VIEWS.clear();
        Translate.context = null;
        Translate.room = null;
        Translate.chat = 0;
        Translate.working = 0;
        Translate.restUntil = 0;
        Translate.wasOn = false;
        Translate.watching = false;
        Translators.sdk = 0;
        Translators.clearSharedCache();
    }

    static MessageMenu.Seen seen(String words) {
        return new MessageMenu.Seen("1", "sora", "Sora", words, words, "room-1", 0);
    }

    /** Runs [action] with the ways of Translators standing in as this test says. */
    private void with(Runnable action) {
        try (MockedStatic<Translators> translators = mockStatic(Translators.class, CALLS_REAL_METHODS)) {
            translators.when(Translators::phoneLanguage).thenAnswer(call -> phone);
            translators.when(() -> Translators.detect(any(), anyString())).thenAnswer(call -> told);
            translators.when(() -> Translators.onPhone(any(), anyString(), any(), anyString())).thenAnswer(call -> {
                sent.add("phone:" + call.getArgument(1) + ":" + call.getArgument(2));
                return onPhone;
            });
            translators.when(() -> Translators.google(anyString(), anyString())).thenAnswer(call -> {
                sent.add("google:" + call.getArgument(0));
                if (unreachable) throw new IOException("offline");
                return online;
            });
            translators.when(() -> Translators.myMemory(anyString(), any(), anyString())).thenAnswer(call -> {
                sent.add("mymemory:" + call.getArgument(0));
                if (unreachable) throw new IOException("offline");
                return online;
            });
            translators.when(() -> Translators.deepL(anyString(), anyString(), any())).thenAnswer(call -> {
                sent.add("deepl:" + call.getArgument(2));
                return online;
            });
            action.run();
        }
    }

    /** The message text with a line of ViolaTV's from [at] on. */
    private static Spanned marked(String text, int at) {
        Spanned spanned = mock(Spanned.class);
        when(spanned.length()).thenReturn(text.length());
        when(spanned.toString()).thenReturn(text);
        when(spanned.subSequence(org.mockito.ArgumentMatchers.anyInt(), org.mockito.ArgumentMatchers.anyInt()))
                .thenAnswer(call -> text.substring((int) call.getArgument(0), (int) call.getArgument(1)));
        Translate.Mark[] marks = at < 0 ? new Translate.Mark[0] : new Translate.Mark[] {new Translate.Mark(null, null)};
        when(spanned.getSpans(0, text.length(), Translate.Mark.class)).thenReturn(marks);
        if (at >= 0) when(spanned.getSpanStart(marks[0])).thenReturn(at);
        return spanned;
    }

    @Test
    public void aMessageInAnotherLanguageIsTranslatedWithGoogleByDefaultAndOnThePhoneWhenPicked() {
        with(() -> Translate.bound(row, seen("hola amigos")));
        assertEquals(List.of("google:hola amigos"), sent);
        verify(text).setText(any(CharSequence.class), eq(TextView.BufferType.SPANNABLE));
        assertEquals("↳ やあ、みんな（外部）", Translate.KEPT_RESULTS.get("hola amigos").line(false));
        assertEquals(context, Translate.context);
        // Bound again, the same text is not sent again.
        with(() -> Translate.bound(row, seen("hola amigos")));
        assertEquals(1, sent.size());
        // With "device" picked, the phone translates locally without sending online.
        Switches.choose(Features.CHOICE_CHAT_TRANSLATE_SERVICE, "device");
        with(() -> Translate.bound(row, seen("buenos dias")));
        assertEquals(List.of("google:hola amigos", "phone:buenos dias:es"), sent);
        assertEquals("↳ やあ、みんな", Translate.KEPT_RESULTS.get("buenos dias").line(false));
    }

    @Test
    public void unaskedOnlyMessagesNotInTheReadersLanguageWithLettersEnoughGo() {
        told = new String[] {"ja", "script"};
        with(() -> Translate.bound(row, seen("こんにちは")));
        assertTrue(sent.isEmpty());
        assertNull(Translate.KEPT_RESULTS.get("こんにちは").line(false));
        with(() -> Translate.bound(row, seen("gg")));
        assertFalse(Translate.KEPT_RESULTS.containsKey("gg"));
        Switches.tick(Features.CHECK_CHAT_TRANSLATE_AUTO, false);
        told = new String[] {"es", "classifier"};
        with(() -> Translate.bound(row, seen("hola amigos")));
        assertTrue(sent.isEmpty());
    }

    @Test
    public void aMessageWhoseLanguageIsUnknownGoesUnaskedOnlyInLettersTheReaderDoesNotWrite() {
        Switches.choose(Features.CHOICE_CHAT_TRANSLATE_SERVICE, "device");
        told = null;
        with(() -> Translate.bound(row, seen("hola amigos")));
        assertEquals(List.of("phone:hola amigos:null"), sent);
        phone = "en";
        with(() -> Translate.bound(row, seen("bonjour tout le monde")));
        assertEquals(1, sent.size());
        assertNull(Translate.KEPT_RESULTS.get("bonjour tout le monde").from);
        // Asked, it goes whatever its letters.
        with(() -> Translate.ask("bonjour tout le monde", true));
        assertEquals(2, sent.size());
    }

    @Test
    public void theViewerAsksFromTheMenuAndSeesWhatCameOfIt() {
        Switches.tick(Features.CHECK_CHAT_TRANSLATE_AUTO, false);
        MessageMenu.Seen message = seen("hola amigos");
        with(() -> {
            Translate.bound(row, message);
            List<MessageMenu.Row> rows = Translate.rows(message);
            assertEquals(1, rows.size());
            assertEquals(Translate.japanese() ? "訳す" : "Translate", rows.get(0).text);
            rows.get(0).tap.run();
        });
        assertEquals(1, sent.size());
        assertTrue(Translate.KEPT_RESULTS.get("hola amigos").asked);
        assertTrue(Translate.rows(seen("")).isEmpty());
        Switches.set(Features.CHAT_TRANSLATE, false);
        assertTrue(Translate.rows(message).isEmpty());
    }

    @Test
    public void askingForAMessageInTheReadersLanguageSaysSoWithoutTranslatingAgain() {
        told = new String[] {"ja", "classifier"};
        with(() -> {
            Translate.ask("こんにちは", false);
            Translate.ask("こんにちは", true);
        });
        assertTrue(sent.isEmpty());
        assertEquals("↳ (Already in your language)", Translate.KEPT_RESULTS.get("こんにちは").line(false));
        assertEquals("↳ （自分の言語の発言です）", Translate.KEPT_RESULTS.get("こんにちは").line(true));
        with(() -> Translate.ask("こんにちは", true));
        assertTrue(sent.isEmpty());
    }

    @Test
    public void whatCameOfATranslationReadsInBothLanguages() {
        for (int state : new int[] {Translators.OUT, Translators.BAD_KEY, Translators.FAILED}) {
            Translate.Result result = new Translate.Result(state, null, "es", true);
            assertTrue(result.line(false).startsWith("↳ ("));
            assertTrue(result.line(true).startsWith("↳ （"));
            assertNull(new Translate.Result(state, null, "es", false).line(false));
        }
        assertEquals("↳ (Couldn't tell the language)", new Translate.Result(Translators.UNAVAILABLE, null, null, true).line(false));
        assertEquals("↳ （言語が分かりませんでした）", new Translate.Result(Translators.UNAVAILABLE, null, null, true).line(true));
        assertTrue(new Translate.Result(Translators.UNAVAILABLE, null, "es", true).line(false).contains("online service"));
        assertTrue(new Translate.Result(Translators.UNAVAILABLE, null, "es", true).line(true).contains("外部"));
    }

    @Test
    public void anOnlineServiceIsUsedWhenChosenAndThePhoneTakesOverWhenItFails() {
        Switches.choose(Features.CHOICE_CHAT_TRANSLATE_SERVICE, "mymemory");
        with(() -> Translate.ask("hola amigos", true));
        assertEquals(List.of("mymemory:hola amigos"), sent);
        assertEquals("↳ やあ、みんな（外部）", Translate.KEPT_RESULTS.get("hola amigos").line(false));
        unreachable = true;
        with(() -> Translate.ask("buenas noches", true));
        assertEquals(List.of("mymemory:hola amigos", "mymemory:buenas noches", "phone:buenas noches:es"), sent);
        assertEquals("↳ やあ、みんな", Translate.KEPT_RESULTS.get("buenas noches").line(false));
    }

    @Test
    public void afterItsLimitTheServiceRestsAndThePhoneTranslates() {
        Switches.choose(Features.CHOICE_CHAT_TRANSLATE_SERVICE, "deepl");
        Switches.list(Features.LIST_CHAT_TRANSLATE_DEEPL_KEY, "key:fx");
        online = new Translators.Answer(Translators.OUT, null, null);
        with(() -> Translate.ask("hola amigos", true));
        assertEquals(List.of("deepl:key:fx", "phone:hola amigos:es"), sent);
        assertTrue(Translate.restUntil > System.currentTimeMillis());
        with(() -> Translate.ask("buenas noches", true));
        assertEquals("phone:buenas noches:es", sent.get(2));
        assertEquals(3, sent.size());
        // When the phone can't either, the service's reason stays.
        Translate.restUntil = 0;
        onPhone = new Translators.Answer(Translators.UNAVAILABLE, null, "es");
        with(() -> Translate.ask("hasta luego", true));
        assertEquals(Translators.OUT, Translate.KEPT_RESULTS.get("hasta luego").state);
    }

    @Test
    public void unaskedOnesGoOnlineAtMostSoOftenAMinute() {
        Switches.choose(Features.CHOICE_CHAT_TRANSLATE_SERVICE, "mymemory");
        long now = System.currentTimeMillis();
        for (int i = 0; i < Translate.ONLINE_PER_MINUTE; i++) assertTrue(Translate.online(now, Translate.ONLINE_PER_MINUTE));
        assertFalse(Translate.online(now, Translate.ONLINE_PER_MINUTE));
        with(() -> Translate.ask("hola amigos", false));
        assertEquals(List.of("phone:hola amigos:es"), sent);
        assertTrue(Translate.online(now + 61_000, Translate.ONLINE_PER_MINUTE));
        // Google auto-translate is not capped by the 30/min MyMemory/DeepL throttle.
        Switches.choose(Features.CHOICE_CHAT_TRANSLATE_SERVICE, "google");
        for (int i = 0; i < Translate.ONLINE_PER_MINUTE; i++) Translate.online(now + 61_000, Translate.ONLINE_PER_MINUTE);
        assertFalse(Translate.online(now + 61_000, Translate.ONLINE_PER_MINUTE));
        with(() -> Translate.ask("buenos dias", false));
        assertEquals("google:buenos dias", sent.get(sent.size() - 1));
        // Unasked failures are not cached in KEPT_RESULTS, so they can succeed once available again.
        online = new Translators.Answer(Translators.OUT, null, null);
        onPhone = new Translators.Answer(Translators.UNAVAILABLE, null, "es");
        with(() -> Translate.ask("buenas tardes", false));
        assertFalse(Translate.KEPT_RESULTS.containsKey("buenas tardes"));
        assertTrue(Translate.restUntil <= System.currentTimeMillis() + Translate.GOOGLE_REST_MS + 1000);
    }

    @Test
    public void theFeaturesOwnThreadRunsItsWork() throws InterruptedException {
        java.util.concurrent.CountDownLatch ran = new java.util.concurrent.CountDownLatch(1);
        Translate.OWN.execute(ran::countDown);
        assertTrue(ran.await(5, java.util.concurrent.TimeUnit.SECONDS));
    }

    private static void sent(android.app.PendingIntent page) {
        try {
            verify(page).send();
        } catch (android.app.PendingIntent.CanceledException impossible) {
            throw new AssertionError(impossible);
        }
    }

    private static void refuse(android.app.PendingIntent page) {
        try {
            org.mockito.Mockito.doThrow(new android.app.PendingIntent.CanceledException()).when(page).send();
        } catch (android.app.PendingIntent.CanceledException impossible) {
            throw new AssertionError(impossible);
        }
    }

    @Test
    public void theDeepLKeyIsTheListsFirstLine() {
        assertNull(Translate.key());
        Switches.list(Features.LIST_CHAT_TRANSLATE_DEEPL_KEY, "abc:fx", "more");
        assertEquals("abc:fx", Translate.key());
    }

    @Test
    public void textsWaitInOrderAndTheOldestUnaskedGoFirstWhenTooManyWait() {
        List<Runnable> queued = new ArrayList<>();
        Translate.worker = queued::add;
        with(() -> {
            for (int i = 0; i < Translate.WAITING + 2; i++) Translate.ask("hola " + i, false);
            Translate.ask("hola 5", false);
            Translate.ask("asked", true);
            Translate.ask("hola 3", true);
        });
        assertEquals(Translate.WORKERS, queued.size());
        assertEquals(Translate.WAITING, Translate.JOBS.size());
        assertEquals("hola 3", Translate.JOBS.peekFirst().words);
        assertFalse(Translate.QUEUED.contains("hola 0"));
        Translate.JOBS.clear();
        for (int i = 0; i < Translate.WAITING + 1; i++) Translate.JOBS.add(new Translate.Job("asked " + i, true, 0));
        Translate.QUEUED.clear();
        with(() -> Translate.ask("one more", true));
        assertEquals(Translate.WAITING, Translate.JOBS.size());
        with(() -> {
            for (Runnable run : queued) run.run();
        });
        assertTrue(Translate.JOBS.isEmpty());
        assertEquals(0, Translate.working);
        with(() -> Translate.ask("", true));
    }

    @Test
    public void unaskedTextsGoInOrderAfterTheAskedOnes() {
        List<Runnable> queued = new ArrayList<>();
        Translate.worker = queued::add;
        with(() -> {
            Translate.ask("hola uno", false);
            Translate.ask("hola dos", false);
            Translate.ask("hola tres", true);
            queued.get(0).run();
        });
        assertEquals(List.of("google:hola tres", "google:hola uno", "google:hola dos"), sent);
    }

    @Test
    public void workFromAnotherChannelOrAfterSwitchingOffIsDropped() {
        List<Runnable> queued = new ArrayList<>();
        Translate.worker = queued::add;
        with(() -> {
            Translate.bound(row, seen("hola amigos"));
            Translate.bound(row, new MessageMenu.Seen("2", "aoi", "Aoi", "bonjour", "bonjour", "room-2", 0));
            assertEquals(1, Translate.JOBS.size());
            Translate.JOBS.addFirst(new Translate.Job("old", false, Translate.chat - 1));
            queued.get(0).run();
        });
        assertFalse(Translate.KEPT_RESULTS.containsKey("old"));
        assertTrue(Translate.KEPT_RESULTS.containsKey("bonjour"));
        assertEquals("room-2", Translate.room);
        Translate.worker = Runnable::run;
        Translators.sdk = 37;
        try (MockedStatic<Translators.Device> device = mockStatic(Translators.Device.class)) {
            Switches.set(Features.CHAT_TRANSLATE, false);
            with(() -> Translate.bound(row, seen("hola amigos")));
            device.verify(Translators.Device::forget);
            device.when(Translators.Device::forget).thenThrow(new IllegalStateException("broken"));
            Switches.set(Features.CHAT_TRANSLATE, true);
            Translate.follow(true, null);
            Translate.follow(false, null);
        } finally {
            Translators.sdk = 0;
        }
        assertTrue(Guard.failed(Features.CHAT_TRANSLATE));
        Switches.reset();
        Translate.wasOn = true;
        Translate.follow(false, null);
        assertFalse(Translate.wasOn);
    }

    @Test
    public void aFailedTranslationStopsOnlyTheFeature() {
        try (MockedStatic<Translators> translators = mockStatic(Translators.class, CALLS_REAL_METHODS)) {
            translators.when(Translators::phoneLanguage).thenThrow(new IllegalStateException("broken"));
            Translate.ask("hola amigos", true);
        }
        assertTrue(Guard.failed(Features.CHAT_TRANSLATE));
        assertFalse(Translate.QUEUED.contains("hola amigos"));
    }

    @Test
    public void theLineGoesUnderTheTextAndComesOffWhenThereIsNoneToShow() {
        Translate.KEPT_RESULTS.put("hola amigos", new Translate.Result(Translators.DONE, "やあ", "es", false));
        MessageMenu.Seen message = seen("hola amigos");
        Translate.draw(text, message);
        verify(text).setText(any(CharSequence.class), eq(TextView.BufferType.SPANNABLE));
        // Already shown, it is not drawn again.
        shown = marked("sora: hola amigos\n↳ やあ", 17);
        org.mockito.Mockito.clearInvocations(text);
        Translate.draw(text, message);
        verify(text, never()).setText(any(CharSequence.class), any(TextView.BufferType.class));
        // Another line takes its place.
        Translate.KEPT_RESULTS.put("hola amigos", new Translate.Result(Translators.DONE, "こんにちは", "es", false));
        Translate.draw(text, message);
        verify(text).setText(any(CharSequence.class), eq(TextView.BufferType.SPANNABLE));
        // Off, it comes off.
        shown = marked("sora: hola amigos\n↳ やあ", 17);
        Switches.set(Features.CHAT_TRANSLATE, false);
        Translate.draw(text, message);
        assertEquals("sora: hola amigos", shown);
        Translate.draw(text, null);
        assertEquals(-1, Translate.markAt(marked("plain", -1)));
        assertEquals("plain", Translate.base("plain"));
        assertEquals("sora: hi", Translate.base(marked("sora: hi\n↳ x", 8)));
    }

    @Test
    public void twitchDrawingTheTextAgainGetsTheLineBackOnlyForTheTextBound() {
        Translate.KEPT_RESULTS.put("hola amigos", new Translate.Result(Translators.DONE, "やあ", "es", false));
        View.OnKeyListener keys = mock(View.OnKeyListener.class);
        Translate.keys(text, keys);
        verify(text).setOnKeyListener(keys);
        verify(text, never()).setText(any(CharSequence.class), any(TextView.BufferType.class));
        View notText = mock(View.class);
        Translate.keys(notText, keys);
        verify(notText).setOnKeyListener(keys);
        // Twitch's own error of the setting goes on to Twitch.
        View broken = mock(View.class);
        org.mockito.Mockito.doThrow(new IllegalStateException("Twitch's")).when(broken).setOnKeyListener(keys);
        try {
            Translate.keys(broken, keys);
            org.junit.Assert.fail("Twitch's error was swallowed");
        } catch (IllegalStateException twitchs) {
            assertFalse(Guard.failed(Features.CHAT_TRANSLATE));
        }
        Translate.VIEWS.put(text, new Translate.Shown("sora: hola amigos", seen("hola amigos")));
        shown = "aoi: another message";
        Translate.keys(text, keys);
        verify(text, never()).setText(any(CharSequence.class), any(TextView.BufferType.class));
        shown = "sora: hola amigos";
        Translate.keys(text, keys);
        verify(text).setText(any(CharSequence.class), eq(TextView.BufferType.SPANNABLE));
        when(text.getText()).thenThrow(new IllegalStateException("broken"));
        Translate.keys(text, keys);
        assertTrue(Guard.failed(Features.CHAT_TRANSLATE));
    }

    @Test
    public void aRowOfAnotherKindOrNoMessageHasNoLine() {
        when(row.findViewById(anyInt())).thenReturn(mock(View.class));
        Translate.bound(row, seen("hola amigos"));
        assertTrue(Translate.VIEWS.isEmpty());
        when(row.findViewById(anyInt())).thenReturn(text);
        Translate.VIEWS.put(text, new Translate.Shown("x", seen("x")));
        Translate.bound(row, null);
        assertTrue(Translate.VIEWS.isEmpty());
        when(row.findViewById(anyInt())).thenThrow(new IllegalStateException("broken"));
        Translate.bound(row, seen("hola amigos"));
        assertTrue(Guard.failed(Features.CHAT_TRANSLATE));
    }

    @Test
    public void aTranslationThatComesIsDrawnOnTheRowsShowingItOnScreen() {
        TextView gone = mock(TextView.class);
        Translate.VIEWS.put(text, new Translate.Shown("sora: hola amigos", seen("hola amigos")));
        Translate.VIEWS.put(gone, new Translate.Shown("x", seen("hola amigos")));
        Translate.VIEWS.put(mock(TextView.class), new Translate.Shown("y", seen("otra cosa")));
        Translate.KEPT_RESULTS.put("hola amigos", new Translate.Result(Translators.DONE, "やあ", "es", false));
        Translate.redraw("hola amigos");
        verify(text).setText(any(CharSequence.class), eq(TextView.BufferType.SPANNABLE));
        verify(gone, never()).setText(any(CharSequence.class), any(TextView.BufferType.class));
        when(text.isAttachedToWindow()).thenThrow(new IllegalStateException("broken"));
        Translate.redraw("hola amigos");
        assertTrue(Guard.failed(Features.CHAT_TRANSLATE));
    }

    @Test
    public void theWordsSentLeaveTheThirdPartyEmotesOut() {
        try (MockedStatic<Emotes> emotes = mockStatic(Emotes.class)) {
            emotes.when(() -> Emotes.urlOf("KEKW")).thenReturn("https://cdn/kekw");
            assertEquals("que risa", Translate.words(seen("que KEKW risa")));
        }
        assertEquals("", Translate.words(null));
        assertEquals("", Translate.words(seen("")));
        assertTrue(Translate.worth("abc"));
        assertFalse(Translate.worth("a1!b"));
        assertTrue(Translate.foreign("hello there", "ja"));
        assertFalse(Translate.foreign("こんにちは hello", "ja"));
        assertFalse(Translate.foreign("hello", "fr"));
        assertFalse(Translate.foreign("123", "ja"));
    }

    @Test
    public void theSettingsSayWhetherThePhoneTranslatesAndWhatTheServiceIsDoing() {
        long now = 1_000_000;
        int[] twelve = {2, 12}, none = {0, 0};
        assertTrue(Translate.said(Translators.NO_SERVICE, none, false, "google", false, now).contains("Google Translate"));
        assertTrue(Translate.said(Translators.NO_SERVICE, none, false, "google", true, now).contains("Google 翻訳"));
        assertTrue(Translate.said(Translators.READY, twelve, true, "device", false, now).contains("12 languages into yours"));
        assertTrue(Translate.said(Translators.READY, twelve, true, "device", false, now).contains("Tap here"));
        assertFalse(Translate.said(Translators.READY, twelve, false, "device", false, now).contains("Tap here"));
        assertTrue(Translate.said(Translators.READY, twelve, true, "device", true, now).contains("12 の言語"));
        assertTrue(Translate.said(Translators.READY, twelve, true, "device", true, now).contains("ここを押して"));
        assertFalse(Translate.said(Translators.READY, new int[] {3, 3}, true, "device", false, now).contains("Tap here"));
        assertTrue(Translate.said(Translators.READY, none, true, "device", false, now).contains("nothing into your language"));
        assertTrue(Translate.said(Translators.READY, none, true, "device", true, now).contains("訳せません"));
        assertTrue(Translate.said(Translators.OLD_ANDROID, none, false, "device", false, now).contains("Android 12"));
        assertTrue(Translate.said(Translators.OLD_ANDROID, none, false, "device", true, now).contains("Android 12"));
        assertTrue(Translate.said(Translators.NO_SERVICE, none, false, "device", false, now).contains("no translation service"));
        assertTrue(Translate.said(Translators.NO_SERVICE, none, false, "device", true, now).contains("翻訳サービスが無い"));
        assertTrue(Translate.said(Translators.READY, twelve, false, "deepl", false, now).contains("Enter your DeepL key"));
        assertTrue(Translate.said(Translators.READY, twelve, false, "deepl", true, now).contains("キーを入れて"));
        Switches.list(Features.LIST_CHAT_TRANSLATE_DEEPL_KEY, "k:fx");
        assertTrue(Translate.said(Translators.READY, twelve, false, "deepl", false, now).contains("Translates with DeepL"));
        assertTrue(Translate.said(Translators.READY, twelve, false, "deepl", true, now).contains("DeepL で訳します"));
        Switches.list(Features.LIST_CHAT_TRANSLATE_DEEPL_KEY);
        assertTrue(Translate.said(Translators.READY, twelve, false, "mymemory", false, now).contains("5,000 characters"));
        assertTrue(Translate.said(Translators.READY, twelve, false, "mymemory", true, now).contains("5,000 字"));
        Translate.restUntil = now + 10 * 60_000;
        assertTrue(Translate.said(Translators.READY, twelve, false, "mymemory", false, now).contains("about 10 minutes"));
        assertTrue(Translate.said(Translators.READY, twelve, false, "mymemory", true, now).contains("10 分ほど"));
        TextView status = mock(TextView.class);
        android.app.PendingIntent page = mock(android.app.PendingIntent.class);
        org.mockito.ArgumentCaptor<View.OnClickListener> tap = org.mockito.ArgumentCaptor.forClass(View.OnClickListener.class);
        Switches.choose(Features.CHOICE_CHAT_TRANSLATE_SERVICE, "device");
        try (MockedStatic<Translators> translators = mockStatic(Translators.class, CALLS_REAL_METHODS)) {
            Translators.sdk = 33;
            translators.when(Translators::phoneLanguage).thenReturn("en");
            translators.when(() -> Translators.phone(any())).thenReturn(Translators.READY);
            translators.when(() -> Translators.phoneLanguages(any(), anyString())).thenReturn(twelve);
            translators.when(() -> Translators.phoneSettings(any())).thenReturn(page);
            Translate.status(context, false, status);
            verify(status).setOnClickListener(tap.capture());
            tap.getValue().onClick(status);
            sent(page);
            translators.when(() -> Translators.phone(any())).thenReturn(Translators.NO_SERVICE);
            Translate.status(context, false, status);
            verify(status).setOnClickListener(null);
            // From Android 14 on, Android's page is allowed to open over ViolaTV's settings.
            android.app.ActivityOptions options = mock(android.app.ActivityOptions.class);
            try (MockedStatic<android.app.ActivityOptions> made = mockStatic(android.app.ActivityOptions.class)) {
                made.when(android.app.ActivityOptions::makeBasic).thenReturn(options);
                Translate.open(page, 34);
            }
            verify(options).setPendingIntentBackgroundActivityStartMode(android.app.ActivityOptions.MODE_BACKGROUND_ACTIVITY_START_ALLOWED);
            assertFalse(Guard.failed(Features.CHAT_TRANSLATE));
            refuse(page);
            tap.getValue().onClick(status);
            assertTrue(Guard.failed(Features.CHAT_TRANSLATE));
            Switches.reset();
            translators.when(() -> Translators.phone(any())).thenThrow(new IllegalStateException("broken"));
            Translate.status(context, false, status);
        }
        assertTrue(Guard.failed(Features.CHAT_TRANSLATE));
        Locale before = Locale.getDefault();
        Locale.setDefault(Locale.JAPAN);
        try {
            assertTrue(Translate.japanese());
        } finally {
            Locale.setDefault(before);
        }
    }

    @Test
    public void turnedOffWhileShownTheLinesGoWhenTheChatComesBackAndReturnWhenOn() {
        Translate.KEPT_RESULTS.put("hola amigos", new Translate.Result(Translators.DONE, "やあ", "es", false));
        Translate.VIEWS.put(text, new Translate.Shown("sora: hola amigos", seen("hola amigos")));
        TextView gone = mock(TextView.class);
        Translate.VIEWS.put(gone, new Translate.Shown("x", seen("hola amigos")));
        shown = marked("sora: hola amigos\n↳ やあ", 17);
        Translate.wasOn = true;
        Switches.set(Features.CHAT_TRANSLATE, false);
        Translate.Screens screens = new Translate.Screens();
        screens.onActivityResumed(mock(android.app.Activity.class));
        assertEquals("sora: hola amigos", shown);
        assertFalse(Translate.wasOn);
        verify(gone, never()).setText(any(CharSequence.class), any(TextView.BufferType.class));
        // On again, the line comes back.
        Switches.set(Features.CHAT_TRANSLATE, true);
        screens.onActivityResumed(mock(android.app.Activity.class));
        assertEquals(17, Translate.markAt(shown));
        // A screen that comes back while the rows can't be read stops the feature.
        when(text.getText()).thenThrow(new IllegalStateException("broken"));
        screens.onActivityResumed(mock(android.app.Activity.class));
        assertTrue(Guard.failed(Features.CHAT_TRANSLATE));
        // The other moments of a screen don't matter.
        android.app.Activity activity = mock(android.app.Activity.class);
        screens.onActivityCreated(activity, null);
        screens.onActivityStarted(activity);
        screens.onActivityPaused(activity);
        screens.onActivityStopped(activity);
        screens.onActivitySaveInstanceState(activity, null);
        screens.onActivityDestroyed(activity);
    }

    @Test
    public void turnedOffWhileShownTheLinesGoWhenTheNextRowIsBound() {
        Translate.KEPT_RESULTS.put("hola amigos", new Translate.Result(Translators.DONE, "やあ", "es", false));
        Translate.VIEWS.put(text, new Translate.Shown("sora: hola amigos", seen("hola amigos")));
        shown = marked("sora: hola amigos\n↳ やあ", 17);
        Translate.wasOn = true;
        Switches.set(Features.CHAT_TRANSLATE, false);
        View next = mock(View.class);
        TextView nextText = mock(TextView.class);
        when(next.findViewById(anyInt())).thenReturn(nextText);
        when(next.getContext()).thenReturn(context);
        when(nextText.getText()).thenReturn("aoi: bonjour");
        with(() -> Translate.bound(next, seen("bonjour")));
        assertEquals("sora: hola amigos", shown);
    }

    @Test
    public void theScreensAreWatchedOnceInTheApp() {
        android.app.Application app = mock(android.app.Application.class);
        Translate.watch(context);
        assertFalse(Translate.watching);
        Translate.watch(app);
        Translate.watch(app);
        verify(app).registerActivityLifecycleCallbacks(any(Translate.Screens.class));
        when(context.getApplicationContext()).thenReturn(app);
        Translate.watching = false;
        with(() -> Translate.bound(row, seen("hola amigos")));
        assertTrue(Translate.watching);
    }

    @Test
    public void aSelectedReplyKeepsItsLineThoughTwitchLeavesTheMentionOut() {
        assertTrue(Translate.same("sora: hola", "sora: hola"));
        assertTrue(Translate.same("12:00 sora: hola amigos", "12:00 sora: @aoi hola amigos"));
        assertFalse(Translate.same("aoi: bonjour", "sora: hola amigos"));
        assertFalse(Translate.same("", "sora: hola"));
        assertFalse(Translate.same("sora: hola amigos y más", "sora: hola amigos"));
        assertFalse(Translate.same("sora: hola", "sora: hola amigos"));
        assertFalse(Translate.same("hola amigos", "sora: hola amigos"));
        Translate.KEPT_RESULTS.put("hola amigos", new Translate.Result(Translators.DONE, "やあ", "es", false));
        Translate.VIEWS.put(text, new Translate.Shown("sora: @aoi hola amigos", seen("hola amigos")));
        shown = "sora: hola amigos";
        Translate.keys(text, mock(View.OnKeyListener.class));
        verify(text).setText(any(CharSequence.class), eq(TextView.BufferType.SPANNABLE));
    }

    @Test
    public void aDeletedMessageShownAsDeletedIsNotTranslated() {
        MessageMenu.Seen deleted = seen("hola amigos");
        deleted.hidden = true;
        Translate.KEPT_RESULTS.put("hola amigos", new Translate.Result(Translators.DONE, "やあ", "es", false));
        shown = marked("sora: <message deleted>\n↳ やあ", 23);
        with(() -> Translate.bound(row, deleted));
        assertTrue(sent.isEmpty());
        assertTrue(Translate.VIEWS.isEmpty());
        assertEquals("sora: <message deleted>", shown);
        assertTrue(Translate.rows(deleted).isEmpty());
    }

    @Test
    public void displayFormatSupportsAllFiveStylesAndBodyReplacementHelpers() {
        assertEquals(Translate.BELOW, Translate.style());
        assertFalse(Translate.replaces(Translate.BELOW));
        assertFalse(Translate.replaces(Translate.ABOVE));
        assertFalse(Translate.replaces(Translate.INLINE));
        assertTrue(Translate.replaces(Translate.REPLACE));
        assertTrue(Translate.replaces(Translate.TAG));
        assertEquals(" （やあ）", Translate.inlineTail("やあ", true));
        assertEquals(" (hi)", Translate.inlineTail("hi", false));
        assertEquals("[ES] ", Translate.langTag("es"));
        assertEquals("[EN] ", Translate.langTag("en-US"));
        assertEquals("", Translate.langTag(null));
        assertEquals("", Translate.langTag(""));

        MessageMenu.Seen localized = new MessageMenu.Seen("1", "fosuforasu", "朱礼", "nice", "nice", "r1", 0);
        assertEquals("21:18 朱礼 (fosuforasu): ".length(), Translate.bodyStart("21:18 朱礼 (fosuforasu): nice", localized));
        assertEquals("sora: ".length(), Translate.bodyStart("sora: hola", seen("hola")));
        assertEquals("\uFFFCsora: ".length(), Translate.bodyStart("\uFFFCsora: hola", seen("hola")));
        MessageMenu.Seen diffLogin = new MessageMenu.Seen("1", "login_id", "Disp", "hola", "hola", "r1", 0);
        assertEquals("login_id: ".length(), Translate.bodyStart("login_id: hola", diffLogin));
        assertEquals("sora ".length(), Translate.bodyStart("sora hola", seen("hola")));
        assertEquals(-1, Translate.bodyStart("asora: hola", seen("hola")));
        assertEquals(-1, Translate.bodyStart("sora: ", seen("hola")));
        assertEquals(-1, Translate.bodyStart("no match here", seen("hola")));
        assertEquals(-1, Translate.bodyStart("", seen("hola")));
        assertEquals(-1, Translate.bodyStart(null, seen("hola")));
        assertEquals(-1, Translate.bodyStart("sora: hola", null));

        assertEquals("sora: @aoi ".length(), Translate.afterMentions("sora: @aoi hola", 6));
        assertEquals("sora: @aoi @bob ".length(), Translate.afterMentions("sora: @aoi @bob hola", 6));
        assertEquals(6, Translate.afterMentions("sora: @aoi", 6));
        assertEquals(6, Translate.afterMentions("sora: hola", 6));

        // Emote & strikethrough preservation over a Spanned original.
        android.text.SpannableStringBuilder stubOut = new android.text.SpannableStringBuilder();
        Translate.appendWithEmotes(stubOut, "plain text", 0, "translated");
        Spanned noEmotes = mock(Spanned.class);
        when(noEmotes.length()).thenReturn(10);
        when(noEmotes.getSpans(0, 10, android.text.style.ImageSpan.class)).thenReturn(new android.text.style.ImageSpan[0]);
        Translate.appendWithEmotes(stubOut, noEmotes, 0, "translated");
        Spanned badBounds = mock(Spanned.class);
        android.text.style.ImageSpan bad = mock(android.text.style.ImageSpan.class);
        when(badBounds.length()).thenReturn(10);
        when(badBounds.getSpans(2, 10, android.text.style.ImageSpan.class)).thenReturn(new android.text.style.ImageSpan[] {bad});
        when(badBounds.getSpanStart(bad)).thenReturn(0);
        when(badBounds.getSpanEnd(bad)).thenReturn(2);
        Translate.appendWithEmotes(stubOut, badBounds, 2, "translated");

        Spanned rich = mock(Spanned.class);
        String richRaw = "sora: P hola K";
        android.text.style.ImageSpan leadImg = mock(android.text.style.ImageSpan.class);
        android.text.style.ImageSpan tailImg = mock(android.text.style.ImageSpan.class);
        android.text.style.StrikethroughSpan strike = mock(android.text.style.StrikethroughSpan.class);
        when(rich.length()).thenReturn(richRaw.length());
        when(rich.toString()).thenReturn(richRaw);
        when(rich.charAt(anyInt())).thenAnswer(c -> richRaw.charAt(c.getArgument(0)));
        when(rich.subSequence(anyInt(), anyInt())).thenAnswer(c -> richRaw.substring(c.getArgument(0), c.getArgument(1)));
        when(rich.getSpans(6, richRaw.length(), android.text.style.ImageSpan.class))
                .thenReturn(new android.text.style.ImageSpan[] {tailImg, leadImg});
        when(rich.getSpanStart(leadImg)).thenReturn(6);
        when(rich.getSpanEnd(leadImg)).thenReturn(7);
        when(rich.getSpanStart(tailImg)).thenReturn(13);
        when(rich.getSpanEnd(tailImg)).thenReturn(14);
        when(rich.getSpans(6, richRaw.length(), android.text.style.StrikethroughSpan.class))
                .thenReturn(new android.text.style.StrikethroughSpan[] {strike});
        Translate.appendWithEmotes(stubOut, rich, 6, "やあ");

        // All five styles draw through Translate.draw, including fallback to below when bodyStart is -1 or state != DONE.
        Translate.KEPT_RESULTS.put("hola amigos", new Translate.Result(Translators.DONE, "やあ", "es", false));
        MessageMenu.Seen msg = seen("hola amigos");
        for (String s : new String[] {Translate.BELOW, Translate.REPLACE, Translate.ABOVE, Translate.INLINE, Translate.TAG}) {
            Switches.choose(Features.CHOICE_CHAT_TRANSLATE_STYLE, s);
            shown = "sora: hola amigos";
            Translate.draw(text, msg);
            verify(text, org.mockito.Mockito.atLeastOnce()).setText(any(CharSequence.class), eq(TextView.BufferType.SPANNABLE));
        }
        // Replacing over a Spanned with strikethrough and emotes exercises strike + emote + tag without unknown lang.
        Switches.choose(Features.CHOICE_CHAT_TRANSLATE_STYLE, Translate.TAG);
        Translate.KEPT_RESULTS.put("P hola K", new Translate.Result(Translators.DONE, "やあ", null, false));
        shown = rich;
        Translate.draw(text, seen("P hola K"));
        // Fallback when header is unrecognized or result is an error notice.
        Switches.choose(Features.CHOICE_CHAT_TRANSLATE_STYLE, Translate.REPLACE);
        shown = "unrecognized body";
        Translate.draw(text, msg);
        Translate.KEPT_RESULTS.put("err", new Translate.Result(Translators.FAILED, null, "es", true));
        shown = "sora: err";
        Translate.draw(text, seen("err"));

        // Signature match avoids redundant setText; Mark restores untouched original CharSequence.
        String sig = Translate.REPLACE + "\0" + Translate.ARROW + "やあ\0es";
        Translate.Mark richMark = new Translate.Mark("sora: hola amigos", sig);
        Spanned sameSig = mock(Spanned.class);
        when(sameSig.length()).thenReturn(8);
        when(sameSig.getSpans(0, 8, Translate.Mark.class)).thenReturn(new Translate.Mark[] {richMark});
        when(sameSig.getSpanStart(richMark)).thenReturn(6);
        assertEquals("sora: hola amigos", Translate.restored(sameSig));
        assertEquals("sora: hola amigos", Translate.original(sameSig));
        assertEquals("", Translate.original(null));
        assertNull(Translate.restored("plain"));
        org.mockito.Mockito.clearInvocations(text);
        shown = sameSig;
        Translate.draw(text, msg);
        verify(text, never()).setText(any(CharSequence.class), any(TextView.BufferType.class));
        // Off restores original directly from Mark.
        Switches.set(Features.CHAT_TRANSLATE, false);
        Translate.draw(text, msg);
        assertEquals("sora: hola amigos", shown);
    }

    @Test
    public void replacingFormatsOfferLongPressToggleBetweenOriginalAndTranslation() {
        java.util.Locale before = java.util.Locale.getDefault();
        try {
            Translate.KEPT_RESULTS.put("hola amigos", new Translate.Result(Translators.DONE, "やあ", "es", false));
            MessageMenu.Seen msg = seen("hola amigos");
            Translate.VIEWS.put(text, new Translate.Shown("sora: hola amigos", msg));
            Switches.choose(Features.CHOICE_CHAT_TRANSLATE_STYLE, Translate.REPLACE);

            java.util.Locale.setDefault(java.util.Locale.JAPANESE);
            List<MessageMenu.Row> first = Translate.rows(msg);
            assertEquals("原文を表示", first.get(0).text);
            first.get(0).tap.run();
            assertTrue(Translate.REVEALED.contains("hola amigos"));

            List<MessageMenu.Row> second = Translate.rows(msg);
            assertEquals("訳文を表示", second.get(0).text);

            java.util.Locale.setDefault(java.util.Locale.ENGLISH);
            assertEquals("Show translation", Translate.rows(msg).get(0).text);
            second.get(0).tap.run();
            assertFalse(Translate.REVEALED.contains("hola amigos"));
            assertEquals("Show original", Translate.rows(msg).get(0).text);

            // Untranslated message still offers Translate in replacing format.
            assertEquals("Translate", Translate.rows(seen("not yet")).get(0).text);

            // Capped REVEALED clears cleanly at KEPT.
            for (int i = 0; i < Translate.KEPT; i++) Translate.REVEALED.add("w" + i);
            Translate.toggleOriginal("overflow");
            assertEquals(1, Translate.REVEALED.size());
            assertTrue(Translate.REVEALED.contains("overflow"));

            // Channel change and turning off clear REVEALED.
            Translate.room = "room-1";
            Translate.follow(true, new MessageMenu.Seen("2", "sora", "Sora", "hi", "hi", "room-2", 0));
            assertTrue(Translate.REVEALED.isEmpty());
            Translate.REVEALED.add("x");
            Translate.wasOn = true;
            Translate.follow(false, null);
            assertTrue(Translate.REVEALED.isEmpty());
        } finally {
            java.util.Locale.setDefault(before);
        }
    }

    @Test
    public void sharedTranslatorsCacheSkipsDuplicateDetectNetworkAndQuotaInChatTranslate() {
        Translators.runShared("google", "ja", "hola amigos", null,
                () -> new Translators.Answer(Translators.DONE, "やあ仲間", "es"));
        Translators.runShared("google", "ja", "今日は最高", null,
                () -> new Translators.Answer(Translators.DONE, "今日は最高", "ja"));
        Translators.runShared("google", "ja", "同じ言語", null,
                () -> new Translators.Answer(Translators.SAME, null, null));
        with(() -> {
            Translate.bound(row, seen("hola amigos"));
            Translate.ask("今日は最高", true);
            Translate.ask("同じ言語", true);
        });
        assertTrue("no duplicate network or phone call", sent.isEmpty());
        assertTrue("no online quota consumed on shared cache hit", Translate.ONLINE.isEmpty());
        assertEquals("↳ やあ仲間", Translate.KEPT_RESULTS.get("hola amigos").line(false));
        assertEquals(Translators.SAME, Translate.KEPT_RESULTS.get("今日は最高").state);
        assertEquals(Translators.SAME, Translate.KEPT_RESULTS.get("同じ言語").state);
    }
}
