// The drawing of the memory graph: a floating card for each person and thing, which opens in place to list
// its memories, on a canvas the player drags and pinches as Crack's event map is. Reanimated moves the
// canvas, the cards, and the list from shared values in their styles and the gestures run in the plugin's
// own code, because the plugins' build makes no worklets.
import { master as startIcon } from '@master/icons/data/native/16/sharp/locate';
import { master as minusIcon } from '@master/icons/data/native/16/sharp/minus';
import { master as plusIcon } from '@master/icons/data/native/16/sharp/plus';
import type { SharedValue } from 'react-native-reanimated';
import type { GraphParts } from '../platform/graph.ts';
import type { Entry } from '../store/view.ts';
import { crack, masterIcon } from '../../../lib/crack.ts';
import type { Color } from '../../../lib/crack.ts';
import { Fragment, h, native, useEffect, useRef, useState } from '../../../lib/react.ts';
import { listHeight, PANEL } from './graph-layout.ts';
import type { Entity, GraphLayout, Memory, Place } from './graph-layout.ts';
import { KINDS, ROLE_NAMES } from './words.ts';

const PlusIcon = masterIcon(plusIcon);
const MinusIcon = masterIcon(minusIcon);
const StartIcon = masterIcon(startIcon);

/** The color of each kind's name in an open card. */
const COLORS: Record<string, Color | undefined> = {
  scene: 'lineGray1',
  state: 'green',
  promise: 'yellowStroke',
  report: 'violet',
};

const CORNER = 8;
/** How far a card floats up and down from its place, and how long one way takes. */
const FLOAT = 2.5;
const FLOAT_MS = 1700;
/** What the times of neighbors differ by, so that they do not move as one. */
const FLOAT_STEP_MS = 260;
/** The scale under which cards hold still, because too many are on screen to move. */
const FLOATS_FROM = 0.5;

/** The scale the graph opens at when its first card and what hangs from it are wider than the screen. */
const READABLE = 0.75;
const SMALLEST = 0.25;
const LARGEST = 2;
const ZOOM_STEP = 1.4;
/** How much of the drawing always stays on screen. */
const KEPT = 80;
const MOVE_MS = 240;
/** How long the canvas can move on by itself after a drag. */
const DECAY_MS = 1500;
/** How much space a card that opens keeps to the edge of the screen. */
const EDGE = 12;
/** The height of the row of zoom buttons, under the canvas so that they cover no card. */
const BAR = 52;
/** How many rows an open card draws at first, and how many more than are above and on screen when its list is dragged. */
const ROWS = 12;
const ROWS_AHEAD = 100;

interface Size {
  width: number;
  height: number;
}

/** Where the drawing's left top corner is on the screen, and its scale. */
interface Viewport {
  x: number;
  y: number;
  scale: number;
}

const between = (value: number, least: number, most: number) =>
  Math.min(Math.max(value, least), most);

/** How far the drawing may go along one axis with `KEPT` of it on screen. */
function range(content: number, screen: number): [least: number, most: number] {
  const kept = Math.min(KEPT, content / 2, screen / 2);
  return [kept - content, screen - kept];
}

/** The viewport with the same point of the drawing under `focal` at another scale. */
function zoomed(from: Viewport, focal: { x: number; y: number }, scale: number): Viewport {
  const ratio = scale / from.scale;
  return {
    scale,
    x: focal.x - (focal.x - from.x) * ratio,
    y: focal.y - (focal.y - from.y) * ratio,
  };
}

/** `start` moved as little as it takes to have `size` from there within the screen, or its beginning. */
const within = (start: number, size: number, screen: number) =>
  Math.max(Math.min(start, screen - EDGE - size), EDGE);

/** The viewport moved to have the whole place on screen. */
const showing = (from: Viewport, place: Place, screen: Size): Viewport => ({
  scale: from.scale,
  x:
    within(from.x + place.x * from.scale, place.width * from.scale, screen.width) -
    place.x * from.scale,
  y:
    within(from.y + place.y * from.scale, place.height * from.scale, screen.height) -
    place.y * from.scale,
});

/** Where the graph opens: at its left side, with the open card in view, or its first card in the middle. */
function opening(layout: GraphLayout, screen: Size): Viewport {
  const [first] = layout.places;
  const scale = between(screen.width / layout.width, READABLE, 1);
  const middle = {
    scale,
    x: Math.max(0, (screen.width - layout.width * scale) / 2),
    y: screen.height / 2 - (first.y + first.height / 2) * scale,
  };
  const open = layout.places.find((place) => place.open);
  return open ? showing(middle, open, screen) : middle;
}

/** The furthest the list of an open card can be scrolled. */
const reach = (memories: number) => memories * PANEL.row - listHeight(memories);

/** How far the list of an open card starts scrolled, to show the marked memory. */
function startOf({ memories }: Entity, marked: string | undefined): number {
  const index = memories.findIndex(({ entry }) => entry.nodeId === marked);
  return between((index - 1) * PANEL.row, 0, reach(memories.length));
}

/** The part of an open card that its list scrolls in, or null when the whole list fits. */
function listIn(open: Place): Place | null {
  const memories = open.entity.memories.length;
  return reach(memories) > 0
    ? { ...open, y: open.y + PANEL.header, height: listHeight(memories) }
    : null;
}

function MemoryRow(props: { memory: Memory; marked: boolean; onOpen: (entry: Entry) => void }) {
  const { Pressable, Typo, View } = crack();
  const { entry, roles } = props.memory;
  const kind = KINDS[entry.kind] || entry.kind;
  const role = roles.map((name) => ROLE_NAMES[name] || name).join('·');
  return (
    <Pressable
      height={PANEL.row}
      ph={14}
      gap={3}
      justify="center"
      bg={props.marked ? 'brandForeground' : undefined}
      pressedEffect
      accessibilityRole="button"
      accessibilityLabel={`${kind} ${role} ${entry.title}`}
      onPress={() => props.onOpen(entry)}
    >
      <View row gap={4}>
        <Typo size="2xs" weight="semibold" fontColor={COLORS[entry.kind]} leading="none">
          {kind}
        </Typo>
        <Typo flex={1} size="2xs" fontColor="mutedForeground" leading="none" numberOfLines={1}>
          {role}
        </Typo>
      </View>
      <Typo size="xs" weight="medium" leading="compact" numberOfLines={1}>
        {entry.title}
      </Typo>
    </Pressable>
  );
}

interface Presses {
  /** Opens the card of the entry, or closes it when it is open. */
  onToggle: (entry: Entry) => void;
  /** Opens the details of the entry. */
  onOpen: (entry: Entry) => void;
}

interface ListProps {
  parts: GraphParts;
  /** How far the list is scrolled, as a distance up. */
  scroll: SharedValue<number>;
  /** How many rows are drawn. */
  rows: number;
  /** The node of the memory that is marked. */
  marked: string | undefined;
}

/** What an open card shows: its name, its memories, and the way to its own details. */
function Panel(props: Presses & ListProps & { entity: Entity }) {
  const { Button, Divider, Pressable, Typo, View } = crack();
  const { marked, onOpen, scroll } = props;
  const { entry, memories } = props.entity;
  const Animated = props.parts.reanimated.default;
  return (
    <View width={PANEL.width}>
      <Pressable
        row
        items="center"
        gap={8}
        ph={14}
        height={PANEL.header - 1}
        pressedEffect
        accessibilityRole="button"
        accessibilityLabel={`${entry.title} 접기`}
        onPress={() => props.onToggle(entry)}
      >
        <Typo flex={1} size="sm" weight="semibold" leading="none" numberOfLines={1}>
          {entry.title}
        </Typo>
        <Typo size="xs" weight="semibold" fontColor="blue" leading="none">
          {`기억 ${memories.length}`}
        </Typo>
        <View width={12} height={1.5} bg="mutedForeground" />
      </Pressable>
      <Divider />
      <View height={listHeight(memories.length)} style={{ overflow: 'hidden' }}>
        <Animated.View style={{ transform: [{ translateY: scroll }] }}>
          {memories.slice(0, props.rows).map((memory) => (
            <MemoryRow
              key={memory.entry.nodeId}
              memory={memory}
              marked={memory.entry.nodeId === marked}
              onOpen={onOpen}
            />
          ))}
        </Animated.View>
      </View>
      <Divider />
      <View row items="center" ph={14} height={PANEL.footer - 1}>
        <Button variant="outline" size="small" label="자세히" onPress={() => onOpen(entry)} />
      </View>
    </View>
  );
}

/** A card at its place, which it moves and grows to when the place changes. */
function Card(props: Presses & ListProps & { place: Place; index: number; floats: boolean }) {
  const { Pressable, Typo, View } = crack();
  const { floats, index, place } = props;
  const { apart, entity, open } = place;
  const { cancelAnimation, useSharedValue, withRepeat, withTiming } = props.parts.reanimated;
  const Animated = props.parts.reanimated.default;
  const x = useSharedValue(place.x);
  const y = useSharedValue(place.y);
  const width = useSharedValue(place.width);
  const height = useSharedValue(place.height);
  const drift = useSharedValue(0);
  useEffect(() => {
    const moved = (value: number) => withTiming(value, { duration: MOVE_MS });
    x.value = moved(place.x);
    y.value = moved(place.y);
    width.value = moved(place.width);
    height.value = moved(place.height);
  }, [place.x, place.y, place.width, place.height]);
  useEffect(() => {
    if (!floats) {
      return undefined;
    }
    drift.value = withRepeat(
      withTiming(index % 2 ? FLOAT : -FLOAT, {
        duration: FLOAT_MS + (index % 5) * FLOAT_STEP_MS,
      }),
      -1,
      true,
    );
    return () => {
      cancelAnimation(drift);
      drift.value = withTiming(0, { duration: MOVE_MS });
    };
  }, [floats, index]);
  const { entry, memories } = entity;
  return (
    <Animated.View
      style={{
        position: 'absolute',
        left: 0,
        top: 0,
        width,
        height,
        transform: [{ translateX: x }, { translateY: y }, { translateY: drift }],
      }}
    >
      <View
        flex
        bg={open ? 'card' : apart ? 'secondary' : 'blueForeground'}
        border
        borderColor={apart ? 'border' : 'blue'}
        rounded={CORNER}
        style={{ overflow: 'hidden' }}
      >
        {open ? (
          <Panel {...props} entity={entity} />
        ) : (
          <Pressable
            flex
            row
            items="center"
            gap={6}
            ph={10}
            pressedEffect
            accessibilityRole="button"
            accessibilityLabel={`${entry.title} 펼치기, 기억 ${memories.length}개`}
            onPress={() => props.onToggle(entry)}
          >
            <Typo
              flex={1}
              size="xs"
              weight="semibold"
              fontColor={apart ? 'mutedForeground' : 'primary'}
              leading="compact"
              numberOfLines={2}
            >
              {entry.title}
            </Typo>
            <Typo
              size="xs"
              weight="semibold"
              fontColor={apart ? 'mutedForeground' : 'blue'}
              leading="none"
            >
              {memories.length}
            </Typo>
          </Pressable>
        )}
      </View>
    </Animated.View>
  );
}

/** The lines, which appear once the cards are at their places. */
function Lines(props: { lines: GraphLayout['lines'] }) {
  const { View } = crack();
  const [shown, setShown] = useState(false);
  useEffect(() => {
    const timer = setTimeout(() => setShown(true), MOVE_MS);
    return () => clearTimeout(timer);
  }, []);
  return (
    <Fragment>
      {shown
        ? props.lines.map(({ height, width, x, y }, index) => (
            <View
              key={index}
              bg="lineGray3"
              width={width}
              height={height}
              style={{ position: 'absolute', left: x, top: y }}
            />
          ))
        : null}
    </Fragment>
  );
}

interface CanvasProps extends Presses {
  parts: GraphParts;
  layout: GraphLayout;
  /** The node of the memory that an open card marks. */
  marked: string | undefined;
}

function Canvas(props: CanvasProps & { screen: Size }) {
  const { Divider, IconButton, ThemedIcon, View } = crack();
  const { layout, marked, onOpen, onToggle, parts, screen } = props;
  const { Gesture, GestureDetector } = parts.gestures;
  const { cancelAnimation, useSharedValue, withDecay, withTiming } = parts.reanimated;
  const Animated = parts.reanimated.default;
  const Native = native().View;
  const open = layout.places.find((each) => each.open);
  const [start] = useState(() => opening(layout, screen));
  const x = useSharedValue(start.x);
  const y = useSharedValue(start.y);
  const scale = useSharedValue(start.scale);
  const at = useRef(start);
  const panned = useRef({ x: 0, y: 0 });
  const pinched = useRef<number | null>(null);
  const scroll = useSharedValue(open ? -startOf(open.entity, marked) : 0);
  /** The list a drag scrolls in place of the canvas, when it began on one. */
  const list = useRef<Place | null>(null);
  const [rows, setRows] = useState(() => ROWS - Math.floor(scroll.value / PANEL.row));

  // Only the cards on screen float. What is on screen is looked at again once the canvas is still.
  const [seen, setSeen] = useState(start);
  const looking = useRef<ReturnType<typeof setTimeout> | undefined>(undefined);
  const look = (after: number) => {
    clearTimeout(looking.current);
    looking.current = setTimeout(
      () => setSeen({ x: x.value, y: y.value, scale: scale.value }),
      after,
    );
  };
  useEffect(() => () => clearTimeout(looking.current), []);
  const onScreen = (each: Place) => {
    const left = seen.x + each.x * seen.scale;
    const top = seen.y + each.y * seen.scale;
    return (
      left < screen.width &&
      left + each.width * seen.scale > 0 &&
      top < screen.height &&
      top + each.height * seen.scale > 0
    );
  };

  const limits = (size: number) => ({
    x: range(layout.width * size, screen.width),
    y: range(layout.height * size, screen.height),
  });
  /** Stops what still moves, where it is now. */
  const hold = () => {
    [x, y, scale, scroll].forEach((value) => cancelAnimation(value));
    at.current = { x: x.value, y: y.value, scale: scale.value };
  };
  const place = (next: Viewport, animated = false) => {
    const limit = limits(next.scale);
    const to = {
      x: between(next.x, ...limit.x),
      y: between(next.y, ...limit.y),
      scale: next.scale,
    };
    const moved = (value: number) => (animated ? withTiming(value, { duration: MOVE_MS }) : value);
    at.current = to;
    x.value = moved(to.x);
    y.value = moved(to.y);
    scale.value = moved(to.scale);
    if (animated) {
      look(MOVE_MS);
    }
  };
  // A card that opens or closes changes the layout. It stays where it was pressed, and an open one moves
  // only as far as it takes to be seen.
  const pressed = useRef<Place | null>(null);
  const toggle = (entry: Entry) => {
    const from = layout.places.find(({ entity }) => entity.entry.nodeId === entry.nodeId);
    pressed.current = from || null;
    if (from && !from.open) {
      cancelAnimation(scroll);
      scroll.value = -startOf(from.entity, marked);
      setRows(ROWS - Math.floor(scroll.value / PANEL.row));
    }
    onToggle(entry);
  };
  useEffect(() => {
    const from = pressed.current;
    pressed.current = null;
    const to = layout.places.find(({ entity }) => entity === from?.entity);
    if (!from || !to) {
      return;
    }
    hold();
    const { scale: size, x: left, y: top } = at.current;
    const kept = {
      scale: size,
      x: left + (from.x - to.x) * size,
      y: top + (from.y - to.y) * size,
    };
    place(to.open ? showing(kept, to, screen) : kept, true);
  }, [layout]);
  const zoomTo = (focal: { x: number; y: number }, size: number, animated = false) =>
    place(zoomed(at.current, focal, between(size, SMALLEST, LARGEST)), animated);
  const zoomBy = (factor: number) => {
    hold();
    zoomTo({ x: screen.width / 2, y: screen.height / 2 }, at.current.scale * factor, true);
  };
  const restart = () => {
    hold();
    place(opening(layout, screen), true);
  };
  /** How far up the list can go over the rows that are drawn. */
  const listLimit = ({ entity: { memories } }: Place) =>
    -reach(Math.min(memories.length, Math.max(rows, 0)));

  const pan = Gesture.Pan()
    .runOnJS(true)
    .averageTouches(true)
    .onBegin((event) => {
      hold();
      pinched.current = null;
      const { x: left, y: top, scale: size } = at.current;
      const across = (event.x - left) / size;
      const down = (event.y - top) / size;
      const under = open && listIn(open);
      list.current =
        under &&
        across > under.x &&
        across < under.x + under.width &&
        down > under.y &&
        down < under.y + under.height
          ? under
          : null;
      const needed = ROWS_AHEAD - Math.floor(scroll.value / PANEL.row);
      if (list.current && rows < needed) {
        setRows(needed + ROWS_AHEAD);
      }
    })
    .onStart((event) => {
      panned.current = { x: event.translationX, y: event.translationY };
    })
    .onUpdate((event) => {
      const { x: left, y: top, scale: size } = at.current;
      const down = event.translationY - panned.current.y;
      if (list.current && pinched.current === null) {
        scroll.value = between(scroll.value + down / size, listLimit(list.current), 0);
      } else {
        place({
          scale: size,
          x: left + event.translationX - panned.current.x,
          y: top + down,
        });
      }
      panned.current = { x: event.translationX, y: event.translationY };
    })
    .onEnd((event) => {
      look(DECAY_MS);
      if (pinched.current !== null) {
        return;
      }
      if (list.current) {
        scroll.value = withDecay({
          velocity: event.velocityY / at.current.scale,
          clamp: [listLimit(list.current), 0],
        });
        return;
      }
      const limit = limits(at.current.scale);
      x.value = withDecay({ velocity: event.velocityX, clamp: limit.x });
      y.value = withDecay({ velocity: event.velocityY, clamp: limit.y });
    });
  const pinch = Gesture.Pinch()
    .runOnJS(true)
    .onStart((event) => {
      hold();
      pinched.current = event.scale;
    })
    .onUpdate((event) => {
      zoomTo(
        { x: event.focalX, y: event.focalY },
        (at.current.scale * event.scale) / (pinched.current || event.scale),
      );
      pinched.current = event.scale;
    });

  return (
    <Fragment>
      <GestureDetector gesture={Gesture.Simultaneous(pan, pinch)}>
        <Native collapsable={false} style={{ flex: 1, overflow: 'hidden' }}>
          <Animated.View
            style={{
              position: 'absolute',
              left: 0,
              top: 0,
              width: layout.width,
              height: layout.height,
              transformOrigin: '0% 0%',
              transform: [{ translateX: x }, { translateY: y }, { scale }],
            }}
          >
            <Lines key={open?.entity.entry.nodeId} lines={layout.lines} />
            {layout.places.map((each, index) => (
              <Card
                key={each.entity.entry.nodeId}
                parts={parts}
                place={each}
                index={index}
                floats={!each.open && seen.scale >= FLOATS_FROM && onScreen(each)}
                scroll={scroll}
                rows={rows}
                marked={marked}
                onToggle={toggle}
                onOpen={onOpen}
              />
            ))}
          </Animated.View>
        </Native>
      </GestureDetector>
      <Divider />
      <View row items="center" justify="end" gap={8} ph={16} height={BAR}>
        {IconButton && ThemedIcon ? (
          <Fragment>
            <IconButton
              Icon={<ThemedIcon icon={PlusIcon} />}
              accessibilityLabel="확대"
              variant="outline"
              size="medium"
              onPress={() => zoomBy(ZOOM_STEP)}
            />
            <IconButton
              Icon={<ThemedIcon icon={MinusIcon} />}
              accessibilityLabel="축소"
              variant="outline"
              size="medium"
              onPress={() => zoomBy(1 / ZOOM_STEP)}
            />
            <IconButton
              Icon={<ThemedIcon icon={StartIcon} />}
              accessibilityLabel="처음 위치로"
              variant="outline"
              size="medium"
              onPress={restart}
            />
          </Fragment>
        ) : null}
      </View>
    </Fragment>
  );
}

/** The part of the graph on a canvas, with its zoom buttons, in the space it is given. */
export function GraphCanvas(props: CanvasProps) {
  const { View } = crack();
  const [screen, setScreen] = useState<Size | null>(null);
  return (
    <View
      flex
      onLayout={({ nativeEvent }) => {
        const { width, height } = nativeEvent.layout;
        setScreen({ width, height: height - BAR - 1 });
      }}
    >
      {screen && screen.width > 0 && screen.height > 0 ? (
        <Canvas key={`${screen.width}x${screen.height}`} {...props} screen={screen} />
      ) : null}
    </View>
  );
}
