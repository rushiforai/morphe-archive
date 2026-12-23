// The Android notification that shows the room being encoded, and keeps the app running until it
// is hidden.
import type { BackgroundHold } from '../../../lib/background.ts';
import type { ChatNotice } from '../platform/crack.ts';

const TITLE = '의미 검색 준비 중';

export interface IndexNotice {
  /** Shows the room: its name and how many of its entries have vectors, as text and a bar. A tap opens its chat. */
  show(chatId: string, done: number, total: number): void;
  /** Takes the notification away and lets the app sleep again. */
  hide(): void;
}

/** Without `notice` no notification shows. */
export function createIndexNotice(notice: ChatNotice | undefined): IndexNotice {
  /** What the notification shows, with the hold that keeps the app running. Null while hidden. */
  let showing: { hold: BackgroundHold; chatId: string; done: number; total: number } | null = null;
  /** The rooms' names, by chat ID: '' until read, and when they cannot be read. */
  const names = new Map<string, string>();

  function show(chatId: string, done: number, total: number): void {
    if (!notice) {
      return;
    }
    const hold = showing?.hold ?? notice.keepRunning(TITLE);
    const moved = showing?.chatId !== chatId;
    showing = { hold, chatId, done, total };
    if (moved) {
      void notice.link(chatId).then((url) => {
        if (url && showing?.hold === hold && showing.chatId === chatId) {
          hold.link(url);
        }
      });
    }
    if (!names.has(chatId)) {
      names.set(chatId, '');
      void notice.title(chatId).then((name) => {
        names.set(chatId, name);
        if (showing?.chatId === chatId) {
          show(chatId, showing.done, showing.total);
        }
      });
    }
    hold.progress(`${names.get(chatId) || '채팅'} · ${done}/${total}`, done, total);
  }

  return {
    show,
    hide() {
      showing?.hold.release();
      showing = null;
    },
  };
}
