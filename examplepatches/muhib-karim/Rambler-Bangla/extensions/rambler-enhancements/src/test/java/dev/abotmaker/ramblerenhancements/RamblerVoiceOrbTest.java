package dev.abotmaker.ramblerenhancements;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import android.app.Application;
import android.app.Dialog;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Rect;
import android.graphics.drawable.Icon;
import android.inputmethodservice.InputMethodService;
import android.provider.Settings;
import android.text.InputType;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.inputmethod.BaseInputConnection;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputConnection;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import com.akshaykadam.pixelboard.extension.rambler.GboardRamblerBanglaNormalizer;
import com.akshaykadam.pixelboard.extension.rambler.GboardRamblerScriptFix;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.ConscryptMode;
import org.robolectric.shadows.ShadowLooper;

import java.text.Normalizer;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 33, manifest = Config.NONE)
@ConscryptMode(ConscryptMode.Mode.OFF)
public final class RamblerVoiceOrbTest {

    // ---- Saved RamblerDynamicConfig defaults ----
    private boolean prevFeatureVoiceOrb;
    private boolean prevFeatureProductivity;
    private boolean prevFeatureHiddenFlags;
    private boolean prevFeatureRamblerExtras;
    private String prevImeMgrClass;
    private String prevImeMgrGetInst;
    private String prevImeMgrGetCur;
    private String prevImeMgrSwitch;
    private String prevEnabledEntriesClass;
    private String prevEnabledEntriesMethod;
    private String prevSwitchSrcClass;
    private String prevSwitchSrcField;
    private String prevNativeToolbarClass;
    private String prevNativeToolbarOpen;
    private String prevNativeToolbarClose;
    private String prevApController;
    private String prevApOrderField;
    private String prevApRegister;
    private String prevApOrderHelper;
    private String prevApCatalogField;
    private String prevApImmutableSet;
    private String prevApImmutableSetCopy;
    private String prevApDescriptor;
    private String prevApDescriptorBuilder;
    private String prevApBuilderBase;
    private String prevApBuilderConcrete;
    private String prevApBuilderToken;
    private String prevApBuilderRunnable;
    private String prevApBuilderBuild;
    private String prevApBuilderIcon;
    private String prevApBuilderLabel;
    private String prevAgenticClass;

    @Before
    public void setUp() {
        prevFeatureVoiceOrb = RamblerDynamicConfig.FEATURE_VOICE_ORB;
        prevFeatureProductivity = RamblerDynamicConfig.FEATURE_PRODUCTIVITY_TOOLS;
        prevFeatureHiddenFlags = RamblerDynamicConfig.FEATURE_HIDDEN_FLAGS;
        prevFeatureRamblerExtras = RamblerDynamicConfig.FEATURE_RAMBLER_EXTRAS;
        prevImeMgrClass = RamblerDynamicConfig.VOICE_ORB_IME_MANAGER_CLASS;
        prevImeMgrGetInst = RamblerDynamicConfig.VOICE_ORB_IME_MANAGER_GET_INSTANCE_METHOD;
        prevImeMgrGetCur = RamblerDynamicConfig.VOICE_ORB_IME_MANAGER_GET_CURRENT_METHOD;
        prevImeMgrSwitch = RamblerDynamicConfig.VOICE_ORB_IME_MANAGER_SWITCH_METHOD;
        prevEnabledEntriesClass = RamblerDynamicConfig.VOICE_ORB_ENABLED_ENTRIES_CLASS;
        prevEnabledEntriesMethod = RamblerDynamicConfig.VOICE_ORB_ENABLED_ENTRIES_METHOD;
        prevSwitchSrcClass = RamblerDynamicConfig.VOICE_ORB_SWITCH_SOURCE_CLASS;
        prevSwitchSrcField = RamblerDynamicConfig.VOICE_ORB_SWITCH_SOURCE_FIELD;
        prevNativeToolbarClass = RamblerDynamicConfig.VOICE_ORB_NATIVE_TOOLBAR_CLASS;
        prevNativeToolbarOpen = RamblerDynamicConfig.VOICE_ORB_NATIVE_TOOLBAR_OPEN_METHOD;
        prevNativeToolbarClose = RamblerDynamicConfig.VOICE_ORB_NATIVE_TOOLBAR_CLOSE_METHOD;
        prevApController = RamblerDynamicConfig.AP_CONTROLLER_CLASS;
        prevApOrderField = RamblerDynamicConfig.AP_CONTROLLER_ORDER_HELPER_FIELD;
        prevApRegister = RamblerDynamicConfig.AP_CONTROLLER_REGISTER_METHOD;
        prevApOrderHelper = RamblerDynamicConfig.AP_ORDER_HELPER_CLASS;
        prevApCatalogField = RamblerDynamicConfig.AP_ORDER_HELPER_CATALOG_FIELD;
        prevApImmutableSet = RamblerDynamicConfig.AP_IMMUTABLE_SET_CLASS;
        prevApImmutableSetCopy = RamblerDynamicConfig.AP_IMMUTABLE_SET_COPY_METHOD;
        prevApDescriptor = RamblerDynamicConfig.AP_DESCRIPTOR_CLASS;
        prevApDescriptorBuilder = RamblerDynamicConfig.AP_DESCRIPTOR_BUILDER_FACTORY_METHOD;
        prevApBuilderBase = RamblerDynamicConfig.AP_BUILDER_BASE_CLASS;
        prevApBuilderConcrete = RamblerDynamicConfig.AP_BUILDER_CONCRETE_CLASS;
        prevApBuilderToken = RamblerDynamicConfig.AP_BUILDER_TOKEN_METHOD;
        prevApBuilderRunnable = RamblerDynamicConfig.AP_BUILDER_RUNNABLE_METHOD;
        prevApBuilderBuild = RamblerDynamicConfig.AP_BUILDER_BUILD_METHOD;
        prevApBuilderIcon = RamblerDynamicConfig.AP_BUILDER_ICON_FIELD;
        prevApBuilderLabel = RamblerDynamicConfig.AP_BUILDER_LABEL_FIELD;
        prevAgenticClass = RamblerDynamicConfig.SPACEBAR_LP_AGENTIC_CLASS;

        Application app = RuntimeEnvironment.getApplication();
        RamblerEnhancementsSettings.preferencesOrNull(app).edit().clear().commit();
        Settings.Global.putFloat(
                app.getContentResolver(), Settings.Global.ANIMATOR_DURATION_SCALE, 1.0f);
    }

    @After
    public void tearDown() {
        RamblerVoiceOrbRuntime.resetForTesting();
        RamblerVoiceOrbLanguageBridge.setBackendForTesting(null);
        RamblerSpacebarTrigger.resetForTesting();
        RamblerToolbarAccessPoint.clearCacheForTesting();
        RamblerFlagRuntime.clearForTesting();
        RamblerLegacyWaveformRuntime.clearForTesting();
        RamblerWaveformRuntime.clearForTesting();
        GboardRamblerScriptFix.jvmLayoutKind = 0;
        GboardRamblerScriptFix.setActiveGboardKeyboard(null, null);

        RamblerDynamicConfig.FEATURE_VOICE_ORB = prevFeatureVoiceOrb;
        RamblerDynamicConfig.FEATURE_PRODUCTIVITY_TOOLS = prevFeatureProductivity;
        RamblerDynamicConfig.FEATURE_HIDDEN_FLAGS = prevFeatureHiddenFlags;
        RamblerDynamicConfig.FEATURE_RAMBLER_EXTRAS = prevFeatureRamblerExtras;
        RamblerDynamicConfig.VOICE_ORB_IME_MANAGER_CLASS = prevImeMgrClass;
        RamblerDynamicConfig.VOICE_ORB_IME_MANAGER_GET_INSTANCE_METHOD = prevImeMgrGetInst;
        RamblerDynamicConfig.VOICE_ORB_IME_MANAGER_GET_CURRENT_METHOD = prevImeMgrGetCur;
        RamblerDynamicConfig.VOICE_ORB_IME_MANAGER_SWITCH_METHOD = prevImeMgrSwitch;
        RamblerDynamicConfig.VOICE_ORB_ENABLED_ENTRIES_CLASS = prevEnabledEntriesClass;
        RamblerDynamicConfig.VOICE_ORB_ENABLED_ENTRIES_METHOD = prevEnabledEntriesMethod;
        RamblerDynamicConfig.VOICE_ORB_SWITCH_SOURCE_CLASS = prevSwitchSrcClass;
        RamblerDynamicConfig.VOICE_ORB_SWITCH_SOURCE_FIELD = prevSwitchSrcField;
        RamblerDynamicConfig.VOICE_ORB_NATIVE_TOOLBAR_CLASS = prevNativeToolbarClass;
        RamblerDynamicConfig.VOICE_ORB_NATIVE_TOOLBAR_OPEN_METHOD = prevNativeToolbarOpen;
        RamblerDynamicConfig.VOICE_ORB_NATIVE_TOOLBAR_CLOSE_METHOD = prevNativeToolbarClose;
        RamblerDynamicConfig.AP_CONTROLLER_CLASS = prevApController;
        RamblerDynamicConfig.AP_CONTROLLER_ORDER_HELPER_FIELD = prevApOrderField;
        RamblerDynamicConfig.AP_CONTROLLER_REGISTER_METHOD = prevApRegister;
        RamblerDynamicConfig.AP_ORDER_HELPER_CLASS = prevApOrderHelper;
        RamblerDynamicConfig.AP_ORDER_HELPER_CATALOG_FIELD = prevApCatalogField;
        RamblerDynamicConfig.AP_IMMUTABLE_SET_CLASS = prevApImmutableSet;
        RamblerDynamicConfig.AP_IMMUTABLE_SET_COPY_METHOD = prevApImmutableSetCopy;
        RamblerDynamicConfig.AP_DESCRIPTOR_CLASS = prevApDescriptor;
        RamblerDynamicConfig.AP_DESCRIPTOR_BUILDER_FACTORY_METHOD = prevApDescriptorBuilder;
        RamblerDynamicConfig.AP_BUILDER_BASE_CLASS = prevApBuilderBase;
        RamblerDynamicConfig.AP_BUILDER_CONCRETE_CLASS = prevApBuilderConcrete;
        RamblerDynamicConfig.AP_BUILDER_TOKEN_METHOD = prevApBuilderToken;
        RamblerDynamicConfig.AP_BUILDER_RUNNABLE_METHOD = prevApBuilderRunnable;
        RamblerDynamicConfig.AP_BUILDER_BUILD_METHOD = prevApBuilderBuild;
        RamblerDynamicConfig.AP_BUILDER_ICON_FIELD = prevApBuilderIcon;
        RamblerDynamicConfig.AP_BUILDER_LABEL_FIELD = prevApBuilderLabel;
        RamblerDynamicConfig.SPACEBAR_LP_AGENTIC_CLASS = prevAgenticClass;
    }

    @Test
    public void languageBridgeBadgesReflectionSwitchAndMissingClassSafety() {
        Application app = RuntimeEnvironment.getApplication();

        // Smart 3-mode badge mapping
        assertEquals("বাংলা", RamblerVoiceOrbLanguageBridge.computeBadge(
                "bn-BD", "ime_bengali_bangladesh", "বাংলা"));
        assertEquals("abc→বাং", RamblerVoiceOrbLanguageBridge.computeBadge(
                "bn-XU", "ime_bengali_india_transliteration", "abc → বাংলা"));
        assertEquals("abc→বাং", RamblerVoiceOrbLanguageBridge.computeBadge(
                "bn-XA", "ime_bengali_latin", "Bangla Latin"));
        assertEquals("EN", RamblerVoiceOrbLanguageBridge.computeBadge(
                "en-US", "qwerty", "English (US)"));
        assertEquals("HI", RamblerVoiceOrbLanguageBridge.computeBadge(
                "hi-IN", "hindi", "Hindi"));
        assertTrue(RamblerVoiceOrbLanguageBridge.computeBadge("", "", "VeryLongLanguageName").length() <= 7);

        // Absent Gboard classes fail safely with zero exceptions
        RamblerDynamicConfig.VOICE_ORB_IME_MANAGER_CLASS = "non.existent.ImeManager";
        RamblerDynamicConfig.VOICE_ORB_ENABLED_ENTRIES_CLASS = "non.existent.EnabledEntries";
        RamblerDynamicConfig.VOICE_ORB_NATIVE_TOOLBAR_CLASS = "non.existent.NativeToolbar";
        assertTrue(RamblerVoiceOrbLanguageBridge.getEnabledLanguages(app).isEmpty());
        assertNull(RamblerVoiceOrbLanguageBridge.getActiveLanguage(app));
        assertFalse(RamblerVoiceOrbLanguageBridge.openNativeVoiceToolbar(app));
        assertFalse(RamblerVoiceOrbLanguageBridge.exitNativeVoiceToolbar(app));

        // Reflective Gboard backend round-trip
        FakeImeEntry bnPure = new FakeImeEntry(
                Locale.forLanguageTag("bn-BD"), "ime_bengali_bangladesh", "bengali", "বাংলা (বাংলাদেশ)");
        FakeImeEntry bnMixed = new FakeImeEntry(
                Locale.forLanguageTag("bn-XU"), "ime_bengali_india_transliteration", "qwerty", "abc → বাংলা");
        FakeImeEntry enUs = new FakeImeEntry(
                Locale.forLanguageTag("en-US"), "ime_english_us", "qwerty", "English (US)");

        FakeEnabledEntries.entries = Arrays.asList(bnPure, bnMixed, enUs);
        FakeImeManager.reset(bnPure);
        FakeNativeToolbar.reset();

        RamblerDynamicConfig.VOICE_ORB_IME_MANAGER_CLASS = FakeImeManager.class.getName();
        RamblerDynamicConfig.VOICE_ORB_IME_MANAGER_GET_INSTANCE_METHOD = "F";
        RamblerDynamicConfig.VOICE_ORB_IME_MANAGER_GET_CURRENT_METHOD = "C";
        RamblerDynamicConfig.VOICE_ORB_IME_MANAGER_SWITCH_METHOD = "l";
        RamblerDynamicConfig.VOICE_ORB_ENABLED_ENTRIES_CLASS = FakeEnabledEntries.class.getName();
        RamblerDynamicConfig.VOICE_ORB_ENABLED_ENTRIES_METHOD = "a";
        RamblerDynamicConfig.VOICE_ORB_SWITCH_SOURCE_CLASS = FakeSwitchSource.class.getName();
        RamblerDynamicConfig.VOICE_ORB_SWITCH_SOURCE_FIELD = "c";
        RamblerDynamicConfig.VOICE_ORB_NATIVE_TOOLBAR_CLASS = FakeNativeToolbar.class.getName();
        RamblerDynamicConfig.VOICE_ORB_NATIVE_TOOLBAR_OPEN_METHOD = "p";
        RamblerDynamicConfig.VOICE_ORB_NATIVE_TOOLBAR_CLOSE_METHOD = "k";

        List<RamblerVoiceOrbLanguageBridge.LanguageOption> langs =
                RamblerVoiceOrbLanguageBridge.getEnabledLanguages(app);
        assertEquals(3, langs.size());
        assertEquals("বাংলা", langs.get(0).badge);
        assertTrue(langs.get(0).active);
        assertEquals("abc→বাং", langs.get(1).badge);
        assertFalse(langs.get(1).active);
        assertEquals("EN", langs.get(2).badge);

        assertTrue(RamblerVoiceOrbLanguageBridge.switchTo(app, langs.get(1)));
        assertEquals(bnMixed, FakeImeManager.instance.currentEntry);
        assertEquals(FakeSwitchSource.c, FakeImeManager.instance.lastSwitchSource);
        assertEquals(2, GboardRamblerScriptFix.classifyActiveKeyboard(
                langs.get(1).languageTag, langs.get(1).layoutId));

        assertTrue(RamblerVoiceOrbLanguageBridge.openNativeVoiceToolbar(app));
        assertTrue(RamblerVoiceOrbLanguageBridge.exitNativeVoiceToolbar(app));
        assertEquals(1, FakeNativeToolbar.openCalls);
        assertEquals(1, FakeNativeToolbar.closeCalls);
    }

    @Test
    public void voiceOrbGestureTransitionsTapHoldSwipeSelectAndCancel() {
        Application app = RuntimeEnvironment.getApplication();
        RamblerVoiceOrbView orb = new RamblerVoiceOrbView(app);
        List<RamblerVoiceOrbLanguageBridge.LanguageOption> opts = Arrays.asList(
                new RamblerVoiceOrbLanguageBridge.LanguageOption(
                        "e0", "বাংলা", "বাংলা (বাংলাদেশ)", "bn-BD", "ime_bengali_bangladesh", true),
                new RamblerVoiceOrbLanguageBridge.LanguageOption(
                        "e1", "abc→বাং", "abc → বাংলা", "bn-XU", "ime_bengali_india_transliteration", false),
                new RamblerVoiceOrbLanguageBridge.LanguageOption(
                        "e2", "EN", "English (US)", "en-US", "qwerty", false));
        orb.setLanguageOptionsForTesting(opts);
        orb.layout(0, 0, 720, 328);

        AtomicInteger toggleCount = new AtomicInteger(0);
        AtomicInteger pickerShowCount = new AtomicInteger(0);
        AtomicInteger pickerHideCount = new AtomicInteger(0);
        AtomicReference<RamblerVoiceOrbLanguageBridge.LanguageOption> selected =
                new AtomicReference<RamblerVoiceOrbLanguageBridge.LanguageOption>(null);

        orb.setListener(new RamblerVoiceOrbView.Listener() {
            @Override
            public void onToggleDictation() {
                toggleCount.incrementAndGet();
            }

            @Override
            public void onSelectLanguage(RamblerVoiceOrbLanguageBridge.LanguageOption option) {
                selected.set(option);
            }

            @Override
            public void onLanguagePickerVisibilityChanged(boolean visible) {
                if (visible) {
                    pickerShowCount.incrementAndGet();
                } else {
                    pickerHideCount.incrementAndGet();
                }
            }
        });

        float cx = orb.getOrbCenterXForTesting();
        float cy = orb.getOrbCenterYForTesting();

        // 1. Tap -> toggles dictation without opening picker
        dispatchTouch(orb, 0L, 0L, MotionEvent.ACTION_DOWN, cx, cy);
        dispatchTouch(orb, 0L, 60L, MotionEvent.ACTION_UP, cx, cy);
        assertEquals(1, toggleCount.get());
        assertFalse(orb.isPickerOpenForTesting());
        assertEquals(0, pickerShowCount.get());

        // 2. Stray swipe before 220ms -> cancels long-press AND does not toggle dictation
        dispatchTouch(orb, 100L, 100L, MotionEvent.ACTION_DOWN, cx, cy);
        dispatchTouch(orb, 100L, 150L, MotionEvent.ACTION_MOVE, cx + 140f, cy);
        ShadowLooper.idleMainLooper(250, TimeUnit.MILLISECONDS);
        dispatchTouch(orb, 100L, 360L, MotionEvent.ACTION_UP, cx + 140f, cy);
        assertEquals(1, toggleCount.get());
        assertFalse(orb.isPickerOpenForTesting());

        // 3. Hold >= 220ms -> opens picker pre-highlighting active pill -> swipe to EN -> release selects EN
        dispatchTouch(orb, 500L, 500L, MotionEvent.ACTION_DOWN, cx, cy);
        ShadowLooper.idleMainLooper(240, TimeUnit.MILLISECONDS);
        assertTrue(orb.isPickerOpenForTesting());
        assertEquals(0, orb.getHoveredIndexForTesting());
        assertEquals(1, pickerShowCount.get());

        float enX = orb.getPillCenterXForTesting(2);
        float pillY = orb.getPillCenterYForTesting();
        dispatchTouch(orb, 500L, 780L, MotionEvent.ACTION_MOVE, enX, pillY);
        assertEquals(2, orb.getHoveredIndexForTesting());

        dispatchTouch(orb, 500L, 820L, MotionEvent.ACTION_UP, enX, pillY);
        assertFalse(orb.isPickerOpenForTesting());
        assertEquals(1, pickerHideCount.get());
        assertNotNull(selected.get());
        assertEquals("EN", selected.get().badge);
        assertEquals(1, toggleCount.get());

        // 4. Hold -> swipe to pill 1 -> slide back over bottom orb core -> release cancels cleanly
        selected.set(null);
        dispatchTouch(orb, 1000L, 1000L, MotionEvent.ACTION_DOWN, cx, cy);
        ShadowLooper.idleMainLooper(240, TimeUnit.MILLISECONDS);
        assertTrue(orb.isPickerOpenForTesting());

        float mixedX = orb.getPillCenterXForTesting(1);
        dispatchTouch(orb, 1000L, 1260L, MotionEvent.ACTION_MOVE, mixedX, pillY);
        assertEquals(1, orb.getHoveredIndexForTesting());

        dispatchTouch(orb, 1000L, 1300L, MotionEvent.ACTION_MOVE, cx, cy);
        assertEquals(-1, orb.getHoveredIndexForTesting());

        dispatchTouch(orb, 1000L, 1340L, MotionEvent.ACTION_UP, cx, cy);
        assertFalse(orb.isPickerOpenForTesting());
        assertNull(selected.get());

        // 5. ACTION_CANCEL while picker open resets state cleanly
        dispatchTouch(orb, 1500L, 1500L, MotionEvent.ACTION_DOWN, cx, cy);
        ShadowLooper.idleMainLooper(240, TimeUnit.MILLISECONDS);
        assertTrue(orb.isPickerOpenForTesting());
        dispatchTouch(orb, 1500L, 1760L, MotionEvent.ACTION_CANCEL, cx, cy);
        assertFalse(orb.isPickerOpenForTesting());
        assertEquals(-1, orb.getHoveredIndexForTesting());
    }

    @Test
    public void voiceOrbDrawsIdleListeningProcessingAndReduceMotionCleanly() {
        Application app = RuntimeEnvironment.getApplication();
        RamblerVoiceOrbView orb = new RamblerVoiceOrbView(app);
        orb.setLanguageOptionsForTesting(Collections.singletonList(
                new RamblerVoiceOrbLanguageBridge.LanguageOption(
                        "e0", "বাংলা", "বাংলা", "bn-BD", "ime_bengali_bangladesh", true)));
        orb.layout(0, 0, 640, 260);

        Bitmap bmp = Bitmap.createBitmap(640, 260, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bmp);

        // Idle
        orb.setOrbState(RamblerVoiceOrbView.STATE_IDLE);
        orb.draw(canvas);
        assertEquals(RamblerVoiceOrbView.STATE_IDLE, orb.getOrbStateForTesting());
        assertEquals(0f, orb.getSmoothedLevelForTesting(), 0.001f);

        // Listening with live speech envelope
        orb.setOrbState(RamblerVoiceOrbView.STATE_LISTENING);
        orb.setSpeechLevel(85);
        for (int i = 0; i < 6; i++) {
            orb.draw(canvas);
        }
        assertEquals(RamblerVoiceOrbView.STATE_LISTENING, orb.getOrbStateForTesting());
        assertTrue("Envelope follower should rise on active speech",
                orb.getSmoothedLevelForTesting() > 0.25f);

        // Processing sweep arc
        orb.setOrbState(RamblerVoiceOrbView.STATE_PROCESSING);
        orb.draw(canvas);
        assertEquals(RamblerVoiceOrbView.STATE_PROCESSING, orb.getOrbStateForTesting());

        // Reduced motion mode renders static rings without throwing
        Settings.Global.putFloat(
                app.getContentResolver(), Settings.Global.ANIMATOR_DURATION_SCALE, 0.0f);
        orb.setOrbState(RamblerVoiceOrbView.STATE_LISTENING);
        orb.setSpeechLevel(70);
        orb.draw(canvas);
        orb.setOrbState(RamblerVoiceOrbView.STATE_PROCESSING);
        orb.draw(canvas);
        orb.setOrbState(RamblerVoiceOrbView.STATE_IDLE);
        orb.draw(canvas);
        assertEquals(0f, orb.getSmoothedLevelForTesting(), 0.001f);
    }

    @Test
    public void voiceOrbRuntimeInsetsActionKeysLifecycleAndSensitiveFieldAutoRestore() {
        Application app = RuntimeEnvironment.getApplication();
        RamblerDynamicConfig.FEATURE_VOICE_ORB = true;

        FakeImeService service = Robolectric.setupService(FakeImeService.class);
        service.initFakeWindow(1080, 2400);

        EditorInfo textField = new EditorInfo();
        textField.inputType = InputType.TYPE_CLASS_TEXT;
        textField.imeOptions = EditorInfo.IME_ACTION_SEND;
        service.currentEditorInfo = textField;

        // Wire through RamblerAtMentionStripRuntime hook
        RamblerAtMentionStripRuntime.onInputViewStarted(service, textField);

        // Inactive orb mode must leave Insets untouched
        InputMethodService.Insets inactiveInsets = new InputMethodService.Insets();
        inactiveInsets.visibleTopInsets = 1500;
        inactiveInsets.contentTopInsets = 1500;
        inactiveInsets.touchableInsets = InputMethodService.Insets.TOUCHABLE_INSETS_CONTENT;
        RamblerVoiceOrbRuntime.adjustComputeInsets(service, inactiveInsets);
        assertEquals(1500, inactiveInsets.visibleTopInsets);
        assertEquals(InputMethodService.Insets.TOUCHABLE_INSETS_CONTENT, inactiveInsets.touchableInsets);

        // Enter Orb Mode: primary Gboard input view is GONE (not removed), Orb Bar is VISIBLE
        RamblerVoiceOrbRuntime.enterOrbMode(app);
        assertTrue(RamblerVoiceOrbRuntime.isOrbModeActive());
        assertEquals(View.GONE, service.gboardInputView.getVisibility());
        assertEquals(service.inputArea, service.gboardInputView.getParent());
        View orbBar = RamblerVoiceOrbRuntime.getOrbBarContainerForTesting();
        assertNotNull(orbBar);
        assertEquals(View.VISIBLE, orbBar.getVisibility());
        assertEquals(RamblerVoiceOrbRuntime.ORB_BAR_TAG, orbBar.getTag());

        // Layout the bar at bottom of decor and verify computeInsets keeps upper screen touchable
        orbBar.measure(
                View.MeasureSpec.makeMeasureSpec(1080, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(2400, View.MeasureSpec.AT_MOST));
        int barH = Math.max(208, orbBar.getMeasuredHeight());
        orbBar.layout(0, 2400 - barH, 1080, 2400);

        InputMethodService.Insets activeInsets = new InputMethodService.Insets();
        RamblerVoiceOrbRuntime.adjustComputeInsets(service, activeInsets);
        assertEquals(2400 - barH, activeInsets.visibleTopInsets);
        assertEquals(2400 - barH, activeInsets.contentTopInsets);
        assertEquals(InputMethodService.Insets.TOUCHABLE_INSETS_REGION, activeInsets.touchableInsets);
        Rect touchBounds = activeInsets.touchableRegion.getBounds();
        Rect expectedTouchBounds = new Rect(0, 2400 - barH, 1080, 2400);
        assertEquals(expectedTouchBounds, RamblerVoiceOrbRuntime.getLastTouchableBoundsForTesting());
        if (!touchBounds.isEmpty()) {
            assertEquals(expectedTouchBounds, touchBounds);
        }

        // Voice lifecycle forwarding works even on API 33+ through RamblerLegacyWaveformRuntime & RamblerWaveformRuntime
        RamblerLegacyWaveformRuntime.setSdkOverrideForTesting(33);
        RamblerLegacyWaveformRuntime.onSessionStart();
        assertEquals(RamblerVoiceOrbView.STATE_LISTENING, RamblerVoiceOrbRuntime.getActiveOrbState());
        RamblerWaveformRuntime.onSpeechLevel(74, null, null);
        assertEquals(74, RamblerVoiceOrbRuntime.getLatestSpeechLevel());
        RamblerLegacyWaveformRuntime.onProcessing((Object) null);
        assertEquals(RamblerVoiceOrbView.STATE_PROCESSING, RamblerVoiceOrbRuntime.getActiveOrbState());
        RamblerLegacyWaveformRuntime.onStop((Object) null);
        assertEquals(RamblerVoiceOrbView.STATE_IDLE, RamblerVoiceOrbRuntime.getActiveOrbState());

        // Action keys: Backspace & Send/Enter
        RamblerVoiceOrbRuntime.deleteOneCharacter(service);
        assertEquals(1, service.inputConnection.deleteBeforeCount);
        RamblerVoiceOrbRuntime.performEnterOrEditorAction(service);
        assertEquals(EditorInfo.IME_ACTION_SEND, service.inputConnection.lastEditorAction);

        EditorInfo plainMultiline = new EditorInfo();
        plainMultiline.inputType = InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE;
        plainMultiline.imeOptions = EditorInfo.IME_FLAG_NO_ENTER_ACTION | EditorInfo.IME_ACTION_SEND;
        service.currentEditorInfo = plainMultiline;
        RamblerVoiceOrbRuntime.performEnterOrEditorAction(service);
        assertTrue(service.inputConnection.sentEnterKey);

        // Password field auto-restores full keyboard
        EditorInfo passwordField = new EditorInfo();
        passwordField.inputType = InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD;
        RamblerAtMentionStripRuntime.onInputViewStarted(service, passwordField);
        assertFalse(RamblerVoiceOrbRuntime.isOrbModeActive());
        assertEquals(View.VISIBLE, service.gboardInputView.getVisibility());
        assertEquals(View.GONE, orbBar.getVisibility());

        // Numeric PIN field auto-restores full keyboard
        service.currentEditorInfo = textField;
        RamblerVoiceOrbRuntime.enterOrbMode(app);
        assertTrue(RamblerVoiceOrbRuntime.isOrbModeActive());
        EditorInfo numericField = new EditorInfo();
        numericField.inputType = InputType.TYPE_CLASS_NUMBER;
        RamblerVoiceOrbRuntime.onInputViewStarted(service, numericField);
        assertFalse(RamblerVoiceOrbRuntime.isOrbModeActive());
        assertEquals(View.VISIBLE, service.gboardInputView.getVisibility());

        // Incognito field auto-restores full keyboard
        service.currentEditorInfo = textField;
        RamblerVoiceOrbRuntime.enterOrbMode(app);
        assertTrue(RamblerVoiceOrbRuntime.isOrbModeActive());
        EditorInfo incognitoField = new EditorInfo();
        incognitoField.inputType = InputType.TYPE_CLASS_TEXT;
        incognitoField.imeOptions = EditorInfo.IME_FLAG_NO_PERSONALIZED_LEARNING;
        RamblerVoiceOrbRuntime.onInputViewStarted(service, incognitoField);
        assertFalse(RamblerVoiceOrbRuntime.isOrbModeActive());

        // onInputViewFinished stops listening animation cleanly
        RamblerVoiceOrbRuntime.onVoiceSessionStart();
        RamblerAtMentionStripRuntime.onInputViewFinished(service);
        assertEquals(RamblerVoiceOrbView.STATE_IDLE, RamblerVoiceOrbRuntime.getActiveOrbState());
    }

    @Test
    public void compactLegacyAccessPointsPanelHidesCustomizeBannerAndCompactsGridIdempotently() {
        Application app = RuntimeEnvironment.getApplication();
        float density = app.getResources().getDisplayMetrics().density;
        int dp4 = Math.round(4f * density);
        int dp12 = Math.round(12f * density);

        LinearLayout root = new LinearLayout(app);
        root.setOrientation(LinearLayout.VERTICAL);

        TextView banner = new TextView(app);
        banner.setId(RamblerVoiceOrbRuntime.LEGACY_CUSTOMIZE_BANNER_ID);
        banner.setText("Hold and drag to customize");
        root.addView(banner);

        ScrollView scroll = new ScrollView(app);
        LinearLayout.LayoutParams scrollLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        scrollLp.topMargin = Math.round(24f * density);
        scroll.setLayoutParams(scrollLp);
        scroll.setPadding(0, Math.round(16f * density), 0, 0);
        root.addView(scroll);

        LinearLayout panel = new LinearLayout(app);
        panel.setOrientation(LinearLayout.VERTICAL);
        for (int i = 0; i < 12; i++) {
            View tile = new View(app);
            tile.setPadding(8, Math.round(16f * density), 8, Math.round(16f * density));
            panel.addView(tile);
        }
        scroll.addView(panel);

        RamblerVoiceOrbRuntime.compactLegacyAccessPointsPanel(panel);

        assertEquals(View.GONE, banner.getVisibility());
        assertEquals(0, ((ViewGroup.MarginLayoutParams) scroll.getLayoutParams()).topMargin);
        assertTrue(scroll.getPaddingTop() <= dp4);
        for (int i = 0; i < panel.getChildCount(); i++) {
            View tile = panel.getChildAt(i);
            assertTrue(tile.getPaddingTop() + tile.getPaddingBottom() <= dp12);
        }

        // Idempotency check + null/detached view safety
        int savedPadTop = scroll.getPaddingTop();
        int savedTilePad = panel.getChildAt(0).getPaddingTop();
        RamblerVoiceOrbRuntime.compactLegacyAccessPointsPanel(panel);
        assertEquals(View.GONE, banner.getVisibility());
        assertEquals(savedPadTop, scroll.getPaddingTop());
        assertEquals(savedTilePad, panel.getChildAt(0).getPaddingTop());

        RamblerVoiceOrbRuntime.compactLegacyAccessPointsPanel(null);
        RamblerVoiceOrbRuntime.compactLegacyAccessPointsPanel(new FrameLayout(app));
    }

    @Test
    public void toolbarAccessPointRegistersVoiceOrbAlongsideRambler() {
        Application app = RuntimeEnvironment.getApplication();
        RamblerToolbarAccessPoint.clearCacheForTesting();

        RamblerDynamicConfig.AP_CONTROLLER_CLASS = FakeApController.class.getName();
        RamblerDynamicConfig.AP_CONTROLLER_ORDER_HELPER_FIELD = "g";
        RamblerDynamicConfig.AP_CONTROLLER_REGISTER_METHOD = "g";
        RamblerDynamicConfig.AP_ORDER_HELPER_CLASS = FakeApOrderHelper.class.getName();
        RamblerDynamicConfig.AP_ORDER_HELPER_CATALOG_FIELD = "c";
        RamblerDynamicConfig.AP_IMMUTABLE_SET_CLASS = FakeImmutableSet.class.getName();
        RamblerDynamicConfig.AP_IMMUTABLE_SET_COPY_METHOD = "n";
        RamblerDynamicConfig.AP_DESCRIPTOR_CLASS = FakeApDescriptor.class.getName();
        RamblerDynamicConfig.AP_DESCRIPTOR_BUILDER_FACTORY_METHOD = "c";
        RamblerDynamicConfig.AP_BUILDER_BASE_CLASS = FakeApBuilder.class.getName();
        RamblerDynamicConfig.AP_BUILDER_CONCRETE_CLASS = FakeApBuilder.class.getName();
        RamblerDynamicConfig.AP_BUILDER_TOKEN_METHOD = "l";
        RamblerDynamicConfig.AP_BUILDER_RUNNABLE_METHOD = "q";
        RamblerDynamicConfig.AP_BUILDER_BUILD_METHOD = "a";
        RamblerDynamicConfig.AP_BUILDER_ICON_FIELD = "c";
        RamblerDynamicConfig.AP_BUILDER_LABEL_FIELD = "d";

        assertNotNull(RamblerToolbarAccessPoint.createVoiceOrbToolbarIcon(app));

        // Both Productivity Tools and Voice Toolbar selected: Rambler quick-settings button is
        // registered, while retired custom Voice Orb entry is NOT injected (and any stale v37.3.0
        // rambler_voice_orb catalog token is pruned cleanly).
        RamblerDynamicConfig.FEATURE_PRODUCTIVITY_TOOLS = true;
        RamblerDynamicConfig.FEATURE_VOICE_ORB = true;
        RamblerEnhancementsSettings.writeVoiceOrbToolbarEnabled(app, true);

        FakeImmutableSet baseCatalog = FakeImmutableSet.n(Arrays.asList(
                "clipboard", "translate", RamblerToolbarAccessPoint.VOICE_ORB_TOKEN));
        Object expanded = RamblerToolbarAccessPoint.includeOrderCatalog(app, baseCatalog);
        assertTrue(expanded instanceof FakeImmutableSet);
        FakeImmutableSet expandedSet = (FakeImmutableSet) expanded;
        assertTrue(expandedSet.contains(RamblerToolbarAccessPoint.TOKEN));
        assertFalse(RamblerToolbarAccessPoint.shouldIncludeVoiceOrb(app));

        FakeApController controller = new FakeApController(baseCatalog);
        RamblerToolbarAccessPoint.afterControllerCreated(controller, app);
        assertEquals(1, controller.registered.size());
        assertEquals(RamblerToolbarAccessPoint.TOKEN, controller.registered.get(0).token);
        assertFalse(controller.g.c.contains(RamblerToolbarAccessPoint.VOICE_ORB_TOKEN));

        // Voice Toolbar ONLY (Productivity Tools unselected) -> neither Rambler nor retired Voice Orb injected
        RamblerDynamicConfig.FEATURE_PRODUCTIVITY_TOOLS = false;
        RamblerDynamicConfig.FEATURE_VOICE_ORB = true;
        FakeApController voiceOnlyController = new FakeApController(baseCatalog);
        RamblerToolbarAccessPoint.afterControllerCreated(voiceOnlyController, app);
        assertEquals(0, voiceOnlyController.registered.size());
        assertFalse(voiceOnlyController.g.c.contains(RamblerToolbarAccessPoint.TOKEN));
        assertFalse(voiceOnlyController.g.c.contains(RamblerToolbarAccessPoint.VOICE_ORB_TOKEN));
    }

    @Test
    public void flagRuntimeEnablesCoreAndLiveNativeVoiceToolbarFlags() {
        Application app = RuntimeEnvironment.getApplication();
        RamblerFlagRuntime.clearForTesting();
        RamblerFlagRuntime.seedApplicationContext(app);

        // Disabled when no relevant feature is selected
        RamblerDynamicConfig.FEATURE_VOICE_ORB = false;
        RamblerDynamicConfig.FEATURE_PRODUCTIVITY_TOOLS = false;
        RamblerDynamicConfig.FEATURE_HIDDEN_FLAGS = false;
        assertEquals(Boolean.FALSE, RamblerFlagRuntime.applyFlagByName(
                null, RamblerFlagRuntime.CONFIG_GLOBAL_DIRECT_TO_DICTATION_FLAG, Boolean.FALSE));
        assertEquals(Boolean.FALSE, RamblerFlagRuntime.applyFlagByName(
                null, RamblerFlagRuntime.ENABLE_VOICE_WIDGET_FLAG, Boolean.FALSE));

        // Enabled via FEATURE_VOICE_ORB alone
        RamblerDynamicConfig.FEATURE_VOICE_ORB = true;
        assertEquals(Boolean.TRUE, RamblerFlagRuntime.applyFlagByName(
                null, RamblerFlagRuntime.ENABLE_AGENTIC_DICTATION_FLAG, Boolean.FALSE));
        assertEquals(Boolean.TRUE, RamblerFlagRuntime.applyFlagByName(
                null, RamblerFlagRuntime.CONFIG_AGENTIC_DICTATION_FLAG, Boolean.FALSE));
        assertEquals(Boolean.TRUE, RamblerFlagRuntime.applyFlagByName(
                null, RamblerFlagRuntime.ENABLE_RAMBLER_AL_TOOLBAR_FLAG, Boolean.FALSE));
        assertEquals(Boolean.TRUE, RamblerFlagRuntime.applyFlagByName(
                null, RamblerFlagRuntime.ENABLE_RAMBLER_TOOLBAR_AT_CURSOR_FLAG, Boolean.FALSE));
        assertEquals(Boolean.TRUE, RamblerFlagRuntime.applyFlagByName(
                null, RamblerFlagRuntime.ENABLE_JETSON_IN_TOOLBAR_FLAG, Boolean.FALSE));
        assertEquals(Long.valueOf(2L), RamblerFlagRuntime.applyFlagByName(
                null, RamblerFlagRuntime.AD_ACTIVATION_TYPE_FLAG, Long.valueOf(1L)));

        // Native Voice Toolbar defaults: all 7 experimental Seamless Voice Typing flags OFF by default
        FakeLiveFlag directDictFlag = new FakeLiveFlag(
                RamblerFlagRuntime.CONFIG_GLOBAL_DIRECT_TO_DICTATION_FLAG, Boolean.TRUE);
        FakeLiveFlag showApFlag = new FakeLiveFlag(
                RamblerFlagRuntime.SHOW_DIRECT_TO_DICTATION_ACCESS_POINT_FLAG, Boolean.TRUE);
        FakeLiveFlag widgetFlag = new FakeLiveFlag(
                RamblerFlagRuntime.ENABLE_VOICE_WIDGET_FLAG, Boolean.TRUE);
        FakeLiveFlag actionKeyFlag = new FakeLiveFlag(
                RamblerFlagRuntime.ENABLE_ACTION_KEY_ON_VOICE_TOOLBAR_FLAG, Boolean.TRUE);
        FakeLiveFlag gradientFlag = new FakeLiveFlag(
                RamblerFlagRuntime.GRADIENT_ANIMATION_ON_COLLAPSE_BUTTON_FLAG, Boolean.TRUE);
        FakeLiveFlag autoCollapseFlag = new FakeLiveFlag(
                RamblerFlagRuntime.AUTO_COLLAPSE_KEYBOARD_ON_MIC_FLAG, Boolean.TRUE);
        FakeLiveFlag directToolbarFlag = new FakeLiveFlag(
                RamblerFlagRuntime.ENABLE_GLOBAL_DIRECT_TO_VOICE_TOOLBAR_FLAG, Boolean.TRUE);

        assertEquals(Boolean.FALSE, directDictFlag.recomputeAndGet());
        assertEquals(Boolean.FALSE, showApFlag.recomputeAndGet());
        assertEquals(Boolean.FALSE, widgetFlag.recomputeAndGet());
        assertEquals(Boolean.FALSE, actionKeyFlag.recomputeAndGet());
        assertEquals(Boolean.FALSE, gradientFlag.recomputeAndGet());
        assertEquals(Boolean.FALSE, autoCollapseFlag.recomputeAndGet());
        assertEquals(Boolean.FALSE, directToolbarFlag.recomputeAndGet());

        // Live toggling updates cached flags immediately on refreshLiveFlags()
        RamblerFlagRuntime.setNativeVoiceToolbarOverrideForTesting(Boolean.TRUE);
        RamblerFlagRuntime.setAutoCollapseOnMicOverrideForTesting(Boolean.TRUE);
        RamblerFlagRuntime.setDirectToVoiceToolbarOverrideForTesting(Boolean.TRUE);
        RamblerFlagRuntime.refreshLiveFlags();

        assertEquals(Boolean.TRUE, directDictFlag.currentValue);
        assertEquals(Boolean.TRUE, widgetFlag.currentValue);
        assertEquals(Boolean.TRUE, autoCollapseFlag.currentValue);
        assertEquals(Boolean.TRUE, directToolbarFlag.currentValue);
        assertTrue(directDictFlag.notifyCount > 0);
        assertTrue(autoCollapseFlag.notifyCount > 0);
    }

    @Test
    public void spacebarTriggerDirectToggleAndActiveStateHelpersWork() {
        Application app = RuntimeEnvironment.getApplication();
        RamblerSpacebarTrigger.resetForTesting();
        RamblerDynamicConfig.SPACEBAR_LP_AGENTIC_CLASS = FakeOrbAgentic.class.getName();

        FakeOrbAgentic agentic = new FakeOrbAgentic(app);
        RamblerSpacebarTrigger.onAgenticExtensionCreated(agentic);

        assertFalse(RamblerSpacebarTrigger.isRamblerDictationActive(app));
        assertTrue(RamblerSpacebarTrigger.toggleRamblerDictation(app));
        assertEquals(1, agentic.triggerCount);

        agentic.c.state = FakeUiState.LISTENING;
        assertTrue(RamblerSpacebarTrigger.isRamblerDictationActive(app));

        agentic.active = false;
        assertFalse(RamblerSpacebarTrigger.isRamblerDictationActive(app));
        assertFalse(RamblerSpacebarTrigger.toggleRamblerDictation(app));
    }

    @Test
    public void banglaDictationOrCollisionAndAccuratelyNormalizerFixesAreNfcAndIdempotent() {
        // 1. Pure Bangla: English "or" -> "অর" while Bengali "or" stays "ওর"
        GboardRamblerScriptFix.jvmLayoutKind = 1;
        assertEquals("এভরিথিং রাইট অর নট",
                GboardRamblerScriptFix.processVoice("everything right or not"));
        assertEquals("আমার ওর তোমার",
                GboardRamblerScriptFix.processVoice("amar or tomar"));
        String orBari = GboardRamblerScriptFix.processVoice("or bari");
        assertTrue("Bengali 'or bari' must stay ওর, got: " + orBari, orBari.startsWith("ওর "));

        // 2. Mixed Mode: Bengali "Or nam ki?" / "Or bari kothay?" stay "ওর ..." & English passthrough intact
        GboardRamblerScriptFix.jvmLayoutKind = 2;
        assertEquals("ওর নাম কি?",
                GboardRamblerScriptFix.processVoice("Or nam ki?"));
        String mixedOrBari = GboardRamblerScriptFix.processVoice("Or bari kothay?");
        assertTrue("Mixed 'Or bari kothay?' must keep ওর, got: " + mixedOrBari,
                mixedOrBari.startsWith("ওর ") && mixedOrBari.endsWith(" কোথায়?"));
        assertEquals("Send your email, or name.",
                GboardRamblerScriptFix.processVoice("Send your email, or name."));

        // 3. Normalizer exact phonetic typo fixes: আকুরাতলি / আকুরেটলি -> অ্যাকিউরেটলি (NFC & idempotent)
        String fixed1 = GboardRamblerBanglaNormalizer.normalize("আকুরাতলি", true);
        assertEquals("অ্যাকিউরেটলি", fixed1);
        assertTrue(Normalizer.isNormalized(fixed1, Normalizer.Form.NFC));
        assertEquals(fixed1, GboardRamblerBanglaNormalizer.normalize(fixed1, true));

        String fixed2 = GboardRamblerBanglaNormalizer.normalize("আকুরেটলি", false);
        assertEquals("অ্যাকিউরেটলি", fixed2);
        assertTrue(Normalizer.isNormalized(fixed2, Normalizer.Form.NFC));
        assertEquals(fixed2, GboardRamblerBanglaNormalizer.normalize(fixed2, false));

        String sentence = GboardRamblerBanglaNormalizer.normalize(
                "এটা খুব আকুরাতলি কাজ করে।", true);
        assertEquals("এটা খুব অ্যাকিউরেটলি কাজ করে।", sentence);
        assertEquals(sentence, GboardRamblerBanglaNormalizer.normalize(sentence, true));
    }

    private static void dispatchTouch(
            View view, long downTime, long eventTime, int action, float x, float y) {
        MotionEvent ev = MotionEvent.obtain(downTime, eventTime, action, x, y, 0);
        try {
            view.onTouchEvent(ev);
        } finally {
            ev.recycle();
        }
    }

    // ---- Test Doubles ----

    public static final class FakeImeDef {
        public final String c;

        FakeImeDef(String stringId) {
            this.c = stringId;
        }
    }

    public static final class FakeImeEntry {
        private final Locale locale;
        private final FakeImeDef imeDef;
        private final String variant;
        private final String label;

        FakeImeEntry(Locale locale, String stringId, String variant, String label) {
            this.locale = locale;
            this.imeDef = new FakeImeDef(stringId);
            this.variant = variant;
            this.label = label;
        }

        public Locale r() {
            return locale;
        }

        public FakeImeDef g() {
            return imeDef;
        }

        public String p() {
            return variant;
        }

        public String n(int type) {
            return label;
        }
    }

    public enum FakeSwitchSource {
        c,
        OTHER
    }

    public static final class FakeEnabledEntries {
        static List<FakeImeEntry> entries = Collections.emptyList();

        public static List<FakeImeEntry> a() {
            return entries;
        }
    }

    public static final class FakeImeManager {
        static FakeImeManager instance;
        FakeImeEntry currentEntry;
        FakeSwitchSource lastSwitchSource;

        static void reset(FakeImeEntry active) {
            FakeImeManager mgr = new FakeImeManager();
            mgr.currentEntry = active;
            instance = mgr;
        }

        public static FakeImeManager F(Context context) {
            return instance;
        }

        public FakeImeEntry C() {
            return currentEntry;
        }

        public void l(FakeImeEntry entry, FakeSwitchSource source) {
            this.currentEntry = entry;
            this.lastSwitchSource = source;
        }
    }

    public static final class FakeNativeToolbar {
        static int openCalls;
        static int closeCalls;

        static void reset() {
            openCalls = 0;
            closeCalls = 0;
        }

        public static void p() {
            openCalls++;
        }

        public static void k() {
            closeCalls++;
        }
    }

    public static final class FakeImeService extends InputMethodService {
        Dialog fakeDialog;
        FrameLayout inputArea;
        View gboardInputView;
        EditorInfo currentEditorInfo;
        RecordingInputConnection inputConnection;

        void initFakeWindow(int width, int height) {
            fakeDialog = new Dialog(this, android.R.style.Theme_Material_Light_NoActionBar);
            fakeDialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
            FrameLayout root = new FrameLayout(this);
            inputArea = new FrameLayout(this);
            inputArea.setId(android.R.id.inputArea);
            gboardInputView = new View(this);
            inputArea.addView(gboardInputView, new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, 600));
            root.addView(inputArea, new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            fakeDialog.setContentView(root);
            View decor = fakeDialog.getWindow().getDecorView();
            decor.measure(
                    View.MeasureSpec.makeMeasureSpec(width, View.MeasureSpec.EXACTLY),
                    View.MeasureSpec.makeMeasureSpec(height, View.MeasureSpec.EXACTLY));
            decor.layout(0, 0, width, height);
            inputConnection = new RecordingInputConnection(gboardInputView);
        }

        @Override
        public Dialog getWindow() {
            return fakeDialog;
        }

        @Override
        public InputConnection getCurrentInputConnection() {
            return inputConnection;
        }

        @Override
        public EditorInfo getCurrentInputEditorInfo() {
            return currentEditorInfo;
        }
    }

    private static final class RecordingInputConnection extends BaseInputConnection {
        int deleteBeforeCount;
        int lastEditorAction;
        boolean sentEnterKey;

        RecordingInputConnection(View targetView) {
            super(targetView, false);
        }

        @Override
        public CharSequence getSelectedText(int flags) {
            return null;
        }

        @Override
        public boolean deleteSurroundingText(int beforeLength, int afterLength) {
            deleteBeforeCount += beforeLength;
            return true;
        }

        @Override
        public boolean performEditorAction(int editorAction) {
            lastEditorAction = editorAction;
            return true;
        }

        @Override
        public boolean sendKeyEvent(KeyEvent event) {
            if (event != null && event.getKeyCode() == KeyEvent.KEYCODE_ENTER) {
                sentEnterKey = true;
            }
            return true;
        }
    }

    public static final class FakeImmutableSet extends LinkedHashSet<String> {
        private FakeImmutableSet(Collection<String> values) {
            super(values);
        }

        public static FakeImmutableSet n(Collection<String> values) {
            return new FakeImmutableSet(values);
        }
    }

    public static final class FakeApOrderHelper {
        public Set<String> c;

        FakeApOrderHelper(Set<String> initial) {
            this.c = initial;
        }
    }

    public static final class FakeApDescriptor {
        final String token;
        final Icon icon;
        final String label;
        final Runnable action;

        FakeApDescriptor(String token, Icon icon, String label, Runnable action) {
            this.token = token;
            this.icon = icon;
            this.label = label;
            this.action = action;
        }

        public static FakeApBuilder c() {
            return new FakeApBuilder();
        }
    }

    public static final class FakeApBuilder {
        public Icon c;
        public String d;
        private String token;
        private Runnable action;

        public FakeApBuilder l(String token) {
            this.token = token;
            return this;
        }

        public FakeApBuilder q(Runnable action) {
            this.action = action;
            return this;
        }

        public FakeApDescriptor a() {
            return new FakeApDescriptor(token, c, d, action);
        }
    }

    public static final class FakeApController {
        public final FakeApOrderHelper g;
        final List<FakeApDescriptor> registered = new ArrayList<FakeApDescriptor>();

        FakeApController(Set<String> initialCatalog) {
            this.g = new FakeApOrderHelper(initialCatalog);
        }

        public void g(FakeApDescriptor descriptor, boolean temporary) {
            registered.add(descriptor);
        }
    }

    public static final class FakeLiveFlag {
        public final String a;
        private final Object rawValue;
        Object currentValue;
        int notifyCount;

        FakeLiveFlag(String name, Object rawValue) {
            this.a = name;
            this.rawValue = rawValue;
            this.currentValue = rawValue;
        }

        Object recomputeAndGet() {
            x();
            return currentValue;
        }

        public boolean x() {
            Object next = RamblerFlagRuntime.applyResolvedFlag(this, rawValue);
            boolean changed = !next.equals(currentValue);
            currentValue = next;
            return changed;
        }

        public void t() {
            notifyCount++;
        }
    }

    public enum FakeUiState {
        IDLING,
        LISTENING
    }

    public static final class FakeUiManager {
        FakeUiState state = FakeUiState.IDLING;

        public FakeUiState h() {
            return state;
        }
    }

    public static final class FakeOrbAgentic {
        public final Context b;
        public final FakeUiManager c = new FakeUiManager();
        boolean active = true;
        int triggerCount;

        FakeOrbAgentic(Context ctx) {
            this.b = ctx;
        }

        public boolean ag() {
            return active;
        }

        public boolean C() {
            triggerCount++;
            return true;
        }
    }
}
