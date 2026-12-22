// The globals of Crack's JavaScript runtime that plugins use: Hermes plus what React Native
// installs. tsconfig.json leaves out the "dom" library, so anything not declared here, such as
// document or localStorage, does not compile.
//
// Tests run in Node.js and take these from its own types instead (tsconfig.test.json leaves this
// file out), so sources name no type from this file.

declare function fetch(
  url: string,
  init?: {
    method?: string;
    headers?: Record<string, string>;
    body?: string;
    signal?: { readonly aborted: boolean };
  },
): Promise<{
  readonly ok: boolean;
  readonly status: number;
  readonly headers: {
    get(name: string): string | null;
    forEach(callback: (value: string, name: string) => void): void;
  };
  text(): Promise<string>;
}>;

/** Crack's AbortSignal has no `reason` or `throwIfAborted()`. */
declare const AbortController: {
  new (): {
    readonly signal: {
      readonly aborted: boolean;
      addEventListener(type: 'abort', listener: (event: unknown) => void): void;
      removeEventListener(type: 'abort', listener: (event: unknown) => void): void;
    };
    abort(): void;
  };
};

/** React Native's, from its fetch polyfill. */
declare const Headers: { new (): object };

/** React Native's, which ends an address without a query or fragment with a slash, or the standard one of react-native-url-polyfill once Crack installs it. */
declare const URL: {
  new (url: string, base?: string): { readonly origin: string; readonly protocol: string };
};

declare function setTimeout(callback: () => void, ms?: number): number;
declare function clearTimeout(handle: number | undefined): void;

/** Hermes's own, on binary strings: one character a byte. */
declare function atob(base64: string): string;
declare function btoa(binary: string): string;
