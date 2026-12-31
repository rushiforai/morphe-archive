package app.geniusboard.extension;

import android.app.Activity;
import android.content.Context;
import android.inputmethodservice.InputMethodService;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.text.InputType;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputConnection;
import android.widget.TextView;
import android.widget.Toast;

import java.lang.ref.WeakReference;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicLong;

public final class GeniusBoardHook {
    private static final String TAG = "GeniusBoard";
    /** Enough to cover a long message; predictions are matched against this text. */
    private static final int TEXT_CHARS = 1000;
    /** Earlier requests may still be on their way while another one covers the latest text. */
    private static final int MAX_REQUESTS = 4;
    /** A request this old no longer holds back new ones; a lost connection can take much longer to give up. */
    private static final long SLOW_REQUEST_MS = 2_500L;
    private static final int BOUNDARY_DELAY_MS = 40;
    /** Fetching ahead stops here. ChatGPT refuses requests somewhere around 200 in half a minute. */
    private static final int MAX_PER_MINUTE = 120;
    /** Long enough for the screen to be read first. */
    private static final int STARTERS_DELAY_MS = 700;
    private static final long AHEAD_TTL_MS = 60_000L;
    private static final long RATE_LIMIT_PAUSE_MS = 10_000L;
    private static final String SOFT_KEY_VIEW = "com.google.android.libraries.inputmethod.widgets.SoftKeyView";

    private enum ActionType {
        COMPLETION,
        AUTOCORRECT,
        UNDO
    }

    private static final class CandidateAction {
        final ActionType type;
        final String displayText;
        final String text;
        /** COMPLETION: the whole text before the cursor once accepted. Otherwise the word being replaced. */
        final String original;

        CandidateAction(ActionType type, String displayText, String text, String original) {
            this.type = type;
            this.displayText = displayText;
            this.text = text;
            this.original = original;
        }
    }

    private static final class Ahead {
        final long atMs = SystemClock.elapsedRealtime();
        final GeniusBoardClient.SuggestResult result;

        Ahead(GeniusBoardClient.SuggestResult result) {
            this.result = result;
        }
    }

    private static final Handler MAIN_HANDLER = new Handler(Looper.getMainLooper());
    private static final ExecutorService EXECUTOR = Executors.newCachedThreadPool();
    private static final AtomicLong SESSION = new AtomicLong(0);
    private static final String GENIUS_PREF_KEY = "geniusboard_llm_settings";
    private static final Map<Object, CandidateAction> GENIUS_CANDIDATES =
            Collections.synchronizedMap(new WeakHashMap<>());

    private static WeakReference<InputMethodService> serviceRef = new WeakReference<>(null);
    private static WeakReference<View> candidatesHolderRef = new WeakReference<>(null);
    /** Gboard's object that switches the bar between suggestions and its toolbar. */
    private static WeakReference<Object> barControllerRef = new WeakReference<>(null);
    private static WeakReference<Activity> settingsActivityRef = new WeakReference<>(null);

    // Native Gboard reflection bridge (resolved dynamically at patch time)
    private static volatile boolean nativeBridgeReady = false;
    private static java.lang.reflect.Constructor<?> builderCtor;
    private static Method builderBuildMethod;
    private static Field fText;
    private static Field fContentDesc;
    private static Field fAutoCorrect;
    private static Field fRank;
    private static Field fPos;
    private static Method holderClearMethod;
    private static Method holderSetMethod;
    private static String holderClearMethodName;
    private static String holderSetMethodName;
    private static String controllerAppendMethodName;
    private static String controllerAvailableMethodName;

    private static volatile boolean applyingLlmCandidates = false;

    // Suggestion state, main thread only
    private static final SuggestionStore STORE = new SuggestionStore();
    /** Words whose correction the user undid; they are not corrected again. */
    private static final Set<String> KEPT_SPELLINGS = new HashSet<>();
    private static List<Object> stockCandidates = Collections.emptyList();
    /** What is in the bar when it holds AI suggestions, else empty. */
    private static List<String> shownKey = Collections.emptyList();
    /** Undo or "did you mean" chip, shown only while the text is exactly {@link #undoText}. */
    private static CandidateAction undoAction;
    private static String undoText;
    private static String textAfterAutoSpace;
    private static String waitingText;
    /** Start times of requests about typed text that have not been answered yet, oldest first. */
    private static final List<Long> ACTIVE = new ArrayList<>();
    private static boolean renderPosted = false;
    /** Texts being asked about now. */
    private static final Set<String> IN_FLIGHT = new HashSet<>();
    /** Answers for the text each shown suggestion leads to, so the next ones are there as soon as it is tapped. */
    private static final Map<String, Ahead> AHEAD = new HashMap<>();
    private static final Deque<Long> SENT_AT = new ArrayDeque<>();
    private static long pausedUntilMs = 0L;

    // Live telemetry shown in Settings UI
    private static volatile long lastSuccessWallMs = 0L;
    private static volatile long lastSuccessLatencyMs = 0L;
    private static volatile String lastSuccessModel = "";
    private static volatile String lastSuccessPreview = "";

    private static Runnable pendingDebounce;
    private static boolean sensitiveField = false;
    private static String lastText = "";
    private static String lastAutoCorrectedFrom = null;
    private static String lastAutoCorrectedTo = null;
    private static String lastTrailingDelimiter = "";

    private GeniusBoardHook() {}

    public static String getLastStatusSummary(Context ctx) {
        if (lastSuccessWallMs <= 0L) {
            return "No AI suggestions yet this session.";
        }
        long ageSec = Math.max(0L, (System.currentTimeMillis() - lastSuccessWallMs) / 1000L);
        String age = ageSec < 60 ? (ageSec + "s ago") : ((ageSec / 60) + "m ago");
        return "Last AI suggestion: " + age + " · " + lastSuccessLatencyMs + " ms · "
                + lastSuccessModel + " (" + lastSuccessPreview + ")";
    }

    public static void onServiceCreate(InputMethodService service, String nativeBindings) {
        serviceRef = new WeakReference<>(service);
        initNativeBridge(service, nativeBindings);
        Log.i(TAG, "GeniusBoard native hook initialized on " + service.getPackageName()
                + " bridgeReady=" + nativeBridgeReady);
    }

    private static void initNativeBridge(InputMethodService service, String nativeBindings) {
        if (nativeBindings == null || nativeBindings.isEmpty()) {
            Log.e(TAG, "Missing native bindings string");
            return;
        }
        try {
            String[] parts = nativeBindings.split("\\|");
            if (parts.length != 11) {
                Log.e(TAG, "Invalid native bindings count: " + parts.length);
                return;
            }
            String builderClassName = parts[0];
            String buildMethodName = parts[1];
            String textFieldName = parts[2];
            String contentDescFieldName = parts[3];
            String autoCorrectFieldName = parts[4];
            String rankFieldName = parts[5];
            String posFieldName = parts[6];
            holderClearMethodName = parts[7];
            holderSetMethodName = parts[8];
            controllerAppendMethodName = parts[9];
            controllerAvailableMethodName = parts[10];

            ClassLoader cl = service.getClassLoader();
            Class<?> builderClass = Class.forName(builderClassName, false, cl);
            builderCtor = builderClass.getDeclaredConstructor();
            builderCtor.setAccessible(true);

            builderBuildMethod = builderClass.getDeclaredMethod(buildMethodName);
            builderBuildMethod.setAccessible(true);

            fText = builderClass.getDeclaredField(textFieldName);
            fText.setAccessible(true);

            fContentDesc = builderClass.getDeclaredField(contentDescFieldName);
            fContentDesc.setAccessible(true);

            fAutoCorrect = builderClass.getDeclaredField(autoCorrectFieldName);
            fAutoCorrect.setAccessible(true);

            fRank = builderClass.getDeclaredField(rankFieldName);
            fRank.setAccessible(true);

            fPos = builderClass.getDeclaredField(posFieldName);
            fPos.setAccessible(true);

            holderClearMethod = null;
            holderSetMethod = null;
            nativeBridgeReady = true;
        } catch (Throwable t) {
            nativeBridgeReady = false;
            Log.e(TAG, "Failed to initialize native candidate bridge", t);
        }
    }

    private static boolean ensureHolderMethods(View holder) {
        if (holderClearMethod != null && holderSetMethod != null) return true;
        if (holder == null || holderClearMethodName == null || holderSetMethodName == null) return false;
        try {
            Class<?> cls = holder.getClass();
            Method clearM = cls.getDeclaredMethod(holderClearMethodName);
            clearM.setAccessible(true);
            Method setM = cls.getDeclaredMethod(holderSetMethodName, List.class);
            setM.setAccessible(true);
            holderClearMethod = clearM;
            holderSetMethod = setM;
            return true;
        } catch (Throwable t) {
            Log.e(TAG, "Failed to resolve holder methods", t);
            return false;
        }
    }

    /**
     * Called from LatinFixedCountCandidatesHolderView.appendCandidatesInternal(List, ArrayList).
     */
    public static void onStockCandidatesBound(View holder, List<?> candidates) {
        if (holder == null) return;
        candidatesHolderRef = new WeakReference<>(holder);
        if (applyingLlmCandidates || !nativeBridgeReady || sensitiveField) return;

        // Gboard just replaced whatever was in the bar with its own suggestions.
        stockCandidates = candidates == null ? Collections.emptyList() : new ArrayList<>(candidates);
        shownKey = Collections.emptyList();
        renderSoon();
    }

    /** Called when Gboard is about to put suggestions in the bar. */
    public static void onBarController(Object controller) {
        if (barControllerRef.get() != controller) barControllerRef = new WeakReference<>(controller);
    }

    /** Called when Gboard announces whether it has suggestions; without any it shows its toolbar instead. */
    public static void onStockAvailability(Object controller, boolean available) {
        onBarController(controller);
        if (available || applyingLlmCandidates) return;
        stockCandidates = Collections.emptyList();
        shownKey = Collections.emptyList();
        renderSoon();
    }

    private static void renderSoon() {
        if (renderPosted) return;
        renderPosted = true;
        MAIN_HANDLER.post(() -> {
            renderPosted = false;
            InputMethodService service = serviceRef.get();
            if (service == null || sensitiveField || !GeniusBoardConfig.isEnabled(service)) return;
            String live = textBeforeCursor(service);
            if (live != null) render(service, live);
        });
    }

    /** Brings the suggestion bar back with {@code candidates} after Gboard replaced it with its toolbar. */
    private static boolean revealBar(List<Object> candidates) throws ReflectiveOperationException {
        InputMethodService service = serviceRef.get();
        Object controller = barControllerRef.get();
        // Gboard manages its own keyboard view, so isInputViewShown() says nothing useful here.
        boolean keyboardShown = service != null && service.getWindow() != null && service.getWindow().isShowing();
        if (controller == null || !keyboardShown) {
            Log.i(TAG, "bar not available: controller=" + (controller != null) + " keyboard=" + keyboardShown);
            return false;
        }
        Class<?>[] params = {List.class, builderBuildMethod.getReturnType(), boolean.class};
        Method append = findMethod(controller.getClass(), controllerAppendMethodName, params);
        if (append == null) return false;
        append.invoke(controller, candidates, null, false);
        return true;
    }

    private static void showToolbar() throws ReflectiveOperationException {
        Object controller = barControllerRef.get();
        Method available = controller == null ? null
                : findMethod(controller.getClass(), controllerAvailableMethodName, boolean.class);
        if (available != null) available.invoke(controller, false);
    }

    public static boolean onCandidateSelected(Object candidateObj) {
        if (candidateObj == null) return false;
        CandidateAction action = GENIUS_CANDIDATES.get(candidateObj);
        if (action == null) return false;

        try {
            if (action.type == ActionType.COMPLETION) {
                applyCompletion(action);
            } else if (action.type == ActionType.AUTOCORRECT) {
                applyAutocorrect(new GeniusBoardClient.Autocorrect(action.original, action.text), false);
            } else if (action.type == ActionType.UNDO) {
                undoLastAutocorrect();
            }
            return true;
        } catch (Throwable t) {
            Log.e(TAG, "Failed handling GeniusBoard candidate tap", t);
            return false;
        }
    }

    public static void onStartInputView(InputMethodService service, EditorInfo info, boolean restarting) {
        serviceRef = new WeakReference<>(service);
        if (restarting) noteSent(service, textBeforeCursor(service));
        resetSuggestions();
        startTyping(service, info);
        PanelButton.show(service, GeniusBoardConfig.isEnabled(service), GeniusBoardHook::onPanelButton);
    }

    private static void startTyping(InputMethodService service, EditorInfo info) {
        sensitiveField = isSensitiveField(info);
        ScreenContext.onTypingStarted(service, info, sensitiveField);
        if (sensitiveField || !GeniusBoardConfig.isEnabled(service)) return;
        Context appCtx = service.getApplicationContext();
        EXECUTOR.execute(() -> GeniusBoardClient.warmUp(appCtx, EXECUTOR));
        prepareStarters(service);
    }

    /**
     * Asks how a reply to the chat on screen might start, so that the first letters typed already find a match. The
     * bar itself is left alone until then: an empty text box is where Gboard shows its toolbar.
     */
    private static void prepareStarters(InputMethodService service) {
        if (!ScreenContext.isReading(service)) return;
        long session = SESSION.get();
        MAIN_HANDLER.postDelayed(() -> {
            if (session != SESSION.get() || !lastText.isEmpty() || !GeniusBoardConfig.isEnabled(service)) return;
            if ("".equals(textBeforeCursor(service)) && !IN_FLIGHT.contains("")) send(service, "", true);
        }, STARTERS_DELAY_MS);
    }

    /** The on/off button in Gboard's panel. While off, nothing is read, remembered or sent. */
    private static void onPanelButton() {
        InputMethodService service = serviceRef.get();
        if (service == null) return;
        boolean on = !GeniusBoardConfig.isEnabled(service);
        GeniusBoardConfig.setEnabled(service, on);
        if (on) {
            startTyping(service, service.getCurrentInputEditorInfo());
            String live = sensitiveField ? null : textBeforeCursor(service);
            if (live != null) onTextChanged(service, live);
        } else {
            boolean ours = !shownKey.isEmpty();
            List<Object> stock = stockCandidates;
            resetSuggestions();
            stockCandidates = stock;
            if (ours) showStock();
            ScreenContext.onSwitchedOff();
        }
        PanelButton.show(service, on, GeniusBoardHook::onPanelButton);
        Toast.makeText(service, on ? "AI suggestions on" : "AI suggestions off. Nothing is read or sent.",
                Toast.LENGTH_SHORT).show();
    }

    /** Apps empty their text box when a message is sent; deleting by hand goes bit by bit. */
    private static void noteSent(InputMethodService service, String text) {
        if (text == null || !text.isEmpty() || lastText.trim().indexOf(' ') < 0) return;
        InputConnection ic = service.getCurrentInputConnection();
        CharSequence after = ic == null ? null : ic.getTextAfterCursor(1, 0);
        if (after == null || after.length() > 0) return;
        ScreenContext.onSent(service, lastText);
        prepareStarters(service);
    }

    public static void onUpdateSelection(
            InputMethodService service,
            int oldSelStart, int oldSelEnd,
            int newSelStart, int newSelEnd,
            int candidatesStart, int candidatesEnd
    ) {
        serviceRef = new WeakReference<>(service);
        if (sensitiveField || !nativeBridgeReady || !GeniusBoardConfig.isEnabled(service)) return;
        if (newSelStart != newSelEnd) return;

        String text = textBeforeCursor(service);
        if (text == null || text.equals(lastText)) return;
        noteSent(service, text);
        if (removeAutoSpace(service, text)) return;
        onTextChanged(service, text);
    }

    public static void onFinishInput(InputMethodService service) {
        resetSuggestions();
        ScreenContext.onTypingStopped(service);
    }

    public static void onServiceDestroy(InputMethodService service) {
        resetSuggestions();
    }

    private static void resetSuggestions() {
        SESSION.incrementAndGet();
        cancelPendingRequest();
        STORE.clear();
        AHEAD.clear();
        IN_FLIGHT.clear();
        stockCandidates = Collections.emptyList();
        shownKey = Collections.emptyList();
        textAfterAutoSpace = null;
        lastText = "";
        clearUndoState();
    }

    private static void cancelPendingRequest() {
        waitingText = null;
        if (pendingDebounce != null) {
            MAIN_HANDLER.removeCallbacks(pendingDebounce);
            pendingDebounce = null;
        }
    }

    private static String textBeforeCursor(InputMethodService service) {
        InputConnection ic = service.getCurrentInputConnection();
        CharSequence before = ic == null ? null : ic.getTextBeforeCursor(TEXT_CHARS, 0);
        return before == null ? null : before.toString();
    }

    /** Shows what already fits the new text at once, then asks the AI about it. */
    private static void onTextChanged(InputMethodService service, String text) {
        lastText = text;
        cancelPendingRequest();
        Ahead ahead = AHEAD.remove(text);
        if (ahead != null && SystemClock.elapsedRealtime() - ahead.atMs < AHEAD_TTL_MS) {
            ScreenContext.onTyping(service);
            Log.i(TAG, "answer was ready");
            onSuggestions(service, SESSION.get(), GeniusBoardConfig.getModel(service), text, ahead.result);
            return;
        }
        render(service, text);
        if (text.trim().isEmpty()) return;
        ScreenContext.onTyping(service);

        boolean atBoundary = SuggestionStore.endsAtBoundary(text);
        if (!atBoundary && picks(service, text).size() >= 2) return;
        pendingDebounce = () -> {
            pendingDebounce = null;
            request(service, text);
        };
        MAIN_HANDLER.postDelayed(pendingDebounce,
                atBoundary ? BOUNDARY_DELAY_MS : GeniusBoardConfig.getDebounceMs(service));
    }

    /** After an accepted suggestion added a space, typing "?" should give "word?" and not "word ?". */
    private static boolean removeAutoSpace(InputMethodService service, String text) {
        String accepted = textAfterAutoSpace;
        textAfterAutoSpace = null;
        if (accepted == null || text.length() != accepted.length() + 1 || !text.startsWith(accepted)) return false;
        char typed = text.charAt(text.length() - 1);
        if (".,!?;:".indexOf(typed) < 0) return false;
        InputConnection ic = service.getCurrentInputConnection();
        if (ic == null) return false;
        ic.beginBatchEdit();
        ic.finishComposingText();
        ic.deleteSurroundingText(2, 0);
        ic.commitText(String.valueOf(typed), 1);
        ic.endBatchEdit();
        onTextChanged(service, accepted.substring(0, accepted.length() - 1) + typed);
        return true;
    }

    public static void onSettingsActivityCreate(Activity activity) {
        if (activity == null) return;
        settingsActivityRef = new WeakReference<>(activity);
    }

    /**
     * Called at the end of PreferenceHeaderFragment.aD() to insert a native Gboard Settings row
     * at the very top of the settings screen (no floating button covering Privacy!).
     */
    public static void onPreferenceHeaderCreated(Object fragment, String prefBindings) {
        if (fragment == null || prefBindings == null || prefBindings.isEmpty()) return;
        try {
            String[] parts = prefBindings.split("\\|");
            if (parts.length != 8) {
                Log.e(TAG, "Invalid prefBindings count: " + parts.length);
                return;
            }
            String getPrefScreenMethodName = parts[0];
            String setTitleMethodName = parts[1];
            String setSummaryMethodName = parts[2];
            String setKeyMethodName = parts[3];
            String findPrefMethodName = parts[4];
            String addPrefMethodName = parts[5];
            String clickFieldName = parts[6];
            String clickInterfaceName = parts[7];

            ClassLoader cl = fragment.getClass().getClassLoader();
            Method getPrefScreen = findMethod(fragment.getClass(), getPrefScreenMethodName);
            if (getPrefScreen == null) {
                Log.e(TAG, "Could not locate getPreferenceScreen method: " + getPrefScreenMethodName);
                return;
            }
            Object prefScreen = getPrefScreen.invoke(fragment);
            if (prefScreen == null) return;

            Context ctx = findContextField(prefScreen);
            if (ctx == null) {
                ctx = settingsActivityRef.get();
            }
            if (ctx == null) return;

            Class<?> prefClass = Class.forName("androidx.preference.Preference", false, cl);
            Method setTitle = findMethod(prefClass, setTitleMethodName, CharSequence.class);
            Method setSummary = findMethod(prefClass, setSummaryMethodName, CharSequence.class);
            Method setKey = findMethod(prefClass, setKeyMethodName, String.class);
            Method findPref = findMethod(prefScreen.getClass(), findPrefMethodName, CharSequence.class);
            if (setTitle == null || setSummary == null || setKey == null || findPref == null) {
                Log.e(TAG, "Could not locate Preference title/summary/key/find methods");
                return;
            }

            final Context summaryCtx = ctx.getApplicationContext();
            Object existing = findPref.invoke(prefScreen, GENIUS_PREF_KEY);
            if (existing != null) {
                setSummary.invoke(existing, buildSettingsRowSummary(summaryCtx));
                return;
            }

            Object pref = prefClass.getDeclaredConstructor(Context.class).newInstance(ctx);
            setKey.invoke(pref, GENIUS_PREF_KEY);

            final Runnable updateSummary = () -> {
                try {
                    setSummary.invoke(pref, buildSettingsRowSummary(summaryCtx));
                } catch (Throwable ignored) {}
            };

            setTitle.invoke(pref, "✦ GeniusBoard LLM");
            updateSummary.run();

            // Set order field (default Integer.MAX_VALUE) to -100 so row sits cleanly at the top
            for (Field f : prefClass.getDeclaredFields()) {
                if (f.getType() == int.class) {
                    f.setAccessible(true);
                    try {
                        if (f.getInt(pref) == Integer.MAX_VALUE) {
                            f.setInt(pref, -100);
                            break;
                        }
                    } catch (Throwable ignored) {}
                }
            }

            Class<?> clickIface = Class.forName(clickInterfaceName, false, cl);
            Field clickField = prefClass.getDeclaredField(clickFieldName);
            clickField.setAccessible(true);

            final Context dialogCtx = (settingsActivityRef.get() != null) ? settingsActivityRef.get() : ctx;
            Object clickProxy = Proxy.newProxyInstance(
                    cl,
                    new Class<?>[]{clickIface},
                    (proxy, method, args) -> {
                        String mName = method.getName();
                        if ("equals".equals(mName)) return proxy == (args != null && args.length > 0 ? args[0] : null);
                        if ("hashCode".equals(mName)) return System.identityHashCode(proxy);
                        if ("toString".equals(mName)) return "GeniusBoardPrefClickListener";
                        Context targetCtx = settingsActivityRef.get() != null ? settingsActivityRef.get() : dialogCtx;
                        MAIN_HANDLER.post(() -> GeniusBoardSettingsDialog.show(targetCtx, null, updateSummary));
                        return method.getReturnType() == boolean.class ? Boolean.TRUE : null;
                    }
            );
            clickField.set(pref, clickProxy);

            Method addPref = findMethod(prefScreen.getClass(), addPrefMethodName, prefClass);
            if (addPref == null) {
                Log.e(TAG, "Could not locate PreferenceGroup.addPreference: " + addPrefMethodName);
                return;
            }
            addPref.invoke(prefScreen, pref);
            Log.i(TAG, "Added native GeniusBoard LLM row to Gboard Settings (key=" + GENIUS_PREF_KEY + ")");
        } catch (Throwable t) {
            Log.e(TAG, "Failed to add native settings row", t);
        }
    }

    private static String buildSettingsRowSummary(Context ctx) {
        if (!GeniusBoardConfig.isEnabled(ctx)) {
            return "Disabled · Tap to configure";
        }
        String provider = GeniusBoardConfig.getProvider(ctx);
        String label = "gemini".equals(provider) ? "Gemini" : ("claude".equals(provider) ? "Claude" : "OpenAI");
        String model = GeniusBoardConfig.getModel(ctx);
        String mode = GeniusBoardConfig.getConnectionMode(ctx);
        String status;
        if ("local".equals(mode)) {
            status = "Local Termux";
        } else if (GeniusBoardConfig.hasDirectCredentials(ctx, provider)) {
            status = "Signed in";
        } else {
            status = "Tap to sign in";
        }
        return label + " · " + model + " · " + status;
    }

    private static Method findMethod(Class<?> cls, String name, Class<?>... params) {
        Class<?> cur = cls;
        while (cur != null && cur != Object.class) {
            try {
                Method m = cur.getDeclaredMethod(name, params);
                m.setAccessible(true);
                return m;
            } catch (NoSuchMethodException ignored) {
                cur = cur.getSuperclass();
            }
        }
        return null;
    }

    private static Context findContextField(Object obj) {
        Class<?> cur = obj.getClass();
        while (cur != null && cur != Object.class) {
            for (Field f : cur.getDeclaredFields()) {
                if (Context.class.isAssignableFrom(f.getType())) {
                    f.setAccessible(true);
                    try {
                        Object val = f.get(obj);
                        if (val instanceof Context) return (Context) val;
                    } catch (Throwable ignored) {}
                }
            }
            cur = cur.getSuperclass();
        }
        return null;
    }

    private static void request(InputMethodService service, String textBefore) {
        // Already asked, perhaps ahead of time: the answer is shown when it arrives.
        if (IN_FLIGHT.contains(textBefore)) return;
        long now = SystemClock.elapsedRealtime();
        int busy = 0;
        for (long startedAt : ACTIVE) if (now - startedAt < SLOW_REQUEST_MS) busy++;
        if (busy >= MAX_REQUESTS) {
            waitingText = textBefore;
            return;
        }
        send(service, textBefore, false);
    }

    /** Asks what comes after each suggestion in the bar. Called once the user has stopped to look at them. */
    private static void fetchAhead(InputMethodService service, String live) {
        for (SuggestionStore.Pick pick : picks(service, live)) {
            String next = pick.result + " ";
            if (AHEAD.containsKey(next) || IN_FLIGHT.contains(next)) continue;
            if (sentLastMinute() >= MAX_PER_MINUTE) return;
            send(service, next, true);
        }
    }

    private static List<SuggestionStore.Pick> picks(Context ctx, String live) {
        return STORE.match(live, GeniusBoardConfig.isShowAiBadge(ctx) ? 2 : 0, GeniusBoardConfig.getMaxWords(ctx));
    }

    private static int sentLastMinute() {
        long now = SystemClock.elapsedRealtime();
        while (!SENT_AT.isEmpty() && now - SENT_AT.peekFirst() > 60_000L) SENT_AT.removeFirst();
        return SENT_AT.size();
    }

    private static void send(InputMethodService service, String textBefore, boolean ahead) {
        final long startedAt = SystemClock.elapsedRealtime();
        if (startedAt < pausedUntilMs) return;
        sentLastMinute();
        SENT_AT.addLast(startedAt);
        IN_FLIGHT.add(textBefore);
        if (!ahead) ACTIVE.add(startedAt);
        final long session = SESSION.get();
        final Context appCtx = service.getApplicationContext();
        InputConnection ic = service.getCurrentInputConnection();
        CharSequence afterCs = ic == null ? null : ic.getTextAfterCursor(40, 0);
        final String textAfter = afterCs == null ? "" : afterCs.toString();
        final String model = GeniusBoardConfig.getModel(appCtx);

        EXECUTOR.execute(() -> {
            GeniusBoardClient.SuggestResult result = null;
            try {
                result = GeniusBoardClient.suggest(
                        appCtx, textBefore, textAfter, "both", false, ScreenContext.forPrompt(appCtx));
            } finally {
                final GeniusBoardClient.SuggestResult res = result;
                MAIN_HANDLER.post(() -> {
                    if (!ahead) ACTIVE.remove(startedAt);
                    boolean sameSession = session == SESSION.get();
                    if (sameSession) IN_FLIGHT.remove(textBefore);
                    if (res != null && res.error != null && res.error.contains("HTTP 429")) {
                        pausedUntilMs = SystemClock.elapsedRealtime() + RATE_LIMIT_PAUSE_MS;
                    }
                    if (res != null && ahead && !lastText.startsWith(textBefore)) {
                        if (sameSession && res.ok) AHEAD.put(textBefore, new Ahead(res));
                    } else if (res != null) {
                        onSuggestions(service, session, model, textBefore, res);
                    }
                    if (ahead) return;
                    String next = waitingText;
                    waitingText = null;
                    if (next != null && next.equals(lastText)) request(service, next);
                });
            }
        });
    }

    private static void onSuggestions(
            InputMethodService service, long session, String model, String base, GeniusBoardClient.SuggestResult res) {
        Log.i(TAG, "suggest ok=" + res.ok + " ms=" + res.latencyMs
                + " completions=" + res.completions.size()
                + " ac=" + (res.autocorrect != null)
                + (res.error != null ? " err=" + res.error : ""));
        if (!res.ok) return;
        if (!res.completions.isEmpty()) {
            lastSuccessWallMs = System.currentTimeMillis();
            lastSuccessLatencyMs = res.latencyMs;
            lastSuccessModel = model;
            lastSuccessPreview = String.join(", ", res.completions);
        }
        if (session != SESSION.get() || sensitiveField || !GeniusBoardConfig.isEnabled(service)) return;
        String live = textBeforeCursor(service);
        if (live == null) return;

        String acMode = GeniusBoardConfig.getAutocorrectMode(service);
        GeniusBoardClient.Autocorrect fix = res.autocorrect;
        if (fix != null && live.equals(base) && !"off".equals(acMode)
                && SuggestionStore.endsAtBoundary(base) && !KEPT_SPELLINGS.contains(fix.original)) {
            if ("auto".equals(acMode)) {
                if (applyAutocorrect(fix, true)) {
                    live = lastText;
                    base = lastText;
                    undoAction = new CandidateAction(
                            ActionType.UNDO, "↩ " + fix.original, fix.original, fix.replacement);
                    undoText = live;
                }
            } else {
                String label = GeniusBoardConfig.isShowAiBadge(service) ? "✦ " + fix.replacement : fix.replacement;
                undoAction = new CandidateAction(ActionType.AUTOCORRECT, label, fix.replacement, fix.original);
                undoText = live;
            }
        }
        STORE.add(base, res.completions);
        render(service, live);
        // Still the same text after waiting for the answer: a tap is likely next.
        if (live.equals(base)) {
            AHEAD.clear();
            if (!live.isEmpty()) fetchAhead(service, live);
        }
    }

    /** Puts the suggestions that fit {@code live} into Gboard's bar, or leaves Gboard's own there. */
    private static void render(InputMethodService service, String live) {
        boolean badge = GeniusBoardConfig.isShowAiBadge(service);
        List<CandidateAction> actions = new ArrayList<>(3);
        int used = 0;
        if (undoAction != null && live.equals(undoText)) {
            actions.add(undoAction);
            used += undoAction.displayText.length();
        }
        if (!live.trim().isEmpty()) {
            for (SuggestionStore.Pick pick : picks(service, live)) {
                String label = badge ? "✦ " + pick.display : pick.display;
                if (actions.size() == 3) break;
                if (used > 0 && used + label.length() > SuggestionStore.BAR_CHARS) continue;
                actions.add(new CandidateAction(ActionType.COMPLETION, label, pick.display, pick.result));
                used += label.length();
            }
        }
        if (actions.isEmpty()) {
            // Never leave suggestions for older text in the bar: a tap would insert the wrong words.
            if (!shownKey.isEmpty()) showStock();
            return;
        }
        pushToNativeHolder(actions, used);
    }

    private static void showStock() {
        shownKey = Collections.emptyList();
        View holder = candidatesHolderRef.get();
        if (holder == null || !ensureHolderMethods(holder)) return;
        applyingLlmCandidates = true;
        try {
            holderClearMethod.invoke(holder);
            if (stockCandidates.isEmpty()) {
                showToolbar();
            } else {
                holderSetMethod.invoke(holder, stockCandidates);
            }
        } catch (Throwable t) {
            Log.e(TAG, "Failed to restore Gboard suggestions", t);
        } finally {
            applyingLlmCandidates = false;
        }
    }

    /** Gboard's own candidates only expose their text through toString(). */
    private static String stockText(Object candidate) {
        String s = String.valueOf(candidate);
        String start = "Candidate : text = '";
        int from = s.indexOf(start);
        int to = s.indexOf("' : rank = ");
        return from < 0 || to < from ? "" : s.substring(from + start.length(), to);
    }

    private static void pushToNativeHolder(List<CandidateAction> actions, int usedChars) {
        if (!nativeBridgeReady || actions == null || actions.isEmpty()) return;
        View holder = candidatesHolderRef.get();
        if (holder == null) return;
        if (!ensureHolderMethods(holder)) return;

        List<String> texts = new ArrayList<>(3);
        for (CandidateAction action : actions) texts.add(action.displayText);
        List<Object> fillers = new ArrayList<>(2);
        for (Object stock : stockCandidates) {
            String text = stockText(stock);
            if (actions.size() + fillers.size() >= 3) break;
            if (text.trim().isEmpty() || usedChars + text.length() > SuggestionStore.BAR_CHARS) continue;
            if (isShown(actions, text)) continue;
            fillers.add(stock);
            texts.add(text);
            usedChars += text.length();
        }
        List<String> shown = new ArrayList<>(texts);
        // The same words can stand for a different edit once the text has changed.
        for (CandidateAction action : actions) shown.add(action.original);
        if (shown.equals(shownKey)) return;

        try {
            List<Object> nativeCandidates = new ArrayList<>(Math.min(3, actions.size()));
            int count = Math.min(3, actions.size());
            for (int i = 0; i < count; i++) {
                CandidateAction action = actions.get(i);
                Object builder = builderCtor.newInstance();
                fText.set(builder, action.displayText);
                fContentDesc.set(builder, action.text);
                fAutoCorrect.set(builder, action.type == ActionType.AUTOCORRECT);
                fRank.set(builder, i);
                fPos.set(builder, i);

                Object candidate = builderBuildMethod.invoke(builder);
                if (candidate != null) {
                    GENIUS_CANDIDATES.put(candidate, action);
                    nativeCandidates.add(candidate);
                }
            }
            if (nativeCandidates.isEmpty()) return;
            nativeCandidates.addAll(fillers);

            applyingLlmCandidates = true;
            try {
                if (holder.isShown()) {
                    holderClearMethod.invoke(holder);
                    holderSetMethod.invoke(holder, nativeCandidates);
                } else if (!revealBar(nativeCandidates)) {
                    return;
                }
            } finally {
                applyingLlmCandidates = false;
            }
            fitWidths((ViewGroup) holder);
            shownKey = shown;
            Log.i(TAG, "injected ai=" + count + " stock=" + fillers.size());
        } catch (Throwable t) {
            Log.e(TAG, "Failed to inject candidates into native holder", t);
        }
    }

    private static boolean isShown(List<CandidateAction> actions, String text) {
        for (CandidateAction action : actions) {
            if (action.text.equalsIgnoreCase(text)) return true;
        }
        return false;
    }

    /**
     * Gboard gives every slot a third of the bar, which would shrink or cut phrases. Share the width by text length
     * instead. Gboard sets its own widths again whenever it shows its own suggestions.
     */
    private static void fitWidths(ViewGroup holder) {
        List<View> slots = new ArrayList<>(3);
        for (int i = 0; i < holder.getChildCount(); i++) {
            View child = holder.getChildAt(i);
            if (child.getVisibility() == View.VISIBLE) slots.add(child);
        }
        int width = holder.getWidth() - holder.getPaddingLeft() - holder.getPaddingRight();
        if (slots.isEmpty() || width <= 0) return;
        // Gboard does not fill the slots from left to right, so measure what each one really shows.
        int[] weights = new int[slots.size()];
        int total = 0;
        for (int i = 0; i < weights.length; i++) {
            weights[i] = Math.max(4, longestText(slots.get(i))) + 2;
            total += weights[i];
        }
        for (int i = 0; i < weights.length; i++) {
            int slotWidth = width * weights[i] / total;
            View slot = slots.get(i);
            setWidth(slot, slotWidth);
            // The last slot is a wrapper around one or more keys.
            if (slot instanceof ViewGroup && !SOFT_KEY_VIEW.equals(slot.getClass().getName())) {
                ViewGroup wrapper = (ViewGroup) slot;
                for (int j = 0; j < wrapper.getChildCount(); j++) {
                    if (wrapper.getChildAt(j).getVisibility() == View.VISIBLE) setWidth(wrapper.getChildAt(j), slotWidth);
                }
            }
        }
    }

    private static int longestText(View view) {
        if (view.getVisibility() != View.VISIBLE) return 0;
        if (view instanceof TextView) return ((TextView) view).getText().length();
        int longest = 0;
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) longest = Math.max(longest, longestText(group.getChildAt(i)));
        }
        return longest;
    }

    private static void setWidth(View view, int width) {
        ViewGroup.LayoutParams params = view.getLayoutParams();
        if (params == null || params.width == width) return;
        params.width = width;
        view.setLayoutParams(params);
    }

    private static void applyCompletion(CandidateAction action) {
        InputMethodService service = serviceRef.get();
        InputConnection ic = service == null ? null : service.getCurrentInputConnection();
        String live = service == null ? null : textBeforeCursor(service);
        if (ic == null || live == null) return;

        String result = action.original;
        int same = 0;
        int max = Math.min(live.length(), result.length());
        while (same < max && live.charAt(same) == result.charAt(same)) same++;
        // Only the word being typed may be replaced. Anything else means the text changed since this was shown.
        if (live.length() - same > SuggestionStore.trailingWord(live).length()) return;

        String accepted = result + " ";
        lastText = accepted;
        // Gboard's own suggestions belong to the text before this tap.
        stockCandidates = Collections.emptyList();
        clearUndoState();
        ic.beginBatchEdit();
        ic.finishComposingText();
        if (live.length() > same) ic.deleteSurroundingText(live.length() - same, 0);
        ic.commitText(accepted.substring(same), 1);
        ic.endBatchEdit();
        textAfterAutoSpace = accepted;
        onTextChanged(service, accepted);
    }

    private static boolean applyAutocorrect(GeniusBoardClient.Autocorrect ac, boolean automatic) {
        InputMethodService service = serviceRef.get();
        if (service == null || ac == null) return false;
        InputConnection ic = service.getCurrentInputConnection();
        if (ic == null) return false;

        CharSequence beforeCs = ic.getTextBeforeCursor(TEXT_CHARS, 0);
        String before = beforeCs == null ? "" : beforeCs.toString();

        String trailing = "";
        String core = before;
        while (!core.isEmpty() && SuggestionStore.isBoundary(core.charAt(core.length() - 1))) {
            trailing = core.charAt(core.length() - 1) + trailing;
            core = core.substring(0, core.length() - 1);
        }

        if (!core.endsWith(ac.original)) {
            return false;
        }

        int deleteCount = ac.original.length() + trailing.length();
        String corrected = before.substring(0, before.length() - deleteCount) + ac.replacement + trailing;
        lastText = corrected;
        ic.beginBatchEdit();
        ic.finishComposingText();
        ic.deleteSurroundingText(deleteCount, 0);
        ic.commitText(ac.replacement + trailing, 1);
        ic.endBatchEdit();

        if (automatic) {
            lastAutoCorrectedFrom = ac.original;
            lastAutoCorrectedTo = ac.replacement;
            lastTrailingDelimiter = trailing;
        } else {
            clearUndoState();
            stockCandidates = Collections.emptyList();
            onTextChanged(service, corrected);
        }
        return true;
    }

    private static void undoLastAutocorrect() {
        InputMethodService service = serviceRef.get();
        if (service == null || lastAutoCorrectedFrom == null || lastAutoCorrectedTo == null) return;
        InputConnection ic = service.getCurrentInputConnection();
        if (ic == null) return;

        String expected = lastAutoCorrectedTo + lastTrailingDelimiter;
        CharSequence beforeCs = ic.getTextBeforeCursor(TEXT_CHARS, 0);
        String before = beforeCs == null ? "" : beforeCs.toString();
        KEPT_SPELLINGS.add(lastAutoCorrectedFrom);
        String restored = lastAutoCorrectedFrom + lastTrailingDelimiter;
        clearUndoState();
        if (!before.endsWith(expected)) return;
        lastText = before.substring(0, before.length() - expected.length()) + restored;
        stockCandidates = Collections.emptyList();
        ic.beginBatchEdit();
        ic.deleteSurroundingText(expected.length(), 0);
        ic.commitText(restored, 1);
        ic.endBatchEdit();
        onTextChanged(service, lastText);
    }

    private static void clearUndoState() {
        lastAutoCorrectedFrom = null;
        lastAutoCorrectedTo = null;
        lastTrailingDelimiter = "";
        undoAction = null;
        undoText = null;
    }

    private static boolean isSensitiveField(EditorInfo info) {
        if (info == null) return false;
        if (SecretFilter.isSecretHint(info.hintText) || SecretFilter.isSecretHint(info.label)) return true;
        int inputType = info.inputType;
        int klass = inputType & InputType.TYPE_MASK_CLASS;
        int variation = inputType & InputType.TYPE_MASK_VARIATION;
        if (klass == InputType.TYPE_CLASS_NUMBER || klass == InputType.TYPE_CLASS_PHONE) {
            return true;
        }
        if (klass == InputType.TYPE_CLASS_TEXT) {
            if (variation == InputType.TYPE_TEXT_VARIATION_PASSWORD
                    || variation == InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD
                    || variation == InputType.TYPE_TEXT_VARIATION_WEB_PASSWORD
                    || variation == InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS
                    || variation == InputType.TYPE_TEXT_VARIATION_WEB_EMAIL_ADDRESS
                    || variation == InputType.TYPE_TEXT_VARIATION_URI) {
                return true;
            }
        }
        return false;
    }
}
