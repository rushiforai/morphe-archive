// Keeping the app running while a plugin's task does, through BackgroundService.kt in the Inject
// extension. Android freezes the app soon after the user leaves it, which cuts off the requests a
// task waits on. While a task holds the app, Android shows a notification with its title instead;
// tasks that report progress each get their own.

import { uid } from 'uid/single';

export interface BackgroundHold {
  /** Whether Android keeps the app running for this hold. False until it says so, and after `release`. */
  kept: () => boolean;
  /**
   * Shows what the task is doing in its notification, under its title, such as '대화 구간 3/10 분석 중'.
   * With `done` and `total`, the notification also shows a bar filled `done` of `total`.
   */
  progress: (text: string, done?: number, total?: number) => void;
  /** Sets the page a tap on the notification opens: a link Crack opens, such as https://crack.wrtn.ai/episode-chat/<story>/<chat>. */
  link: (url: string) => void;
  /** Lets the app go to sleep again once no other task holds it. Calling it again does nothing. */
  release: () => void;
}

let count = 0;

/**
 * Holds the app running until `release`. Hold it when the task starts: Android lets the app start
 * holding only while it is in the foreground, and a hold it refuses only reports false from `kept`.
 */
export function keepRunning(title: string): BackgroundHold {
  const id = `${Date.now().toString(36)}-${++count}-${uid(6)}`;
  let kept = false;
  let released = false;
  // Calls run on a pool of threads in Java, so each waits for the one before it: a newer step never shows before an older one.
  let queue = palace.native.holdBackground(id, title).then(
    (result) => {
      kept = result && !released;
    },
    () => {},
  );
  const send = (call: () => Promise<void>) => {
    queue = queue.then(call).then(
      () => {},
      () => {},
    );
  };
  return {
    kept: () => kept,
    progress(text, done, total) {
      if (!released) {
        send(() => palace.native.setBackgroundProgress(id, text, done ?? 0, total ?? 0));
      }
    },
    link(url) {
      if (!released) {
        send(() => palace.native.setBackgroundLink(id, url));
      }
    },
    release() {
      if (released) {
        return;
      }
      released = true;
      kept = false;
      send(() => palace.native.releaseBackground(id));
    },
  };
}
