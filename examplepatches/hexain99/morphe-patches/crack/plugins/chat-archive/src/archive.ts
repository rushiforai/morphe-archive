// The archive: one HTML file that holds a chat as JSON, its pictures, and the userscript's reader,
// which shows and edits it. The JSON's shape is what that reader takes.
//
// The file is written in pieces, since one with many pictures is too large to hold in memory: first
// the chat, then each picture as it arrives, in an element of its own, and the reader last.
import type { Reader } from './reader.ts';
import type { Settings } from './settings.ts';
import type { Turn } from './timeline.ts';

export interface Memory {
  title: string;
  body: string;
}

/** The parts of a chat's memory in an archive, each only when it was asked for and could be read. */
export type Memories = Partial<Record<'long' | 'short' | 'note', Array<Memory>>>;

interface ArchivedMessage {
  id: string;
  /** The ID of its chapter. */
  cid: string;
  role: 'user' | 'assistant';
  raw: string;
  turn: number;
  intro?: true;
  /** Whether the reply follows no message of the player's. */
  continuation?: true;
}

export interface Archive {
  title: string;
  chapters: Array<{ id: string; title: string }>;
  messages: Array<ArchivedMessage>;
}

/** Whether a text shows nothing: the reader hides such a message of the player's. */
const isSilent = (raw: string) => !/[^\s\u200B-\u200D\u2060\uFEFF]/.test(raw);

/** Puts turns into chapters of `chunk` turns, or into one when it is 0. The opening counts as no turn. */
export function toArchive(title: string, turns: ReadonlyArray<Turn>, chunk: number): Archive {
  const chapters: Archive['chapters'] = [];
  const messages: Array<ArchivedMessage> = [];
  let inChapter = 0;
  for (const { turn, messages: rows } of turns) {
    if (!chapters.length || (chunk && inChapter >= chunk)) {
      const number = chapters.length + 1;
      chapters.push({
        id: `c${number}`,
        title: chunk ? `챕터 ${String(number).padStart(2, '0')}` : '대화 기록',
      });
      inChapter = 0;
    }
    if (turn > 0) {
      inChapter++;
    }
    const continued = !rows.some(({ role, raw }) => role === 'user' && !isSilent(raw));
    rows.forEach(({ role, raw }, index) => {
      messages.push({
        id: `m${messages.length + 1}`,
        cid: chapters[chapters.length - 1].id,
        role,
        raw,
        turn,
        ...(turn === 0
          ? { intro: true as const }
          : continued && index === 0
            ? { continuation: true as const }
            : null),
      });
    });
  }
  return { title, chapters, messages };
}

/** JSON that can stand in a script element. */
const json = (value: unknown) =>
  JSON.stringify(value)
    .replace(/</g, String.raw`\u003c`)
    .replace(/\u2028/g, String.raw`\u2028`)
    .replace(/\u2029/g, String.raw`\u2029`);

const escape = (text: string) =>
  text.replace(/["&'<>]/g, (character) => `&#${character.charCodeAt(0)};`);

const MESSAGES_A_PIECE = 500;

/** The file up to its pictures, in pieces. */
export function* archiveStart(
  { version, icon, css }: Reader,
  { title, chapters, messages }: Archive,
  memory: Memories,
  imageCount: number,
  settings: Settings,
): Generator<string> {
  const { commands, view, readMode, preset, palette, theme, font, showCode } = settings;
  const look = { commands, view, readMode, preset, palette, theme, font, showCode };
  const chat = {
    version,
    title,
    chapters,
    marks: [],
    look: { ...look, size: 17, leading: 1.85 },
    imageCount,
    memory,
    images: {},
  };
  yield `<!doctype html><html lang="ko" data-theme="${theme}"><head><meta charset="utf-8"><meta name="generator" content="${version}"><link rel="icon" href="${icon}"><meta name="viewport" content="width=device-width,initial-scale=1,viewport-fit=cover"><meta name="referrer" content="no-referrer"><title>${escape(title)} · C4</title><style id="visual">${css}</style></head><body><div id="app"></div><div id="layer" hidden></div><div id="toast" role="status"></div><noscript>이 파일을 자바스크립트가 허용된 웹 브라우저에서 열어 주세요.</noscript><script id="payload" type="application/json">${json(chat).slice(0, -1)},"messages":[`;
  for (let at = 0; at < messages.length; at += MESSAGES_A_PIECE) {
    yield (at ? ',' : '') + json(messages.slice(at, at + MESSAGES_A_PIECE)).slice(1, -1);
  }
  yield ']}</script>';
}

/** One picture of the file, by its address. */
export const archivePicture = (address: string, data: string): string =>
  `<script type="application/json" class="storedPicture">${json([address, data])}</script>`;

/** The file's end, after its pictures. */
export const archiveEnd = ({ engine, app }: Reader): string =>
  `<script id="engine" type="text/javascript">${engine}</script><script id="run" type="text/javascript">${app}</script></body></html>`;
