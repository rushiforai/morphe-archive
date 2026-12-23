// The injector's features as the ai plugin lists them under the connections they use: whom the
// settings have each ask, with which model, and what it sends. Read from the settings each time the
// list is shown. The injector's own cost log (cost.ts) is apart from the ai plugin's usage.
import type { Ai, AiChoice, AiFeature } from '../../../ai/src/api.ts';
import type { Config } from '../defaults.ts';
import { decisionChoice, inheritedJudge } from './decide.ts';
import { configuredModel, connectionChoice, embeddingChoice, providerOf } from './generate.ts';
import type { ModelSetting } from './generate.ts';

const SETTINGS = { place: '채팅 설정 > 로어 인젝터 설정 > API 및 모델' };
const SAME_AS_API = 'API 연결과 같음';
const DRAFT = '보내려는 메시지와 최근 대화';

export function featuresOf(config: Config, resolve: Ai['resolve']): Array<AiFeature> {
  const provider = providerOf(config.autoExtApiType);
  const writer: AiChoice = provider
    ? connectionChoice(provider, config.autoExtCredential)
    : { kind: 'unselected' };
  const writes = (
    id: string,
    label: string,
    model: ModelSetting,
    enabled: boolean,
    sends: Array<string>,
  ): AiFeature => ({
    id,
    label,
    operation: 'generate',
    choice: writer,
    model: configuredModel(config, model) || configuredModel(config, 'autoExtModel'),
    sends,
    enabled,
    settings: SETTINGS,
  });
  const judge = decisionChoice(config, resolve);
  return [
    writes('extract', '로어 추출·변환·병합', 'autoExtModel', true, [
      '대화 기록',
      '기존 로어',
      '가져올 텍스트',
    ]),
    writes('rerank', '후보 재정렬', 'rerankModel', config.rerankEnabled, [DRAFT, '로어 후보']),
    writes('judge', '장면 판단', 'temporalRecallJudgeModel', config.temporalRecallJudgeEnabled, [
      DRAFT,
      '장면 기억',
    ]),
    writes('refine', 'AI 응답 교정', 'refinerModel', config.refinerEnabled, [
      'AI 응답과 최근 대화',
      '로어',
    ]),
    {
      id: 'refine-decision',
      label: '교정 판단',
      operation: 'decide',
      choice: config.refinerDecisionCredential
        ? { kind: 'explicit', id: config.refinerDecisionCredential }
        : (inheritedJudge(config) ?? { kind: 'unselected' }),
      ...(config.refinerDecisionCredential || !inheritedJudge(config)
        ? null
        : { inherited: SAME_AS_API }),
      model: 'reason' in judge ? '' : judge.model,
      sends: ['AI 응답과 최근 대화', '로어'],
      enabled: config.refinerEnabled && config.refinerDecisionEnabled,
      settings: { place: '채팅 설정 > 로어 인젝터 설정 > AI 응답 교정' },
    },
    {
      id: 'embed',
      label: '검색 준비 (임베딩)',
      operation: 'embed',
      choice: embeddingChoice(config),
      model: config.embeddingModel || 'gemini-embedding-001',
      sends: ['로어 항목', '보내려는 메시지'],
      enabled: config.embeddingEnabled,
      settings: SETTINGS,
    },
  ];
}
