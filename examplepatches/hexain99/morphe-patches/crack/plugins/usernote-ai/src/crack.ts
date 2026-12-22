// Crack's design system as far as the AI panel uses it, found by export name. The props were read
// from Crack 2.2.12's bundle (module 2523) and match the lore injector's use of the same components.
import { type Component, type Node, type Style } from '../../lib/react.ts';
import { isRecord } from '../../lib/util.ts';

interface Spacing {
  gap?: number;
  mt?: number;
  pt?: number;
  pb?: number;
  ph?: number;
  pv?: number;
}

interface Box extends Spacing {
  row?: boolean;
  justify?: 'center' | 'end' | 'between';
  items?: 'center';
  /** A border in `borderColor`, or in the theme's border color: `true` for 1 pixel, or its width. */
  border?: boolean | number;
  borderColor?: 'lineGray1';
  rounded?: number;
  width?: number;
  height?: number;
  style?: Style;
  children?: Node;
}

export interface SelectOption {
  value: string;
  label: string;
}

interface DesignSystem {
  Typo: Component<
    Spacing & {
      size?: 'xs' | 'sm';
      weight?: 'medium' | 'semibold';
      leading?: 'none';
      fontColor?: 'mutedForeground' | 'destructive' | 'lineGray2';
      flex?: number;
      accessibilityRole?: 'header';
      children?: Node;
    }
  >;
  View: Component<Box>;
  /** Dims while pressed only with `pressedEffect`. */
  Pressable: Component<
    Box & {
      pressedEffect?: boolean;
      accessibilityRole?: 'button';
      accessibilityLabel?: string;
      accessibilityState?: { expanded?: boolean };
      onPress(): void;
    }
  >;
  Button: Component<{
    label: string;
    variant?: 'primary' | 'outline';
    size?: 'default' | 'small';
    disabled?: boolean;
    onPress(): void;
  }>;
  /** Multiline unless textInputProps says otherwise. */
  TextField: Component<{
    value: string;
    onChangeText(text: string): void;
    placeholder: string;
    minHeight?: number;
    textInputProps?: {
      accessibilityLabel?: string;
      multiline?: boolean;
      autoCapitalize?: 'none';
      autoCorrect?: boolean;
    };
  }>;
  Input: Component<{
    value: string;
    onChangeText(text: string): void;
    placeholder?: string;
    accessibilityLabel?: string;
    secureTextEntry?: boolean;
    autoCapitalize?: 'none';
    autoCorrect?: boolean;
  }>;
  Select: {
    Root: Component<{
      currentOption: SelectOption | null;
      onChange(option: SelectOption): void;
      children?: Node;
    }>;
    Trigger: Component<object>;
    Content: Component<{ children?: Node }>;
    Item: Component<SelectOption & { children?: Node }>;
    ItemText: Component<{ children?: Node }>;
    ItemIndicator: Component<object>;
  };
  Divider: Component<object>;
}

const SELECT_PARTS = ['Root', 'Trigger', 'Content', 'Item', 'ItemText', 'ItemIndicator'] as const;
const EXPORTS = [
  'Typo',
  'View',
  'Pressable',
  'Button',
  'TextField',
  'Input',
  'Select',
  'Divider',
] as const;

function isDesignSystem(exports: unknown): exports is DesignSystem {
  if (!isRecord(exports) || !EXPORTS.every((name) => exports[name] != null)) return false;
  const select = exports.Select;
  return isRecord(select) && SELECT_PARTS.every((part) => select[part] != null);
}

let designSystem: DesignSystem | undefined;

/** Crack's design system, or undefined when this version of Crack has none the panel can use. */
export function findDesignSystem(): DesignSystem | undefined {
  if (!designSystem) {
    const [exports] = palace.modules.lookupModule(palace.modules.withProps(...EXPORTS));
    if (isDesignSystem(exports)) designSystem = exports;
  }
  return designSystem;
}

/** Crack's design system. The panel is offered only when it was found. */
export function crack(): DesignSystem {
  const found = findDesignSystem();
  if (!found) throw new Error("Crack's design system was not found");
  return found;
}

/**
 * Copies text with Crack's own clipboard: its useCopyClipboard helper, or the clipboard library it
 * wraps. Undefined when neither has loaded.
 */
export function findCopy(): ((text: string) => void) | undefined {
  const [helper] = palace.modules.lookupModule(palace.modules.withProps('useCopyClipboard'));
  if (isRecord(helper) && typeof helper.useCopyClipboard === 'function') {
    // Not a hook despite its name: it returns the same function every time.
    const copy: unknown = (helper.useCopyClipboard as () => unknown)();
    if (typeof copy === 'function') return (text) => (copy as (text: string) => void)(text);
  }
  const [library] = palace.modules.lookupModule(
    (exports) =>
      isRecord(exports) &&
      isRecord(exports.Clipboard) &&
      typeof exports.Clipboard.setString === 'function',
  );
  if (isRecord(library) && isRecord(library.Clipboard)) {
    const clipboard = library.Clipboard as { setString(text: string): void };
    return (text) => clipboard.setString(text);
  }
  return undefined;
}
