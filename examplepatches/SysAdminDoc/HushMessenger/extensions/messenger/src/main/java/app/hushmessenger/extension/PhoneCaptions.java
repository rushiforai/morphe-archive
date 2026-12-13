package app.hushmessenger.extension;

import android.annotation.TargetApi;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ResolveInfo;
import android.icu.util.ULocale;
import android.media.AudioAttributes;
import android.media.AudioFormat;
import android.os.Build;
import android.os.Bundle;
import android.os.CancellationSignal;
import android.os.Handler;
import android.os.Looper;
import android.os.ParcelFileDescriptor;
import android.speech.RecognitionListener;
import android.speech.RecognitionService;
import android.speech.RecognitionSupport;
import android.speech.RecognitionSupportCallback;
import android.speech.RecognizerIntent;
import android.speech.SpeechRecognizer;
import android.speech.tts.TextToSpeech;
import android.speech.tts.UtteranceProgressListener;
import android.system.ErrnoException;
import android.system.Os;
import android.system.OsConstants;
import android.system.StructPollfd;
import android.view.translation.TranslationCapability;
import android.view.translation.TranslationContext;
import android.view.translation.TranslationManager;
import android.view.translation.TranslationRequest;
import android.view.translation.TranslationRequestValue;
import android.view.translation.TranslationResponse;
import android.view.translation.TranslationSpec;
import android.view.translation.Translator;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.Executor;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.IntConsumer;

/**
 * The phone's own speech pieces for live captions, all on-device: the recognizer Android 13 lets an app feed from a
 * pipe, the system translator and text to speech. Only CallCaptions loads this, and only from Android 13.
 */
@TargetApi(33)
final class PhoneCaptions implements CallCaptions.Parts {
    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static final Executor ON_MAIN = MAIN::post;
    /** A translator that hasn't answered by now never will. */
    private static final long TRANSLATOR_WAIT_MILLIS = 15000;

    /**
     * For a language the phone's default recognizer turned down, the recognizer app that took it instead (#244): the
     * language, the app's service and the tag that app knows the language by, one to a line. It names an app on this
     * phone, so saved choices leave it out.
     */
    static final String RECOGNIZER = "call_captions_recognizer";
    /** Another recognizer app that hasn't said which languages it has by now is passed over. */
    static final long ELSEWHERE_MILLIS = 3000;

    @Override public CallCaptions.Listening listen(Context context, CallCaptions.Feed feed, String language) {
        Captioner captioner = new Captioner(context, feed, language);
        captioner.start();
        return captioner;
    }

    @Override public void translator(Context context, String from, String to, Consumer<CallCaptions.Translating> ready) {
        TranslationManager manager = context.getSystemService(TranslationManager.class);
        if (manager == null) {
            ready.accept(null);
            return;
        }
        AtomicBoolean answered = new AtomicBoolean();
        Runnable never = () -> {
            if (answered.compareAndSet(false, true)) ready.accept(null);
        };
        MAIN.postDelayed(never, TRANSLATOR_WAIT_MILLIS);
        TranslationContext wanted = new TranslationContext.Builder(spec(from), spec(to)).build();
        manager.createOnDeviceTranslator(wanted, ON_MAIN, made -> {
            MAIN.removeCallbacks(never);
            if (answered.compareAndSet(false, true)) ready.accept(made == null ? null : new Translation(made));
            else if (made != null) made.destroy();
        });
    }

    @Override public CallCaptions.Speaking voice(Context context, String language, boolean duck) {
        return new Voice(context, language, duck);
    }

    @Override public void heardLanguages(Context context, BiConsumer<List<String>, List<String>> ready) {
        if (!SpeechRecognizer.isOnDeviceRecognitionAvailable(context)) {
            ready.accept(null, null);
            return;
        }
        SpeechRecognizer checker = SpeechRecognizer.createOnDeviceSpeechRecognizer(context);
        Intent asking = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH)
            .putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
        checker.checkRecognitionSupport(asking, ON_MAIN, new RecognitionSupportCallback() {
            @Override public void onSupportResult(RecognitionSupport support) {
                checker.destroy();
                List<String> more = new ArrayList<>(support.getSupportedOnDeviceLanguages());
                for (String pending : support.getPendingOnDeviceLanguages()) if (!more.contains(pending)) more.add(pending);
                more.removeAll(support.getInstalledOnDeviceLanguages());
                ready.accept(new ArrayList<>(support.getInstalledOnDeviceLanguages()), more);
            }

            @Override public void onError(int error) {
                checker.destroy();
                ready.accept(null, null);
            }
        });
    }

    @Override public void shownLanguages(Context context, String from, Consumer<List<String>> ready) {
        TranslationManager manager = context.getSystemService(TranslationManager.class);
        if (manager == null) {
            ready.accept(Collections.emptyList());
            return;
        }
        // The system service answers this one on the calling thread, and it can take a while.
        new Thread(() -> {
            List<String> found = new ArrayList<>();
            try {
                for (TranslationCapability capability : manager.getOnDeviceTranslationCapabilities(TranslationSpec.DATA_FORMAT_TEXT,
                        TranslationSpec.DATA_FORMAT_TEXT)) {
                    if (capability.getState() == TranslationCapability.STATE_NOT_AVAILABLE) continue;
                    if (!CallCaptions.sameLanguage(capability.getSourceSpec().getLocale().toLanguageTag(), from)) continue;
                    String to = capability.getTargetSpec().getLocale().toLanguageTag();
                    if (!found.contains(to)) found.add(to);
                }
            } catch (RuntimeException error) {
                Settings.hookFailedPrivately(CallCaptions.KEY, "Couldn't list the phone's translations", error);
            }
            MAIN.post(() -> ready.accept(found));
        }, "HushCaptionLanguages").start();
    }

    @Override public void download(Context context, String language) {
        Elsewhere other = remembered(context, language);
        if (other == null && !SpeechRecognizer.isOnDeviceRecognitionAvailable(context)) return;
        SpeechRecognizer fetching;
        try {
            fetching = other == null ? SpeechRecognizer.createOnDeviceSpeechRecognizer(context)
                : SpeechRecognizer.createSpeechRecognizer(context, other.service);
        } catch (RuntimeException error) {
            Settings.hookFailedPrivately(CallCaptions.KEY, "Couldn't reach the recognizer for a download", error);
            return;
        }
        try {
            fetching.triggerModelDownload(recognizing(other == null ? language : other.tag));
        } catch (RuntimeException error) {
            Settings.hookFailedPrivately(CallCaptions.KEY, "Couldn't ask for the language's download", error);
        }
        // Letting go at once can cancel the request before the recognizer has it.
        MAIN.postDelayed(fetching::destroy, 10000);
    }

    /** A recognizer that hasn't turned a language down by now has taken it, and is only waiting for someone to talk. */
    static final long TRY_MILLIS = 4000;

    /**
     * Starts the session a call would start, on a pipe nothing is written to, and listens for the recognizer's answer
     * about the language (#244). The list the recognizer reports isn't the whole story, so this asks the way the call
     * will, and settings can say so before the call does.
     */
    @Override public void tryHearing(Context context, String language, IntConsumer answer) {
        if (!SpeechRecognizer.isOnDeviceRecognitionAvailable(context)) {
            lookElsewhere(context, language, answer);
            return;
        }
        trySession(context, null, language, heard -> {
            if (heard == CallCaptions.HEARS_NEVER) {
                lookElsewhere(context, language, answer);
                return;
            }
            // The phone's own recognizer does it, so an app found for it before steps aside.
            forget(language);
            answer.accept(heard);
        });
    }

    /**
     * The default recognizer turned [language] down, so the phone's other recognizer apps get asked (#244). One that has
     * it or can fetch it, and takes it the way a call asks, is saved for the language.
     */
    private static void lookElsewhere(Context context, String language, IntConsumer answer) {
        new Search(context, language, true, found -> {
            if (found == null) {
                answer.accept(CallCaptions.HEARS_NEVER);
                return;
            }
            remember(language, found);
            answer.accept(found.ready ? CallCaptions.HEARS : CallCaptions.HEARS_AFTER_DOWNLOAD);
        }).next();
    }

    /** Another recognizer app on the phone, the tag it knows a language by, and whether it has that language already. */
    static final class Elsewhere {
        final ComponentName service;
        final String tag;
        final boolean ready;

        Elsewhere(ComponentName service, String tag, boolean ready) {
            this.service = service;
            this.tag = tag;
            this.ready = ready;
        }
    }

    /**
     * Goes through the phone's recognizer apps one at a time (Samsung phones carry their own beside Google's) and hands
     * back the first that says it has the language on the phone or can fetch it, or null. Only what an app keeps on the
     * phone counts, so captions stay on the phone. With [trying] set, one also has to take the language when a session
     * asks for it, the way 0.32.0 checks the default recognizer before a pick is saved. On the main thread.
     */
    private static final class Search {
        private final Context context;
        private final String language;
        private final boolean trying;
        private final Consumer<Elsewhere> found;
        private final List<ComponentName> services;
        private int asked;

        Search(Context context, String language, boolean trying, Consumer<Elsewhere> found) {
            this.context = context;
            this.language = language;
            this.trying = trying;
            this.found = found;
            services = recognizers(context);
        }

        void next() {
            if (asked >= services.size()) {
                found.accept(null);
                return;
            }
            ComponentName service = services.get(asked++);
            SpeechRecognizer asking;
            try {
                asking = SpeechRecognizer.createSpeechRecognizer(context, service);
            } catch (RuntimeException error) {
                said(service, "couldn't be reached");
                next();
                return;
            }
            AtomicBoolean answered = new AtomicBoolean();
            Runnable[] waiting = new Runnable[1];
            Consumer<Elsewhere> done = match -> {
                if (!answered.compareAndSet(false, true)) return;
                MAIN.removeCallbacks(waiting[0]);
                asking.destroy();
                if (match == null) next();
                else if (!trying) found.accept(match);
                else trySession(context, service, match.tag, heard -> {
                    said(service, "answered a session in " + match.tag + " with " + heard);
                    if (heard == CallCaptions.HEARS_NEVER) next();
                    else found.accept(new Elsewhere(service, match.tag, match.ready && heard == CallCaptions.HEARS));
                });
            };
            waiting[0] = () -> {
                said(service, "didn't say which languages it has");
                done.accept(null);
            };
            MAIN.postDelayed(waiting[0], ELSEWHERE_MILLIS);
            try {
                asking.checkRecognitionSupport(recognizing(language), ON_MAIN, new RecognitionSupportCallback() {
                    @Override public void onSupportResult(RecognitionSupport support) {
                        String ready = matching(support.getInstalledOnDeviceLanguages(), language);
                        List<String> fetchable = new ArrayList<>(support.getPendingOnDeviceLanguages());
                        fetchable.addAll(support.getSupportedOnDeviceLanguages());
                        String later = ready != null ? null : matching(fetchable, language);
                        said(service, ready != null ? "has " + ready : later != null ? "can fetch " + later : "doesn't have " + language);
                        done.accept(ready != null ? new Elsewhere(service, ready, true) : later != null ? new Elsewhere(service, later, false) : null);
                    }

                    @Override public void onError(int error) {
                        said(service, "can't say which languages it has, error " + error);
                        done.accept(null);
                    }
                });
            } catch (RuntimeException error) {
                said(service, "couldn't be asked");
                done.accept(null);
            }
        }

        private static void said(ComponentName service, String what) {
            android.util.Log.i("HushMessenger", "call_captions: recognizer " + service.flattenToShortString() + " " + what);
        }
    }

    /**
     * The tag in [listed] for [language]: the same tag first, then the same language, so "fil" finds "fil-PH". Android
     * carries Tagalog as Filipino (#159), so an app that lists "tl" counts for it too.
     */
    static String matching(List<String> listed, String language) {
        if (listed == null || language == null) return null;
        for (String tag : listed) if (tag != null && tag.equalsIgnoreCase(language)) return tag;
        String wanted = baseLanguage(language);
        for (String tag : listed) if (tag != null && !tag.isEmpty() && baseLanguage(tag).equals(wanted)) return tag;
        return null;
    }

    private static String baseLanguage(String tag) {
        String base = Locale.forLanguageTag(tag).getLanguage();
        return "tl".equals(base) ? "fil" : base;
    }

    /** The app saved for [language] (#244), while it's still on the phone, or null. */
    static Elsewhere remembered(Context context, String language) {
        String saved = Settings.preferences == null ? null : Settings.preferences.getString(RECOGNIZER, null);
        if (saved == null || language == null) return null;
        String[] parts = saved.split("\n");
        if (parts.length != 3 || !parts[0].equalsIgnoreCase(language)) return null;
        ComponentName service = ComponentName.unflattenFromString(parts[1]);
        return service != null && recognizers(context).contains(service) ? new Elsewhere(service, parts[2], true) : null;
    }

    /** The phone's speech recognizer apps that Messenger can see, which the patch's manifest queries allow. */
    private static List<ComponentName> recognizers(Context context) {
        List<ComponentName> services = new ArrayList<>();
        try {
            for (ResolveInfo info : context.getPackageManager().queryIntentServices(new Intent(RecognitionService.SERVICE_INTERFACE), 0)) {
                if (info.serviceInfo == null) continue;
                ComponentName service = new ComponentName(info.serviceInfo.packageName, info.serviceInfo.name);
                if (!services.contains(service)) services.add(service);
            }
        } catch (RuntimeException error) {
            Settings.hookFailedPrivately(CallCaptions.KEY, "Couldn't list the phone's recognizer apps", error);
        }
        return services;
    }

    private static void remember(String language, Elsewhere found) {
        if (Settings.preferences == null) return;
        android.util.Log.i("HushMessenger", "call_captions: " + language + " goes to " + found.service.flattenToShortString() + " as " + found.tag);
        Settings.preferences.edit().putString(RECOGNIZER, language + "\n" + found.service.flattenToString() + "\n" + found.tag).apply();
    }

    private static void forget(String language) {
        String saved = Settings.preferences == null ? null : Settings.preferences.getString(RECOGNIZER, null);
        if (saved == null || !saved.split("\n")[0].equalsIgnoreCase(language)) return;
        Settings.preferences.edit().remove(RECOGNIZER).apply();
    }

    /**
     * Starts the session a call would start, through [service] or the default on-device recognizer when that's null, on
     * a pipe nothing is written to, and listens for the recognizer's answer about the language.
     */
    private static void trySession(Context context, ComponentName service, String language, IntConsumer answer) {
        ParcelFileDescriptor[] pipe;
        try {
            pipe = ParcelFileDescriptor.createPipe();
        } catch (IOException error) {
            answer.accept(CallCaptions.HEARS);
            return;
        }
        SpeechRecognizer trying;
        try {
            trying = service == null ? SpeechRecognizer.createOnDeviceSpeechRecognizer(context)
                : SpeechRecognizer.createSpeechRecognizer(context, service);
        } catch (RuntimeException error) {
            close(pipe[0]);
            close(pipe[1]);
            answer.accept(service == null ? CallCaptions.HEARS : CallCaptions.HEARS_NEVER);
            return;
        }
        AtomicBoolean answered = new AtomicBoolean();
        Runnable[] waiting = new Runnable[1];
        IntConsumer done = result -> {
            if (!answered.compareAndSet(false, true)) return;
            MAIN.removeCallbacks(waiting[0]);
            close(pipe[0]);
            close(pipe[1]);
            try {
                trying.cancel();
            } catch (RuntimeException ignored) {
                // Going anyway.
            }
            trying.destroy();
            answer.accept(result);
        };
        waiting[0] = () -> done.accept(CallCaptions.HEARS);
        trying.setRecognitionListener(new RecognitionListener() {
            @Override public void onReadyForSpeech(Bundle params) {}

            @Override public void onBeginningOfSpeech() {}

            @Override public void onRmsChanged(float rms) {}

            @Override public void onBufferReceived(byte[] buffer) {}

            @Override public void onEndOfSpeech() {}

            @Override public void onError(int error) {
                // Another app only counts once it's shown it would listen: anything but silence turns it down.
                boolean listened = service == null || error == SpeechRecognizer.ERROR_NO_MATCH || error == SpeechRecognizer.ERROR_SPEECH_TIMEOUT;
                done.accept(error == SpeechRecognizer.ERROR_LANGUAGE_NOT_SUPPORTED ? CallCaptions.HEARS_NEVER
                    : error == SpeechRecognizer.ERROR_LANGUAGE_UNAVAILABLE ? CallCaptions.HEARS_AFTER_DOWNLOAD
                    : listened ? CallCaptions.HEARS : CallCaptions.HEARS_NEVER);
            }

            @Override public void onResults(Bundle results) {
                done.accept(CallCaptions.HEARS);
            }

            @Override public void onPartialResults(Bundle results) {}

            @Override public void onEndOfSegmentedSession() {
                done.accept(CallCaptions.HEARS);
            }

            @Override public void onEvent(int type, Bundle params) {}
        });
        MAIN.postDelayed(waiting[0], TRY_MILLIS);
        try {
            trying.startListening(callSession(language, pipe[0]));
        } catch (RuntimeException error) {
            done.accept(service == null ? CallCaptions.HEARS : CallCaptions.HEARS_NEVER);
        }
    }

    /** What a call asks the recognizer for: one long segmented session on the call's sound, never the microphone. */
    static Intent callSession(String language, ParcelFileDescriptor reading) {
        return recognizing(language)
            .putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
            .putExtra(RecognizerIntent.EXTRA_PREFER_OFFLINE, true)
            .putExtra(RecognizerIntent.EXTRA_AUDIO_SOURCE, reading)
            .putExtra(RecognizerIntent.EXTRA_AUDIO_SOURCE_CHANNEL_COUNT, 1)
            .putExtra(RecognizerIntent.EXTRA_AUDIO_SOURCE_ENCODING, AudioFormat.ENCODING_PCM_16BIT)
            .putExtra(RecognizerIntent.EXTRA_AUDIO_SOURCE_SAMPLING_RATE, CallMix.RATE)
            .putExtra(RecognizerIntent.EXTRA_SEGMENTED_SESSION, RecognizerIntent.EXTRA_AUDIO_SOURCE);
    }

    /**
     * Has the recognizer tell which of [languages] they speak and switch to it (#311), all of them ones it has on the
     * phone. Balanced waits for a sure answer without holding captions up for long.
     */
    @TargetApi(34)
    static Intent detect(Intent session, List<String> languages) {
        ArrayList<String> allowed = new ArrayList<>(languages);
        return session.putExtra(RecognizerIntent.EXTRA_ENABLE_LANGUAGE_DETECTION, true)
            .putStringArrayListExtra(RecognizerIntent.EXTRA_LANGUAGE_DETECTION_ALLOWED_LANGUAGES, allowed)
            .putExtra(RecognizerIntent.EXTRA_ENABLE_LANGUAGE_SWITCH, RecognizerIntent.LANGUAGE_SWITCH_BALANCED)
            .putStringArrayListExtra(RecognizerIntent.EXTRA_LANGUAGE_SWITCH_ALLOWED_LANGUAGES, allowed);
    }

    /**
     * The language the recognizer switched to, as the list has it, or null when it didn't switch. Detecting alone
     * doesn't change what it writes, so only a switch moves the captions' language.
     */
    @TargetApi(34)
    static String switchedTo(Bundle results, List<String> languages) {
        if (results.getInt(SpeechRecognizer.LANGUAGE_SWITCH_RESULT, SpeechRecognizer.LANGUAGE_SWITCH_RESULT_NOT_ATTEMPTED)
                != SpeechRecognizer.LANGUAGE_SWITCH_RESULT_SUCCEEDED) return null;
        String detected = results.getString(SpeechRecognizer.DETECTED_LANGUAGE);
        if (detected == null || detected.isEmpty()) return null;
        String listed = matching(languages, detected);
        return listed != null ? listed : detected;
    }

    private static TranslationSpec spec(String language) {
        return new TranslationSpec(ULocale.forLanguageTag(language), TranslationSpec.DATA_FORMAT_TEXT);
    }

    private static Intent recognizing(String language) {
        return new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH)
            .putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            .putExtra(RecognizerIntent.EXTRA_LANGUAGE, language);
    }

    private static void close(ParcelFileDescriptor fd) {
        if (fd == null) return;
        try {
            fd.close();
        } catch (IOException ignored) {
            // Already closed.
        }
    }

    /**
     * One recognizer for the call, fed from the pipe and run as one long segmented session after another. Everything
     * here happens on the main thread, where the recognizer reports.
     */
    private static final class Captioner implements RecognitionListener, CallCaptions.Listening {
        private static final int MOST_FAILURES = 5;
        private static final long RETRY_MILLIS = 500;
        private final Context context;
        private final CallCaptions.Feed feed;
        private final String language;
        private final Runnable again = this::session;
        private SpeechRecognizer recognizer;
        /** The recognizer app saved for this language (#244), or null for the phone's default on-device one. */
        private ComponentName service;
        /** The language as the recognizer knows it, which moves with the language it detects (#311). */
        private String tag;
        /** This session's read end, ours until the recognizer has its own copy. */
        private ParcelFileDescriptor reading;
        private int failures;
        private boolean ended, lookedElsewhere;

        Captioner(Context context, CallCaptions.Feed feed, String language) {
            this.context = context;
            this.feed = feed;
            this.language = language;
            this.tag = language;
        }

        void start() {
            Elsewhere saved = remembered(context, language);
            if (saved != null) use(saved.service, saved.tag);
            else if (SpeechRecognizer.isOnDeviceRecognitionAvailable(context)) use(null, language);
            else lookElsewhere("call_captions_no_recognizer");
        }

        private void use(ComponentName service, String tag) {
            this.service = service;
            this.tag = tag;
            try {
                recognizer = service == null ? SpeechRecognizer.createOnDeviceSpeechRecognizer(context)
                    : SpeechRecognizer.createSpeechRecognizer(context, service);
            } catch (RuntimeException error) {
                CallCaptions.stopped("call_captions_stopped", error);
                return;
            }
            recognizer.setRecognitionListener(this);
            if (service != null) android.util.Log.i("HushMessenger", "call_captions: listening through " + service.flattenToShortString() + " in " + tag);
            session();
        }

        /** The default recognizer can't do this language: the phone's other recognizer apps get one look (#244). */
        private void lookElsewhere(String why) {
            if (lookedElsewhere) {
                CallCaptions.stopped(why, null);
                return;
            }
            lookedElsewhere = true;
            new Search(context, language, false, found -> {
                if (ended) return;
                if (found == null) {
                    CallCaptions.stopped(why, null);
                    return;
                }
                remember(language, found);
                use(found.service, found.tag);
            }).next();
        }

        /** Lets the recognizer go without ending the call's captions. */
        private void drop() {
            if (recognizer == null) return;
            try {
                recognizer.cancel();
            } catch (RuntimeException ignored) {
                // Going anyway.
            }
            recognizer.destroy();
            recognizer = null;
        }

        private void session() {
            if (ended || recognizer == null) return;
            ParcelFileDescriptor[] pipe;
            try {
                pipe = ParcelFileDescriptor.createPipe();
            } catch (IOException error) {
                CallCaptions.stopped("call_captions_stopped", error);
                return;
            }
            close(reading);
            reading = pipe[0];
            feed.into(new PipeSink(pipe[1]));
            Intent intent = callSession(tag, pipe[0]);
            if (service == null && Build.VERSION.SDK_INT >= 34 && CallCaptions.detecting()) detect(intent, CallCaptions.detectLanguages());
            try {
                recognizer.startListening(intent);
            } catch (RuntimeException error) {
                failed(SpeechRecognizer.ERROR_CLIENT, error);
            }
        }

        private void later(long millis) {
            MAIN.removeCallbacks(again);
            if (!ended) MAIN.postDelayed(again, millis);
        }

        private void failed(int error, Throwable cause) {
            close(reading);
            reading = null;
            feed.into(null);
            if (ended) return;
            switch (error) {
                case SpeechRecognizer.ERROR_LANGUAGE_UNAVAILABLE:
                    // Not on the phone yet. Ask for it so a later call has it.
                    try {
                        recognizer.triggerModelDownload(recognizing(tag));
                    } catch (RuntimeException ignored) {
                        // Settings can still download it.
                    }
                    CallCaptions.stopped("call_captions_downloading", null);
                    return;
                case SpeechRecognizer.ERROR_LANGUAGE_NOT_SUPPORTED:
                    if (service != null) {
                        // The app saved for it turned it down after all, so the next call asks again.
                        forget(language);
                        CallCaptions.stopped("call_captions_unavailable", null);
                        return;
                    }
                    drop();
                    lookElsewhere("call_captions_unavailable");
                    return;
                case SpeechRecognizer.ERROR_NO_MATCH:
                case SpeechRecognizer.ERROR_SPEECH_TIMEOUT:
                    // Nobody talked for a while. That's a normal call.
                    later(0);
                    return;
                default:
                    if (++failures > MOST_FAILURES) {
                        CallCaptions.stopped("call_captions_stopped",
                            cause != null ? cause : new IllegalStateException("The recognizer failed " + failures + " times in a row, last error " + error));
                        return;
                    }
                    later(RETRY_MILLIS * failures);
            }
        }

        @Override public void end() {
            ended = true;
            MAIN.removeCallbacks(again);
            feed.into(null);
            close(reading);
            reading = null;
            drop();
        }

        @Override public void onReadyForSpeech(Bundle params) {
            // The recognizer holds its own copy now. Closing ours lets a write fail once it lets go.
            close(reading);
            reading = null;
        }

        @Override public void onBeginningOfSpeech() {}

        @Override public void onRmsChanged(float rms) {}

        @Override public void onBufferReceived(byte[] buffer) {}

        @Override public void onEndOfSpeech() {}

        @Override public void onError(int error) {
            failed(error, null);
        }

        @Override public void onPartialResults(Bundle results) {
            if (!ended) CallCaptions.partial(first(results));
        }

        @Override public void onSegmentResults(Bundle results) {
            if (ended) return;
            failures = 0;
            CallCaptions.finished(first(results));
        }

        @Override public void onResults(Bundle results) {
            if (ended) return;
            failures = 0;
            CallCaptions.finished(first(results));
            later(0);
        }

        @Override public void onEndOfSegmentedSession() {
            feed.into(null);
            later(0);
        }

        @Override public void onEvent(int type, Bundle params) {}

        /**
         * Android 14 and newer, with Detect the language on (#311). Once the recognizer has switched to the language it
         * heard, captions are translated from that one, and the next session starts in it.
         */
        @Override public void onLanguageDetection(Bundle results) {
            if (ended || results == null || Build.VERSION.SDK_INT < 34) return;
            String switched = switchedTo(results, CallCaptions.detectLanguages());
            if (switched == null || switched.equalsIgnoreCase(tag)) return;
            tag = switched;
            CallCaptions.spokenIn(switched);
        }

        private static String first(Bundle results) {
            List<String> heard = results == null ? null : results.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION);
            return heard == null || heard.isEmpty() ? "" : heard.get(0);
        }
    }

    /** The pipe's write end. A full pipe takes nothing, so the call's audio thread never waits on the recognizer. */
    static final class PipeSink implements CallCaptions.Sink {
        private final ParcelFileDescriptor writing;
        private final StructPollfd[] ready;

        PipeSink(ParcelFileDescriptor writing) {
            this.writing = writing;
            StructPollfd fd = new StructPollfd();
            fd.fd = writing.getFileDescriptor();
            fd.events = (short) OsConstants.POLLOUT;
            ready = new StructPollfd[] {fd};
        }

        @Override public int offer(byte[] data, int count) throws IOException {
            try {
                ready[0].revents = 0;
                if (Os.poll(ready, 0) <= 0) return 0;
                if ((ready[0].revents & (OsConstants.POLLERR | OsConstants.POLLHUP)) != 0) throw new IOException("The recognizer closed its end");
                return Os.write(writing.getFileDescriptor(), data, 0, count);
            } catch (ErrnoException error) {
                throw new IOException(error);
            }
        }

        @Override public void close() throws IOException {
            writing.close();
        }
    }

    private static final class Translation implements CallCaptions.Translating {
        private final Translator translator;

        Translation(Translator translator) {
            this.translator = translator;
        }

        @Override public void translate(String said, Consumer<String> done) {
            try {
                if (translator.isDestroyed()) {
                    done.accept(null);
                    return;
                }
                TranslationRequest request = new TranslationRequest.Builder()
                    .setTranslationRequestValues(Collections.singletonList(TranslationRequestValue.forText(said))).build();
                translator.translate(request, new CancellationSignal(), ON_MAIN, response -> done.accept(text(response)));
            } catch (RuntimeException error) {
                Settings.hookFailedPrivately(CallCaptions.KEY, "Couldn't translate a caption", error);
                done.accept(null);
            }
        }

        private static String text(TranslationResponse response) {
            if (response == null || response.getTranslationStatus() != TranslationResponse.TRANSLATION_STATUS_SUCCESS) return null;
            if (response.getTranslationResponseValues().size() == 0) return null;
            CharSequence text = response.getTranslationResponseValues().valueAt(0).getText();
            return text == null ? null : text.toString();
        }

        @Override public void close() {
            try {
                translator.destroy();
            } catch (RuntimeException ignored) {
                // Already gone.
            }
        }
    }

    /** Reads finished captions aloud on the call's audio path. A backlog is dropped for the newest line. */
    private static final class Voice implements CallCaptions.Speaking {
        private static final int MOST_WAITING = 3;
        private final boolean duck;
        private final String language;
        private final AtomicInteger pending = new AtomicInteger();
        private final List<String> early = new ArrayList<>();
        private final TextToSpeech speech;
        private boolean ready, closed;
        private int said;

        Voice(Context context, String language, boolean duck) {
            this.duck = duck;
            this.language = language;
            speech = new TextToSpeech(context, status -> MAIN.post(() -> started(status)));
        }

        private void started(int status) {
            if (closed) return;
            int language = status == TextToSpeech.SUCCESS ? speech.setLanguage(Locale.forLanguageTag(this.language)) : TextToSpeech.ERROR;
            if (language < TextToSpeech.LANG_AVAILABLE) {
                CallCaptions.note("call_captions_no_voice");
                close();
                return;
            }
            speech.setAudioAttributes(new AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_VOICE_COMMUNICATION)
                .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH).build());
            speech.setOnUtteranceProgressListener(new UtteranceProgressListener() {
                @Override public void onStart(String id) {}

                @Override public void onDone(String id) {
                    finished();
                }

                @Override public void onError(String id) {
                    finished();
                }

                @Override public void onStop(String id, boolean interrupted) {
                    finished();
                }
            });
            ready = true;
            for (String waiting : early) say(waiting);
            early.clear();
        }

        private void finished() {
            pending.updateAndGet(count -> Math.max(0, count - 1));
        }

        @Override public void say(String text) {
            if (closed || text == null || text.isEmpty()) return;
            if (!ready) {
                early.add(text);
                return;
            }
            int queue = pending.get() >= MOST_WAITING ? TextToSpeech.QUEUE_FLUSH : TextToSpeech.QUEUE_ADD;
            pending.incrementAndGet();
            if (speech.speak(text, queue, null, "hush_caption_" + said++) != TextToSpeech.SUCCESS) finished();
        }

        @Override public boolean ducking() {
            return duck && pending.get() > 0;
        }

        @Override public void close() {
            if (closed) return;
            closed = true;
            pending.set(0);
            early.clear();
            try {
                speech.stop();
                speech.shutdown();
            } catch (RuntimeException ignored) {
                // The engine went first.
            }
        }
    }
}
