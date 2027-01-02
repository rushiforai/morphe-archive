package dev.abotmaker.ramblerenhancements;

import android.content.Context;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.HapticFeedbackConstants;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.lang.ref.WeakReference;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.WeakHashMap;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.atomic.AtomicReference;

/**
 * Runtime hooks for Gboard Writing Tools V2 ("AI Write"):
 * <ul>
 *   <li>Server prompt &amp; model repair for "Describe your edit"</li>
 *   <li>Fallback {@code <DRAFT>} recovery when native parser returns empty</li>
 *   <li>Injected quick-tap Saved Custom Instructions chip bar + 1-tap Save star button inside
 *       the AI Write prompt panel</li>
 * </ul>
 */
public final class RamblerWritingToolsRuntime {
    private static final String TAG = "RamblerEnhancements";
    static final String TAG_CHIPS_BAR = "rambler_ai_write_chips_bar";
    static final String TAG_SAVE_BUTTON = "rambler_ai_write_save_btn";

    private static final WeakHashMap<Object, PanelSession> ACTIVE_SESSIONS =
            new WeakHashMap<Object, PanelSession>();
    private static final WeakHashMap<Object, MainPanelAdapterPlan> ADAPTER_PLANS =
            new WeakHashMap<Object, MainPanelAdapterPlan>();
    private static final WeakHashMap<Object, MainPanelRequestState> MAIN_REQUEST_STATES =
            new WeakHashMap<Object, MainPanelRequestState>();
    /** The button list used last. Gboard's older panel only tells us "suggest" was tapped. */
    private static volatile WeakReference<MainPanelAdapterPlan> latestPlan =
            new WeakReference<MainPanelAdapterPlan>(null);
    /** The saved prompt that panel sent last, or null when it sent one of Gboard's own styles. */
    private static volatile String olderPanelInstruction;
    private static final Handler MAIN_HANDLER = new Handler(Looper.getMainLooper());
    private static volatile ExecutorService promptExecutor;
    private static volatile Method cachedSubmitMethod;
    private static volatile Class<?> cachedSubmitClass;

    private static final int SLOT_BUILTIN = 0;
    private static final int SLOT_SAVED_PROMPT = 1;
    private static final int SLOT_MANAGE = 2;

    static final class ChipSlot {
        final int kind;
        final Object builtInStyle;
        final RamblerWritingToolsPrompts.SavedPrompt savedPrompt;

        ChipSlot(int kind, Object builtInStyle, RamblerWritingToolsPrompts.SavedPrompt savedPrompt) {
            this.kind = kind;
            this.builtInStyle = builtInStyle;
            this.savedPrompt = savedPrompt;
        }
    }

    static final class MainPanelAdapterPlan {
        final Context context;
        final List<ChipSlot> slots;
        final List<Object> visibleBuiltIns;
        final Object suggestSentinel;
        final Object manageSentinel;
        final String placement;
        final int firstSavedPromptIndex;
        int selectedSlotIndex = -1;
        int pendingClickSlotIndex = -1;

        MainPanelAdapterPlan(
                Context context,
                List<ChipSlot> slots,
                List<Object> visibleBuiltIns,
                Object suggestSentinel,
                Object manageSentinel,
                String placement,
                int firstSavedPromptIndex) {
            this.context = context;
            this.slots = slots;
            this.visibleBuiltIns = visibleBuiltIns;
            this.suggestSentinel = suggestSentinel;
            this.manageSentinel = manageSentinel;
            this.placement = placement;
            this.firstSavedPromptIndex = firstSavedPromptIndex;
        }
    }

    private static final class MainPanelRequestState {
        final AtomicLong seq = new AtomicLong(0L);
        volatile Future<?> inFlightFuture;
    }

    private static final class PanelSession {
        final WeakReference<Object> controllerRef;
        final WeakReference<EditText> editTextRef;
        WeakReference<HorizontalScrollView> chipsBarRef;
        WeakReference<LinearLayout> chipsRowRef;
        WeakReference<FrameLayout> saveButtonRef;
        WeakReference<StarIconView> saveIconRef;
        WeakReference<View> sendButtonRef;
        TextWatcher textWatcher;
        boolean darkSurface;

        PanelSession(Object controller, EditText editText) {
            this.controllerRef = new WeakReference<Object>(controller);
            this.editTextRef = new WeakReference<EditText>(editText);
        }
    }

    private RamblerWritingToolsRuntime() {
    }

    public static String prepareServerPrompt(String prompt) {
        try {
            String repaired = RamblerWritingToolsPrompts.prepareServerPrompt(
                    RamblerWritingToolsPrompts.withoutEarlierInstructions(
                            prompt, olderPanelInstruction));
            int inLen = prompt == null ? -1 : prompt.length();
            int outLen = repaired == null ? -1 : repaired.length();
            boolean changed = prompt != null ? !prompt.equals(repaired) : repaired != null;
            RamblerLog.i(TAG, "WT prompt prepared: inLen=" + inLen + " outLen=" + outLen
                    + " changed=" + changed);
            return repaired;
        } catch (Throwable err) {
            RamblerLog.w(TAG, "prepareServerPrompt failed", err);
            return prompt;
        }
    }

    public static String normalizeServerPromptModel(String modelVersion) {
        try {
            String normalized = RamblerWritingToolsPrompts.normalizeServerPromptModel(modelVersion);
            if (modelVersion == null ? normalized != null : !modelVersion.equals(normalized)) {
                RamblerLog.i(TAG, "WT model normalized: in=" + modelVersion + " out=" + normalized);
            }
            return normalized;
        } catch (Throwable err) {
            RamblerLog.w(TAG, "normalizeServerPromptModel failed", err);
            return modelVersion;
        }
    }

    public static String[] recoverParsedDrafts(String rawResponse, String[] parsedDrafts) {
        try {
            if (!RamblerFlagRuntime.isWritingToolsPromptFixEnabled()) {
                return parsedDrafts;
            }
            RamblerWritingToolsPrompts.RecoveryOutcome outcome =
                    RamblerWritingToolsPrompts.recoverParsedDraftsDetailed(
                            rawResponse, parsedDrafts);
            RamblerLog.i(TAG, "WT response parse: "
                    + RamblerWritingToolsPrompts.describeResponseShape(
                            rawResponse, parsedDrafts, outcome));
            return outcome.drafts;
        } catch (Throwable err) {
            RamblerLog.w(TAG, "recoverParsedDrafts failed", err);
            return parsedDrafts;
        }
    }

    /**
     * Intercepts {@code GenAiGrpcClient.c(Context, wyx, EditorInfo, otd)} when the user has
     * enabled and configured a Bring-Your-Own-Key (BYOK) LLM provider (Gemini / OpenAI-compatible).
     *
     * @return a Gboard {@code ListenableFuture<ImmutableList<ovv>>} ({@code ycb}) when BYOK handles
     *         the request, or {@code null} to fall straight through to Gboard Server.
     */
    public static Object maybeExecuteCustomLlmPrompt(
            Object grpcClient,
            Context context,
            List<?> messages,
            Object editorInfo,
            Object options) {
        if (!RamblerDynamicConfig.FEATURE_WRITING_TOOLS
                || grpcClient == null
                || messages == null
                || messages.isEmpty()) {
            return null;
        }
        Context appContext = null;
        RamblerWritingToolsByokClient.Config readyConfig = null;
        try {
            appContext = context != null ? context.getApplicationContext() : null;
            if (appContext == null) {
                appContext = context != null ? context : RamblerFlagRuntime.resolveContext();
            }
            if (appContext == null) {
                return null;
            }
            RamblerFlagRuntime.seedAndRefreshIfNeeded(appContext);
            final RamblerWritingToolsByokClient.Config usual =
                    RamblerWritingToolsByokClient.readConfig(appContext);
            final String rawPrompt = RamblerWritingToolsPrompts.withoutEarlierInstructions(
                    extractPromptTextFromMessages(messages), olderPanelInstruction);
            if (rawPrompt == null || rawPrompt.isEmpty()) {
                return null;
            }
            if (!usual.isReady()) {
                showGoogleHint(appContext, usual, rawPrompt);
                return null;
            }
            final RamblerWritingToolsByokClient.Config config =
                    RamblerWritingToolsByokClient.forService(
                            appContext,
                            usual,
                            RamblerWritingToolsPrompts.serviceForInstruction(
                                    appContext,
                                    RamblerWritingToolsByokClient.extractRequestFromGboardPrompt(
                                            rawPrompt).instruction));
            readyConfig = config;
            Object executor = resolveGrpcClientExecutor(grpcClient);
            if (executor == null) {
                RamblerLog.w(TAG, "WT BYOK: could not resolve GenAiGrpcClient executor; falling back");
                showNotSent(appContext, config);
                return null;
            }
            Method scheduleMethod = findScheduleCallableMethod(executor.getClass());
            if (scheduleMethod == null) {
                RamblerLog.w(TAG, "WT BYOK: could not resolve schedule(Callable,long,TimeUnit); falling back");
                showNotSent(appContext, config);
                return null;
            }

            final Context toastContext = appContext;
            final ClassLoader gboardLoader = grpcClient.getClass().getClassLoader();
            if (buildGboardPromptResponseList(gboardLoader, "", null) == null
                    || buildGboardPromptResponseList(gboardLoader, "", "OTHER") == null) {
                // Without this the service would answer, but the answer couldn't be shown.
                RamblerLog.w(TAG, "WT BYOK: can't hand answers to this Gboard version; falling back");
                showNotSent(appContext, config);
                return null;
            }
            Callable<Object> task = () -> {
                RamblerWritingToolsByokClient.CallResult result =
                        RamblerWritingToolsByokClient.executePrompt(config, rawPrompt);
                if (result.success) {
                    RamblerLog.i(TAG, "WT BYOK success: provider=" + config.providerLabel()
                            + " model=" + config.model
                            + " ms=" + result.elapsedMs
                            + " outLen=" + result.text.length()
                            + " backup=" + result.viaBackup);
                    if (result.viaBackup) {
                        RamblerKeyboardMessage.show(
                                toastContext, result.backupNotice(toastContext));
                    }
                    Object responseList = buildGboardPromptResponseList(
                            gboardLoader, result.text, null);
                    if (responseList != null) {
                        return responseList;
                    }
                    RamblerLog.w(TAG, "WT BYOK: failed to build Gboard response wrapper");
                } else {
                    RamblerLog.w(TAG, "WT BYOK failed: provider=" + config.providerLabel()
                            + " err=" + RamblerLog.errorKind(result.errorSummary)
                            + " ms=" + result.elapsedMs);
                }

                showToast(toastContext, RamblerText.format(
                        toastContext,
                        R.string.rambler_err_kept,
                        RamblerByokError.message(toastContext, result, config)));
                return buildGboardPromptResponseList(gboardLoader, "", "OTHER");
            };

            return scheduleMethod.invoke(
                    executor, task, Long.valueOf(0L), TimeUnit.MILLISECONDS);
        } catch (Throwable err) {
            RamblerLog.w(TAG, "maybeExecuteCustomLlmPrompt failed; falling back to Gboard Server", err);
            if (readyConfig != null) {
                showNotSent(appContext, readyConfig);
            }
            return null;
        }
    }

    /** Now and then says that Google does this edit, so a weak result isn't a mystery. */
    private static void showGoogleHint(
            Context context, RamblerWritingToolsByokClient.Config config, String rawPrompt) {
        if (RamblerWritingToolsByokClient.extractRequestFromGboardPrompt(rawPrompt)
                .instruction.isEmpty()) {
            return;
        }
        String hint = RamblerAiServiceHint.takeGoogleHint(
                context, config, System.currentTimeMillis());
        if (hint != null) {
            showToast(context, hint);
        }
    }

    /** The service is on, but the text never left for it and Google does the edit. */
    private static void showNotSent(
            Context context, RamblerWritingToolsByokClient.Config config) {
        showToast(context, RamblerText.format(
                context,
                R.string.rambler_err_fallback,
                RamblerText.format(
                        context, R.string.rambler_err_not_sent, config.serviceName())));
    }

    private static void showToast(Context context, String message) {
        RamblerKeyboardMessage.showLong(context, message);
    }

    private static String extractPromptTextFromMessages(List<?> messages) {
        String methodName = RamblerDynamicConfig.WRITING_TOOLS_BYOK_MSG_TEXT_METHOD;
        for (Object msg : messages) {
            if (msg == null) {
                continue;
            }
            try {
                Method m = findMethodByNameAndArity(msg.getClass(), methodName, 0);
                if (m != null && m.getReturnType() == String.class) {
                    Object val = m.invoke(msg);
                    if (val instanceof String && !((String) val).trim().isEmpty()) {
                        return (String) val;
                    }
                }
            } catch (Throwable ignored) {
                // Non-text modality (e.g. image message) throws on text getter; skip.
            }
        }
        return null;
    }

    private static Object resolveGrpcClientExecutor(Object grpcClient) {
        Object byName = readField(grpcClient, RamblerDynamicConfig.WRITING_TOOLS_BYOK_EXECUTOR_FIELD);
        if (byName instanceof ScheduledExecutorService) {
            return byName;
        }
        Class<?> cls = grpcClient.getClass();
        while (cls != null && cls != Object.class) {
            for (Field f : cls.getDeclaredFields()) {
                if (ScheduledExecutorService.class.isAssignableFrom(f.getType())) {
                    try {
                        f.setAccessible(true);
                        Object val = f.get(grpcClient);
                        if (val != null) {
                            return val;
                        }
                    } catch (Throwable ignored) {
                        // Try next field.
                    }
                }
            }
            cls = cls.getSuperclass();
        }
        return null;
    }

    private static Method findScheduleCallableMethod(Class<?> executorClass) {
        String preferred = RamblerDynamicConfig.WRITING_TOOLS_BYOK_EXECUTOR_SCHEDULE_METHOD;
        if (preferred != null && !preferred.isEmpty()) {
            try {
                Method m = executorClass.getMethod(
                        preferred, Callable.class, long.class, TimeUnit.class);
                m.setAccessible(true);
                return m;
            } catch (Throwable ignored) {
                // Fallback to signature scan below.
            }
        }
        for (Method m : executorClass.getMethods()) {
            Class<?>[] params = m.getParameterTypes();
            if (params.length == 3
                    && params[0] == Callable.class
                    && params[1] == long.class
                    && params[2] == TimeUnit.class
                    && Future.class.isAssignableFrom(m.getReturnType())) {
                m.setAccessible(true);
                return m;
            }
        }
        return null;
    }

    private static Object buildGboardPromptResponseList(
            ClassLoader loader, String responseText, String errorEnumName) {
        try {
            Class<?> responseClass = Class.forName(
                    RamblerDynamicConfig.WRITING_TOOLS_BYOK_RESPONSE_CLASS, false, loader);
            Method emptyBuilderMethod = findMethodByNameAndArity(
                    responseClass,
                    RamblerDynamicConfig.WRITING_TOOLS_BYOK_RESPONSE_EMPTY_BUILDER_METHOD,
                    0);
            if (emptyBuilderMethod == null) {
                return null;
            }
            Object builder = emptyBuilderMethod.invoke(null);
            if (builder == null) {
                return null;
            }

            if (errorEnumName != null) {
                Method errorMethod = findMethodByNameAndArity(
                        builder.getClass(),
                        RamblerDynamicConfig.WRITING_TOOLS_BYOK_BUILDER_ERROR_METHOD,
                        1);
                if (errorMethod != null) {
                    Class<?> errEnumCls = errorMethod.getParameterTypes()[0];
                    Object[] constants = errEnumCls.getEnumConstants();
                    Object chosen = null;
                    if (constants != null) {
                        for (Object c : constants) {
                            if (c instanceof Enum<?>
                                    && errorEnumName.equals(((Enum<?>) c).name())) {
                                chosen = c;
                                break;
                            }
                        }
                        if (chosen == null && constants.length > 0) {
                            chosen = constants[constants.length - 1];
                        }
                    }
                    if (chosen != null) {
                        errorMethod.invoke(builder, chosen);
                    }
                }
            } else {
                Method textMethod = findSingleArgMethod(
                        builder.getClass(),
                        RamblerDynamicConfig.WRITING_TOOLS_BYOK_BUILDER_TEXT_METHOD,
                        String.class);
                if (textMethod == null) {
                    return null;
                }
                textMethod.invoke(builder, responseText == null ? "" : responseText);
            }

            Method buildMethod = findMethodByNameAndArity(
                    builder.getClass(),
                    RamblerDynamicConfig.WRITING_TOOLS_BYOK_BUILDER_BUILD_METHOD,
                    0);
            if (buildMethod == null) {
                return null;
            }
            Object ovv = buildMethod.invoke(builder);
            if (ovv == null) {
                return null;
            }

            Class<?> listClass = Class.forName(
                    RamblerDynamicConfig.WRITING_TOOLS_BYOK_LIST_CLASS, false, loader);
            Method ofMethod = listClass.getMethod(
                    RamblerDynamicConfig.WRITING_TOOLS_BYOK_LIST_OF_METHOD, Object.class);
            ofMethod.setAccessible(true);
            return ofMethod.invoke(null, ovv);
        } catch (Throwable err) {
            RamblerLog.w(TAG, "buildGboardPromptResponseList failed", err);
            return null;
        }
    }

    // =========================================================================
    // Writing Tools V2 main panel ("AI Rewrite" toolbar button) hooks
    // =========================================================================

    /**
     * Customizes Gboard's {@code WritingToolsStylesAdapter} built-in style list:
     * filters out user-hidden built-in styles, injects saved prompts marked for the
     * main panel, and appends a quick-access Manage chip.
     */
    public static Object customizeMainPanelStyles(
            Object adapter, Context context, Object originalImmutableList) {
        if (adapter == null || context == null || originalImmutableList == null) {
            return originalImmutableList;
        }
        try {
            RamblerFlagRuntime.seedAndRefreshIfNeeded(context);
            if (!RamblerDynamicConfig.FEATURE_WRITING_TOOLS) {
                return originalImmutableList;
            }
            if (!(originalImmutableList instanceof List<?>)) {
                return originalImmutableList;
            }
            List<?> original = (List<?>) originalImmutableList;
            if (original.isEmpty()) {
                return originalImmutableList;
            }

            Object firstElem = original.get(0);
            if (firstElem == null || !firstElem.getClass().isEnum()) {
                return originalImmutableList;
            }
            Object[] allEnumValues = firstElem.getClass().getEnumConstants();
            if (allEnumValues == null || allEnumValues.length == 0) {
                return originalImmutableList;
            }

            Object suggestSentinel = findEnumByKey(allEnumValues, "suggest");
            Object manageSentinel = findEnumByKey(allEnumValues, "my_style");
            if (suggestSentinel == null) {
                return originalImmutableList;
            }

            Set<String> hiddenBuiltIns =
                    RamblerWritingToolsPrompts.readHiddenBuiltInStyles(context);
            boolean showCustomChips =
                    RamblerEnhancementsSettings.readWritingToolsSavedPromptsBarEnabled(context);
            List<RamblerWritingToolsPrompts.SavedPrompt> savedPrompts = showCustomChips
                    ? RamblerWritingToolsPrompts.readMainPanelPrompts(context)
                    : Collections.<RamblerWritingToolsPrompts.SavedPrompt>emptyList();
            String placement = RamblerWritingToolsPrompts.readMainPanelPlacement(context);

            List<Object> visibleBuiltIns = new ArrayList<Object>();
            for (Object item : original) {
                if (item == null) {
                    continue;
                }
                String key = RamblerWritingToolsPrompts.normalizeStyleKey(item.toString());
                if (!hiddenBuiltIns.contains(key)) {
                    visibleBuiltIns.add(item);
                }
            }

            // Never leave the pill bar completely empty.
            if (visibleBuiltIns.isEmpty() && savedPrompts.isEmpty()) {
                for (Object item : original) {
                    if (item != null) {
                        visibleBuiltIns.add(item);
                    }
                }
            }

            List<ChipSlot> slots = new ArrayList<ChipSlot>();
            List<Object> backingEnums = new ArrayList<Object>();

            if (RamblerWritingToolsPrompts.PLACEMENT_FIRST.equals(placement)) {
                appendSavedPromptSlots(slots, backingEnums, savedPrompts, suggestSentinel);
                appendBuiltInSlots(slots, backingEnums, visibleBuiltIns, 0, visibleBuiltIns.size());
            } else if (RamblerWritingToolsPrompts.PLACEMENT_AFTER_BUILTIN.equals(placement)) {
                appendBuiltInSlots(slots, backingEnums, visibleBuiltIns, 0, visibleBuiltIns.size());
                appendSavedPromptSlots(slots, backingEnums, savedPrompts, suggestSentinel);
            } else {
                // Default: keep the first enabled built-in style at index 0, then show saved
                // prompts right beside it so they are immediately visible without scrolling.
                int firstCount = visibleBuiltIns.isEmpty() ? 0 : 1;
                appendBuiltInSlots(slots, backingEnums, visibleBuiltIns, 0, firstCount);
                appendSavedPromptSlots(slots, backingEnums, savedPrompts, suggestSentinel);
                appendBuiltInSlots(
                        slots, backingEnums, visibleBuiltIns, firstCount, visibleBuiltIns.size());
            }

            if (showCustomChips && manageSentinel != null) {
                slots.add(new ChipSlot(SLOT_MANAGE, manageSentinel, null));
                backingEnums.add(manageSentinel);
            }

            Object newImmutableList = buildImmutableListCopy(originalImmutableList, backingEnums);
            if (newImmutableList == null) {
                return originalImmutableList;
            }

            int firstSavedIdx = -1;
            for (int i = 0; i < slots.size(); i++) {
                if (slots.get(i).kind == SLOT_SAVED_PROMPT) {
                    firstSavedIdx = i;
                    break;
                }
            }

            MainPanelAdapterPlan plan = new MainPanelAdapterPlan(
                    context.getApplicationContext() != null
                            ? context.getApplicationContext()
                            : context,
                    slots,
                    visibleBuiltIns,
                    suggestSentinel,
                    manageSentinel,
                    placement,
                    firstSavedIdx);
            synchronized (ADAPTER_PLANS) {
                ADAPTER_PLANS.put(adapter, plan);
            }
            latestPlan = new WeakReference<MainPanelAdapterPlan>(plan);
            return newImmutableList;
        } catch (Throwable err) {
            RamblerLog.w(TAG, "customizeMainPanelStyles failed", err);
            return originalImmutableList;
        }
    }

    /**
     * Ensures {@code WritingToolsStylesAdapter.B(rco)} returns a style that is actually visible
     * after built-in filtering (or {@code suggest} when saved prompts are configured first).
     */
    public static Object normalizeMainPanelDefaultStyle(Object adapter, Object defaultStyle) {
        if (adapter == null) {
            return defaultStyle;
        }
        try {
            MainPanelAdapterPlan plan = getAdapterPlan(adapter);
            if (plan == null || plan.slots.isEmpty()) {
                return defaultStyle;
            }
            if (RamblerWritingToolsPrompts.PLACEMENT_FIRST.equals(plan.placement)
                    && plan.firstSavedPromptIndex >= 0) {
                plan.selectedSlotIndex = plan.firstSavedPromptIndex;
                return plan.suggestSentinel;
            }
            if (defaultStyle != null && plan.visibleBuiltIns.contains(defaultStyle)) {
                plan.selectedSlotIndex = -1;
                return defaultStyle;
            }
            for (Object builtIn : plan.visibleBuiltIns) {
                if (!"prompt".equals(
                        RamblerWritingToolsPrompts.normalizeStyleKey(builtIn.toString()))) {
                    plan.selectedSlotIndex = -1;
                    return builtIn;
                }
            }
            if (!plan.visibleBuiltIns.isEmpty()) {
                plan.selectedSlotIndex = -1;
                return plan.visibleBuiltIns.get(0);
            }
            if (plan.firstSavedPromptIndex >= 0) {
                plan.selectedSlotIndex = plan.firstSavedPromptIndex;
                return plan.suggestSentinel;
            }
            return defaultStyle;
        } catch (Throwable err) {
            RamblerLog.w(TAG, "normalizeMainPanelDefaultStyle failed", err);
            return defaultStyle;
        }
    }

    /**
     * Overrides {@code WritingToolsStylesAdapter.z()} when a saved prompt pill is selected
     * so multiple saved prompts (which share the {@code suggest} sentinel enum) highlight
     * independently at their exact adapter position.
     */
    public static int getMainPanelSelectedPosition(Object adapter) {
        if (adapter == null) {
            return -1;
        }
        MainPanelAdapterPlan plan = getAdapterPlan(adapter);
        if (plan == null) {
            return -1;
        }
        int idx = plan.selectedSlotIndex;
        if (idx >= 0 && idx < plan.slots.size()) {
            return idx;
        }
        return -1;
    }

    /**
     * Customizes label/icon/long-press on each bound pill in {@code WritingToolsStylesAdapter}.
     */
    public static void onBindMainPanelStyleChip(Object adapter, View chipView, int position) {
        if (adapter == null || chipView == null || position < 0) {
            return;
        }
        try {
            MainPanelAdapterPlan plan = getAdapterPlan(adapter);
            if (plan == null || position >= plan.slots.size()) {
                return;
            }
            ChipSlot slot = plan.slots.get(position);
            if (slot.kind == SLOT_SAVED_PROMPT && slot.savedPrompt != null) {
                String label = slot.savedPrompt.displayLabel();
                if (chipView instanceof TextView) {
                    ((TextView) chipView).setText(label);
                }
                chipView.setContentDescription(label);
                chipView.setOnLongClickListener(v -> {
                    v.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS);
                    openWritingToolsManager(v.getContext());
                    return true;
                });
            } else if (slot.kind == SLOT_MANAGE) {
                clearMaterialButtonIcon(chipView);
                if (chipView instanceof TextView) {
                    ((TextView) chipView).setText(
                            RamblerText.get(chipView.getContext(), R.string.rambler_wt_runtime_manage_chip));
                }
                chipView.setContentDescription(
                        RamblerText.get(chipView.getContext(), R.string.rambler_wt_runtime_manage_desc));
                chipView.setOnLongClickListener(null);
            } else {
                chipView.setOnLongClickListener(null);
            }
        } catch (Throwable err) {
            RamblerLog.w(TAG, "onBindMainPanelStyleChip failed", err);
        }
    }

    /**
     * Called at the entry of {@code WritingToolsStylesAdapter.M(int, hts, boolean, boolean)}.
     *
     * @return {@code true} if the click was fully handled (e.g. Manage chip) and {@code M}
     *         should return immediately without changing the selected pill.
     */
    public static boolean onMainPanelBeforeChipSelect(
            Object adapter, int position, boolean userInitiated) {
        if (adapter == null || !userInitiated || position < 0) {
            return false;
        }
        try {
            MainPanelAdapterPlan plan = getAdapterPlan(adapter);
            if (plan == null || position >= plan.slots.size()) {
                return false;
            }
            latestPlan = new WeakReference<MainPanelAdapterPlan>(plan);
            ChipSlot slot = plan.slots.get(position);
            if (slot.kind == SLOT_MANAGE) {
                openWritingToolsManager(plan.context);
                return true;
            }
            if (slot.kind == SLOT_SAVED_PROMPT) {
                plan.pendingClickSlotIndex = position;
                return false;
            }
            plan.pendingClickSlotIndex = -1;
            plan.selectedSlotIndex = -1;
            return false;
        } catch (Throwable err) {
            RamblerLog.w(TAG, "onMainPanelBeforeChipSelect failed", err);
            return false;
        }
    }

    /**
     * Called at the entry of {@code WritingToolsPanelInnerControllerV2.J(ovu)}.
     *
     * @return {@code true} when a saved prompt request was launched in-place and {@code J}
     *         should return {@code true} without forwarding to Gboard's built-in style path.
     */
    public static boolean onMainPanelRequestStyle(Object panelController, Object styleEnum) {
        if (panelController == null || !RamblerDynamicConfig.FEATURE_WRITING_TOOLS) {
            return false;
        }
        try {
            cancelInFlightMainPanelPrompt(panelController);
            Object adapter = readField(
                    panelController, RamblerDynamicConfig.WRITING_TOOLS_MAIN_ADAPTER_FIELD);
            MainPanelAdapterPlan plan = adapter == null ? null : getAdapterPlan(adapter);

            String key = styleEnum == null
                    ? ""
                    : RamblerWritingToolsPrompts.normalizeStyleKey(styleEnum.toString());
            if (!"suggest".equals(key)) {
                if (plan != null) {
                    plan.selectedSlotIndex = -1;
                    plan.pendingClickSlotIndex = -1;
                }
                return false;
            }

            if (plan == null) {
                return false;
            }
            int slotIdx;
            if (plan.pendingClickSlotIndex >= 0) {
                slotIdx = plan.pendingClickSlotIndex;
            } else if (plan.selectedSlotIndex >= 0) {
                slotIdx = plan.selectedSlotIndex;
            } else {
                // Built-in SUGGEST chip (not a Rambler saved-prompt slot) — defer to Gboard.
                return false;
            }
            plan.pendingClickSlotIndex = -1;
            if (slotIdx < 0 || slotIdx >= plan.slots.size()) {
                return false;
            }
            ChipSlot slot = plan.slots.get(slotIdx);
            if (slot.kind != SLOT_SAVED_PROMPT || slot.savedPrompt == null) {
                return false;
            }
            plan.selectedSlotIndex = slotIdx;
            executeSavedPromptInMainPanel(panelController, slot.savedPrompt.instruction);
            return true;
        } catch (Throwable err) {
            RamblerLog.w(TAG, "onMainPanelRequestStyle failed", err);
            return false;
        }
    }

    /**
     * Called where Gboard reads the fixed instruction of its built-in "suggest" style.
     *
     * <p>Saved prompts borrow that style. The newer panel runs them in
     * {@link #onMainPanelRequestStyle}, but the older one (used when Writing Tools V2 is off, as
     * GboardSamsung does by default) goes straight to Gboard, which would send its own "make it
     * more polished" text instead of the user's prompt.
     */
    public static String resolveSuggestInstruction(String builtInInstruction) {
        olderPanelInstruction = null;
        try {
            MainPanelAdapterPlan plan = latestPlan.get();
            if (plan == null || !RamblerDynamicConfig.FEATURE_WRITING_TOOLS) {
                return builtInInstruction;
            }
            int slotIdx = plan.pendingClickSlotIndex >= 0
                    ? plan.pendingClickSlotIndex
                    : plan.selectedSlotIndex;
            if (slotIdx < 0 || slotIdx >= plan.slots.size()) {
                return builtInInstruction;
            }
            ChipSlot slot = plan.slots.get(slotIdx);
            if (slot.kind != SLOT_SAVED_PROMPT || slot.savedPrompt == null
                    || slot.savedPrompt.instruction.isEmpty()) {
                return builtInInstruction;
            }
            plan.pendingClickSlotIndex = -1;
            plan.selectedSlotIndex = slotIdx;
            olderPanelInstruction = slot.savedPrompt.instruction;
            RamblerLog.i(TAG, "WT saved prompt sent through the older panel: instrLen="
                    + slot.savedPrompt.instruction.length());
            return slot.savedPrompt.instruction;
        } catch (Throwable err) {
            RamblerLog.w(TAG, "resolveSuggestInstruction failed", err);
            return builtInInstruction;
        }
    }

    private static void executeSavedPromptInMainPanel(
            Object panelController, String instruction) {
        if (panelController == null || instruction == null || instruction.trim().isEmpty()) {
            return;
        }
        MainPanelRequestState reqState = getOrCreateRequestState(panelController);
        final long reqId = reqState.seq.incrementAndGet();
        cancelFutureQuietly(reqState.inFlightFuture);
        reqState.inFlightFuture = null;

        try {
            // 1. Cancel any active built-in style request.
            Object requestCtrl = readField(
                    panelController, RamblerDynamicConfig.WRITING_TOOLS_MAIN_REQUEST_CTRL_FIELD);
            if (requestCtrl != null) {
                invokeNoArg(
                        requestCtrl,
                        RamblerDynamicConfig.WRITING_TOOLS_MAIN_REQUEST_CANCEL_METHOD);
            }

            // 2. Show native WAITING shimmer while preserving the current panel mode (e.g. Replace).
            setMainPanelWaitingState(panelController);

            // 3. Grab JarvisPromptHandlerImpl (hzh) and current Rewrite TriggerInfo (rco).
            Object promptHandler = invokeNoArg(
                    panelController, RamblerDynamicConfig.WRITING_TOOLS_MAIN_HANDLER_METHOD);
            Object triggerInfo = readField(
                    panelController, RamblerDynamicConfig.WRITING_TOOLS_MAIN_TRIGGER_FIELD);
            if (promptHandler == null || triggerInfo == null) {
                deliverMainPanelError(panelController, "OTHER");
                return;
            }

            // 4. Start a clean single-turn session from the original editor text so switching
            //    between saved prompts never chains onto an earlier rewrite's draft.
            resetPromptHandlerSessionId(promptHandler);

            // 5. Clone TriggerInfo (rco) with the custom instruction and call hzh.h(rco).
            Object rcoWithPrompt = cloneTriggerWithInstruction(triggerInfo, instruction);
            if (rcoWithPrompt == null) {
                deliverMainPanelError(panelController, "OTHER");
                return;
            }

            Method fetchMethod = findSingleArgMethod(
                    promptHandler.getClass(),
                    RamblerDynamicConfig.WRITING_TOOLS_PROMPT_FETCH_METHOD,
                    triggerInfo.getClass());
            if (fetchMethod == null) {
                deliverMainPanelError(panelController, "OTHER");
                return;
            }
            Object futureObj = fetchMethod.invoke(promptHandler, rcoWithPrompt);
            if (!(futureObj instanceof Future<?>)) {
                deliverMainPanelError(panelController, "OTHER");
                return;
            }
            final Future<?> future = (Future<?>) futureObj;
            reqState.inFlightFuture = future;

            final WeakReference<Object> controllerRef = new WeakReference<Object>(panelController);
            getPromptExecutor().execute(() -> {
                List<Object> drafts = null;
                boolean failed = false;
                Future<?> activeFuture = future;
                try {
                    Object result = activeFuture.get(25, TimeUnit.SECONDS);
                    drafts = extractDraftsFromPromptResult(result, instruction);
                    if ((drafts == null || drafts.isEmpty())
                            && !activeFuture.isCancelled()
                            && reqState.seq.get() == reqId) {
                        RamblerLog.i(TAG, "Main panel saved prompt returned empty drafts; retrying once");
                        resetPromptHandlerSessionId(promptHandler);
                        Object retryFutureObj = fetchMethod.invoke(promptHandler, rcoWithPrompt);
                        if (retryFutureObj instanceof Future<?>) {
                            activeFuture = (Future<?>) retryFutureObj;
                            reqState.inFlightFuture = activeFuture;
                            Object retryResult = activeFuture.get(25, TimeUnit.SECONDS);
                            drafts = extractDraftsFromPromptResult(retryResult, instruction);
                        }
                    }
                } catch (Throwable err) {
                    if (!activeFuture.isCancelled()) {
                        RamblerLog.w(TAG, "Main panel saved prompt request failed", err);
                        failed = true;
                    }
                }
                final List<Object> finalDrafts = drafts;
                final boolean finalFailed = failed;
                MAIN_HANDLER.post(() -> {
                    Object ctrl = controllerRef.get();
                    if (ctrl == null || reqState.seq.get() != reqId) {
                        return;
                    }
                    Object delegate = readField(
                            ctrl, RamblerDynamicConfig.WRITING_TOOLS_MAIN_DELEGATE_FIELD);
                    if (delegate == null) {
                        return;
                    }
                    if (finalFailed) {
                        deliverMainPanelError(ctrl, "OTHER");
                    } else if (finalDrafts == null || finalDrafts.isEmpty()) {
                        deliverMainPanelError(ctrl, "NO_OR_EMPTY_RESPONSE");
                    } else {
                        deliverMainPanelDrafts(ctrl, delegate, finalDrafts);
                    }
                });
            });
        } catch (Throwable err) {
            RamblerLog.w(TAG, "executeSavedPromptInMainPanel failed", err);
            deliverMainPanelError(panelController, "OTHER");
        }
    }

    private static void cancelInFlightMainPanelPrompt(Object panelController) {
        if (panelController == null) {
            return;
        }
        MainPanelRequestState reqState;
        synchronized (MAIN_REQUEST_STATES) {
            reqState = MAIN_REQUEST_STATES.get(panelController);
        }
        if (reqState != null) {
            reqState.seq.incrementAndGet();
            cancelFutureQuietly(reqState.inFlightFuture);
            reqState.inFlightFuture = null;
        }
    }

    private static void setMainPanelWaitingState(Object panelController) throws Exception {
        Object modeObj = readField(
                panelController, RamblerDynamicConfig.WRITING_TOOLS_MAIN_MODE_FIELD);
        int mode = (modeObj instanceof Integer) ? ((Integer) modeObj).intValue() : 2;
        Method stateMethod = findMethodByNameAndArity(
                panelController.getClass(),
                RamblerDynamicConfig.WRITING_TOOLS_MAIN_STATE_METHOD,
                2);
        if (stateMethod == null) {
            return;
        }
        Class<?> stateEnumClass = stateMethod.getParameterTypes()[1];
        Object[] constants = stateEnumClass.getEnumConstants();
        if (constants == null || constants.length < 2) {
            return;
        }
        // WritingToolsStatus enum ordinals: 0=INIT, 1=WAITING, 2=SUCCESS, 3=FAILED, 4=REPORT.
        Object waitingState = constants[1];
        stateMethod.invoke(panelController, Integer.valueOf(mode), waitingState);
    }

    private static void deliverMainPanelDrafts(
            Object panelController, Object delegate, List<Object> ovvDrafts) {
        try {
            Method deliverMethod = findMethodByNameAndArity(
                    panelController.getClass(),
                    RamblerDynamicConfig.WRITING_TOOLS_MAIN_DELIVER_METHOD,
                    3);
            if (deliverMethod == null) {
                return;
            }
            CharSequence charSeqE = readDelegateCharSequence(
                    delegate, RamblerDynamicConfig.WRITING_TOOLS_MAIN_DELEGATE_BEFORE_METHOD);
            CharSequence charSeqF = readDelegateCharSequence(
                    delegate, RamblerDynamicConfig.WRITING_TOOLS_MAIN_DELEGATE_AFTER_METHOD);
            deliverMethod.invoke(panelController, ovvDrafts, charSeqE, charSeqF);
        } catch (Throwable err) {
            RamblerLog.w(TAG, "deliverMainPanelDrafts failed", err);
        }
    }

    private static void deliverMainPanelError(Object panelController, String errorName) {
        try {
            Method errorMethod = findMethodByNameAndArity(
                    panelController.getClass(),
                    RamblerDynamicConfig.WRITING_TOOLS_MAIN_ERROR_METHOD,
                    1);
            if (errorMethod == null) {
                return;
            }
            Class<?> errorEnumClass = errorMethod.getParameterTypes()[0];
            Object[] constants = errorEnumClass.getEnumConstants();
            if (constants == null || constants.length == 0) {
                return;
            }
            Object target = null;
            for (Object constant : constants) {
                if (constant instanceof Enum<?>
                        && errorName.equals(((Enum<?>) constant).name())) {
                    target = constant;
                    break;
                }
            }
            if (target == null) {
                target = constants.length > 1 ? constants[1] : constants[0];
            }
            errorMethod.invoke(panelController, target);
        } catch (Throwable err) {
            RamblerLog.w(TAG, "deliverMainPanelError failed", err);
        }
    }

    private static void resetPromptHandlerSessionId(Object promptHandler) {
        try {
            for (Field field : promptHandler.getClass().getDeclaredFields()) {
                if (AtomicReference.class.isAssignableFrom(field.getType())) {
                    field.setAccessible(true);
                    Object ref = field.get(promptHandler);
                    if (ref instanceof AtomicReference<?>) {
                        ((AtomicReference<?>) ref).set(null);
                    }
                    return;
                }
            }
        } catch (Throwable ignored) {
            // Non-fatal: Gboard will reuse or recreate session.
        }
    }

    private static Object cloneTriggerWithInstruction(
            Object triggerInfo, String instruction) throws Exception {
        Class<?> rcoClass = triggerInfo.getClass();
        Method cloneMethod = findSingleArgMethod(
                rcoClass, RamblerDynamicConfig.WRITING_TOOLS_PROMPT_CLONE_METHOD, rcoClass);
        if (cloneMethod == null) {
            return null;
        }
        Object builder = cloneMethod.invoke(null, triggerInfo);
        if (builder == null) {
            return null;
        }
        Method setter = findMethodByNameAndArity(
                builder.getClass(), RamblerDynamicConfig.WRITING_TOOLS_PROMPT_SETTER_METHOD, 1);
        if (setter == null) {
            return null;
        }
        Class<?> optionalClass = setter.getParameterTypes()[0];
        Method optionalOf = optionalClass.getMethod("of", Object.class);
        Object optInstruction = optionalOf.invoke(null, instruction);
        setter.invoke(builder, optInstruction);

        Method buildMethod = findMethodByNameAndArity(
                builder.getClass(), RamblerDynamicConfig.WRITING_TOOLS_PROMPT_BUILD_METHOD, 0);
        if (buildMethod == null) {
            return null;
        }
        return buildMethod.invoke(builder);
    }

    private static List<Object> extractDraftsFromPromptResult(Object result, String instruction) {
        if (!(result instanceof List<?>)) {
            return Collections.emptyList();
        }
        List<?> raw = (List<?>) result;
        List<Object> drafts = new ArrayList<Object>(raw.size());
        Field draftField = null;
        for (Object item : raw) {
            if (item == null) {
                continue;
            }
            if (draftField == null) {
                draftField = findDraftItemField(item.getClass());
            }
            if (draftField != null) {
                try {
                    Object ovv = draftField.get(item);
                    if (ovv != null && !isInstructionEcho(ovv, instruction)) {
                        drafts.add(ovv);
                    }
                } catch (Throwable ignored) {
                    // Skip unreadable element.
                }
            }
        }
        return drafts;
    }

    private static boolean isInstructionEcho(Object draft, String instruction) {
        if (!RamblerFlagRuntime.isWritingToolsPromptFixEnabled()
                || instruction == null
                || instruction.trim().isEmpty()) {
            return false;
        }
        if (draft instanceof CharSequence) {
            return RamblerWritingToolsPrompts.repeatsInstruction(draft.toString(), instruction);
        }
        for (Field field : draft.getClass().getDeclaredFields()) {
            if (java.lang.reflect.Modifier.isStatic(field.getModifiers())
                    || !CharSequence.class.isAssignableFrom(field.getType())) {
                continue;
            }
            try {
                field.setAccessible(true);
                CharSequence text = (CharSequence) field.get(draft);
                if (text != null
                        && RamblerWritingToolsPrompts.repeatsInstruction(
                                text.toString(), instruction)) {
                    RamblerLog.i(TAG, "WT response rejected: verbatim instruction echo");
                    return true;
                }
            } catch (Throwable ignored) {
                // Leave unfamiliar result layouts to Gboard.
            }
        }
        return false;
    }

    private static Field findDraftItemField(Class<?> hzcClass) {
        try {
            Field aField = hzcClass.getDeclaredField("a");
            aField.setAccessible(true);
            return aField;
        } catch (Throwable ignored) {
            // Fallback: pick first non-enum, non-List field.
        }
        for (Field f : hzcClass.getDeclaredFields()) {
            Class<?> t = f.getType();
            if (!t.isPrimitive() && !t.isEnum() && !Collection.class.isAssignableFrom(t)) {
                f.setAccessible(true);
                return f;
            }
        }
        return null;
    }

    private static CharSequence readDelegateCharSequence(Object delegate, String methodName) {
        try {
            Method m = delegate.getClass().getMethod(methodName);
            if (CharSequence.class.isAssignableFrom(m.getReturnType())) {
                Object val = m.invoke(delegate);
                return val instanceof CharSequence ? (CharSequence) val : "";
            }
        } catch (Throwable ignored) {
            // Safe fallback.
        }
        return "";
    }

    private static void appendBuiltInSlots(
            List<ChipSlot> slots,
            List<Object> backingEnums,
            List<Object> visibleBuiltIns,
            int start,
            int end) {
        for (int i = start; i < end && i < visibleBuiltIns.size(); i++) {
            Object item = visibleBuiltIns.get(i);
            slots.add(new ChipSlot(SLOT_BUILTIN, item, null));
            backingEnums.add(item);
        }
    }

    private static void appendSavedPromptSlots(
            List<ChipSlot> slots,
            List<Object> backingEnums,
            List<RamblerWritingToolsPrompts.SavedPrompt> savedPrompts,
            Object suggestSentinel) {
        for (RamblerWritingToolsPrompts.SavedPrompt prompt : savedPrompts) {
            slots.add(new ChipSlot(SLOT_SAVED_PROMPT, suggestSentinel, prompt));
            backingEnums.add(suggestSentinel);
        }
    }

    private static Object findEnumByKey(Object[] constants, String expectedKey) {
        for (Object constant : constants) {
            if (constant != null
                    && expectedKey.equals(
                            RamblerWritingToolsPrompts.normalizeStyleKey(constant.toString()))) {
                return constant;
            }
        }
        return null;
    }

    private static Object buildImmutableListCopy(
            Object sampleImmutableList, List<Object> elements) {
        Class<?> cls = sampleImmutableList.getClass();
        String copyMethodName = RamblerDynamicConfig.WRITING_TOOLS_IMMUTABLE_LIST_COPY_METHOD;
        while (cls != null && cls != Object.class) {
            try {
                Method copyOf = cls.getDeclaredMethod(copyMethodName, Collection.class);
                copyOf.setAccessible(true);
                return copyOf.invoke(null, elements);
            } catch (Throwable ignored) {
                // Walk up to ImmutableList base class (wyx) from RegularImmutableList (xed).
            }
            cls = cls.getSuperclass();
        }
        return null;
    }

    private static void clearMaterialButtonIcon(View chipView) {
        try {
            Method iconMethod = findMethodByNameAndArity(
                    chipView.getClass(), RamblerDynamicConfig.WRITING_TOOLS_CHIP_ICON_METHOD, 1);
            if (iconMethod != null && iconMethod.getParameterTypes()[0] == int.class) {
                iconMethod.invoke(chipView, Integer.valueOf(0));
            }
        } catch (Throwable ignored) {
            // Non-fatal: chip still shows text cleanly.
        }
    }

    private static MainPanelAdapterPlan getAdapterPlan(Object adapter) {
        synchronized (ADAPTER_PLANS) {
            return ADAPTER_PLANS.get(adapter);
        }
    }

    private static MainPanelRequestState getOrCreateRequestState(Object panelController) {
        synchronized (MAIN_REQUEST_STATES) {
            MainPanelRequestState state = MAIN_REQUEST_STATES.get(panelController);
            if (state == null) {
                state = new MainPanelRequestState();
                MAIN_REQUEST_STATES.put(panelController, state);
            }
            return state;
        }
    }

    private static ExecutorService getPromptExecutor() {
        ExecutorService exec = promptExecutor;
        if (exec == null) {
            synchronized (RamblerWritingToolsRuntime.class) {
                exec = promptExecutor;
                if (exec == null) {
                    exec = Executors.newCachedThreadPool(r -> {
                        Thread t = new Thread(r, "rambler-ai-write");
                        t.setDaemon(true);
                        return t;
                    });
                    promptExecutor = exec;
                }
            }
        }
        return exec;
    }

    private static void cancelFutureQuietly(Future<?> future) {
        if (future != null && !future.isDone()) {
            try {
                future.cancel(true);
            } catch (Throwable ignored) {
                // Ignore cancellation race.
            }
        }
    }

    private static Object readField(Object target, String fieldName) {
        if (target == null || fieldName == null || fieldName.isEmpty()) {
            return null;
        }
        Class<?> cls = target.getClass();
        while (cls != null && cls != Object.class) {
            try {
                Field f = cls.getDeclaredField(fieldName);
                f.setAccessible(true);
                return f.get(target);
            } catch (NoSuchFieldException ignored) {
                cls = cls.getSuperclass();
            } catch (Throwable ignored) {
                return null;
            }
        }
        return null;
    }

    private static Object invokeNoArg(Object target, String methodName) throws Exception {
        Method m = findMethodByNameAndArity(target.getClass(), methodName, 0);
        if (m == null) {
            return null;
        }
        return m.invoke(target);
    }

    private static Method findSingleArgMethod(Class<?> cls, String name, Class<?> argType) {
        Class<?> cur = cls;
        while (cur != null && cur != Object.class) {
            for (Method m : cur.getDeclaredMethods()) {
                if (m.getName().equals(name)
                        && m.getParameterTypes().length == 1
                        && m.getParameterTypes()[0].isAssignableFrom(argType)) {
                    m.setAccessible(true);
                    return m;
                }
            }
            cur = cur.getSuperclass();
        }
        return null;
    }

    private static Method findMethodByNameAndArity(Class<?> cls, String name, int arity) {
        if (name == null || name.isEmpty()) {
            return null;
        }
        Class<?> cur = cls;
        while (cur != null && cur != Object.class) {
            for (Method m : cur.getDeclaredMethods()) {
                if (m.getName().equals(name) && m.getParameterTypes().length == arity) {
                    m.setAccessible(true);
                    return m;
                }
            }
            cur = cur.getSuperclass();
        }
        return null;
    }

    /**
     * Called from {@code JarvisPromptKeyboard.onActivate} right after the prompt
     * {@code EditTextOnKeyboard} is assigned to {@code JarvisPromptPanelController}.
     */
    public static void onPromptPanelActivated(Object controller, EditText promptEditText) {
        if (controller == null || promptEditText == null) {
            return;
        }
        try {
            Context context = promptEditText.getContext();
            if (context == null) {
                return;
            }
            RamblerFlagRuntime.seedAndRefreshIfNeeded(context);
            if (!RamblerDynamicConfig.FEATURE_WRITING_TOOLS) {
                return;
            }
            if (!RamblerEnhancementsSettings.readWritingToolsSavedPromptsBarEnabled(context)) {
                detachFromHierarchy(promptEditText);
                synchronized (ACTIVE_SESSIONS) {
                    ACTIVE_SESSIONS.remove(controller);
                }
                return;
            }
            attachOrRefresh(controller, promptEditText);
            promptEditText.post(() -> {
                try {
                    if (promptEditText.isAttachedToWindow()) {
                        attachOrRefresh(controller, promptEditText);
                    }
                } catch (Throwable ignored) {
                    // Best-effort deferred refresh after initial layout.
                }
            });
        } catch (Throwable err) {
            RamblerLog.w(TAG, "onPromptPanelActivated failed", err);
        }
    }

    /**
     * Called when {@code JarvisPromptPanelController} transitions UI state
     * ({@code INIT}, {@code WAITING}, {@code SUCCESS}, {@code FAILED}, {@code REPORT}, etc.).
     */
    public static void onPromptPanelStateChanged(Object controller, Enum<?> state) {
        if (controller == null || state == null || !RamblerDynamicConfig.FEATURE_WRITING_TOOLS) {
            return;
        }
        try {
            PanelSession session;
            synchronized (ACTIVE_SESSIONS) {
                session = ACTIVE_SESSIONS.get(controller);
            }
            if (session == null) {
                return;
            }
            HorizontalScrollView bar = session.chipsBarRef == null ? null : session.chipsBarRef.get();
            EditText editText = session.editTextRef.get();
            if (bar == null || editText == null) {
                return;
            }
            String stateName = state.name();
            if ("REPORT".equals(stateName)) {
                bar.setVisibility(View.GONE);
                return;
            }
            if (!RamblerEnhancementsSettings.readWritingToolsSavedPromptsBarEnabled(
                    editText.getContext())) {
                bar.setVisibility(View.GONE);
                return;
            }
            bar.setVisibility(View.VISIBLE);
            boolean waiting = "WAITING".equals(stateName);
            bar.setAlpha(waiting ? 0.45f : 1.0f);
            LinearLayout row = session.chipsRowRef == null ? null : session.chipsRowRef.get();
            if (row != null) {
                setChildrenClickable(row, !waiting);
            }
            if (!waiting) {
                rebuildChips(session);
                updateSaveButtonState(session);
            }
        } catch (Throwable err) {
            RamblerLog.w(TAG, "onPromptPanelStateChanged failed", err);
        }
    }

    /**
     * Called at the top of {@code JarvisPromptPanelController.onClosing()}.
     */
    public static void onPromptPanelClosing(Object controller) {
        if (controller == null) {
            return;
        }
        try {
            PanelSession session;
            synchronized (ACTIVE_SESSIONS) {
                session = ACTIVE_SESSIONS.remove(controller);
            }
            if (session != null) {
                EditText editText = session.editTextRef.get();
                if (editText != null && session.textWatcher != null) {
                    editText.removeTextChangedListener(session.textWatcher);
                }
            }
        } catch (Throwable ignored) {
            // Safe cleanup only.
        }
    }

    private static void attachOrRefresh(Object controller, EditText editText) {
        Context context = editText.getContext();
        if (context == null) {
            return;
        }
        LinearLayout inputRow = findNearestLinearLayout(editText, LinearLayout.HORIZONTAL);
        LinearLayout panelColumn = inputRow != null
                ? findNearestLinearLayout(inputRow, LinearLayout.VERTICAL)
                : findNearestLinearLayout(editText, LinearLayout.VERTICAL);

        PanelSession session;
        synchronized (ACTIVE_SESSIONS) {
            PanelSession existing = ACTIVE_SESSIONS.get(controller);
            if (existing != null && existing.editTextRef.get() == editText) {
                session = existing;
            } else {
                if (existing != null) {
                    EditText oldEdit = existing.editTextRef.get();
                    if (oldEdit != null && existing.textWatcher != null) {
                        oldEdit.removeTextChangedListener(existing.textWatcher);
                    }
                }
                session = new PanelSession(controller, editText);
                ACTIVE_SESSIONS.put(controller, session);
            }
        }

        session.darkSurface = isDarkTheme(editText);

        // 1. Inject 1-tap Save Star button inside the "Describe your edit" horizontal row.
        if (inputRow != null) {
            ensureSaveButton(session, inputRow);
        }

        // 2. Inject Saved Custom Instructions horizontal chip bar directly above the search box.
        if (panelColumn != null) {
            View anchor = inputRow != null
                    ? findDirectChildContaining(panelColumn, inputRow)
                    : findDirectChildContaining(panelColumn, editText);
            ensureChipsBar(session, panelColumn, anchor);
            rebuildChips(session);
        }

        // 3. Watch input text so the Save Star button appears & reflects saved state live.
        if (session.textWatcher == null) {
            TextWatcher watcher = new TextWatcher() {
                @Override
                public void beforeTextChanged(CharSequence s, int start, int count, int after) {
                }

                @Override
                public void onTextChanged(CharSequence s, int start, int before, int count) {
                }

                @Override
                public void afterTextChanged(Editable s) {
                    updateSaveButtonState(session);
                }
            };
            session.textWatcher = watcher;
            editText.addTextChangedListener(watcher);
        }
        updateSaveButtonState(session);
    }

    private static void ensureSaveButton(PanelSession session, LinearLayout inputRow) {
        Context context = inputRow.getContext();
        View existing = inputRow.findViewWithTag(TAG_SAVE_BUTTON);
        if (existing instanceof FrameLayout) {
            FrameLayout btn = (FrameLayout) existing;
            session.saveButtonRef = new WeakReference<FrameLayout>(btn);
            if (btn.getChildCount() > 0 && btn.getChildAt(0) instanceof StarIconView) {
                session.saveIconRef = new WeakReference<StarIconView>(
                        (StarIconView) btn.getChildAt(0));
            }
            captureSendButton(session, inputRow, btn);
            btn.setOnClickListener(v -> onSaveButtonClicked(session));
            return;
        }

        FrameLayout saveBtn = new FrameLayout(context);
        saveBtn.setTag(TAG_SAVE_BUTTON);
        saveBtn.setClickable(true);
        saveBtn.setFocusable(true);
        saveBtn.setContentDescription(
                RamblerText.get(context, R.string.rambler_wt_runtime_save_prompt_desc));
        int size = dp(context, 36);
        int rippleColor = session.darkSurface
                ? Color.argb(48, 255, 255, 255)
                : Color.argb(36, 0, 0, 0);
        saveBtn.setBackground(ovalRipple(rippleColor));

        StarIconView star = new StarIconView(context);
        saveBtn.addView(star, new FrameLayout.LayoutParams(
                dp(context, 20), dp(context, 20), Gravity.CENTER));
        saveBtn.setOnClickListener(v -> onSaveButtonClicked(session));

        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(size, size);
        lp.gravity = Gravity.CENTER_VERTICAL;
        lp.leftMargin = dp(context, 2);
        lp.rightMargin = dp(context, 2);

        // Insert right before the rightmost child (Send MaterialButton) when present.
        int insertIndex = inputRow.getChildCount() > 0 ? inputRow.getChildCount() - 1 : 0;
        inputRow.addView(saveBtn, insertIndex, lp);

        session.saveButtonRef = new WeakReference<FrameLayout>(saveBtn);
        session.saveIconRef = new WeakReference<StarIconView>(star);
        captureSendButton(session, inputRow, saveBtn);
    }

    private static void captureSendButton(
            PanelSession session, LinearLayout inputRow, View saveBtn) {
        for (int i = inputRow.getChildCount() - 1; i >= 0; i--) {
            View child = inputRow.getChildAt(i);
            if (child != saveBtn && child.isClickable()) {
                session.sendButtonRef = new WeakReference<View>(child);
                return;
            }
        }
    }

    private static void ensureChipsBar(
            PanelSession session, LinearLayout panelColumn, View anchorChild) {
        Context context = panelColumn.getContext();
        View existing = panelColumn.findViewWithTag(TAG_CHIPS_BAR);
        if (existing instanceof HorizontalScrollView) {
            HorizontalScrollView bar = (HorizontalScrollView) existing;
            session.chipsBarRef = new WeakReference<HorizontalScrollView>(bar);
            if (bar.getChildCount() > 0 && bar.getChildAt(0) instanceof LinearLayout) {
                session.chipsRowRef = new WeakReference<LinearLayout>(
                        (LinearLayout) bar.getChildAt(0));
            }
            bar.setVisibility(View.VISIBLE);
            return;
        }

        HorizontalScrollView bar = new HorizontalScrollView(context);
        bar.setTag(TAG_CHIPS_BAR);
        bar.setHorizontalScrollBarEnabled(false);
        bar.setOverScrollMode(View.OVER_SCROLL_NEVER);
        bar.setClipToPadding(false);
        bar.setPadding(dp(context, 10), dp(context, 4), dp(context, 10), dp(context, 2));

        LinearLayout row = new LinearLayout(context);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        bar.addView(row, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));

        LinearLayout.LayoutParams barLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        LinearLayout headerContainer = findMeasuredHeaderContainer(panelColumn, anchorChild);
        if (headerContainer != null) {
            // Placing the strip inside Gboard's WRAP_CONTENT header container (this.l) ensures
            // JarvisPromptKeyboard's OnGlobalLayoutListener (hzk) automatically includes the
            // strip's exact height when sizing JarvisPromptExtensionView, preventing the
            // "What do you want to write?" input box from clipping behind the toolbar when empty.
            headerContainer.addView(bar, barLp);
            headerContainer.requestLayout();
        } else {
            int anchorIndex = anchorChild != null ? panelColumn.indexOfChild(anchorChild) : -1;
            if (anchorIndex >= 0) {
                panelColumn.addView(bar, anchorIndex, barLp);
            } else {
                panelColumn.addView(bar, barLp);
            }
        }

        session.chipsBarRef = new WeakReference<HorizontalScrollView>(bar);
        session.chipsRowRef = new WeakReference<LinearLayout>(row);
    }

    private static LinearLayout findMeasuredHeaderContainer(
            LinearLayout panelColumn, View anchorChild) {
        if (panelColumn == null || panelColumn.getChildCount() < 2) {
            return null;
        }
        View firstChild = panelColumn.getChildAt(0);
        if (!(firstChild instanceof LinearLayout) || firstChild == anchorChild) {
            return null;
        }
        LinearLayout candidate = (LinearLayout) firstChild;
        if (candidate.getOrientation() != LinearLayout.VERTICAL) {
            return null;
        }
        ViewGroup.LayoutParams lp = candidate.getLayoutParams();
        if (lp != null && lp.height != ViewGroup.LayoutParams.WRAP_CONTENT) {
            return null;
        }
        return candidate;
    }

    private static void rebuildChips(PanelSession session) {
        LinearLayout row = session.chipsRowRef == null ? null : session.chipsRowRef.get();
        EditText editText = session.editTextRef.get();
        if (row == null || editText == null) {
            return;
        }
        Context context = row.getContext();
        List<RamblerWritingToolsPrompts.SavedPrompt> prompts =
                RamblerWritingToolsPrompts.readPrompts(context);
        row.removeAllViews();

        ChipTheme theme = resolveChipTheme(context, session.darkSurface);

        for (RamblerWritingToolsPrompts.SavedPrompt prompt : prompts) {
            TextView chip = buildChipView(
                    context,
                    "\u2605 " + prompt.displayLabel(),
                    theme,
                    false);
            chip.setOnClickListener(v -> {
                v.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
                submitSavedPrompt(session, prompt.instruction);
            });
            chip.setOnLongClickListener(v -> {
                v.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS);
                EditText et = session.editTextRef.get();
                if (et != null) {
                    et.setText(prompt.instruction);
                    et.setSelection(prompt.instruction.length());
                    et.requestFocus();
                }
                RamblerKeyboardMessage.show(
                        context, RamblerText.get(context, R.string.rambler_wt_runtime_loaded_editor));
                return true;
            });
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT);
            lp.rightMargin = dp(context, 6);
            row.addView(chip, lp);
        }

        String manageLabel = RamblerText.get(
                context,
                prompts.isEmpty()
                        ? R.string.rambler_wt_runtime_saved_prompts_chip
                        : R.string.rambler_wt_runtime_manage_chip);
        TextView manageChip = buildChipView(context, manageLabel, theme, true);
        manageChip.setOnClickListener(v -> {
            v.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
            openWritingToolsManager(context);
        });
        row.addView(manageChip, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));
    }

    private static void onSaveButtonClicked(PanelSession session) {
        EditText editText = session.editTextRef.get();
        if (editText == null) {
            return;
        }
        Context context = editText.getContext();
        CharSequence raw = editText.getText();
        String instruction = raw == null ? "" : raw.toString().trim();
        if (instruction.isEmpty()) {
            openWritingToolsManager(context);
            return;
        }
        editText.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
        boolean nowSaved = RamblerWritingToolsPrompts.toggleSaveInstruction(context, instruction);
        updateSaveButtonState(session);
        rebuildChips(session);
        RamblerKeyboardMessage.show(
                context,
                RamblerText.get(
                        context,
                        nowSaved
                                ? R.string.rambler_wt_runtime_saved_toast
                                : R.string.rambler_wt_runtime_removed_toast));
    }

    private static void updateSaveButtonState(PanelSession session) {
        FrameLayout btn = session.saveButtonRef == null ? null : session.saveButtonRef.get();
        StarIconView star = session.saveIconRef == null ? null : session.saveIconRef.get();
        EditText editText = session.editTextRef.get();
        if (btn == null || star == null || editText == null) {
            return;
        }
        CharSequence raw = editText.getText();
        String trimmed = raw == null ? "" : raw.toString().trim();
        if (trimmed.isEmpty()) {
            btn.setVisibility(View.GONE);
            return;
        }
        btn.setVisibility(View.VISIBLE);
        boolean saved = RamblerWritingToolsPrompts.isInstructionSaved(
                editText.getContext(), trimmed);
        ChipTheme theme = resolveChipTheme(editText.getContext(), session.darkSurface);
        star.setStarState(saved, saved ? theme.accentColor : theme.mutedIconColor);
        btn.setContentDescription(RamblerText.get(
                editText.getContext(),
                saved
                        ? R.string.rambler_wt_runtime_unsave_prompt_desc
                        : R.string.rambler_wt_runtime_save_quick_desc));
    }

    private static void submitSavedPrompt(PanelSession session, String instruction) {
        if (instruction == null || instruction.trim().isEmpty()) {
            return;
        }
        Object controller = session.controllerRef.get();
        if (controller != null && invokeControllerSubmit(controller, instruction)) {
            return;
        }
        // Fallback: populate input box and trigger the Send button.
        EditText editText = session.editTextRef.get();
        View sendBtn = session.sendButtonRef == null ? null : session.sendButtonRef.get();
        if (editText != null) {
            editText.setText(instruction);
            editText.setSelection(instruction.length());
            if (sendBtn != null && sendBtn.isClickable()) {
                sendBtn.performClick();
            }
        }
    }

    private static boolean invokeControllerSubmit(Object controller, String instruction) {
        try {
            Class<?> cls = controller.getClass();
            Method method = cachedSubmitMethod;
            if (method == null || cachedSubmitClass != cls) {
                String name = RamblerDynamicConfig.WRITING_TOOLS_SUBMIT_PROMPT_METHOD;
                if (name == null || name.trim().isEmpty()) {
                    return false;
                }
                method = cls.getDeclaredMethod(name, String.class);
                method.setAccessible(true);
                cachedSubmitMethod = method;
                cachedSubmitClass = cls;
            }
            method.invoke(controller, instruction);
            return true;
        } catch (Throwable err) {
            RamblerLog.w(TAG, "Direct AI Write prompt submit failed, falling back to Send button", err);
            return false;
        }
    }

    private static void openWritingToolsManager(Context context) {
        try {
            Intent source = new Intent(RamblerPreferenceLauncher.ACTION_OPEN_SETTINGS);
            source.putExtra(
                    RamblerEnhancementsActivity.EXTRA_SECTION,
                    RamblerEnhancementsActivity.SECTION_WRITING_TOOLS);
            Intent explicit = RamblerPreferenceLauncher.buildExplicitIntent(context, source);
            context.startActivity(explicit);
        } catch (Throwable err) {
            RamblerLog.w(TAG, "Failed to open AI Write prompt manager", err);
        }
    }

    private static void detachFromHierarchy(EditText editText) {
        LinearLayout inputRow = findNearestLinearLayout(editText, LinearLayout.HORIZONTAL);
        if (inputRow != null) {
            View btn = inputRow.findViewWithTag(TAG_SAVE_BUTTON);
            if (btn != null) {
                inputRow.removeView(btn);
            }
        }
        LinearLayout panelColumn = inputRow != null
                ? findNearestLinearLayout(inputRow, LinearLayout.VERTICAL)
                : findNearestLinearLayout(editText, LinearLayout.VERTICAL);
        if (panelColumn != null) {
            View bar = panelColumn.findViewWithTag(TAG_CHIPS_BAR);
            if (bar != null && bar.getParent() instanceof ViewGroup) {
                ((ViewGroup) bar.getParent()).removeView(bar);
            }
        }
    }

    private static LinearLayout findNearestLinearLayout(View start, int orientation) {
        ViewParent parent = start.getParent();
        int depth = 0;
        while (parent instanceof View && depth < 8) {
            if (parent instanceof LinearLayout) {
                LinearLayout ll = (LinearLayout) parent;
                if (ll.getOrientation() == orientation) {
                    return ll;
                }
            }
            parent = parent.getParent();
            depth++;
        }
        return null;
    }

    private static View findDirectChildContaining(ViewGroup parent, View descendant) {
        View current = descendant;
        while (current != null) {
            ViewParent p = current.getParent();
            if (p == parent) {
                return current;
            }
            current = p instanceof View ? (View) p : null;
        }
        return null;
    }

    private static void setChildrenClickable(ViewGroup group, boolean clickable) {
        for (int i = 0; i < group.getChildCount(); i++) {
            View child = group.getChildAt(i);
            child.setEnabled(clickable);
            child.setClickable(clickable);
        }
    }

    private static boolean isDarkTheme(EditText editText) {
        try {
            int textColor = editText.getCurrentTextColor();
            double lum = (0.299 * Color.red(textColor)
                    + 0.587 * Color.green(textColor)
                    + 0.114 * Color.blue(textColor)) / 255.0;
            return lum > 0.52;
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static final class ChipTheme {
        final int fillColor;
        final int manageFillColor;
        final int strokeColor;
        final int textColor;
        final int accentColor;
        final int mutedIconColor;
        final int rippleColor;

        ChipTheme(
                int fillColor,
                int manageFillColor,
                int strokeColor,
                int textColor,
                int accentColor,
                int mutedIconColor,
                int rippleColor) {
            this.fillColor = fillColor;
            this.manageFillColor = manageFillColor;
            this.strokeColor = strokeColor;
            this.textColor = textColor;
            this.accentColor = accentColor;
            this.mutedIconColor = mutedIconColor;
            this.rippleColor = rippleColor;
        }
    }

    private static ChipTheme resolveChipTheme(Context context, boolean dark) {
        int accent = dark ? Color.parseColor("#8AB4F8") : Color.parseColor("#1A73E8");
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            try {
                accent = context.getColor(dark
                        ? android.R.color.system_accent1_200
                        : android.R.color.system_accent1_600);
            } catch (Throwable ignored) {
                // Keep default accent.
            }
        }
        if (dark) {
            return new ChipTheme(
                    Color.argb(228, 46, 49, 56),
                    Color.argb(180, 36, 39, 46),
                    Color.argb(150, 95, 102, 114),
                    Color.parseColor("#E8EAED"),
                    accent,
                    Color.parseColor("#BDC1C6"),
                    Color.argb(56, 255, 255, 255));
        }
        return new ChipTheme(
                Color.parseColor("#F1F3F4"),
                Color.parseColor("#E8EAED"),
                Color.parseColor("#DADCE0"),
                Color.parseColor("#202124"),
                accent,
                Color.parseColor("#5F6368"),
                Color.argb(40, 0, 0, 0));
    }

    private static TextView buildChipView(
            Context context, String label, ChipTheme theme, boolean isManage) {
        TextView chip = new TextView(context);
        chip.setText(label);
        chip.setSingleLine(true);
        chip.setEllipsize(TextUtils.TruncateAt.END);
        chip.setMaxWidth(dp(context, 176));
        chip.setGravity(Gravity.CENTER);
        chip.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        chip.setTypeface(isManage ? Typeface.DEFAULT : Typeface.DEFAULT_BOLD);
        chip.setTextColor(isManage ? theme.accentColor : theme.textColor);
        chip.setPadding(dp(context, 12), dp(context, 6), dp(context, 12), dp(context, 6));
        chip.setMinimumHeight(dp(context, 32));
        chip.setClickable(true);
        chip.setFocusable(true);

        GradientDrawable shape = new GradientDrawable();
        shape.setShape(GradientDrawable.RECTANGLE);
        shape.setCornerRadius(dp(context, 16));
        shape.setColor(isManage ? theme.manageFillColor : theme.fillColor);
        shape.setStroke(Math.max(1, dp(context, 1)), theme.strokeColor);

        GradientDrawable mask = new GradientDrawable();
        mask.setShape(GradientDrawable.RECTANGLE);
        mask.setCornerRadius(dp(context, 16));
        mask.setColor(Color.WHITE);

        chip.setBackground(new RippleDrawable(
                ColorStateList.valueOf(theme.rippleColor), shape, mask));
        return chip;
    }

    private static RippleDrawable ovalRipple(int rippleColor) {
        GradientDrawable mask = new GradientDrawable();
        mask.setShape(GradientDrawable.OVAL);
        mask.setColor(Color.WHITE);
        return new RippleDrawable(ColorStateList.valueOf(rippleColor), null, mask);
    }

    private static int dp(Context context, int value) {
        return Math.round(value * context.getResources().getDisplayMetrics().density);
    }

    /**
     * Crisp procedural 5-point star icon (outlined when unsaved, filled when saved).
     */
    private static final class StarIconView extends View {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Path path = new Path();
        private boolean filled;
        private int color = Color.GRAY;

        StarIconView(Context context) {
            super(context);
            paint.setStrokeJoin(Paint.Join.ROUND);
            paint.setStrokeCap(Paint.Cap.ROUND);
        }

        void setStarState(boolean filled, int color) {
            this.filled = filled;
            this.color = color;
            invalidate();
        }

        @Override
        protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            float w = getWidth();
            float h = getHeight();
            if (w <= 0 || h <= 0) {
                return;
            }
            float cx = w * 0.5f;
            float cy = h * 0.52f;
            float outerR = Math.min(w, h) * 0.44f;
            float innerR = outerR * 0.44f;

            path.reset();
            for (int i = 0; i < 10; i++) {
                double angle = -Math.PI / 2.0 + i * (Math.PI / 5.0);
                float r = (i % 2 == 0) ? outerR : innerR;
                float x = (float) (cx + Math.cos(angle) * r);
                float y = (float) (cy + Math.sin(angle) * r);
                if (i == 0) {
                    path.moveTo(x, y);
                } else {
                    path.lineTo(x, y);
                }
            }
            path.close();

            paint.setColor(color);
            if (filled) {
                paint.setStyle(Paint.Style.FILL);
            } else {
                paint.setStyle(Paint.Style.STROKE);
                paint.setStrokeWidth(Math.max(1.8f, Math.min(w, h) * 0.095f));
            }
            canvas.drawPath(path, paint);
        }
    }
}
