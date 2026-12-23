// The screen where a chat chooses what is added to its messages, opened from a row in the chat's
// settings screen: one card for each plugin that contributes, with a handle to move it, its name,
// which opens the plugin's own settings, and its switch for this chat. The order of the cards is
// the order the plugins get space in when a message runs short, never where their blocks go.
//
// The cards are dragged in Crack's own list, the one its home tab order screen uses (Crack 2.2.12,
// modules 7872 and 7873), held by a long press on the handle. Crack loads that list with the first
// screen that uses it, so until then, and in a Crack without it, each card has buttons that move it
// up and down. A Crack whose components cannot be found gets no row.
import type { DraggableFlatListProps } from 'react-native-draggable-flatlist';
import type { Contributor, Room } from './api.ts';
import type { Coordinator } from './coordinator.ts';
import type { Rooms, Row } from './rooms.ts';
import { master as layers } from '@master/icons/data/native/24/sharp/layers';
import { CHAT_SETTINGS_FIRST_TITLE, registerChatSettingRow } from '../../lib/chat-screen.ts';
import { crack, keyboardScreenLayout, masterIcon } from '../../lib/crack.ts';
import { Note, Section } from '../../lib/kit.tsx';
import { Fragment, h, native, useEffect, useState } from '../../lib/react.ts';
import type { Component, Node } from '../../lib/react.ts';
import { defineScreen, ScreenPage } from '../../lib/screen.tsx';
import type { Navigation } from '../../lib/screen.tsx';
import { errorMessage } from '../../lib/util.ts';

const TITLE = '메시지에 붙이는 내용';
const ROW_TITLE = '붙일 내용과 순서';
const ORDER_TITLE = '자리가 모자랄 때 먼저 붙일 순서';
const ORDER_NOTE =
  '위에 있는 것이 먼저 들어갑니다. 직접 고른 내용은 언제나 먼저입니다. 순서는 메시지 안에서의 위치를 바꾸지 않습니다.';
const DRAG_NOTE = '≡를 길게 눌러 옮깁니다.';
const RowIcon = masterIcon(layers);
const UNREADABLE =
  '이 설정을 읽지 못했습니다. 읽을 수 있을 때까지 메시지에 아무것도 붙이지 않습니다. 화면을 다시 열면 다시 읽습니다.';
const NONE = '메시지에 내용을 붙이는 플러그인이 없습니다.';
const POSITIONS = { before: '메시지 앞에 붙임', after: '메시지 뒤에 붙임' };

export interface SettingsUiDeps {
  coordinator: Pick<Coordinator, 'contributors' | 'defaultOn' | 'onChange'>;
  rooms: Rooms;
  warn: (message: string) => void;
}

/** Its types ask for a list it may change, but it only copies `data`. */
type DragListProps = Omit<DraggableFlatListProps<Row>, 'data'> & { data: ReadonlyArray<Row> };

/** Crack's draggable list, or undefined while its module has not loaded. */
function dragList(): Component<DragListProps> | undefined {
  const [exports] = palace.modules.lookupModule(
    palace.modules.withProps<{ default?: Component<DragListProps> }>(
      'ScaleDecorator',
      'NestableDraggableFlatList',
    ),
  );
  return exports?.default;
}

function Card(props: {
  name: string;
  status: string;
  on: boolean;
  disabled: boolean;
  lifted?: boolean;
  handle: Node;
  onOpen: () => void;
  onToggle: (on: boolean) => void;
}) {
  const { Pressable, Switch, Typo, View } = crack();
  return (
    <View
      row
      items="center"
      gap={8}
      bg="secondary"
      rounded={8}
      style={{
        paddingVertical: 10,
        paddingLeft: 4,
        paddingRight: 12,
        opacity: props.lifted ? 0.7 : 1,
      }}
    >
      {props.handle}
      <Pressable
        flex
        gap={4}
        pressedEffect
        accessibilityRole="button"
        accessibilityLabel={`${props.name} 설정`}
        style={{ opacity: props.on ? 1 : 0.5 }}
        onPress={props.onOpen}
      >
        <Typo size="sm" weight="medium" leading="none" numberOfLines={1}>
          {props.name}
        </Typo>
        {props.status ? <Note text={props.status} /> : null}
      </Pressable>
      <Switch
        accessibilityLabel={props.name}
        value={props.on}
        disabled={props.disabled}
        onValueChange={props.onToggle}
      />
    </View>
  );
}

function MoveButton(props: {
  label: string;
  sign: string;
  disabled: boolean;
  onPress: () => void;
}) {
  const { Pressable, Typo } = crack();
  return (
    <Pressable
      width={32}
      height={32}
      items="center"
      justify="center"
      pressedEffect
      hitSlop={4}
      accessibilityRole="button"
      accessibilityLabel={props.label}
      disabled={props.disabled}
      onPress={props.onPress}
    >
      <Typo size="sm" leading="none" fontColor={props.disabled ? 'mutedForeground' : 'lineGray1'}>
        {props.sign}
      </Typo>
    </Pressable>
  );
}

function ContributionsScreen(props: SettingsUiDeps & { room: Room; navigation: Navigation }) {
  const { coordinator, rooms, room, warn } = props;
  const { NavigationHeader, Typo, View } = crack();
  const [, setTick] = useState(0);
  useEffect(() => {
    const refresh = () => setTick((tick) => tick + 1);
    const stops = [rooms.onChange(refresh), coordinator.onChange(refresh)];
    void rooms.retry();
    return () => stops.forEach((stop) => stop());
  }, []);
  const loaded = rooms.state() === 'ready';
  const note = (text: string) => (rooms.state() === 'unreadable' ? UNREADABLE : text);

  const contributors = new Map<string, Contributor>(
    coordinator.contributors(room).map(({ pluginId, contributor }) => [pluginId, contributor]),
  );
  const ids = [...contributors.keys()];
  const rows = rooms.rows(room, ids, coordinator.defaultOn(room));
  /** Asks the plugin, whose answer is its own code's: one that fails counts as none. */
  const asked = <T,>(pluginId: string, what: string, ask: (contributor: Contributor) => T) => {
    const contributor = contributors.get(pluginId);
    try {
      return contributor && ask(contributor);
    } catch (error) {
      warn(`${pluginId} could not ${what}: ${errorMessage(error)}`);
      return undefined;
    }
  };
  const card = (row: Row, handle: Node, lifted?: boolean) => {
    const position = asked(row.pluginId, 'say where its block goes', (each) => each.position(room));
    return (
      <Card
        name={contributors.get(row.pluginId)?.name || row.pluginId}
        status={position ? POSITIONS[position] : ''}
        on={row.on}
        disabled={!loaded}
        lifted={lifted}
        handle={handle}
        onOpen={() => asked(row.pluginId, 'open its settings', (each) => each.openSettings(room))}
        onToggle={(on) => rooms.setOn(room, row.pluginId, on)}
      />
    );
  };
  const nameOf = (row: Row) => contributors.get(row.pluginId)?.name || row.pluginId;

  const List = rows.length ? dragList() : undefined;
  if (!List) {
    return (
      <ScreenPage title={TITLE} navigation={props.navigation}>
        <Section title={ORDER_TITLE}>
          <Note text={note(rows.length ? ORDER_NOTE : NONE)} />
          <View gap={8}>
            {rows.map((row, at) => (
              <Fragment key={row.pluginId}>
                {card(
                  row,
                  <View>
                    <MoveButton
                      label={`${nameOf(row)} 위로`}
                      sign="↑"
                      disabled={!loaded || at === 0}
                      onPress={() => rooms.move(room, row.pluginId, at - 1, ids)}
                    />
                    <MoveButton
                      label={`${nameOf(row)} 아래로`}
                      sign="↓"
                      disabled={!loaded || at === rows.length - 1}
                      onPress={() => rooms.move(room, row.pluginId, at + 1, ids)}
                    />
                  </View>,
                )}
              </Fragment>
            ))}
          </View>
        </Section>
      </ScreenPage>
    );
  }

  const { TouchableOpacity } = native();
  const Layout = keyboardScreenLayout();
  return (
    <Layout>
      <NavigationHeader
        variant="modal"
        title={TITLE}
        divider
        onBackPress={() => props.navigation.goBack()}
      />
      <List
        data={rows}
        keyExtractor={(row) => row.pluginId}
        containerStyle={{ flex: 1 }}
        contentContainerStyle={{ paddingBottom: 48 }}
        ListHeaderComponent={
          <View ph={20} pt={20} pb={12} gap={12}>
            <Typo
              accessibilityRole="header"
              size="sm"
              weight="semibold"
              fontColor="lineGray2"
              leading="none"
            >
              {ORDER_TITLE}
            </Typo>
            <Note text={note(`${ORDER_NOTE} ${DRAG_NOTE}`)} />
          </View>
        }
        renderItem={({ item, drag, isActive }) => (
          <View ph={20} pb={8}>
            {card(
              item,
              <TouchableOpacity
                activeOpacity={1}
                disabled={!loaded || isActive}
                hitSlop={4}
                accessibilityRole="button"
                accessibilityLabel={`${nameOf(item)} 순서 옮기기`}
                onLongPress={drag}
                style={{ width: 32, height: 32, alignItems: 'center', justifyContent: 'center' }}
              >
                <Typo size="base" leading="none" fontColor="lineGray2">
                  ≡
                </Typo>
              </TouchableOpacity>,
              isActive,
            )}
          </View>
        )}
        onDragEnd={({ from, to }) => {
          const moved = rows.find((_, at) => at === from);
          if (moved) {
            rooms.move(room, moved.pluginId, to, ids);
          }
        }}
      />
    </Layout>
  );
}

/** Adds the screen, and the row that opens it to the settings screens of chats. Returns the undo. */
export function installSettingsUi(deps: SettingsUiDeps): () => void {
  const screen = defineScreen<{ room: Room }>('chat/contributions', (props) => (
    <ContributionsScreen {...deps} room={props.route.params.room} navigation={props.navigation} />
  ));
  const unregister = screen.register();
  const room = (chat: Room): Room => ({ chatId: chat.chatId, kind: chat.kind });
  const unrow = registerChatSettingRow({
    section: TITLE,
    crackSection: () => CHAT_SETTINGS_FIRST_TITLE,
    title: ROW_TITLE,
    icon: RowIcon,
    shows: (chat) => deps.coordinator.contributors(room(chat)).length > 0,
    onPress: (chat) => screen.open({ room: room(chat) }),
  });
  return () => {
    unrow();
    unregister();
  };
}
