const sleep = (ms) => new Promise((r) => setTimeout(r, ms));

export function resolveLlmConfig() {
  const overrideModel = (process.env.QA_LLM_MODEL || "").trim();

  if (process.env.QA_LLM_API_KEY && process.env.QA_LLM_BASE_URL) {
    return {
      provider: "custom",
      baseUrl: process.env.QA_LLM_BASE_URL.replace(/\/+$/, ""),
      apiKey: process.env.QA_LLM_API_KEY,
      model: overrideModel || "gpt-4.1-mini",
      supportsVision: process.env.QA_LLM_VISION !== "false",
      timeoutMs: 60_000,
    };
  }
  if (process.env.OPENAI_API_KEY) {
    return {
      provider: "openai",
      baseUrl: (process.env.QA_LLM_BASE_URL || "https://api.openai.com/v1").replace(/\/+$/, ""),
      apiKey: process.env.OPENAI_API_KEY,
      model: overrideModel || "gpt-4.1-mini",
      supportsVision: true,
      timeoutMs: 60_000,
    };
  }
  if (process.env.OPENROUTER_API_KEY) {
    return {
      provider: "openrouter",
      baseUrl: (process.env.QA_LLM_BASE_URL || "https://openrouter.ai/api/v1").replace(/\/+$/, ""),
      apiKey: process.env.OPENROUTER_API_KEY,
      model: overrideModel || "openai/gpt-4.1-mini",
      supportsVision: true,
      timeoutMs: 60_000,
    };
  }
  if (process.env.GEMINI_API_KEY) {
    return {
      provider: "gemini",
      baseUrl: (process.env.QA_LLM_BASE_URL || "https://generativelanguage.googleapis.com/v1beta/openai").replace(/\/+$/, ""),
      apiKey: process.env.GEMINI_API_KEY,
      model: overrideModel || "gemini-2.5-flash",
      supportsVision: true,
      timeoutMs: 60_000,
    };
  }
  if (process.env.OLLAMA_BASE_URL) {
    return {
      provider: "ollama",
      baseUrl: process.env.OLLAMA_BASE_URL.replace(/\/+$/, ""),
      apiKey: "ollama",
      model: overrideModel || (process.env.OLLAMA_MODEL || "qwen2.5:3b").trim(),
      supportsVision: false,
      timeoutMs: 120_000,
    };
  }
  return null;
}

export function extractJsonObject(raw) {
  const trimmed = String(raw || "").trim();
  if (!trimmed) throw new Error("Empty LLM completion content");
  try {
    return JSON.parse(trimmed);
  } catch {
    const fenced = trimmed.match(/```(?:json)?\s*([\s\S]*?)```/i);
    if (fenced) {
      return JSON.parse(fenced[1].trim());
    }
    const first = trimmed.indexOf("{");
    const last = trimmed.lastIndexOf("}");
    if (first >= 0 && last > first) {
      return JSON.parse(trimmed.slice(first, last + 1));
    }
    throw new Error(`Invalid JSON from LLM: ${trimmed.slice(0, 180)}`);
  }
}

export async function callChatJson({
  systemPrompt,
  userText,
  imageBase64Jpeg = null,
  maxTokens = 550,
  temperature = 0.1,
}) {
  const cfg = resolveLlmConfig();
  if (!cfg) {
    return {
      status: "no_provider",
      provider: "none",
      model: null,
      data: null,
      error: "No BYOK LLM secret or cloud-runner OLLAMA_BASE_URL configured (GitHub Models retired July 2026)",
    };
  }

  const endpoint = `${cfg.baseUrl}/chat/completions`;
  const effectiveMaxTokens = cfg.provider === "ollama" ? Math.min(maxTokens, 360) : maxTokens;
  const effectiveTemp = cfg.provider === "ollama" ? 0.1 : temperature;
  const userContent =
    cfg.supportsVision && imageBase64Jpeg
      ? [
          { type: "text", text: userText },
          { type: "image_url", image_url: { url: `data:image/jpeg;base64,${imageBase64Jpeg}` } },
        ]
      : userText;

  let lastResult = null;
  for (let attempt = 0; attempt < 3; attempt++) {
    try {
      const res = await fetch(endpoint, {
        method: "POST",
        headers: {
          "Content-Type": "application/json",
          Accept: "application/json",
          Authorization: `Bearer ${cfg.apiKey}`,
          "User-Agent": "morphe-e2e-cloud/1.0",
        },
        body: JSON.stringify({
          model: cfg.model,
          messages: [
            { role: "system", content: systemPrompt },
            { role: "user", content: userContent },
          ],
          max_tokens: effectiveMaxTokens,
          temperature: effectiveTemp,
          response_format: { type: "json_object" },
        }),
        signal: AbortSignal.timeout(cfg.timeoutMs),
      });

      const text = await res.text();
      if (!res.ok) {
        lastResult = {
          status: `http_${res.status}`,
          provider: cfg.provider,
          model: cfg.model,
          data: null,
          error: `HTTP ${res.status} from ${endpoint} (${cfg.model}): ${text.slice(0, 240)}`,
        };
        if (res.status === 429 || res.status >= 500) {
          await sleep(1500 * (attempt + 1));
          continue;
        }
        return lastResult;
      }

      let outer;
      try {
        outer = JSON.parse(text);
      } catch {
        return {
          status: "non_json_response",
          provider: cfg.provider,
          model: cfg.model,
          data: null,
          error: `Non-JSON body from ${endpoint}: ${text.slice(0, 180)}`,
        };
      }

      const content = outer?.choices?.[0]?.message?.content;
      if (!content) {
        lastResult = {
          status: "empty_completion",
          provider: cfg.provider,
          model: cfg.model,
          data: null,
          error: `Empty completion from ${cfg.model}`,
        };
        await sleep(1000);
        continue;
      }

      const parsed = extractJsonObject(content);
      return { status: "ok", provider: cfg.provider, model: cfg.model, data: parsed, error: null };
    } catch (err) {
      lastResult = {
        status: "error",
        provider: cfg.provider,
        model: cfg.model,
        data: null,
        error: `LLM request error (${cfg.provider}/${cfg.model}): ${err?.message || String(err)}`,
      };
      await sleep(1500 * (attempt + 1));
    }
  }
  return lastResult;
}

export async function callChatText({ systemPrompt, userText, maxTokens = 450 }) {
  const cfg = resolveLlmConfig();
  if (!cfg) {
    return {
      usedLlm: false,
      provider: "none",
      model: null,
      notes: "Judge LLM unavailable: No BYOK LLM secret or cloud-runner OLLAMA_BASE_URL configured",
    };
  }

  const endpoint = `${cfg.baseUrl}/chat/completions`;
  const effectiveMaxTokens = cfg.provider === "ollama" ? Math.min(maxTokens, 400) : maxTokens;

  let lastReason = "unknown";
  for (let attempt = 0; attempt < 3; attempt++) {
    try {
      const res = await fetch(endpoint, {
        method: "POST",
        headers: {
          "Content-Type": "application/json",
          Accept: "application/json",
          Authorization: `Bearer ${cfg.apiKey}`,
          "User-Agent": "morphe-e2e-cloud/1.0",
        },
        body: JSON.stringify({
          model: cfg.model,
          max_tokens: effectiveMaxTokens,
          temperature: 0.1,
          messages: [
            { role: "system", content: systemPrompt },
            { role: "user", content: userText },
          ],
        }),
        signal: AbortSignal.timeout(cfg.timeoutMs),
      });

      const text = await res.text();
      if (!res.ok) {
        lastReason = `Judge LLM HTTP ${res.status} (${cfg.provider}/${cfg.model}): ${text.slice(0, 180)}`;
        if (res.status === 429 || res.status >= 500) {
          await sleep(1500 * (attempt + 1));
          continue;
        }
        return { usedLlm: false, provider: cfg.provider, model: cfg.model, notes: lastReason };
      }

      let outer;
      try {
        outer = JSON.parse(text);
      } catch {
        return {
          usedLlm: false,
          provider: cfg.provider,
          model: cfg.model,
          notes: `Judge LLM non-JSON response from ${endpoint}: ${text.slice(0, 120)}`,
        };
      }

      const content = outer?.choices?.[0]?.message?.content?.trim();
      if (content) {
        return { usedLlm: true, provider: cfg.provider, model: cfg.model, notes: content };
      }
      lastReason = `Empty Judge LLM completion from ${cfg.provider}/${cfg.model}`;
    } catch (err) {
      lastReason = `Judge LLM error (${cfg.provider}/${cfg.model}): ${err?.message || String(err)}`;
      await sleep(1500 * (attempt + 1));
    }
  }
  return { usedLlm: false, provider: cfg.provider, model: cfg.model, notes: lastReason };
}
