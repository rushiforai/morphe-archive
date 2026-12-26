namespace PatchLab.Sync {
  export interface RemoteFileMeta {
    path: string;
    etag?: string;
    hash?: string;
    mtime?: number;
    id?: string;
  }

  export interface RemoteFolderItem {
    id: string;
    name: string;
    path?: string;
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

  function loadSyncState(): Record<string, { hash: string; remoteHash?: string; remoteEtag?: string; remoteMtime?: number; mtime: number; baseContent?: string }> {
    try { return JSON.parse(localStorage.getItem(SYNC_STATE_KEY) || "{}"); } catch { return {}; }
  }
  function saveSyncState(st: Record<string, any>): void {
    try { localStorage.setItem(SYNC_STATE_KEY, JSON.stringify(st)); } catch {}
  }

  // 1. Google Drive Sync Provider (OAuth2 PKCE + auto-refresh + interactive folder browser/creator + recursive subfolder sync)
  export class GoogleDriveProvider implements SyncProvider {
    id = "gdrive";
    name = "Google Drive";
    private folderCache = new Map<string, string>();
    private folderId(): string { return PatchLab.getPref("sync_gdrive_folder_id", ""); }

    private async ensureAuth(): Promise<void> {
      const r = await PatchLab.ensureFreshOAuthToken("gdrive");
      if (!r.ok) throw new Error(r.error || "Google Drive authentication required");
    }

    async getAccountInfo(): Promise<{ email: string; displayName: string }> {
      await this.ensureAuth();
      const r = await PatchLab.nativeHttp({
        url: "https://www.googleapis.com/drive/v3/about?fields=user(emailAddress,displayName)",
        headers: { Authorization: "Bearer {{SECRET:sync_gdrive_token}}" }
      });
      if (!r.ok) throw new Error(`Google Drive auth check failed (${r.status}): ${r.error || r.body}`);
      const j = JSON.parse(r.body || "{}");
      return {
        email: j.user?.emailAddress || "",
        displayName: j.user?.displayName || ""
      };
    }

    async listFolders(parentId: string = "root"): Promise<RemoteFolderItem[]> {
      await this.ensureAuth();
      const safeParent = parentId.replace(/'/g, "\\'");
      const q = encodeURIComponent(`'${safeParent}' in parents and mimeType='application/vnd.google-apps.folder' and trashed=false`);
      const r = await PatchLab.nativeHttp({
        url: `https://www.googleapis.com/drive/v3/files?q=${q}&fields=files(id,name)&orderBy=name&pageSize=200`,
        headers: { Authorization: "Bearer {{SECRET:sync_gdrive_token}}" }
      });
      if (!r.ok) throw new Error(`Google Drive folder list failed (${r.status}): ${r.error || r.body}`);
      const json = JSON.parse(r.body || "{}");
      return (json.files || []).map((f: any) => ({ id: f.id, name: f.name }));
    }

    async createFolder(name: string, parentId: string = "root"): Promise<RemoteFolderItem> {
      await this.ensureAuth();
      const cleanName = name.trim();
      if (!cleanName) throw new Error("Folder name cannot be empty");
      const r = await PatchLab.nativeHttp({
        url: "https://www.googleapis.com/drive/v3/files?fields=id,name",
        method: "POST",
        headers: {
          Authorization: "Bearer {{SECRET:sync_gdrive_token}}",
          "Content-Type": "application/json; charset=UTF-8"
        },
        body: JSON.stringify({
          name: cleanName,
          mimeType: "application/vnd.google-apps.folder",
          parents: [parentId || "root"]
        })
      });
      if (!r.ok) throw new Error(`Google Drive create folder failed (${r.status}): ${r.error || r.body}`);
      const j = JSON.parse(r.body || "{}");
      return { id: j.id, name: j.name || cleanName };
    }

    private async listFolderChildrenRecursive(folderId: string, prefix: string, out: RemoteFileMeta[], depth: number = 0): Promise<void> {
      if (depth > 8) return;
      const safeId = folderId.replace(/'/g, "\\'");
      let pageToken = "";
      do {
        const q = encodeURIComponent(`'${safeId}' in parents and trashed=false`);
        const pt = pageToken ? `&pageToken=${encodeURIComponent(pageToken)}` : "";
        const r = await PatchLab.nativeHttp({
          url: `https://www.googleapis.com/drive/v3/files?q=${q}&fields=nextPageToken,files(id,name,mimeType,md5Checksum,modifiedTime)&pageSize=500${pt}`,
          headers: { Authorization: "Bearer {{SECRET:sync_gdrive_token}}" }
        });
        if (!r.ok) throw new Error(`Google Drive list failed (${r.status}): ${r.error || r.body}`);
        const json = JSON.parse(r.body || "{}");
        for (const f of json.files || []) {
          const relPath = prefix ? `${prefix}/${f.name}` : f.name;
          if (f.mimeType === "application/vnd.google-apps.folder") {
            this.folderCache.set(relPath, f.id);
            await this.listFolderChildrenRecursive(f.id, relPath, out, depth + 1);
          } else if (f.name && f.name.endsWith(".md")) {
            out.push({
              id: f.id,
              path: relPath,
              hash: f.md5Checksum,
              mtime: Date.parse(f.modifiedTime || "") || 0
            });
          }
        }
        pageToken = json.nextPageToken || "";
      } while (pageToken);
    }

    private async ensureRemoteSubfolder(relDir: string): Promise<string> {
      const rootId = this.folderId();
      if (!relDir) return rootId;
      const cached = this.folderCache.get(relDir);
      if (cached) return cached;

      const segs = relDir.split("/").filter(Boolean);
      let currentId = rootId;
      let currentPath = "";
      for (const seg of segs) {
        currentPath = currentPath ? `${currentPath}/${seg}` : seg;
        const hit = this.folderCache.get(currentPath);
        if (hit) {
          currentId = hit;
          continue;
        }
        const existing = (await this.listFolders(currentId)).find((f) => f.name === seg);
        if (existing) {
          currentId = existing.id;
        } else {
          const created = await this.createFolder(seg, currentId);
          currentId = created.id;
        }
        this.folderCache.set(currentPath, currentId);
      }
      return currentId;
    }

    async listRemote(): Promise<RemoteFileMeta[]> {
      await this.ensureAuth();
      const fid = this.folderId();
      if (!fid) throw new Error(PatchLab.tr(
        "Select or create a Google Drive vault folder first in PatchLab Settings -> Sync",
        "Selecciona o crea primero una carpeta de bóveda en Google Drive en Ajustes de PatchLab -> Sincronización"
      ));
      this.folderCache.clear();
      const out: RemoteFileMeta[] = [];
      await this.listFolderChildrenRecursive(fid, "", out, 0);
      return out;
    }

    async download(meta: RemoteFileMeta): Promise<string> {
      await this.ensureAuth();
      const r = await PatchLab.nativeHttp({
        url: `https://www.googleapis.com/drive/v3/files/${encodeURIComponent(meta.id || "")}?alt=media`,
        headers: { Authorization: "Bearer {{SECRET:sync_gdrive_token}}" }
      });
      if (!r.ok) throw new Error(`Google Drive download failed (${r.status})`);
      return r.body || "";
    }

    async upload(path: string, content: string, prev?: RemoteFileMeta): Promise<void> {
      await this.ensureAuth();
      if (prev && prev.id) {
        const r = await PatchLab.nativeHttp({
          url: `https://www.googleapis.com/upload/drive/v3/files/${encodeURIComponent(prev.id)}?uploadType=media`,
          method: "PATCH",
          headers: { Authorization: "Bearer {{SECRET:sync_gdrive_token}}", "Content-Type": "text/markdown; charset=utf-8" },
          body: content
        });
        if (!r.ok) throw new Error(`Google Drive update failed (${r.status})`);
      } else {
        const clean = PatchLab.sanitizePath(path);
        const lastSlash = clean.lastIndexOf("/");
        const relDir = lastSlash >= 0 ? clean.slice(0, lastSlash) : "";
        const fileName = lastSlash >= 0 ? clean.slice(lastSlash + 1) : clean;
        const parentId = await this.ensureRemoteSubfolder(relDir);

        const boundary = "patchlab_drv_" + Date.now() + "_" + Math.random().toString(36).slice(2, 8);
        const metaPart = JSON.stringify({ name: fileName, parents: [parentId] });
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
      await this.ensureAuth();
      if (!meta.id) return;
      await PatchLab.nativeHttp({
        url: `https://www.googleapis.com/drive/v3/files/${encodeURIComponent(meta.id)}`,
        method: "DELETE",
        headers: { Authorization: "Bearer {{SECRET:sync_gdrive_token}}" }
      });
    }
  }

  // 2. OneDrive Sync Provider (OAuth2 PKCE + Microsoft Graph API + folder browser/creator + recursive sync)
  export class OneDriveProvider implements SyncProvider {
    id = "onedrive";
    name = "OneDrive (Microsoft Graph)";
    private rootPath(): string { return PatchLab.getPref("sync_onedrive_path", "ObsidianVault").replace(/^\/+|\/+$/g, ""); }

    private async ensureAuth(): Promise<void> {
      const r = await PatchLab.ensureFreshOAuthToken("onedrive");
      if (!r.ok) throw new Error(r.error || "OneDrive authentication required");
    }

    async listFolders(relPath: string = ""): Promise<RemoteFolderItem[]> {
      await this.ensureAuth();
      const clean = relPath.replace(/^\/+|\/+$/g, "");
      const url = clean
        ? `https://graph.microsoft.com/v1.0/me/drive/root:/${PatchLab.encodePathSegments(clean)}:/children`
        : "https://graph.microsoft.com/v1.0/me/drive/root/children";
      const r = await PatchLab.nativeHttp({
        url,
        headers: { Authorization: "Bearer {{SECRET:sync_onedrive_token}}" }
      });
      if (!r.ok) throw new Error(`OneDrive folder list failed (${r.status})`);
      const json = JSON.parse(r.body || "{}");
      return (json.value || [])
        .filter((x: any) => !!x.folder)
        .map((x: any) => ({ id: x.id, name: x.name, path: clean ? `${clean}/${x.name}` : x.name }));
    }

    async createFolder(name: string, parentPath: string = ""): Promise<RemoteFolderItem> {
      await this.ensureAuth();
      const cleanParent = parentPath.replace(/^\/+|\/+$/g, "");
      const cleanName = name.trim();
      if (!cleanName) throw new Error("Folder name cannot be empty");
      const url = cleanParent
        ? `https://graph.microsoft.com/v1.0/me/drive/root:/${PatchLab.encodePathSegments(cleanParent)}:/children`
        : "https://graph.microsoft.com/v1.0/me/drive/root/children";
      const r = await PatchLab.nativeHttp({
        url,
        method: "POST",
        headers: { Authorization: "Bearer {{SECRET:sync_onedrive_token}}", "Content-Type": "application/json" },
        body: JSON.stringify({ name: cleanName, folder: {}, "@microsoft.graph.conflictBehavior": "fail" })
      });
      if (!r.ok) throw new Error(`OneDrive create folder failed (${r.status})`);
      const x = JSON.parse(r.body || "{}");
      return { id: x.id, name: x.name || cleanName, path: cleanParent ? `${cleanParent}/${x.name || cleanName}` : (x.name || cleanName) };
    }

    private async walkOneDrive(remoteDir: string, prefix: string, out: RemoteFileMeta[], depth: number = 0): Promise<void> {
      if (depth > 8) return;
      const url = remoteDir
        ? `https://graph.microsoft.com/v1.0/me/drive/root:/${PatchLab.encodePathSegments(remoteDir)}:/children`
        : "https://graph.microsoft.com/v1.0/me/drive/root/children";
      const r = await PatchLab.nativeHttp({
        url,
        headers: { Authorization: "Bearer {{SECRET:sync_onedrive_token}}" }
      });
      if (!r.ok) throw new Error(`OneDrive list failed (${r.status})`);
      const json = JSON.parse(r.body || "{}");
      for (const x of json.value || []) {
        const rel = prefix ? `${prefix}/${x.name}` : x.name;
        if (x.folder) {
          await this.walkOneDrive(remoteDir ? `${remoteDir}/${x.name}` : x.name, rel, out, depth + 1);
        } else if (x.file && x.name?.endsWith(".md")) {
          out.push({ id: x.id, path: rel, etag: x.eTag, mtime: Date.parse(x.lastModifiedDateTime || "") || 0 });
        }
      }
    }

    async listRemote(): Promise<RemoteFileMeta[]> {
      await this.ensureAuth();
      const out: RemoteFileMeta[] = [];
      await this.walkOneDrive(this.rootPath(), "", out, 0);
      return out;
    }

    async download(meta: RemoteFileMeta): Promise<string> {
      await this.ensureAuth();
      const r = await PatchLab.nativeHttp({
        url: `https://graph.microsoft.com/v1.0/me/drive/items/${encodeURIComponent(meta.id || "")}/content`,
        headers: { Authorization: "Bearer {{SECRET:sync_onedrive_token}}" }
      });
      if (!r.ok) throw new Error(`OneDrive download failed (${r.status})`);
      return r.body || "";
    }

    async upload(path: string, content: string): Promise<void> {
      await this.ensureAuth();
      const fullRemote = `${this.rootPath()}/${PatchLab.sanitizePath(path)}`;
      const r = await PatchLab.nativeHttp({
        url: `https://graph.microsoft.com/v1.0/me/drive/root:/${PatchLab.encodePathSegments(fullRemote)}:/content`,
        method: "PUT",
        headers: { Authorization: "Bearer {{SECRET:sync_onedrive_token}}", "Content-Type": "text/plain; charset=utf-8" },
        body: content
      });
      if (!r.ok) throw new Error(`OneDrive upload failed (${r.status})`);
    }

    async remove(meta: RemoteFileMeta): Promise<void> {
      await this.ensureAuth();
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
      const responses = Array.from(doc.getElementsByTagNameNS("*", "response"));
      for (const node of responses) {
        const hrefEl = node.getElementsByTagNameNS("*", "href")[0];
        const etagEl = node.getElementsByTagNameNS("*", "getetag")[0];
        const href = hrefEl?.textContent?.trim() || "";
        if (!href || href.endsWith("/")) continue;
        const etag = etagEl?.textContent?.trim() || "";
        const rawSeg = href.split("/").filter(Boolean).pop() || "";
        let name = rawSeg;
        try { name = decodeURIComponent(rawSeg); } catch {}
        if (name && name.endsWith(".md")) out.push({ path: name, etag });
      }
      return out;
    }

    private async ensureRemoteDir(path: string): Promise<void> {
      const clean = PatchLab.sanitizePath(path);
      const parts = clean.split("/");
      if (parts.length <= 1) return;
      let acc = "";
      for (let i = 0; i < parts.length - 1; i++) {
        acc = acc ? `${acc}/${parts[i]}` : parts[i];
        await PatchLab.nativeHttp({
          url: `${this.baseUrl()}/${PatchLab.encodePathSegments(acc)}/`,
          method: "MKCOL",
          headers: this.headers()
        });
      }
    }

    async download(meta: RemoteFileMeta): Promise<string> {
      const r = await PatchLab.nativeHttp({ url: `${this.baseUrl()}/${PatchLab.encodePathSegments(meta.path)}`, headers: this.headers() });
      if (!r.ok) throw new Error(`WebDAV GET failed (${r.status})`);
      return r.body || "";
    }

    async upload(path: string, content: string): Promise<void> {
      await this.ensureRemoteDir(path);
      const r = await PatchLab.nativeHttp({
        url: `${this.baseUrl()}/${PatchLab.encodePathSegments(path)}`,
        method: "PUT",
        headers: { ...this.headers(), "Content-Type": "text/markdown; charset=utf-8" },
        body: content
      });
      if (!r.ok) throw new Error(`WebDAV PUT failed (${r.status})`);
    }

    async remove(meta: RemoteFileMeta): Promise<void> {
      await PatchLab.nativeHttp({ url: `${this.baseUrl()}/${PatchLab.encodePathSegments(meta.path)}`, method: "DELETE", headers: this.headers() });
    }
  }

  // 4. GitHub Vault Sync Provider (GitHub REST Contents API + Repo Browser/Creator)
  export class GitHubSyncProvider implements SyncProvider {
    id = "github";
    name = "GitHub Repository";
    private repo(): string { return PatchLab.getPref("sync_github_repo", "").trim().replace(/^\/+|\/+$/g, ""); }
    private repoEncoded(): string {
      const r = this.repo();
      if (!r || !/^[A-Za-z0-9_.-]+\/[A-Za-z0-9_.-]+$/.test(r)) {
        throw new Error("Invalid GitHub repository format (expected owner/repo)");
      }
      return PatchLab.encodePathSegments(r);
    }
    private branch(): string { return PatchLab.getPref("sync_github_branch", "main"); }
    private headers(): Record<string, string> {
      return {
        Authorization: "Bearer {{SECRET:sync_github_token}}",
        Accept: "application/vnd.github+json",
        "User-Agent": "PatchLab-Obsidian"
      };
    }

    async listRepos(): Promise<Array<{ fullName: string; defaultBranch: string; isPrivate: boolean }>> {
      const r = await PatchLab.nativeHttp({
        url: "https://api.github.com/user/repos?sort=updated&per_page=100",
        headers: this.headers()
      });
      if (!r.ok) throw new Error(`GitHub repos list failed (${r.status}): ${r.error || r.body}`);
      const arr = JSON.parse(r.body || "[]");
      return (Array.isArray(arr) ? arr : []).map((x: any) => ({
        fullName: x.full_name,
        defaultBranch: x.default_branch || "main",
        isPrivate: !!x.private
      }));
    }

    async createRepo(name: string, isPrivate: boolean = true): Promise<{ fullName: string; defaultBranch: string; isPrivate: boolean }> {
      const clean = name.trim();
      if (!clean) throw new Error("Repository name cannot be empty");
      const r = await PatchLab.nativeHttp({
        url: "https://api.github.com/user/repos",
        method: "POST",
        headers: { ...this.headers(), "Content-Type": "application/json" },
        body: JSON.stringify({ name: clean, private: isPrivate, auto_init: true, description: "Obsidian Vault synced via PatchLab" })
      });
      if (!r.ok) throw new Error(`GitHub create repo failed (${r.status}): ${r.error || r.body}`);
      const x = JSON.parse(r.body || "{}");
      return { fullName: x.full_name, defaultBranch: x.default_branch || "main", isPrivate: !!x.private };
    }

    async listRemote(): Promise<RemoteFileMeta[]> {
      const repo = this.repo();
      if (!repo) throw new Error("Configure GitHub owner/repo");
      const r = await PatchLab.nativeHttp({
        url: `https://api.github.com/repos/${this.repoEncoded()}/git/trees/${encodeURIComponent(this.branch())}?recursive=1`,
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
        url: `https://api.github.com/repos/${this.repoEncoded()}/contents/${PatchLab.encodePathSegments(meta.path)}?ref=${encodeURIComponent(this.branch())}`,
        headers: this.headers()
      });
      if (!r.ok) throw new Error(`GitHub download failed (${r.status})`);
      const json = JSON.parse(r.body || "{}");
      return PatchLab.base64ToUtf8(json.content || "");
    }

    async upload(path: string, content: string, prev?: RemoteFileMeta): Promise<void> {
      const b64 = PatchLab.utf8ToBase64(content);
      const payload: any = {
        message: `PatchLab sync: update ${path}`,
        content: b64,
        branch: this.branch()
      };
      if (prev && prev.id) payload.sha = prev.id;
      const r = await PatchLab.nativeHttp({
        url: `https://api.github.com/repos/${this.repoEncoded()}/contents/${PatchLab.encodePathSegments(path)}`,
        method: "PUT",
        headers: { ...this.headers(), "Content-Type": "application/json" },
        body: JSON.stringify(payload)
      });
      if (!r.ok) throw new Error(`GitHub commit failed (${r.status}): ${r.body}`);
    }

    async remove(meta: RemoteFileMeta): Promise<void> {
      if (!meta.id) return;
      await PatchLab.nativeHttp({
        url: `https://api.github.com/repos/${this.repoEncoded()}/contents/${PatchLab.encodePathSegments(meta.path)}`,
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
    const id = PatchLab.getPref("sync_provider", "gdrive");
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

  let syncInProgress = false;

  export async function testSyncConnection(): Promise<{ ok: boolean; detail: string }> {
    const tr = PatchLab.tr;
    try {
      const p = getActiveProvider();
      if (p instanceof GoogleDriveProvider) {
        const acct = await p.getAccountInfo();
        const folders = await p.listFolders("root");
        return {
          ok: true,
          detail: tr(
            `Connected as ${acct.email || acct.displayName || "Google user"} (${folders.length} root folders visible)`,
            `Conectado como ${acct.email || acct.displayName || "usuario Google"} (${folders.length} carpetas visibles)`
          )
        };
      }
      const files = await p.listRemote();
      return {
        ok: true,
        detail: tr(
          `${p.name} connected (${files.length} remote .md files found)`,
          `${p.name} conectado (${files.length} archivos .md remotos encontrados)`
        )
      };
    } catch (e: any) {
      return { ok: false, detail: PatchLab.redact(String(e)) };
    }
  }

  // Interactive Remote Folder Browser & Creator Modal for Google Drive & OneDrive
  export function openRemoteFolderPickerModal(providerId: "gdrive" | "onedrive", onSelected?: () => void): void {
    document.querySelector(".pl-folder-picker-backdrop")?.remove();
    const isGdrive = providerId === "gdrive";
    const gdrive = new GoogleDriveProvider();
    const onedrive = new OneDriveProvider();

    const stack: Array<{ id: string; name: string }> = [
      { id: isGdrive ? "root" : "", name: isGdrive ? "My Drive" : "OneDrive Root" }
    ];

    const tr = PatchLab.tr;
    const backdrop = document.createElement("div");
    backdrop.className = "pl-modal-backdrop pl-folder-picker-backdrop";
    backdrop.style.zIndex = "10010";
    backdrop.innerHTML = `<div class="pl-modal" style="max-width:600px">
      <div class="pl-modal-header">
        <h2>${isGdrive ? "Google Drive" : "OneDrive"} — ${tr("Select or Create Folder", "Seleccionar o Crear Carpeta")}</h2>
        <button class="pl-btn-sec" id="pl-fp-close">${tr("Close", "Cerrar")}</button>
      </div>
      <div class="pl-content">
        <div class="pl-card">
          <div style="display:flex;justify-content:space-between;align-items:center;gap:8px;flex-wrap:wrap;margin-bottom:8px">
            <div style="font-size:12px;color:#c4b5fd" id="pl-fp-crumb"></div>
            <div style="display:flex;gap:6px">
              <button class="pl-btn-sec" id="pl-fp-up">⬆ ${tr("Up", "Subir")}</button>
              <button class="pl-btn-sec" id="pl-fp-refresh">↻ ${tr("Refresh", "Recargar")}</button>
            </div>
          </div>
          <div style="display:flex;gap:6px;margin-bottom:10px">
            <input class="pl-input" id="pl-fp-new-name" placeholder="${tr("New folder name (e.g. ObsidianVault)", "Nombre de nueva carpeta (ej. ObsidianVault)")}"/>
            <button class="pl-btn" id="pl-fp-create" style="white-space:nowrap">${tr("+ Create", "+ Crear")}</button>
          </div>
          <div id="pl-fp-list" style="max-height:42vh;overflow-y:auto;border:1px solid #1e1e2e;border-radius:8px;padding:6px;background:#07070c"></div>
          <div id="pl-fp-status" class="pl-desc" style="margin-top:8px"></div>
          <div style="display:flex;justify-content:flex-end;gap:8px;margin-top:10px">
            <button class="pl-btn" id="pl-fp-use-cur">${tr("Use this current folder", "Usar esta carpeta actual")}</button>
          </div>
        </div>
      </div>
    </div>`;
    document.body.appendChild(backdrop);

    const crumbEl = backdrop.querySelector("#pl-fp-crumb") as HTMLElement;
    const listEl = backdrop.querySelector("#pl-fp-list") as HTMLElement;
    const statusEl = backdrop.querySelector("#pl-fp-status") as HTMLElement;
    const newNameEl = backdrop.querySelector("#pl-fp-new-name") as HTMLInputElement;

    const currentNode = () => stack[stack.length - 1];
    const currentPathLabel = () => stack.map((s) => s.name).join(" / ");

    const selectTarget = (id: string, displayPath: string) => {
      if (isGdrive) {
        PatchLab.setPref("sync_gdrive_folder_id", id);
        PatchLab.setPref("sync_gdrive_folder_name", displayPath);
      } else {
        PatchLab.setPref("sync_onedrive_path", id || "ObsidianVault");
      }
      PatchLab.notify(tr(`Selected folder: ${displayPath}`, `Carpeta seleccionada: ${displayPath}`));
      backdrop.remove();
      if (onSelected) onSelected();
    };

    const loadCurrent = async () => {
      const cur = currentNode();
      crumbEl.textContent = currentPathLabel();
      listEl.innerHTML = `<div class="pl-desc" style="padding:12px">${tr("Loading folders...", "Cargando carpetas...")}</div>`;
      statusEl.textContent = "";
      try {
        const folders = isGdrive
          ? await gdrive.listFolders(cur.id)
          : await onedrive.listFolders(cur.id);
        if (folders.length === 0) {
          listEl.innerHTML = `<div class="pl-desc" style="padding:12px">${tr("No subfolders here. Create one above or use this folder.", "No hay subcarpetas aquí. Puedes crear una arriba o usar esta carpeta.")}</div>`;
        } else {
          listEl.innerHTML = folders.map((f) => {
            const targetId = isGdrive ? f.id : (f.path || f.name);
            return `<div class="pl-row" style="padding:6px 8px">
              <button class="pl-cat-btn pl-fp-open" data-id="${escapeHtml(targetId)}" data-name="${escapeHtml(f.name)}" style="margin:0;flex:1">📁 ${escapeHtml(f.name)}</button>
              <button class="pl-btn-sec pl-fp-pick" data-id="${escapeHtml(targetId)}" data-name="${escapeHtml(f.name)}">${tr("Select", "Seleccionar")}</button>
            </div>`;
          }).join("");
          listEl.querySelectorAll(".pl-fp-open").forEach((btn) => {
            btn.addEventListener("click", () => {
              const el = btn as HTMLElement;
              stack.push({ id: el.dataset.id!, name: el.dataset.name! });
              loadCurrent();
            });
          });
          listEl.querySelectorAll(".pl-fp-pick").forEach((btn) => {
            btn.addEventListener("click", () => {
              const el = btn as HTMLElement;
              selectTarget(el.dataset.id!, `${currentPathLabel()} / ${el.dataset.name!}`);
            });
          });
        }
      } catch (e: any) {
        listEl.innerHTML = `<div class="pl-desc" style="padding:12px;color:#f87171">${escapeHtml(PatchLab.redact(String(e)))}</div>`;
      }
    };

    backdrop.querySelector("#pl-fp-close")!.addEventListener("click", () => backdrop.remove());
    backdrop.querySelector("#pl-fp-refresh")!.addEventListener("click", () => loadCurrent());
    backdrop.querySelector("#pl-fp-up")!.addEventListener("click", () => {
      if (stack.length > 1) { stack.pop(); loadCurrent(); }
    });
    backdrop.querySelector("#pl-fp-use-cur")!.addEventListener("click", () => {
      const cur = currentNode();
      if (isGdrive && cur.id === "root") {
        statusEl.textContent = tr(
          "Create or enter a dedicated folder (syncing the entire My Drive root is not recommended).",
          "Crea o entra en una carpeta dedicada (recomendado no sincronizar la raíz completa de My Drive)."
        );
        return;
      }
      selectTarget(cur.id, currentPathLabel());
    });
    backdrop.querySelector("#pl-fp-create")!.addEventListener("click", async () => {
      const name = newNameEl.value.trim();
      if (!name) return;
      statusEl.textContent = tr(`Creating folder '${name}'...`, `Creando carpeta '${name}'...`);
      try {
        const cur = currentNode();
        const created = isGdrive
          ? await gdrive.createFolder(name, cur.id)
          : await onedrive.createFolder(name, cur.id);
        newNameEl.value = "";
        const nextId = isGdrive ? created.id : (created.path || created.name);
        stack.push({ id: nextId, name: created.name });
        statusEl.textContent = tr(`Folder '${created.name}' created.`, `Carpeta '${created.name}' creada.`);
        await loadCurrent();
      } catch (e: any) {
        statusEl.textContent = "Error: " + PatchLab.redact(String(e));
      }
    });

    loadCurrent();
  }

  // Interactive GitHub Repository Browser & Creator Modal
  export function openGitHubRepoPickerModal(onSelected?: () => void): void {
    document.querySelector(".pl-folder-picker-backdrop")?.remove();
    const tr = PatchLab.tr;
    const gh = new GitHubSyncProvider();
    const backdrop = document.createElement("div");
    backdrop.className = "pl-modal-backdrop pl-folder-picker-backdrop";
    backdrop.style.zIndex = "10010";
    backdrop.innerHTML = `<div class="pl-modal" style="max-width:600px">
      <div class="pl-modal-header">
        <h2>GitHub — ${tr("Select or Create Repository", "Seleccionar o Crear Repositorio")}</h2>
        <button class="pl-btn-sec" id="pl-gh-close">${tr("Close", "Cerrar")}</button>
      </div>
      <div class="pl-content">
        <div class="pl-card">
          <div style="display:flex;gap:6px;margin-bottom:10px">
            <input class="pl-input" id="pl-gh-new-repo" placeholder="${tr("New private repository (e.g. obsidian-vault)", "Nuevo repositorio privado (ej. obsidian-vault)")}"/>
            <button class="pl-btn" id="pl-gh-create" style="white-space:nowrap">${tr("+ Create private", "+ Crear privado")}</button>
          </div>
          <div id="pl-gh-list" style="max-height:44vh;overflow-y:auto;border:1px solid #1e1e2e;border-radius:8px;padding:6px;background:#07070c"></div>
          <div id="pl-gh-status" class="pl-desc" style="margin-top:8px"></div>
        </div>
      </div>
    </div>`;
    document.body.appendChild(backdrop);

    const listEl = backdrop.querySelector("#pl-gh-list") as HTMLElement;
    const statusEl = backdrop.querySelector("#pl-gh-status") as HTMLElement;
    const newRepoEl = backdrop.querySelector("#pl-gh-new-repo") as HTMLInputElement;

    const pickRepo = (fullName: string, branch: string) => {
      PatchLab.setPref("sync_github_repo", fullName);
      PatchLab.setPref("sync_github_branch", branch || "main");
      PatchLab.notify(tr(`Selected repository: ${fullName} (${branch})`, `Repositorio seleccionado: ${fullName} (${branch})`));
      backdrop.remove();
      if (onSelected) onSelected();
    };

    const load = async () => {
      listEl.innerHTML = `<div class="pl-desc" style="padding:12px">${tr("Loading GitHub repositories...", "Cargando repositorios de GitHub...")}</div>`;
      try {
        const repos = await gh.listRepos();
        if (repos.length === 0) {
          listEl.innerHTML = `<div class="pl-desc" style="padding:12px">${tr("No repositories found. Create a private one above.", "No se encontraron repositorios. Puedes crear uno privado arriba.")}</div>`;
          return;
        }
        listEl.innerHTML = repos.map((r) => `<div class="pl-row" style="padding:6px 8px">
          <div><label>${r.isPrivate ? "🔒" : "🌐"} ${escapeHtml(r.fullName)}</label><div class="pl-desc">${tr("Branch:", "Rama:")} ${escapeHtml(r.defaultBranch)}</div></div>
          <button class="pl-btn-sec pl-gh-pick" data-repo="${escapeHtml(r.fullName)}" data-branch="${escapeHtml(r.defaultBranch)}">${tr("Select", "Seleccionar")}</button>
        </div>`).join("");
        listEl.querySelectorAll(".pl-gh-pick").forEach((btn) => {
          btn.addEventListener("click", () => {
            const el = btn as HTMLElement;
            pickRepo(el.dataset.repo!, el.dataset.branch!);
          });
        });
      } catch (e: any) {
        listEl.innerHTML = `<div class="pl-desc" style="padding:12px;color:#f87171">${escapeHtml(PatchLab.redact(String(e)))}</div>`;
      }
    };

    backdrop.querySelector("#pl-gh-close")!.addEventListener("click", () => backdrop.remove());
    backdrop.querySelector("#pl-gh-create")!.addEventListener("click", async () => {
      const name = newRepoEl.value.trim();
      if (!name) return;
      statusEl.textContent = tr(`Creating private repository '${name}'...`, `Creando repositorio privado '${name}'...`);
      try {
        const created = await gh.createRepo(name, true);
        pickRepo(created.fullName, created.defaultBranch);
      } catch (e: any) {
        statusEl.textContent = "Error: " + PatchLab.redact(String(e));
      }
    });
    load();
  }

  export async function runSync(): Promise<{ uploaded: number; downloaded: number; conflicts: SyncConflict[]; error?: string }> {
    const tr = PatchLab.tr;
    if (syncInProgress) {
      PatchLab.notify(tr("Sync is already running...", "Ya hay una sincronización en curso..."));
      return { uploaded: 0, downloaded: 0, conflicts: [], error: "sync_in_progress" };
    }
    const app = PatchLab.getApp();
    if (!app || !app.vault) return { uploaded: 0, downloaded: 0, conflicts: [], error: "No active vault" };
    syncInProgress = true;
    try {
      return await runSyncInternal(app, tr);
    } finally {
      syncInProgress = false;
    }
  }

  async function runSyncInternal(app: any, tr: (en: string, es: string) => string): Promise<{ uploaded: number; downloaded: number; conflicts: SyncConflict[]; error?: string }> {

    // Background Sync network/battery policy check
    const env = PatchLab.callNative("getEnvironmentInfo");
    const policy = env.data?.policy;
    if (policy && PatchLab.getPref("sync_wifi_only", false) && policy.metered) {
      PatchLab.notify(tr("Sync paused: metered network (Wi-Fi only policy)", "Sincronización pausada: red medida (política solo Wi-Fi)"));
      return { uploaded: 0, downloaded: 0, conflicts: [], error: "metered_network" };
    }
    if (policy && policy.batteryPercent > 0 && policy.batteryPercent < 15 && PatchLab.getPref("sync_battery_guard", true)) {
      PatchLab.notify(tr("Sync paused: battery below 15%", "Sincronización pausada: batería menor al 15%"));
      return { uploaded: 0, downloaded: 0, conflicts: [], error: "low_battery" };
    }

    const provider = getActiveProvider();
    PatchLab.callNative("updateLiveActivity", 2, "PatchLab Sync", tr(`Syncing via ${provider.name}...`, `Sincronizando con ${provider.name}...`), 15, 100, true);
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
        } else {
          const remoteChanged =
            (rem.hash && prev?.remoteHash && rem.hash !== prev.remoteHash) ||
            (rem.etag && prev?.remoteEtag && rem.etag !== prev.remoteEtag) ||
            (rem.mtime && prev?.remoteMtime && rem.mtime > prev.remoteMtime) ||
            (!prev?.remoteHash && !prev?.remoteEtag && !prev?.remoteMtime && (rem.hash || rem.etag || rem.mtime));

          if (!prev || prev.hash !== h) {
            const remoteContent = await provider.download(rem);
            const remHash = PatchLab.Storage.simpleHash(remoteContent);
            if (prev && remHash !== prev.hash && remHash !== h) {
              conflicts.push({ path: f.path, localContent: content, remoteContent, baseContent: prev.baseContent || "" });
            } else if (remHash !== h) {
              await provider.upload(f.path, content, rem);
              state[f.path] = { hash: h, remoteHash: rem.hash, remoteEtag: rem.etag, remoteMtime: rem.mtime, mtime: Date.now(), baseContent: content };
              uploaded++;
            } else {
              state[f.path] = { hash: h, remoteHash: rem.hash, remoteEtag: rem.etag, remoteMtime: rem.mtime, mtime: Date.now(), baseContent: content };
            }
          } else if (remoteChanged) {
            // Local unchanged, remote updated: pull remote update safely (snapshot old local first)
            const remoteContent = await provider.download(rem);
            const remHash = PatchLab.Storage.simpleHash(remoteContent);
            if (remHash !== h) {
              PatchLab.Storage.saveSnapshot(f.path, content);
              await app.vault.modify(f, remoteContent);
              downloaded++;
            }
            state[f.path] = { hash: remHash, remoteHash: rem.hash, remoteEtag: rem.etag, remoteMtime: rem.mtime, mtime: Date.now(), baseContent: remoteContent };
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
          state[rpath] = {
            hash: PatchLab.Storage.simpleHash(remoteContent),
            remoteHash: rmeta.hash,
            remoteEtag: rmeta.etag,
            remoteMtime: rmeta.mtime,
            mtime: Date.now(),
            baseContent: remoteContent
          };
          downloaded++;
        }
      }

      saveSyncState(state);
      PatchLab.callNative("clearLiveActivity", 2);
      PatchLab.notify(tr(
        `Sync complete (${provider.name}): ↑${uploaded} ↓${downloaded} ⚠${conflicts.length}`,
        `Sincronización completada (${provider.name}): ↑${uploaded} ↓${downloaded} ⚠${conflicts.length}`
      ));
      if (conflicts.length > 0) openConflictResolverModal(conflicts);
      return { uploaded, downloaded, conflicts };
    } catch (e: any) {
      PatchLab.callNative("clearLiveActivity", 2);
      const msg = PatchLab.redact(String(e));
      PatchLab.log("Sync", msg, "ERROR");
      PatchLab.notify(tr("Sync error: ", "Error de sincronización: ") + msg);
      return { uploaded, downloaded, conflicts, error: msg };
    }
  }

  export function openConflictResolverModal(conflicts: SyncConflict[]): void {
    const tr = PatchLab.tr;
    if (!conflicts || conflicts.length === 0) return;
    const queue = conflicts.slice();
    const showNext = () => {
      const c = queue.shift();
      if (!c) return;
      const backdrop = document.createElement("div");
      backdrop.className = "pl-modal-backdrop";
      const diff = PatchLab.Storage.computeLineDiff(c.localContent, c.remoteContent)
        .slice(0, 80)
        .map((d) => `<div class="${d.type === "add" ? "pl-diff-add" : d.type === "del" ? "pl-diff-del" : ""}">${d.type === "add" ? "+ " : d.type === "del" ? "- " : "  "}${escapeHtml(d.line)}</div>`)
        .join("");
      const remainingLabel = queue.length > 0 ? ` (${queue.length + 1} ${tr("remaining", "pendientes")})` : "";
      backdrop.innerHTML = `<div class="pl-modal">
        <div class="pl-modal-header"><h2>${tr("Smart Conflict Resolution", "Resolución inteligente de conflictos")}: ${escapeHtml(c.path)}${remainingLabel}</h2><button class="pl-btn-sec" id="pl-cf-close">${tr("Close", "Cerrar")}</button></div>
        <div class="pl-content">
          <div class="pl-card"><h3>${tr("3-Way Diff (Local vs Remote)", "Diferencias 3 vías (Local vs Remoto)")}</h3><div style="max-height:42vh;overflow:auto">${diff}</div></div>
          <div style="display:flex;gap:8px;flex-wrap:wrap">
            <button class="pl-btn" id="pl-cf-local">${tr("Keep Local (Save Remote Backup)", "Conservar local (Guardar copia remota)")}</button>
            <button class="pl-btn-sec" id="pl-cf-remote">${tr("Keep Remote (Save Local Backup)", "Conservar remoto (Guardar copia local)")}</button>
            <button class="pl-btn-sec" id="pl-cf-both">${tr("Merge Both", "Combinar ambos")}</button>
          </div>
        </div>
      </div>`;
      document.body.appendChild(backdrop);
      const app = PatchLab.getApp();
      const closeAndContinue = () => {
        window.removeEventListener("keydown", onEsc);
        backdrop.remove();
        showNext();
      };
      const onEsc = (ev: KeyboardEvent) => { if (ev.key === "Escape") { window.removeEventListener("keydown", onEsc); backdrop.remove(); } };
      window.addEventListener("keydown", onEsc);
      backdrop.addEventListener("click", (ev) => { if (ev.target === backdrop) { window.removeEventListener("keydown", onEsc); backdrop.remove(); } });
      backdrop.querySelector("#pl-cf-close")!.addEventListener("click", () => { window.removeEventListener("keydown", onEsc); backdrop.remove(); });
      backdrop.querySelector("#pl-cf-local")!.addEventListener("click", async () => {
        await app.vault.create(c.path + `.remote-${Date.now()}.md`, c.remoteContent);
        const st = loadSyncState();
        st[c.path] = { hash: PatchLab.Storage.simpleHash(c.localContent), mtime: Date.now(), baseContent: c.localContent };
        saveSyncState(st);
        PatchLab.notify(tr("Kept local; remote saved as backup copy.", "Local conservado; copia remota respaldada."));
        closeAndContinue();
      });
      backdrop.querySelector("#pl-cf-remote")!.addEventListener("click", async () => {
        await app.vault.create(c.path + `.local-${Date.now()}.md`, c.localContent);
        const f = app.vault.getAbstractFileByPath(c.path);
        if (f) await app.vault.modify(f, c.remoteContent);
        const st = loadSyncState();
        st[c.path] = { hash: PatchLab.Storage.simpleHash(c.remoteContent), mtime: Date.now(), baseContent: c.remoteContent };
        saveSyncState(st);
        PatchLab.notify(tr("Applied remote; local saved as backup copy.", "Remoto aplicado; copia local respaldada."));
        closeAndContinue();
      });
      backdrop.querySelector("#pl-cf-both")!.addEventListener("click", async () => {
        const merged = `${c.localContent}\n\n---\n<!-- PatchLab Conflict Merge -->\n\n${c.remoteContent}`;
        const f = app.vault.getAbstractFileByPath(c.path);
        if (f) await app.vault.modify(f, merged);
        const st = loadSyncState();
        st[c.path] = { hash: PatchLab.Storage.simpleHash(merged), mtime: Date.now(), baseContent: merged };
        saveSyncState(st);
        PatchLab.notify(tr("Merged both versions safely.", "Ambas versiones combinadas con seguridad."));
        closeAndContinue();
      });
    };
    showNext();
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
