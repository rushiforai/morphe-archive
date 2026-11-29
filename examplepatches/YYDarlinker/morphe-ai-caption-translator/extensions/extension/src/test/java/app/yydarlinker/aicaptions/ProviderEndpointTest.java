package app.yydarlinker.aicaptions;
import app.yydarlinker.caption.contracts.CaptionContracts.*;import java.util.*;import org.junit.*;import org.junit.runner.RunWith;import org.robolectric.*;import org.robolectric.annotation.*;import org.json.*;import static org.junit.Assert.*;
@RunWith(RobolectricTestRunner.class) @Config(sdk=28)
public class ProviderEndpointTest {
 private JSONObject payload(String endpoint,String model)throws Exception {
  TranslationSettings config=new TranslationSettings(true,endpoint,model,"faithful","fixture-key","stored_custom");
  return ProviderRequestPolicy.request(config,"Return JSON subtitles",new JSONObject().put("owned_source","hello"),3072);
 }

 @Test public void bailianDedicatedAndRegionalHostsAreRecognizedWithoutSpoofing(){
  for(String h:new String[]{"dashscope.aliyuncs.com","dashscope-intl.aliyuncs.com","dashscope-us.aliyuncs.com","llm-example.cn-beijing.maas.aliyuncs.com"})assertTrue(h,ProviderEndpoint.bailian(h));
  for(String h:new String[]{"evilmaas.aliyuncs.com","maas.aliyuncs.com.evil.test","api.deepseek.com.evil.test"})assertFalse(h,ProviderEndpoint.bailian(h));
 }
 @Test public void knownBareHostsResolveToChatAndPreserveFullEndpoints(){
  String[][] cases={{"https://coding.dashscope.aliyuncs.com","/v1"},{"https://api.openai.com","/v1"},{"https://api.deepseek.com","/v1"},{"https://dashscope-intl.aliyuncs.com","/compatible-mode/v1"},{"https://llm-example.cn-beijing.maas.aliyuncs.com","/compatible-mode/v1"},{"https://api.groq.com","/openai/v1"},{"https://openrouter.ai","/api/v1"},{"https://generativelanguage.googleapis.com","/v1beta/openai"},{"https://open.bigmodel.cn","/api/paas/v4"},{"https://ark.cn-beijing.volces.com","/api/v3"},{"https://api.fireworks.ai","/inference/v1"},{"https://api.z.ai","/api/paas/v4"},{"https://ark.ap-southeast.bytepluses.com","/api/v3"},{"https://qianfan.baidubce.com","/v2"},{"https://integrate.api.nvidia.com","/v1"},{"https://example.services.ai.azure.com","/openai/v1"}};
  for(String[] c:cases){String expected=c[0]+c[1]+"/chat/completions";assertEquals(expected,ProviderEndpoint.chat(c[0]));assertEquals(expected,ProviderEndpoint.chat(expected));assertEquals(c[0]+c[1]+"/models",ProviderEndpoint.models(expected));}
 }
 @Test public void regionalHostsResolveWithProviderDefaultsAndKeepExplicitPaths() {
  for (String host : new String[]{"project.cognitiveservices.azure.com", "project.openai.azure.cn",
          "project.cognitiveservices.azure.cn"}) {
   assertEndpointRoots(host, "/openai/v1");
   String deployment = "https://" + host + "/openai/deployments/model/chat/completions?api-version=2024-10-21";
   assertEquals(deployment, ProviderEndpoint.chat(deployment));
  }
  assertEndpointRoots("us.api.openai.com", "/v1");
  assertEndpointRoots("eu.api.openai.com", "/v1");
  for (String host : new String[]{"aiplatform.googleapis.com", "us-central1-aiplatform.googleapis.com"}) {
   assertTrue(host, ProviderEndpoint.gemini(host));
   assertEndpointRoots(host, "");
   String vertex = "https://" + host
       + "/v1/projects/project/locations/us-central1/endpoints/openapi/chat/completions?route=vertex";
   assertEquals(vertex, ProviderEndpoint.chat(vertex));
  }
  assertEndpointRoots("qianfan.bj.baidubce.com", "/v2");
  assertEndpointRoots("qianfan.cn-north-1.baidubce.com", "/v2");
 }

 @Test public void regionalHostLookalikesKeepGenericEndpointResolution() {
  for (String host : new String[]{"evilcognitiveservices.azure.com", "project.cognitiveservices.azure.com.example",
          "evilopenai.azure.cn", "project.openai.azure.cn.example",
          "evilcognitiveservices.azure.cn", "project.cognitiveservices.azure.cn.example",
          "evilapi.openai.com", "us.api.openai.com.example",
          "evilaiplatform.googleapis.com", "aiplatform.googleapis.com.example",
          "us-central1-aiplatform.googleapis.com.example", "x.us-central1-aiplatform.googleapis.com",
          "evilqianfan.bj.baidubce.com", "qianfan.bj.baidubce.com.example", "qianfan.bj.extra.baidubce.com"}) {
   assertFalse(host, ProviderEndpoint.gemini(host));
   assertEndpointRoots(host, "");
  }
 }

 private static void assertEndpointRoots(String host, String path) {
  String base = "https://" + host;
  assertEquals(host, base + path + "/chat/completions", ProviderEndpoint.chat(base));
  assertEquals(host, base + path + "/models", ProviderEndpoint.models(base));
 }

 @Test public void azureDeploymentQueryAndCustomGatewayPathArePreserved(){
  String url="https://example.openai.azure.com/openai/deployments/my-model/chat/completions?api-version=2024-10-21";
  assertEquals(url,ProviderEndpoint.chat(url));assertEquals("https://gateway.example/prefix/v1/chat/completions?version=1",ProviderEndpoint.chat("https://gateway.example/prefix/v1/?version=1"));
 }
 @Test public void unsafeAndNativeProtocolAddressesAreRejected(){
  for(String url:new String[]{"file:///etc/passwd","https://key:secret@example.com/v1","https://example.com/v1#secret","https://api.anthropic.com/v1/messages","https://generativelanguage.googleapis.com/v1beta/models/x:generateContent"}){
   try{ProviderEndpoint.chat(url);fail(url);}catch(IllegalArgumentException expected){}
  }
 }
 @Test public void bailianDisablesThinkingAndUnknownGatewayProbesReasoningEffort()throws Exception{
  for(String host:new String[]{"dashscope.aliyuncs.com","dashscope-intl.aliyuncs.com","llm-example.cn-beijing.maas.aliyuncs.com"}){
   JSONObject r=payload("https://"+host+"/compatible-mode/v1","qwen-test");
   assertFalse(r.getBoolean("enable_thinking"));assertFalse(r.getBoolean("stream")); // Pinned upstream core uses complete JSON responses.
  }
  JSONObject r=payload("https://gateway.example/v1","deepseek-test");
  assertEquals("none",r.getString("reasoning_effort"));
  assertFalse(r.has("thinking"));assertFalse(r.has("enable_thinking"));
 }
 @Test public void officialHeadersAndQueriesDoNotMoveKeysToWrongAuthFields()throws Exception{
  okhttp3.mockwebserver.MockWebServer server=new okhttp3.mockwebserver.MockWebServer();server.start();
  try{
   String[][] cases = {
       {"demo.openai.azure.com/openai/deployments/x/chat/completions?api-version=2024-10-21", "api-key"},
       {"project.cognitiveservices.azure.com", "api-key"},
       {"project.openai.azure.cn", "api-key"},
       {"project.cognitiveservices.azure.cn", "api-key"},
       {"evilcognitiveservices.azure.com", "Authorization"},
       {"project.cognitiveservices.azure.com.example", "Authorization"},
       {"evilopenai.azure.cn", "Authorization"},
       {"project.openai.azure.cn.example", "Authorization"},
       {"evilcognitiveservices.azure.cn", "Authorization"},
       {"project.cognitiveservices.azure.cn.example", "Authorization"},
       {"us.api.openai.com", "Authorization"},
       {"proxy.example/v1", "Authorization"}
   };
   for (String[] entry : cases) {
    server.enqueue(new okhttp3.mockwebserver.MockResponse().setBody("{}"));
    java.net.HttpURLConnection connection = (java.net.HttpURLConnection) server.url("/").url().openConnection();
    try {
     ProviderEndpoint.authenticate(connection, "https://" + entry[0], "FAKE");
     assertEquals(200, connection.getResponseCode());
     okhttp3.mockwebserver.RecordedRequest sent = server.takeRequest();
     boolean azure = entry[1].equals("api-key");
     assertEquals(entry[0], azure ? "FAKE" : null, sent.getHeader("api-key"));
     assertEquals(entry[0], azure ? null : "Bearer FAKE", sent.getHeader("Authorization"));
    } finally {
     connection.disconnect();
    }
   }
  }finally{server.shutdown();}
 }
 @Test public void jsonFallbackDoesNotReenableBailianThinking()throws Exception{
  TranslationSettings cfg = new TranslationSettings(true,
      "https://llm-example.cn-beijing.maas.aliyuncs.com/compatible-mode/v1",
      "deepseek-v4.1-flash", "faithful", "fixture-key", "stored_custom");
  ProviderRequestPolicy policy = new ProviderRequestPolicy(cfg);
  EndpointCapabilities first = policy.initial().beforePost();
  JSONObject r = policy.request(cfg, "Return JSON", new JSONObject(), 3072, first, false);
  var fallback = new ProviderRequestError("response_format unsupported").negotiate(r, policy, first, true);
  r = policy.request(cfg, "Return JSON", new JSONObject(), 3072, fallback.next(), false);
  assertFalse(r.has("response_format"));assertFalse(r.getBoolean("enable_thinking"));assertEquals(3072,r.getInt("max_tokens"));
 }
 @Test public void officialOpenAiUsesCompletionBudgetAndAnthropicUsesJsonPrompt()throws Exception{
  JSONObject a=payload("https://api.openai.com/v1","gpt-test");
  assertFalse(a.has("max_tokens"));assertEquals(3072,a.getInt("max_completion_tokens"));
  JSONObject b=payload("https://api.anthropic.com/v1","claude-test");
  assertFalse(b.has("response_format"));assertTrue(b.getJSONArray("messages").toString().contains("JSON"));
 }

}
