// A credential as the rows of the settings screen (ui.tsx), described as data.
import type { Option } from '../../lib/kit.tsx';
import type { AntigravityTokens } from './antigravity.ts';
import type { CodexTokens } from './codex.ts';
import { credentialOf } from './credentials.ts';
import type { Credential, CredentialOf, Provider } from './credentials.ts';

/** The fields of a provider's credential that a row edits. A sign-in's are set by signing in, and a debug token is issued. */
type FieldKeyOf<P extends Provider> = P extends Provider
  ? Exclude<
      keyof CredentialOf<P>,
      'id' | 'provider' | 'firebaseDebugToken' | keyof CodexTokens | keyof AntigravityTokens
    >
  : never;
type FieldKey = FieldKeyOf<Provider>;

export type CredentialField<Key extends FieldKey = FieldKey> =
  | { kind: 'select'; key: Key; label: string; desc?: string; options: Array<Option> }
  | {
      kind: 'text';
      key: Key;
      label: string;
      desc?: string;
      placeholder?: string;
      secret?: boolean;
      multiline?: boolean;
    };

const NAME: CredentialField = {
  kind: 'text',
  key: 'name',
  label: '이름',
  desc: '이 연결을 고를 때 보이는 이름.',
};

/** What each provider takes. */
const PROVIDER_FIELDS: { [P in Provider]: Array<CredentialField<FieldKeyOf<P>>> } = {
  gemini: [
    { kind: 'text', key: 'key', label: 'Gemini API 키', placeholder: 'AIza...', secret: true },
  ],
  deepseek: [
    { kind: 'text', key: 'key', label: 'DeepSeek API 키', placeholder: 'sk-...', secret: true },
  ],
  anthropic: [
    {
      kind: 'text',
      key: 'key',
      label: 'Anthropic API 키',
      placeholder: 'sk-ant-...',
      secret: true,
    },
  ],
  'openai-api': [
    { kind: 'text', key: 'key', label: 'OpenAI API 키', placeholder: 'sk-...', secret: true },
  ],
  openrouter: [
    {
      kind: 'text',
      key: 'key',
      label: 'OpenRouter API 키',
      placeholder: 'sk-or-v1-...',
      secret: true,
    },
  ],
  openai: [
    {
      kind: 'text',
      key: 'baseUrl',
      label: 'OpenAI 호환 URL',
      placeholder: '커스텀: https://.../v1/chat/completions',
    },
    { kind: 'text', key: 'key', label: 'OpenAI 호환 API 키', placeholder: 'sk-...', secret: true },
    {
      kind: 'select',
      key: 'format',
      label: 'API 형식',
      desc: '커스텀은 입력한 URL을 그대로 호출함. 나머지 형식은 필요한 API 경로를 자동으로 붙임. Anthropic 공식 주소에서는 전용 인증 헤더를 사용함.',
      options: [
        ['커스텀 (입력한 전체 URL 사용)', 'custom'],
        ['Chat Completions (/chat/completions)', 'chat_completions'],
        ['Responses (/responses)', 'responses'],
        ['Anthropic Messages (/v1/messages)', 'anthropic_messages'],
      ],
    },
  ],
  firebase: [
    {
      kind: 'text',
      key: 'firebaseConfig',
      label: 'Firebase CDN 설정 (firebaseConfig)',
      desc: 'Firebase 콘솔의 웹 앱 설정에 표시되는 firebaseConfig 객체를 그대로 붙여넣으세요.',
      placeholder:
        'const firebaseConfig = {\n  apiKey: "...",\n  authDomain: "...",\n  projectId: "...",\n  appId: "..."\n};',
      multiline: true,
    },
    {
      kind: 'select',
      key: 'firebaseBackend',
      label: 'Gemini API 백엔드',
      options: [
        ['Gemini Developer API', 'googleAI'],
        ['Vertex AI Gemini API', 'vertexAI'],
      ],
    },
    {
      kind: 'text',
      key: 'firebaseLocation',
      label: 'Vertex AI 위치',
      desc: 'Gemini 3.x 또는 Preview 모델을 Vertex AI로 사용할 때는 global이 필요합니다.',
      placeholder: 'global',
    },
  ],
  // Signing in fills these in (ui.tsx).
  codex: [],
  antigravity: [],
};

/** The rows of a credential: its name, then what its provider takes. */
export function credentialFields(provider: Provider): Array<CredentialField> {
  return [NAME, ...PROVIDER_FIELDS[provider]];
}

/** What a row shows: the credential's value of its field. */
export function fieldValue(credential: Credential, key: FieldKey): string {
  const values: Partial<Record<FieldKey, string>> = credential;
  return values[key] ?? '';
}

/** The credential with one row's value changed. A value the row cannot take leaves its default. */
export function withField<C extends Credential>(
  credential: C,
  key: FieldKey,
  value: string,
): CredentialOf<C['provider']> {
  return credentialOf<C['provider']>(credential.id, credential.provider, {
    ...credential,
    [key]: value,
  });
}
