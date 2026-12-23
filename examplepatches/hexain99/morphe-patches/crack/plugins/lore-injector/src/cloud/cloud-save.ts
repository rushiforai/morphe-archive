// The cloud save: encrypted backups on the userscript's server, which the app and the userscript
// both read. The server sees neither the password nor the backup; both sides derive the same key
// from the ID and password. Follows the userscript's client (injecter-6-sub-backup.js).
import type { Binary } from '../../../lib/binary.ts';
import { fromBase64Url, toBase64Url } from '../../../lib/binary.ts';
import { backupSummary, exportFullBackup, readBackup } from '../store/backup.ts';
import type { Backup, BackupSummary } from '../store/backup.ts';
import type { Store } from '../store/store.ts';
import { timedOut, timeoutSignal } from '../../../lib/timeout.ts';
import { errorMessage, isRecord } from '../../../lib/util.ts';

export const CLOUD_SAVE_URL = 'https://crack-lore-backup-sync.localai0301.workers.dev';
const CLOUD_SAVE_LIMIT = 10;

/** What a cloud save says about its backup: the backup's summary and how the payload is packed. */
export type CloudMeta = Partial<BackupSummary> & {
  payloadCompressed?: boolean;
  payloadFormat?: string;
};

/** The userscript and this plugin write it, so its fields are taken as written. */
const isCloudMeta = (value: unknown): value is CloudMeta => isRecord(value);

export interface CloudBackupItem {
  backupId: string;
  title?: string;
  createdAt?: number;
  payloadBytes?: number;
  encryptedMeta?: string;
  /** The decrypted summary, or null when it is missing or does not decrypt. */
  meta: CloudMeta | null;
}

/**
 * What the server answers, in the userscript's protocol, which it and this plugin both follow: an
 * object with these fields where the route has them.
 */
interface ServerReply {
  ok?: boolean;
  error?: string;
  message?: string;
  available?: boolean;
  token?: string;
  expiresAt?: number;
  /** A row of the list. The server does not have its summary in the clear. */
  items?: Array<Omit<CloudBackupItem, 'meta'>>;
  payload?: string;
}

export interface CloudSave {
  /** Whether a session is stored and not expired. */
  loggedIn(): boolean;
  userId(): string;
  checkId(userId: string): Promise<boolean>;
  register(userId: string, password: string): Promise<void>;
  login(userId: string, password: string): Promise<void>;
  logout(): void;
  list(): Promise<Array<CloudBackupItem>>;
  /** Saves the current data as a new backup. `onProgress` receives the userscript's status lines. */
  upload(onProgress?: (message: string) => void): Promise<{ migrated: number }>;
  /** Rejects when what the server holds does not decrypt or is not a backup. */
  download(backupId: string): Promise<Backup>;
  delete(backupId: string): Promise<void>;
}

function localizeServerError(message: string, status: number): string {
  const msg = message.trim();
  const lower = msg.toLowerCase();
  if (!msg) {
    return status ? `서버 요청 실패. HTTP ${status}` : '서버 요청 실패.';
  }
  if (lower.includes('id must use 3-80 letters')) {
    return 'ID는 3~80자의 영문, 숫자, 마침표, 밑줄, 하이픈만 사용할 수 있음.';
  }
  if (lower === 'id already exists') {
    return '이미 사용 중인 ID.';
  }
  if (lower === 'login failed') {
    return 'ID 또는 비밀번호가 맞지 않음.';
  }
  if (lower === 'login required') {
    return '로그인이 필요함. 다시 로그인할 것.';
  }
  if (lower === 'invalid auth secret') {
    return '로그인 정보 생성에 실패함. ID와 비밀번호를 다시 확인할 것.';
  }
  if (lower === 'invalid encrypted payload') {
    return '백업 암호화 데이터 형식이 올바르지 않음.';
  }
  if (lower.includes('backup limit reached')) {
    return '서버 백업은 최대 10개까지 보관됨. 기존 백업을 삭제한 뒤 다시 저장할 것.';
  }
  if (lower === 'backup not found') {
    return '선택한 서버 백업을 찾을 수 없음. 목록을 새로고침할 것.';
  }
  if (lower === 'post required') {
    return '서버 요청 방식이 올바르지 않음.';
  }
  if (lower.includes('d1 binding db missing')) {
    return '서버 DB 연결이 설정되지 않음.';
  }
  if (lower.startsWith('http ')) {
    return `서버 요청 실패. ${msg}`;
  }
  return msg;
}

/** The encryption both clients share. Exported for tests. */
export function createCloudCrypto(binary: Binary) {
  // Deriving a key takes 150,000 PBKDF2 rounds, so keep the last one.
  let cached: { id: string; key: Promise<string> } | null = null;

  function deriveKey(userId: string, password: string): Promise<string> {
    const id = `${userId}\n${password}`;
    if (!cached || cached.id !== id) {
      const key = Promise.all([
        binary.utf8Encode(password),
        binary.utf8Encode(`crack-lore-sync-backup:v1:${userId}`),
      ]).then(([pass, salt]) => binary.pbkdf2Sha256(pass, salt, 150_000, 32));
      cached = { id, key };
      key.catch(() => (cached = null));
    }
    return cached.key;
  }

  return {
    async authSecret(userId: string, password: string): Promise<string> {
      return toBase64Url(
        await binary.sha256(
          await binary.utf8Encode(`crack-lore-sync-auth:v1:${userId}:${password}`),
        ),
      );
    },

    async encryptJson(
      value: unknown,
      userId: string,
      password: string,
      opts: { compress?: boolean } = {},
    ): Promise<string> {
      const key = await deriveKey(userId, password);
      const iv = await binary.randomBytes(12);
      let plain = await binary.utf8Encode(JSON.stringify(value));
      if (opts.compress) {
        plain = await binary.gzip(plain);
      }
      const data = await binary.aesGcmEncrypt(key, iv, plain);
      return `${opts.compress ? 'v2gzip' : 'v1'}.${toBase64Url(iv)}.${toBase64Url(data)}`;
    },

    /** Resolves to what was encrypted, which is whatever the other side stored. */
    async decryptJson(cipher: string, userId: string, password: string): Promise<unknown> {
      const parts = cipher.split('.');
      if (parts.length !== 3 || (parts[0] !== 'v1' && parts[0] !== 'v2gzip')) {
        throw new Error('지원하지 않는 암호화 형식.');
      }
      const key = await deriveKey(userId, password);
      let bytes = await binary.aesGcmDecrypt(key, fromBase64Url(parts[1]), fromBase64Url(parts[2]));
      if (parts[0] === 'v2gzip') {
        bytes = await binary.gunzip(bytes);
      }
      return JSON.parse(await binary.utf8Decode(bytes)) as unknown;
    },
  };
}

export function createCloudSave(
  store: Store,
  binary: Binary,
  fetch: typeof globalThis.fetch,
  serverUrl = CLOUD_SAVE_URL,
): CloudSave {
  const crypto = createCloudCrypto(binary);
  const config = () => store.settings.config;

  function session(): { userId: string; token: string; password: string } | null {
    const { backupServerId, backupServerToken, backupServerPassword, backupServerTokenExpiresAt } =
      config();
    if (!backupServerId || !backupServerToken || !backupServerPassword) {
      return null;
    }
    if (backupServerTokenExpiresAt && backupServerTokenExpiresAt < Date.now()) {
      return null;
    }
    return { userId: backupServerId, token: backupServerToken, password: backupServerPassword };
  }

  function requireSession() {
    const current = session();
    if (!current) {
      throw new Error('먼저 로그인해야 함.');
    }
    return current;
  }

  /** Resolves to the server's answer, an object. Rejects with a message for the user when the server refuses. */
  async function post(
    path: string,
    body: Record<string, unknown>,
    token?: string,
  ): Promise<ServerReply> {
    const headers: Record<string, string> = { 'Content-Type': 'application/json' };
    if (token) {
      headers.Authorization = `Bearer ${token}`;
    }
    const { response, text } = await fetch(serverUrl + path, {
      method: 'POST',
      headers,
      body: JSON.stringify(body),
      signal: timeoutSignal(120_000),
    })
      .then(async (response) => ({ response, text: await response.text() }))
      .catch((error: unknown) => {
        throw new Error(
          timedOut(error) ? '타임아웃 (120초)' : `네트워크 오류: ${errorMessage(error)}`,
        );
      });
    let data: unknown;
    try {
      data = text ? JSON.parse(text) : null;
    } catch {
      data = { message: text };
    }
    const reply = isRecord(data) ? (data as ServerReply) : null;
    if (!response.ok || !reply || reply.ok === false) {
      throw new Error(
        localizeServerError(
          reply?.error || reply?.message || `HTTP ${response.status}`,
          response.status,
        ),
      );
    }
    return reply;
  }

  function assertInput(userId: string, password: string): void {
    if (!userId.trim()) {
      throw new Error('ID를 입력해야 함.');
    }
    if (!password) {
      throw new Error('비밀번호를 입력해야 함.');
    }
  }

  async function listRaw(current: {
    userId: string;
    token: string;
    password: string;
  }): Promise<Array<CloudBackupItem>> {
    const response = await post('/api/backups/list', {}, current.token);
    const result: Array<CloudBackupItem> = [];
    for (const item of response.items ?? []) {
      let meta: CloudMeta | null = null;
      try {
        if (item.encryptedMeta) {
          const read = await crypto.decryptJson(
            item.encryptedMeta,
            current.userId,
            current.password,
          );
          meta = isCloudMeta(read) ? read : null;
        }
      } catch {
        // Saved under another password, or damaged; the row still lists by title.
      }
      result.push({ ...item, meta });
    }
    return result;
  }

  /**
   * Rewrites backups saved before the userscript compressed them, as its own upload does. The
   * server cannot: it never has the key.
   */
  async function compressLegacyBackups(
    current: ReturnType<typeof requireSession>,
    items: Array<CloudBackupItem>,
    onProgress: (message: string) => void,
  ): Promise<number> {
    const candidates = items.filter(
      (item) => !(item.meta?.payloadCompressed || item.meta?.payloadFormat === 'v2gzip'),
    );
    let migrated = 0;
    for (let i = 0; i < candidates.length; i++) {
      const item = candidates[i];
      onProgress(`기존 서버 백업 압축 중: ${i + 1}/${candidates.length}`);
      const downloaded = await post('/api/backups/get', { backupId: item.backupId }, current.token);
      const payload = downloaded.payload || '';
      if (payload.startsWith('v2gzip.')) {
        continue;
      }
      if (!payload.startsWith('v1.')) {
        throw new Error('기존 백업의 암호화 형식을 확인할 수 없음.');
      }
      const data = await crypto.decryptJson(payload, current.userId, current.password);
      const compressed = await crypto.encryptJson(data, current.userId, current.password, {
        compress: true,
      });
      let encryptedMeta = item.encryptedMeta || '';
      if (item.meta) {
        encryptedMeta = await crypto.encryptJson(
          { ...item.meta, payloadCompressed: true, payloadFormat: 'v2gzip' },
          current.userId,
          current.password,
        );
      }
      await post(
        '/api/backups/replace',
        { backupId: item.backupId, payload: compressed, encryptedMeta },
        current.token,
      );
      migrated++;
    }
    return migrated;
  }

  return {
    loggedIn: () => session() != null,
    userId: () => config().backupServerId || '',

    async checkId(userId) {
      if (!userId.trim()) {
        throw new Error('ID를 입력해야 함.');
      }
      return (await post('/api/check-id', { id: userId })).available === true;
    },

    async register(userId, password) {
      assertInput(userId, password);
      await post('/api/register', {
        id: userId,
        authSecret: await crypto.authSecret(userId, password),
      });
    },

    async login(userId, password) {
      assertInput(userId, password);
      const data = await post('/api/login', {
        id: userId,
        authSecret: await crypto.authSecret(userId, password),
      });
      const settings = config();
      settings.backupServerId = userId;
      settings.backupServerPassword = password;
      settings.backupServerToken = data.token || '';
      settings.backupServerTokenExpiresAt = data.expiresAt || 0;
      store.settings.save();
    },

    logout() {
      const settings = config();
      settings.backupServerPassword = '';
      settings.backupServerToken = '';
      settings.backupServerTokenExpiresAt = 0;
      store.settings.save();
    },

    list: async () => listRaw(requireSession()),

    async upload(onProgress = () => {}) {
      const current = requireSession();
      onProgress('기존 서버 백업 확인 중...');
      const items = await listRaw(current);
      const migrated = await compressLegacyBackups(current, items, onProgress);
      if (items.length >= CLOUD_SAVE_LIMIT) {
        throw new Error('서버 백업은 최대 10개까지 보관됨. 기존 백업을 삭제한 뒤 다시 저장할 것.');
      }
      onProgress('현재 백업 만드는 중...');
      // Vectors, history, logs, and keys stay on the device: the server stores only what a restore needs.
      const data = exportFullBackup(store);
      onProgress('백업 압축/암호화 중...');
      const payload = await crypto.encryptJson(data, current.userId, current.password, {
        compress: true,
      });
      const meta = { ...backupSummary(data), payloadCompressed: true, payloadFormat: 'v2gzip' };
      const encryptedMeta = await crypto.encryptJson(meta, current.userId, current.password);
      onProgress('서버에 업로드 중...');
      await post(
        '/api/backups/create',
        { title: `backup-${new Date().toISOString().slice(0, 19)}`, payload, encryptedMeta },
        current.token,
      );
      return { migrated };
    },

    async download(backupId) {
      const current = requireSession();
      const response = await post('/api/backups/get', { backupId }, current.token);
      return readBackup(
        await crypto.decryptJson(response.payload || '', current.userId, current.password),
      );
    },

    async delete(backupId) {
      await post('/api/backups/delete', { backupId }, requireSession().token);
    },
  };
}
