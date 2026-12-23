// A URL plugin's manifest: the JSON file its URL names. It says what the plugin is and, per Hermes
// bytecode version, where the plugin's bytecode is and which SHA-256 it has, so that the user
// approves exact bytes before any code reaches the device.
//
//   {
//     "palacePlugin": 1,
//     "id": "hello-crack",
//     "name": "Hello Crack",
//     "version": "1.2.0",
//     "description": "Greets you in every story chat.",
//     "homepage": "https://example.com/hello-crack",
//     "requires": ["ai"],
//     "builds": [{ "hermes": 96, "url": "hello-crack-96.hbc", "sha256": "<64 hex digits>", "size": 48211 }]
//   }
//
// `description`, `homepage`, `requires`, and a build's `size` are optional. A build's `url` may be
// relative to the manifest's. `requires` lists plugins of the build that the plugin reaches with
// palace.plugins.use.

import resolveUri from '@jridgewell/resolve-uri';
import * as v from 'valibot';
import { isRecord } from '../../lib/util.ts';

/** The manifest format this build reads. */
const FORMAT = 1;
/** Plugin IDs that are directories of the loader under files/crack-inject/, where a plugin keeps its data under its ID. */
const RESERVED_IDS = new Set(['preloads', 'url-plugins']);

export function isHttps(url: string): boolean {
  return /^https:\/\/[^/?#\s]+/.test(url);
}

/** The host of an https URL, as the user is shown where a plugin comes from. */
export function hostOf(url: string): string {
  const match = /^https:\/\/([^/?#]+)/.exec(url);
  return match ? match[1] : url;
}

/** What fails with an issue whose message the user can read. */
type Entry = v.ObjectEntries[string] & { message?: unknown };

/**
 * An object of the entries' types, whose missing key fails with the message its schema gives a bad
 * value (Valibot's object gives its own), and which is not an array (Valibot's object takes one).
 */
function object<E extends Record<string, Entry>>(entries: E, message: string) {
  return v.pipe(
    v.custom<Record<string, unknown>>(isRecord, message),
    v.object(entries, (issue) => {
      const entry = entries[String(issue.path?.[0].key)] as Entry | undefined;
      return typeof entry?.message === 'string' ? entry.message : message;
    }),
  );
}

/** A text that is not blank, trimmed. */
function text(key: string) {
  const message = `매니페스트의 ${key} 값이 올바르지 않음.`;
  return v.pipe(v.string(message), v.trim(), v.nonEmpty(message));
}

/** A text the manifest may leave out or set to null, which reads as ''. */
function optionalText(key: string) {
  // A default of null runs the schema on a missing key, which a default of undefined would skip.
  return v.optional(
    v.pipe(
      v.nullable(text(key)),
      v.transform((value) => value ?? ''),
    ),
    null,
  );
}

function manifestSchema(manifestUrl: string) {
  const hermes = '매니페스트의 builds[].hermes 값이 올바르지 않음.';
  const requires = '매니페스트의 requires 값이 올바르지 않음.';
  const noBuilds = '매니페스트에 builds가 없음.';
  const build = object(
    {
      /** The Hermes bytecode version of the file. */
      hermes: v.pipe(v.number(hermes), v.integer(hermes)),
      sha256: v.pipe(
        text('sha256'),
        v.toLowerCase(),
        v.regex(/^[0-9a-f]{64}$/, '매니페스트의 builds[].sha256 값이 SHA-256이 아님.'),
      ),
      url: v.pipe(
        text('url'),
        // Hermes has no URL class that resolves a URL relative to another.
        v.transform((url) => resolveUri(url, manifestUrl)),
        v.check(isHttps, '플러그인 파일의 주소가 https가 아님.'),
      ),
      size: v.fallback(v.optional(v.pipe(v.number(), v.minValue(0))), undefined),
    },
    '매니페스트의 builds 값이 올바르지 않음.',
  );
  return object(
    {
      palacePlugin: v.literal(FORMAT, '이 앱이 읽을 수 없는 매니페스트 형식임 (palacePlugin).'),
      id: v.pipe(
        text('id'),
        v.check(
          (id) => /^[a-z0-9][a-z0-9-]{0,63}$/.test(id) && !RESERVED_IDS.has(id),
          (issue) => `사용할 수 없는 플러그인 ID: ${issue.input}`,
        ),
      ),
      requires: v.nullish(v.array(v.string(requires), requires), []),
      builds: v.pipe(v.array(build, noBuilds), v.nonEmpty(noBuilds)),
      // Shown as a link, so only one that the browser opens over https.
      homepage: v.pipe(
        optionalText('homepage'),
        v.transform((url) => (isHttps(url) ? url : '')),
      ),
      name: text('name'),
      version: text('version'),
      description: optionalText('description'),
    },
    '플러그인 매니페스트가 아님.',
  );
}

export type Manifest = v.InferOutput<ReturnType<typeof manifestSchema>>;
export type Build = Manifest['builds'][number];

/** Reads a manifest fetched from `manifestUrl`. Throws an Error whose message the user can read. */
export function readManifest(value: unknown, manifestUrl: string): Manifest {
  // safeParse, because parse would bring Valibot's error class, which Hermes cannot run, into the bundle.
  const result = v.safeParse(manifestSchema(manifestUrl), value, { abortEarly: true });
  if (!result.success) {
    throw new Error(result.issues[0].message);
  }
  return result.output;
}
