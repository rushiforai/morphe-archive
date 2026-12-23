// API 설정 > API 및 모델: which provider the injector calls, on which of the ai plugin's
// connections, and which model each feature uses. The connections themselves are entered in the ai
// plugin's own settings screen.
import { SETTINGS_PLACE } from '../../../../ai/src/api.ts';
import type { Ai } from '../../../../ai/src/api.ts';
import type { Config, ThinkingFeature } from '../../defaults.ts';
import {
  apiMissingReason,
  apiTypeOf,
  buildGenerationOpts,
  configuredModel,
  connectionChoice,
  CUSTOM_MODEL_SETTING,
  embeddingChoice,
  generationFallbackModel,
  providerOf,
} from '../../providers/generate.ts';
import type { ModelSetting } from '../../providers/generate.ts';
import {
  apiTypeLabel,
  CUSTOM_MODEL,
  keepOfferedModels,
  normalizeApiModelDefaults,
  reasoningChoice,
} from '../../providers/models.ts';
import { errorMessage } from '../../../../lib/util.ts';
import { custom, Fields, note, select, toggle } from '../fields.tsx';
import type { Field, FieldSection } from '../fields.tsx';
import { crack } from '../../../../lib/crack.ts';
import { Note, Section } from '../../../../lib/kit.tsx';
import { Fragment, h, useState } from '../../../../lib/react.ts';
import type { Screen, Ui } from '../ui.ts';

/**
 * The choice among the Gemini connections for embeddings, which are Gemini's whichever API
 * generates. It shows the one a call would use, which is the first while the setting names none.
 * One that was chosen and then removed stays on show as removed, and nothing is embedded until the
 * user chooses again.
 */
function embeddingField(config: Config): Field {
  return custom('embedding', (ui) => (
    <ui.app.ai.AiConnectionRow
      operation="embed"
      providers={['gemini']}
      choice={embeddingChoice(config)}
      label="의미 검색용 연결"
      desc="의미 검색 준비에는 API 종류와 상관없이 Gemini API 키 연결을 사용함."
      onChange={(_choice, connection) => {
        if (connection) {
          ui.change((target) => void (target.embeddingCredential = connection.id));
        }
      }}
    />
  ));
}

/**
 * One feature's model among those the chosen connection offers, or a typed name, which the settings
 * keep apart from a listed one. A feature other than the extraction may have none, and then uses
 * the extraction's. DeepSeek takes only its own models.
 */
function modelField(config: Config, label: string, modelKey: ModelSetting, main: boolean): Field {
  const apiType = config.autoExtApiType || 'key';
  const customKey = CUSTOM_MODEL_SETTING[modelKey];
  const inherits = !main && apiType !== 'deepseek';
  return custom(modelKey, (ui) => (
    <ui.app.ai.AiModelRow
      operation="generate"
      connection={connectionChoice(providerOf(apiType) ?? 'gemini', config.autoExtCredential)}
      model={configuredModel(config, modelKey) || (inherits ? '' : generationFallbackModel(config))}
      label={label}
      defaultLabel={inherits ? '로어 추출/변환 모델과 같음' : undefined}
      typed={apiType !== 'deepseek'}
      placeholder={
        !main
          ? '비워두면 로어 추출/변환 모델 사용'
          : apiType === 'openai'
            ? 'openrouter/model-name 또는 로컬 모델명'
            : undefined
      }
      onChange={(model, listed) =>
        ui.change((target) => {
          if (listed) {
            target[modelKey] = model;
          } else {
            target[modelKey] = CUSTOM_MODEL;
            target[customKey] = model;
          }
        })
      }
    />
  ));
}

/** How hard a feature's model thinks, for the row under the model's. */
function reasoningFields(config: Config, name: string, feature: ThinkingFeature): Array<Field> {
  const label = `${name} 추론 강도`;
  const choice = reasoningChoice(config, feature);
  const fields: Array<Field> = [
    {
      kind: 'slider',
      label,
      options: choice.options,
      get: (target) => reasoningChoice(target, feature).value,
      set: (target, value) => choice.set(target, value),
    },
  ];
  if (choice.budget) {
    const budgetKey = `${feature}Budget` as const;
    fields.push({
      kind: 'number',
      label: `${label} 예산(토큰)`,
      ...choice.budget,
      get: (target) => target[budgetKey] || target.autoExtBudget || 2048,
      set: (target, value) => void (target[budgetKey] = value),
    });
  }
  return fields;
}

function apiSections(
  config: Config,
  ai: Pick<Ai, 'resolve' | 'models'>,
): { connection: FieldSection; rest: Array<FieldSection> } {
  const apiType = config.autoExtApiType || 'key';
  const provider = providerOf(apiType);
  const openAI = apiType === 'openai';
  /** OpenAI, Codex, and OpenRouter take a reasoning effort, Claude its effort, and Antigravity its thinking tier in the same setting. */
  const antigravity = apiType === 'antigravity';
  const openAIReasoning =
    openAI ||
    apiType === 'openai-api' ||
    apiType === 'openrouter' ||
    apiType === 'codex' ||
    apiType === 'anthropic' ||
    antigravity;
  const deepSeek = apiType === 'deepseek';
  /** The connection the calls go to, filled in or not. None when the stored choice was removed or is another provider's. */
  const chosen =
    provider &&
    ai.resolve('generate', connectionChoice(provider, config.autoExtCredential)).connection;
  const fields: Array<Field> = [
    note(
      `현재 방식: ${apiTypeLabel(apiType)} · 추출, 장면 판단, 후보 재정렬, 응답 교정 호출이 이 API를 사용함. API 키 등 연결 정보는 ${SETTINGS_PLACE}에서 등록함.`,
    ),
  ];
  // A restored backup's Vertex mode has no connection to show: the row then waits for a choice.
  if (!provider) {
    fields.push(note(`사용할 연결: ${apiMissingReason(config, ai.resolve)}`));
  }
  // The API type follows the chosen connection's provider. A connection the type has none of, or a
  // chosen one that was removed, is the row's to say.
  fields.push(
    custom('connection', (ui) => (
      <ui.app.ai.AiConnectionRow
        operation="generate"
        choice={
          provider ? connectionChoice(provider, config.autoExtCredential) : { kind: 'unselected' }
        }
        label="사용할 연결"
        onChange={(_choice, credential) => {
          if (!credential) {
            return;
          }
          ui.change((target) => {
            target.autoExtCredential = credential.id;
            const type = apiTypeOf(credential.provider);
            if ((target.autoExtApiType || 'key') !== type) {
              target.autoExtApiType = type;
              normalizeApiModelDefaults(target);
            }
            // Another account of the same provider may offer fewer models.
            keepOfferedModels(target, credential);
          });
        }}
      />
    )),
  );
  if (deepSeek) {
    fields.push(
      toggle(
        'DeepSeek 추론 사용',
        '끄면 빠르고 저렴하게 호출함. 켜면 V4 추론 모드 사용함.',
        'autoExtDeepSeekThinking',
      ),
      select('DeepSeek 추론 강도', 'autoExtDeepSeekReasoning', 'high', [
        ['High', 'high'],
        ['Max', 'max'],
      ]),
    );
  }
  fields.push(embeddingField(config));
  return {
    connection: { title: 'API 연결', fields },
    rest: [
      {
        title: '모델 선택',
        fields: [
          note(
            openAI &&
              !ai.models('generate', chosen ? { connection: chosen.id } : { provider: 'openai' })
                .length
              ? 'OpenAI 호환은 기능별 모델명을 직접 입력함. 같은 API 키로 OpenRouter, Ollama 등 여러 모델을 나눠 쓸 수 있음.'
              : 'API를 쓰는 기능별 모델을 여기서 한 번에 관리합니다.',
          ),
          note(
            antigravity
              ? 'Antigravity 모델의 생각 단계. 기본값은 모델마다 다름 (Neon·Hydrogen High, Carbon Medium, Claude Low). XHigh는 Gemini 4 Neon과 Hydrogen만 지원하고, 다른 모델은 High로 호출함.'
              : apiType === 'anthropic'
                ? 'Claude의 effort. 생각과 응답에 쓰는 토큰 양을 정함. 기본값은 모델마다 다름 (Opus 5.5·Haiku 5.5 Medium, 나머지 High).'
                : apiType === 'openai-api'
                  ? 'OpenAI의 reasoning.effort 설정. 기본값은 추론 파라미터를 보내지 않음. None은 GPT-6 Luna 등 일부 모델만 지원함. 선택한 모델이 거부하면 자동으로 빼고 재시도함.'
                  : apiType === 'openrouter'
                    ? 'OpenRouter의 reasoning.effort 설정. 기본값은 추론 파라미터를 보내지 않음. 선택한 모델이 지원하지 않아 거부하면 자동으로 빼고 재시도함.'
                    : openAIReasoning
                      ? '기본값은 추론 파라미터를 보내지 않음. 설정을 켠 경우 호환 서버가 거부하면 자동으로 빼고 재시도함.'
                      : deepSeek
                        ? '기본값은 위 DeepSeek 추론 설정을 따름. 기능별로 끄거나 High/Max를 따로 지정할 수 있음.'
                        : 'Gemini 모델별 지원값에 맞춰 적용함. 맞지 않는 모델에는 생각 설정을 보내지 않음.',
          ),
          modelField(config, '로어 추출/변환 모델', 'autoExtModel', true),
          ...reasoningFields(config, '로어 추출/변환', 'autoExt'),
          ...reasoningFields(config, '장면 기억', 'temporalExtract'),
          modelField(config, '후보 재정렬 모델', 'rerankModel', false),
          ...reasoningFields(config, '후보 재정렬', 'rerank'),
          modelField(config, '과거 장면 판단 모델', 'temporalRecallJudgeModel', false),
          ...reasoningFields(config, '장면 판단', 'temporalRecallJudge'),
          modelField(config, '응답 교정 모델', 'refinerModel', false),
          ...reasoningFields(config, '응답 교정', 'refiner'),
        ],
      },
    ],
  };
}

/** Asks the configured model for a tiny JSON answer and shows what came back. */
function ApiTest(props: { ui: Ui }) {
  const { ui } = props;
  const { app } = ui;
  const { Button } = crack();
  const [result, setResult] = useState<{ text: string; ok: boolean } | null>(null);
  const [busy, setBusy] = useState(false);

  async function run() {
    const config = app.store.settings.config;
    const missing = apiMissingReason(config, app.ai.resolve);
    if (missing) {
      ui.alert(missing);
      return;
    }
    setBusy(true);
    setResult({ text: '테스트 중...', ok: true });
    try {
      const opts = buildGenerationOpts(
        config,
        { maxRetries: 0, responseMimeType: 'application/json' },
        { feature: 'autoExtract', chatKey: 'global' },
      );
      const answer = await app.generate('Return exactly one JSON object: {"ok":true}', opts);
      setResult(
        answer.text
          ? { text: `성공: ${answer.text.trim().slice(0, 50)}`, ok: true }
          : { text: `실패: ${answer.error}`, ok: false },
      );
    } catch (error) {
      setResult({ text: `오류: ${errorMessage(error)}`, ok: false });
    }
    setBusy(false);
  }

  return (
    <Section>
      <Button
        variant="primary"
        size="default"
        fullWidth
        label="생성 API 테스트"
        disabled={busy}
        onPress={() => void run()}
      />
      {result ? <Note text={result.text} tone={result.ok ? 'ok' : 'error'} /> : null}
    </Section>
  );
}

function Api(props: { ui: Ui }) {
  const { ui } = props;
  const sections = apiSections(ui.app.store.settings.config, ui.app.ai);
  const apiType = ui.app.store.settings.config.autoExtApiType || 'key';
  return (
    <Fragment>
      {/* Keyed by provider, so the inputs of one provider never show another's values. */}
      <Fields key={apiType} ui={ui} sections={[sections.connection]} />
      <ApiTest ui={ui} />
      <Fields key={`${apiType}:models`} ui={ui} sections={sections.rest} />
    </Fragment>
  );
}

export const apiScreen: Screen = { title: 'API 및 모델', body: Api };
