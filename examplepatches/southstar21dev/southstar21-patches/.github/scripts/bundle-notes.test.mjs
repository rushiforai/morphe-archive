// node --test .github/scripts/*.test.mjs
import assert from 'node:assert/strict';
import { test } from 'node:test';

import { sections, withEarlier } from './bundle-notes.mjs';

const changelog = [
    '## [1.7.2](https://example.com) (2026-12-06)', '', '* two', '',
    '## [1.7.1-dev.3](https://example.com) (2026-12-05)', '', '* pre', '',
    '## [1.7.1](https://example.com) (2026-12-04)', '', '* one', '',
    '# [1.7.0](https://example.com) (2026-12-01)', '', '* zero', '',
    '## [1.6.9](https://example.com) (2026-11-30)', '', '* older', '',
].join('\n');

test('sections are read newest first, with pre-releases marked', () => {
    const all = sections(changelog);
    assert.deepEqual(all.map((s) => s.version), ['1.7.2', '1.7.1-dev.3', '1.7.1', '1.7.0', '1.6.9']);
    assert.deepEqual(all.map((s) => s.pre), [false, true, false, false, false]);
    assert.equal(all[2].text, '## [1.7.1](https://example.com) (2026-12-04)\n\n* one');
});

test('a release gets the earlier releases of its minor version, not pre-releases', () => {
    const out = withEarlier('1.7.3', '## 1.7.3\n\n* three\n', changelog);
    assert.equal(out, ['## 1.7.3\n\n* three', '## [1.7.2](https://example.com) (2026-12-06)\n\n* two',
        '## [1.7.1](https://example.com) (2026-12-04)\n\n* one', '# [1.7.0](https://example.com) (2026-12-01)\n\n* zero'].join('\n\n'));
});

test('a pre-release gets the releases before it', () => {
    const out = withEarlier('1.7.1-dev.4', '* four', changelog);
    assert.equal(out, ['* four', '# [1.7.0](https://example.com) (2026-12-01)\n\n* zero'].join('\n\n'));
});

test('a new minor version, or no version, gets only its own notes', () => {
    assert.equal(withEarlier('1.8.0', ' * new \n', changelog), '* new');
    assert.equal(withEarlier('next', '* x\n', changelog), '* x');
});
