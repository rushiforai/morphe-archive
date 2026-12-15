// scripts/fetch-stock-apk.mjs
// Downloads the newest YouTube VR build from the Meta Quest Store CDN straight into apk/,
// named exactly as the sweep in scripts/check-apk.ps1 expects (the convention is DownQuest's,
// which is where every existing file's name came from). This replaces the browser round-trip:
// the store's channel answer and the binary download both go over plain HTTP, no page, no
// extension, no moving files out of a Downloads folder.
//
// Reading which build is newest needs no login (see scripts/lib/oculus-store.mjs). Downloading
// it does: the CDN checks your own Meta session, carried by the oc_ac_at cookie from
// developers.meta.com -- the same credential DownQuest logs in for. That cookie is pasted by
// hand into a plain text file (apk/.meta-token, gitignored with the rest of apk/) whenever it
// expires; this script never stores or transmits it anywhere except the CDN request.
//
// Run me any time. Against a current checkout the run is a no-op ("already have it"); the
// only builds this cannot fetch are *older* ones -- the LIVE channel answer is the newest
// uploaded binary, so anything older stays a DownQuest / headset-backup job
// (docs/GETTING-THE-APK.md).
//
// Exit codes: 0 downloaded / already have it / dry run, 1 no session token, 2 the store or
// CDN refused (stale token, network, unexpected payload), 3 bad usage.

import fs from 'node:fs';
import path from 'node:path';
import crypto from 'node:crypto';
import { Readable } from 'node:stream';
import { fileURLToPath } from 'node:url';
import { APP_ID, fetchLatestStoreBinary } from './lib/oculus-store.mjs';

const __filename = fileURLToPath(import.meta.url);
const __dirname = path.dirname(__filename);
const REPO_ROOT = path.resolve(__dirname, '..');
const APK_DIR = path.join(REPO_ROOT, 'apk');
const DEFAULT_TOKEN_FILE = path.join(APK_DIR, '.meta-token');

// The binary endpoint DownQuest and the downgrade tools drive. The token goes in the query
// string because that is the endpoint's documented shape -- which also means the URL must
// never be printed (see downloadUrl's tests).
const CDN_DOWNLOAD_URL = 'https://securecdn.oculus.com/binaries/download/';

/**
 * The filename convention both `check-apk.ps1` (regex `^oculus_(\d{8})_`) and DownQuest agree
 * on. The 8 digits drive the gate's version derivation, so `versionCode` must be a number;
 * the dotted version in the name is cosmetic.
 */
export function buildApkFilename(versionCode, version) {
  const code = String(versionCode).padStart(8, '0');
  return `oculus_${code}_alldpi_minSdk26_arm64-v8a_heuristicReleaseKey_${version}.apk`;
}

/** The dotted version `check-apk.ps1` re-derives from a filename's 8 digits (19310000 -> "1.93.10"). */
export function versionFromCode(versionCode) {
  const code = String(versionCode).padStart(8, '0');
  return `${code[0]}.${code.slice(1, 3)}.${code.slice(3, 5)}`;
}

/**
 * The download URL for one binary under one session token. Returned only -- never logged:
 * it carries the user's session in the query string.
 */
export function downloadUrl(binaryId, token) {
  return `${CDN_DOWNLOAD_URL}?id=${binaryId}&access_token=${token}`;
}

/**
 * What the first bytes of a CDN answer are. An APK is a zip, so its magic is exact; a refusal
 * arrives as JSON or as a sign-in HTML page. Anything else is reported as unknown rather than
 * guessed into the APK bucket.
 */
export function classifyApkPayload(head) {
  const isZip =
    head.length >= 4 &&
    head[0] === 0x50 && // P
    head[1] === 0x4b && // K
    head[2] === 0x03 &&
    head[3] === 0x04;
  if (isZip) {
    return 'apk';
  }
  const text = head.toString('utf8');
  if (text.trimStart().startsWith('{')) {
    return 'json';
  }
  if (/^\s*<(!doctype|html)/i.test(text)) {
    return 'html';
  }
  return 'unknown';
}

/** Skip a download the disk already holds, unless --force says otherwise. Pure in the exists flag. */
export function shouldSkip(exists, force) {
  return exists && !force;
}

function parseArgs(argv) {
  const args = { dryRun: false, force: false, tokenFile: DEFAULT_TOKEN_FILE };
  for (let i = 2; i < argv.length; i++) {
    const arg = argv[i];
    if (arg === '--dry-run') {
      args.dryRun = true;
    } else if (arg === '--force') {
      args.force = true;
    } else if (arg === '--token-file') {
      args.tokenFile = path.resolve(argv[++i]);
    } else {
      console.error(`Unknown argument: ${arg}`);
      console.error('Usage: node scripts/fetch-stock-apk.mjs [--dry-run] [--force] [--token-file <path>]');
      process.exit(3);
    }
  }
  return args;
}

function readToken(tokenFile) {
  try {
    return fs.readFileSync(tokenFile, 'utf8').trim();
  } catch {
    return '';
  }
}

function printTokenInstructions(tokenFile) {
  console.error(`
No Meta session token${tokenFile === DEFAULT_TOKEN_FILE ? '' : ` (${tokenFile})`}.

The download needs your own Meta session -- the oc_ac_at cookie, the same credential
DownQuest logs in for. To fill the token file:

  1. Open https://developers.meta.com in your normal browser; sign in if asked.
  2. Press F12 -> Application -> Cookies -> https://developers.meta.com
  3. Copy the value of the cookie named oc_ac_at (it starts with FRL or OCA).
  4. Paste it, as one line, into ${tokenFile}

Then run this script again.`);
}

/**
 * Stream the CDN answer into [partPath], hashing as it goes. The first 4 bytes are sniffed
 * before anything is renamed: a stale token gets an HTML sign-in page or a JSON error with
 * HTTP 200, and a refusal must never come to rest under the real APK's name.
 */
async function downloadApk(url, partPath) {
  const res = await fetch(url, { redirect: 'follow' });
  if (!res.ok || !res.body) {
    throw new Error(`the CDN returned HTTP ${res.status} ${res.statusText}`);
  }

  const source = Readable.fromWeb(res.body);
  const out = fs.createWriteStream(partPath);
  const hash = crypto.createHash('sha256');
  let size = 0;
  let kind = null;
  let head = Buffer.alloc(0);

  try {
    for await (const chunk of source) {
      const buf = Buffer.from(chunk);
      if (kind === null) {
        head = Buffer.concat([head, buf]).subarray(0, 256);
        if (head.length >= 4) {
          kind = classifyApkPayload(head);
          if (kind !== 'apk') {
            break;
          }
        }
      }
      size += buf.byteLength;
      hash.update(buf);
      if (!out.write(buf)) {
        await new Promise((resolve) => out.once('drain', resolve));
      }
    }
  } finally {
    source.destroy();
    await new Promise((resolve) => out.end(resolve));
  }

  if (kind !== 'apk') {
    fs.rmSync(partPath, { force: true });
    return { kind: kind ?? 'truncated', sample: head.toString('utf8').replace(/\s+/g, ' ').trim().slice(0, 120) };
  }
  return { kind: 'apk', size, sha256: hash.digest('hex') };
}

async function main() {
  const args = parseArgs(process.argv);

  console.log(`Querying Meta Quest Store for YouTube VR (App ID: ${APP_ID})...`);
  const binary = await fetchLatestStoreBinary();
  console.log(
    `LIVE channel newest uploaded binary: ${binary.version} (version code: ${binary.versionCode}, id: ${binary.binaryId}${binary.createdDate ? `, created: ${binary.createdDate}` : ''})`
  );

  if (!binary.versionCode) {
    throw new Error('the channel answer carried no version code, so the file cannot be named');
  }
  // The gate derives the version from the filename's digits, so the two spellings are worth
  // a line when they disagree -- the file is still named after the store's own version string.
  const codeVersion = versionFromCode(binary.versionCode);
  if (codeVersion !== binary.version) {
    console.log(
      `note: version code ${binary.versionCode} derives as ${codeVersion}, but the store reports ${binary.version}; the filename carries both, and check-apk.ps1 reads the digits`
    );
  }

  const filename = buildApkFilename(binary.versionCode, binary.version);
  const outPath = path.join(APK_DIR, filename);
  console.log(`Target: ${filename}`);

  if (shouldSkip(fs.existsSync(outPath), args.force)) {
    console.log(`Already have ${binary.version} at ${outPath} -- nothing to do (use --force to re-download).`);
    return;
  }
  if (args.dryRun) {
    console.log('Dry run: not downloading.');
    return;
  }

  const token = readToken(args.tokenFile);
  if (!token) {
    printTokenInstructions(args.tokenFile);
    process.exitCode = 1;
    return;
  }
  if (!/^(FRL|OCA|OC)/.test(token)) {
    console.log('note: the token does not start with FRL/OCA/OC -- if the download is refused, re-copy the oc_ac_at cookie');
  }

  fs.mkdirSync(APK_DIR, { recursive: true });
  const partPath = `${outPath}.part`;
  console.log(`Downloading binary ${binary.binaryId} ...`);
  let result;
  try {
    result = await downloadApk(downloadUrl(binary.binaryId, token), partPath);
  } catch (err) {
    // A mid-stream failure must not leave a .part behind: the gate's sweep would classify
    // `oculus_<code>_....apk.part` as a stock APK and try to patch it.
    fs.rmSync(partPath, { force: true });
    throw err;
  }
  if (result.kind !== 'apk') {
    printTokenInstructions(args.tokenFile);
    console.error(
      `The CDN did not answer with an APK (payload looked like ${result.kind}${result.sample ? `: "${result.sample}"` : ''}).\nThe session token is probably stale or not accepted for this app.`
    );
    process.exitCode = 2;
    return;
  }

  fs.renameSync(partPath, outPath);
  console.log(`Wrote ${outPath}`);
  console.log(`  ${result.size} bytes (${(result.size / 1048576).toFixed(1)} MB)`);
  console.log(`  sha256 ${result.sha256}`);
  console.log('\nNext: docs/VERSIONING.md -- register the version in Constants.kt (isExperimental first),');
  console.log('run scripts/patch-probe.ps1, re-anchor what failed, commit the roles file.');
}

// Importable for the pure halves' tests, still runs as the entry point.
if (process.argv[1] && path.resolve(process.argv[1]) === __filename) {
  main().catch((err) => {
    console.error('Error fetching the stock APK:', err instanceof Error ? err.message : err);
    process.exit(2);
  });
}
