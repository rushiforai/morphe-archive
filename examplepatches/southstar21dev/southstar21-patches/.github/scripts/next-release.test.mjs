// node --test .github/scripts/*.test.mjs
import assert from 'node:assert/strict';
import { readFileSync } from 'node:fs';
import { test } from 'node:test';

import { withVersion } from './next-release.mjs';

test('only the version changes in gradle.properties', () => {
    const properties = readFileSync(new URL('../../gradle.properties', import.meta.url), 'utf8');
    const changed = withVersion(properties, '9.9.9-dev.1');
    assert.match(changed, /^version = 9\.9\.9-dev\.1$/m);
    assert.deepEqual(changed.split('\n').filter((l) => !l.startsWith('version')), properties.split('\n').filter((l) => !l.startsWith('version')));
    assert.throws(() => withVersion('kotlin.code.style = official\n', '1.0.0'), /No version/);
});
