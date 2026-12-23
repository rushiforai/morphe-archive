// A port of the userscript "Crack 유저노트 AI 정리·압축기" (crack-usernote-ai.user.js 0.9.0): writes,
// compresses, and reviews a user note with the user's own model API key, through the credentials
// and requester of the ai plugin.
//
// Crack 2.2.12's user note editor is UserNoteSettingScreen (module 8578, decompiled in
// crack/js/modules/8578_UserNoteSettingScreen.js), a plain function component
// that renders its text area as TextArea.Container with the note's `value`, `onChangeText`, and
// `maxLength`. The plugin wraps the screen, calls it, and puts a section "✨ AI 작성·압축·검토" that
// folds open right under that text area. The note is the prompt it compresses, and results go back
// through the same `onChangeText` that typing calls, so Crack's own save button saves them. The
// section itself is in panel.tsx.
import { getAi } from '../../ai/src/api.ts';
import { findDesignSystem as findKitDesignSystem } from '../../lib/crack.ts';
import { pluginDocuments } from '../../lib/documents.ts';
import { migrations } from './migrations.ts';
import { cloneElement, h, isElement, isFunctionComponent, withChildren } from '../../lib/react.ts';
import type { ReactElement } from 'react';
import type { Component, Node } from '../../lib/react.ts';
import { errorMessage } from '../../lib/util.ts';
import { featuresOf, PLUGIN, readSettings } from './ai.ts';
import type { Settings } from './ai.ts';
import { findDesignSystem } from './crack.ts';
import { UserNoteAiPanel } from './panel.tsx';
import type { NoteField } from './panel.tsx';

interface NoteProps {
  value: string;
  onChangeText: (text: string) => void;
  maxLength?: number;
}

function isNoteArea(node: unknown): node is ReactElement<NoteProps> {
  return (
    isElement(node) &&
    typeof node.props.value === 'string' &&
    typeof node.props.onChangeText === 'function' &&
    typeof node.props.maxLength === 'number'
  );
}

/**
 * What the screen rendered with `after(area)` placed right after its note text area, and that text
 * area's props. Leaves the tree as it is, and finds nothing, when it has no such text area.
 *
 * The scroll view around the text area also lets taps through while the keyboard is up. Otherwise
 * the first tap on a button under the note, after typing in one of its boxes, only hides the keyboard.
 */
function withAfterNote(
  node: Node,
  after: (area: NoteProps) => Node,
): { node: Node; area?: NoteProps } {
  if (!isElement(node)) {
    return { node };
  }
  const children = node.props.children;
  const list: ReadonlyArray<Node> = Array.isArray(children)
    ? (children as ReadonlyArray<Node>)
    : [children];
  for (let i = 0; i < list.length; i++) {
    const child = list[i];
    const before = list.slice(0, i);
    const rest = list.slice(i + 1);
    // The section goes in as a sibling of the text area, not in a list with it, which React would want keys for.
    if (isNoteArea(child)) {
      return {
        node: withChildren(node, ...before, child, after(child.props), ...rest),
        area: child.props,
      };
    }
    const found = withAfterNote(child, after);
    if (!found.area) {
      continue;
    }
    const scrolls = node.props.contentContainerStyle !== undefined;
    return {
      node: cloneElement(
        node,
        scrolls ? { keyboardShouldPersistTaps: 'handled' } : null,
        ...before,
        found.node,
        ...rest,
      ),
      area: found.area,
    };
  }
  return { node };
}

palace.plugin({
  id: 'usernote-ai',
  name: 'User note AI',

  init({ db, logger, onCleanup }) {
    // The model providers' credentials, shared with the other plugins, and the requester.
    const ai = getAi();
    const documents = pluginDocuments(db, migrations);
    let settings: Settings = readSettings({});
    let writing: Promise<unknown> = Promise.resolve();

    void Promise.all([ai.ready, documents.read('settings')])
      .then(([, text]) => {
        if (text != null) {
          settings = readSettings(JSON.parse(text));
        }
      })
      .catch((error: unknown) => logger.error(`Cannot read the settings: ${errorMessage(error)}`));

    onCleanup(ai.registerFeatures(PLUGIN, () => featuresOf(settings)));

    function saveSettings(next: Settings) {
      settings = readSettings(next);
      const text = JSON.stringify(settings);
      writing = writing
        .then(() => documents.write('settings', text))
        .catch((error: unknown) =>
          logger.error(`Cannot save the settings: ${errorMessage(error)}`),
        );
    }

    return palace.react.wrapComponent<Component<object>>('UserNoteSettingScreen', (Screen) => {
      if (!isFunctionComponent(Screen)) {
        return Screen;
      }
      return function UserNoteAiScreen(props: object) {
        // Crack's screen renders as part of this component, hooks and all, so that the section can
        // go under its text area and reach the note's current value.
        const screen = Screen(props);
        // The panel's own components, and those the ai plugin's picker and the shared rows draw with.
        if (!findDesignSystem() || !findKitDesignSystem()) {
          return screen;
        }
        const { node } = withAfterNote(screen, (area) => {
          const note: NoteField = {
            value: area.value,
            maxLength: area.maxLength,
            set: (text) => area.onChangeText(text),
          };
          return (
            <UserNoteAiPanel
              getSettings={() => settings}
              saveSettings={saveSettings}
              ai={ai}
              note={note}
            />
          );
        });
        return node;
      };
    });
  },
});
