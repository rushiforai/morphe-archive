import { appendFileSync } from 'node:fs';
import release, { getLogger, resolveConfig, resolveEnvCi } from '@semantic-release/core';
import { SupersededRelease } from './release-bundle.mjs';

export function requireReleaseJob(env) {
  if (env.GITHUB_ACTIONS !== 'true' || !['push', 'workflow_dispatch'].includes(env.GITHUB_EVENT_NAME)
      || !['refs/heads/main', 'refs/heads/dev'].includes(env.GITHUB_REF)
      || !env.GITHUB_REPOSITORY || !env.GITHUB_OUTPUT || !env.GITHUB_TOKEN) {
    throw new Error('Releases require the authorized main or dev workflow');
  }
}

export async function loadRelease(context, overrides = {}) {
  const logger = getLogger(context);
  const { options, plugins } = await resolveConfig({ ...context, logger }, overrides, { buildPlugins: true });
  return { context: { ...context, logger, options }, plugins };
}

if (import.meta.main) {
  const { env, stdout, stderr } = process;
  requireReleaseJob(env);
  const cwd = process.cwd();
  const envCi = resolveEnvCi({ cwd, env });
  if (envCi.isPr || 'refs/heads/' + envCi.branch !== env.GITHUB_REF) {
    throw new Error('Release branch does not match the workflow ref');
  }
  await release(await loadRelease({ cwd, env, stdout, stderr, envCi })).catch(error => {
    if (!(error instanceof SupersededRelease)) throw error;
    stdout.write('::notice::' + error.message + '\n');
    appendFileSync(env.GITHUB_OUTPUT, 'superseded=true\n');
  });
}
