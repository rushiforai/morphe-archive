// The saves that are running or have ended, one for each chat. A save goes on after its screen
// closes, and the screen shows it again when it opens for the same chat.
import { uid } from 'uid/single';
import { keepRunning } from '../../lib/background.ts';
import { showToast } from '../../lib/crack.ts';
import type { CrackRequest } from '../../lib/crack-chat.ts';
import { errorMessage } from '../../lib/util.ts';
import { createJob, describe, DIRECTORY } from './job.ts';
import { READER_FILE } from './reader.ts';
import { writeArchive } from './write.ts';
import type { SaveRequest, Summary, Written } from './write.ts';

export type Save =
  | { state: 'running'; step: string; detail: string; portion?: number }
  /** The file is whole but for what `warnings` name, and waits for the user to keep it or try again. */
  | ({ state: 'incomplete' } & Written)
  /** The file is on its way to the Download folder, which cannot be undone: nothing stops it or takes its place. */
  | { state: 'delivering' }
  | { state: 'saved'; summary: Summary; file: SavedFile }
  | { state: 'failed'; message: string };

export interface Saves {
  get: (chatId: string) => Save | undefined;
  subscribe: (listener: () => void) => () => void;
  /** Starts a save in place of the chat's last. Does nothing while one runs or is delivered. */
  start: (request: SaveRequest) => void;
  /** Stops a chat's save, or forgets one that ended, with its file unless that was kept. Does nothing while it is delivered. */
  discard: (chatId: string) => void;
  /** Keeps the file of an incomplete save. */
  keep: (chatId: string) => void;
  /** Opens a saved file in the user's browser. */
  open: (file: SavedFile) => void;
  /** Opens Android's share sheet with a saved file. */
  share: (file: SavedFile) => void;
  /** Stops every save but those being delivered, which end by themselves and tell the user where the file is. */
  stop: () => void;
}

const MIME_TYPE = 'text/html';

type SavedFile = Awaited<ReturnType<typeof palace.native.moveFileToDownloads>>;

/** A chat's save, with what it holds. It is the chat's only while `entries` has it. */
interface Entry {
  /** What the screen shows. */
  save: Save;
  controller: AbortController;
  /** The temporary file. */
  path: string;
}

export function createSaves(request: CrackRequest, logger: PalaceLogger): Saves {
  /** By chat. */
  const entries = new Map<string, Entry>();
  const listeners = new Set<() => void>();

  const changed = () => listeners.forEach((listener) => listener());

  function show(entry: Entry, save: Save) {
    entry.save = save;
    changed();
  }

  const remove = (path: string) => palace.native.deleteFile(path).catch(() => false);

  // What a save left behind when the app closed, and the reader of an earlier version.
  void palace.native
    .listFiles(DIRECTORY)
    .then((names) =>
      Promise.all(
        (names ?? [])
          .filter((name) => name !== READER_FILE)
          .map((name) => remove(`${DIRECTORY}/${name}`)),
      ),
    )
    .catch((error: unknown) => logger.warn(`Cannot clean up: ${errorMessage(error)}`));

  async function deliver(entry: Entry, { name, summary }: Written) {
    show(entry, { state: 'delivering' });
    try {
      const file = await palace.native.moveFileToDownloads(entry.path, name, MIME_TYPE);
      show(entry, { state: 'saved', summary, file });
      showToast(`대화 보관 완료 — ${file.place}`, 'ok');
    } catch (error) {
      logger.error(`Cannot save ${name}: ${errorMessage(error)}`);
      await remove(entry.path);
      show(entry, { state: 'failed', message: 'Download 폴더에 저장하지 못했습니다.' });
    }
  }

  async function run(entry: Entry, save: SaveRequest) {
    const { chatId } = save.chat;
    const { controller, path } = entry;
    const hold = keepRunning('대화 보관 중');
    const job = createJob(controller.signal, request, (step, detail, portion) => {
      if (controller.signal.aborted) {
        return;
      }
      show(entry, { state: 'running', step, detail, portion });
      hold.progress(
        `${step} · ${detail}`,
        portion === undefined ? 0 : Math.round(portion * 100),
        portion === undefined ? 0 : 100,
      );
    });
    // One piece after another, also when several pictures arrive together.
    let writing = Promise.resolve();
    const append = (piece: string) => {
      writing = writing.then(() => {
        job.check();
        return palace.native.appendFile(path, piece);
      });
      return writing;
    };
    try {
      const written = await writeArchive(job, save, append);
      if (written.warnings.length) {
        show(entry, { state: 'incomplete', ...written });
        showToast('일부 항목을 받지 못했습니다 — 대화 보관 화면에서 확인하세요.', 'error');
      } else {
        await deliver(entry, written);
      }
    } catch (error) {
      // No piece starts after this, and the one being written ends before the file goes, so that
      // none writes it anew.
      controller.abort();
      await writing.catch(() => {});
      await remove(path);
      if (entries.get(chatId) !== entry) {
        return;
      }
      logger.error(
        `Cannot archive chat ${chatId}: ${error instanceof Error && error.stack ? error.stack : String(error)}`,
      );
      show(entry, { state: 'failed', message: describe(error) });
      showToast('대화를 보관하지 못했습니다', 'error');
    } finally {
      hold.release();
    }
  }

  function discard(chatId: string) {
    const entry = entries.get(chatId);
    if (!entry || entry.save.state === 'delivering') {
      return;
    }
    entries.delete(chatId);
    // A save that runs deletes its file once nothing writes it.
    entry.controller.abort();
    if (entry.save.state === 'incomplete') {
      void remove(entry.path);
    }
    changed();
  }

  function handOver(handing: Promise<void>, failure: string) {
    handing.catch((error: unknown) => {
      logger.error(`${failure}: ${errorMessage(error)}`);
      showToast(failure, 'error');
    });
  }

  return {
    get: (chatId) => entries.get(chatId)?.save,
    subscribe(listener) {
      listeners.add(listener);
      return () => void listeners.delete(listener);
    },
    start(save) {
      const { chatId } = save.chat;
      const state = entries.get(chatId)?.save.state;
      if (state === 'running' || state === 'delivering') {
        return;
      }
      discard(chatId);
      const entry: Entry = {
        save: { state: 'running', step: '준비 중', detail: '' },
        controller: new AbortController(),
        path: `${DIRECTORY}/${uid()}.html`,
      };
      entries.set(chatId, entry);
      changed();
      void run(entry, save);
    },
    discard,
    keep(chatId) {
      const entry = entries.get(chatId);
      if (entry?.save.state === 'incomplete') {
        void deliver(entry, entry.save);
      }
    },
    open: ({ uri }) => handOver(palace.native.openFile(uri, MIME_TYPE), '파일을 열지 못했습니다'),
    share: ({ uri }) =>
      handOver(palace.native.shareFile(uri, MIME_TYPE), '파일을 공유하지 못했습니다'),
    stop: () => [...entries.keys()].forEach(discard),
  };
}
