// Turns the tabs of a story's or character's page with a sideways swipe over their content, which
// follows the finger with the tab next to it at its side.
//
// In Crack:
//   - ContentDetailShell (module 7539) draws the pages: one list that scrolls the top of the page, the
//     tab bar, which sticks, and the tabs' contents.
//   - Its body, a component the module keeps to itself, takes the shell's props with `scrollRef`,
//     `scrollY`, and `pinY`, how far the page scrolls until the tab bar sticks. It draws the contents
//     in the element with the key `tabBodies`: one page for each tab opened so far, with the tab's key,
//     made of a provider of the scroll functions, a provider of whether the tab is active, and a view
//     that hides all but the active one.
//   - Tabs (modules 2662 and 2565) draws the tab bar, whose tabs are equally wide here. Its line under
//     the active tab moves only once React has drawn the tab's content, so the plugin draws one that
//     moves with the swipe in its place.
//   - TabsSwipeGuard (module 2663) goes around a list that scrolls sideways, and keeps the swipes on it
//     from the pager around it where TabsSwipeContext says that there is one. Crack left it off two
//     lists of these pages: similar stories (SimilarStoriesSection, module 7679) and the tables of the
//     wiki (WikiTable, module 7586).
import type { Context, PropsWithChildren, RefObject } from 'react';
import type { SharedValue } from 'react-native-reanimated';
import type { scheduleOnRN as ScheduleOnRN } from 'react-native-worklets';
import { crackExport } from '../../lib/modules.ts';
import { findMotion } from '../../lib/motion.ts';
import type { Motion } from '../../lib/motion.ts';
import {
  childrenOf,
  cloneElement,
  createContext,
  h,
  isElement,
  isFunctionComponent,
  native,
  replaceElement,
  useContext,
  useEffect,
  useLayoutEffect,
  useRef,
  useState,
  withChildren,
  wrapFunction,
} from '../../lib/react.ts';
import type { AnyElement, Component, Element, Node, Style } from '../../lib/react.ts';
import { isFunction, isRecord } from '../../lib/util.ts';
import { useOn } from './settings.ts';

interface BodyProps {
  activeTab: string;
  tabs: ReadonlyArray<{ key: string }>;
  renderTab: (key: string) => Node;
  onChangeTab: (key: string) => void;
  scrollRef: {
    current: { scrollToOffset(to: { offset: number; animated: boolean }): void } | null;
  };
  scrollY: SharedValue<number>;
  pinY: number;
}

/** The page drawn next to the active one while they move. */
interface Beside {
  key: string;
  /** How many tabs after the active one it is, below 0 before it. */
  side: number;
  /** How far below the top of the active page it starts. */
  top: number;
}

/**
 * How far a finger moves sideways, in points, before it swipes. More than the 5 of Crack's guard, so a
 * list that scrolls keeps its swipes, and less than the 8 after which Android gives the touch to any
 * sideways list under the finger, also to one too short to scroll.
 */
const SWIPE_FROM = 7;
/**
 * How far it moves up or down, in points, before it no longer can. The gesture handler looks at this
 * first, and one event of a quick swipe can span many points, so less stops swipes that slant a little.
 */
const SCROLL_FROM = 10;
/** The speed, in points a second, from which a swipe turns the tab however short it is. */
const FLING = 200;
const SLIDE_MS = 220;

/** Whether a component is in a page that takes these swipes. Made once React has loaded. */
let Swipes: Context<boolean>;

/**
 * -1 where the app is laid out from right to left, else 1. React Native mirrors `left` there, but neither
 * transforms nor where a finger is, so those are multiplied by this.
 */
const direction = () => (native().I18nManager.isRTL ? -1 : 1);

/** A page of Crack's in another place, or one like it for another tab that Crack has not opened. */
function moved(page: AnyElement, style: Style, other?: { key: string; content: Node }): Element {
  const [activity] = childrenOf(page);
  const [view] = isElement(activity) ? childrenOf(activity) : [];
  if (!isElement(activity) || !isElement(view)) {
    return page;
  }
  const styled = cloneElement(
    view,
    { style: [view.props.style, style] },
    ...(other ? [other.content] : childrenOf(view)),
  );
  return other
    ? cloneElement(page, { key: other.key }, cloneElement(activity, { value: false }, styled))
    : withChildren(page, withChildren(activity, styled));
}

/** How far the page is scrolled beyond where the tab bar sticks. */
const scrolledPast = ({ pinY, scrollY }: BodyProps) => Math.max(scrollY.value - pinY, 0);

/** The line under the active tab. */
interface Line {
  /** How far it is moved from the first tab, in points to the right. */
  x: SharedValue<number>;
  /** How far apart its places under two tabs are, in points to the right. */
  step: number;
  /** Where it is or slides to, so that opening the tab a swipe turned to does not slide it again. */
  goal: RefObject<number>;
}

interface PagesProps {
  motion: Motion;
  /** Calls a function on the JavaScript thread from the UI thread. */
  scheduleOnRN: typeof ScheduleOnRN;
  TabsSwipeContext: Context<boolean>;
  body: BodyProps;
  line: Line;
  /** The element Crack drew the pages in. */
  bodies: AnyElement;
}

/** The least height Crack gives the contents, which reaches the bottom of the screen. */
function leastHeight(bodies: AnyElement): number | undefined {
  const { style } = bodies.props;
  const size: unknown = Array.isArray(style) ? style[0] : undefined;
  return isRecord(size) && typeof size.minHeight === 'number' ? size.minHeight : undefined;
}

function Pages(props: PagesProps) {
  const { TabsSwipeContext, line, scheduleOnRN } = props;
  const { activeTab, onChangeTab, renderTab, tabs } = props.body;
  const { x: lineX, step: lineStep } = line;
  const { Gesture, GestureDetector } = props.motion.gestures;
  const { cancelAnimation, useSharedValue, withTiming } = props.motion.reanimated;
  const Animated = props.motion.reanimated.default;
  const on = useOn('swipeTabs');
  const { width } = native().useWindowDimensions();
  const sign = direction();

  // The strip with the active page and the one beside it is laid out `at` widths further on, and `x`
  // moves it back by as much. A swipe leaves `x` where it brought it, and React then lays out the strip
  // and its pages for that, so what shows never depends on React and Reanimated drawing in the same
  // frame. At rest the strip covers the screen, since Android gives a view no touches outside its bounds.
  const x = useSharedValue(0);
  const [{ at, beside }, setPlace] = useState<{ at: number; beside?: Beside }>({ at: 0 });
  const settling = useRef<ReturnType<typeof setTimeout> | undefined>(undefined);
  useEffect(() => {
    x.value = -at * width * sign;
  }, [width]);
  useEffect(() => () => clearTimeout(settling.current), []);
  // After a swipe turned the tab, both pages stay where they are on the screen, though the new one now
  // starts at the tab bar. Scrolling any earlier shows the page that leaves at the wrong place until the
  // new one is drawn.
  useLayoutEffect(() => {
    if (beside?.top) {
      const { scrollRef, scrollY } = props.body;
      scrollRef.current?.scrollToOffset({ offset: scrollY.value + beside.top, animated: false });
    }
  }, [at]);

  const index = tabs.findIndex(({ key }) => key === activeTab);
  // The gesture runs on the UI thread, so the page follows the finger while React draws the next one. A
  // swipe can start before React has drawn what the last one opened. So the functions below, which run
  // on the JavaScript thread, take the tab they are given relative to the one opened last.
  const opened = useRef(index);
  /** The same for the UI thread: the tab the page rests on or slides to. */
  const resting = useSharedValue(index);
  useLayoutEffect(() => {
    opened.current = index;
    resting.value = index;
  }, [index]);
  const grab = () => clearTimeout(settling.current);
  const show = (tab: number) => {
    const side = tab - opened.current;
    if (side === 1 || side === -1) {
      const { key } = tabs[tab];
      const top = scrolledPast(props.body);
      setPlace((place) =>
        place.beside?.key === key ? place : { ...place, beside: { key, side, top } },
      );
    }
  };
  const settle = (tab: number) => {
    const from = opened.current;
    const to = at + tab - index;
    if (tab !== from) {
      const { key } = tabs[tab];
      const top = scrolledPast(props.body);
      opened.current = tab;
      setPlace((place) => ({
        at: to,
        beside: {
          key: tabs[from].key,
          side: from - tab,
          top: -(place.beside?.key === key ? place.beside.top : top),
        },
      }));
      line.goal.current = tab * lineStep;
      onChangeTab(key);
    }
    clearTimeout(settling.current);
    settling.current = setTimeout(() => setPlace({ at: to }), SLIDE_MS + 50);
  };

  /** Where the strip would be had the finger that holds it not moved. */
  const grabbed = useSharedValue(0);
  /** The tab whose page this swipe last had drawn at the side, or -1. */
  const shown = useSharedValue(-1);
  const last = tabs.length - 1;
  /** How far the finger has moved the active page, below 0 towards the next tab. Stops without a tab. */
  const dragged = (translationX: number) => {
    'worklet';
    const tab = resting.value;
    return Math.min(
      Math.max(
        (grabbed.value + translationX) * sign + (at + tab - index) * width,
        tab < last ? -width : 0,
      ),
      tab > 0 ? width : 0,
    );
  };
  const pan = Gesture.Pan()
    .enabled(on)
    .maxPointers(1)
    .activeOffsetX([-SWIPE_FROM, SWIPE_FROM])
    .failOffsetY([-SCROLL_FROM, SCROLL_FROM])
    .onStart((event) => {
      'worklet';
      cancelAnimation(x);
      grabbed.value = x.value - event.translationX;
      shown.value = -1;
      scheduleOnRN(grab);
    })
    .onUpdate((event) => {
      'worklet';
      const offset = dragged(event.translationX);
      const tab = resting.value;
      x.value = (offset - (at + tab - index) * width) * sign;
      lineX.value = (tab - offset / width) * lineStep;
      const beyond = offset < 0 ? tab + 1 : tab - 1;
      if (offset && beyond !== shown.value) {
        shown.value = beyond;
        scheduleOnRN(show, beyond);
      }
    })
    .onEnd((event, finished) => {
      'worklet';
      const offset = dragged(event.translationX);
      const far =
        Math.abs(event.velocityX) >= FLING
          ? event.velocityX * sign * offset > 0
          : Math.abs(offset) > width / 2;
      const side = finished && offset !== 0 && far ? (offset < 0 ? 1 : -1) : 0;
      const tab = resting.value + side;
      resting.value = tab;
      x.value = withTiming(-(at + tab - index) * width * sign, { duration: SLIDE_MS });
      lineX.value = withTiming(tab * lineStep, { duration: SLIDE_MS });
      scheduleOnRN(settle, tab);
    });

  const least = leastHeight(props.bodies);
  const besideStyle: Style | undefined = beside && {
    display: 'flex',
    opacity: 1,
    position: 'absolute',
    left: beside.side * width,
    top: beside.top,
    width,
    minHeight: least,
  };
  // The page of a tab not opened yet goes into the same list as Crack's, which takes it over by its key
  // once the tab is active.
  const pages = childrenOf(props.bodies).filter(isElement);
  const active = pages.find(({ key }) => key === activeTab);
  const drawn: Array<Element> = pages.map((page) =>
    besideStyle && page !== active && page.key === beside?.key ? moved(page, besideStyle) : page,
  );
  if (active && beside && besideStyle && !pages.some(({ key }) => key === beside.key)) {
    drawn.push(moved(active, besideStyle, { key: beside.key, content: renderTab(beside.key) }));
  }
  return (
    <GestureDetector gesture={pan}>
      <Animated.View
        collapsable={false}
        style={{
          flexGrow: 1,
          // A swipe back to a page that left scrolls down to where it was. Android scrolls before it lays
          // out that page, so until then there has to be room for that, also under a short page.
          minHeight: least && beside && least - Math.min(beside.top, 0),
          left: at * width,
          transform: [{ translateX: x }],
        }}
      >
        <TabsSwipeContext.Provider value={on}>
          <Swipes.Provider value={on}>{drawn}</Swipes.Provider>
        </TabsSwipeContext.Provider>
      </Animated.View>
    </GestureDetector>
  );
}

interface TabBarProps {
  motion: Motion;
  /** Crack's tab bar and its props. */
  Tabs: (props: object) => Node;
  tabs: object;
  /** How far the line is moved from the first tab, in points to the right. */
  lineX: SharedValue<number>;
  lineWidth: number;
}

function TabBar({ Tabs, lineWidth, lineX, motion, tabs }: TabBarProps): Node {
  const on = useOn('swipeTabs');
  // Crack's components render as part of this one, hooks and all, down to the one that draws the line.
  let bar = Tabs(tabs);
  while (isElement(bar) && isFunctionComponent(bar.type)) {
    bar = bar.type(bar.props);
  }
  const Animated = motion.reanimated.default;
  return (
    (on &&
      replaceElement(
        bar,
        ({ props }) => props.pointerEvents === 'none' && Array.isArray(props.style),
        ({ props }) =>
          cloneElement(<Animated.View pointerEvents="none" />, {
            style: [props.style, { left: 0, width: lineWidth, transform: [{ translateX: lineX }] }],
          }),
      )) ||
    bar
  );
}

/** The page as Crack drew it, with the tab bar's line and the tabs' contents following swipes. */
function Swiped(props: Omit<PagesProps, 'line' | 'bodies'> & { drawn: Node }): Node {
  const { body, drawn, motion } = props;
  const { useSharedValue, withTiming } = motion.reanimated;
  const lineWidth = native().useWindowDimensions().width / body.tabs.length;
  const step = lineWidth * direction();
  const index = body.tabs.findIndex(({ key }) => key === body.activeTab);
  const lineX = useSharedValue(index * step);
  const goal = useRef(index * step);
  const line: Line = { x: lineX, step, goal };
  useEffect(() => {
    if (goal.current !== index * step) {
      goal.current = index * step;
      lineX.value = withTiming(goal.current, { duration: SLIDE_MS });
    }
  }, [index, step]);

  const withBar =
    replaceElement(
      drawn,
      ({ props: { onValueChange, value } }) =>
        isFunction(onValueChange) && value === body.activeTab,
      (tabs) =>
        isFunctionComponent(tabs.type) ? (
          <TabBar
            motion={motion}
            Tabs={tabs.type}
            tabs={tabs.props}
            lineX={lineX}
            lineWidth={lineWidth}
          />
        ) : (
          tabs
        ),
    ) ?? drawn;
  return (
    replaceElement(
      withBar,
      ({ key }) => key === 'tabBodies',
      (bodies) =>
        withChildren(
          bodies,
          <Pages
            motion={motion}
            scheduleOnRN={props.scheduleOnRN}
            TabsSwipeContext={props.TabsSwipeContext}
            body={body}
            line={line}
            bodies={bodies}
          />,
        ),
    ) ?? withBar
  );
}

function SwipeBody(props: { Body: (props: BodyProps) => Node; body: BodyProps }): Node {
  // Crack's body renders as part of this component, hooks and all, so what it draws can be changed.
  const drawn = props.Body(props.body);
  const motion = findMotion();
  const TabsSwipeContext = crackExport<Context<boolean>>('TabsSwipeContext');
  const scheduleOnRN = crackExport<typeof ScheduleOnRN>('scheduleOnRN');
  return motion && TabsSwipeContext && scheduleOnRN ? (
    <Swiped
      motion={motion}
      scheduleOnRN={scheduleOnRN}
      TabsSwipeContext={TabsSwipeContext}
      body={props.body}
      drawn={drawn}
    />
  ) : (
    drawn
  );
}

const isBodyProps = (props: object): props is BodyProps =>
  'renderTab' in props && 'scrollRef' in props && 'scrollY' in props && 'pinY' in props;

export function installSwipeTabs({ onCleanup }: PalacePluginApi) {
  Swipes = createContext(false);
  onCleanup(
    wrapFunction('ContentDetailShell', (Shell) => {
      return function SwipeTabsShell(props: object) {
        // As with the body, since only the shell's element says which component that is.
        const shell = Shell(props);
        return (
          replaceElement(
            shell,
            (element) => isBodyProps(element.props),
            (element) =>
              isFunctionComponent<BodyProps>(element.type) && isBodyProps(element.props) ? (
                <SwipeBody Body={element.type} body={element.props} />
              ) : (
                element
              ),
          ) ?? shell
        );
      };
    }),
  );
  for (const name of ['SimilarStoriesSection', 'WikiTable']) {
    onCleanup(
      wrapFunction(name, (Section) => {
        return function SwipeTabsGuarded(props: object) {
          const section = Section(props);
          const swipes = useContext(Swipes);
          const Guard = crackExport<Component<PropsWithChildren>>('TabsSwipeGuard');
          return (
            (swipes &&
              Guard &&
              replaceElement(
                section,
                (element) => element.props.horizontal === true,
                (list) => <Guard>{list}</Guard>,
              )) ||
            section
          );
        };
      }),
    );
  }
}
