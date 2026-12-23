// AI 응답 교정: whether the story's replies are checked against the lore, what they are checked
// for, and the button that checks the last reply now.
import { aiHelpers } from '../../../../ai/src/api.ts';
import type { Ai } from '../../../../ai/src/api.ts';
import {
  allRefinerTopics,
  buildDynamicPrompt,
  refinerTemplates,
  refinerTopics,
  templateOf,
} from '../../core/refine.ts';
import type { Config } from '../../defaults.ts';
import { refinerPromptOf } from '../../lore/refine.ts';
import type { RefinerStatus } from '../../lore/refine.ts';
import { decisionChoice } from '../../providers/decide.ts';
import type { DecisionChoice } from '../../providers/decide.ts';
import { connectionChoice, providerOf } from '../../providers/generate.ts';
import { errorMessage } from '../../../../lib/util.ts';
import { custom, Fields, note, number, toggle } from '../fields.tsx';
import type { Field, FieldSection } from '../fields.tsx';
import { crack } from '../../../../lib/crack.ts';
import { Note, Section } from '../../../../lib/kit.tsx';
import { Fragment, h, useEffect, useState } from '../../../../lib/react.ts';
import type { Screen, Ui } from '../ui.ts';

/** The template choices that are not one of the userscript's templates. */
const CUSTOM = 'custom';
const DYNAMIC = 'dynamic';
const CUSTOM_DESC = '직접 작성한 프롬프트 사용 중. 아래 프롬프트를 고쳐 씀.';
const DYNAMIC_DESC = '체크한 검수 주제만 AI 프롬프트에 들어감.';
const GROUP_TITLES: Partial<Record<string, string>> = {
  logic: '— 모순 검수 —',
  repair: '— 끊김 복구 —',
};

/** The template choice the settings show: the topics, one of the templates, or a prompt of the user's own. */
function templateChoice(config: Config, custom: boolean): string {
  if (config.refinerUseDynamic) {
    return DYNAMIC;
  }
  return custom ? CUSTOM : templateOf(config.refinerCustomPrompt);
}

/** One switch per topic of the dynamic prompt, under its group's heading. */
function topicFields(): Array<Field> {
  const fields: Array<Field> = [note('검수 주제 선택 — 호칭은 최신 안정 상태 기준으로만 검사')];
  let group = '';
  for (const [key, topic] of Object.entries(refinerTopics())) {
    if (!topic) {
      continue;
    }
    if (topic.group !== group) {
      group = topic.group;
      fields.push(note(GROUP_TITLES[group] || group));
    }
    fields.push({
      kind: 'toggle',
      label: topic.label,
      desc: topic.desc,
      get: (config) => !!config.refinerTopics[key],
      set(config, value) {
        config.refinerTopics = { ...config.refinerTopics, [key]: value };
        config.refinerCustomPrompt = buildDynamicPrompt(config.refinerTopics);
      },
    });
  }
  return fields;
}

const DECISION_APIS = {
  gemini: 'Gemini Decisions API',
  'openai-api': 'OpenAI Decisions API',
  openai: 'OpenAI 호환 Decisions API',
  openrouter: 'OpenRouter Decisions API',
} as const;

/** The choice of the connection whose decision model judges: the API connection, which the empty setting inherits, or one with a Decisions API. */
function decisionConnectionField(config: Config, choice: DecisionChoice): Field {
  const writer = providerOf(config.autoExtApiType);
  return custom('decision-connection', (ui) => (
    <ui.app.ai.AiConnectionRow
      operation="decide"
      choice={
        config.refinerDecisionCredential
          ? { kind: 'explicit', id: config.refinerDecisionCredential }
          : { kind: 'inherited' }
      }
      inherited={{
        label: 'API 연결과 같음',
        choice: writer
          ? connectionChoice(writer, config.autoExtCredential)
          : { kind: 'unselected' },
      }}
      label="판단 연결"
      desc="API 연결에 판단 모델 API(Gemini API 키, OpenAI API, OpenAI 호환, OpenRouter)가 없으면 여기서 따로 골라야 함."
      // The refiner's own rule says more than the connection: what the API connection lacks, and what to choose.
      problem={'reason' in choice ? `판단 모델 사용 불가: ${choice.reason}` : undefined}
      consequence="그동안은 모든 응답을 교정 모델로 검수함."
      onChange={(next) =>
        ui.change(
          (target) =>
            void (target.refinerDecisionCredential = next.kind === 'explicit' ? next.id : ''),
        )
      }
    />
  ));
}

/**
 * The decision model of the connection that judges, among those its Decisions API offers. Gemini's
 * and OpenRouter's are settings of their own, and OpenRouter also takes a typed ID, which an empty
 * setting asks for too.
 */
function decisionModelField(
  config: Config,
  choice: Extract<DecisionChoice, { model: string }>,
): Field {
  const typed = choice.provider === 'openrouter';
  const key = typed ? 'refinerDecisionModel' : 'refinerDecisionGeminiModel';
  const fallback = aiHelpers().defaultDecisionModel(choice.provider);
  return custom('decision-model', (ui) => (
    <ui.app.ai.AiModelRow
      operation="decide"
      connection={{ kind: 'explicit', id: choice.credential.id }}
      model={typed ? config.refinerDecisionModel : choice.model}
      label="판단 모델"
      desc={
        typed
          ? `OpenRouter의 판단(decisions) 모델 ID. 직접 입력을 비워두면 ${fallback}.`
          : undefined
      }
      typed={typed}
      placeholder={fallback}
      onChange={(model) => ui.change((target) => void (target[key] = model))}
    />
  ));
}

/** Whether a decision model judges each reply first, and on which connection and model. */
function decisionFields(config: Config, ai: Pick<Ai, 'resolve'>): Array<Field> {
  const fields = [
    toggle(
      '판단 모델 먼저 묻기',
      '판단 모델이 교정이 필요할 확률을 먼저 매기고, 기준 이상인 응답만 교정 모델로 검수함. Gemini API 키는 Gemini Decision, OpenAI API와 OpenAI 호환은 GPT-6 Luna, OpenRouter는 판단 모델(Jev 등)을 씀.',
      'refinerDecisionEnabled',
    ),
  ];
  if (!config.refinerDecisionEnabled) {
    return fields;
  }
  const choice = decisionChoice(config, ai.resolve);
  fields.push(decisionConnectionField(config, choice));
  if ('reason' in choice) {
    return fields.concat(
      number('교정 기준 확률(%)', 'refinerDecisionThreshold', { min: 0, max: 100 }),
    );
  }
  // OpenAI's Decisions API serves one model alone.
  const model =
    choice.provider === 'openai-api' || choice.provider === 'openai'
      ? note(`판단 모델: ${choice.model} (OpenAI Decisions API가 지원하는 유일한 모델)`)
      : decisionModelField(config, choice);
  return fields.concat(
    note(
      `판단 API: ${DECISION_APIS[choice.provider]}. 모델마다 확률이 달라서 바꾸면 기준도 다시 맞출 것.`,
    ),
    model,
    number('교정 기준 확률(%)', 'refinerDecisionThreshold', { min: 0, max: 100 }),
  );
}

/**
 * The refiner's settings. `custom` is whether the user chose to write the prompt themselves on
 * this visit, which the stored settings cannot tell from a template left as it is.
 */
function refinerSections(
  config: Config,
  ai: Pick<Ai, 'resolve'>,
  custom: boolean,
  setCustom: (custom: boolean) => void,
): Array<FieldSection> {
  const choice = templateChoice(config, custom);
  const template = refinerTemplates()[choice];
  return [
    {
      title: '응답 교정 설정',
      fields: [
        toggle('응답 교정 켜기', 'AI 응답 시 로어 기반 자동 검수.', 'refinerEnabled'),
        toggle('자동 반영 (팝업 없음)', '검수 결과를 팝업 없이 즉시 적용.', 'refinerAutoMode'),
        toggle(
          '상태 배지 표시',
          '주입·추출·교정 진행 상태를 채팅 입력창 위에 띄움. 끄면 추출 진행 상태도 함께 숨김.',
          'statusBadgeEnabled',
        ),
        {
          kind: 'select',
          label: '로어 검색 모드',
          options: [
            ['키워드 매칭만', 'matchedOnly'],
            ['의미 검색', 'semantic'],
          ],
          get: (target) => target.refinerLoreMode || 'matchedOnly',
          set: (target, value) => void (target.refinerLoreMode = value),
        },
      ],
    },
    { title: '교정 전 판단', fields: decisionFields(config, ai) },
    {
      title: '검수 템플릿',
      fields: [
        {
          kind: 'select',
          label: '검수 템플릿 선택',
          desc: choice === DYNAMIC ? DYNAMIC_DESC : template ? template.desc : CUSTOM_DESC,
          options: [
            ['직접 입력 (커스텀)', CUSTOM],
            ...Object.entries(refinerTemplates()).flatMap(([key, item]): Array<[string, string]> =>
              item ? [[item.name, key]] : [],
            ),
            ['주제별 선택 (체크박스)', DYNAMIC],
          ],
          get: () => choice,
          set(target, value) {
            const picked = refinerTemplates()[value];
            setCustom(value === CUSTOM);
            target.refinerUseDynamic = value === DYNAMIC;
            if (value === DYNAMIC) {
              if (!Object.keys(target.refinerTopics).length) {
                target.refinerTopics = allRefinerTopics();
              }
              target.refinerCustomPrompt = buildDynamicPrompt(target.refinerTopics);
            } else if (picked) {
              target.refinerCustomPrompt = picked.prompt;
              target.refinerContextTurns = picked.turnHint;
            }
          },
        },
        ...(choice === DYNAMIC ? topicFields() : []),
        number('참조 대화 턴 수', 'refinerContextTurns', { min: 0, max: 20 }),
        {
          kind: 'text',
          label: choice === CUSTOM ? '프롬프트' : '프롬프트 미리보기',
          multiline: true,
          disabled: choice !== CUSTOM,
          get: refinerPromptOf,
          set: (target, value) => void (target.refinerCustomPrompt = value),
        },
      ],
    },
  ];
}

const STATE_LABELS: Record<RefinerStatus['state'], string> = {
  idle: '대기',
  off: '꺼짐',
  queued: '교정 대기',
  running: '교정 중',
  skipped: '생략',
  error: '오류',
};

/** What the refiner is doing, as one line. */
function refinerStatusLine(status: RefinerStatus, now: number): string {
  if (!status.at) {
    return '상태: 대기';
  }
  const age = Math.max(0, Math.floor((now - status.at) / 1000));
  return `상태: ${STATE_LABELS[status.state]}${status.detail ? ` · ${status.detail}` : ''} · ${age}초 전`;
}

/** The refiner's state, read again every second while the screen shows. */
function LiveStatus(props: { ui: Ui }) {
  const [tick, setTick] = useState(0);
  useEffect(() => {
    const timer = setTimeout(() => setTick(tick + 1), 1000);
    return () => clearTimeout(timer);
  }, [tick]);
  return <Note text={refinerStatusLine(props.ui.app.refiner.status(), Date.now())} />;
}

/** Checks the chat's last reply now, whether or not it was checked before. */
function ManualRun(props: { ui: Ui }) {
  const { ui } = props;
  const { Button } = crack();
  const [status, setStatus] = useState<{ text: string; ok: boolean } | null>(null);
  const [busy, setBusy] = useState(false);

  async function run() {
    const started = Date.now();
    setBusy(true);
    setStatus(null);
    try {
      await ui.app.refiner.runManual(ui.chat);
      setStatus({ text: `완료 (${Math.floor((Date.now() - started) / 1000)}초)`, ok: true });
    } catch (error) {
      setStatus({ text: `실패: ${errorMessage(error).slice(0, 50)}`, ok: false });
    }
    setBusy(false);
  }

  return (
    <Section title="수동 검수">
      <Note text="마지막 AI 응답을 지금 즉시 재검수. 이미 처리된 응답도 다시 돌릴 수 있음." />
      <Button
        variant="primary"
        size="default"
        fullWidth
        label={busy ? '검수 실행 중' : '최근 AI 응답 재검수'}
        disabled={busy}
        onPress={() => void run()}
      />
      <LiveStatus ui={ui} />
      {status ? <Note text={status.text} tone={status.ok ? 'ok' : 'error'} /> : null}
    </Section>
  );
}

function Refiner(props: { ui: Ui }) {
  const { ui } = props;
  const { Button } = crack();
  const [custom, setCustom] = useState(false);
  return (
    <Fragment>
      <ManualRun ui={ui} />
      <Fields
        ui={ui}
        sections={refinerSections(ui.app.store.settings.config, ui.app.ai, custom, setCustom)}
      />
      <Section>
        <Button
          variant="outline"
          size="default"
          fullWidth
          label="처리 기록 큐 초기화"
          onPress={() => {
            ui.app.refiner.clearProcessed(ui.chat);
            ui.alert('기록 삭제됨');
          }}
        />
      </Section>
    </Fragment>
  );
}

export const refinerScreen: Screen = { title: 'AI 응답 교정', body: Refiner };
