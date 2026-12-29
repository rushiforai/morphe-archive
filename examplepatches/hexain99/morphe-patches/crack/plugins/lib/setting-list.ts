// Adding a row to Crack's settings list (SettingList), the list on the app's settings screen. More
// than one plugin adds a row, each by wrapping the list, so one plugin's wrapper may get what
// another's rendered: the list inside a fragment, next to that plugin's modal.
import { findDesignSystem } from './crack.ts';
import {
  childrenOf,
  cloneElement,
  h,
  isElement,
  isFragment,
  wrapFunction,
  native,
  withChildren,
} from './react.ts';
import type { ReactElement } from 'react';
import type { Node } from './react.ts';

/** The props of a row of the list that leads somewhere (MyPageListItem): `rightIcon` is its chevron. */
interface ListItemProps {
  title: string;
  rightIcon: Node;
  onPress?: () => void;
}

function isLinkRow(node: Node): node is ReactElement<ListItemProps> {
  if (!isElement(node)) {
    return false;
  }
  const props: Record<string, unknown> = node.props;
  return typeof props.title === 'string' && props.rightIcon != null;
}

function hasTitle(node: Node, title: string): boolean {
  return isElement(node) && (node.props as Record<string, unknown>).title === title;
}

/** The keys of the groups of plugins' rows, so each plugin's wrapper finds the group another made. */
const SECTION = 'plugin:settings';
const MEMORY_SECTION = 'plugin:memory';

/**
 * Where a row goes: right after the row titled `after`, or last in the group that the plugins that
 * keep a chat's long-term memory share.
 */
export type SettingRowPlace = { after: string } | { group: 'memory' };

/**
 * The list with the row added, or undefined when it is not groups of rows. The row goes right after
 * the row titled `after`, last in the memory plugins' group, or, without a place, first in the
 * plugins' own group. The plugins' group goes after the first group of rows that lead somewhere
 * (내 정보 to 테마), and the memory plugins' after both. Each is set off by a copy of Crack's divider
 * and modeled on that first group. The row is modeled on the first row that leads somewhere: the same
 * component with the same chevron. Crack's settings screen does not scroll, so the list goes in a
 * scroll view unless it is in one.
 */
function addRow(
  list: Node,
  title: string,
  onPress: () => void,
  place?: SettingRowPlace,
  scrolled = false,
): Node | undefined {
  if (!isElement(list)) {
    return undefined;
  }
  const children = childrenOf(list);
  const { ScrollView } = native();
  const isScroll = list.type === ScrollView;
  if (isFragment(list) || isScroll) {
    // Another plugin's wrapper rendered this: the list is one of the fragment's or scroll view's children.
    for (let i = 0; i < children.length; i++) {
      const changed = addRow(children[i], title, onPress, place, scrolled || isScroll);
      if (changed !== undefined) {
        return withChildren(list, ...children.slice(0, i), changed, ...children.slice(i + 1));
      }
    }
    return undefined;
  }
  const model = children
    .flatMap((group) => (isElement(group) ? childrenOf(group) : []))
    .find(isLinkRow);
  if (!model) {
    return undefined;
  }
  const row = h(model.type, {
    key: `plugin:${title}`,
    title,
    rightIcon: model.props.rightIcon,
    onPress,
  });
  const after = place && 'after' in place ? place.after : undefined;
  const key = place && 'group' in place ? MEMORY_SECTION : SECTION;
  const byAfter =
    after === undefined
      ? -1
      : children.findIndex(
          (group) => isElement(group) && childrenOf(group).some((node) => hasTitle(node, after)),
        );
  const at =
    byAfter >= 0 ? byAfter : children.findIndex((group) => isElement(group) && group.key === key);
  let changed: Node;
  const group = children[at];
  if (isElement(group)) {
    const rows = childrenOf(group);
    const first = key === MEMORY_SECTION ? rows.length : 0;
    const index =
      byAfter >= 0 && after !== undefined
        ? rows.findIndex((node) => hasTitle(node, after)) + 1
        : first;
    changed = withChildren(
      list,
      ...children.slice(0, at),
      withChildren(group, ...rows.slice(0, index), row, ...rows.slice(index)),
      ...children.slice(at + 1),
    );
  } else {
    const first = children.findIndex(
      (group) => isElement(group) && childrenOf(group).some(isLinkRow),
    );
    const model = children[first];
    if (!isElement(model)) {
      return undefined;
    }
    const settings =
      key === MEMORY_SECTION
        ? children.findIndex((group) => isElement(group) && group.key === SECTION)
        : -1;
    const end = Math.max(first, settings) + 1;
    const divider = children.find((node) => isElement(node) && childrenOf(node).length === 0);
    const section = cloneElement(model, { key }, row);
    changed = withChildren(
      list,
      ...children.slice(0, end),
      ...(isElement(divider) ? [cloneElement(divider, { key: `${key}:divider` })] : []),
      section,
      ...children.slice(end),
    );
  }
  return scrolled ? changed : h(ScrollView, null, changed);
}

/**
 * Adds a row titled `title` to Crack's settings list at `place`, or first in the plugins' own group
 * between 테마 and 서비스 이용약관 without one or when there is no row titled `after`, and makes the
 * list scroll, since the added rows can push Crack's past the bottom of the screen. Crack's list
 * renders as part of the wrapper, hooks and all, so that the row goes among its rows instead of
 * next to the list. A list that is not groups of rows, as a later Crack's might be, and a Crack
 * whose design system cannot be found get no row. Returns the undo.
 */
export function registerSettingRow(
  title: string,
  onPress: () => void,
  place?: SettingRowPlace,
): PalaceUndo {
  let registered = true;
  const unwrap = wrapFunction('SettingList', (SettingList) => {
    return function PluginSettingList(props: object) {
      const list = SettingList(props);
      return registered && findDesignSystem()
        ? (addRow(list, title, onPress, place) ?? list)
        : list;
    };
  });
  return () => {
    registered = false;
    unwrap();
  };
}
