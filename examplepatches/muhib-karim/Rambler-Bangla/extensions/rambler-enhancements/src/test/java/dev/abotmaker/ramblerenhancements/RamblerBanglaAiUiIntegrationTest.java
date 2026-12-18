package dev.abotmaker.ramblerenhancements;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import android.app.AlertDialog;
import android.app.Application;
import android.app.Dialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.inputmethodservice.InputMethodService;
import android.os.Looper;
import android.text.InputType;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.inputmethod.BaseInputConnection;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputConnection;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.Switch;
import android.widget.TextView;

import org.json.JSONObject;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.Shadows;
import org.robolectric.android.controller.ActivityController;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.ConscryptMode;
import org.robolectric.shadows.ShadowAlertDialog;
import org.robolectric.shadows.ShadowLooper;
import org.robolectric.shadows.ShadowToast;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * UI &amp; runtime integration tests for Milestone 2 Workstream 2B:
 * {@link RamblerEnhancementsActivity} ({@code SECTION_BANGLA_AI}), {@link RamblerBanglaAiSection},
 * {@link RamblerBanglaAiSheet}, {@link RamblerAtMentionStripRuntime},
 * {@link RamblerToolbarAccessPoint}, and {@link RamblerBackupManager}.
 */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 33, manifest = Config.NONE)
@ConscryptMode(ConscryptMode.Mode.OFF)
public final class RamblerBanglaAiUiIntegrationTest {

    public static final class FakeCandidate {
        public CharSequence a;
        public CharSequence b;
        public String c;
        public Object m;
        public int w = 1;

        public FakeCandidate(CharSequence a, CharSequence b, Object m, int w) {
            this.a = a;
            this.b = b;
            this.c = a == null ? null : a.toString();
            this.m = m;
            this.w = w;
        }
    }

    public static final class FakeBuilder {
        public CharSequence a;
        public CharSequence b;
        public String c;
        public boolean f;
        public int k;
        public int l;
        public Object m;
        public int w = 1;

        public FakeBuilder() {}

        public void b(FakeCandidate orig) {
            this.a = orig.a;
            this.b = orig.b;
            this.c = orig.c;
            this.m = orig.m;
            this.w = orig.w;
        }

        public FakeCandidate a() {
            return new FakeCandidate(a, b, m, w);
        }
    }

    public static final class FakeKeyboard {
        public long state;

        public long en() {
            return state;
        }

        public boolean eA(long mask) {
            return true;
        }

        public void ev(long mask, boolean enable) {
            if (enable) state |= mask;
            else state &= ~mask;
        }
    }

    public static final class FakeController {
        public final List<Object> lastShown = new ArrayList<>();
        public Object lastBest;
        public boolean lastHasMore;
        public int appendCalls;

        public void c(List<?> list, FakeCandidate best, boolean hasMore) {
            appendCalls++;
            lastShown.clear();
            if (list != null) lastShown.addAll(list);
            lastBest = best;
            lastHasMore = hasMore;
        }
    }

    public static final class FakeWrapper {
        public final FakeController s = new FakeController();
        public final FakeKeyboard d = new FakeKeyboard();

        public boolean p() {
            return true;
        }
    }

    public static final class FakeBundle {
        public final FakeWrapper k = new FakeWrapper();
        public int kCalls;
        public boolean lastKHasCandidates;
        public Runnable onEffectiveTrue;

        public void K(boolean hasCandidates) {
            kCalls++;
            boolean effective = RamblerAtMentionStripRuntime.onTextCandidatesUpdated(this, hasCandidates);
            lastKHasCandidates = effective;
            if (effective && onEffectiveTrue != null) {
                onEffectiveTrue.run();
            }
        }
    }

    public static final class FakeDelegate {
        public final FakeBundle a;

        public FakeDelegate(FakeBundle a) {
            this.a = a;
        }
    }

    public static final class FakeKeyData {
        public final int c;
        public final Object e;

        FakeKeyData(int c, Object e) {
            this.c = c;
            this.e = e;
        }
    }

    public static final class FakeEvent {
        public final FakeKeyData[] b;

        FakeEvent(FakeKeyData... data) {
            this.b = data;
        }
    }

    private static final class RecordingInputConnection extends BaseInputConnection {
        String before = "";
        String after = "";
        String selected = "";
        int readCalls;
        int mutateCalls;
        int finishComposingCount;
        int lastDeletedLeft;
        int lastDeletedRight;

        RecordingInputConnection(Context ctx) {
            super(new View(ctx), true);
        }

        @Override
        public CharSequence getSelectedText(int flags) {
            readCalls++;
            return selected.isEmpty() ? null : selected;
        }

        @Override
        public CharSequence getTextBeforeCursor(int n, int flags) {
            readCalls++;
            if (before.length() <= n) return before;
            return before.substring(before.length() - n);
        }

        @Override
        public CharSequence getTextAfterCursor(int n, int flags) {
            readCalls++;
            if (after.length() <= n) return after;
            return after.substring(0, n);
        }

        @Override
        public boolean finishComposingText() {
            finishComposingCount++;
            return true;
        }

        @Override
        public boolean deleteSurroundingText(int beforeLength, int afterLength) {
            mutateCalls++;
            lastDeletedLeft = beforeLength;
            lastDeletedRight = afterLength;
            if (beforeLength > 0) {
                if (beforeLength > before.length()) return false;
                before = before.substring(0, before.length() - beforeLength);
            }
            if (afterLength > 0) {
                if (afterLength > after.length()) return false;
                after = after.substring(afterLength);
            }
            return true;
        }

        @Override
        public boolean commitText(CharSequence text, int newCursorPosition) {
            mutateCalls++;
            if (!selected.isEmpty()) {
                selected = "";
            }
            before = before + (text == null ? "" : text);
            return true;
        }
    }

    private static final class FakeImeService extends InputMethodService {
        final FakeBundle bundle;
        final RecordingInputConnection ic;
        final FrameLayout decorView;
        final Dialog dialog;
        EditorInfo editorInfo;

        FakeImeService(Context base, FakeBundle bundle, RecordingInputConnection ic) {
            attachBaseContext(base);
            this.bundle = bundle;
            this.ic = ic;
            this.decorView = new FrameLayout(base);
            this.decorView.layout(0, 0, 1080, 1920);
            this.dialog = new Dialog(base) {
                @Override
                public Window getWindow() {
                    return new ForwardingWindow(base, super.getWindow(), decorView);
                }
            };
        }

        public FakeBundle ah() {
            return bundle;
        }

        @Override
        public Dialog getWindow() {
            return dialog;
        }

        @Override
        public InputConnection getCurrentInputConnection() {
            return ic;
        }

        @Override
        public EditorInfo getCurrentInputEditorInfo() {
            return editorInfo;
        }
    }

    @SuppressWarnings("deprecation")
    private static final class ForwardingWindow extends Window {
        private final Window delegate;
        private final View decor;

        ForwardingWindow(Context ctx, Window delegate, View decor) {
            super(ctx);
            this.delegate = delegate;
            this.decor = decor;
        }

        @Override public View getDecorView() { return decor; }
        @Override public View peekDecorView() { return decor; }
        @Override public void takeSurface(android.view.SurfaceHolder.Callback2 cb) {}
        @Override public void takeInputQueue(android.view.InputQueue.Callback cb) {}
        @Override public boolean isFloating() { return false; }
        @Override public void setContentView(int layoutResID) {}
        @Override public void setContentView(View view) {}
        @Override public void setContentView(View view, ViewGroup.LayoutParams params) {}
        @Override public void addContentView(View view, ViewGroup.LayoutParams params) {}
        @Override public View getCurrentFocus() { return null; }
        @Override public android.view.LayoutInflater getLayoutInflater() { return delegate.getLayoutInflater(); }
        @Override public void setTitle(CharSequence title) {}
        @Override public void setTitleColor(int textColor) {}
        @Override public void openPanel(int featureId, android.view.KeyEvent event) {}
        @Override public void closePanel(int featureId) {}
        @Override public void togglePanel(int featureId, android.view.KeyEvent event) {}
        @Override public void invalidatePanelMenu(int featureId) {}
        @Override public boolean performPanelShortcut(int featureId, int keyCode, android.view.KeyEvent event, int flags) { return false; }
        @Override public boolean performPanelIdentifierAction(int featureId, int id, int flags) { return false; }
        @Override public void closeAllPanels() {}
        @Override public boolean performContextMenuIdentifierAction(int id, int flags) { return false; }
        @Override public void onConfigurationChanged(android.content.res.Configuration newConfig) {}
        @Override public void setBackgroundDrawable(android.graphics.drawable.Drawable drawable) {}
        @Override public void setFeatureDrawableResource(int featureId, int resId) {}
        @Override public void setFeatureDrawableUri(int featureId, android.net.Uri uri) {}
        @Override public void setFeatureDrawable(int featureId, android.graphics.drawable.Drawable drawable) {}
        @Override public void setFeatureDrawableAlpha(int featureId, int alpha) {}
        @Override public void setFeatureInt(int featureId, int value) {}
        @Override public void takeKeyEvents(boolean get) {}
        @Override public boolean superDispatchKeyEvent(android.view.KeyEvent event) { return false; }
        @Override public boolean superDispatchKeyShortcutEvent(android.view.KeyEvent event) { return false; }
        @Override public boolean superDispatchTouchEvent(android.view.MotionEvent event) { return false; }
        @Override public boolean superDispatchTrackballEvent(android.view.MotionEvent event) { return false; }
        @Override public boolean superDispatchGenericMotionEvent(android.view.MotionEvent event) { return false; }
        @Override public View findViewById(int id) { return decor.findViewById(id); }
        @Override public boolean isShortcutKey(int keyCode, android.view.KeyEvent event) { return false; }
        @Override public void setVolumeControlStream(int streamType) {}
        @Override public int getVolumeControlStream() { return 0; }
        @Override public int getStatusBarColor() { return 0; }
        @Override public void setStatusBarColor(int color) {}
        @Override public int getNavigationBarColor() { return 0; }
        @Override public void setNavigationBarColor(int color) {}
        @Override public void setDecorCaptionShade(int decorCaptionShade) {}
        @Override public void setResizingCaptionDrawable(android.graphics.drawable.Drawable drawable) {}
        @Override public void onActive() {}
        @Override public void setChildDrawable(int featureId, android.graphics.drawable.Drawable drawable) {}
        @Override public void setChildInt(int featureId, int value) {}
        @Override public void restoreHierarchyState(android.os.Bundle savedInstanceState) {}
        @Override public android.os.Bundle saveHierarchyState() { return new android.os.Bundle(); }
        @Override public android.view.WindowInsetsController getInsetsController() { return null; }
    }

    private Application app;
    private String savedCandidateClass;
    private String savedBuilderClass;
    private boolean savedAtMentionFeature;
    private boolean savedVoiceOrbFeature;

    @Before
    public void setUp() {
        app = RuntimeEnvironment.getApplication();
        RamblerFlagRuntime.seedApplicationContext(app);
        RamblerEnhancementsSettings.setOfflineVoiceEnabledForTesting(null);
        RamblerEnhancementsSettings.writeAutoCheckUpdates(app, false);
        clearAllPreferences();
        RamblerWritingStyleStore.setExecutorForTesting(Runnable::run);
        RamblerWritingStyleStore.resetAll(app);
        RamblerBanglaAiSheet.dismiss();
        RamblerAtMentionStripRuntime.resetStripCaseForTesting();
        RamblerAtMentionStore.clearAll(app);
        RamblerAtMentionStore.resetCacheForTesting();
        RamblerSwiftKeyShortcutsStore.clearAll(app);
        RamblerSwiftKeyShortcutsStore.resetCacheForTesting();
        ShadowToast.reset();

        savedCandidateClass = RamblerDynamicConfig.AT_MENTION_CANDIDATE_CLASS;
        savedBuilderClass = RamblerDynamicConfig.AT_MENTION_CANDIDATE_BUILDER_CLASS;
        savedAtMentionFeature = RamblerDynamicConfig.FEATURE_AT_MENTION_SUGGESTIONS;
        savedVoiceOrbFeature = RamblerDynamicConfig.FEATURE_VOICE_ORB;

        RamblerDynamicConfig.FEATURE_AT_MENTION_SUGGESTIONS = true;
        RamblerDynamicConfig.AT_MENTION_CANDIDATE_CLASS = FakeCandidate.class.getName();
        RamblerDynamicConfig.AT_MENTION_CANDIDATE_BUILDER_CLASS = FakeBuilder.class.getName();
    }

    @After
    public void tearDown() {
        RamblerBanglaAiSheet.dismiss();
        RamblerAtMentionStripRuntime.resetStripCaseForTesting();
        RamblerWritingStyleStore.resetAll(app);
        RamblerWritingStyleStore.setExecutorForTesting(null);
        RamblerAtMentionStore.clearAll(app);
        RamblerAtMentionStore.resetCacheForTesting();
        RamblerSwiftKeyShortcutsStore.clearAll(app);
        RamblerSwiftKeyShortcutsStore.resetCacheForTesting();
        RamblerEnhancementsSettings.setOfflineVoiceEnabledForTesting(null);
        clearAllPreferences();
        RamblerDynamicConfig.AT_MENTION_CANDIDATE_CLASS = savedCandidateClass;
        RamblerDynamicConfig.AT_MENTION_CANDIDATE_BUILDER_CLASS = savedBuilderClass;
        RamblerDynamicConfig.FEATURE_AT_MENTION_SUGGESTIONS = savedAtMentionFeature;
        RamblerDynamicConfig.FEATURE_VOICE_ORB = savedVoiceOrbFeature;
        RamblerFlagRuntime.clearForTesting();
        ShadowToast.reset();
    }

    private void clearAllPreferences() {
        SharedPreferences p = RamblerEnhancementsSettings.preferencesOrNull(app);
        if (p != null) p.edit().clear().commit();
        SharedPreferences def = RamblerEnhancementsSettings.defaultPreferencesOrNull(app);
        if (def != null) def.edit().clear().commit();
    }

    // -------------------------------------------------------------------------
    // 1. RamblerEnhancementsActivity + RamblerBanglaAiSection UI
    // -------------------------------------------------------------------------

    @Test
    public void banglaAiSectionAvailableIndependentOfOfflineFlagWithSearchAndHubBadge() {
        RamblerEnhancementsSettings.setOfflineVoiceEnabledForTesting(false);
        assertFalse(RamblerEnhancementsSettings.isOfflineVoicePubliclyAvailable());
        assertTrue(RamblerEnhancementsActivity.isSectionAvailable(
                RamblerEnhancementsActivity.SECTION_BANGLA_AI));

        RamblerEnhancementsSettings.setOfflineVoiceEnabledForTesting(null);
        assertFalse(RamblerEnhancementsSettings.isOfflineVoicePubliclyAvailable());
        assertTrue(RamblerEnhancementsActivity.isSectionAvailable(
                RamblerEnhancementsActivity.SECTION_BANGLA_AI));
        assertEquals(RamblerEnhancementsActivity.SECTION_BANGLA_AI,
                RamblerEnhancementsActivity.normalizeSection("bangla_ai"));
        assertEquals("On-Device Bangla AI",
                RamblerEnhancementsActivity.titleForSection(RamblerEnhancementsActivity.SECTION_BANGLA_AI));

        for (String query : Arrays.asList("bangla ai", "rewrite", "smart reply", "writing profile")) {
            List<RamblerEnhancementsActivity.SettingsSearchEntry> matches =
                    RamblerEnhancementsActivity.searchSettings(query);
            boolean matched = false;
            for (RamblerEnhancementsActivity.SettingsSearchEntry e : matches) {
                if (RamblerEnhancementsActivity.SECTION_BANGLA_AI.equals(e.section)) {
                    matched = true;
                    break;
                }
            }
            assertTrue("Expected search query '" + query + "' to match SECTION_BANGLA_AI", matched);
        }

        ActivityController<RamblerEnhancementsActivity> ctrl =
                Robolectric.buildActivity(RamblerEnhancementsActivity.class).setup();
        try {
            RamblerEnhancementsActivity hub = ctrl.get();
            ShadowLooper.idleMainLooper();
            String hubText = collectAllText(hub.findViewById(android.R.id.content));
            assertTrue(hubText.contains("On-Device Bangla AI"));
            assertTrue(hubText.contains("Off"));

            RamblerBanglaAiSettings.writeRewriteEnabled(app, true);
            RamblerBanglaAiSettings.writeSmartRepliesEnabled(app, true);
            hub.refreshUiForTesting(true);
            ShadowLooper.idleMainLooper();
            String updatedHubText = collectAllText(hub.findViewById(android.R.id.content));
            assertTrue(updatedHubText.contains("2 active"));
        } finally {
            RamblerEnhancementsSettings.setOfflineVoiceEnabledForTesting(null);
            ctrl.pause().stop().destroy();
        }
    }

    @Test
    public void banglaAiSectionAllTogglesDefaultOffSubControlsAndProfileInspectorDialogsWork() {
        Intent intent = new Intent(app, RamblerEnhancementsActivity.class)
                .putExtra(RamblerEnhancementsActivity.EXTRA_SECTION,
                        RamblerEnhancementsActivity.SECTION_BANGLA_AI);
        ActivityController<RamblerEnhancementsActivity> ctrl =
                Robolectric.buildActivity(RamblerEnhancementsActivity.class, intent).setup();
        try {
            RamblerEnhancementsActivity act = ctrl.get();
            ShadowLooper.idleMainLooper();
            View root = act.findViewById(android.R.id.content);
            String initialText = collectAllText(root);
            assertTrue(initialText.contains("100% local on-device"));
            assertTrue(initialText.contains("Strictly opt-in"));

            List<Switch> initialSwitches = collectSwitches(root);
            assertEquals(4, initialSwitches.size());
            for (Switch sw : initialSwitches) {
                assertFalse("All 4 main Bangla AI toggles must default OFF", sw.isChecked());
            }

            int minTouchPx = RamblerUiFactory.dp(act, 48);
            View viewPhrasesBtn = root.findViewWithTag(RamblerBanglaAiSection.TAG_VIEW_PHRASES_BTN);
            View resetProfileBtn = root.findViewWithTag(RamblerBanglaAiSection.TAG_RESET_PROFILE_BTN);
            assertNotNull(viewPhrasesBtn);
            assertNotNull(resetProfileBtn);
            assertTrue(viewPhrasesBtn.getMinimumHeight() >= minTouchPx);
            assertTrue(resetProfileBtn.getMinimumHeight() >= minTouchPx);
            assertNotNull(viewPhrasesBtn.getContentDescription());
            assertNotNull(resetProfileBtn.getContentDescription());

            // Enable all 4 toggles via UI row clicks
            toggleRowByTitle(root, "Offline Bangla Rewrite & Summarize");
            ShadowLooper.idleMainLooper();
            assertTrue(RamblerBanglaAiSettings.readRewriteEnabled(act));
            String afterRewriteText = collectAllText(act.findViewById(android.R.id.content));
            assertTrue(afterRewriteText.contains("Default rewrite mode"));
            assertTrue(afterRewriteText.contains("Show Bangla AI toolbar button"));

            toggleRowByTitle(act.findViewById(android.R.id.content),
                    "Bangla Smart Replies (Short / Polite / Formal)");
            ShadowLooper.idleMainLooper();
            assertTrue(RamblerBanglaAiSettings.readSmartRepliesEnabled(act));
            Switch clipboardSwitch = findSwitchForRowText(
                    act.findViewById(android.R.id.content), "Use safe clipboard text as reply prompt");
            assertNotNull(clipboardSwitch);
            assertFalse("Safe clipboard reply context must default OFF", clipboardSwitch.isChecked());

            toggleRowByTitle(act.findViewById(android.R.id.content),
                    "Context-Aware Bangla Suggestions");
            ShadowLooper.idleMainLooper();
            assertTrue(RamblerBanglaAiSettings.readContextSuggestionsEnabled(act));
            assertTrue(collectAllText(act.findViewById(android.R.id.content))
                    .contains("Prioritize Bangla context chips"));

            toggleRowByTitle(act.findViewById(android.R.id.content),
                    "Personal Writing-Style Learning");
            ShadowLooper.idleMainLooper();
            assertTrue(RamblerBanglaAiSettings.readStyleLearningEnabled(act));

            // Observe 3 formal Bangla sentences to promote a phrase and populate profile metrics
            EditorInfo normalEditor = new EditorInfo();
            normalEditor.inputType = InputType.TYPE_CLASS_TEXT;
            for (int i = 0; i < RamblerWritingStyleStore.PROMOTION_THRESHOLD; i++) {
                RamblerWritingStyleStore.observeTextNow(
                        act, normalEditor, "আপনি কেমন আছেন, একটু জানাবেন।");
            }
            RamblerWritingStyleStore.StyleSnapshot populated = RamblerWritingStyleStore.snapshot(act);
            assertTrue(populated.hasData());
            assertFalse("Expected promoted phrase after 3 observations",
                    populated.promotedPhrases.isEmpty());
            int initialPhraseCount = populated.promotedPhrases.size();
            String promotedPhrase = populated.promotedPhrases.get(0).phrase;

            act.refreshUiForTesting(true);
            ShadowLooper.idleMainLooper();
            View profileCard = act.findViewById(android.R.id.content)
                    .findViewWithTag(RamblerBanglaAiSection.TAG_PROFILE_CARD);
            assertNotNull(profileCard);
            String profileText = collectAllText(profileCard);
            assertTrue(profileText.contains("3 samples"));
            assertTrue(profileText.contains("Dari"));

            // View & remove phrases dialog
            act.findViewById(android.R.id.content)
                    .findViewWithTag(RamblerBanglaAiSection.TAG_VIEW_PHRASES_BTN)
                    .performClick();
            ShadowLooper.idleMainLooper();
            AlertDialog phrasesDialog = ShadowAlertDialog.getLatestAlertDialog();
            assertNotNull(phrasesDialog);
            assertTrue(phrasesDialog.isShowing());
            View dialogRoot = phrasesDialog.findViewById(android.R.id.content);
            assertNotNull(dialogRoot);
            assertTrue(collectAllText(dialogRoot).contains(promotedPhrase));

            TextView removeBtn = findTextViewByExactText(dialogRoot, "Remove");
            assertNotNull(removeBtn);
            assertTrue(removeBtn.getMinimumHeight() >= minTouchPx);
            assertNotNull(removeBtn.getContentDescription());
            assertTrue(((View) removeBtn.getParent()).getMinimumHeight() >= minTouchPx);
            removeBtn.performClick();
            ShadowLooper.idleMainLooper();
            RamblerWritingStyleStore.StyleSnapshot afterOneRemove = RamblerWritingStyleStore.snapshot(act);
            assertEquals(initialPhraseCount - 1, afterOneRemove.promotedPhrases.size());
            for (RamblerWritingStyleStore.PhraseEntry entry : afterOneRemove.promotedPhrases) {
                assertNotEquals(promotedPhrase, entry.phrase);
            }
            for (int i = 0; i < initialPhraseCount + 2; i++) {
                TextView nextRemove = findTextViewByExactText(dialogRoot, "Remove");
                if (nextRemove == null) break;
                nextRemove.performClick();
                ShadowLooper.idleMainLooper();
            }
            assertTrue(RamblerWritingStyleStore.snapshot(act).promotedPhrases.isEmpty());
            assertTrue(collectAllText(dialogRoot).contains("No promoted phrases learned yet"));
            phrasesDialog.dismiss();

            // Reset writing profile confirmation dialog
            act.findViewById(android.R.id.content)
                    .findViewWithTag(RamblerBanglaAiSection.TAG_RESET_PROFILE_BTN)
                    .performClick();
            ShadowLooper.idleMainLooper();
            AlertDialog resetDialog = ShadowAlertDialog.getLatestAlertDialog();
            assertNotNull(resetDialog);
            assertTrue(resetDialog.isShowing());
            Button confirmReset = resetDialog.getButton(AlertDialog.BUTTON_POSITIVE);
            assertNotNull(confirmReset);
            confirmReset.performClick();
            ShadowLooper.idleMainLooper();
            assertFalse(RamblerWritingStyleStore.snapshot(act).hasData());
            assertTrue("Feature toggles must stay intact after profile reset",
                    RamblerBanglaAiSettings.readStyleLearningEnabled(act));
        } finally {
            ctrl.pause().stop().destroy();
        }
    }

    // -------------------------------------------------------------------------
    // 2. RamblerBanglaAiSheet In-IME Overlay Sheet
    // -------------------------------------------------------------------------

    @Test
    public void banglaAiSheetFailsClosedOnPasswordAndIncognitoWithoutReadingOrMutating() {
        FakeBundle bundle = new FakeBundle();
        RecordingInputConnection ic = new RecordingInputConnection(app);
        ic.before = "secret123";
        FakeImeService ime = new FakeImeService(app, bundle, ic);

        EditorInfo pwd = new EditorInfo();
        pwd.inputType = InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD;
        ime.editorInfo = pwd;
        assertFalse(RamblerBanglaAiSheet.show(ime));
        assertFalse(RamblerBanglaAiSheet.isShowing());
        assertEquals(0, ic.readCalls);
        assertEquals(0, ic.mutateCalls);
        assertEquals("On-Device Bangla AI disabled in password/incognito fields",
                ShadowToast.getTextOfLatestToast());

        ShadowToast.reset();
        EditorInfo incognito = new EditorInfo();
        incognito.inputType = InputType.TYPE_CLASS_TEXT;
        incognito.imeOptions = EditorInfo.IME_FLAG_NO_PERSONALIZED_LEARNING;
        ime.editorInfo = incognito;
        assertFalse(RamblerBanglaAiSheet.show(ime));
        assertFalse(RamblerBanglaAiSheet.isShowing());
        assertEquals(0, ic.readCalls);
        assertEquals(0, ic.mutateCalls);
        assertFalse(RamblerBanglaAiSheet.replaceTargetText(ime, 3, "foo", "123"));
        assertEquals("secret123", ic.before);
    }

    @Test
    public void banglaAiSheetShowsPreviewReplacesSelectionAndArmsStripUndoAndSmartReplies() {
        FakeBundle bundle = new FakeBundle();
        RecordingInputConnection ic = new RecordingInputConnection(app);
        ic.before = "আমি আসছি ";
        ic.selected = "তুমি কেমন আছো .";
        FakeImeService ime = new FakeImeService(app, bundle, ic);
        EditorInfo editor = new EditorInfo();
        editor.packageName = "com.example.chat";
        editor.fieldId = 101;
        editor.inputType = InputType.TYPE_CLASS_TEXT;
        ime.editorInfo = editor;
        RamblerAtMentionStripRuntime.onInputViewStarted(ime, editor);

        assertTrue(RamblerBanglaAiSheet.toggleFromSecondToolbar(ime));
        assertTrue(RamblerBanglaAiSheet.isShowing());
        View overlay = ime.decorView.findViewWithTag(RamblerBanglaAiSheet.SHEET_OVERLAY_TAG);
        assertNotNull(overlay);

        // Select Formal mode chip and verify preview matches rewrite engine
        View formalChip = overlay.findViewWithTag(
                "bangla_ai_mode_" + RamblerBanglaRewriteEngine.MODE_FORMAL);
        assertNotNull(formalChip);
        formalChip.performClick();
        RamblerBanglaRewriteEngine.RewriteResult expectedFormal =
                RamblerBanglaRewriteEngine.rewrite(
                        app, "তুমি কেমন আছো .", RamblerBanglaRewriteEngine.MODE_FORMAL);
        TextView previewTv = overlay.findViewWithTag(RamblerBanglaAiSheet.TAG_PREVIEW_TEXT);
        assertNotNull(previewTv);
        assertTrue(previewTv.getText().toString().contains(expectedFormal.rewritten));

        // Tap Replace -> atomically commits over selection, dismisses sheet, arms strip undo
        View replaceBtn = overlay.findViewWithTag(RamblerBanglaAiSheet.TAG_REPLACE_BTN);
        assertNotNull(replaceBtn);
        assertTrue(replaceBtn.isEnabled());
        replaceBtn.performClick();
        assertFalse(RamblerBanglaAiSheet.isShowing());
        assertEquals("আমি আসছি " + expectedFormal.rewritten, ic.before);
        assertEquals("", ic.selected);
        RamblerAtMentionStripRuntime.PendingAiRewriteUndo armedUndo =
                RamblerAtMentionStripRuntime.peekAiRewriteUndoForTesting();
        assertNotNull(armedUndo);
        assertEquals("তুমি কেমন আছো .", armedUndo.originalText);
        assertEquals(expectedFormal.rewritten, armedUndo.rewrittenText);

        // Sentence target replacement (no selection) + same-editor-field guard
        ic.before = "প্রথম বাক্য। আমার নাম করিম.";
        RamblerBanglaAiSheet.TargetTextSnapshot sentTarget = RamblerBanglaAiSheet.resolveTargetText(ime);
        assertFalse(sentTarget.fromSelection);
        assertEquals("আমার নাম করিম.", sentTarget.cleanText);
        assertTrue(RamblerBanglaAiSheet.replaceTargetText(
                ime, sentTarget.deleteBefore, "আমার নাম করিম।", sentTarget.originalRaw));
        assertEquals("প্রথম বাক্য। আমার নাম করিম।", ic.before);

        // Changing editor field while sheet is open blocks Replace fail-closed
        ic.before = "তুমি কেমন আছো .";
        assertTrue(RamblerBanglaAiSheet.show(ime));
        EditorInfo otherField = new EditorInfo();
        otherField.packageName = "com.example.other";
        otherField.fieldId = 999;
        otherField.inputType = InputType.TYPE_CLASS_TEXT;
        ime.editorInfo = otherField;
        ime.decorView.findViewWithTag(RamblerBanglaAiSheet.TAG_REPLACE_BTN).performClick();
        assertEquals("তুমি কেমন আছো .", ic.before);
        RamblerBanglaAiSheet.dismiss();
        ime.editorInfo = editor;

        // Opt-in safe clipboard Smart Reply insert in sheet
        ClipboardManager cm = (ClipboardManager) app.getSystemService(Context.CLIPBOARD_SERVICE);
        assertNotNull(cm);
        cm.setPrimaryClip(ClipData.newPlainText("msg", "আজ কখন আসবেন?"));
        ic.before = "";
        RamblerBanglaAiSettings.writeClipboardReplyContextEnabled(app, false);
        assertTrue(RamblerBanglaAiSheet.show(ime));
        EditText replyInput = ime.decorView.findViewWithTag(RamblerBanglaAiSheet.TAG_REPLY_CONTEXT_INPUT);
        assertNotNull(replyInput);
        assertEquals("", replyInput.getText().toString());
        RamblerBanglaAiSheet.dismiss();

        RamblerBanglaAiSettings.writeClipboardReplyContextEnabled(app, true);
        assertTrue(RamblerBanglaAiSheet.show(ime));
        replyInput = ime.decorView.findViewWithTag(RamblerBanglaAiSheet.TAG_REPLY_CONTEXT_INPUT);
        assertEquals("আজ কখন আসবেন?", replyInput.getText().toString());

        ViewGroup replyChipsRow = ime.decorView.findViewWithTag(RamblerBanglaAiSheet.TAG_REPLY_CHIPS_ROW);
        assertNotNull(replyChipsRow);
        assertTrue(replyChipsRow.getChildCount() >= 1);
        List<RamblerBanglaSmartReplyEngine.ReplySuggestion> expectedReplies =
                RamblerBanglaSmartReplyEngine.generateReplies(app, "আজ কখন আসবেন?");
        assertFalse(expectedReplies.isEmpty());
        replyChipsRow.getChildAt(0).performClick();
        assertFalse(RamblerBanglaAiSheet.isShowing());
        assertEquals(expectedReplies.get(0).replyText, ic.before);

        // Settings gear launches SECTION_BANGLA_AI
        assertTrue(RamblerBanglaAiSheet.show(ime));
        ime.decorView.findViewWithTag(RamblerBanglaAiSheet.TAG_SETTINGS_BTN).performClick();
        assertFalse(RamblerBanglaAiSheet.isShowing());
        Intent launched = Shadows.shadowOf(app).getNextStartedActivity();
        assertNotNull(launched);
        assertEquals(RamblerEnhancementsActivity.SECTION_BANGLA_AI,
                launched.getStringExtra(RamblerEnhancementsActivity.EXTRA_SECTION));
    }

    // -------------------------------------------------------------------------
    // 3. RamblerAtMentionStripRuntime Smart Replies, Context Chips & Undo Rewrite
    // -------------------------------------------------------------------------

    @Test
    public void nativeStripSupportsSmartRepliesContextChipsAiRewriteUndoAndFailsClosed() {
        FakeBundle bundle = new FakeBundle();
        FakeDelegate delegate = new FakeDelegate(bundle);
        bundle.onEffectiveTrue = () ->
                RamblerAtMentionStripRuntime.trySupplyNativeCandidatesFromDelegate(delegate, 5);
        RecordingInputConnection ic = new RecordingInputConnection(app);
        FakeImeService ime = new FakeImeService(app, bundle, ic);
        EditorInfo editor = new EditorInfo();
        editor.inputType = InputType.TYPE_CLASS_TEXT;
        ime.editorInfo = editor;
        RamblerAtMentionStripRuntime.onInputViewStarted(ime, editor);

        assertFalse("Default disabled AI features must keep strip inactive when @mentions are off",
                isStripActiveWithoutExistingFeatures());

        // A. Smart Replies on empty field (deleteCount == 0)
        RamblerBanglaAiSettings.writeSmartRepliesEnabled(app, true);
        RamblerBanglaAiSettings.writeStyleLearningEnabled(app, true);
        assertTrue(RamblerAtMentionStripRuntime.isStripFeatureActive(ime));
        ic.before = "";
        assertTrue(RamblerAtMentionStripRuntime.trySupplyNativeCandidatesFromDelegate(delegate, 5));
        assertFalse(bundle.k.s.lastShown.isEmpty());
        FakeCandidate replyCand = (FakeCandidate) bundle.k.s.lastShown.get(0);
        RamblerAtMentionStripRuntime.NativeMentionTag replyTag =
                (RamblerAtMentionStripRuntime.NativeMentionTag) replyCand.m;
        assertTrue(replyTag.isSmartReply);
        String expectedReply = replyTag.commitText;
        assertTrue(RamblerAtMentionStripRuntime.tryHandleNativeCandidateEvent(
                ime, new FakeEvent(new FakeKeyData(
                        RamblerAtMentionStripRuntime.KEYCODE_SELECT_TEXT_CANDIDATE, replyCand))));
        ShadowLooper.idleMainLooper();
        assertEquals(expectedReply, ic.before);

        // B. Context Suggestions: deleteCount == 0 (next-word) and deleteCount > 0 (prefix completion)
        RamblerBanglaAiSettings.writeContextSuggestionsEnabled(app, true);
        ic.before = "আমি ";
        FakeCandidate nextWordCand = new FakeCandidate(
                "ভালো", null,
                RamblerAtMentionStripRuntime.NativeMentionTag.contextSuggestion("ভালো", 0), 1);
        assertTrue(RamblerAtMentionStripRuntime.tryHandleNativeCandidateEvent(
                ime, new FakeEvent(new FakeKeyData(
                        RamblerAtMentionStripRuntime.KEYCODE_SELECT_TEXT_CANDIDATE, nextWordCand))));
        assertEquals("আমি ভালো ", ic.before);
        assertTrue("Backspace must undo deleteCount==0 context suggestion",
                RamblerAtMentionStripRuntime.tryUndoLastSuggestionOnBackspace(ime));
        assertEquals("আমি ", ic.before);

        ic.before = "আমি বা";
        FakeCandidate prefixCand = new FakeCandidate(
                "বাংলাদেশ", null,
                RamblerAtMentionStripRuntime.NativeMentionTag.contextSuggestion("বাংলাদেশ", 2), 1);
        assertTrue(RamblerAtMentionStripRuntime.tryHandleNativeCandidateEvent(
                ime, new FakeEvent(new FakeKeyData(
                        RamblerAtMentionStripRuntime.KEYCODE_SELECT_TEXT_CANDIDATE, prefixCand))));
        assertEquals("আমি বাংলাদেশ ", ic.before);
        assertEquals(2, ic.lastDeletedLeft);
        assertTrue("Backspace must restore prefix for deleteCount>0 context suggestion",
                RamblerAtMentionStripRuntime.tryUndoLastSuggestionOnBackspace(ime));
        assertEquals("আমি বা", ic.before);

        // C. ContextSuggestion via real RamblerBanglaContextSuggester pipeline (next-word + prefix)
        ic.before = "আমি ";
        assertTrue(RamblerBanglaContextSuggester.hasTriggerContext(ic.before));
        assertTrue(RamblerAtMentionStripRuntime.trySupplyNativeCandidatesFromDelegate(delegate, 5));
        assertFalse(bundle.k.s.lastShown.isEmpty());
        FakeCandidate realNextWord = (FakeCandidate) bundle.k.s.lastShown.get(0);
        RamblerAtMentionStripRuntime.NativeMentionTag nextTag =
                (RamblerAtMentionStripRuntime.NativeMentionTag) realNextWord.m;
        assertTrue(nextTag.isContextSuggestion);
        assertEquals(0, nextTag.contextDeleteCount);

        ic.before = "আমি ভা";
        assertTrue(RamblerBanglaContextSuggester.hasTriggerContext(ic.before));
        assertTrue(RamblerAtMentionStripRuntime.trySupplyNativeCandidatesFromDelegate(delegate, 5));
        assertFalse(bundle.k.s.lastShown.isEmpty());
        FakeCandidate realPrefix = (FakeCandidate) bundle.k.s.lastShown.get(0);
        RamblerAtMentionStripRuntime.NativeMentionTag prefixTag =
                (RamblerAtMentionStripRuntime.NativeMentionTag) realPrefix.m;
        assertTrue(prefixTag.isContextSuggestion);
        assertEquals(2, prefixTag.contextDeleteCount);

        // Strip 2.0 priority: @mention overrides Bangla AI context suggestions
        RamblerAtMentionStore.setEnabled(app, true);
        RamblerAtMentionStore.recordToken(app, "@alice");
        ic.before = "আমি @al";
        assertTrue(RamblerAtMentionStripRuntime.trySupplyNativeCandidatesFromDelegate(delegate, 5));
        assertFalse(bundle.k.s.lastShown.isEmpty());
        FakeCandidate mentionCand = (FakeCandidate) bundle.k.s.lastShown.get(0);
        assertEquals("@alice", mentionCand.a.toString());
        assertFalse(((RamblerAtMentionStripRuntime.NativeMentionTag) mentionCand.m).isContextSuggestion);

        // D. AI Rewrite Undo chip (works even when Summarize shortened text below 0.45 ratio)
        String longOrig = "আজকে সকাল দশটায় ঢাকা অফিসে খুব জরুরি একটি মিটিং আছে এবং সবার উপস্থিত থাকা দরকার।";
        String shortSum = "আজ ১০টায় জরুরি মিটিং।";
        ic.before = "নোট: " + shortSum;
        RamblerAtMentionStripRuntime.onAiRewriteCommitted(ime, longOrig, shortSum);
        ShadowLooper.idleMainLooper();
        assertTrue(RamblerAtMentionStripRuntime.trySupplyNativeCandidatesFromDelegate(delegate, 5));
        assertEquals(1, bundle.k.s.lastShown.size());
        FakeCandidate undoCand = (FakeCandidate) bundle.k.s.lastShown.get(0);
        assertEquals("\u21BA Undo rewrite", undoCand.a.toString());
        assertTrue(((RamblerAtMentionStripRuntime.NativeMentionTag) undoCand.m).isAiRewriteUndo);

        assertTrue(RamblerAtMentionStripRuntime.tryHandleNativeCandidateEvent(
                ime, new FakeEvent(new FakeKeyData(
                        RamblerAtMentionStripRuntime.KEYCODE_SELECT_TEXT_CANDIDATE, undoCand))));
        assertEquals("নোট: " + longOrig, ic.before);
        assertNull(RamblerAtMentionStripRuntime.peekAiRewriteUndoForTesting());

        // E. Keypress & lifecycle clear activeAiRewriteUndo
        RamblerAtMentionStripRuntime.onAiRewriteCommitted(ime, "orig", "rew");
        assertNotNull(RamblerAtMentionStripRuntime.peekAiRewriteUndoForTesting());
        RamblerAtMentionStripRuntime.onNonShiftKeyPressed(ime, 32);
        assertNull(RamblerAtMentionStripRuntime.peekAiRewriteUndoForTesting());

        RamblerAtMentionStripRuntime.onAiRewriteCommitted(ime, "orig", "rew");
        RamblerAtMentionStripRuntime.onInputViewFinished(ime);
        assertNull(RamblerAtMentionStripRuntime.peekAiRewriteUndoForTesting());

        RamblerAtMentionStripRuntime.onAiRewriteCommitted(ime, "orig", "rew");
        RamblerAtMentionStripRuntime.onInputViewStarted(ime, editor);
        assertNull(RamblerAtMentionStripRuntime.peekAiRewriteUndoForTesting());

        // F. Password/Incognito fails closed
        EditorInfo pwd = new EditorInfo();
        pwd.inputType = InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD;
        ime.editorInfo = pwd;
        RamblerAtMentionStripRuntime.onInputViewStarted(ime, pwd);
        assertFalse(RamblerAtMentionStripRuntime.trySupplyNativeCandidatesFromDelegate(delegate, 5));
        assertNull(RamblerAtMentionStripRuntime.resolveBanglaAiStripCandidates(
                ime, "", 3, false, true));
    }

    private boolean isStripActiveWithoutExistingFeatures() {
        RamblerAtMentionStore.setEnabled(app, false);
        SharedPreferences prefs = RamblerEnhancementsSettings.preferencesOrNull(app);
        if (prefs != null) {
            prefs.edit().putBoolean(RamblerSwiftKeyShortcutsStore.PREF_KEY_SWIFTKEY_ENABLED, false).commit();
        }
        return RamblerAtMentionStripRuntime.isStripFeatureActive(app);
    }

    // -------------------------------------------------------------------------
    // 4. Toolbar Access Point & Backup Exclusion
    // -------------------------------------------------------------------------

    @Test
    public void toolbarAccessPointPreservesFourAndFiveArgOverloadsAndSupportsBanglaAi() {
        List<String> fourArg = RamblerToolbarAccessPoint.updateCatalogTokens(
                List.of("clipboard"), true, true, true);
        assertEquals(Arrays.asList(
                "clipboard",
                RamblerToolbarAccessPoint.TOKEN,
                RamblerToolbarAccessPoint.VOICE_ORB_TOKEN), fourArg);

        List<String> fiveArg = RamblerToolbarAccessPoint.updateCatalogTokens(
                List.of("clipboard"), true, true, true, true);
        assertEquals(Arrays.asList(
                "clipboard",
                RamblerToolbarAccessPoint.TOKEN,
                RamblerToolbarAccessPoint.VOICE_ORB_TOKEN,
                RamblerToolbarAccessPoint.VOICE_TRANSLATE_TOKEN), fiveArg);

        List<String> sixArgAdded = RamblerToolbarAccessPoint.updateCatalogTokens(
                List.of("clipboard"), true, false, false, true, true);
        assertEquals(Arrays.asList(
                "clipboard",
                RamblerToolbarAccessPoint.TOKEN,
                RamblerToolbarAccessPoint.BANGLA_AI_TOKEN), sixArgAdded);

        List<String> sixArgRemoved = RamblerToolbarAccessPoint.updateCatalogTokens(
                Arrays.asList("clipboard", RamblerToolbarAccessPoint.BANGLA_AI_TOKEN),
                false, false, false, false, true);
        assertEquals(List.of("clipboard"), sixArgRemoved);

        assertFalse(RamblerToolbarAccessPoint.shouldIncludeBanglaAi(app));
        RamblerBanglaAiSettings.writeRewriteEnabled(app, true);
        assertTrue(RamblerToolbarAccessPoint.shouldIncludeBanglaAi(app));
        RamblerBanglaAiSettings.writeShowToolbarButton(app, false);
        assertFalse(RamblerToolbarAccessPoint.shouldIncludeBanglaAi(app));

        assertNotNull(RamblerToolbarAccessPoint.createBanglaAiIcon(app));
    }

    @Test
    public void backupExportsAndRestoresBanglaAiTogglesWhileStrictlyExcludingWritingStyleProfile()
            throws Exception {
        RamblerBanglaAiSettings.writeRewriteEnabled(app, true);
        RamblerBanglaAiSettings.writeSmartRepliesEnabled(app, true);
        RamblerBanglaAiSettings.writeContextSuggestionsEnabled(app, true);
        RamblerBanglaAiSettings.writeStyleLearningEnabled(app, true);
        RamblerBanglaAiSettings.writeShowToolbarButton(app, false);
        RamblerBanglaAiSettings.writeClipboardReplyContextEnabled(app, true);
        RamblerBanglaAiSettings.writePrioritizeContextChips(app, true);
        RamblerBanglaAiSettings.writePreferredRewriteMode(app, RamblerBanglaRewriteEngine.MODE_FORMAL);

        EditorInfo editor = new EditorInfo();
        editor.inputType = InputType.TYPE_CLASS_TEXT;
        for (int i = 0; i < RamblerWritingStyleStore.PROMOTION_THRESHOLD; i++) {
            RamblerWritingStyleStore.observeTextNow(
                    app, editor, "গোপন বাক্যাংশ এখানে থাকুক।");
        }
        assertTrue(RamblerWritingStyleStore.snapshot(app).hasData());

        String exported = RamblerBackupManager.exportJson(app);
        assertFalse("Learned writing phrases must NEVER appear in JSON backups",
                exported.contains("গোপন বাক্যাংশ"));
        assertFalse("Style profile storage key must NEVER appear in JSON backups",
                exported.contains(RamblerWritingStyleStore.PREF_KEY_STYLE_JSON));

        JSONObject root = new JSONObject(exported);
        JSONObject banglaAi = root.optJSONObject("banglaAi");
        assertNotNull(banglaAi);
        assertTrue(banglaAi.getBoolean("rewriteEnabled"));
        assertTrue(banglaAi.getBoolean("smartRepliesEnabled"));
        assertTrue(banglaAi.getBoolean("contextSuggestionsEnabled"));
        assertTrue(banglaAi.getBoolean("styleLearningEnabled"));
        assertFalse(banglaAi.getBoolean("showToolbarButton"));
        assertTrue(banglaAi.getBoolean("clipboardReplyContextEnabled"));
        assertTrue(banglaAi.getBoolean("prioritizeContextChips"));
        assertEquals(RamblerBanglaRewriteEngine.MODE_FORMAL,
                banglaAi.getString("preferredRewriteMode"));

        clearAllPreferences();
        RamblerWritingStyleStore.resetAll(app);
        assertFalse(RamblerBanglaAiSettings.readRewriteEnabled(app));
        assertFalse(RamblerWritingStyleStore.snapshot(app).hasData());

        RamblerBackupManager.ImportResult res = RamblerBackupManager.importJson(app, exported);
        assertTrue(res.message, res.success);
        RamblerBanglaAiSettings.Snapshot restored = RamblerBanglaAiSettings.snapshot(app);
        assertTrue(restored.rewriteEnabled);
        assertTrue(restored.smartRepliesEnabled);
        assertTrue(restored.contextSuggestionsEnabled);
        assertTrue(restored.styleLearningEnabled);
        assertFalse(restored.showToolbarButton);
        assertTrue(restored.clipboardReplyContextEnabled);
        assertTrue(restored.prioritizeContextChips);
        assertEquals(RamblerBanglaRewriteEngine.MODE_FORMAL, restored.preferredRewriteMode);
        assertFalse("Backup import must keep writing profile empty",
                RamblerWritingStyleStore.snapshot(app).hasData());
    }

    // -------------------------------------------------------------------------
    // View Hierarchy Helpers
    // -------------------------------------------------------------------------

    private static String collectAllText(View view) {
        if (view == null) return "";
        StringBuilder sb = new StringBuilder();
        collectTextRecursive(view, sb);
        return sb.toString();
    }

    private static void collectTextRecursive(View view, StringBuilder sb) {
        if (view instanceof TextView tv && tv.getText() != null) {
            sb.append(tv.getText()).append('\n');
        }
        if (view instanceof ViewGroup vg) {
            for (int i = 0; i < vg.getChildCount(); i++) {
                collectTextRecursive(vg.getChildAt(i), sb);
            }
        }
    }

    private static List<Switch> collectSwitches(View view) {
        List<Switch> out = new ArrayList<>();
        collectSwitchesRecursive(view, out);
        return out;
    }

    private static void collectSwitchesRecursive(View view, List<Switch> out) {
        if (view instanceof Switch sw) {
            out.add(sw);
        }
        if (view instanceof ViewGroup vg) {
            for (int i = 0; i < vg.getChildCount(); i++) {
                collectSwitchesRecursive(vg.getChildAt(i), out);
            }
        }
    }

    private static Switch findSwitchForRowText(View root, String title) {
        if (!(root instanceof ViewGroup vg)) return null;
        for (int i = 0; i < vg.getChildCount(); i++) {
            View child = vg.getChildAt(i);
            if (child instanceof ViewGroup row && collectAllText(row).contains(title)) {
                List<Switch> switches = collectSwitches(row);
                if (switches.size() == 1) return switches.get(0);
            }
            Switch nested = findSwitchForRowText(child, title);
            if (nested != null) return nested;
        }
        return null;
    }

    private static void toggleRowByTitle(View root, String title) {
        Switch sw = findSwitchForRowText(root, title);
        assertNotNull("Missing switch row: " + title, sw);
        ((View) sw.getParent().getParent()).performClick();
    }

    private static TextView findTextViewByExactText(View root, String text) {
        if (root instanceof TextView tv && tv.getText() != null && text.equals(tv.getText().toString())) {
            return tv;
        }
        if (root instanceof ViewGroup vg) {
            for (int i = 0; i < vg.getChildCount(); i++) {
                TextView found = findTextViewByExactText(vg.getChildAt(i), text);
                if (found != null) return found;
            }
        }
        return null;
    }
}
