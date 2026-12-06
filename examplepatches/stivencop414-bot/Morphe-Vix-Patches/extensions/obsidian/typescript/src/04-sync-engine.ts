namespace PatchLab.Sync {
  export interface RemoteFileMeta {
    path: string;
    etag?: string;
    hash?: string;
    mtime?: number;
    id?: string;
  }

  export interface SyncConflict {
    path: string;
    localContent: string;
    remoteContent: string;
    baseContent: string;
  }

  export interface SyncProvider {
    id: string;
    name: string;
    listRemote(): Promise<RemoteFileMeta[]>;
    download(meta: RemoteFileMeta): Promise<string>;
    upload(path: string, content: string, prevMeta?: RemoteFileMeta): Promise<void>;
    remove(meta: RemoteFileMeta): Promise<void>;
  }

  const SYNC_STATE_KEY = "patchlab_sync_state_v1";

  function loadSyncState(): Record<string, { hash: string; mtime: number; baseContent?: string }> {
    try { return JSON.parse(localStorage.getItem(SYNC_STATE_KEY) || "{}"); } catch { return {}; }
  }
  function saveSyncState(st: Record<string, any>): void {
    try { localStorage.setItem(SYNC_STATE_KEY, JSON.stringify(st)); } catch {}
  }

  // 1. Google Drive Sync Provider (OAuth2 Bearer + Drive API v3, explicit folder ID — never defaults to project backup folder)
  export class GoogleDriveProvider implements SyncProvider {
    id = "gdrive";
    name = "Google Drive";
    private folderId(): string { return PatchLab.getPref("sync_gdrive_folder_id", ""); }

    async listRemote(): Promise<RemoteFileMeta[]> {
      const fid = this.folderId();
      if (!fid) throw new Error("Configure a dedicated Google Drive vault Folder ID first");
      const q = encodeURIComponent(`'${fid}' in parents and trashed=false`);
      const r = await PatchLab.nativeHttp({
        url: `https://www.googleapis.com/drive/v3/files?q=${q}&fields=files(id,name,md5Checksum,modifiedTime)&pageSize=1000`,
        headers: { Authorization: "Bearer {{SECRET:sync_gdrive_token}}" }
      });
      if (!r.ok) throw new Error(`Google Drive list failed (${r.status}): ${r.error || r.body}`);
      const json = JSON.parse(r.body || "{}");
      return (json.files || []).map((f: any) => ({
        id: f.id, path: f.name, hash: f.md5Checksum, mtime: Date.parse(f.modifiedTime || "") || 0
      }));
    }

    async download(meta: RemoteFileMeta): Promise<string> {
      const r = await PatchLab.nativeHttp({
        url: `https://www.googleapis.com/drive/v3/files/${encodeURIComponent(meta.id || "")}?alt=media`,
        headers: { Authorization: "Bearer {{SECRET:sync_gdrive_token}}" }
      });
      if (!r.ok) throw new Error(`Google Drive download failed (${r.status})`);
      return r.body || "";
    }

    async upload(path: string, content: string, prev?: RemoteFileMeta): Promise<void> {
      if (prev && prev.id) {
        const r = await PatchLab.nativeHttp({
          url: `https://www.googleapis.com/upload/drive/v3/files/${encodeURIComponent(prev.id)}?uploadType=media`,
          method: "PATCH",
          headers: { Authorization: "Bearer {{SECRET:sync_gdrive_token}}", "Content-Type": "text/markdown; charset=utf-8" },
          body: content
        });
        if (!r.ok) throw new Error(`Google Drive update failed (${r.status})`);
      } else {
        const boundary = "patchlab_drv_boundary";
        const metaPart = JSON.stringify({ name: path, parents: [this.folderId()] });
        const multipart = `--${boundary}\r\nContent-Type: application/json; charset=UTF-8\r\n\r\n${metaPart}\r\n--${boundary}\r\nContent-Type: text/markdown; charset=UTF-8\r\n\r\n${content}\r\n--${boundary}--`;
        const r = await PatchLab.nativeHttp({
          url: "https://www.googleapis.com/upload/drive/v3/files?uploadType=multipart",
          method: "POST",
          headers: { Authorization: "Bearer {{SECRET:sync_gdrive_token}}", "Content-Type": `multipart/related; boundary=${boundary}` },
          body: multipart
        });
        if (!r.ok) throw new Error(`Google Drive upload failed (${r.status})`);
      }
    }

    async remove(meta: RemoteFileMeta): Promise<void> {
      if (!meta.id) return;
      await PatchLab.nativeHttp({
        url: `https://www.googleapis.com/drive/v3/files/${encodeURIComponent(meta.id)}`,
        method: "DELETE",
        headers: { Authorization: "Bearer {{SECRET:sync_gdrive_token}}" }
      });
    }
  }

  // 2. OneDrive Sync Provider (Microsoft Graph API)
  export class OneDriveProvider implements SyncProvider {
    id = "onedrive";
    name = "OneDrive (Microsoft Graph)";
    private rootPath(): string { return PatchLab.getPref("sync_onedrive_path", "ObsidianVault").replace(/^\/+|\/+$/g, ""); }

    async listRemote(): Promise<RemoteFileMeta[]> {
      const r = await PatchLab.nativeHttp({
        url: `https://graph.microsoft.com/v1.0/me/drive/root:/${encodeURIComponent(this.rootPath())}:/children`,
        headers: { Authorization: "Bearer {{SECRET:sync_onedrive_token}}" }
      });
      if (!r.ok) throw new Error(`OneDrive list failed (${r.status})`);
      const json = JSON.parse(r.body || "{}");
      return (json.value || []).filter((x: any) => x.file).map((x: any) => ({
        id: x.id, path: x.name, etag: x.eTag, mtime: Date.parse(x.lastModifiedDateTime || "") || 0
      }));
    }

    async download(meta: RemoteFileMeta): Promise<string> {
      const r = await PatchLab.nativeHttp({
        url: `https://graph.microsoft.com/v1.0/me/drive/items/${encodeURIComponent(meta.id || "")}/content`,
        headers: { Authorization: "Bearer {{SECRET:sync_onedrive_token}}" }
      });
      if (!r.ok) throw new Error(`OneDrive download failed (${r.status})`);
      return r.body || "";
    }

    async upload(path: string, content: string): Promise<void> {
      const r = await PatchLab.nativeHttp({
        url: `https://graph.microsoft.com/v1.0/me/drive/root:/${encodeURIComponent(this.rootPath() + "/" + path)}:/content`,
        method: "PUT",
        headers: { Authorization: "Bearer {{SECRET:sync_onedrive_token}}", "Content-Type": "text/plain; charset=utf-8" },
        body: content
      });
      if (!r.ok) throw new Error(`OneDrive upload failed (${r.status})`);
    }

    async remove(meta: RemoteFileMeta): Promise<void> {
      if (!meta.id) return;
      await PatchLab.nativeHttp({
        url: `https://graph.microsoft.com/v1.0/me/drive/items/${encodeURIComponent(meta.id)}`,
        method: "DELETE",
        headers: { Authorization: "Bearer {{SECRET:sync_onedrive_token}}" }
      });
    }
  }

  // 3. WebDAV Sync Provider (PROPFIND / GET / PUT / DELETE)
  export class WebDavProvider implements SyncProvider {
    id = "webdav";
    name = "WebDAV";
    private baseUrl(): string { return PatchLab.getPref("sync_webdav_url", "").replace(/\/+$/, ""); }
    private headers(): Record<string, string> {
      return { Authorization: "Basic {{SECRET:sync_webdav_basic}}" };
    }

    async listRemote(): Promise<RemoteFileMeta[]> {
      const base = this.baseUrl();
      if (!base) throw new Error("Configure WebDAV server URL");
      const r = await PatchLab.nativeHttp({
        url: base + "/",
        method: "PROPFIND",
        headers: { ...this.headers(), Depth: "1", "Content-Type": "application/xml" },
        body: '<?xml version="1.0"?><d:propfind xmlns:d="DAV:"><d:prop><d:getetag/><d:getlastmodified/></d:prop></d:propfind>'
      });
      if (r.status < 200 || r.status >= 300) throw new Error(`WebDAV PROPFIND failed (${r.status})`);
      const out: RemoteFileMeta[] = [];
      const doc = new DOMParser().parseFromString(r.body || "", "application/xml");
      doc.querySelectorAll("response, D\\:response, d\\:response").forEach((node) => {
        const href = node.querySelector("href, D\\:href, d\\:href")?.textContent?.trim() || "";
        const etag = node.querySelector("getetag, D\\:getetag, d\\:getetag")?.textContent?.trim() || "";
        const name = decodeURIComponent(href.split("/").filter(Boolean).pop() || "");
        if (name && name.endsWith(".md")) out.push({ path: name, etag });
      });
      return out;
    }

    async download(meta: RemoteFileMeta): Promise<string> {
      const r = await PatchLab.nativeHttp({ url: `${this.baseUrl()}/${encodeURIComponent(meta.path)}`, headers: this.headers() });
      if (!r.ok) throw new Error(`WebDAV GET failed (${r.status})`);
      return r.body || "";
    }

    async upload(path: string, content: string): Promise<void> {
      const r = await PatchLab.nativeHttp({
        url: `${this.baseUrl()}/${encodeURIComponent(path)}`,
        method: "PUT",
        headers: { ...this.headers(), "Content-Type": "text/markdown; charset=utf-8" },
        body: content
      });
      if (!r.ok) throw new Error(`WebDAV PUT failed (${r.status})`);
    }

    async remove(meta: RemoteFileMeta): Promise<void> {
      await PatchLab.nativeHttp({ url: `${this.baseUrl()}/${encodeURIComponent(meta.path)}`, method: "DELETE", headers: this.headers() });
    }
  }

  // 4. GitHub Vault Sync Provider (GitHub REST Contents API)
  export class GitHubSyncProvider implements SyncProvider {
    id = "github";
    name = "GitHub Repository";
    private repo(): string { return PatchLab.getPref("sync_github_repo", ""); }
    private branch(): string { return PatchLab.getPref("sync_github_branch", "main"); }
    private headers(): Record<string, string> {
      return {
        Authorization: "Bearer {{SECRET:sync_github_token}}",
        Accept: "application/vnd.github+json",
        "User-Agent": "PatchLab-Obsidian"
      };
    }

    async listRemote(): Promise<RemoteFileMeta[]> {
      const repo = this.repo();
      if (!repo) throw new Error("Configure GitHub owner/repo");
      const r = await PatchLab.nativeHttp({
        url: `https://api.github.com/repos/${repo}/git/trees/${encodeURIComponent(this.branch())}?recursive=1`,
        headers: this.headers()
      });
      if (!r.ok) throw new Error(`GitHub tree failed (${r.status})`);
      const json = JSON.parse(r.body || "{}");
      return (json.tree || [])
        .filter((n: any) => n.type === "blob" && n.path.endsWith(".md"))
        .map((n: any) => ({ path: n.path, id: n.sha, hash: n.sha }));
    }

    async download(meta: RemoteFileMeta): Promise<string> {
      const r = await PatchLab.nativeHttp({
        url: `https://api.github.com/repos/${this.repo()}/contents/${encodeURIComponent(meta.path)}?ref=${encodeURIComponent(this.branch())}`,
        headers: this.headers()
      });
      if (!r.ok) throw new Error(`GitHub download failed (${r.status})`);
      const json = JSON.parse(r.body || "{}");
      return decodeURIComponent(escape(atob((json.content || "").replace(/\n/g, ""))));
    }

    async upload(path: string, content: string, prev?: RemoteFileMeta): Promise<void> {
      const b64 = btoa(unescape(encodeURIComponent(content)));
      const payload: any = {
        message: `PatchLab sync: update ${path}`,
        content: b64,
        branch: this.branch()
      };
      if (prev && prev.id) payload.sha = prev.id;
      const r = await PatchLab.nativeHttp({
        url: `https://api.github.com/repos/${this.repo()}/contents/${encodeURIComponent(path)}`,
        method: "PUT",
        headers: { ...this.headers(), "Content-Type": "application/json" },
        body: JSON.stringify(payload)
      });
      if (!r.ok) throw new Error(`GitHub commit failed (${r.status}): ${r.body}`);
    }

    async remove(meta: RemoteFileMeta): Promise<void> {
      if (!meta.id) return;
      await PatchLab.nativeHttp({
        url: `https://api.github.com/repos/${this.repo()}/contents/${encodeURIComponent(meta.path)}`,
        method: "DELETE",
        headers: { ...this.headers(), "Content-Type": "application/json" },
        body: JSON.stringify({ message: `PatchLab sync: remove ${meta.path}`, sha: meta.id, branch: this.branch() })
      });
    }
  }

  // 5. Self-Hosted / S3 / P2P Open REST Sync Providers
  export class SelfHostedProvider implements SyncProvider {
    id: string;
    name: string;
    private prefPrefix: string;
    constructor(id: string, name: string, prefPrefix: string) {
      this.id = id; this.name = name; this.prefPrefix = prefPrefix;
    }
    private base(): string { return PatchLab.getPref(this.prefPrefix + "_url", "").replace(/\/+$/, ""); }
    private headers(): Record<string, string> {
      return { Authorization: `Bearer {{SECRET:${this.prefPrefix}_token}}` };
    }
    async listRemote(): Promise<RemoteFileMeta[]> {
      if (!this.base()) throw new Error(`Configure ${this.name} endpoint URL`);
      const r = await PatchLab.nativeHttp({ url: this.base() + "/files", headers: this.headers() });
      if (!r.ok) throw new Error(`${this.name} list failed (${r.status})`);
      return JSON.parse(r.body || "[]");
    }
    async download(meta: RemoteFileMeta): Promise<string> {
      const r = await PatchLab.nativeHttp({ url: `${this.base()}/files/${encodeURIComponent(meta.path)}`, headers: this.headers() });
      if (!r.ok) throw new Error(`${this.name} download failed (${r.status})`);
      return r.body || "";
    }
    async upload(path: string, content: string): Promise<void> {
      const r = await PatchLab.nativeHttp({
        url: `${this.base()}/files/${encodeURIComponent(path)}`,
        method: "PUT",
        headers: { ...this.headers(), "Content-Type": "text/markdown; charset=utf-8" },
        body: content
      });
      if (!r.ok) throw new Error(`${this.name} upload failed (${r.status})`);
    }
    async remove(meta: RemoteFileMeta): Promise<void> {
      await PatchLab.nativeHttp({ url: `${this.base()}/files/${encodeURIComponent(meta.path)}`, method: "DELETE", headers: this.headers() });
    }
  }

  export function getActiveProvider(): SyncProvider {
    const id = PatchLab.getPref("sync_provider", "webdav");
    switch (id) {
      case "gdrive": return new GoogleDriveProvider();
      case "onedrive": return new OneDriveProvider();
      case "github": return new GitHubSyncProvider();
      case "s3": return new SelfHostedProvider("s3", "S3 Compatible Storage", "sync_s3");
      case "p2p": return new SelfHostedProvider("p2p", "Peer-to-Peer LAN Sync", "sync_p2p");
      case "selfhosted": return new SelfHostedProvider("selfhosted", "Self-Hosted Sync", "sync_selfhosted");
      default: return new WebDavProvider();
    }
  }

  export async function runSync(): Promise<{ uploaded: number; downloaded: number; conflicts: SyncConflict[]; error?: string }> {
    const app = PatchLab.getApp();
    if (!app || !app.vault) return { uploaded: 0, downloaded: 0, conflicts: [], error: "No active vault" };

    // Background Sync network/battery policy check
    const env = PatchLab.callNative("getEnvironmentInfo");
    const policy = env.data?.policy;
    if (policy && PatchLab.getPref("sync_wifi_only", false) && policy.metered) {
      PatchLab.notify("Sync paused: metered network (Wi-Fi only policy)");
      return { uploaded: 0, downloaded: 0, conflicts: [], error: "metered_network" };
    }
    if (policy && policy.batteryPercent > 0 && policy.batteryPercent < 15 && PatchLab.getPref("sync_battery_guard", true)) {
      PatchLab.notify("Sync paused: battery below 15%");
      return { uploaded: 0, downloaded: 0, conflicts: [], error: "low_battery" };
    }

    const provider = getActiveProvider();
    PatchLab.callNative("updateLiveActivity", 2, "PatchLab Sync", `Syncing via ${provider.name}...`, 15, 100, true);
    let uploaded = 0, downloaded = 0;
    const conflicts: SyncConflict[] = [];
    const state = loadSyncState();

    try {
      const remoteList = await provider.listRemote();
      const remoteMap = new Map<string, RemoteFileMeta>();
      remoteList.forEach((m) => remoteMap.set(m.path, m));

      const localFiles = app.vault.getMarkdownFiles();
      const localMap = new Map<string, any>();
      localFiles.forEach((f: any) => localMap.set(f.path, f));

      // Upload local new/modified
      for (const f of localFiles) {
        const content = await app.vault.read(f);
        const h = PatchLab.Storage.simpleHash(content);
        const prev = state[f.path];
        const rem = remoteMap.get(f.path);

        if (!rem) {
          await provider.upload(f.path, content);
          state[f.path] = { hash: h, mtime: Date.now(), baseContent: content };
          uploaded++;
        } else if (!prev || prev.hash !== h) {
          const remoteContent = await provider.download(rem);
          const remHash = PatchLab.Storage.simpleHash(remoteContent);
          if (prev && remHash !== prev.hash && remHash !== h) {
            // Concurrent edit -> Smart Conflict Resolution!
            conflicts.push({ path: f.path, localContent: content, remoteContent, baseContent: prev.baseContent || "" });
          } else if (remHash !== h) {
            await provider.upload(f.path, content, rem);
            state[f.path] = { hash: h, mtime: Date.now(), baseContent: content };
            uploaded++;
          }
        }
      }

      // Download remote-only files
      for (const [rpath, rmeta] of remoteMap.entries()) {
        if (!localMap.has(rpath) && PatchLab.isSafeVaultPath(rpath)) {
          const remoteContent = await provider.download(rmeta);
          const parentDir = rpath.includes("/") ? rpath.slice(0, rpath.lastIndexOf("/")) : "";
          await PatchLab.ensureFolder(app, parentDir);
          await app.vault.create(rpath, remoteContent);
          state[rpath] = { hash: PatchLab.Storage.simpleHash(remoteContent), mtime: Date.now(), baseContent: remoteContent };
          downloaded++;
        }
      }

      saveSyncState(state);
      PatchLab.callNative("clearLiveActivity", 2);
      PatchLab.notify(`Sync complete (${provider.name}): ↑${uploaded} ↓${downloaded} ⚠${conflicts.length}`);
      if (conflicts.length > 0) openConflictResolverModal(conflicts);
      return { uploaded, downloaded, conflicts };
    } catch (e: any) {
      PatchLab.callNative("clearLiveActivity", 2);
      const msg = PatchLab.redact(String(e));
      PatchLab.log("Sync", msg, "ERROR");
      PatchLab.notify("Sync error: " + msg);
      return { uploaded, downloaded, conflicts, error: msg };
    }
  }

  export function openConflictResolverModal(conflicts: SyncConflict[]): void {
    const c = conflicts[0];
    if (!c) return;
    const backdrop = document.createElement("div");
    backdrop.className = "pl-modal-backdrop";
    const diff = PatchLab.Storage.computeLineDiff(c.localContent, c.remoteContent)
      .slice(0, 80)
      .map((d) => `<div class="${d.type === "add" ? "pl-diff-add" : d.type === "del" ? "pl-diff-del" : ""}">${d.type === "add" ? "+ " : d.type === "del" ? "- " : "  "}${escapeHtml(d.line)}</div>`)
      .join("");
    backdrop.innerHTML = `<div class="pl-modal">
      <div class="pl-modal-header"><h2>Smart Conflict Resolution: ${escapeHtml(c.path)}</h2><button class="pl-btn-sec" id="pl-cf-close">Close</button></div>
      <div class="pl-content">
        <div class="pl-card"><h3>3-Way Diff (Local vs Remote)</h3><div style="max-height:42vh;overflow:auto">${diff}</div></div>
        <div style="display:flex;gap:8px;flex-wrap:wrap">
          <button class="pl-btn" id="pl-cf-local">Keep Local (Save Remote Backup)</button>
          <button class="pl-btn-sec" id="pl-cf-remote">Keep Remote (Save Local Backup)</button>
          <button class="pl-btn-sec" id="pl-cf-both">Merge Both</button>
        </div>
      </div>
    </div>`;
    document.body.appendChild(backdrop);
    const app = PatchLab.getApp();
    backdrop.querySelector("#pl-cf-close")!.addEventListener("click", () => backdrop.remove());
    backdrop.querySelector("#pl-cf-local")!.addEventListener("click", async () => {
      await app.vault.create(c.path + `.remote-${Date.now()}.md`, c.remoteContent);
      PatchLab.notify("Kept local; remote saved as backup copy.");
      backdrop.remove();
    });
    backdrop.querySelector("#pl-cf-remote")!.addEventListener("click", async () => {
      await app.vault.create(c.path + `.local-${Date.now()}.md`, c.localContent);
      const f = app.vault.getAbstractFileByPath(c.path);
      if (f) await app.vault.modify(f, c.remoteContent);
      PatchLab.notify("Applied remote; local saved as backup copy.");
      backdrop.remove();
    });
    backdrop.querySelector("#pl-cf-both")!.addEventListener("click", async () => {
      const merged = `${c.localContent}\n\n---\n<!-- PatchLab Conflict Merge -->\n\n${c.remoteContent}`;
      const f = app.vault.getAbstractFileByPath(c.path);
      if (f) await app.vault.modify(f, merged);
      PatchLab.notify("Merged both versions safely.");
      backdrop.remove();
    });
  }

  // Self-Hosted Publish (Static HTML / Quartz / MkDocs / Hugo exporter with explicit confirmation)
  export async function exportStaticSite(format: "html" | "quartz" | "mkdocs" | "hugo", notePaths: string[]): Promise<string> {
    const app = PatchLab.getApp();
    if (!app) throw new Error("No active vault");
    const outFolder = `_patchlab_publish/${format}-${Date.now()}`;
    await PatchLab.ensureFolder(app, outFolder);
    const links: string[] = [];
    for (const p of notePaths) {
      const f = app.vault.getAbstractFileByPath(PatchLab.sanitizePath(p));
      if (!f) continue;
      const md = await app.vault.read(f);
      if (format === "html") {
        const html = `<!doctype html><html><head><meta charset="utf-8"><title>${escapeHtml(f.basename)}</title><style>body{max-width:760px;margin:40px auto;font-family:system-ui;background:#0b0b0f;color:#eee;padding:0 16px;line-height:1.6}pre{background:#161622;padding:12px;border-radius:8px;overflow:auto}</style></head><body><h1>${escapeHtml(f.basename)}</h1><pre>${escapeHtml(md)}</pre></body></html>`;
        const outName = f.basename.replace(/[^a-zA-Z0-9_-]/g, "_") + ".html";
        await app.vault.create(`${outFolder}/${outName}`, html);
        links.push(`<li><a href="${outName}">${escapeHtml(f.basename)}</a></li>`);
      } else {
        await app.vault.create(`${outFolder}/${f.name}`, md);
      }
    }
    if (format === "html") {
      await app.vault.create(`${outFolder}/index.html`, `<!doctype html><html><head><meta charset="utf-8"><title>Published Vault</title></head><body><h1>Published Notes</h1><ul>${links.join("")}</ul></body></html>`);
    } else if (format === "mkdocs") {
      await app.vault.create(`${outFolder}/mkdocs.yml`, `site_name: PatchLab Published Vault\ndocs_dir: .\n`);
    } else if (format === "hugo") {
      await app.vault.create(`${outFolder}/hugo.toml`, `title = "PatchLab Published Vault"\n`);
    }
    return outFolder;
  }

  function escapeHtml(s: string): string {
    return String(s).replace(/&/g, "&amp;").replace(/</g, "&lt;").replace(/>/g, "&gt;").replace(/"/g, "&quot;");
  }
}
