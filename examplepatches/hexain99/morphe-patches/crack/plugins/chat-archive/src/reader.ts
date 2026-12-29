// The userscript's own reader, which every archive carries: its script, styles, and Markdown engine.
// The plugin does not hold it, since the app loads a plugin whole at every start. The first save
// downloads the userscript, which the device then keeps, and takes the reader from its text.
//
// The reader runs in the user's browser with the chat, so the file is one of a fixed commit, and a
// download with another hash is refused, wherever it comes from. The device's copy, which only a
// download that passed becomes, is not checked again. Nothing of the userscript runs here.
import * as v from 'valibot';
import { nativeBinary } from '../../lib/binary.ts';
import { timeoutSignal } from '../../lib/timeout.ts';
import { errorMessage } from '../../lib/util.ts';
import { DIRECTORY, userError } from './job.ts';
import type { Job } from './job.ts';

/** The commit of C4 1.0.2. README.md says how to move to another. */
const COMMIT = 'a4edf8312fb89f0ec4e81e7c1c6906f54ab94879';
/** The SHA-256 of C4.user.js there, as base64. */
const SHA256 = 'NWI1QwNhfI8Psog2aQUO9eIKIZApaPYYs3/7+W4ZogM=';
/** Where the file is, in the order to ask. */
const HOSTS = [
  ['jsDelivr', `https://cdn.jsdelivr.net/gh/hawguking/C4@${COMMIT}/C4.user.js`],
  ['GitHub', `https://raw.githubusercontent.com/hawguking/C4/${COMMIT}/C4.user.js`],
];
const TIMEOUT_MS = 30_000;

/** The name of the device's copy, in DIRECTORY. */
export const READER_FILE = `C4-${COMMIT}.user.js`;

const Template = v.object({ css: v.string(), engine: v.string(), app: v.string() });

export interface Reader extends v.InferOutput<typeof Template> {
  /** Such as "C4 1.0.2". */
  version: string;
  /** The icon as a data URL. */
  icon: string;
}

async function isPinned(userscript: string): Promise<boolean> {
  const binary = nativeBinary();
  return (await binary.sha256(await binary.utf8Encode(userscript))) === SHA256;
}

async function download(job: Job): Promise<string> {
  job.notify('뷰어 받는 중', '저장한 파일에 넣을 C4 뷰어를 처음 한 번만 받습니다.');
  const problems: Array<string> = [];
  for (const [host, url] of HOSTS) {
    try {
      const response = await fetch(url, {
        credentials: 'omit',
        signal: timeoutSignal(TIMEOUT_MS, job.signal),
      });
      if (!response.ok) {
        throw new Error(`HTTP ${response.status}`);
      }
      const userscript = await response.text();
      if (!(await isPinned(userscript))) {
        throw new Error('파일이 원본과 다름');
      }
      return userscript;
    } catch (error) {
      job.check();
      problems.push(`${host}: ${errorMessage(error)}`);
    }
  }
  throw userError(
    `C4 뷰어를 받지 못했습니다. 인터넷 연결을 확인하고 다시 시도하세요. (${problems.join(', ')})`,
  );
}

/** Takes the reader out of the userscript, which holds it as one JSON literal on a line of its own. */
function readerIn(userscript: string): Reader {
  /** What follows `start` on the line that begins with it. */
  const after = (start: string) => {
    const at = userscript.indexOf(`\n${start}`) + 1 + start.length;
    return userscript.slice(at, userscript.indexOf('\n', at)).trim();
  };
  return {
    ...v.parse(Template, JSON.parse(after('const template=').slice(0, -1))),
    version: after("const version='").slice(0, -2),
    icon: after('// @icon'),
  };
}

/** The reader, from the device's copy, or downloaded when it has none. */
export async function loadReader(job: Job): Promise<Reader> {
  const path = `${DIRECTORY}/${READER_FILE}`;
  let userscript = await palace.native.readFile(path).catch(() => '');
  if (!userscript) {
    userscript = await download(job);
    // Without a copy the next save downloads it again.
    await palace.native.writeFile(path, userscript).catch(() => {});
  }
  job.check();
  return readerIn(userscript);
}
