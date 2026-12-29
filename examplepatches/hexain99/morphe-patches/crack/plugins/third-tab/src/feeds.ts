// The feeds of every creator the user follows, merged into one list.
//
// Crack's server has no such list: GET /feeds takes one creator's userId and refuses a request
// without it. It gives a creator's posts in the order asked for, a page at a time, with a cursor to
// the next page. So a page of the merged list takes the first of the creators' next posts over and
// over, and reads on in a creator's feed when all of what was read of it is in the list.
import { statusOf } from '../../lib/crack-chat.ts';

/** The orders Crack's server gives posts in. */
export type Sort = 'createdAt.desc' | 'likeCount.desc';

/** A post, as far as the merge reads it. FeedItem reads the rest. */
export interface Feed {
  _id: string;
  createdAt: string;
  likeCount: number;
  writer: { wrtnUid: string };
}

interface FeedPage {
  feeds: ReadonlyArray<Feed>;
  totalCount: number;
  nextCursor: string | null;
}

interface FollowingPage {
  followings: ReadonlyArray<{ profile: { userId: string } }>;
  nextCursor: string | null;
}

/** Crack's API client, which resolves to the `data` of an answer. */
export interface CrackApi {
  get<Data>(path: string, options: { params: Record<string, unknown> }): Promise<Data>;
}

/** What is left of a creator's feed. */
interface Creator {
  userId: string;
  /** The posts that were read and are not in the list yet. */
  posts: ReadonlyArray<Feed>;
  /** Where the posts after those start, or null when there are none. */
  cursor: string | null;
}

/**
 * A page of the merged list. `feeds` is named as in Crack's own pages, since Crack's likes and polls
 * change the posts they find there: the first copy of a post in the list's pages. So it holds the
 * posts of `rest` too, after the page's own, and a post shows as its first copy (shownFeeds).
 */
export interface MergedPage {
  feeds: ReadonlyArray<Feed>;
  /** How many of `feeds`, from the start, are the page's own. */
  shown: number;
  /** How many posts the creators have in all. */
  totalCount: number;
  /** How many creators' feeds could not be read. */
  failed: number;
  /** The creators with posts after this page. */
  rest: ReadonlyArray<Creator>;
}

/** How many of the followed creators' feeds were read, or failed, for the first page. */
export interface Progress {
  done: number;
  total: number;
}

/** Posts in a page of the merged list, and creators in a page of the list of them, as in Crack's own. */
const PAGE = 20;
/**
 * Posts to read of each creator for the first page. Most creators have none in it, and a post is
 * often long: with 114 creators, reading 20 of each took 2.3 MB and reading 5 took 0.8 MB.
 */
const FIRST_READ = 5;
/** Requests at a time, as many as Android's HTTP client makes to one server. */
const PARALLEL = 5;

const COMES_BEFORE: Record<Sort, (a: Feed, b: Feed) => boolean> = {
  'createdAt.desc': (a, b) => a.createdAt > b.createdAt,
  'likeCount.desc': (a, b) => a.likeCount > b.likeCount,
};

/** Whether Crack's API found nothing at the address, as for the feed of a creator who left. */
const isNotFound = (error: unknown) => statusOf(error) === 404;

async function followedUsers(api: CrackApi, profileId: string): Promise<Array<string>> {
  const users = new Set<string>();
  let cursor: string | null | undefined;
  do {
    const page: FollowingPage = await api.get(`/profiles/${profileId}/followings`, {
      params: { cursor, limit: PAGE },
    });
    page.followings.forEach(({ profile }) => users.add(profile.userId));
    cursor = page.nextCursor;
  } while (cursor);
  return [...users];
}

const readFeed = (
  api: CrackApi,
  params: { userId: string; sort: Sort; limit: number; cursor?: string },
): Promise<FeedPage> => api.get('/feeds', { params });

/**
 * The page that starts with the first of the creators' next posts. A creator whose feed cannot be
 * read on ends with the posts read so far, unless `onError` throws. It is not called for one who left.
 */
async function merge(
  api: CrackApi,
  sort: Sort,
  creators: ReadonlyArray<Creator>,
  onError: (error: unknown) => void,
): Promise<Pick<MergedPage, 'feeds' | 'shown' | 'rest'>> {
  const readOn = async (creator: Creator): Promise<Creator> => {
    const { userId, posts, cursor } = creator;
    if (posts.length || cursor === null) {
      return creator;
    }
    try {
      const page = await readFeed(api, { userId, sort, limit: PAGE, cursor });
      return { userId, posts: page.feeds, cursor: page.nextCursor };
    } catch (error) {
      if (!isNotFound(error)) {
        onError(error);
      }
      return { userId, posts, cursor: null };
    }
  };

  const feeds: Array<Feed> = [];
  let rest = creators.filter(({ posts }) => posts.length);
  while (rest.length && feeds.length < PAGE) {
    const next = rest.reduce((first, each) =>
      COMES_BEFORE[sort](each.posts[0], first.posts[0]) ? each : first,
    );
    feeds.push(next.posts[0]);
    // Read before the next post is taken, which may be this creator's too.
    const left = await readOn({ ...next, posts: next.posts.slice(1) });
    rest = rest.flatMap((each) => (each !== next ? [each] : left.posts.length ? [left] : []));
  }
  return {
    feeds: [...feeds, ...rest.flatMap(({ posts }) => posts)],
    shown: feeds.length,
    rest,
  };
}

/** The posts to show of the list's pages, as Crack last changed them. */
export function shownFeeds(pages: ReadonlyArray<MergedPage>): Array<Feed> {
  const first = new Map<string, Feed>();
  for (const feed of pages.flatMap(({ feeds }) => feeds)) {
    if (!first.has(feed._id)) {
      first.set(feed._id, feed);
    }
  }
  return pages.flatMap(({ feeds, shown }) =>
    feeds.slice(0, shown).map((feed) => first.get(feed._id) ?? feed),
  );
}

/**
 * The first page of the merged feeds of the creators a profile follows. Rejects when none could be
 * read. Calls `onProgress` once it knows the creators, and after each one's feed.
 */
export async function firstPage(
  api: CrackApi,
  profileId: string,
  sort: Sort,
  onProgress: (progress: Progress) => void,
): Promise<MergedPage> {
  const users = await followedUsers(api, profileId);
  const creators: Array<Creator> = [];
  const errors: Array<unknown> = [];
  let totalCount = 0;
  let done = 0;
  onProgress({ done, total: users.length });

  const waiting = [...users];
  async function readWaiting() {
    for (let userId = waiting.shift(); userId !== undefined; userId = waiting.shift()) {
      try {
        const page = await readFeed(api, { userId, sort, limit: FIRST_READ });
        creators.push({ userId, posts: page.feeds, cursor: page.nextCursor });
        totalCount += page.totalCount;
      } catch (error) {
        if (!isNotFound(error)) {
          errors.push(error);
        }
      }
      done++;
      onProgress({ done, total: users.length });
    }
  }
  await Promise.all(Array.from({ length: PARALLEL }, readWaiting));
  if (errors.length && !creators.length) {
    throw errors[0];
  }
  const page = await merge(api, sort, creators, (error) => errors.push(error));
  return { ...page, totalCount, failed: errors.length };
}

/** The page after `page`. Rejects when a creator's feed cannot be read on, so that it can be tried again. */
export async function pageAfter(
  api: CrackApi,
  { rest, totalCount, failed }: MergedPage,
  sort: Sort,
): Promise<MergedPage> {
  const page = await merge(api, sort, rest, (error) => {
    throw error;
  });
  return { ...page, totalCount, failed };
}
