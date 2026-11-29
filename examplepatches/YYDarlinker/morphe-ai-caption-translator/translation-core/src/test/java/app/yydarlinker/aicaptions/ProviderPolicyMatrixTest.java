package app.yydarlinker.aicaptions;

import static org.junit.Assert.*;

import org.json.JSONObject;
import org.junit.Test;

public class ProviderPolicyMatrixTest {
    private record Scenario(TranslationSettings cfg, ProviderRequestPolicy policy, EndpointCapabilities caps,
                            JSONObject body) {
        Scenario reject(String field, String code, String message) throws Exception {
            JSONObject error = new JSONObject().put("param", field).put("code", code).put("message", message);
            var decision = new ProviderRequestError(new JSONObject().put("error", error).toString())
                    .negotiate(body, policy, caps, true);
            return make(cfg, policy, decision.next());
        }

        void has(String field, Object value) throws Exception {
            assertEquals(cfg.baseUrl + " " + cfg.model + " " + field, value.toString(), body.get(field).toString());
        }
    }

    private static Scenario make(TranslationSettings cfg, ProviderRequestPolicy policy, EndpointCapabilities caps)
            throws Exception {
        var sent = caps.beforePost();
        return new Scenario(cfg, policy, sent, policy.request(cfg, "JSON", new JSONObject(), 1000, sent, false));
    }

    private static Scenario first(String host, String model) throws Exception {
        var cfg = new TranslationSettings(true, "https://" + host, model, "", "fixture-key", "stored_custom");
        var policy = new ProviderRequestPolicy(cfg);
        return make(cfg, policy, policy.initial());
    }

    @Test public void openAiAndAzureUseFamilySpecificEffortAndOneBudgetSwitch() throws Exception {
        for (String host : new String[]{"api.openai.com", "test.openai.azure.com", "test.services.ai.azure.com"}) {
            for (String model : new String[]{"O1-mini", "o3", "o4-mini", "ns/GPT-6-preview"}) {
                var first = first(host, model);
                first.has("model", model);
                first.has("reasoning_effort", "low");
                first.has("max_completion_tokens", 1000);
                var legacy = first.reject("max_completion_tokens", "unsupported_parameter", "");
                legacy.has("max_tokens", 1000);
                legacy.reject("max_tokens", "unknown_parameter", "").has("max_tokens", 1000);
                assertFalse(first.reject("reasoning_effort", "unknown_parameter", "").body.has("reasoning_effort"));
            }
            first(host, "gpt-5").reject("reasoning_effort", "unsupported_value", "").has("reasoning_effort", "low");
            var modern = first(host, "gpt-5.1");
            modern.has("reasoning_effort", "none");
            modern.reject("reasoning_effort", "unsupported_value", "Supported values are 'minimal' and 'low'.")
                    .has("reasoning_effort", "minimal");
            modern.reject("reasoning_effort", "unsupported_value", "Supported values: 'low', 'medium'.")
                    .has("reasoning_effort", "low");
            assertFalse(modern.reject("reasoning_effort", "unknown_parameter", "").body.has("reasoning_effort"));
            for (String model : new String[]{"gpt-4o", "gpt-4.1-mini", "gpt-4-turbo", "gpt-3.5-turbo"})
                assertFalse(first(host, model).body.has("reasoning_effort"));
        }
        var deepseek = first("api.deepseek.com", "deepseek-flash");
        deepseek.reject("max_tokens", "unsupported_parameter", "").has("max_completion_tokens", 1000);
        deepseek.reject("max_tokens", "invalid_value", "").has("max_tokens", 1000);
        deepseek.reject("max_tokens", "integer_below_minimum", "").has("max_tokens", 1000);
        deepseek.reject("max_tokens", "invalid_request_error", "").has("max_tokens", 1000);
        deepseek.reject("max_completion_tokens", "unsupported_parameter", "").has("max_tokens", 1000);
    }

    @Test public void geminiRouterAndTogetherStepDownAccordingToTheirOwnDialect() throws Exception {
        String gemini = "generativelanguage.googleapis.com";
        first(gemini, "gemini-2.5-flash").has("reasoning_effort", "none");
        first(gemini, "gemini-2.5-pro").has("reasoning_effort", "low");
        first(gemini, "gemini-3.1-flash-lite").reject("reasoning_effort", "unsupported_value", "")
                .has("reasoning_effort", "low");
        first(gemini, "gemini-3-flash").has("reasoning_effort", "minimal");
        first(gemini, "gemini-4-pro").has("reasoning_effort", "low");
        var router = first("openrouter.ai", "deepseek/DeepSeek-v4");
        router.has("reasoning", "{\"enabled\":false}");
        var routerLow = router.reject("reasoning", "unsupported_value", "");
        routerLow.has("reasoning", "{\"effort\":\"low\"}");
        assertFalse(routerLow.reject("reasoning", "unsupported_parameter", "").body.has("reasoning"));
        for (String host : new String[]{"api.together.ai", "api.together.xyz"}) {
            first(host, "gpt-oss-120b").has("reasoning_effort", "low");
            first(host, "deepseek-v4-pro").has("reasoning_effort", "low");
            var initial = first(host, "qwen");
            initial.has("reasoning", "{\"enabled\":false}");
            initial.reject("reasoning", "unknown_parameter", "").has("reasoning_effort", "low");
        }
    }

    @Test public void otherProvidersMatchTheirOwnFieldsAndHostAliases() throws Exception {
        first("api.groq.com", "openai/gpt-oss-20b").has("reasoning_effort", "low");
        first("api.x.ai", "grok-4.2").has("reasoning_effort", "low");
        first("api.x.ai", "grok-4.3").has("reasoning_effort", "none");
        first("api.x.ai", "grok-3-mini-fast").has("reasoning_effort", "low");
        for (String host : new String[]{"api.groq.com", "api.x.ai", "api.cerebras.ai", "api.fireworks.ai", "api.mistral.ai"}) {
            first(host, "qwen").has("reasoning_effort", "none");
            first(host, "qwen").reject("reasoning_effort", "unsupported_value", "").has("reasoning_effort", "low");
        }
        for (String host : new String[]{"coding.dashscope.aliyuncs.com", "dashscope-eu.aliyuncs.com",
                "llm.cn.maas.aliyuncs.com", "api.siliconflow.cn", "api.siliconflow.com", "qianfan.baidubce.com"}) {
            var request = first(host, "qwen");
            request.has("enable_thinking", false);
            assertFalse(request.reject("enable_thinking", "unsupported_parameter", "").body.has("enable_thinking"));
        }
        var ds = first("api.deepseek.com", "deepseek-flash");
        ds.has("thinking", "{\"type\":\"disabled\"}");
        assertFalse(ds.body.has("reasoning_effort"));
        for (String host : new String[]{"open.bigmodel.cn", "api.z.ai", "ark.cn.volces.com",
                "ark.ap-southeast.bytepluses.com", "api.moonshot.cn", "api.moonshot.ai"}) {
            var request = first(host, "glm-4.7-flash");
            request.has("thinking", "{\"type\":\"disabled\"}");
            request.reject("thinking", "unsupported_value", "").has("reasoning_effort", "low");
            var stripped = request.reject("thinking", "unknown_parameter", "");
            assertFalse(stripped.body.has("thinking"));
            assertFalse(stripped.body.has("reasoning_effort"));
            for (String model : new String[]{"glm-5.3", "kimi-k3", "kimi-k2.7"})
                first(host, model).has("reasoning_effort", "low");
        }
        for (String host : new String[]{"api.minimax.io", "api.minimaxi.com"}) {
            var request = first(host, "minimax-m2");
            request.has("thinking", "{\"type\":\"disabled\"}");
            request.has("reasoning_split", true);
            var low = request.reject("thinking", "unsupported_parameter", "");
            low.has("reasoning_effort", "low");
            low.has("reasoning_split", true);
            var stripped = low.reject("reasoning_effort", "unsupported_parameter", "");
            stripped.has("reasoning_split", true);
            assertFalse(stripped.body.has("reasoning_effort"));
            first(host, "m3.1").has("reasoning_effort", "low");
            first(host, "minimax-m3.1").has("reasoning_split", true);
        }
        var nim = first("integrate.api.nvidia.com", "nemotron");
        nim.has("chat_template_kwargs", "{\"enable_thinking\":false}");
        var nimSecond = nim.reject("chat_template_kwargs", "unknown_parameter", "");
        nimSecond.has("reasoning_effort", "none");
        assertFalse(nimSecond.reject("reasoning_effort", "unsupported_value", "").body.has("reasoning_effort"));
        var anthropic = first("api.anthropic.com", "claude");
        assertFalse(anthropic.body.has("response_format"));
        assertFalse(anthropic.body.has("reasoning_effort"));
        assertTrue(anthropic.body.getJSONArray("messages").getJSONObject(0).getString("content").contains("JSON"));
    }

    @Test public void regionalEndpointsReuseTheirProviderRequestPolicies() throws Exception {
        for (String host : new String[]{"project.cognitiveservices.azure.com", "project.openai.azure.cn",
                "project.cognitiveservices.azure.cn", "us.api.openai.com", "eu.api.openai.com"}) {
            var reasoning = first(host, "o3");
            reasoning.has("max_completion_tokens", 1000);
            reasoning.has("reasoning_effort", "low");
            assertFalse(host, reasoning.body.has("max_tokens"));
            first(host, "gpt-5").has("reasoning_effort", "minimal");
        }
        for (String host : new String[]{"aiplatform.googleapis.com", "us-central1-aiplatform.googleapis.com"}) {
            var flash = first(host, "gemini-2.5-flash");
            flash.has("reasoning_effort", "none");
            assertFalse(host, flash.policy.speculative(flash.caps.thinkingPolicy()));
            first(host, "gemini-2.5-pro").has("reasoning_effort", "low");
            first(host, "gemini-3-flash").has("reasoning_effort", "minimal");
        }
        for (String host : new String[]{"qianfan.bj.baidubce.com", "qianfan.cn-north-1.baidubce.com"}) {
            var qianfan = first(host, "ernie");
            qianfan.has("enable_thinking", false);
            assertFalse(host, qianfan.body.has("reasoning_effort"));
        }
    }

    @Test public void regionalLookalikesKeepTheUnknownGatewayPolicy() throws Exception {
        String[] hosts = {
            "evilcognitiveservices.azure.com", "project.cognitiveservices.azure.com.example",
            "evilopenai.azure.cn", "project.openai.azure.cn.example",
            "evilcognitiveservices.azure.cn", "project.cognitiveservices.azure.cn.example",
            "evilapi.openai.com", "us.api.openai.com.example",
            "evilaiplatform.googleapis.com", "aiplatform.googleapis.com.example",
            "us-central1-aiplatform.googleapis.com.example", "x.us-central1-aiplatform.googleapis.com",
            "evilqianfan.bj.baidubce.com", "qianfan.bj.baidubce.com.example", "qianfan.bj.extra.baidubce.com"
        };
        for (String host : hosts) {
            var request = first(host, "gemini-2.5-flash");
            request.has("max_tokens", 1000);
            request.has("reasoning_effort", "none");
            assertTrue(host, request.policy.speculative(request.caps.thinkingPolicy()));
            assertFalse(host, request.body.has("max_completion_tokens"));
            assertFalse(host, request.body.has("enable_thinking"));
        }
    }

    @Test public void unknownGatewaysStartForcedReasoningFamiliesAtTheirLowestEffort() throws Exception {
        String host = "relay.example";
        for (String model : new String[]{"gemini-2.5-pro", "gemini-3-pro", "gemini-4-pro",
                "o1-mini", "o3", "o4-mini", "gpt-6", "grok-4.2", "kimi-k3", "glm-5.3", "minimax-m3.1"}) {
            first(host, model).has("reasoning_effort", "low");
        }
        for (String model : new String[]{"gemini-3-flash", "gemini-4-lite", "gpt-5"}) {
            var request = first(host, model);
            request.has("reasoning_effort", "minimal");
            request.reject("reasoning_effort", "unsupported_value", "Only supports low")
                    .has("reasoning_effort", "low");
        }
        for (String model : new String[]{"gemini-2.5-flash", "gpt-5.1", "grok-4.3", "kimi-k2.7"}) {
            first(host, model).has("reasoning_effort", "none");
        }
    }

    @Test public void unknownGatewaysTryLowEffortBeforeSwitchingDialectsForRejectedValues() throws Exception {
        var request = first("relay.example", "qwen3");
        request.has("reasoning_effort", "none");
        request.reject("reasoning_effort", "unsupported_value", "Minimum effort: minimal.")
                .has("reasoning_effort", "minimal");
        var low = request.reject("reasoning_effort", "unsupported_value", "Only supports low");
        low.has("reasoning_effort", "low");
        var nativeRequest = low.reject("reasoning_effort", "unsupported_value", "");
        nativeRequest.has("enable_thinking", false);
        assertFalse(nativeRequest.body.has("reasoning_effort"));
    }

    @Test public void gatewayChannelPrefixesAffectMatchingAndPreserveTheWireModel() throws Exception {
        String host = "relay.example";
        for (String model : new String[]{"vendor/[jp]Qwen3.7-flash", "org/jp-qwen3", "jp_prod_Qwen3",
                "Tencent_Hunyuan-t1", "vendor/[cn]hunyuan", "qwen-distilled-deepseek"}) {
            var request = first(host, model);
            request.has("model", model);
            request.reject("reasoning_effort", "unsupported_parameter", "").has("enable_thinking", false);
        }
        first(host, "org/[jp][premium] jp_O3").has("reasoning_effort", "low");
        first(host, "channel-gemini-3-flash").has("reasoning_effort", "minimal");
        assertFalse(first(host, "channel_gpt-4o").body.has("reasoning_effort"));
        assertFalse(first(host, "notqwen").reject("reasoning_effort", "unsupported_parameter", "")
                .body.has("enable_thinking"));
    }

    @Test public void unknownEndpointsInferNativeDialectsOnlyWhenEvidenceAllowsIt() throws Exception {
        for (String model : new String[]{"DeepSeek", "glm", "kimi", "doubao", "minimax"})
            first("relay.example", "org/" + model).reject("reasoning_effort", "unsupported_parameter", "")
                    .has("thinking", "{\"type\":\"disabled\"}");
        first("relay.example", "qwen").reject("reasoning_effort", "unsupported_parameter", "")
                .has("enable_thinking", false);
        for (String host : new String[]{"localhost", "172.18.0.1", "192.168.1.1", "[::1]", "[fdab::2]"})
            first(host, "other").reject("reasoning_effort", "unsupported_parameter", "")
                    .has("chat_template_kwargs", "{\"enable_thinking\":false}");
        first("relay.example", "vendor/nemotron").reject("reasoning_effort", "unsupported_parameter", "")
                .has("chat_template_kwargs", "{\"enable_thinking\":false}");
        assertFalse(first("relay.example", "other").reject("reasoning_effort", "unsupported_parameter", "")
                .body.has("reasoning_effort"));

        var probe = first("relay.example", "qwen");
        for (String error : new String[]{"content_filter", "invalid_api_key", "insufficient_quota",
                "model_not_found", "invalid_json", "unknown parameter max_completion_tokens"}) {
            var decision = new ProviderRequestError(error).negotiate(probe.body, probe.policy, probe.caps, true);
            assertFalse(error, decision.retry());
        }
        var generic = new ProviderRequestError(
                "{\"error\":{\"param\":null,\"message\":\"Bad request\"}}")
                .negotiate(probe.body, probe.policy, probe.caps, true);
        assertTrue(generic.retry());
        make(probe.cfg, probe.policy, generic.next()).has("enable_thinking", false);
    }
}
