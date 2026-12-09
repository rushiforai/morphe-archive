package dev.zioyre.ramblercustomendpoint;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import android.content.Context;
import android.text.InputType;
import android.view.inputmethod.EditorInfo;

import dev.zioyre.ramblercustomendpoint.protocol.DictationContext;
import dev.zioyre.ramblercustomendpoint.protocol.InputTypes;
import dev.zioyre.ramblercustomendpoint.protocol.ServerEvent;
import dev.zioyre.ramblercustomendpoint.protocol.StartMessageBuilder;

import org.json.JSONObject;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

import java.util.Arrays;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 36, manifest = Config.NONE)
public class SettingsAndPrivacyTest {
    private static CustomEndpointSettings.Snapshot settings(boolean appContext, boolean appendOnly,
            boolean dictionary, boolean reuseRe, String instruction) {
        return new CustomEndpointSettings.Snapshot(true, "wss://gw.example/v1/rambler/stream", "t",
                "voxtral", "zh-TW", false, true, 5000, instruction, reuseRe, appContext, appendOnly,
                dictionary, true, true);
    }

    private static CustomEndpointSettings.Snapshot withSelection(boolean appendOnly,
            boolean editSelection, String systemPrompt) {
        return new CustomEndpointSettings.Snapshot(true, "wss://gw.example/v1/rambler/stream", "t",
                "voxtral", "zh-TW", false, true, 5000, "", false, false, appendOnly,
                false, true, true, false, systemPrompt, editSelection);
    }

    private static DictationContext context(boolean sensitive) {
        return new DictationContext("com.Slack", "Slack", "text_multi_line", "Message #general",
                sensitive, "Hello there", "SEL", "after text", Arrays.asList("GboardWu", "Rambler", " ", "Voxtral", "GboardWu"),
                "Use British spelling.");
    }

    @Test
    public void defaultsArePrivacyFirstAndGoogleRamblerByDefault() {
        Context ctx = RuntimeEnvironment.getApplication();
        CustomEndpointSettings.Snapshot s = CustomEndpointSettings.read(ctx);
        assertFalse("custom endpoint must be OFF by default", s.enabled);
        assertFalse(s.isUsable());
        assertFalse("app context default OFF", s.forwardAppContext);
        assertTrue("append-only default ON", s.appendOnly);
        assertFalse(s.forwardDictionaryWords);
        assertFalse("Google Rambler fallback must be OFF by default", s.fallbackToGoogle);
        assertEquals("auto", s.mode);
        assertEquals("auto", s.language);
        assertEquals(3000, s.silenceTimeoutMs);
        assertTrue(s.streamingPartials);
        assertTrue(s.cleanup);
        assertTrue("selected-text voice editing default ON", s.editSelection);
        assertEquals(CustomEndpointSettings.DEFAULT_SYSTEM_PROMPT, s.systemPrompt);
        assertTrue(s.systemPrompt.startsWith("You are the dictation cleanup step inside a phone keyboard."));
        assertTrue(s.systemPrompt.endsWith("no preamble, no surrounding quotes, no notes."));
    }

    @Test
    public void systemPromptAndEditSelectionRoundTripAndBlankPromptMeansDefault() {
        Context ctx = RuntimeEnvironment.getApplication();
        CustomEndpointSettings.write(ctx, withSelection(true, false, "  Only fix punctuation.  "));
        CustomEndpointSettings.Snapshot s = CustomEndpointSettings.read(ctx);
        assertEquals("Only fix punctuation.", s.systemPrompt);
        assertFalse(s.editSelection);
        assertEquals("Only fix punctuation.", CustomEndpointSettings.prefs(ctx)
                .getString(CustomEndpointSettings.KEY_SYSTEM_PROMPT, null));
        CustomEndpointSettings.prefs(ctx).edit()
                .putString(CustomEndpointSettings.KEY_SYSTEM_PROMPT, "   ").commit();
        assertEquals(CustomEndpointSettings.DEFAULT_SYSTEM_PROMPT,
                CustomEndpointSettings.read(ctx).systemPrompt);
        CustomEndpointSettings.prefs(ctx).edit().clear().commit();
    }

    @Test
    public void startFrameAlwaysCarriesTheCurrentSystemPrompt() throws Exception {
        JSONObject def = StartMessageBuilder.buildStart("id", withSelection(true, true, null), context(false));
        assertEquals(CustomEndpointSettings.DEFAULT_SYSTEM_PROMPT,
                def.getJSONObject("context").getString("system_prompt"));
        JSONObject custom = StartMessageBuilder.buildStart("id", withSelection(true, true, "Be brief."),
                context(false));
        assertEquals("Be brief.", custom.getJSONObject("context").getString("system_prompt"));
    }

    @Test
    public void selectedTextIsSentOnlyForVoiceEditingAndNeverForSensitiveFields() throws Exception {
        // Edit selection ON + append-only: only the selection leaves the device.
        JSONObject on = StartMessageBuilder.buildStart("id", withSelection(true, true, null), context(false))
                .getJSONObject("context");
        assertTrue(on.getBoolean("append_only"));
        JSONObject st = on.getJSONObject("surrounding_text");
        assertEquals("SEL", st.getString("selected_text"));
        assertEquals("", st.getString("before_cursor"));
        assertEquals("", st.getString("after_cursor"));
        // Edit selection OFF: never sent, even without append-only.
        JSONObject off = StartMessageBuilder.buildStart("id", withSelection(false, false, null), context(false))
                .getJSONObject("context").getJSONObject("surrounding_text");
        assertEquals("", off.getString("selected_text"));
        assertEquals("Hello there", off.getString("before_cursor"));
        // Password / no-personalized-learning fields: never.
        JSONObject pw = StartMessageBuilder.buildStart("id", withSelection(false, true, null), context(true))
                .getJSONObject("context").getJSONObject("surrounding_text");
        assertEquals("", pw.getString("selected_text"));
        assertEquals("", pw.getString("before_cursor"));

        CustomEndpointSettings.Snapshot edit = withSelection(true, true, null);
        assertTrue(StartMessageBuilder.isEditableSelection(edit, false, "word"));
        assertFalse(StartMessageBuilder.isEditableSelection(edit, false, "   "));
        assertFalse(StartMessageBuilder.isEditableSelection(edit, false, null));
        assertFalse(StartMessageBuilder.isEditableSelection(edit, true, "word"));
        assertFalse(StartMessageBuilder.isEditableSelection(withSelection(true, false, null), false, "word"));
    }

    @Test
    public void settingsRoundTripWithPrefRceKeysOnly() {
        Context ctx = RuntimeEnvironment.getApplication();
        CustomEndpointSettings.write(ctx, settings(true, false, true, false, "Be terse."));
        CustomEndpointSettings.Snapshot s = CustomEndpointSettings.read(ctx);
        assertTrue(s.enabled);
        assertTrue(s.isUsable());
        assertEquals("voxtral", s.mode);
        assertEquals("zh-TW", s.language);
        assertEquals(5000, s.silenceTimeoutMs);
        assertEquals("Be terse.", s.customInstruction);
        assertTrue(s.forwardAppContext);
        assertFalse(s.appendOnly);
        for (String key : CustomEndpointSettings.prefs(ctx).getAll().keySet()) {
            assertTrue(key, key.startsWith("pref_rce_"));
        }
    }

    @Test
    public void normalizationRejectsGarbage() {
        assertEquals("auto", CustomEndpointSettings.normalizeMode("gpt"));
        assertEquals("stt_llm", CustomEndpointSettings.normalizeMode("stt_llm"));
        assertEquals("auto", CustomEndpointSettings.normalizeLanguage("en; DROP"));
        assertEquals("en", CustomEndpointSettings.normalizeLanguage(" en "));
        assertEquals(0, CustomEndpointSettings.normalizeSilenceTimeout(0));
        assertEquals(10000, CustomEndpointSettings.normalizeSilenceTimeout(10000));
        assertEquals(3000, CustomEndpointSettings.normalizeSilenceTimeout(7777));
    }

    @Test
    public void appContextIsNullAndSurroundingEmptyUnderStrictDefaults() throws Exception {
        CustomEndpointSettings.Snapshot strict = withSelection(true, false, null);
        JSONObject start = StartMessageBuilder.buildStart("id", strict, context(false));
        JSONObject ctx = start.getJSONObject("context");
        assertTrue(ctx.isNull("app_context"));
        assertTrue(ctx.getBoolean("append_only"));
        JSONObject st = ctx.getJSONObject("surrounding_text");
        assertEquals("", st.getString("before_cursor"));
        assertEquals("", st.getString("after_cursor"));
        assertEquals("", st.getString("selected_text"));
        assertEquals(0, ctx.getJSONArray("dictionary_words").length());
        assertEquals("", ctx.getString("custom_instruction"));
        assertEquals("voxtral", start.getString("mode"));
        assertEquals("zh-TW", start.getString("language"));
        assertFalse(start.getJSONObject("options").getBoolean("streaming_partials"));
        assertTrue(start.getJSONObject("options").getBoolean("cleanup"));
    }

    @Test
    public void optInForwardsContextDictionaryAndCombinedInstruction() throws Exception {
        JSONObject start = StartMessageBuilder.buildStart("id", settings(true, false, true, true, "Be terse."), context(false));
        JSONObject ctx = start.getJSONObject("context");
        JSONObject app = ctx.getJSONObject("app_context");
        assertEquals("com.Slack", app.getString("package_name"));
        assertEquals("Slack", app.getString("app_name"));
        assertEquals("text_multi_line", app.getString("input_type"));
        assertEquals("Message #general", app.getString("hint"));
        JSONObject st = ctx.getJSONObject("surrounding_text");
        assertEquals("Hello there", st.getString("before_cursor"));
        assertEquals("SEL", st.getString("selected_text"));
        assertEquals("after text", st.getString("after_cursor"));
        assertEquals("[\"GboardWu\",\"Rambler\",\"Voxtral\"]", ctx.getJSONArray("dictionary_words").toString());
        assertEquals("Be terse.\nUse British spelling.", ctx.getString("custom_instruction"));
    }

    @Test
    public void sensitiveFieldsNeverShareTextEvenWhenOptedIn() throws Exception {
        JSONObject start = StartMessageBuilder.buildStart("id", settings(true, false, false, false, ""), context(true));
        JSONObject ctx = start.getJSONObject("context");
        JSONObject st = ctx.getJSONObject("surrounding_text");
        assertEquals("", st.getString("before_cursor"));
        assertEquals("", st.getString("after_cursor"));
        assertEquals("", ctx.getJSONObject("app_context").getString("hint"));

        EditorInfo pw = new EditorInfo();
        pw.inputType = InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD;
        assertTrue(InputTypes.isSensitive(pw));
        EditorInfo incognito = new EditorInfo();
        incognito.inputType = InputType.TYPE_CLASS_TEXT;
        incognito.imeOptions = EditorInfo.IME_FLAG_NO_PERSONALIZED_LEARNING;
        assertTrue(InputTypes.isSensitive(incognito));
        EditorInfo msg = new EditorInfo();
        msg.inputType = InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE;
        assertFalse(InputTypes.isSensitive(msg));
        assertEquals("text_multi_line", InputTypes.describe(msg.inputType));
        assertEquals("email", InputTypes.describe(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS));
    }

    @Test
    public void reRulesAreIgnoredWhenReuseIsOff() throws Exception {
        JSONObject start = StartMessageBuilder.buildStart("id", settings(false, true, false, false, ""), context(false));
        assertEquals("", start.getJSONObject("context").getString("custom_instruction"));
    }

    @Test
    public void longSurroundingTextKeepsTextNearestTheCursor() throws Exception {
        StringBuilder big = new StringBuilder();
        for (int i = 0; i < 3000; i++) {
            big.append(i % 10);
        }
        DictationContext dc = new DictationContext(null, null, null, null, false, big.toString() + "END",
                "", "START" + big, null, null);
        JSONObject st = StartMessageBuilder.buildStart("id", settings(false, false, false, false, ""), dc)
                .getJSONObject("context").getJSONObject("surrounding_text");
        assertEquals(1000, st.getString("before_cursor").length());
        assertTrue(st.getString("before_cursor").endsWith("END"));
        assertTrue(st.getString("after_cursor").startsWith("START"));
    }

    @Test
    public void stopCancelAndServerFramesMatchProtocol() throws Exception {
        assertEquals("{\"type\":\"stop\",\"session_id\":\"s\"}", StartMessageBuilder.buildStop("s"));
        assertEquals("{\"type\":\"cancel\",\"session_id\":\"s\"}", StartMessageBuilder.buildCancel("s"));
        ServerEvent p = ServerEvent.parse("{\"type\":\"partial\",\"session_id\":\"s\",\"stage\":\"llm\",\"text\":\"a b\",\"delta\":\"b\",\"is_stable\":true}");
        assertEquals(ServerEvent.Type.PARTIAL, p.type);
        assertEquals("llm", p.stage);
        assertEquals("b", p.delta);
        assertTrue(p.stable);
        ServerEvent e = ServerEvent.parse("{\"type\":\"error\",\"code\":\"backend_error\",\"message\":\"m\",\"retryable\":true}");
        assertEquals(ServerEvent.Type.ERROR, e.type);
        assertTrue(e.retryable);
        assertNull(e.sessionId);
        assertEquals(ServerEvent.Type.UNKNOWN, ServerEvent.parse("{\"type\":\"future\"}").type);
        assertEquals(ServerEvent.Type.UNKNOWN, ServerEvent.parse("not json").type);
    }

    @Test
    public void endpointUrlNormalization() {
        EndpointUrl a = EndpointUrl.parse("wss://gw.example.com");
        assertTrue(a.secure);
        assertEquals(443, a.port);
        assertEquals("wss://gw.example.com/v1/rambler/stream", a.streamUrl());
        assertEquals("https://gw.example.com/v1/rambler/health", a.healthUrl());
        EndpointUrl b = EndpointUrl.parse("ws://192.168.1.5:8765/v1/rambler/stream/");
        assertFalse(b.secure);
        assertEquals("192.168.1.5:8765", b.hostHeader());
        assertEquals("/v1/rambler/stream", b.streamPathAndQuery());
        assertEquals("/v1/rambler/health", b.healthPath());
        EndpointUrl c = EndpointUrl.parse("wss://proxy.example/gw/v1/rambler/stream?token=abc");
        assertEquals("/gw/v1/rambler/stream?token=abc", c.streamPathAndQuery());
        assertEquals("/gw/v1/rambler/health", c.healthPath());
        EndpointUrl d = EndpointUrl.parse("ws://[::1]:9000");
        assertEquals("[::1]:9000", d.hostHeader());
        EndpointUrl e = EndpointUrl.parse("https://gw.example/base/");
        assertTrue(e.secure);
        assertEquals("/base/v1/rambler/stream", e.streamPathAndQuery());
        assertNull(EndpointUrl.parseOrNull("ftp://x"));
        assertNull(EndpointUrl.parseOrNull(""));
        assertNull(EndpointUrl.parseOrNull("ws://"));
        assertNull(EndpointUrl.parseOrNull("not a url"));
    }
}
