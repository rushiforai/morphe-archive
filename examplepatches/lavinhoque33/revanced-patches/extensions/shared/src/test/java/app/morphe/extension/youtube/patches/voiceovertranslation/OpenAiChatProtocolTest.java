/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0.
 * Written by lavinhoque33, 2026-12-11
 * Modified by lavin33, 2026-12-04
 */

package app.morphe.extension.youtube.patches.voiceovertranslation;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import org.json.JSONException;
import org.json.JSONObject;
import org.junit.Test;

import java.io.IOException;
import java.net.UnknownHostException;
import java.util.Arrays;
import java.util.List;

public class OpenAiChatProtocolTest {

    private static final List<String> LINES = Arrays.asList("Hola", "Buenos días");

    @Test
    public void endpointIsAppendedToBaseUrlWithOrWithoutTrailingSlash() {
        assertEquals("https://api.openai.com/v1/chat/completions",
                OpenAiChatProtocol.buildChatCompletionsUrl("https://api.openai.com/v1"));
        assertEquals("https://api.openai.com/v1/chat/completions",
                OpenAiChatProtocol.buildChatCompletionsUrl("https://api.openai.com/v1/"));
        assertEquals("https://api.openai.com/v1/chat/completions",
                OpenAiChatProtocol.buildChatCompletionsUrl("  https://api.openai.com/v1///  "));
    }

    @Test
    public void endpointKeepsPathPrefixOfGateways() {
        assertEquals("https://api.baze.co/v1/gateway/chat/completions",
                OpenAiChatProtocol.buildChatCompletionsUrl("https://api.baze.co/v1/gateway"));
    }

    @Test
    public void baseUrlAlreadyEndingInChatCompletionsIsNotDoubled() {
        assertEquals("https://api.baze.co/v1/gateway/chat/completions",
                OpenAiChatProtocol.buildChatCompletionsUrl("https://api.baze.co/v1/gateway/chat/completions"));
        assertEquals("https://api.baze.co/v1/gateway/chat/completions",
                OpenAiChatProtocol.buildChatCompletionsUrl("https://api.baze.co/v1/gateway/chat/completions/"));
        assertEquals("http://10.0.2.2:8080/chat/completions",
                OpenAiChatProtocol.buildChatCompletionsUrl("http://10.0.2.2:8080/Chat/Completions"));
    }

    @Test
    public void plainHttpLocalServerIsAccepted() {
        assertEquals("http://192.168.1.10:11434/v1/chat/completions",
                OpenAiChatProtocol.buildChatCompletionsUrl("http://192.168.1.10:11434/v1"));
    }

    @Test
    public void emptyOrMalformedBaseUrlIsRejected() {
        assertNull(OpenAiChatProtocol.buildChatCompletionsUrl(null));
        assertNull(OpenAiChatProtocol.buildChatCompletionsUrl(""));
        assertNull(OpenAiChatProtocol.buildChatCompletionsUrl("   "));
        assertNull(OpenAiChatProtocol.buildChatCompletionsUrl("/"));
        assertNull(OpenAiChatProtocol.buildChatCompletionsUrl("api.openai.com/v1"));
        assertNull(OpenAiChatProtocol.buildChatCompletionsUrl("ftp://api.openai.com/v1"));
        assertNull(OpenAiChatProtocol.buildChatCompletionsUrl("https://"));
        assertNull(OpenAiChatProtocol.buildChatCompletionsUrl("https://exa mple.com/v1"));
        assertNull(OpenAiChatProtocol.buildChatCompletionsUrl("https://example.com/v1?api-version=1"));
        assertNull(OpenAiChatProtocol.buildChatCompletionsUrl("/chat/completions"));
    }

    @Test
    public void numberedLinesStartAtOne() {
        assertEquals("1: Hola\n2: Buenos días", OpenAiChatProtocol.buildNumberedLines(LINES));
    }

    @Test
    public void customBodyHasOnlyModelAndMessages() throws Exception {
        JSONObject body = OpenAiChatProtocol.buildCustomBody("gpt-4o-mini", LINES, "de");

        assertEquals(2, body.length());
        assertEquals("gpt-4o-mini", body.getString("model"));
        assertEquals("system", body.getJSONArray("messages").getJSONObject(0).getString("role"));
        assertTrue(body.getJSONArray("messages").getJSONObject(0).getString("content").contains("German"));
        assertEquals("user", body.getJSONArray("messages").getJSONObject(1).getString("role"));
        assertEquals("1: Hola\n2: Buenos días",
                body.getJSONArray("messages").getJSONObject(1).getString("content"));
    }

    @Test
    public void openRouterBodyKeepsItsStreamingAndRoutingFields() throws Exception {
        JSONObject body = OpenAiChatProtocol.buildOpenRouterBody("mistralai/mistral-nemo", LINES, "de");

        assertEquals("mistralai/mistral-nemo", body.getString("model"));
        assertTrue(body.getBoolean("stream"));
        assertEquals(0, body.getInt("temperature"));
        assertEquals(60, body.getInt("max_tokens"));
        assertEquals("latency", body.getJSONObject("provider").getString("sort"));
        assertEquals(OpenAiChatProtocol.buildCustomBody("m", LINES, "de").getJSONArray("messages").toString(),
                body.getJSONArray("messages").toString());
    }

    @Test
    public void messageContentIsReadFromFirstChoice() throws Exception {
        String response = "{\"id\":\"x\",\"choices\":["
                + "{\"index\":0,\"message\":{\"role\":\"assistant\",\"content\":\"1: Hallo\\n2: Guten Morgen\"}},"
                + "{\"index\":1,\"message\":{\"role\":\"assistant\",\"content\":\"ignored\"}}]}";

        assertEquals("1: Hallo\n2: Guten Morgen", OpenAiChatProtocol.parseMessageContent(response));
    }

    @Test
    public void responseWithoutContentIsRejected() {
        assertThrows(JSONException.class, () -> OpenAiChatProtocol.parseMessageContent("not json"));
        assertThrows(JSONException.class, () -> OpenAiChatProtocol.parseMessageContent("{\"choices\":[]}"));
        assertThrows(JSONException.class,
                () -> OpenAiChatProtocol.parseMessageContent("{\"choices\":[{\"message\":{\"content\":null}}]}"));
        assertThrows(JSONException.class,
                () -> OpenAiChatProtocol.parseMessageContent("{\"choices\":[{\"delta\":{\"content\":\"x\"}}]}"));
    }

    @Test
    public void errorBodyServedWithSuccessStatusReportsServerMessage() {
        JSONException error = assertThrows(JSONException.class, () -> OpenAiChatProtocol.parseMessageContent(
                "{\"error\":{\"message\":\"model not found\",\"type\":\"invalid_request_error\"}}"));

        assertTrue(error.getMessage().contains("Response has no choices"));
    }

    @Test
    public void errorMessageIsReadFromObjectAndStringForms() {
        assertEquals("Incorrect API key",
                OpenAiChatProtocol.parseErrorMessage("{\"error\":{\"message\":\"Incorrect API key\"}}"));
        assertEquals("bad gateway", OpenAiChatProtocol.parseErrorMessage("{\"error\":\"bad gateway\"}"));
        assertEquals("", OpenAiChatProtocol.parseErrorMessage("{\"error\":null}"));
        assertEquals("", OpenAiChatProtocol.parseErrorMessage("<html>502</html>"));
        assertEquals("", OpenAiChatProtocol.parseErrorMessage(""));
        assertEquals("", OpenAiChatProtocol.parseErrorMessage(null));
    }

    @Test
    public void apiKeyIsRemovedFromLoggedText() {
        assertEquals("Invalid key *** supplied", OpenAiChatProtocol.redactKey("Invalid key sk-123 supplied", "sk-123"));
        assertEquals("unchanged", OpenAiChatProtocol.redactKey("unchanged", ""));
        assertFalse(OpenAiChatProtocol.redactKey("sk-1 sk-1", "sk-1").contains("sk-1"));
    }

    @Test
    public void apiKeyIsRemovedFromTextThatEscapesIt() {
        String key = "ab\"cd\\ef";

        String echoed = "{\"detail\":\"bad key ab\\\"cd\\\\ef\"} and raw " + key;

        assertEquals("{\"detail\":\"bad key ***\"} and raw ***", OpenAiChatProtocol.redactKey(echoed, key));
    }

    @Test
    public void connectionTestBodyIsOneShortMessageWithOnlyModelAndMessages() throws Exception {
        JSONObject body = OpenAiChatProtocol.buildConnectionTestBody("claude-haiku-5-5");

        assertEquals(2, body.length());
        assertEquals("claude-haiku-5-5", body.getString("model"));
        assertEquals(1, body.getJSONArray("messages").length());
        assertEquals("user", body.getJSONArray("messages").getJSONObject(0).getString("role"));
        assertTrue(body.getJSONArray("messages").getJSONObject(0).getString("content").length() < 50);
    }

    @Test
    public void hostForLogOmitsPathAndCredentials() {
        assertEquals("api.baze.co",
                OpenAiChatProtocol.hostForLog("https://api.baze.co/v1/gateway/chat/completions"));
    }

    @Test
    public void errorMessageIsReadFromGatewayDetailAndPlainTextForms() {
        assertEquals("authentication_error - Invalid API key", OpenAiChatProtocol.parseErrorMessage(
                "{\"detail\":{\"code\":401,\"message\":\"authentication_error - Invalid API key\"}}"));
        assertEquals("Not Found", OpenAiChatProtocol.parseErrorMessage("{\"detail\":\"Not Found\"}"));
        assertEquals("field required", OpenAiChatProtocol.parseErrorMessage(
                "{\"detail\":[{\"loc\":[\"body\"],\"msg\":\"field required\"}]}"));
        assertEquals("slow down", OpenAiChatProtocol.parseErrorMessage("{\"message\":\"slow down\"}"));
        assertEquals("error code: 1010", OpenAiChatProtocol.parseErrorMessage("error code: 1010"));
    }

    @Test
    public void failureReasonNamesTheExceptionAndHidesTheKey() {
        assertEquals("UnknownHostException: api.baze.co",
                OpenAiChatProtocol.describeFailure(new UnknownHostException("api.baze.co"), "sk-1", 100));
        assertEquals("IOException: bad key *** sent",
                OpenAiChatProtocol.describeFailure(new IOException("bad key sk-1 sent"), "sk-1", 100));
        assertEquals("IOException", OpenAiChatProtocol.describeFailure(new IOException(), "", 100));
        assertEquals("IOException: abc\u2026",
                OpenAiChatProtocol.describeFailure(new IOException("abcdefgh"), "", 16));
    }

    @Test
    public void wholeAnswerKeepsUnmatchedLinesNullAndFallsBackToPositions() {
        assertEquals(Arrays.asList("uno", "dos"), OpenAiChatProtocol.parseNumberedOutput("1: uno\n2: dos", 2));
        assertEquals(Arrays.asList("uno", null), OpenAiChatProtocol.parseNumberedOutput("1: uno\nbla bla bla", 3)
                .subList(0, 2));
        assertEquals(Arrays.asList("uno", "dos"), OpenAiChatProtocol.parseNumberedOutput("uno\ndos", 2));
        assertEquals(Arrays.asList(null, null), OpenAiChatProtocol.parseNumberedOutput("", 2));
    }
}
