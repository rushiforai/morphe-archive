// node --test .github/scripts/*.test.mjs
import assert from 'node:assert/strict';
import { readdirSync } from 'node:fs';
import { test } from 'node:test';

import { APPS, SHARED, appOfScope, appsOfPaths, problem } from './app-scope.mjs';

const PATCHES = 'patches/src/main/kotlin/app/southstar21/patches';

test('a scope names its app alone or before " - "', () => {
    assert.equal(appOfScope('Instagram'), 'Instagram');
    assert.equal(appOfScope('Instagram - Mascot'), 'Instagram');
    assert.equal(appOfScope('YouTube Music'), 'YouTube Music');
    assert.equal(appOfScope('YouTube Music - Liquid Glass'), 'YouTube Music');
    for (const scope of ['Mascot', 'Instagram - ', 'Instagram-Mascot', 'Instagrams', 'YouTube Musicals', 'instagram', '', undefined]) {
        assert.equal(appOfScope(scope), null, String(scope));
    }
});

test('paths map to the apps whose folders they are in', () => {
    assert.deepEqual([...appsOfPaths([
        'extensions/instagram/src/main/java/A.java',
        `${PATCHES}/youtubemusic/layout/B.kt`,
        `${PATCHES}/instagram/C.kt`,
        'README.md',
        'extensions/instagram/build.gradle.kts',
    ])].sort(), ['Instagram', 'YouTube Music']);
    assert.equal(appsOfPaths(['CHANGELOG.md', '.github/scripts/app-scope.mjs']).size, 0);
    assert.throws(() => appsOfPaths(['extensions/newapp/A.java']), /apps\.json/);
});

test('the shared extension code reaches every app that compiles it', () => {
    assert.deepEqual([...appsOfPaths(['extensions/shared/src/main/java/A.java'])].sort(),
        ['Instagram', 'Pinterest', 'Reddit', 'X', 'YouTube', 'YouTube Music']);
    assert.equal(problem('fix(Instagram): x', appsOfPaths(['extensions/shared/src/main/java/A.java'])), null);
});

// A folder missing from apps.json fails every commit that touches it, and its lines would show up
// in Instagram's in-app changelog.
test('every app folder is in apps.json', () => {
    for (const dir of ['extensions', PATCHES]) {
        for (const entry of readdirSync(new URL(`../../${dir}/`, import.meta.url), { withFileTypes: true })) {
            if (entry.isDirectory()) assert.ok(entry.name in APPS || entry.name in SHARED, `${dir}/${entry.name} has no app in apps.json`);
        }
    }
});

test('released commits have to name their app', () => {
    const instagram = new Set(['Instagram']);
    assert.equal(problem('feat(Instagram - Mascot): Wave', instagram), null);
    assert.equal(problem('fix(Instagram): Crash', instagram), null);
    assert.equal(problem('fix(Instagram)!: Crash', instagram), null);
    assert.equal(problem('fix(YouTube Music - Player tweaks): Fades', new Set(['YouTube Music'])), null);
    assert.match(problem('feat(Mascot): Wave', instagram), /feat\(Instagram - Mascot\)/);
    assert.match(problem('fix: Crash', null), /fix\(Instagram\)/);
    assert.match(problem('perf(Instagram): Faster', new Set(['YouTube Music'])), /names Instagram, but the change is to YouTube Music/);
    // A change to no app (scripts, docs) can name any app.
    assert.equal(problem('fix(Instagram): Changelog', new Set()), null);
});

test('only released types are checked', () => {
    for (const subject of ['chore: Tidy', 'docs(Mascot): Words', 'build: Gradle', 'ci: Cache', 'test: More',
        'refactor(Look): Split', 'Merge pull request #1 from a/b', 'Revert "feat: x"', 'fixup! fix: x', 'not a subject']) {
        assert.equal(problem(subject, null), null, subject);
    }
});
