// The release notes, as @semantic-release/release-notes-generator writes them, with every change
// labelled with its app: "* **Instagram - Mascot:** ..." for a commit scoped "Mascot", and
// "* **Instagram:** ..." for one with no scope. The app comes from the files the commit changed;
// a change to several apps is listed once under each.
//
// Morphe Manager only marks an app for update when the changelog names it, so this keeps a
// release from going unnoticed even when a commit's scope (checked by app-scope.mjs) slipped
// through, and labels the history from before that check.

import * as generator from '@semantic-release/release-notes-generator';
import { APPS, appOfScope, appsOfCommit } from './app-scope.mjs';

const BULLET = /^\* (?:\*\*([^*]+?):\*\* )?(.*)$/;
const HASH = /\/commit\/([0-9a-f]{40})\)/;

/** The notes with each change labelled with its app. */
export function label(notes, appsOf = appsOfCommit) {
    let changed = 0;
    const lines = [];
    for (const line of notes.split('\n')) {
        const bullet = BULLET.exec(line);
        const hash = bullet && HASH.exec(line);
        if (!hash || appOfScope(bullet[1])) {
            lines.push(line);
            continue;
        }
        let apps;
        try {
            apps = [...appsOf(hash[1])];
        } catch {
            apps = [];
        }
        if (!apps.length) {
            lines.push(line);
            continue;
        }
        const order = Object.values(APPS);
        apps.sort((a, b) => order.indexOf(a) - order.indexOf(b));
        for (const app of apps) {
            const scope = bullet[1] ? `${app} - ${bullet[1]}` : app;
            lines.push(`* **${scope}:** ${bullet[2]}`);
        }
        changed++;
    }
    return { notes: lines.join('\n'), changed };
}

export async function generateNotes(pluginConfig, context) {
    const notes = await generator.generateNotes(pluginConfig, context);
    const { notes: labelled, changed } = label(notes);
    if (changed) context.logger.log('Labelled %d change(s) in the release notes with their app', changed);
    return labelled;
}
