/*
 * Forked from PhoneCaptions.java in https://github.com/SysAdminDoc/HushMessenger at 2c76354b (GPL-3.0),
 * modified for HushTelegram (Telegram), 2026.
 */
package app.hushtelegram.extension.telegram.misc;

import android.Manifest;
import android.annotation.TargetApi;
import android.app.Activity;
import android.app.Application;
import android.app.Dialog;
import android.app.LocaleManager;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.icu.util.ULocale;
import android.media.AudioFormat;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.LocaleList;
import android.os.Looper;
import android.os.ParcelFileDescriptor;
import android.os.SystemClock;
import android.speech.RecognitionListener;
import android.speech.RecognitionSupport;
import android.speech.RecognitionSupportCallback;
import android.speech.RecognizerIntent;
import android.speech.SpeechRecognizer;
import android.system.ErrnoException;
import android.system.Os;
import android.system.OsConstants;
import android.system.StructPollfd;
import android.text.TextUtils;
import android.util.Pair;
import android.widget.LinearLayout;

import androidx.annotation.Nullable;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicBoolean;

import app.hushtelegram.extension.shared.L10n;
import app.hushtelegram.extension.shared.Utils;
import app.hushtelegram.extension.shared.diagnostics.HookStatus;
import app.hushtelegram.extension.shared.ui.CustomDialog;
import app.hushtelegram.extension.telegram.settings.FamilyNames;
import app.hushtelegram.extension.telegram.settings.PatchFamily;
import app.hushtelegram.extension.telegram.settings.Settings;
import app.hushtelegram.extension.telegram.settings.SettingsLock;

/**
 * Read as text in the message menu (#124): a voice message or round video that's on the phone is
 * written out by the phone's own offline speech recognizer and shown under its bubble. The sound is
 * decoded on the phone and handed to the recognizer through a pipe (Android 13 and newer), so
 * nothing is sent anywhere and the microphone stays off. A phone that only has an online
 * recognizer is told so and nothing is read.
 *
 * <p>With {@link Settings#READ_AS_TEXT_SERVICE} on, the sound goes to the AI service the person set up
 * for Ask assistant instead, once they've been told where that is ({@link ServiceJob}). A secret chat's
 * and one from a chat that doesn't allow saving are still read on the phone.
 *
 * <p>This is a recognizer the person picks and a table of its own ({@link VoiceTextStore}). Telegram's
 * transcribe button, its checks and counters, the text it keeps on a message and anything it asks
 * its server for are never called, read or changed.
 *
 * <p>Everything here runs on the main thread, where the recognizer reports, except the decoding.
 */
public final class VoiceText {
    private VoiceText() {}

    /** What {@link #kind} answers for a voice message and a round video; anything else is 0. */
    static final int VOICE = 1, ROUND = 2;

    /** Android 13 added handing the recognizer sound to read. */
    static final int FIRST_SDK = 33;

    /** A number no permission request of Telegram's uses. Its answer needs nothing done. */
    static final int PERMISSION_REQUEST = 0x4854;

    /** Whether this phone can read a voice message, and if not, why. */
    enum Ready { YES, OLD_ANDROID, ONLINE_ONLY, NOTHING }

    /**
     * Settles {@link Ready} from what the phone says about itself.
     *
     * @param offline whether it has a recognizer that works on the phone
     * @param any     whether it has any recognizer at all, one that sends the sound away included
     */
    static Ready ready(int sdk, boolean offline, boolean any) {
        if (sdk < FIRST_SDK) return Ready.OLD_ANDROID;
        if (offline) return Ready.YES;
        return any ? Ready.ONLINE_ONLY : Ready.NOTHING;
    }

    private static Ready ready(Context context) {
        int sdk = Build.VERSION.SDK_INT;
        if (sdk < FIRST_SDK) return ready(sdk, false, false);
        return ready(sdk, SpeechRecognizer.isOnDeviceRecognitionAvailable(context), SpeechRecognizer.isRecognitionAvailable(context));
    }

    /** What's under a bubble: a small line on top, the words, or both. */
    static final class Shown {
        final String head;
        final String body;

        Shown(String head, String body) {
            this.head = head;
            this.body = body;
        }

        @Override public boolean equals(Object other) {
            return other instanceof Shown && Objects.equals(((Shown) other).head, head) && Objects.equals(((Shown) other).body, body);
        }

        @Override public int hashCode() {
            return Objects.hash(head, body);
        }
    }

    /** Whether the switch is on in a build that has the patch's part. */
    static boolean on() {
        return MessageMenu.on(Settings.MESSAGE_MENU_READ_AS_TEXT) && PatchFamily.Capability.READ_AS_TEXT.installed();
    }

    /** Whether the menu offers the item for this message. */
    static boolean offered(Object message) {
        try {
            return on() && key(message) != null && MessageMenu.downloaded(message) != null;
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.MESSAGE_MENU_REPEAT, "read as text item", failure);
            return false;
        }
    }

    /** The voice message or round video's key, or null for any other message and for one Telegram hasn't stored yet. */
    static VoiceTextStore.Key key(Object message) {
        if (message == null || kind(message) == 0) return null;
        long sound = sound(message);
        int id = MessageMenu.id(message);
        return sound == 0 || id == 0 ? null : new VoiceTextStore.Key(MessageMenu.dialog(message), id, sound);
    }

    /** The item's name: what a tap on it does to this message now. */
    static String label(Object message) {
        VoiceTextStore.Key key = key(message);
        if (jobs.containsKey(key)) return L10n.t("Stop reading");
        return shown(key) == null ? L10n.t("Read as text") : L10n.t("Text options");
    }

    // ---- What's under the bubble ------------------------------------------------------------------

    /** The messages being read or waiting for it, in the order they were asked for. */
    private static final Map<VoiceTextStore.Key, Reading> jobs = new LinkedHashMap<>();
    /** Why the last tries failed, until the app goes. Never saved. */
    private static final Map<VoiceTextStore.Key, String> failures = new LinkedHashMap<VoiceTextStore.Key, String>() {
        @Override protected boolean removeEldestEntry(Map.Entry<VoiceTextStore.Key, String> eldest) {
            return size() > 100;
        }
    };

    /** What to show under the message, or null for nothing. */
    static Shown shown(VoiceTextStore.Key key) {
        if (key == null) return null;
        Reading job = jobs.get(key);
        if (job != null) {
            return new Shown(job.service == null ? L10n.t("Reading on this phone...") : L10n.t("Your AI service is reading..."),
                    job.soFar.isEmpty() ? null : job.soFar);
        }
        String text = VoiceTextStore.text(key);
        if (text != null) return new Shown(reader(key), text);
        String failure = failures.get(key);
        return failure == null ? null : new Shown(null, failure);
    }

    /** Who wrote the text kept for the message. */
    private static String reader(VoiceTextStore.Key key) {
        return VoiceTextStore.byService(key) ? L10n.t("Read by your AI service") : L10n.t("Read on this phone");
    }

    // ---- The menu's item --------------------------------------------------------------------------

    /** Starts reading, stops it, or opens the options once there's something under the bubble. */
    static void tapped(Context context, Object message) {
        VoiceTextStore.Key key = key(message);
        File file = MessageMenu.downloaded(message);
        if (key == null || file == null) {
            MessageMenu.feedback(context, L10n.t(context, "Couldn't open that. Try again."));
            return;
        }
        boolean secret = MessageMenu.secret(key.dialog);
        boolean restricted = MessageMenu.restricted(message);
        boolean copyable = !restricted || MessageMenu.on(Settings.MESSAGE_MENU_COPY_PROTECTED);
        boolean away = byService() && !secret && !restricted && AssistantFiles.allowed(message);
        Utils.runOnMainThreadNowOrLater(() -> {
            try {
                if (stop(key)) return;
                if (shown(key) != null) options(context, key, file, secret, copyable, away);
                else if (away) send(context, key, file);
                else read(context, key, file, secret);
            } catch (Throwable failure) {
                HookStatus.threw(FamilyNames.MESSAGE_MENU_REPEAT, "read as text", failure);
                MessageMenu.feedback(context, L10n.t(context, "Couldn't open that. Try again."));
            }
        });
    }

    /** Puts the message in line to be read, or says plainly why this phone can't. */
    static void read(Context context, VoiceTextStore.Key key, File file, boolean secret) {
        Ready ready = ready(context);
        if (ready != Ready.YES) {
            HookStatus.counted(FamilyNames.MESSAGE_MENU_REPEAT, "read as text: " + ready.name().toLowerCase(Locale.ROOT));
            MessageMenu.feedback(context, ready == Ready.OLD_ANDROID ? L10n.t(context, "This needs Android 13 or newer.")
                    : ready == Ready.ONLINE_ONLY ? L10n.t(context, "This phone only reads speech online. Nothing was sent.")
                    : L10n.t(context, "This phone has no offline speech recognition."));
            return;
        }
        if (!allowed(context, () -> read(context, key, file, secret))) return;
        HookStatus.counted(FamilyNames.MESSAGE_MENU_REPEAT, "read as text started");
        line(new Job(context.getApplicationContext(), key, file, secret));
    }

    /** Whether the person has their AI service read, in a build that has that part too. */
    private static boolean byService() {
        return MessageMenu.on(Settings.READ_AS_TEXT_SERVICE) && PatchFamily.Capability.ASSISTANT.installed();
    }

    /** Puts the message in line for the person's AI service, which they're told about before the first one goes. */
    private static void send(Context context, VoiceTextStore.Key key, File file) {
        AssistantStore.Service service = AssistantStore.voiceService();
        if (service == null) {
            MessageMenu.feedback(context, L10n.t(context, "Add a voice model to your service in settings"));
            return;
        }
        Runnable go = () -> {
            HookStatus.counted(FamilyNames.MESSAGE_MENU_REPEAT, "read as text sent to the service");
            line(new ServiceJob(key, file, service));
        };
        if (AssistantStore.toldOfSound(service)) {
            go.run();
            return;
        }
        CustomDialog.create(context, L10n.t(context, "Read as text"),
                L10n.f(context, "The voice messages you read as text leave this phone and go to %1$s, the service you set up. Of a round "
                        + "video only the sound goes. What the service does with it is up to whoever runs it.", L10n.isolate(service.host())),
                null, L10n.t(context, "Send"), () -> {
                    // Should the write fail, the next one says it again.
                    Utils.runInOrderOnBackgroundThread(() -> AssistantStore.markToldOfSound(service));
                    go.run();
                }, () -> {}, null, null, true).first.show();
    }

    private static void line(Reading job) {
        failures.remove(job.key);
        jobs.put(job.key, job);
        VoiceTextBubble.changed(job.key);
        next();
    }

    /**
     * Android only lets an app that may use the microphone ask for speech, even speech from a file.
     *
     * @param then what goes on by itself once the person has said yes
     */
    private static boolean allowed(Context context, Runnable then) {
        if (granted(context)) return true;
        Activity activity = context instanceof Activity ? (Activity) context : Utils.getActivity();
        if (activity != null) {
            if (asked != null) asked.done();
            asked = new Asked(activity, then);
            activity.requestPermissions(new String[]{Manifest.permission.RECORD_AUDIO}, PERMISSION_REQUEST);
        }
        MessageMenu.feedback(context, L10n.t(context, "Android asks for the microphone first. It stays off here."));
        return false;
    }

    private static boolean granted(Context context) {
        return context.checkSelfPermission(Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED;
    }

    /** The microphone question that's open right now, if any. */
    @Nullable private static Asked asked;

    /** Android's question covers Telegram's screen. Once that screen is back in front, a yes goes on with the message. */
    private static final class Asked implements Application.ActivityLifecycleCallbacks {
        private final Activity screen;
        private final Runnable then;

        Asked(Activity screen, Runnable then) {
            this.screen = screen;
            this.then = then;
            screen.getApplication().registerActivityLifecycleCallbacks(this);
        }

        void done() {
            screen.getApplication().unregisterActivityLifecycleCallbacks(this);
            if (asked == this) asked = null;
        }

        @Override public void onActivityResumed(Activity shown) {
            if (shown != screen) return;
            done();
            if (granted(shown) && on()) then.run();
        }

        @Override public void onActivityDestroyed(Activity gone) {
            if (gone == screen) done();
        }

        @Override public void onActivityCreated(Activity activity, Bundle state) {}
        @Override public void onActivityStarted(Activity activity) {}
        @Override public void onActivityPaused(Activity activity) {}
        @Override public void onActivityStopped(Activity activity) {}
        @Override public void onActivitySaveInstanceState(Activity activity, Bundle state) {}
    }

    /** Takes the message out of line, whether it's being read or still waiting. */
    static boolean stop(VoiceTextStore.Key key) {
        Reading job = jobs.remove(key);
        if (job == null) return false;
        job.stop();
        HookStatus.counted(FamilyNames.MESSAGE_MENU_REPEAT, "read as text stopped");
        VoiceTextBubble.changed(key);
        next();
        return true;
    }

    /** Starts the first message in line unless one is being read. The phone's recognizer takes one at a time. */
    private static void next() {
        for (Reading job : jobs.values()) {
            if (!job.started) job.start();
            return;
        }
    }

    private static void finished(Reading job, String text, String failure) {
        if (jobs.get(job.key) != job) return;
        jobs.remove(job.key);
        if (text != null) {
            VoiceTextStore.keep(job.key, text, job.secret, job.service != null);
            HookStatus.counted(FamilyNames.MESSAGE_MENU_REPEAT, "read as text done");
        } else {
            failures.put(job.key, failure);
        }
        VoiceTextBubble.changed(job.key);
        next();
    }

    // ---- The options ------------------------------------------------------------------------------

    private static void options(Context context, VoiceTextStore.Key key, File file, boolean secret, boolean copyable, boolean away) {
        String text = VoiceTextStore.text(key);
        String reader = reader(key);
        List<String> labels = new ArrayList<>();
        List<Runnable> actions = new ArrayList<>();
        if (text != null) {
            if (copyable) {
                labels.add(L10n.t(context, "Copy text"));
                actions.add(() -> copy(context, text));
            }
            labels.add(L10n.t(context, "Open text"));
            actions.add(() -> open(context, reader, text, copyable));
        }
        labels.add(L10n.t(context, "Read again"));
        actions.add(() -> {
            if (away) send(context, key, file);
            else read(context, key, file, secret);
        });
        if (!away) {
            // The service hears for itself which language it is.
            labels.add(L10n.f(context, "Language: %1$s", L10n.isolate(languageLabel(Settings.READ_AS_TEXT_LANGUAGE.get()))));
            actions.add(() -> pickLanguage(context, () -> read(context, key, file, secret)));
        }
        labels.add(L10n.t(context, "Remove text"));
        actions.add(() -> {
            failures.remove(key);
            VoiceTextStore.remove(key);
            VoiceTextBubble.changed(key);
        });
        MessageMenu.chooseRow(context, L10n.t(context, "Text options"), labels, Settings.MESSAGE_MENU_READ_AS_TEXT, index -> actions.get(index).run());
    }

    /** The whole text in a dialog, which a screen reader can read and a long one can be scrolled in. */
    private static void open(Context context, String reader, String text, boolean copyable) {
        Pair<Dialog, LinearLayout> dialog = CustomDialog.create(context, reader, text, null, null,
                () -> {}, null, copyable ? L10n.t(context, "Copy") : null, copyable ? () -> copy(context, text) : null, true);
        dialog.first.show();
    }

    private static void copy(Context context, String text) {
        try {
            Utils.setClipboard(context, L10n.t(context, "Read as text"), text);
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.MESSAGE_MENU_REPEAT, "read as text copy", failure);
            MessageMenu.feedback(context, L10n.t(context, "Couldn't copy that. Try again."));
        }
    }

    // ---- The language -----------------------------------------------------------------------------

    /**
     * The language the recognizer is asked for: the one picked, else the phone's own. That comes from
     * Android's settings, since Telegram makes its own language the default locale, a plain "en" with no
     * region, and the recognizer only takes a name off its list, like "en-US".
     */
    @TargetApi(FIRST_SDK)
    static String language(Context context) {
        if (picked()) return Settings.READ_AS_TEXT_LANGUAGE.get();
        LocaleManager locales = context.getSystemService(LocaleManager.class);
        LocaleList phone = locales == null ? LocaleList.getDefault() : locales.getSystemLocales();
        Locale first = phone.isEmpty() ? Locale.getDefault() : phone.get(0);
        // Android can put a first weekday or a temperature unit in the name, which no recognizer lists.
        return first.stripExtensions().toLanguageTag();
    }

    private static boolean picked() {
        String picked = Settings.READ_AS_TEXT_LANGUAGE.get();
        return picked != null && !picked.isEmpty();
    }

    /**
     * The nearest thing to {@code wanted} on the recognizer's list: the same writing first, then the
     * same region, then one that's already on the phone. Null when it has none of that language.
     */
    @Nullable static String nearest(String wanted, List<String> installed, List<String> all) {
        ULocale want = full(wanted);
        String best = null;
        int most = 0;
        for (String tag : all) {
            ULocale has = full(tag);
            if (!has.getLanguage().equals(want.getLanguage())) continue;
            int fits = 1 + (has.getScript().equals(want.getScript()) ? 8 : 0)
                    + (has.getCountry().equals(want.getCountry()) ? 4 : 0)
                    + (installed.contains(tag) ? 2 : 0);
            if (fits <= most) continue;
            most = fits;
            best = tag;
        }
        return best;
    }

    /** A tag with the writing and region it goes without saying. Speech lists call Mandarin "cmn", and a phone calls it "zh". */
    private static ULocale full(String tag) {
        return ULocale.addLikelySubtags(ULocale.forLanguageTag(tag.startsWith("cmn-") ? "zh" + tag.substring(3) : tag));
    }

    /** The saved language as the options and the settings file preview name it. */
    public static String languageLabel(String saved) {
        return saved == null || saved.isEmpty() ? L10n.t("Same as the phone") : languageName(saved);
    }

    /**
     * Whether a settings file's language is one the options could have saved: empty, or a language tag
     * of letters, digits and hyphens whose first part is two to eight letters.
     */
    public static boolean languageAllowed(String value) {
        if (value == null) return false;
        if (value.isEmpty()) return true;
        if (value.length() > 35 || value.startsWith("-") || value.endsWith("-") || value.contains("--")) return false;
        int first = value.indexOf('-') < 0 ? value.length() : value.indexOf('-');
        if (first < 2 || first > 8) return false;
        for (int i = 0; i < value.length(); i++) {
            char c = value.charAt(i);
            boolean letter = (c >= 'a' && c <= 'z') || (c >= 'A' && c <= 'Z');
            if (i < first ? !letter : !(letter || (c >= '0' && c <= '9') || c == '-')) return false;
        }
        return true;
    }

    /** A language tag as its name in the phone's language. */
    static String languageName(String tag) {
        String name = Locale.forLanguageTag(tag).getDisplayName();
        return name == null || name.isEmpty() ? tag : name;
    }

    /** The languages the phone's offline recognizer has or can download, in that order. */
    @TargetApi(FIRST_SDK)
    static List<String> languages(RecognitionSupport support) {
        Set<String> tags = new LinkedHashSet<>(support.getInstalledOnDeviceLanguages());
        tags.addAll(support.getPendingOnDeviceLanguages());
        tags.addAll(support.getSupportedOnDeviceLanguages());
        return new ArrayList<>(tags);
    }

    /**
     * Lists the phone's offline languages. A pick is saved and the message read again, or the language downloaded first.
     * Below {@link #FIRST_SDK} ready() answers OLD_ANDROID, so the recognizer calls after it never run there.
     */
    @TargetApi(FIRST_SDK)
    private static void pickLanguage(Context context, Runnable again) {
        if (SettingsLock.refuses()) return;
        Ready ready = ready(context);
        if (ready != Ready.YES) {
            again.run();
            return;
        }
        SpeechRecognizer asker = SpeechRecognizer.createOnDeviceSpeechRecognizer(context.getApplicationContext());
        asker.checkRecognitionSupport(session(language(context), null), context.getMainExecutor(), new RecognitionSupportCallback() {
            @Override public void onSupportResult(RecognitionSupport support) {
                asker.destroy();
                offerLanguages(context, languages(support), support.getInstalledOnDeviceLanguages(), again);
            }

            @Override public void onError(int error) {
                asker.destroy();
                HookStatus.counted(FamilyNames.MESSAGE_MENU_REPEAT, "speech languages refused with " + error);
                MessageMenu.feedback(context, L10n.t(context, "This phone won't list its languages. Try again."));
            }
        });
    }

    @TargetApi(FIRST_SDK)
    private static void offerLanguages(Context context, List<String> tags, List<String> installed, Runnable again) {
        List<String> labels = new ArrayList<>();
        labels.add(L10n.t(context, "Same as the phone"));
        for (String tag : tags) labels.add(languageName(tag));
        MessageMenu.chooseRow(context, L10n.t(context, "Language"), labels, Settings.MESSAGE_MENU_READ_AS_TEXT, position -> {
            String tag = position == 0 ? "" : tags.get(position - 1);
            Settings.READ_AS_TEXT_LANGUAGE.save(tag);
            if (tag.isEmpty() || installed.contains(tag)) {
                again.run();
                return;
            }
            download(context, SpeechRecognizer.createOnDeviceSpeechRecognizer(context.getApplicationContext()), tag);
        });
    }

    /** Has Android fetch a language, with its own screen for it, and lets the recognizer go once it has taken the request. */
    @TargetApi(FIRST_SDK)
    private static void download(Context context, SpeechRecognizer recognizer, String tag) {
        try {
            recognizer.triggerModelDownload(session(tag, null));
            HookStatus.counted(FamilyNames.MESSAGE_MENU_REPEAT, "speech language download");
            MessageMenu.feedback(context, L10n.t(context, "Android is getting that language. Read again in a minute."));
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.MESSAGE_MENU_REPEAT, "speech language download", failure);
            MessageMenu.feedback(context, L10n.t(context, "Couldn't get that language. Try again."));
        }
        new Handler(Looper.getMainLooper()).postDelayed(recognizer::destroy, 10_000);
    }

    // ---- One reading ------------------------------------------------------------------------------

    /** What the recognizer is asked to do: read the sound coming through {@code audio}, in {@code language}, to its end. */
    @TargetApi(FIRST_SDK)
    static Intent session(String language, ParcelFileDescriptor audio) {
        Intent intent = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
        intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
        intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE, language);
        intent.putExtra(RecognizerIntent.EXTRA_PREFER_OFFLINE, true);
        intent.putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true);
        if (audio != null) {
            intent.putExtra(RecognizerIntent.EXTRA_AUDIO_SOURCE, audio);
            intent.putExtra(RecognizerIntent.EXTRA_AUDIO_SOURCE_CHANNEL_COUNT, 1);
            intent.putExtra(RecognizerIntent.EXTRA_AUDIO_SOURCE_ENCODING, AudioFormat.ENCODING_PCM_16BIT);
            intent.putExtra(RecognizerIntent.EXTRA_AUDIO_SOURCE_SAMPLING_RATE, VoicePcm.RATE);
            // One session for the whole message, through every pause, ending when the sound does.
            intent.putExtra(RecognizerIntent.EXTRA_SEGMENTED_SESSION, RecognizerIntent.EXTRA_AUDIO_SOURCE);
        }
        return intent;
    }

    /** What stands under the bubble for a recognizer error. */
    static String errorText(int error) {
        switch (error) {
            case SpeechRecognizer.ERROR_NO_MATCH:
            case SpeechRecognizer.ERROR_SPEECH_TIMEOUT:
                return L10n.t("No words found.");
            case SpeechRecognizer.ERROR_LANGUAGE_NOT_SUPPORTED:
                return L10n.t("This phone can't read that language offline. Pick another one in Text options.");
            case SpeechRecognizer.ERROR_LANGUAGE_UNAVAILABLE:
                return L10n.t("That language isn't on this phone yet. Android is getting it. Read again in a minute.");
            case SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS:
                return L10n.t("Android asks for the microphone first. It stays off here.");
            default:
                return L10n.t("Couldn't read this message. Try again.");
        }
    }

    /** The end of the pipe the decoded sound goes into. */
    interface Sink {
        /** Takes what fits of the bytes from {@code from} to {@code to} and answers how many, 0 after a short wait, or -1 once nobody reads anymore. */
        int offer(byte[] data, int from, int to) throws IOException;

        void close();
    }

    /** Both ends of the pipe: the recognizer's and ours. */
    static final class Pipe {
        final ParcelFileDescriptor reading;
        final Sink writing;

        Pipe(ParcelFileDescriptor reading, Sink writing) {
            this.reading = reading;
            this.writing = writing;
        }
    }

    interface Pipes {
        Pipe open() throws IOException;
    }

    static final Pipes PIPES = () -> {
        ParcelFileDescriptor[] ends = ParcelFileDescriptor.createPipe();
        return new Pipe(ends[0], new PipeSink(ends[1]));
    };
    static Pipes pipes = PIPES;

    /** Decodes, one message at a time, and waits for the recognizer to take the sound. */
    static Executor work = Executors.newSingleThreadExecutor(task -> {
        Thread thread = new Thread(task, "HushTelegram voice text");
        thread.setDaemon(true);
        return thread;
    });

    /** The write end. It waits for room a little at a time, so a reading that's stopped is let go at once. */
    private static final class PipeSink implements Sink {
        /** A pipe with room always takes this much without waiting. */
        private static final int PIECE = 4096;
        private static final int WAIT_MILLIS = 200;
        private final ParcelFileDescriptor end;
        private final StructPollfd[] room;

        PipeSink(ParcelFileDescriptor end) {
            this.end = end;
            StructPollfd fd = new StructPollfd();
            fd.fd = end.getFileDescriptor();
            fd.events = (short) OsConstants.POLLOUT;
            room = new StructPollfd[]{fd};
        }

        @Override public int offer(byte[] data, int from, int to) throws IOException {
            try {
                room[0].revents = 0;
                if (Os.poll(room, WAIT_MILLIS) <= 0) return 0;
                if ((room[0].revents & (OsConstants.POLLERR | OsConstants.POLLHUP)) != 0) return -1;
                return Os.write(end.getFileDescriptor(), data, from, Math.min(PIECE, to - from));
            } catch (ErrnoException failure) {
                if (failure.errno == OsConstants.EPIPE) return -1;
                if (failure.errno == OsConstants.EINTR || failure.errno == OsConstants.EAGAIN) return 0;
                throw new IOException(failure);
            }
        }

        @Override public void close() {
            closeQuietly(end);
        }
    }

    private static void closeQuietly(ParcelFileDescriptor end) {
        if (end == null) return;
        try {
            end.close();
        } catch (IOException ignored) {
            // Nothing is lost: the pipe only ever held a copy of the sound.
        }
    }

    /** One message in line or being read. Asked for, started and stopped on the main thread. */
    abstract static class Reading {
        final VoiceTextStore.Key key;
        final boolean secret;
        /** The AI service that reads it, or null when the phone does. */
        @Nullable final AssistantStore.Service service;
        /** The words so far. */
        String soFar = "";
        boolean started;

        Reading(VoiceTextStore.Key key, boolean secret, @Nullable AssistantStore.Service service) {
            this.key = key;
            this.secret = secret;
            this.service = service;
        }

        abstract void start();

        /** Stops it without an answer. */
        abstract void stop();
    }

    /** One message the person's AI service reads: its sound goes up once, and all the words come back together. */
    static final class ServiceJob extends Reading {
        private final File file;
        private final AssistantClient.Call call = new AssistantClient.Call();
        private final AtomicBoolean over = new AtomicBoolean();

        ServiceJob(VoiceTextStore.Key key, File file, AssistantStore.Service service) {
            super(key, false, service);
            this.file = file;
        }

        @Override void start() {
            started = true;
            Assistant.work.execute(this::run);
        }

        @Override void stop() {
            over.set(true);
            call.cancel();
        }

        private void run() {
            String words = "";
            String failure = errorText(0);
            try {
                AssistantSound sound = AssistantSound.of(file, over);
                if (over.get()) return;
                if (sound != null) {
                    words = AssistantClient.transcribe(service, sound, call);
                    failure = errorText(SpeechRecognizer.ERROR_NO_MATCH);
                }
            } catch (AssistantClient.Failed failed) {
                if (failed.why == AssistantClient.Why.CANCELLED) return;
                HookStatus.counted(FamilyNames.MESSAGE_MENU_REPEAT, failed.getMessage());
                failure = failed.saidOfSound();
            } catch (Throwable broken) {
                HookStatus.threw(FamilyNames.MESSAGE_MENU_REPEAT, "read as text by the service", broken);
            }
            String text = words.isEmpty() ? null : words;
            String why = failure;
            Utils.runOnMainThread(() -> {
                if (!over.get()) finished(this, text, why);
            });
        }
    }

    /**
     * One message being read: its sound decoded into the pipe on {@link #work}, and the recognizer on
     * the other end, whose pieces are joined in order. Everything it holds is let go when it ends,
     * fails, stands still or is stopped.
     */
    @TargetApi(FIRST_SDK)
    static final class Job extends Reading implements RecognitionListener {
        /** How long nothing may move, neither sound going in nor words coming out. */
        static final long STILL_MILLIS = 90_000;
        /** Silence after the sound, so the recognizer finishes the last word. */
        static final int TAIL_BYTES = VoicePcm.RATE * 2 * 4 / 5;

        private final Context context;
        private final File file;
        private final Handler main = new Handler(Looper.getMainLooper());
        private final AtomicBoolean over = new AtomicBoolean();
        private final Runnable check = this::check;
        private volatile long moved;
        private SpeechRecognizer recognizer;
        /** What the recognizer is asked for: the nearest language it has, once it turned the phone's own down. */
        @Nullable private final String nearest;
        private String language;
        /** Ours until the recognizer has its own copy. Closed sooner, it never gets the sound. */
        private ParcelFileDescriptor reading;

        Job(Context context, VoiceTextStore.Key key, File file, boolean secret) {
            this(context, key, file, secret, null);
        }

        private Job(Context context, VoiceTextStore.Key key, File file, boolean secret, @Nullable String nearest) {
            super(key, secret, null);
            this.context = context;
            this.file = file;
            this.nearest = nearest;
        }

        @Override void start() {
            started = true;
            moved = SystemClock.elapsedRealtime();
            Pipe pipe;
            try {
                pipe = pipes.open();
            } catch (Throwable failure) {
                fail("voice text pipe", failure);
                return;
            }
            reading = pipe.reading;
            try {
                recognizer = SpeechRecognizer.createOnDeviceSpeechRecognizer(context);
                recognizer.setRecognitionListener(this);
                language = nearest != null ? nearest : language(context);
                recognizer.startListening(session(language, pipe.reading));
                main.postDelayed(check, STILL_MILLIS);
                work.execute(() -> feed(pipe.writing));
            } catch (Throwable failure) {
                pipe.writing.close();
                fail("speech recognizer", failure);
            }
        }

        @Override void stop() {
            letGo();
        }

        private void feed(Sink sink) {
            long samples = -1;
            try {
                samples = VoiceDecoder.decode(file, (data, count) -> push(sink, data, count), over);
                if (samples > 0) push(sink, new byte[TAIL_BYTES], TAIL_BYTES);
            } catch (Throwable failure) {
                samples = -1;
                if (!over.get()) HookStatus.threw(FamilyNames.MESSAGE_MENU_REPEAT, "voice decode", failure);
            } finally {
                // The recognizer takes this as the end of the message.
                sink.close();
            }
            if (samples > 0 || over.get()) return;
            main.post(() -> end(null, errorText(0)));
        }

        /** Hands all of it over, waiting for the recognizer as long as this reading goes on. */
        private boolean push(Sink sink, byte[] data, int count) throws IOException {
            int from = 0;
            while (from < count) {
                if (over.get()) return false;
                int taken = sink.offer(data, from, count);
                if (taken < 0) return false;
                if (taken > 0) moved = SystemClock.elapsedRealtime();
                from += taken;
            }
            return true;
        }

        private void check() {
            if (over.get()) return;
            long still = SystemClock.elapsedRealtime() - moved;
            if (still < STILL_MILLIS) {
                main.postDelayed(check, STILL_MILLIS - still);
                return;
            }
            HookStatus.counted(FamilyNames.MESSAGE_MENU_REPEAT, "speech recognizer stood still");
            end(null, errorText(0));
        }

        private void fail(String what, Throwable failure) {
            HookStatus.threw(FamilyNames.MESSAGE_MENU_REPEAT, what, failure);
            end(null, errorText(0));
        }

        private void letGo() {
            if (over.getAndSet(true)) return;
            main.removeCallbacks(check);
            closeQuietly(reading);
            reading = null;
            if (recognizer == null) return;
            try {
                recognizer.destroy();
            } catch (Throwable failure) {
                HookStatus.threw(FamilyNames.MESSAGE_MENU_REPEAT, "speech recognizer close", failure);
            }
        }

        private void end(String text, String failure) {
            if (over.get()) return;
            letGo();
            finished(this, text, failure);
        }

        private void finish() {
            if (soFar.isEmpty()) end(null, errorText(SpeechRecognizer.ERROR_NO_MATCH));
            else end(soFar, null);
        }

        private void add(Bundle results) {
            moved = SystemClock.elapsedRealtime();
            List<String> heard = results == null ? null : results.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION);
            if (heard == null || heard.isEmpty() || TextUtils.isEmpty(heard.get(0))) return;
            String piece = heard.get(0).trim();
            if (piece.isEmpty()) return;
            soFar = soFar.isEmpty() ? piece : soFar + " " + piece;
        }

        @Override public void onReadyForSpeech(Bundle params) {
            moved = SystemClock.elapsedRealtime();
            // The recognizer has its own copy now. With ours closed, a write fails once it lets go of that.
            closeQuietly(reading);
            reading = null;
        }

        @Override public void onSegmentResults(Bundle results) {
            if (over.get()) return;
            add(results);
            VoiceTextBubble.changed(key);
        }

        @Override public void onEndOfSegmentedSession() {
            finish();
        }

        @Override public void onResults(Bundle results) {
            if (over.get()) return;
            add(results);
            finish();
        }

        @Override public void onPartialResults(Bundle results) {
            moved = SystemClock.elapsedRealtime();
        }

        @Override public void onError(int error) {
            if (over.get()) return;
            HookStatus.counted(FamilyNames.MESSAGE_MENU_REPEAT, "speech recognizer error " + error);
            // The end of the sound can come back as "nothing more heard" once some words were.
            if (!soFar.isEmpty() && (error == SpeechRecognizer.ERROR_NO_MATCH || error == SpeechRecognizer.ERROR_SPEECH_TIMEOUT)) {
                finish();
                return;
            }
            if (error == SpeechRecognizer.ERROR_LANGUAGE_NOT_SUPPORTED && nearest == null && !picked()) {
                tryNearest();
                return;
            }
            if (error == SpeechRecognizer.ERROR_LANGUAGE_UNAVAILABLE) {
                download(context, SpeechRecognizer.createOnDeviceSpeechRecognizer(context), language);
            }
            end(null, errorText(error));
        }

        /** The phone's language isn't on the recognizer's list by that name, so the nearest one there reads the message. */
        private void tryNearest() {
            String unknown = errorText(SpeechRecognizer.ERROR_LANGUAGE_NOT_SUPPORTED);
            try {
                recognizer.destroy();
                recognizer = SpeechRecognizer.createOnDeviceSpeechRecognizer(context);
                recognizer.checkRecognitionSupport(session(language, null), context.getMainExecutor(), new RecognitionSupportCallback() {
                    @Override public void onSupportResult(RecognitionSupport support) {
                        if (over.get()) return;
                        String near = VoiceText.nearest(language, support.getInstalledOnDeviceLanguages(), languages(support));
                        if (near == null || near.equals(language)) {
                            end(null, unknown);
                            return;
                        }
                        HookStatus.counted(FamilyNames.MESSAGE_MENU_REPEAT, "read as text in the nearest language");
                        letGo();
                        // Its place in line goes to a new reading, since this one's sound has gone out already.
                        if (jobs.get(key) != Job.this) return;
                        jobs.put(key, new Job(context, key, file, secret, near));
                        next();
                    }

                    @Override public void onError(int error) {
                        end(null, unknown);
                    }
                });
            } catch (Throwable failure) {
                HookStatus.threw(FamilyNames.MESSAGE_MENU_REPEAT, "speech languages", failure);
                end(null, unknown);
            }
        }

        @Override public void onBeginningOfSpeech() {}
        @Override public void onRmsChanged(float rmsdB) {}
        @Override public void onBufferReceived(byte[] buffer) {}
        @Override public void onEndOfSpeech() {}
        @Override public void onEvent(int eventType, Bundle params) {}
    }

    static void clearForTests() {
        for (Reading job : new ArrayList<>(jobs.values())) job.stop();
        jobs.clear();
        failures.clear();
        if (asked != null) asked.done();
        pipes = PIPES;
    }

    /**
     * What Telegram's message is: {@link #VOICE}, {@link #ROUND}, or 0 for anything else, a
     * view-once one included. Replaced when patching.
     */
    public static int kind(Object message) { return 0; }

    /** Telegram's number for the message's sound, or 0 before it has one. Replaced when patching. */
    public static long sound(Object message) { return 0L; }

    /** The icon beside the item. Replaced when patching. */
    public static int icon() { return 0; }
}
