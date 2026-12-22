// Crack's own design system, which plugins draw their settings UI with so it looks and behaves like
// the rest of the app and follows its light and dark theme. The types say what each component takes
// as far as the plugins use it; they were read from Crack 2.2.12's bundle (module 2523), which has
// no types of its own. Components fall back to the light theme without Crack's theme provider.
import type { ResolvedIcon } from '@master/icons/runtime';
import {
  type Component,
  type Context,
  createContext,
  h,
  native,
  type Node,
  type Ref,
  type Style,
  useContext,
} from './react.ts';
import { isRecord } from './util.ts';

/** A color of Crack's theme, by token name. */
export type Color =
  | 'background'
  | 'border'
  | 'brandForeground'
  | 'brandStroke'
  | 'card'
  | 'destructive'
  | 'green'
  | 'lineGray1'
  | 'lineGray2'
  | 'mutedForeground'
  | 'primary'
  | 'secondary'
  | 'yellowStroke';

/** Margins, paddings, and the gap between children, in pixels. */
interface Spacing {
  gap?: number;
  m?: number;
  mt?: number;
  mb?: number;
  mh?: number;
  mv?: number;
  p?: number;
  pt?: number;
  pb?: number;
  ph?: number;
  pv?: number;
}

interface Accessibility {
  accessibilityRole?: 'adjustable' | 'button' | 'header';
  accessibilityLabel?: string;
}

/** Where a finger is: in the touched view, and on the screen. */
export interface TouchEvent {
  nativeEvent: { locationX: number; pageX: number; pageY: number };
}

/** React Native's gesture responder props, which its View takes. */
interface Responder {
  onStartShouldSetResponder?: (event: TouchEvent) => boolean;
  onMoveShouldSetResponder?: (event: TouchEvent) => boolean;
  /** Returning true also keeps native views, such as a scroll view, from taking the touch. */
  onResponderGrant?: (event: TouchEvent) => boolean | void;
  onResponderMove?: (event: TouchEvent) => void;
  onResponderRelease?: (event: TouchEvent) => void;
  onResponderTerminate?: () => void;
  onResponderTerminationRequest?: () => boolean;
}

interface TypoProps extends Spacing, Accessibility {
  /** 12, 14, 16, 18 pixels. Default "base". */
  size?: 'xs' | 'sm' | 'base' | 'lg';
  /** Default "regular". */
  weight?: 'regular' | 'medium' | 'semibold' | 'bold';
  /** Line height: "none" for a single line in a row, "paragraph" (the default) for running text. */
  leading?: 'paragraph' | 'compact' | 'none';
  /** Default "primary". */
  fontColor?: Color;
  flex?: number;
  numberOfLines?: number;
  style?: Style;
  children?: Node;
}

interface ViewProps extends Spacing, Accessibility, Responder {
  row?: boolean;
  justify?: 'start' | 'center' | 'end' | 'between';
  items?: 'start' | 'center' | 'end' | 'stretch';
  flex?: boolean | number;
  bg?: Color;
  /** A border in `borderColor`, or in the theme's border color: `true` for 1 pixel, or its width. */
  border?: boolean | number;
  borderColor?: Color;
  /** Corner radius in pixels. */
  rounded?: number;
  width?: number | string;
  height?: number;
  /** Passed to React Native's View: "none" lets touches through to what is behind. */
  pointerEvents?: 'none' | 'box-none';
  /** Passed to React Native's View: called with the view's size after each layout that changes it. */
  onLayout?: (event: { nativeEvent: { layout: { width: number; height: number } } }) => void;
  /** Makes the view and what is in it one element to a screen reader. */
  accessible?: boolean;
  accessibilityValue?: { text: string };
  accessibilityActions?: readonly { name: 'increment' | 'decrement' }[];
  onAccessibilityAction?: (event: { nativeEvent: { actionName: string } }) => void;
  style?: Style;
  children?: Node;
}

/** A small label that takes no presses. */
interface BadgeProps {
  label: string;
  /** "outline" is the background color with a border and gray text. */
  type?: 'primary' | 'secondary' | 'outline' | 'brand';
  /** Heights 24, 20, 16. Default "large". */
  size?: 'large' | 'medium' | 'small';
  leftElement?: Node;
}

interface PressableProps extends ViewProps {
  onPress(): void;
  disabled?: boolean;
  hitSlop?: number;
  /** Dims the row while it is pressed. */
  pressedEffect?: boolean;
}

interface ButtonProps extends Spacing {
  label: string;
  /** Default "primary", the filled button. */
  variant?: 'primary' | 'secondary' | 'outline' | 'plain';
  /** Heights 36, 44, 24. Default "large". */
  size?: 'default' | 'large' | 'small';
  disabled?: boolean;
  /** Shows a spinner in place of the label and takes no presses. */
  loading?: boolean;
  fullWidth?: boolean;
  /** Shares a row's width with the other buttons that have it. */
  flex?: number;
  onPress(): void;
}

interface SwitchProps extends Accessibility {
  value: boolean;
  onValueChange(value: boolean): void;
  label?: string;
  description?: string;
  disabled?: boolean;
}

/** One choice of several: the items inside read the choice from the group, at any depth. */
interface RadioGroupProps {
  value: string;
  /** Called on every press, also of the chosen item. */
  onChangeItem(value: string): void;
  /** "card" (the default) draws each item in a bordered card; "plain" draws a bare row. */
  itemVariant?: 'card' | 'plain';
  gap?: number;
  children?: Node;
}

interface RadioItemProps {
  /** A disabled item is drawn at half opacity and takes no presses. */
  item: { value: string; label: string; description?: string; disabled?: boolean };
}

/** What Crack passes the icon of an IconButton. */
export interface IconProps {
  color: string;
  width: number;
  height: number;
}

/** One of Crack's icons, from the path data of its icon modules: the viewBox, then each path and whether it fills even-odd. */
export type IconPaths = readonly [
  viewBox: string,
  paths: readonly (readonly [d: string, evenOdd?: boolean])[],
];

/** A drawing of Master Icons, such as `master` of `@master/icons/data/native/24/sharp/search`. */
export type MasterIcon = Pick<ResolvedIcon, 'nodes' | 'strokeWidth' | 'opticalSize' | 'corner'>;

type SvgShape = Component<Record<string, unknown>>;

interface Svg {
  Svg: Component<{
    width: number;
    height: number;
    viewBox: string;
    fill: string;
    color: string;
    children?: Node;
  }>;
  G: SvgShape;
  Path: SvgShape;
  Circle: SvgShape;
  Rect: SvgShape;
  Ellipse: SvgShape;
}

const svgModule = () =>
  palace.modules.lookupModule(palace.modules.withProps('Svg', 'Path', 'SvgXml'))[0] as
    | Svg
    | undefined;

/** An icon for an IconButton, a ThemedIcon, or a chat settings row, drawn with Crack's react-native-svg. */
export function crackIcon([viewBox, paths]: IconPaths): Component<IconProps> {
  return ({ color, width, height }) => {
    const svg = svgModule();
    if (!svg) return null;
    return h(
      svg.Svg,
      { width, height, viewBox, fill: 'none', color },
      paths.map(([d, evenOdd], at) =>
        h(svg.Path, {
          key: at,
          d,
          fill: 'currentColor',
          fillRule: evenOdd ? 'evenodd' : undefined,
          clipRule: evenOdd ? 'evenodd' : undefined,
        }),
      ),
    );
  };
}

const MASTER_SHAPES: Record<string, Exclude<keyof Svg, 'Svg' | 'G'> | undefined> = {
  path: 'Path',
  circle: 'Circle',
  rect: 'Rect',
  ellipse: 'Ellipse',
};

/**
 * An icon for an IconButton, a ThemedIcon, or a chat settings row from a drawing of Master Icons,
 * drawn with Crack's react-native-svg as Master's own renderSvg draws it. Call it once, at module
 * scope.
 */
export function masterIcon({
  nodes,
  strokeWidth,
  opticalSize,
  corner,
}: MasterIcon): Component<IconProps> {
  const shapes = nodes.map(([tag, attributes]) => {
    const shape = MASTER_SHAPES[tag];
    if (!shape) throw new Error(`masterIcon cannot draw <${tag}>`);
    const props = Object.fromEntries(
      Object.entries(attributes).map(([name, value]) => [
        name.replace(/-([a-z])/g, (_, letter: string) => letter.toUpperCase()),
        value,
      ]),
    );
    return [shape, props] as const;
  });
  const sharp = corner === 'sharp';
  return ({ color, width, height }) => {
    const svg = svgModule();
    if (!svg) return null;
    return h(
      svg.Svg,
      { width, height, viewBox: `0 0 ${opticalSize} ${opticalSize}`, fill: 'none', color },
      h(
        svg.G,
        {
          fill: 'none',
          stroke: 'currentColor',
          strokeWidth,
          strokeLinecap: sharp ? 'square' : 'round',
          strokeLinejoin: sharp ? 'miter' : 'round',
          strokeMiterlimit: 3,
        },
        shapes.map(([shape, props], at) => h(svg[shape], { key: at, ...props })),
      ),
    );
  };
}

interface IconButtonProps extends Spacing {
  icon: Component<IconProps>;
  accessibilityLabel: string;
  /** "plain" is transparent with a gray icon. Default "primary". */
  variant?: 'primary' | 'secondary' | 'outline' | 'plain';
  /** Boxes 48, 36, 28; icons 24, 16, 16. Default "large". */
  size?: 'large' | 'medium' | 'small';
  disabled?: boolean;
  onPress(): void;
}

/** What a TextInput's focus events carry: the native view that got or lost focus. */
interface FocusEvent {
  nativeEvent: { target: number };
}

/** Props of React Native's TextInput. */
interface TextInputProps extends Accessibility {
  multiline?: boolean;
  /** A multiline box grows with its text unless this is on and `style` caps its height. */
  scrollEnabled?: boolean;
  style?: Style;
  onFocus?(event: FocusEvent): void;
  onBlur?(event: FocusEvent): void;
  autoFocus?: boolean;
  secureTextEntry?: boolean;
  autoCapitalize?: 'none';
  autoCorrect?: boolean;
  keyboardType?: 'number-pad';
  textAlign?: 'right';
}

type FieldState = 'enabled' | 'error' | 'disabled';

interface TextFieldProps {
  value: string;
  onChangeText(text: string): void;
  state?: FieldState;
  /** Crack shows the word "Placeholder" unless one is given. */
  placeholder: string;
  minHeight?: number;
  /** Passed to the TextInput. The field is multiline unless this says otherwise. */
  textInputProps?: TextInputProps;
}

/** A single-line box without a label. Further props go to the TextInput. */
interface InputProps extends TextInputProps {
  value: string;
  onChangeText(text: string): void;
  state?: FieldState;
  placeholder?: string;
  /** Whether a button that empties the box shows. Default true. */
  clearable?: boolean;
}

/** A search box: Input's look with a search icon in front and a button that empties it. Further props go to the TextInput. */
interface InputBarProps extends TextInputProps {
  value: string;
  onChangeText(text: string): void;
  /** Default "검색". */
  placeholder?: string;
}

export interface SelectOption {
  value: string;
  label: string;
}

/** A dropdown. The list opens in a window of its own, so it also works inside a modal. */
interface Select {
  Root: Component<{
    currentOption: SelectOption | null;
    onChange(option: SelectOption): void;
    placeholder?: string;
    children?: Node;
  }>;
  /** The box that shows the current option and opens the list. */
  Trigger: Component<object>;
  Content: Component<{ children?: Node }>;
  Item: Component<SelectOption & { children?: Node }>;
  ItemText: Component<{ children?: Node }>;
  /** A check mark, shown on the current option. */
  ItemIndicator: Component<object>;
}

interface DialogOptions {
  title?: string;
  description?: string;
  descriptionAlign?: 'left' | 'center';
  /** Content of the plugin's: below the description in a small dialog, between the title and the description in a medium one. */
  children?: Node;
  /** `small` is at most 320 wide, `medium` at most 512. */
  size?: 'small' | 'medium';
  /** A button shows only when it has a label. */
  primaryLabel?: string;
  secondaryLabel?: string;
  /** Whether tapping outside the dialog dismisses it. Default true. */
  backdropDismiss?: boolean;
}

interface DesignSystem {
  Typo: Component<TypoProps>;
  View: Component<ViewProps>;
  Pressable: Component<PressableProps>;
  Button: Component<ButtonProps>;
  Switch: Component<SwitchProps>;
  TextField: Component<TextFieldProps>;
  Input: Component<InputProps>;
  Select: Select;
  Divider: Component<Spacing>;
  /**
   * A screen's header. The "modal" variant needs no navigator; with `onBackPress` it shows a back
   * button and centers the title. The "back" variant needs a navigator; a title that is not text,
   * such as a search box, fills the row after its back button.
   */
  NavigationHeader: Component<{
    variant: 'modal' | 'back';
    title: Node;
    onBackPress(): void;
    divider?: boolean;
    /** Drawn at the header's right end, such as an IconButton. */
    rightSlot?: Node;
  }>;
  /** Shows what showDialog is asked to show. The host mounted last gets the dialogs. */
  DialogHost: Component<object>;
  /** Resolves to the button pressed, or "dismissed" when the user backs out. */
  showDialog: (options: DialogOptions) => Promise<'primary' | 'secondary' | 'dismissed'>;
  /** Not needed to find the design system, so a Crack without them keeps the rest. */
  Badge?: Component<BadgeProps>;
  RadioGroup?: Component<RadioGroupProps>;
  RadioItem?: Component<RadioItemProps>;
  IconButton?: Component<IconButtonProps>;
  /** An icon in a color of the theme. `size` is 24 unless given. */
  ThemedIcon?: Component<{ icon: Component<IconProps>; color?: Color; size?: number }>;
  InputBar?: Component<InputBarProps>;
  /** Never drawn: reading it loads the parts of Crack's slider, which its zoom uses (findStepSlider). */
  ImageCropperModal?: unknown;
  /** A 6 high track in `secondary` whose bar, in `brand`, animates to `value`, from 0 to 100. */
  Progress?: Component<{ value: number }>;
}

const SELECT_PARTS = ['Root', 'Trigger', 'Content', 'Item', 'ItemText', 'ItemIndicator'] as const;
const EXPORTS = [
  'Typo',
  'View',
  'Pressable',
  'Button',
  'Switch',
  'TextField',
  'Input',
  'Select',
  'Divider',
  'NavigationHeader',
  'DialogHost',
  'showDialog',
] as const;

/** Whether a module exports everything the UI uses. What each export takes cannot be checked. */
function isDesignSystem(exports: unknown): exports is DesignSystem {
  if (!isRecord(exports) || !EXPORTS.every((name) => exports[name] != null)) return false;
  const select = exports.Select;
  return (
    isRecord(select) &&
    SELECT_PARTS.every((part) => select[part] != null) &&
    typeof exports.showDialog === 'function'
  );
}

let designSystem: DesignSystem | undefined;

/** Crack's design system, or undefined when this version of Crack has none the UI can use. */
export function findDesignSystem(): DesignSystem | undefined {
  if (!designSystem) {
    const [exports] = palace.modules.lookupModule(palace.modules.withProps(...EXPORTS));
    if (isDesignSystem(exports)) designSystem = exports;
  }
  return designSystem;
}

/** Crack's design system. The UI opens only when it was found (entry.tsx). */
export function crack(): DesignSystem {
  const found = findDesignSystem();
  if (!found) throw new Error("Crack's design system was not found");
  return found;
}

/** A toast of Crack's: a pill at the top of the screen that goes away by itself. */
interface ToastOptions {
  title: string;
  description?: string;
  variant: 'default' | 'error';
}

function hasToasts(exports: unknown): exports is { showToast(options: ToastOptions): unknown } {
  return isRecord(exports) && typeof exports.showToast === 'function';
}

/**
 * Tells the user something with one of Crack's toasts, which show on its own screens, under any
 * modal. What follows " — " in the message is the toast's second line. A Crack without toasts
 * shows nothing.
 */
export function showToast(message: string, tone: 'info' | 'ok' | 'error'): void {
  const [exports] = palace.modules.lookupModule(
    palace.modules.withProps('showToast', 'ToastHost', 'useColors'),
  );
  if (!hasToasts(exports)) return;
  const [title, ...rest] = message.split(' — ');
  exports.showToast({
    title,
    description: rest.join(' — ') || undefined,
    variant: tone === 'error' ? 'error' : 'default',
  });
}

/**
 * Crack's slider with a stop for each of `stepCount`, which its chat model settings draw. The thumb
 * goes to `step`. Its own gesture takes every touch that starts on it, a scroll too, so draw it
 * where no touch reaches it.
 */
type StepSlider = Component<{
  stepCount: number;
  step: number;
  /** What to draw under each stop, centered. */
  renderMarker: (marker: { step: number }) => Node;
}>;

let stepSlider: StepSlider | undefined;

/**
 * Crack's StepSlider, or undefined when this version of Crack has none that can be found. Crack
 * loads it only with its chat model settings, so this loads it, by the parts it is made of. Those
 * load with the image cropper, which the design system exports.
 */
export function findStepSlider(): StepSlider | undefined {
  if (!stepSlider) {
    const { loadDependent, lookupModule, withName } = palace.modules;
    const named = withName('StepSlider');
    let [found] = lookupModule(named);
    if (!found && crack().ImageCropperModal) {
      const parts = ['DefaultThumb', 'DefaultTrack', 'useSharedProgress'].flatMap(
        (name) => lookupModule(withName(name))[1] ?? [],
      );
      if (parts.length === 3) [found] = loadDependent(parts, named);
    }
    stepSlider = found as StepSlider | undefined;
  }
  return stepSlider;
}

/** A Reanimated shared value, read and written from React's thread. */
interface SharedValue<T> {
  get(): T;
  set(next: (previous: T) => T): void;
}

/** A bottom sheet as its `ref` gets it. */
export interface SheetHandle {
  present(): void;
  dismiss(): void;
}

/** Props of @gorhom/bottom-sheet's BottomSheetModal, as far as the plugin sets them. */
interface SheetModalProps {
  /** How far above the screen's bottom the sheet ends. Crack's sheets with a text box set 0 and pad their content instead. */
  bottomInset: number;
  /** Fits the sheet to its content, up to the screen. */
  enableDynamicSizing: boolean;
  enablePanDownToClose: boolean;
  /** "interactive" moves the sheet up with the keyboard while a text box in it has focus. */
  keyboardBehavior: 'interactive';
  keyboardBlurBehavior: 'restore';
  /** Called once the sheet has gone, however it was closed. */
  onDismiss(): void;
}

/**
 * Crack's bottom sheet: @gorhom/bottom-sheet with Crack's `ThemedBottomSheetModal` (module 5125
 * in Crack 2.2.12), a sheet in the `card` color over a backdrop. A sheet draws into the nearest
 * `BottomSheetModalProvider`.
 */
export interface BottomSheet {
  ThemedBottomSheetModal: Component<{
    ref: Ref<SheetHandle | null>;
    modalProps: SheetModalProps;
    onBackdropPress(): void;
    children?: Node;
  }>;
  BottomSheetModalProvider: Component<{ children?: Node }>;
  BottomSheetView: Component<{ style?: Style; children?: Node }>;
  /** A hook for the sheet's content. A text box sets `target` to itself while it has focus, so the sheet makes room for the keyboard. */
  useBottomSheetInternal(): { animatedKeyboardState: SharedValue<{ target?: number }> };
}

function isThemedSheet(exports: unknown): exports is Pick<BottomSheet, 'ThemedBottomSheetModal'> {
  return isRecord(exports) && exports.ThemedBottomSheetModal != null;
}

const GORHOM_EXPORTS = [
  'BottomSheetModal',
  'BottomSheetModalProvider',
  'BottomSheetView',
  'useBottomSheetInternal',
] as const;

function isGorhom(exports: unknown): exports is Omit<BottomSheet, 'ThemedBottomSheetModal'> {
  return isRecord(exports) && GORHOM_EXPORTS.every((name) => exports[name] != null);
}

let bottomSheet: BottomSheet | undefined;

/** Crack's bottom sheet, or undefined when this version of Crack has none the plugin can use. */
export function findBottomSheet(): BottomSheet | undefined {
  if (!bottomSheet) {
    const [themed] = palace.modules.lookupModule(
      palace.modules.withProps('ThemedBottomSheetModal'),
    );
    // The bundle has a second copy of the library, for the updater, that has no provider.
    const [gorhom] = palace.modules.lookupModule(palace.modules.withProps(...GORHOM_EXPORTS));
    if (isThemedSheet(themed) && isGorhom(gorhom)) {
      bottomSheet = {
        ThemedBottomSheetModal: themed.ThemedBottomSheetModal,
        BottomSheetModalProvider: gorhom.BottomSheetModalProvider,
        BottomSheetView: gorhom.BottomSheetView,
        useBottomSheetInternal: gorhom.useBottomSheetInternal,
      };
    }
  }
  return bottomSheet;
}

type ScreenLayout = Component<{ children?: Node }>;

function hasKeyboardScreenLayout(
  exports: unknown,
): exports is { KeyboardScreenLayout: ScreenLayout } {
  return isRecord(exports) && exports.KeyboardScreenLayout != null;
}

/**
 * The root of a screen with text boxes: Crack's `KeyboardScreenLayout`, which pads it by
 * the system bars and shrinks it above the keyboard, so the focused box can scroll into view. A
 * Crack without it gets a view padded by the system bars that stays under the keyboard.
 */
export function keyboardScreenLayout(): ScreenLayout {
  const [exports] = palace.modules.lookupModule(palace.modules.withProps('KeyboardScreenLayout'));
  return hasKeyboardScreenLayout(exports) ? exports.KeyboardScreenLayout : PlainScreenLayout;
}

function PlainScreenLayout(props: { children?: Node }) {
  const insets = useInsets();
  return h(
    crack().View,
    { flex: true, bg: 'background', pt: insets.top, pb: insets.bottom },
    props.children,
  );
}

interface Insets {
  top: number;
  bottom: number;
}

function hasInsetsContext(
  exports: unknown,
): exports is { SafeAreaInsetsContext: Context<Insets | null> } {
  return isRecord(exports) && exports.SafeAreaInsetsContext != null;
}

/** The safe area context of react-native-safe-area-context, which Crack provides at its root. Looked up on first use. */
let insetsContext: Context<Insets | null> | undefined;

/**
 * A hook: how much of the screen's top and bottom the system bars cover. Crack draws edge to edge,
 * and so does a modal over it.
 */
export function useInsets(): Insets {
  if (!insetsContext) {
    const [exports] = palace.modules.lookupModule(
      palace.modules.withProps('SafeAreaInsetsContext'),
    );
    insetsContext = hasInsetsContext(exports)
      ? exports.SafeAreaInsetsContext
      : createContext<Insets | null>(null);
  }
  return useContext(insetsContext) ?? { top: native().StatusBar.currentHeight || 0, bottom: 0 };
}
