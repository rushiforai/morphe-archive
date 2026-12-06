// What Morphe Manager shows for an update: the release's notes, and after them the notes of the
// earlier releases of the same minor version. Someone going from 1.6.2 straight to 1.7.1 sees
// what 1.7.0 brought, not only the one fix in 1.7.1.
//
// Runs in semantic-release's prepare step after @MorpheApp/changelog, which wrote the new notes
// to CHANGELOG.md and to patches-bundle.json's description. Only the description gets the
// earlier notes: CHANGELOG.md (and the in-app changelog built from it) keeps each change once.
//
//   node .github/scripts/bundle-notes.mjs 1.7.1   prints what the description would be

import { readFileSync, writeFileSync } from 'node:fs';

const HEADING = /^#{1,2} \[?(\d+)\.(\d+)\.(\d+)(-[^\]\s]*)?\]?/;

/** CHANGELOG.md's sections, newest first: {version, major, minor, patch, pre, text}. */
export function sections(changelog) {
    const out = [];
    let current = null;
    for (const line of changelog.split('\n')) {
        const h = HEADING.exec(line);
        if (h) {
            current = {
                version: `${h[1]}.${h[2]}.${h[3]}${h[4] || ''}`,
                major: Number(h[1]), minor: Number(h[2]), patch: Number(h[3]), pre: Boolean(h[4]),
                lines: [line],
            };
            out.push(current);
        } else if (current) {
            current.lines.push(line);
        }
    }
    return out.map(({ lines, ...s }) => ({ ...s, text: lines.join('\n').trim() }));
}

/**
 * The notes for {@code version} with the earlier releases (not pre-releases) of its minor version
 * after them, newest first: 1.7.2 gets 1.7.1 and 1.7.0, 1.7.1-dev.3 gets 1.7.0, 1.8.0 nothing.
 */
export function withEarlier(version, notes, changelog) {
    const v = HEADING.exec(`## ${version}`);
    if (!v) return notes.trim();
    const [major, minor, patch] = [Number(v[1]), Number(v[2]), Number(v[3])];
    const earlier = sections(changelog).filter((s) => !s.pre && s.major === major && s.minor === minor &&
        s.patch < patch);
    return [notes.trim(), ...earlier.map((s) => s.text)].join('\n\n');
}

export async function prepare(pluginConfig, context) {
    const { version, notes } = context.nextRelease;
    const path = pluginConfig.path || 'patches-bundle.json';
    const bundle = JSON.parse(readFileSync(path, 'utf8'));
    const description = withEarlier(version, notes || '', readFileSync('CHANGELOG.md', 'utf8'));
    if (description === (notes || '').trim()) return;
    bundle.description = description;
    writeFileSync(path, JSON.stringify(bundle, null, 2) + '\n');
    context.logger.log('Added the earlier %s.%s releases to the notes in %s', version.split('.')[0],
        version.split('.')[1], path);
}

if (import.meta.url === `file://${process.argv[1]}` && process.argv[2]) {
    const changelog = readFileSync('CHANGELOG.md', 'utf8');
    const own = sections(changelog).find((s) => s.version === process.argv[2]);
    console.log(withEarlier(process.argv[2], own ? own.text : `## ${process.argv[2]}`, changelog));
}
