package app.template.extension.micunblock;

import android.content.pm.PackageManager;
import android.content.res.Configuration;
import android.inputmethodservice.InputMethodService;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.util.Log;
import android.view.inputmethod.EditorInfo;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.lang.ref.WeakReference;
import java.lang.reflect.Method;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.ArrayDeque;
import java.util.Date;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicBoolean;

import rikka.shizuku.Shizuku;

/**
 * Unblocks the microphone (Android's "Microphone access" privacy toggle) when Gboard's voice typing
 * starts and blocks it again when it ends, by running {@code cmd sensor_privacy enable|disable}
 * through Shizuku.
 *
 * Two kinds of voice typing are handled:
 * - Standard: hooks in the voice key handler (onVoiceKey) and the "dictating state changed"
 *   callback (onDictating).
 * - Rambler (agentic dictation): it skips those hooks, but logs what it does, and Gboard can read
 *   its own log lines, so a logcat watcher reports them (see start()). Rambler's lifecycle is:
 *   onActivate -> (often an onDeactivate a second later, while the keyboard type switches) ->
 *   onVoiceStart -> onListeningStop / abortVoiceSession / onVoiceStop. The "deactivate" in the
 *   middle does NOT mean dictation is over, so the real session is tracked from onVoiceStart to
 *   onVoiceStop, and a deactivation only starts a grace period (AGENTIC_GRACE_MS) during which
 *   the microphone stays unblocked so the voice session that follows is not cut off.
 *
 * Each mode has its own flag, and one small tick loop (running only while something is active or
 * the microphone is still unblocked) decides what the microphone should be. That way one mode
 * ending can never block the microphone in the middle of the other one, a missed event is
 * corrected by the next tick, and a failed command is retried. Never throws into Gboard.
 *
 * Keyboard-drop recovery: rarely, a Rambler session that was re-started while the keyboard stayed
 * open is aborted ~0.55 s in by an input reload (log: onVoiceStart, then onStartInputView +
 * "InputContext cleared due to: RELOAD" + abortVoiceSession) and the whole keyboard drops. When
 * the window hides right after such an early abort, the keyboard is asked to show itself once
 * (requestShowSelf) so the user does not have to reopen it by hand. The guard is deliberately
 * narrow (abort within RECOVERY_MAX_VOICE_AGE_MS of voice start, window hidden within
 * RECOVERY_WINDOW_MS of the abort, once per abort) so a manual close is not fought outside that
 * exact pattern. Window shown/hidden, package and restarting flag are logged to identify what
 * reloads the input view.
 *
 * Diagnostic log: everything that happens (events, decisions, Shizuku results, Rambler's own log
 * lines) is kept in a small in-memory ring and written, a few seconds after the last change, to
 * /sdcard/.gboard-mic/mic-log.txt (a hidden folder) through Shizuku, so it can be opened and pasted.
 */
public final class MicUnblockRuntime {
    private static final String TAG = "MicUnblock";
    private static final String AGENTIC_TAG = "AgenticDictationExtension";

    /** Key code of Gboard's voice typing key (LAUNCH_VOICE_IME) and of STOP_VOICE_IME. */
    private static final int KEY_LAUNCH_VOICE = -10042;
    private static final int KEY_STOP_VOICE = -10066;

    /** If dictation never starts after the key was tapped, block the microphone again after this. */
    private static final long LAUNCH_TIMEOUT_MS = 20_000L;
    /** Wait a little after dictation ends so a quick restart does not flip the toggle twice. */
    private static final long REBLOCK_DELAY_MS = 1_500L;
    /** Safety net: a Rambler session whose "stop" line was missed is dropped after this. */
    private static final long AGENTIC_MAX_MS = 10 * 60_000L;
    /**
     * After Rambler logs "onDeactivate" the microphone is kept unblocked for this long: Rambler
     * deactivates itself while the keyboard type switches, right before onVoiceStart arrives.
     */
    private static final long AGENTIC_GRACE_MS = 8_000L;
    /**
     * After a Rambler session ends, keep the microphone unblocked this long. Re-blocking after
     * ~1.5 s meant a re-press found the mic blocked and the unblock toggle landed ~30 ms after
     * onVoiceStart, mid session-start; in the device logs those sessions aborted ~0.55 s later
     * with an input-view RELOAD that dropped the keyboard (3 of 4), while sessions that started
     * with the mic already unblocked never did. Holding the mic open across a dictation burst
     * removes that toggle. Closing the keyboard cuts the hold short (see onWindowHidden).
     */
    private static final long POST_VOICE_HOLD_MS = 90_000L;
    /** Keyboard still hidden this long after onWindowHidden: end the post-voice hold. */
    private static final long HIDE_HOLD_CUT_MS = 2_000L;

    /** Recovery only for sessions aborted this soon after onVoiceStart (the reload pattern). */
    private static final long RECOVERY_MAX_VOICE_AGE_MS = 2_000L;
    /** ...and only when the keyboard window hides this soon after that abort. */
    private static final long RECOVERY_WINDOW_MS = 2_000L;
    /** Let the hide settle briefly before asking the keyboard to show itself again. */
    private static final long RECOVERY_DELAY_MS = 150L;
    /** If the first requestShowSelf was swallowed by the hide, ask once more after this. */
    private static final long RECOVERY_RETRY_MS = 450L;

    private static final long TICK_MS = 1_000L;
    private static final long TICK_SLOW_MS = 10_000L;
    /** Stop retrying failed commands after this many in a row (the next keyboard event retries). */
    private static final int MAX_FAILS = 30;

    private static final long WATCHER_CHECK_MS = 30_000L;
    private static final long WATCHER_REPLY_MS = 3_000L;

    private static final int PERMISSION_REQUEST_CODE = 4217;

    private static final int UNBLOCKED = 0;
    private static final int BLOCKED = 1;
    /** Nothing was changed by us (or the last unblock failed), so the microphone is left alone. */
    private static final int UNKNOWN = -1;

    /** Hidden folder (the leading dot) on the sdcard, so the log never shows up in Downloads. */
    private static final String LOG_DIR = "/sdcard/.gboard-mic";
    private static final String LOG_FILE = LOG_DIR + "/mic-log.txt";
    /** Where older versions put the log: removed whenever the new one is written. */
    private static final String OLD_LOG_FILE = "/sdcard/Download/gboard-mic-log.txt";
    private static final int LOG_MAX_LINES = 700;
    private static final int LOG_MAX_LINE_CHARS = 220;
    private static final long LOG_FLUSH_DELAY_MS = 3_000L;
    private static final long LOG_RETRY_DELAY_MS = 15_000L;
    private static final int LOG_MAX_RETRIES = 20;

    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    // One thread, so unblock / block commands always run in the order they were requested.
    private static final ExecutorService EXEC = Executors.newSingleThreadExecutor();
    // Separate thread for the log file, so writing it never delays an unblock.
    private static final ExecutorService LOG_EXEC = Executors.newSingleThreadExecutor();

    private static final ArrayDeque<String> LOG_LINES = new ArrayDeque<>();
    private static final SimpleDateFormat LOG_TIME = new SimpleDateFormat("HH:mm:ss.SSS", Locale.US);
    private static final AtomicBoolean flushScheduled = new AtomicBoolean(false);
    private static int flushRetries; // LOG_EXEC thread only

    // Standard voice typing.
    private static volatile boolean dictating;
    private static volatile boolean launchPending;
    private static volatile long launchDeadline;
    // Rambler (set from its log lines).
    private static volatile boolean adActive;
    private static volatile long adSince;
    /** A Rambler voice session is running (onVoiceStart seen, onVoiceStop not yet). */
    private static volatile boolean adVoice;
    private static volatile long adVoiceSince;
    /** Keep the microphone unblocked until this time (after a Rambler deactivation). */
    private static volatile long adHoldUntil;

    // Keyboard-drop recovery + diagnostics.
    private static WeakReference<InputMethodService> service = new WeakReference<>(null);
    private static volatile boolean windowVisible;
    private static volatile String lastPackage;
    private static volatile long lastAbortAt;
    private static volatile long lastAbortVoiceAgeMs = -1L;
    /** The abort timestamp recovery already fired for, so it fires at most once per abort. */
    private static volatile long recoveredAbortAt;
    private static volatile long recoveryFiredAt;

    /** What we last asked the microphone toggle to be. */
    private static volatile int target = UNKNOWN;
    private static volatile int failStreak;

    // Main thread only.
    private static long idleSince;
    private static long lastWatcherCheck;
    private static boolean startedOnce;

    // Log watcher.
    private static Thread watcherThread;
    private static volatile Process logProcess;
    private static volatile long hbSeq;
    private static volatile long hbSeen;

    private static boolean permissionAsked;
    private static boolean listenerAdded;

    private static final Runnable FLUSH = () -> {
        flushScheduled.set(false);
        LOG_EXEC.execute(MicUnblockRuntime::writeLog);
    };

    private static final Runnable TICK = () -> {
        try {
            evaluate();
        } catch (Throwable t) {
            Log.w(TAG, "tick failed", t);
        }
        scheduleNextTick();
    };

    private MicUnblockRuntime() {
    }

    /**
     * Called (cheaply, repeatedly) from onStartInputView. Starts the Rambler log watcher, checks
     * now and then that it still receives lines, and re-runs the decision loop.
     */
    public static void start(Object receiver, EditorInfo info, boolean restarting) {
        try {
            if (receiver instanceof InputMethodService) {
                service = new WeakReference<>((InputMethodService) receiver);
            }
            if (info != null && info.packageName != null) {
                lastPackage = info.packageName;
            }
            windowVisible = true;
            if (!startedOnce) {
                startedOnce = true;
                rec("=== Gboard process started: pid=" + android.os.Process.myPid()
                        + ", sdk=" + android.os.Build.VERSION.SDK_INT + " ===");
            }
            startWatcher();
            checkWatcher();
            long now = SystemClock.elapsedRealtime();
            rec("keyboard shown: pkg=" + lastPackage + ", restarting=" + restarting
                    + ", orient=" + orientationName()
                    + ", want=" + wanted(now)
                    + ", mic=" + targetName() + ", rambler=" + adActive
                    + ", ramblerVoice=" + adVoice
                    + ", dictating=" + dictating
                    + ", watcherAlive=" + (watcherThread != null && watcherThread.isAlive()));
            if (recoveryFiredAt != 0L && now - recoveryFiredAt < 5_000L) {
                rec("recovery: keyboard is back (" + (now - recoveryFiredAt)
                        + " ms after requestShowSelf)");
                recoveryFiredAt = 0L;
            }
            kick();
        } catch (Throwable t) {
            Log.w(TAG, "start failed", t);
        }
    }

    /**
     * Hook in onWindowHidden: the keyboard window went away. If that happens right after a voice
     * session was aborted almost as soon as it started (the input-reload pattern), ask the
     * keyboard to show itself again, once. Any other hide (the user closing it, switching apps)
     * is left alone.
     */
    public static void onWindowHidden(Object receiver) {
        try {
            if (receiver instanceof InputMethodService) {
                service = new WeakReference<>((InputMethodService) receiver);
            }
            windowVisible = false;
            long now = SystemClock.elapsedRealtime();
            long sinceAbort = lastAbortAt == 0L ? -1L : now - lastAbortAt;
            long sinceVoiceStart = adVoiceSince == 0L ? -1L : now - adVoiceSince;
            rec("event: keyboard window hidden (pkg=" + lastPackage
                    + ", orient=" + orientationName()
                    + ", sinceVoiceStart=" + sinceVoiceStart + " ms"
                    + ", sinceAbort=" + sinceAbort + " ms"
                    + ", abortVoiceAge=" + lastAbortVoiceAgeMs + " ms"
                    + ", ramblerVoice=" + adVoice + ")");
            // The post-voice mic hold is for re-presses with the keyboard open. If the keyboard
            // stays hidden, the user closed it: end the hold so the mic re-blocks promptly.
            // A recovery flicker returns well inside this window and keeps the hold.
            MAIN.postDelayed(() -> {
                if (!windowVisible && adHoldUntil > SystemClock.elapsedRealtime()) {
                    adHoldUntil = 0L;
                    rec("event: keyboard stayed hidden, post-voice mic hold ended");
                    kick();
                }
            }, HIDE_HOLD_CUT_MS);
            boolean reloadPattern = lastAbortAt != 0L
                    && lastAbortVoiceAgeMs >= 0L
                    && lastAbortVoiceAgeMs <= RECOVERY_MAX_VOICE_AGE_MS
                    && sinceAbort >= 0L && sinceAbort <= RECOVERY_WINDOW_MS
                    && recoveredAbortAt != lastAbortAt;
            if (!reloadPattern) {
                return;
            }
            recoveredAbortAt = lastAbortAt;
            rec("recovery: keyboard dropped right after an aborted voice session, "
                    + "asking it to show itself again");
            scheduleRecovery(1, RECOVERY_DELAY_MS);
        } catch (Throwable t) {
            Log.w(TAG, "onWindowHidden failed", t);
        }
    }

    /**
     * Ask the keyboard to show itself again. The first ask goes out quickly so the drop is a
     * short flicker; if the system swallows it while the hide is still settling, one retry
     * follows. Never more than two asks per aborted session.
     */
    private static void scheduleRecovery(int attempt, long delayMs) {
        MAIN.postDelayed(() -> {
            try {
                if (windowVisible) {
                    if (attempt == 1) {
                        rec("recovery: keyboard already back, nothing to do");
                    }
                    return;
                }
                InputMethodService ime = service.get();
                if (ime == null) {
                    rec("recovery: no input service reference, cannot reopen");
                    return;
                }
                if (recoveryFiredAt == 0L) {
                    recoveryFiredAt = SystemClock.elapsedRealtime();
                }
                ime.requestShowSelf(0);
                rec("recovery: requestShowSelf sent (attempt " + attempt + ")");
                if (attempt == 1) {
                    scheduleRecovery(2, RECOVERY_RETRY_MS);
                }
            } catch (Throwable t) {
                rec("recovery: requestShowSelf failed: " + t);
                Log.w(TAG, "recovery failed", t);
            }
        }, delayMs);
    }

    private static String orientationName() {
        try {
            InputMethodService ime = service.get();
            if (ime == null) {
                return "?";
            }
            int orientation = ime.getResources().getConfiguration().orientation;
            return orientation == Configuration.ORIENTATION_LANDSCAPE ? "landscape"
                    : orientation == Configuration.ORIENTATION_PORTRAIT ? "portrait"
                    : String.valueOf(orientation);
        } catch (Throwable t) {
            return "?";
        }
    }

    /**
     * Lets other extension code (per-app language) leave a line in this log, but only when the
     * microphone patch itself is running, so an unselected mic patch stays completely silent.
     */
    public static void note(String message) {
        if (startedOnce) {
            rec(message);
        }
    }

    /** Hook in the handler of Gboard's key events: keyCode is the code of the pressed key. */
    public static void onVoiceKey(int keyCode) {
        try {
            if (keyCode == KEY_LAUNCH_VOICE) {
                rec("event: voice key (launch)");
                launchDeadline = SystemClock.elapsedRealtime() + LAUNCH_TIMEOUT_MS;
                launchPending = true;
                kick();
            } else if (keyCode == KEY_STOP_VOICE) {
                rec("event: voice key (stop)");
                launchPending = false;
                kick();
            }
        } catch (Throwable t) {
            Log.w(TAG, "onVoiceKey failed", t);
        }
    }

    /** Hook in Gboard's "dictating state changed" callback. */
    public static void onDictating(boolean on) {
        try {
            rec("event: dictating=" + on);
            dictating = on;
            if (on) {
                launchPending = false;
            }
            kick();
        } catch (Throwable t) {
            Log.w(TAG, "onDictating failed", t);
        }
    }

    private static void onAgenticActivated() {
        rec("event: rambler activated");
        adSince = SystemClock.elapsedRealtime();
        adActive = true;
        launchPending = false;
        kick();
    }

    private static void onAgenticDeactivated() {
        // The extension also logs its deactivation lines when the keyboard just reappears, so
        // only react to the ones that follow an activation.
        if (!adActive) {
            rec("event: rambler deactivation line ignored (was not active)");
            return;
        }
        // Rambler deactivates itself while the keyboard type switches, right before the voice
        // session starts. Do not drop the microphone now: keep it for a grace period, and let
        // onVoiceStart / onVoiceStop decide.
        rec("event: rambler deactivated (mic kept for " + AGENTIC_GRACE_MS + " ms)");
        adActive = false;
        adHoldUntil = SystemClock.elapsedRealtime() + AGENTIC_GRACE_MS;
        kick();
    }

    private static void onAgenticVoiceStart() {
        rec("event: rambler voice start");
        adVoiceSince = SystemClock.elapsedRealtime();
        adVoice = true;
        launchPending = false;
        kick();
    }

    private static void onAgenticVoiceStop(String why) {
        if (!adVoice) {
            rec("event: rambler " + why + " ignored (no voice session)");
            return;
        }
        long now = SystemClock.elapsedRealtime();
        long voiceAgeMs = adVoiceSince == 0L ? -1L : now - adVoiceSince;
        rec("event: rambler voice end (" + why + ", voiceAge=" + voiceAgeMs + " ms)");
        if ("abortVoiceSession".equals(why)) {
            // Remembered for the keyboard-drop recovery in onWindowHidden.
            lastAbortAt = now;
            lastAbortVoiceAgeMs = voiceAgeMs;
        }
        adVoice = false;
        adActive = false;
        // Keep the mic unblocked across a dictation burst so a re-press does not toggle
        // sensor privacy mid session-start (see POST_VOICE_HOLD_MS).
        adHoldUntil = now + POST_VOICE_HOLD_MS;
        rec("event: mic kept unblocked for " + POST_VOICE_HOLD_MS + " ms after voice end");
        kick();
    }

    private static String targetName() {
        int t = target;
        return t == UNBLOCKED ? "unblocked" : (t == BLOCKED ? "blocked-by-us" : "untouched");
    }

    // ---- decision loop (main thread) ----

    private static boolean wanted(long now) {
        return dictating
                || (adActive && now - adSince < AGENTIC_MAX_MS)
                || (adVoice && now - adVoiceSince < AGENTIC_MAX_MS)
                || now < adHoldUntil
                || (launchPending && now < launchDeadline);
    }

    /** Runs the decision now and keeps it running while there is something to do. */
    private static void kick() {
        failStreak = 0;
        MAIN.removeCallbacks(TICK);
        MAIN.post(TICK);
    }

    private static void scheduleNextTick() {
        int fails = failStreak;
        if (fails > MAX_FAILS) {
            return;
        }
        if (wanted(SystemClock.elapsedRealtime()) || target == UNBLOCKED) {
            MAIN.removeCallbacks(TICK);
            MAIN.postDelayed(TICK, fails > 0 ? TICK_SLOW_MS : TICK_MS);
        }
    }

    private static void evaluate() {
        long now = SystemClock.elapsedRealtime();
        if (wanted(now)) {
            idleSince = 0L;
            if (target != UNBLOCKED) {
                rec("decision: unblock (mic=" + targetName() + ")");
                enqueue(false);
            }
            return;
        }
        if (target != UNBLOCKED) {
            idleSince = 0L;
            return;
        }
        // Nobody needs the microphone any more: block it again after a short grace period.
        if (idleSince == 0L) {
            idleSince = now;
        } else if (now - idleSince >= REBLOCK_DELAY_MS) {
            idleSince = 0L;
            rec("decision: block again (nobody needs the mic)");
            enqueue(true);
        }
    }

    private static void enqueue(final boolean block) {
        target = block ? BLOCKED : UNBLOCKED;
        EXEC.execute(() -> {
            boolean ok = false;
            try {
                ok = setBlocked(block);
            } catch (Throwable t) {
                rec((block ? "block" : "unblock") + " threw: " + t);
                Log.w(TAG, "command failed", t);
            }
            if (ok) {
                failStreak = 0;
            } else {
                failStreak++;
                // A failed block leaves the microphone unblocked, so the loop keeps trying.
                target = block ? UNBLOCKED : UNKNOWN;
                rec((block ? "block" : "unblock") + " FAILED (fails in a row: " + failStreak + ")");
            }
        });
    }

    private static java.lang.Process shizukuProcess(String[] cmd) throws Exception {
        // Shizuku.newProcess is private in the 13.x API, but still works through reflection.
        Method newProcess = Shizuku.class.getDeclaredMethod(
                "newProcess", String[].class, String[].class, String.class);
        newProcess.setAccessible(true);
        return (java.lang.Process) newProcess.invoke(null, cmd, null, null);
    }

    /** Returns true when the command ran. Asks Shizuku for permission the first time. */
    private static boolean setBlocked(boolean block) throws Exception {
        String what = block ? "block" : "unblock";
        if (!Shizuku.pingBinder() || Shizuku.isPreV11()) {
            rec(what + ": Shizuku is not running (no binder)");
            return false;
        }
        if (Shizuku.checkSelfPermission() != PackageManager.PERMISSION_GRANTED) {
            rec(what + ": Shizuku permission not granted" + (permissionAsked ? "" : ", asking now"));
            if (!permissionAsked) {
                permissionAsked = true;
                if (!listenerAdded) {
                    listenerAdded = true;
                    Shizuku.addRequestPermissionResultListener((code, result) -> {
                        if (code == PERMISSION_REQUEST_CODE
                                && result == PackageManager.PERMISSION_GRANTED) {
                            MAIN.post(MicUnblockRuntime::kick);
                        }
                    });
                }
                Shizuku.requestPermission(PERMISSION_REQUEST_CODE);
            }
            return false;
        }

        String[] cmd = {
                "cmd", "sensor_privacy", block ? "enable" : "disable",
                String.valueOf(android.os.Process.myUid() / 100000), "microphone"
        };
        long began = SystemClock.elapsedRealtime();
        java.lang.Process process = shizukuProcess(cmd);
        int exit = process.waitFor();
        rec(what + " microphone: exit=" + exit + ", took "
                + (SystemClock.elapsedRealtime() - began) + " ms");
        return exit == 0;
    }

    // ---- Rambler log watcher ----

    private static void startWatcher() {
        synchronized (MicUnblockRuntime.class) {
            if (watcherThread != null && watcherThread.isAlive()) {
                return;
            }
            Thread thread = new Thread(MicUnblockRuntime::watchLog, "MicUnblockLog");
            thread.setDaemon(true);
            watcherThread = thread;
            // A fresh watcher needs a moment before it can echo a heartbeat.
            lastWatcherCheck = SystemClock.elapsedRealtime();
            rec("log watcher: starting thread");
            thread.start();
        }
    }

    /**
     * Logcat can silently stop delivering lines. Now and then (only when the keyboard shows) log a
     * heartbeat line through the same filter: if the watcher does not see it, restart logcat.
     */
    private static void checkWatcher() {
        long now = SystemClock.elapsedRealtime();
        if (now - lastWatcherCheck < WATCHER_CHECK_MS) {
            return;
        }
        lastWatcherCheck = now;
        final long seq = hbSeq + 1L;
        hbSeq = seq;
        Log.i(TAG, "heartbeat " + seq);
        MAIN.postDelayed(() -> {
            if (hbSeen < seq) {
                rec("log watcher: heartbeat " + seq + " not seen, restarting logcat");
                Log.w(TAG, "log watcher is silent, restarting logcat");
                Process p = logProcess;
                if (p != null) {
                    p.destroy();
                }
            } else {
                rec("log watcher: heartbeat " + seq + " ok");
            }
        }, WATCHER_REPLY_MS);
    }

    private static void watchLog() {
        while (true) {
            Process process = null;
            long pause = 500L;
            long started = SystemClock.elapsedRealtime();
            try {
                // AgenticDictationExtension at every level (in case its lines are not Info), plus
                // our own Info lines for the heartbeat.
                process = new ProcessBuilder(
                        "logcat", "-T", "1", "-v", "brief",
                        AGENTIC_TAG + ":V", TAG + ":I", "*:S")
                        .redirectErrorStream(true)
                        .start();
                logProcess = process;
                rec("log watcher: logcat started");
                // logcat first replays the last line of the buffer: ignore the first line when it
                // arrives right away, so an old activation does not unblock the microphone.
                long replayUntil = SystemClock.elapsedRealtime() + 1_000L;
                boolean first = true;
                BufferedReader reader = new BufferedReader(
                        new InputStreamReader(process.getInputStream()));
                String line;
                while ((line = reader.readLine()) != null) {
                    if (first) {
                        first = false;
                        if (SystemClock.elapsedRealtime() < replayUntil) {
                            rec("log watcher: first line ignored (replay): " + line);
                            continue;
                        }
                    }
                    onLogLine(line);
                }
                rec("log watcher: logcat ended after "
                        + (SystemClock.elapsedRealtime() - started) + " ms");
            } catch (Throwable t) {
                rec("log watcher failed: " + t);
                Log.w(TAG, "log watcher failed", t);
                pause = 30_000L;
            } finally {
                if (process != null) {
                    process.destroy();
                }
            }
            if (SystemClock.elapsedRealtime() - started < 5_000L) {
                // logcat exits right away (blocked, or not available): do not spin.
                pause = Math.max(pause, 30_000L);
            }
            try {
                Thread.sleep(pause);
            } catch (InterruptedException e) {
                return;
            }
        }
    }

    private static void onLogLine(String line) {
        try {
            if (line.contains(AGENTIC_TAG)) {
                // Rambler's own lines, as they arrive (they show what it logs on each tap).
                rec("rambler log: " + line);
                if (line.contains("onVoiceStart")) {
                    onAgenticVoiceStart();
                } else if (line.contains("onVoiceStop")) {
                    onAgenticVoiceStop("onVoiceStop");
                } else if (line.contains("onListeningStop")) {
                    onAgenticVoiceStop("onListeningStop");
                } else if (line.contains("abortVoiceSession")) {
                    // Ends a running voice session; otherwise it is only noise.
                    onAgenticVoiceStop("abortVoiceSession");
                } else if (line.contains("onActivate: activating")) {
                    onAgenticActivated();
                } else if (line.contains("onDeactivate")) {
                    onAgenticDeactivated();
                }
            } else {
                int at = line.indexOf("heartbeat ");
                if (at >= 0 && line.contains(TAG)) {
                    long seq = Long.parseLong(line.substring(at + "heartbeat ".length()).trim());
                    if (seq > hbSeen) {
                        hbSeen = seq;
                    }
                }
            }
        } catch (Throwable t) {
            Log.w(TAG, "onLogLine failed", t);
        }
    }

    // ---- diagnostic log file ----

    /**
     * Adds one line to the in-memory ring. It is deliberately NOT sent to logcat: Rambler's own
     * lines are copied into it, and the watcher would read them back as new activations.
     */
    private static void rec(String message) {
        try {
            String text = message;
            if (text.length() > LOG_MAX_LINE_CHARS) {
                text = text.substring(0, LOG_MAX_LINE_CHARS) + "...";
            }
            synchronized (LOG_LINES) {
                LOG_LINES.addLast(LOG_TIME.format(new Date()) + " " + text);
                while (LOG_LINES.size() > LOG_MAX_LINES) {
                    LOG_LINES.removeFirst();
                }
            }
            if (flushScheduled.compareAndSet(false, true)) {
                MAIN.postDelayed(FLUSH, LOG_FLUSH_DELAY_MS);
            }
        } catch (Throwable ignored) {
            // The log must never break anything.
        }
    }

    /** Writes the ring to LOG_FILE through Shizuku (shell can write to /sdcard/Download). */
    private static void writeLog() {
        try {
            if (!Shizuku.pingBinder() || Shizuku.isPreV11()
                    || Shizuku.checkSelfPermission() != PackageManager.PERMISSION_GRANTED) {
                // Try again later; the lines stay in the ring meanwhile.
                if (flushRetries++ < LOG_MAX_RETRIES
                        && flushScheduled.compareAndSet(false, true)) {
                    MAIN.postDelayed(FLUSH, LOG_RETRY_DELAY_MS);
                }
                return;
            }
            flushRetries = 0;

            StringBuilder sb = new StringBuilder();
            sb.append("Gboard mic patch log (oldest first, last ")
                    .append(LOG_MAX_LINES).append(" lines)\n");
            synchronized (LOG_LINES) {
                for (String line : LOG_LINES) {
                    sb.append(line).append('\n');
                }
            }
            byte[] data = sb.toString().getBytes(StandardCharsets.UTF_8);

            java.lang.Process p = shizukuProcess(new String[]{"sh", "-c",
                    "mkdir -p " + LOG_DIR + " && cat > " + LOG_FILE + "; rm -f " + OLD_LOG_FILE});
            OutputStream out = p.getOutputStream();
            out.write(data);
            out.close();
            int exit = p.waitFor();
            if (exit != 0) {
                Log.w(TAG, "writing the log file failed, exit=" + exit);
            }
        } catch (Throwable t) {
            Log.w(TAG, "writeLog failed", t);
        }
    }
}
