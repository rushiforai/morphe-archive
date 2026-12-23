// 홈/주입 설정: what the injector is doing now, the quick presets, and how lore is found and injected.
import type { App } from '../../app.ts';
import type { Config } from '../../defaults.ts';
import { applyPreset, PRESETS, resetSettings } from '../../lore/presets.ts';
import { apiMissingReason } from '../../providers/generate.ts';
import { embeddingModels } from '../../providers/models.ts';
import { chatKeyOf } from '../../types.ts';
import type { ChatRef } from '../../types.ts';
import { OOC_FORMATS } from '../../upstream/prompts.ts';
import { Fields, number, select, toggle } from '../fields.tsx';
import type { FieldSection } from '../fields.tsx';
import { crack } from '../../../../lib/crack.ts';
import { Note, Section, Stat } from '../../../../lib/kit.tsx';
import { Fragment, h } from '../../../../lib/react.ts';
import { errorMessage } from '../../../../lib/util.ts';
import type { Screen, Ui } from '../ui.ts';

export interface StatusChip {
  label: string;
  value: string;
  ok: boolean;
}

/** The overview at the top, of what the chat uses. */
function homeStatus(app: App, chat: ChatRef): Array<StatusChip> {
  const { settings, db } = app.store;
  const config = settings.config;
  const chips: Array<StatusChip> = [];
  const apiReady = !apiMissingReason(config, app.ai.resolve, 'generate');
  chips.push({ label: 'API', value: apiReady ? '설정됨' : '미설정', ok: apiReady });

  const interval = Math.max(1, config.autoExtTurns || 8);
  const chatKey = chatKeyOf(chat.chatId);
  const active = app.state.activePacks(chatKey);
  const usable = db.entries.filter((entry) => active.includes(entry.packName)).length;
  chips.push(
    {
      label: '활성 로어팩',
      value: active.length ? active.join(', ') : '없음',
      ok: active.length > 0,
    },
    { label: '사용 가능한 로어', value: `${usable}개`, ok: usable > 0 },
  );
  const remainder = ((app.state.turn(chatKey) % interval) + interval) % interval;
  const remaining = remainder === 0 ? interval : interval - remainder;
  chips.push(
    {
      label: '자동 로어 추출',
      value: config.autoExtEnabled ? `${interval}턴마다 · ${remaining}턴 남음` : '꺼짐',
      ok: config.autoExtEnabled,
    },
    {
      label: '로어 자동 삽입',
      value: config.enabled ? '켜짐' : '꺼짐',
      ok: config.enabled,
    },
    {
      label: '의미 검색',
      value: config.embeddingEnabled ? (config.autoEmbedOnExtract ? '켜짐' : '수동 준비') : '꺼짐',
      ok: config.embeddingEnabled,
    },
  );
  return chips;
}

function homeSections(config: Config): Array<FieldSection> {
  const customFormat = (config.oocFormat || 'custom') === 'custom';
  return [
    {
      fields: [
        toggle('로어 자동 삽입', '현재 메시지에 관련 로어를 자동으로 넣음.', 'enabled'),
        toggle(
          '로어 자동 추출',
          '일정 턴마다 대화 내용을 로어로 정리함. 수동 추출은 이 설정과 관계없이 실행할 수 있음.',
          'autoExtEnabled',
        ),
        toggle(
          '로어팩 있는 채팅만',
          '이 채팅에 켜진 로어팩이 있을 때만 자동 삽입과 자동 추출을 실행함. 새 채팅은 수동 추출로 로어팩을 만들면 시작됨.',
          'autoOnlyWithPacks',
        ),
      ],
    },
    {
      title: '검색 & 감지',
      fields: [
        toggle(
          '의미로 찾기',
          '단어가 달라도 관련 로어 찾음. API/검색 준비 필요.',
          'embeddingEnabled',
        ),
        select('의미 검색 모델', 'embeddingModel', 'gemini-embedding-001', embeddingModels(), {
          notice: '의미 검색 모델을 변경했습니다. 기존 로어팩의 검색 준비를 다시 실행해 주세요.',
        }),
        toggle('추출 후 검색 준비', '새 로어를 의미 검색용으로 자동 준비함.', 'autoEmbedOnExtract'),
        {
          kind: 'toggle',
          label: '오래된 정보도 가끔 넣기',
          desc: '직접 관련이 약해도 중요한 과거 정보를 주기적으로 넣음.',
          get: (target) => target.periodicRecallEnabled,
          set(target, value) {
            target.periodicRecallEnabled = value;
            target.decayEnabled = value;
          },
        },
        toggle(
          'AI로 후보 다시 고르기',
          '검색 후보를 AI가 현재 장면 기준으로 다시 정렬함.',
          'rerankEnabled',
        ),
      ],
    },
    {
      title: '주입 제어',
      fields: [
        {
          kind: 'select',
          label: '주입 위치',
          desc: '사용자 메시지 기준으로 로어를 넣을 위치.',
          options: [
            ['메시지 앞', 'before'],
            ['메시지 뒤', 'after'],
          ],
          get: (target) => target.position,
          set: (target, value) => void (target.position = value === 'after' ? 'after' : 'before'),
        },
        toggle('삽입 쿨타임 사용', '같은 로어가 너무 자주 들어가지 않게 막음.', 'cooldownEnabled'),
        toggle(
          '삽입 흔적 자동 정리',
          '지난 로어 참조문을 나중에 걷어내 대화 기록을 깔끔하게 유지함.',
          'injectionCleanupEnabled',
        ),
        number('삽입 쿨타임(턴)', 'cooldownTurns', { min: 1 }),
        number('한 번에 넣을 로어', 'maxEntries', { min: 1 }),
        number('흔적 정리(턴)', 'injectionCleanupTurns', { min: 1 }),
      ],
    },
    {
      title: '재주입 판단',
      fields: [
        toggle(
          '최근 문맥에 맞춰 자동 조절',
          '플랫폼이 이미 기억할 대화량을 추정해 같은 로어의 재주입 시점을 조절함.',
          'adaptiveAiMemory',
        ),
        number('최근 문맥 추정(토큰)', 'nativeContextTokenBudget', { min: 1000, max: 100_000 }),
      ],
    },
    {
      title: '추가 정보 주입',
      fields: [
        toggle('호칭 정보', '캐릭터 간 호칭 정보 함께 전달함.', 'honorificMatrixEnabled'),
        toggle('첫 만남/재회 관리', '첫 만남/재회 여부 자동 전달함.', 'firstEncounterWarning'),
      ],
    },
    {
      title: '출력 포맷',
      fields: [
        {
          kind: 'select',
          label: '포맷',
          options: Object.entries(OOC_FORMATS).map(([key, format]) => [
            `${format.name} — ${format.desc}`,
            key,
          ]),
          get: (target) => target.oocFormat || 'custom',
          set(target, value) {
            const format = Object.entries(OOC_FORMATS).find(([key]) => key === value)?.[1];
            if (format && value !== 'custom') {
              target.prefix = format.prefix;
              target.suffix = format.suffix;
            }
            target.oocFormat = value;
          },
        },
        {
          kind: 'text',
          label: '앞 문구',
          multiline: true,
          disabled: !customFormat,
          get: (target) => target.prefix,
          set: (target, value) => void (target.prefix = value),
        },
        {
          kind: 'text',
          label: '뒤 문구',
          disabled: !customFormat,
          get: (target) => target.suffix,
          set: (target, value) => void (target.suffix = value),
        },
      ],
    },
  ];
}

function Home(props: { ui: Ui }) {
  const { ui } = props;
  const { app } = ui;
  const { Button, Pressable, Typo, View } = crack();
  return (
    <Fragment>
      <Section title="현재 상태">
        <View row justify="between" gap={8} style={{ flexWrap: 'wrap' }}>
          {homeStatus(app, ui.chat).map((chip) => (
            <Stat key={chip.label} label={chip.label} value={chip.value} ok={chip.ok} />
          ))}
        </View>
      </Section>
      <Section title="빠른 설정">
        {Object.values(PRESETS).map((preset) => (
          <Pressable
            key={preset.name}
            border
            rounded={8}
            ph={12}
            pv={10}
            gap={4}
            pressedEffect
            accessibilityRole="button"
            accessibilityLabel={preset.name}
            onPress={async () => {
              if (!(await ui.confirm(`[${preset.name}] 설정을 적용할까요?`))) {
                return;
              }
              applyPreset(app.store, preset);
              ui.refresh();
              ui.alert('설정이 적용되었습니다.');
            }}
          >
            <Typo size="sm" weight="semibold">
              {preset.name}
            </Typo>
            <Note text={preset.desc} />
          </Pressable>
        ))}
      </Section>
      <Fields ui={ui} sections={homeSections(app.store.settings.config)} />
      <Section title="삽입 흔적">
        <Note text="이 채팅의 사용자 메시지에 들어간 로어 참조문을 지금 모두 걷어냄. 최근 메시지도 포함." />
        <Button
          variant="outline"
          size="default"
          fullWidth
          label="삽입 흔적 전체 정리"
          onPress={async () => {
            if (!(await ui.confirm('이 채팅의 모든 메시지에서 주입된 로어를 지울까요?', '정리'))) {
              return;
            }
            try {
              const { cleaned, failed } = await app.cleanup.clearAll(ui.chat);
              ui.alert(
                cleaned || failed
                  ? `${cleaned}개 메시지를 정리했습니다.${failed ? ` ${failed}개는 실패했습니다.` : ''}`
                  : '정리할 삽입 흔적이 없습니다.',
              );
            } catch (error) {
              ui.alert(`정리 실패: ${errorMessage(error)}`);
            }
          }}
        />
      </Section>
      <Section>
        <Button
          variant="outline"
          size="default"
          fullWidth
          label="모든 설정 초기화 (DB 유지)"
          onPress={async () => {
            if (
              !(await ui.confirm(
                '일반 설정을 초기화할까요? API 연결, 로어, 로어팩 활성 상태는 유지됩니다.',
              ))
            ) {
              return;
            }
            resetSettings(app.store);
            ui.refresh();
          }}
        />
      </Section>
    </Fragment>
  );
}

export const homeScreen: Screen = { title: '홈/주입 설정', body: Home };
