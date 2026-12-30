#!/usr/bin/env node
/**
 * Silo Morphe multi-store fan-out.
 *
 * Runs after every "Release" workflow (and on release:published / manual dispatch).
 * Publishes one release to every channel a Morphe patch source can reach:
 *
 *   - Morphe Manager (signed .mpp source metadata check)      [always]
 *   - Awesome Morphe community index (auto issue on miss)     [PR/issue]
 *   - morphe-patches.software community index (presence check)
 *   - Obtainium (config + one-click deep link)               [when APK assets exist]
 *   - Komi Store (GitHub topics + Prism refresh)              [always topics, indexes APKs]
 *   - GitHub Releases provenance checklist                    [always]
 *
 * No dependencies. Never fails the release: every target is recorded in
 * dist-stores/report.json and the job summary.
 */

import fs from 'node:fs/promises';
import path from 'node:path';
import process from 'node:process';
import { fileURLToPath } from 'node:url';

const __dirname = path.dirname(fileURLToPath(import.meta.url));
const ROOT = path.resolve(__dirname, '..');
const OUT_DIR = path.join(ROOT, 'dist-stores');
const API = 'https://api.github.com';
const [OWNER, REPO] = (process.env.GITHUB_REPOSITORY || 'mjyoke1111/x-enhanced').split('/');
const TOKEN = (process.env.GITHUB_TOKEN || '').trim();
const SYNC_TOKEN = (process.env.STORE_SYNC_TOKEN || '').trim();
const args = process.argv.slice(2);
const tagArg = args.find((a) => a.startsWith('--tag='))?.slice(6) || process.env.TAG || '';

const STORE_TOPICS = [
  'morphe',
  'morphe-patches',
  'android',
  'patches',
  'obtainium',
  'komi-store',
  'open-source',
  'github-releases',
  'reverse-engineering',
  'customization'
];

const APP_META = {
  'x-enhanced': { id: 'com.twitter.android', name: 'X Enhanced', description: 'Stock-first Morphe patch bundle for X (Twitter) — 79 modular patches.' },
  'gphotos-ultimate': { id: 'com.google.android.apps.photos', name: 'GPhotos Ultimate', description: 'Stock-first Morphe patch bundle for Google Photos — 22 modular patches.' },
  'mjyoke-morphe-patches': { id: 'mjyoke.morphe.patches', name: 'MJYOKE Morphe Patches', description: 'Unified Morphe patch source — X Enhanced + GPhotos Ultimate, 101 patches.' }
}[REPO] || { id: `mjyoke.${REPO}`, name: REPO, description: 'Morphe patch source.' };

const report = { generatedAt: new Date().toISOString(), repo: `${OWNER}/${REPO}`, tag: '', targets: [] };
const summary = [];
function record(target, status, detail, extra = {}) {
  report.targets.push({ target, status, detail, ...extra });
  summary.push(`- **${target}**: ${status}${detail ? ` — ${detail}` : ''}`);
  console.log(`[${status.toUpperCase()}] ${target}: ${detail || ''}`);
}

async function gh(method, rel, { token = TOKEN, body, accept = 'application/vnd.github+json', apiVersion = true } = {}) {
  const url = rel.startsWith('http') ? rel : `${API}/${rel.replace(/^\/+/, '')}`;
  const headers = { Accept: accept, 'User-Agent': 'silo-morphe-publish-stores' };
  if (apiVersion) headers['X-GitHub-Api-Version'] = '2022-11-28';
  if (token) headers.Authorization = `Bearer ${token}`;
  if (body !== undefined) headers['Content-Type'] = 'application/json';
  const res = await fetch(url, { method, headers, ...(body !== undefined ? { body: JSON.stringify(body) } : {}) });
  const text = await res.text();
  let data = text;
  try { data = text ? JSON.parse(text) : null; } catch { /* keep text */ }
  return { ok: res.ok, status: res.status, data, text };
}

async function fetchText(url) {
  const res = await fetch(url, { headers: { 'User-Agent': 'silo-morphe-publish-stores' } });
  if (!res.ok) throw new Error(`HTTP ${res.status} ${url}`);
  return res.text();
}

async function resolveRelease() {
  if (tagArg) {
    const r = await gh('GET', `repos/${OWNER}/${REPO}/releases/tags/${encodeURIComponent(tagArg)}`);
    if (r.ok) return r.data;
    throw new Error(`release ${tagArg} not found (HTTP ${r.status})`);
  }
  const r = await gh('GET', `repos/${OWNER}/${REPO}/releases/latest`);
  if (!r.ok) throw new Error(`latest release HTTP ${r.status}`);
  return r.data;
}

function isBundleAsset(a) {
  return /\.mpp$/i.test(a.name) && !/sources|javadoc/i.test(a.name);
}
function isApkAsset(a) {
  return /\.(apk|apkm|apks|xapk)$/i.test(a.name);
}

async function checkMorphe(release) {
  const bundle = (release.assets || []).find(isBundleAsset);
  if (!bundle) { record('Morphe Manager', 'fail', 'no .mpp asset on release'); return; }
  let signed = false;
  let fingerprint = '';
  try {
    // The signature comment lives at the tail of the ZIP. Fetch it via the asset API.
    const res = await fetch(bundle.url, {
      headers: { Authorization: `Bearer ${TOKEN}`, Accept: 'application/octet-stream', 'User-Agent': 'silo-morphe-publish-stores' }
    });
    if (res.ok) {
      const buf = Buffer.from(await res.arrayBuffer());
      const tail = buf.subarray(Math.max(0, buf.length - 4096)).toString('latin1');
      signed = tail.includes('MorpheSig1');
    }
  } catch { /* signing check is best-effort */ }
  try {
    const meta = await gh('GET', `repos/${OWNER}/${REPO}/contents/patches-bundle.json`);
    if (meta.ok) {
      const bundleMeta = JSON.parse(Buffer.from(meta.data.content, 'base64').toString('utf8'));
      if (bundleMeta.public_key) {
        const digest = await crypto.subtle.digest('SHA-256', Uint8Array.from(atob(bundleMeta.public_key), (c) => c.charCodeAt(0)));
        const hex = [...new Uint8Array(digest)].map((b) => b.toString(16).padStart(2, '0')).join('');
        fingerprint = hex.slice(0, 16).match(/.{4}/g).join(' ');
      }
    }
  } catch { /* metadata is best-effort */ }
  record(
    'Morphe Manager',
    signed ? 'ok' : 'warn',
    signed
      ? `signed .mpp ${bundle.name} · key ${fingerprint || 'published'} · source https://morphe.software/add-source?github=${OWNER}/${REPO}`
      : `bundle ${bundle.name} present but no MorpheSig1 signature found (signing secret missing?)`,
    { asset: bundle.name, size: bundle.size, signed, fingerprint }
  );
}

async function checkMorpheCommunity() {
  try {
    const data = JSON.parse(await fetchText('https://morphe-patches.software/data/bundles.json'));
    const hit = (data.bundles || []).some((b) => String(b.repo || '').toLowerCase() === `${OWNER}/${REPO}`.toLowerCase());
    record('Morphe community index (morphe-patches.software)', hit ? 'ok' : 'pending',
      hit ? 'repo indexed' : 'not indexed yet — captcha-gated submit at https://morphe-patches.software/#submit (crawler also discovers repos)');
  } catch (err) {
    record('Morphe community index (morphe-patches.software)', 'warn', `check failed: ${err.message}`);
  }
}

async function submitAwesomeMorphe(release) {
  try {
    const data = JSON.parse(await fetchText('https://awesome-morphe.pages.dev/bundles.json'));
    const hit = (data.bundles || []).some((b) => String(b.repo || '').toLowerCase() === `${OWNER}/${REPO}`.toLowerCase());
    if (hit) { record('Awesome Morphe index', 'ok', 'repo indexed'); return; }
    if (!SYNC_TOKEN) { record('Awesome Morphe index', 'skipped', 'STORE_SYNC_TOKEN not set; issue not opened'); return; }
    const q = encodeURIComponent(`repo:nvbangg/awesome-morphe "${OWNER}/${REPO}" in:body`);
    const search = await gh('GET', `search/issues?q=${q}&per_page=5`, { token: SYNC_TOKEN });
    const existing = (search.data?.items || []).find((i) => (i.body || '').includes(`${OWNER}/${REPO}`));
    if (existing) { record('Awesome Morphe index', 'pending', `submission issue already exists: ${existing.html_url}`); return; }
    const body = [
      '### Repository URL', `https://github.com/${OWNER}/${REPO}`, '',
      '### Description', APP_META.description, '',
      '### Confirmation',
      '- [x] The bundle works in [Morphe Manager](https://github.com/MorpheApp/morphe-manager)',
      '- [x] The repository is hosted on a supported platform (GitHub, GitLab, Codeberg, Gitea, or Gitdab)'
    ].join('\n');
    const issue = await gh('POST', 'repos/nvbangg/awesome-morphe/issues', {
      token: SYNC_TOKEN,
      body: { title: `[Add Bundle] ${OWNER}/${REPO}`, body, labels: ['add-bundle'] }
    });
    record('Awesome Morphe index', issue.ok ? 'ok' : 'warn',
      issue.ok ? `submission issue opened: ${issue.data.html_url}` : `issue create failed HTTP ${issue.status}: ${String(issue.text).slice(0, 160)}`);
  } catch (err) {
    record('Awesome Morphe index', 'warn', `check failed: ${err.message}`);
  }
}

async function publishObtainium(release) {
  const apks = (release.assets || []).filter(isApkAsset);
  if (!apks.length) {
    record('Obtainium', 'skipped', 'no APK asset on this release (patch bundle only) — Obtainium tracks APKs; config is emitted once an APK is attached');
    return;
  }
  const config = { id: APP_META.id, url: `https://github.com/${OWNER}/${REPO}`, author: OWNER, name: APP_META.name };
  const deepLink = `https://apps.obtainium.imranr.dev/redirect?r=obtainium://app/${encodeURIComponent(JSON.stringify(config))}`;
  await fs.mkdir(path.join(OUT_DIR, 'obtainium'), { recursive: true });
  await fs.writeFile(path.join(OUT_DIR, 'obtainium', `${REPO}.json`), JSON.stringify(config, null, 2) + '\n');
  await fs.writeFile(path.join(OUT_DIR, 'obtainium', 'badge-url.txt'), deepLink + '\n');
  record('Obtainium', 'ok', `APK asset(s): ${apks.map((a) => a.name).join(', ')} · deep link ready`);
}

async function publishKomi(repoMeta) {
  const current = Array.isArray(repoMeta.topics) ? repoMeta.topics : [];
  const merged = Array.from(new Set([...current, ...STORE_TOPICS])).slice(0, 20);
  try {
    const put = await gh('PUT', `repos/${OWNER}/${REPO}/topics`, {
      token: SYNC_TOKEN || TOKEN,
      accept: 'application/vnd.github.mercy-preview+json',
      apiVersion: false,
      body: { names: merged }
    });
    if (!put.ok) throw new Error(`topics HTTP ${put.status}`);
  } catch (err) {
    record('Komi Store', 'warn', `topics update failed: ${err.message}`);
    return;
  }
  try {
    const refresh = await fetch(`https://api.github-store.org/v1/repo/${encodeURIComponent(OWNER)}/${encodeURIComponent(REPO)}/refresh`, {
      method: 'POST',
      headers: { Accept: 'application/json', 'User-Agent': 'silo-morphe-publish-stores' }
    });
    const detail = refresh.ok ? 'topics synced; Prism refresh requested' : refresh.status === 429 ? 'topics synced; Komi API cooldown (429), next crawler pass picks it up' : `topics synced; Komi refresh HTTP ${refresh.status}`;
    record('Komi Store', refresh.ok || refresh.status === 429 ? 'ok' : 'warn', detail + ' (Komi indexes installable release assets; APK assets go live automatically)');
  } catch (err) {
    record('Komi Store', 'warn', `topics synced; Komi refresh warning: ${err.message}`);
  }
}

async function main() {
  await fs.mkdir(OUT_DIR, { recursive: true });
  const release = await resolveRelease();
  report.tag = release.tag_name;
  report.version = release.tag_name.replace(/^v/i, '');
  report.htmlUrl = release.html_url;
  const repoMeta = (await gh('GET', `repos/${OWNER}/${REPO}`)).data || {};
  report.description = repoMeta.description || '';

  await checkMorphe(release);
  await submitAwesomeMorphe(release);
  await checkMorpheCommunity();
  await publishObtainium(release);
  await publishKomi(repoMeta);

  const apks = (release.assets || []).filter(isApkAsset);
  record('GitHub Releases', 'ok', `${(release.assets || []).length} asset(s) — ${(release.assets || []).map((a) => a.name).join(', ') || 'none'}${apks.length ? '' : ' · no APK asset yet (Obtainium / Komi need one)'}`);

  await fs.writeFile(path.join(OUT_DIR, 'report.json'), JSON.stringify(report, null, 2) + '\n');
  const md = [`## Store fan-out — ${release.tag_name}`, '', ...summary, ''].join('\n');
  await fs.writeFile(path.join(OUT_DIR, 'summary.md'), md);
  if (process.env.GITHUB_STEP_SUMMARY) {
    await fs.appendFile(process.env.GITHUB_STEP_SUMMARY, md + '\n').catch(() => {});
  }
  console.log(md);
}

main().catch(async (err) => {
  record('publish-stores', 'fail', err.message);
  console.error(err);
  await fs.mkdir(OUT_DIR, { recursive: true }).catch(() => {});
  await fs.writeFile(path.join(OUT_DIR, 'report.json'), JSON.stringify(report, null, 2) + '\n').catch(() => {});
  process.exitCode = 1;
});
