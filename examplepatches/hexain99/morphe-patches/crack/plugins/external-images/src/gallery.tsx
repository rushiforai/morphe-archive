// The gallery of a room's saved setup: a cover per group, each group's images, and one image at
// full size, on black, over a strip of its group's images that seeks through them. Every image is
// drawn by Crack's own image component (image.ts) from its address, so Crack loads and caches it;
// the lists mount only the images near what is on screen, and the full-size viewer mounts the ones
// next to the one shown too, so a swipe finds them loading. An image whose host answers 404 is left
// out of every screen (missing.ts); a tile that fails otherwise says so and loads again on request,
// by mounting its image anew. With "스포일러 방지" on in the room's settings, every image is drawn
// blurred until the chat has been read, and then those it has not shown; for a story
// opened from its own page, those none of its chats has (seen.ts). Crack's image component ignores
// `blurRadius` on the phone, so a blurred image is React Native's own Image, as Crack's locked
// ending cards are, which loads it apart from Crack's cache.
import type { RefObject } from 'react';
import type { FlatList as NativeFlatList } from 'react-native';
import {
  crack,
  crackIcon,
  findCopy,
  keyboardScreenLayout,
  showToast,
  useInsets,
} from '../../lib/crack.ts';
import { ButtonRow, IconAction, Note } from '../../lib/kit.tsx';
import { h, native, useEffect, useMemo, useRef, useState } from '../../lib/react.ts';
import type { Component, Node } from '../../lib/react.ts';
import { useVisits } from '../../lib/screen.tsx';
import type { Navigation } from '../../lib/screen.tsx';
import { errorMessage } from '../../lib/util.ts';
import { useCrackImage } from './image.ts';
import type { CrackImage } from './image.ts';
import { isNotFound, markMissing, usePresent } from './missing.ts';
import type { Seen, Shown } from './seen.ts';
import type { GalleryRoom, Room, Store } from './store.ts';
import { expand } from './template.ts';
import type { Gallery, GalleryGroup, GalleryImage } from './template.ts';

const COLUMNS = 2;
const INITIAL_ROWS = 6;
/** How long, in ms, the shapes of images that load together wait to be laid out in one pass. */
const SETTLE = 100;
/** The rows below the screen that keep their layout too, since a fling outruns the list's report of it. */
const ROWS_AHEAD = 2;
/** What counts as seen: any part of a row, once the user has scrolled. */
const SEEN = { itemVisiblePercentThreshold: 0, minimumViewTime: 0, waitForInteraction: true };
/**
 * A tile's width over its height before any image loads, the narrowest it takes, and the widest
 * that still shares a row. Authors' images are mostly landscape, about 1216 by 832.
 */
const PLACEHOLDER_RATIO = 3 / 2;
const MIN_RATIO = 0.5;
const BANNER_RATIO = 2;
const UNSUPPORTED = '이 버전의 크랙에서는 이미지를 표시할 수 없습니다.';
const NONE_FOUND =
  '표시할 이미지가 없습니다. 이미지 서버가 모든 주소에 404(찾을 수 없음)로 응답했습니다.';
const SETTINGS = '설정';
const COPY = '주소 복사';
/** In dp, of the image as decoded at the view's size. */
const BLUR = 20;
/** The seek strip's thumbnails, and the distance from one to the next. */
const THUMB = { width: 40, height: 56 };
const THUMB_STEP = THUMB.width + 4;

const SettingIcon = crackIcon('settingStroke');
const CopyIcon = crackIcon('copyStroke');

/** The gallery of the room's saved setup, or null when it has none that expands. */
export function galleryOf(store: Store, room: Room): Gallery | null {
  const setup = store.known(room);
  const expansion = setup && expand(setup);
  return expansion && expansion.ok ? expansion.gallery : null;
}

/** A group's name on its cover and as its screen's title. */
const titleOf = (group: GalleryGroup, fallback: string) => group.label || fallback;

function Page(props: { title: string; navigation: Navigation; right?: Node; children?: Node }) {
  const { NavigationHeader } = crack();
  const Layout = keyboardScreenLayout();
  return (
    <Layout>
      <NavigationHeader
        variant="modal"
        title={props.title}
        divider
        onBackPress={() => props.navigation.goBack()}
        RightSlot={props.right}
      />
      {props.children}
    </Layout>
  );
}

/** The page of one image: black in both themes, with light system bar icons, as Crack's own image viewer is. */
function DarkPage(props: { title: string; navigation: Navigation; children?: Node }) {
  const { NavigationHeader, View } = crack();
  const insets = useInsets();
  const [bars] = palace.modules.lookupModule(
    palace.modules.withProps<{ SystemBars: Component<{ style: 'light' }> }>('SystemBars'),
  );
  return (
    <View flex bg="blackAllMode" pt={insets.top} pb={insets.bottom}>
      {bars ? <bars.SystemBars style="light" /> : null}
      <NavigationHeader
        variant="modal"
        title={props.title}
        titleColor="whiteAllMode"
        backIconColor="whiteAllMode"
        bg="blackAllMode"
        onBackPress={() => props.navigation.goBack()}
      />
      {props.children}
    </View>
  );
}

function Message(props: { text: string }) {
  const { View } = crack();
  return (
    <View p={20}>
      <Note text={props.text} />
    </View>
  );
}

interface Spoilers {
  /** Whether an image is drawn blurred. */
  hides(url: string): boolean;
  /** While the chat is being read or could not be read, what the gallery says about it. */
  header: Node;
}

/** A hook: which images the gallery blurs, by the switch in the room's settings. */
function useSpoilers(props: { room: GalleryRoom; store: Store; seen: Seen }): Spoilers {
  const { Button } = crack();
  const [reads, setReads] = useState(0);
  const [shown, setShown] = useState<Shown | null>(null);
  const [failure, setFailure] = useState<string | null>(null);
  const on = props.store.preventSpoilers();
  const unplayed = 'played' in props.room && !props.room.played;
  useEffect(() => {
    if (!on || unplayed) {
      return undefined;
    }
    let showing = true;
    setFailure(null);
    props.seen.read(props.room).then(
      (read) => showing && setShown(() => read),
      (error: unknown) => showing && setFailure(errorMessage(error)),
    );
    return () => {
      showing = false;
    };
  }, [on, reads]);

  return {
    hides: (url) => on && !shown?.(url),
    header: !on ? null : unplayed ? (
      <Note text="이 스토리로 시작한 채팅이 없어 모든 이미지를 흐리게 표시합니다." />
    ) : failure != null ? (
      <ButtonRow>
        <Note
          text={`채팅 기록을 읽지 못해 모든 이미지를 흐리게 표시합니다. ${failure}`}
          tone="error"
        />
        <Button
          label="다시 읽기"
          variant="outline"
          size="small"
          onPress={() => setReads((count) => count + 1)}
        />
      </ButtonRow>
    ) : shown ? null : (
      <Note text="채팅에 나온 이미지를 찾는 중입니다." />
    ),
  };
}

interface PictureProps {
  Image: CrackImage;
  uri: string;
  blurred: boolean;
  onRatio?(ratio: number): void;
}

/**
 * One image, filling its box: whole, or cropped to it with `cover`. With `lingers`, a sharp image
 * stays until the one at the next address has loaded. An image that is not found is marked missing,
 * except with `lingers`: its error may be of the address before, and names none.
 */
function Drawing(
  props: PictureProps & { fit: 'contain' | 'cover'; lingers?: boolean; onError?(): void },
) {
  const { Image } = native();
  const onLoad = ({ width, height }: Size) => {
    if (width > 0 && height > 0) {
      props.onRatio?.(width / height);
    }
  };
  const onError = (error: unknown) => {
    if (isNotFound(error) && !props.lingers) {
      markMissing(props.uri);
    } else {
      props.onError?.();
    }
  };
  return props.blurred ? (
    <Image
      source={{ uri: props.uri }}
      resizeMode={props.fit}
      resizeMethod="resize"
      blurRadius={BLUR}
      style={{ width: '100%', height: '100%' }}
      onLoad={({ nativeEvent: { source } }) => onLoad(source)}
      onError={({ nativeEvent }) => onError(nativeEvent.error)}
    />
  ) : (
    <props.Image
      source={{ uri: props.uri }}
      contentFit={props.fit}
      recyclingKey={props.lingers ? undefined : props.uri}
      style={{ width: '100%', height: '100%' }}
      onLoad={({ source }) => onLoad(source)}
      onError={({ error }) => onError(error)}
    />
  );
}

/** One whole image, which says when it failed and loads again on request. */
function Picture(props: PictureProps) {
  const { Button, Typo, View } = crack();
  const [attempt, setAttempt] = useState(0);
  const [failed, setFailed] = useState(false);
  if (failed) {
    return (
      <View flex items="center" justify="center" gap={6} p={4}>
        <Typo size="xs" fontColor="mutedForeground" leading="none">
          불러오지 못함
        </Typo>
        <Button
          label="다시 시도"
          variant="outline"
          size="small"
          onPress={() => {
            setFailed(false);
            setAttempt((count) => count + 1);
          }}
        />
      </View>
    );
  }
  return <Drawing key={attempt} {...props} fit="contain" onError={() => setFailed(true)} />;
}

interface TileItem {
  /** Which tile it is, also when it shows another image, as a cover does whose first is missing. */
  id: string;
  uri: string;
  label: string;
  blurred: boolean;
  /** A group cover's image count, shown under its name. */
  count?: number;
  onPress(): void;
}

interface TileRow {
  /** Where its first item is among the list's. */
  start: number;
  items: Array<TileItem>;
  /** The shape its tiles share, the mean of its images'. */
  ratio: number;
}

/** Each image's width over its height by address, for as long as the app runs, so a gallery opened again starts laid out. */
const shapes = new Map<string, number>();

/**
 * The items from `start` to `end` in order, two to a row; a banner, wider than BANNER_RATIO, takes
 * a row of its own.
 */
function rowsOf(
  items: Array<TileItem>,
  placeholder: number,
  start: number,
  end: number,
): Array<TileRow> {
  const ratioOf = (item: TileItem) => Math.max(MIN_RATIO, shapes.get(item.uri) ?? placeholder);
  const rows: Array<TileRow> = [];
  let row: Array<TileItem> = [];
  let at = start;
  const close = () => {
    if (row.length) {
      const ratio = row.reduce((sum, item) => sum + ratioOf(item), 0) / row.length;
      rows.push({ start: at, items: row, ratio });
      at += row.length;
      row = [];
    }
  };
  for (const item of items.slice(start, end)) {
    const banner = ratioOf(item) > BANNER_RATIO;
    if (banner) {
      close();
    }
    row.push(item);
    if (banner || row.length === COLUMNS) {
      close();
    }
  }
  close();
  return rows;
}

const endOf = (row: TileRow) => row.start + row.items.length;

interface Layout {
  /** The items' ids, a line each. */
  ids: string;
  rows: Array<TileRow>;
  /** The items on screen, from the first to before the last, once the user has scrolled. */
  onScreen?: { start: number; end: number };
}

const idsOf = (items: Array<TileItem>) => items.map((item) => item.id).join('\n');

/**
 * The layout without the items that are gone, whose rows keep the others until useRows closes the
 * gaps, or an empty one when the items differ in any other way.
 */
function layoutFor(ids: string, items: Array<TileItem>, was: Layout): Layout {
  const present = new Set(items.map((item) => item.id));
  const left = (of: Array<TileItem>) => of.filter((item) => present.has(item.id));
  const before = was.rows.flatMap((row) => row.items);
  if (idsOf(left(before)) !== ids) {
    return { ids, rows: [] };
  }
  const moved = (at: number) => left(before.slice(0, at)).length;
  return {
    ids,
    rows: was.rows
      .map((row) => ({ ...row, start: moved(row.start), items: left(row.items) }))
      .filter((row) => row.items.length),
    onScreen: was.onScreen && { start: moved(was.onScreen.start), end: moved(was.onScreen.end) },
  };
}

/**
 * A hook: the rows of a list's items, laid out again as images load or turn out missing. Once the
 * user scrolls, the rows on screen keep their layout, so nothing there moves: an image that loads
 * into one shows whole within the tile it has. Rows below take their images' shapes at once, and
 * rows above when the list rests, where maintainVisibleContentPosition makes up for the height they
 * gain or lose. Only a missing image moves what is on screen: the images after it close its gap, at
 * once from a row on screen or below, and when the list rests from one above.
 */
function useRows(items: Array<TileItem>) {
  const [, setTick] = useState(0);
  const timer = useRef<ReturnType<typeof setTimeout> | undefined>(undefined);
  useEffect(() => () => clearTimeout(timer.current), []);
  const laid = useRef<Layout>({ ids: '', rows: [] });
  const moving = useRef(false);
  // React Native refuses a list whose onViewableItemsChanged changes.
  const { onRatio, listeners } = useMemo(
    () => ({
      onRatio: (uri: string, ratio: number) => {
        if (shapes.get(uri) === ratio) {
          return;
        }
        shapes.set(uri, ratio);
        timer.current ??= setTimeout(() => {
          timer.current = undefined;
          setTick((tick) => tick + 1);
        }, SETTLE);
      },
      listeners: {
        onViewableItemsChanged: (change: { viewableItems: Array<{ item: TileRow }> }) => {
          const rows = change.viewableItems.map(({ item }) => item);
          if (rows.length) {
            laid.current.onScreen = {
              start: Math.min(...rows.map((row) => row.start)),
              end: Math.max(...rows.map(endOf)),
            };
          }
        },
        onScrollBeginDrag: () => {
          moving.current = true;
        },
        // Android sends this after every drag, with or without a fling.
        onMomentumScrollEnd: () => {
          moving.current = false;
          setTick((tick) => tick + 1);
        },
      },
    }),
    [],
  );
  const ids = useMemo(() => idsOf(items), [items]);
  if (laid.current.ids !== ids) {
    laid.current = layoutFor(ids, items, laid.current);
  }
  // Not a banner's shape, which would give every image a row of its own until it loads.
  const sample = items.find((item) => (shapes.get(item.uri) ?? Infinity) <= BANNER_RATIO);
  const placeholder = (sample && shapes.get(sample.uri)) ?? PLACEHOLDER_RATIO;

  const { onScreen } = laid.current;
  // The same images may come as new items, such as once the chat has been read for spoilers.
  const before = laid.current.rows.map((row) => ({
    ...row,
    items: items.slice(row.start, endOf(row)),
  }));
  const passed = onScreen ? before.filter((row) => endOf(row) <= onScreen.start) : [];
  const reached = onScreen ? before.filter((row) => row.start < onScreen.end).length : 0;
  const kept = onScreen ? before.slice(passed.length, reached + ROWS_AHEAD) : [];
  const above = moving.current
    ? passed
    : rowsOf(items, placeholder, 0, kept.length ? kept[0].start : 0);
  const next = kept.length ? endOf(kept[kept.length - 1]) : 0;
  const rows = [...above, ...kept, ...rowsOf(items, placeholder, next, items.length)];
  const isBanner = (item: TileItem) => (shapes.get(item.uri) ?? 0) > BANNER_RATIO;
  // A tile alone in its row leaves a gap, unless it or the one after it is a banner.
  const gap = rows.findIndex(
    (row, at) =>
      at >= (moving.current ? passed.length : 0) &&
      at < rows.length - 1 &&
      row.items.length < COLUMNS &&
      !isBanner(row.items[0]) &&
      !isBanner(rows[at + 1].items[0]),
  );
  laid.current.rows =
    gap < 0
      ? rows
      : [...rows.slice(0, gap), ...rowsOf(items, placeholder, rows[gap].start, items.length)];
  return { rows: laid.current.rows, onRatio, listeners };
}

/** One tile. A list draws its rows again as it scrolls, so a tile whose props are the same is not. */
function Tile(props: {
  Image: CrackImage;
  item: TileItem;
  ratio: number;
  cover: boolean;
  onRatio: (uri: string, ratio: number) => void;
}) {
  const { Pressable, Typo, View } = crack();
  const { Image, item, ratio, cover, onRatio } = props;
  return useMemo(
    () => (
      <View gap={cover ? 6 : 4} style={{ flex: 1 }}>
        <Pressable
          bg="secondary"
          rounded={cover ? 10 : 8}
          accessibilityRole="button"
          accessibilityLabel={item.label}
          style={{ aspectRatio: ratio, overflow: 'hidden' }}
          onPress={() => item.onPress()}
        >
          <Picture
            key={item.uri}
            Image={Image}
            uri={item.uri}
            blurred={item.blurred}
            onRatio={(measured) => onRatio(item.uri, measured)}
          />
        </Pressable>
        {item.label ? (
          <Typo size={cover ? 'sm' : 'xs'} weight="medium" leading="none" numberOfLines={1}>
            {item.label}
          </Typo>
        ) : null}
        {item.count !== undefined ? (
          <Typo size="xs" fontColor="mutedForeground" leading="none">
            {`이미지 ${item.count.toLocaleString()}장`}
          </Typo>
        ) : null}
      </View>
    ),
    [Image, item, ratio, cover, onRatio],
  );
}

/**
 * Tiles in template order, two to a row, each showing its whole image: a row is as tall as the
 * mean shape of its images, and a banner spans the row alone so it stays legible. An image still
 * loading takes the shape of one that loaded, since a gallery's images mostly share one.
 */
function Tiles(props: { header: Node; summary: string; items: Array<TileItem>; cover?: boolean }) {
  const { FlatList } = native();
  const { Typo, View } = crack();
  const Image = useCrackImage();
  const { rows, onRatio, listeners } = useRows(props.items);
  if (!Image) {
    return <Message text={UNSUPPORTED} />;
  }
  if (!props.items.length) {
    return <Message text={NONE_FOUND} />;
  }
  const cover = props.cover ?? false;
  return (
    <FlatList
      data={rows}
      initialNumToRender={INITIAL_ROWS}
      windowSize={5}
      keyExtractor={(row) => row.items[0].id}
      viewabilityConfig={SEEN}
      {...listeners}
      // Holds the rows on screen in place when what is above them changes height.
      maintainVisibleContentPosition={{ minIndexForVisible: 0 }}
      renderItem={({ item: { items, ratio } }) => (
        <View row items="start" gap={cover ? 10 : 8} style={{ marginBottom: cover ? 16 : 12 }}>
          {items.map((item) => (
            <Tile
              key={item.id}
              Image={Image}
              item={item}
              ratio={ratio}
              cover={cover}
              onRatio={onRatio}
            />
          ))}
          {ratio <= BANNER_RATIO && items.length < COLUMNS ? (
            <View style={{ flex: COLUMNS - items.length }} />
          ) : null}
        </View>
      )}
      contentContainerStyle={{ paddingHorizontal: 16, paddingBottom: 36 }}
      ListHeaderComponent={
        <View pt={16} pb={12} gap={16}>
          {props.header}
          <Typo size="sm" weight="medium" fontColor="lineGray1" leading="none">
            {props.summary}
          </Typo>
        </View>
      }
    />
  );
}

function GroupTiles(props: {
  group: GalleryGroup;
  spoilers: Spoilers;
  onOpen(index: number): void;
}) {
  const { images } = props.group;
  const present = images.filter(usePresent());
  return (
    <Tiles
      header={props.spoilers.header}
      summary={`이미지 ${present.length.toLocaleString()}장`}
      items={present.map((image) => ({
        id: image.url,
        uri: image.url,
        label: image.label,
        blurred: props.spoilers.hides(image.url),
        onPress: () => props.onOpen(images.indexOf(image)),
      }))}
    />
  );
}

/**
 * The room's gallery: its groups' covers, or the images themselves when there is one group, with a
 * button at the top right that opens the room's editor.
 */
export function GalleryScreen(props: {
  room: GalleryRoom;
  store: Store;
  seen: Seen;
  title: string;
  navigation: Navigation;
  openGroup(group: number): void;
  openImage(group: number, index: number): void;
  openSettings(): void;
}) {
  // Draws again when the editor above it closes, to show the setup and the switch it saved.
  useVisits(props.navigation);
  const gallery = galleryOf(props.store, props.room);
  const spoilers = useSpoilers(props);
  const isPresent = usePresent();
  const covered = (gallery?.groups ?? [])
    .map((group, at) => ({ group, at, images: group.images.filter(isPresent) }))
    .filter(({ images }) => images.length);
  const count = covered.reduce((sum, { images }) => sum + images.length, 0);
  return (
    <Page
      title={props.title}
      navigation={props.navigation}
      right={
        <IconAction
          icon={SettingIcon}
          label={SETTINGS}
          size="large"
          onPress={() => props.openSettings()}
        />
      }
    >
      {!gallery ? (
        <Message text="저장된 템플릿이 없습니다." />
      ) : gallery.groups.length === 1 ? (
        <GroupTiles
          group={gallery.groups[0]}
          spoilers={spoilers}
          onOpen={(index) => props.openImage(0, index)}
        />
      ) : (
        <Tiles
          header={spoilers.header}
          summary={`그룹 ${covered.length.toLocaleString()}개 · 이미지 ${count.toLocaleString()}장`}
          cover
          items={covered.map(({ group, at, images }) => {
            // A group's cover is its first image the gallery does not blur, or else its first; a
            // group of one image opens that image.
            const cover = images.find((image) => !spoilers.hides(image.url)) ?? images[0];
            return {
              id: group.images[0].url,
              uri: cover.url,
              label: titleOf(group, props.title),
              count: images.length,
              blurred: spoilers.hides(cover.url),
              onPress: () =>
                images.length === 1
                  ? props.openImage(at, group.images.indexOf(cover))
                  : props.openGroup(at),
            };
          })}
        />
      )}
    </Page>
  );
}

export function GroupScreen(props: {
  room: GalleryRoom;
  group: number;
  store: Store;
  seen: Seen;
  title: string;
  navigation: Navigation;
  openImage(index: number): void;
}) {
  const group = galleryOf(props.store, props.room)?.groups[props.group];
  const spoilers = useSpoilers(props);
  return (
    <Page title={group ? titleOf(group, props.title) : props.title} navigation={props.navigation}>
      {group ? (
        <GroupTiles group={group} spoilers={spoilers} onOpen={(index) => props.openImage(index)} />
      ) : (
        <Message text="저장된 템플릿이 없습니다." />
      )}
    </Page>
  );
}

interface Size {
  width: number;
  height: number;
}

/**
 * A group's images side by side, one to a page, swiped as Crack's own image viewer is: a list that
 * pages by its width, starts at the image opened, and mounts that image and the ones next to it.
 */
function Pager(props: {
  listRef: RefObject<NativeFlatList<GalleryImage> | null>;
  Image: CrackImage;
  images: ReadonlyArray<GalleryImage>;
  index: number;
  hides(url: string): boolean;
  onDrag(): void;
  onSettle(index: number): void;
}) {
  const { FlatList } = native();
  const { View } = crack();
  const [size, setSize] = useState<Size | null>(null);
  return (
    <View
      flex
      onLayout={({ nativeEvent: { layout } }) =>
        setSize((was) =>
          was && was.width === layout.width && was.height === layout.height
            ? was
            : { width: layout.width, height: layout.height },
        )
      }
    >
      {size ? (
        <FlatList
          ref={props.listRef}
          data={props.images}
          horizontal
          pagingEnabled
          disableIntervalMomentum
          showsHorizontalScrollIndicator={false}
          removeClippedSubviews={false}
          initialScrollIndex={props.index}
          initialNumToRender={1}
          windowSize={3}
          getItemLayout={(_data, index) => ({
            length: size.width,
            offset: size.width * index,
            index,
          })}
          onScrollBeginDrag={() => props.onDrag()}
          onMomentumScrollEnd={({ nativeEvent }) =>
            props.onSettle(Math.round(nativeEvent.contentOffset.x / size.width))
          }
          keyExtractor={(image) => image.url}
          renderItem={({ item }) => (
            <View style={{ width: size.width, height: size.height }}>
              <Picture Image={props.Image} uri={item.url} blurred={props.hides(item.url)} />
            </View>
          )}
        />
      ) : null}
    </View>
  );
}

/** One thumbnail of the seek strip. The strip draws again with every image it passes, so one whose props are the same is not. */
function Thumb(props: {
  Image: CrackImage;
  image: GalleryImage;
  index: number;
  blurred: boolean;
  current: boolean;
  onPress: (index: number) => void;
}) {
  const { Pressable, View } = crack();
  const { Image, image, index, blurred, current, onPress } = props;
  return useMemo(
    () => (
      <View items="center" style={{ width: THUMB_STEP }}>
        <Pressable
          rounded={4}
          accessibilityRole="button"
          accessibilityLabel={`${index + 1}번째 이미지${image.label ? ` ${image.label}` : ''}`}
          style={{
            ...THUMB,
            overflow: 'hidden',
            borderWidth: current ? 2 : 0,
            borderColor: '#FFFFFF',
            opacity: current ? 1 : 0.5,
            backgroundColor: 'rgba(255, 255, 255, 0.15)',
          }}
          onPress={() => onPress(index)}
        >
          <Drawing Image={Image} uri={image.url} blurred={blurred} fit="cover" />
        </Pressable>
      </View>
    ),
    [Image, image, index, blurred, current, onPress],
  );
}

/**
 * The seek bar: a strip of the group's images with the one shown at its center. Dragging it shows
 * each image that passes the center, a press shows the image pressed, and a swipe of the image
 * itself moves the strip along.
 */
function SeekStrip(props: {
  Image: CrackImage;
  images: ReadonlyArray<GalleryImage>;
  index: number;
  hides(url: string): boolean;
  onSeek(index: number): void;
}) {
  const { FlatList, useWindowDimensions } = native();
  const { width } = useWindowDimensions();
  const list = useRef<NativeFlatList<GalleryImage> | null>(null);
  /** Whether the user's drag, or the fling after it, moves the strip, and not a scroll of its own. */
  const dragged = useRef(false);
  /** The image at the strip's center, or the one it is scrolling to. */
  const centered = useRef(props.index);
  const { url } = props.images[props.index];
  const shown = useRef(url);
  const latest = useRef(props);
  latest.current = props;
  const { onPress, seekTo } = useMemo(
    () => ({
      onPress: (index: number) => {
        dragged.current = false;
        latest.current.onSeek(index);
      },
      seekTo: (x: number) => {
        const last = latest.current.images.length - 1;
        const index = Math.max(0, Math.min(last, Math.round(x / THUMB_STEP)));
        if (dragged.current) {
          centered.current = index;
          if (index !== latest.current.index) {
            latest.current.onSeek(index);
          }
        }
      },
    }),
    [],
  );
  useEffect(() => {
    if (!dragged.current && centered.current !== props.index) {
      centered.current = props.index;
      // The same image at another index has moved because one before it is missing.
      list.current?.scrollToIndex({ index: props.index, animated: shown.current !== url });
    }
    shown.current = url;
  }, [props.index, url]);
  return (
    <FlatList
      ref={list}
      data={props.images}
      horizontal
      showsHorizontalScrollIndicator={false}
      snapToInterval={THUMB_STEP}
      scrollEventThrottle={16}
      initialScrollIndex={props.index}
      windowSize={3}
      // Without the padding, so that scrolling to an image puts it at the center.
      getItemLayout={(_data, index) => ({ length: THUMB_STEP, offset: THUMB_STEP * index, index })}
      contentContainerStyle={{ paddingHorizontal: (width - THUMB_STEP) / 2 }}
      style={{ flexGrow: 0, height: THUMB.height }}
      onScrollBeginDrag={() => {
        dragged.current = true;
      }}
      onScroll={({ nativeEvent }) => seekTo(nativeEvent.contentOffset.x)}
      // Android sends this after every drag, with or without a fling.
      onMomentumScrollEnd={({ nativeEvent }) => {
        seekTo(nativeEvent.contentOffset.x);
        dragged.current = false;
      }}
      keyExtractor={(image) => image.url}
      renderItem={({ item, index }) => (
        <Thumb
          Image={props.Image}
          image={item}
          index={index}
          blurred={props.hides(item.url)}
          current={index === props.index}
          onPress={onPress}
        />
      )}
    />
  );
}

/**
 * One image at full size, swiped to the ones before and after it in its group, with its address to
 * copy and a strip that seeks through the group.
 */
export function ViewerScreen(props: {
  room: GalleryRoom;
  group: number;
  /** Among all the group's images, missing ones too. */
  index: number;
  store: Store;
  seen: Seen;
  title: string;
  navigation: Navigation;
}) {
  const { Typo, View } = crack();
  const Image = useCrackImage();
  const pager = useRef<NativeFlatList<GalleryImage> | null>(null);
  /** The image chosen, among all the group's, so that it stays when one before it turns out missing. */
  const [chosen, setChosen] = useState(props.index);
  // Whether the strip chose the image, which then shows over the pager: a page is blank until its
  // image loads, so seeking through the pager alone would flicker.
  const [sought, setSought] = useState(false);
  const spoilers = useSpoilers(props);
  // Made once per setup, so that the strip's thumbnails keep their images while it seeks.
  const gallery = useMemo(
    () => galleryOf(props.store, props.room),
    [props.store.known(props.room)],
  );
  const group = gallery?.groups[props.group];
  const isPresent = usePresent();
  const all = group?.images ?? [];
  const images = all.filter(isPresent);
  // In place of a missing image, the next one shows, or the last.
  const image = all.slice(chosen).find(isPresent) ?? images.slice(-1).pop();
  const index = image ? images.indexOf(image) : -1;
  /** The page the pager is at, or is scrolling to. */
  const page = useRef(index);
  useEffect(() => {
    if (index >= 0 && page.current !== index) {
      page.current = index;
      pager.current?.scrollToIndex({ index, animated: false });
    }
  }, [index]);
  if (!group || !image || !Image) {
    return (
      <Page title={props.title} navigation={props.navigation}>
        <Message
          text={!Image ? UNSUPPORTED : all.length ? NONE_FOUND : '저장된 템플릿이 없습니다.'}
        />
      </Page>
    );
  }
  const name = [group.label, image.label].filter(Boolean).join(' · ');
  const copyAddress = () => {
    const copy = findCopy();
    if (copy) {
      copy(image.url);
    }
    showToast(copy ? '주소를 복사했습니다' : '주소를 복사할 수 없습니다', copy ? 'ok' : 'error');
  };
  return (
    <DarkPage
      title={`${name ? `${name} · ` : ''}${index + 1} / ${images.length}`}
      navigation={props.navigation}
    >
      <View flex>
        <Pager
          listRef={pager}
          Image={Image}
          images={images}
          index={index}
          hides={(url) => spoilers.hides(url)}
          onDrag={() => setSought(false)}
          onSettle={(at) => {
            if (images[at]) {
              page.current = at;
              setChosen(all.indexOf(images[at]));
            }
          }}
        />
        <View
          pointerEvents="none"
          bg="blackAllMode"
          style={{
            position: 'absolute',
            top: 0,
            right: 0,
            bottom: 0,
            left: 0,
            opacity: sought ? 1 : 0,
          }}
        >
          <Drawing
            Image={Image}
            uri={image.url}
            blurred={spoilers.hides(image.url)}
            fit="contain"
            lingers
            // The page under it says so and offers to load it again, or leaves a missing one out.
            onError={() => setSought(false)}
          />
        </View>
      </View>
      <View row items="center" gap={8} ph={16} pv={8}>
        <Typo size="xs" fontColor="lineGray4" flex={1} numberOfLines={2}>
          {spoilers.hides(image.url) ? '채팅에 아직 나오지 않은 이미지입니다.' : image.url}
        </Typo>
        <IconAction icon={CopyIcon} label={COPY} iconColor="whiteAllMode" onPress={copyAddress} />
      </View>
      {images.length > 1 ? (
        <View pb={16}>
          <SeekStrip
            Image={Image}
            images={images}
            index={index}
            hides={(url) => spoilers.hides(url)}
            onSeek={(at) => {
              setChosen(all.indexOf(images[at]));
              setSought(true);
            }}
          />
        </View>
      ) : null}
    </DarkPage>
  );
}
