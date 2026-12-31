import assert from 'node:assert/strict';
import { mergeListings, mirrorVariants, missingVariants, releasePages } from './watch-apk-updates.mjs';

const host = 'https://www.apkmirror.com';
const google = '/apk/google-inc/google-search/google-app-17-88-13-release/';
const gemini = '/apk/google-inc/google-gemini/google-gemini-1-0-411-1041356000-0-release-release/';
const index = [google, google, gemini, 'https://unrelated.example' + google, google + 'more/']
    .map(path => '<a href="' + path + '">release</a>').join('');
assert.deepEqual(releasePages(index, 'Google'), [host + google]);
assert.deepEqual(releasePages(index, 'Gemini'), [host + gemini]);
assert.throws(() => releasePages('Unavailable', 'Google'));
assert.throws(() => mirrorVariants('Unavailable', 'Google', host + google));

function row(path, name, code, abi, format = 'APK') {
    return '<div class="table-row headerFont"><div class="table-cell">' +
        '<a href="' + path + 'item-android-apk-download/"><svg></svg> ' + name + '</a>' +
        '<span class="apkm-badge success">' + format + '</span>' +
        '<span class="colorLightBlack">' + code + '</span></div>' +
        '<div class="table-cell pad">' + abi + '</div>' +
        '<div class="table-cell pad"><a>Android</a> 11+</div></div>';
}

const ve = '17.88.13.ve.arm64';
const sa = '17.88.13.sa.arm64';
const rows = row(google, ve, 301859392, 'arm64-v8a', 'BUNDLE') +
    row(google, sa, 301859397, 'arm64-v8a') + row(google, ve, 301859392, 'arm64-v8a');
const variants = mirrorVariants(rows, 'Google', host + google);
assert.equal(variants.length, 3);
const merged = mergeListings([...variants, { ...variants[0], source: 'APKPure' }]);
assert.equal(merged.length, 2);
assert.ok(merged.every(x => x.format === 'APK' && x.minimumAndroid === '11'));
assert.equal(merged.find(x => x.versionName === ve).versionCode, 301859392);
assert.equal(merged.find(x => x.versionName === sa).versionCode, 301859397);
assert.deepEqual(missingVariants([variants[0]], [], merged), []);
assert.deepEqual(missingVariants([variants[0]], [], []).map(x => x.versionName), [sa]);
const intel = row(google, ve, 301859392, 'x86_64') + '<footer>arm64-v8a</footer>';
assert.deepEqual(mirrorVariants(intel, 'Google', host + google), []);
const universal = row(gemini, '1.0.411.1041356000.0-release', 444, 'universal', 'BUNDLE');
assert.equal(mirrorVariants(universal, 'Gemini', host + gemini)[0].versionCode, 444);
console.log('PASS APKMirror tables, variant review and duplicate listings');
