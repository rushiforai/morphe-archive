package dev.abotmaker.ramblerenhancements;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import android.content.Context;
import android.text.InputType;
import android.view.inputmethod.EditorInfo;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.ConscryptMode;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 33, manifest = Config.NONE)
@ConscryptMode(ConscryptMode.Mode.OFF)
public final class RamblerByokRetryTest {
    private Context context;
    private EditorInfo editor;
    private final Object pcn = new Object();
    private final List<String> toasts = new ArrayList<>();
    private final List<String> prompts = new ArrayList<>();
    private String box;
    /** Null means the next call succeeds. */
    private RamblerWritingToolsByokClient.CallResult failure;

    @Before
    public void setUp() {
        context = RuntimeEnvironment.getApplication();
        RamblerPostDictationByok.clearForTesting();
        RamblerTextPipeline.clearForTesting();
        RamblerWritingToolsByokClient.setConfigOverrideForTesting(
                new RamblerWritingToolsByokClient.Config(
                        true,
                        RamblerWritingToolsByokClient.PROVIDER_OPENAI,
                        "sk-test-secret",
                        RamblerWritingToolsByokClient.GROQ_BASE_URL,
                        RamblerWritingToolsByokClient.GROQ_DEFAULT_MODEL,
                        true));
        RamblerEnhancementsSettings.writePostActionChipsEnabled(context, true);
        RamblerEnhancementsSettings.writeVoiceTranslateEnabled(context, false);
        RamblerPostDictationByok.writeActionChips(context, Collections.singletonList(
                new RamblerPostDictationByok.ActionChip(
                        "tr_french",
                        RamblerPostDictationByok.ActionChip.KIND_TRANSLATE,
                        "French",
                        "French")));
        editor = new EditorInfo();
        editor.packageName = "com.whatsapp";
        editor.fieldId = 42;
        editor.inputType = InputType.TYPE_CLASS_TEXT;
        box = "Hello team";
        RamblerPostDictationByok.setOverridesForTesting(
                (cfg, task) -> {
                    prompts.add(task.systemPrompt);
                    return failure != null
                            ? failure
                            : RamblerWritingToolsByokClient.CallResult.ok("Salut", 200, 30);
                },
                new RamblerPostDictationByok.EditorBridge() {
                    @Override
                    public String readTextBeforeCursor(Object target, int length) {
                        return box;
                    }

                    @Override
                    public boolean replaceBeforeCursor(Object target, int count, String text) {
                        box = box.substring(0, box.length() - count) + text;
                        return true;
                    }

                    @Override
                    public RamblerPostDictationByok.FullSurrounding readFullSurrounding(
                            Object target, int maxLength) {
                        return new RamblerPostDictationByok.FullSurrounding(box, "");
                    }

                    @Override
                    public boolean replaceSurrounding(
                            Object target, int before, int after, String text) {
                        box = text;
                        return true;
                    }

                    @Override
                    public void dispatchAction(Object target, int imeAction) {
                    }
                },
                (ctx, message) -> toasts.add(message),
                true);
        RamblerPostDictationByok.setToolbarOverridesForTesting(pcn, editor);
    }

    @After
    public void tearDown() {
        RamblerEnhancementsSettings.writeVoiceTranslateEnabled(context, false);
        RamblerPostDictationByok.clearForTesting();
        RamblerTextPipeline.clearForTesting();
        RamblerWritingToolsByokClient.setConfigOverrideForTesting(null);
    }

    private static RamblerWritingToolsByokClient.CallResult fail(String summary, int code) {
        return RamblerWritingToolsByokClient.CallResult.fail(summary, code, 30);
    }

    private static boolean retry(Context context) {
        return RamblerPostDictationByok.triggerActionChip(
                context, RamblerPostDictationByok.RETRY_CHIP_ID);
    }

    @Test
    public void failuresAreSortedByCauseAndOnlyUsefulOnesOfferRetry() {
        Object[][] cases = {
            {"UnknownHostException: Unable to resolve host", 0, RamblerByokError.Kind.OFFLINE},
            {"SocketTimeoutException: failed to connect to host", 0, RamblerByokError.Kind.OFFLINE},
            {"SocketTimeoutException: Read timed out", 0, RamblerByokError.Kind.TIMEOUT},
            {"HTTP 401: Invalid API Key", 401, RamblerByokError.Kind.BAD_KEY},
            {"HTTP 400: API key not valid", 400, RamblerByokError.Kind.BAD_KEY},
            {"HTTP 429: Rate limit reached", 429, RamblerByokError.Kind.RATE_LIMIT},
            {"HTTP 404: no such model", 404, RamblerByokError.Kind.BAD_MODEL},
            {"HTTP 400: model x has been decommissioned", 400, RamblerByokError.Kind.BAD_MODEL},
            {"HTTP 503: overloaded", 503, RamblerByokError.Kind.SERVER},
            {"Model returned empty text", 200, RamblerByokError.Kind.EMPTY},
            {"HTTP 400: something else", 400, RamblerByokError.Kind.OTHER},
        };
        for (Object[] c : cases) {
            assertEquals((String) c[0], c[2],
                    RamblerByokError.classify(fail((String) c[0], (Integer) c[1])));
        }
        assertFalse(RamblerByokError.Kind.BAD_KEY.canRetry);
        assertFalse(RamblerByokError.Kind.BAD_MODEL.canRetry);
        assertTrue(RamblerByokError.Kind.RATE_LIMIT.canRetry);
        assertEquals("AI service problem (HTTP 503).",
                RamblerByokError.message(context, fail("HTTP 503: x", 503)));
    }

    @Test
    public void failedChipSaysWhyAndRetryAppliesIt() {
        assertTrue(RamblerPostDictationByok.toggleFromToolbar(context));
        failure = fail("HTTP 429: slow down", 429);
        assertTrue(RamblerPostDictationByok.triggerActionChip(context, "tr_french"));
        assertEquals("Hello team", box);
        assertEquals("Rate limit reached. Wait a moment. Text unchanged.",
                toasts.get(toasts.size() - 1));

        failure = null;
        assertTrue(retry(context));
        assertEquals("Salut", box);
        assertFalse("Retry is gone after it worked", retry(context));
    }

    @Test
    public void retryResendsTheTypedInstruction() {
        assertTrue(RamblerPostDictationByok.toggleFromToolbar(context));
        assertTrue(RamblerPostDictationByok.openCustomPromptInput(context));
        failure = fail("SocketTimeoutException: Read timed out", 0);
        assertTrue(RamblerPostDictationByok.triggerCustomPrompt(context, "make it formal"));

        failure = null;
        assertTrue(retry(context));
        assertEquals(2, prompts.size());
        assertTrue(prompts.get(1).contains("make it formal"));
        assertEquals("Salut", box);
    }

    @Test
    public void rejectedKeyOffersNoRetry() {
        assertTrue(RamblerPostDictationByok.toggleFromToolbar(context));
        failure = fail("HTTP 401: Invalid API Key", 401);
        assertTrue(RamblerPostDictationByok.triggerActionChip(context, "tr_french"));
        assertFalse(retry(context));
        assertEquals(1, prompts.size());
    }

    private static RamblerWritingToolsByokClient.Config service(String baseUrl) {
        return new RamblerWritingToolsByokClient.Config(
                true, RamblerWritingToolsByokClient.PROVIDER_OPENAI, "k", baseUrl, "m", false);
    }

    /** Runs one call where the main service answers with {@code mainStatus}. */
    private RamblerWritingToolsByokClient.CallResult callWithBackup(
            int mainStatus, int backupStatus, List<String> urls) {
        RamblerWritingToolsByokClient.setTransportForTesting((url, key, provider, body) -> {
            urls.add(url);
            int status = url.contains("main.example") ? mainStatus : backupStatus;
            return new RamblerWritingToolsByokClient.HttpResponse(
                    status,
                    status == 200
                            ? "{\"choices\":[{\"message\":{\"content\":\"ok\"}}]}"
                            : "{}");
        });
        try {
            return RamblerWritingToolsByokClient.callCustom(
                    service("https://main.example/v1")
                            .withBackup(service("https://spare.example/v1")),
                    "system", "text");
        } finally {
            RamblerWritingToolsByokClient.setTransportForTesting(null);
        }
    }

    @Test
    public void backupServiceTakesOverOnlyWhenTheMainOneIsUnavailable() {
        for (int status : new int[] {429, 503, 504}) {
            List<String> urls = new ArrayList<>();
            RamblerWritingToolsByokClient.CallResult result = callWithBackup(status, 200, urls);
            assertTrue("status " + status, result.success);
            assertTrue(result.viaBackup);
            assertEquals(2, urls.size());
        }
        List<String> rejected = new ArrayList<>();
        assertFalse(callWithBackup(401, 200, rejected).success);
        assertEquals("A bad key stays visible", 1, rejected.size());

        List<String> both = new ArrayList<>();
        RamblerWritingToolsByokClient.CallResult result = callWithBackup(429, 500, both);
        assertEquals("The main service's failure is the one reported", 429, result.httpCode);
    }

    @Test
    public void savedBackupIsUsedOnlyWhenItHasAKeyAndDiffersFromTheMainService() {
        RamblerWritingToolsByokClient.setConfigOverrideForTesting(null);
        RamblerWritingToolsByokClient.writeConfig(context,
                new RamblerWritingToolsByokClient.Config(
                        true, RamblerWritingToolsByokClient.PROVIDER_OPENAI, "main-key",
                        RamblerWritingToolsByokClient.GROQ_BASE_URL, "m", true));
        RamblerWritingToolsByokClient.writeBackup(
                context, RamblerWritingToolsByokClient.PRESET_ID_OPENROUTER, "spare-model");
        assertTrue(RamblerWritingToolsByokClient.readConfig(context).backup == null);

        RamblerWritingToolsByokClient.writeProviderApiKeys(context, Collections.singletonMap(
                RamblerWritingToolsByokClient.PRESET_ID_OPENROUTER, "spare-key"));
        assertEquals("spare-model",
                RamblerWritingToolsByokClient.readConfig(context).backup.model);

        RamblerWritingToolsByokClient.writeBackup(
                context, RamblerWritingToolsByokClient.PRESET_ID_GROQ, "");
        assertTrue(RamblerWritingToolsByokClient.readConfig(context).backup == null);
        RamblerWritingToolsByokClient.writeBackup(context, "", "");
    }

    @Test
    public void failedTranslationAfterDictationCanBeRetried() {
        RamblerEnhancementsSettings.writeVoiceTranslateEnabled(context, true);
        RamblerEnhancementsSettings.writeVoiceTranslateDefaultLang(context, "French");
        failure = fail("UnknownHostException: Unable to resolve host", 0);
        assertTrue(RamblerPostDictationByok.maybeRunAsync(
                context, pcn, editor, "com.whatsapp", "Hello team", 0));
        assertEquals("Hello team", box);
        assertTrue(RamblerPostDictationByok.hasActiveActionBar());

        failure = null;
        assertTrue(retry(context));
        assertEquals("Salut", box);
    }
}
