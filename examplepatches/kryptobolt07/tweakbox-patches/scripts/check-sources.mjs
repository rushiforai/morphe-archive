#!/usr/bin/env node
// @ts-check
/**
 * Patch with Tweakbox and other patch sources together, then delete everything that was downloaded or produced.
 *
 * Usage: npm run check:sources -- [options] <app.apk|.apkm|.xapk>...
 *
 *   --source OWNER/REPO  a source to test with (repeatable; default: SOURCES below)
 *   --mpp FILE           our bundle (default: newest patches/build/libs/patches-*.mpp; run ./gradlew buildAndroid first)
 *   --keep-logs DIR      copy the logs of failed runs to DIR before cleaning up
 *
 * Each source's latest stable bundle comes from its GitHub release. Every bundle first runs alone. A combination is a
 * conflict only when a patch that worked in those runs no longer does, so another source's own broken patch is named
 * once and not blamed on Tweakbox. A source where most patches fail alone does not support this app version and is
 * skipped. Exit 0: no conflict. 1: a conflict. 2: our own patches fail, or something could not
 * be tested. This proves that patching works, not that shared screens behave.
 */
import { spawnSync } from 'node:child_process';
import fs from 'node:fs';
import os from 'node:os';
import path from 'node:path';
import { fileURLToPath } from 'node:url';

const SOURCES = ['MorpheApp/morphe-patches', 'bin0culars/bin0culars-patches'];
const ROOT = path.resolve(path.dirname(fileURLToPath(import.meta.url)), '..');

/** @param {string[]} argv */
export function parseArgs(argv) {
  const options = { sources: /** @type {string[]} */ ([]), apks: /** @type {string[]} */ ([]), mpp: '', keepLogs: '', root: ROOT };
  for (let i = 0; i < argv.length; i += 1) {
    const value = () => {
      const next = argv[(i += 1)];
      if (!next) throw new Error(`${argv[i - 1]} needs a value`);
      return next;
    };
    if (argv[i] === '--source') options.sources.push(value());
    else if (argv[i] === '--mpp') options.mpp = path.resolve(value());
    else if (argv[i] === '--keep-logs') options.keepLogs = path.resolve(value());
    else if (argv[i] === '--root') options.root = path.resolve(value());
    else if (argv[i].startsWith('-')) throw new Error(`unknown option: ${argv[i]}`);
    else options.apks.push(path.resolve(argv[i]));
  }
  if (!options.sources.length) options.sources = SOURCES;
  return options;
}

/**
 * The runs for one APK. A combination is compared with the runs in `needs`.
 * @param {string[]} others
 */
export function planRuns(others) {
  const us = 'tweakbox';
  const runs = [us, ...others].map((name) => ({ name: `${name} alone`, bundles: [name], needs: /** @type {string[]} */ ([]) }));
  const together = (/** @type {string[]} */ set, /** @type {string[]} */ needs) => {
    runs.push({ name: [us, ...set].join(' + '), bundles: [us, ...set], needs });
    runs.push({ name: [...set, us].join(' + '), bundles: [...set, us], needs });
  };
  for (const other of others) together([other], [`${us} alone`, `${other} alone`]);
  if (others.length > 1) {
    const all = `${others.join(' + ')} (without tweakbox)`;
    runs.push({ name: all, bundles: others, needs: others.map((other) => `${other} alone`) });
    together(others, [`${us} alone`, all]);
  }
  return runs;
}

/**
 * What a combination broke, compared with the runs it is made of.
 * @param {{ appliedPatches?: string[], failedPatches?: { name: string }[] } | null} result
 * @param {{ applied: string[], failed: string[] }[]} parts
 */
export function problemOf(result, parts) {
  if (!result) return 'no result, see the log';
  const known = parts.flatMap((part) => part.failed);
  const failed = (result.failedPatches ?? []).map((patch) => patch.name).filter((name) => !known.includes(name));
  if (failed.length) return `failed: ${failed.join(', ')}`;
  const missing = parts.flatMap((part) => part.applied).filter((name) => !(result.appliedPatches ?? []).includes(name));
  return missing.length ? `not applied: ${missing.join(', ')}` : '';
}

/** @param {string[]} names */
const brief = (names) => names.slice(0, 3).join(', ') + (names.length > 3 ? ` and ${names.length - 3} more` : '');

/** @param {string} dir @param {string} file */
function newest(dir, file) {
  const found = fs.existsSync(dir) ? fs.readdirSync(dir).filter((name) => name.startsWith('patches-') && name.endsWith(file)) : [];
  return found.map((name) => path.join(dir, name)).sort((a, b) => fs.statSync(b).mtimeMs - fs.statSync(a).mtimeMs)[0] ?? '';
}

/** @param {string[]} argv */
export function main(argv) {
  const options = parseArgs(argv);
  const jar = process.env.MORPHE_DESKTOP_JAR ?? '';
  const mpp = options.mpp || newest(path.join(options.root, 'patches/build/libs'), '.mpp');
  if (!options.apks.length || !options.apks.every((apk) => fs.existsSync(apk))) throw new Error('give at least one existing APK');
  if (!fs.existsSync(jar)) throw new Error('set MORPHE_DESKTOP_JAR to a current Morphe Desktop jar');
  if (!fs.existsSync(mpp)) throw new Error('no built bundle: run ./gradlew buildAndroid');

  const work = fs.mkdtempSync(path.join(os.tmpdir(), 'tweakbox-sources-'));
  const clean = () => fs.rmSync(work, { recursive: true, force: true });
  for (const signal of /** @type {const} */ (['SIGINT', 'SIGTERM'])) process.once(signal, () => { clean(); process.exit(130); });
  let conflicts = 0;
  let untested = 0;
  /** @type {Set<string>} */
  const unsupported = new Set();
  try {
    /** @type {Map<string, string>} */
    const bundles = new Map([['tweakbox', mpp]]);
    console.log(`tweakbox: ${path.basename(mpp)}   desktop: ${path.basename(fs.realpathSync(jar))}`);
    for (const source of options.sources) {
      const dir = path.join(work, source.replace('/', '_'));
      const got = spawnSync('gh', ['release', 'download', '-R', source, '--pattern', 'patches-*.mpp', '-D', dir], { encoding: 'utf8' });
      const file = got.status === 0 ? newest(dir, '.mpp') : '';
      if (file) {
        bundles.set(source, file);
        console.log(`${source}: ${path.basename(file)}`);
      } else {
        untested += 1;
        console.log(`NOT TESTED  ${source}: download failed (${(got.stderr || got.error?.message || 'no .mpp in the release').trim()})`);
      }
    }
    const others = [...bundles.keys()].filter((name) => name !== 'tweakbox');
    for (const apk of options.apks) {
      console.log(`\n${path.basename(apk).slice(0, 60)}`);
      /** @type {Map<string, { applied: string[], failed: string[] }>} */
      const runs = new Map();
      /** @type {Set<string>} */
      const skipped = new Set();
      for (const [index, run] of planRuns(others).entries()) {
        if (run.bundles.some((name) => skipped.has(name))) continue;
        const blocked = run.needs.filter((name) => !runs.has(name));
        if (blocked.length) {
          untested += 1;
          console.log(`NOT TESTED  ${run.name}: needs ${blocked.join(', ')}`);
          continue;
        }
        const out = path.join(work, 'patched.apk');
        const json = path.join(work, 'result.json');
        fs.rmSync(json, { force: true });
        const args = ['-Xmx4g', '-jar', jar, 'patch', '--validate', '--continue-on-error', '--result-file', json, '--out', out];
        for (const name of run.bundles) args.push('--patches', /** @type {string} */ (bundles.get(name)));
        const ran = spawnSync('java', [...args, apk], { cwd: work, encoding: 'utf8', maxBuffer: 1 << 28 });
        const log = `${ran.stdout ?? ''}${ran.stderr ?? ''}`;
        const result = fs.existsSync(json) ? JSON.parse(fs.readFileSync(json, 'utf8')) : null;
        const withUs = run.bundles.includes('tweakbox');
        const parts = run.needs.map((name) => /** @type {{ applied: string[], failed: string[] }} */ (runs.get(name)));
        const applied = result?.appliedPatches ?? [];
        const failed = (result?.failedPatches ?? []).map((/** @type {{ name: string }} */ patch) => patch.name);
        // Our own patches must all work. A run without them only sets the baseline, unless nothing in it works.
        const problem = run.name === 'tweakbox alone' || !applied.length || (withUs && !failed.length && ran.status !== 0)
          ? problemOf(result, []) || (applied.length && ran.status === 0 ? '' : `exit ${ran.status}, ${applied.length} patches`)
          : withUs ? problemOf(result, parts) : '';
        fs.rmSync(out, { force: true });
        if (run.bundles.length === 1 && !withUs && result && failed.length > applied.length) {
          skipped.add(run.bundles[0]);
          unsupported.add(run.bundles[0]);
          console.log(`SKIPPED     ${run.bundles[0]}: ${failed.length} of its ${failed.length + applied.length} patches fail alone, so it does not support this version`);
          continue;
        }
        if (!problem) {
          runs.set(run.name, { applied, failed });
          const shared = /both change (\d+) places/.exec(log);
          console.log(`ok          ${run.name}: ${applied.length} patches${shared ? `, ${shared[1]} shared places` : ''}${failed.length ? `, their own failure: ${brief(failed)}` : ''}`);
          continue;
        }
        const combined = withUs && run.bundles.length > 1;
        if (combined) conflicts += 1;
        else untested += 1;
        console.log(`${combined ? 'CONFLICT   ' : 'FAILS ALONE'} ${run.name}: ${problem}`);
        if (options.keepLogs) {
          fs.mkdirSync(options.keepLogs, { recursive: true });
          fs.writeFileSync(path.join(options.keepLogs, `${path.basename(apk).slice(0, 40)}-${index}.log`), log);
        }
      }
    }
  } finally {
    clean();
  }
  console.log(`\n${conflicts ? `${conflicts} conflict(s)` : untested ? 'no conflict found, but not everything was tested' : 'no conflicts'}${unsupported.size ? `; not compared: ${[...unsupported].join(', ')}` : ''}; temporary files deleted`);
  return conflicts ? 1 : untested ? 2 : 0;
}

if (process.argv[1] && path.resolve(process.argv[1]) === fileURLToPath(import.meta.url)) {
  try {
    process.exitCode = main(process.argv.slice(2));
  } catch (error) {
    console.error(`check-sources: ${error instanceof Error ? error.message : error}`);
    process.exitCode = 2;
  }
}
