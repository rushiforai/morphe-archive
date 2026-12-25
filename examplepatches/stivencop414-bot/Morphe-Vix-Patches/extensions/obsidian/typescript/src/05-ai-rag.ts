namespace PatchLab.AI {
  export interface AiProfile {
    id: string;
    name: string;
    providerType: "openai" | "anthropic" | "gemini" | "openrouter" | "ollama" | "lmstudio" | "llamacpp" | "custom";
    baseUrl: string;
    model: string;
    embeddingModel: string;
    secretKey: string;
    temperature: number;
    topP: number;
    maxTokens: number;
    contextWindow: number;
    reasoningEffort: "none" | "low" | "medium" | "high";
    timeoutMs: number;
    streaming: boolean;
    fallbackProfileId?: string;
    maxSessionTokens?: number;
  }

  export interface ChatMessage {
    role: "system" | "user" | "assistant";
    content: string;
  }

  export interface UsageStats {
    requests: number;
    promptTokens: number;
    completionTokens: number;
    lastLatencyMs: number;
    errors: number;
  }

  export const stats: UsageStats = { requests: 0, promptTokens: 0, completionTokens: 0, lastLatencyMs: 0, errors: 0 };

  export const DEFAULT_PROFILES: Record<string, AiProfile> = {
    openai: {
      id: "openai", name: "OpenAI-Compatible", providerType: "openai",
      baseUrl: "https://api.openai.com/v1", model: "gpt-4o-mini", embeddingModel: "text-embedding-3-small",
      secretKey: "ai_key_openai", temperature: 0.3, topP: 1.0, maxTokens: 2048, contextWindow: 128000,
      reasoningEffort: "none", timeoutMs: 45000, streaming: true
    },
    anthropic: {
      id: "anthropic", name: "Anthropic Claude", providerType: "anthropic",
      baseUrl: "https://api.anthropic.com/v1", model: "claude-sonnet-4-20250514", embeddingModel: "",
      secretKey: "ai_key_anthropic", temperature: 0.3, topP: 1.0, maxTokens: 2048, contextWindow: 200000,
      reasoningEffort: "none", timeoutMs: 45000, streaming: true
    },
    gemini: {
      id: "gemini", name: "Google Gemini", providerType: "gemini",
      baseUrl: "https://generativelanguage.googleapis.com/v1beta", model: "gemini-2.5-flash", embeddingModel: "text-embedding-004",
      secretKey: "ai_key_gemini", temperature: 0.3, topP: 0.95, maxTokens: 2048, contextWindow: 1000000,
      reasoningEffort: "none", timeoutMs: 45000, streaming: true
    },
    openrouter: {
      id: "openrouter", name: "OpenRouter", providerType: "openrouter",
      baseUrl: "https://openrouter.ai/api/v1", model: "openai/gpt-4o-mini", embeddingModel: "openai/text-embedding-3-small",
      secretKey: "ai_key_openrouter", temperature: 0.3, topP: 1.0, maxTokens: 2048, contextWindow: 128000,
      reasoningEffort: "none", timeoutMs: 45000, streaming: true
    },
    ollama: {
      id: "ollama", name: "Ollama (Local/LAN)", providerType: "ollama",
      baseUrl: "http://127.0.0.1:11434", model: "llama3.2", embeddingModel: "nomic-embed-text",
      secretKey: "ai_key_ollama", temperature: 0.3, topP: 0.95, maxTokens: 2048, contextWindow: 32768,
      reasoningEffort: "none", timeoutMs: 60000, streaming: true
    },
    lmstudio: {
      id: "lmstudio", name: "LM Studio (Local/LAN)", providerType: "lmstudio",
      baseUrl: "http://127.0.0.1:1234/v1", model: "local-model", embeddingModel: "text-embedding-nomic-embed-text-v1.5",
      secretKey: "ai_key_lmstudio", temperature: 0.3, topP: 0.95, maxTokens: 2048, contextWindow: 32768,
      reasoningEffort: "none", timeoutMs: 60000, streaming: true
    },
    llamacpp: {
      id: "llamacpp", name: "llama.cpp Server", providerType: "llamacpp",
      baseUrl: "http://127.0.0.1:8080/v1", model: "default", embeddingModel: "default",
      secretKey: "ai_key_llamacpp", temperature: 0.3, topP: 0.95, maxTokens: 2048, contextWindow: 16384,
      reasoningEffort: "none", timeoutMs: 60000, streaming: true
    }
  };

  export function getActiveProfile(): AiProfile {
    const id = PatchLab.getPref("ai_active_profile", "openai");
    const base = DEFAULT_PROFILES[id] || DEFAULT_PROFILES.openai;
    return {
      ...base,
      baseUrl: PatchLab.getPref(`ai_${id}_baseUrl`, base.baseUrl),
      model: PatchLab.getPref(`ai_${id}_model`, base.model),
      embeddingModel: PatchLab.getPref(`ai_${id}_embeddingModel`, base.embeddingModel),
      temperature: Number(PatchLab.getPref(`ai_${id}_temperature`, base.temperature)),
      maxTokens: Number(PatchLab.getPref(`ai_${id}_maxTokens`, base.maxTokens)),
      reasoningEffort: PatchLab.getPref(`ai_${id}_reasoningEffort`, base.reasoningEffort) as any,
      timeoutMs: Number(PatchLab.getPref(`ai_${id}_timeoutMs`, base.timeoutMs)),
      streaming: PatchLab.getPref(`ai_${id}_streaming`, base.streaming)
    };
  }

  export function buildRequestSpec(profile: AiProfile, messages: ChatMessage[], stream: boolean): { url: string; headers: Record<string, string>; body: string } {
    const base = profile.baseUrl.replace(/\/+$/, "");
    if (profile.providerType === "anthropic") {
      const sys = messages.filter((m) => m.role === "system").map((m) => m.content).join("\n\n");
      const chat = messages.filter((m) => m.role !== "system");
      return {
        url: `${base}/messages`,
        headers: {
          "Content-Type": "application/json",
          "x-api-key": `{{SECRET:${profile.secretKey}}}`,
          "anthropic-version": "2023-06-01"
        },
        body: JSON.stringify({ model: profile.model, max_tokens: profile.maxTokens, temperature: profile.temperature, system: sys || undefined, messages: chat, stream })
      };
    }
    if (profile.providerType === "gemini") {
      const ep = stream ? "streamGenerateContent?alt=sse" : "generateContent";
      const contents = messages.filter((m) => m.role !== "system").map((m) => ({
        role: m.role === "assistant" ? "model" : "user",
        parts: [{ text: m.content }]
      }));
      const sysText = messages.filter((m) => m.role === "system").map((m) => m.content).join("\n");
      return {
        url: `${base}/models/${encodeURIComponent(profile.model)}:${ep}`,
        headers: {
          "Content-Type": "application/json",
          "x-goog-api-key": `{{SECRET:${profile.secretKey}}}`
        },
        body: JSON.stringify({
          systemInstruction: sysText ? { parts: [{ text: sysText }] } : undefined,
          contents,
          generationConfig: { temperature: profile.temperature, topP: profile.topP, maxOutputTokens: profile.maxTokens }
        })
      };
    }
    if (profile.providerType === "ollama") {
      return {
        url: `${base}/api/chat`,
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({ model: profile.model, messages, stream, options: { temperature: profile.temperature, num_predict: profile.maxTokens } })
      };
    }
    // OpenAI / OpenRouter / LM Studio / llama.cpp / Custom
    const headers: Record<string, string> = { "Content-Type": "application/json" };
    if (PatchLab.hasSecret(profile.secretKey)) {
      headers["Authorization"] = `Bearer {{SECRET:${profile.secretKey}}}`;
    }
    const bodyObj: any = {
      model: profile.model,
      messages,
      temperature: profile.temperature,
      top_p: profile.topP,
      max_tokens: profile.maxTokens,
      stream
    };
    if (profile.reasoningEffort && profile.reasoningEffort !== "none") {
      bodyObj.reasoning_effort = profile.reasoningEffort;
    }
    return { url: `${base}/chat/completions`, headers, body: JSON.stringify(bodyObj) };
  }

  export async function testConnection(profile: AiProfile = getActiveProfile()): Promise<{ ok: boolean; latencyMs: number; models: string[]; error?: string }> {
    const t0 = performance.now();
    const base = profile.baseUrl.replace(/\/+$/, "");
    let url = `${base}/models`;
    const headers: Record<string, string> = {};
    if (profile.providerType === "ollama") {
      url = `${base}/api/tags`;
    } else if (profile.providerType === "gemini") {
      url = `${base}/models`;
      headers["x-goog-api-key"] = `{{SECRET:${profile.secretKey}}}`;
    } else if (profile.providerType === "anthropic") {
      url = `${base}/models`;
      headers["x-api-key"] = `{{SECRET:${profile.secretKey}}}`;
      headers["anthropic-version"] = "2023-06-01";
    } else if (PatchLab.hasSecret(profile.secretKey)) {
      headers["Authorization"] = `Bearer {{SECRET:${profile.secretKey}}}`;
    }
    const r = await PatchLab.nativeHttp({ url, method: "GET", headers, timeoutMs: 15000 });
    const latencyMs = Math.round(performance.now() - t0);
    if (!r.ok) return { ok: false, latencyMs, models: [], error: r.error || `HTTP ${r.status}` };
    const models: string[] = [];
    try {
      const j = JSON.parse(r.body || "{}");
      if (Array.isArray(j.data)) j.data.forEach((m: any) => m.id && models.push(m.id));
      else if (Array.isArray(j.models)) j.models.forEach((m: any) => (m.name || m.id) && models.push(m.name || m.id));
    } catch {}
    return { ok: true, latencyMs, models: models.slice(0, 100) };
  }

  export async function chat(
    messages: ChatMessage[],
    onToken?: (delta: string) => void,
    profile: AiProfile = getActiveProfile()
  ): Promise<{ text: string; latencyMs: number; cancelled?: boolean; error?: string; cancel?: () => void }> {
    const budget = Number(PatchLab.getPref("ai_token_budget", 500000));
    if (stats.promptTokens + stats.completionTokens >= budget) {
      return { text: "", latencyMs: 0, error: `Token budget reached (${budget} tokens)` };
    }
    const t0 = performance.now();
    stats.requests++;
    const useStream = !!(onToken && profile.streaming && PatchLab.hasNative());
    const spec = buildRequestSpec(profile, messages, useStream);

    if (useStream && onToken) {
      let full = "";
      let streamErr = "";
      const handle = PatchLab.nativeStream({ url: spec.url, method: "POST", headers: spec.headers, body: spec.body, timeoutMs: profile.timeoutMs }, (line) => {
        const trimmed = line.trim();
        if (!trimmed || trimmed === "data: [DONE]") return;
        const jsonStr = trimmed.startsWith("data:") ? trimmed.slice(5).trim() : trimmed;
        try {
          const obj = JSON.parse(jsonStr);
          if (obj.error) {
            streamErr = typeof obj.error === "string" ? obj.error : (obj.error.message || JSON.stringify(obj.error));
            return;
          }
          let delta = "";
          if (obj.choices?.[0]?.delta?.content) delta = obj.choices[0].delta.content;
          else if (obj.delta?.text) delta = obj.delta.text;
          else if (obj.candidates?.[0]?.content?.parts?.[0]?.text) delta = obj.candidates[0].content.parts[0].text;
          else if (obj.message?.content) delta = obj.message.content;
          if (delta) { full += delta; onToken(delta); }
        } catch {}
      });
      const fin = await handle.done;
      const latencyMs = Math.round(performance.now() - t0);
      stats.lastLatencyMs = latencyMs;
      const promptChars = messages.reduce((acc, m) => acc + (m.content ? m.content.length : 0), 0);
      stats.promptTokens += Math.ceil(promptChars / 4);
      stats.completionTokens += Math.ceil(full.length / 4);
      const errMsg = fin.error || streamErr;
      if (errMsg) { stats.errors++; return { text: full, latencyMs, error: errMsg }; }
      return { text: full, latencyMs, cancelled: !!fin.cancelled };
    }

    const r = await PatchLab.nativeHttp({ url: spec.url, method: "POST", headers: spec.headers, body: spec.body, timeoutMs: profile.timeoutMs });
    const latencyMs = Math.round(performance.now() - t0);
    stats.lastLatencyMs = latencyMs;
    if (!r.ok) { stats.errors++; return { text: "", latencyMs, error: r.error || `HTTP ${r.status}: ${(r.body || "").slice(0, 200)}` }; }
    try {
      const j = JSON.parse(r.body || "{}");
      let text = "";
      if (j.choices?.[0]?.message?.content) text = j.choices[0].message.content;
      else if (j.content?.[0]?.text) text = j.content[0].text;
      else if (j.candidates?.[0]?.content?.parts?.[0]?.text) text = j.candidates[0].content.parts[0].text;
      else if (j.message?.content) text = j.message.content;
      if (j.usage) {
        stats.promptTokens += j.usage.prompt_tokens || j.usage.input_tokens || 0;
        stats.completionTokens += j.usage.completion_tokens || j.usage.output_tokens || 0;
      } else {
        stats.completionTokens += Math.ceil(text.length / 4);
      }
      return { text, latencyMs };
    } catch (e: any) {
      stats.errors++;
      return { text: "", latencyMs, error: String(e) };
    }
  }

  // Hybrid Semantic Vault Search + Vault RAG Engine (Remote Embeddings + Offline BM25/TF-IDF Vector Engine)
  export interface VaultChunk {
    id: string;
    path: string;
    heading: string;
    text: string;
    tokens: Record<string, number>;
    embedding?: number[];
    mtime: number;
  }

  export let chunkIndex: VaultChunk[] = [];

  export function tokenize(text: string): string[] {
    return text.toLowerCase().replace(/[^a-z0-9\u00c0-\u024f]+/g, " ").split(" ").filter((w) => w.length >= 2);
  }

  export function isExcludedFromRag(path: string, content: string): boolean {
    if (path.toLowerCase().includes("private/") || path.toLowerCase().includes("secret/")) return true;
    if (/patchlab-exclude:\s*true/i.test(content) || /(?:^|\s)#private(?:\s|$)/i.test(content)) return true;
    return false;
  }

  export function chunkNote(path: string, content: string, mtime: number, maxChars: number = 900): VaultChunk[] {
    const sections = content.split(/\n(?=#{1,3}\s+)/);
    const out: VaultChunk[] = [];
    let idx = 0;
    for (const sec of sections) {
      const firstLine = sec.split("\n")[0] || "";
      const heading = firstLine.startsWith("#") ? firstLine.replace(/^#+\s*/, "").trim() : "Introduction";
      for (let off = 0; off < sec.length; off += maxChars) {
        const piece = sec.slice(off, off + maxChars).trim();
        if (!piece) continue;
        const tf: Record<string, number> = {};
        for (const t of tokenize(piece)) tf[t] = (tf[t] || 0) + 1;
        out.push({ id: `${path}#${idx++}`, path, heading, text: piece, tokens: tf, mtime });
      }
    }
    return out;
  }

  export async function buildVaultIndex(useRemoteEmbeddings: boolean = false): Promise<{ notes: number; chunks: number; skippedSensitive: number; elapsedMs: number }> {
    const t0 = performance.now();
    const app = PatchLab.getApp();
    if (!app || !app.vault) return { notes: 0, chunks: 0, skippedSensitive: 0, elapsedMs: 0 };
    const files = app.vault.getMarkdownFiles();
    const next: VaultChunk[] = [];
    let skipped = 0;
    for (const f of files) {
      const txt = await app.vault.cachedRead(f);
      if (isExcludedFromRag(f.path, txt)) { skipped++; continue; }
      next.push(...chunkNote(f.path, txt, f.stat?.mtime || Date.now()));
    }
    if (useRemoteEmbeddings) {
      const prof = getActiveProfile();
      if (prof.embeddingModel) {
        for (let i = 0; i < Math.min(next.length, 64); i++) {
          const emb = await fetchEmbedding(prof, next[i].text);
          if (emb) next[i].embedding = emb;
        }
      }
    }
    chunkIndex = next;
    return { notes: files.length - skipped, chunks: next.length, skippedSensitive: skipped, elapsedMs: Math.round(performance.now() - t0) };
  }

  export function buildEmbeddingRequestSpec(prof: AiProfile, input: string): { url: string; headers: Record<string, string>; body: string } | null {
    if (!prof.embeddingModel || prof.providerType === "anthropic") return null;
    const base = prof.baseUrl.replace(/\/+$/, "");
    if (prof.providerType === "gemini") {
      return {
        url: `${base}/models/${encodeURIComponent(prof.embeddingModel)}:embedContent`,
        headers: {
          "Content-Type": "application/json",
          "x-goog-api-key": `{{SECRET:${prof.secretKey}}}`
        },
        body: JSON.stringify({ content: { parts: [{ text: input }] } })
      };
    }
    const url = prof.providerType === "ollama" ? `${base}/api/embeddings` : `${base}/embeddings`;
    const headers: Record<string, string> = { "Content-Type": "application/json" };
    if (PatchLab.hasSecret(prof.secretKey)) headers["Authorization"] = `Bearer {{SECRET:${prof.secretKey}}}`;
    const body = prof.providerType === "ollama"
      ? JSON.stringify({ model: prof.embeddingModel, prompt: input })
      : JSON.stringify({ model: prof.embeddingModel, input });
    return { url, headers, body };
  }

  async function fetchEmbedding(prof: AiProfile, input: string): Promise<number[] | null> {
    const spec = buildEmbeddingRequestSpec(prof, input);
    if (!spec) return null;
    const r = await PatchLab.nativeHttp({ url: spec.url, method: "POST", headers: spec.headers, body: spec.body, timeoutMs: 20000 });
    if (!r.ok) return null;
    try {
      const j = JSON.parse(r.body || "{}");
      if (Array.isArray(j.data?.[0]?.embedding)) return j.data[0].embedding;
      if (Array.isArray(j.embedding?.values)) return j.embedding.values;
      if (Array.isArray(j.embedding)) return j.embedding;
      return null;
    } catch { return null; }
  }

  function cosine(a: number[], b: number[]): number {
    let dot = 0, na = 0, nb = 0;
    const n = Math.min(a.length, b.length);
    for (let i = 0; i < n; i++) { dot += a[i] * b[i]; na += a[i] * a[i]; nb += b[i] * b[i]; }
    return na && nb ? dot / (Math.sqrt(na) * Math.sqrt(nb)) : 0;
  }

  export async function semanticSearch(query: string, topK: number = 8): Promise<Array<{ chunk: VaultChunk; score: number }>> {
    if (chunkIndex.length === 0) await buildVaultIndex(false);
    const qTokens = tokenize(query);
    let queryEmbedding: number[] | null = null;
    if (chunkIndex.some((ch) => Array.isArray(ch.embedding) && ch.embedding.length > 0)) {
      const prof = getActiveProfile();
      if (prof.embeddingModel) {
        try { queryEmbedding = await fetchEmbedding(prof, query); } catch {}
      }
    }
    const scored = chunkIndex.map((ch) => {
      let score = 0;
      for (const qt of qTokens) {
        if (ch.tokens[qt]) score += 1 + Math.log(1 + ch.tokens[qt]);
        if (ch.path.toLowerCase().includes(qt)) score += 1.5;
        if (ch.heading.toLowerCase().includes(qt)) score += 1.2;
      }
      if (queryEmbedding && ch.embedding && ch.embedding.length > 0) {
        const sim = cosine(queryEmbedding, ch.embedding);
        if (sim > 0.15) score += sim * 6.0;
      }
      return { chunk: ch, score };
    });
    scored.sort((a, b) => b.score - a.score);
    return scored.filter((s) => s.score > 0).slice(0, topK);
  }

  export async function buildRagContext(query: string, tokenBudget: number = 2000): Promise<{ context: string; citations: string[] }> {
    const hits = await semanticSearch(query, 10);
    const maxChars = tokenBudget * 4;
    let used = 0;
    const parts: string[] = [];
    const citations: string[] = [];
    for (const h of hits) {
      const snippet = `[Source: [[${h.chunk.path.replace(/\.md$/, "")}]] — ${h.chunk.heading}]\n${h.chunk.text}\n`;
      if (used + snippet.length > maxChars) break;
      parts.push(snippet);
      used += snippet.length;
      if (!citations.includes(h.chunk.path)) citations.push(h.chunk.path);
    }
    return { context: parts.join("\n---\n"), citations };
  }

  // AI Auto-Linking: find unlinked note titles & similar notes
  export async function suggestAutoLinks(filePath: string): Promise<Array<{ target: string; reason: string }>> {
    const app = PatchLab.getApp();
    if (!app) return [];
    const f = app.vault.getAbstractFileByPath(filePath);
    if (!f) return [];
    const content = await app.vault.cachedRead(f);
    const lower = content.toLowerCase();
    const out: Array<{ target: string; reason: string }> = [];
    for (const other of app.vault.getMarkdownFiles()) {
      if (other.path === filePath || other.basename.length < 4) continue;
      if (lower.includes(other.basename.toLowerCase()) && !content.includes(`[[${other.basename}`)) {
        out.push({ target: other.basename, reason: "Exact title mention (unlinked)" });
      }
    }
    return out.slice(0, 20);
  }
}
