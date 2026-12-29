// Writing a chat's archive piece by piece: its messages, the memory and note chosen, and its pictures.
import type { ScreenChat } from '../../lib/chat-screen.ts';
import { BASES } from '../../lib/crack-chat.ts';
import type { CrackRoom } from '../../lib/crack-chat.ts';
import { cursorTrail, formatCount } from '../../lib/util.ts';
import { archiveEnd, archivePicture, archiveStart, toArchive } from './archive.ts';
import type { Memories, Memory } from './archive.ts';
import { downloadImage, imagesIn } from './images.ts';
import { describe, STOPPED } from './job.ts';
import type { Job } from './job.ts';
import { loadReader } from './reader.ts';
import type { Settings } from './settings.ts';
import { readTurns } from './timeline.ts';
import type { Range } from './timeline.ts';

export interface SaveRequest {
  chat: ScreenChat;
  range: Range;
  /** The file's name without .html, or '' for one made of the chat's name, the range, and the time. */
  fileName: string;
  settings: Settings;
}

/** What a file holds, as rows of a label and a value. */
export type Summary = Array<[label: string, value: string]>;

/** What came of a written file. */
export interface Written {
  /** The file's name in the Download folder. */
  name: string;
  summary: Summary;
  /** What the file lacks, a line for each. */
  warnings: Array<string>;
}

const DOWNLOADS_AT_ONCE = 3;
const MEMORY_PAGE_SIZE = 20;

export const MEMORY_LABELS = { long: '장기기억', short: '단기기억', note: '유저노트' };

const formatSize = (bytes: number) =>
  bytes >= 1_048_576
    ? `${(bytes / 1_048_576).toFixed(1)} MB`
    : `${Math.max(1, Math.round(bytes / 1024))} KB`;

/** A name Android takes for a file. */
const safeName = (name: string) =>
  name
    .trim()
    .replace(/\.html?$/i, '')
    // eslint-disable-next-line no-control-regex
    .replace(/[\\/:*?"<>|\u0000-\u001F]/g, '_')
    .slice(0, 100)
    .replace(/[. ]+$/, '') || 'C4';

function defaultName(title: string, range: Range, at: Date): string {
  const two = (value: number) => String(value).padStart(2, '0');
  const day = `${at.getFullYear()}${two(at.getMonth() + 1)}${two(at.getDate())}`;
  const time = `${two(at.getHours())}${two(at.getMinutes())}${two(at.getSeconds())}`;
  const description =
    range.scope === 'all'
      ? ''
      : range.scope === 'recent'
        ? `최근 ${range.count}턴`
        : `${range.scope === 'lastRange' ? '최신순 ' : ''}${range.start}–${range.end}턴`;
  return [title.slice(0, 55), description, `${day}-${time}`].filter(Boolean).join(' · ');
}

/** The chat's name and user note, from its room. */
async function readRoom(job: Job, chat: ScreenChat): Promise<{ title: string; note: string }> {
  const { story, character, title } = await job.request<CrackRoom>(BASES[chat.kind](chat.chatId));
  const names = [story?.name, character?.name, title];
  return {
    title: names.map((name) => name?.trim()).find(Boolean) ?? '크랙 대화',
    note: story?.userNote?.content ?? '',
  };
}

interface SummaryPage {
  summaries: Array<{ title?: string; summary: string }>;
  nextCursor?: string | null;
}

/** One kind of Crack's memory of the chat, oldest first. A character chat has one list, without kinds. */
async function readMemory(
  job: Job,
  chat: ScreenChat,
  kind: 'long' | 'short',
): Promise<Array<Memory>> {
  const label = MEMORY_LABELS[kind];
  const follow = cursorTrail();
  const memories: Array<Memory> = [];
  let cursor: string | null | undefined;
  do {
    if (cursor) {
      follow(cursor);
      await job.pause(160);
    }
    const params =
      chat.kind === 'character'
        ? undefined
        : {
            limit: MEMORY_PAGE_SIZE,
            type: `${kind}Term`,
            orderBy: 'newest',
            ...(kind === 'long' ? { filter: 'all' } : null),
            ...(cursor ? { cursor } : null),
          };
    const page: SummaryPage = await job.request(
      `${BASES[chat.kind](chat.chatId)}/summaries`,
      params,
    );
    for (const { title, summary } of page.summaries) {
      if (summary || title) {
        memories.push({ title: title || label, body: summary });
      }
    }
    job.notify(`${label} 읽는 중`, `${formatCount(memories.length)}개`);
    cursor = chat.kind === 'character' ? null : page.nextCursor;
  } while (cursor);
  return memories.reverse();
}

/** Reads the chat and hands its archive to `append`, piece by piece. */
export async function writeArchive(
  job: Job,
  request: SaveRequest,
  append: (piece: string) => Promise<void>,
): Promise<Written> {
  const { chat, range, settings } = request;
  const warnings: Array<string> = [];
  const reader = await loadReader(job);
  job.notify('채팅방 확인 중', '현재 채팅방의 대화와 선택한 자료를 읽습니다.');
  const { title, note } = await readRoom(job, chat);
  const turns = await readTurns(job, chat, range);
  const archive = toArchive(title, turns, settings.chunk);

  const memory: Memories = {};
  for (const kind of ['long', 'short'] as const) {
    if (!settings[kind] || (kind === 'short' && chat.kind === 'character')) {
      continue;
    }
    try {
      memory[kind] = await readMemory(job, chat, kind);
    } catch (error) {
      if (error === STOPPED) {
        throw error;
      }
      warnings.push(`${MEMORY_LABELS[kind]} 제외 · ${describe(error)}`);
    }
  }
  if (settings.note) {
    memory.note = note ? [{ title: MEMORY_LABELS.note, body: note }] : [];
  }

  const count = archive.messages.length;
  job.notify('이미지 주소 확인 중', `${formatCount(count)}개 메시지`);
  await job.pause(0);
  const addresses = new Set<string>();
  for (let at = 0; at < count; at += 200) {
    imagesIn(archive.messages.slice(at, at + 200).map(({ raw }) => raw)).forEach((address) =>
      addresses.add(address),
    );
    await job.pause(0);
  }

  let size = 0;
  for (const piece of archiveStart(reader, archive, memory, addresses.size, settings)) {
    await append(piece);
    size += piece.length;
  }

  let failed = 0;
  let redrawn = 0;
  if (settings.embed && addresses.size) {
    const waiting = [...addresses];
    let finished = 0;
    const report = () =>
      job.notify(
        '이미지 저장 중',
        `${finished} / ${addresses.size}개 · ${formatSize(size)}${failed ? ` · 실패 ${failed}개` : ''}`,
        finished / addresses.size,
      );
    const work = async () => {
      for (let address = waiting.shift(); address; address = waiting.shift()) {
        const picture = await downloadImage(address, job.signal);
        job.check();
        if (picture) {
          const piece = archivePicture(address, picture.data);
          await append(piece);
          size += piece.length;
          redrawn += Number(picture.redrawn);
        } else {
          failed++;
        }
        finished++;
        report();
      }
    };
    report();
    await Promise.all(Array.from({ length: DOWNLOADS_AT_ONCE }, work));
  }
  if (failed) {
    warnings.push(`이미지 ${failed}개를 받지 못해 본문에 원본 주소를 남겼습니다.`);
  }
  await append(archiveEnd(reader));
  job.check();

  const embedded = settings.embed ? addresses.size - failed : 0;
  const saved = turns.filter(({ turn }) => turn > 0).length;
  const summary: Summary = [
    ['대화', `${formatCount(saved)}턴 · ${formatCount(count)}개 메시지`],
    ['이미지', `${embedded}개 저장 · ${addresses.size - embedded}개 주소`],
  ];
  if (redrawn) {
    summary.push(['게시판 이미지', `${redrawn}개는 주소의 글과 댓글로 복원`]);
  }
  if (memory.long) {
    summary.push([MEMORY_LABELS.long, `${formatCount(memory.long.length)}개`]);
  }
  if (memory.short) {
    summary.push([MEMORY_LABELS.short, `${formatCount(memory.short.length)}개`]);
  }
  if (memory.note) {
    summary.push([MEMORY_LABELS.note, memory.note.length ? '포함' : '내용 없음']);
  }
  return {
    name: `${safeName(request.fileName || defaultName(title, range, new Date()))}.html`,
    summary,
    warnings,
  };
}
