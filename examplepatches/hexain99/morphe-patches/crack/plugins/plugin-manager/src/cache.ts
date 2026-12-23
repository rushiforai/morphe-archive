// What a manifest's server said about caching it, kept so that asking again at every app open costs
// the server and the user as little as HTTP allows. The rules are not written here: they are those
// of the http-cache-semantics library (RFC 9111, RFC 5861), which decides from an answer's headers
// for how long it is fresh and which headers ask whether it changed. This file only fits the
// library to the manifest's request and to the index, where its record of an answer is stored.
//
// Two choices are made for the library:
//
// - The cache is the user's own (`shared: false`), so `private` and `s-maxage` mean what they do
//   in a browser.
// - There is no guessed freshness (`cacheHeuristic: 0`). A browser keeps an answer that has only
//   Last-Modified for a tenth of its age, which for a manifest unchanged for a year is a month
//   without updates. A plugin's author who wants fewer requests says so with Cache-Control.
import CachePolicy from 'http-cache-semantics';
import { isRecord } from '../../lib/util.ts';

/** The library's record of the answer the installed manifest came with, or null without one to keep. */
export type Cached = CachePolicy.CachePolicyObject | null;

const OPTIONS: CachePolicy.Options = { shared: false, cacheHeuristic: 0 };

/** The manifest's request, which carries no headers of its own. */
const requestOf = (url: string): CachePolicy.Request => ({ method: 'GET', url, headers: {} });

/** Whether a value is a record of this version of the library, which checks nothing else of it. */
const isPolicyObject = (value: unknown): value is CachePolicy.CachePolicyObject =>
  isRecord(value) && value.v === 1;

function policyOf(cached: unknown): CachePolicy | null {
  if (!isPolicyObject(cached)) {
    return null;
  }
  try {
    return CachePolicy.fromObject(cached);
  } catch {
    // Not a record of this library's version.
    return null;
  }
}

/** The record as the index holds it, or null for anything else. */
export function readCached(value: unknown): Cached {
  const policy = policyOf(value);
  return policy ? policy.toObject() : null;
}

/** Whether the manifest need not be asked for now. */
export function isFresh(url: string, cached: Cached): boolean {
  const policy = policyOf(cached);
  return policy != null && policy.satisfiesWithoutRevalidation(requestOf(url));
}

/** The headers that ask for the manifest only if it changed since the answer `cached` records. */
export function revalidationHeaders(url: string, cached: Cached): Record<string, string> {
  const policy = policyOf(cached);
  const headers: Record<string, string> = {};
  if (!policy) {
    return headers;
  }
  for (const [name, value] of Object.entries(policy.revalidationHeaders(requestOf(url)))) {
    if (typeof value === 'string') {
      headers[name] = value;
    }
  }
  return headers;
}

/** What to keep of the answer to a request for the manifest, a 200 or a 304, that was made with `cached`. */
export function cachedAfter(
  url: string,
  response: Pick<Awaited<ReturnType<typeof fetch>>, 'status' | 'headers'>,
  cached: Cached,
): Cached {
  const answer: CachePolicy.Response = { status: response.status, headers: {} };
  response.headers.forEach((value, name) => {
    answer.headers[name.toLowerCase()] = value;
  });
  const previous = policyOf(cached);
  if (!previous) {
    const policy = new CachePolicy(requestOf(url), answer, OPTIONS);
    return policy.storable() ? policy.toObject() : null;
  }
  const { policy, modified, matches } = previous.revalidatedPolicy(requestOf(url), answer);
  // A 304 that does not name the answer it confirms, as some servers send, has nothing to keep.
  if (!modified && !matches) {
    return cached;
  }
  return policy.storable() ? policy.toObject() : null;
}
