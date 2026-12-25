// Crack's chat modes (대화 모드): the ones there are, and the one a chat replies with now.
//
// In Crack:
//   - GET /v3/chat-models lists the modes of story chats or of character chats. A mode whose price
//     changed is a new entry with an ID of its own, and the old entry stays in the list. Both have the
//     same `crackerModel`, such as "hyperchat_2_0", so that is what names a mode here.
//   - A chat names its mode by the entry's ID, as `chatModelId`. Crack's chat screens
//     (modules 7092 and 6958) look the entry up in the list, then the one `replacementChatModelId`
//     names, and else take the first of the list.
//   - Both are in react-query's cache while the chat is open, under the keys of `chatQueryKeys`
//     and `characterChatQueryKeys`. Crack reads the chat again before its mode picker closes.
import type { QueryClient, QueryKey } from '@tanstack/react-query';
import type { Room } from '../../chat/src/api.ts';
import type { ChatKind } from '../../lib/chat-screen.ts';
import type { CrackRequest } from '../../lib/crack-chat.ts';
import { crackExport } from '../../lib/modules.ts';
import { isRecord } from '../../lib/util.ts';

export interface Mode {
  /** Crack's `crackerModel`. */
  key: string;
  name: string;
  /** Crack's line about the mode, which names the model behind most of them. */
  description: string;
}

type Key = { queryKey: QueryKey };
interface ChatQueryKeys {
  getChatRoomInfoV2(chatId: string): Key;
  getChatModelV3(params: { serviceType: string; storyId?: string }): Key;
}
interface CharacterChatQueryKeys {
  getCharacterChat(chatId: string): Key;
}

/** What Crack exports under `name`, looked for until it has loaded and then kept: a lookup goes through every loaded module. */
function lazyExport<Value>(name: string): () => Value | undefined {
  let found: Value | undefined;
  return () => (found ??= crackExport<Value>(name));
}
const queryClient = lazyExport<QueryClient>('queryClient');
const chatKeys = lazyExport<ChatQueryKeys>('chatQueryKeys');
const characterChatKeys = lazyExport<CharacterChatQueryKeys>('characterChatQueryKeys');

const SERVICES: Record<ChatKind, string> = { episode: 'story', character: 'character' };

const textOf = (value: unknown): string => (typeof value === 'string' ? value : '');

/** The entries of an answer's `models`, in Crack's order. */
function entriesOf(data: unknown): Array<{ id: string; mode: Mode }> {
  const models: Array<unknown> = isRecord(data) && Array.isArray(data.models) ? data.models : [];
  return models.flatMap((model) => {
    const key = isRecord(model) ? textOf(model.crackerModel) : '';
    return isRecord(model) && key
      ? [
          {
            id: textOf(model._id),
            mode: { key, name: textOf(model.name) || key, description: textOf(model.description) },
          },
        ]
      : [];
  });
}

/** The modes Crack lists for a kind of chat, each once. Rejects when Crack does not say. */
export async function listModes(request: CrackRequest, kind: ChatKind): Promise<Array<Mode>> {
  const params = { serviceType: SERVICES[kind] };
  const body = await request('CrackGen', 'get', '/v3/chat-models', params);
  const modes = new Map<string, Mode>();
  for (const { mode } of entriesOf(isRecord(body) && 'data' in body ? body.data : body)) {
    if (!modes.has(mode.key)) {
      modes.set(mode.key, mode);
    }
  }
  if (!modes.size) {
    throw new Error(`Crack listed no ${SERVICES[kind]} modes`);
  }
  return [...modes.values()];
}

/** The mode an open chat replies with now, or null while Crack has not loaded it. */
export function currentMode({ chatId, kind }: Room): Mode | null {
  const client = queryClient();
  const keys = chatKeys();
  const chatKey =
    kind === 'episode'
      ? keys?.getChatRoomInfoV2(chatId)
      : characterChatKeys()?.getCharacterChat(chatId);
  const chat: unknown = chatKey && client?.getQueryData(chatKey.queryKey);
  if (!client || !keys || !isRecord(chat)) {
    return null;
  }
  const storyId = kind === 'episode' && isRecord(chat.story) ? textOf(chat.story._id) : undefined;
  const { queryKey } = keys.getChatModelV3({ serviceType: SERVICES[kind], storyId });
  const entries = entriesOf(client.getQueryData(queryKey));
  if (!entries.length) {
    return null;
  }
  const { mode } =
    entries.find(({ id }) => id === chat.chatModelId) ??
    entries.find(({ id }) => id === chat.replacementChatModelId) ??
    entries[0];
  return mode;
}

/** Calls back whenever what Crack has loaded changed, which may be a chat's mode. Returns the undo. */
export function onLoaded(listener: () => void): PalaceUndo {
  let unsubscribe: (() => void) | undefined;
  const stopWaiting = palace.modules.getModules(
    palace.modules.withProps<{ queryClient: QueryClient }>('queryClient'),
    (exports) => {
      unsubscribe = exports.queryClient.getQueryCache().subscribe(({ type }) => {
        if (type === 'updated') {
          listener();
        }
      });
    },
    { max: 1 },
  );
  return () => {
    stopWaiting();
    unsubscribe?.();
  };
}
