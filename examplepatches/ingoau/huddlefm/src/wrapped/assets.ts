// Everything a Wrapped page embeds: pictures, fonts and the people's names Slack knows.
// Downloads are cached on disk, so a rebuild doesn't fetch the same art twice.
import { mkdirSync } from "node:fs";
import { rename, unlink } from "node:fs/promises";
import { join } from "node:path";
import { assertPublicUrl } from "../public-proxy.ts";
import type { Person, Profile } from "./stats.ts";

export type Download = { body: Uint8Array; type: string };
export type Fetcher = (url: string) => Promise<Download | undefined>;
export type ProfileResolver = (userId: string) => Promise<Profile | undefined>;

const USER_AGENT =
  "Mozilla/5.0 (X11; Linux x86_64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/130.0 Safari/537.36";

const FAILURE_TTL_MS = 5 * 60_000;
const MAX_ASSET_BYTES = 5 * 1024 * 1024;
const MAX_REDIRECTS = 3;
const ALLOWED_IMAGE_TYPES = /^image\/(png|jpe?g|webp|gif|avif)$/i;
const SLACK_USER_ID = /^[UW][A-Z0-9]{6,}$/;

async function readBounded(response: Response, limit: number) {
  const declared = Number(response.headers.get("content-length") ?? 0);
  if (declared > limit) return undefined;
  const reader = response.body?.getReader();
  if (!reader) return undefined;
  const chunks: Uint8Array[] = [];
  let total = 0;
  try {
    while (true) {
      const { done, value } = await reader.read();
      if (done) break;
      total += value.byteLength;
      if (total > limit) {
        await reader.cancel().catch(() => {});
        return undefined;
      }
      chunks.push(value);
    }
  } catch {
    return undefined;
  }
  const out = new Uint8Array(total);
  let offset = 0;
  for (const chunk of chunks) {
    out.set(chunk, offset);
    offset += chunk.byteLength;
  }
  return out;
}

// Only through the public network proxy, which connects to the address it
// checked: fetching directly would resolve the name again after the check, and
// a name that then answers with a private address reaches the host's network.
async function fetchPublic(
  url: string,
  proxy: string,
): Promise<Download | undefined> {
  let current = url;
  for (let hop = 0; hop <= MAX_REDIRECTS; hop++) {
    const parsed = URL.parse(current);
    if (!parsed) return undefined;
    await assertPublicUrl(parsed);
    const response = await fetch(parsed.href, {
      proxy,
      headers: { "User-Agent": USER_AGENT },
      redirect: "manual",
      signal: AbortSignal.timeout(20_000),
    });
    if (
      response.status >= 300 &&
      response.status < 400 &&
      response.headers.has("location")
    ) {
      const next = URL.parse(response.headers.get("location")!, parsed.href);
      if (!next) return undefined;
      current = next.href;
      continue;
    }
    if (!response.ok) return undefined;
    const type = response.headers.get("content-type") ?? "";
    if (!type) return undefined;
    const body = await readBounded(response, MAX_ASSET_BYTES);
    if (!body?.length) return undefined;
    return { body, type };
  }
  return undefined;
}

/**
 * Fetches public assets through a cache directory. Successful downloads stay on
 * disk; failed ones are remembered briefly in memory so a missing picture
 * doesn't hammer the host while a transient network error still recovers.
 * Nothing is fetched while `proxy` has no public network proxy to give.
 */
export function cachedFetcher(
  dir: string,
  proxy: () => string | undefined,
): Fetcher {
  mkdirSync(dir, { recursive: true });
  const inFlight = new Map<string, Promise<Download | undefined>>();
  const failedAt = new Map<string, number>();

  const load = async (url: string): Promise<Download | undefined> => {
    const key = new Bun.CryptoHasher("sha1").update(url).digest("hex");
    const bodyPath = join(dir, key);
    const typePath = join(dir, `${key}.type`);
    const bodyFile = Bun.file(bodyPath);
    const typeFile = Bun.file(typePath);
    if (await typeFile.exists()) {
      const type = await typeFile.text();
      if (type && (await bodyFile.exists())) {
        return { body: new Uint8Array(await bodyFile.arrayBuffer()), type };
      }
    }
    const proxyUrl = proxy();
    if (!proxyUrl) return undefined;
    const failed = failedAt.get(url);
    if (failed !== undefined && Date.now() - failed < FAILURE_TTL_MS) {
      return undefined;
    }

    let result: Download | undefined;
    try {
      result = await fetchPublic(url, proxyUrl);
    } catch {
      // Missing or disallowed art is fine: the page prints a plain block instead.
    }
    if (!result) {
      failedAt.set(url, Date.now());
      return undefined;
    }
    failedAt.delete(url);
    const suffix = `.${process.pid}.${Math.random().toString(36).slice(2)}.tmp`;
    const bodyTmp = bodyPath + suffix;
    const typeTmp = typePath + suffix;
    try {
      await Bun.write(bodyTmp, result.body);
      await rename(bodyTmp, bodyPath);
      await Bun.write(typeTmp, result.type);
      await rename(typeTmp, typePath);
    } catch {
      await unlink(bodyTmp).catch(() => {});
      await unlink(typeTmp).catch(() => {});
    }
    return result;
  };

  return (url) => {
    const pending = inFlight.get(url);
    if (pending) return pending;
    const task = load(url).finally(() => inFlight.delete(url));
    inFlight.set(url, task);
    return task;
  };
}

/** Asks for smaller copies of YouTube and Slack art than the full-size URLs in the data. */
function smaller(url: string, px: number) {
  let out = url.replace(/=w\d+-h\d+/, `=w${px}-h${px}`);
  if (px <= 200) out = out.replace("_512.", "_192.");
  return out;
}

/** Each picture is stored once as a CSS class, so the two ink layers of a duotone share one copy. */
export class Images {
  private readonly rules = new Map<string, string>();

  constructor(private readonly fetcher: Fetcher) {}

  async avatar(person: Pick<Person, "avatar">, px = 320) {
    return person.avatar ? this.remote(person.avatar, px) : undefined;
  }

  async remote(url: string | undefined, px = 320) {
    if (!url) return undefined;
    const download = await this.fetcher(smaller(url, px));
    const mime = download?.type.split(";")[0]?.trim().toLowerCase() ?? "";
    if (!download?.body.length || !ALLOWED_IMAGE_TYPES.test(mime))
      return undefined;
    return this.rule(url + px, mime, download.body);
  }

  private rule(key: string, type: string, body: Uint8Array) {
    const name =
      "im" + new Bun.CryptoHasher("sha1").update(key).digest("hex").slice(0, 8);
    if (!this.rules.has(name))
      this.rules.set(
        name,
        `.${name}{background-image:url(data:${type};base64,${Buffer.from(body).toString("base64")})}`,
      );
    return name;
  }

  css() {
    return [...this.rules.values()].join("\n");
  }
}

function collectPeople(node: unknown, people: Person[]) {
  if (Array.isArray(node)) {
    for (const item of node) collectPeople(item, people);
    return;
  }
  if (!node || typeof node !== "object") return;
  const candidate = node as Partial<Person>;
  if (
    typeof candidate.id === "string" &&
    typeof candidate.name === "string" &&
    typeof candidate.realName === "string"
  ) {
    people.push(candidate as Person);
  }
  for (const value of Object.values(node)) collectPeople(value, people);
}

/** Fills in display names, real names and avatars from Slack for everyone mentioned on the page. */
export async function fillProfiles(
  node: unknown,
  resolveProfile?: ProfileResolver,
): Promise<void> {
  const people: Person[] = [];
  collectPeople(node, people);
  const ids = [
    ...new Set(
      people.map((person) => person.id).filter((id) => SLACK_USER_ID.test(id)),
    ),
  ];
  const resolved = new Map<string, Profile | undefined>();
  if (resolveProfile && ids.length) {
    await Promise.all(
      ids.map(async (id) => {
        try {
          resolved.set(id, await resolveProfile(id));
        } catch {
          resolved.set(id, undefined);
        }
      }),
    );
  }
  for (const person of people) {
    const profile = resolved.get(person.id);
    if (profile) {
      if (profile.name) person.name = profile.name;
      if (profile.realName) person.realName = profile.realName;
      else if (profile.name && person.realName === person.id)
        person.realName = profile.name;
      if (profile.avatar) person.avatar = profile.avatar;
    }
    if (!person.name || person.name === person.id) person.name = "Someone";
    if (!person.realName || person.realName === person.id)
      person.realName = person.name;
  }
}

/**
 * Archivo (with its width axis) for everything, plus Noto Sans JP cut down to exactly the
 * non-Latin characters this page uses, all inlined so the file works offline.
 */
export async function fontCss(texts: string[], fetcher: Fetcher) {
  const out: string[] = [];
  const archivo = await fetcher(
    "https://fonts.googleapis.com/css2?family=Archivo:wdth,wght@62..125,100..900&display=swap",
  );
  if (archivo) {
    const css = new TextDecoder().decode(archivo.body);
    for (const subset of ["latin-ext", "latin"]) {
      const block = new RegExp(
        `/\\* ${subset} \\*/[^}]*?unicode-range: ([^;]*);`,
        "s",
      ).exec(css);
      const url = block && /url\(([^)]+)\)/.exec(block[0])?.[1];
      const font = url ? await fetcher(url) : undefined;
      if (block && font)
        out.push(
          `@font-face{font-family:'Archivo';font-style:normal;font-weight:100 900;font-stretch:62% 125%;` +
            `src:url(data:font/woff2;base64,${Buffer.from(font.body).toString("base64")}) format('woff2');` +
            `unicode-range:${block[1]}}`,
        );
    }
  }
  const wide = [
    ...new Set(
      [...texts.join("")].filter((c) => {
        const cp = c.codePointAt(0)!;
        return cp > 0x24f && cp < 0x10000;
      }),
    ),
  ]
    .sort()
    .slice(0, 1500);
  if (wide.length) {
    const css = await fetcher(
      `https://fonts.googleapis.com/css2?family=Noto+Sans+JP:wght@500;800&text=${encodeURIComponent(wide.join(""))}`,
    );
    for (const [, weight, url] of new TextDecoder()
      .decode(css?.body ?? new Uint8Array())
      .matchAll(/font-weight: (\d+);[^}]*?url\(([^)]+)\)/gs)) {
      const font = await fetcher(url!);
      if (font)
        out.push(
          `@font-face{font-family:'Noto JP';font-weight:${weight};` +
            `src:url(data:font/woff2;base64,${Buffer.from(font.body).toString("base64")}) format('woff2')}`,
        );
    }
  }
  return out.join("\n");
}
