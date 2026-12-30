// node --test .github/scripts/*.test.mjs
import assert from 'node:assert/strict';
import { existsSync, readdirSync } from 'node:fs';
import { test } from 'node:test';

import { APPS } from './app-scope.mjs';
import { TEST_APPS, appsToPatch } from './test-apps.mjs';

const PATCHES = 'patches/src/main/kotlin/app/southstar21/patches';
const ROOT = new URL('../../', import.meta.url);
const ALL = Object.keys(TEST_APPS);

test('every app with patches is patched, under the name the changelog uses', () => {
    assert.deepEqual([...ALL].sort(), readdirSync(new URL(PATCHES, ROOT)).sort());
    for (const app of ALL) {
        assert.equal(TEST_APPS[app].name, APPS[app]);
        assert.ok(TEST_APPS[app].package && TEST_APPS[app].morphe.length, app);
    }
});

test('a change to one app patches that app', () => {
    assert.deepEqual(appsToPatch([`${PATCHES}/x/misc/A.kt`, 'extensions/x/src/main/java/B.java', 'README.md']), ['x']);
    assert.deepEqual(appsToPatch(['.github/hooks/youtubemusic-9.35.54-93554240.txt']), ['youtubemusic']);
    assert.deepEqual(appsToPatch([`${PATCHES}/youtube/A.kt`, 'extensions/instagram/build.gradle.kts']), ['instagram', 'youtube']);
});

test('a change to what the apps share patches all of them', () => {
    for (const path of [
        'extensions/shared/src/main/java/A.java', 'patches/src/main/kotlin/app/southstar21/util/OptionalHooks.kt',
        'patches/build.gradle.kts', 'gradle/libs.versions.toml', 'gradle.properties', 'buildSrc/src/main/kotlin/Translations.kt',
        '.github/workflows/verify.yml', '.github/scripts/patch_app.sh', '.github/actions/setup/action.yml', 'something-new.txt',
    ]) {
        assert.deepEqual(appsToPatch(['extensions/x/A.java', path]), ALL, path);
    }
});

test('texts, docs and the release patch nothing', () => {
    const paths = ['README.md', 'CHANGELOG.md', 'i18n/tr.json', 'package.json', '.releaserc', '.github/workflows/release.yml',
        '.github/scripts/release-notes.mjs', '.github/readme/banner.webp', 'extensions/x/src/test/java/ATest.java'];
    assert.deepEqual(appsToPatch(paths), []);
    assert.deepEqual(appsToPatch([]), []);
    for (const path of paths.slice(0, 7)) assert.ok(existsSync(new URL(path, ROOT)), path);
});
