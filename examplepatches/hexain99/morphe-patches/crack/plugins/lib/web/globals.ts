// The web globals the AI SDK's packages use that Crack's runtime lacks, or may lack when the ai
// plugin's script loads, before React Native sets up: the text codecs and the stream classes. build.mjs imports the ones a module of those packages names into that module, so the
// packages run unchanged and nothing is added to the app's own globals. The others they use,
// Headers and URL, are the runtime's own (lib/env.d.ts), and are used only when a call is made.
import { textDecode, textEncode } from '@borewit/text-codec';

export { ReadableStream, TransformStream, WritableStream } from 'web-streams-polyfill';

/** UTF-8 only, and each call decodes a whole text: nothing is kept for a next chunk. Called with `new`, it returns the object it made. */
export function TextDecoder(): { decode(bytes?: ArrayBuffer | Uint8Array): string } {
  return {
    decode: (bytes) =>
      bytes ? textDecode(bytes instanceof Uint8Array ? bytes : new Uint8Array(bytes), 'utf-8') : '',
  };
}

/** Called with `new`, it returns the object it made. */
export function TextEncoder(): { encode(text?: string): Uint8Array } {
  return { encode: (text = '') => textEncode(text, 'utf-8') };
}
