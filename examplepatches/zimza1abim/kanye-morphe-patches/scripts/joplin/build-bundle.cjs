// Builds JavaScript/Hermes only. Does not build the Joplin Android application.
const fs = require('node:fs');
const os = require('node:os');
const path = require('node:path');
const { execFileSync } = require('node:child_process');
const repo = path.resolve(__dirname, '../..');
if (!process.argv[2] || !process.argv[3]) throw Error('Run update-release.cjs, which supplies the source and the release');
const source = path.resolve(process.argv[2]);
const candidate = JSON.parse(fs.readFileSync(process.argv[3], 'utf8'));
if (!/^\d+\.\d+\.\d+$/.test(candidate.version) || !/^[a-f0-9]{40}$/.test(candidate.commit)
    || !/^[a-f0-9]{64}$/.test(candidate.originalSha256)) throw Error('Invalid release target');
const commit = candidate.commit;
const run = (command, args, cwd = source) => execFileSync(command, args, { cwd, stdio: 'inherit' });
const head = execFileSync('git', ['rev-parse', 'HEAD'], { cwd: source, encoding: 'utf8' }).trim();
if (head !== commit) throw Error('Requires the official Joplin ' + candidate.version + ' source commit ' + commit);
const sourceEdits = require('./source-edits.cjs');
sourceEdits.reset(source);
// Adapters before the patches were split wrapped React Native's Text and TextInput here.
const rnEntry = path.join(source, 'packages/app-mobile/node_modules/react-native/index.js');
const entry = fs.readFileSync(rnEntry, 'utf8');
const official = entry.replace(/require\('\.\.\/\.\.\/utils\/morpheFont'\)\.wrapText\((require\('[^']+'\)\.default)\)/g, '$1');
if (official.includes('morphe')) throw Error('Unknown edits in ' + rnEntry);
if (official !== entry) fs.writeFileSync(rnEntry, official);

const edits = sourceEdits(source);
edits.copy('morpheFeatures.ts', 'lib/morpheFeatures.ts');
require('./appearance-transform.cjs')(edits, source);
require('./pink-themes.cjs')(edits);
require('./highlight-transform.cjs')(edits);
edits.apply();

const workspace = (name, ...args) => run('corepack', ['yarn', 'workspace', name, ...args]);
const tests = {
  'markdownHighlight.test.ts': 'CodeMirror/editorCommands/morpheMarkdownHighlight.test.ts',
  'richTextHighlight.test.ts': 'ProseMirror/commands/morpheRichTextHighlight.test.ts',
};
const placed = Object.values(tests).map(file => path.join(source, 'packages/editor', file));
try {
  for (const [from, to] of Object.entries(tests)) fs.copyFileSync(path.join(__dirname, 'tests', from), path.join(source, 'packages/editor', to));
  workspace('@joplin/editor', 'jest', ...Object.values(tests));
} finally { for (const file of placed) fs.rmSync(file, { force: true }); }
if (process.argv.includes('--test-only')) process.exit();
// The editors run in WebViews: their scripts are built first and become strings in the bundle.
// The version details the app shows, which would otherwise stay those of the previous checkout.
workspace('@joplin/app-mobile', 'gulp', 'compilePackageInfo');
workspace('@joplin/app-mobile', 'tsc');
workspace('@joplin/app-mobile', 'buildInjectedJs');
const temp = fs.mkdtempSync(path.join(os.tmpdir(), 'joplin-theme-bundle-'));
const js = path.join(temp, 'index.js');
// Same steps as the official Gradle build: unminified JS, then hermesc with the release flags.
run('corepack', ['yarn', 'workspace', '@joplin/app-mobile', 'react-native', 'bundle',
  '--platform', 'android', '--dev', 'false', '--minify', 'false', '--entry-file', 'packages/app-mobile/index.js',
  '--bundle-output', js, '--assets-dest', path.join(temp, 'assets'), '--max-workers', '4']);
const adapter = require('../delta/adapter.cjs');
const built = adapter.compile(path.join(source, 'packages/app-mobile/node_modules/react-native'), js,
  path.join(repo, 'patches/src/main/resources/joplin/index.android.bundle'));
adapter.assertStripped(built, 'Joplin ' + candidate.version);
fs.writeFileSync(path.join(repo, 'patches/src/main/resources/joplin/target.properties'),
  'version=' + candidate.version + '\ncommit=' + candidate.commit + '\noriginalSha256=' + candidate.originalSha256 + '\n');
console.log('Built pinned Joplin ' + candidate.version + ' Hermes bundle. Temporary artifacts: ' + temp);
