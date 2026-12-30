#!/usr/bin/env node
// The next release, before anything is built: the version semantic-release would publish, set in
// gradle.properties, and its notes at the top of CHANGELOG.md, as Instagram's in-app changelog is
// built from that. Prints version=<version> for $GITHUB_OUTPUT, empty when there is nothing to
// release. Publishes nothing: the release job of release.yml does, with the bundle built from this.
//
//   npm ci && node .github/scripts/next-release.mjs

import { appendFileSync, readFileSync, writeFileSync } from 'node:fs';

/** gradle.properties with its version set to [version]. */
export function withVersion(properties, version) {
    const line = /^version *=.*$/m;
    if (!line.test(properties)) throw new Error('No version in gradle.properties');
    return properties.replace(line, `version = ${version}`);
}

async function main() {
    const { default: semanticRelease } = await import('semantic-release');
    const changelog = await import('@MorpheApp/changelog');
    // Its log goes to stderr: stdout is only the result.
    const result = await semanticRelease({ dryRun: true }, { stdout: process.stderr, stderr: process.stderr });
    const version = result ? result.nextRelease.version : '';
    if (version) {
        // The same plugin that writes it at the release, without patches-bundle.json.
        await changelog.prepare({ releaseJson: { enabled: false } }, {
            cwd: process.cwd(), nextRelease: result.nextRelease, options: {}, logger: { log: console.error },
        });
        writeFileSync('gradle.properties', withVersion(readFileSync('gradle.properties', 'utf8'), version));
    }
    console.log(`version=${version}`);
    if (process.env.GITHUB_OUTPUT) appendFileSync(process.env.GITHUB_OUTPUT, `version=${version}\n`);
}

if (import.meta.url === `file://${process.argv[1]}`) await main();
