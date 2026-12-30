// node --test .github/scripts/*.test.mjs
import assert from 'node:assert/strict';
import { readFileSync } from 'node:fs';
import { test } from 'node:test';

import { extract, isText, scan } from './i18n.mjs';

const texts = src => extract(src).filter(s => !s.pieces).map(s => s.text);
const pieces = src => extract(src).filter(s => s.pieces).map(s => s.text);

test('words are text, keys and names are not', () => {
    for (const s of ['Reset to defaults', 'Patches', 'Off', "Instagram's own", '%s more', 'Hi, I\'m %s!']) {
        assert.ok(isText(s), s);
    }
    for (const s of ['menu_language', 'com.instagram.android', 'https://github.com', 'textView', 'IHDR',
        'X-Install', 'FluidGlass', 'a && b', 'M10 20 L30 40Z', '#FF0000', '%s', '']) {
        assert.ok(!isText(s), s);
    }
});

test('literals joined with + are one string', () => {
    assert.deepEqual(texts('x("Nothing is blurred " + "or bent.");'), ['Nothing is blurred or bent.']);
});

test('text glued to a value is a piece, not a string', () => {
    const src = 'x("Show all " + n + " more items");';
    assert.deepEqual(texts(src), []);
    assert.deepEqual(pieces(src), ['Show all ', ' more items']);
});

test('group headings and the names of looks are text', () => {
    assert.deepEqual(texts('new SettingsGroup("Schedule", QUIET_HOURS)'), ['Schedule']);
    assert.deepEqual(texts('PRESETS.put("Clear", preset(OPACITY, 16)); json.put("Clear", 1);'), ['Clear']);
});

test('logs, keys and comparisons are left out', () => {
    const src = `
        Log.e(TAG, "Menu didn't open", t);
        prefs.getString("menu language", null);
        if (name.equals("My build, edited")) name = "My build";
        new BooleanSetting("glass_header", "Header glass", "Blurs the header.", false);
        // "In a comment"
        String skipped = "Not for translators"; // i18n: skip
    `;
    assert.deepEqual(texts(src), ['My build', 'Header glass', 'Blurs the header.']);
});

test('anything given to Tr.t, Tr.f or Tr.n is text, even a short word', () => {
    assert.deepEqual(texts('Tr.t("min"); Tr.f("%s s", x, "key_name"); Tr.n(c, "1 star", "%s stars");'),
        ['min', '%s s', '1 star', '%s stars']);
});

test('every language file has the strings the code has', () => {
    const { strings } = scan();
    const meta = JSON.parse(readFileSync(new URL('../../i18n/languages.json', import.meta.url), 'utf8'));
    for (const code of Object.keys(meta)) {
        const table = JSON.parse(readFileSync(new URL(`../../i18n/${code}.json`, import.meta.url), 'utf8'));
        assert.deepEqual(Object.keys(table), [...strings.keys()], `${code}.json: run i18n.mjs sync`);
    }
});

test('a translation must keep the placeholders and the spaces at its ends', async () => {
    const { problem } = await import('./i18n.mjs');
    assert.equal(problem('%1$s of %2$s', '%2$s içinde %1$s'), null);
    assert.equal(problem('%s%% size', '%%%s boyut'), null);
    assert.equal(problem('About 86%.', "Yaklaşık %86'dır."), null);
    assert.match(problem('%s more', 'daha fazla'), /placeholders/);
    assert.match(problem('86% here', '86%-dədir'), /placeholders/);
    assert.match(problem('Made with ', 'Yapan:'), /space/);
    assert.equal(problem('Off', ''), null);
});

test('names stay exactly as they are', async () => {
    const { problem } = await import('./i18n.mjs');
    assert.equal(problem('The Liquid Glass bar', 'La navbar Liquid Glass'), null);
    assert.match(problem('The Liquid Glass bar', 'Der Liquid-Glass-navbar'), /Liquid Glass/);
    assert.match(problem("Piko's colors are used", 'Použijí se barvy Pika'), /Piko/);
    assert.equal(problem('Navigation bar', 'Navigation Bar'), null);
    assert.match(problem("X's own bar", 'Twitter bar'), /"X"/);
    assert.equal(problem("X's own bar", 'Barra de X'), null);
    assert.equal(problem('EXTRA', 'mehr'), null);
    assert.match(problem('Navigation bar', 'Gezinme çubuğu'), /Navigation Bar/);
    assert.equal(problem('Navigation > Navigation bar', 'Navigation > Navigation bar'), null);
});
