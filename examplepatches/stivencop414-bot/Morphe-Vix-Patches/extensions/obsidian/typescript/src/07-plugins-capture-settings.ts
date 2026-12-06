namespace PatchLab.PluginsPerf {
  export const pluginTimings: Array<{ id: string; ms: number; ok: boolean; error?: string }> = [];

  export function instrumentPluginLoader(): void {
    if (!PatchLab.isFeatureCompiled("plugin_performance_monitor")) return;
    const app = PatchLab.getApp();
    if (!app?.plugins || typeof app.plugins.loadPlugin !== "function") return;
    if ((app.plugins as any).__patchlabInstrumented) return;
    (app.plugins as any).__patchlabInstrumented = true;

    const orig = app.plugins.loadPlugin.bind(app.plugins);
    app.plugins.loadPlugin = async function (id: string) {
      const t0 = performance.now();
      try {
        const res = await orig(id);
        pluginTimings.push({ id, ms: Math.round(performance.now() - t0), ok: true });
        return res;
      } catch (e: any) {
        pluginTimings.push({ id, ms: Math.round(performance.now() - t0), ok: false, error: PatchLab.redact(String(e)) });
        throw e;
      }
    };
  }

  export function getPluginInventory(): Array<{ id: string; name: string; version: string; enabled: boolean }> {
    const app = PatchLab.getApp();
    const manifests = app?.plugins?.manifests || {};
    const enabled = app?.plugins?.enabledPlugins || new Set();
    return Object.keys(manifests).map((id) => ({
      id,
      name: manifests[id]?.name || id,
      version: manifests[id]?.version || "?",
      enabled: enabled.has(id)
    }));
  }
}

namespace PatchLab.Capture {
  export async function clipUrlOffline(url: string): Promise<string> {
    const app = PatchLab.getApp();
    if (!app) throw new Error("No active vault");
    const r = await PatchLab.nativeHttp({ url, method: "GET", timeoutMs: 25000 });
    if (!r.ok) throw new Error(`Clip fetch failed (${r.status}): ${r.error}`);
    const html = r.body || "";
    const titleMatch = html.match(/<title[^>]*>([^<]+)<\/title>/i);
    const title = (titleMatch ? titleMatch[1] : "WebClip").trim().replace(/[\\/:*?"<>|]/g, "_").slice(0, 80);
    let mdBody = html.replace(/<script[\s\S]*?<\/script>/gi, "").replace(/<style[\s\S]*?<\/style>/gi, "");
    try {
      const TurndownService = (window as any).TurndownService;
      if (typeof TurndownService === "function") {
        mdBody = new TurndownService({ headingStyle: "atx" }).turndown(mdBody);
      } else {
        mdBody = mdBody.replace(/<[^>]+>/g, " ").replace(/\s+/g, " ").trim();
      }
    } catch {}
    const folder = PatchLab.getPref("clipper_folder", "Clippings");
    await PatchLab.ensureFolder(app, folder);
    const path = PatchLab.sanitizePath(`${folder}/${title}-${Date.now().toString().slice(-4)}.md`);
    const full = `---\nsource: ${url}\nclipped: ${new Date().toISOString()}\n---\n\n# ${title}\n\n${mdBody}\n`;
    await app.vault.create(path, full);
    return path;
  }

  export function openUniversalCaptureModal(prefill?: any): void {
    const backdrop = document.createElement("div");
    backdrop.className = "pl-modal-backdrop";
    const defaultText = prefill?.text || "";
    const defaultTitle = prefill?.subject || "";
    backdrop.innerHTML = `<div class="pl-modal" style="max-width:560px">
      <div class="pl-modal-header"><h2>Universal Capture</h2><button class="pl-btn-sec" id="pl-cap-close">Close</button></div>
      <div class="pl-content">
        <div class="pl-card">
          <div style="margin-bottom:8px"><input class="pl-input" id="pl-cap-title" placeholder="Title (optional)" value="${defaultTitle.replace(/"/g, "&quot;")}"/></div>
          <div style="margin-bottom:8px"><input class="pl-input" id="pl-cap-url" placeholder="URL to clip offline (optional)"/></div>
          <div style="margin-bottom:8px"><textarea class="pl-textarea" id="pl-cap-body" placeholder="Captured text, markdown, or clipboard...">${defaultText}</textarea></div>
          <div style="display:flex;gap:8px;flex-wrap:wrap">
            <button class="pl-btn-sec" id="pl-cap-clip">Paste Clipboard</button>
            <button class="pl-btn-sec" id="pl-cap-web">Clip URL to Markdown</button>
            <button class="pl-btn" id="pl-cap-save">Save Note</button>
          </div>
        </div>
      </div>
    </div>`;
    document.body.appendChild(backdrop);
    backdrop.querySelector("#pl-cap-close")!.addEventListener("click", () => backdrop.remove());
    backdrop.querySelector("#pl-cap-clip")!.addEventListener("click", () => {
      const r = PatchLab.callNative<string>("readClipboardExplicit");
      if (r.ok && r.data) (backdrop.querySelector("#pl-cap-body") as HTMLTextAreaElement).value = r.data;
    });
    backdrop.querySelector("#pl-cap-web")!.addEventListener("click", async () => {
      const u = (backdrop.querySelector("#pl-cap-url") as HTMLInputElement).value.trim();
      if (!u) return;
      try {
        const p = await clipUrlOffline(u);
        PatchLab.notify("Clipped to " + p);
        backdrop.remove();
      } catch (e: any) { PatchLab.notify("Clip error: " + e.message); }
    });
    backdrop.querySelector("#pl-cap-save")!.addEventListener("click", async () => {
      const title = (backdrop.querySelector("#pl-cap-title") as HTMLInputElement).value.trim();
      const body = (backdrop.querySelector("#pl-cap-body") as HTMLTextAreaElement).value;
      await PatchLab.handleNativeEvent({ type: "quick_note", title, body, folder: PatchLab.getPref("quick_note_default_folder", "Inbox") });
      backdrop.remove();
    });
  }
}

namespace PatchLab.SettingsUI {
  const CATEGORIES = [
    { id: "general", label: "General" },
    { id: "appearance", label: "Apariencia" },
    { id: "android", label: "Android" },
    { id: "vaults", label: "Bóvedas" },
    { id: "backups", label: "Backups" },
    { id: "sync", label: "Sincronización" },
    { id: "ai", label: "Inteligencia Artificial" },
    { id: "agents", label: "Agentes" },
    { id: "mcp", label: "MCP" },
    { id: "security", label: "Seguridad" },
    { id: "privacy", label: "Privacidad" },
    { id: "performance", label: "Rendimiento" },
    { id: "plugins", label: "Plugins" },
    { id: "diagnostics", label: "Diagnóstico" },
    { id: "experimental", label: "Experimentales" }
  ];

  function toggleRow(key: string, label: string, desc: string, def: boolean): string {
    const checked = PatchLab.getPref(key, def) ? "checked" : "";
    return `<div class="pl-row"><div><label>${label}</label><div class="pl-desc">${desc}</div></div><input type="checkbox" data-pl-bool="${key}" ${checked}/></div>`;
  }

  function renderCategory(catId: string): string {
    const prof = PatchLab.AI.getActiveProfile();
    switch (catId) {
      case "general":
        return `<div class="pl-card"><h3>PatchLab Obsidian Advanced ${PatchLab.VERSION}</h3>
          ${toggleRow("hide_promos_enabled", "Hide Commercial Promotions", "Oculta banners promocionales de Sync, Publish y Catalyst manteniendo la gestión de cuenta.", true)}
          ${toggleRow("show_fab_button", "Floating PatchLab Button", "Muestra acceso rápido flotante a PatchLab Settings y AI Assistant.", true)}
          <div class="pl-row"><div><label>Cold Boot Telemetry</label><div class="pl-desc">Tiempo hasta runtime listo: ${PatchLab.bootReadyMs} ms</div></div><span class="pl-badge">Active</span></div>
        </div>`;
      case "appearance":
        return `<div class="pl-card"><h3>AMOLED & Layout</h3>
          ${toggleRow("amoled_theme_enabled", "Custom AMOLED Theme (#000000)", "Fondo negro puro para editor, barras, menús y barras nativas Android.", true)}
          ${toggleRow("force_tablet_enabled", "Force Tablet Layout", "Activa paneles simultáneos y diseño de pantalla grande (requiere recarga para matchMedia).", false)}
          ${toggleRow("navbar_patchlab_actions", "Custom Navigation Bar", "Agrega acceso directo de PatchLab en la barra móvil.", true)}
          <div class="pl-row"><div><label>Custom Accent Color (#RRGGBB)</label></div><input class="pl-input" style="max-width:130px" data-pl-str="amoled_accent_color" value="${PatchLab.getPref("amoled_accent_color", "#7c3aed")}"/></div>
          <div class="pl-row"><div><label>Layout Density</label></div><select class="pl-select" style="max-width:150px" data-pl-str="layout_density"><option value="default">Default</option><option value="compact" ${PatchLab.getPref("layout_density", "default") === "compact" ? "selected" : ""}>Compact</option><option value="spacious" ${PatchLab.getPref("layout_density", "default") === "spacious" ? "selected" : ""}>Spacious</option></select></div>
        </div>`;
      case "android":
        return `<div class="pl-card"><h3>Android Native Integration</h3>
          ${toggleRow("live_activities_enabled", "Live Activities Notifications", "Notificaciones dinámicas de progreso para sync, backups e IA.", true)}
          ${toggleRow("intent_automation_enabled", "Android Intent Automation (Tasker/MacroDroid)", "Permite intents explícitos md.obsidian.action.PATCHLAB_*.", false)}
          ${toggleRow("external_display_mode", "External Display / DeX Mode", "Optimiza densidad y paneles para monitores externos.", false)}
          <div style="display:flex;gap:8px;margin-top:10px;flex-wrap:wrap">
            <button class="pl-btn" data-pl-action="quick_note">Floating Quick Note</button>
            <button class="pl-btn-sec" data-pl-action="universal_capture">Universal Capture</button>
            <button class="pl-btn-sec" data-pl-action="pick_saf">Select SAF Vault Folder</button>
          </div>
        </div>`;
      case "vaults":
        return `<div class="pl-card"><h3>Vault Health, History & Attachments</h3>
          ${toggleRow("version_history_enabled", "Local Version History", "Guarda instantáneas locales antes de modificar notas.", true)}
          <div style="display:flex;gap:8px;margin-top:8px;flex-wrap:wrap">
            <button class="pl-btn" data-pl-action="vault_health">Run Vault Health Monitor</button>
            <button class="pl-btn-sec" data-pl-action="scan_attachments">Smart Attachment Scan</button>
            <button class="pl-btn-sec" data-pl-action="publish_html">Self-Hosted Publish (HTML)</button>
          </div>
          <pre id="pl-vault-output" style="font-size:11px;margin-top:8px;white-space:pre-wrap;color:#a5b4fc"></pre>
        </div>`;
      case "backups":
        return `<div class="pl-card"><h3>Advanced Backup & Encrypted Cloud Backup</h3>
          <div class="pl-row"><div><label>AES-256-GCM Passphrase (optional)</label><div class="pl-desc">Cifrado estándar PBKDF2-HMAC-SHA256 (310k iters) + AES-256-GCM</div></div><input type="password" class="pl-input" style="max-width:190px" id="pl-bkp-pass" placeholder="Min 8 chars"/></div>
          <div style="display:flex;gap:8px;margin-top:8px;flex-wrap:wrap">
            <button class="pl-btn" data-pl-action="backup_full">Create Full Backup</button>
            <button class="pl-btn-sec" data-pl-action="backup_inc">Incremental Backup</button>
          </div>
          <div class="pl-desc" style="margin-top:8px">Last backup: ${PatchLab.getPref("last_backup_path", "None")}</div>
        </div>`;
      case "sync":
        return `<div class="pl-card"><h3>Independent Sync Engine</h3>
          <div class="pl-row"><div><label>Provider</label></div><select class="pl-select" style="max-width:190px" data-pl-str="sync_provider">
            ${["gdrive", "onedrive", "webdav", "github", "s3", "selfhosted", "p2p"].map((id) => `<option value="${id}" ${PatchLab.getPref("sync_provider", "webdav") === id ? "selected" : ""}>${id.toUpperCase()}</option>`).join("")}
          </select></div>
          <div class="pl-row"><div><label>Google Drive Folder ID</label></div><input class="pl-input" style="max-width:220px" data-pl-str="sync_gdrive_folder_id" value="${PatchLab.getPref("sync_gdrive_folder_id", "")}"/></div>
          <div class="pl-row"><div><label>WebDAV / Self-Hosted URL</label></div><input class="pl-input" style="max-width:220px" data-pl-str="sync_webdav_url" value="${PatchLab.getPref("sync_webdav_url", "")}"/></div>
          <div class="pl-row"><div><label>GitHub Repo (owner/repo)</label></div><input class="pl-input" style="max-width:220px" data-pl-str="sync_github_repo" value="${PatchLab.getPref("sync_github_repo", "")}"/></div>
          ${toggleRow("sync_wifi_only", "Wi-Fi Only Policy", "Pausa sincronización en redes medidas.", false)}
          ${toggleRow("sync_battery_guard", "Battery Guard (<15%)", "Pausa sincronización con batería crítica.", true)}
          <div style="margin-top:8px"><button class="pl-btn" data-pl-action="run_sync">Sync Now</button></div>
        </div>`;
      case "ai":
        return `<div class="pl-card"><h3>PatchLab AI Gateway</h3>
          <div class="pl-row"><div><label>Active Provider</label></div><select class="pl-select" style="max-width:190px" data-pl-str="ai_active_profile">
            ${Object.keys(PatchLab.AI.DEFAULT_PROFILES).map((id) => `<option value="${id}" ${prof.id === id ? "selected" : ""}>${PatchLab.AI.DEFAULT_PROFILES[id].name}</option>`).join("")}
          </select></div>
          <div class="pl-row"><div><label>Base URL</label></div><input class="pl-input" style="max-width:230px" data-pl-str="ai_${prof.id}_baseUrl" value="${prof.baseUrl}"/></div>
          <div class="pl-row"><div><label>Model</label></div><input class="pl-input" style="max-width:230px" data-pl-str="ai_${prof.id}_model" value="${prof.model}"/></div>
          <div class="pl-row"><div><label>API Key (Android Keystore)</label><div class="pl-desc">${PatchLab.hasSecret(prof.secretKey) ? "Stored securely in Keystore" : "Not configured"}</div></div><input type="password" class="pl-input" style="max-width:190px" id="pl-ai-key" placeholder="Enter key to save"/></div>
          <div style="display:flex;gap:8px;margin-top:10px;flex-wrap:wrap">
            <button class="pl-btn" data-pl-action="save_ai_key">Save Key to Keystore</button>
            <button class="pl-btn-sec" data-pl-action="test_ai">Test Connection</button>
            <button class="pl-btn" data-pl-action="open_ai_panel">Open AI Assistant</button>
            <button class="pl-btn-sec" data-pl-action="index_rag">Build Semantic/RAG Index</button>
          </div>
          <pre id="pl-ai-test-out" style="font-size:11px;margin-top:8px;color:#86efac"></pre>
        </div>`;
      case "agents":
        return `<div class="pl-card"><h3>Obsidian Agent & Workflow Guardrails</h3>
          <div class="pl-desc">Strict vault boundary enabled · Prompt-injection untrusted data isolation active · Automatic rollback snapshots before note writes.</div>
          <div style="margin-top:10px;display:flex;gap:8px">
            <button class="pl-btn" data-pl-action="open_ai_panel">Launch Agent Console</button>
          </div>
          <div class="pl-desc" style="margin-top:8px">Audit log entries: ${PatchLab.AgentMcp.agentAuditLog.length}</div>
        </div>`;
      case "mcp":
        const srv = PatchLab.callNative("getEnvironmentInfo").data?.server || {};
        const masked = PatchLab.callNative<string>("getMcpTokenMasked").data || "N/A";
        return `<div class="pl-card"><h3>MCP Vault Server & Local REST API (127.0.0.1 Only)</h3>
          ${toggleRow("mcp_server_readonly", "Read-Only Mode (Recommended)", "Bloquea escrituras de agentes externos hasta autorizar.", true)}
          <div class="pl-row"><div><label>Status</label><div class="pl-desc">http://127.0.0.1:${srv.port || 27124}/mcp · Token: <code>${masked}</code></div></div><span class="pl-badge">${srv.running ? "RUNNING" : "STOPPED"}</span></div>
          <div style="display:flex;gap:8px;margin-top:8px;flex-wrap:wrap">
            <button class="pl-btn" data-pl-action="mcp_start">Start Loopback Server</button>
            <button class="pl-btn-sec" data-pl-action="mcp_stop">Stop Server</button>
            <button class="pl-btn-danger" data-pl-action="mcp_rotate">Rotate Bearer Token</button>
          </div>
        </div>`;
      case "security":
        return `<div class="pl-card"><h3>Biometric Lock & Keystore</h3>
          ${toggleRow("biometric_lock_enabled", "Biometric Vault Lock", "Bloqueo biométrico/credenciales al abrir o tras inactividad (bloqueo de interfaz; no sustituye cifrado de archivos).", false)}
          <div class="pl-row"><div><label>Inactivity Timeout (seconds)</label></div><input class="pl-input" style="max-width:110px" data-pl-num="biometric_timeout_sec" value="${PatchLab.getPref("biometric_timeout_sec", 60)}"/></div>
          <div style="margin-top:8px"><button class="pl-btn-sec" data-pl-action="lock_now">Lock Vault Now</button></div>
        </div>`;
      case "privacy":
        return `<div class="pl-card"><h3>Private Vault Mode</h3>
          ${toggleRow("private_vault_mode", "Private Vault Mode (FLAG_SECURE)", "Bloquea capturas de pantalla, grabación y vista previa en aplicaciones recientes.", false)}
          <div class="pl-desc" style="margin-top:6px">Notas con <code>#private</code> o <code>patchlab-exclude: true</code> quedan excluidas automáticamente de RAG y envío a IA.</div>
        </div>`;
      case "performance":
        const mem = PatchLab.callNative("getMemoryStats").data || {};
        return `<div class="pl-card"><h3>Startup Optimizer & Memory</h3>
          ${toggleRow("startup_optimizer_enabled", "Startup Optimizer", "Inicialización diferida de módulos no críticos.", true)}
          <div class="pl-desc">Cold boot to PatchLab ready: <strong>${PatchLab.bootReadyMs} ms</strong> · JVM Heap: ${mem.jvmUsedMb || 0}/${mem.jvmMaxMb || 0} MB · Indexed RAG chunks: ${PatchLab.AI.chunkIndex.length}</div>
          <div style="margin-top:8px"><button class="pl-btn-sec" data-pl-action="clear_webview_cache">Clear WebView Cache</button></div>
        </div>`;
      case "plugins":
        const inv = PatchLab.PluginsPerf.getPluginInventory();
        const timings = PatchLab.PluginsPerf.pluginTimings;
        return `<div class="pl-card"><h3>Advanced Plugin Manager & Performance Monitor</h3>
          <div class="pl-desc">Community plugins detected: ${inv.length} · Instrumented loads: ${timings.length}. Note: WebView plugin runtime shares one JS realm (no OS sandbox claim).</div>
          <pre style="font-size:11px;margin-top:8px">${JSON.stringify({ plugins: inv.slice(0, 20), timings: timings.slice(-15) }, null, 2)}</pre>
        </div>`;
      case "diagnostics":
        return `<div class="pl-card"><h3>WebView Controls & Redacted Logs</h3>
          <div class="pl-desc">JS Errors: ${((window as any).__patchlabErrors || []).length} · Console Errors: ${((window as any).__patchlabConsoleErrors || []).length}</div>
          <pre style="font-size:10px;max-height:38vh;overflow:auto;margin-top:8px">${JSON.stringify(PatchLab.diagnosticsLog.slice(-30), null, 2)}</pre>
        </div>`;
      default:
        return `<div class="pl-card"><h3>Experimental Features</h3>
          ${toggleRow("floating_vault_windows", "Floating Vault Windows", "Ventanas rápidas y multitarea experimental.", false)}
          ${toggleRow("advanced_ocr_enabled", "Advanced OCR (Vision API + PDF.js)", "Extracción de tablas y texto desde imágenes/PDF.", false)}
          <div class="pl-desc" style="margin-top:6px">Compiled feature flags: ${Object.keys(PatchLab.compiledFeatures).filter((k) => PatchLab.compiledFeatures[k]).join(", ") || "All"}</div>
        </div>`;
    }
  }

  export function openSettingsModal(initialCat: string = "general"): void {
    document.querySelector(".pl-modal-backdrop")?.remove();
    const backdrop = document.createElement("div");
    backdrop.className = "pl-modal-backdrop";
    let activeCat = initialCat;

    backdrop.innerHTML = `<div class="pl-modal">
      <div class="pl-modal-header">
        <h2>PatchLab Settings <span class="pl-badge">Obsidian Advanced</span></h2>
        <button class="pl-btn-sec" id="pl-set-close">Close</button>
      </div>
      <div class="pl-modal-body">
        <div class="pl-sidebar" id="pl-sidebar"></div>
        <div class="pl-content" id="pl-set-content"></div>
      </div>
    </div>`;
    document.body.appendChild(backdrop);

    const sidebar = backdrop.querySelector("#pl-sidebar") as HTMLElement;
    const content = backdrop.querySelector("#pl-set-content") as HTMLElement;

    const render = () => {
      sidebar.innerHTML = CATEGORIES.map((c) => `<button class="pl-cat-btn ${c.id === activeCat ? "active" : ""}" data-cat="${c.id}">${c.label}</button>`).join("");
      content.innerHTML = renderCategory(activeCat);
      sidebar.querySelectorAll("[data-cat]").forEach((btn) => {
        btn.addEventListener("click", () => { activeCat = (btn as HTMLElement).dataset.cat!; render(); });
      });
      content.querySelectorAll("[data-pl-bool]").forEach((el) => {
        el.addEventListener("change", () => {
          const k = (el as HTMLElement).dataset.plBool!;
          PatchLab.setPref(k, (el as HTMLInputElement).checked);
          PatchLab.Layout.applyAll();
        });
      });
      content.querySelectorAll("[data-pl-str]").forEach((el) => {
        el.addEventListener("change", () => {
          const k = (el as HTMLElement).dataset.plStr!;
          PatchLab.setPref(k, (el as HTMLInputElement).value);
          PatchLab.Layout.applyAll();
          if (k === "ai_active_profile") render();
        });
      });
      content.querySelectorAll("[data-pl-num]").forEach((el) => {
        el.addEventListener("change", () => {
          const k = (el as HTMLElement).dataset.plNum!;
          PatchLab.setPref(k, Number((el as HTMLInputElement).value) || 60);
        });
      });
      content.querySelectorAll("[data-pl-action]").forEach((btn) => {
        btn.addEventListener("click", async () => {
          const act = (btn as HTMLElement).dataset.plAction!;
          if (act === "quick_note") PatchLab.callNative("openFloatingQuickNote", "");
          else if (act === "universal_capture") { backdrop.remove(); PatchLab.Capture.openUniversalCaptureModal(); }
          else if (act === "pick_saf") PatchLab.callNative("pickSafFolder");
          else if (act === "lock_now") PatchLab.callNative("lockVaultNow");
          else if (act === "clear_webview_cache") { PatchLab.callNative("clearWebViewCache"); PatchLab.notify("WebView cache cleared"); }
          else if (act === "backup_full" || act === "backup_inc") {
            const pass = (content.querySelector("#pl-bkp-pass") as HTMLInputElement)?.value || "";
            await PatchLab.Storage.runQuickBackup(pass, act === "backup_inc");
            render();
          } else if (act === "run_sync") {
            await PatchLab.Sync.runSync();
          } else if (act === "save_ai_key") {
            const k = (content.querySelector("#pl-ai-key") as HTMLInputElement)?.value.trim();
            if (k) { PatchLab.setSecret(PatchLab.AI.getActiveProfile().secretKey, k); PatchLab.notify("API key saved in Android Keystore"); render(); }
          } else if (act === "test_ai") {
            const out = content.querySelector("#pl-ai-test-out") as HTMLElement;
            out.textContent = "Testing connection...";
            const r = await PatchLab.AI.testConnection();
            out.textContent = JSON.stringify(r, null, 2);
          } else if (act === "open_ai_panel") {
            backdrop.remove(); PatchLab.AgentMcp.openAiAssistantPanel();
          } else if (act === "index_rag") {
            const out = content.querySelector("#pl-ai-test-out") as HTMLElement;
            out.textContent = "Indexing vault...";
            const r = await PatchLab.AI.buildVaultIndex(false);
            out.textContent = JSON.stringify(r, null, 2);
          } else if (act === "mcp_start") {
            PatchLab.callNative("startLocalServer", 27124); render();
          } else if (act === "mcp_stop") {
            PatchLab.callNative("stopLocalServer"); render();
          } else if (act === "mcp_rotate") {
            PatchLab.callNative("rotateMcpToken"); PatchLab.notify("Rotated MCP bearer token"); render();
          } else if (act === "vault_health") {
            const out = content.querySelector("#pl-vault-output") as HTMLElement;
            out.textContent = JSON.stringify(PatchLab.Storage.runVaultHealthScan(), null, 2);
          } else if (act === "scan_attachments") {
            const out = content.querySelector("#pl-vault-output") as HTMLElement;
            out.textContent = "Scanning attachments...";
            out.textContent = JSON.stringify(await PatchLab.Storage.scanAttachments(), null, 2);
          } else if (act === "publish_html") {
            const app = PatchLab.getApp();
            const f = app?.workspace?.getActiveFile?.();
            if (!f) { PatchLab.notify("Open a note first to publish"); return; }
            if (confirm(`Publish '${f.path}' to static HTML folder?`)) {
              const out = await PatchLab.Sync.exportStaticSite("html", [f.path]);
              PatchLab.notify("Published static HTML to " + out);
            }
          }
        });
      });
    };
    backdrop.querySelector("#pl-set-close")!.addEventListener("click", () => backdrop.remove());
    render();
  }

  export function registerObsidianIntegration(): void {
    const app = PatchLab.getApp();
    if (!app) return;

    // Register commands in Obsidian Command Palette
    if (app.commands && typeof app.commands.addCommand === "function") {
      const cmds = [
        { id: "patchlab:open-settings", name: "PatchLab: Open Settings", callback: () => openSettingsModal() },
        { id: "patchlab:ai-assistant", name: "PatchLab: Open AI Assistant & Agent", callback: () => PatchLab.AgentMcp.openAiAssistantPanel() },
        { id: "patchlab:quick-note", name: "PatchLab: Floating Quick Note", callback: () => PatchLab.callNative("openFloatingQuickNote", "") },
        { id: "patchlab:universal-capture", name: "PatchLab: Universal Capture / Web Clipper", callback: () => PatchLab.Capture.openUniversalCaptureModal() },
        { id: "patchlab:sync-now", name: "PatchLab: Sync Vault Now", callback: () => PatchLab.Sync.runSync() },
        { id: "patchlab:backup-now", name: "PatchLab: Create Vault Backup", callback: () => PatchLab.Storage.runQuickBackup() },
        { id: "patchlab:vault-health", name: "PatchLab: Vault Health Monitor", callback: () => openSettingsModal("vaults") },
        { id: "patchlab:lock-vault", name: "PatchLab: Lock Vault Now", callback: () => PatchLab.callNative("lockVaultNow") }
      ];
      for (const c of cmds) {
        try { app.commands.addCommand(c); } catch {}
      }
    }

    // Floating quick launcher FAB (toggleable in Settings)
    if (PatchLab.getPref("show_fab_button", true) && !document.querySelector(".pl-fab")) {
      const fab = document.createElement("button");
      fab.className = "pl-fab";
      fab.setAttribute("aria-label", "PatchLab Settings");
      fab.textContent = "PL";
      fab.addEventListener("click", () => openSettingsModal());
      document.body.appendChild(fab);
    }
  }
}

// Bootstrap when DOM & Obsidian app are ready
(function bootstrapPatchLab() {
  PatchLab.initBridgeCallbacks();
  const initInfo = (window as any).__patchlabInitInfo || {};
  if (initInfo.compiledFeatures) PatchLab.compiledFeatures = initInfo.compiledFeatures;
  if (initInfo.prefs) PatchLab.prefs = { ...initInfo.prefs };

  // Refresh live environment from native bridge
  const env = PatchLab.callNative("getEnvironmentInfo");
  if (env.ok && env.data) {
    PatchLab.compiledFeatures = env.data.compiledFeatures || PatchLab.compiledFeatures;
    PatchLab.prefs = { ...PatchLab.prefs, ...(env.data.prefs || {}) };
  }

  const start = () => {
    PatchLab.Layout.applyAll();
    const waitApp = () => {
      const app = PatchLab.getApp();
      if (app && app.vault && app.workspace) {
        PatchLab.bootReadyMs = Math.round(performance.now() - ((window as any).__patchlabBootStart || 0));
        PatchLab.log("Core", `Obsidian ready in ${PatchLab.bootReadyMs}ms; PatchLab ${PatchLab.VERSION} mounted`);
        PatchLab.Layout.applyAll();
        PatchLab.SettingsUI.registerObsidianIntegration();
        PatchLab.Storage.initVersionHistory();
        PatchLab.PluginsPerf.instrumentPluginLoader();
        const pending = PatchLab.callNative<string>("consumePendingNativeEvent");
        if (pending.ok && pending.data) {
          try { PatchLab.handleNativeEvent(JSON.parse(pending.data)); } catch {}
        }
        return;
      }
      setTimeout(waitApp, 250);
    };
    waitApp();
  };

  if (document.readyState === "loading") {
    document.addEventListener("DOMContentLoaded", start);
  } else {
    start();
  }
  (window as any).PatchLab = PatchLab;
})();
