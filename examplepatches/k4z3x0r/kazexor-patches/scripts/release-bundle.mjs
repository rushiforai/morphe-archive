import { createHash } from 'node:crypto';
import { execFileSync } from 'node:child_process';
import { appendFileSync, existsSync, readFileSync, statSync, writeFileSync } from 'node:fs';
import { join } from 'node:path';

export class SupersededRelease extends Error {}

// Bỏ qua các commit do chính quy trình phát hành tạo khi chạy lại trên cùng bản.
const releaseSubjects = [
  /^chore: Publish v\d+\.\d+\.\d+(?:-dev\.\d+)? in patches-bundle\.json \[skip ci\]$/,
  /^chore: sync v\d+\.\d+\.\d+ to dev \[skip ci\]$/,
  /^chore: Release v\d+\.\d+\.\d+(?:-dev\.\d+)? \[skip ci\]$/,
];

export function analyzeCommits(_, { branch, commits }) {
  if (branch.name !== 'dev') return;
  // Giữ mức minor hoặc major cao hơn do bộ phân tích chính đề xuất.
  for (const { message } of commits) {
    const subject = message.split(/\r?\n/, 1)[0];
    if (!releaseSubjects.some(pattern => pattern.test(subject))) return 'patch';
  }
}

const APPS = ['zalo', 'locket', 'photos', 'netflix', 'capcut'];

// Records, per app, the last version that changed it. Installed apps prompt only for their own entry or core.
export function appVersions(previous, files, version) {
  const touched = new Set();
  for (const file of files) {
    if (!/^(extensions|patches\/src\/main)\//.test(file) || file.includes('/src/test/')) continue;
    const app = /^(?:extensions|patches\/src\/main\/(?:kotlin\/app\/zaxor\/patches|resources))\/([^/]+)\//.exec(file)?.[1];
    touched.add(APPS.includes(app) ? app : 'core');
  }
  return Object.fromEntries([...APPS, 'core'].map(app =>
    [app, !previous || touched.has(app) ? version : previous[app] ?? version]));
}

// Commit footers "Changelog-vi: <text>" become the Vietnamese section shown first in the app.
export function vietnameseNotes(commits = []) {
  const lines = commits.flatMap(({ message }) => {
    const scope = /^\w+\(([^)]+)\)/.exec(message)?.[1];
    return [...message.matchAll(/^Changelog-vi:[ \t]*(\S.*?)\s*$/gim)]
      .map(match => '* ' + (scope ? '**' + scope + ':** ' : '') + match[1]);
  });
  return lines.length ? ['### Tiếng Việt', '', ...lines, ''] : [];
}

export function generateNotes(_, { env, options, commits, nextRelease: { gitTag } }) {
  const repository = env.GITHUB_REPOSITORY ?? /^https:\/\/github\.com\/([\w.-]+\/[\w.-]+?)(?:\.git)?\/?$/.exec(options.repositoryUrl)?.[1];
  if (!repository) return;
  const base = `https://github.com/${repository}/blob/${encodeURIComponent(gitTag)}`;
  return [
    ...vietnameseNotes(commits),
    '### Nguồn mã của bản phát hành / Release credits',
    '',
    `[Bảng ghi công tiếng Việt](${base}/docs/PATCH_CREDITS.md) · [English credits](${base}/docs/PATCH_CREDITS.en.md) · [NOTICE](${base}/NOTICE)`,
  ].join('\n');
}

export function verifyReleaseHead({ cwd, env, branch }) {
  const ref = 'refs/heads/' + branch.name;
  if (env.GITHUB_REF !== ref || !/^[a-f0-9]{40}$/.test(env.GITHUB_SHA ?? '')) {
    throw new Error('Missing or mismatched release ref and SHA');
  }
  const git = (...args) => execFileSync('git', args, { cwd, env, encoding: 'utf8' }).trim();
  if (git('rev-parse', 'HEAD') !== env.GITHUB_SHA) {
    throw new Error('The checkout differs from the tested commit');
  }
  const [remote, remoteRef] = git('ls-remote', '--exit-code', '--refs', 'origin', ref).split('\t');
  if (remoteRef !== ref || !/^[a-f0-9]{40}$/.test(remote)) {
    throw new Error('Invalid response from the release remote');
  }
  if (remote !== env.GITHUB_SHA) {
    throw new SupersededRelease(`Skipping ${env.GITHUB_SHA}. ${ref} now points to ${remote}.`);
  }
}

export function prepare(_, { cwd, env, nextRelease: { version }, branch }) {
  const propertiesPath = join(cwd, 'gradle.properties');
  const properties = readFileSync(propertiesPath, 'utf8');
  const versionLine = /^version[ \t]*=.*$/gm;
  if (properties.match(versionLine)?.length !== 1) {
    throw new Error('Expected a single version in gradle.properties');
  }
  writeFileSync(propertiesPath, properties.replace(versionLine, 'version = ' + version));
  const opts = { cwd, env, stdio: 'inherit' };
  execFileSync('./gradlew', ['generatePatchesList'], opts);
  const file = join(cwd, 'patches-list.json');
  const catalog = JSON.parse(readFileSync(file, 'utf8'));
  catalog.version = version;
  writeFileSync(file, JSON.stringify(catalog, null, 2) + '\n');
  execFileSync('python3', ['.github/scripts/generate_patches_readme.py', env.GITHUB_REPOSITORY, branch.name], opts);
  execFileSync('python3', ['scripts/generate_patch_credits.py'], opts);
  execFileSync('python3', ['scripts/check_docs.py'], opts);
  const bundle = statSync(join(cwd, 'patches/build/libs', 'patches-' + version + '.mpp'));
  if (!bundle.isFile() || !bundle.size) throw new Error('Missing or empty release bundle');
  execFileSync('python3', ['scripts/check_locket_credits.py',
    join(cwd, 'patches/build/libs', 'patches-' + version + '.mpp')], opts);
  // Check again after Gradle, immediately before the git plugin commits release files.
  verifyReleaseHead({ cwd, env, branch });
}

export function publish(_, { cwd, env }) {
  execFileSync('./gradlew', ['publish', '-q'], { cwd, env, stdio: 'inherit' });
}

export function recordRelease(state, release, commit, bytes, branch, pr = null) {
  const tag = release.tag_name;
  const name = 'patches-' + tag.slice(1) + '.mpp';
  const asset = release.assets.find(item => item.name === name);
  const sha = createHash('sha256').update(bytes).digest('hex');
  if (!/^v\d+\.\d+\.\d+(-dev\.\d+)?$/.test(tag) || !['main', 'dev'].includes(branch)
      || tag.includes('-dev.') !== (branch === 'dev') || release.prerelease !== (branch === 'dev')
      || !/^[a-f0-9]{40}$/.test(commit) || !release.published_at || release.draft
      || !asset || !bytes.length || asset.size !== bytes.length || asset.digest !== 'sha256:' + sha) {
    throw new Error('Release channel, tag or asset digest mismatch');
  }
  const entry = {
    version: tag, tag, commit_sha: commit, published_utc: release.published_at,
    url: release.html_url, asset_name: name, asset_size_bytes: bytes.length,
    asset_sha256: sha, status: branch === 'dev' ? 'PUBLISHED_PRERELEASE' : 'PUBLISHED_STABLE',
  };
  state.updated_utc = release.published_at;
  if (branch === 'main') state.latest_stable_release = entry;
  else state.latest_dev_release = entry;
  state.active_dev_cycle = {
    branch: 'dev', status: branch === 'main' ? 'PROMOTED' : 'VALIDATING',
    promotion_policy: state.active_dev_cycle.promotion_policy,
    pull_request: branch === 'dev' ? pr : null,
  };
  return state;
}

// Keep the public download pointer on the previous version until GitHub has published the asset.
export function success(_, { cwd, env, nextRelease, branch, lastRelease }) {
  const { version, gitTag, notes } = nextRelease;
  if (gitTag !== 'v' + version || !/^\d+\.\d+\.\d+(?:-[\w.-]+)?$/.test(version)) {
    throw new Error('Incomplete bundle metadata');
  }
  // All publish plugins succeeded. A later metadata failure must not skip provenance.
  if (env.GITHUB_OUTPUT) {
    appendFileSync(env.GITHUB_OUTPUT,
      'new_release_published=true\nnew_release_git_tag=' + gitTag + '\nversion=' + version + '\n');
  }
  const manifest = {
    created_at: new Date().toISOString().slice(0, 19),
    description: notes.trim(),
    download_url: 'https://github.com/' + env.GITHUB_REPOSITORY + '/releases/download/' +
      gitTag + '/patches-' + version + '.mpp',
    signature_download_url: '',
    version,
  };
  const key = join(cwd, 'morphe-signing.pub');
  if (existsSync(key)) manifest.public_key = readFileSync(key, 'utf8').trim();
  writeFileSync(join(cwd, 'patches-bundle.json'), JSON.stringify(manifest, null, 2) + '\n');
  const git = (...args) => execFileSync('git', args, { cwd, env, encoding: 'utf8' }).trim();
  const files = ['patches-bundle.json', 'app-changes.json'];
  const appsPath = join(cwd, 'app-changes.json');
  const previous = lastRelease?.gitTag && existsSync(appsPath) ? JSON.parse(readFileSync(appsPath, 'utf8')) : null;
  const changed = previous ? git('diff', '--name-only', lastRelease.gitTag, gitTag).split('\n') : [];
  writeFileSync(appsPath, JSON.stringify(appVersions(previous, changed, version), null, 2) + '\n');
  const statePath = 'engineering/RELEASE_STATE.json';
  if (existsSync(join(cwd, statePath))) {
    const api = path => JSON.parse(execFileSync('gh', ['api', 'repos/' + env.GITHUB_REPOSITORY + '/' + path],
      { cwd, env, encoding: 'utf8', maxBuffer: 4 * 1024 * 1024, timeout: 30000 }));
    const release = api('releases/tags/' + gitTag);
    if (release.tag_name !== gitTag) throw new Error('Unexpected published tag');
    const bytes = readFileSync(join(cwd, 'patches/build/libs', 'patches-' + version + '.mpp'));
    const state = JSON.parse(readFileSync(join(cwd, statePath), 'utf8'));
    const pr = branch.name === 'dev'
      ? api('pulls?state=open&base=main&head=' + env.GITHUB_REPOSITORY.split('/')[0] + ':dev')[0]?.html_url ?? null
      : null;
    recordRelease(state, release, git('rev-parse', gitTag + '^{commit}'), bytes, branch.name, pr);
    writeFileSync(join(cwd, statePath), JSON.stringify(state, null, 2) + '\n');
    files.push(statePath);
  }
  git('add', '--', ...files);
  if (git('diff', '--cached', '--name-only', '--', ...files)) {
    git('commit', '-m', 'chore: Publish ' + gitTag + ' in patches-bundle.json [skip ci]', '--', ...files);
    // Gradle may leave tracked build outputs dirty. Keep them out of the manifest commit.
    git('pull', '--rebase', '--autostash', 'origin', branch.name);
    git('push', 'origin', 'HEAD:refs/heads/' + branch.name);
  }
  if (branch.name === 'main') {
    // Preserve any new dev commits. A concurrent push must fail safely, never rewrite dev.
    const published = git('rev-parse', 'HEAD');
    git('fetch', 'origin', 'dev');
    const dev = git('rev-parse', 'FETCH_HEAD');
    // Merge committed trees only. Never switch a dirty release checkout to dev.
    const tree = git('merge-tree', '--write-tree', dev, published);
    const merged = git('commit-tree', tree, '-p', dev, '-p', published,
      '-m', 'chore: sync ' + gitTag + ' to dev [skip ci]');
    git('push', 'origin', merged + ':refs/heads/dev');
  }
}
