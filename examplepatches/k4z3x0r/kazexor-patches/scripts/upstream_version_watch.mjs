#!/usr/bin/env node
import fs from 'node:fs/promises';
import path from 'node:path';
import process from 'node:process';
import { createHash } from 'node:crypto';
import { app as getPlayApp } from '@mradex77/google-play-scraper';

const ISSUE_TITLE = 'Upstream app compatibility review';
const UNKNOWN_VERSION = /^(?:vary|varies with device|varies by device)$/i;

function parseArgs(argv) {
  const result = { root: process.cwd(), output: '', updateSnapshot: false, publishIssue: false };
  for (let i = 0; i < argv.length; i += 1) {
    const arg = argv[i];
    if (arg === '--root') result.root = path.resolve(argv[++i]);
    else if (arg === '--output') result.output = path.resolve(argv[++i]);
    else if (arg === '--update-snapshot') result.updateSnapshot = true;
    else if (arg === '--publish-issue') result.publishIssue = true;
    else if (arg === '--help' || arg === '-h') result.help = true;
    else throw new Error(`Unknown argument: ${arg}`);
  }
  return result;
}

function makeCompatibilityMap(catalog) {
  const apps = new Map();
  for (const patch of catalog.patches ?? []) {
    for (const compatible of patch.compatiblePackages ?? []) {
      const packageName = compatible.packageName;
      if (!packageName) continue;
      if (!apps.has(packageName)) apps.set(packageName, { patches: new Map() });
      const app = apps.get(packageName);
      const targets = compatible.targets ?? [];
      const stableVersions = new Set();
      let anyVersionTarget = false;
      for (const target of targets) {
        if (target.isExperimental) continue;
        if (typeof target.version === 'string' && target.version.trim()) stableVersions.add(target.version.trim());
        else anyVersionTarget = true;
      }
      app.patches.set(patch.name, { stableVersions, anyVersionTarget });
    }
  }
  return apps;
}

function isExactVersion(value) {
  return typeof value === 'string' && value.trim().length > 0 && !UNKNOWN_VERSION.test(value.trim());
}

function formatTimestamp(value) {
  if (!Number.isFinite(value) || value <= 0) return null;
  return new Date(value).toISOString();
}

function escapeCell(value) {
  return String(value ?? '').replace(/[|\r\n]/g, ' ').trim();
}

function firstMetaValue(html, key) {
  const escaped = key.replace(/[.*+?^${}()|[\]\\]/g, '\\$&');
  const match = html.match(new RegExp(`<meta[^>]+(?:property|name)=["']${escaped}["'][^>]+content=["']([^"']+)["']`, 'i'))
    ?? html.match(new RegExp(`<meta[^>]+content=["']([^"']+)["'][^>]+(?:property|name)=["']${escaped}["']`, 'i'));
  return match?.[1]?.replace(/&amp;/g, '&').replace(/&quot;/g, '"').trim() ?? '';
}

async function getPublicPageListing(source) {
  const response = await fetch(source.url, { headers: { 'user-agent': 'Mozilla/5.0 (compatible; ZaxorCompatibilityWatch/1.0)' } });
  if (!response.ok) throw new Error(`Source page returned HTTP ${response.status}`);
  const html = await response.text();
  let updatedMs = Date.parse(response.headers.get('last-modified') ?? '') || null;
  let fingerprint = response.headers.get('etag') || '';
  if (source.sourceType === 'official-page' && source.downloadUrl) {
    const apkResponse = await fetch(source.downloadUrl, { method: 'HEAD', redirect: 'follow', headers: { 'user-agent': 'Mozilla/5.0' } });
    if (!apkResponse.ok) throw new Error(`Official APK endpoint returned HTTP ${apkResponse.status}`);
    fingerprint = apkResponse.headers.get('etag') || apkResponse.headers.get('last-modified') || fingerprint;
    updatedMs = Date.parse(apkResponse.headers.get('last-modified') ?? '') || updatedMs;
  }
  const title = firstMetaValue(html, 'og:title') || source.appName;
  const description = firstMetaValue(html, 'og:description');
  if (!fingerprint) fingerprint = createHash('sha256').update(`${title}\n${description}`).digest('hex');
  return { title, version: null, updated: updatedMs, available: true, sourceFingerprint: fingerprint };
}

async function getSourceListing(source, registry) {
  if (source.sourceType === 'google-play') {
    const listing = await getPlayApp({
      appId: source.packageName,
      country: source.country || registry.country,
      lang: source.language || registry.language,
      throttle: 1,
    });
    return { ...listing, sourceFingerprint: '' };
  }
  if (source.sourceType === 'meta-store' || source.sourceType === 'official-page') return getPublicPageListing(source);
  throw new Error(`Unsupported sourceType: ${source.sourceType}`);
}

function buildIssueBody(report) {
  const rows = report.entries
    .filter(entry => entry.needsReviewPatchCount > 0 || entry.status === 'source_error' || entry.status === 'source_missing' || (entry.upstreamChanged && entry.status === 'version_unreported'))
    .map(entry => {
      const examples = (entry.patchesNeedingReview ?? []).slice(0, 8).map(escapeCell).join(', ')
        || escapeCell(entry.error || entry.sourceNote || 'Version varies by device');
      return `| ${escapeCell(entry.appName)} | \`${entry.packageName}\` | ${escapeCell(entry.latestVersion ?? 'not reported')} | ${entry.needsReviewPatchCount ?? 0}/${entry.patchCount ?? 0} | ${examples} |`;
    });
  return [
    report.summary.actionableChannels > 0
      ? 'A scheduled public store listing check found app versions that are not explicitly covered by every patch declaration, or an upstream listing that needs review.'
      : 'The latest scheduled check found no outstanding upstream compatibility reviews.',
    '',
    `Checked ${report.checkedAt} using each channel's registered public store or official app page. This is a triage signal, not proof that a patch is broken.`,
    '',
    '| App | Package | Observed version | Patches needing review | Examples |',
    '| :--- | :--- | :--- | ---: | :--- |',
    ...(rows.length ? rows : ['| — | — | — | — | No channels currently need review. |']),
    '',
    'Review the source APK and patch behavior before changing compatibility targets. The workflow does not modify patch declarations.',
    '',
    `Machine-readable report: ${report.summary.actionableChannels} channel(s) need review; ${report.summary.sourceErrors} source error(s).`,
  ].join('\n');
}

async function publishIssue(report) {
  const token = process.env.GITHUB_TOKEN;
  const repository = process.env.GITHUB_REPOSITORY;
  if (!token || !repository) throw new Error('--publish-issue requires GITHUB_TOKEN and GITHUB_REPOSITORY');
  const [owner, repo] = repository.split('/');
  const headers = {
    accept: 'application/vnd.github+json',
    authorization: `Bearer ${token}`,
    'x-github-api-version': '2022-11-28',
    'content-type': 'application/json',
  };
  const query = encodeURIComponent(`repo:${repository} is:issue is:open in:title "${ISSUE_TITLE}"`);
  const listResponse = await fetch(`https://api.github.com/search/issues?q=${query}&per_page=100`, { headers });
  if (!listResponse.ok) throw new Error(`GitHub issue lookup failed (${listResponse.status})`);
  const openIssues = await listResponse.json();
  const existing = (openIssues.items ?? []).find(issue => issue.title === ISSUE_TITLE);
  if (!existing && report.summary.actionableChannels === 0) return null;
  const body = buildIssueBody(report);
  if (existing) {
    if (report.summary.actionableChannels === 0) {
      const response = await fetch(`https://api.github.com/repos/${owner}/${repo}/issues/${existing.number}`, {
        method: 'PATCH', headers, body: JSON.stringify({ body, state: 'closed', state_reason: 'completed' }),
      });
      if (!response.ok) throw new Error(`GitHub issue close failed (${response.status})`);
      return existing.html_url;
    }
    const response = await fetch(`https://api.github.com/repos/${owner}/${repo}/issues/${existing.number}`, {
      method: 'PATCH', headers, body: JSON.stringify({ body }),
    });
    if (!response.ok) throw new Error(`GitHub issue update failed (${response.status})`);
    return existing.html_url;
  }
  const response = await fetch(`https://api.github.com/repos/${owner}/${repo}/issues`, {
    method: 'POST', headers, body: JSON.stringify({ title: ISSUE_TITLE, body }),
  });
  if (!response.ok) throw new Error(`GitHub issue creation failed (${response.status})`);
  return (await response.json()).html_url;
}

async function appendStepSummary(report) {
  const summaryPath = process.env.GITHUB_STEP_SUMMARY;
  if (!summaryPath) return;
  const lines = [
    '## Upstream app version watch',
    '',
    `- Channels checked: ${report.summary.checked}/${report.summary.channels}`,
    `- Channels needing review: ${report.summary.actionableChannels}`,
    `- Patch targets needing review: ${report.summary.patchesNeedingReview}`,
    `- Versions not reported: ${report.summary.unreportedVersions}`,
    `- Source errors: ${report.summary.sourceErrors}`,
  ];
  await fs.appendFile(summaryPath, `${lines.join('\n')}\n`, 'utf8');
}

async function main() {
  const args = parseArgs(process.argv.slice(2));
  if (args.help) {
    console.log('Usage: node scripts/upstream_version_watch.mjs [--root DIR] [--output FILE] [--update-snapshot] [--publish-issue]');
    return;
  }
  const catalogPath = path.join(args.root, 'patches-list.json');
  const registryPath = path.join(args.root, 'docs', 'compatibility', 'version-sources.json');
  const snapshotPath = path.join(args.root, 'docs', 'compatibility', 'upstream-version-snapshot.json');
  const catalog = JSON.parse(await fs.readFile(catalogPath, 'utf8'));
  const registry = JSON.parse(await fs.readFile(registryPath, 'utf8'));
  const priorSnapshot = await fs.readFile(snapshotPath, 'utf8').then(JSON.parse).catch(() => ({ entries: [] }));
  const supportedApps = makeCompatibilityMap(catalog);
  const previous = new Map((priorSnapshot.entries ?? []).map(entry => [entry.packageName, entry]));
  const sourceRecords = new Map((registry.packageChannels ?? []).map(entry => [entry.packageName, entry]));
  const entries = [];
  const nextSnapshot = new Map([...previous.entries()].filter(([pkg]) => supportedApps.has(pkg)));

  for (const packageName of [...supportedApps.keys()].sort()) {
    const source = sourceRecords.get(packageName);
    if (!source) {
      entries.push({ packageName, appName: packageName, status: 'source_missing', error: 'No source registry entry' });
      continue;
    }
    try {
      const listing = await getSourceListing(source, registry);
      const latestVersion = isExactVersion(listing.version) ? listing.version.trim() : null;
      const updatedMs = Number.isFinite(Number(listing.updated)) ? Number(listing.updated) : null;
      const prior = previous.get(packageName);
      const upstreamChanged = Boolean(prior && (
        (latestVersion && prior.version && latestVersion !== prior.version)
        || (updatedMs && prior.updatedMs && updatedMs !== prior.updatedMs)
        || (listing.sourceFingerprint && prior.sourceFingerprint && listing.sourceFingerprint !== prior.sourceFingerprint)
      ));
      const appCompatibility = supportedApps.get(packageName);
      const patchesNeedingReview = latestVersion
        ? [...appCompatibility.patches.entries()]
            .filter(([, target]) => !target.anyVersionTarget && !target.stableVersions.has(latestVersion))
            .map(([patchName]) => patchName)
        : [];
      let status = 'covered';
      if (listing.available === false) status = 'not_available';
      else if (!latestVersion) status = 'version_unreported';
      else if (patchesNeedingReview.length) status = 'review_needed';

      entries.push({
        packageName,
        appName: source.appName || listing.title || packageName,
        sourceUrl: source.url,
        sourceType: source.sourceType,
        sourceNote: source.sourceNote || '',
        latestVersion,
        lastPublishedAt: formatTimestamp(updatedMs),
        available: listing.available !== false,
        sourceFingerprint: listing.sourceFingerprint || '',
        patchCount: appCompatibility.patches.size,
        needsReviewPatchCount: patchesNeedingReview.length,
        patchesNeedingReview: patchesNeedingReview.slice(0, 20),
        upstreamChanged,
        status,
      });
      nextSnapshot.set(packageName, {
        packageName,
        version: latestVersion,
        updatedMs,
        available: listing.available !== false,
        sourceFingerprint: listing.sourceFingerprint || '',
      });
    } catch (error) {
      entries.push({
        packageName,
        appName: source.appName || packageName,
        sourceUrl: source.url,
        sourceType: source.sourceType,
        sourceNote: source.sourceNote || '',
        patchCount: supportedApps.get(packageName).patches.size,
        status: 'source_error',
        error: `${error.name || 'Error'}: ${error.message || String(error)}`,
      });
    }
  }

  const actionable = entries.filter(entry => entry.needsReviewPatchCount > 0 || entry.status === 'source_error' || entry.status === 'source_missing' || (entry.upstreamChanged && entry.status === 'version_unreported'));
  const sourceErrors = entries.filter(entry => entry.status === 'source_error' || entry.status === 'source_missing').length;
  const successful = entries.length - sourceErrors;
  const report = {
    schemaVersion: 1,
    source: 'Per-channel public store or official app page',
    checkedAt: new Date().toISOString(),
    catalogVersion: catalog.version,
    summary: {
      channels: entries.length,
      checked: successful,
      sourceErrors,
      reviewNeededChannels: entries.filter(entry => entry.status === 'review_needed').length,
      patchesNeedingReview: entries.reduce((sum, entry) => sum + (entry.needsReviewPatchCount || 0), 0),
      upstreamChangedChannels: entries.filter(entry => entry.upstreamChanged).length,
      actionableChannels: actionable.length,
      unreportedVersions: entries.filter(entry => entry.status === 'version_unreported').length,
    },
    entries,
  };

  if (args.updateSnapshot && successful > 0) {
    const snapshot = {
      schemaVersion: 1,
      source: report.source,
      entries: [...nextSnapshot.values()].sort((a, b) => a.packageName.localeCompare(b.packageName)),
    };
    await fs.mkdir(path.dirname(snapshotPath), { recursive: true });
    await fs.writeFile(snapshotPath, `${JSON.stringify(snapshot, null, 2)}\n`, 'utf8');
  }
  if (args.publishIssue && actionable.length > 0) {
    report.issueUrl = await publishIssue(report);
    console.log(`Updated compatibility review issue: ${report.issueUrl}`);
  } else if (args.publishIssue) {
    report.issueUrl = await publishIssue(report);
    if (report.issueUrl) console.log(`Closed resolved compatibility review issue: ${report.issueUrl}`);
  }

  if (args.output) {
    await fs.mkdir(path.dirname(args.output), { recursive: true });
    await fs.writeFile(args.output, `${JSON.stringify(report, null, 2)}\n`, 'utf8');
  }
  await appendStepSummary(report);

  console.log(JSON.stringify(report.summary));
  if (successful === 0) process.exitCode = 1;
}

main().catch(error => {
  console.error(`[upstream_version_watch] ${error.stack || error}`);
  process.exitCode = 1;
});
