// Checks the hand-written integer plural rules in bootstrap.js against Node's CLDR implementation.
// Run: node scripts/i18n_plural_test.cjs
const fs = require('node:fs');
const source = fs.readFileSync('patches/src/main/resources/fifix/bootstrap.js', 'utf8');
const start = source.indexOf('    function pluralKind(code, n) {');
if (start < 0) throw new Error('pluralKind() not found');
let depth = 0, end = -1, opened = false;
for (let i = source.indexOf('{', start); i < source.length; i++) {
    if (source[i] === '{') { depth++; opened = true; }
    else if (source[i] === '}' && --depth === 0 && opened) { end = i + 1; break; }
}
if (end < 0) throw new Error('pluralKind() has unbalanced braces');
const pluralKind = new Function(`${source.slice(start, end)}; return pluralKind;`)();
const codes = [
    'bg','cs','da','de','el','es','fi','fr','hi','hr','hu','id','it','ja','ko','lt','nl','no','pl','pt-BR','ro','ru','sv','th','tr','uk','vi','zh-CN','zh-TW',
    'ar','bn','fil','he','ms','fa','sr','sw','ta','ur','te'
];
let checks = 0;
for (const code of codes) {
    const rules = new Intl.PluralRules(code);
    for (let n = 0; n <= 10000; n++) {
        const expected = rules.select(n), actual = pluralKind(code, n);
        if (actual !== expected) throw new Error(`${code} ${n}: expected ${expected}, got ${actual}`);
        checks++;
    }
}
console.log(`Plural rules match Intl.PluralRules: ${codes.length} locales, ${checks} integer cases.`);
