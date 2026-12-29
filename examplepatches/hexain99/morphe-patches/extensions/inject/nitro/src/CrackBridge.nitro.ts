// palace.native: what a Palace plugin calls in Java. This file is the bridge's one definition.
// Nitrogen (`npm run generate` in this directory) writes the C++ interface libpalace.so implements
// from it, and the plugins' types read it as it is.
//
// A method that answers at once runs on the JS thread, so it must be quick. A method that answers a
// Promise runs on a background thread, and the Promise rejects with an Error holding the Java stack
// trace. Relative paths resolve against the app's files/ directory. Bytes are ArrayBuffers.
import type { HybridObject } from 'react-native-nitro-modules';

export interface BridgeInfo {
  name: string;
  bridgeVersion: number;
  /** The Nitro Modules version the bridge is built against, which is the app's. */
  nitroVersion: string;
}

export interface PluginStatus {
  /** The Hermes bytecode version the app runs. */
  bytecodeVersion: number;
}

/** A file in the device's Download folder. */
export interface SavedFile {
  /** Where it is, for showing to the user. */
  place: string;
  /** Its content URI, which openFile and shareFile take. */
  uri: string;
}

/** A value SQLite stores or returns. Booleans are stored as 1 and 0, and blobs are ArrayBuffers. */
export type SqlValue = string | number | boolean | null | ArrayBuffer;

export interface SqlStatement {
  sql: string;
  args: SqlValue[];
}

export interface SqlRows {
  columns: string[];
  /** Each row's values, in the order of the columns. */
  rows: SqlValue[][];
}

/** How far a download is, in bytes. A total of -1 is unknown. */
export interface EmbedProgress {
  done: number;
  total: number;
}

export interface CrackBridge extends HybridObject<{ android: 'c++' }> {
  info(): BridgeInfo;
  /** Logs to logcat under the CrackInject tag. */
  log(message: string): void;

  fileExists(path: string): Promise<boolean>;
  /** The file as UTF-8 text. */
  readFile(path: string): Promise<string>;
  /** Replaces the file whole, creating its directories. */
  writeFile(path: string, text: string): Promise<void>;
  /** Adds text to the end of the file, creating it and its directories. */
  appendFile(path: string, text: string): Promise<void>;
  /** Whether a file or an empty directory was deleted. */
  deleteFile(path: string): Promise<boolean>;
  /** The names in a directory, sorted, or undefined when it is not a directory. */
  listFiles(path: string): Promise<string[] | undefined>;
  /**
   * Saves UTF-8 text in the device's Download folder and answers where it is, for showing to the
   * user. The MIME type, text/plain when left out, must match the name's extension.
   */
  saveTextToDownloads(name: string, text: string, mimeType?: string): Promise<string>;
  /**
   * Copies a file to the device's Download folder under that name and deletes the original, for a
   * file too large to pass as one text.
   */
  moveFileToDownloads(path: string, name: string, mimeType: string): Promise<SavedFile>;
  /** Opens a file in an app for its type, which the user picks when there are several. Leaves out Android's HTML Viewer, which runs no JavaScript. */
  openFile(uri: string, mimeType: string): Promise<void>;
  /** Opens Android's share sheet with a file. */
  shareFile(uri: string, mimeType: string): Promise<void>;

  pluginStatus(): Promise<PluginStatus>;
  /** Downloads a plugin, keeping it only with that SHA-256 and the app's bytecode version. Answers its size. */
  downloadPlugin(url: string, sha256: string, id: string): Promise<number>;
  /** Runs an installed plugin in the running app. */
  runPlugin(id: string): Promise<void>;

  /** Whether the app's windows are blank in the recent apps list. */
  hideRecents(hide: boolean): void;

  utf8Encode(text: string): Promise<ArrayBuffer>;
  utf8Decode(bytes: ArrayBuffer): Promise<string>;
  /** Standard base64, with padding. */
  base64Encode(bytes: ArrayBuffer): string;
  /** Reads standard base64, with or without padding. */
  base64Decode(text: string): ArrayBuffer;
  randomBytes(count: number): Promise<ArrayBuffer>;
  sha256(bytes: ArrayBuffer): Promise<ArrayBuffer>;
  /** The hash, at once on the JavaScript thread: for small inputs. */
  sha256Sync(bytes: ArrayBuffer): ArrayBuffer;
  /** HMAC-SHA256, at once on the JavaScript thread: for small inputs. */
  hmacSha256Sync(key: ArrayBuffer, data: ArrayBuffer): ArrayBuffer;
  pbkdf2Sha256(password: ArrayBuffer, salt: ArrayBuffer, iterations: number, keyBytes: number): Promise<ArrayBuffer>;
  /** The ciphertext followed by the 16-byte tag, as WebCrypto returns it. */
  aesGcmEncrypt(key: ArrayBuffer, iv: ArrayBuffer, data: ArrayBuffer): Promise<ArrayBuffer>;
  aesGcmDecrypt(key: ArrayBuffer, iv: ArrayBuffer, data: ArrayBuffer): Promise<ArrayBuffer>;
  /** scrypt with cost `n`, a power of two. Refused when 128 * n * r is over 64 MiB, the memory it takes. */
  scrypt(password: ArrayBuffer, salt: ArrayBuffer, n: number, r: number, p: number, keyBytes: number): Promise<ArrayBuffer>;
  /** ChaCha20-Poly1305 (RFC 8439) with a 12-byte nonce and no associated data. The 16-byte tag follows the ciphertext. */
  chaCha20Poly1305Encrypt(key: ArrayBuffer, nonce: ArrayBuffer, data: ArrayBuffer): Promise<ArrayBuffer>;
  chaCha20Poly1305Decrypt(key: ArrayBuffer, nonce: ArrayBuffer, data: ArrayBuffer): Promise<ArrayBuffer>;
  gzip(bytes: ArrayBuffer): Promise<ArrayBuffer>;
  gunzip(bytes: ArrayBuffer): Promise<ArrayBuffer>;

  // A plugin's SQLite database, by the plugin's ID. A plugin uses its `db`, which queues these
  // calls; a call made here skips that queue. `transaction` is the number dbBegin answered, or 0
  // for a call outside one.
  dbQuery(id: string, sql: string, args: SqlValue[], transaction: number): Promise<SqlRows>;
  /** Runs the statements all or none, and answers how many rows they changed. */
  dbExecute(id: string, statements: SqlStatement[], transaction: number): Promise<number>;
  dbBegin(id: string): Promise<number>;
  dbCommit(id: string, transaction: number): Promise<void>;
  dbRollback(id: string, transaction: number): Promise<void>;

  /** Keeps the app running for a task, with a notification of that title. False when Android refuses. */
  holdBackground(id: string, title: string): Promise<boolean>;
  /** What the task's notification says, with a bar filled `done` of `total` unless both are 0. */
  setBackgroundProgress(id: string, text: string, done: number, total: number): Promise<void>;
  /** The page a tap on the task's notification opens. */
  setBackgroundLink(id: string, link: string): Promise<void>;
  releaseBackground(id: string): Promise<void>;
  /** Whether Android exempts the app from battery optimization, which can stop a task held running. */
  ignoresBatteryOptimizations(): boolean;
  /** Opens Android's dialog that exempts the app from battery optimization, or else the list of exempt apps. */
  requestIgnoreBatteryOptimizations(): void;

  // Text encoders that run on the device. A pack is a directory of an encoder's files, and one pack
  // is loaded at a time. Pack and file names are letters, digits, dots, dashes, and underscores.
  /** Whether the app carries the encoder library. */
  embedAvailable(): Promise<boolean>;
  /** The pack's whole files on the device, by name, with their sizes in bytes. */
  embedFiles(pack: string): Promise<Record<string, number>>;
  /** Downloads an https URL as the pack's file, keeping it only with that SHA-256, in lower-case hex. */
  embedDownload(url: string, pack: string, file: string, sha256: string): Promise<void>;
  /** How far the download of the pack's file is, or undefined when none runs. */
  embedProgress(pack: string, file: string): Promise<EmbedProgress | undefined>;
  embedCancel(pack: string, file: string): Promise<void>;
  embedRemove(pack: string): Promise<void>;
  /** Makes the pack the one loaded, in place of any other. */
  embedLoad(pack: string): Promise<void>;
  embedUnload(): Promise<void>;
  /** The text's vector by the pack. Rejects when the pack is not the one loaded. */
  embedText(pack: string, text: string): Promise<number[]>;
}
