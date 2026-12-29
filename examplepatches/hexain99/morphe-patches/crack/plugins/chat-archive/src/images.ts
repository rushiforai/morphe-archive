// The pictures a chat's messages show: finding their addresses, and downloading them as data URLs.
//
// The reader in the archive looks a picture up by its address, which it finds in the message with
// the same steps and the same version of marked. So what counts as a picture, and how its address
// is written, must stay as the userscript has it.
import { lexer, walkTokens } from 'marked';
import type { AbortSignalLike } from '@azure/abort-controller';
import { fromBytes, nativeBinary, toBytes } from '../../lib/binary.ts';
import { timeoutSignal } from '../../lib/timeout.ts';
import { text } from '../../lib/util.ts';
import { forumCopy, isForumImage } from './forum.ts';
import { staticSvg } from './svg.ts';

const TIMEOUT_MS = 28_000;
const SVG_PREFIX = 'data:image/svg+xml;base64,';
const IMAGE_TYPES = /\.(?:jpe?g|png|gif|webp|avif|bmp|apng|svg)(?:[?#].*)?$/i;

/** Whether a link's address is a picture's. */
const isImageLink = (address: string) =>
  IMAGE_TYPES.test(address) ||
  isForumImage(address) ||
  /[?&](?:format|fm|type|ext)=svg(?:[&#]|$)/i.test(address);

function imageAddress(source: string): string {
  const address = source.trim().replace(/&amp;/gi, '&');
  return address.startsWith('//') ? `https:${address}` : address;
}

/** Whether an IPv4 address is one of the public internet's. */
function isPublicIp(host: string): boolean {
  const parts = host.split('.').map(Number);
  const [a, b] = parts;
  return (
    parts.length === 4 &&
    parts.every((part) => part <= 255) &&
    ![0, 10, 127].includes(a) &&
    a < 224 &&
    !(a === 100 && b >= 64 && b <= 127) &&
    !(a === 169 && b === 254) &&
    !(a === 172 && b >= 16 && b <= 31) &&
    !(a === 192 && [0, 168].includes(b)) &&
    !(a === 198 && [18, 19].includes(b))
  );
}

/**
 * Whether an address is a page on the public internet, so that a message cannot make the app ask
 * a device on the user's own network. React Native's URL does not parse a host strictly enough to
 * tell.
 */
export function publicImage(address: string): boolean {
  const authority = /^https?:\/\/([^/?#]+)/i.exec(address)?.[1];
  if (!authority) {
    return false;
  }
  const host = authority
    .toLowerCase()
    .replace(/:(?:80|443)?$/, '')
    .replace(/\.+$/, '');
  if (/[\s\\@:%[\]]/.test(host) || !host.includes('.')) {
    return false;
  }
  if (/\.(?:localhost|local|internal|home|lan|invalid|test|onion)$/.test(host)) {
    return false;
  }
  // A host that ends in a number is an IP address, in whatever way it is written.
  if (/\.(?:\d+|0x[\da-f]*)$/.test(host)) {
    return /^(?:(?:0|[1-9]\d*)\.){3}(?:0|[1-9]\d*)$/.test(host) && isPublicIp(host);
  }
  return true;
}

const fenceOf = (line: string) => /^(`{3,}|~{3,})/.exec(line)?.[1] ?? '';

/** A message with its HTML pictures as Markdown ones, and without comments. Code blocks stay as they are. */
function asMarkdown(raw: string): string {
  let fence = '';
  let comment = false;
  return raw
    .replace(/\r\n?/g, '\n')
    .split('\n')
    .map((line) => {
      const trimmed = line.trim();
      if (fence) {
        if (trimmed.startsWith(fence)) {
          fence = '';
        }
        return line;
      }
      if (comment) {
        comment = !trimmed.includes('-->');
        return '';
      }
      fence = fenceOf(trimmed);
      if (fence) {
        return line;
      }
      if (trimmed.startsWith('<!--') && !trimmed.includes('-->')) {
        comment = true;
        return '';
      }
      if (/^\[\/\/\]:\s*#\s*\(.*\)$/.test(trimmed)) {
        return '';
      }
      return line
        .replace(/<!--.*?-->/g, '')
        .replace(
          /<img\b[^>]*?\bsrc\s*=\s*(?:"([^"]+)"|'([^']+)'|([^\s>]+))[^>]*>/gi,
          (_tag, double?: string, single?: string, bare?: string) => {
            const address = imageAddress(double ?? single ?? bare ?? '');
            return publicImage(address) ? `![](<${address.replace(/>/g, '%3E')}>)` : '';
          },
        );
    })
    .join('\n');
}

/** The addresses of the pictures in the messages, each once. */
export function imagesIn(messages: ReadonlyArray<string>): Array<string> {
  const found = new Set<string>();
  const add = (source: string) => {
    const address = imageAddress(source);
    if (publicImage(address)) {
      found.add(address);
    }
  };
  for (const raw of messages) {
    if (!/!\[|<img\b|https?:\/\//i.test(raw)) {
      continue;
    }
    const source = asMarkdown(raw);
    void walkTokens(lexer(source, { gfm: true, breaks: true }), (token) => {
      if (token.type === 'image') {
        add(text(token.href));
      } else if (token.type === 'link' && isImageLink(text(token.href))) {
        if (!token.tokens?.some((inner) => inner.type === 'image')) {
          add(text(token.href));
        }
      }
    });
    // A line that is only a picture's address, which Markdown does not always read as a link.
    let fence = '';
    for (const line of source.split('\n').map((each) => each.trim())) {
      const tick = fenceOf(line);
      if (tick) {
        fence = fence ? (tick.startsWith(fence) ? '' : fence) : tick;
      } else if (!fence && /^https?:\/\/\S+$/i.test(line) && isImageLink(line)) {
        add(line);
      }
    }
  }
  return [...found];
}

/** The type of a picture by its first bytes, as base64, or '' for anything but a raster image. */
function rasterType(base64: string): string {
  const start = atob(base64.slice(0, 64));
  if (start.startsWith('ÿØÿ')) {
    return 'jpeg';
  }
  if (start.startsWith('\u0089PNG\r\n\u001A\n')) {
    return 'png';
  }
  if (/^GIF8[79]a/.test(start)) {
    return 'gif';
  }
  if (start.startsWith('RIFF') && start.slice(8, 12) === 'WEBP') {
    return 'webp';
  }
  if (start.slice(4, 8) === 'ftyp' && /avif|avis/.test(start)) {
    return 'avif';
  }
  return start.startsWith('BM') ? 'bmp' : '';
}

/** A response's body as base64, which React Native's Android code encodes. */
function base64Of(blob: Blob): Promise<string> {
  return new Promise((resolve, reject) => {
    const reader = new FileReader();
    reader.onload = () => {
      const url = typeof reader.result === 'string' ? reader.result : '';
      resolve(url.slice(url.indexOf(',') + 1));
    };
    reader.onerror = () => reject(new Error('Cannot read the picture'));
    reader.readAsDataURL(blob);
  });
}

const encodeSvg = async (svg: string) => SVG_PREFIX + (await nativeBinary().utf8Encode(svg));

/** Downloads a picture. Rejects when the address does not answer with one. */
async function fetchImage(address: string, signal: AbortSignalLike): Promise<string> {
  const response = await fetch(address, {
    // Crack's login never goes to a picture's server.
    credentials: 'omit',
    headers: {
      Accept: 'image/avif,image/webp,image/png,image/jpeg,image/gif,image/svg+xml,image/*;q=0.8',
    },
    signal: timeoutSignal(TIMEOUT_MS, signal),
  });
  if (!response.ok || (response.url && !publicImage(response.url))) {
    throw Object.assign(new Error(`The picture's server answered ${response.status}`), {
      status: response.status,
    });
  }
  const base64 = await base64Of(await response.blob());
  const type = rasterType(base64);
  if (type) {
    // Without the line breaks and padding Android may write.
    return `data:image/${type};base64,${base64.replace(/\s/g, '')}`;
  }
  const svg = staticSvg(await nativeBinary().utf8Decode(fromBytes(toBytes(base64))));
  if (!svg) {
    throw Object.assign(new Error('The address holds no picture'), { status: 415 });
  }
  return encodeSvg(svg);
}

/** A picture as a data URL, and whether it was drawn again from its address because its server failed. */
export interface Picture {
  data: string;
  redrawn: boolean;
}

/** A picture for the archive, or null when it cannot be had. Tries twice, except for an answer that will not change. */
export async function downloadImage(
  address: string,
  signal: AbortSignalLike,
): Promise<Picture | null> {
  for (let attempt = 0; attempt < 2 && !signal.aborted; attempt++) {
    try {
      return { data: await fetchImage(address, signal), redrawn: false };
    } catch (error) {
      const status = error instanceof Error && 'status' in error ? Number(error.status) : 0;
      if (status && status !== 408 && status !== 429 && status < 500) {
        break;
      }
    }
  }
  const copy = forumCopy(address);
  return copy ? { data: await encodeSvg(copy), redrawn: true } : null;
}
