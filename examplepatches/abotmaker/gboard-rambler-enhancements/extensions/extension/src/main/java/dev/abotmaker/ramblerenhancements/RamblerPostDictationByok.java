package dev.abotmaker.ramblerenhancements;

import android.content.Context;
import android.content.SharedPreferences;
import android.inputmethodservice.InputMethodService;
import android.os.Handler;
import android.os.Looper;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.ExtractedText;
import android.view.inputmethod.ExtractedTextRequest;
import android.view.inputmethod.InputConnection;

import org.json.JSONArray;
import org.json.JSONObject;

import java.lang.ref.WeakReference;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Opt-in, asynchronous post-dictation BYOK pass for:
 * <ol>
 *   <li><b>Voice Translation</b> (global default language or per-app rules, e.g. speak Hindi in
 *       WhatsApp &rarr; output English, optional bilingual output).</li>
 *   <li><b>Dynamic Templates</b> (spoken trigger prefix &rarr; fills a structured template with
 *       {@code {{placeholders}}}).</li>
 * </ol>
 *
 * <p>Reuses {@link RamblerWritingToolsByokClient}'s configured provider, endpoint, and encrypted
 * API key. Never blocks the IME thread: Gboard commits the dictated text normally first, then a
 * single background request replaces the exact committed text only if the cursor is still in the
 * same field right after that text.</p>
 */
public final class RamblerPostDictationByok {
    private static final String TAG = "RamblerEnhancements";
    public static final String PREF_KEY_TRANSLATION_RULES_JSON =
            "pref_rambler_translation_rules_v1";
    public static final String PREF_KEY_DYNAMIC_TEMPLATES_JSON =
            "pref_rambler_dynamic_templates_v1";
    public static final String PREF_KEY_CUSTOM_POST_PROMPTS_JSON =
            "pref_rambler_custom_post_prompts_v1";
    public static final String PREF_KEY_POST_ACTION_CHIPS_JSON =
            "pref_rambler_post_action_chips_v1";
    public static final int MAX_ACTION_CHIPS = 6;
    static final int FULL_BOX_READ_CAP = 3000;
    static final int FULL_BOX_MAX_CHARS = 2500;
    static final String AUTO_CHIP_ID = "__auto__";
    static final String CUSTOM_PROMPT_CHIP_ID = "__custom__";
    static final String RETRY_CHIP_ID = "__retry__";
    /** Followed by the language to write an offline dictation in. */
    static final String LANGUAGE_CHIP_PREFIX = "__lang__";
    /** Without a toolbar to show them on, the recording is not kept any longer than this. */
    private static final long LANGUAGES_SHOWN_CHECK_MS = 1500L;
    private static final long STICKY_EMPTY_POLL_MS = 500L;
    private static final long STICKY_KEY_UP_CHECK_DELAY_MS = 180L;
    private static final int STICKY_MAX_CONSECUTIVE_NULLS = 3;

    public static final String CHIP_BUILTIN_POLISH = "builtin_polish";
    public static final String CHIP_BUILTIN_SHORTEN = "builtin_shorten";
    public static final String CHIP_BUILTIN_PROFESSIONAL = "builtin_professional";
    public static final String CHIP_BUILTIN_CASUAL = "builtin_casual";
    public static final String CHIP_BUILTIN_GRAMMAR = "builtin_grammar";

    public static final class ActionChip {
        public static final String KIND_TRANSLATE = "translate";
        public static final String KIND_CUSTOM_PROMPT = "custom_prompt";
        public static final String KIND_INLINE_PROMPT = "inline_prompt";

        public final String id;
        public final String kind;
        public final String label;
        public final String value;

        public ActionChip(String id, String kind, String label, String value) {
            this.id = id == null ? "" : id.trim();
            this.kind = kind == null ? "" : kind.trim();
            this.label = label == null ? "" : label.trim();
            this.value = value == null ? "" : value.trim();
        }
    }

    public static final String STYLE_NATURAL = "natural";
    public static final String STYLE_CASUAL = "casual";
    public static final String STYLE_PROFESSIONAL = "professional";

    public static final class TranslationRule {
        public final String id;
        public final List<String> packages;
        public final String targetLanguage;
        public final String style;
        public final boolean bilingual;
        public final boolean enabled;

        public TranslationRule(
                String id,
                Collection<String> packages,
                String targetLanguage,
                String style,
                boolean bilingual,
                boolean enabled) {
            this.id = (id == null || id.trim().isEmpty())
                    ? "tr_" + System.currentTimeMillis()
                    : id.trim();
            LinkedHashSet<String> cleaned = new LinkedHashSet<String>();
            if (packages != null) {
                for (String pkg : packages) {
                    if (pkg != null && !pkg.trim().isEmpty()) {
                        cleaned.add(pkg.trim());
                    }
                }
            }
            this.packages = Collections.unmodifiableList(new ArrayList<String>(cleaned));
            this.targetLanguage = targetLanguage == null ? "" : targetLanguage.trim();
            this.style = normalizeStyle(style);
            this.bilingual = bilingual;
            this.enabled = enabled;
        }

        public boolean appliesToPackage(String packageName) {
            if (packages.isEmpty()) {
                return true;
            }
            if (packageName == null || packageName.trim().isEmpty()) {
                return false;
            }
            return packages.contains(packageName.trim());
        }
    }

    public static final class DynamicTemplate {
        public final String id;
        public final String name;
        public final String trigger;
        public final String templateBody;
        public final boolean keepMissingBlank;
        public final boolean enabled;

        public DynamicTemplate(
                String id,
                String name,
                String trigger,
                String templateBody,
                boolean keepMissingBlank,
                boolean enabled) {
            this.id = (id == null || id.trim().isEmpty())
                    ? "tpl_" + System.currentTimeMillis()
                    : id.trim();
            this.name = name == null ? "" : name.trim();
            this.trigger = trigger == null ? "" : trigger.trim();
            this.templateBody = templateBody == null ? "" : templateBody;
            this.keepMissingBlank = keepMissingBlank;
            this.enabled = enabled;
        }
    }

    static final class MatchedTemplate {
        final DynamicTemplate template;
        final String spokenBody;

        MatchedTemplate(DynamicTemplate template, String spokenBody) {
            this.template = template;
            this.spokenBody = spokenBody;
        }
    }

    public static final class CustomPrompt {
        public final String id;
        public final String name;
        public final String prompt;
        public final String trigger;
        public final List<String> packages;
        public final boolean enabled;
        /** AI service for this prompt; empty for the usual one. */
        public final String service;

        public CustomPrompt(
                String id,
                String name,
                String prompt,
                String trigger,
                Collection<String> packages,
                boolean enabled) {
            this(id, name, prompt, trigger, packages, enabled, "");
        }

        public CustomPrompt(
                String id,
                String name,
                String prompt,
                String trigger,
                Collection<String> packages,
                boolean enabled,
                String service) {
            this.service = RamblerWritingToolsByokClient.normalizeServiceId(service);
            this.id = (id == null || id.trim().isEmpty())
                    ? "cp_" + System.currentTimeMillis()
                    : id.trim();
            this.name = name == null ? "" : name.trim();
            this.prompt = prompt == null ? "" : prompt.trim();
            this.trigger = trigger == null ? "" : trigger.trim();
            LinkedHashSet<String> cleaned = new LinkedHashSet<String>();
            if (packages != null) {
                for (String pkg : packages) {
                    if (pkg != null && !pkg.trim().isEmpty()) {
                        cleaned.add(pkg.trim());
                    }
                }
            }
            this.packages = Collections.unmodifiableList(new ArrayList<String>(cleaned));
            this.enabled = enabled;
        }

        public boolean appliesToPackage(String packageName) {
            if (packages.isEmpty()) {
                return true;
            }
            if (packageName == null || packageName.trim().isEmpty()) {
                return false;
            }
            return packages.contains(packageName.trim());
        }
    }

    static final class MatchedCustomPrompt {
        final CustomPrompt customPrompt;
        final String spokenBody;

        MatchedCustomPrompt(CustomPrompt customPrompt, String spokenBody) {
            this.customPrompt = customPrompt;
            this.spokenBody = spokenBody;
        }
    }

    static final class Task {
        static final String KIND_TRANSLATE = "translate";
        static final String KIND_TEMPLATE = "template";
        static final String KIND_CUSTOM_PROMPT = "custom_prompt";

        final String kind;
        final String systemPrompt;
        final String userMessage;
        final String label;
        final boolean includedAppRules;
        final String sourceId;
        /** AI service the prompt asked for; empty for the usual one. */
        String service = "";

        Task withService(String id) {
            service = id;
            return this;
        }

        Task(String kind, String systemPrompt, String userMessage, String label) {
            this(kind, systemPrompt, userMessage, label, false, null);
        }

        Task(String kind, String systemPrompt, String userMessage, String label, boolean includedAppRules) {
            this(kind, systemPrompt, userMessage, label, includedAppRules, null);
        }

        Task(
                String kind,
                String systemPrompt,
                String userMessage,
                String label,
                boolean includedAppRules,
                String sourceId) {
            this.kind = kind;
            this.systemPrompt = systemPrompt;
            this.userMessage = userMessage;
            this.label = label;
            this.includedAppRules = includedAppRules;
            this.sourceId = sourceId;
        }
    }

    interface Runner {
        RamblerWritingToolsByokClient.CallResult run(
                RamblerWritingToolsByokClient.Config config, Task task);
    }

    static final class FullSurrounding {
        final String before;
        final String after;

        FullSurrounding(String before, String after) {
            this.before = before == null ? "" : before;
            this.after = after == null ? "" : after;
        }
    }

    interface EditorBridge {
        String readTextBeforeCursor(Object pcn, int length);

        boolean replaceBeforeCursor(Object pcn, int deleteCount, String replacement);

        default String readSelectedText(Object pcn) {
            return null;
        }

        default boolean replaceSelection(Object pcn, String replacement) {
            return false;
        }

        default FullSurrounding readFullSurrounding(Object pcn, int maxLength) {
            String before = readTextBeforeCursor(pcn, maxLength);
            return before == null ? null : new FullSurrounding(before, "");
        }

        default boolean replaceSurrounding(
                Object pcn, int deleteBefore, int deleteAfter, String replacement) {
            if (deleteAfter == 0) {
                return replaceBeforeCursor(pcn, deleteBefore, replacement);
            }
            return false;
        }

        void dispatchAction(Object pcn, int imeAction);
    }

    interface ToastNotifier {
        void show(Context context, String message);
    }

    private static final ExecutorService EXECUTOR = Executors.newSingleThreadExecutor(r -> {
        Thread t = new Thread(r, "rambler-post-dictation-byok");
        t.setDaemon(true);
        return t;
    });
    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static final AtomicInteger GENERATION = new AtomicInteger(0);
    /** The user was told that AI steps can't run without internet. Until there is some again. */
    private static volatile boolean offlineSaid;
    private static volatile String activePkg;
    private static volatile int activeFieldId;
    private static volatile int activeInputType;

    private static final Runner DEFAULT_RUNNER =
            (config, task) -> RamblerWritingToolsByokClient.callCustom(
                    config, task.systemPrompt, task.userMessage);
    private static final EditorBridge DEFAULT_EDITOR_BRIDGE = new ReflectiveEditorBridge();
    private static final ToastNotifier DEFAULT_TOAST = RamblerKeyboardMessage::show;

    private static final class DictationSession {
        final int gen;
        final Object pcn;
        final String expectedPkg;
        final int expectedFieldId;
        final int expectedInputType;
        String originalText;
        String chipBaseText;
        boolean exactOriginalCaptured;
        String currentText;
        final List<ActionChip> chips;
        final Map<String, String> cache = new HashMap<String, String>();
        String activeChipId;
        String lastAppliedChipId;
        String busyChipId;
        String autoLabel;
        boolean fullBoxMode;
        boolean scopeResolved;
        boolean manualSticky;
        boolean selectionMode;
        boolean selectionApplied;
        boolean promptInputActive;
        /** Whether the view with the changes of the active action is open. */
        boolean changesOpen;
        /** Re-runs the request that just failed; null when there is nothing worth retrying. */
        Runnable retry;
        /** Kept in memory only, so Retry does not make the user type the instruction again. */
        String lastCustomPrompt;
        /** An offline dictation that can be written down in the user's other languages, or null. */
        RamblerTinyAsrTake take;
        /** There are no AI actions, only languages. */
        boolean languagesOnly;
        /** What is around the dictated text, once actions are for the whole text box. */
        String boxBefore = "";
        String boxAfter = "";

        DictationSession(
                int gen,
                Object pcn,
                String expectedPkg,
                int expectedFieldId,
                int expectedInputType,
                String originalText,
                boolean exactOriginalCaptured,
                String currentText,
                List<ActionChip> chips,
                String autoLabel) {
            this.gen = gen;
            this.pcn = pcn;
            this.expectedPkg = expectedPkg;
            this.expectedFieldId = expectedFieldId;
            this.expectedInputType = expectedInputType;
            this.originalText = originalText;
            this.chipBaseText = originalText;
            this.exactOriginalCaptured = exactOriginalCaptured;
            this.currentText = currentText;
            this.chips = chips == null
                    ? Collections.<ActionChip>emptyList()
                    : Collections.unmodifiableList(new ArrayList<ActionChip>(chips));
            this.autoLabel = autoLabel;
        }
    }

    private static volatile Runner runnerOverrideForTesting;
    private static volatile EditorBridge editorBridgeOverrideForTesting;
    private static volatile ToastNotifier toastOverrideForTesting;
    private static volatile boolean runInlineForTesting;
    private static volatile DictationSession activeSession;
    /** Waits for the AI result, which gets its own session. */
    private static RamblerTinyAsrTake pendingTake;
    private static volatile WeakReference<InputMethodService> activeImeServiceRef;
    private static volatile Object toolbarEditorOverrideForTesting;
    private static volatile EditorInfo toolbarEditorInfoOverrideForTesting;
    private static Runnable stickyEmptyCheckRunnable;
    private static int stickyConsecutiveNullReads;

    private static volatile Class<?> cachedPcnClass;
    private static volatile Method cachedSurroundingMethod;
    private static volatile Method cachedBeforeCursorMethod;
    private static volatile Method cachedAfterCursorMethod;
    private static volatile Method cachedBeginBatchMethod;
    private static volatile Method cachedEndBatchMethod;
    private static volatile Method cachedDeleteSurroundingMethod;
    private static volatile Method cachedCommitTextMethod;

    private RamblerPostDictationByok() {
    }

    static void clearForTesting() {
        offlineSaid = false;
        runnerOverrideForTesting = null;
        editorBridgeOverrideForTesting = null;
        toastOverrideForTesting = null;
        runInlineForTesting = false;
        activeSession = null;
        pendingTake = null;
        activeImeServiceRef = null;
        toolbarEditorOverrideForTesting = null;
        toolbarEditorInfoOverrideForTesting = null;
        cancelStickyEmptyCheck();
        stickyConsecutiveNullReads = 0;
        RamblerPostDictationUndoChip.clearForTesting();
        cachedPcnClass = null;
        cachedSurroundingMethod = null;
        cachedBeforeCursorMethod = null;
        cachedAfterCursorMethod = null;
        cachedBeginBatchMethod = null;
        cachedEndBatchMethod = null;
        cachedDeleteSurroundingMethod = null;
        cachedCommitTextMethod = null;
    }

    static void setOverridesForTesting(
            Runner runner, EditorBridge editorBridge, ToastNotifier toast, boolean inline) {
        runnerOverrideForTesting = runner;
        editorBridgeOverrideForTesting = editorBridge;
        toastOverrideForTesting = toast;
        runInlineForTesting = inline;
    }

    static void setToolbarOverridesForTesting(Object editor, EditorInfo editorInfo) {
        toolbarEditorOverrideForTesting = editor;
        toolbarEditorInfoOverrideForTesting = editorInfo;
    }

    public static void onImeStartInputView(InputMethodService service, EditorInfo editorInfo) {
        if (service != null) {
            activeImeServiceRef = new WeakReference<InputMethodService>(service);
        }
        if (editorInfo != null) {
            RamblerTextPipeline.rememberActiveEditorInfo(editorInfo);
        }
        if (onFieldChangedFromIme(editorInfo)) {
            // Web pages and some apps move between text boxes without closing the keyboard's view.
            RamblerTinyAsrRuntime.onFieldLeft();
        }
        RamblerTinyAsrRuntime.onFieldReady();
        RamblerMicIcon.refresh(service);
        RamblerToolbarMicSwap.onImeStartInputView(service);
    }

    public static void onImeFinishInputView() {
        GENERATION.incrementAndGet();
        clearActiveSession();
        RamblerTinyAsrRuntime.onFieldLeft();
    }

    static void rememberImeServiceFallback(InputMethodService service) {
        if (service == null) {
            return;
        }
        WeakReference<InputMethodService> current = activeImeServiceRef;
        if (current == null || current.get() == null) {
            activeImeServiceRef = new WeakReference<InputMethodService>(service);
        }
    }

    static InputMethodService activeImeServiceOrNull() {
        WeakReference<InputMethodService> ref = activeImeServiceRef;
        return ref == null ? null : ref.get();
    }

    static boolean isCustomPromptInputActive() {
        DictationSession session = activeSession;
        return (session != null && session.promptInputActive)
                || RamblerPostDictationUndoChip.isPromptInputActive();
    }

    static void onEditorTextPotentiallyChanged() {
        DictationSession session = activeSession;
        if (session == null || !session.manualSticky || session.promptInputActive) {
            return;
        }
        Context ctx = resolveAppContextFallback();
        if (ctx == null) {
            return;
        }
        MAIN.post(() -> checkStickySessionNotEmpty(ctx, session, false));
    }

    static void onKeyboardKeyTouchUp() {
        DictationSession session = activeSession;
        if (session == null || !session.manualSticky || session.promptInputActive) {
            return;
        }
        Context ctx = resolveAppContextFallback();
        if (ctx == null) {
            return;
        }
        scheduleStickyEmptyCheck(ctx, session, STICKY_KEY_UP_CHECK_DELAY_MS);
    }

    static boolean checkStickySessionEmptyForTesting() {
        DictationSession session = activeSession;
        if (session == null || !session.manualSticky) {
            return false;
        }
        return checkStickySessionNotEmpty(resolveAppContextFallback(), session, false);
    }

    static String activeChipIdForTesting() {
        DictationSession session = activeSession;
        return session == null ? null : session.activeChipId;
    }

    static EditorBridge defaultEditorBridgeForTesting() {
        return DEFAULT_EDITOR_BRIDGE;
    }

    public static boolean toggleFromToolbar(Context context) {
        if (context == null) {
            return false;
        }
        final Context appCtx = context.getApplicationContext() != null
                ? context.getApplicationContext()
                : context;
        ToastNotifier toast = toastOverrideForTesting != null
                ? toastOverrideForTesting
                : DEFAULT_TOAST;

        // Toggle OFF when the bar is already open.
        DictationSession current = activeSession;
        if (current != null && current.gen == GENERATION.get() && !current.languagesOnly
                && (runInlineForTesting || RamblerPostDictationUndoChip.isShowing())) {
            clearActiveSession();
            return true;
        }

        if (!quickActionsOn(appCtx)) {
            return false;
        }
        final RamblerWritingToolsByokClient.Config config =
                RamblerWritingToolsByokClient.readConfig(appCtx);
        if (!config.isReady()) {
            toast.show(appCtx, RamblerAiServiceHint.notReadyMessage(appCtx, config));
            return false;
        }
        List<ActionChip> chips = resolveEffectiveActionChips(appCtx);
        if (chips.isEmpty()) {
            toast.show(appCtx, RamblerText.get(appCtx, R.string.rambler_pd_chips_toast_no_pinned));
            return false;
        }

        Object editor = resolveToolbarEditor();
        EditorInfo editorInfo = resolveToolbarEditorInfo();
        if (editor == null) {
            toast.show(appCtx, RamblerText.get(appCtx, R.string.rambler_pd_chips_toast_empty));
            return false;
        }
        if (RamblerLearnedFixesTracker.isSensitiveOrPasswordField(editorInfo)) {
            toast.show(appCtx, RamblerText.get(appCtx, R.string.rambler_pd_chips_toast_sensitive));
            return false;
        }
        if (editorInfo != null) {
            RamblerTextPipeline.rememberActiveEditorInfo(editorInfo);
        }

        EditorBridge bridge = editorBridgeOverrideForTesting != null
                ? editorBridgeOverrideForTesting
                : DEFAULT_EDITOR_BRIDGE;
        String selected = bridge.readSelectedText(editor);
        boolean selectionMode = false;
        boolean fullBoxMode = false;
        String initialText;
        if (selected != null && !selected.trim().isEmpty()) {
            selectionMode = true;
            initialText = selected;
        } else {
            FullSurrounding full = bridge.readFullSurrounding(editor, FULL_BOX_READ_CAP);
            if (full == null) {
                toast.show(appCtx, RamblerText.get(appCtx, R.string.rambler_pd_chips_toast_empty));
                return false;
            }
            String combined = full.before + full.after;
            if (combined.trim().isEmpty()) {
                toast.show(appCtx, RamblerText.get(appCtx, R.string.rambler_pd_chips_toast_empty));
                return false;
            }
            if (full.before.length() >= FULL_BOX_READ_CAP
                    || full.after.length() >= FULL_BOX_READ_CAP
                    || combined.length() > FULL_BOX_MAX_CHARS) {
                toast.show(appCtx, RamblerText.get(appCtx, R.string.rambler_pd_chips_toast_too_long));
                return false;
            }
            fullBoxMode = true;
            initialText = combined;
        }

        final int gen = GENERATION.incrementAndGet();
        clearActiveSession();
        String expectedPkg = editorInfo == null ? null : editorInfo.packageName;
        int expectedFieldId = editorInfo == null ? 0 : editorInfo.fieldId;
        int expectedInputType = editorInfo == null ? 0 : editorInfo.inputType;
        activePkg = expectedPkg;
        activeFieldId = expectedFieldId;
        activeInputType = expectedInputType;

        DictationSession session = new DictationSession(
                gen, editor, expectedPkg, expectedFieldId, expectedInputType,
                initialText, true, initialText, chips, null);
        session.manualSticky = true;
        session.selectionMode = selectionMode;
        session.fullBoxMode = fullBoxMode;
        session.scopeResolved = true;
        activeSession = session;
        stickyConsecutiveNullReads = 0;

        showSessionBar(appCtx, session);
        if (!runInlineForTesting) {
            scheduleStickyEmptyCheck(appCtx, session, STICKY_EMPTY_POLL_MS);
        }
        logInfo("toolbar open: gen=" + gen + " selection=" + selectionMode
                + " len=" + initialText.length() + " pkg=" + expectedPkg);
        return true;
    }

    private static Context resolveAppContextFallback() {
        WeakReference<InputMethodService> imsRef = activeImeServiceRef;
        InputMethodService ims = imsRef == null ? null : imsRef.get();
        if (ims != null) {
            return ims.getApplicationContext() != null ? ims.getApplicationContext() : ims;
        }
        return RamblerFlagRuntime.resolveContext();
    }

    private static Object resolveToolbarEditor() {
        Object override = toolbarEditorOverrideForTesting;
        if (override != null) {
            return override;
        }
        WeakReference<InputMethodService> imsRef = activeImeServiceRef;
        InputMethodService ims = imsRef == null ? null : imsRef.get();
        if (ims == null) {
            return null;
        }
        try {
            return ims.getCurrentInputConnection();
        } catch (Throwable err) {
            return null;
        }
    }

    private static EditorInfo resolveToolbarEditorInfo() {
        EditorInfo override = toolbarEditorInfoOverrideForTesting;
        if (override != null) {
            return override;
        }
        WeakReference<InputMethodService> imsRef = activeImeServiceRef;
        InputMethodService ims = imsRef == null ? null : imsRef.get();
        if (ims != null) {
            try {
                EditorInfo info = ims.getCurrentInputEditorInfo();
                if (info != null) {
                    return info;
                }
            } catch (Throwable ignored) {
                // Fall back to cached EditorInfo.
            }
        }
        return RamblerTextPipeline.activeEditorInfoOrNull();
    }

    private static Object resolveLiveEditorForSession(DictationSession session) {
        if (session == null) {
            return null;
        }
        if (toolbarEditorOverrideForTesting != null) {
            return toolbarEditorOverrideForTesting;
        }
        if (session.pcn instanceof InputConnection) {
            WeakReference<InputMethodService> imsRef = activeImeServiceRef;
            InputMethodService ims = imsRef == null ? null : imsRef.get();
            if (ims != null) {
                try {
                    return ims.getCurrentInputConnection();
                } catch (Throwable ignored) {
                    return null;
                }
            }
        }
        return session.pcn;
    }

    private static void scheduleStickyEmptyCheck(
            Context context, DictationSession session, long delayMs) {
        cancelStickyEmptyCheck();
        if (runInlineForTesting || context == null || session == null || !session.manualSticky) {
            return;
        }
        final Context appCtx = context.getApplicationContext() != null
                ? context.getApplicationContext()
                : context;
        stickyEmptyCheckRunnable = () -> {
            stickyEmptyCheckRunnable = null;
            checkStickySessionNotEmpty(appCtx, session, true);
        };
        MAIN.postDelayed(stickyEmptyCheckRunnable, Math.max(50L, delayMs));
    }

    private static void cancelStickyEmptyCheck() {
        if (stickyEmptyCheckRunnable != null) {
            MAIN.removeCallbacks(stickyEmptyCheckRunnable);
            stickyEmptyCheckRunnable = null;
        }
    }

    private static boolean checkStickySessionNotEmpty(
            Context context, DictationSession session, boolean reschedule) {
        if (activeSession != session || session.gen != GENERATION.get() || !session.manualSticky) {
            cancelStickyEmptyCheck();
            return false;
        }
        if (session.busyChipId != null || session.promptInputActive) {
            if (reschedule && !session.promptInputActive) {
                scheduleStickyEmptyCheck(context, session, STICKY_EMPTY_POLL_MS);
            }
            return false;
        }
        if (isFieldChangedForSession(session)) {
            clearActiveSession();
            return true;
        }
        Object editor = resolveLiveEditorForSession(session);
        if (editor == null) {
            clearActiveSession();
            return true;
        }
        EditorBridge bridge = editorBridgeOverrideForTesting != null
                ? editorBridgeOverrideForTesting
                : DEFAULT_EDITOR_BRIDGE;
        String sel = bridge.readSelectedText(editor);
        if (sel != null && !sel.trim().isEmpty()) {
            stickyConsecutiveNullReads = 0;
            if ((session.activeChipId != null || !session.cache.isEmpty())
                    && (!session.selectionMode || !sel.equals(session.currentText))) {
                session.selectionMode = true;
                session.selectionApplied = false;
                session.fullBoxMode = false;
                session.originalText = sel;
                session.chipBaseText = sel;
                session.exactOriginalCaptured = true;
                session.currentText = sel;
                session.activeChipId = null;
                session.lastAppliedChipId = null;
                session.cache.clear();
                if (context != null) {
                    showSessionBar(context, session);
                }
            }
            if (reschedule) {
                scheduleStickyEmptyCheck(context, session, STICKY_EMPTY_POLL_MS);
            }
            return false;
        }
        int readCap = (session.activeChipId != null || !session.cache.isEmpty())
                ? FULL_BOX_READ_CAP
                : 64;
        FullSurrounding full = bridge.readFullSurrounding(editor, readCap);
        if (full != null) {
            stickyConsecutiveNullReads = 0;
            String combined = full.before + full.after;
            if (combined.trim().isEmpty()) {
                logInfo("toolbar auto-close: text box empty gen=" + session.gen);
                clearActiveSession();
                return true;
            }
            if (session.activeChipId != null || !session.cache.isEmpty()) {
                boolean edited = session.selectionApplied
                        ? (matchTailDeleteLength(full.before, session.currentText) <= 0)
                        : !matchesFullBoxText(full, session.currentText);
                if (edited) {
                    session.activeChipId = null;
                    session.lastAppliedChipId = null;
                    session.selectionMode = false;
                    session.selectionApplied = false;
                    session.cache.clear();
                    if (full.before.length() < FULL_BOX_READ_CAP
                            && full.after.length() < FULL_BOX_READ_CAP
                            && combined.length() <= FULL_BOX_MAX_CHARS) {
                        session.fullBoxMode = true;
                        session.originalText = combined;
                        session.chipBaseText = combined;
                        session.exactOriginalCaptured = true;
                        session.currentText = combined;
                    }
                    if (context != null) {
                        showSessionBar(context, session);
                    }
                }
            }
            if (reschedule) {
                scheduleStickyEmptyCheck(context, session, STICKY_EMPTY_POLL_MS);
            }
            return false;
        }
        stickyConsecutiveNullReads++;
        if (stickyConsecutiveNullReads >= STICKY_MAX_CONSECUTIVE_NULLS) {
            logInfo("toolbar auto-close: editor unavailable gen=" + session.gen);
            clearActiveSession();
            return true;
        }
        if (reschedule) {
            scheduleStickyEmptyCheck(context, session, STICKY_EMPTY_POLL_MS);
        }
        return false;
    }

    public static String normalizeStyle(String style) {
        if (style == null) {
            return STYLE_NATURAL;
        }
        String lower = style.trim().toLowerCase();
        if (STYLE_CASUAL.equals(lower)) {
            return STYLE_CASUAL;
        }
        if (STYLE_PROFESSIONAL.equals(lower)) {
            return STYLE_PROFESSIONAL;
        }
        return STYLE_NATURAL;
    }

    /**
     * Checks whether a BYOK translation or dynamic template pass applies to this dictation and,
     * if so, schedules it asynchronously.
     *
     * @return {@code true} if an async BYOK pass was scheduled (caller should defer any
     *         {@code imeActionToTrigger} so raw text is not sent before transformation).
     */
    public static boolean maybeRunAsync(
            final Context context,
            final Object pcn,
            final EditorInfo editorInfo,
            final String packageName,
            final String committedText,
            final int deferredImeAction) {
        if (context == null || pcn == null || committedText == null
                || committedText.trim().isEmpty()) {
            logInfo("skip: empty input/context/pcn");
            return false;
        }
        DictationSession cur = activeSession;
        if (cur != null && cur.promptInputActive) {
            logInfo("skip: custom prompt input active");
            return false;
        }
        // Skip password / sensitive / no-personalized-learning fields.
        if (RamblerLearnedFixesTracker.isSensitiveOrPasswordField(editorInfo)) {
            logInfo("skip: sensitive or no-personalized-learning field pkg=" + packageName
                    + " inputType=" + (editorInfo == null ? -1 : editorInfo.inputType));
            return false;
        }

        if (offlineSaid && RamblerTinyAsrRuntime.isNetworkOnline(context)) {
            offlineSaid = false;
        }
        final Task task = planTask(context, committedText, packageName);
        if (task == null) {
            if (deferredImeAction == 0
                    && RamblerEnhancementsSettings.isPostActionChipsAutoAfterDictation(context)) {
                final RamblerWritingToolsByokClient.Config chipConfig =
                        RamblerWritingToolsByokClient.readConfig(context);
                if (chipConfig.isReady()) {
                    List<ActionChip> chips = resolveEffectiveActionChips(context);
                    if (!chips.isEmpty()) {
                        final int gen = GENERATION.incrementAndGet();
                        clearActiveSession();
                        final String expectedPkg =
                                editorInfo == null ? packageName : editorInfo.packageName;
                        final int expectedFieldId = editorInfo == null ? 0 : editorInfo.fieldId;
                        final int expectedInputType = editorInfo == null ? 0 : editorInfo.inputType;
                        activePkg = expectedPkg;
                        activeFieldId = expectedFieldId;
                        activeInputType = expectedInputType;
                        final Context appCtx = context.getApplicationContext() != null
                                ? context.getApplicationContext()
                                : context;
                        DictationSession session = new DictationSession(
                                gen, pcn, expectedPkg, expectedFieldId, expectedInputType,
                                committedText, false, committedText, chips, null);
                        activeSession = session;
                        showSessionBar(appCtx, session);
                    }
                }
            } else {
                logInfo("skip: no matching translation rule or template pkg=" + packageName
                        + " translateOn=" + RamblerEnhancementsSettings.readVoiceTranslateEnabled(context)
                        + " defaultLang='" + RamblerEnhancementsSettings.readVoiceTranslateDefaultLang(context)
                        + "' templatesOn=" + RamblerEnhancementsSettings.readDynamicTemplatesEnabled(context));
            }
            return false;
        }

        final RamblerWritingToolsByokClient.Config config =
                RamblerWritingToolsByokClient.readConfig(context);
        if (!config.isReady()) {
            logInfo("skip: BYOK not ready (enabled=" + config.enabled
                    + " hasCreds=" + config.hasCredentials()
                    + " provider=" + config.provider + ")");
            String hint = RamblerAiServiceHint.takeSkippedHint(
                    context, config, System.currentTimeMillis());
            if (hint != null) {
                ToastNotifier toast = toastOverrideForTesting != null
                        ? toastOverrideForTesting
                        : DEFAULT_TOAST;
                toast.show(context, hint);
            }
            return false;
        }

        final int gen = GENERATION.incrementAndGet();
        clearActiveSession();
        final String expectedPkg = editorInfo == null ? packageName : editorInfo.packageName;
        final int expectedFieldId = editorInfo == null ? 0 : editorInfo.fieldId;
        final int expectedInputType = editorInfo == null ? 0 : editorInfo.inputType;
        activePkg = expectedPkg;
        activeFieldId = expectedFieldId;
        activeInputType = expectedInputType;
        final Context appCtx = context.getApplicationContext() != null
                ? context.getApplicationContext()
                : context;

        logInfo("start: gen=" + gen + " kind=" + task.kind 
                + " pkg=" + expectedPkg + " len=" + committedText.length()
                + " appRules=" + task.includedAppRules
                + " provider=" + config.providerLabel(appCtx) + " model=" + config.model);

        Runnable work = () -> {
            Runner runner = runnerOverrideForTesting != null
                    ? runnerOverrideForTesting
                    : DEFAULT_RUNNER;
            final RamblerWritingToolsByokClient.CallResult result = runner.run(
                    RamblerWritingToolsByokClient.forService(appCtx, config, task.service), task);
            Runnable apply = () -> {
                applyResultOnMain(
                        appCtx,
                        gen,
                        pcn,
                        expectedPkg,
                        expectedFieldId,
                        expectedInputType,
                        committedText,
                        task,
                        result,
                        deferredImeAction,
                        false);
                offerLanguagesAfterAi(
                        appCtx, gen, pcn, expectedPkg, expectedFieldId, expectedInputType,
                        committedText);
            };
            if (runInlineForTesting) {
                apply.run();
            } else {
                MAIN.post(apply);
            }
        };

        if (runInlineForTesting) {
            work.run();
        } else {
            EXECUTOR.execute(work);
        }
        return true;
    }

    static void onFieldChanged() {
        GENERATION.incrementAndGet();
        clearActiveSession();
    }

    public static void onNewDictationStarted() {
        DictationSession session = activeSession;
        if (session != null && session.promptInputActive) {
            return;
        }
        GENERATION.incrementAndGet();
        clearActiveSession();
    }

    static void onFieldChanged(EditorInfo editorInfo) {
        if (isCustomPromptInputActive()) {
            return;
        }
        onFieldChangedFromIme(editorInfo);
    }

    /** Without its patch there is no page to turn them off, so a leftover choice counts as off. */
    static boolean quickActionsOn(Context context) {
        return RamblerDynamicConfig.FEATURE_PRODUCTIVITY_TOOLS
                && RamblerEnhancementsSettings.readPostActionChipsEnabled(context);
    }

    /** @return whether this is another text box than before */
    private static boolean onFieldChangedFromIme(EditorInfo editorInfo) {
        String pkg = editorInfo == null ? null : editorInfo.packageName;
        int fieldId = editorInfo == null ? 0 : editorInfo.fieldId;
        int inputType = editorInfo == null ? 0 : editorInfo.inputType;
        // Ignore Gboard keyboard reloads/reactivations for the exact same input field so
        // an in-flight translation/template response isn't silently dropped.
        if (Objects.equals(pkg, activePkg)
                && fieldId == activeFieldId
                && inputType == activeInputType) {
            return false;
        }
        activePkg = pkg;
        activeFieldId = fieldId;
        activeInputType = inputType;
        GENERATION.incrementAndGet();
        clearActiveSession();
        return true;
    }

    private static void clearActiveSession() {
        cancelStickyEmptyCheck();
        stickyConsecutiveNullReads = 0;
        if (activeSession != null) {
            activeSession.promptInputActive = false;
            releaseTake(activeSession);
        }
        activeSession = null;
        releasePendingTake();
        RamblerPostDictationUndoChip.detachInputConnectionProviderImmediately();
        if (!runInlineForTesting) {
            RamblerPostDictationUndoChip.dismiss();
        }
    }

    static boolean hasActiveActionBar() {
        DictationSession session = activeSession;
        return session != null
                && session.gen == GENERATION.get()
                && (!session.chips.isEmpty() || !session.cache.isEmpty() || session.retry != null
                        || session.take != null);
    }

    static boolean toggleLastSwap(Context context) {
        DictationSession session = activeSession;
        if (session == null || session.gen != GENERATION.get() || session.cache.isEmpty()) {
            return false;
        }
        if (isFieldChangedForSession(session)) {
            logInfo("undo skip: field changed");
            clearActiveSession();
            return false;
        }
        String targetId = session.activeChipId != null ? null : session.lastAppliedChipId;
        if (targetId != null && !session.cache.containsKey(targetId)) {
            return false;
        }
        String targetText = targetId == null ? session.originalText : session.cache.get(targetId);
        if (!swapSessionText(session, targetText)) {
            clearActiveSession();
            return false;
        }
        session.activeChipId = targetId;
        if (targetId != null) {
            session.lastAppliedChipId = targetId;
        }
        logInfo("undo ok: showingOriginal=" + (session.activeChipId == null) + " gen=" + session.gen);
        return true;
    }

    static boolean hasPendingUndo() {
        DictationSession session = activeSession;
        return session != null && session.gen == GENERATION.get() && !session.cache.isEmpty();
    }

    static boolean triggerActionChip(Context context, String chipId) {
        final DictationSession session = activeSession;
        if (context == null || session == null || session.gen != GENERATION.get()
                || session.busyChipId != null) {
            return false;
        }
        Runnable retry = session.retry;
        session.retry = null;
        final boolean changesWereOpen = session.changesOpen;
        session.changesOpen = false;
        if (RETRY_CHIP_ID.equals(chipId)) {
            if (retry == null) {
                return false;
            }
            logInfo("retry: gen=" + session.gen);
            retry.run();
            return true;
        }
        if (isFieldChangedForSession(session)) {
            logInfo("chip skip: field changed");
            clearActiveSession();
            return false;
        }

        final Context appCtx = context.getApplicationContext() != null
                ? context.getApplicationContext()
                : context;
        ToastNotifier toast = toastOverrideForTesting != null
                ? toastOverrideForTesting
                : DEFAULT_TOAST;

        if (chipId != null && chipId.startsWith(LANGUAGE_CHIP_PREFIX)) {
            return showLanguage(
                    appCtx, session, chipId.substring(LANGUAGE_CHIP_PREFIX.length()));
        }

        // 1. Revert to Original (0 ms, no API call).
        if (chipId == null) {
            if (session.activeChipId == null) {
                return session.take == null
                        || showLanguage(appCtx, session, RamblerTinyAsrTake.FIRST);
            }
            if (!swapSessionText(session, session.originalText)) {
                toast.show(appCtx, RamblerText.get(appCtx, R.string.rambler_pd_toast_text_changed));
                clearActiveSession();
                return false;
            }
            session.activeChipId = null;
            if (!Objects.equals(session.chipBaseText, session.originalText)) {
                session.chipBaseText = session.originalText;
                session.cache.clear();
            }
            showSessionBar(appCtx, session);
            return true;
        }

        // 2. In sticky toolbar mode, re-read live text/selection before no-op, cache, or AI.
        if (session.manualSticky) {
            if (!refreshManualStickySessionText(appCtx, session, toast)) {
                return false;
            }
        }

        // 2.5. Tapping the currently active chip (with unchanged text) opens or closes its changes.
        if (chipId.equals(session.activeChipId)) {
            session.changesOpen = !changesWereOpen && hasChanges(session);
            showSessionBar(appCtx, session);
            return true;
        }

        // 3. Cached result hit (0 ms, no API call).
        if (session.cache.containsKey(chipId)) {
            String cached = session.cache.get(chipId);
            if (!swapSessionText(session, cached)) {
                toast.show(appCtx, RamblerText.get(appCtx, R.string.rambler_pd_toast_text_changed));
                clearActiveSession();
                return false;
            }
            session.activeChipId = chipId;
            session.lastAppliedChipId = chipId;
            showSessionBar(appCtx, session);
            return true;
        }

        // 4. Fresh BYOK transform — resolve whole-box vs last-dictation scope once on first tap.
        resolveOnDemandScopeIfNeeded(session);
        ActionChip chip = findChipById(session.chips, chipId);
        if (chip == null) {
            return false;
        }
        final RamblerWritingToolsByokClient.Config config =
                RamblerWritingToolsByokClient.readConfig(appCtx);
        if (!config.isReady()) {
            toast.show(appCtx, RamblerAiServiceHint.notReadyMessage(appCtx, config));
            return false;
        }
        String chipSource = (session.chipBaseText != null && !session.chipBaseText.trim().isEmpty())
                ? session.chipBaseText
                : session.originalText;
        final Task task = buildTaskForActionChip(appCtx, chip, chipSource, session.expectedPkg);
        if (task == null) {
            return false;
        }

        session.busyChipId = chipId;
        showSessionBar(appCtx, session);

        final int sessionGen = session.gen;
        Runnable work = () -> {
            Runner runner = runnerOverrideForTesting != null
                    ? runnerOverrideForTesting
                    : DEFAULT_RUNNER;
            final RamblerWritingToolsByokClient.CallResult result = runner.run(
                    RamblerWritingToolsByokClient.forService(appCtx, config, task.service), task);
            Runnable apply = () -> applyActionChipResultOnMain(
                    appCtx, session, sessionGen, chipId, result);
            if (runInlineForTesting) {
                apply.run();
            } else {
                MAIN.post(apply);
            }
        };

        if (runInlineForTesting) {
            work.run();
        } else {
            EXECUTOR.execute(work);
        }
        return true;
    }

    static boolean openCustomPromptInput(Context context) {
        final DictationSession session = activeSession;
        if (context == null || session == null || session.gen != GENERATION.get()
                || session.busyChipId != null) {
            return false;
        }
        if (isFieldChangedForSession(session)) {
            logInfo("custom prompt skip: field changed");
            clearActiveSession();
            return false;
        }
        final Context appCtx = context.getApplicationContext() != null
                ? context.getApplicationContext()
                : context;
        ToastNotifier toast = toastOverrideForTesting != null
                ? toastOverrideForTesting
                : DEFAULT_TOAST;
        if (session.manualSticky) {
            if (!refreshManualStickySessionText(appCtx, session, toast)) {
                return false;
            }
        }
        final RamblerWritingToolsByokClient.Config config =
                RamblerWritingToolsByokClient.readConfig(appCtx);
        if (!config.isReady()) {
            toast.show(appCtx, RamblerAiServiceHint.notReadyMessage(appCtx, config));
            return false;
        }
        session.promptInputActive = true;
        session.changesOpen = false;
        cancelStickyEmptyCheck();
        return true;
    }

    static void cancelCustomPromptInput(Context context) {
        final DictationSession session = activeSession;
        if (session == null || session.gen != GENERATION.get()) {
            return;
        }
        session.promptInputActive = false;
        if (context == null) {
            return;
        }
        final Context appCtx = context.getApplicationContext() != null
                ? context.getApplicationContext()
                : context;
        showSessionBar(appCtx, session);
        if (session.manualSticky && !runInlineForTesting) {
            scheduleStickyEmptyCheck(appCtx, session, STICKY_EMPTY_POLL_MS);
        }
    }

    static boolean triggerCustomPrompt(Context context, String promptInstruction) {
        final DictationSession session = activeSession;
        if (context == null || session == null || session.gen != GENERATION.get()
                || session.busyChipId != null) {
            return false;
        }
        boolean wasPromptOpen = session.promptInputActive;
        session.promptInputActive = false;
        session.retry = null;
        final Context appCtx = context.getApplicationContext() != null
                ? context.getApplicationContext()
                : context;
        String trimmedPrompt = promptInstruction == null ? "" : promptInstruction.trim();
        if (trimmedPrompt.isEmpty()) {
            showSessionBar(appCtx, session);
            if (session.manualSticky && !runInlineForTesting) {
                scheduleStickyEmptyCheck(appCtx, session, STICKY_EMPTY_POLL_MS);
            }
            return false;
        }
        if (isFieldChangedForSession(session)) {
            logInfo("custom prompt skip: field changed");
            clearActiveSession();
            return false;
        }
        ToastNotifier toast = toastOverrideForTesting != null
                ? toastOverrideForTesting
                : DEFAULT_TOAST;
        if (session.manualSticky) {
            if (!wasPromptOpen && !refreshManualStickySessionText(appCtx, session, toast)) {
                return false;
            }
        } else {
            resolveOnDemandScopeIfNeeded(session);
        }
        final RamblerWritingToolsByokClient.Config config =
                RamblerWritingToolsByokClient.readConfig(appCtx);
        if (!config.isReady()) {
            toast.show(appCtx, RamblerAiServiceHint.notReadyMessage(appCtx, config));
            showSessionBar(appCtx, session);
            if (session.manualSticky && !runInlineForTesting) {
                scheduleStickyEmptyCheck(appCtx, session, STICKY_EMPTY_POLL_MS);
            }
            return false;
        }
        String sourceText = (session.currentText != null && !session.currentText.trim().isEmpty())
                ? session.currentText
                : session.originalText;
        if (sourceText == null || sourceText.trim().isEmpty()) {
            toast.show(appCtx, RamblerText.get(appCtx, R.string.rambler_pd_chips_toast_empty));
            showSessionBar(appCtx, session);
            if (session.manualSticky && !runInlineForTesting) {
                scheduleStickyEmptyCheck(appCtx, session, STICKY_EMPTY_POLL_MS);
            }
            return false;
        }
        String customLabel = RamblerText.get(appCtx, R.string.rambler_pd_chips_custom_label);
        String appStyleRules = resolveAppStyleRules(appCtx, session.expectedPkg);
        boolean hasAppRules = appStyleRules != null && !appStyleRules.isEmpty();
        CustomPrompt adHoc = new CustomPrompt(
                CUSTOM_PROMPT_CHIP_ID,
                customLabel,
                trimmedPrompt,
                "",
                Collections.<String>emptyList(),
                true);
        String sys = buildCustomPromptSystemPrompt(adHoc, null, appStyleRules);
        final Task task = new Task(
                Task.KIND_CUSTOM_PROMPT,
                sys,
                sourceText.trim(),
                customLabel,
                hasAppRules,
                CUSTOM_PROMPT_CHIP_ID);

        session.lastCustomPrompt = trimmedPrompt;
        session.busyChipId = CUSTOM_PROMPT_CHIP_ID;
        showSessionBar(appCtx, session);

        logInfo("custom prompt submit: len=" + trimmedPrompt.length() + " gen=" + session.gen);
        final int sessionGen = session.gen;
        Runnable work = () -> {
            Runner runner = runnerOverrideForTesting != null
                    ? runnerOverrideForTesting
                    : DEFAULT_RUNNER;
            final RamblerWritingToolsByokClient.CallResult result = runner.run(
                    RamblerWritingToolsByokClient.forService(appCtx, config, task.service), task);
            Runnable apply = () -> applyActionChipResultOnMain(
                    appCtx, session, sessionGen, CUSTOM_PROMPT_CHIP_ID, result);
            if (runInlineForTesting) {
                apply.run();
            } else {
                MAIN.post(apply);
            }
        };

        if (runInlineForTesting) {
            work.run();
        } else {
            EXECUTOR.execute(work);
        }
        return true;
    }

    private static void applyActionChipResultOnMain(
            Context context,
            DictationSession session,
            int sessionGen,
            String chipId,
            RamblerWritingToolsByokClient.CallResult result) {
        if (activeSession != session || sessionGen != GENERATION.get()) {
            return;
        }
        session.busyChipId = null;

        ToastNotifier toast = toastOverrideForTesting != null
                ? toastOverrideForTesting
                : DEFAULT_TOAST;
        if (result == null || !result.success || result.text == null || result.text.trim().isEmpty()) {
            RamblerByokError.Kind kind = RamblerByokError.classify(result);
            logInfo("chip fail: id=" + chipId + " kind=" + kind + " err="
                    + RamblerLog.errorKind(result == null ? null : result.errorSummary));
            toast.show(context, failureMessage(context, result));
            if (kind.canRetry) {
                session.retry = CUSTOM_PROMPT_CHIP_ID.equals(chipId)
                        ? () -> triggerCustomPrompt(context, session.lastCustomPrompt)
                        : () -> triggerActionChip(context, chipId);
            }
            showSessionBar(context, session);
            if (session.manualSticky && !runInlineForTesting) {
                scheduleStickyEmptyCheck(context, session, STICKY_EMPTY_POLL_MS);
            }
            return;
        }

        if (isFieldChangedForSession(session)) {
            logInfo("chip skip: field changed");
            clearActiveSession();
            return;
        }

        EditorBridge bridge = editorBridgeOverrideForTesting != null
                ? editorBridgeOverrideForTesting
                : DEFAULT_EDITOR_BRIDGE;
        Object liveEditor = resolveLiveEditorForSession(session);
        if (liveEditor == null) {
            logInfo("chip skip: liveEditor null");
            clearActiveSession();
            return;
        }
        FullSurrounding fullNow = null;
        String before = null;
        int deleteLen = 0;
        if (session.selectionMode) {
            String selNow = bridge.readSelectedText(liveEditor);
            if (selNow == null || !selNow.equals(session.currentText)) {
                logInfo("chip skip: selection changed");
                toast.show(context, RamblerText.get(context, R.string.rambler_pd_toast_text_changed));
                clearActiveSession();
                return;
            }
        } else if (session.fullBoxMode) {
            fullNow = bridge.readFullSurrounding(liveEditor, FULL_BOX_READ_CAP);
            if (!matchesFullBoxText(fullNow, session.currentText)) {
                int nowLen = fullNow == null ? -1 : fullNow.before.length() + fullNow.after.length();
                int expectedLen = session.currentText == null ? -1 : session.currentText.length();
                logInfo("chip skip: full box changed or cursor moved nowLen=" + nowLen
                        + " expectedLen=" + expectedLen);
                toast.show(context, RamblerText.get(context, R.string.rambler_pd_toast_text_changed));
                clearActiveSession();
                return;
            }
        } else {
            int lookback = Math.min(4096, session.currentText.length() + 32);
            before = bridge.readTextBeforeCursor(liveEditor, lookback);
            deleteLen = matchTailDeleteLength(before, session.currentText);
            if (deleteLen <= 0) {
                logInfo("chip skip: cursor moved");
                toast.show(context, RamblerText.get(context, R.string.rambler_pd_toast_text_changed));
                clearActiveSession();
                return;
            }
        }

        String finalText = result.text.trim();
        EditorInfo currentEditor = RamblerTextPipeline.activeEditorInfoOrNull();
        EditorInfo stripEditor = currentEditor != null ? currentEditor : new EditorInfo();
        if (RamblerTextPipeline.shouldStripTrailingPeriod(context, stripEditor, session.expectedPkg)) {
            finalText = RamblerTextPipeline.stripTrailingPeriod(finalText);
        }

        if (!session.selectionMode && !session.fullBoxMode && !session.exactOriginalCaptured
                && session.activeChipId == null
                && before != null && deleteLen <= before.length()) {
            session.originalText = before.substring(before.length() - deleteLen);
            session.chipBaseText = session.originalText;
            session.exactOriginalCaptured = true;
        }

        boolean changed = !finalText.equals(session.currentText);
        if (changed) {
            boolean replaced;
            if (session.selectionMode) {
                replaced = bridge.replaceSelection(liveEditor, finalText);
            } else if (session.fullBoxMode) {
                replaced = bridge.replaceSurrounding(
                        liveEditor, fullNow.before.length(), fullNow.after.length(), finalText);
            } else {
                replaced = bridge.replaceBeforeCursor(liveEditor, deleteLen, finalText);
            }
            if (!replaced) {
                logInfo("chip fail: replace returned false selection=" + session.selectionMode
                        + " fullBox=" + session.fullBoxMode);
                toast.show(context, RamblerText.get(context, R.string.rambler_pd_toast_not_replaced));
                clearActiveSession();
                return;
            }
            if (session.selectionMode) {
                session.selectionMode = false;
                session.fullBoxMode = false;
                session.selectionApplied = true;
            }
            session.currentText = finalText;
        }

        if (CUSTOM_PROMPT_CHIP_ID.equals(chipId) && changed) {
            session.chipBaseText = finalText;
            session.cache.clear();
        }
        session.cache.put(chipId, finalText);
        session.activeChipId = chipId;
        session.lastAppliedChipId = chipId;
        // The new text and the marked button already show that it worked.
        if (!changed) {
            toast.show(context, RamblerText.get(context, R.string.rambler_pd_chips_toast_unchanged));
        } else if (result.viaBackup) {
            toast.show(context, result.backupNotice(context));
        }
        logInfo("chip ok: id=" + chipId + " changed=" + changed + " gen=" + session.gen
                + " ms=" + result.elapsedMs);
        showSessionBar(context, session);
        if (session.manualSticky && !runInlineForTesting) {
            scheduleStickyEmptyCheck(context, session, STICKY_EMPTY_POLL_MS);
        }
    }

    private static boolean isFieldChangedForSession(DictationSession session) {
        EditorInfo currentEditor = null;
        WeakReference<InputMethodService> imsRef = activeImeServiceRef;
        InputMethodService ims = imsRef == null ? null : imsRef.get();
        if (ims != null) {
            try {
                currentEditor = ims.getCurrentInputEditorInfo();
            } catch (Throwable ignored) {
                // Fall back to cached EditorInfo.
            }
        }
        if (currentEditor == null) {
            currentEditor = RamblerTextPipeline.activeEditorInfoOrNull();
        }
        if (currentEditor != null && session.expectedPkg != null && !session.expectedPkg.isEmpty()) {
            boolean changed = !Objects.equals(session.expectedPkg, currentEditor.packageName)
                    || (session.expectedFieldId != 0 && currentEditor.fieldId != session.expectedFieldId)
                    || (session.expectedInputType != 0 && currentEditor.inputType != session.expectedInputType);
            if (changed) {
                logInfo("field changed: expected=" + session.expectedPkg
                        + "/" + session.expectedFieldId + "/" + session.expectedInputType
                        + " current=" + currentEditor.packageName
                        + "/" + currentEditor.fieldId + "/" + currentEditor.inputType);
            }
            return changed;
        }
        return false;
    }

    private static void resolveOnDemandScopeIfNeeded(DictationSession session) {
        if (session.scopeResolved) {
            return;
        }
        session.scopeResolved = true;
        EditorBridge bridge = editorBridgeOverrideForTesting != null
                ? editorBridgeOverrideForTesting
                : DEFAULT_EDITOR_BRIDGE;
        FullSurrounding full = bridge.readFullSurrounding(session.pcn, FULL_BOX_READ_CAP);
        if (full == null) {
            return;
        }
        String combined = full.before + full.after;
        boolean notTruncated = full.before.length() < FULL_BOX_READ_CAP
                && full.after.length() < FULL_BOX_READ_CAP;
        boolean withinCap = !combined.trim().isEmpty() && combined.length() <= FULL_BOX_MAX_CHARS;
        int commitLength = matchTailDeleteLength(full.before, session.currentText);
        if (notTruncated && withinCap && commitLength > 0) {
            session.boxBefore = full.before.substring(0, full.before.length() - commitLength);
            session.boxAfter = full.after;
            session.fullBoxMode = true;
            session.originalText = combined;
            session.chipBaseText = combined;
            session.exactOriginalCaptured = true;
            session.currentText = combined;
        }
    }

    private static boolean matchesFullBoxText(FullSurrounding now, String expected) {
        if (now == null || expected == null) {
            return false;
        }
        String combined = now.before + now.after;
        if (combined.equals(expected)) {
            return true;
        }
        int matched = matchTailDeleteLength(now.before, expected);
        return now.after.isEmpty() && matched > 0 && matched == now.before.length();
    }

    private static boolean refreshManualStickySessionText(
            Context context, DictationSession session, ToastNotifier toast) {
        Object liveEditor = resolveLiveEditorForSession(session);
        if (liveEditor == null) {
            clearActiveSession();
            return false;
        }
        EditorBridge bridge = editorBridgeOverrideForTesting != null
                ? editorBridgeOverrideForTesting
                : DEFAULT_EDITOR_BRIDGE;
        String selected = bridge.readSelectedText(liveEditor);
        if (selected != null && !selected.trim().isEmpty()) {
            if (!session.selectionMode || !selected.equals(session.currentText)) {
                session.selectionMode = true;
                session.selectionApplied = false;
                session.fullBoxMode = false;
                session.originalText = selected;
                session.chipBaseText = selected;
                session.exactOriginalCaptured = true;
                session.currentText = selected;
                session.activeChipId = null;
                session.lastAppliedChipId = null;
                session.cache.clear();
            }
            return true;
        }
        FullSurrounding full = bridge.readFullSurrounding(liveEditor, FULL_BOX_READ_CAP);
        if (full == null) {
            return session.activeChipId == null && session.cache.isEmpty();
        }
        String combined = full.before + full.after;
        if (combined.trim().isEmpty()) {
            clearActiveSession();
            toast.show(context, RamblerText.get(context, R.string.rambler_pd_chips_toast_empty));
            return false;
        }
        // Keep transforming the just-replaced selection span instead of widening to whole box.
        if (session.selectionApplied && matchTailDeleteLength(full.before, session.currentText) > 0) {
            return true;
        }
        if (full.before.length() >= FULL_BOX_READ_CAP
                || full.after.length() >= FULL_BOX_READ_CAP
                || combined.length() > FULL_BOX_MAX_CHARS) {
            toast.show(context, RamblerText.get(context, R.string.rambler_pd_chips_toast_too_long));
            return false;
        }
        if (session.selectionMode || session.selectionApplied
                || !matchesFullBoxText(full, session.currentText)) {
            session.selectionMode = false;
            session.selectionApplied = false;
            session.fullBoxMode = true;
            session.originalText = combined;
            session.chipBaseText = combined;
            session.exactOriginalCaptured = true;
            session.currentText = combined;
            session.activeChipId = null;
            session.lastAppliedChipId = null;
            session.cache.clear();
        }
        return true;
    }

    private static boolean swapSessionText(DictationSession session, String targetText) {
        if (targetText == null) {
            return false;
        }
        Object liveEditor = resolveLiveEditorForSession(session);
        if (liveEditor == null) {
            return false;
        }
        EditorBridge bridge = editorBridgeOverrideForTesting != null
                ? editorBridgeOverrideForTesting
                : DEFAULT_EDITOR_BRIDGE;
        if (session.selectionMode) {
            String selNow = bridge.readSelectedText(liveEditor);
            if (selNow == null || !selNow.equals(session.currentText)) {
                logInfo("swap skip: selection changed");
                return false;
            }
            if (!bridge.replaceSelection(liveEditor, targetText)) {
                logInfo("swap fail: replaceSelection returned false");
                return false;
            }
            session.selectionMode = false;
            session.fullBoxMode = false;
            session.selectionApplied = true;
            session.currentText = targetText;
            return true;
        }
        if (session.fullBoxMode) {
            FullSurrounding now = bridge.readFullSurrounding(liveEditor, FULL_BOX_READ_CAP);
            if (!matchesFullBoxText(now, session.currentText)) {
                logInfo("swap skip: full box changed or cursor moved");
                return false;
            }
            if (!bridge.replaceSurrounding(
                    liveEditor, now.before.length(), now.after.length(), targetText)) {
                logInfo("swap fail: replaceSurrounding returned false");
                return false;
            }
            session.currentText = targetText;
            return true;
        }
        int lookback = Math.min(4096, session.currentText.length() + 32);
        String before = bridge.readTextBeforeCursor(liveEditor, lookback);
        int deleteLen = matchTailDeleteLength(before, session.currentText);
        if (deleteLen <= 0) {
            logInfo("swap skip: cursor moved or edited");
            return false;
        }
        if (!bridge.replaceBeforeCursor(liveEditor, deleteLen, targetText)) {
            logInfo("swap fail: replaceBeforeCursor returned false");
            return false;
        }
        session.currentText = targetText;
        return true;
    }

    private static boolean hasChanges(DictationSession session) {
        return session.activeChipId != null
                && RamblerChangesView.differs(session.originalText, session.currentText);
    }

    /** The session's actions, with the changes on the one that was applied. */
    private static List<RamblerPostDictationUndoChip.ChipItem> buildChipItems(
            Context context, DictationSession session) {
        List<RamblerPostDictationUndoChip.ChipItem> items =
                new ArrayList<RamblerPostDictationUndoChip.ChipItem>(session.chips.size());
        if (session.retry != null || RETRY_CHIP_ID.equals(session.busyChipId)) {
            // First in the row, so it is visible without scrolling.
            items.add(new RamblerPostDictationUndoChip.ChipItem(
                    RETRY_CHIP_ID, RamblerText.get(context, R.string.rambler_err_retry)));
        }
        if (session.take != null) {
            addLanguages(context, session, items);
        }
        boolean hasChanges = hasChanges(session);
        if (hasChanges && findChipById(session.chips, session.activeChipId) == null) {
            // Automatic edits and typed instructions have no button of their own.
            items.add(new RamblerPostDictationUndoChip.ChipItem(
                    session.activeChipId,
                    AUTO_CHIP_ID.equals(session.activeChipId) && session.autoLabel != null
                            ? session.autoLabel
                            : RamblerText.get(context, AUTO_CHIP_ID.equals(session.activeChipId)
                                    ? R.string.rambler_pd_undo_chip_ai
                                    : R.string.rambler_pd_chips_custom_label),
                    session.originalText, session.currentText, session.changesOpen, true));
        }
        for (ActionChip chip : session.chips) {
            boolean applied = hasChanges && chip.id != null && chip.id.equals(session.activeChipId);
            items.add(new RamblerPostDictationUndoChip.ChipItem(
                    chip.id, chip.label,
                    applied ? session.originalText : null,
                    applied ? session.currentText : null,
                    applied && session.changesOpen, false));
        }
        return items;
    }

    static List<RamblerPostDictationUndoChip.ChipItem> chipItemsForTesting(Context context) {
        DictationSession session = activeSession;
        return session == null
                ? Collections.<RamblerPostDictationUndoChip.ChipItem>emptyList()
                : buildChipItems(context, session);
    }

    private static void showSessionBar(Context context, DictationSession session) {
        if (runInlineForTesting) {
            return;
        }
        List<RamblerPostDictationUndoChip.ChipItem> items = buildChipItems(context, session);
        boolean showOriginal = showsOriginal(session);
        String autoResumeLabel = (session.activeChipId == null && session.cache.containsKey(AUTO_CHIP_ID))
                ? session.autoLabel
                : null;
        RamblerPostDictationUndoChip.showActionBar(
                context,
                items,
                session.activeChipId,
                session.busyChipId,
                showOriginal,
                autoResumeLabel,
                chipId -> triggerActionChip(context, chipId),
                () -> {
                    releaseTake(session);
                    if (activeSession == session) {
                        cancelStickyEmptyCheck();
                        activeSession = null;
                    }
                },
                !session.manualSticky,
                session.languagesOnly ? null : new RamblerPostDictationUndoChip.PromptActionCallback() {
                    @Override
                    public boolean onOpenPrompt() {
                        return openCustomPromptInput(context);
                    }

                    @Override
                    public void onSubmitPrompt(String promptText) {
                        triggerCustomPrompt(context, promptText);
                    }

                    @Override
                    public void onCancelPrompt() {
                        cancelCustomPromptInput(context);
                    }
                });
    }

    /**
     * Offers to write an offline dictation down again in the user's other languages.
     *
     * @param aiRunning whether an AI step is still working on the text
     */
    static void offerLanguages(
            Context context, Object editor, EditorInfo editorInfo, String packageName,
            String text, RamblerTinyAsrTake take, boolean aiRunning) {
        if (take == null) {
            return;
        }
        if (isCustomPromptInputActive()
                || RamblerLearnedFixesTracker.isSensitiveOrPasswordField(editorInfo)) {
            take.release();
            return;
        }
        Context appCtx = context.getApplicationContext() != null
                ? context.getApplicationContext()
                : context;
        take.setText(RamblerTinyAsrTake.FIRST, text);
        if (!aiRunning && activeSession == null) {
            // Nothing else follows this dictation, so nothing has taken note of the text box yet.
            GENERATION.incrementAndGet();
            activePkg = editorInfo == null ? packageName : editorInfo.packageName;
            activeFieldId = editorInfo == null ? 0 : editorInfo.fieldId;
            activeInputType = editorInfo == null ? 0 : editorInfo.inputType;
        }
        releasePendingTake();
        pendingTake = take;
        if (!aiRunning || runInlineForTesting) {
            offerPendingLanguages(
                    appCtx, GENERATION.get(), editor, activePkg, activeFieldId, activeInputType,
                    text);
        }
        RamblerTinyAsrRuntime.checkLanguage(appCtx, take, language -> {
            if (language == null || take.isReleased()) {
                return;
            }
            take.suggested = language;
            DictationSession session = activeSession;
            if (session != null && session.take == take && session.busyChipId == null
                    && !session.promptInputActive && !session.changesOpen
                    && take.text(language) == null) {
                showSessionBar(appCtx, session);
            }
        });
    }

    /** Adds the languages to what the AI step left, or shows them alone if that was nothing. */
    private static void offerPendingLanguages(
            Context context, int gen, Object editor, String expectedPkg, int expectedFieldId,
            int expectedInputType, String text) {
        RamblerTinyAsrTake take = pendingTake;
        if (take == null || gen != GENERATION.get()) {
            return;
        }
        pendingTake = null;
        DictationSession session = activeSession;
        if (session == null) {
            session = new DictationSession(
                    gen, editor, expectedPkg, expectedFieldId, expectedInputType,
                    text, false, text, null, null);
            session.languagesOnly = true;
            // Languages are only ever about what was dictated, not the whole text box.
            session.scopeResolved = true;
            activeSession = session;
        }
        session.take = take;
        showSessionBar(context, session);
        if (!runInlineForTesting) {
            final DictationSession shown = session;
            MAIN.postDelayed(() -> {
                if (activeSession == shown && !RamblerPostDictationUndoChip.isShowing()) {
                    releaseTake(shown);
                }
            }, LANGUAGES_SHOWN_CHECK_MS);
        }
    }

    /** The AI step can take a while, so the words may be edited or gone by the time it ends. */
    private static void offerLanguagesAfterAi(
            Context context, int gen, Object editor, String expectedPkg, int expectedFieldId,
            int expectedInputType, String text) {
        if (pendingTake == null || gen != GENERATION.get()) {
            return;
        }
        if (activeSession == null) {
            EditorBridge bridge = editorBridgeOverrideForTesting != null
                    ? editorBridgeOverrideForTesting
                    : DEFAULT_EDITOR_BRIDGE;
            String before = bridge.readTextBeforeCursor(editor, Math.min(4096, text.length() + 32));
            if (before != null && matchTailDeleteLength(before, text) <= 0
                    || isFieldChangedForSession(new DictationSession(
                            gen, editor, expectedPkg, expectedFieldId, expectedInputType,
                            text, false, text, null, null))) {
                releasePendingTake();
                return;
            }
        }
        offerPendingLanguages(
                context, gen, editor, expectedPkg, expectedFieldId, expectedInputType, text);
    }

    private static void releasePendingTake() {
        if (pendingTake != null) {
            pendingTake.release();
            pendingTake = null;
        }
    }

    private static void releaseTake(DictationSession session) {
        if (session.take != null) {
            session.take.release();
            session.take = null;
        }
    }

    private static boolean showsOriginal(DictationSession session) {
        return session.activeChipId != null || (session.take != null
                && !RamblerTinyAsrTake.FIRST.equals(session.take.shown));
    }

    static boolean showsOriginalForTesting() {
        return activeSession != null && showsOriginal(activeSession);
    }

    private static void addLanguages(
            Context context, DictationSession session,
            List<RamblerPostDictationUndoChip.ChipItem> items) {
        RamblerTinyAsrTake take = session.take;
        for (String language : take.otherLanguages()) {
            String name = RamblerTinyAsrModels.languageDisplayName(context, language);
            String label = name;
            if (take.text(language) == null) {
                label = RamblerText.format(context, language.equals(take.suggested)
                        ? R.string.rambler_local_asr_heard_language
                        : R.string.rambler_local_asr_retry_in, name);
            }
            items.add(new RamblerPostDictationUndoChip.ChipItem(
                    LANGUAGE_CHIP_PREFIX + language, label,
                    session.activeChipId == null && language.equals(take.shown)));
        }
    }

    /** Shows the dictation in {@code language}, and writes it down in that first if needed. */
    private static boolean showLanguage(Context context, DictationSession session, String language) {
        final RamblerTinyAsrTake take = session.take;
        if (take == null) {
            return false;
        }
        if (language.equals(take.shown)) {
            if (session.activeChipId != null) {
                return triggerActionChip(context, null);
            }
            showSessionBar(context, session);
            return true;
        }
        String known = take.text(language);
        if (known != null) {
            return applyLanguage(context, session, language, known);
        }
        session.busyChipId = LANGUAGE_CHIP_PREFIX + language;
        showSessionBar(context, session);
        RamblerTinyAsrRuntime.readAgain(context, take, language, words -> {
            if (activeSession != session || session.gen != GENERATION.get()) {
                return;
            }
            session.busyChipId = null;
            if (words == null || words.trim().isEmpty()) {
                logInfo("no words in " + language + " failed=" + (words == null));
                toast().show(context, RamblerText.get(context, words == null
                        ? R.string.rambler_local_asr_toast_load_failed
                        : R.string.rambler_local_asr_toast_nothing_heard));
                showSessionBar(context, session);
                return;
            }
            if (isFieldChangedForSession(session)) {
                clearActiveSession();
                return;
            }
            EditorInfo field = RamblerTextPipeline.activeEditorInfoOrNull();
            String text = RamblerTextPipeline.fitToField(words, field);
            if (RamblerDynamicConfig.FEATURE_PRODUCTIVITY_TOOLS) {
                // Never sent, even if the words ask for it: the user is still correcting them.
                RamblerTextPipeline.ProcessedCommit result = RamblerTextPipeline.transformText(
                        context, text, field, session.expectedPkg);
                text = result.text;
                take.setSpoken(language, result);
            }
            take.setText(language, text);
            applyLanguage(context, session, language, text);
        });
        return true;
    }

    private static boolean applyLanguage(
            Context context, DictationSession session, String language, String text) {
        RamblerTinyAsrTake take = session.take;
        // The new words are no correction by the user.
        RamblerLearnedFixesTracker.finishTracking();
        String target = session.fullBoxMode
                ? session.boxBefore + text + session.boxAfter
                : text;
        if (!swapSessionText(session, target)) {
            toast().show(context, RamblerText.get(context, R.string.rambler_pd_toast_text_changed));
            clearActiveSession();
            return false;
        }
        String previousText = take.text(take.shown);
        RamblerTextPipeline.replaceInHistory(context, previousText, text);
        RamblerDictationStats.adjustLastCommittedText(
                context, take.spoken(take.shown), take.spoken(language),
                take.snippetWords(language));
        take.shown = language;
        session.originalText = target;
        session.chipBaseText = target;
        session.exactOriginalCaptured = true;
        session.activeChipId = null;
        session.lastAppliedChipId = null;
        session.autoLabel = null;
        session.cache.clear();
        boolean first = RamblerTinyAsrTake.FIRST.equals(language);
        String used = first ? take.firstLanguage : language;
        if (used != null) {
            RamblerTinyAsrModels.useLanguage(
                    context, used, RamblerTinyAsrRuntime.resolveActiveLocaleTag(context));
        }
        logInfo("language shown: " + (first ? "first" : language) + " gen=" + session.gen);
        // What runs after every dictation has to run for the new words too.
        // The AI result replaces the words before the cursor, which now sits after the whole box.
        boolean wordsAtCursor = !session.fullBoxMode || session.boxAfter.trim().isEmpty();
        if (!first && wordsAtCursor && RamblerDynamicConfig.FEATURE_PRODUCTIVITY_TOOLS
                && planTask(context, text, session.expectedPkg) != null) {
            session.take = null;
            if (maybeRunAsync(
                    context, resolveLiveEditorForSession(session),
                    RamblerTextPipeline.activeEditorInfoOrNull(), session.expectedPkg, text, 0)) {
                pendingTake = take;
                if (runInlineForTesting) {
                    offerPendingLanguages(
                            context, GENERATION.get(), session.pcn, session.expectedPkg,
                            session.expectedFieldId, session.expectedInputType, text);
                }
                return true;
            }
            session.take = take;
        }
        showSessionBar(context, session);
        return true;
    }

    private static ToastNotifier toast() {
        return toastOverrideForTesting != null ? toastOverrideForTesting : DEFAULT_TOAST;
    }

    private static void logInfo(String message) {
        try {
            RamblerLog.i(TAG, "PostDictationBYOK: " + message);
        } catch (Throwable ignored) {
            // Safe no-op in unit tests.
        }
    }

    /**
     * Puts the AI result in place of the dictated text. When the user typed on or sent it in the
     * meantime, that is only said if they wait for this result: after a tap on Retry
     * ({@code askedFor}) or when the text should be sent right after.
     */
    private static void applyResultOnMain(
            Context context,
            int gen,
            Object pcn,
            String expectedPkg,
            int expectedFieldId,
            int expectedInputType,
            String committedText,
            Task task,
            RamblerWritingToolsByokClient.CallResult result,
            int deferredImeAction,
            boolean askedFor) {
        ToastNotifier toast = toastOverrideForTesting != null
                ? toastOverrideForTesting
                : DEFAULT_TOAST;
        if (gen != GENERATION.get()) {
            logInfo("skip: stale gen=" + gen + " current=" + GENERATION.get());
            return;
        }
        boolean userWaits = askedFor || deferredImeAction != 0;
        EditorBridge bridge = editorBridgeOverrideForTesting != null
                ? editorBridgeOverrideForTesting
                : DEFAULT_EDITOR_BRIDGE;
        String before = bridge.readTextBeforeCursor(
                pcn, Math.min(4096, committedText.length() + 32));
        int deleteLen = matchTailDeleteLength(before, committedText);
        // Null means the app didn't let us read, which says nothing about the user.
        boolean textChanged = before != null && deleteLen <= 0;
        if (result == null || !result.success || result.text == null || result.text.trim().isEmpty()) {
            RamblerByokError.Kind kind = RamblerByokError.classify(result);
            logInfo("fail: gen=" + gen + " kind=" + kind + " textChanged=" + textChanged + " err="
                    + RamblerLog.errorKind(result == null ? null : result.errorSummary));
            if (textChanged && !userWaits && kind.canRetry) {
                // A passing problem with text the user is done with. A bad key or model
                // needs fixing, so those are still shown.
                return;
            }
            // Every dictation without internet fails the same way, and Retry shows it each time.
            boolean noInternet = kind == RamblerByokError.Kind.OFFLINE
                    && !RamblerTinyAsrRuntime.isNetworkOnline(context);
            if (!noInternet || !offlineSaid || userWaits) {
                toast.show(context, failureMessage(context, result));
            }
            offlineSaid = noInternet;
            if (kind.canRetry && !textChanged) {
                offerAutoRetry(context, gen, pcn, expectedPkg, expectedFieldId,
                        expectedInputType, committedText, task, deferredImeAction);
            }
            return;
        }

        // Verify the field hasn't changed while the request was in flight.
        EditorInfo currentEditor = RamblerTextPipeline.activeEditorInfoOrNull();
        if (currentEditor != null && expectedPkg != null && !expectedPkg.isEmpty()) {
            if (!Objects.equals(expectedPkg, currentEditor.packageName)
                    || (expectedFieldId != 0 && currentEditor.fieldId != expectedFieldId)
                    || (expectedInputType != 0 && currentEditor.inputType != expectedInputType)) {
                logInfo("skip: field changed expected=" + expectedPkg + "/" + expectedFieldId
                        + " current=" + currentEditor.packageName + "/" + currentEditor.fieldId);
                return;
            }
        }

        if (deleteLen <= 0) {
            logInfo("skip: text changed or read failed before=" + (before == null ? "null" : ("len:" + before.length()))
                    + " committedLen=" + committedText.length());
            if (!textChanged) {
                toast.show(context, RamblerText.get(context, R.string.rambler_pd_toast_not_replaced));
            } else if (userWaits) {
                toast.show(context, RamblerText.get(context, R.string.rambler_pd_toast_text_changed));
            }
            return;
        }

        String finalText = result.text.trim();
        EditorInfo stripEditor = currentEditor != null ? currentEditor : new EditorInfo();
        if (RamblerTextPipeline.shouldStripTrailingPeriod(context, stripEditor, expectedPkg)) {
            finalText = RamblerTextPipeline.stripTrailingPeriod(finalText);
        }
        if (!finalText.equals(committedText)) {
            String exactOriginal = before != null && deleteLen <= before.length()
                    ? before.substring(before.length() - deleteLen)
                    : committedText;
            if (!bridge.replaceBeforeCursor(pcn, deleteLen, finalText)) {
                logInfo("fail: replaceBeforeCursor returned false deleteLen=" + deleteLen);
                toast.show(context, RamblerText.get(context, R.string.rambler_pd_toast_not_replaced));
                return;
            }
            logInfo("ok: replaced gen=" + gen + " deleteLen=" + deleteLen
                    + " newLen=" + finalText.length() + " ms=" + result.elapsedMs);
            if (deferredImeAction == 0) {
                List<ActionChip> chips = RamblerEnhancementsSettings.isPostActionChipsAutoAfterDictation(context)
                        ? resolveEffectiveActionChips(context)
                        : Collections.<ActionChip>emptyList();
                String initialId = matchInitialChipId(chips, task);
                String autoLabel = (chips.isEmpty() || task.label == null || task.label.isEmpty())
                        ? RamblerText.get(context, R.string.rambler_pd_undo_chip_ai)
                        : task.label;
                DictationSession session = new DictationSession(
                        gen, pcn, expectedPkg, expectedFieldId, expectedInputType,
                        exactOriginal, true, finalText, chips, autoLabel);
                session.scopeResolved = true;
                session.fullBoxMode = false;
                session.cache.put(initialId, finalText);
                session.activeChipId = initialId;
                session.lastAppliedChipId = initialId;
                activeSession = session;
                showSessionBar(context, session);
            }
        } else {
            logInfo("ok: unchanged text gen=" + gen + " ms=" + result.elapsedMs);
        }
        if (result.viaBackup) {
            toast.show(context, result.backupNotice(context));
        }

        if (deferredImeAction != 0) {
            bridge.dispatchAction(pcn, deferredImeAction);
        }
    }

    private static String failureMessage(
            Context context, RamblerWritingToolsByokClient.CallResult result) {
        return RamblerText.format(
                context,
                R.string.rambler_err_kept,
                RamblerByokError.message(
                        context,
                        result,
                        result != null && result.service != null
                                ? result.service
                                : RamblerWritingToolsByokClient.readConfig(context)));
    }

    /** Shows a Retry pill for a failed translation or prompt that ran right after dictation. */
    private static void offerAutoRetry(
            Context context,
            int gen,
            Object pcn,
            String expectedPkg,
            int expectedFieldId,
            int expectedInputType,
            String committedText,
            Task task,
            int deferredImeAction) {
        List<ActionChip> chips =
                RamblerEnhancementsSettings.isPostActionChipsAutoAfterDictation(context)
                        ? resolveEffectiveActionChips(context)
                        : Collections.<ActionChip>emptyList();
        DictationSession session = new DictationSession(
                gen, pcn, expectedPkg, expectedFieldId, expectedInputType,
                committedText, false, committedText, chips, null);
        session.retry = () -> retryAutoTask(
                context, session, committedText, task, deferredImeAction);
        activeSession = session;
        showSessionBar(context, session);
    }

    private static void retryAutoTask(
            Context context,
            DictationSession session,
            String committedText,
            Task task,
            int deferredImeAction) {
        if (isFieldChangedForSession(session)) {
            logInfo("retry skip: field changed");
            clearActiveSession();
            return;
        }
        final RamblerWritingToolsByokClient.Config config =
                RamblerWritingToolsByokClient.readConfig(context);
        if (!config.isReady()) {
            ToastNotifier toast = toastOverrideForTesting != null
                    ? toastOverrideForTesting
                    : DEFAULT_TOAST;
            toast.show(context, RamblerAiServiceHint.notReadyMessage(context, config));
            clearActiveSession();
            return;
        }
        session.busyChipId = RETRY_CHIP_ID;
        showSessionBar(context, session);
        Runnable work = () -> {
            Runner runner = runnerOverrideForTesting != null
                    ? runnerOverrideForTesting
                    : DEFAULT_RUNNER;
            final RamblerWritingToolsByokClient.CallResult result = runner.run(
                    RamblerWritingToolsByokClient.forService(context, config, task.service), task);
            Runnable apply = () -> {
                if (activeSession != session || session.gen != GENERATION.get()) {
                    return;
                }
                Object live = resolveLiveEditorForSession(session);
                pendingTake = session.take;
                session.take = null;
                activeSession = null;
                if (live != null) {
                    applyResultOnMain(
                            context, session.gen, live, session.expectedPkg,
                            session.expectedFieldId, session.expectedInputType,
                            committedText, task, result, deferredImeAction, true);
                    offerLanguagesAfterAi(
                            context, session.gen, live, session.expectedPkg,
                            session.expectedFieldId, session.expectedInputType, committedText);
                } else {
                    releasePendingTake();
                }
                // Unchanged or skipped text leaves no new session to replace the spinner.
                if (activeSession == null && !runInlineForTesting) {
                    RamblerPostDictationUndoChip.dismiss();
                }
            };
            if (runInlineForTesting) {
                apply.run();
            } else {
                MAIN.post(apply);
            }
        };
        if (runInlineForTesting) {
            work.run();
        } else {
            EXECUTOR.execute(work);
        }
    }

    static int matchTailDeleteLength(String beforeCursor, String committedText) {
        if (beforeCursor == null || committedText == null || committedText.isEmpty()) {
            return 0;
        }
        if (beforeCursor.endsWith(committedText)) {
            return committedText.length();
        }
        // Tolerate a single trailing space added or stripped by Gboard commitTextWithDiff / append.
        String committedTrim = committedText.trim();
        if (!committedTrim.isEmpty()) {
            if (beforeCursor.endsWith(committedTrim)) {
                return committedTrim.length();
            }
            String beforeTrim = beforeCursor;
            int trailingSpaces = 0;
            while (beforeTrim.length() > 0
                    && Character.isWhitespace(beforeTrim.charAt(beforeTrim.length() - 1))
                    && trailingSpaces < 2) {
                beforeTrim = beforeTrim.substring(0, beforeTrim.length() - 1);
                trailingSpaces++;
            }
            if (trailingSpaces > 0 && beforeTrim.endsWith(committedTrim)) {
                return committedTrim.length() + trailingSpaces;
            }
        }
        return 0;
    }

    static Task planTask(Context context, String text, String packageName) {
        if (context == null || text == null || text.trim().isEmpty()) {
            return null;
        }
        String appStyleRules = resolveAppStyleRules(context, packageName);
        boolean hasAppRules = appStyleRules != null && !appStyleRules.isEmpty();
        TranslationRule translateRule = resolveTranslationRule(context, packageName);

        // 1. Custom post-processing prompts (preferred; combines with translation in 1 call).
        if (RamblerEnhancementsSettings.readCustomPostPromptsEnabled(context)) {
            MatchedCustomPrompt matchedPrompt =
                    matchCustomPrompt(text, packageName, readCustomPrompts(context));
            if (matchedPrompt != null && !matchedPrompt.spokenBody.trim().isEmpty()) {
                String sys = buildCustomPromptSystemPrompt(
                        matchedPrompt.customPrompt, translateRule, appStyleRules);
                String label = matchedPrompt.customPrompt.name.isEmpty()
                        ? "Custom prompt"
                        : matchedPrompt.customPrompt.name;
                return new Task(
                        Task.KIND_CUSTOM_PROMPT,
                        sys,
                        matchedPrompt.spokenBody.trim(),
                        label,
                        hasAppRules,
                        matchedPrompt.customPrompt.id)
                        .withService(matchedPrompt.customPrompt.service);
            }
        }

        // 2. Legacy dynamic templates (kept for backward compatibility with existing backups).
        boolean templatesEnabled = RamblerEnhancementsSettings.readDynamicTemplatesEnabled(context);
        if (templatesEnabled) {
            MatchedTemplate matched = matchTemplate(text, readTemplates(context));
            if (matched != null && !matched.spokenBody.trim().isEmpty()) {
                String sys = buildTemplateSystemPrompt(matched.template, translateRule, appStyleRules);
                String user = buildTemplateUserMessage(matched.template, matched.spokenBody);
                return new Task(Task.KIND_TEMPLATE, sys, user, matched.template.name, hasAppRules);
            }
        }

        // 3. Voice translation only.
        if (translateRule != null && !translateRule.targetLanguage.isEmpty()) {
            String sys = buildTranslateSystemPrompt(translateRule, appStyleRules);
            return new Task(Task.KIND_TRANSLATE, sys, text.trim(), translateRule.targetLanguage, hasAppRules);
        }
        return null;
    }

    static MatchedCustomPrompt matchCustomPrompt(
            String text, String packageName, List<CustomPrompt> prompts) {
        if (text == null || text.trim().isEmpty() || prompts == null || prompts.isEmpty()) {
            return null;
        }
        List<CustomPrompt> triggerPrompts = new ArrayList<CustomPrompt>();
        CustomPrompt scopedAlwaysOn = null;
        CustomPrompt globalAlwaysOn = null;
        for (CustomPrompt cp : prompts) {
            if (cp == null || !cp.enabled || cp.prompt.isEmpty()
                    || !cp.appliesToPackage(packageName)) {
                continue;
            }
            if (!cp.trigger.isEmpty()) {
                triggerPrompts.add(cp);
            } else if (!cp.packages.isEmpty() && scopedAlwaysOn == null) {
                scopedAlwaysOn = cp;
            } else if (cp.packages.isEmpty() && globalAlwaysOn == null) {
                globalAlwaysOn = cp;
            }
        }
        // Priority 1: explicit spoken trigger prefix (longest trigger wins).
        if (!triggerPrompts.isEmpty()) {
            Collections.sort(triggerPrompts, (a, b) -> Integer.compare(b.trigger.length(), a.trigger.length()));
            String trimmed = text.trim();
            for (CustomPrompt cp : triggerPrompts) {
                String body = stripTriggerPrefix(trimmed, cp.trigger);
                if (body != null && !body.isEmpty()) {
                    return new MatchedCustomPrompt(cp, body);
                }
            }
        }
        // Priority 2: always-on prompt scoped to the active app.
        if (scopedAlwaysOn != null) {
            return new MatchedCustomPrompt(scopedAlwaysOn, text.trim());
        }
        // Priority 3: always-on global prompt.
        if (globalAlwaysOn != null) {
            return new MatchedCustomPrompt(globalAlwaysOn, text.trim());
        }
        return null;
    }

    private static String stripTriggerPrefix(String trimmedText, String trigger) {
        if (trimmedText == null || trigger == null || trigger.trim().isEmpty()) {
            return null;
        }
        String[] words = trigger.trim().split("\\s+");
        StringBuilder regex = new StringBuilder("(?iu)^");
        for (int i = 0; i < words.length; i++) {
            if (i > 0) {
                regex.append("[\\s\\-]+");
            }
            regex.append(Pattern.quote(words[i]));
        }
        regex.append("(?:[\\s,:;.\\-\\u2014\\u3002\\uFF1A]+)");
        Matcher matcher = Pattern.compile(regex.toString()).matcher(trimmedText);
        if (!matcher.find()) {
            return null;
        }
        String body = trimmedText.substring(matcher.end()).trim();
        return body.isEmpty() ? null : body;
    }

    static String buildCustomPromptSystemPrompt(
            CustomPrompt cp, TranslationRule translateRule, String appStyleRules) {
        StringBuilder sb = new StringBuilder();
        sb.append("You are a writing assistant inside a mobile keyboard. ");
        sb.append("Apply the user's instruction to the provided text accurately, preserving original meaning, facts, names, and numbers unless the instruction asks to change them. ");
        sb.append("If the instruction asks to translate or write in another language, write the entire output in that target language.\n\n");
        sb.append("User instruction (highest priority):\n").append(cp.prompt).append("\n\n");
        String targetLang = (translateRule != null && !translateRule.targetLanguage.isEmpty())
                ? translateRule.targetLanguage
                : null;
        if (targetLang != null) {
            sb.append("Output language requirement: write the final result in ")
                    .append(targetLang).append(".\n");
        }
        sb.append("Return ONLY the final text with no preamble, explanation, surrounding quotes, or markdown code fences.");
        return appendAppStyleRules(sb.toString(), appStyleRules, targetLang);
    }

    public static List<CustomPrompt> starterCustomPrompts() {
        List<CustomPrompt> list = new ArrayList<CustomPrompt>();
        list.add(new CustomPrompt(
                "cp_starter_bullets",
                "Bullet points",
                "Turn the spoken notes into a short, clear bulleted list using '- ' prefixes.",
                "bullet points",
                Collections.<String>emptyList(),
                true));
        list.add(new CustomPrompt(
                "cp_starter_email",
                "Polite email",
                "Rewrite as a clear, polite email body preserving every fact and name. Do not add a subject line unless asked.",
                "email",
                Collections.<String>emptyList(),
                true));
        list.add(new CustomPrompt(
                "cp_starter_meeting",
                "Meeting notes",
                "Organize into short labeled lines: Attendees, Key points, Decisions, and Action items. Leave out any section not mentioned.",
                "meeting summary",
                Collections.<String>emptyList(),
                true));
        return list;
    }

    static String resolveAppStyleRules(Context context, String packageName) {
        if (context == null || !RamblerEnhancementsSettings.readByokApplyAppRulesEnabled(context)) {
            return null;
        }
        try {
            String defaultInstr = RamblerMuseStatsBridge.readCustomInstruction(context);
            List<RamblerCustomInstructionRules.Rule> rules =
                    RamblerCustomInstructionRules.readRules(context);
            java.util.Set<String> disabled =
                    RamblerCustomInstructionRules.readDisabledApps(context);
            return RamblerCustomInstructionRules.resolveEffectiveInstruction(
                    packageName, defaultInstr, rules, disabled);
        } catch (Throwable err) {
            logInfo("warn: failed to resolve app writing rules: " + err.getClass().getSimpleName());
            return null;
        }
    }

    public static TranslationRule resolveTranslationRule(Context context, String packageName) {
        if (context == null || !RamblerEnhancementsSettings.readVoiceTranslateEnabled(context)) {
            return null;
        }
        List<TranslationRule> rules = readTranslationRules(context);
        TranslationRule wildcard = null;
        for (TranslationRule rule : rules) {
            if (rule == null || !rule.enabled || rule.targetLanguage.isEmpty()) {
                continue;
            }
            if (!rule.packages.isEmpty() && rule.appliesToPackage(packageName)) {
                return rule;
            }
            if (rule.packages.isEmpty() && wildcard == null) {
                wildcard = rule;
            }
        }
        if (wildcard != null) {
            return wildcard;
        }
        String defaultLang = RamblerEnhancementsSettings.readVoiceTranslateDefaultLang(context);
        if (!defaultLang.isEmpty()) {
            return new TranslationRule(
                    "default", Collections.<String>emptyList(), defaultLang, STYLE_NATURAL, false, true);
        }
        return null;
    }

    static MatchedTemplate matchTemplate(String text, List<DynamicTemplate> templates) {
        if (text == null || text.trim().isEmpty() || templates == null || templates.isEmpty()) {
            return null;
        }
        List<DynamicTemplate> active = new ArrayList<DynamicTemplate>();
        for (DynamicTemplate tpl : templates) {
            if (tpl != null && tpl.enabled
                    && !tpl.trigger.isEmpty()
                    && !tpl.templateBody.trim().isEmpty()) {
                active.add(tpl);
            }
        }
        if (active.isEmpty()) {
            return null;
        }
        // Longest trigger first so "bug report detailed" wins over "bug report".
        Collections.sort(active, (a, b) -> Integer.compare(b.trigger.length(), a.trigger.length()));
        String trimmed = text.trim();
        for (DynamicTemplate tpl : active) {
            String[] words = tpl.trigger.trim().split("\\s+");
            StringBuilder regex = new StringBuilder("(?iu)^");
            for (int i = 0; i < words.length; i++) {
                if (i > 0) {
                    regex.append("[\\s\\-]+");
                }
                regex.append(Pattern.quote(words[i]));
            }
            regex.append("(?:[\\s,:;.\\-\\u2014\\u3002\\uFF1A]+)");
            Matcher matcher = Pattern.compile(regex.toString()).matcher(trimmed);
            if (matcher.find()) {
                String body = trimmed.substring(matcher.end()).trim();
                if (!body.isEmpty()) {
                    return new MatchedTemplate(tpl, body);
                }
            }
        }
        return null;
    }

    static String buildTranslateSystemPrompt(TranslationRule rule) {
        return buildTranslateSystemPrompt(rule, null);
    }

    static String buildTranslateSystemPrompt(TranslationRule rule, String appStyleRules) {
        String styleHint;
        switch (rule.style) {
            case STYLE_CASUAL:
                styleHint = " Use a natural, casual, conversational tone.";
                break;
            case STYLE_PROFESSIONAL:
                styleHint = " Use a clear, polite, professional tone.";
                break;
            default:
                styleHint = " Preserve the speaker's natural tone and register.";
                break;
        }
        String base;
        if (rule.bilingual) {
            base = "You are a voice dictation translator inside a mobile keyboard. "
                    + "Output the original dictated message first, then a blank line, then its "
                    + "accurate translation into " + rule.targetLanguage + "." + styleHint
                    + " Keep names, numbers, dates, and formatting intact. "
                    + "Return ONLY the two paragraphs with no labels, preamble, quotes, or markdown.";
        } else {
            base = "You are a voice dictation translator inside a mobile keyboard. "
                    + "Translate the user's dictated text accurately into " + rule.targetLanguage
                    + "." + styleHint
                    + " If the text is already entirely in " + rule.targetLanguage
                    + ", return it unchanged with clean punctuation. "
                    + "If parts of the text are already in " + rule.targetLanguage
                    + " and other parts are in another language, keep the " + rule.targetLanguage
                    + " parts and translate the rest so the entire message reads naturally in "
                    + rule.targetLanguage + ". "
                    + "Preserve names, numbers, dates, URLs, and line breaks. "
                    + "Return ONLY the final text with no preamble, explanation, quotes, or markdown.";
        }
        return appendAppStyleRules(base, appStyleRules, rule.targetLanguage);
    }

    static String buildTemplateSystemPrompt(
            DynamicTemplate template, TranslationRule translateRule) {
        return buildTemplateSystemPrompt(template, translateRule, null);
    }

    static String buildTemplateSystemPrompt(
            DynamicTemplate template, TranslationRule translateRule, String appStyleRules) {
        StringBuilder sb = new StringBuilder();
        sb.append("You are a structured dictation assistant inside a mobile keyboard. ");
        sb.append("Fill the provided template using ONLY facts explicitly present in the user's dictated notes. ");
        if (template.keepMissingBlank) {
            sb.append("For any placeholder not mentioned in the dictation, leave the field value blank (do not invent details or keep {{...}} tags). ");
        } else {
            sb.append("Replace every {{...}} placeholder cleanly; omit unmentioned lines if not applicable. ");
        }
        String targetLang = (translateRule != null && !translateRule.targetLanguage.isEmpty())
                ? translateRule.targetLanguage
                : null;
        if (targetLang != null) {
            sb.append("Write the filled template in ").append(targetLang).append(". ");
        }
        sb.append("Return ONLY the completed plain text with no preamble, explanation, or markdown code fences.");
        return appendAppStyleRules(sb.toString(), appStyleRules, targetLang);
    }

    private static String appendAppStyleRules(
            String basePrompt, String appStyleRules, String targetLanguage) {
        if (appStyleRules == null || appStyleRules.trim().isEmpty()) {
            return basePrompt;
        }
        StringBuilder sb = new StringBuilder(basePrompt);
        sb.append("\n\nAdditional app writing style preferences (apply tone, formality, casing, punctuation, brevity, and formatting rules only when they do not conflict with the user instruction above");
        if (targetLanguage != null && !targetLanguage.isEmpty()) {
            sb.append(", and NEVER override the target output language \"").append(targetLanguage).append("\"");
        }
        sb.append("):\n");
        sb.append(appStyleRules.trim());
        return sb.toString();
    }

    static String buildTemplateUserMessage(DynamicTemplate template, String spokenBody) {
        return "Template:\n" + template.templateBody.trim()
                + "\n\nDictated notes:\n" + spokenBody.trim();
    }

    public static List<DynamicTemplate> starterTemplates() {
        List<DynamicTemplate> list = new ArrayList<DynamicTemplate>();
        list.add(new DynamicTemplate(
                "tpl_starter_meeting",
                "Meeting Summary",
                "meeting summary",
                "Meeting Summary\n\nDate: {{date}}\nAttendees: {{people}}\n\nDiscussion:\n{{discussion}}\n\nDecisions:\n{{decisions}}\n\nAction items:\n{{tasks}}",
                true,
                true));
        list.add(new DynamicTemplate(
                "tpl_starter_standup",
                "Daily Stand-up",
                "daily standup",
                "Yesterday:\n- {{yesterday}}\n\nToday:\n- {{today}}\n\nBlockers:\n- {{blockers}}",
                true,
                true));
        list.add(new DynamicTemplate(
                "tpl_starter_bug",
                "Bug Report",
                "bug report",
                "Summary: {{summary}}\n\nSteps to reproduce:\n{{steps}}\n\nExpected: {{expected}}\nActual: {{actual}}",
                true,
                true));
        return list;
    }

    // ---- Persistence: Translation Rules ----

    public static List<TranslationRule> readTranslationRules(Context context) {
        SharedPreferences prefs = RamblerEnhancementsSettings.preferencesOrNull(context);
        if (prefs == null) {
            return Collections.emptyList();
        }
        return parseTranslationRulesJson(prefs.getString(PREF_KEY_TRANSLATION_RULES_JSON, null));
    }

    public static boolean writeTranslationRules(Context context, List<TranslationRule> rules) {
        SharedPreferences prefs = RamblerEnhancementsSettings.preferencesOrNull(context);
        if (prefs == null) {
            return false;
        }
        return prefs.edit()
                .putString(PREF_KEY_TRANSLATION_RULES_JSON, serializeTranslationRulesJson(rules))
                .commit();
    }

    public static boolean upsertTranslationRule(Context context, TranslationRule rule) {
        if (context == null || rule == null) {
            return false;
        }
        List<TranslationRule> list = new ArrayList<TranslationRule>(readTranslationRules(context));
        boolean replaced = false;
        for (int i = 0; i < list.size(); i++) {
            if (rule.id.equals(list.get(i).id)) {
                list.set(i, rule);
                replaced = true;
                break;
            }
        }
        if (!replaced) {
            list.add(rule);
        }
        return writeTranslationRules(context, list);
    }

    public static boolean deleteTranslationRule(Context context, String id) {
        if (context == null || id == null) {
            return false;
        }
        List<TranslationRule> list = new ArrayList<TranslationRule>(readTranslationRules(context));
        boolean removed = false;
        for (int i = list.size() - 1; i >= 0; i--) {
            if (id.equals(list.get(i).id)) {
                list.remove(i);
                removed = true;
            }
        }
        return removed && writeTranslationRules(context, list);
    }

    static List<TranslationRule> parseTranslationRulesJson(String raw) {
        if (raw == null || raw.trim().isEmpty()) {
            return Collections.emptyList();
        }
        try {
            JSONArray array = new JSONArray(raw);
            List<TranslationRule> out = new ArrayList<TranslationRule>(array.length());
            for (int i = 0; i < array.length(); i++) {
                JSONObject obj = array.optJSONObject(i);
                if (obj == null) {
                    continue;
                }
                String target = obj.optString("targetLanguage", "").trim();
                if (target.isEmpty()) {
                    continue;
                }
                List<String> pkgs = new ArrayList<String>();
                JSONArray pkgArr = obj.optJSONArray("packages");
                if (pkgArr != null) {
                    for (int j = 0; j < pkgArr.length(); j++) {
                        String p = pkgArr.optString(j, "").trim();
                        if (!p.isEmpty()) {
                            pkgs.add(p);
                        }
                    }
                }
                out.add(new TranslationRule(
                        obj.optString("id", "tr_" + i),
                        pkgs,
                        target,
                        obj.optString("style", STYLE_NATURAL),
                        obj.optBoolean("bilingual", false),
                        obj.optBoolean("enabled", true)));
            }
            return out;
        } catch (Throwable err) {
            RamblerLog.w(TAG, "Failed to parse translation rules JSON", err);
            return Collections.emptyList();
        }
    }

    static String serializeTranslationRulesJson(List<TranslationRule> rules) {
        JSONArray array = new JSONArray();
        if (rules != null) {
            for (TranslationRule rule : rules) {
                if (rule == null || rule.targetLanguage.isEmpty()) {
                    continue;
                }
                try {
                    JSONObject obj = new JSONObject();
                    obj.put("id", rule.id);
                    JSONArray pkgArr = new JSONArray();
                    for (String p : rule.packages) {
                        pkgArr.put(p);
                    }
                    obj.put("packages", pkgArr);
                    obj.put("targetLanguage", rule.targetLanguage);
                    obj.put("style", rule.style);
                    obj.put("bilingual", rule.bilingual);
                    obj.put("enabled", rule.enabled);
                    array.put(obj);
                } catch (Throwable ignored) {
                    // Skip malformed rule.
                }
            }
        }
        return array.toString();
    }

    // ---- Persistence: Custom Post-Processing Prompts ----

    public static List<CustomPrompt> readCustomPrompts(Context context) {
        SharedPreferences prefs = RamblerEnhancementsSettings.preferencesOrNull(context);
        if (prefs == null) {
            return Collections.emptyList();
        }
        return parseCustomPromptsJson(prefs.getString(PREF_KEY_CUSTOM_POST_PROMPTS_JSON, null));
    }

    public static boolean writeCustomPrompts(Context context, List<CustomPrompt> prompts) {
        SharedPreferences prefs = RamblerEnhancementsSettings.preferencesOrNull(context);
        if (prefs == null) {
            return false;
        }
        return prefs.edit()
                .putString(PREF_KEY_CUSTOM_POST_PROMPTS_JSON, serializeCustomPromptsJson(prompts))
                .commit();
    }

    public static boolean upsertCustomPrompt(Context context, CustomPrompt prompt) {
        if (context == null || prompt == null) {
            return false;
        }
        List<CustomPrompt> list = new ArrayList<CustomPrompt>(readCustomPrompts(context));
        boolean replaced = false;
        for (int i = 0; i < list.size(); i++) {
            if (prompt.id.equals(list.get(i).id)) {
                list.set(i, prompt);
                replaced = true;
                break;
            }
        }
        if (!replaced) {
            list.add(prompt);
        }
        return writeCustomPrompts(context, list);
    }

    public static boolean deleteCustomPrompt(Context context, String id) {
        if (context == null || id == null) {
            return false;
        }
        List<CustomPrompt> list = new ArrayList<CustomPrompt>(readCustomPrompts(context));
        boolean removed = false;
        for (int i = list.size() - 1; i >= 0; i--) {
            if (id.equals(list.get(i).id)) {
                list.remove(i);
                removed = true;
            }
        }
        return removed && writeCustomPrompts(context, list);
    }

    static List<CustomPrompt> parseCustomPromptsJson(String raw) {
        if (raw == null || raw.trim().isEmpty()) {
            return Collections.emptyList();
        }
        try {
            JSONArray array = new JSONArray(raw);
            List<CustomPrompt> out = new ArrayList<CustomPrompt>(array.length());
            for (int i = 0; i < array.length(); i++) {
                JSONObject obj = array.optJSONObject(i);
                if (obj == null) {
                    continue;
                }
                String promptText = obj.optString("prompt", "").trim();
                if (promptText.isEmpty()) {
                    continue;
                }
                List<String> pkgs = new ArrayList<String>();
                JSONArray pkgArr = obj.optJSONArray("packages");
                if (pkgArr != null) {
                    for (int j = 0; j < pkgArr.length(); j++) {
                        String p = pkgArr.optString(j, "").trim();
                        if (!p.isEmpty()) {
                            pkgs.add(p);
                        }
                    }
                }
                String name = obj.optString("name", "").trim();
                String trigger = obj.optString("trigger", "").trim();
                out.add(new CustomPrompt(
                        obj.optString("id", "cp_" + i),
                        name.isEmpty() ? (trigger.isEmpty() ? "Prompt" : trigger) : name,
                        promptText,
                        trigger,
                        pkgs,
                        obj.optBoolean("enabled", true),
                        obj.optString("service", "")));
            }
            return out;
        } catch (Throwable err) {
            RamblerLog.w(TAG, "Failed to parse custom post-processing prompts JSON", err);
            return Collections.emptyList();
        }
    }

    static String serializeCustomPromptsJson(List<CustomPrompt> prompts) {
        JSONArray array = new JSONArray();
        if (prompts != null) {
            for (CustomPrompt cp : prompts) {
                if (cp == null || cp.prompt.isEmpty()) {
                    continue;
                }
                try {
                    JSONObject obj = new JSONObject();
                    obj.put("id", cp.id);
                    obj.put("name", cp.name);
                    obj.put("prompt", cp.prompt);
                    obj.put("trigger", cp.trigger);
                    JSONArray pkgArr = new JSONArray();
                    for (String p : cp.packages) {
                        pkgArr.put(p);
                    }
                    obj.put("packages", pkgArr);
                    obj.put("enabled", cp.enabled);
                    if (!cp.service.isEmpty()) {
                        obj.put("service", cp.service);
                    }
                    array.put(obj);
                } catch (Throwable ignored) {
                    // Skip malformed entry.
                }
            }
        }
        return array.toString();
    }

    // ---- Persistence & Catalog: On-Demand Post-Dictation Action Chips ----

    public static List<ActionChip> builtInCatalog(Context context) {
        List<ActionChip> list = new ArrayList<ActionChip>(5);
        list.add(new ActionChip(
                CHIP_BUILTIN_POLISH,
                ActionChip.KIND_INLINE_PROMPT,
                RamblerText.get(context, R.string.rambler_pd_chips_builtin_polish),
                "Polish the phrasing and flow while keeping the exact meaning, facts, and natural voice."));
        list.add(new ActionChip(
                CHIP_BUILTIN_SHORTEN,
                ActionChip.KIND_INLINE_PROMPT,
                RamblerText.get(context, R.string.rambler_pd_chips_builtin_shorten),
                "Make this shorter and crisper without losing any key information."));
        list.add(new ActionChip(
                CHIP_BUILTIN_PROFESSIONAL,
                ActionChip.KIND_INLINE_PROMPT,
                RamblerText.get(context, R.string.rambler_pd_chips_builtin_professional),
                "Rewrite in a clear, polite, and professional tone."));
        list.add(new ActionChip(
                CHIP_BUILTIN_CASUAL,
                ActionChip.KIND_INLINE_PROMPT,
                RamblerText.get(context, R.string.rambler_pd_chips_builtin_casual),
                "Rewrite in a warm, casual, conversational tone."));
        list.add(new ActionChip(
                CHIP_BUILTIN_GRAMMAR,
                ActionChip.KIND_INLINE_PROMPT,
                RamblerText.get(context, R.string.rambler_pd_chips_builtin_grammar),
                "Fix grammar, spelling, and punctuation only, keeping the original wording and tone."));
        return list;
    }

    public static List<ActionChip> defaultActionChips(Context context) {
        String lang = RamblerEnhancementsSettings.readVoiceTranslateDefaultLang(context);
        if (lang.isEmpty()) {
            for (TranslationRule rule : readTranslationRules(context)) {
                if (rule != null && rule.enabled && !rule.targetLanguage.isEmpty()) {
                    lang = rule.targetLanguage;
                    break;
                }
            }
        }
        if (lang.isEmpty()) {
            lang = "English";
        }
        List<ActionChip> defaults = new ArrayList<ActionChip>(MAX_ACTION_CHIPS);
        defaults.add(new ActionChip(
                "tr_" + lang.toLowerCase(Locale.ROOT),
                ActionChip.KIND_TRANSLATE,
                lang,
                lang));
        for (ActionChip chip : builtInCatalog(context)) {
            if (CHIP_BUILTIN_POLISH.equals(chip.id) || CHIP_BUILTIN_SHORTEN.equals(chip.id)) {
                defaults.add(chip);
            }
        }
        return defaults;
    }

    public static List<ActionChip> readActionChips(Context context) {
        SharedPreferences prefs = RamblerEnhancementsSettings.preferencesOrNull(context);
        if (prefs == null || !prefs.contains(PREF_KEY_POST_ACTION_CHIPS_JSON)) {
            return defaultActionChips(context);
        }
        return parseActionChipsJson(prefs.getString(PREF_KEY_POST_ACTION_CHIPS_JSON, null));
    }

    public static boolean writeActionChips(Context context, List<ActionChip> chips) {
        SharedPreferences prefs = RamblerEnhancementsSettings.preferencesOrNull(context);
        if (prefs == null) {
            return false;
        }
        List<ActionChip> capped = new ArrayList<ActionChip>();
        if (chips != null) {
            for (ActionChip chip : chips) {
                if (chip == null || chip.id.isEmpty() || chip.kind.isEmpty() || chip.value.isEmpty()) {
                    continue;
                }
                capped.add(chip);
                if (capped.size() >= MAX_ACTION_CHIPS) {
                    break;
                }
            }
        }
        return prefs.edit()
                .putString(PREF_KEY_POST_ACTION_CHIPS_JSON, serializeActionChipsJson(capped))
                .commit();
    }

    public static List<ActionChip> resolveEffectiveActionChips(Context context) {
        List<ActionChip> raw = readActionChips(context);
        if (raw.isEmpty()) {
            return Collections.emptyList();
        }
        Map<String, ActionChip> builtIns = new HashMap<String, ActionChip>();
        for (ActionChip b : builtInCatalog(context)) {
            builtIns.put(b.id, b);
        }
        Map<String, CustomPrompt> customById = new HashMap<String, CustomPrompt>();
        for (CustomPrompt cp : readCustomPrompts(context)) {
            if (cp != null && cp.enabled && !cp.prompt.isEmpty()) {
                customById.put(cp.id, cp);
            }
        }
        LinkedHashSet<String> seenIds = new LinkedHashSet<String>();
        List<ActionChip> out = new ArrayList<ActionChip>(MAX_ACTION_CHIPS);
        for (ActionChip chip : raw) {
            if (chip == null || chip.id.isEmpty() || !seenIds.add(chip.id)) {
                continue;
            }
            if (ActionChip.KIND_TRANSLATE.equals(chip.kind)) {
                if (chip.value.isEmpty()) {
                    continue;
                }
                String label = chip.label.isEmpty() ? chip.value : chip.label;
                out.add(new ActionChip(chip.id, ActionChip.KIND_TRANSLATE, label, chip.value));
            } else if (ActionChip.KIND_CUSTOM_PROMPT.equals(chip.kind)) {
                CustomPrompt cp = customById.get(chip.value);
                if (cp == null) {
                    continue;
                }
                String label = cp.name.isEmpty() ? chip.label : cp.name;
                out.add(new ActionChip(chip.id, ActionChip.KIND_CUSTOM_PROMPT, label, cp.id));
            } else if (ActionChip.KIND_INLINE_PROMPT.equals(chip.kind)) {
                ActionChip refreshed = builtIns.get(chip.id);
                if (refreshed != null) {
                    out.add(refreshed);
                } else if (!chip.value.isEmpty()) {
                    out.add(chip);
                }
            }
            if (out.size() >= MAX_ACTION_CHIPS) {
                break;
            }
        }
        return out;
    }

    static List<ActionChip> parseActionChipsJson(String raw) {
        if (raw == null || raw.trim().isEmpty()) {
            return Collections.emptyList();
        }
        try {
            JSONArray array = new JSONArray(raw);
            List<ActionChip> out = new ArrayList<ActionChip>(array.length());
            for (int i = 0; i < array.length(); i++) {
                JSONObject obj = array.optJSONObject(i);
                if (obj == null) {
                    continue;
                }
                String id = obj.optString("id", "").trim();
                String kind = obj.optString("kind", "").trim();
                String label = obj.optString("label", "").trim();
                String value = obj.optString("value", "").trim();
                if (id.isEmpty() || kind.isEmpty() || value.isEmpty()) {
                    continue;
                }
                out.add(new ActionChip(id, kind, label.isEmpty() ? value : label, value));
            }
            return out;
        } catch (Throwable err) {
            RamblerLog.w(TAG, "Failed to parse post-dictation action chips JSON", err);
            return Collections.emptyList();
        }
    }

    static String serializeActionChipsJson(List<ActionChip> chips) {
        JSONArray array = new JSONArray();
        if (chips != null) {
            for (ActionChip chip : chips) {
                if (chip == null || chip.id.isEmpty() || chip.kind.isEmpty() || chip.value.isEmpty()) {
                    continue;
                }
                try {
                    JSONObject obj = new JSONObject();
                    obj.put("id", chip.id);
                    obj.put("kind", chip.kind);
                    obj.put("label", chip.label);
                    obj.put("value", chip.value);
                    array.put(obj);
                } catch (Throwable ignored) {
                    // Skip malformed chip.
                }
            }
        }
        return array.toString();
    }

    private static ActionChip findChipById(List<ActionChip> chips, String id) {
        if (chips == null || id == null) {
            return null;
        }
        for (ActionChip chip : chips) {
            if (chip != null && id.equals(chip.id)) {
                return chip;
            }
        }
        return null;
    }

    private static String matchInitialChipId(List<ActionChip> chips, Task task) {
        if (chips != null && task != null) {
            if (Task.KIND_CUSTOM_PROMPT.equals(task.kind)
                    && task.sourceId != null && !task.sourceId.isEmpty()) {
                for (ActionChip chip : chips) {
                    if (ActionChip.KIND_CUSTOM_PROMPT.equals(chip.kind)
                            && task.sourceId.equals(chip.value)) {
                        return chip.id;
                    }
                }
            }
            if (task.label != null && !task.label.isEmpty()) {
                for (ActionChip chip : chips) {
                    if (Task.KIND_TRANSLATE.equals(task.kind)
                            && ActionChip.KIND_TRANSLATE.equals(chip.kind)
                            && chip.value.equalsIgnoreCase(task.label)) {
                        return chip.id;
                    }
                    if (Task.KIND_CUSTOM_PROMPT.equals(task.kind)
                            && ActionChip.KIND_CUSTOM_PROMPT.equals(chip.kind)
                            && chip.label.equalsIgnoreCase(task.label)) {
                        return chip.id;
                    }
                }
            }
        }
        return AUTO_CHIP_ID;
    }

    private static Task buildTaskForActionChip(
            Context context, ActionChip chip, String originalText, String packageName) {
        if (chip == null || originalText == null || originalText.trim().isEmpty()) {
            return null;
        }
        String cleanOriginal = originalText.trim();
        String appStyleRules = resolveAppStyleRules(context, packageName);
        boolean hasAppRules = appStyleRules != null && !appStyleRules.isEmpty();
        if (ActionChip.KIND_TRANSLATE.equals(chip.kind)) {
            TranslationRule rule = new TranslationRule(
                    "chip_" + chip.id, Collections.<String>emptyList(), chip.value,
                    STYLE_NATURAL, false, true);
            String sys = buildTranslateSystemPrompt(rule, appStyleRules);
            return new Task(Task.KIND_TRANSLATE, sys, cleanOriginal, chip.value, hasAppRules);
        }
        if (ActionChip.KIND_CUSTOM_PROMPT.equals(chip.kind)) {
            CustomPrompt matched = null;
            for (CustomPrompt cp : readCustomPrompts(context)) {
                if (cp != null && cp.enabled && chip.value.equals(cp.id)) {
                    matched = cp;
                    break;
                }
            }
            if (matched == null || matched.prompt.isEmpty()) {
                return null;
            }
            String sys = buildCustomPromptSystemPrompt(matched, null, appStyleRules);
            return new Task(Task.KIND_CUSTOM_PROMPT, sys, cleanOriginal, matched.name, hasAppRules)
                    .withService(matched.service);
        }
        if (ActionChip.KIND_INLINE_PROMPT.equals(chip.kind)) {
            if (chip.value.isEmpty()) {
                return null;
            }
            CustomPrompt inline = new CustomPrompt(
                    chip.id, chip.label, chip.value, "", Collections.<String>emptyList(), true);
            String sys = buildCustomPromptSystemPrompt(inline, null, appStyleRules);
            return new Task(Task.KIND_CUSTOM_PROMPT, sys, cleanOriginal, chip.label, hasAppRules);
        }
        return null;
    }

    // ---- Persistence: Dynamic Templates (legacy) ----

    public static List<DynamicTemplate> readTemplates(Context context) {
        SharedPreferences prefs = RamblerEnhancementsSettings.preferencesOrNull(context);
        if (prefs == null) {
            return Collections.emptyList();
        }
        return parseTemplatesJson(prefs.getString(PREF_KEY_DYNAMIC_TEMPLATES_JSON, null));
    }

    public static boolean writeTemplates(Context context, List<DynamicTemplate> templates) {
        SharedPreferences prefs = RamblerEnhancementsSettings.preferencesOrNull(context);
        if (prefs == null) {
            return false;
        }
        return prefs.edit()
                .putString(PREF_KEY_DYNAMIC_TEMPLATES_JSON, serializeTemplatesJson(templates))
                .commit();
    }

    public static boolean upsertTemplate(Context context, DynamicTemplate template) {
        if (context == null || template == null) {
            return false;
        }
        List<DynamicTemplate> list = new ArrayList<DynamicTemplate>(readTemplates(context));
        boolean replaced = false;
        for (int i = 0; i < list.size(); i++) {
            if (template.id.equals(list.get(i).id)) {
                list.set(i, template);
                replaced = true;
                break;
            }
        }
        if (!replaced) {
            list.add(template);
        }
        return writeTemplates(context, list);
    }

    public static boolean deleteTemplate(Context context, String id) {
        if (context == null || id == null) {
            return false;
        }
        List<DynamicTemplate> list = new ArrayList<DynamicTemplate>(readTemplates(context));
        boolean removed = false;
        for (int i = list.size() - 1; i >= 0; i--) {
            if (id.equals(list.get(i).id)) {
                list.remove(i);
                removed = true;
            }
        }
        return removed && writeTemplates(context, list);
    }

    static List<DynamicTemplate> parseTemplatesJson(String raw) {
        if (raw == null || raw.trim().isEmpty()) {
            return Collections.emptyList();
        }
        try {
            JSONArray array = new JSONArray(raw);
            List<DynamicTemplate> out = new ArrayList<DynamicTemplate>(array.length());
            for (int i = 0; i < array.length(); i++) {
                JSONObject obj = array.optJSONObject(i);
                if (obj == null) {
                    continue;
                }
                String trigger = obj.optString("trigger", "").trim();
                String body = obj.optString("templateBody", "");
                if (trigger.isEmpty() || body.trim().isEmpty()) {
                    continue;
                }
                String name = obj.optString("name", trigger).trim();
                out.add(new DynamicTemplate(
                        obj.optString("id", "tpl_" + i),
                        name.isEmpty() ? trigger : name,
                        trigger,
                        body,
                        obj.optBoolean("keepMissingBlank", true),
                        obj.optBoolean("enabled", true)));
            }
            return out;
        } catch (Throwable err) {
            RamblerLog.w(TAG, "Failed to parse dynamic templates JSON", err);
            return Collections.emptyList();
        }
    }

    static String serializeTemplatesJson(List<DynamicTemplate> templates) {
        JSONArray array = new JSONArray();
        if (templates != null) {
            for (DynamicTemplate tpl : templates) {
                if (tpl == null || tpl.trigger.isEmpty() || tpl.templateBody.trim().isEmpty()) {
                    continue;
                }
                try {
                    JSONObject obj = new JSONObject();
                    obj.put("id", tpl.id);
                    obj.put("name", tpl.name);
                    obj.put("trigger", tpl.trigger);
                    obj.put("templateBody", tpl.templateBody);
                    obj.put("keepMissingBlank", tpl.keepMissingBlank);
                    obj.put("enabled", tpl.enabled);
                    array.put(obj);
                } catch (Throwable ignored) {
                    // Skip malformed template.
                }
            }
        }
        return array.toString();
    }

    // ---- Reflective bridge onto Gboard's InputConnectionWrapper (pfg/pez) ----

    private static final class ReflectiveEditorBridge implements EditorBridge {
        @Override
        public String readSelectedText(Object pcn) {
            if (pcn instanceof InputConnection ic) {
                try {
                    CharSequence sel = ic.getSelectedText(0);
                    return sel == null ? null : sel.toString();
                } catch (Throwable err) {
                    RamblerLog.w(TAG, "Failed to read selected text from InputConnection", err);
                    return null;
                }
            }
            return null;
        }

        @Override
        public boolean replaceSelection(Object pcn, String replacement) {
            if (pcn instanceof InputConnection ic && replacement != null) {
                try {
                    ic.beginBatchEdit();
                    try {
                        try {
                            ic.finishComposingText();
                        } catch (Throwable ignored) {
                            // Best-effort commit of active composing span.
                        }
                        return ic.commitText(replacement, 1);
                    } finally {
                        try {
                            ic.endBatchEdit();
                        } catch (Throwable ignored) {
                            // Best-effort batch close.
                        }
                    }
                } catch (Throwable err) {
                    RamblerLog.w(TAG, "Failed to replace selection via InputConnection", err);
                    return false;
                }
            }
            return false;
        }

        @Override
        public String readTextBeforeCursor(Object pcn, int length) {
            if (pcn == null || length <= 0) {
                return null;
            }
            if (pcn instanceof InputConnection ic) {
                try {
                    CharSequence res = ic.getTextBeforeCursor(length, 0);
                    return res == null ? null : res.toString();
                } catch (Throwable err) {
                    RamblerLog.w(TAG, "Failed to read text before cursor from InputConnection", err);
                    return null;
                }
            }
            try {
                ensurePcnHandles(pcn.getClass());
                Method surr = cachedSurroundingMethod;
                Method before = cachedBeforeCursorMethod;
                if (surr == null || before == null) {
                    return null;
                }
                Object pdx = surr.invoke(pcn, Integer.valueOf(length), Integer.valueOf(0), Integer.valueOf(0));
                if (pdx == null) {
                    return null;
                }
                Object res = before.invoke(pdx);
                return res == null ? null : res.toString();
            } catch (Throwable err) {
                RamblerLog.w(TAG, "Failed to read text before cursor for BYOK replace", err);
                return null;
            }
        }

        @Override
        public FullSurrounding readFullSurrounding(Object pcn, int maxLength) {
            if (pcn == null || maxLength <= 0) {
                return null;
            }
            if (pcn instanceof InputConnection ic) {
                try {
                    CharSequence before = ic.getTextBeforeCursor(maxLength, 0);
                    CharSequence after = ic.getTextAfterCursor(maxLength, 0);
                    if (before == null && after == null) {
                        return null;
                    }
                    return new FullSurrounding(
                            before == null ? "" : before.toString(),
                            after == null ? "" : after.toString());
                } catch (Throwable err) {
                    RamblerLog.w(TAG, "Failed to read full surrounding text from InputConnection", err);
                    return null;
                }
            }
            try {
                ensurePcnHandles(pcn.getClass());
                Method surr = cachedSurroundingMethod;
                Method before = cachedBeforeCursorMethod;
                Method after = cachedAfterCursorMethod;
                if (surr == null || before == null) {
                    return null;
                }
                Object pdx = surr.invoke(
                        pcn, Integer.valueOf(maxLength), Integer.valueOf(maxLength), Integer.valueOf(0));
                if (pdx == null) {
                    return null;
                }
                Object beforeObj = before.invoke(pdx);
                if (beforeObj == null) {
                    return null;
                }
                Object afterObj = after != null ? after.invoke(pdx) : null;
                return new FullSurrounding(
                        beforeObj.toString(), afterObj == null ? "" : afterObj.toString());
            } catch (Throwable err) {
                RamblerLog.w(TAG, "Failed to read full surrounding text for BYOK chip replace", err);
                return null;
            }
        }

        @Override
        public boolean replaceBeforeCursor(Object pcn, int deleteCount, String replacement) {
            return replaceSurrounding(pcn, deleteCount, 0, replacement);
        }

        @Override
        public boolean replaceSurrounding(
                Object pcn, int deleteBefore, int deleteAfter, String replacement) {
            if (pcn == null || deleteBefore < 0 || deleteAfter < 0
                    || (deleteBefore == 0 && deleteAfter == 0) || replacement == null) {
                return false;
            }
            if (pcn instanceof InputConnection ic) {
                try {
                    ic.beginBatchEdit();
                    try {
                        try {
                            ic.finishComposingText();
                        } catch (Throwable ignored) {
                            // Best-effort commit of active composing span before deleting.
                        }
                        boolean delOk = ic.deleteSurroundingText(deleteBefore, deleteAfter);
                        if (delOk) {
                            return ic.commitText(replacement, 1);
                        }
                        ExtractedTextRequest req = new ExtractedTextRequest();
                        ExtractedText extracted = ic.getExtractedText(req, 0);
                        if (extracted != null && extracted.text != null
                                && extracted.text.length() == deleteBefore + deleteAfter
                                && ic.setSelection(0, extracted.text.length())) {
                            return ic.commitText(replacement, 1);
                        }
                        return false;
                    } finally {
                        try {
                            ic.endBatchEdit();
                        } catch (Throwable ignored) {
                            // Best-effort batch close.
                        }
                    }
                } catch (Throwable err) {
                    RamblerLog.w(TAG, "Failed to replace surrounding text via InputConnection", err);
                    return false;
                }
            }
            try {
                ensurePcnHandles(pcn.getClass());
                Method del = cachedDeleteSurroundingMethod;
                Method commit = cachedCommitTextMethod;
                if (del == null || commit == null) {
                    return false;
                }
                Method begin = cachedBeginBatchMethod;
                Method end = cachedEndBatchMethod;
                if (begin != null) {
                    begin.invoke(pcn);
                }
                try {
                    del.invoke(pcn, Integer.valueOf(deleteBefore), Integer.valueOf(deleteAfter));
                    commit.invoke(pcn, replacement, Integer.valueOf(1));
                } finally {
                    if (end != null) {
                        try {
                            end.invoke(pcn);
                        } catch (Throwable ignored) {
                            // Best-effort batch close.
                        }
                    }
                }
                return true;
            } catch (Throwable err) {
                RamblerLog.w(TAG, "Failed to replace surrounding text with BYOK output", err);
                return false;
            }
        }

        @Override
        public void dispatchAction(Object pcn, int imeAction) {
            if (pcn instanceof InputConnection ic) {
                try {
                    ic.performEditorAction(imeAction);
                } catch (Throwable ignored) {
                    // Best-effort editor action.
                }
                return;
            }
            RamblerTextPipeline.invokePerformEditorAction(pcn, imeAction);
        }

        private static void ensurePcnHandles(Class<?> cls) {
            if (cachedPcnClass == cls && cachedDeleteSurroundingMethod != null) {
                return;
            }
            Method surr = findMethod(cls, RamblerDynamicConfig.PCN_SURROUNDING_TEXT_METHOD,
                    int.class, int.class, int.class);
            Method before = null;
            Method after = null;
            if (surr != null) {
                before = findMethod(surr.getReturnType(), RamblerDynamicConfig.PDX_BEFORE_CURSOR_METHOD);
                after = findMethod(surr.getReturnType(), RamblerDynamicConfig.PDX_AFTER_CURSOR_METHOD);
            }
            if (surr == null || before == null) {
                logInfo("bridge: missing surr=" + (surr != null) + " before=" + (before != null)
                        + " surrName=" + RamblerDynamicConfig.PCN_SURROUNDING_TEXT_METHOD
                        + " beforeName=" + RamblerDynamicConfig.PDX_BEFORE_CURSOR_METHOD
                        + " cls=" + cls.getName());
            }
            Method begin = findMethod(cls, RamblerDynamicConfig.PCN_BEGIN_BATCH_EDIT_METHOD);
            Method end = findMethod(cls, RamblerDynamicConfig.PCN_END_BATCH_EDIT_METHOD);
            Method del = findMethod(cls, RamblerDynamicConfig.PCN_DELETE_SURROUNDING_METHOD,
                    int.class, int.class);
            Method commit = findMethod(cls, RamblerDynamicConfig.PCN_COMMIT_TEXT_METHOD,
                    CharSequence.class, int.class);
            cachedSurroundingMethod = surr;
            cachedBeforeCursorMethod = before;
            cachedAfterCursorMethod = after;
            cachedBeginBatchMethod = begin;
            cachedEndBatchMethod = end;
            cachedDeleteSurroundingMethod = del;
            cachedCommitTextMethod = commit;
            cachedPcnClass = cls;
        }

        private static Method findMethod(Class<?> cls, String name, Class<?>... params) {
            if (cls == null || name == null || name.isEmpty()) {
                return null;
            }
            try {
                Method m = cls.getMethod(name, params);
                if (!Modifier.isStatic(m.getModifiers())) {
                    m.setAccessible(true);
                    return m;
                }
            } catch (Throwable ignored) {
                // Missing method handled by caller null check.
            }
            return null;
        }
    }
}
