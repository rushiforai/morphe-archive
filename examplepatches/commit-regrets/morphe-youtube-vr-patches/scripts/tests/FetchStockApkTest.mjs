// scripts/tests/FetchStockApkTest.mjs
// Headless check of the APK fetcher's pure halves: the filename the sweep in check-apk.ps1
// must classify, the download URL's shape (it carries the user's session, so it is built,
// never printed), and the payload sniff that keeps a refusal from ever being renamed over a
// real APK. No network.
// Run: node scripts/tests/FetchStockApkTest.mjs

import {
  buildApkFilename,
  classifyApkPayload,
  downloadUrl,
  shouldSkip,
  versionFromCode,
} from '../fetch-stock-apk.mjs';

let failures = 0;

function check(what, ok) {
  if (!ok) {
    failures++;
  }
  console.log((ok ? '  ok   ' : '  FAIL ') + what);
}

function equal(what, got, want) {
  check(`${what}: want ${JSON.stringify(want)} (got ${JSON.stringify(got)})`, got === want);
}

// --- the filename the gate sweeps -------------------------------------------------------------
// The real names on disk came from DownQuest; the fetcher must reproduce them exactly, or
// check-apk.ps1's `^oculus_(\d{8})_` derivation reads a different version than the file holds.
equal(
  '1.93.10 filename matches the file DownQuest wrote',
  buildApkFilename(19310000, '1.93.10'),
  'oculus_19310000_alldpi_minSdk26_arm64-v8a_heuristicReleaseKey_1.93.10.apk'
);
check(
  'filename matches the sweep regex the gate classifies by',
  /^oculus_(\d{8})_/.test(buildApkFilename(18909000, '1.89.09'))
);
check(
  'filename matches none of the sweep exclusions (patched|final|test|before|phantom)',
  !/patched|final|test|before|phantom/i.test(buildApkFilename(19400000, '1.94.0'))
);
check(
  'a short version code is padded to the 8 digits the derivation needs',
  buildApkFilename(123, '1.00.23').startsWith('oculus_00000123_')
);

// --- the gate's own version derivation, mirrored ----------------------------------------------
// check-apk.ps1 derives 1.93.10 from 19310000 (digit 0, then 2 digits, then 2). If the mirror
// here drifted from that PowerShell, the mismatch note in the fetcher would lie.
equal('versionFromCode mirrors check-apk.ps1 (1.93.10)', versionFromCode(19310000), '1.93.10');
equal('versionFromCode keeps the leading 1.89.09 zero', versionFromCode(18909000), '1.89.09');
equal('versionFromCode pads short codes', versionFromCode(123), '0.00.00');

// --- the download URL -------------------------------------------------------------------------
// It carries the session token in the query string (the endpoint's documented shape), so the
// contract under test is: right host, right parameters, token never anywhere else.
const url = downloadUrl('9246433715399698', 'FRLstatedToken');
check('download URL is the CDN binary endpoint', url.startsWith('https://securecdn.oculus.com/binaries/download/?'));
check('download URL carries the binary id', url.includes('id=9246433715399698'));
check('download URL carries the token once', url.split('access_token=').length === 2 && url.endsWith('access_token=FRLstatedToken'));

// --- the payload sniff ------------------------------------------------------------------------
// The CDN answers a stale token with HTTP 200 and an HTML sign-in page or a JSON error; the
// sniff decides before any rename, so each refusal shape must be classified.
equal('zip magic classifies as an APK', classifyApkPayload(Buffer.from('PK\x03\x04rest-of-archive')), 'apk');
equal('JSON refusal classifies as json', classifyApkPayload(Buffer.from('{"error":"token invalid"}')), 'json');
equal('HTML sign-in page classifies as html', classifyApkPayload(Buffer.from('<!DOCTYPE html><html>')), 'html');
equal('leading-whitespace HTML also classifies as html', classifyApkPayload(Buffer.from('  <html><body>')), 'html');
equal('unrecognised bytes stay unknown', classifyApkPayload(Buffer.from('garbage')), 'unknown');
equal('fewer than 4 bytes cannot be a zip', classifyApkPayload(Buffer.from('PK\x03')), 'unknown');

// --- the skip decision ------------------------------------------------------------------------
equal('an existing file is skipped without --force', shouldSkip(true, false), true);
equal('a missing file is fetched', shouldSkip(false, false), false);
equal('--force re-fetches an existing file', shouldSkip(true, true), false);

console.log(
  failures === 0
    ? 'FetchStockApkTest: OK (every expectation held)'
    : `FetchStockApkTest: ${failures} FAILURE(S)`
);
process.exit(failures === 0 ? 0 : 1);
