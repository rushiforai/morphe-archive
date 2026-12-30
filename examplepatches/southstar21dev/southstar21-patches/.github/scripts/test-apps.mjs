#!/usr/bin/env node
// Which apps verify.yml patches, as a JSON list of folder names for its job matrix.
//
//   node test-apps.mjs all              every app in test-apps.json
//   node test-apps.mjs changed <base>   the apps that what changed since <base> can reach
//
// test-apps.json has, for each app folder (under patches/.../patches/), the package, the name to
// show and the runs to patch it in. A run names the Morphe Patches applied along with ours: "" is
// ours alone, a comma separated list of patch names applies only those (YouTube and YouTube Music
// need MicroG support), and "default" applies Morphe Patches' default set, as most people patch it,
// so clashes with their hooks show up too.

import { execFileSync } from 'node:child_process';
import { readFileSync } from 'node:fs';

export const TEST_APPS = JSON.parse(readFileSync(new URL('./test-apps.json', import.meta.url), 'utf8'));

/** The folder of the one app a path belongs to. */
const APP_PATH = /^(?:extensions\/|patches\/src\/main\/kotlin\/app\/southstar21\/patches\/|\.github\/hooks\/)([a-z]+)[/-]/;

/** What can't change whether a patch applies: texts, docs, the release and the other workflows. */
const UNRELATED = [
    /^[^/]+\.md$/, /^(docs|i18n|LICENSES|\.githooks)\//, /^(LICENSE|NOTICE|\.editorconfig|\.gitignore|\.gitattributes|\.releaserc)$/,
    /^(package|package-lock|patches-bundle|patches-list)\.json$/, /^extensions\/[a-z]+\/src\/test\//,
    /^\.github\/(ISSUE_TEMPLATE|readme)\//, /^\.github\/dependabot\.yml$/,
    /^\.github\/workflows\/(?!verify\.yml$)/,
    /^\.github\/scripts\/(?!test-apps\.(json|mjs)$|patch_app\.sh$|check_hooks\.sh$)/,
];

/** The apps to patch for a change to these paths. A path no rule knows reaches every app. */
export function appsToPatch(paths) {
    const all = Object.keys(TEST_APPS);
    const apps = new Set();
    for (const path of paths) {
        if (UNRELATED.some((rule) => rule.test(path))) continue;
        const app = APP_PATH.exec(path)?.[1];
        if (!all.includes(app)) return all;
        apps.add(app);
    }
    return all.filter((app) => apps.has(app));
}

if (import.meta.url === `file://${process.argv[1]}`) {
    const [command, base] = process.argv.slice(2);
    if (command === 'all') {
        console.log(JSON.stringify(Object.keys(TEST_APPS)));
    } else if (command === 'changed' && base) {
        // Without renames, a file moved from one app to another counts for both.
        const paths = execFileSync('git', ['diff', '--name-only', '--no-renames', `${base}...HEAD`], { encoding: 'utf8' });
        console.log(JSON.stringify(appsToPatch(paths.split('\n').filter(Boolean))));
    } else {
        console.error('Usage: test-apps.mjs all | changed <base>');
        process.exit(2);
    }
}
