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
      enabled: typeof enabled?.has === "function" ? enabled.has(id) : false
    }));
  }
}

namespace PatchLab.Capture {
  export async function clipUrlOffline(url: string): Promise<string> {
    const app = PatchLab.getApp();
    if (!app) throw new Error("No active vault");
    const r = await PatchLab.nativeHttp({ url, method: "GET", timeoutMs: 25000 });
    if (!r.ok) throw new Error(`Clip fetch failed (${r.status}): ${r.error || "HTTP " + r.status}`);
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
    const tr = PatchLab.tr;
    const esc = PatchLab.escapeHtml;
    const backdrop = document.createElement("div");
    backdrop.className = "pl-modal-backdrop";
    const defaultText = prefill?.text || "";
    const defaultTitle = prefill?.subject || "";
    backdrop.innerHTML = `<div class="pl-modal" style="max-width:560px">
      <div class="pl-modal-header"><h2>${tr("Universal Capture", "Captura universal")}</h2><button class="pl-btn-sec" id="pl-cap-close">${tr("Close", "Cerrar")}</button></div>
      <div class="pl-content">
        <div class="pl-card">
          <div style="margin-bottom:8px"><input class="pl-input" id="pl-cap-title" placeholder="${tr("Title (optional)", "Título (opcional)")}" value="${esc(defaultTitle)}"/></div>
          <div style="margin-bottom:8px"><input class="pl-input" id="pl-cap-url" placeholder="${tr("URL to clip offline (optional)", "URL para recortar sin conexión (opcional)")}"/></div>
          <div style="margin-bottom:8px"><textarea class="pl-textarea" id="pl-cap-body" placeholder="${tr("Captured text, markdown, or clipboard...", "Texto capturado, markdown o portapapeles...")}">${esc(defaultText)}</textarea></div>
          <div style="display:flex;gap:8px;flex-wrap:wrap">
            <button class="pl-btn-sec" id="pl-cap-clip">${tr("Paste Clipboard", "Pegar portapapeles")}</button>
            <button class="pl-btn-sec" id="pl-cap-web">${tr("Clip URL to Markdown", "Recortar URL a Markdown")}</button>
            <button class="pl-btn" id="pl-cap-save">${tr("Save Note", "Guardar nota")}</button>
          </div>
        </div>
      </div>
    </div>`;
    document.body.appendChild(backdrop);
    const closeCap = () => {
      window.removeEventListener("keydown", onEsc);
      backdrop.remove();
    };
    const onEsc = (ev: KeyboardEvent) => { if (ev.key === "Escape") closeCap(); };
    window.addEventListener("keydown", onEsc);
    backdrop.addEventListener("click", (ev) => { if (ev.target === backdrop) closeCap(); });
    backdrop.querySelector("#pl-cap-close")!.addEventListener("click", closeCap);
    backdrop.querySelector("#pl-cap-clip")!.addEventListener("click", () => {
      const r = PatchLab.callNative<string>("readClipboardExplicit");
      if (r.ok && r.data) (backdrop.querySelector("#pl-cap-body") as HTMLTextAreaElement).value = r.data;
    });
    backdrop.querySelector("#pl-cap-web")!.addEventListener("click", async () => {
      const u = (backdrop.querySelector("#pl-cap-url") as HTMLInputElement).value.trim();
      if (!u) return;
      try {
        const p = await clipUrlOffline(u);
        PatchLab.notify(tr("Clipped to ", "Recortado en ") + p);
        closeCap();
      } catch (e: any) { PatchLab.notify(tr("Clip error: ", "Error al recortar: ") + e.message); }
    });
    backdrop.querySelector("#pl-cap-save")!.addEventListener("click", async () => {
      const title = (backdrop.querySelector("#pl-cap-title") as HTMLInputElement).value.trim();
      const body = (backdrop.querySelector("#pl-cap-body") as HTMLTextAreaElement).value;
      await PatchLab.handleNativeEvent({ type: "quick_note", title, body, folder: PatchLab.getPref("quick_note_default_folder", "Inbox") });
      closeCap();
    });
  }
}

namespace PatchLab.SettingsUI {
  const CATEGORIES = [
    { id: "general", en: "General", es: "General" },
    { id: "appearance", en: "Appearance", es: "Apariencia" },
    { id: "android", en: "Android", es: "Android" },
    { id: "vaults", en: "Vaults", es: "Bóvedas" },
    { id: "backups", en: "Backups", es: "Backups" },
    { id: "sync", en: "Sync", es: "Sincronización" },
    { id: "ai", en: "Artificial Intelligence", es: "Inteligencia Artificial" },
    { id: "agents", en: "Agents", es: "Agentes" },
    { id: "mcp", en: "MCP", es: "MCP" },
    { id: "security", en: "Security", es: "Seguridad" },
    { id: "privacy", en: "Privacy", es: "Privacidad" },
    { id: "performance", en: "Performance", es: "Rendimiento" },
    { id: "plugins", en: "Plugins", es: "Plugins" },
    { id: "diagnostics", en: "Diagnostics", es: "Diagnóstico" },
    { id: "experimental", en: "Experimental", es: "Experimentales" }
  ];

  function toggleRow(key: string, label: string, desc: string, def: boolean): string {
    const checked = PatchLab.getPref(key, def) ? "checked" : "";
    return `<div class="pl-row"><div><label>${label}</label><div class="pl-desc">${desc}</div></div><input type="checkbox" data-pl-bool="${key}" ${checked}/></div>`;
  }

  function renderCategory(catId: string): string {
    const tr = PatchLab.tr;
    const esc = PatchLab.escapeHtml;
    const prof = PatchLab.AI.getActiveProfile();
    switch (catId) {
      case "general": {
        const uiLang = PatchLab.getUiLanguage();
        return `<div class="pl-card"><h3>PatchLab Obsidian Advanced ${esc(PatchLab.VERSION)}</h3>
          <div class="pl-row">
            <div><label>${tr("Menu Language / Idioma", "Idioma del menú / Language")}</label><div class="pl-desc">${tr("Switch PatchLab menus between Automatic, English, and Español.", "Cambia los menús de PatchLab entre Automático, English y Español.")}</div></div>
            <select class="pl-select" style="max-width:170px" data-pl-str="ui_language">
              <option value="auto" ${uiLang === "auto" ? "selected" : ""}>${tr("Auto (System)", "Auto (Sistema)")}</option>
              <option value="en" ${uiLang === "en" ? "selected" : ""}>English</option>
              <option value="es" ${uiLang === "es" ? "selected" : ""}>Español</option>
            </select>
          </div>
          ${toggleRow("hide_promos_enabled", tr("Hide Commercial Promotions", "Ocultar promociones comerciales"), tr("Hides Sync, Publish, and Catalyst promotional banners while keeping account management.", "Oculta banners promocionales de Sync, Publish y Catalyst manteniendo la gestión de cuenta."), true)}
          ${toggleRow("show_fab_button", tr("Floating PatchLab Button", "Botón flotante PatchLab"), tr("Shows a floating quick shortcut to PatchLab Settings and AI Assistant.", "Muestra acceso rápido flotante a PatchLab Settings y AI Assistant."), true)}
          <div class="pl-row"><div><label>${tr("Cold Boot Telemetry", "Telemetría de arranque en frío")}</label><div class="pl-desc">${tr("Time until runtime ready:", "Tiempo hasta runtime listo:")} ${PatchLab.bootReadyMs} ms</div></div><span class="pl-badge">${tr("Active", "Activo")}</span></div>
        </div>`;
      }
      case "appearance":
        return `<div class="pl-card"><h3>${tr("AMOLED & Layout", "AMOLED y Diseño")}</h3>
          ${toggleRow("amoled_theme_enabled", tr("Custom AMOLED Theme (#000000)", "Tema AMOLED personalizado (#000000)"), tr("Pure black background for editor, toolbars, menus, and native Android bars.", "Fondo negro puro para editor, barras, menús y barras nativas Android."), true)}
          ${toggleRow("force_tablet_enabled", tr("Force Tablet Layout", "Forzar diseño de tableta"), tr("Enables split panes and large-screen layout (requires reload for matchMedia).", "Activa paneles simultáneos y diseño de pantalla grande (requiere recarga para matchMedia)."), false)}
          ${toggleRow("navbar_patchlab_actions", tr("Custom Navigation Bar", "Barra de navegación personalizada"), tr("Adds a PatchLab shortcut to the mobile navigation bar.", "Agrega acceso directo de PatchLab en la barra móvil."), true)}
          <div class="pl-row"><div><label>${tr("Custom Accent Color (#RRGGBB)", "Color de acento personalizado (#RRGGBB)")}</label></div><input class="pl-input" style="max-width:130px" data-pl-str="amoled_accent_color" value="${esc(PatchLab.getPref("amoled_accent_color", "#7c3aed"))}"/></div>
          <div class="pl-row"><div><label>${tr("Layout Density", "Densidad de interfaz")}</label></div><select class="pl-select" style="max-width:150px" data-pl-str="layout_density"><option value="default">${tr("Default", "Por defecto")}</option><option value="compact" ${PatchLab.getPref("layout_density", "default") === "compact" ? "selected" : ""}>${tr("Compact", "Compacto")}</option><option value="spacious" ${PatchLab.getPref("layout_density", "default") === "spacious" ? "selected" : ""}>${tr("Spacious", "Espacioso")}</option></select></div>
        </div>`;
      case "android":
        return `<div class="pl-card"><h3>${tr("Android Native Integration", "Integración nativa de Android")}</h3>
          ${toggleRow("live_activities_enabled", tr("Live Activities Notifications", "Notificaciones Live Activities"), tr("Dynamic progress notifications for sync, backups, and AI.", "Notificaciones dinámicas de progreso para sync, backups e IA."), true)}
          ${toggleRow("intent_automation_enabled", tr("Android Intent Automation (Tasker/MacroDroid)", "Automatización por Intents Android (Tasker/MacroDroid)"), tr("Allows explicit md.obsidian.action.PATCHLAB_* intents.", "Permite intents explícitos md.obsidian.action.PATCHLAB_*."), false)}
          ${toggleRow("external_display_mode", tr("External Display / DeX Mode", "Modo pantalla externa / DeX"), tr("Optimizes density and panels for external monitors.", "Optimiza densidad y paneles para monitores externos."), false)}
          <div style="display:flex;gap:8px;margin-top:10px;flex-wrap:wrap">
            <button class="pl-btn" data-pl-action="quick_note">${tr("Floating Quick Note", "Nota rápida flotante")}</button>
            <button class="pl-btn-sec" data-pl-action="universal_capture">${tr("Universal Capture", "Captura universal")}</button>
            <button class="pl-btn-sec" data-pl-action="pick_saf">${tr("Select SAF Vault Folder", "Elegir carpeta SAF")}</button>
          </div>
        </div>`;
      case "vaults":
        return `<div class="pl-card"><h3>${tr("Vault Health, History & Attachments", "Salud de bóveda, historial y adjuntos")}</h3>
          ${toggleRow("version_history_enabled", tr("Local Version History", "Historial local de versiones"), tr("Saves local snapshots before modifying notes.", "Guarda instantáneas locales antes de modificar notas."), true)}
          <div style="display:flex;gap:8px;margin-top:8px;flex-wrap:wrap">
            <button class="pl-btn" data-pl-action="vault_health">${tr("Run Vault Health Monitor", "Analizar salud de bóveda")}</button>
            <button class="pl-btn-sec" data-pl-action="scan_attachments">${tr("Smart Attachment Scan", "Escanear adjuntos")}</button>
            <button class="pl-btn-sec" data-pl-action="publish_html">${tr("Self-Hosted Publish (HTML)", "Publicar HTML estático")}</button>
          </div>
          <pre id="pl-vault-output" style="font-size:11px;margin-top:8px;white-space:pre-wrap;color:#a5b4fc"></pre>
        </div>`;
      case "backups":
        return `<div class="pl-card"><h3>${tr("Advanced Backup & Encrypted Cloud Backup", "Respaldos avanzados y cifrado")}</h3>
          <div class="pl-row"><div><label>${tr("AES-256-GCM Passphrase (optional)", "Frase de cifrado AES-256-GCM (opcional)")}</label><div class="pl-desc">${tr("Standard PBKDF2-HMAC-SHA256 (310k iters) + AES-256-GCM encryption", "Cifrado estándar PBKDF2-HMAC-SHA256 (310k iters) + AES-256-GCM")}</div></div><input type="password" class="pl-input" style="max-width:190px" id="pl-bkp-pass" placeholder="${tr("Min 8 chars", "Mín. 8 caracteres")}"/></div>
          <div style="display:flex;gap:8px;margin-top:8px;flex-wrap:wrap">
            <button class="pl-btn" data-pl-action="backup_full">${tr("Create Full Backup", "Crear respaldo completo")}</button>
            <button class="pl-btn-sec" data-pl-action="backup_inc">${tr("Incremental Backup", "Respaldo incremental")}</button>
          </div>
          <div class="pl-desc" style="margin-top:8px">${tr("Last backup:", "Último respaldo:")} ${esc(PatchLab.getPref("last_backup_path", tr("None", "Ninguno")))}</div>
        </div>`;
      case "sync": {
        const sp = PatchLab.getPref("sync_provider", "gdrive");
        let providerBody = "";
        if (sp === "gdrive" || sp === "onedrive") {
          const isG = sp === "gdrive";
          const st = PatchLab.callNative("getOAuthStatus", sp).data || {};
          const connected = !!st.connected || PatchLab.hasSecret(isG ? "sync_gdrive_token" : "sync_onedrive_token");
          const who = st.email || st.displayName || (connected ? tr("Account connected", "Cuenta conectada") : tr("Not signed in", "Sin iniciar sesión"));
          const folderLabel = isG
            ? (PatchLab.getPref("sync_gdrive_folder_name", "") || PatchLab.getPref("sync_gdrive_folder_id", tr("Not selected", "Sin seleccionar")))
            : PatchLab.getPref("sync_onedrive_path", "ObsidianVault");
          const gScope = PatchLab.getPref("oauth_gdrive_scope", "https://www.googleapis.com/auth/drive");
          providerBody = `
            <div class="pl-row">
              <div><label>${isG ? tr("Google Account", "Cuenta Google") : tr("Microsoft Account", "Cuenta Microsoft")}</label><div class="pl-desc">${esc(who)}${st.hasRefreshToken ? tr(" · Auto-refresh active", " · Auto-refresh activo") : ""}</div></div>
              <span class="pl-badge">${connected ? tr("CONNECTED", "CONECTADO") : tr("DISCONNECTED", "DESCONECTADO")}</span>
            </div>
            <div class="pl-row">
              <div><label>${tr("Remote Vault Folder", "Carpeta de bóveda remota")}</label><div class="pl-desc">${esc(folderLabel)}</div></div>
              <button class="pl-btn-sec" data-pl-action="sync_browse_folder">${tr("Browse / Create Folder", "Explorar / Crear carpeta")}</button>
            </div>
            <div class="pl-row">
              <div><label>OAuth 2.0 Client ID (${isG ? "Google Cloud Desktop App" : "Azure App ID"})</label><div class="pl-desc">${tr("Required to sign in with the system browser (PKCE on 127.0.0.1, independent of APK signature).", "Requerido para iniciar sesión con navegador del sistema (PKCE en 127.0.0.1, sin depender de la firma del APK).")}</div></div>
              <input class="pl-input" style="max-width:220px" data-pl-str="oauth_${sp}_client_id" value="${esc(PatchLab.getPref(`oauth_${sp}_client_id`, st.clientId || ""))}" placeholder="${isG ? "xxxx.apps.googleusercontent.com" : "xxxxxxxx-xxxx-..."}"/>
            </div>
            ${isG ? `<div class="pl-row">
              <div><label>${tr("OAuth Client Secret (optional Desktop App)", "OAuth Client Secret (opcional Desktop App)")}</label><div class="pl-desc">${PatchLab.hasSecret("oauth_gdrive_client_secret") ? tr("Saved in Android Keystore", "Guardado en Android Keystore") : tr("Only needed for Google Desktop OAuth clients", "Solo necesario si usas un cliente Google Desktop")}</div></div>
              <input type="password" class="pl-input" style="max-width:190px" id="pl-oauth-secret" placeholder="GOCSPX-..."/>
            </div>
            <div class="pl-row">
              <div><label>${tr("Google Drive Permission", "Permiso de Google Drive")}</label></div>
              <select class="pl-select" style="max-width:220px" data-pl-str="oauth_gdrive_scope">
                <option value="https://www.googleapis.com/auth/drive" ${gScope === "https://www.googleapis.com/auth/drive" ? "selected" : ""}>${tr("Browse any folder (drive)", "Explorar cualquier carpeta (drive)")}</option>
                <option value="https://www.googleapis.com/auth/drive.file" ${gScope === "https://www.googleapis.com/auth/drive.file" ? "selected" : ""}>${tr("Only folders created here (drive.file)", "Solo carpetas creadas aquí (drive.file)")}</option>
              </select>
            </div>` : ""}
            <div style="display:flex;gap:8px;margin:10px 0;flex-wrap:wrap">
              <button class="pl-btn" data-pl-action="oauth_signin">${isG ? tr("Sign in with Google", "Iniciar sesión con Google") : tr("Sign in with Microsoft", "Iniciar sesión con Microsoft")}</button>
              ${isG ? `<button class="pl-btn-sec" data-pl-action="save_oauth_secret">${tr("Save Secret", "Guardar Secret")}</button>` : ""}
              ${connected ? `<button class="pl-btn-danger" data-pl-action="oauth_signout">${tr("Sign out", "Cerrar sesión")}</button>` : ""}
            </div>`;
        } else if (sp === "webdav") {
          providerBody = `
            <div class="pl-row"><div><label>WebDAV URL</label></div><input class="pl-input" style="max-width:230px" data-pl-str="sync_webdav_url" value="${esc(PatchLab.getPref("sync_webdav_url", ""))}" placeholder="https://cloud.example.com/remote.php/dav/files/user/Obsidian"/></div>
            <div class="pl-row"><div><label>${tr("Username", "Usuario")}</label></div><input class="pl-input" style="max-width:190px" id="pl-webdav-user" value="${esc(PatchLab.getPref("sync_webdav_user", ""))}"/></div>
            <div class="pl-row"><div><label>${tr("Password (Android Keystore)", "Contraseña (Android Keystore)")}</label><div class="pl-desc">${PatchLab.hasSecret("sync_webdav_basic") ? tr("Credentials saved in Keystore", "Credenciales guardadas en Keystore") : tr("Not configured", "No configurado")}</div></div><input type="password" class="pl-input" style="max-width:190px" id="pl-webdav-pass" placeholder="${tr("App password", "Contraseña de app")}"/></div>
            <div style="margin:8px 0"><button class="pl-btn-sec" data-pl-action="save_webdav_creds">${tr("Save Credentials to Keystore", "Guardar credenciales en Keystore")}</button></div>`;
        } else if (sp === "github") {
          const st = PatchLab.callNative("getOAuthStatus", "github").data || {};
          const connected = !!st.connected || PatchLab.hasSecret("sync_github_token");
          const who = st.email || st.displayName || (connected ? tr("GitHub account connected", "Cuenta GitHub conectada") : tr("Not signed in", "Sin iniciar sesión"));
          providerBody = `
            <div class="pl-row">
              <div><label>${tr("GitHub Account", "Cuenta GitHub")}</label><div class="pl-desc">${esc(who)}</div></div>
              <span class="pl-badge">${connected ? tr("CONNECTED", "CONECTADO") : tr("DISCONNECTED", "DESCONECTADO")}</span>
            </div>
            <div class="pl-row">
              <div><label>${tr("Repository (owner/repo)", "Repositorio (owner/repo)")}</label><div class="pl-desc">${esc(PatchLab.getPref("sync_github_repo", tr("Not selected", "Sin seleccionar")))} · ${tr("Branch:", "Rama:")} ${esc(PatchLab.getPref("sync_github_branch", "main"))}</div></div>
              <button class="pl-btn-sec" data-pl-action="sync_browse_github">${tr("Browse / Create Repo", "Explorar / Crear repo")}</button>
            </div>
            <div class="pl-row">
              <div><label>GitHub OAuth App Client ID</label><div class="pl-desc">${tr("Sign in by opening GitHub in your browser (Device Flow, no client_secret or redirect URI needed).", "Inicia sesión abriendo GitHub en el navegador (Device Flow, sin client_secret ni redirect URI).")}</div></div>
              <input class="pl-input" style="max-width:210px" data-pl-str="oauth_github_client_id" value="${esc(PatchLab.getPref("oauth_github_client_id", st.clientId || ""))}" placeholder="Ov23li..."/>
            </div>
            <div style="display:flex;gap:8px;margin:8px 0;flex-wrap:wrap">
              <button class="pl-btn" data-pl-action="oauth_signin">${tr("Sign in with GitHub", "Iniciar sesión con GitHub")}</button>
              ${connected ? `<button class="pl-btn-danger" data-pl-action="oauth_signout">${tr("Sign out", "Cerrar sesión")}</button>` : ""}
            </div>
            <div class="pl-row"><div><label>${tr("Or use a manual PAT Token (Android Keystore)", "O usar Token PAT manual (Android Keystore)")}</label><div class="pl-desc">${PatchLab.hasSecret("sync_github_token") ? tr("Saved in Keystore", "Guardado en Keystore") : tr("Optional", "Opcional")}</div></div><input type="password" class="pl-input" style="max-width:190px" id="pl-sync-token" placeholder="ghp_... / github_pat_..."/></div>
            <div style="margin:6px 0"><button class="pl-btn-sec" data-pl-action="save_sync_token">${tr("Save PAT to Keystore", "Guardar PAT en Keystore")}</button></div>`;
        } else {
          const prefPrefix = sp === "s3" ? "sync_s3" : (sp === "p2p" ? "sync_p2p" : "sync_selfhosted");
          providerBody = `
            <div class="pl-row"><div><label>Endpoint URL</label></div><input class="pl-input" style="max-width:230px" data-pl-str="${prefPrefix}_url" value="${esc(PatchLab.getPref(prefPrefix + "_url", ""))}" placeholder="https://..."/></div>
            <div class="pl-row"><div><label>Bearer Token (Android Keystore)</label><div class="pl-desc">${PatchLab.hasSecret(prefPrefix + "_token") ? tr("Saved in Keystore", "Guardado en Keystore") : tr("Not configured", "No configurado")}</div></div><input type="password" class="pl-input" style="max-width:190px" id="pl-sync-token" placeholder="Token"/></div>
            <div style="margin:8px 0"><button class="pl-btn-sec" data-pl-action="save_sync_token">${tr("Save Token to Keystore", "Guardar Token en Keystore")}</button></div>`;
        }
        return `<div class="pl-card"><h3>${tr("Independent Sync Engine", "Motor de sincronización independiente")}</h3>
          <div class="pl-row"><div><label>${tr("Provider", "Proveedor")}</label></div><select class="pl-select" style="max-width:200px" data-pl-str="sync_provider">
            ${[["gdrive", "Google Drive"], ["onedrive", "OneDrive"], ["webdav", "WebDAV / Nextcloud"], ["github", "GitHub Repo"], ["s3", "S3 Compatible"], ["selfhosted", "Self-Hosted REST"], ["p2p", "Peer-to-Peer LAN"]].map(([id, lbl]) => `<option value="${id}" ${sp === id ? "selected" : ""}>${lbl}</option>`).join("")}
          </select></div>
          ${providerBody}
          ${toggleRow("sync_wifi_only", tr("Wi-Fi Only Policy", "Política solo Wi-Fi"), tr("Pauses sync on metered networks.", "Pausa sincronización en redes medidas."), false)}
          ${toggleRow("sync_battery_guard", tr("Battery Guard (<15%)", "Protección de batería (<15%)"), tr("Pauses sync on critically low battery.", "Pausa sincronización con batería crítica."), true)}
          <div style="display:flex;gap:8px;margin-top:10px;flex-wrap:wrap">
            <button class="pl-btn-sec" data-pl-action="test_sync">${tr("Test Connection", "Probar conexión")}</button>
            <button class="pl-btn" data-pl-action="run_sync">${tr("Sync Now", "Sincronizar ahora")}</button>
          </div>
          <pre id="pl-sync-out" style="font-size:11px;margin-top:8px;white-space:pre-wrap;color:#86efac"></pre>
        </div>`;
      }
      case "ai":
        return `<div class="pl-card"><h3>${tr("PatchLab AI Gateway", "Pasarela IA PatchLab")}</h3>
          <div class="pl-row"><div><label>${tr("Active Provider", "Proveedor activo")}</label></div><select class="pl-select" style="max-width:190px" data-pl-str="ai_active_profile">
            ${Object.keys(PatchLab.AI.DEFAULT_PROFILES).map((id) => `<option value="${id}" ${prof.id === id ? "selected" : ""}>${PatchLab.AI.DEFAULT_PROFILES[id].name}</option>`).join("")}
          </select></div>
          <div class="pl-row"><div><label>Base URL</label></div><input class="pl-input" style="max-width:230px" data-pl-str="ai_${prof.id}_baseUrl" value="${esc(prof.baseUrl)}"/></div>
          <div class="pl-row"><div><label>${tr("Model", "Modelo")}</label></div><input class="pl-input" style="max-width:230px" data-pl-str="ai_${prof.id}_model" value="${esc(prof.model)}"/></div>
          <div class="pl-row"><div><label>API Key (Android Keystore)</label><div class="pl-desc">${PatchLab.hasSecret(prof.secretKey) ? tr("Stored securely in Keystore", "Guardada de forma segura en Keystore") : tr("Not configured", "No configurada")}</div></div><input type="password" class="pl-input" style="max-width:190px" id="pl-ai-key" placeholder="${tr("Enter key to save", "Ingresa clave para guardar")}"/></div>
          <div style="display:flex;gap:8px;margin-top:10px;flex-wrap:wrap">
            <button class="pl-btn" data-pl-action="save_ai_key">${tr("Save Key to Keystore", "Guardar clave en Keystore")}</button>
            <button class="pl-btn-sec" data-pl-action="test_ai">${tr("Test Connection", "Probar conexión")}</button>
            <button class="pl-btn" data-pl-action="open_ai_panel">${tr("Open AI Assistant", "Abrir Asistente IA")}</button>
            <button class="pl-btn-sec" data-pl-action="index_rag">${tr("Build Semantic/RAG Index", "Crear índice semántico/RAG")}</button>
          </div>
          <pre id="pl-ai-test-out" style="font-size:11px;margin-top:8px;color:#86efac"></pre>
        </div>`;
      case "agents":
        return `<div class="pl-card"><h3>${tr("Obsidian Agent & Workflow Guardrails", "Agente Obsidian y protecciones de flujo")}</h3>
          <div class="pl-desc">${tr("Strict vault boundary enabled · Prompt-injection untrusted data isolation active · Automatic rollback snapshots before note writes.", "Límite estricto de bóveda activo · Aislamiento ante inyección de prompts activo · Instantáneas automáticas antes de modificar notas.")}</div>
          <div style="margin-top:10px;display:flex;gap:8px">
            <button class="pl-btn" data-pl-action="open_ai_panel">${tr("Launch Agent Console", "Abrir consola del agente")}</button>
          </div>
          <div class="pl-desc" style="margin-top:8px">${tr("Audit log entries:", "Entradas del registro de auditoría:")} ${PatchLab.AgentMcp.agentAuditLog.length}</div>
        </div>`;
      case "mcp": {
        const srv = PatchLab.callNative("getEnvironmentInfo").data?.server || {};
        const masked = PatchLab.callNative<string>("getMcpTokenMasked").data || "N/A";
        return `<div class="pl-card"><h3>${tr("MCP Vault Server & Local REST API (127.0.0.1 Only)", "Servidor MCP de bóveda y API REST local (Solo 127.0.0.1)")}</h3>
          ${toggleRow("mcp_server_readonly", tr("Read-Only Mode (Recommended)", "Modo solo lectura (Recomendado)"), tr("Blocks writes from external agents until authorized.", "Bloquea escrituras de agentes externos hasta autorizar."), true)}
          <div class="pl-row"><div><label>${tr("Status", "Estado")}</label><div class="pl-desc">http://127.0.0.1:${srv.port || 27124}/mcp · Token: <code>${esc(masked)}</code></div></div><span class="pl-badge">${srv.running ? tr("RUNNING", "ACTIVO") : tr("STOPPED", "DETENIDO")}</span></div>
          <div style="display:flex;gap:8px;margin-top:8px;flex-wrap:wrap">
            <button class="pl-btn" data-pl-action="mcp_start">${tr("Start Loopback Server", "Iniciar servidor local")}</button>
            <button class="pl-btn-sec" data-pl-action="mcp_stop">${tr("Stop Server", "Detener servidor")}</button>
            <button class="pl-btn-danger" data-pl-action="mcp_rotate">${tr("Rotate Bearer Token", "Rotar token Bearer")}</button>
          </div>
        </div>`;
      }
      case "security":
        return `<div class="pl-card"><h3>${tr("Biometric Lock & Keystore", "Bloqueo biométrico y Keystore")}</h3>
          ${toggleRow("biometric_lock_enabled", tr("Biometric Vault Lock", "Bloqueo biométrico de bóveda"), tr("Biometric/credential lock on open or after inactivity (UI lock; does not replace file encryption).", "Bloqueo biométrico/credenciales al abrir o tras inactividad (bloqueo de interfaz; no sustituye cifrado de archivos)."), false)}
          <div class="pl-row"><div><label>${tr("Inactivity Timeout (seconds)", "Tiempo de inactividad (segundos)")}</label></div><input class="pl-input" style="max-width:110px" data-pl-num="biometric_timeout_sec" value="${PatchLab.getPref("biometric_timeout_sec", 60)}"/></div>
          <div style="margin-top:8px"><button class="pl-btn-sec" data-pl-action="lock_now">${tr("Lock Vault Now", "Bloquear bóveda ahora")}</button></div>
        </div>`;
      case "privacy":
        return `<div class="pl-card"><h3>${tr("Private Vault Mode", "Modo bóveda privada")}</h3>
          ${toggleRow("private_vault_mode", tr("Private Vault Mode (FLAG_SECURE)", "Modo bóveda privada (FLAG_SECURE)"), tr("Blocks screenshots, screen recording, and recent-apps preview.", "Bloquea capturas de pantalla, grabación y vista previa en aplicaciones recientes."), false)}
          <div class="pl-desc" style="margin-top:6px">${tr("Notes with", "Notas con")} <code>#private</code> ${tr("or", "o")} <code>patchlab-exclude: true</code> ${tr("are automatically excluded from RAG and AI requests.", "quedan excluidas automáticamente de RAG y envío a IA.")}</div>
        </div>`;
      case "performance": {
        const mem = PatchLab.callNative("getMemoryStats").data || {};
        return `<div class="pl-card"><h3>${tr("Startup Optimizer & Memory", "Optimizador de inicio y memoria")}</h3>
          ${toggleRow("startup_optimizer_enabled", tr("Startup Optimizer", "Optimizador de arranque"), tr("Deferred initialization of non-critical modules.", "Inicialización diferida de módulos no críticos."), true)}
          <div class="pl-desc">${tr("Cold boot to PatchLab ready:", "Arranque en frío hasta PatchLab listo:")} <strong>${PatchLab.bootReadyMs} ms</strong> · JVM Heap: ${mem.jvmUsedMb || 0}/${mem.jvmMaxMb || 0} MB · ${tr("Indexed RAG chunks:", "Fragmentos RAG indexados:")} ${PatchLab.AI.chunkIndex.length}</div>
          <div style="margin-top:8px"><button class="pl-btn-sec" data-pl-action="clear_webview_cache">${tr("Clear WebView Cache", "Limpiar caché WebView")}</button></div>
        </div>`;
      }
      case "plugins": {
        const inv = PatchLab.PluginsPerf.getPluginInventory();
        const timings = PatchLab.PluginsPerf.pluginTimings;
        return `<div class="pl-card"><h3>${tr("Advanced Plugin Manager & Performance Monitor", "Gestor avanzado de plugins y monitor de rendimiento")}</h3>
          <div class="pl-desc">${tr("Community plugins detected:", "Plugins comunitarios detectados:")} ${inv.length} · ${tr("Instrumented loads:", "Cargas medidas:")} ${timings.length}. ${tr("Note: WebView plugin runtime shares one JS realm (no OS sandbox claim).", "Nota: el entorno de plugins WebView comparte un mismo contexto JS (sin aislamiento del SO).")}</div>
          <pre style="font-size:11px;margin-top:8px">${esc(JSON.stringify({ plugins: inv.slice(0, 20), timings: timings.slice(-15) }, null, 2))}</pre>
        </div>`;
      }
      case "diagnostics":
        return `<div class="pl-card"><h3>${tr("WebView Controls & Redacted Logs", "Controles WebView y registros redactados")}</h3>
          <div class="pl-desc">${tr("JS Errors:", "Errores JS:")} ${((window as any).__patchlabErrors || []).length} · ${tr("Console Errors:", "Errores de consola:")} ${((window as any).__patchlabConsoleErrors || []).length}</div>
          <pre style="font-size:10px;max-height:38vh;overflow:auto;margin-top:8px">${esc(JSON.stringify(PatchLab.diagnosticsLog.slice(-30), null, 2))}</pre>
        </div>`;
      default:
        return `<div class="pl-card"><h3>${tr("Experimental Features", "Funciones experimentales")}</h3>
          ${toggleRow("floating_vault_windows", tr("Floating Vault Windows", "Ventanas flotantes de bóveda"), tr("Quick floating windows and experimental multitasking.", "Ventanas rápidas y multitarea experimental."), false)}
          ${toggleRow("advanced_ocr_enabled", tr("Advanced OCR (Vision API + PDF.js)", "OCR avanzado (Vision API + PDF.js)"), tr("Table and text extraction from images/PDFs.", "Extracción de tablas y texto desde imágenes/PDF."), false)}
          <div class="pl-desc" style="margin-top:6px">${tr("Compiled feature flags:", "Funciones compiladas:")} ${esc(Object.keys(PatchLab.compiledFeatures).filter((k) => PatchLab.compiledFeatures[k]).join(", ") || tr("All", "Todas"))}</div>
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
        <h2 id="pl-set-title"></h2>
        <button class="pl-btn-sec" id="pl-set-close"></button>
      </div>
      <div class="pl-modal-body">
        <div class="pl-sidebar" id="pl-sidebar"></div>
        <div class="pl-content" id="pl-set-content"></div>
      </div>
    </div>`;
    document.body.appendChild(backdrop);

    const titleEl = backdrop.querySelector("#pl-set-title") as HTMLElement;
    const closeBtn = backdrop.querySelector("#pl-set-close") as HTMLElement;
    const sidebar = backdrop.querySelector("#pl-sidebar") as HTMLElement;
    const content = backdrop.querySelector("#pl-set-content") as HTMLElement;

    const render = () => {
      const tr = PatchLab.tr;
      titleEl.innerHTML = `${tr("PatchLab Settings", "Ajustes de PatchLab")} <span class="pl-badge">Obsidian Advanced</span>`;
      closeBtn.textContent = tr("Close", "Cerrar");
      sidebar.innerHTML = CATEGORIES.map((c) => `<button class="pl-cat-btn ${c.id === activeCat ? "active" : ""}" data-cat="${c.id}">${tr(c.en, c.es)}</button>`).join("");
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
          const v = (el as HTMLInputElement).value;
          if (k === "ui_language") {
            PatchLab.setUiLanguage(v);
            PatchLab.Layout.applyFab();
            render();
            return;
          }
          PatchLab.setPref(k, v);
          PatchLab.Layout.applyAll();
          if (k === "ai_active_profile" || k === "sync_provider") render();
        });
      });
      content.querySelectorAll("[data-pl-num]").forEach((el) => {
        el.addEventListener("change", () => {
          const k = (el as HTMLElement).dataset.plNum!;
          const raw = Number((el as HTMLInputElement).value);
          PatchLab.setPref(k, Number.isFinite(raw) && raw >= 0 ? Math.floor(raw) : 60);
        });
      });
      content.querySelectorAll("[data-pl-action]").forEach((btn) => {
        btn.addEventListener("click", async () => {
          const tr = PatchLab.tr;
          const act = (btn as HTMLElement).dataset.plAction!;
          if (act === "quick_note") PatchLab.callNative("openFloatingQuickNote", "");
          else if (act === "universal_capture") { closeSettings(); PatchLab.Capture.openUniversalCaptureModal(); }
          else if (act === "pick_saf") PatchLab.callNative("pickSafFolder");
          else if (act === "lock_now") PatchLab.callNative("lockVaultNow");
          else if (act === "clear_webview_cache") { PatchLab.callNative("clearWebViewCache"); PatchLab.notify(tr("WebView cache cleared", "Caché de WebView limpiada")); }
          else if (act === "backup_full" || act === "backup_inc") {
            const pass = (content.querySelector("#pl-bkp-pass") as HTMLInputElement)?.value || "";
            await PatchLab.Storage.runQuickBackup(pass, act === "backup_inc");
            render();
          } else if (act === "run_sync") {
            const out = content.querySelector("#pl-sync-out") as HTMLElement;
            if (out) out.textContent = tr("Syncing...", "Sincronizando...");
            const r = await PatchLab.Sync.runSync();
            if (out) out.textContent = JSON.stringify(r, null, 2);
          } else if (act === "test_sync") {
            const out = content.querySelector("#pl-sync-out") as HTMLElement;
            if (out) out.textContent = tr("Testing connection...", "Probando conexión...");
            const r = await PatchLab.Sync.testSyncConnection();
            if (out) out.textContent = (r.ok ? "OK: " : "ERROR: ") + r.detail;
          } else if (act === "oauth_signin") {
            const sp: string = PatchLab.getPref("sync_provider", "gdrive");
            const cidInput = (content.querySelector(`[data-pl-str="oauth_${sp}_client_id"]`) as HTMLInputElement)?.value.trim();
            if (cidInput) PatchLab.setPref(`oauth_${sp}_client_id`, cidInput);
            const cid = cidInput || PatchLab.getPref(`oauth_${sp}_client_id`, "").trim();
            const secretInput = (content.querySelector("#pl-oauth-secret") as HTMLInputElement)?.value.trim();
            if (secretInput) PatchLab.setSecret(`oauth_${sp}_client_secret`, secretInput);
            const scope = sp === "gdrive" ? PatchLab.getPref("oauth_gdrive_scope", "https://www.googleapis.com/auth/drive") : "";
            const r = PatchLab.callNative("startOAuthSignIn", sp, cid, scope);
            const out = content.querySelector("#pl-sync-out") as HTMLElement;
            if (!r.ok) {
              if (out) out.textContent = "Error: " + r.error;
              PatchLab.notify(tr("OAuth Error: ", "Error OAuth: ") + r.error);
            } else if (out) {
              out.textContent = tr(
                "Browser opened. Complete sign-in to return automatically to Obsidian...",
                "Navegador abierto. Completa el inicio de sesión para volver automáticamente a Obsidian..."
              );
            }
          } else if (act === "save_oauth_secret") {
            const sp = PatchLab.getPref("sync_provider", "gdrive");
            const sec = (content.querySelector("#pl-oauth-secret") as HTMLInputElement)?.value.trim();
            if (sec) { PatchLab.setSecret(`oauth_${sp}_client_secret`, sec); PatchLab.notify(tr("Client Secret saved in Android Keystore", "Client Secret guardado en Android Keystore")); render(); }
          } else if (act === "oauth_signout") {
            const sp = PatchLab.getPref("sync_provider", "gdrive");
            PatchLab.callNative("signOutOAuth", sp);
            PatchLab.notify(tr("Signed out", "Sesión cerrada"));
            render();
          } else if (act === "sync_browse_folder") {
            const sp = PatchLab.getPref("sync_provider", "gdrive") as "gdrive" | "onedrive";
            PatchLab.Sync.openRemoteFolderPickerModal(sp, () => render());
          } else if (act === "sync_browse_github") {
            PatchLab.Sync.openGitHubRepoPickerModal(() => render());
          } else if (act === "save_webdav_creds") {
            const u = (content.querySelector("#pl-webdav-user") as HTMLInputElement)?.value.trim() || "";
            const p = (content.querySelector("#pl-webdav-pass") as HTMLInputElement)?.value || "";
            PatchLab.setPref("sync_webdav_user", u);
            if (u && p) {
              PatchLab.setSecret("sync_webdav_basic", PatchLab.utf8ToBase64(`${u}:${p}`));
              PatchLab.notify(tr("WebDAV credentials saved in Keystore", "Credenciales WebDAV guardadas en Keystore"));
              render();
            }
          } else if (act === "save_sync_token") {
            const sp = PatchLab.getPref("sync_provider", "github");
            const tok = (content.querySelector("#pl-sync-token") as HTMLInputElement)?.value.trim();
            const key = sp === "github" ? "sync_github_token" : (sp === "s3" ? "sync_s3_token" : (sp === "p2p" ? "sync_p2p_token" : "sync_selfhosted_token"));
            if (tok) { PatchLab.setSecret(key, tok); PatchLab.notify(tr("Token saved in Android Keystore", "Token guardado en Android Keystore")); render(); }
          } else if (act === "save_ai_key") {
            const k = (content.querySelector("#pl-ai-key") as HTMLInputElement)?.value.trim();
            if (k) { PatchLab.setSecret(PatchLab.AI.getActiveProfile().secretKey, k); PatchLab.notify(tr("API key saved in Android Keystore", "API Key guardada en Android Keystore")); render(); }
          } else if (act === "test_ai") {
            const out = content.querySelector("#pl-ai-test-out") as HTMLElement;
            out.textContent = tr("Testing connection...", "Probando conexión...");
            const r = await PatchLab.AI.testConnection();
            out.textContent = JSON.stringify(r, null, 2);
          } else if (act === "open_ai_panel") {
            closeSettings(); PatchLab.AgentMcp.openAiAssistantPanel();
          } else if (act === "index_rag") {
            const out = content.querySelector("#pl-ai-test-out") as HTMLElement;
            out.textContent = tr("Indexing vault...", "Indexando bóveda...");
            const r = await PatchLab.AI.buildVaultIndex(false);
            out.textContent = JSON.stringify(r, null, 2);
          } else if (act === "mcp_start") {
            const r = PatchLab.callNative("startLocalServer", 27124);
            if (!r.ok) PatchLab.notify(tr("MCP server error: ", "Error del servidor MCP: ") + r.error);
            render();
          } else if (act === "mcp_stop") {
            PatchLab.callNative("stopLocalServer"); render();
          } else if (act === "mcp_rotate") {
            PatchLab.callNative("rotateMcpToken"); PatchLab.notify(tr("Rotated MCP bearer token", "Token Bearer MCP rotado")); render();
          } else if (act === "vault_health") {
            const out = content.querySelector("#pl-vault-output") as HTMLElement;
            out.textContent = JSON.stringify(PatchLab.Storage.runVaultHealthScan(), null, 2);
          } else if (act === "scan_attachments") {
            const out = content.querySelector("#pl-vault-output") as HTMLElement;
            out.textContent = tr("Scanning attachments...", "Escaneando adjuntos...");
            out.textContent = JSON.stringify(await PatchLab.Storage.scanAttachments(), null, 2);
          } else if (act === "publish_html") {
            const app = PatchLab.getApp();
            const f = app?.workspace?.getActiveFile?.();
            if (!f) { PatchLab.notify(tr("Open a note first to publish", "Abre primero una nota para publicar")); return; }
            if (confirm(tr(`Publish '${f.path}' to static HTML folder?`, `¿Publicar '${f.path}' en carpeta HTML estática?`))) {
              const out = await PatchLab.Sync.exportStaticSite("html", [f.path]);
              PatchLab.notify(tr("Published static HTML to ", "HTML estático publicado en ") + out);
            }
          }
        });
      });
    };
    const onOAuthEvent = (e: any) => {
      if (activeCat !== "sync") return;
      if (e?.detail?.type === "oauth_device_code") {
        const out = content.querySelector("#pl-sync-out") as HTMLElement;
        if (out) out.textContent = PatchLab.tr(
          `GitHub Code: ${e.detail.userCode}\nEnter it in your browser (${e.detail.verificationUri}) to authorize automatically.`,
          `Código GitHub: ${e.detail.userCode}\nIngrésalo en el navegador (${e.detail.verificationUri}) para autorizar automáticamente.`
        );
        return;
      }
      render();
    };
    const closeSettings = () => {
      window.removeEventListener("patchlab-oauth-updated", onOAuthEvent);
      window.removeEventListener("keydown", onEsc);
      backdrop.remove();
    };
    const onEsc = (ev: KeyboardEvent) => { if (ev.key === "Escape") closeSettings(); };
    window.addEventListener("patchlab-oauth-updated", onOAuthEvent);
    window.addEventListener("keydown", onEsc);
    backdrop.addEventListener("click", (ev) => { if (ev.target === backdrop) closeSettings(); });
    closeBtn.addEventListener("click", closeSettings);
    render();
  }

  export function registerObsidianIntegration(): void {
    const app = PatchLab.getApp();
    PatchLab.Layout.applyFab();
    if (!app) return;
    const tr = PatchLab.tr;

    // Register commands in Obsidian Command Palette
    if (app.commands && typeof app.commands.addCommand === "function") {
      const cmds = [
        { id: "patchlab:open-settings", name: tr("PatchLab: Open Settings", "PatchLab: Abrir ajustes"), callback: () => openSettingsModal() },
        { id: "patchlab:ai-assistant", name: tr("PatchLab: Open AI Assistant & Agent", "PatchLab: Abrir Asistente IA y Agente"), callback: () => PatchLab.AgentMcp.openAiAssistantPanel() },
        { id: "patchlab:quick-note", name: tr("PatchLab: Floating Quick Note", "PatchLab: Nota rápida flotante"), callback: () => PatchLab.callNative("openFloatingQuickNote", "") },
        { id: "patchlab:universal-capture", name: tr("PatchLab: Universal Capture / Web Clipper", "PatchLab: Captura universal / Web Clipper"), callback: () => PatchLab.Capture.openUniversalCaptureModal() },
        { id: "patchlab:sync-now", name: tr("PatchLab: Sync Vault Now", "PatchLab: Sincronizar bóveda ahora"), callback: () => PatchLab.Sync.runSync() },
        { id: "patchlab:backup-now", name: tr("PatchLab: Create Vault Backup", "PatchLab: Crear respaldo de bóveda"), callback: () => PatchLab.Storage.runQuickBackup() },
        { id: "patchlab:vault-health", name: tr("PatchLab: Vault Health Monitor", "PatchLab: Salud de la bóveda"), callback: () => openSettingsModal("vaults") },
        { id: "patchlab:lock-vault", name: tr("PatchLab: Lock Vault Now", "PatchLab: Bloquear bóveda ahora"), callback: () => PatchLab.callNative("lockVaultNow") }
      ];
      for (const c of cmds) {
        try { app.commands.addCommand(c); } catch {}
      }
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
    if (env.data.targetVersion && env.data.targetVersion !== "unknown") {
      PatchLab.VERSION = "1.1.0-obsidian-" + env.data.targetVersion;
    }
  }

  const start = () => {
    PatchLab.bootReadyMs = Math.max(1, Math.round(performance.now() - ((window as any).__patchlabBootStart || 0)));
    PatchLab.Layout.applyAll();
    const waitApp = () => {
      const app = PatchLab.getApp();
      if (app && app.vault && app.workspace) {
        PatchLab.bootReadyMs = Math.max(1, Math.round(performance.now() - ((window as any).__patchlabBootStart || 0)));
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
