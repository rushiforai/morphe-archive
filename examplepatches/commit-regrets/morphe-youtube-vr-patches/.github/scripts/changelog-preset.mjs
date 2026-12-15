/**
 * Changelog preset wrapper for the release notes generator (@semantic-release/release-notes-generator
 * `config` option). Two jobs, both because this repo's release notes are read by humans twice:
 * on GitHub and in Morphe Desktop's "Patch notes" viewer (morphe-desktop docs/documentation.md --
 * patch sources expand the release changelog before downloading a bundle).
 *
 * 1. Housekeeping stays out of the notes: chore/deps (Dependabot bumps), docs, ci, test,
 *    refactor and style carry `effect: 'hidden'` (the conventionalcommits v10 field name --
 *    `hidden: true` is the v9 spelling and silently KEEPS the entry), and commits with an
 *    internal scope (ci, build, deps, ...) are filtered too, whatever their type. Release
 *    triggering is the commit-analyzer's job and is untouched in .releaserc.js.
 * 2. Every entry has an app or patch label. An unscoped commit reads as **YouTube VR:**;
 *    a scoped commit uses a friendly patch label (sponsorblock -> SponsorBlock, quality ->
 *    Video quality, ...). This is the same shape the popular community bundles use.
 * 3. Each entry carries a short summary of its commit body as a nested bullet, capped --
 *    see formatBody. A body that opens with a lead-in sentence ending in a colon skips to its
 *    first detail (usually the first bullet), so "Review round ... five findings:" does not
 *    become the whole note. The preset's own transform runs first (type filtering, reference
 *    formatting); this wrapper only enriches its output.
 *
 * Loaded by .releaserc.js: `config: './.github/scripts/changelog-preset.mjs'`.
 */
import conventionalcommits from 'conventional-changelog-conventionalcommits';

/**
 * Bodies are summarized, not dumped: only the first meaningful detail rides into the notes,
 * capped so a bullet reads as one to two lines. The v1.29.0 notes rendered whole commit bodies —
 * walls of prose in both GitHub and the Desktop viewer. The full text stays where it belongs:
 * the commit itself (`git show <ref>`), which the commit link points at.
 */
const MAX_BODY_CHARS = 220;

const APP_NAME = 'YouTube VR';

const INTERNAL_SCOPES = new Set([
  'ci',
  'build',
  'deps',
  'deps-dev',
  'dependabot',
  'check-upstream',
  'release',
  'test',
  'docs',
  'chore',
  'style',
  'refactor',
]);

const SCOPE_LABELS = new Map([
  ['sponsorblock', 'SponsorBlock'],
  ['settings', 'Patch settings'],
  ['patch-settings', 'Patch settings'],
  ['quality', 'Video quality'],
  ['video-quality', 'Video quality'],
  ['quic', 'QUIC (HTTP/3)'],
  ['ads', 'Hide ads'],
  ['hide-ads', 'Hide ads'],
  ['app-name', 'App name'],
  ['clone', 'Install as clone'],
  ['version', 'Spoof app version'],
  ['user-agent', 'Spoof package name in User-Agent'],
  ['youtube-vr', APP_NAME],
  ['ytvr', APP_NAME],
]);

function scopeLabel(scope) {
  const key = (scope || '').trim().toLowerCase();
  if (!key) return APP_NAME;
  return (
    SCOPE_LABELS.get(key) ||
    key
      .replace(/[-_]+/g, ' ')
      .replace(/\b\w/g, (letter) => letter.toUpperCase())
  );
}

function formatBody(raw) {
  const blocks = raw
    .trim()
    .split(/\n\s*\n/)
    .map((block) => block.trim())
    .filter(Boolean);
  if (!blocks.length) return '';

  // A lead-in paragraph ("Review fixes ... five findings:") is not a summary: use the first
  // detail block after it. If the body is a list straight away, the list branch below picks
  // its first item.
  let block = blocks[0];
  if (block.endsWith(':') && blocks.length > 1) block = blocks[1];

  const lines = block
    .split(/\r?\n/)
    .map((line) => line.trim())
    .filter(Boolean);
  const bulletIndex = lines.findIndex((line) => /^([-*]|\d+\.)\s+/.test(line));
  let text;
  if (bulletIndex >= 0) {
    // Keep a wrapped bullet's continuation lines: taking only its first line cut every summary
    // off mid-sentence (2026-12-14 review-round bodies).
    const parts = [lines[bulletIndex].replace(/^([-*]|\d+\.)\s+/, '')];
    for (let i = bulletIndex + 1; i < lines.length; i++) {
      if (/^([-*]|\d+\.)\s+/.test(lines[i])) break;
      parts.push(lines[i]);
    }
    text = parts.join(' ');
  } else {
    text = lines.join(' ');
  }
  text = text.replace(/\s+/g, ' ').trim();
  // Review-round bodies often prefix their first finding with a severity marker.
  text = text.replace(/^(?:\*\*)?(?:HIGH|MEDIUM|LOW)(?::\*\*|\*\*:|:)?\s*/i, '');
  if (!text) return '';
  if (/^[a-z]/.test(text)) text = text[0].toUpperCase() + text.slice(1);

  let clipped = text;
  if (clipped.length > MAX_BODY_CHARS) {
    clipped = clipped.slice(0, MAX_BODY_CHARS);
    // Prefer a complete sentence over a mid-sentence cut when one ends in the budget.
    const sentenceEnd = Math.max(
      clipped.lastIndexOf('. '),
      clipped.lastIndexOf('! '),
      clipped.lastIndexOf('? ')
    );
    if (sentenceEnd >= MAX_BODY_CHARS / 2) {
      return clipped.slice(0, sentenceEnd + 1);
    }
    // Never split a surrogate pair (an emoji at the cut would render as U+FFFD).
    const tail = clipped.charCodeAt(clipped.length - 1);
    if (tail >= 0xd800 && tail <= 0xdbff) clipped = clipped.slice(0, -1);
    clipped = clipped.replace(/\s+\S*$/, '') + ' …';
  }
  return clipped;
}

export default async () => {
  const opts = await conventionalcommits({
    types: [
      { type: 'feat', section: '✨ New Features' },
      { type: 'bump', section: '🚀 Updated App Support' },
      { type: 'fix', section: '🐛 Bug Fixes' },
      { type: 'perf', section: '🔧 Improvements' },
      { type: 'build', effect: 'hidden' },
      { type: 'chore', effect: 'hidden' },
      { type: 'docs', effect: 'hidden' },
      { type: 'ci', effect: 'hidden' },
      { type: 'test', effect: 'hidden' },
      { type: 'refactor', effect: 'hidden' },
      { type: 'style', effect: 'hidden' },
    ],
  });

  // The preset module exposes its writer under `writer` (release-notes-generator maps
  // `loadedConfig.writer` into its writerOpts); wrap its transform so type filtering,
  // reference formatting and hidden-type handling stay the preset's own.
  const presetTransform = opts.writer.transform;
  opts.writer.transform = (commit, context) => {
    const out = presetTransform(commit, context);
    // The writer awaits a thenable transform. Mutating a Promise would drop the body
    // with no error — the failure this repo has already had from a writer/preset mismatch.
    if (!out || typeof out.then === 'function') return out;

    const scope = (commit.scope || '').trim().toLowerCase();
    if (scope && INTERNAL_SCOPES.has(scope)) return undefined;
    out.scope = scopeLabel(commit.scope);

    const body = formatBody(commit.body || '');
    if (body) {
      out.subject = `${out.subject || commit.header || ''}\n- ${body}`;
    }
    return out;
  };

  return opts;
};
