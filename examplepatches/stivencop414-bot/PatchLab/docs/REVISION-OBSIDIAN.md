# Technical Reverse Engineering Report & 20 Mandatory Investigations — Obsidian 1.15.1

## REA Evidence Summary
- **REA Version:** `rea-agents@7.0.0` (commit `865ab5819`), backend `jadx-headless-mcp@0.8.0` (SHA-256 `4b9a01c23845c123c217840182d2b5f2c26a7ca20dec3d08810b310fc80a2372`), cross-checked with JADX `1.5.1`, Apktool `2.11.1`, `readelf`, and live Android 15 CDP dynamic verification.
- **REA Evidence IDs:**
  - `ev_fdd1bf48cb0105f9c861479e5ae94ee81aff6bc3fac5784c8c0c6449599194dc` (`search_android_classes`, 6,448 classes, 1,674 resources)
  - `ev_218731c8722632946e91c61e4513b2ff0405f4c038e259c5c1c55f2679043b2c` (`trace_android_references` on `md.obsidian.MainActivity`)

## The 20 Mandatory Technical Investigations

1. **JavaScript Architecture Analysis:** Obsidian 1.15.1 loads `assets/public/index.html` -> CodeMirror 5/6 addons, Moment, i18next, `scrypt.js`, `turndown.js`, `enhance.js`, `i18n.js`, and 3.41 MB `app.js` (+ 595 KB `app.css`, `worker.js`, `pdfjs`, `defuddle.full.js`, `readability.js`, `mathjax`). Exposes global `window.app` (`vault`, `workspace`, `metadataCache`, `setting`, `commands`, `plugins`).
2. **WebView Bridge Analysis:** Built on Capacitor (`com.getcapacitor.m` `BridgeActivity`, `com.getcapacitor.k` `Bridge`, `com.getcapacitor.e0` `BridgeWebViewClient`, `CapacitorWebView`, `androidScheme: "http"`, `webContentsDebuggingEnabled: true`). `MainActivity$a` wraps `shouldInterceptRequest` to add `Content-Security-Policy: sandbox` on `/_capacitor_file_*`. PatchLab adds a restricted `@JavascriptInterface` (`PatchLabNative`) plus deterministic `assets/public/index.html` + `assets/public/patchlab/*` injection.
3. **Native Interface Analysis:** 13 Capacitor plugins in `capacitor.plugins.json` including `@aparajita/capacitor-secure-storage` (Android Keystore), `@capacitor/filesystem` backed by JNI `libfs.so` (`nativeListFoldersRecursive`, `nativeStat`, `nativeStatRecursive`, `nativeUtimes`), plus Jetpack Glance widgets & 5 Quick Settings Tile services in `md.obsidian.entrypoints.*`.
4. **Sync Architecture Analysis:** Obsidian Sync uses proprietary remote endpoints (`obsidian.md/sync`, IndexedDB `*-sync` store) gated by server-side subscription tokens. Enabling UI alone does NOT grant remote sync. PatchLab implements an independent `SyncProvider` engine (Google Drive v3, OneDrive Graph, WebDAV, GitHub REST, S3, Self-Hosted, P2P LAN) without spoofing commercial subscriptions.
5. **Publish Architecture Analysis:** Obsidian Publish requires authenticated remote Obsidian Publish servers. PatchLab implements independent `Self-Hosted Publish` exporting static HTML, Quartz, MkDocs, and Hugo bundles with explicit user confirmation.
6. **Plugin Runtime Analysis:** Community plugins load from `<vault>/.obsidian/plugins/*/main.js` inside the shared WebView JS realm (`app.plugins.loadPlugin`). PatchLab instruments `loadPlugin` for timing/errors without auto-enabling community plugins.
7. **Storage Architecture Analysis:** Vaults reside on external shared storage (`MANAGE_EXTERNAL_STORAGE`) or app storage, accelerated by `libfs.so` (gracefully falls back to Java NIO on non-arm64 emulators). PatchLab adds Android SAF `ACTION_OPEN_DOCUMENT_TREE` persistable URI support.
8. **Background Execution Analysis:** `androidx.work.WorkManager` (`SystemJobService`, `SystemForegroundService`) is already bundled in Obsidian's DEX/manifest for widget refresh. PatchLab adds battery & metered-network policies plus live activity notifications (`POST_NOTIFICATIONS`).
9. **Signature Compatibility Analysis:** Original XAPK is signed by Google Play RSA-4096 key (`f6eec988...`, v1+v2+v3+SourceStamp). Re-signing with Morphe test key changes the signature (incompatible with in-place Play Store upgrade; clean install required). Verified `apksigner verify --min-sdk-version 24` = PASS.
10. **Morphe Compatibility Analysis:** Morphe Patcher 2.4.0 natively handles `Obsidian_1.15.1.xapk` (`ApkFileType.XAPK`), applies all 45 default patches in 9.8s, passes `--validate` (unique fingerprints) and cross-DEX verification (11,548 classes across 4 DEX files).
11. **AI Integration Architecture Analysis:** WebView `fetch()` suffers CORS blocks against OpenAI/Anthropic/Ollama/custom endpoints. Routing AI calls through `PatchLabHttpClient` (TLS-verified native `HttpsURLConnection` + SSE streaming + native Keystore `{SECRET:...}` injection) solves CORS and isolates API keys from JS.
12. **MCP Transport Compatibility Analysis:** Desktop `stdio` child processes are impractical/restricted on Android. PatchLab MCP Client targets Streamable HTTP & SSE over native HTTPS; MCP Vault Server runs strictly on `127.0.0.1` with constant-time Bearer token auth and Read-Only default.
13. **Local Database Architecture Analysis:** Obsidian ships `androidx.room` (native) and IndexedDB (WebView). PatchLab stores settings in private `SharedPreferences`, secrets in Keystore-encrypted prefs, and incremental RAG chunks in memory/IndexedDB.
14. **Vector Search Performance Analysis:** Measured on real synthetic vaults via Node.js benchmark: `VAULT-MEDIUM` (1,000 notes / 3,000 chunks) indexed in **75 ms**, searched in **11 ms**; `VAULT-LARGE` (10,000 notes / 30,000 chunks) indexed in **490 ms**, searched in **47 ms**.
15. **Android Keystore Integration Analysis:** Implemented `PatchLabKeystore` (`AndroidKeyStore`, 256-bit AES/GCM/NoPadding, randomized IV). Verified live on Limrun Android 15 (`E2E-PAT-05 PASS`).
16. **Background Sync Reliability Analysis:** Implemented metered-network (`ConnectivityManager.isActiveNetworkMetered`) and low-battery (`<15%`) guards, hash-based change detection, and 3-way conflict backups.
17. **Plugin Isolation Feasibility Analysis:** Because Obsidian community plugins execute via `eval`/`Function` in the same WebView JS context as `app.js`, true OS/process sandboxing of plugins inside WebView is **architecturally impossible**. PatchLab honestly documents this, isolates Keystore secrets in Java (`{SECRET:...}` substitution so plugins cannot read raw API keys), and adds audit logging.
18. **Large Vault Performance Analysis:** Verified 10,000-note synthetic vault (`VAULT-LARGE`, 4.0 MB Markdown, 30,000 chunks) indexes in <0.5s with sub-50ms lexical/hybrid query latency.
19. **Concurrent File Modification Analysis:** Mitigated via pre-write snapshots (`Local Version History`), 3-way conflict detection (`baseContent` hash tracking), and automatic `.remote-*`/`.local-*` conflict backup copies.
20. **Obsidian Version Migration Analysis:** All bytecode hooks avoid hardcoded obfuscated Capacitor names (`com.getcapacitor.m`, `k`, `S`, `K` are resolved dynamically from `md.obsidian.MainActivity` superclass, field types, and `()Landroid/webkit/WebView;` signature). Only `MainActivity`, `shouldInterceptRequest`, and `assets/public/index.html` anchors are needed across future Obsidian versions.

## 25 New Development Opportunities (Derived from REA Findings)
1. **Knowledge Graph AI** (Leverage bundled `pixi.min.js` + `metadataCache.resolvedLinks` for semantic cluster coloring)
2. **Contradiction Detection** (Compare claims across linked notes via RAG + AI Gateway)
3. **Intelligent Note Merge** (Combine duplicate-title notes detected by Vault Health Monitor with 3-way diff)
4. **Agent Memory** (Persistent per-vault preference/summary note in `_patchlab_memory.md`)
5. **Multi-Agent Collaboration** (Researcher + Editor + Reviewer staged prompts over AI Gateway)
6. **Model Comparison Arena** (Side-by-side latency/output comparison across OpenAI/Anthropic/Gemini/Ollama)
7. **AI Prompt Library** (Vault-backed `_patchlab_prompts/*.md` template picker)
8. **AI Provider Router** (Auto-route short/private tasks to Ollama LAN, complex reasoning to cloud)
9. **Knowledge Timeline** (Chronological frontmatter `created`/`updated` viewer)
10. **Task Extraction** (Extract `- [ ]` tasks from voice transcripts, meetings, and daily notes)
11. **Document Diff Intelligence** (AI summary of Local Version History diffs)
12. **Advanced Markdown Tools** (Table formatter, frontmatter schema validator, TOC generator)
13. **PDF Intelligence** (Direct hook into Obsidian's bundled `assets/public/lib/pdfjs/pdf.min.mjs` for zero-dependency PDF Q&A)
14. **Smart Clipboard** (Explicit-trigger URL/Markdown cleanup via bundled `turndown.js`)
15. **Offline Knowledge Assistant** (100% offline BM25 RAG + LAN Ollama/llama.cpp)
16. **Local Embedding Engine** (ONNX/WASM quantized MiniLM evaluation vs Ollama `nomic-embed-text`)
17. **Cross-Vault Search** (Query multiple authorized SAF vault roots via `PatchLabNative`)
18. **Dynamic Widgets** (Extend `md.obsidian.entrypoints.appwidget.*` Glance widgets for Quick AI & Sync status)
19. **Workflow Marketplace** (Signed JSON/Markdown workflow templates with permission audit)
20. **Agent Audit Log** (Exportable tamper-evident log of every Agent & MCP tool invocation)
21. **Token Budget Manager** (Hard daily/session token caps enforced before HTTP dispatch)
22. **AI Cost Dashboard** (Per-model token and latency telemetry)
23. **Mobile Workspace Profiles** (Switch between Phone Compact, Tablet Multi-Pane, and DeX profiles)
24. **Intelligent File Organization** (Preview-first folder/tag reorganization plans with rollback)
25. **Contextual Commands** (Selection-aware floating actions in CodeMirror 6)
