// age's passphrase encryption (age-encryption.org/v1) in its ASCII armor, so a file stays text and
// also opens with `age -d`. All of its cryptography runs in Java (Binary): scrypt and
// ChaCha20-Poly1305 off the JavaScript thread, and the HMACs of its keys and header on it. scrypt fills 128 * N * 8 bytes of the app's Java heap, so files are written at a lower
// work factor than age's default.
import { fromBytes, toBytes } from './binary.ts';
import type { Binary } from './binary.ts';

/** What encrypting and decrypting take of the device's binary methods. */
export type AgeBinary = Pick<
  Binary,
  | 'randomBytes'
  | 'scrypt'
  | 'chaCha20Poly1305Encrypt'
  | 'chaCha20Poly1305Decrypt'
  | 'hmacSha256Sync'
>;

const VERSION = 'age-encryption.org/v1';
const BEGIN = '-----BEGIN AGE ENCRYPTED FILE-----';
const END = '-----END AGE ENCRYPTED FILE-----';
const SCRYPT_LABEL = 'age-encryption.org/v1/scrypt';
/** 2^15 takes 32 MiB. 2^18, age's default, takes 256 MiB, more than the app's Java heap may hold. */
const LOG_N = 15;
/** The most a file read may ask: 2^16 takes 64 MiB, the most the bridge's scrypt fills. */
const MAX_LOG_N = 16;
const CHUNK = 64 * 1024;
const TAG = 16;

export const WRONG_PASSWORD = '비밀번호가 맞지 않음';
const DAMAGED = '암호화된 파일이 손상됨';

/** Bytes of an ASCII string. */
function ascii(text: string): Uint8Array {
  const out = new Uint8Array(text.length);
  for (let at = 0; at < text.length; at++) {
    out[at] = text.charCodeAt(at);
  }
  return out;
}

function concat(...parts: Array<Uint8Array>): Uint8Array {
  const out = new Uint8Array(parts.reduce((sum, part) => sum + part.length, 0));
  let at = 0;
  for (const part of parts) {
    out.set(part, at);
    at += part.length;
  }
  return out;
}

const raw64 = (bytes: Uint8Array) => fromBytes(bytes).replace(/=+$/, '');

/** age's unpadded base64, which must be written as age writes it. */
function fromRaw64(text: string): Uint8Array {
  if (!/^[A-Za-z0-9+/]*$/.test(text)) {
    throw new Error(DAMAGED);
  }
  const bytes = toBytes(text);
  if (raw64(bytes) !== text) {
    throw new Error(DAMAGED);
  }
  return bytes;
}

function chunkNonce(counter: number, last: boolean): Uint8Array {
  const nonce = new Uint8Array(12);
  for (let at = 10, left = counter; left > 0; at--, left = Math.floor(left / 256)) {
    nonce[at] = left % 256;
  }
  nonce[11] = last ? 1 : 0;
  return nonce;
}

const wrapKey = async (binary: AgeBinary, password: Uint8Array, salt: Uint8Array, logN: number) =>
  toBytes(
    await binary.scrypt(
      fromBytes(password),
      fromBytes(concat(ascii(SCRYPT_LABEL), salt)),
      2 ** logN,
      8,
      1,
      32,
    ),
  );
const seal = async (binary: AgeBinary, key: Uint8Array, nonce: Uint8Array, data: Uint8Array) =>
  toBytes(await binary.chaCha20Poly1305Encrypt(fromBytes(key), fromBytes(nonce), fromBytes(data)));
/** Rejects when the key is another or the data changed. */
const open = async (binary: AgeBinary, key: Uint8Array, nonce: Uint8Array, data: Uint8Array) =>
  toBytes(await binary.chaCha20Poly1305Decrypt(fromBytes(key), fromBytes(nonce), fromBytes(data)));
/** HKDF-SHA256 (RFC 5869) for a 32-byte key, which is its first block. Without a salt, the salt is 32 zero bytes. */
const hkdf32 = (binary: AgeBinary, key: Uint8Array, salt: Uint8Array | undefined, info: string) =>
  binary.hmacSha256Sync(
    binary.hmacSha256Sync(salt || new Uint8Array(32), key),
    concat(ascii(info), new Uint8Array([1])),
  );
const headerMac = (binary: AgeBinary, fileKey: Uint8Array, header: string) =>
  binary.hmacSha256Sync(hkdf32(binary, fileKey, undefined, 'header'), ascii(header));

export const isAgeArmor = (text: string) => text.trimStart().startsWith(BEGIN);

/** `plaintext` encrypted to the password, armored. */
export async function encrypt(
  binary: AgeBinary,
  password: Uint8Array,
  plaintext: Uint8Array,
): Promise<string> {
  const random = async () => toBytes(await binary.randomBytes(16));
  const [fileKey, salt, nonce] = [await random(), await random(), await random()];
  const body = await seal(
    binary,
    await wrapKey(binary, password, salt, LOG_N),
    new Uint8Array(12),
    fileKey,
  );
  const header = `${VERSION}\n-> scrypt ${raw64(salt)} ${LOG_N}\n${raw64(body)}\n---`;
  const parts = [ascii(`${header} ${raw64(headerMac(binary, fileKey, header))}\n`), nonce];
  const payloadKey = hkdf32(binary, fileKey, nonce, 'payload');
  const count = Math.max(1, Math.ceil(plaintext.length / CHUNK));
  for (let index = 0; index < count; index++) {
    parts.push(
      await seal(
        binary,
        payloadKey,
        chunkNonce(index, index === count - 1),
        plaintext.subarray(index * CHUNK, (index + 1) * CHUNK),
      ),
    );
  }
  const lines = fromBytes(concat(...parts)).match(/.{1,64}/g) || [];
  return `${BEGIN}\n${lines.join('\n')}\n${END}\n`;
}

/** The plaintext of an armored age file encrypted to a password. Throws WRONG_PASSWORD for another password. */
export async function decrypt(
  binary: AgeBinary,
  password: Uint8Array,
  armored: string,
): Promise<Uint8Array> {
  const text = armored.trim();
  if (!text.startsWith(BEGIN) || !text.endsWith(END)) {
    throw new Error(DAMAGED);
  }
  const inner = text.slice(BEGIN.length, -END.length).replace(/\s+/g, '');
  if (!/^[A-Za-z0-9+/]*={0,2}$/.test(inner)) {
    throw new Error(DAMAGED);
  }
  const data = toBytes(inner);

  const end = (from: number) => {
    const at = data.indexOf(10, from);
    if (at < 0) {
      throw new Error(DAMAGED);
    }
    return at;
  };
  const line = (from: number) => String.fromCharCode(...data.subarray(from, end(from)));
  const lines: Array<string> = [];
  let at = 0;
  for (;;) {
    const next = line(at);
    lines.push(next);
    at = end(at) + 1;
    if (next.startsWith('--- ')) {
      break;
    }
    if (lines.length > 4) {
      throw new Error('비밀번호로 암호화된 age 파일이 아님');
    }
  }
  const [version, stanza, body, macLine] = lines;
  const scrypt = /^-> scrypt ([A-Za-z0-9+/]{22}) ([1-9][0-9]?)$/.exec(stanza || '');
  if (version !== VERSION || !scrypt || !macLine || body.length !== 43) {
    throw new Error('비밀번호로 암호화된 age 파일이 아님');
  }
  const logN = Number(scrypt[2]);
  if (logN > MAX_LOG_N) {
    throw new Error(`암호화 강도가 너무 높아 이 기기에서 풀 수 없음 (2^${logN})`);
  }

  const wrapped = fromRaw64(body);
  const key = await wrapKey(binary, password, fromRaw64(scrypt[1]), logN);
  let fileKey: Uint8Array;
  try {
    fileKey = await open(binary, key, new Uint8Array(12), wrapped);
  } catch {
    throw new Error(WRONG_PASSWORD);
  }
  const header = `${version}\n${stanza}\n${body}\n---`;
  if (raw64(headerMac(binary, fileKey, header)) !== macLine.slice(4)) {
    throw new Error(DAMAGED);
  }

  const nonce = data.subarray(at, at + 16);
  if (nonce.length !== 16) {
    throw new Error(DAMAGED);
  }
  const payloadKey = hkdf32(binary, fileKey, nonce, 'payload');
  const chunks: Array<Uint8Array> = [];
  for (let from = at + 16, index = 0; ; index++) {
    const sealed = data.subarray(from, from + CHUNK + TAG);
    from += sealed.length;
    const last = from === data.length;
    if (
      sealed.length < TAG ||
      (!last && sealed.length < CHUNK + TAG) ||
      (sealed.length === TAG && index > 0)
    ) {
      throw new Error(DAMAGED);
    }
    try {
      chunks.push(await open(binary, payloadKey, chunkNonce(index, last), sealed));
    } catch {
      throw new Error(DAMAGED);
    }
    if (last) {
      return concat(...chunks);
    }
  }
}
