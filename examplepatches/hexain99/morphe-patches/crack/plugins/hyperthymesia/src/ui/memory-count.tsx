import type { BottomSheetModal } from '@gorhom/bottom-sheet';
import type { Contributor } from '../../../chat/src/api.ts';
import { LIST_ID, SPEECH_ID } from '../compose/preview.ts';
import { nodeOfChip } from '../deliver/delivery.ts';
import { crack, crackIcon, findBottomSheet, useInsets } from '../../../lib/crack.ts';
import { Fragment, h, native, useEffect, useRef, useState } from '../../../lib/react.ts';

const Arrow = crackIcon('arrowShortRightStroke');

interface Item {
  id: string;
  title: string;
  text?: string;
  /** Whether it is left out for space. */
  over?: boolean;
  onPress: () => void;
  onRemove?: () => void;
}

export const DraftMemories: NonNullable<Contributor['AutoChips']> = ({ items }) => (
  <MemoryCount
    draft
    items={items.map(({ chip, over, onPress, onRemove }) => ({
      id: nodeOfChip(chip.id),
      title: chip.title,
      text: chip.text,
      over,
      onPress,
      onRemove,
    }))}
  />
);

const isGroup = (item: Item) => item.id === LIST_ID || item.id === SPEECH_ID;

/** The items going along that stand for several memories each. */
const groupsOf = (items: ReadonlyArray<Item>) =>
  items.filter((item) => !item.over && isGroup(item));

/** How many memories the items stand for. */
const countOf = (items: ReadonlyArray<Item>) =>
  items.reduce((sum, item) => sum + (isGroup(item) ? (item.text?.split('\n').length ?? 0) : 1), 0);

export function MemoryCount({ items, draft }: { items: ReadonlyArray<Item>; draft?: boolean }) {
  const { Pressable, ThemedIcon, Typo } = crack();
  const [open, setOpen] = useState(false);
  const groups = groupsOf(items);
  const over = items.filter((item) => item.over);
  const label = [
    `자동 ${items.length - groups.length - over.length}개`,
    ...groups.map((item) => item.title),
    ...(over.length ? [`한도 초과 ${countOf(over)}개`] : []),
  ].join(' · ');
  return (
    <Fragment>
      <Pressable
        row
        items="center"
        gap={4}
        accessibilityRole="button"
        accessibilityLabel={label}
        pressedEffect
        border
        rounded={12}
        bg="card"
        style={{ paddingHorizontal: 10, paddingVertical: 4 }}
        onPress={() => setOpen(true)}
      >
        <Typo size="xs" leading="none" fontColor="primary" style={{ flexShrink: 1 }}>
          {label}
        </Typo>
        <ThemedIcon icon={Arrow} size={12} color="mutedForeground" />
      </Pressable>
      {open ? <MemorySheet items={items} draft={draft} onClose={() => setOpen(false)} /> : null}
    </Fragment>
  );
}

function MemorySheet({
  items,
  draft,
  onClose,
}: {
  items: ReadonlyArray<Item>;
  draft?: boolean;
  onClose: () => void;
}) {
  const { Pressable, Typo, View, ThemedIcon, Button, Divider } = crack();
  const sheet = findBottomSheet();
  const ref = useRef<BottomSheetModal | null>(null);
  const { bottom } = useInsets();
  useEffect(() => {
    native().Keyboard.dismiss();
    ref.current?.present();
  }, []);
  const close = () => (ref.current ? ref.current.dismiss() : onClose());
  const groups = groupsOf(items);
  const over = items.filter((item) => item.over);
  const auto = items.filter((item) => !item.over && !groups.includes(item));
  const total = countOf(groups) + auto.length;
  const row = (item: Item) => (
    <Fragment key={item.id}>
      <View row items="center">
        <Pressable
          row
          flex
          items="center"
          gap={8}
          pv={12}
          pressedEffect
          accessibilityRole="button"
          accessibilityLabel={`${draft ? '붙일 내용' : '보낸 기억'} ${item.title}`}
          onPress={item.onPress}
        >
          <Typo size="sm" flex={1} fontColor={item.over ? 'mutedForeground' : undefined}>
            {item.title}
          </Typo>
          <ThemedIcon icon={Arrow} size={16} color="mutedForeground" />
        </Pressable>
        {item.onRemove ? (
          <Pressable
            accessibilityRole="button"
            accessibilityLabel={`${item.title} 빼기`}
            onPress={item.onRemove}
            pressedEffect
            ph={12}
            pv={12}
          >
            <Typo size="sm" fontColor="mutedForeground">
              ✕
            </Typo>
          </Pressable>
        ) : null}
      </View>
      <Divider />
    </Fragment>
  );
  const header = (
    <View row items="center" justify="between" ph={16} pt={20} pb={8}>
      <Typo
        weight="semibold"
        accessibilityRole="header"
      >{`자동으로 ${draft ? '붙일' : '붙인'} 기억 ${total}개`}</Typo>
      <Button label="닫기" size="default" variant="plain" onPress={close} />
    </View>
  );
  const list = (
    <View ph={16} pb={bottom + 12}>
      {groups.map(row)}
      {groups.length ? (
        <Typo size="xs" fontColor="mutedForeground" pt={12}>{`자동 ${auto.length}개`}</Typo>
      ) : null}
      {auto.map(row)}
      {over.length ? (
        <View pt={20}>
          <Typo size="xs" fontColor="destructive">{`한도 초과 ${countOf(over)}개`}</Typo>
          <Typo size="xs" fontColor="mutedForeground" pt={4}>
            한도를 넘어 이번 메시지에는 붙지 않습니다.
          </Typo>
          {over.map(row)}
        </View>
      ) : null}
    </View>
  );
  if (!sheet) {
    return (
      <View width="100%">
        {header}
        {list}
      </View>
    );
  }
  const { ThemedBottomSheetModal, BottomSheetScrollView } = sheet;
  return (
    <ThemedBottomSheetModal
      ref={ref}
      onBackdropPress={close}
      modalProps={{
        bottomInset: 0,
        enableDynamicSizing: false,
        snapPoints: ['75%'],
        enablePanDownToClose: true,
        onDismiss: onClose,
      }}
    >
      <View flex>
        {header}
        <BottomSheetScrollView style={{ flex: 1 }} keyboardShouldPersistTaps="handled">
          {list}
        </BottomSheetScrollView>
      </View>
    </ThemedBottomSheetModal>
  );
}
