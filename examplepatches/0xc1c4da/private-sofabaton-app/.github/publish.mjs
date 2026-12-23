import assert from 'node:assert/strict';
import { execFileSync } from 'node:child_process';
import { existsSync, writeFileSync, readdirSync, lstatSync } from 'node:fs';
import semver from 'semver';
import { generateCatalog, json, plan, preview, read, releaseNotes, repo, setVersion, sha256, stable, verify } from './release.mjs';
import { detachedSignature } from './signature.mjs';

const gh = (args, input) => execFileSync('gh', args, { encoding: 'utf8', input }).trim();
const api = path => JSON.parse(gh(['api', `repos/${repo}/${path}`]));
const channelFile = 'patches-bundle.json';
const candidate = 'out/candidate';
const keyFile = 'morphe-signing.pub';
const raw = ref => `https://raw.githubusercontent.com/${repo}/${ref}`;

function requireOwner(id, environment) {
  const reviews = api(`actions/runs/${id}/approvals`);
  const approved = reviews.some(review => review.user.login === repo.split('/')[0] &&
    review.state === 'approved' && review.environments.some(env => env.name === environment));
  assert(approved, `missing owner approval on ${environment}`);
}

function guard(environment, { branch, sha }) {
  assert.equal(process.env.GITHUB_REPOSITORY, repo);
  assert.equal(process.env.GITHUB_REF, `refs/heads/${branch}`);
  const head = api(`branches/${branch}`);
  assert(head.protected && head.commit.sha === sha, 'unprotected or stale release branch');
  requireOwner(process.env.GITHUB_RUN_ID, environment);
}

export function validateRun(run, { branch, sha }) {
  assert(run.event === 'workflow_dispatch' || (run.event === 'push' && branch === stable));
  assert.equal(run.path, '.github/workflows/release.yml');
  assert.equal(run.head_repository.full_name, repo);
  assert.equal(run.head_branch, branch);
  assert.equal(run.head_sha, sha);
  assert.equal(run.conclusion, 'success');
}

export function manifest({ tag, version, asset, description, branch }, publicKey, publishedAt) {
  assert.equal(tag, `v${version}`);
  assert.equal(semver.valid(version), version);
  assert.equal(asset, `patches-${version}.mpp`);
  assert(branch === stable ? !semver.prerelease(version) :
    branch === preview.name && /-dev\.[1-9]\d*$/.test(version));
  assert.match(publicKey, /^[A-Za-z0-9+/]{43}=$/);
  assert(description.trim());
  const url = `https://github.com/${repo}/releases/download/${tag}/${asset}`;
  return {
    version,
    created_at: new Date(publishedAt).toISOString().slice(0, 19),
    description,
    download_url: url,
    signature_download_url: `${url}.asc`,
    public_key: publicKey,
  };
}

// GitHub checks the branch head and writes all files in a single transaction.
function commit(branch, expectedHeadOid, headline, files) {
  const query = `mutation($input: CreateCommitOnBranchInput!) {
    createCommitOnBranch(input: $input) { commit { oid } }
  }`;
  const input = {
    branch: { repositoryNameWithOwner: repo, branchName: branch },
    expectedHeadOid,
    message: { headline },
    fileChanges: { additions: Object.entries(files).map(([path, text]) =>
      ({ path, contents: Buffer.from(text).toString('base64') })) },
  };
  return JSON.parse(gh(['api', 'graphql', '--input', '-'],
    JSON.stringify({ query, variables: { input } }))).data.createCommitOnBranch.commit.oid;
}

async function anonymous(url) {
  const response = await fetch(url, { credentials: 'omit', signal: AbortSignal.timeout(90000) });
  assert(response.ok, `anonymous GET failed: ${url} (${response.status})`);
  assert.equal(new URL(response.url).protocol, 'https:');
  return Buffer.from(await response.arrayBuffer());
}

export function validateCandidate({ asset, version }, tested) {
  const files = [asset, `${asset}.sha256`, `${asset}.asc`, 'patches-list.json'];
  assert.deepEqual(readdirSync(candidate).sort(), files.sort());
  for (const file of files) assert(lstatSync(`${candidate}/${file}`).isFile());
  assert.match(tested, /^[0-9a-f]{64}$/);
  assert.equal(sha256(`${candidate}/${asset}`), tested, 'not the matrix-tested bundle');
  assert.equal(read(`${candidate}/${asset}.sha256`), `${tested}  ${asset}\n`);
  verify(`${candidate}/${asset}`);
  detachedSignature(`${candidate}/${asset}`);
  setVersion(version);
  generateCatalog(`${candidate}/patches-list.json`, version);
}

async function promote(release) {
  const { branch, sha, version, tag, asset, description } = release;
  const { STAGE_RUN: id, TESTED_SHA256: tested } = process.env;
  assert.match(id, /^[1-9]\d*$/);
  validateRun(api(`actions/runs/${id}`), release);
  requireOwner(id, 'morphe-stage');
  gh(['run', 'download', id, '-R', repo, '-n', `signed-${sha}`, '-D', candidate]);
  validateCandidate(release, tested);
  const key = read(keyFile).trim();
  assert.equal((await anonymous(`${raw(sha)}/${keyFile}`)).toString().trim(), key);
  assert.equal((await anonymous(`${raw(sha)}/release-signing.asc`)).toString(), read('release-signing.asc'));
  if (existsSync(channelFile)) {
    const old = json(channelFile);
    assert.equal(old.public_key, key, 'signer changed');
    assert(semver.gt(version, old.version), 'version rollback');
    assert.equal(!!semver.prerelease(old.version), branch === preview.name, 'wrong channel');
  }

  const changelog = existsSync('CHANGELOG.md') ? read('CHANGELOG.md') : '';
  const metadata = commit(branch, sha, `chore: prepare ${tag} [skip ci]`, {
    'gradle.properties': read('gradle.properties'),
    'patches-list.json': read(`${candidate}/patches-list.json`),
    'README.md': read('README.md'),
    'CHANGELOG.md': `## ${tag}\n\n${description}\n\n${changelog}`,
  });
  // Create-only: never repoint a tag, replace an asset or silently reuse an old release.
  gh(['api', `repos/${repo}/git/refs`, '-f', `ref=refs/tags/${tag}`, '-f', `sha=${metadata}`]);
  gh(['release', 'create', tag, '-R', repo, '--verify-tag', '--title', tag, '--notes-file', '-',
    ...(branch === preview.name ? ['--prerelease', '--latest=false'] : []),
    `${candidate}/${asset}`, `${candidate}/${asset}.asc`, `${candidate}/${asset}.sha256`], releaseNotes(release));
  const published = api(`releases/tags/${tag}`);
  assert(!published.draft && published.published_at);
  assert.equal(published.prerelease, branch === preview.name);
  assert.equal(api(`git/ref/tags/${tag}`).object.sha, metadata);
  const pointer = manifest(release, key, published.published_at);
  const download = `out/${asset}`;
  writeFileSync(download, await anonymous(pointer.download_url), { flag: 'wx' });
  assert.equal(sha256(download), tested);
  assert.equal((await anonymous(`${pointer.download_url}.sha256`)).toString(),
    `${tested}  ${asset}\n`);
  verify(download);
  writeFileSync(`${download}.asc`, await anonymous(pointer.signature_download_url), { flag: 'wx' });
  assert.equal(sha256(`${download}.asc`), sha256(`${candidate}/${asset}.asc`));
  detachedSignature(download);
  commit(branch, metadata, `chore: publish ${tag} [skip ci]`, {
    [channelFile]: `${JSON.stringify(pointer, null, 2)}\n`,
  });
  console.log(`Check anonymous ${raw(branch)}/${channelFile} and both clients before announcing.`);
}

if (import.meta.main) {
  const operation = process.argv[2];
  assert(['stage', 'promote'].includes(operation));
  const release = plan();
  guard(`morphe-${operation}`, release);
  if (operation === 'promote') await promote(release);
}
