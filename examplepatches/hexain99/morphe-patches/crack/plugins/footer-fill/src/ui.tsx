// A chat's settings screen gets the chat's switch, and Crack's settings get a row, under the AI
// connections', that opens the plugin's screen: what happened to the last reply it looked at, and,
// shared by every chat, the decision model's connection and model and its threshold, and the
// writing model's connection and model. Only a story chat gets the switch, under "스토리 고급 설정".
// A Crack whose components cannot be found gets neither row.
import { SETTINGS_PLACE, SETTINGS_TITLE } from '../../ai/src/api.ts';
import type { Ai } from '../../ai/src/api.ts';
import { registerChatSettingRow, STORY_ADVANCED_SETTINGS_TITLE } from '../../lib/chat-screen.ts';
import type { ScreenChat } from '../../lib/chat-screen.ts';
import { crackIcon } from '../../lib/crack.ts';
import { NumberRow, Note, Section } from '../../lib/kit.tsx';
import { h, useEffect, useState } from '../../lib/react.ts';
import { defineScreen, ScreenPage } from '../../lib/screen.tsx';
import type { Navigation } from '../../lib/screen.tsx';
import { registerSettingRow } from '../../lib/setting-list.ts';
import { judgeChoice, PLUGIN, writerChoice } from './fill.ts';
import type { Filler, Settings } from './fill.ts';

const TITLE = PLUGIN.name;
const SWITCH = '이 채팅에서 잘린 하단 채우기';

/** Crack's ArrowDownSquareStroke icon. */
const SwitchIcon = crackIcon([
  '0 0 24 24',
  [
    [
      'M12.8002 6.24023V14.928L15.7145 12.0137L16.8459 13.145L12.0002 17.9907L7.15454 13.145L8.28591 12.0137L11.2002 14.928V6.24023H12.8002Z',
    ],
    [
      'M3.5002 2.19922C2.78223 2.19922 2.2002 2.78125 2.2002 3.49922V20.4992C2.2002 21.2172 2.78223 21.7992 3.5002 21.7992H20.5002C21.2182 21.7992 21.8002 21.2172 21.8002 20.4992V3.49922C21.8002 2.78125 21.2182 2.19922 20.5002 2.19922H3.5002ZM3.8002 20.1992V3.79922H20.2002V20.1992H3.8002Z',
      true,
    ],
  ],
]);
const DEFAULT_MODEL = '기본 모델';

export interface SettingsStore {
  get(): Settings;
  set(change: Partial<Settings>): void;
}

function FooterFillScreen(props: {
  ai: Ai;
  filler: Filler;
  settings: SettingsStore;
  navigation: Navigation;
}) {
  const { ai, filler } = props;
  const [, setTick] = useState(0);
  const refresh = () => setTick((tick) => tick + 1);
  useEffect(() => filler.onChange(refresh), []);
  const settings = props.settings.get();
  const edit = (change: Partial<Settings>) => {
    props.settings.set(change);
    refresh();
  };
  const last = filler.last();
  const judge = ai.resolve('decide', judgeChoice(settings)).connection;
  const judgeDecisions = judge && ai.decisionProviderOf(judge.provider);
  const judgeDefault = judgeDecisions ? ai.defaultDecisionModel(judgeDecisions) : '';

  return (
    <ScreenPage title={TITLE} navigation={props.navigation}>
      <Section>
        <Note text="응답이 길이 제한에 걸려 끝의 상태창 같은 하단이 잘리면, 판단 모델이 앞선 응답들과 비교해 잘렸는지 보고, 작성 모델이 잘린 뒤를 이어 써서 응답에 붙입니다. 채팅 설정에서 켠 채팅에서, 크랙이 잘렸다고 표시한 응답('이어서 생성'이 뜨는 응답)마다 판단 모델을 한 번 부르고 잘렸을 때만 작성 모델을 부릅니다." />
      </Section>
      <Section title="최근 결과">
        <Note
          text={
            last
              ? `${new Date(last.at).toLocaleTimeString()} · ${last.text}`
              : '아직 살펴본 응답 없음.'
          }
          tone={last && last.tone !== 'plain' ? last.tone : undefined}
        />
      </Section>
      <Section title="판단 모델">
        <ai.AiModelPicker
          operation="decide"
          selection={{ connection: judgeChoice(settings), model: settings.decisionModel }}
          labels={{
            connection: '판단할 연결',
            model: '판단할 모델',
            defaultModel: `연결의 기본 판단 모델${judgeDefault ? ` (${judgeDefault})` : ''}`,
          }}
          consequence="그동안은 응답마다 작성 모델이 직접 판단합니다."
          onChange={(selection, connection) =>
            edit({
              ...(selection.connection.kind === 'explicit' && connection
                ? { decisionCredential: connection.id }
                : null),
              decisionModel: selection.model,
            })
          }
        />
        <NumberRow
          label="채울 확률 기준 (%)"
          value={settings.threshold}
          min={1}
          max={99}
          onChange={(threshold) => edit({ threshold })}
        />
      </Section>
      <Section title="작성 모델">
        <ai.AiModelPicker
          operation="generate"
          selection={{
            connection: writerChoice(settings),
            model: settings.model,
            reasoning: settings.reasoning,
            reasoningBudget: settings.reasoningBudget,
          }}
          labels={{ connection: '작성할 연결', model: '모델', defaultModel: DEFAULT_MODEL }}
          onChange={(selection, connection) =>
            edit({
              ...(selection.connection.kind === 'explicit' && connection
                ? { provider: connection.provider, credential: connection.id }
                : null),
              model: selection.model,
              reasoning: selection.reasoning,
              reasoningBudget: selection.reasoningBudget,
            })
          }
        />
        <Note text={`API 키 등 연결 정보는 ${SETTINGS_PLACE}에서 등록합니다.`} />
      </Section>
    </ScreenPage>
  );
}

/**
 * Adds the screen, the row that opens it to Crack's settings, and the chat's switch to the settings
 * screens of story chats. Returns what opens the screen, and the undo.
 */
export function installSettingsUi(
  ai: Ai,
  filler: Filler,
  settings: SettingsStore,
): { open: () => void; remove: () => void } {
  const screen = defineScreen('footer-fill/settings', (props) => (
    <FooterFillScreen ai={ai} filler={filler} settings={settings} navigation={props.navigation} />
  ));
  const unregister = screen.register();
  const unlist = registerSettingRow(TITLE, () => screen.open(), SETTINGS_TITLE);
  const unswitch = registerChatSettingRow({
    section: TITLE,
    crackSection: () => STORY_ADVANCED_SETTINGS_TITLE,
    shows: (chat: ScreenChat) => chat.kind === 'episode',
    title: SWITCH,
    icon: SwitchIcon,
    value: (chat) => settings.get().chats.includes(chat.chatId),
    onPress: (chat) => {
      const { chats } = settings.get();
      const others = chats.filter((id) => id !== chat.chatId);
      settings.set({ chats: others.length < chats.length ? others : [...others, chat.chatId] });
    },
  });
  return {
    open: () => screen.open(),
    remove: () => {
      unswitch();
      unlist();
      unregister();
    },
  };
}
