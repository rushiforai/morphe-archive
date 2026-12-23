// Files the user picks and keeps: a file opened with Android's file picker, and a file saved to the
// Download folder. The picker is the one Crack ships, @react-native-documents/picker, called through
// its native module, which works before any of Crack's screens that use it have loaded. Not the
// SQLite documents of documents.ts, which a plugin keeps in its own database.
import { isRecord } from './util.ts';
import { native } from './react.ts';

export interface UserFiles {
  /** Lets the user pick a file, and resolves to its name and text, or to null when they back out. */
  openText(): Promise<{ name: string; text: string } | null>;
  /** Saves text to the Download folder, and resolves to where it is, which has another name when `name` was taken. */
  saveText(name: string, text: string, mimeType: string): Promise<string>;
}

/** RNDocumentPicker's native methods, as @react-native-documents/picker 10 calls them (Crack 2.2.12). */
interface DocumentPicker {
  /** Rejects with the code OPERATION_CANCELED when the user backs out. */
  pick(options: {
    mode: 'import';
    type: Array<string>;
    allowMultiSelection: false;
    allowVirtualFiles: false;
    requestLongTermAccess: false;
  }): Promise<Array<unknown>>;
  /** Copies picked files into the app's cache, where they can be read as files. */
  keepLocalCopy(options: {
    files: Array<{ uri: string; fileName: string }>;
    destination: 'cachesDirectory';
  }): Promise<Array<unknown>>;
}

function isDocumentPicker(module: unknown): module is DocumentPicker {
  return (
    isRecord(module) &&
    typeof module.pick === 'function' &&
    typeof module.keepLocalCopy === 'function'
  );
}

const text = (value: unknown): string => (typeof value === 'string' ? value : '');

export function nativeUserFiles(): UserFiles {
  return {
    async openText() {
      const picker = native().TurboModuleRegistry.get('RNDocumentPicker');
      if (!isDocumentPicker(picker)) {
        throw new Error('이 앱 버전에서는 파일을 열 수 없음. JSON 직접 입력을 사용해 주세요.');
      }
      let picked: Array<unknown>;
      try {
        picked = await picker.pick({
          mode: 'import',
          type: ['*/*'],
          allowMultiSelection: false,
          allowVirtualFiles: false,
          requestLongTermAccess: false,
        });
      } catch (error) {
        if (isRecord(error) && error.code === 'OPERATION_CANCELED') {
          return null;
        }
        throw error;
      }
      const file = picked.find(isRecord);
      if (!file) {
        return null;
      }
      if (text(file.error)) {
        throw new Error(text(file.error));
      }
      const name = text(file.name) || 'lore.json';
      const [copy] = await picker.keepLocalCopy({
        files: [{ uri: text(file.uri), fileName: name }],
        destination: 'cachesDirectory',
      });
      if (
        !isRecord(copy) ||
        copy.status !== 'success' ||
        !text(copy.localUri).startsWith('file://')
      ) {
        throw new Error(
          isRecord(copy) && text(copy.copyError) ? text(copy.copyError) : '파일을 읽을 수 없음',
        );
      }
      const path = decodeURIComponent(text(copy.localUri).slice('file://'.length));
      try {
        return { name, text: await palace.native.readFile(path) };
      } finally {
        await palace.native.deleteFile(path).catch(() => false);
      }
    },
    saveText(name, body, mimeType) {
      return palace.native.saveTextToDownloads(name, body, mimeType);
    },
  };
}
