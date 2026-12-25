// The 피드 tab: the posts of every creator the user follows, looking as a creator's own 피드 tab does.
//
// In Crack:
//   - FeedList (module 8499) is the 피드 tab of a creator's page: a FlatList of FeedItems under a
//     SortView titled 게시글.
//   - FeedItem (module 8502) is a post's card, with its likes, comments, poll, and menu. It loads with
//     the first creator's page the user opens, so findFeedItem may have to load it.
//   - A card that links to a story or character counts as seen while it is on screen, which it can do
//     only inside an ImpressionTrackingProvider (module 4216) that follows the list's scrolling.
//   - A like or a vote changes the post in every react-query list whose key starts with 'getFeeds'
//     (useFeedLike, module 6803, and useFeedPollVote, module 6784), so this list has such a key.
//   - A like on a post's own screen also has every such list on screen read again. That would ask
//     for every creator's feed, so this list is a disabled query, which react-query leaves out, and
//     reads only when the tab says so.
import type { useInfiniteQuery } from '@tanstack/react-query';
import type { RefObject } from 'react';
import type { FlatList, FlatListProps } from 'react-native';
import { crack, crackIcon, findDesignSystem } from '../../lib/crack.ts';
import { Spinner } from '../../lib/kit.tsx';
import { crackExport } from '../../lib/modules.ts';
import {
  cloneElement,
  h,
  isFunctionComponent,
  native,
  replaceElement,
  useEffect,
  useMemo,
  useRef,
  useState,
  useSyncExternalStore,
} from '../../lib/react.ts';
import type { Component, Node } from '../../lib/react.ts';
import type { Navigation } from '../../lib/screen.tsx';
import { errorMessage } from '../../lib/util.ts';
import { firstPage, pageAfter } from './feeds.ts';
import type { CrackApi, Feed, MergedPage, Progress, Sort } from './feeds.ts';
import { useTabBarHeight } from './tab.tsx';
import type { Tab, TabProps } from './tab.tsx';

const TITLE = '피드';
/** How old the list may be when the user comes to the tab before it is read again. */
const MAX_AGE_MS = 10 * 60 * 1000;

interface SortType {
  name: string;
  value: Sort;
}

/** As in a creator's page. */
const SORTS: ReadonlyArray<SortType> = [
  { name: '최신순', value: 'createdAt.desc' },
  { name: '좋아요 많은 순', value: 'likeCount.desc' },
];

type UseScrollTarget = (target: { isAtTop: () => boolean; scrollToTop: () => void }) => void;

type ListRef = RefObject<FlatList<Feed> | null>;

type ListEvents = Required<FlatListProps<Feed>>;

interface ImpressionTracking {
  ImpressionTrackingProvider: Component<{ scrollRef: ListRef; children?: Node }>;
  useImpressionTrackingContext: () => {
    handleContentSizeChange: ListEvents['onContentSizeChange'];
    handleLayout: ListEvents['onLayout'];
    handleScroll: ListEvents['onScroll'];
  };
}

type FeedItem = Component<{ feed: Feed; isContentOwner: boolean }>;

type SortView = Component<{
  title: string;
  countUnit: string;
  totalCount: number;
  currentSort: SortType;
  sortTypes: ReadonlyArray<SortType>;
  onChangeSort: (sort: SortType) => void;
  pt: number;
  pb: number;
}>;

const FeedIcon = crackIcon('documentFill');

function lookup<Exports>(...props: Array<string>): Exports | undefined {
  return palace.modules.lookupModule(palace.modules.withProps<Exports>(...props))[0];
}

let feedItem: FeedItem | undefined;

/**
 * Crack's FeedItem, or undefined when this version of Crack has none that can be found. Until a
 * creator's page has loaded it, this loads it, by the parts it is made of. Those load with the
 * screen of a single post, which Crack's navigator lists.
 */
function findFeedItem(): FeedItem | undefined {
  if (!feedItem) {
    const { loadDependent, lookupModule, withName } = palace.modules;
    const named = withName<FeedItem>('FeedItem');
    [feedItem] = lookupModule(named);
    if (!feedItem) {
      const parts = ['FeedView', 'usePressFeedMore', 'useFeedLike'].flatMap(
        (name) => lookupModule(withName(name))[1] ?? [],
      );
      if (parts.length === 3) {
        [feedItem] = loadDependent(parts, named);
      }
    }
  }
  return feedItem;
}

/** What the tab needs of Crack, or undefined when this version of Crack lacks some of it. */
function findParts() {
  const query = lookup<{ useInfiniteQuery: typeof useInfiniteQuery }>(
    'useInfiniteQuery',
    'useQueryClient',
  );
  const profile = lookup<{
    useUserProfileStore: <T>(select: (state: { userProfile: { _id: string } | null }) => T) => T;
  }>('useUserProfileStore');
  const layout = lookup<{ ScreenLayout: Component<{ bottomInset: boolean; children?: Node }> }>(
    'ScreenLayout',
  );
  const design = findDesignSystem();
  const reselect = lookup<{ useTabReselectScrollTarget: UseScrollTarget }>(
    'useTabReselectScrollTarget',
    'scrollNodeToTop',
  );
  const impressions = lookup<ImpressionTracking>(
    'ImpressionTrackingProvider',
    'useImpressionTrackingContext',
  );
  const api = crackExport<{ Crack: CrackApi }>('ApiInstance');
  const [SortView] = palace.modules.lookupModule(palace.modules.withName<SortView>('SortView'));
  const FeedItem = findFeedItem();
  if (
    !query ||
    !profile ||
    !layout ||
    !design ||
    !reselect ||
    !impressions ||
    !api ||
    !SortView ||
    !isFunctionComponent<{ feed: Feed; isContentOwner: boolean }>(FeedItem)
  ) {
    return undefined;
  }
  return {
    useInfiniteQuery: query.useInfiniteQuery,
    useUserProfileStore: profile.useUserProfileStore,
    useScrollTarget: reselect.useTabReselectScrollTarget,
    ImpressionTrackingProvider: impressions.ImpressionTrackingProvider,
    useImpressionTracking: impressions.useImpressionTrackingContext,
    ScreenLayout: layout.ScreenLayout,
    NavigationHeader: design.NavigationHeader,
    api: api.Crack,
    SortView,
    FeedItem,
  };
}

type Parts = NonNullable<ReturnType<typeof findParts>>;

/**
 * A post's card as a creator's page draws it, except that its top, with the creator's picture and
 * name, opens the creator's page. In a creator's page it opens the post, as the rest of the card does.
 */
function Card(props: { FeedItem: Parts['FeedItem']; feed: Feed; navigation: Navigation }): Node {
  const { FeedItem, feed, navigation } = props;
  const card = FeedItem({ feed, isContentOwner: true });
  return useMemo(
    () =>
      replaceElement(
        card,
        (element) => 'onPressProfile' in element.props,
        (view) =>
          cloneElement(view, {
            onPressProfile: () =>
              navigation.navigate('UserProfileScreen', { wrtnUid: feed.writer.wrtnUid }),
          }),
      ) ?? card,
    [card],
  );
}

/** What the list says in place of posts, with a button that tries again after an error. */
function Notice(props: { text: string; onRetry?: () => void }) {
  const { Button, Typo, View } = crack();
  return (
    <View items="center" justify="center" gap={12} pv={40}>
      <Typo size="base" weight="semibold" fontColor="lineGray1" style={{ textAlign: 'center' }}>
        {props.text}
      </Typo>
      {props.onRetry ? (
        <Button label="다시 시도" variant="outline" size="default" onPress={props.onRetry} />
      ) : null}
    </View>
  );
}

function Loading() {
  const { View } = crack();
  return (
    <View items="center" pv={40}>
      <Spinner />
    </View>
  );
}

/**
 * How far the first page of each order has been read. It is kept out of the screen's state, since it
 * changes with every creator and the screen would draw all of its posts again each time.
 */
const progress = new Map<Sort, Progress>();
const listeners = new Set<() => void>();

function subscribe(listener: () => void): PalaceUndo {
  listeners.add(listener);
  return () => void listeners.delete(listener);
}

function showProgress(sort: Sort, step?: Progress) {
  if (step) {
    progress.set(sort, step);
  } else {
    progress.delete(sort);
  }
  listeners.forEach((listener) => listener());
}

function LoadingProgress({ sort }: { sort: Sort }) {
  const { Progress, Typo, View } = crack();
  const step = useSyncExternalStore(subscribe, () => progress.get(sort));
  return (
    <View items="center" gap={12} pv={12}>
      <Typo size="sm" fontColor="mutedForeground">
        {step
          ? `제작자 ${step.total}명 중 ${step.done}명의 피드를 불러왔어요`
          : '팔로우한 제작자를 확인하고 있어요'}
      </Typo>
      {Progress ? (
        <View width={200}>
          <Progress value={step?.total ? (step.done / step.total) * 100 : 0} />
        </View>
      ) : null}
    </View>
  );
}

export function installFeedTab({ logger }: PalacePluginApi): Tab {
  function FeedScreen(props: { parts: Parts; list: ListRef } & TabProps) {
    const { parts, list, navigation } = props;
    const { FeedItem, NavigationHeader, ScreenLayout, SortView, api } = parts;
    const { FlatList, RefreshControl } = native();
    const { Typo, View } = crack();
    const bottom = useTabBarHeight();
    const impressions = parts.useImpressionTracking();
    const profileId = parts.useUserProfileStore(({ userProfile }) => userProfile?._id);
    const [sort, setSort] = useState(SORTS[0]);

    async function read(page: MergedPage | null): Promise<MergedPage> {
      if (profileId === undefined) {
        throw new Error('Nobody is signed in');
      }
      try {
        if (page) {
          return await pageAfter(api, page, sort.value);
        }
        showProgress(sort.value);
        return await firstPage(api, profileId, sort.value, (step) =>
          showProgress(sort.value, step),
        );
      } catch (error) {
        logger.warn(`Cannot read the followed creators' feeds: ${errorMessage(error)}`);
        throw error;
      }
    }

    const query = parts.useInfiniteQuery({
      queryKey: ['getFeeds', { followedBy: profileId, sort: sort.value }],
      queryFn: ({ pageParam }) => read(pageParam),
      initialPageParam: null as MergedPage | null,
      getNextPageParam: (last) => (last.rest.length ? last : undefined),
      enabled: false,
    });
    // Read while drawing: react-query draws again only for what it saw read.
    const { data, dataUpdatedAt, hasNextPage, isError, isFetching } = query;
    const pages = data?.pages ?? [];
    const feeds = pages.flatMap((page) => page.feeds);
    const reload = () => void query.refetch({ cancelRefetch: false });

    const refresh = () => {
      const isOld = Date.now() - dataUpdatedAt > MAX_AGE_MS;
      if (profileId !== undefined && !isFetching && (isOld || !feeds.length)) {
        reload();
      }
    };
    const latest = useRef(refresh);
    latest.current = refresh;
    useEffect(() => latest.current(), [profileId, sort]);
    useEffect(() => navigation.addListener('focus', () => latest.current()), []);

    // A tap on the tab while it is open scrolls to the top, as in Crack's own tabs.
    const offset = useRef(0);
    parts.useScrollTarget({
      isAtTop: () => offset.current <= 1,
      scrollToTop: () => list.current?.scrollToOffset({ offset: 0, animated: true }),
    });

    const more = () => {
      if (hasNextPage && !isFetching) {
        void query.fetchNextPage();
      }
    };

    let empty = <Notice text="팔로우한 제작자의 피드가 아직 없어요" />;
    if (isError) {
      empty = <Notice text="피드를 불러오지 못했어요" onRetry={reload} />;
    } else if (!data) {
      empty = (
        <View>
          <Loading />
          <LoadingProgress sort={sort.value} />
        </View>
      );
    }
    let footer: Node = null;
    if (query.isFetchingNextPage) {
      footer = <Loading />;
    } else if (query.isFetchNextPageError) {
      footer = <Notice text="피드를 더 불러오지 못했어요" onRetry={more} />;
    }
    const failed = pages.length ? pages[0].failed : 0;

    return (
      <ScreenLayout bottomInset={false}>
        <NavigationHeader variant="title" title={TITLE} />
        {query.isRefetching ? <LoadingProgress sort={sort.value} /> : null}
        <FlatList
          ref={list}
          data={feeds}
          keyExtractor={(feed) => feed._id}
          renderItem={({ item }) => (
            <Card FeedItem={FeedItem} feed={item} navigation={navigation} />
          )}
          showsVerticalScrollIndicator={false}
          contentContainerStyle={{ gap: 12, paddingHorizontal: 16, paddingBottom: bottom + 12 }}
          ListHeaderComponent={
            <View>
              <SortView
                title="게시글"
                countUnit=""
                totalCount={pages.length ? pages[0].totalCount : 0}
                currentSort={sort}
                sortTypes={SORTS}
                onChangeSort={setSort}
                pt={20}
                pb={6}
              />
              {failed ? (
                <Typo size="xs" fontColor="mutedForeground">
                  {`제작자 ${failed}명의 피드를 불러오지 못했어요. 아래로 당기면 다시 불러옵니다.`}
                </Typo>
              ) : null}
            </View>
          }
          ListEmptyComponent={empty}
          ListFooterComponent={footer}
          // The progress above the list takes over from the spinner of a pull.
          refreshControl={<RefreshControl refreshing={false} onRefresh={reload} />}
          onContentSizeChange={impressions.handleContentSizeChange}
          onLayout={impressions.handleLayout}
          onScroll={(event) => {
            offset.current = event.nativeEvent.contentOffset.y;
            impressions.handleScroll(event);
          }}
          onEndReached={more}
          onEndReachedThreshold={0.7}
        />
      </ScreenLayout>
    );
  }

  function FeedTab(props: TabProps): Node {
    const parts = useMemo(findParts, []);
    const list = useRef<FlatList<Feed> | null>(null);
    if (parts) {
      const { ImpressionTrackingProvider } = parts;
      return (
        <ImpressionTrackingProvider scrollRef={list}>
          <FeedScreen {...props} parts={parts} list={list} />
        </ImpressionTrackingProvider>
      );
    }
    logger.error('Cannot find what the feed tab needs of Crack');
    return findDesignSystem() ? (
      <Notice text="이 버전의 크랙에서는 피드 탭을 쓸 수 없어요" />
    ) : null;
  }

  return { route: 'FeedTabScreen', label: TITLE, icon: FeedIcon, Screen: FeedTab };
}
