// The plugin's screens, opened from a row in Crack's settings and from the chat plugin's list of what
// a chat adds to its messages: the chat modes, and for each the prompt the player writes for it.
import { crack } from '../../lib/crack.ts';
import type { ChatKind } from '../../lib/chat-screen.ts';
import { LinkRow, Note, Section, SelectRow, TextRow } from '../../lib/kit.tsx';
import { Fragment, h, useEffect, useState } from '../../lib/react.ts';
import { defineScreen, ScreenPage } from '../../lib/screen.tsx';
import type { Navigation } from '../../lib/screen.tsx';
import { registerSettingRow } from '../../lib/setting-list.ts';
import { errorMessage, formatCount } from '../../lib/util.ts';
import type { Mode } from './modes.ts';
import type { Prompts } from './prompts.ts';

export const TITLE = '대화 모드별 프롬프트';
/** The footer-fill plugin's row; this row goes after it, or first without that plugin. */
const AFTER = '잘린 하단 채우기';

const ABOUT =
  '대화 모드마다 프롬프트를 써 두면, 채팅이 그 모드일 때만 보내는 메시지에 붙습니다. 답변이 시작되면 저장된 메시지에서 다시 지워집니다. 다시 생성할 때도 붙습니다.';
const LIMITS =
  "메시지와 합쳐 2,000자를 넘으면 프롬프트는 붙지 않습니다. 채팅마다 끄려면 그 채팅의 설정에서 '붙일 내용과 순서'를 여세요.";
const UNREADABLE =
  '대화 모드 목록을 불러오지 못했습니다. 화면을 다시 열면 다시 불러옵니다. 이미 쓴 프롬프트는 아래에서 고칠 수 있습니다.';
const PLACEHOLDER = '예: 대사보다 묘사를 길게 쓰고, 내 캐릭터의 행동은 대신 쓰지 마세요.';
const PREVIEW = 60;

const KINDS: ReadonlyArray<[kind: ChatKind, title: string]> = [
  ['episode', '스토리 채팅'],
  ['character', '캐릭터챗'],
];

export interface SettingsUiDeps {
  prompts: Prompts;
  /** The modes of a kind of chat. Rejects when Crack does not say. */
  list: (kind: ChatKind) => Promise<ReadonlyArray<Mode>>;
  warn: (message: string) => void;
}

/** The start of a prompt, on one line. */
function previewOf(text: string): string {
  const letters = Array.from(text.trim().replace(/\s+/g, ' '));
  return letters.length > PREVIEW ? `${letters.slice(0, PREVIEW).join('')}…` : letters.join('');
}

export function installSettingsUi({ prompts, list, warn }: SettingsUiDeps): {
  open: () => void;
  remove: () => void;
} {
  function usePrompts(): void {
    const [, setTick] = useState(0);
    useEffect(() => {
      prompts.read();
      return prompts.onChange(() => setTick((tick) => tick + 1));
    }, []);
  }

  const editor = defineScreen<{ mode: Mode }>('mode-prompts/prompt', ({ navigation, route }) => {
    const { mode } = route.params;
    usePrompts();
    const { Typo } = crack();
    const text = prompts.textOf(mode.key);
    return (
      <ScreenPage title={mode.name} navigation={navigation}>
        <Section>
          <TextRow
            label="메시지에 붙일 프롬프트"
            desc="쓰는 대로 저장됩니다. 비워 두면 이 모드에서는 아무것도 붙지 않습니다."
            placeholder={PLACEHOLDER}
            multiline
            value={text}
            onChange={(next) => prompts.set(mode, { text: next })}
          />
          <Typo size="xs" fontColor="mutedForeground" style={{ textAlign: 'right' }}>
            {`${formatCount(Array.from(text.trim()).length)}자`}
          </Typo>
          <SelectRow
            label="붙일 위치"
            value={prompts.positionOf(mode.key)}
            options={[
              ['메시지 앞', 'before'],
              ['메시지 뒤', 'after'],
            ]}
            onChange={(position) => prompts.set(mode, { position })}
          />
        </Section>
      </ScreenPage>
    );
  });

  function ModeRow({ mode }: { mode: Mode }) {
    const text = prompts.textOf(mode.key);
    return (
      <LinkRow
        label={mode.name}
        desc={[mode.description, text.trim() && `✎ ${previewOf(text)}`].filter(Boolean).join('\n')}
        onPress={() => editor.open({ mode })}
      />
    );
  }

  function ModesScreen({ navigation }: { navigation: Navigation }) {
    usePrompts();
    /** The modes of each of KINDS, or null while they load. */
    const [modes, setModes] = useState<ReadonlyArray<ReadonlyArray<Mode>> | null>(null);
    const [failed, setFailed] = useState(false);
    useEffect(() => {
      const listed = KINDS.map(([kind]) =>
        list(kind).catch((error: unknown) => {
          warn(`Cannot list the ${kind} modes: ${errorMessage(error)}`);
          setFailed(true);
          return [];
        }),
      );
      void Promise.all(listed).then(setModes);
    }, []);
    const keys = new Set(modes?.flat().map(({ key }) => key));
    const others = prompts.all().filter(({ mode }) => !keys.has(mode));
    return (
      <ScreenPage title={TITLE} navigation={navigation}>
        <Section>
          <Note text={ABOUT} />
          <Note text={LIMITS} />
          {failed ? <Note text={UNREADABLE} tone="error" /> : null}
        </Section>
        {modes ? (
          <Fragment>
            {KINDS.map(([kind, title], at) =>
              modes[at].length ? (
                <Section key={kind} title={title}>
                  {modes[at].map((mode) => (
                    <ModeRow key={mode.key} mode={mode} />
                  ))}
                </Section>
              ) : null,
            )}
            {others.length ? (
              <Section title="목록에 없는 모드">
                {others.map(({ mode, name }) => (
                  <ModeRow key={mode} mode={{ key: mode, name, description: '' }} />
                ))}
              </Section>
            ) : null}
          </Fragment>
        ) : (
          <Section>
            <Note text="대화 모드를 불러오는 중…" />
          </Section>
        )}
      </ScreenPage>
    );
  }

  const screen = defineScreen('mode-prompts/modes', ModesScreen);
  const undos = [
    screen.register(),
    editor.register(),
    registerSettingRow(TITLE, () => screen.open(), { after: AFTER }),
  ];
  return {
    open: () => screen.open(),
    remove: () => undos.forEach((undo) => undo()),
  };
}
