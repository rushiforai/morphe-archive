// Adds a row 통계 보기 to MY's 활동 rows, which opens statistics of the crackers and money the account
// spent: totals, a chart, and the stories, chat modes, and extras they went to.
//
// In Crack 2.2.12, MyPageList (module 6683) draws MY's rows as groups, each a VStack of a heading and
// its rows (MyPageListItem, with a leftIcon, a rightIcon, and a title). The numbers come from Crack's
// own API (api.ts), are worked out in breakdown.ts and summary.ts, and are kept in the plugin's
// database (store.ts).
import { master as chartBar } from '@master/icons/data/native/24/sharp/chart-bar';
import { findDesignSystem, masterIcon } from '../../lib/crack.ts';
import { nativeCrackRequest } from '../../lib/crack-chat.ts';
import { openDatabase } from '../../lib/database.ts';
import {
  childrenOf,
  cloneElement,
  h,
  isElement,
  isFunctionComponent,
  withChildren,
} from '../../lib/react.ts';
import type { AnyElement, Node } from '../../lib/react.ts';
import { spendingApi } from './api.ts';
import { migrations } from './migrations.ts';
import { spendingStore } from './store.ts';
import { spendingScreens, TITLE } from './ui.tsx';

const HEADING = '활동';

const RowIcon = masterIcon(chartBar);

/** Whether an element is the heading of the 활동 rows: a box around its text. */
function isHeading(node: Node): boolean {
  return (
    isElement(node) &&
    childrenOf(node).some((text) => isElement(text) && childrenOf(text)[0] === HEADING)
  );
}

function isRow(node: Node): node is AnyElement {
  return isElement(node) && typeof node.props.title === 'string' && isElement(node.props.leftIcon);
}

/** MY's list with the row last in 활동, modeled on another row there, or the list as it is without one. */
function withRow(list: Node, onPress: () => void): Node {
  if (!isElement(list)) {
    return list;
  }
  const groups = childrenOf(list);
  const at = groups.findIndex((group) => isElement(group) && childrenOf(group).some(isHeading));
  const group = groups[at];
  if (!isElement(group)) {
    return list;
  }
  const rows = childrenOf(group);
  const model = rows.find(isRow);
  if (!model || !isElement(model.props.leftIcon)) {
    return list;
  }
  const row = h(model.type, {
    key: `plugin:${TITLE}`,
    title: TITLE,
    leftIcon: cloneElement(model.props.leftIcon, { icon: RowIcon }),
    rightIcon: model.props.rightIcon,
    onPress,
  });
  return withChildren(
    list,
    ...groups.slice(0, at),
    withChildren(group, ...rows, row),
    ...groups.slice(at + 1),
  );
}

palace.plugin({
  id: 'spending-stats',
  name: 'Spending statistics',

  init({ onCleanup, db, logger }) {
    const { orm, ready } = openDatabase(db, migrations);
    const store = spendingStore(spendingApi(nativeCrackRequest()), orm, ready, (message) =>
      logger.error(message),
    );
    onCleanup(() => store.close());
    const { main, all } = spendingScreens(store);
    all.forEach((screen) => onCleanup(screen.register()));

    onCleanup(
      palace.react.wrapComponent<unknown>('MyPageList', (MyPageList) => {
        if (!isFunctionComponent(MyPageList)) {
          return MyPageList;
        }
        // Crack's list renders as part of this component, hooks and all, so the row can go inside.
        return function SpendingMyPageList(props: object) {
          const list = MyPageList(props);
          return findDesignSystem() ? withRow(list, () => main.open()) : list;
        };
      }),
    );
  },
});
