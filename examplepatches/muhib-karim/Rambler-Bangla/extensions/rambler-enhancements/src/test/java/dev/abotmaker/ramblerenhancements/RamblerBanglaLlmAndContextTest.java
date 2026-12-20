/*
 * Robolectric tests for optional on-device Bangla LLM (llama.cpp / Qwen3 GGUF),
 * TX_LLM_GENERATE Binder IPC, NotificationListener / Accessibility context services,
 * smart-reply context priority, and default-OFF Bangla AI UI cards.
 *
 * Copyright (C) 2026 muhib-karim & Rambler Bangla contributors
 * Licensed under the GNU General Public License v3.0. See LICENSE and ATTRIBUTION.md.
 */
package dev.abotmaker.ramblerenhancements;

import static org.junit.Assert.*;

import android.app.Application;
import android.content.*;
import android.os.*;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.widget.Switch;
import com.akshaykadam.pixelboard.extension.rambler.GboardRamblerBanglaLM;
import dev.abotmaker.ramblerenhancements.RamblerDirectAsrModelManager.ModelPackDescriptor;

import org.junit.*;
import org.junit.runner.RunWith;
import org.robolectric.*;
import org.robolectric.android.controller.ActivityController;
import org.robolectric.annotation.*;

import java.text.Normalizer;
import java.util.*;
import java.util.concurrent.atomic.AtomicReference;
import java.util.regex.Pattern;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 33, manifest = Config.NONE)
@ConscryptMode(ConscryptMode.Mode.OFF)
public final class RamblerBanglaLlmAndContextTest {
    private static final Pattern SHA256_HEX = Pattern.compile("^[0-9a-f]{64}$");
    private static final String CHAT_PKG = "com.whatsapp";
    private static final String BKASH_PKG = "com.bKash.customerapp";
    private static final String NAGAD_PKG = "com.konasl.nagad";
    private static final long TEN_MIN_MS = 10L * 60_000L;
    private static final long FIVE_MIN_MS = 5L * 60_000L;

    private Application app;

    @Before
    public void setUp() {
        app = RuntimeEnvironment.getApplication();
        clearState();
    }

    @After
    public void tearDown() {
        clearState();
    }

    private void clearState() {
        RamblerTestFixtures.resetAllRuntimes(app);
        RamblerEnhancementsSettings.writeAutoCheckUpdates(app, false);
        for (SharedPreferences p : new SharedPreferences[]{
                RamblerEnhancementsSettings.preferencesOrNull(app),
                RamblerEnhancementsSettings.preferencesCredentialOnlyOrNull(app)
        }) {
            if (p != null) p.edit().clear().commit();
        }
        RamblerBanglaNotificationListenerService.clearAll();
        RamblerBanglaContextAccessibilityService.clearAll();
        ClipboardManager cm = (ClipboardManager) app.getSystemService(Context.CLIPBOARD_SERVICE);
        if (cm != null) {
            try { cm.clearPrimaryClip(); } catch (Throwable ignored) {}
        }
    }

    @Test
    public void offlineLlmCatalogHasTwoPinnedPacksAndKeepsThreeVisibleSpeechPacks() {
        assertEquals("hex_llama_cpp", RamblerOfflineModelCatalog.ENGINE_TYPE_HEX_LLM);
        assertEquals("bangla-llm-qwen3-0.6b-q4km", RamblerOfflineModelCatalog.PACK_LLM_QWEN3_06B);
        assertEquals("bangla-llm-qwen3-1.7b-q4km", RamblerOfflineModelCatalog.PACK_LLM_QWEN3_17B);

        List<ModelPackDescriptor> llmPacks = RamblerOfflineModelCatalog.getOfflineLlmPacks();
        assertEquals(2, llmPacks.size());
        assertEquals(3, RamblerOfflineModelCatalog.getVisibleOfflineVoicePacks().size());

        ModelPackDescriptor p06 = null, p17 = null;
        for (ModelPackDescriptor p : llmPacks) {
            assertEquals(RamblerOfflineModelCatalog.ENGINE_TYPE_HEX_LLM, p.engineType);
            assertTrue("Expected https download URL for " + p.id, p.downloadUrl != null && p.downloadUrl.startsWith("https://"));
            assertTrue("Expected 64-char lowercase SHA-256 for " + p.id, p.sha256 != null && SHA256_HEX.matcher(p.sha256).matches());
            assertTrue("Expected positive pinned size for " + p.id, p.sizeBytes > 0L);
            if (RamblerOfflineModelCatalog.PACK_LLM_QWEN3_06B.equals(p.id)) p06 = p;
            else if (RamblerOfflineModelCatalog.PACK_LLM_QWEN3_17B.equals(p.id)) p17 = p;
        }
        assertNotNull(p06);
        assertNotNull(p17);
        assertEquals(396_705_472L, p06.sizeBytes);
        assertEquals(1_107_409_472L, p17.sizeBytes);
        assertEquals(2048, p06.minRamMb);
        assertEquals(4096, p17.minRamMb);
        assertTrue("Expected 1.7B pack to be larger than 0.6B pack", p17.sizeBytes > p06.sizeBytes);

        assertTrue(RamblerOfflineModelCatalog.fitsDeviceRam(p06, p06.minRamMb));
        assertFalse(RamblerOfflineModelCatalog.fitsDeviceRam(p06, p06.minRamMb - 1L));
        assertTrue(RamblerOfflineModelCatalog.fitsDeviceRam(p17, p17.minRamMb));
        assertFalse(RamblerOfflineModelCatalog.fitsDeviceRam(p17, p17.minRamMb - 1L));
        assertTrue(RamblerOfflineModelCatalog.fitsDeviceRam(p06, 0L));
        assertFalse(RamblerOfflineModelCatalog.fitsDeviceRam(null, 4096L));

        assertNull(RamblerOfflineModelCatalog.resolveInstalledLlmPack(app, RamblerOfflineModelCatalog.PACK_LLM_QWEN3_06B));
        assertEquals(RamblerOfflineModelCatalog.PACK_LLM_QWEN3_06B, RamblerBanglaAiSettings.DEFAULT_LLM_PACK_ID);
        assertEquals(RamblerOfflineModelCatalog.PACK_LLM_QWEN3_17B, RamblerBanglaAiSettings.normalizeLlmPackId("bangla-llm-qwen25-1.5b-q4km"));
        assertEquals(RamblerOfflineModelCatalog.PACK_LLM_QWEN3_17B, RamblerBanglaAiSettings.normalizeLlmPackId(RamblerOfflineModelCatalog.PACK_LLM_QWEN3_17B));
        assertEquals(RamblerOfflineModelCatalog.PACK_LLM_QWEN3_06B, RamblerBanglaAiSettings.normalizeLlmPackId("bangla-llm-qwen25-0.5b-q4km"));
        assertEquals(RamblerOfflineModelCatalog.PACK_LLM_QWEN3_06B, RamblerBanglaAiSettings.normalizeLlmPackId("unknown-pack"));
        assertEquals(RamblerOfflineModelCatalog.PACK_LLM_QWEN3_06B, RamblerBanglaAiSettings.normalizeLlmPackId(null));
    }

    @Test
    public void llmEngineBuildsChatMlPromptAndSanitizesOutputPreservingBengaliNfc() {
        String prompt = RamblerBanglaLlmEngine.buildChatMlPrompt("আপনি একজন বাংলা সহকারী।", "তুমি কেমন আছো?");
        assertTrue(prompt.contains("<|im_start|>system"));
        assertTrue(prompt.contains("আপনি একজন বাংলা সহকারী।"));
        assertTrue(prompt.contains("<|im_start|>user"));
        assertTrue(prompt.contains("তুমি কেমন আছো?"));
        assertTrue(prompt.contains("<|im_end|>"));
        assertTrue(prompt.contains("<|im_start|>assistant"));

        String expectedNfc = Normalizer.normalize("আমি বাংলায় কথা বলছি।", Normalizer.Form.NFC);
        String nfdBody = Normalizer.normalize(expectedNfc, Normalizer.Form.NFD);
        String dirty = "<think>internal reasoning</think>\n  " + nfdBody + "<|im_end|><|endoftext|>  ";
        String cleaned = RamblerBanglaLlmEngine.sanitizeOutput(dirty);
        assertEquals(expectedNfc, cleaned);
        assertFalse(cleaned.contains("<think>") || cleaned.contains("internal reasoning") || cleaned.contains("<|im_end|>") || cleaned.contains("<|endoftext|>"));
        assertEquals("", RamblerBanglaLlmEngine.sanitizeOutput(null));
    }

    @Test
    public void binderProtocolRoundTripsLlmGenerateTransaction() throws RemoteException {
        assertTrue(RamblerOfflineIpc.TX_LLM_GENERATE >= IBinder.FIRST_CALL_TRANSACTION);
        AtomicReference<String> captured = new AtomicReference<>("");
        Binder server = RamblerOfflineIpc.createServerBinder(new RamblerOfflineIpc.ServiceHandler() {
            @Override public String onPing() { return "{\"ok\":true,\"hexLlmAvailable\":true}"; }
            @Override public void onBeginAudio(String s) {}
            @Override public void onAppendAudio(String s, byte[] p) {}
            @Override public String onTranscribe(String s, String p, String l, boolean pa, boolean v) { return ""; }
            @Override public void onEndAudio(String s) {}
            @Override public void onUnloadIdle() {}
            @Override public String onTranslateOffline(String p, String t, String s, String d) { return ""; }
            @Override
            public String onLlmGenerate(String packId, String sysPrompt, String userPrompt, int maxTokens, float temperature) {
                if ("fail".equals(packId)) throw new IllegalStateException("LLM missing");
                String summary = packId + "|" + sysPrompt + "|" + userPrompt + "|" + maxTokens + "|" + temperature;
                captured.set(summary);
                return "আপনি কেমন আছেন?";
            }
        });

        String out = RamblerOfflineIpc.generateLlm(server, RamblerOfflineModelCatalog.PACK_LLM_QWEN3_06B, "sys", "usr", 128, 0.25f);
        assertEquals("আপনি কেমন আছেন?", out);
        assertEquals(RamblerOfflineModelCatalog.PACK_LLM_QWEN3_06B + "|sys|usr|128|0.25", captured.get());

        boolean threw = false;
        try {
            RamblerOfflineIpc.generateLlm(server, "fail", "sys", "usr", 32, 0.1f);
        } catch (RuntimeException expected) {
            threw = expected.getMessage() != null && expected.getMessage().contains("LLM missing");
        }
        assertTrue(threw);
    }

    @Test
    public void notificationListenerEnforcesToggleSensitivityOtpTtlAndClearAll() {
        long now = System.currentTimeMillis();

        // Toggle OFF -> nothing captured.
        RamblerBanglaAiSettings.writeNotificationContextEnabled(app, false);
        RamblerBanglaNotificationListenerService.handleNotificationRecord(app, CHAT_PKG, false, false, "আজকে কখন মিটিং হবে?", now);
        assertEquals("", RamblerBanglaNotificationListenerService.getRecentIncomingMessage(app, CHAT_PKG));

        // Toggle ON -> captures normal Bangla chat message.
        RamblerBanglaAiSettings.writeNotificationContextEnabled(app, true);
        RamblerBanglaNotificationListenerService.handleNotificationRecord(app, CHAT_PKG, false, false, "আজকে কখন মিটিং হবে?", now);
        assertEquals("আজকে কখন মিটিং হবে?", RamblerBanglaNotificationListenerService.getRecentIncomingMessage(app, CHAT_PKG));

        // Android 15 OS-redacted placeholders and raw OTPs must be ignored without overwriting safe cached chat text.
        for (String ignored : Arrays.asList(
                "Sensitive notification content hidden",
                "Sensitive notification content hidden.",
                "Contents hidden",
                "Your OTP is 482910")) {
            assertFalse("Should ignore redacted/OTP text: " + ignored,
                    RamblerBanglaNotificationListenerService.handleNotificationRecord(app, CHAT_PKG, false, false, ignored, now + 1000L));
            assertEquals("Should preserve prior Bangla chat text after: " + ignored,
                    "আজকে কখন মিটিং হবে?", RamblerBanglaNotificationListenerService.getRecentIncomingMessage(app, CHAT_PKG));
        }

        // Ongoing, group summary, own package, banking apps, OTP/password/card rejected.
        RamblerBanglaNotificationListenerService.clearAll();
        RamblerBanglaNotificationListenerService.handleNotificationRecord(app, CHAT_PKG, true, false, "চলমান নোটিফিকেশন", now);
        assertEquals("", RamblerBanglaNotificationListenerService.getRecentIncomingMessage(app, CHAT_PKG));
        RamblerBanglaNotificationListenerService.handleNotificationRecord(app, CHAT_PKG, false, true, "গ্রুপ সারাংশ", now);
        assertEquals("", RamblerBanglaNotificationListenerService.getRecentIncomingMessage(app, CHAT_PKG));
        RamblerBanglaNotificationListenerService.handleNotificationRecord(app, app.getPackageName(), false, false, "নিজের অ্যাপ", now);
        assertEquals("", RamblerBanglaNotificationListenerService.getRecentIncomingMessage(app, app.getPackageName()));

        assertTrue(RamblerBanglaNotificationListenerService.isSensitivePackage(BKASH_PKG));
        assertTrue(RamblerBanglaNotificationListenerService.isSensitivePackage(NAGAD_PKG));
        RamblerBanglaNotificationListenerService.handleNotificationRecord(app, BKASH_PKG, false, false, "ব্যালেন্স ৫০০ টাকা", now);
        RamblerBanglaNotificationListenerService.handleNotificationRecord(app, NAGAD_PKG, false, false, "নগদ বার্তা", now);
        assertEquals("", RamblerBanglaNotificationListenerService.getRecentIncomingMessage(app, BKASH_PKG));
        assertEquals("", RamblerBanglaNotificationListenerService.getRecentIncomingMessage(app, NAGAD_PKG));

        for (String sensitive : Arrays.asList("Your OTP is 482910", "password: secret123", "4111 1111 1111 1111")) {
            RamblerBanglaNotificationListenerService.handleNotificationRecord(app, CHAT_PKG, false, false, sensitive, now);
            assertEquals("Should reject sensitive text: " + sensitive, "",
                    RamblerBanglaNotificationListenerService.getRecentIncomingMessage(app, CHAT_PKG));
        }

        // Expires after 10-min TTL.
        RamblerBanglaNotificationListenerService.handleNotificationRecord(app, CHAT_PKG, false, false, "পুরানো বার্তা", now - TEN_MIN_MS - 5_000L);
        assertEquals("", RamblerBanglaNotificationListenerService.getRecentIncomingMessage(app, CHAT_PKG));

        // clearAll() wipes RAM.
        RamblerBanglaNotificationListenerService.handleNotificationRecord(app, CHAT_PKG, false, false, "নতুন বার্তা", now);
        assertEquals("নতুন বার্তা", RamblerBanglaNotificationListenerService.getRecentIncomingMessage(app, CHAT_PKG));
        RamblerBanglaNotificationListenerService.clearAll();
        assertEquals("", RamblerBanglaNotificationListenerService.getRecentIncomingMessage(app, CHAT_PKG));
    }

    @Test
    public void accessibilityServiceEnforcesToggleSensitivityOtpTtlAndClearAll() {
        long now = System.currentTimeMillis();

        // Toggle OFF -> nothing captured.
        RamblerBanglaAiSettings.writeScreenContextEnabled(app, false);
        RamblerBanglaContextAccessibilityService.recordVisibleSnippets(app, CHAT_PKG, Collections.singletonList("আজকে দেখা হবে"), now);
        assertEquals("", RamblerBanglaContextAccessibilityService.getVisibleAppContext(app, CHAT_PKG));

        // Toggle ON -> captures visible chat snippets.
        RamblerBanglaAiSettings.writeScreenContextEnabled(app, true);
        RamblerBanglaContextAccessibilityService.recordVisibleSnippets(app, CHAT_PKG, Arrays.asList("হ্যালো", "আজকে দেখা হবে"), now);
        assertTrue(RamblerBanglaContextAccessibilityService.getVisibleAppContext(app, CHAT_PKG).contains("আজকে দেখা হবে"));

        // Rejects sensitive/banking packages and OTP text (denylist shared via RamblerBanglaNotificationListenerService).
        RamblerBanglaContextAccessibilityService.clearAll();
        assertTrue(RamblerBanglaNotificationListenerService.isSensitivePackage(BKASH_PKG));
        assertTrue(RamblerBanglaNotificationListenerService.isSensitivePackage(NAGAD_PKG));
        RamblerBanglaContextAccessibilityService.recordVisibleSnippets(app, BKASH_PKG, Collections.singletonList("পিন দিন"), now);
        RamblerBanglaContextAccessibilityService.recordVisibleSnippets(app, NAGAD_PKG, Collections.singletonList("অ্যাকাউন্ট ব্যালেন্স"), now);
        assertEquals("", RamblerBanglaContextAccessibilityService.getVisibleAppContext(app, BKASH_PKG));
        assertEquals("", RamblerBanglaContextAccessibilityService.getVisibleAppContext(app, NAGAD_PKG));
        RamblerBanglaContextAccessibilityService.recordVisibleSnippets(app, CHAT_PKG, Collections.singletonList("Your OTP is 482910"), now);
        assertEquals("", RamblerBanglaContextAccessibilityService.getVisibleAppContext(app, CHAT_PKG));

        // Expires after 5-min TTL.
        RamblerBanglaContextAccessibilityService.recordVisibleSnippets(app, CHAT_PKG, Collections.singletonList("পুরানো স্ক্রিন"), now - FIVE_MIN_MS - 5_000L);
        assertEquals("", RamblerBanglaContextAccessibilityService.getVisibleAppContext(app, CHAT_PKG));

        // clearAll() wipes RAM.
        RamblerBanglaContextAccessibilityService.recordVisibleSnippets(app, CHAT_PKG, Collections.singletonList("নতুন স্ক্রিন"), now);
        assertTrue(RamblerBanglaContextAccessibilityService.getVisibleAppContext(app, CHAT_PKG).contains("নতুন স্ক্রিন"));
        RamblerBanglaContextAccessibilityService.clearAll();
        assertEquals("", RamblerBanglaContextAccessibilityService.getVisibleAppContext(app, CHAT_PKG));
    }

    @Test
    public void smartReplyResolvesBestContextInStrictPriorityOrder() {
        long now = System.currentTimeMillis();
        EditorInfo editor = RamblerTestFixtures.textEditor(CHAT_PKG);
        RamblerBanglaAiSettings.writeClipboardReplyContextEnabled(app, true);
        RamblerBanglaAiSettings.writeNotificationContextEnabled(app, true);
        RamblerBanglaAiSettings.writeScreenContextEnabled(app, true);

        ClipboardManager cm = (ClipboardManager) app.getSystemService(Context.CLIPBOARD_SERVICE);
        assertNotNull(cm);
        cm.setPrimaryClip(ClipData.newPlainText("msg", "ক্লিপবোর্ড বার্তা"));
        RamblerBanglaNotificationListenerService.handleNotificationRecord(app, CHAT_PKG, false, false, "নোটিফিকেশন বার্তা", now);
        RamblerBanglaContextAccessibilityService.recordVisibleSnippets(app, CHAT_PKG, Collections.singletonList("স্ক্রিন বার্তা"), now);

        RamblerBanglaSmartReplyEngine.ContextSource sQuote =
                RamblerBanglaSmartReplyEngine.resolveBestIncomingContext(app, editor, "> উদ্ধৃত বার্তা\n");
        assertEquals("quote", sQuote.source);
        assertEquals("উদ্ধৃত বার্তা", sQuote.text);

        RamblerBanglaSmartReplyEngine.ContextSource sScreen =
                RamblerBanglaSmartReplyEngine.resolveBestIncomingContext(app, editor, "");
        assertEquals("screen", sScreen.source);
        assertTrue(sScreen.text.contains("স্ক্রিন বার্তা"));

        RamblerBanglaContextAccessibilityService.clearAll();
        RamblerBanglaSmartReplyEngine.ContextSource sNotif =
                RamblerBanglaSmartReplyEngine.resolveBestIncomingContext(app, editor, "");
        assertEquals("notification", sNotif.source);
        assertEquals("নোটিফিকেশন বার্তা", sNotif.text);

        RamblerBanglaNotificationListenerService.clearAll();
        RamblerBanglaSmartReplyEngine.ContextSource sClip =
                RamblerBanglaSmartReplyEngine.resolveBestIncomingContext(app, editor, "");
        assertEquals("clipboard", sClip.source);
        assertEquals("ক্লিপবোর্ড বার্তা", sClip.text);

        cm.clearPrimaryClip();
        RamblerBanglaSmartReplyEngine.ContextSource sEmpty =
                RamblerBanglaSmartReplyEngine.resolveBestIncomingContext(app, editor, "");
        assertEquals("", sEmpty.text);

        AtomicReference<List<RamblerBanglaSmartReplyEngine.ReplySuggestion>> replies = new AtomicReference<>();
        RamblerBanglaSmartReplyEngine.generateRepliesWithOptionalLlm(app, "আজকে কখন মিটিং হবে?", replies::set);
        RamblerTestFixtures.idle();
        assertNotNull(replies.get());
        assertEquals(3, replies.get().size());
    }

    @Test
    public void newLlmAndContextSettingsDefaultFalseAndSectionRendersLlmCardsAndWarnings() {
        assertNotNull(RamblerBanglaAiSettings.PREF_KEY_NEURAL_LLM_ENABLED);
        assertNotNull(RamblerBanglaAiSettings.PREF_KEY_LLM_PACK_ID);
        assertNotNull(RamblerBanglaAiSettings.PREF_KEY_NOTIFICATION_CONTEXT_ENABLED);
        assertNotNull(RamblerBanglaAiSettings.PREF_KEY_SCREEN_CONTEXT_ENABLED);

        assertFalse(RamblerBanglaAiSettings.readNeuralLlmEnabled(app));
        assertFalse(RamblerBanglaAiSettings.readNotificationContextEnabled(app));
        assertFalse(RamblerBanglaAiSettings.readScreenContextEnabled(app));

        assertTrue(RamblerBanglaAiSettings.writeNeuralLlmEnabled(app, true));
        assertTrue(RamblerBanglaAiSettings.writePreferredLlmPackId(app, RamblerOfflineModelCatalog.PACK_LLM_QWEN3_06B));
        assertTrue(RamblerBanglaAiSettings.writeNotificationContextEnabled(app, true));
        assertTrue(RamblerBanglaAiSettings.writeScreenContextEnabled(app, true));
        assertTrue(RamblerBanglaAiSettings.readNeuralLlmEnabled(app));
        assertEquals(RamblerOfflineModelCatalog.PACK_LLM_QWEN3_06B, RamblerBanglaAiSettings.readPreferredLlmPackId(app));
        assertTrue(RamblerBanglaAiSettings.readNotificationContextEnabled(app));
        assertTrue(RamblerBanglaAiSettings.readScreenContextEnabled(app));

        // Reset back to default-OFF before checking the rendered UI.
        clearState();
        ActivityController<RamblerEnhancementsActivity> ctrl = Robolectric.buildActivity(
                RamblerEnhancementsActivity.class,
                new Intent(app, RamblerEnhancementsActivity.class)
                        .putExtra(RamblerEnhancementsActivity.EXTRA_SECTION, RamblerEnhancementsActivity.SECTION_BANGLA_AI)
        ).setup();
        try {
            RamblerTestFixtures.idle();
            View root = ctrl.get().findViewById(android.R.id.content);
            for (Switch sw : RamblerTestFixtures.findViews(root, Switch.class)) {
                assertFalse("Expected all Bangla AI switches OFF by default", sw.isChecked());
            }
            View llmToggle = root.findViewWithTag(RamblerBanglaAiSection.TAG_LLM_TOGGLE_ROW);
            assertNotNull("Missing TAG_LLM_TOGGLE_ROW", llmToggle);
            llmToggle.performClick();
            RamblerTestFixtures.idle();
            View ctxToggle = root.findViewWithTag(RamblerBanglaAiSection.TAG_CONTEXT_TOGGLE_ROW);
            assertNotNull("Missing TAG_CONTEXT_TOGGLE_ROW", ctxToggle);
            ctxToggle.performClick();
            RamblerTestFixtures.idle();
            for (Switch sw : RamblerTestFixtures.findViews(root, Switch.class)) {
                assertFalse("Expected all expanded Bangla AI switches OFF by default", sw.isChecked());
            }
            String text = RamblerTestFixtures.collectText(root);
            String lower = text.toLowerCase(Locale.US);
            assertTrue("Missing Qwen3 0.6B card in: " + text, text.contains("Qwen3 0.6B"));
            assertTrue("Missing Qwen3 1.7B card in: " + text, text.contains("Qwen3 1.7B"));
            assertTrue("Missing Restricted Settings tip in: " + text, lower.contains("restricted settings"));
            assertTrue("Missing banking warning text in: " + text,
                    lower.contains("bank") || lower.contains("bkash") || lower.contains("nagad"));
        } finally {
            ctrl.pause().stop().destroy();
        }
    }

    @Test
    public void sensitiveFieldDetectionCoversBankingPackagesAndOtpHintsWithoutFalsePositives() {
        assertFalse(RamblerTextPipeline.isActiveEditorSensitiveOrIncognito());
        assertTrue(RamblerTextPipeline.isSensitiveOrIncognitoField(RamblerTestFixtures.textEditor(BKASH_PKG)));
        assertTrue(RamblerTextPipeline.isSensitiveOrIncognitoField(RamblerTestFixtures.textEditor(NAGAD_PKG)));

        for (String hint : Arrays.asList(
                "Enter OTP", "আপনার ওটিপি", "PIN", "CVV", "2FA code", "One-time passcode", "পাসওয়ার্ড", "ভেরিফিকেশন")) {
            EditorInfo ed = RamblerTestFixtures.textEditor(CHAT_PKG);
            ed.hintText = hint;
            assertTrue("Expected sensitive hint to be rejected: " + hint,
                    RamblerTextPipeline.isSensitiveOrIncognitoField(ed));
        }
        EditorInfo labelEd = RamblerTestFixtures.textEditor(CHAT_PKG);
        labelEd.label = "Enter PIN";
        assertTrue(RamblerTextPipeline.isSensitiveOrIncognitoField(labelEd));

        EditorInfo fieldEd = RamblerTestFixtures.textEditor(CHAT_PKG);
        fieldEd.fieldName = "otp";
        assertTrue(RamblerTextPipeline.isSensitiveOrIncognitoField(fieldEd));

        for (String benign : Arrays.asList("Your opinion", "Shipping address", "Write a message")) {
            EditorInfo ed = RamblerTestFixtures.textEditor(CHAT_PKG);
            ed.hintText = benign;
            assertFalse("Expected benign hint to be accepted: " + benign,
                    RamblerTextPipeline.isSensitiveOrIncognitoField(ed));
            EditorInfo nullPkg = RamblerTestFixtures.textEditor(null);
            nullPkg.hintText = benign;
            assertFalse("Expected benign hint with null package to be accepted: " + benign,
                    RamblerTextPipeline.isSensitiveOrIncognitoField(nullPkg));
        }

        RamblerTextPipeline.onExtensionActivate(null, labelEd);
        assertTrue(RamblerTextPipeline.isActiveEditorSensitiveOrIncognito());
        RamblerTextPipeline.onExtensionActivate(null, RamblerTestFixtures.textEditor(CHAT_PKG));
        assertFalse(RamblerTextPipeline.isActiveEditorSensitiveOrIncognito());
        RamblerTextPipeline.clearActiveEditorInfo();
        assertFalse(RamblerTextPipeline.isActiveEditorSensitiveOrIncognito());
    }

    @Test
    public void accessibilityNoiseAndIncognitoHelpersFilterChromeAndDetectPrivateMode() {
        for (String noisy : Arrays.asList(
                "10:42 AM", "২:৩০", "14:05", "10:42 pm", "Online", "Typing...", "typing",
                "Active now", "Last seen today at 9:00 AM", "Seen", "Delivered", "Sent",
                "Today", "Yesterday", "Message", "Type a message", "Search", "Back",
                "Call", "Video call", "Voice message", "ক", "12345", "...")) {
            assertTrue("Expected noisy UI chrome to be rejected: " + noisy,
                    RamblerBanglaContextAccessibilityService.isNoisyUiChrome(noisy));
        }
        for (String valid : Arrays.asList("আজকে কখন মিটিং হবে?", "আমি পথে আছি", "হ্যাঁ")) {
            assertFalse("Expected chat text to be accepted: " + valid,
                    RamblerBanglaContextAccessibilityService.isNoisyUiChrome(valid));
        }
        for (String priv : Arrays.asList(
                "You've gone incognito", "You\u2019ve gone incognito", "InPrivate",
                "Private browsing", "Secret mode", "Incognito tab")) {
            assertTrue("Expected incognito indicator: " + priv,
                    RamblerBanglaContextAccessibilityService.isIncognitoIndicator(priv));
        }
        assertFalse(RamblerBanglaContextAccessibilityService.isIncognitoIndicator("আজকে কখন মিটিং হবে?"));

        long now = System.currentTimeMillis();
        RamblerBanglaAiSettings.writeScreenContextEnabled(app, true);
        assertTrue(RamblerBanglaContextAccessibilityService.recordVisibleSnippets(
                app, CHAT_PKG, Arrays.asList("10:42 AM", "Online", "আজকে কখন মিটিং হবে?", "Seen"), now));
        String cached = RamblerBanglaContextAccessibilityService.getVisibleAppContext(app, CHAT_PKG);
        assertEquals("আজকে কখন মিটিং হবে?", cached);

        assertFalse(RamblerBanglaContextAccessibilityService.recordVisibleSnippets(
                app, CHAT_PKG, Collections.singletonList("You've gone incognito"), now + 1000L));
        assertEquals("", RamblerBanglaContextAccessibilityService.getVisibleAppContext(app, CHAT_PKG));
    }

    @Test
    public void contextSuggesterGroundsSuggestionsInVisibleMessageAndRespectsOptOut() {
        long now = System.currentTimeMillis();
        assertTrue(GboardRamblerBanglaLM.loadBlockingForTesting() >= 10_000);
        assertEquals("meeting_time", RamblerBanglaContextSuggester.classifyIncomingIntent("আজকে কখন মিটিং হবে?"));
        List<String> topics = RamblerBanglaContextSuggester.extractTopicWords("আজকে কখন মিটিং হবে?");
        assertTrue(topics.contains("মিটিং"));
        assertFalse(topics.contains("আজকে"));
        assertFalse(topics.contains("কখন"));

        RamblerTextPipeline.onExtensionActivate(null, RamblerTestFixtures.textEditor(CHAT_PKG));
        RamblerBanglaAiSettings.writeContextSuggestionsEnabled(app, true);
        RamblerBanglaAiSettings.writeScreenContextEnabled(app, true);
        assertTrue(RamblerBanglaContextAccessibilityService.recordVisibleSnippets(
                app, CHAT_PKG, Collections.singletonList("আজকে কখন মিটিং হবে?"), now));

        List<RamblerBanglaContextSuggester.ContextSuggestion> next =
                RamblerBanglaContextSuggester.suggest(app, "আমি ", 5);
        Set<String> nextLabels = new HashSet<>();
        for (RamblerBanglaContextSuggester.ContextSuggestion s : next) nextLabels.add(s.commitText);
        assertTrue("Expected meeting-answer completion in: " + nextLabels,
                nextLabels.contains("বিকেলে") && nextLabels.contains("সন্ধ্যায়")
                        && nextLabels.contains("যোগ") && nextLabels.contains("জানাচ্ছি"));

        List<RamblerBanglaContextSuggester.ContextSuggestion> prefBi =
                RamblerBanglaContextSuggester.suggest(app, "আমি বি", 5);
        assertFalse(prefBi.isEmpty());
        assertEquals("বিকেলে", prefBi.get(0).commitText);
        assertEquals(2, prefBi.get(0).deleteCount);

        List<RamblerBanglaContextSuggester.ContextSuggestion> prefTopic =
                RamblerBanglaContextSuggester.suggest(app, "মি", 5);
        assertFalse(prefTopic.isEmpty());
        assertEquals("মিটিং", prefTopic.get(0).commitText);
        assertEquals(2, prefTopic.get(0).deleteCount);

        // Opted out (screen context disabled) -> meeting-answer completions are not injected.
        RamblerBanglaAiSettings.writeScreenContextEnabled(app, false);
        Set<String> optedOut = new HashSet<>();
        for (RamblerBanglaContextSuggester.ContextSuggestion s : RamblerBanglaContextSuggester.suggest(app, "আমি ", 5)) {
            optedOut.add(s.commitText);
        }
        assertFalse("Should not suggest বিকেলে when screen context is off: " + optedOut, optedOut.contains("বিকেলে"));
        assertFalse("Should not suggest সন্ধ্যায় when screen context is off: " + optedOut, optedOut.contains("সন্ধ্যায়"));

        // Cleared -> meeting-answer completions are not injected even when enabled.
        RamblerBanglaAiSettings.writeScreenContextEnabled(app, true);
        RamblerBanglaContextAccessibilityService.clearAll();
        Set<String> cleared = new HashSet<>();
        for (RamblerBanglaContextSuggester.ContextSuggestion s : RamblerBanglaContextSuggester.suggest(app, "আমি ", 5)) {
            cleared.add(s.commitText);
        }
        assertFalse("Should not suggest বিকেলে after clearAll: " + cleared, cleared.contains("বিকেলে"));
        assertFalse("Should not suggest সন্ধ্যায় after clearAll: " + cleared, cleared.contains("সন্ধ্যায়"));

        // Sensitive active editor -> no-op.
        EditorInfo otp = RamblerTestFixtures.textEditor(CHAT_PKG);
        otp.hintText = "Enter OTP";
        RamblerTextPipeline.onExtensionActivate(null, otp);
        assertTrue(RamblerBanglaContextSuggester.suggest(app, "আমি ", 5).isEmpty());
    }

    @Test
    public void qwen3NoThinkPromptAndCommentaryStrippingWorkCleanly() {
        assertEquals(2048, RamblerBanglaLlmEngine.DEFAULT_N_CTX);
        assertTrue(RamblerBanglaLlmEngine.isQwen3Pack(RamblerOfflineModelCatalog.PACK_LLM_QWEN3_06B));
        assertTrue(RamblerBanglaLlmEngine.isQwen3Pack(RamblerOfflineModelCatalog.PACK_LLM_QWEN3_17B));
        assertFalse(RamblerBanglaLlmEngine.isQwen3Pack("bangla-llm-qwen25-0.5b-q4km"));

        String q3Prompt = RamblerBanglaLlmEngine.buildChatMlPrompt("সহকারী নির্দেশনা।", "তুমি কেমন আছো?", true);
        assertTrue(q3Prompt.contains("সহকারী নির্দেশনা।\n/no_think<|im_end|>"));
        assertTrue(q3Prompt.endsWith("<|im_start|>assistant\n<think>\n\n</think>\n\n"));

        String q3EmptySys = RamblerBanglaLlmEngine.buildChatMlPrompt("", "হ্যালো", true);
        assertTrue(q3EmptySys.startsWith("<|im_start|>system\n/no_think<|im_end|>\n"));
        assertTrue(q3EmptySys.endsWith("<|im_start|>assistant\n<think>\n\n</think>\n\n"));

        String plainPrompt = RamblerBanglaLlmEngine.buildChatMlPrompt("sys", "usr", false);
        assertFalse(plainPrompt.contains("/no_think"));
        assertFalse(plainPrompt.contains("<think>"));

        assertEquals("আমি ভালো আছি।", RamblerBanglaLlmEngine.sanitizeOutput("আউটপুট: আমি ভালো আছি।\n\n**ব্যাখ্যা:** বানান ঠিক করা হয়েছে।"));
        assertEquals("আপনি কেমন আছেন?", RamblerBanglaLlmEngine.sanitizeOutput("assistant: উত্তর: আপনি কেমন আছেন?\n\nব্যাখ্যা: সম্মানসূচক রূপ।"));
        assertEquals("আজ মিটিং আছে।", RamblerBanglaLlmEngine.sanitizeOutput("আজ মিটিং আছে।\n\n**বাংলা অনুবাদ:** ..."));
        assertEquals("আজ মিটিং আছে।", RamblerBanglaLlmEngine.sanitizeOutput("আজ মিটিং আছে।\n\nNote: Kept concise."));
        assertEquals("আজ মিটিং আছে।", RamblerBanglaLlmEngine.sanitizeOutput("আজ মিটিং আছে।\n\nExplanation: Removed fillers."));
    }

    @Test
    public void rewriteAndSmartReplyPromptsAvoidContradictionAndInjectRichStyle() {
        List<RamblerWritingStyleStore.PhraseEntry> phrases = Arrays.asList(
                new RamblerWritingStyleStore.PhraseEntry("ধন্যবাদ ভাই", 5, 100L),
                new RamblerWritingStyleStore.PhraseEntry("একটু পরে", 4, 90L),
                new RamblerWritingStyleStore.PhraseEntry("ঠিক আছে", 3, 80L),
                new RamblerWritingStyleStore.PhraseEntry("চতুর্থ বাক্যাংশ", 2, 70L));
        RamblerWritingStyleStore.StyleSnapshot casual = new RamblerWritingStyleStore.StyleSnapshot(
                10L, 1L, 8L, 0L, 8L, 1L, 1L, 6L, 1L, 7L, 3L, 5.2f, "casual_tumi",
                RamblerBanglaSmartReplyEngine.TONE_SHORT, phrases);
        String hint = RamblerBanglaRewriteEngine.describeStyleHint(casual);
        assertTrue(hint.contains("5.2 words/sentence"));
        assertTrue(hint.contains("ধন্যবাদ ভাই"));
        assertTrue(hint.contains("একটু পরে"));
        assertTrue(hint.contains("ঠিক আছে"));
        assertFalse(hint.contains("চতুর্থ বাক্যাংশ"));
        assertTrue(hint.contains("Bengali digits"));
        assertTrue(hint.contains("pure Bangla"));

        RamblerBanglaAiSettings.writeStyleLearningEnabled(app, true);
        EditorInfo normal = RamblerTestFixtures.textEditor(CHAT_PKG);
        for (int i = 0; i < 3; i++) {
            RamblerWritingStyleStore.observeTextNow(app, normal, "ধন্যবাদ ভাই, তুমি কেমন আছো।");
        }
        String formalPrompt = RamblerBanglaRewriteEngine.buildLlmSystemPrompt(app, RamblerBanglaRewriteEngine.MODE_FORMAL);
        assertFalse("MODE_FORMAL prompt must not inject conflicting casual register hint: " + formalPrompt,
                formalPrompt.contains("User style prefers casual"));
        assertTrue(formalPrompt.contains("আপনি register"));
        assertTrue(formalPrompt.contains("Example:"));

        String replyPrompt = RamblerBanglaSmartReplyEngine.buildLlmSystemPrompt(app);
        assertTrue(replyPrompt.contains("Preferred reply tone:"));
        assertTrue(replyPrompt.contains("words/sentence"));
        assertTrue(replyPrompt.contains("ধন্যবাদ ভাই"));
        assertTrue(replyPrompt.contains("SHORT:") && replyPrompt.contains("POLITE:") && replyPrompt.contains("FORMAL:"));

        // Switch learned style to formal and confirm MODE_CASUAL omits conflicting formal register hint.
        RamblerWritingStyleStore.resetAll(app);
        for (int i = 0; i < 3; i++) {
            RamblerWritingStyleStore.observeTextNow(app, normal, "আপনি কেমন আছেন? একটু জানাবেন।");
        }
        String casualPrompt = RamblerBanglaRewriteEngine.buildLlmSystemPrompt(app, RamblerBanglaRewriteEngine.MODE_CASUAL);
        assertFalse("MODE_CASUAL prompt must not inject conflicting formal register hint: " + casualPrompt,
                casualPrompt.contains("User style prefers formal"));
        assertTrue(casualPrompt.contains("তুমি register"));
    }

    @Test
    public void rewriteSanitizerToleratesWhitespacePlaceholderDriftAndDraftReplyUsesIncomingContext() {
        RamblerBanglaRewriteEngine.MaskedText masked = RamblerBanglaRewriteEngine.maskEntitiesForLlm("আমি @rahim কে 12345 পাঠাব।");
        assertEquals(2, masked.entities.size());
        assertTrue(masked.allPlaceholdersPreserved("আমি __ ENT_0 __ কে __ENT_1 __ পাঠাব।"));
        String cleaned = RamblerBanglaRewriteEngine.sanitizeLlmOutput(
                "আমি __ ENT_0 __ কে __ENT_1 __ পাঠাব।\n\nNote: extra explanation", masked, true, true, 400, true);
        assertEquals("আমি @rahim কে 12345 পাঠাব।", cleaned);
        assertNull(RamblerBanglaRewriteEngine.sanitizeLlmOutput("আমি @rahim কে পাঠাব।", masked, true, true, 400, true));

        // Deterministic rewrite applies style ending punctuation & register on MODE_SHORTER without breaking default empty profile.
        RamblerBanglaAiSettings.writeStyleLearningEnabled(app, true);
        EditorInfo normal = RamblerTestFixtures.textEditor(CHAT_PKG);
        RamblerWritingStyleStore.observeTextNow(app, normal, "আপনি কেমন আছেন.");
        RamblerWritingStyleStore.observeTextNow(app, normal, "আপনার কাজ শেষ করুন.");
        RamblerBanglaRewriteEngine.RewriteResult styledShort = RamblerBanglaRewriteEngine.rewrite(
                app, "আসলে তুমি এখন একটু কাজ করো।", RamblerBanglaRewriteEngine.MODE_SHORTER);
        assertTrue("Expected formal register applied from style profile: " + styledShort.rewritten,
                styledShort.rewritten.contains("আপনি") && styledShort.rewritten.contains("করুন"));
        assertTrue("Expected period ending from style profile: " + styledShort.rewritten,
                styledShort.rewritten.endsWith("."));

        // MODE_DRAFT_REPLY preview prefers incoming activeReplyContext even when target text exists.
        RamblerBanglaAiSheet.TargetTextSnapshot target = new RamblerBanglaAiSheet.TargetTextSnapshot(
                "পুরানো খসড়া", "পুরানো খসড়া", true, 0, 0, false, "");
        assertEquals("আজকে কখন মিটিং হবে?", RamblerBanglaAiSheet.resolveEffectiveRewriteInput(
                RamblerBanglaRewriteEngine.MODE_DRAFT_REPLY, target, "আজকে কখন মিটিং হবে?"));
        assertEquals("পুরানো খসড়া", RamblerBanglaAiSheet.resolveEffectiveRewriteInput(
                RamblerBanglaRewriteEngine.MODE_DRAFT_REPLY, target, ""));
        assertEquals("পুরানো খসড়া", RamblerBanglaAiSheet.resolveEffectiveRewriteInput(
                RamblerBanglaRewriteEngine.MODE_FORMAL, target, "আজকে কখন মিটিং হবে?"));

        // Verify live sheet preview uses incoming context when MODE_DRAFT_REPLY is selected with a selection active.
        RamblerTestFixtures.RecInputConn ic = new RamblerTestFixtures.RecInputConn(app);
        ic.selected = "পুরানো খসড়া";
        RamblerTestFixtures.FakeImeService ime = new RamblerTestFixtures.FakeImeService(app, new RamblerTestFixtures.FakeBundle(), ic);
        ime.editorInfo = normal;
        RamblerBanglaAiSettings.writeClipboardReplyContextEnabled(app, true);
        RamblerBanglaAiSettings.writePreferredRewriteMode(app, RamblerBanglaRewriteEngine.MODE_DRAFT_REPLY);
        ClipboardManager cm = (ClipboardManager) app.getSystemService(Context.CLIPBOARD_SERVICE);
        assertNotNull(cm);
        cm.setPrimaryClip(ClipData.newPlainText("msg", "আজকে কখন মিটিং হবে?"));
        try {
            assertTrue(RamblerBanglaAiSheet.show(ime));
            View ov = ime.decorView.findViewWithTag(RamblerBanglaAiSheet.SHEET_OVERLAY_TAG);
            assertNotNull(ov);
            android.widget.TextView origTv = ov.findViewWithTag(RamblerBanglaAiSheet.TAG_ORIGINAL_TEXT);
            android.widget.TextView prevTv = ov.findViewWithTag(RamblerBanglaAiSheet.TAG_PREVIEW_TEXT);
            assertNotNull(origTv);
            assertNotNull(prevTv);
            assertTrue("Expected Context label with incoming message, got: " + origTv.getText(),
                    origTv.getText().toString().contains("Context: আজকে কখন মিটিং হবে?"));
            String expectedDraft = RamblerBanglaRewriteEngine.rewrite(app, "আজকে কখন মিটিং হবে?", RamblerBanglaRewriteEngine.MODE_DRAFT_REPLY).rewritten;
            assertTrue("Expected preview based on incoming context (" + expectedDraft + "), got: " + prevTv.getText(),
                    prevTv.getText().toString().contains(expectedDraft));
        } finally {
            RamblerBanglaAiSheet.dismiss();
        }
    }
}
