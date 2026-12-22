// What every settings screen gets: the injector, the chat it was opened from, and the screen stack.
import type { App } from '../app.ts';
import type { Config } from '../defaults.ts';
import type { ChatRef } from '../types.ts';
import type { Component } from '../../../lib/react.ts';

export interface Screen {
  title: string;
  body: Component<{ ui: Ui }>;
}

export interface Ui {
  app: App;
  /** The chat whose settings screen the UI was opened from. */
  chat: ChatRef;
  /** Shows a screen on top of the current one. */
  open(screen: Screen): void;
  /** Leaves the current screen, or closes the settings from the first one. */
  back: () => void;
  /** Renders the current screen again, after something it shows has changed. */
  refresh(): void;
  /** Changes settings, saves them, and renders the screen again. */
  change(change: (config: Config) => void): void;
  alert(message: string): void;
  /** Asks a yes-or-no question. Resolves to false when the user backs out. */
  confirm(message: string, okLabel?: string): Promise<boolean>;
}
