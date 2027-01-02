package dev.abotmaker.ramblerenhancements;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import android.content.Context;
import android.text.InputType;
import android.net.ConnectivityManager;
import android.net.NetworkCapabilities;
import android.net.NetworkInfo;
import android.view.inputmethod.EditorInfo;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.shadows.ShadowNetworkCapabilities;
import org.robolectric.shadows.ShadowConnectivityManager;
import org.robolectric.Shadows;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.ConscryptMode;

import java.util.ArrayList;
import java.util.Arrays;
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
    private final List<String> services = new ArrayList<>();
    private String box;
    private boolean realCalls;
    /** Null means the next call succeeds. */
    private RamblerWritingToolsByokClient.CallResult failure;

    @Before
    public void setUp() {
        RamblerDynamicConfig.FEATURE_PRODUCTIVITY_TOOLS = true;
        context = RuntimeEnvironment.getApplication();
        RamblerPostDictationByok.clearForTesting();
        RamblerTextPipeline.clearForTesting();
        RamblerWritingToolsByokClient.setConfigOverrideForTesting(
                new RamblerWritingToolsByokClient.Config(
                        true,
                        RamblerWritingToolsByokClient.PROVIDER_OPENAI,
                        "sk-test-secret",
                        RamblerWritingToolsByokClient.GROQ_BASE_URL,
                        RamblerWritingToolsByokClient.GROQ_DEFAULT_MODEL));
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
                    services.add(cfg.serviceName());
                    if (realCalls) {
                        return RamblerWritingToolsByokClient.callCustom(
                                cfg, task.systemPrompt, task.userMessage);
                    }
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
        RamblerDynamicConfig.FEATURE_PRODUCTIVITY_TOOLS = false;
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
        RamblerWritingToolsByokClient.Config gemini = new RamblerWritingToolsByokClient.Config(
                true, RamblerWritingToolsByokClient.PROVIDER_GEMINI, "k", "", "m");
        assertEquals("Gemini has a problem right now (HTTP 503).",
                RamblerByokError.message(context, fail("HTTP 503: x", 503), gemini));
        assertEquals("Couldn't reach Gemini. Check your internet.",
                RamblerByokError.message(context, fail("UnknownHostException: x", 0), gemini));
        assertEquals("Couldn't reach 192.168.1.20. Check your internet.",
                RamblerByokError.message(context, fail("ConnectException: x", 0),
                        service("http://192.168.1.20:11434/v1")));
    }

    @Test
    public void everyFailureNamesTheServiceInEveryLanguage() {
        int[] texts = {
            R.string.rambler_err_offline, R.string.rambler_err_timeout, R.string.rambler_err_key,
            R.string.rambler_err_rate, R.string.rambler_err_model, R.string.rambler_err_too_long,
            R.string.rambler_err_server, R.string.rambler_err_empty, R.string.rambler_err_other,
            R.string.rambler_err_other_http, R.string.rambler_err_not_sent,
        };
        for (String lang : RamblerText.supportedLanguageTags()) {
            for (int text : texts) {
                String shown = String.format(RamblerText.getInLanguage(text, lang), "Groq", 503);
                assertTrue(lang + ": " + shown, shown.contains("Groq"));
            }
        }
    }

    private static RamblerWritingToolsByokClient.Config groq(boolean enabled, String key) {
        return new RamblerWritingToolsByokClient.Config(
                enabled, RamblerWritingToolsByokClient.PROVIDER_OPENAI, key,
                RamblerWritingToolsByokClient.GROQ_BASE_URL, "m");
    }

    @Test
    public void googleHintIsShownOnceADayAndThreeTimesAtMost() {
        long day = RamblerAiServiceHint.DAY_MS;
        long now = 1_000L * day;
        RamblerWritingToolsByokClient.Config none = groq(false, "");
        assertTrue(RamblerAiServiceHint.takeGoogleHint(context, none, now)
                .contains("Add an AI service"));
        assertNull(RamblerAiServiceHint.takeGoogleHint(context, none, now + day - 1));
        assertNotNull(RamblerAiServiceHint.takeGoogleHint(context, none, now + day));
        assertNotNull(RamblerAiServiceHint.takeGoogleHint(context, none, now + 2 * day));
        assertNull(RamblerAiServiceHint.takeGoogleHint(context, none, now + 30 * day));

        assertTrue("A paused service is said separately",
                RamblerAiServiceHint.takeGoogleHint(context, groq(false, "k"), now)
                        .contains("paused"));
    }

    @Test
    public void pausedServiceIsExplainedInsteadOfDoingNothing() {
        RamblerEnhancementsSettings.writeVoiceTranslateEnabled(context, true);
        RamblerEnhancementsSettings.writeVoiceTranslateDefaultLang(context, "French");
        RamblerWritingToolsByokClient.setConfigOverrideForTesting(groq(false, "k"));
        for (int i = 0; i < 2; i++) {
            assertFalse(RamblerPostDictationByok.maybeRunAsync(
                    context, pcn, editor, "com.whatsapp", "Hello team", 0));
        }
        assertEquals("Hello team", box);
        assertEquals("Once, not after every dictation", Collections.singletonList(
                "Your AI service is paused. Turn it on in Rambler settings. Text unchanged."),
                toasts);

        assertFalse(RamblerPostDictationByok.toggleFromToolbar(context));
        assertEquals("Your AI service is paused. Turn it on in Rambler settings.",
                toasts.get(toasts.size() - 1));
    }

    private static String backupUsing(Context context, String provider, String url) {
        RamblerWritingToolsByokClient.writeConfig(context,
                new RamblerWritingToolsByokClient.Config(true, provider, "from-backup", url, "m"));
        return RamblerBackupManager.exportJson(context);
    }

    @Test
    public void restoringABackupNeverMovesAKeyToAnotherService() {
        RamblerWritingToolsByokClient.setConfigOverrideForTesting(null);
        String gemini = backupUsing(context, RamblerWritingToolsByokClient.PROVIDER_GEMINI,
                RamblerWritingToolsByokClient.DEFAULT_GEMINI_BASE_URL);
        String ownServer = backupUsing(context, RamblerWritingToolsByokClient.PROVIDER_OPENAI,
                "https://new.example/v1");
        String groqBackup = backupUsing(context, RamblerWritingToolsByokClient.PROVIDER_OPENAI,
                RamblerWritingToolsByokClient.GROQ_BASE_URL);

        // Same service: the key stays.
        RamblerWritingToolsByokClient.writeConfig(context, groq(true, "groq-key"));
        RamblerBackupManager.importJson(context, groqBackup);
        assertEquals("groq-key", RamblerWritingToolsByokClient.readConfig(context).apiKey);

        // Another service: its own saved key is used and the Groq key is untouched.
        RamblerWritingToolsByokClient.writeProviderApiKeys(context, Collections.singletonMap(
                RamblerWritingToolsByokClient.PRESET_ID_GEMINI, "gemini-key"));
        RamblerBackupManager.importJson(context, gemini);
        RamblerWritingToolsByokClient.Config restored =
                RamblerWritingToolsByokClient.readConfig(context);
        assertEquals(RamblerWritingToolsByokClient.PROVIDER_GEMINI, restored.provider);
        assertEquals("gemini-key", restored.apiKey);
        assertEquals("groq-key", RamblerWritingToolsByokClient.readProviderApiKey(
                context, RamblerWritingToolsByokClient.PRESET_ID_GROQ));

        // Another service without a saved key, and another own server: no key at all.
        RamblerWritingToolsByokClient.writeConfig(context, groq(true, "groq-key"));
        RamblerWritingToolsByokClient.writeProviderApiKeys(context, Collections.singletonMap(
                RamblerWritingToolsByokClient.PRESET_ID_GEMINI, ""));
        RamblerBackupManager.importJson(context, gemini);
        assertFalse(RamblerWritingToolsByokClient.readConfig(context).hasCredentials());

        RamblerWritingToolsByokClient.writeConfig(context, service("https://old.example/v1"));
        RamblerBackupManager.importJson(context, ownServer);
        restored = RamblerWritingToolsByokClient.readConfig(context);
        assertEquals("https://new.example/v1", restored.baseUrl);
        assertEquals("", restored.apiKey);
    }

    @Test
    public void failedChipSaysWhyAndRetryAppliesIt() {
        assertTrue(RamblerPostDictationByok.toggleFromToolbar(context));
        failure = fail("HTTP 429: slow down", 429);
        assertTrue(RamblerPostDictationByok.triggerActionChip(context, "tr_french"));
        assertEquals("Hello team", box);
        assertEquals("Groq limit reached. Wait a moment. Text unchanged.",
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
                true, RamblerWritingToolsByokClient.PROVIDER_OPENAI, "k", baseUrl, "m");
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
                        RamblerWritingToolsByokClient.GROQ_BASE_URL, "m"));
        saveBackups("openrouter", "spare-model");
        assertTrue(RamblerWritingToolsByokClient.readConfig(context).backup == null);

        RamblerWritingToolsByokClient.writeProviderApiKeys(context, Collections.singletonMap(
                RamblerWritingToolsByokClient.PRESET_ID_OPENROUTER, "spare-key"));
        assertEquals("spare-model",
                RamblerWritingToolsByokClient.readConfig(context).backup.model);

        saveBackups("groq", "");
        assertTrue(RamblerWritingToolsByokClient.readConfig(context).backup == null);
        saveBackups();
    }

    /** Pairs of service id and model, in order. */
    private void saveBackups(String... idsAndModels) {
        List<RamblerWritingToolsByokClient.BackupChoice> choices = new ArrayList<>();
        for (int i = 0; i < idsAndModels.length; i += 2) {
            choices.add(new RamblerWritingToolsByokClient.BackupChoice(
                    idsAndModels[i], idsAndModels[i + 1]));
        }
        RamblerWritingToolsByokClient.writeBackups(context, choices);
    }

    private void saveKey(String id, String key) {
        RamblerWritingToolsByokClient.writeProviderApiKeys(
                context, Collections.singletonMap(id, key));
    }

    /** Groq as the main service, with Gemini and then OpenRouter as backups. */
    private void saveThreeServices() {
        RamblerWritingToolsByokClient.setConfigOverrideForTesting(null);
        RamblerWritingToolsByokClient.writeConfig(context, groq(true, "groq-1"));
        saveKey("gemini", "gemini-1");
        saveKey("openrouter", "router-1");
        saveBackups("gemini", "gemini-model", "openrouter", "");
    }

    /** Answers 200 only for {@code goodKey} and every other key with {@code status}. */
    private List<String> keysTried(
            RamblerWritingToolsByokClient.Config config, String goodKey, int status,
            RamblerWritingToolsByokClient.CallResult[] out) {
        List<String> keys = new ArrayList<>();
        RamblerWritingToolsByokClient.setTransportForTesting((url, key, provider, body) -> {
            keys.add(key);
            return new RamblerWritingToolsByokClient.HttpResponse(
                    key.equals(goodKey) ? 200 : status,
                    !key.equals(goodKey) ? "{}" : "gemini".equals(provider)
                            ? "{\"candidates\":[{\"content\":{\"parts\":[{\"text\":\"ok\"}]}}]}"
                            : "{\"choices\":[{\"message\":{\"content\":\"ok\"}}]}");
        });
        try {
            out[0] = RamblerWritingToolsByokClient.callCustom(config, "system", "text");
            return keys;
        } finally {
            RamblerWritingToolsByokClient.setTransportForTesting(null);
        }
    }

    @Test
    public void nextKeyAndThenEachBackupIsTriedInOrder() {
        saveThreeServices();
        RamblerWritingToolsByokClient.writeExtraKeys(
                context, "groq", Arrays.asList("groq-2", " ", "groq-1", "groq-3"));
        RamblerWritingToolsByokClient.Config config =
                RamblerWritingToolsByokClient.readConfig(context);
        RamblerWritingToolsByokClient.CallResult[] out =
                new RamblerWritingToolsByokClient.CallResult[1];

        assertEquals(Arrays.asList("groq-1", "groq-2"), keysTried(config, "groq-2", 429, out));
        assertFalse("Another key is still the main service", out[0].viaBackup);

        assertEquals(Arrays.asList("groq-1", "groq-2", "groq-3", "gemini-1", "router-1"),
                keysTried(config, "router-1", 429, out));
        assertTrue(out[0].viaBackup);
        assertEquals("OpenRouter", out[0].service.serviceName());

        assertEquals("Another key can't help when the service is down",
                Arrays.asList("groq-1", "gemini-1"), keysTried(config, "gemini-1", 503, out));
        assertEquals("A bad key stays visible",
                Collections.singletonList("groq-1"), keysTried(config, "groq-2", 401, out));

        keysTried(config, "none", 429, out);
        assertEquals(429, out[0].httpCode);
        assertEquals("Groq", out[0].service.serviceName());
    }

    @Test
    public void settingsFromBeforeKeepWorkingUnchanged() {
        RamblerWritingToolsByokClient.setConfigOverrideForTesting(null);
        RamblerWritingToolsByokClient.writeConfig(context, groq(true, "groq-1"));
        saveKey("gemini", "gemini-1");
        RamblerEnhancementsSettings.preferencesOrNull(context).edit()
                .putString("pref_rambler_ai_write_byok_backup_v1", "gemini")
                .putString("pref_rambler_ai_write_byok_backup_model_v1", "old-model")
                .commit();
        RamblerWritingToolsByokClient.Config config =
                RamblerWritingToolsByokClient.readConfig(context);
        assertEquals("groq-1", config.apiKey);
        assertTrue(config.extraKeys.isEmpty());
        assertEquals("old-model", config.backup.model);
        assertNull(config.backup.backup);
        assertEquals("", RamblerWritingToolsPrompts.parsePromptsJson(
                "[{\"id\":\"a\",\"label\":\"L\",\"instruction\":\"I\"}]").get(0).service);
        assertEquals("", RamblerPostDictationByok.parseCustomPromptsJson(
                "[{\"id\":\"a\",\"name\":\"N\",\"prompt\":\"P\"}]").get(0).service);
    }

    @Test
    public void promptUsesItsOwnServiceWithTheUsualOneBehindIt() {
        saveThreeServices();
        RamblerWritingToolsByokClient.Config usual =
                RamblerWritingToolsByokClient.readConfig(context);
        RamblerWritingToolsByokClient.CallResult[] out =
                new RamblerWritingToolsByokClient.CallResult[1];

        RamblerWritingToolsByokClient.Config chosen =
                RamblerWritingToolsByokClient.forService(context, usual, "gemini");
        assertEquals("gemini-model", chosen.model);
        assertEquals(Arrays.asList("gemini-1", "groq-1", "router-1"),
                keysTried(chosen, "none", 429, out));

        assertSame(usual, RamblerWritingToolsByokClient.forService(context, usual, ""));
        assertSame(usual, RamblerWritingToolsByokClient.forService(context, usual, "groq"));
        assertSame("No key saved for it",
                usual, RamblerWritingToolsByokClient.forService(context, usual, "openai"));
        assertSame(usual, RamblerWritingToolsByokClient.forService(context, usual, "unknown"));

        RamblerWritingToolsPrompts.upsertPrompt(context, null, "Long", "Make it long", true, "gemini");
        assertEquals("gemini",
                RamblerWritingToolsPrompts.serviceForInstruction(context, "Make it long "));
        assertEquals("", RamblerWritingToolsPrompts.serviceForInstruction(context, "Shorter"));
        String id = RamblerWritingToolsPrompts.readPrompts(context).get(0).id;
        RamblerWritingToolsPrompts.setPromptInMainPanel(context, id, false);
        assertEquals("Hiding it from the bar keeps the service", "gemini",
                RamblerWritingToolsPrompts.readPrompts(context).get(0).service);
    }

    @Test
    public void quickActionRunsOnThePromptsOwnService() {
        saveThreeServices();
        RamblerPostDictationByok.upsertCustomPrompt(context,
                new RamblerPostDictationByok.CustomPrompt("cp", "Polish", "Polish it", "",
                        Collections.<String>emptyList(), true, "openrouter"));
        RamblerPostDictationByok.writeActionChips(context, Collections.singletonList(
                new RamblerPostDictationByok.ActionChip(
                        "chip", RamblerPostDictationByok.ActionChip.KIND_CUSTOM_PROMPT,
                        "Polish", "cp")));
        assertTrue(RamblerPostDictationByok.toggleFromToolbar(context));
        assertTrue(RamblerPostDictationByok.triggerActionChip(context, "chip"));
        assertEquals(Collections.singletonList("OpenRouter"), services);
    }

    /** Groq always hits its limit here, so Gemini answers. */
    private void useRealCallsWhereGroqIsLimited() {
        failure = null;
        realCalls = true;
        RamblerWritingToolsByokClient.setTransportForTesting((url, key, provider, body) ->
                new RamblerWritingToolsByokClient.HttpResponse(
                        "gemini".equals(provider) ? 200 : 429,
                        "gemini".equals(provider)
                                ? "{\"candidates\":[{\"content\":{\"parts\":[{\"text\":\"Salut\"}]}}]}"
                                : "{}"));
    }

    @Test
    public void everyWayOfRunningSaysWhenABackupTookOver() {
        saveThreeServices();
        useRealCallsWhereGroqIsLimited();
        List<String> notice = Collections.singletonList("Groq wasn't available, used Gemini.");
        try {
            assertTrue(RamblerPostDictationByok.toggleFromToolbar(context));
            assertTrue(RamblerPostDictationByok.triggerActionChip(context, "tr_french"));
            assertEquals("Salut", box);
            assertEquals(notice, toasts);

            toasts.clear();
            box = "Hello team";
            RamblerEnhancementsSettings.writeVoiceTranslateEnabled(context, true);
            RamblerEnhancementsSettings.writeVoiceTranslateDefaultLang(context, "French");
            assertTrue(RamblerPostDictationByok.maybeRunAsync(
                    context, pcn, editor, "com.whatsapp", "Hello team", 0));
            assertEquals("Salut", box);
            assertEquals(notice, toasts);
        } finally {
            RamblerWritingToolsByokClient.setTransportForTesting(null);
        }
    }

    @Test
    public void backupFileKeepsServicesAndPromptChoicesButNoKeys() {
        saveThreeServices();
        RamblerWritingToolsByokClient.writeExtraKeys(
                context, "groq", Collections.singletonList("groq-2"));
        RamblerWritingToolsPrompts.upsertPrompt(context, null, "Long", "Make it long", true, "gemini");
        String file = RamblerBackupManager.exportJson(context);
        for (String key : new String[] {"groq-1", "groq-2", "gemini-1", "router-1"}) {
            assertFalse(key, file.contains(key));
        }

        saveBackups();
        RamblerWritingToolsPrompts.writePrompts(
                context, Collections.<RamblerWritingToolsPrompts.SavedPrompt>emptyList());
        RamblerBackupManager.importJson(context, file);
        RamblerWritingToolsByokClient.Config config =
                RamblerWritingToolsByokClient.readConfig(context);
        assertEquals("Gemini", config.backup.serviceName());
        assertEquals("OpenRouter", config.backup.backup.serviceName());
        assertEquals(Collections.singletonList("groq-2"), config.extraKeys);
        assertEquals("gemini",
                RamblerWritingToolsPrompts.serviceForInstruction(context, "Make it long"));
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

    private void dictateThenEdit(String boxAfterwards, int imeAction) {
        RamblerEnhancementsSettings.writeVoiceTranslateEnabled(context, true);
        RamblerEnhancementsSettings.writeVoiceTranslateDefaultLang(context, "French");
        toasts.clear();
        box = boxAfterwards;
        assertTrue(RamblerPostDictationByok.maybeRunAsync(
                context, pcn, editor, "com.whatsapp", "Hello team", imeAction));
        assertEquals("The user's text is never touched", boxAfterwards, box);
    }

    @Test
    public void automaticStepStaysQuietOnceTheUserMovedOn() {
        for (String after : new String[] {"Hello team and more", ""}) {
            failure = null;
            dictateThenEdit(after, 0);
            assertTrue(toasts.toString(), toasts.isEmpty());

            failure = fail("SocketTimeoutException: Read timed out", 0);
            dictateThenEdit(after, 0);
            assertTrue(toasts.toString(), toasts.isEmpty());
            assertFalse("Retry could no longer work", retry(context));
        }
    }

    @Test
    public void automaticStepStillSpeaksUpWhenItMatters() {
        failure = fail("HTTP 401: Invalid API Key", 401);
        dictateThenEdit("Hello team and more", 0);
        assertEquals("A bad key needs fixing", 1, toasts.size());

        failure = null;
        dictateThenEdit("Hello team and more", EditorInfo.IME_ACTION_SEND);
        assertEquals("The message was not sent", Collections.singletonList(
                "Not changed, because you edited the text or moved the cursor."), toasts);

        dictateThenEdit(null, 0);
        assertEquals("Unreadable text is the app's doing", Collections.singletonList(
                "This app didn't let the text be replaced."), toasts);
    }

    /** Without internet every dictation fails the same way, so it is said once and Retry stays. */
    @Test
    public void missingInternetIsSaidOnceUntilItIsBack() {
        ConnectivityManager cm = context.getSystemService(ConnectivityManager.class);
        ShadowConnectivityManager networks = Shadows.shadowOf(cm);
        NetworkInfo wifi = cm.getActiveNetworkInfo();
        networks.setActiveNetworkInfo(null);
        failure = fail("UnknownHostException: Unable to resolve host", 0);
        dictateThenEdit("Hello team", 0);
        assertEquals(1, toasts.size());
        dictateThenEdit("Hello team", 0);
        assertTrue(toasts.toString(), toasts.isEmpty());
        assertTrue(RamblerPostDictationByok.hasActiveActionBar());
        assertTrue(retry(context));
        assertEquals("A tap gets an answer", 1, toasts.size());
        dictateThenEdit("Hello team", EditorInfo.IME_ACTION_SEND);
        assertEquals("The message was not sent", 1, toasts.size());

        // Online again, even with nothing for the AI to do: the next time is news again.
        networks.setActiveNetworkInfo(wifi);
        NetworkCapabilities caps = ShadowNetworkCapabilities.newInstance();
        Shadows.shadowOf(caps).addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET);
        Shadows.shadowOf(caps).addCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED);
        networks.setNetworkCapabilities(cm.getActiveNetwork(), caps);
        assertTrue(RamblerTinyAsrRuntime.isNetworkOnline(context));
        RamblerEnhancementsSettings.writeVoiceTranslateEnabled(context, false);
        RamblerPostDictationByok.maybeRunAsync(
                context, pcn, editor, "com.whatsapp", "Hello team", 0);
        networks.setActiveNetworkInfo(null);
        dictateThenEdit("Hello team", 0);
        assertEquals(1, toasts.size());

        // With a connection it is the service that can't be reached, which is worth saying.
        networks.setActiveNetworkInfo(wifi);
        dictateThenEdit("Hello team", 0);
        assertEquals(1, toasts.size());
        dictateThenEdit("Hello team", 0);
        assertEquals(1, toasts.size());
    }

    @Test
    public void tappedRetrySaysWhenTheTextChanged() {
        failure = fail("HTTP 429: slow down", 429);
        dictateThenEdit("Hello team", 0);
        assertEquals(1, toasts.size());
        failure = null;
        box = "Hello team and more";
        assertTrue(retry(context));
        assertEquals("Hello team and more", box);
        assertEquals("Not changed, because you edited the text or moved the cursor.",
                toasts.get(toasts.size() - 1));
    }

    @Test
    public void originalSaysWhenTheTextChanged() {
        assertTrue(RamblerPostDictationByok.toggleFromToolbar(context));
        assertTrue(RamblerPostDictationByok.triggerActionChip(context, "tr_french"));
        assertEquals("Salut", box);
        assertTrue("The new text speaks for itself", toasts.isEmpty());
        box = "Salut Bob";
        assertFalse(RamblerPostDictationByok.triggerActionChip(context, null));
        assertEquals("Salut Bob", box);
        assertEquals(1, toasts.size());
    }
}
