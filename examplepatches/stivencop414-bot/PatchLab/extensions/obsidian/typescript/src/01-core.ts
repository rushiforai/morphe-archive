namespace PatchLab {
  export interface NativeResponse<T = any> {
    ok: boolean;
    data?: T;
    error?: string;
  }

  export interface CompiledFeatures {
    [key: string]: boolean;
  }

  export const VERSION = "1.0.0-obsidian-1.15.1";
  export let compiledFeatures: CompiledFeatures = {};
  export let prefs: Record<string, any> = {};
  export let diagnosticsLog: Array<{ ts: number; level: string; mod: string; msg: string }> = [];
  export let bootReadyMs = 0;

  const pendingHttp = new Map<string, (res: any) => void>();
  const pendingOAuthRefresh = new Map<string, (res: any) => void>();
  const activeStreams = new Map<string, { onLine: (line: string) => void; onDone: (ev: any) => void }>();

  export function redact(text: string): string {
    return String(text || "")
      .replace(/(Bearer\s+)[A-Za-z0-9._\-]{8,}/gi, "$1[REDACTED]")
      .replace(/sk-[A-Za-z0-9_\-]{12,}/gi, "[REDACTED_KEY]")
      .replace(/AIza[A-Za-z0-9_\-]{20,}/gi, "[REDACTED_KEY]")
      .replace(/gh[pousr]_[A-Za-z0-9]{16,}/gi, "[REDACTED_TOKEN]")
      .replace(/plmcp_[a-f0-9]{16,}/gi, "[REDACTED_MCP]");
  }

  export function log(mod: string, msg: string, level: string = "INFO"): void {
    diagnosticsLog.push({ ts: Date.now(), level, mod, msg: redact(msg) });
    if (diagnosticsLog.length > 300) diagnosticsLog.shift();
  }

  export function hasNative(): boolean {
    return typeof (window as any).PatchLabNative === "object" && (window as any).PatchLabNative !== null;
  }

  export function callNative<T = any>(method: string, ...args: any[]): NativeResponse<T> {
    if (!hasNative()) return { ok: false, error: "PatchLabNative bridge unavailable" };
    try {
      const raw = (window as any).PatchLabNative[method](...args);
      return JSON.parse(raw);
    } catch (e: any) {
      return { ok: false, error: redact(String(e)) };
    }
  }

  export function isFeatureCompiled(key: string): boolean {
    if (Object.keys(compiledFeatures).length === 0) return true;
    return compiledFeatures[key] === true;
  }

  export function getPref<T = any>(key: string, def: any): T {
    if (prefs[key] !== undefined) return prefs[key] as T;
    try {
      const ls = localStorage.getItem("patchlab_" + key);
      if (ls !== null) return JSON.parse(ls) as T;
    } catch {}
    return def;
  }

  export function setPref(key: string, val: any): void {
    prefs[key] = val;
    try { localStorage.setItem("patchlab_" + key, JSON.stringify(val)); } catch {}
    if (hasNative()) {
      if (typeof val === "boolean") callNative("setPrefBool", key, val);
      else if (typeof val === "number") callNative("setPrefLong", key, Math.floor(val));
      else callNative("setPrefString", key, typeof val === "string" ? val : JSON.stringify(val));
    }
  }

  export function getUiLanguage(): "auto" | "en" | "es" {
    const raw = String(getPref("ui_language", "auto") || "auto").toLowerCase();
    if (raw === "en") return "en";
    if (raw === "es") return "es";
    return "auto";
  }

  export function setUiLanguage(lang: string): void {
    const norm = lang === "en" ? "en" : (lang === "es" ? "es" : "auto");
    setPref("ui_language", norm);
  }

  export function isSpanishUi(): boolean {
    const lang = getUiLanguage();
    if (lang === "es") return true;
    if (lang === "en") return false;
    try {
      const navLang = (typeof navigator !== "undefined" && (navigator.language || (navigator as any).userLanguage)) || "";
      return String(navLang).toLowerCase().startsWith("es");
    } catch {
      return false;
    }
  }

  export function tr(en: string, es: string): string {
    return isSpanishUi() ? es : en;
  }

  export function escapeHtml(s: string): string {
    return String(s ?? "")
      .replace(/&/g, "&amp;")
      .replace(/</g, "&lt;")
      .replace(/>/g, "&gt;")
      .replace(/"/g, "&quot;")
      .replace(/'/g, "&#39;");
  }

  export function encodePathSegments(path: string): string {
    return String(path || "")
      .replace(/\\/g, "/")
      .split("/")
      .filter((seg) => seg.length > 0)
      .map((seg) => encodeURIComponent(seg))
      .join("/");
  }

  export function utf8ToBase64(text: string): string {
    if (typeof TextEncoder !== "undefined") {
      const bytes = new TextEncoder().encode(text);
      let bin = "";
      const chunk = 0x8000;
      for (let i = 0; i < bytes.length; i += chunk) {
        bin += String.fromCharCode.apply(null, Array.from(bytes.subarray(i, i + chunk)) as any);
      }
      return btoa(bin);
    }
    return btoa(unescape(encodeURIComponent(text)));
  }

  export function base64ToUtf8(b64: string): string {
    const clean = String(b64 || "").replace(/\s+/g, "");
    const bin = atob(clean);
    if (typeof TextDecoder !== "undefined") {
      const bytes = new Uint8Array(bin.length);
      for (let i = 0; i < bin.length; i++) bytes[i] = bin.charCodeAt(i);
      return new TextDecoder("utf-8").decode(bytes);
    }
    return decodeURIComponent(escape(bin));
  }

  export function setSecret(key: string, val: string): boolean {
    const r = callNative("setSecret", key, val);
    return r.ok;
  }

  export function hasSecret(key: string): boolean {
    const r = callNative<boolean>("hasSecret", key);
    return !!(r.ok && r.data);
  }

  export function deleteSecret(key: string): boolean {
    return callNative("deleteSecret", key).ok;
  }

  export function getApp(): any {
    return (window as any).app || null;
  }

  export function notify(msg: string, ms: number = 3500): void {
    try {
      const NoticeCtor = (window as any).Notice;
      if (typeof NoticeCtor === "function") {
        new NoticeCtor("[PatchLab] " + msg, ms);
        return;
      }
    } catch {}
    log("UI", "Notice: " + msg);
  }

  export function nativeHttp(spec: {
    url: string;
    method?: string;
    headers?: Record<string, string>;
    body?: string;
    bodyBase64?: string;
    timeoutMs?: number;
    responseBase64?: boolean;
  }): Promise<{ ok: boolean; status: number; headers?: Record<string, string>; body?: string; bodyBase64?: string; error?: string }> {
    return new Promise((resolve) => {
      if (!hasNative()) {
        // Browser/test fallback
        fetch(spec.url, {
          method: spec.method || "GET",
          headers: spec.headers,
          body: spec.body
        })
          .then(async (r) => ({ ok: r.ok, status: r.status, body: await r.text() }))
          .then(resolve)
          .catch((e) => resolve({ ok: false, status: 0, error: redact(String(e)) }));
        return;
      }
      const reqId = "req_" + Date.now() + "_" + Math.random().toString(36).slice(2, 8);
      pendingHttp.set(reqId, resolve);
      const r = callNative("httpRequest", reqId, JSON.stringify(spec));
      if (!r.ok) {
        pendingHttp.delete(reqId);
        resolve({ ok: false, status: 0, error: r.error });
      }
    });
  }

  export function nativeStream(
    spec: { url: string; method?: string; headers?: Record<string, string>; body?: string; timeoutMs?: number },
    onLine: (line: string) => void
  ): { reqId: string; done: Promise<any>; cancel: () => void } {
    const reqId = "str_" + Date.now() + "_" + Math.random().toString(36).slice(2, 8);
    let resolveDone: (v: any) => void = () => {};
    const done = new Promise<any>((res) => { resolveDone = res; });
    activeStreams.set(reqId, { onLine, onDone: resolveDone });
    if (hasNative()) {
      const r = callNative("httpStream", reqId, JSON.stringify(spec));
      if (!r.ok) {
        activeStreams.delete(reqId);
        resolveDone({ done: true, error: r.error });
      }
    } else {
      resolveDone({ done: true, error: "Native streaming bridge required" });
    }
    return {
      reqId,
      done,
      cancel: () => {
        if (hasNative()) callNative("httpCancel", reqId);
        activeStreams.delete(reqId);
        resolveDone({ done: true, cancelled: true });
      }
    };
  }

  export function isSafeVaultPath(p: string): boolean {
    if (!p || p.startsWith("/") || p.startsWith("\\") || p.includes("\0")) return false;
    const parts = p.replace(/\\/g, "/").split("/");
    return !parts.some((seg) => seg === "..");
  }

  export function sanitizePath(p: string): string {
    const clean = p.replace(/\\/g, "/").replace(/^\/+/, "").trim();
    if (!isSafeVaultPath(clean)) throw new Error("Unsafe vault path blocked: " + p);
    return clean;
  }

  export async function ensureFolder(app: any, folderPath: string): Promise<void> {
    if (!folderPath) return;
    const clean = sanitizePath(folderPath);
    const segs = clean.split("/").filter(Boolean);
    let cur = "";
    for (const s of segs) {
      cur = cur ? cur + "/" + s : s;
      if (!app.vault.getAbstractFileByPath(cur)) {
        try { await app.vault.createFolder(cur); } catch {}
      }
    }
  }

  export function ensureFreshOAuthToken(provider: "gdrive" | "onedrive"): Promise<{ ok: boolean; refreshed?: boolean; status?: any; error?: string }> {
    return new Promise((resolve) => {
      if (!hasNative()) {
        resolve({ ok: true, refreshed: false });
        return;
      }
      const reqId = "oauth_" + Date.now() + "_" + Math.random().toString(36).slice(2, 8);
      pendingOAuthRefresh.set(reqId, resolve);
      const r = callNative("ensureFreshOAuthToken", reqId, provider);
      if (!r.ok) {
        pendingOAuthRefresh.delete(reqId);
        resolve({ ok: false, error: r.error });
      }
    });
  }

  export function initBridgeCallbacks(): void {
    (window as any).__patchlabOnHttpResult = (reqId: string, json: string) => {
      const cb = pendingHttp.get(reqId);
      if (cb) {
        pendingHttp.delete(reqId);
        try { cb(JSON.parse(json)); } catch (e) { cb({ ok: false, status: 0, error: String(e) }); }
      }
    };
    (window as any).__patchlabOnOAuthRefresh = (reqId: string, json: string) => {
      const cb = pendingOAuthRefresh.get(reqId);
      if (cb) {
        pendingOAuthRefresh.delete(reqId);
        try { cb(JSON.parse(json)); } catch (e) { cb({ ok: false, error: String(e) }); }
      }
    };
    (window as any).__patchlabOnStreamEvent = (reqId: string, json: string) => {
      const st = activeStreams.get(reqId);
      if (!st) return;
      try {
        const ev = JSON.parse(json);
        if (ev.done) {
          activeStreams.delete(reqId);
          st.onDone(ev);
        } else if (typeof ev.line === "string") {
          st.onLine(ev.line);
        }
      } catch {}
    };
    (window as any).__patchlabOnNativeEvent = (_id: string, json: string) => {
      try {
        const ev = JSON.parse(json);
        handleNativeEvent(ev);
      } catch (e) {
        log("Core", "Native event parse err: " + e, "ERROR");
      }
    };
    (window as any).__patchlabOnServerRpc = async (callId: string, json: string) => {
      try {
        const req = JSON.parse(json);
        const resp = await PatchLab.McpServer.handleHttpRpc(req);
        callNative("resolveServerRpc", callId, JSON.stringify(resp));
      } catch (e: any) {
        callNative("resolveServerRpc", callId, JSON.stringify({ status: 500, body: JSON.stringify({ error: redact(String(e)) }) }));
      }
    };
  }

  export async function handleNativeEvent(ev: any): Promise<void> {
    const app = getApp();
    if (!ev || !ev.type) return;
    log("NativeEvent", "Received " + ev.type);
    if (ev.type === "oauth_device_code") {
      notify(tr(
        `GitHub code: ${ev.userCode} (enter it in browser)`,
        `Código GitHub: ${ev.userCode} (ingrésalo en el navegador)`
      ));
      try { window.dispatchEvent(new CustomEvent("patchlab-oauth-updated", { detail: ev })); } catch {}
      return;
    }

    if (ev.type === "oauth_result") {
      if (ev.ok) {
        const who = ev.email || ev.displayName || ev.provider;
        const label = ev.provider === "gdrive" ? "Google Drive" : (ev.provider === "github" ? "GitHub" : "OneDrive");
        notify(tr(`Signed in to ${label} (${who})`, `Sesión iniciada en ${label} (${who})`));
      } else {
        notify(tr(
          `Sign-in error (${ev.provider}): ${ev.error || "failed"}`,
          `Error al iniciar sesión (${ev.provider}): ${ev.error || "falló"}`
        ));
      }
      try { window.dispatchEvent(new CustomEvent("patchlab-oauth-updated", { detail: ev })); } catch {}
      return;
    }

    if (!app || !app.vault) return;

    if (ev.type === "quick_note") {
      const folder = ev.folder || getPref("quick_note_default_folder", "Inbox");
      await ensureFolder(app, folder);
      const ts = new Date().toISOString().replace(/[:.]/g, "-").slice(0, 19);
      const safeTitle = (ev.title || ("QuickNote-" + ts)).replace(/[\\/:*?"<>|]/g, "_");
      const filePath = sanitizePath((folder ? folder + "/" : "") + safeTitle + ".md");
      const tagsLine = ev.tags ? `\ntags: [${ev.tags.split(/\s+/).map((t: string) => t.replace(/^#/, "")).filter(Boolean).join(", ")}]` : "";
      const md = `---\ncreated: ${new Date().toISOString()}\nsource: patchlab-quick-note${tagsLine}\n---\n\n${ev.body || ""}\n`;
      await app.vault.create(filePath, md);
      notify(tr("Saved Quick Note: ", "Nota rápida guardada: ") + filePath);
    } else if (ev.type === "append_daily") {
      const today = new Date().toISOString().slice(0, 10);
      const path = sanitizePath(getPref("daily_folder", "Daily") + "/" + today + ".md");
      await ensureFolder(app, getPref("daily_folder", "Daily"));
      const existing = app.vault.getAbstractFileByPath(path);
      const stamp = new Date().toTimeString().slice(0, 5);
      const line = `\n- **${stamp}** ${ev.tags || ""} ${ev.body || ""}\n`;
      if (existing) {
        await app.vault.append(existing, line);
      } else {
        await app.vault.create(path, `# ${today}\n${line}`);
      }
      notify(tr("Appended to daily note: ", "Añadido a la nota diaria: ") + path);
    } else if (ev.type === "share_capture") {
      PatchLab.Capture.openUniversalCaptureModal(ev);
    } else if (ev.type === "intent_automation") {
      if (ev.action === "md.obsidian.action.PATCHLAB_SYNC_NOW") {
        PatchLab.Sync.runSync();
      } else if (ev.action === "md.obsidian.action.PATCHLAB_BACKUP_NOW") {
        PatchLab.Storage.runQuickBackup();
      } else if (ev.action === "md.obsidian.action.PATCHLAB_OPEN_SETTINGS") {
        PatchLab.SettingsUI.openSettingsModal();
      } else if (ev.action === "md.obsidian.action.PATCHLAB_AI_PROMPT" && ev.prompt) {
        PatchLab.AgentMcp.openAiAssistantPanel(ev.prompt);
      }
    }
  }
}
