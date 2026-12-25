/// <reference types="react-native" />
// The globals of Crack's JavaScript runtime that plugins use: Hermes plus what React Native
// installs. React Native's own types declare fetch, the timers, AbortController, and the rest of
// what it installs; this adds what they leave out. tsconfig.json leaves out the "dom" library, so
// anything declared in neither, such as document or localStorage, does not compile.
//
// Tests run in Node.js and take these from its own types instead (tsconfig.test.json leaves this
// file out), so sources name no type from this file.

/** React Native's, which ends an address without a query or fragment with a slash, or the standard one of react-native-url-polyfill once Crack installs it. */
interface URL {
  readonly hostname: string;
  readonly origin: string;
  readonly protocol: string;
}

/** React Native's, which ignores a timer that was never set; its types take only a number. */
declare function clearTimeout(handle: number | undefined): void;

/** Hermes's own, on binary strings: one character a byte. */
declare function atob(base64: string): string;
declare function btoa(binary: string): string;
