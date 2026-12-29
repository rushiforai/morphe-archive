// Files the user picks and keeps: a file opened with Android's file picker, and a file saved to the
// Download folder. The picker is the one Crack ships, @react-native-documents/picker, called through
// its native module, which works before any of Crack's screens that use it have loaded. Not the
// SQLite documents of documents.ts, which a plugin keeps in its own database.
import { isRecord } from './util.ts';
import type { TurboModule } from 'react-native';
import { native } from './react.ts';

export interface UserFiles {
  /** Lets the user pick a file, and resolves to its name and text without a byte order mark, or to null when they back out. */
  openText(): Promise<{ name: string; text: string } | null>;
  /** Saves text to the Download folder, and resolves to where it is, which has another name when `name` was taken. */
  saveText(name: string, text: string, mimeType: string): Promise<string>;
}

interface PickedFile {
  uri: string;
  /** Null when the file's provider names none. */
  name: string | null;
  /** Why the file's name and type could not be read. */
  error: string | null;
}

type LocalCopy = { status: 'success'; localUri: string } | { status: 'error'; copyError: string };

/** RNDocumentPicker's native methods, as @react-native-documents/picker 10 calls them. */
interface DocumentPicker {
  /** Rejects with the code OPERATION_CANCELED when the user backs out. */
  pick(options: {
    mode: 'import';
    type: Array<string>;
    allowMultiSelection: false;
    allowVirtualFiles: false;
    requestLongTermAccess: false;
  }): Promise<[PickedFile]>;
  /** Copies picked files into the app's cache, where they can be read as files. */
  keepLocalCopy(options: {
    files: Array<{ uri: string; fileName: string }>;
    destination: 'cachesDirectory';
  }): Promise<[LocalCopy]>;
}

export function nativeUserFiles(): UserFiles {
  return {
    async openText() {
      const picker = native().TurboModuleRegistry.getEnforcing<DocumentPicker & TurboModule>(
        'RNDocumentPicker',
      );
      let file: PickedFile;
      try {
        [file] = await picker.pick({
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
      if (file.error) {
        throw new Error(file.error);
      }
      const name = file.name || 'lore.json';
      const [copy] = await picker.keepLocalCopy({
        files: [{ uri: file.uri, fileName: name }],
        destination: 'cachesDirectory',
      });
      if (copy.status === 'error') {
        throw new Error(copy.copyError);
      }
      const path = decodeURIComponent(copy.localUri.slice('file://'.length));
      try {
        return { name, text: (await palace.native.readFile(path)).replace(/^\uFEFF/, '') };
      } finally {
        await palace.native.deleteFile(path).catch(() => false);
      }
    },
    saveText(name, body, mimeType) {
      return palace.native.saveTextToDownloads(name, body, mimeType);
    },
  };
}
