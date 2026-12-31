#!/usr/bin/env node
import { execFile, execFileSync } from 'node:child_process';
import { existsSync, mkdirSync, readFileSync, readdirSync, renameSync, writeFileSync } from 'node:fs';
import { dirname, join } from 'node:path';
import { fileURLToPath } from 'node:url';
import { promisify } from 'node:util';

const execFileAsync = promisify(execFile);
const root = fileURLToPath(new URL('../', import.meta.url));
const statePath = join(root, 'local', 'apk-updates', 'watch.json');
const apps = [
    { name: 'Google', slug: 'google-app', packageName: 'com.google.android.googlequicksearchbox',
        versionPattern: /^\d+\.\d+\.\d+\.[a-z0-9]+\.arm64$/ },
    { name: 'Gemini', slug: 'google-gemini', packageName: 'com.google.android.apps.bard',
        versionPattern: /^\d+\.\d+\.\d+(?:\.\d+\.\d+-release)?$/ }
];

function compare(a, b) {
    // Gemini switched to a five-part release name. Its third component reset from 1029085851 to 411.
    if (!a.versionName.endsWith('.arm64') && !b.versionName.endsWith('.arm64')) {
        return a.versionCode - b.versionCode;
    }
    return compareRelease(a.versionName, b.versionName) || a.versionCode - b.versionCode;
}

function compareRelease(a, b) {
    const left = a.split('.').slice(0, 3).map(Number);
    const right = b.split('.').slice(0, 3).map(Number);
    return left[0] - right[0] || left[1] - right[1] || left[2] - right[2];
}

function identity(item) {
    return `${item.versionName}:${item.versionCode}:${item.format}`;
}

function supportedVersions(app) {
    const dir = join(root, 'docs', 'versions', app.packageName);
    return readdirSync(dir)
        .filter(file => file.endsWith('.json'))
        .map(file => JSON.parse(readFileSync(join(dir, file), 'utf8')))
        .filter(profile => profile.packageName === app.packageName && app.versionPattern.test(profile.versionName))
        .map(profile => ({ versionName: profile.versionName, versionCode: Number(profile.versionCode) }))
        .sort((a, b) => compare(b, a));
}

function parseVersions(html, app, origin) {
    const items = [];
    const cards = html.matchAll(/<li\b([^>]*\bdata-dt-version-code="[^"]+"[^>]*)>([\s\S]*?)<\/li>/g);
    for (const [, attributes, body] of cards) {
        const packageName = /\bdata-dt-package-name="([^"]+)"/.exec(attributes)?.[1];
        const versionName = /\bdata-dt-version="([^"]+)"/.exec(attributes)?.[1];
        const rawCode = /\bdata-dt-version-code="(\d+)"/.exec(attributes)?.[1];
        if (packageName !== app.packageName || !versionName || !rawCode) continue;
        if (!app.versionPattern.test(versionName) || /\b(?:beta|alpha|preview)\b/i.test(attributes)) continue;
        const versionCode = Number(rawCode);
        if (!Number.isSafeInteger(versionCode) || versionCode < 1) continue;
        const format = /\bdata-tag="(APK|XAPK)"/.exec(body)?.[1] ?? null;
        const minimumAndroid = />Android ([\d.]+)\+<\/span>/.exec(body)?.[1] ?? null;
        const url = new URL(`/${app.slug}/${app.packageName}/download/${versionName}`, origin).href;
        items.push({ versionName, versionCode, format, minimumAndroid, url });
    }
    if (!items.length) throw new Error('対象バージョンの一覧を読み取れません');
    return [...new Map(items.map(item => [identity(item), item])).values()].sort((a, b) => compare(b, a));
}

function readState() {
    try {
        const state = JSON.parse(readFileSync(statePath, 'utf8'));
        if (state.schema !== 1 || typeof state.apps !== 'object' || state.apps === null) {
            throw new Error('更新記録の形式を確認してください');
        }
        return state;
    } catch (error) {
        if (error.code === 'ENOENT') return { schema: 1, apps: {} };
        throw error;
    }
}

function checkDevice(serial) {
    if (!serial || serial.startsWith('-')) throw new Error('Specify an ADB serial after --device');
    for (const app of apps) {
        // Only read the current package entry. A disabled factory copy can follow it.
        const dump = execFileSync(process.env.ADB || 'adb',
            ['-s', serial, 'shell', 'dumpsys', 'package', app.packageName],
            { encoding: 'utf8', timeout: 15000, maxBuffer: 16 * 1024 * 1024 });
        const versionName = /^\s*versionName=(\S+)/m.exec(dump)?.[1];
        const versionCode = Number(/^\s*versionCode=(\d+)/m.exec(dump)?.[1]);
        if (!versionName || !Number.isSafeInteger(versionCode)) throw new Error(app.name + ' の版を取得できません');
        const item = { versionName, versionCode };
        const supported = supportedVersions(app);
        const known = supported.some(profile => profile.versionName === versionName && profile.versionCode === versionCode);
        const status = known ? 'SUPPORTED' : isCandidate(item, supported) ? 'NEW' : 'UNSUPPORTED';
        console.log(status, JSON.stringify({ app: app.name, ...item }));
    }
}

function isCandidate(item, supported) {
    // A stable sibling may arrive after a newer beta in the same channel.
    const variant = item.versionName.match(/\.(\w+)\.arm64$/)?.[1];
    if (variant === 'sa' || variant === 've') {
        const sibling = item.versionName.replace('.' + variant + '.arm64', variant === 'sa' ? '.ve.arm64' : '.sa.arm64');
        const oldest = supported.findLast(profile => profile.versionName.endsWith('.' + variant + '.arm64'));
        if (oldest && compare(item, oldest) >= 0 && supported.some(profile => profile.versionName === sibling)) {
            const existing = supported.find(profile => profile.versionName === item.versionName);
            return !existing || item.versionCode > existing.versionCode;
        }
    }
    const latest = variant && supported.find(x => x.versionName.endsWith('.' + variant + '.arm64'));
    return compare(item, latest || supported[0]) >= 0;
}

// APKPure may only list one arm64 variant. Never derive a sibling's build code.
export function missingVariants(items, supported, available) {
    const known = new Set([...supported, ...items, ...available].map(item => item.versionName));
    const reviews = new Map();
    for (const item of items) {
        const match = /^(\d+\.\d+\.\d+)\.(sa|ve)\.arm64$/.exec(item.versionName);
        if (!match) continue;
        const [, release, variant] = match;
        const other = variant === 'sa' ? 've' : 'sa';
        const versionName = release + '.' + other + '.arm64';
        if (known.has(versionName)) continue;
        // Do not prompt for a release below the oldest supported version of that variant.
        const oldest = supported.findLast(profile => profile.versionName.endsWith('.' + other + '.arm64'));
        if (oldest && compareRelease(versionName, oldest.versionName) < 0) continue;
        reviews.set(versionName, {
            versionName,
            url: 'https://www.apkmirror.com/apk/google-inc/google-search/google-app-' +
                release.replaceAll('.', '-') + '-release/'
        });
    }
    return [...reviews.values()];
}

const mirror = 'https://www.apkmirror.com';
const folders = { Google: 'google-search', Gemini: 'google-gemini' };

export function releasePages(html, name) {
    const folder = '/apk/google-inc/' + folders[name] + '/';
    const pages = new Set();
    for (const [, path] of html.matchAll(/<a\b[^>]*\bhref="([^"]+)"/gi)) {
        if (!path.startsWith(folder)) continue;
        const slug = path.slice(folder.length);
        if (/^(?:google-app|google-gemini)-\d+(?:-\d+)+(?:-release)?-release\/$/.test(slug) &&
            slug.startsWith(name === 'Google' ? 'google-app-' : 'google-gemini-')) {
            pages.add(mirror + path);
        }
    }
    if (!pages.size) throw new Error('APKMirror のリリース一覧を読み取れません');
    return [...pages];
}

export function mirrorVariants(html, name, page) {
    const app = apps.find(item => item.name === name);
    const rows = html.split(/<div\b[^>]*class="table-row\b[^"]*"[^>]*>/i).slice(1);
    let parsed = 0;
    const result = [];
    for (const row of rows) {
        const link = /<a\b[^>]*href="([a-z0-9_./-]+-android-apk-download\/)"[^>]*>([\s\S]*?)<\/a>/i.exec(row);
        if (!link || !link[1].startsWith(new URL(page).pathname)) continue;
        const versionName = link[2].replace(/<[^>]+>/g, '').trim();
        const versionCode = Number(/<span class="colorLightBlack">\s*(\d+)\s*<\/span>/.exec(row)?.[1]);
        const badge = /class="apkm-badge[^"]*"[^>]*>\s*(APK|BUNDLE)\b/.exec(row)?.[1];
        if (!Number.isSafeInteger(versionCode) || versionCode <= 0 || !badge) continue;
        parsed++;
        if (!app.versionPattern.test(versionName) || !/<div\b[^>]*class="table-cell\b[^"]*"[^>]*>\s*(?:arm64-v8a|universal)\b/i.test(row)) continue;
        if (name === 'Google' && !/\.(ve|sa)\.arm64$/.test(versionName)) continue;
        result.push({
            versionName, versionCode, format: badge === 'BUNDLE' ? 'XAPK' : 'APK',
            minimumAndroid: /Android\s+([\d.]+L?)\+/.exec(row.replace(/<[^>]*>/g, ''))?.[1] ?? null,
            url: mirror + link[1], source: 'APKMirror'
        });
    }
    // An x86-only release is valid and must not be announced as arm64.
    if (!parsed) throw new Error('APKMirror のバリアントを読み取れません ' + page);
    return result;
}

async function mirrorHtml(url) {
    if (process.platform === 'darwin') {
        const compiled = join(root, 'scripts', 'apkmirror-reader');
        const [cmd, args] = existsSync(compiled)
            ? [compiled, [url]]
            : ['/usr/bin/swift', [compiled + '.swift', url]];
        const { stdout } = await execFileAsync(cmd, args, { timeout: 40000, maxBuffer: 5 * 1024 * 1024 });
        return stdout;
    }
    const response = await fetch(url, { signal: AbortSignal.timeout(16000), redirect: 'error' });
    if (!response.ok) throw new Error('HTTP ' + response.status);
    return response.text();
}

async function inspectMirror(app, errors) {
    const index = await mirrorHtml(mirror + '/apk/google-inc/' + folders[app.name] + '/');
    const pages = releasePages(index, app.name);
    // Recheck recent tables for late variants. Read both apps even if one host fails.
    const results = [];
    for (const page of pages.slice(0, app.name === 'Google' ? 4 : 2)) {
        try {
            results.push(...mirrorVariants(await mirrorHtml(page), app.name, page));
        } catch (error) {
            errors.push('APKMirror ' + page + ' ' + error.message);
        }
    }
    return results;
}

export function mergeListings(items) {
    const variants = new Map();
    for (const item of items) {
        const id = item.versionName + ':' + item.versionCode;
        const previous = variants.get(id);
        if (!previous || (previous.format !== 'APK' && item.format === 'APK')) variants.set(id, item);
    }
    return [...variants.values()].sort((a, b) => compare(b, a));
}

async function inspectPure(app) {
    const origin = 'https://apkpure.net';
    const url = `${origin}/${app.slug}/${app.packageName}/versions`;
    const response = await fetch(url, { signal: AbortSignal.timeout(15000) });
    if (!response.ok) throw new Error('HTTP ' + response.status);
    if (new URL(response.url).origin !== origin) throw new Error('一覧の取得先が変更されました');
    return parseVersions(await response.text(), app, origin).map(item => ({ ...item, source: 'APKPure' }));
}

async function inspect(app, previous, review) {
    const supported = supportedVersions(app);
    if (!supported.length) throw new Error('対応バージョンの記録がありません');
    const errors = [];
    const sources = {};
    const listings = await Promise.allSettled([inspectMirror(app, errors), inspectPure(app)]);
    const items = [];
    listings.forEach((result, index) => {
        const name = ['APKMirror', 'APKPure'][index];
        if (result.status === 'rejected') errors.push(name + ' ' + result.reason.message);
        else {
            const list = mergeListings(result.value);
            sources[name] = list[0] ?? null;
            items.push(...list);
        }
    });
    const available = mergeListings(items);
    if (!available.length) throw new Error(errors.join(' / ') || '配布一覧が空です');

    const seen = new Set(previous?.seen ?? []);
    const changes = available.filter(item =>
        isCandidate(item, supported) &&
        !supported.some(profile => profile.versionName === item.versionName && profile.versionCode === item.versionCode) &&
        (review || !seen.has(identity(item)))
    );
    return {
        changes, errors,
        reviews: app.name === 'Google' ? missingVariants(
            review ? [...changes, ...supported] : changes, supported, available
        ) : [],
        state: {
            sources, errors,
            latestListed: available[0],
            latestSupported: supported[0],
            seen: [...new Set([...seen, ...changes.map(identity)])]
        }
    };
}

function notify(message) {
    if (process.platform !== 'darwin') throw new Error('--notify は macOS 用です');
    execFileSync('/usr/bin/osascript', [
        '-e', 'on run argv',
        '-e', 'display notification (item 1 of argv) with title "Google・Gemini APK 更新"',
        '-e', 'end run', message
    ]);
}

async function main() {
    if (process.argv[2] === '--device' && process.argv.length === 4) return checkDevice(process.argv[3]);
    const review = process.argv.length === 3 && process.argv[2] === '--review';
    if (!review && process.argv.slice(2).some(arg => arg !== '--notify')) throw new Error('Usage: watch-apk-updates.mjs [--notify | --review | --device SERIAL]');
    const state = readState();
    const results = await Promise.allSettled(apps.map(app => inspect(app, state.apps[app.packageName], review)));
    const changes = [];
    const failures = [];
    const reviews = [];
    results.forEach((result, index) => {
        const app = apps[index];
        if (result.status === 'rejected') {
            failures.push(`${app.name} ${result.reason.message}`);
            return;
        }
        failures.push(...result.value.errors.map(error => app.name + " " + error));
        reviews.push(...result.value.reviews);
        state.apps[app.packageName] = result.value.state;
        for (const item of result.value.changes) changes.push({ app: app.name, packageName: app.packageName, ...item });
    });
    if (changes.length && process.argv.includes('--notify')) {
        const lines = changes.map(item => `${item.app} ${item.versionName}`);
        notify(lines.concat(reviews.map(item => '要確認 ' + item.versionName)).join('\n'));
    }
    if (!review && Object.keys(state.apps).length) {
        mkdirSync(dirname(statePath), { recursive: true });
        const staging = `${statePath}.${process.pid}.tmp`;
        writeFileSync(staging, JSON.stringify({
            ...state, checkedAt: new Date().toISOString(),
            lastChanges: changes.length ? changes : state.lastChanges ?? []
        }, null, 2) + '\n');
        renameSync(staging, statePath);
    }
    for (const item of changes) console.log(`NEW ${JSON.stringify(item)}`);
    for (const item of reviews) console.log(`REVIEW ${JSON.stringify(item)}`);
    for (const failure of failures) console.error(`ERROR ${failure}`);
    if (!changes.length && !reviews.length && !failures.length) console.log('NO_CHANGE');
    if (failures.length) process.exitCode = 1;
}

if (process.argv[1] && fileURLToPath(import.meta.url) === process.argv[1]) main().catch(error => {
    console.error(`ERROR ${error.message}`);
    process.exitCode = 1;
});
