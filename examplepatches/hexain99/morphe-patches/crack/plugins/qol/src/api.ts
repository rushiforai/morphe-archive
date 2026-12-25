// What this plugin offers the others: a place for their settings on its screen, 편의 기능.
import type { Component } from '../../lib/react.ts';

const QOL_PLUGIN = 'qol';

/** The titles of the screen's sections, from the top. */
export type SectionTitle = '하단 탭' | '스토리 페이지' | '채팅' | '앱';

export interface Qol {
  /**
   * Draws `Setting`, such as a SelectRow of lib/kit.tsx, in a section of the screen, below its
   * switches. The plugin that adds a setting stores it. Returns the undo.
   */
  addSetting: (section: SectionTitle, Setting: Component<object>) => PalaceUndo;
  /**
   * What the user set a switch of the screen to, also one it no longer has, so that a plugin that
   * takes over a feature can start from the user's choice. Undefined for one the user never set.
   */
  storedSwitch: (name: string) => Promise<boolean | undefined>;
}

/**
 * The plugin's API, or undefined in an app without it. Runs this plugin's init first when its turn
 * has not come, so call it in or after init.
 */
export function getQol(): Qol | undefined {
  return palace.plugins.use<Qol>(QOL_PLUGIN);
}
