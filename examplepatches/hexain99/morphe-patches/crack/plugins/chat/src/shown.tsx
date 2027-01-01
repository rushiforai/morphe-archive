// What a chat's screen shows of a stored message whose block leaves with the reply: the message
// without that block, from the moment it is stored until the edit that takes the block out shows.
// It is the chat plugin that does this, for the blocks of every plugin and for replies that hold one.
//
// A story chat draws each row, its footer, and its menu from what EpisodeChatMessageProvider is given
// as `messageGroup`, the versions of one turn (modules 8149 and 8151), so copying and editing start
// from the text shown too. A character chat draws the player's message in ChatUserMessage, from the
// first of `group` (module 7142). Its replies never hold a block.
import type { Room } from './api.ts';
import type { Messages } from './messages.ts';
import { useChatIdOfScreen } from '../../lib/chat-screen.ts';
import type { StoryMessage } from '../../lib/crack-chat.ts';
import { h, useMemo, useStored } from '../../lib/react.ts';
import type { Component } from '../../lib/react.ts';

type Group = ReadonlyArray<StoryMessage>;

/** Wraps the components of Crack's that draw a chat's messages. Returns the undo. */
export function installShown(messages: Pick<Messages, 'shown' | 'onChange'>): () => void {
  /** A hook: the group as the chat on screen shows it. */
  function useShown(kind: Room['kind'], group: Group): Group {
    const chatId = useChatIdOfScreen();
    const shown = ({ _id, content = '' }: StoryMessage) =>
      chatId === null ? undefined : messages.shown({ chatId, kind }, _id, content);
    // As text, since a store's hook compares what it read by identity.
    const texts = useStored(messages, () => JSON.stringify(group.map(shown)));
    return useMemo(
      () =>
        group.map((message) => {
          const content = shown(message);
          return content === undefined ? message : { ...message, content };
        }),
      [group, texts],
    );
  }

  const undo = [
    palace.react.wrapComponent<Component<{ messageGroup: Group }>>(
      'EpisodeChatMessageProvider',
      (Provider) => (props) =>
        h(Provider, { ...props, messageGroup: useShown('episode', props.messageGroup) }),
    ),
    palace.react.wrapComponent<Component<{ group: Group }>>(
      'ChatUserMessage',
      (Message) => (props) => h(Message, { ...props, group: useShown('character', props.group) }),
    ),
  ];
  return () => undo.forEach((each) => each());
}
