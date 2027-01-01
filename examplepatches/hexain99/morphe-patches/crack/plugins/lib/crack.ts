// Crack's own design system, which plugins draw their settings UI with so it looks and behaves like
// the rest of the app and follows its light and dark theme. The types say what each component takes
// as far as the plugins use it; they were read from Crack's bundle (module 2725), which has
// no types of its own. Components fall back to the light theme without Crack's theme provider.
import type { ResolvedIcon } from '@master/icons/runtime';
import { crackExport, defines } from './modules.ts';
import { createContext, h, native, useContext } from './react.ts';
import type Clipboard from '@react-native-clipboard/clipboard';
import type {
  BottomSheetModal,
  BottomSheetModalProps,
  BottomSheetScrollView,
  BottomSheetView,
  useBottomSheetInternal,
} from '@gorhom/bottom-sheet';
import type { Context, RefObject } from 'react';
import type {
  AccessibilityProps,
  GestureResponderHandlers,
  TextInputProps,
  ViewProps as NativeViewProps,
} from 'react-native';
import type { EdgeInsets } from 'react-native-safe-area-context';
import type * as Svg from 'react-native-svg';
import type { Component, Node, Style } from './react.ts';
import { isRecord } from './util.ts';

/** A color of Crack's theme, by token name. */
export type Color =
  | 'background'
  | 'blackAllMode'
  | 'blue'
  | 'blueForeground'
  | 'border'
  | 'brandForeground'
  | 'brandStroke'
  | 'card'
  | 'destructive'
  | 'dimmed50'
  | 'green'
  | 'lineGray1'
  | 'lineGray2'
  | 'lineGray3'
  | 'lineGray4'
  | 'mutedForeground'
  | 'primary'
  | 'ring'
  | 'secondary'
  | 'violet'
  | 'whiteAllMode'
  | 'yellowStroke';

/** Paddings, and the gap between children, in pixels. */
interface Spacing {
  gap?: number;
  p?: number;
  pt?: number;
  pb?: number;
  ph?: number;
  pv?: number;
}

/** What Crack's components pass on to React Native's View. */
type PassedViewProps = GestureResponderHandlers &
  Pick<
    NativeViewProps,
    | 'accessible'
    | 'accessibilityActions'
    | 'accessibilityLabel'
    | 'accessibilityRole'
    | 'accessibilityValue'
    | 'onAccessibilityAction'
    | 'onLayout'
    | 'pointerEvents'
  >;

type Accessibility = Pick<AccessibilityProps, 'accessibilityLabel' | 'accessibilityRole'>;

interface TypoProps extends Spacing, Accessibility {
  /** 10, 12, 14, 16, 18 pixels. Default "base". */
  size?: '2xs' | 'xs' | 'sm' | 'base' | 'lg';
  /** Default "regular". */
  weight?: 'regular' | 'medium' | 'semibold' | 'bold';
  /** Line height: "none" for a single line in a row, "paragraph" (the default) for running text. */
  leading?: 'paragraph' | 'compact' | 'none';
  /** Default "primary". */
  fontColor?: Color;
  flex?: number;
  numberOfLines?: number;
  onPress?: () => void;
  style?: Style;
  children?: Node;
}

interface ViewProps extends Spacing, PassedViewProps {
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
  LeftElement?: Node;
}

interface PressableProps extends ViewProps, Pick<AccessibilityProps, 'accessibilityState'> {
  /** Not needed inside a trigger that takes the tap itself. */
  onPress?(): void;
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
  /** Drawn before the label in its color, such as a ThemedIcon given only its icon. */
  LeftIcon?: Node;
  onPress(): void;
}

/** A pill to press, 36 high. Crack's filters are a row of them: "primary" is the chosen one and "outline" the others. */
interface ChipProps extends Accessibility, Pick<AccessibilityProps, 'accessibilityState'> {
  label: string;
  variant: 'primary' | 'outline';
  onPress(): void;
}

interface SwitchProps extends Accessibility {
  value: boolean;
  onValueChange(value: boolean): void;
  /** Also the accessibility label, unless `accessibilityLabel` gives another. */
  label?: string;
  description?: string;
  disabled?: boolean;
  hitSlop?: number;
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

/** The icons of Crack's that plugins draw, by Crack's names. A test checks that Crack has each, in one color. */
export const ICON_NAMES = [
  'addressStroke',
  'arrowDownSquareStroke',
  'arrowShortDownStroke',
  'arrowShortRightStroke',
  'arrowShortUpStroke',
  'cancelStroke',
  'checkStroke',
  'copyStroke',
  'documentFill',
  'downloadStroke',
  'editStroke',
  'imagescaleStroke',
  'informationCircleStroke',
  'moreHStroke',
  'moreVStroke',
  'myCharacterFill',
  'searchStroke',
  'settingStroke',
  'shieldWithPersonFill',
  'trashStroke',
  'warningCircleFill',
] as const;
type IconName = (typeof ICON_NAMES)[number];

/** A drawing of Master Icons, such as `master` of `@master/icons/data/native/24/sharp/search`. */
export type MasterIcon = Pick<ResolvedIcon, 'nodes' | 'strokeWidth' | 'opticalSize' | 'corner'>;

/** The shapes masterIcon draws, whose props come from Master Icons' data, unchecked. */
type MasterShapes = Record<
  'Path' | 'Circle' | 'Rect' | 'Ellipse',
  Component<Record<string, unknown>>
>;

interface CrackImage {
  clearDiskCache(): Promise<unknown>;
  clearMemoryCache(): Promise<unknown>;
}

/** Told by its cache from the `Image` of other modules, such as react-native-svg's. */
const definesCrackImage = defines<{ Image: CrackImage }>({
  Image: (value) => isRecord(value) && 'clearDiskCache' in value,
});

/** Crack's image component, or undefined when it cannot be found. */
export const crackImage = (): CrackImage | undefined =>
  palace.modules.lookupModule(definesCrackImage)[0]?.Image;

const svgModule = <Exports>() =>
  palace.modules.lookupModule(palace.modules.withProps<Exports>('Svg', 'Path', 'SvgXml'))[0];

let icons: Record<string, string> | undefined;

/**
 * Crack's icons as SVG strings, by name, or undefined when this version of Crack has none that can
 * be found. Crack loads them with its first long-press menu, so this loads them when an icon is
 * drawn before one. They export nothing until then, but their place among the modules tells them
 * apart: the one module of two parts that each only gather many modules that require nothing.
 */
function findIcons(): Record<string, string> | undefined {
  if (!icons) {
    const { loadByDependencies, lookupModule, withProps } = palace.modules;
    const named = withProps<{ Icons: Record<string, string> }>('Icons');
    const { dependencies } = palace.metro;
    const isIconSet = (id: number) => {
      const parts = dependencies.get(id);
      return parts && parts.length > 50 && parts.every((part) => !dependencies.get(part)?.length);
    };
    let [found] = lookupModule(named);
    if (!found) {
      [found] = loadByDependencies((ids) => ids.length === 2 && ids.every(isIconSet), named);
    }
    icons = found?.Icons;
  }
  return icons;
}

/**
 * One of Crack's icons for an IconButton, a ThemedIcon, or a chat settings row, drawn with Crack's
 * react-native-svg. It draws nothing when this version of Crack has no icon of that name.
 */
export function crackIcon(name: IconName): Component<IconProps> {
  return ({ color, width, height }) => {
    const svg = svgModule<Pick<typeof Svg, 'SvgXml'>>();
    // Crack's drawings are white.
    const xml = findIcons()?.[name]?.replace(/"white"/g, '"currentColor"');
    return svg && xml ? h(svg.SvgXml, { xml, width, height, color }) : null;
  };
}

const MASTER_SHAPES: Record<string, keyof MasterShapes | undefined> = {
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
    if (!shape) {
      throw new Error(`masterIcon cannot draw <${tag}>`);
    }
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
    const svg = svgModule<Pick<typeof Svg, 'Svg' | 'G'> & MasterShapes>();
    if (!svg) {
      return null;
    }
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
  /** Drawn in the button's color and size, such as a ThemedIcon given only its icon. */
  Icon: Node;
  accessibilityLabel: string;
  /** "plain" is transparent with a gray icon. Default "primary". */
  variant?: 'primary' | 'secondary' | 'outline' | 'plain';
  /** Boxes 48, 36, 28; icons 24, 16, 16. Default "large". */
  size?: 'large' | 'medium' | 'small';
  /** In place of the variant's. */
  iconColor?: Color;
  disabled?: boolean;
  onPress(): void;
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

/** A single-line box. Further props go to the TextInput. */
interface InputProps extends TextInputProps {
  value: string;
  onChangeText: (text: string) => void;
  state?: FieldState;
  placeholder?: string;
  /** Shows at the end of the box, which suits a unit. */
  label?: string;
  /** Whether a button that empties the box shows. Default true. */
  clearable?: boolean;
}

/** A search box: Input's look with a search icon in front and a button that empties it. Further props go to the TextInput. */
interface InputBarProps extends TextInputProps {
  value: string;
  onChangeText: (text: string) => void;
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

/** One of a dialog's buttons. */
interface DialogButton {
  label: string;
  /** Does not close the dialog. */
  onPress(): void;
  disabled?: boolean;
  /** Shows a spinner in place of the label and takes no presses. */
  loading?: boolean;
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
  IconButton: Component<IconButtonProps>;
  /** An icon in a color of the theme. `size` is 24 unless given. */
  ThemedIcon: Component<{ icon: Component<IconProps>; color?: Color; size?: number }>;
  /**
   * A screen's header. The "modal" variant needs no navigator; with `onBackPress` it shows a back
   * button and centers the title. The "back" variant needs a navigator; a title that is not text,
   * such as a search box, fills the row after its back button. The "title" variant, which Crack's
   * tabs have, shows no back button.
   */
  NavigationHeader: Component<
    ({ variant: 'modal' | 'back'; onBackPress(): void } | { variant: 'title' }) & {
      title: Node;
      /** Default "primary". */
      titleColor?: Color;
      /** Default "primary". */
      backIconColor?: Color;
      /** Default "background". */
      bg?: Color;
      divider?: boolean;
      /** Drawn at the header's right end, such as an IconButton. */
      RightSlot?: Node;
    }
  >;
  /** Resolves to the button pressed, or "dismissed" when the user backs out. */
  showDialog: (options: DialogOptions) => Promise<'primary' | 'secondary' | 'dismissed'>;
  /** The panel showDialog draws, without its window or backdrop. */
  DialogView: Component<
    Pick<DialogOptions, 'title' | 'description' | 'size' | 'children'> & {
      primaryButton?: DialogButton;
      secondaryButton?: DialogButton;
    }
  >;
  RadioGroup: Component<RadioGroupProps>;
  RadioItem: Component<RadioItemProps>;
  InputBar: Component<InputBarProps>;
  /** A 6 high track in `secondary` whose bar, in `brand`, animates to `value`, from 0 to 100. */
  Progress: Component<{ value: number }>;
  // The rest is not needed to find the design system.
  Badge?: Component<BadgeProps>;
  Chip?: Component<ChipProps>;
  /** The box of a checkbox alone, which takes no presses. */
  CheckboxButton?: Component<{ checked: boolean }>;
}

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
  'IconButton',
  'ThemedIcon',
  'NavigationHeader',
  'showDialog',
  'DialogView',
  'RadioGroup',
  'RadioItem',
  'InputBar',
  'Progress',
] as const;

let designSystem: DesignSystem | undefined;

/** Crack's design system, or undefined when this version of Crack has none the UI can use. */
export function findDesignSystem(): DesignSystem | undefined {
  return (designSystem ??= palace.modules.lookupModule(
    palace.modules.withProps<DesignSystem>(...EXPORTS),
  )[0]);
}

/** Crack's design system. The UI opens only when it was found (entry.tsx). */
export function crack(): DesignSystem {
  const found = findDesignSystem();
  if (!found) {
    throw new Error("Crack's design system was not found");
  }
  return found;
}

/** A hook: the theme's colors now, for a style, which takes no color names. */
export function useThemeColors(): Partial<Record<Color, string>> {
  const [theme] = palace.modules.lookupModule(
    palace.modules.withProps<{ useColors(): { colors?: Record<Color, string> } }>(
      'Typo',
      'useColors',
    ),
  );
  return theme?.useColors().colors ?? {};
}

interface Tabs {
  /** A row of tabs. */
  Tabs: Component<{
    variant: 'pill' | 'underline';
    value: string;
    onValueChange(value: string): void;
    children?: Node;
  }>;
  TabsItem: Component<{ value: string; label: string }>;
}

/** Crack's tabs, which its design system does not export, or undefined when this version of Crack has none. */
export const findTabs = (): Tabs | undefined =>
  palace.modules.lookupModule(palace.modules.withProps<Tabs>('Tabs', 'TabsItem', 'DialogLayer'))[0];

/** A toast of Crack's: a pill at the top of the screen that goes away by itself. */
interface ToastOptions {
  title: string;
  description?: string;
  variant: 'default' | 'error';
}

/**
 * Tells the user something with one of Crack's toasts, which show on its own screens, under any
 * modal. What follows " — " in the message is the toast's second line. A Crack without toasts
 * shows nothing.
 */
export function showToast(message: string, tone: 'info' | 'ok' | 'error'): void {
  const [exports] = palace.modules.lookupModule(
    palace.modules.withProps<{ showToast(options: ToastOptions): void }>(
      'showToast',
      'ToastHost',
      'useColors',
    ),
  );
  const [title, ...rest] = message.split(' — ');
  exports?.showToast({
    title,
    description: rest.join(' — ') || undefined,
    variant: tone === 'error' ? 'error' : 'default',
  });
}

type Copy = (text: string) => void;

/**
 * Copies text with Crack's own clipboard: its useCopyClipboard helper, or the clipboard library it
 * wraps. Undefined when neither has loaded.
 */
export function findCopy(): Copy | undefined {
  // Not a hook despite its name: it returns the same function every time.
  const copy = crackExport<() => Copy | undefined>('useCopyClipboard')?.();
  if (copy) {
    return copy;
  }
  const [library] = palace.modules.lookupModule(
    (exports): exports is { Clipboard: typeof Clipboard } =>
      isRecord(exports) &&
      isRecord(exports.Clipboard) &&
      typeof exports.Clipboard.setString === 'function',
  );
  return library && ((text) => library.Clipboard.setString(text));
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
 * loads it only with its chat model settings, so this loads it. It exports nothing until then, but
 * its place among the modules tells it apart: it leaves Reanimated to its parts, which are a hook
 * that needs only React and Reanimated, and a base that two of the others need too.
 */
export function findStepSlider(): StepSlider | undefined {
  if (!stepSlider) {
    const { loadByDependencies, lookupModule, withName, withProps } = palace.modules;
    const { dependencies } = palace.metro;
    const named = withName<StepSlider>('StepSlider');
    const needs = (id: number, other: number) => dependencies.get(id)?.includes(other);
    let [found] = lookupModule(named);
    const [, reanimated] = lookupModule(
      withProps('useSharedValue', 'withDecay', 'withTiming', 'cancelAnimation'),
    );
    if (!found && reanimated !== undefined) {
      [found] = loadByDependencies((ids) => {
        const animated = ids.filter((id) => needs(id, reanimated));
        return (
          !ids.includes(reanimated) &&
          animated.some((id) => dependencies.get(id)?.length === 2) &&
          animated.some((base) => ids.filter((id) => needs(id, base)).length > 1)
        );
      }, named);
    }
    stepSlider = found;
  }
  return stepSlider;
}

/**
 * Crack's bottom sheet: @gorhom/bottom-sheet with Crack's `ThemedBottomSheetModal` (module 5463),
 * a sheet in the `card` color over a backdrop, drawn above every screen.
 */
export interface BottomSheet {
  ThemedBottomSheetModal: Component<{
    ref: RefObject<BottomSheetModal | null>;
    modalProps: Partial<BottomSheetModalProps>;
    onBackdropPress(): void;
    /** Android's back button, while `modalProps.enablePanDownToClose` is false. Otherwise it closes the sheet. */
    onBackPress?: () => void;
    children?: Node;
  }>;
  BottomSheetView: typeof BottomSheetView;
  /** A ScrollView whose drags the sheet leaves alone until it is scrolled to its top. */
  BottomSheetScrollView: typeof BottomSheetScrollView;
  /** A hook for the sheet's content. A text box sets `target` to itself while it has focus, so the sheet makes room for the keyboard. */
  useBottomSheetInternal: typeof useBottomSheetInternal;
}

const GORHOM_EXPORTS = [
  'BottomSheetModal',
  'BottomSheetView',
  'BottomSheetScrollView',
  'useBottomSheetInternal',
] as const;

let bottomSheet: BottomSheet | undefined;

/** Crack's bottom sheet, or undefined when this version of Crack has none the plugin can use. */
export function findBottomSheet(): BottomSheet | undefined {
  if (!bottomSheet) {
    const { lookupModule, lookupModules, withProps } = palace.modules;
    const [themed, themedId] = lookupModule(
      withProps<Pick<BottomSheet, 'ThemedBottomSheetModal'>>('ThemedBottomSheetModal'),
    );
    // The bundle has several copies of the library. The sheet's content must use the copy the
    // sheet is drawn with, or its hooks find no sheet.
    const dependencies = (themedId !== undefined && palace.metro.dependencies.get(themedId)) || [];
    const [gorhom] =
      lookupModules(withProps<Omit<BottomSheet, 'ThemedBottomSheetModal'>>(...GORHOM_EXPORTS)).find(
        ([, id]) => dependencies.includes(id),
      ) ?? [];
    if (themed && gorhom) {
      bottomSheet = {
        ThemedBottomSheetModal: themed.ThemedBottomSheetModal,
        BottomSheetView: gorhom.BottomSheetView,
        BottomSheetScrollView: gorhom.BottomSheetScrollView,
        useBottomSheetInternal: gorhom.useBottomSheetInternal,
      };
    }
  }
  return bottomSheet;
}

/**
 * A hook for a text box in a sheet's content: the props that tell the sheet it has focus, so the
 * sheet moves up with the keyboard. Crack's own sheets use text boxes that do this themselves.
 */
export function useSheetFocus(sheet: BottomSheet): Pick<TextInputProps, 'onFocus' | 'onBlur'> {
  const { animatedKeyboardState } = sheet.useBottomSheetInternal();
  return {
    onFocus({ nativeEvent: { target } }) {
      animatedKeyboardState.set((state) => ({ ...state, target }));
    },
    onBlur({ nativeEvent: { target } }) {
      if (animatedKeyboardState.get().target === target) {
        animatedKeyboardState.set((state) => ({ ...state, target: undefined }));
      }
    },
  };
}

type ScreenLayout = Component<{ children?: Node }>;

/**
 * The root of a screen with text boxes: Crack's `KeyboardScreenLayout`, which pads it by
 * the system bars and shrinks it above the keyboard, so the focused box can scroll into view. A
 * Crack without it gets a view padded by the system bars that stays under the keyboard.
 */
export function keyboardScreenLayout(): ScreenLayout {
  return crackExport<ScreenLayout>('KeyboardScreenLayout') ?? PlainScreenLayout;
}

function PlainScreenLayout(props: { children?: Node }) {
  const insets = useInsets();
  return h(
    crack().View,
    { flex: true, bg: 'background', pt: insets.top, pb: insets.bottom },
    props.children,
  );
}

/** The safe area context of react-native-safe-area-context, which Crack provides at its root. Looked up on first use. */
let insetsContext: Context<EdgeInsets | null> | undefined;

/**
 * A hook: how much of the screen's top and bottom the system bars cover. Crack draws edge to edge,
 * and so does a modal over it.
 */
export function useInsets(): Pick<EdgeInsets, 'top' | 'bottom'> {
  insetsContext ??=
    crackExport<Context<EdgeInsets | null>>('SafeAreaInsetsContext') ??
    createContext<EdgeInsets | null>(null);
  return useContext(insetsContext) ?? { top: native().StatusBar.currentHeight || 0, bottom: 0 };
}
