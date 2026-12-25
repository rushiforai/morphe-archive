// Real semantic-release version calculation; no publication, credentials, or network remote.
import assert from 'node:assert/strict';
import {execFileSync} from 'node:child_process';
import {mkdtempSync, mkdirSync, readFileSync, rmSync} from 'node:fs';
import {tmpdir} from 'node:os';
import {join} from 'node:path';
import {createRequire} from 'node:module';
import {fileURLToPath, pathToFileURL} from 'node:url';
import semanticRelease from 'semantic-release';
const require = createRequire(import.meta.url);
const config = JSON.parse(readFileSync(new URL('../../.releaserc', import.meta.url), 'utf8'));
const tmp = mkdtempSync(join(tmpdir(), 'nicoid-release-probe-'));
const env = {PATH: process.env.PATH, HOME: tmp, GIT_CONFIG_NOSYSTEM:'1',
  GIT_CONFIG_GLOBAL:'/dev/null', GIT_ALLOW_PROTOCOL:'file', GIT_TERMINAL_PROMPT:'0'};
const run = (cwd, ...args) => execFileSync('git', args, {cwd, env, encoding:'utf8', stdio:['ignore','pipe','pipe']});
try {
  const remote = join(tmp,'local.git'), cwd = join(tmp,'work');
  mkdirSync(cwd); run(tmp, 'init','--bare','--initial-branch=main',remote);
  run(cwd,'init','--initial-branch=main'); run(cwd,'config','user.name','Audit'); run(cwd,'config','user.email','audit@example.invalid');
  run(cwd,'commit','--allow-empty','-m','fix: check release notes without publishing');
  const url = pathToFileURL(remote).href;
  run(cwd,'remote','add','origin',url); run(cwd,'push','-u','origin','main');
  const heads = run(remote,'show-ref');
  const selected = [['@semantic-release/commit-analyzer', require.resolve('@semantic-release/commit-analyzer')],
    ['./.github/scripts/release-notes.cjs', fileURLToPath(new URL('./release-notes.cjs', import.meta.url))]]
    .map(([name,module]) => {const entry=config.plugins.find(p => (Array.isArray(p)?p[0]:p)===name);
      assert.ok(entry,name); return [module, Array.isArray(entry)?entry[1]:{}];});
  const result = await semanticRelease({ci:false, dryRun:true, repositoryUrl:url, branches:['main'], plugins:selected},{cwd,env});
  assert.equal(result.nextRelease.version,'1.0.0');
  assert.match(result.nextRelease.notes, /check release notes without publishing/);
  assert.equal(run(remote,'show-ref'), heads);
  assert.equal(run(cwd,'tag','--list'), '');
  assert.equal(run(cwd,'status','--porcelain'), '');
  console.log('PASS: semantic-release dry-run computed 1.0.0; local refs unchanged; no publish hooks or network remotes');
} finally { rmSync(tmp,{recursive:true,force:true}); }
