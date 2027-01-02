package dev.abotmaker.ramblerenhancements;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import android.Manifest;
import android.app.Application;
import android.content.Context;
import android.inputmethodservice.InputMethodService;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.net.NetworkInfo;
import android.os.Looper;
import android.text.Editable;
import android.view.inputmethod.BaseInputConnection;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputConnection;
import android.widget.EditText;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.Shadows;
import org.robolectric.annotation.Config;
import org.robolectric.shadows.ShadowConnectivityManager;
import org.robolectric.shadows.ShadowNetwork;
import org.robolectric.shadows.ShadowNetworkCapabilities;
import org.robolectric.shadows.ShadowNetworkInfo;
import org.robolectric.shadows.ShadowToast;

import java.io.File;
import java.io.RandomAccessFile;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

/** The course of an offline dictation, with the microphone and the model left out. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34, qualifiers = "en-rUS")
public class RamblerTinyAsrRuntimeTest {
    private Application context;
    private boolean savedFeature;
    private boolean savedTools;
    private String savedUiManagerField;
    private String savedGetState;
    private String savedContextField;
    private String savedAbort;
    private EditText editor;
    private FakeIme ime;
    private final List<RamblerTinyAsrRuntime.Part> parts =
            new ArrayList<RamblerTinyAsrRuntime.Part>();
    private final List<RamblerDictationHaptics.Cue> haptics =
            new ArrayList<RamblerDictationHaptics.Cue>();

    @Before
    public void setUp() throws Exception {
        context = RuntimeEnvironment.getApplication();
        savedFeature = RamblerDynamicConfig.FEATURE_LOCAL_TINYASR;
        savedUiManagerField = RamblerDynamicConfig.SPACEBAR_LP_AGENTIC_UI_MANAGER_FIELD;
        savedGetState = RamblerDynamicConfig.SPACEBAR_LP_UI_MANAGER_GET_STATE_METHOD;
        savedContextField = RamblerDynamicConfig.AGENTIC_CONTEXT_FIELD;
        savedAbort = RamblerDynamicConfig.SPACEBAR_LP_AGENTIC_ABORT_METHOD;
        savedTools = RamblerDynamicConfig.FEATURE_PRODUCTIVITY_TOOLS;
        RamblerDynamicConfig.FEATURE_LOCAL_TINYASR = true;
        RamblerDynamicConfig.FEATURE_PRODUCTIVITY_TOOLS = true;
        RamblerDynamicConfig.SPACEBAR_LP_AGENTIC_UI_MANAGER_FIELD = "c";
        RamblerDynamicConfig.SPACEBAR_LP_UI_MANAGER_GET_STATE_METHOD = "h";
        RamblerDynamicConfig.AGENTIC_CONTEXT_FIELD = "b";
        Shadows.shadowOf(context).grantPermissions(Manifest.permission.RECORD_AUDIO);
        install("en-es-it-pt");
        RamblerEnhancementsSettings.writeVoiceEngine(
                context, RamblerEnhancementsSettings.VOICE_ENGINE_LOCAL);
        RamblerEnhancementsSettings.preferencesOrNull(context).edit()
                .putBoolean(RamblerEnhancementsSettings.PREF_KEY_DICTATION_HAPTICS_ENABLED, true)
                .commit();
        RamblerDictationHaptics.setObserverForTesting(haptics::add);
        RamblerTinyAsrRuntime.resetForTesting(parts::add);
        editor = new EditText(context);
        ime = new FakeIme(editor);
        openField();
    }

    @After
    public void tearDown() {
        RamblerTinyAsrRuntime.resetForTesting(null);
        RamblerDictationHaptics.setObserverForTesting(null);
        RamblerDynamicConfig.FEATURE_LOCAL_TINYASR = savedFeature;
        RamblerDynamicConfig.FEATURE_PRODUCTIVITY_TOOLS = savedTools;
        RamblerDynamicConfig.SPACEBAR_LP_AGENTIC_UI_MANAGER_FIELD = savedUiManagerField;
        RamblerDynamicConfig.SPACEBAR_LP_UI_MANAGER_GET_STATE_METHOD = savedGetState;
        RamblerDynamicConfig.AGENTIC_CONTEXT_FIELD = savedContextField;
        RamblerDynamicConfig.SPACEBAR_LP_AGENTIC_ABORT_METHOD = savedAbort;
        for (File f : RamblerTinyAsrModels.modelsDir(context).listFiles()) {
            f.delete();
        }
        RamblerEnhancementsSettings.preferencesOrNull(context).edit().clear().commit();
    }

    private void install(String packId) throws Exception {
        File dir = RamblerTinyAsrModels.modelsDir(context);
        dir.mkdirs();
        setSize(RamblerTinyAsrModels.vadFile(context), 200_000);
        setSize(RamblerTinyAsrModels.packFile(
                context, RamblerTinyAsrModels.findPackById(packId)), 2_000_000);
    }

    private static void setSize(File file, long size) throws Exception {
        try (RandomAccessFile f = new RandomAccessFile(file, "rw")) {
            f.setLength(size);
        }
    }

    private void openField() {
        EditorInfo info = new EditorInfo();
        info.packageName = "com.example.chat";
        RamblerPostDictationByok.onImeStartInputView(ime, info);
    }

    private void toggle() {
        RamblerTinyAsrRuntime.toggle(context);
    }

    private void heard(String words) {
        RamblerTinyAsrRuntime.onPartDone(parts.get(parts.size() - 1), words);
    }

    private static RamblerTinyAsrRuntime.State state() {
        return RamblerTinyAsrRuntime.getState();
    }

    @Test
    public void startingAndFinishingInsertsTheWords() {
        toggle();
        assertEquals(RamblerTinyAsrRuntime.State.LISTENING, state());
        toggle();
        assertEquals(RamblerTinyAsrRuntime.State.FINISHING, state());
        heard("Hello there.");

        assertEquals(RamblerTinyAsrRuntime.State.IDLE, state());
        assertEquals("Hello there.", editor.getText().toString());
        assertEquals(
                List.of(RamblerDictationHaptics.Cue.START, RamblerDictationHaptics.Cue.STOP),
                haptics);
    }

    @Test
    public void pausingKeepsTheWordsAndCarriesOn() {
        toggle();
        RamblerTinyAsrRuntime.pauseListening();
        heard("First part.");
        assertEquals(RamblerTinyAsrRuntime.State.PAUSED, state());
        assertEquals("", editor.getText().toString());
        assertEquals(
                List.of(RamblerDictationHaptics.Cue.START, RamblerDictationHaptics.Cue.PAUSE),
                haptics);

        toggle();
        assertEquals("First part.", parts.get(1).earlierWords);
        toggle();
        heard("Second part.");
        assertEquals("First part. Second part.", editor.getText().toString());
    }

    @Test
    public void closingTheKeyboardKeepsTheWordsForLater() {
        toggle();
        RamblerPostDictationByok.onImeFinishInputView();
        assertFalse(parts.get(0).recording.get());
        heard("Don't lose me.");
        assertEquals(RamblerTinyAsrRuntime.State.PAUSED, state());
        assertEquals("", editor.getText().toString());

        openField();
        assertEquals(RamblerTinyAsrRuntime.State.PAUSED, state());
        RamblerTinyAsrRuntime.stopAndCommit();
        assertEquals("Don't lose me.", editor.getText().toString());
        assertEquals(RamblerTinyAsrRuntime.State.IDLE, state());
    }

    @Test
    public void closingTheKeyboardWithoutWordsLeavesNothingBehind() {
        toggle();
        RamblerPostDictationByok.onImeFinishInputView();
        heard("");
        openField();
        assertEquals(RamblerTinyAsrRuntime.State.IDLE, state());
    }

    @Test
    public void leavingWhileFinishingDoesNotTypeIntoTheNextTextBox() {
        toggle();
        toggle();
        RamblerPostDictationByok.onImeFinishInputView();
        openField();
        heard("For the other chat.");
        assertEquals(RamblerTinyAsrRuntime.State.PAUSED, state());
        assertEquals("", editor.getText().toString());
    }

    @Test
    public void rotatingThePhoneCarriesOnListening() {
        toggle();
        RamblerPostDictationByok.onImeFinishInputView();
        heard("Before.");
        RuntimeEnvironment.setQualifiers("+land");
        openField();
        assertEquals(RamblerTinyAsrRuntime.State.LISTENING, state());
        assertEquals("Before.", parts.get(1).earlierWords);
    }

    @Test
    public void wordsThatCannotBeInsertedAreKept() {
        ime.refuse = true;
        toggle();
        toggle();
        heard("Still here.");
        assertEquals(RamblerTinyAsrRuntime.State.PAUSED, state());

        ime.refuse = false;
        RamblerTinyAsrRuntime.stopAndCommit();
        assertEquals("Still here.", editor.getText().toString());
    }

    @Test
    public void cancellingDiscardsEverythingAndALateResultIsIgnored() {
        toggle();
        RamblerTinyAsrRuntime.cancelAndDiscard();
        assertEquals(RamblerTinyAsrRuntime.State.IDLE, state());

        // Right away again, while the cancelled part is still being wound down.
        toggle();
        RamblerTinyAsrRuntime.onPartDone(parts.get(0), "Cancelled words.");
        assertEquals(RamblerTinyAsrRuntime.State.LISTENING, state());
        toggle();
        heard("New words.");
        assertEquals("New words.", editor.getText().toString());
    }

    @Test
    public void startingAgainWhileFinishingIsNotSwallowed() {
        toggle();
        toggle();
        toggle();
        heard("One.");
        assertEquals("One.", editor.getText().toString());
        assertEquals(RamblerTinyAsrRuntime.State.LISTENING, state());
        assertEquals("", parts.get(1).earlierWords);
    }

    @Test
    public void minimizingTheKeyboardKeepsListening() {
        toggle();
        RamblerTinyAsrBar.switchSize(true);
        RamblerPostDictationByok.onImeFinishInputView();
        assertEquals(RamblerTinyAsrRuntime.State.LISTENING, state());
        openField();
        Shadows.shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(1_000));
        assertEquals(RamblerTinyAsrRuntime.State.LISTENING, state());
    }

    @Test
    public void closingTheKeyboardRightAfterMinimizingStillPauses() {
        toggle();
        RamblerTinyAsrBar.switchSize(true);
        RamblerPostDictationByok.onImeFinishInputView();
        Shadows.shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(1_000));
        heard("Kept.");
        assertEquals(RamblerTinyAsrRuntime.State.PAUSED, state());
        assertEquals("", editor.getText().toString());
    }

    @Test
    public void theWaveFollowsSpeechAndRestsInSteadyNoise() {
        RamblerTinyAsrRuntime.SpeechLevel level = new RamblerTinyAsrRuntime.SpeechLevel();
        short[] quiet = tone(60);
        for (int i = 0; i < 200; i++) {
            level.next(quiet, quiet.length);
        }
        int resting = level.next(quiet, quiet.length);
        short[] speech = tone(3000);
        int talking = level.next(speech, speech.length);
        assertTrue("resting=" + resting, resting <= 25);
        assertEquals(100, talking);
        assertEquals(0, level.next(new short[512], 512));
        assertEquals(0, level.next(speech, 0));
    }

    private static short[] tone(int loudness) {
        short[] samples = new short[512];
        for (int i = 0; i < samples.length; i++) {
            samples[i] = (short) (loudness * Math.sin(i * 0.3));
        }
        return samples;
    }

    @Test
    public void aBusyMicrophoneAfterAPauseKeepsTheEarlierWords() {
        toggle();
        RamblerTinyAsrRuntime.pauseListening();
        heard("Earlier.");
        toggle();
        parts.get(1).failed = true;
        heard("");
        assertEquals(RamblerTinyAsrRuntime.State.PAUSED, state());
        RamblerTinyAsrRuntime.stopAndCommit();
        assertEquals("Earlier.", editor.getText().toString());
    }

    @Test
    public void hearingNothingSaysSo() {
        toggle();
        toggle();
        heard("  ");
        assertEquals("Didn't catch that. Try again.", ShadowToast.getTextOfLatestToast());
        assertEquals(RamblerTinyAsrRuntime.State.IDLE, state());
    }

    @Test
    public void doesNotListenWithoutABarToStopIt() {
        toggle();
        Shadows.shadowOf(Looper.getMainLooper()).idleFor(Duration.ofSeconds(2));
        assertEquals(RamblerTinyAsrRuntime.State.FINISHING, state());
        assertEquals("Open the full keyboard to dictate offline.",
                ShadowToast.getTextOfLatestToast());
    }

    @Test
    public void stopsAtTheMaximumLength() {
        toggle();
        RamblerTinyAsrRuntime.onMaxLengthReached(parts.get(0));
        heard("Long speech.");
        assertEquals("Long speech.", editor.getText().toString());
        assertTrue(RamblerTinyAsrRuntime.maxSeconds() > 0);
    }

    @Test
    public void aMissingLanguageIsNamedInsteadOfGuessed() {
        RamblerEnhancementsSettings.writeLocalAsrLanguage(context, "uk");
        toggle();
        assertEquals(RamblerTinyAsrRuntime.State.IDLE, state());
        assertTrue(parts.isEmpty());
        assertTrue(ShadowToast.getTextOfLatestToast().startsWith("Ukrainian isn't downloaded yet"));
    }

    @Test
    public void theMicButtonFollowsTheVoiceSetting() {
        FakeAgentic agentic = new FakeAgentic(context);
        assertTrue(RamblerSpacebarTrigger.maybeStartLocalDictation(agentic));
        assertEquals(RamblerTinyAsrRuntime.State.LISTENING, state());
        assertTrue(RamblerSpacebarTrigger.maybeStartLocalDictation(agentic));
        assertEquals(RamblerTinyAsrRuntime.State.FINISHING, state());
        heard("From the mic.");
        assertEquals("From the mic.", editor.getText().toString());

        RamblerEnhancementsSettings.writeVoiceEngine(
                context, RamblerEnhancementsSettings.VOICE_ENGINE_RAMBLER);
        assertFalse(RamblerSpacebarTrigger.maybeStartLocalDictation(agentic));
    }

    @Test
    public void automaticUsesThePhoneInAirplaneModeEvenWithAVpn() {
        RamblerEnhancementsSettings.writeVoiceEngine(
                context, RamblerEnhancementsSettings.VOICE_ENGINE_AUTO);
        ShadowConnectivityManager networks = Shadows.shadowOf(
                context.getSystemService(ConnectivityManager.class));
        networks.clearAllNetworks();
        // The active network's number is its type here.
        Network wifi = ShadowNetwork.newInstance(ConnectivityManager.TYPE_WIFI);
        Network vpn = ShadowNetwork.newInstance(ConnectivityManager.TYPE_VPN);
        networks.addNetwork(wifi, networkInfo(ConnectivityManager.TYPE_WIFI));
        networks.addNetwork(vpn, networkInfo(ConnectivityManager.TYPE_VPN));
        networks.setNetworkCapabilities(wifi, online(NetworkCapabilities.TRANSPORT_WIFI));
        networks.setNetworkCapabilities(vpn, online(NetworkCapabilities.TRANSPORT_VPN));
        networks.setActiveNetworkInfo(networkInfo(ConnectivityManager.TYPE_VPN));
        networks.setDefaultNetworkActive(true);
        assertTrue(RamblerTinyAsrRuntime.isNetworkOnline(context));
        assertFalse(RamblerSpacebarTrigger.maybeStartLocalDictation(new FakeAgentic(context)));

        networks.removeNetwork(wifi);
        assertFalse(RamblerTinyAsrRuntime.isNetworkOnline(context));
        assertTrue(RamblerSpacebarTrigger.maybeStartLocalDictation(new FakeAgentic(context)));
        assertEquals(RamblerTinyAsrRuntime.State.LISTENING, state());
    }

    @Test
    public void aVpnOverAnUnconfirmedConnectionIsOnline() {
        ShadowConnectivityManager networks = Shadows.shadowOf(
                context.getSystemService(ConnectivityManager.class));
        networks.clearAllNetworks();
        Network wifi = ShadowNetwork.newInstance(ConnectivityManager.TYPE_WIFI);
        Network vpn = ShadowNetwork.newInstance(ConnectivityManager.TYPE_VPN);
        networks.addNetwork(wifi, networkInfo(ConnectivityManager.TYPE_WIFI));
        networks.addNetwork(vpn, networkInfo(ConnectivityManager.TYPE_VPN));
        // Google can't be reached without the VPN, so Android doesn't call the Wi-Fi working.
        NetworkCapabilities blocked = online(NetworkCapabilities.TRANSPORT_WIFI);
        Shadows.shadowOf(blocked).removeCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED);
        networks.setNetworkCapabilities(wifi, blocked);
        networks.setNetworkCapabilities(vpn, online(NetworkCapabilities.TRANSPORT_VPN));
        networks.setActiveNetworkInfo(networkInfo(ConnectivityManager.TYPE_VPN));
        networks.setDefaultNetworkActive(true);
        assertTrue(RamblerTinyAsrRuntime.isNetworkOnline(context));

        networks.setActiveNetworkInfo(networkInfo(ConnectivityManager.TYPE_WIFI));
        assertFalse(RamblerTinyAsrRuntime.isNetworkOnline(context));
    }

    /** Text boxes on a web page: the keyboard is told about the new one, but not of leaving the old. */
    @Test
    public void wordsDoNotGoIntoAnotherTextBoxOfTheSamePage() {
        toggle();
        toggle();
        assertEquals(RamblerTinyAsrRuntime.State.FINISHING, state());
        EditorInfo password = new EditorInfo();
        password.packageName = "com.example.chat";
        password.inputType = 0x81;
        RamblerPostDictationByok.onImeStartInputView(ime, password);
        heard("Hello there.");
        assertEquals("", editor.getText().toString());
        assertEquals(RamblerTinyAsrRuntime.State.PAUSED, state());
    }

    @Test
    public void theSameTextBoxAgainKeepsListening() {
        toggle();
        openField();
        assertEquals(RamblerTinyAsrRuntime.State.LISTENING, state());
    }

    private static NetworkInfo networkInfo(int type) {
        return ShadowNetworkInfo.newInstance(NetworkInfo.DetailedState.CONNECTED, type, 0,
                true, NetworkInfo.State.CONNECTED);
    }

    private static NetworkCapabilities online(int transport) {
        NetworkCapabilities caps = ShadowNetworkCapabilities.newInstance();
        Shadows.shadowOf(caps).addTransportType(transport);
        Shadows.shadowOf(caps).addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET);
        Shadows.shadowOf(caps).addCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED);
        return caps;
    }

    @Test
    public void theMicButtonNeverInterruptsACloudDictation() {
        FakeAgentic agentic = new FakeAgentic(context);
        for (FakeState running : FakeState.values()) {
            if (running != FakeState.IDLING) {
                agentic.c.state = running;
                assertFalse(running.name(),
                        RamblerSpacebarTrigger.maybeStartLocalDictation(agentic));
            }
        }
        agentic.c.state = null;
        assertFalse(RamblerSpacebarTrigger.maybeStartLocalDictation(agentic));
        assertTrue(parts.isEmpty());
    }

    /** The error of a cloud dictation stays up, and used to send the next tap to Google's keyboard. */
    @Test
    public void theMicButtonStartsAfterACloudDictationFailed() {
        RamblerDynamicConfig.SPACEBAR_LP_AGENTIC_ABORT_METHOD = "y";
        FakeAgentic agentic = new FakeAgentic(context);
        for (FakeLeftover state : FakeLeftover.values()) {
            agentic.c.state = state;
            assertTrue(state.name(), RamblerSpacebarTrigger.maybeStartLocalDictation(agentic));
            assertEquals(RamblerTinyAsrRuntime.State.LISTENING, state());
            assertEquals("Rambler's own bar goes away", FakeState.IDLING, agentic.c.state);
            RamblerTinyAsrRuntime.resetForTesting(parts::add);
        }

        RamblerEnhancementsSettings.writeVoiceEngine(
                context, RamblerEnhancementsSettings.VOICE_ENGINE_RAMBLER);
        agentic.c.state = FakeLeftover.ERROR;
        assertFalse(RamblerSpacebarTrigger.maybeStartLocalDictation(agentic));
        assertEquals(FakeLeftover.ERROR, agentic.c.state);
    }

    @Test
    public void googlesVoiceKeyboardIsReplacedOnlyWhenThePhoneMayDictate() {
        for (FakeRecognizer type : FakeRecognizer.values()) {
            RamblerEnhancementsSettings.writeVoiceEngine(
                    context, RamblerEnhancementsSettings.VOICE_ENGINE_RAMBLER);
            assertFalse(RamblerSpacebarTrigger.maybeReplaceVoiceKeyboard(context, type));
        }
        assertFalse(RamblerSpacebarTrigger.maybeReplaceVoiceKeyboard(context, null));

        RamblerEnhancementsSettings.writeVoiceEngine(
                context, RamblerEnhancementsSettings.VOICE_ENGINE_AUTO);
        assertFalse("Google can be reached", RamblerSpacebarTrigger.maybeReplaceVoiceKeyboard(
                context, FakeRecognizer.NEW_S3));
        assertTrue(RamblerSpacebarTrigger.maybeReplaceVoiceKeyboard(
                context, FakeRecognizer.VOICE_IME));
        Shadows.shadowOf(android.os.Looper.getMainLooper()).idle();
        assertEquals(RamblerTinyAsrRuntime.State.LISTENING, state());

        // The plain mic stops what it started, even if Google can be reached again by then.
        assertTrue(RamblerSpacebarTrigger.maybeReplaceVoiceKeyboard(
                context, FakeRecognizer.NEW_S3));
        Shadows.shadowOf(android.os.Looper.getMainLooper()).idle();
        assertEquals(RamblerTinyAsrRuntime.State.FINISHING, state());
        heard("No internet.");
        assertEquals("No internet.", editor.getText().toString());
    }

    @Test
    public void googlesVoiceKeyboardStaysWithoutALanguageOrThePatch() {
        RamblerDynamicConfig.FEATURE_LOCAL_TINYASR = false;
        assertFalse(RamblerSpacebarTrigger.maybeReplaceVoiceKeyboard(
                context, FakeRecognizer.VOICE_IME));
        RamblerDynamicConfig.FEATURE_LOCAL_TINYASR = true;
        RamblerEnhancementsSettings.writeVoiceEngine(
                context, RamblerEnhancementsSettings.VOICE_ENGINE_AUTO);
        for (File f : RamblerTinyAsrModels.modelsDir(context).listFiles()) {
            f.delete();
        }
        assertFalse(RamblerSpacebarTrigger.maybeReplaceVoiceKeyboard(
                context, FakeRecognizer.VOICE_IME));
        Shadows.shadowOf(android.os.Looper.getMainLooper()).idle();
        assertTrue(parts.isEmpty());
    }

    @Test
    public void aTextBoxThatStartsVoiceTypingLeavesARunningDictationAlone() {
        toggle();
        RamblerSpacebarTrigger.onVoiceStartRequested("auto start voice");
        assertTrue(RamblerSpacebarTrigger.maybeReplaceVoiceKeyboard(
                context, FakeRecognizer.VOICE_IME));
        Shadows.shadowOf(android.os.Looper.getMainLooper()).idle();
        assertEquals(RamblerTinyAsrRuntime.State.LISTENING, state());

        // The reason counts for one request only.
        assertTrue(RamblerSpacebarTrigger.maybeReplaceVoiceKeyboard(
                context, FakeRecognizer.VOICE_IME));
        Shadows.shadowOf(android.os.Looper.getMainLooper()).idle();
        assertEquals(RamblerTinyAsrRuntime.State.FINISHING, state());
    }

    @Test
    public void askingTwiceAtOnceStartsOneDictation() {
        assertTrue(RamblerSpacebarTrigger.maybeReplaceVoiceKeyboard(
                context, FakeRecognizer.VOICE_IME));
        assertTrue(RamblerSpacebarTrigger.maybeReplaceVoiceKeyboard(
                context, FakeRecognizer.VOICE_IME));
        Shadows.shadowOf(android.os.Looper.getMainLooper()).idle();
        assertEquals(RamblerTinyAsrRuntime.State.LISTENING, state());
        assertEquals(1, parts.size());
    }

    @Test
    public void theVoiceKeyboardIsNotOpenedDirectlyEither() {
        assertNull(RamblerSpacebarTrigger.voiceKeyboardContext(context));
        Shadows.shadowOf(android.os.Looper.getMainLooper()).idle();
        assertEquals(RamblerTinyAsrRuntime.State.LISTENING, state());
        RamblerTinyAsrRuntime.resetForTesting(parts::add);

        RamblerEnhancementsSettings.writeVoiceEngine(
                context, RamblerEnhancementsSettings.VOICE_ENGINE_RAMBLER);
        assertEquals(context, RamblerSpacebarTrigger.voiceKeyboardContext(context));
        RamblerDynamicConfig.FEATURE_LOCAL_TINYASR = false;
        assertEquals(context, RamblerSpacebarTrigger.voiceKeyboardContext(context));
    }

    @Test
    public void aRunningCloudDictationIsNotCancelledForThePhone() throws Exception {
        java.lang.reflect.Field ref =
                RamblerSpacebarTrigger.class.getDeclaredField("agenticExtensionRef");
        ref.setAccessible(true);
        Object saved = ref.get(null);
        RamblerDynamicConfig.SPACEBAR_LP_AGENTIC_ABORT_METHOD = "y";
        FakeAgentic agentic = new FakeAgentic(context);
        ref.set(null, new java.lang.ref.WeakReference<Object>(agentic));
        try {
            for (FakeState running : FakeState.values()) {
                if (running == FakeState.IDLING) {
                    continue;
                }
                agentic.c.state = running;
                assertFalse(running.name(), RamblerSpacebarTrigger.maybeReplaceVoiceKeyboard(
                        context, FakeRecognizer.VOICE_IME));
                Shadows.shadowOf(android.os.Looper.getMainLooper()).idle();
                assertEquals(running, agentic.c.state);
            }
            assertTrue(parts.isEmpty());
            agentic.c.state = FakeLeftover.ERROR;
            assertTrue(RamblerSpacebarTrigger.maybeReplaceVoiceKeyboard(
                    context, FakeRecognizer.VOICE_IME));
            Shadows.shadowOf(android.os.Looper.getMainLooper()).idle();
            assertEquals(FakeState.IDLING, agentic.c.state);
            assertEquals(1, parts.size());
        } finally {
            ref.set(null, saved);
        }
    }

    private enum FakeRecognizer {
        NEW_S3, JETSON_LITE, VOICE_IME
    }

    private enum FakeLeftover {
        ERROR, POST_SESSION_NOTICE
    }

    private enum FakeState {
        IDLING, WAITING, LISTENING, PROCESSING, RETRYING
    }

    public static final class FakeUiManager {
        Object state = FakeState.IDLING;

        public Object h() {
            return state;
        }
    }

    public static final class FakeAgentic {
        final Context b;
        final FakeUiManager c = new FakeUiManager();

        FakeAgentic(Context context) {
            b = context;
        }

        public void y() {
            c.state = FakeState.IDLING;
        }
    }

    private static final class FakeIme extends InputMethodService {
        private final EditText editor;
        boolean refuse;

        FakeIme(EditText editor) {
            this.editor = editor;
        }

        @Override
        public InputConnection getCurrentInputConnection() {
            return refuse ? null : new BaseInputConnection(editor, true) {
                @Override
                public Editable getEditable() {
                    return editor.getEditableText();
                }
            };
        }

        @Override
        public EditorInfo getCurrentInputEditorInfo() {
            EditorInfo info = new EditorInfo();
            info.packageName = "com.example.chat";
            return info;
        }
    }
}
