// The row "외부 이미지" in the settings of story and character chats and in the menu of a story's page
// (story-menu.tsx), and the screens it leads to:
// the gallery when the room's saved setup (its story's, in a story chat) makes one, else the room's editor, which the gallery's
// settings button also opens, and the AI draft. A Crack whose components cannot be found gets no row.
// The screens that show a story chat's images are blanked in Recents as the chat's own screen is,
// when the hide-adult-recents plugin is in the app and the story is for adults.
import type { Ai } from '../../ai/src/api.ts';
import { registerChatSettingRow } from '../../lib/chat-screen.ts';
import { crackIcon } from '../../lib/crack.ts';
import { Fragment, h } from '../../lib/react.ts';
import type { Node } from '../../lib/react.ts';
import { getHideAdultRecents } from '../../hide-adult-recents/src/api.ts';
import { defineScreen } from '../../lib/screen.tsx';
import type { CrackGet } from './comments.ts';
import { DraftScreen } from './draft-screen.tsx';
import { EditorScreen, TITLE } from './editor.tsx';
import { GalleryScreen, galleryOf, GroupScreen, ViewerScreen } from './gallery.tsx';
import type { Seen } from './seen.ts';
import type { GalleryRoom, Store } from './store.ts';
import { addStoryMenuItem } from './story-menu.tsx';

/** The section the row gets above "채팅방 설정". */
const SECTION = '이미지';

/** Crack's ImagescaleStroke icon. */
const RowIcon = crackIcon([
  '0 0 24 24',
  [
    [
      'M10.04 2.2002C10.7359 2.20022 11.2998 2.76411 11.2998 3.45996V20.54C11.2998 21.2359 10.7359 21.7998 10.04 21.7998H3.45996C2.76412 21.7998 2.20022 21.2359 2.2002 20.54V3.45996C2.20022 2.76411 2.76411 2.20022 3.45996 2.2002H10.04ZM20.7002 12.7002C21.3076 12.7003 21.7997 13.1924 21.7998 13.7998V20.7002C21.7997 21.3076 21.3076 21.7997 20.7002 21.7998H13.7998C13.1924 21.7997 12.7003 21.3076 12.7002 20.7002V13.7998C12.7003 13.1924 13.1924 12.7003 13.7998 12.7002H20.7002ZM3.7998 20.2002H9.7002V3.7998H3.7998V20.2002ZM14.2998 20.2002H20.2002V14.2998H14.2998V20.2002ZM20.7002 2.2002C21.3076 2.2003 21.7997 2.69245 21.7998 3.2998V10.2002C21.7997 10.8076 21.3076 11.2997 20.7002 11.2998H13.7998C13.1924 11.2997 12.7003 10.8076 12.7002 10.2002V3.2998C12.7003 2.69245 13.1924 2.2003 13.7998 2.2002H20.7002ZM14.2998 9.7002H20.2002V3.7998H14.2998V9.7002Z',
    ],
  ],
]);

/**
 * A screen of the room's images, with hide-adult-recents' watch for a story's. Asks for the
 * plugin as the screen renders, so one that has stopped watches nothing.
 */
function watched(room: GalleryRoom, screen: Node): Node {
  const recents = room.kind === 'episode' ? getHideAdultRecents() : undefined;
  return recents ? (
    <Fragment>
      {screen}
      {'isAdult' in room ? (
        <recents.AdultStoryWatch isAdult={room.isAdult} />
      ) : (
        <recents.AdultChatWatch chatId={room.chatId} />
      )}
    </Fragment>
  ) : (
    screen
  );
}

/** Adds the screens and the row. Returns the undo. */
export function installUi(ai: Ai, get: CrackGet, store: Store, seen: Seen): () => void {
  const viewer = defineScreen<{ room: GalleryRoom; group: number; index: number }>(
    'external-images/image',
    (props) =>
      watched(
        props.route.params.room,
        <ViewerScreen
          {...props.route.params}
          store={store}
          seen={seen}
          title={TITLE}
          navigation={props.navigation}
        />,
      ),
  );
  const group = defineScreen<{ room: GalleryRoom; group: number }>(
    'external-images/group',
    (props) => {
      const { room, group: at } = props.route.params;
      return watched(
        room,
        <GroupScreen
          room={room}
          group={at}
          store={store}
          seen={seen}
          title={TITLE}
          navigation={props.navigation}
          openImage={(index) => viewer.open({ room, group: at, index })}
        />,
      );
    },
  );
  const gallery = defineScreen<{ room: GalleryRoom }>('external-images/gallery', (props) => {
    const chat = props.route.params.room;
    return watched(
      chat,
      <GalleryScreen
        room={chat}
        store={store}
        seen={seen}
        title={TITLE}
        navigation={props.navigation}
        openGroup={(at) => group.open({ room: chat, group: at })}
        openImage={(at, index) => viewer.open({ room: chat, group: at, index })}
        openSettings={() => editor.open({ chat, overGallery: true })}
      />,
    );
  });
  const draft = defineScreen<{ storyId: string }>('external-images/draft', (props) => (
    <DraftScreen
      {...props.route.params}
      ai={ai}
      get={get}
      store={store}
      navigation={props.navigation}
    />
  ));
  /** `overGallery` when the gallery opened it, which 미리보기 then goes back to. */
  const editor = defineScreen<{ chat: GalleryRoom; overGallery?: boolean }>(
    'external-images/editor',
    (props) => {
      const { chat, overGallery } = props.route.params;
      return (
        <EditorScreen
          chat={chat}
          store={store}
          navigation={props.navigation}
          openDraft={(storyId) => draft.open({ storyId })}
          openGallery={() =>
            overGallery ? props.navigation.goBack() : gallery.open({ room: chat })
          }
        />
      );
    },
  );

  /** Opens the room's gallery, or its editor while it has none. */
  const open = (chat: GalleryRoom) =>
    void store.setup(chat).then(
      () => (galleryOf(store, chat) ? gallery.open({ room: chat }) : editor.open({ chat })),
      () => editor.open({ chat }),
    );

  const undos = [viewer, group, gallery, draft, editor].map((screen) => screen.register());
  undos.push(
    registerChatSettingRow({
      section: SECTION,
      title: TITLE,
      icon: RowIcon,
      onPress: open,
    }),
    addStoryMenuItem({ title: TITLE, icon: RowIcon, onPress: open }),
  );
  return () => undos.reverse().forEach((undo) => undo());
}
