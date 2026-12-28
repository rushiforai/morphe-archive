const test = require('node:test');
const assert = require('node:assert/strict');
const fs = require('node:fs');
const path = require('node:path');
const vm = require('node:vm');

const docs = path.join(__dirname, '../docs');
const html = fs.readFileSync(path.join(docs, 'index.html'), 'utf8');

test('the install page has working local links, copy targets and assets', () => {
  new vm.Script(fs.readFileSync(path.join(docs, 'site.js'), 'utf8'));
  const ids = [...html.matchAll(/\sid="([^"]+)"/g)].map(m => m[1]);
  assert.equal(new Set(ids).size, ids.length, 'duplicate element ID');
  for (const [, ref] of html.matchAll(/(?:href="#|data-copy="|data-os=")([^"]+)"/g)) {
    assert.ok(ids.includes(ref), 'missing #' + ref);
  }
  for (const [, file] of html.matchAll(/(?:href|src)="(?!https:|#)([^"]+)"/g)) {
    assert.ok(fs.statSync(path.join(docs, file)).isFile(), file);
  }
});

test('desktop commands and mobile source install from this fork', () => {
  const base = 'https://stremio-skip-intro.vercel.app/';
  const commands = [...html.matchAll(/<code class="cmd"[^>]*>([^<]+)<\/code>/g)].map(m => m[1]);
  const expected = [];
  for (const op of ['install', 'uninstall']) {
    expected.push('irm ' + base + op + '.ps1 | iex');
    for (const os of ['mac', 'linux']) expected.push('curl -fsSL ' + base + op + '-' + os + '.sh | bash');
  }
  assert.deepEqual(commands.sort(), expected.sort());
  for (const command of commands) assert.ok(fs.existsSync(path.join(docs, command.split(base)[1].split(' ')[0])));
  const source = new URL(html.match(/id="add-source" href="([^"]+)"/)[1].replaceAll('&amp;', '&'));
  assert.equal(source.origin + source.pathname, 'https://morphe.software/add-source');
  assert.equal(source.searchParams.get('github'), 'lazargugleta/stremio-skip-intro');
  assert.equal(source.searchParams.get('app'), 'com.stremio.one');
  assert.ok(html.includes('https://raw.githubusercontent.com/lazargugleta/stremio-skip-intro/main/skip-intro.plugin.js'));
});
