// The plugin's screens. The one Crack's settings open holds what every chat shares. The one a story
// chat's settings open holds what that chat has of its own, what its summary is doing and the draft
// to look over (summary-sections.tsx), and opens the popup of the chat's memories (picker.tsx).
import { master as brain } from '@master/icons/data/native/24/sharp/brain';
import { SETTINGS_PLACE } from '../../ai/src/api.ts';
import type { Ai } from '../../ai/src/api.ts';
import { REPLY_LIMIT } from '../../chat/src/api.ts';
import type { Chat, Room } from '../../chat/src/api.ts';
import { MEMORY_SECTION_TITLE, registerChatSettingRow } from '../../lib/chat-screen.ts';
import { crack, masterIcon } from '../../lib/crack.ts';
import {
  ButtonRow,
  LinkRow,
  Note,
  NumberRow,
  Section,
  SelectRow,
  TextRow,
} from '../../lib/kit.tsx';
import type { Option } from '../../lib/kit.tsx';
import { h, useEffect, useStored, useSyncExternalStore } from '../../lib/react.ts';
import { defineScreen, ScreenPage } from '../../lib/screen.tsx';
import type { Navigation } from '../../lib/screen.tsx';
import { registerSettingRow } from '../../lib/setting-list.ts';
import { formatCount } from '../../lib/util.ts';
import { DEFAULT_RULE, writeMemories } from './notes.ts';
import { installPickButton, PICK_TITLE, usePicker } from './picker.tsx';
import type { PickerDeps } from './picker.tsx';
import { INSTRUCTIONS } from './prompts.ts';
import {
  hasOwn,
  LIMITS,
  ownOf,
  PLUGIN,
  problemOf,
  readSettings,
  roomOf,
  withRoom,
  writerChoice,
} from './settings.ts';
import type { Mode, Own, Settings } from './settings.ts';
import { SummarySections } from './summary-sections.tsx';
import type { Summarizer } from './summarizer.ts';

const ROW_TITLE = `${PLUGIN.name} 설정`;
const RowIcon = masterIcon(brain);

const MODES: Array<Option<Mode>> = [
  ['감지만', 'watch'],
  ['자동 초안', 'draft'],
  ['자동 교체', 'apply'],
];

export interface UiDeps extends PickerDeps {
  ai: Ai;
  chat: Chat;
  summarizer: Summarizer;
}

/** A long text the player can replace, empty for the default. */
function InstructionsRow(props: {
  label: string;
  value: string;
  standard: string;
  onChange: (value: string) => void;
}) {
  const { Button } = crack();
  return [
    <TextRow
      key="text"
      label={props.label}
      multiline
      value={props.value}
      placeholder="비워 두면 기본 지침을 씁니다."
      onChange={props.onChange}
    />,
    <ButtonRow key="buttons">
      <Button
        label={props.value ? '기본 지침으로 되돌리기' : '기본 지침 불러와 고치기'}
        variant="outline"
        size="default"
        onPress={() => props.onChange(props.value ? '' : props.standard)}
      />
    </ButtonRow>,
  ];
}

/** The settings a chat can have of its own, for every chat or for one. */
function OwnSections(props: {
  settings: Settings;
  own: Own;
  onChange: (change: Partial<Own>) => void;
}) {
  const { Switch } = crack();
  const { own, onChange } = props;
  const problem = own.armed ? problemOf(own, props.settings) : null;
  return [
    <Section key="recall" title="자동 주입">
      <Switch
        label="장기 기억 자동 주입"
        description="보내는 메시지와 최근 대화에 나온 말로 관련 있는 장기 기억을 찾아 크랙 서버의 직전 답변 뒤에 붙이고, 답변이 시작되면 지웁니다."
        value={own.armed}
        onValueChange={(armed) => onChange({ armed })}
      />
      <NumberRow
        label="한 번에 넣을 기억 수"
        value={own.limit}
        {...LIMITS.limit}
        onChange={(limit) => onChange({ limit })}
      />
      <NumberRow
        label="함께 살필 최근 메시지 수"
        value={own.recent}
        {...LIMITS.recent}
        onChange={(recent) => onChange({ recent })}
      />
      <NumberRow
        label="추가 분량 상한 (자)"
        value={own.budget}
        {...LIMITS.budget}
        onChange={(budget) => onChange({ budget })}
      />
      <Note
        text={`직전 답변의 원문과 위키 인덱스가 넣은 내용을 합쳐 ${formatCount(REPLY_LIMIT)}자까지 들어갑니다. 자리가 모자라면 들어가는 기억만 붙입니다.`}
      />
      <InstructionsRow
        label="자동 주입 지침"
        value={own.rule}
        standard={DEFAULT_RULE}
        onChange={(rule) => onChange({ rule })}
      />
      {problem ? <Note text={problem} tone="error" /> : null}
    </Section>,
    <Section key="summary" title="API 요약">
      <SelectRow
        label="크랙이 요약했을 때"
        desc="자동 초안은 단기 기억·관계도·목표를 다시 써 검토를 기다리고, 자동 교체는 검사를 통과하면 바로 바꿉니다. 둘 다 크랙이 요약할 때마다 요약 모델을 한두 번 부릅니다."
        value={own.mode}
        options={MODES}
        onChange={(mode) => onChange({ mode })}
      />
      <InstructionsRow
        label="API 요약 지침"
        value={own.instructions}
        standard={INSTRUCTIONS}
        onChange={(instructions) => onChange({ instructions })}
      />
    </Section>,
  ];
}

const useSettings = ({ settings }: UiDeps) =>
  useSyncExternalStore(settings.subscribe, settings.get);

function SharedScreen(props: { deps: UiDeps; navigation: Navigation }) {
  const { Switch } = crack();
  const { ai } = props.deps;
  const settings = useSettings(props.deps);
  const edit = (change: Partial<Settings>) =>
    props.deps.settings.change((current) => readSettings({ ...current, ...change }));
  return (
    <ScreenPage title={PLUGIN.name} navigation={props.navigation}>
      <Section>
        <Note text="모든 스토리 채팅의 기본값입니다. 채팅방 설정에서 바꾼 값은 그 채팅방에서 우선합니다." />
      </Section>
      <OwnSections settings={settings} own={settings} onChange={edit} />
      <Section title="요약 모델">
        <ai.AiModelPicker
          operation="generate"
          selection={{
            connection: writerChoice(settings),
            model: settings.model,
            reasoning: settings.reasoning,
            reasoningBudget: settings.reasoningBudget,
          }}
          labels={{ connection: '요약할 연결', model: '모델', defaultModel: '기본 모델' }}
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
      <Section title="기억을 적는 형식">
        <TextRow label="앞 문구" value={settings.prefix} onChange={(prefix) => edit({ prefix })} />
        <TextRow label="뒤 문구" value={settings.suffix} onChange={(suffix) => edit({ suffix })} />
        <Switch
          label="제목 포함"
          value={settings.includeTitle}
          onValueChange={(includeTitle) => edit({ includeTitle })}
        />
        <Switch
          label="줄바꿈 제거"
          value={settings.flatten}
          onValueChange={(flatten) => edit({ flatten })}
        />
        <Note
          text={writeMemories(
            [{ id: '', title: '등대의 약속', summary: '하린과 등대를 고침.\n불을 켜기로 함.' }],
            settings,
          )}
        />
      </Section>
    </ScreenPage>
  );
}

function RoomScreen(props: { deps: UiDeps; chatId: string; navigation: Navigation }) {
  const { Button } = crack();
  const { deps, chatId } = props;
  const settings = useSettings(deps);
  const own = ownOf(settings, chatId);
  const { storyTime } = roomOf(settings, chatId);
  const shelf = useStored(deps.carrier, () => deps.carrier.shelf(chatId));
  const picker = usePicker(deps, chatId);
  const change = (next: Parameters<typeof withRoom>[2]) =>
    deps.settings.change((current) => withRoom(current, chatId, next));
  // Turning recalling on reads what it needs before the next message.
  useEffect(() => deps.carrier.follow(chatId), [chatId, own.armed, own.recent]);
  const room: Room = { chatId, kind: 'episode' };
  return (
    <ScreenPage title={ROW_TITLE} navigation={props.navigation}>
      <Section>
        <LinkRow
          label={PICK_TITLE}
          desc={
            shelf.picked.size
              ? `${shelf.picked.size}개 선택`
              : '다음 메시지에 붙일 기억을 고릅니다.'
          }
          onPress={picker.open}
        />
        {picker.popup}
        {deps.chat.enabled(PLUGIN.id, room) ? null : (
          <Note
            text="이 채팅의 '붙일 내용과 순서'에서 RE-Member가 꺼져 있어 아무 기억도 붙지 않습니다."
            tone="error"
          />
        )}
      </Section>
      <SummarySections summarizer={deps.summarizer} room={room} />
      <OwnSections settings={settings} own={own} onChange={change} />
      <Section title="이 채팅방">
        <TextRow
          label="작품 속 시점"
          desc="대화에 날짜가 없을 때 요약 모델이 참고합니다."
          placeholder="예: 0925.05.03 아침"
          value={storyTime}
          onChange={(next) => change({ storyTime: next })}
        />
        {hasOwn(settings, chatId) ? (
          <ButtonRow>
            <Button
              label="전체 기본값 따르기"
              variant="outline"
              size="default"
              onPress={() =>
                deps.settings.change((current) => {
                  const rooms = { ...current.rooms };
                  delete rooms[chatId];
                  return storyTime
                    ? withRoom({ ...current, rooms }, chatId, { storyTime })
                    : { ...current, rooms };
                })
              }
            />
          </ButtonRow>
        ) : (
          <Note text="전체 기본값을 따르고 있습니다." />
        )}
      </Section>
    </ScreenPage>
  );
}

/**
 * Makes the plugin's screens, and the rows and the button that open them. `install` adds them to Crack and returns
 * the undo.
 */
export function createScreens(deps: () => UiDeps) {
  const shared = defineScreen('re-member/settings', (props) => (
    <SharedScreen deps={deps()} navigation={props.navigation} />
  ));
  const room = defineScreen<{ chatId: string }>('re-member/chat', (props) => (
    <RoomScreen deps={deps()} chatId={props.route.params.chatId} navigation={props.navigation} />
  ));
  return {
    openShared: () => shared.open(),
    openRoom: (chatId: string) => room.open({ chatId }),
    install(): () => void {
      const undo = [
        shared.register(),
        room.register(),
        installPickButton(deps),
        registerSettingRow(PLUGIN.name, () => shared.open(), { group: 'memory' }),
        registerChatSettingRow({
          section: MEMORY_SECTION_TITLE,
          title: ROW_TITLE,
          icon: RowIcon,
          shows: (chat) => chat.kind === 'episode',
          onPress: (chat) => room.open({ chatId: chat.chatId }),
        }),
      ];
      return () => undo.reverse().forEach((each) => each());
    },
  };
}
