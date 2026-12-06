namespace PatchLab.Storage {
  export interface HistorySnapshot {
    ts: number;
    path: string;
    content: string;
    hash: string;
  }

  const HISTORY_KEY = "patchlab_local_version_history_v1";

  export function getVaultBasePath(): string {
    const app = PatchLab.getApp();
    try {
      return app?.vault?.adapter?.basePath || "";
    } catch { return ""; }
  }

  // Local Version History (automatic pre-save snapshots + diff + restore)
  export function initVersionHistory(): void {
    if (!PatchLab.isFeatureCompiled("local_version_history")) return;
    const app = PatchLab.getApp();
    if (!app || !app.vault) return;
    const lastSaved = new Map<string, number>();
    app.vault.on("modify", async (file: any) => {
      if (!file || file.extension !== "md") return;
      if (!PatchLab.getPref("version_history_enabled", true)) return;
      const now = Date.now();
      if (now - (lastSaved.get(file.path) || 0) < 15000) return;
      lastSaved.set(file.path, now);
      try {
        const content = await app.vault.cachedRead(file);
        saveSnapshot(file.path, content);
      } catch {}
    });
  }

  export function saveSnapshot(path: string, content: string): void {
    const all = loadHistory();
    const hash = simpleHash(content);
    const list = all[path] || [];
    if (list.length > 0 && list[list.length - 1].hash === hash) return;
    list.push({ ts: Date.now(), path, content, hash });
    const maxPerNote = PatchLab.getPref("version_history_retention", 20);
    while (list.length > maxPerNote) list.shift();
    all[path] = list;
    try { localStorage.setItem(HISTORY_KEY, JSON.stringify(all)); } catch {}
  }

  export function loadHistory(): Record<string, HistorySnapshot[]> {
    try {
      return JSON.parse(localStorage.getItem(HISTORY_KEY) || "{}");
    } catch { return {}; }
  }

  export function computeLineDiff(oldText: string, newText: string): Array<{ type: "eq" | "add" | "del"; line: string }> {
    const a = oldText.split("\n");
    const b = newText.split("\n");
    const res: Array<{ type: "eq" | "add" | "del"; line: string }> = [];
    const max = Math.max(a.length, b.length);
    for (let i = 0; i < max; i++) {
      if (a[i] === b[i]) {
        if (a[i] !== undefined) res.push({ type: "eq", line: a[i] });
      } else {
        if (a[i] !== undefined) res.push({ type: "del", line: a[i] });
        if (b[i] !== undefined) res.push({ type: "add", line: b[i] });
      }
    }
    return res;
  }

  export async function restoreSnapshot(path: string, ts: number): Promise<boolean> {
    const app = PatchLab.getApp();
    if (!app) return false;
    const list = loadHistory()[path] || [];
    const snap = list.find((s) => s.ts === ts);
    if (!snap) return false;
    const f = app.vault.getAbstractFileByPath(PatchLab.sanitizePath(path));
    if (f) {
      await app.vault.modify(f, snap.content);
    } else {
      await app.vault.create(PatchLab.sanitizePath(path), snap.content);
    }
    PatchLab.notify("Restored version from " + new Date(ts).toLocaleString());
    return true;
  }

  export async function runQuickBackup(passphrase: string = "", incremental: boolean = false): Promise<any> {
    const basePath = getVaultBasePath();
    if (!basePath) {
      PatchLab.notify("Backup requires a local filesystem vault path");
      return { ok: false, error: "no_vault_path" };
    }
    const stamp = new Date().toISOString().replace(/[:.]/g, "-").slice(0, 19);
    const ext = passphrase ? ".plenc.zip" : ".zip";
    const outPath = `${basePath}/.patchlab-backups/backup-${stamp}${ext}`;
    const sinceMs = incremental ? PatchLab.getPref("last_backup_ts", 0) : 0;
    PatchLab.callNative("updateLiveActivity", 1, "PatchLab Backup", "Creating vault archive...", 30, 100, true);
    const res = PatchLab.callNative("createBackup", basePath, outPath, passphrase, sinceMs);
    PatchLab.callNative("clearLiveActivity", 1);
    if (res.ok) {
      PatchLab.setPref("last_backup_ts", Date.now());
      PatchLab.setPref("last_backup_path", outPath);
      PatchLab.notify(`Backup OK (${res.data.fileCount} files, SHA256 ${String(res.data.sha256).slice(0, 10)}...)`);
    } else {
      PatchLab.notify("Backup failed: " + res.error);
    }
    return res;
  }

  // Vault Health Monitor (broken links, orphan notes, duplicate basenames, missing attachments)
  export function runVaultHealthScan(): {
    totalNotes: number;
    brokenLinks: Array<{ source: string; target: string }>;
    orphanNotes: string[];
    duplicateTitles: Array<{ title: string; paths: string[] }>;
    missingAttachments: Array<{ source: string; target: string }>;
  } {
    const app = PatchLab.getApp();
    if (!app || !app.vault) return { totalNotes: 0, brokenLinks: [], orphanNotes: [], duplicateTitles: [], missingAttachments: [] };
    const mdFiles = app.vault.getMarkdownFiles();
    const resolved = app.metadataCache.resolvedLinks || {};
    const unresolved = app.metadataCache.unresolvedLinks || {};

    const incoming = new Set<string>();
    for (const src of Object.keys(resolved)) {
      for (const dst of Object.keys(resolved[src] || {})) incoming.add(dst);
    }

    const brokenLinks: Array<{ source: string; target: string }> = [];
    const missingAttachments: Array<{ source: string; target: string }> = [];
    for (const src of Object.keys(unresolved)) {
      for (const target of Object.keys(unresolved[src] || {})) {
        if (/\.(png|jpe?g|gif|webp|pdf|mp3|wav|m4a|svg)$/i.test(target)) {
          missingAttachments.push({ source: src, target });
        } else {
          brokenLinks.push({ source: src, target });
        }
      }
    }

    const byTitle = new Map<string, string[]>();
    const orphanNotes: string[] = [];
    for (const f of mdFiles) {
      const k = f.basename.toLowerCase();
      const arr = byTitle.get(k) || [];
      arr.push(f.path);
      byTitle.set(k, arr);
      const outCount = Object.keys(resolved[f.path] || {}).length;
      if (!incoming.has(f.path) && outCount === 0) orphanNotes.push(f.path);
    }

    const duplicateTitles: Array<{ title: string; paths: string[] }> = [];
    byTitle.forEach((paths, title) => {
      if (paths.length > 1) duplicateTitles.push({ title, paths });
    });

    return { totalNotes: mdFiles.length, brokenLinks, orphanNotes, duplicateTitles, missingAttachments };
  }

  // Smart Attachment Manager (orphaned & duplicate attachments by hash)
  export async function scanAttachments(): Promise<{ total: number; orphans: string[]; duplicates: Array<{ hash: string; paths: string[] }> }> {
    const app = PatchLab.getApp();
    if (!app || !app.vault) return { total: 0, orphans: [], duplicates: [] };
    const allFiles = app.vault.getFiles().filter((f: any) => f.extension !== "md");
    const resolved = app.metadataCache.resolvedLinks || {};
    const referenced = new Set<string>();
    for (const src of Object.keys(resolved)) {
      for (const dst of Object.keys(resolved[src] || {})) referenced.add(dst);
    }
    const orphans: string[] = [];
    const byHash = new Map<string, string[]>();
    for (const f of allFiles) {
      if (!referenced.has(f.path)) orphans.push(f.path);
      try {
        const buf = await app.vault.readBinary(f);
        const h = await sha256Buffer(buf);
        const list = byHash.get(h) || [];
        list.push(f.path);
        byHash.set(h, list);
      } catch {}
    }
    const duplicates: Array<{ hash: string; paths: string[] }> = [];
    byHash.forEach((paths, hash) => { if (paths.length > 1) duplicates.push({ hash, paths }); });
    return { total: allFiles.length, orphans, duplicates };
  }

  // Safe non-destructive per-note AES-256-GCM encryption (.md.plenc)
  export async function encryptNoteFile(path: string, passphrase: string): Promise<string> {
    const app = PatchLab.getApp();
    const clean = PatchLab.sanitizePath(path);
    const f = app.vault.getAbstractFileByPath(clean);
    if (!f) throw new Error("File not found");
    const plain = await app.vault.read(f);
    const r = PatchLab.callNative<string>("encryptText", plain, passphrase);
    if (!r.ok || !r.data) throw new Error(r.error || "Encryption failed");
    const encPath = clean + ".plenc";
    const envelope = `--- PATCHLAB AES-256-GCM ENCRYPTED NOTE (PLENC1) ---\n${r.data}\n`;
    const existing = app.vault.getAbstractFileByPath(encPath);
    if (existing) await app.vault.modify(existing, envelope);
    else await app.vault.create(encPath, envelope);
    return encPath;
  }

  export async function decryptNoteFile(encPath: string, passphrase: string): Promise<string> {
    const app = PatchLab.getApp();
    const clean = PatchLab.sanitizePath(encPath);
    const f = app.vault.getAbstractFileByPath(clean);
    if (!f) throw new Error("Encrypted file not found");
    const raw = await app.vault.read(f);
    const lines = raw.trim().split("\n");
    const b64 = lines[lines.length - 1].trim();
    const r = PatchLab.callNative<string>("decryptText", b64, passphrase);
    if (!r.ok || r.data === undefined) throw new Error(r.error || "Decryption failed (wrong passphrase?)");
    return r.data;
  }

  export function simpleHash(s: string): string {
    let h = 2166136261;
    for (let i = 0; i < s.length; i++) {
      h ^= s.charCodeAt(i);
      h = Math.imul(h, 16777619);
    }
    return (h >>> 0).toString(16);
  }

  export async function sha256Buffer(buf: ArrayBuffer): Promise<string> {
    if (crypto && crypto.subtle) {
      const digest = await crypto.subtle.digest("SHA-256", buf);
      return Array.from(new Uint8Array(digest)).map((b) => b.toString(16).padStart(2, "0")).join("");
    }
    return simpleHash(new TextDecoder().decode(new Uint8Array(buf).slice(0, 4096)));
  }
}
