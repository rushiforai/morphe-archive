#!/usr/bin/env node
// Every released change has to name its app in its scope: feat(Instagram - Mascot): ...,
// fix(Instagram): ..., feat(YouTube Music): ...
//
// Morphe Manager only marks an app for update when a CHANGELOG.md entry is scoped to that app (or
// names it). A scope that is just a patch name ("Mascot") or no scope at all ships a release
// nobody using the app is told about.
//
//   node app-scope.mjs message <file>     the commit-msg hook: the message, against the staged files
//   node app-scope.mjs range <a>..<b>     every commit in a range, against the files it changed
//   node app-scope.mjs title <text>       a pull request title
//
// The release notes (release-notes.mjs) label whatever still slips through by the files a commit
// changed, so this is the early warning, and that is the safety net.

import { execFileSync } from 'node:child_process';
import { readFileSync } from 'node:fs';

/**
 * Folder name (under extensions/ and patches/.../patches/) to the app's name in Morphe Manager.
 * Kept in apps.json, which the Instagram in-app changelog (buildSrc) reads too, to leave the
 * other apps' lines out. No Spotify patches any more, but commits that touched its folders are
 * still in the history.
 */
export const APPS = JSON.parse(readFileSync(new URL('./apps.json', import.meta.url), 'utf8'));

/**
 * Folders shared by more than one app (extensions/shared is compiled into every extension), to the
 * apps a change there reaches.
 */
export const SHARED = { shared: ['Instagram', 'YouTube Music', 'Reddit', 'X', 'YouTube', 'Pinterest'] };

/** Types that make a release and so land in the changelog. */
const RELEASED = new Set(['feat', 'fix', 'perf', 'bump']);

/**
 * Commits up to here (the day the rule came in) are left alone: they are history, and the release
 * notes label them by their files.
 */
const CHECKED_AFTER = '6b0b877326ca7561ea69f2cc9fb261e5f509a3a6';

const SUBJECT = /^(\w+)(?:\(([^)]+)\))?(!)?: (.+)$/;
const APP_PATH = /^(?:extensions|patches\/src\/main\/kotlin\/app\/southstar21\/patches)\/([^/]+)\//;

function git(...args) {
    return execFileSync('git', args, { encoding: 'utf8', stdio: ['ignore', 'pipe', 'pipe'] });
}

/** The app a scope names ("Instagram" or "Instagram - Mascot"), or null. */
export function appOfScope(scope) {
    if (!scope) return null;
    for (const app of Object.values(APPS)) {
        if (scope === app || (scope.startsWith(app + ' - ') && scope.length > app.length + 3)) return app;
    }
    return null;
}

/** The apps these paths belong to. An app folder missing from APPS is an error. */
export function appsOfPaths(paths) {
    const apps = new Set();
    for (const path of paths) {
        const m = APP_PATH.exec(path);
        if (!m) continue;
        if (SHARED[m[1]]) {
            for (const shared of SHARED[m[1]]) apps.add(shared);
            continue;
        }
        const app = APPS[m[1]];
        if (!app) throw new Error(`No app name for the folder "${m[1]}" (${path}): add it to .github/scripts/apps.json`);
        apps.add(app);
    }
    return apps;
}

/** The apps a commit changed. */
export function appsOfCommit(hash) {
    return appsOfPaths(git('diff-tree', '--no-commit-id', '--name-only', '-r', '--root', hash).split('\n').filter(Boolean));
}

function skipped(subject) {
    return /^(Merge|Revert|fixup!|squash!|amend!) /.test(subject);
}

/**
 * What's wrong with a subject, given the apps its change touches (null when unknown), or null
 * when nothing is.
 */
export function problem(subject, touched) {
    if (skipped(subject)) return null;
    const m = SUBJECT.exec(subject);
    if (!m || !RELEASED.has(m[1])) return null;
    const [, type, scope] = m;
    const names = Object.values(APPS).join(', ');
    const example = touched && touched.size ? [...touched][0] : 'Instagram';
    const app = appOfScope(scope);
    if (!app) {
        return `"${type}" is released, so its scope has to start with the app: ${type}(${example}): ... or ` +
            `${type}(${example} - ${scope || 'Patch name'}): ... (apps: ${names}). ` +
            `Morphe Manager only tells people about an update when the changelog names their app.`;
    }
    if (touched && touched.size && !touched.has(app)) {
        return `The scope names ${app}, but the change is to ${[...touched].join(' and ')}.`;
    }
    return null;
}

function report(where, subject, message) {
    console.error(`${where}\n  ${subject}\n  ${message}\n`);
}

function main(argv) {
    const [command, arg] = argv;
    let failed = 0;
    if (command === 'message') {
        const subject = readFileSync(arg, 'utf8').split('\n')[0].trim();
        const staged = appsOfPaths(git('diff', '--cached', '--name-only').split('\n').filter(Boolean));
        const p = problem(subject, staged);
        if (p) {
            report('Commit message:', subject, p);
            failed++;
        }
    } else if (command === 'range') {
        let exclude = [];
        try {
            git('cat-file', '-e', CHECKED_AFTER + '^{commit}');
            exclude = ['^' + CHECKED_AFTER];
        } catch {
            // A shallow clone without it: check the whole range.
        }
        const hashes = git('rev-list', '--no-merges', arg, ...exclude).split('\n').filter(Boolean);
        for (const hash of hashes) {
            const subject = git('log', '-1', '--format=%s', hash).trim();
            const p = problem(subject, appsOfCommit(hash));
            if (p) {
                report(`Commit ${hash.slice(0, 7)}:`, subject, p);
                failed++;
            }
        }
        if (!failed) console.log(`${hashes.length} commit(s) checked, every released one names its app.`);
    } else if (command === 'title') {
        const p = problem((arg || '').trim(), null);
        if (p) {
            report('Pull request title:', arg, p);
            failed++;
        }
    } else {
        console.error('Usage: app-scope.mjs message <file> | range <a>..<b> | title <text>');
        process.exit(2);
    }
    process.exit(failed ? 1 : 0);
}

if (import.meta.url === `file://${process.argv[1]}`) main(process.argv.slice(2));
