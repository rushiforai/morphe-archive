// Guarded source edits shared by the Joplin transforms: every anchor must exist exactly
// once in the untouched release, otherwise the build stops before anything is written.
const fs = require('node:fs');
const path = require('node:path');
const { execFileSync } = require('node:child_process');
const LIST = '.morphe-edits.json';
module.exports = function sourceEdits(source) {
  const edits = new Map();
  const full = file => path.join(source, 'packages', file);
  const read = file => edits.has(file) ? edits.get(file) : fs.readFileSync(full(file), 'utf8');
  return {
    read,
    replace(file, before, after) {
      const text = read(file);
      if (text.split(before).length !== 2) throw Error(`Anchor not unique in ${file}: ${before.trim().slice(0, 80)}`);
      edits.set(file, text.replace(before, () => after));
    },
    /** Adds an import after the first line that imports something. */
    addImport(file, line) {
      const text = read(file);
      const first = /^import .*$/m.exec(text);
      if (!first) throw Error('No imports in ' + file);
      const at = first.index + first[0].length;
      edits.set(file, text.slice(0, at) + '\n' + line + text.slice(at));
    },
    copy(name, file) {
      if (fs.existsSync(full(file)) && !edits.has(file) && !fs.readFileSync(full(file), 'utf8').includes('Morphe:'))
        throw Error('Upstream now has its own ' + file);
      edits.set(file, fs.readFileSync(path.join(__dirname, 'source', name), 'utf8'));
    },
    write(file, text) { edits.set(file, text); },
    apply() {
      fs.writeFileSync(path.join(source, LIST), JSON.stringify([...edits.keys()], null, 2));
      for (const [file, text] of edits) fs.writeFileSync(full(file), text);
    },
  };
};

/** Undoes the edits an earlier build left in the checkout. Stops at changes it did not make. */
module.exports.reset = function reset(source) {
  const git = (...args) => execFileSync('git', args, { cwd: source, encoding: 'utf8' });
  const list = path.join(source, LIST);
  const own = new Set(fs.existsSync(list) ? JSON.parse(fs.readFileSync(list, 'utf8')).map(file => 'packages/' + file) : []);
  for (const line of git('status', '--porcelain', '--untracked-files=all', '--', 'packages').split('\n').filter(Boolean)) {
    const added = line.startsWith('??'), file = line.slice(3);
    // tsc writes .js and .js.map files next to the added sources.
    const known = own.has(file) || (added && own.has(file.replace(/\.js(\.map)?$/, '.ts'))) || (added && own.has(file.replace(/\.js(\.map)?$/, '.tsx')));
    // Compiled files another release ignored in git; the bundle is built from the TypeScript sources.
    if (!known && added && /\.js(\.map)?$/.test(file)) continue;
    if (!known) throw Error('Not an edit of these scripts: ' + file);
    if (added) fs.rmSync(path.join(source, file)); else git('checkout', '--', file);
  }
  fs.rmSync(list, { force: true });
};
