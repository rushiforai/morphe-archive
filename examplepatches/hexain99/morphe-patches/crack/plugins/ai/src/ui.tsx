// The plugin's settings: a row "AI 연결 설정" among the rows of Crack's own settings list, which
// opens a menu of the plugin's screens: the custom models, the battery optimization, the session's
// usage (summary-ui.tsx), the tool runs, and "연결 관리", which lists the credentials. There the user
// adds, names, edits, removes, exports, and imports them, and opens from each a screen of the
// features of the running plugins that use it. It is the only place they are edited; a plugin that
// calls a model only stores which credential it uses. A Crack whose components cannot be found gets
// no row, and its settings list stays as it is.
import { crack, findCopy } from '../../lib/crack.ts';
import { ButtonRow, LinkRow, Note, Section, SelectRow, TextRow } from '../../lib/kit.tsx';
import type { Option } from '../../lib/kit.tsx';
import { Fragment, h, native, useEffect, useState, useSyncExternalStore } from '../../lib/react.ts';
import type { Node } from '../../lib/react.ts';
import { defineScreen, ScreenPage, useVisits } from '../../lib/screen.tsx';
import type { Navigation } from '../../lib/screen.tsx';
import { registerSettingRow } from '../../lib/setting-list.ts';
import type { AiStore } from './ai.ts';
import type { Authorization, QuotaReading } from './antigravity.ts';
import { BATTERY_TITLE, batteryScreen, useBatteryExempt } from './battery.tsx';
import type { DeviceCode } from './codex.ts';
import {
  credentialLabel,
  missingCredential,
  PROVIDER_OPTIONS,
  providerLabel,
} from './credentials.ts';
import type { Credential, CredentialOf, Provider } from './credentials.ts';
import { affectedBy, featureUses } from './features.ts';
import type { FeatureUse } from './features.ts';
import { credentialFields, fieldValue, withField } from './fields.ts';
import type { CredentialField } from './fields.ts';
import { customModelLabel, providerModelIds } from './models.ts';
import type { CustomModel } from './models.ts';
import type { OpenRouterAuthorization } from './openrouter.ts';
import { CONNECTIONS_TITLE, SETTINGS_TITLE } from './place.ts';
import { RunContent, RunsContent } from './runs-ui.tsx';
import { COVERAGE, RUNS_TITLE, USAGE_TITLE } from './summary.ts';
import {
  confirmRemoval,
  ConnectionFeatures,
  ConnectionFeaturesRow,
  UnconnectedFeatures,
  UsageContent,
} from './summary-ui.tsx';
import { errorMessage } from '../../lib/util.ts';

function FieldRow(props: { ai: AiStore; credential: Credential; field: CredentialField }) {
  const { ai, credential, field } = props;
  const value = fieldValue(credential, field.key);
  // Every edit is stored, so nothing typed is lost when the screen closes.
  const onChange = (next: string) => ai.change(withField(credential, field.key, next));
  return field.kind === 'select' ? (
    <SelectRow
      label={field.label}
      desc={field.desc}
      options={field.options}
      value={value}
      onChange={onChange}
    />
  ) : (
    <TextRow
      label={field.label}
      desc={field.desc}
      placeholder={field.placeholder}
      secret={field.secret}
      multiline={field.multiline}
      value={value}
      onChange={onChange}
    />
  );
}

/**
 * A ChatGPT credential's sign-in: who it is signed in as, and the button that signs it in. While
 * signing in it shows the one-time code and opens the page to enter it at, as `codex login
 * --device-auth` prints them. Closing the screen stops waiting for the code.
 */
function CodexLogin(props: { ai: AiStore; credential: CredentialOf<'codex'>; children?: Node }) {
  const { ai, credential } = props;
  const { Button, Typo } = crack();
  const { Linking } = native();
  const [code, setCode] = useState<DeviceCode | null>(null);
  const [busy, setBusy] = useState<(() => void) | null>(null);
  const [result, setResult] = useState<{ text: string; ok: boolean } | null>(null);
  // Leaving the screen stops the wait.
  useEffect(() => () => busy?.(), [busy]);

  async function signIn() {
    const login = new AbortController();
    const { signal } = login;
    setBusy(() => () => login.abort());
    setResult(null);
    try {
      await ai.codexLogin(credential.id, setCode, signal);
      setResult({ text: '로그인 완료.', ok: true });
    } catch (error) {
      // A cancelled sign-in was reset by cancel(), and another may have started since.
      if (signal.aborted) {
        return;
      }
      setResult({
        text: `로그인 실패: ${error instanceof Error ? error.message : String(error)}`,
        ok: false,
      });
    }
    setCode(null);
    setBusy(null);
  }

  function cancel() {
    busy?.();
    setCode(null);
    setBusy(null);
  }

  return (
    <Fragment>
      <Note
        text={
          credential.refreshToken
            ? `로그인됨: ${credential.email || 'ChatGPT 계정'}`
            : 'ChatGPT 계정으로 로그인하면 구독에 포함된 Codex 사용량으로 GPT 모델을 호출함. API 키는 필요 없음.'
        }
      />
      {code ? (
        <Fragment>
          <Note
            text={`1. 아래 버튼으로 ${code.verificationUrl} 을(를) 열고 ChatGPT에 로그인할 것.\n2. 이 코드를 입력할 것 (15분 안에):`}
          />
          <Typo size="lg" weight="bold" accessibilityLabel="로그인 코드">
            {code.userCode}
          </Typo>
          <Note text="이 앱에서 시작한 로그인일 때만 입력할 것. 다른 사람이나 사이트가 준 코드라면 취소할 것." />
        </Fragment>
      ) : null}
      {result ? <Note text={result.text} tone={result.ok ? 'ok' : 'error'} /> : null}
      <ButtonRow>
        {code ? (
          <Button
            label="로그인 페이지 열기"
            size="small"
            onPress={() => void Linking.openURL(code.verificationUrl)}
          />
        ) : null}
        {busy ? (
          <Button label="취소" variant="outline" size="small" onPress={cancel} />
        ) : (
          <Button
            label={credential.refreshToken ? '다시 로그인' : 'ChatGPT 로그인'}
            size="small"
            onPress={() => void signIn()}
          />
        )}
        {props.children}
      </ButtonRow>
    </Fragment>
  );
}

/**
 * A Firebase credential's App Check debug token: the button that issues one, and then the token
 * for the user to register for the app in the Firebase console, with buttons to copy it, to issue
 * another in its place, and to stop sending App Check tokens.
 */
function FirebaseAppCheck(props: {
  ai: AiStore;
  credential: CredentialOf<'firebase'>;
  children?: Node;
}) {
  const { ai, credential } = props;
  const { Button, Typo } = crack();
  const token = credential.firebaseDebugToken;
  const [result, setResult] = useState<{ text: string; ok: boolean } | null>(null);

  async function issue() {
    try {
      await ai.issueFirebaseDebugToken(credential.id);
      setResult(null);
    } catch (error) {
      setResult({ text: `토큰 발급 실패: ${errorMessage(error)}`, ok: false });
    }
  }

  function copy() {
    const copyText = findCopy();
    copyText?.(token);
    setResult(
      copyText
        ? { text: '토큰 복사됨.', ok: true }
        : { text: '복사할 수 없음. 토큰을 직접 입력할 것.', ok: false },
    );
  }

  return (
    <Fragment>
      {token ? (
        <Fragment>
          <Note text="App Check 디버그 토큰. Firebase 콘솔 > App Check > 앱에서 위 설정의 앱을 찾아 '디버그 토큰 관리'에 이 값을 등록할 것. 한 번 등록하면 콘솔에서 삭제하기 전까지 유효함." />
          <Typo size="sm" weight="bold" accessibilityLabel="App Check 디버그 토큰">
            {token}
          </Typo>
        </Fragment>
      ) : (
        <Note text="App Check가 적용된 프로젝트는 디버그 토큰을 발급해 Firebase 콘솔에 등록해야 응답함." />
      )}
      {result ? <Note text={result.text} tone={result.ok ? 'ok' : 'error'} /> : null}
      <ButtonRow>
        {token ? <Button label="토큰 복사" size="small" onPress={copy} /> : null}
        <Button
          label={token ? '토큰 재발급' : '디버그 토큰 발급'}
          variant={token ? 'outline' : undefined}
          size="small"
          onPress={() => void issue()}
        />
        {token ? (
          <Button
            label="토큰 삭제"
            variant="outline"
            size="small"
            onPress={() => {
              setResult(null);
              ai.change({ ...credential, firebaseDebugToken: '' });
            }}
          />
        ) : null}
        {props.children}
      </ButtonRow>
    </Fragment>
  );
}

const POOLS: Partial<Record<string, string>> = {
  gemini: 'Gemini',
  'non-gemini': 'Claude·GPT-OSS',
  'gemini-argon': 'Argon',
};

/** "2시간 5분 뒤 초기화", or nothing for a time that is unknown or past. */
function resetsIn(resetTime: string | undefined, now: number): string {
  const minutes = Math.ceil((Date.parse(resetTime || '') - now) / 60_000);
  if (!(minutes > 0)) {
    return '';
  }
  const [days, hours, rest] = [
    Math.floor(minutes / 1440),
    Math.floor((minutes % 1440) / 60),
    minutes % 60,
  ];
  const left = days ? `${days}일 ${hours}시간` : hours ? `${hours}시간 ${rest}분` : `${rest}분`;
  return ` (${left} 뒤 초기화)`;
}

/** A pool's window, such as "Gemini 5시간: 82% 남음 (2시간 5분 뒤 초기화)". */
function quotaLine(reading: QuotaReading, now = Date.now()): string {
  return `${POOLS[reading.pool] || reading.pool} ${reading.window === 'weekly' ? '주간' : '5시간'}: ${Math.floor(reading.remaining * 100)}% 남음${resetsIn(reading.resetTime, now)}`;
}

/** What remains of one window as a bar under its line, turning yellow below a fifth and red below 5%. */
function QuotaBar(props: { reading: QuotaReading }) {
  const { View } = crack();
  const { remaining } = props.reading;
  const line = quotaLine(props.reading);
  return (
    <View gap={4}>
      <Note text={line} />
      <View
        accessibilityLabel={line}
        height={6}
        rounded={3}
        bg="border"
        style={{ overflow: 'hidden' }}
      >
        <View
          height={6}
          rounded={3}
          width={`${Math.max(0, Math.min(1, remaining)) * 100}%`}
          bg={remaining < 0.05 ? 'destructive' : remaining < 0.2 ? 'yellowStroke' : 'green'}
        />
      </View>
    </View>
  );
}

/**
 * What remains of a signed-in Antigravity account's quota, read when the section shows and again on
 * request. Antigravity reports it as a share of each pool's 5-hour and weekly quota, not in tokens.
 */
function AntigravityQuota(props: { ai: AiStore; credential: CredentialOf<'antigravity'> }) {
  const { ai, credential } = props;
  const { Button, View } = crack();
  const [reading, setReading] = useState<{ readings?: Array<QuotaReading>; error?: string } | null>(
    null,
  );
  const [asked, setAsked] = useState(0);
  // Signing in again reads the new account's quota; leaving the screen stops the request.
  useEffect(() => {
    const request = new AbortController();
    setReading(null);
    const show = (next: { readings?: Array<QuotaReading>; error?: string }) => {
      if (!request.signal.aborted) {
        setReading(next);
      }
    };
    ai.antigravityQuota(credential.id, request.signal).then(
      (readings) => show({ readings }),
      (error: unknown) => show({ error: errorMessage(error) }),
    );
    return () => request.abort();
  }, [credential.id, credential.refreshToken, asked]);

  const readings = reading?.readings;
  return (
    <Fragment>
      <View row items="center" gap={8}>
        <Note text={reading ? '남은 사용량' : '남은 사용량 불러오는 중…'} />
        <Button
          label="새로고침"
          variant="outline"
          size="small"
          disabled={!reading}
          onPress={() => setAsked((n) => n + 1)}
        />
      </View>
      {readings?.map((one) => (
        <QuotaBar key={`${one.pool} ${one.window}`} reading={one} />
      ))}
      {readings && !readings.length ? <Note text="Antigravity가 알려준 사용량 없음." /> : null}
      {reading?.error ? <Note text={reading.error} tone="error" /> : null}
    </Fragment>
  );
}

/**
 * An Antigravity credential's sign-in: who it is signed in as, the buttons that sign it in, and the
 * box the user pastes the code into that Antigravity's page shows after signing in at Google.
 */
function AntigravityLogin(props: {
  ai: AiStore;
  credential: CredentialOf<'antigravity'>;
  children?: Node;
}) {
  const { ai, credential } = props;
  const { Button } = crack();
  const { Linking } = native();
  const [authorization, setAuthorization] = useState<Authorization | null>(null);
  const [pasted, setPasted] = useState('');
  const [busy, setBusy] = useState<(() => void) | null>(null);
  const [result, setResult] = useState<{ text: string; ok: boolean } | null>(null);
  // Leaving the screen stops the sign-in.
  useEffect(() => () => busy?.(), [busy]);

  async function start() {
    setResult(null);
    try {
      const next = await ai.antigravityAuthorize();
      setAuthorization(next);
      setPasted('');
      void Linking.openURL(next.url);
    } catch (error) {
      setResult({
        text: `로그인 시작 실패: ${error instanceof Error ? error.message : String(error)}`,
        ok: false,
      });
    }
  }

  async function finish(started: Authorization) {
    const login = new AbortController();
    const { signal } = login;
    setBusy(() => () => login.abort());
    setResult(null);
    try {
      await ai.antigravityLogin(credential.id, started, pasted, signal);
      setResult({ text: '로그인 완료.', ok: true });
      setAuthorization(null);
    } catch (error) {
      // A cancelled sign-in was reset by cancel().
      if (signal.aborted) {
        return;
      }
      setResult({
        text: `로그인 실패: ${error instanceof Error ? error.message : String(error)}`,
        ok: false,
      });
    }
    setBusy(null);
  }

  function cancel() {
    busy?.();
    setBusy(null);
    setAuthorization(null);
  }

  return (
    <Fragment>
      <Note
        text={
          credential.refreshToken
            ? `로그인됨: ${credential.email || 'Google 계정'}`
            : 'Google 계정으로 로그인하면 Antigravity 사용량으로 Gemini 4와 Claude 5.5 모델을 호출함. API 키는 필요 없음.'
        }
      />
      {credential.refreshToken && !authorization ? (
        <AntigravityQuota ai={ai} credential={credential} />
      ) : null}
      <Note
        text="주의: Google의 Antigravity 약관은 다른 앱에서 Antigravity 로그인을 쓰는 것을 금지함. 이 계정의 Antigravity 사용이 정지될 수 있으니 잃어도 되는 계정으로만 로그인할 것."
        tone="error"
      />
      {authorization ? (
        <Fragment>
          <Note
            text={
              '1. 열린 Google 페이지에서 로그인하고 허용할 것.\n2. 이동한 Antigravity 페이지에 표시된 인증 코드를 복사할 것.\n3. 아래에 붙여넣고 "로그인 완료"를 누를 것.'
            }
          />
          <TextRow label="인증 코드" value={pasted} onChange={setPasted} disabled={!!busy} />
        </Fragment>
      ) : null}
      {result ? <Note text={result.text} tone={result.ok ? 'ok' : 'error'} /> : null}
      <ButtonRow>
        {authorization && !busy ? (
          <Button label="로그인 완료" size="small" onPress={() => void finish(authorization)} />
        ) : null}
        {authorization && !busy ? (
          <Button
            label="로그인 페이지 열기"
            variant="outline"
            size="small"
            onPress={() => void Linking.openURL(authorization.url)}
          />
        ) : null}
        {authorization ? (
          <Button label="취소" variant="outline" size="small" onPress={cancel} />
        ) : (
          <Button
            label={credential.refreshToken ? '다시 로그인' : 'Google 로그인'}
            size="small"
            onPress={() => void start()}
          />
        )}
        {props.children}
      </ButtonRow>
    </Fragment>
  );
}

/**
 * An OpenRouter credential's sign-in, beside its key box: the button that opens OpenRouter's page,
 * which creates a key for this app and shows a code, and the box the user pastes that code into.
 * The key it gives fills the key box.
 */
function OpenRouterLogin(props: {
  ai: AiStore;
  credential: CredentialOf<'openrouter'>;
  children?: Node;
}) {
  const { ai, credential } = props;
  const { Button } = crack();
  const { Linking } = native();
  const [authorization, setAuthorization] = useState<OpenRouterAuthorization | null>(null);
  const [pasted, setPasted] = useState('');
  const [busy, setBusy] = useState<(() => void) | null>(null);
  const [result, setResult] = useState<{ text: string; ok: boolean } | null>(null);
  useEffect(() => () => busy?.(), [busy]);

  async function start() {
    setResult(null);
    try {
      const next = await ai.openRouterAuthorize();
      setAuthorization(next);
      setPasted('');
      void Linking.openURL(next.url);
    } catch (error) {
      setResult({ text: `로그인 시작 실패: ${errorMessage(error)}`, ok: false });
    }
  }

  async function finish(started: OpenRouterAuthorization) {
    const login = new AbortController();
    const { signal } = login;
    setBusy(() => () => login.abort());
    setResult(null);
    try {
      await ai.openRouterLogin(credential.id, started, pasted, signal);
      setResult({ text: '로그인 완료. 발급된 API 키를 저장함.', ok: true });
      setAuthorization(null);
    } catch (error) {
      if (signal.aborted) {
        return;
      }
      setResult({ text: `로그인 실패: ${errorMessage(error)}`, ok: false });
    }
    setBusy(null);
  }

  function cancel() {
    busy?.();
    setBusy(null);
    setAuthorization(null);
  }

  return (
    <Fragment>
      {credential.key ? null : (
        <Note text="OpenRouter에 로그인하면 이 앱 전용 API 키를 발급받아 저장함. 사용 요금은 그 계정의 크레딧에서 나감." />
      )}
      {authorization ? (
        <Fragment>
          <Note
            text={
              '1. 열린 OpenRouter 페이지에서 로그인하고 허용할 것.\n2. 페이지에 표시된 인증 코드를 복사할 것 (10분 안에).\n3. 아래에 붙여넣고 "로그인 완료"를 누를 것.'
            }
          />
          <TextRow label="인증 코드" value={pasted} onChange={setPasted} disabled={!!busy} />
        </Fragment>
      ) : null}
      {result ? <Note text={result.text} tone={result.ok ? 'ok' : 'error'} /> : null}
      <ButtonRow>
        {authorization && !busy ? (
          <Button label="로그인 완료" size="small" onPress={() => void finish(authorization)} />
        ) : null}
        {authorization && !busy ? (
          <Button
            label="로그인 페이지 열기"
            variant="outline"
            size="small"
            onPress={() => void Linking.openURL(authorization.url)}
          />
        ) : null}
        {authorization ? (
          <Button label="취소" variant="outline" size="small" onPress={cancel} />
        ) : (
          <Button label="OpenRouter 로그인" size="small" onPress={() => void start()} />
        )}
        {props.children}
      </ButtonRow>
    </Fragment>
  );
}

/** One credential: its provider, its rows with the name first, what it still lacks, the features that use it, and the button that removes it, beside the sign-in buttons when it has them. */
function CredentialSection(props: {
  ai: AiStore;
  credential: Credential;
  uses: ReadonlyArray<FeatureUse>;
  openFeatures: () => void;
}) {
  const { ai, credential } = props;
  const { Button } = crack();
  const missing = missingCredential(credential, credential.provider);

  async function remove() {
    // Asked again as the dialog opens: what the features choose may have changed since the row was drawn.
    if (
      await confirmRemoval(
        credentialLabel(credential),
        affectedBy(ai.connections(), ai.features(), credential.id),
      )
    ) {
      ai.remove(credential.id);
    }
  }

  const removeButton = (
    <Button label="연결 삭제" variant="outline" size="small" onPress={() => void remove()} />
  );

  return (
    <Section title={providerLabel(credential.provider)}>
      {credentialFields(credential.provider).map((field) => (
        <FieldRow key={field.key} ai={ai} credential={credential} field={field} />
      ))}
      {missing ? <Note text={missing} tone="error" /> : null}
      <ConnectionFeaturesRow uses={props.uses} onPress={props.openFeatures} />
      {credential.provider === 'codex' ? (
        <CodexLogin ai={ai} credential={credential}>
          {removeButton}
        </CodexLogin>
      ) : credential.provider === 'antigravity' ? (
        <AntigravityLogin ai={ai} credential={credential}>
          {removeButton}
        </AntigravityLogin>
      ) : credential.provider === 'openrouter' ? (
        <OpenRouterLogin ai={ai} credential={credential}>
          {removeButton}
        </OpenRouterLogin>
      ) : credential.provider === 'firebase' ? (
        <FirebaseAppCheck ai={ai} credential={credential}>
          {removeButton}
        </FirebaseAppCheck>
      ) : (
        <ButtonRow>{removeButton}</ButtonRow>
      )}
    </Section>
  );
}

const MODELS_TITLE = '사용자 정의 모델';
const EXPORT_TITLE = '연결 내보내기·가져오기';

const MODEL_PLACEHOLDERS: Record<Provider, string> = {
  gemini: '예: gemini-4-neon',
  firebase: '예: gemini-4-neon',
  deepseek: '예: deepseek-v4-flash',
  anthropic: '예: claude-sonnet-5-5',
  'openai-api': '예: gpt-6.2-sol',
  openrouter: '예: x-ai/grok-4.7',
  openai: '예: qwen3:32b',
  codex: '예: gpt-6.3-astra',
  antigravity: '예: antigravity-gemini-4-neon',
};

function customModelProblem(entry: CustomModel, earlier: ReadonlyArray<CustomModel>): string {
  if (!entry.model) {
    return '모델 ID 필요.';
  }
  if (providerModelIds(entry.provider, earlier).includes(entry.model)) {
    return '이미 목록에 있는 모델 ID임.';
  }
  return '';
}

/** What a custom model may say of its reasoning. Only Gemini's models differ in how they take it: a level or a token budget. */
function reasoningOverrideOptions(provider: Provider): Array<Option<CustomModel['reasoning']>> {
  const gemini: Array<Option<CustomModel['reasoning']>> =
    provider === 'gemini' || provider === 'firebase'
      ? [
          ['단계 (최소~높음)', 'levels'],
          ['토큰 예산', 'budget'],
        ]
      : [];
  return [['자동', ''], ...gemini, ['추론 설정 없음', 'none']];
}

function CustomModelSection(props: {
  ai: AiStore;
  entry: CustomModel;
  earlier: ReadonlyArray<CustomModel>;
  confirm: (message: string) => Promise<boolean>;
}) {
  const { ai, entry, earlier } = props;
  const { Button } = crack();
  const problem = customModelProblem(entry, earlier);

  async function remove() {
    const title = customModelLabel(entry) || providerLabel(entry.provider);
    if (await props.confirm(`[${title}] 모델을 삭제할까요?`)) {
      ai.removeModel(entry.id);
    }
  }

  return (
    <Section title={providerLabel(entry.provider)}>
      <TextRow
        label="모델 ID"
        placeholder={MODEL_PLACEHOLDERS[entry.provider]}
        value={entry.model}
        onChange={(model) => ai.changeModel({ ...entry, model })}
      />
      <TextRow
        label="표시 이름 (선택)"
        desc="모델 선택 목록에 보일 이름. 비워두면 모델 ID를 그대로 표시함."
        placeholder="예: Grok 4.7"
        value={entry.label}
        onChange={(label) => ai.changeModel({ ...entry, label })}
      />
      <SelectRow
        label="추론 설정 방식"
        desc="이 모델이 받는 추론 설정. 자동은 모델 ID와 연결 종류로 정함."
        options={reasoningOverrideOptions(entry.provider)}
        value={entry.reasoning}
        onChange={(reasoning) => ai.changeModel({ ...entry, reasoning })}
      />
      {problem ? <Note text={problem} tone="error" /> : null}
      <ButtonRow>
        <Button label="모델 삭제" variant="outline" size="small" onPress={() => void remove()} />
      </ButtonRow>
    </Section>
  );
}

function CustomModelsScreen(props: { ai: AiStore; navigation: Navigation }) {
  const { ai } = props;
  const { Button, showDialog } = crack();
  const [, setTick] = useState(0);
  useEffect(() => ai.onChange(() => setTick((tick) => tick + 1)), []);
  const models = ai.customModels();

  const confirm = async (message: string) =>
    (await showDialog({
      title: MODELS_TITLE,
      description: message,
      primaryLabel: '삭제',
      secondaryLabel: '취소',
    })) === 'primary';

  return (
    <ScreenPage title={MODELS_TITLE} navigation={props.navigation}>
      <Section>
        <Note text="여기에 등록한 모델은 AI를 쓰는 모든 기능의 모델 선택 목록에 표시됨." />
        {models.length ? null : <Note text="등록된 사용자 정의 모델 없음. 아래에서 추가할 것." />}
      </Section>
      {models.map((entry, index) => (
        <CustomModelSection
          key={entry.id}
          ai={ai}
          entry={entry}
          earlier={models.slice(0, index)}
          confirm={confirm}
        />
      ))}
      <Section title="모델 추가">
        <ButtonRow>
          {PROVIDER_OPTIONS.map(([label, provider]) => (
            <Button
              key={provider}
              label={label}
              variant="outline"
              size="small"
              onPress={() => void ai.addModel(provider)}
            />
          ))}
        </ButtonRow>
      </Section>
    </ScreenPage>
  );
}

function UsageScreen(props: { ai: AiStore; navigation: Navigation }) {
  const { ai } = props;
  // Answers may have come while another screen covered this one.
  useVisits(props.navigation);
  return (
    <ScreenPage title={USAGE_TITLE} navigation={props.navigation}>
      <UsageContent rows={ai.usage()} features={ai.features()} />
    </ScreenPage>
  );
}

/** Draws the screen again each time a tool run starts, says or does something, or ends. A transcript grows in place, so the revision tells that it did. */
function useLiveRuns(ai: AiStore) {
  useSyncExternalStore(ai.onRunsChange, ai.runsRevision);
}

function RunsScreen(props: { ai: AiStore; navigation: Navigation; openRun: (id: number) => void }) {
  useLiveRuns(props.ai);
  return (
    <ScreenPage title={RUNS_TITLE} navigation={props.navigation}>
      <RunsContent
        runs={props.ai.transcripts()}
        features={props.ai.features()}
        open={props.openRun}
      />
    </ScreenPage>
  );
}

function RunScreen(props: { ai: AiStore; navigation: Navigation; id: number }) {
  const { ai, id } = props;
  useLiveRuns(ai);
  // Held while the screen is open: newer runs may push it out of those kept.
  const [run] = useState(() => ai.transcripts().find((each) => each.id === id));
  const credential = ai.credentials().find((each) => each.id === run?.credential);
  return (
    <ScreenPage title={RUNS_TITLE} navigation={props.navigation}>
      {run ? (
        <RunContent
          run={run}
          connection={credential ? credentialLabel(credential) : '삭제된 연결'}
          features={ai.features()}
          save={ai.canExport ? () => ai.exportRun(run) : undefined}
        />
      ) : (
        <Section>
          <Note text="지워진 기록." />
        </Section>
      )}
    </ScreenPage>
  );
}

/** When a file was exported, in the device's time zone, such as "2026년 12월 21일 17:35". */
function exportedWhen(at: number): string {
  const date = new Date(at);
  return `${date.getFullYear()}년 ${date.getMonth() + 1}월 ${date.getDate()}일 ${String(date.getHours()).padStart(2, '0')}:${String(date.getMinutes()).padStart(2, '0')}`;
}

/**
 * Saves every connection, with its keys and sign-in tokens, to a file in the Download folder,
 * encrypted to a password the user types, as an age file that `age -d` opens, and brings the
 * connections of such a file back, after asking.
 */
function ExportScreen(props: { ai: AiStore; navigation: Navigation }) {
  const { ai } = props;
  const { Button, showDialog } = crack();
  const [password, setPassword] = useState('');
  const [busy, setBusy] = useState(false);
  const [result, setResult] = useState<{ text: string; ok: boolean } | null>(null);

  function run(working: string, failed: string, work: () => Promise<string | null>) {
    setBusy(true);
    setResult({ text: working, ok: true });
    work()
      .then(
        (text) => setResult(text ? { text, ok: true } : null),
        (error: unknown) => setResult({ text: `${failed}: ${errorMessage(error)}`, ok: false }),
      )
      .finally(() => setBusy(false));
  }

  const exportFile = () =>
    run('암호화하는 중… (몇 초 걸릴 수 있음)', '내보내기 실패', async () => {
      const { where, count } = await ai.exportCredentials(password);
      return `연결 ${count}개를 암호화해 저장함: ${where}`;
    });

  const importFile = () =>
    run('암호를 푸는 중… (몇 초 걸릴 수 있음)', '가져오기 실패', async () => {
      const file = await ai.openExport(password);
      if (!file) {
        return null;
      }
      if (!file.credentials.length) {
        return '파일에 연결이 없음.';
      }
      const when = file.exportedAt ? ` (${exportedWhen(file.exportedAt)})` : '';
      const pressed = await showDialog({
        title: EXPORT_TITLE,
        description: `${file.name}${when}의 연결 ${file.credentials.length}개를 가져옴. 이 기기에 같은 연결이 있으면 파일의 내용으로 바뀜.`,
        primaryLabel: '가져오기',
        secondaryLabel: '취소',
      });
      if (pressed !== 'primary') {
        return null;
      }
      const { added, replaced } = ai.importCredentials(file.credentials);
      return `연결 ${added + replaced}개를 가져옴: 새 연결 ${added}개, 바뀐 연결 ${replaced}개.`;
    });

  return (
    <ScreenPage title={EXPORT_TITLE} navigation={props.navigation}>
      <Section>
        <Note text="모든 연결을 API 키와 로그인 토큰까지 비밀번호로 암호화해 다운로드 폴더에 파일로 저장하고, 그 파일에서 연결을 가져옴. 파일은 age(age -d)로도 열 수 있음. 비밀번호를 잊으면 열 수 없음." />
        <TextRow label="비밀번호" value={password} secret disabled={busy} onChange={setPassword} />
        <Button
          label="파일로 내보내기"
          variant="outline"
          size="default"
          fullWidth
          disabled={busy || !password}
          onPress={exportFile}
        />
        <Button
          label="파일에서 가져오기"
          variant="outline"
          size="default"
          fullWidth
          disabled={busy || !password}
          onPress={importFile}
        />
        {result ? <Note text={result.text} tone={result.ok ? 'ok' : 'error'} /> : null}
      </Section>
    </ScreenPage>
  );
}

const FEATURES_TITLE = '이 연결을 쓰는 기능';

/** The features the connection with the ID answers, as their plugins describe them each time the screen comes back on top. */
function ConnectionFeaturesScreen(props: { ai: AiStore; navigation: Navigation; id: string }) {
  const { ai, id } = props;
  const [, setTick] = useState(0);
  useEffect(() => ai.onChange(() => setTick((tick) => tick + 1)), []);
  useVisits(props.navigation);
  const credential = ai.credentials().find((each) => each.id === id);
  const uses = featureUses(ai.connections(), ai.features()).filter(
    (use) => use.resolution.connection?.id === id,
  );
  return (
    <ScreenPage title={FEATURES_TITLE} navigation={props.navigation}>
      {credential ? (
        <ConnectionFeatures name={credentialLabel(credential)} uses={uses} />
      ) : (
        <Section>
          <Note text="삭제된 연결." />
        </Section>
      )}
    </ScreenPage>
  );
}

function CredentialsScreen(props: {
  ai: AiStore;
  navigation: Navigation;
  openExport: () => void;
  openFeatures: (id: string) => void;
}) {
  const { ai } = props;
  const { Button, showDialog } = crack();
  const [, setTick] = useState(0);
  // The rows show the credentials as stored, which may only now have loaded.
  useEffect(() => ai.onChange(() => setTick((tick) => tick + 1)), []);
  // A feature's settings, opened from its row here, may have changed what it chooses.
  useVisits(props.navigation);
  const credentials = ai.credentials();
  const uses = featureUses(ai.connections(), ai.features());

  async function add(provider: Provider) {
    const first = !ai.credentials().length;
    ai.add(provider);
    if (!first || palace.native.ignoresBatteryOptimizations()) {
      return;
    }
    const description =
      '배터리 최적화가 켜져 있으면 AI 응답을 기다리는 동안 앱을 나갔을 때 안드로이드가 앱을 멈춰 응답이 끊길 수 있음. 배터리 최적화를 해제할까요?';
    if (
      (await showDialog({
        title: BATTERY_TITLE,
        description,
        primaryLabel: '해제',
        secondaryLabel: '나중에',
      })) !== 'primary'
    ) {
      return;
    }
    try {
      palace.native.requestIgnoreBatteryOptimizations();
    } catch {
      batteryScreen.open();
    }
  }

  return (
    <ScreenPage title={CONNECTIONS_TITLE} navigation={props.navigation}>
      <Section>
        <Note text="AI를 쓰는 모든 기능이 여기 등록한 연결을 사용함. 같은 종류의 연결을 여러 개 등록할 수 있고, 어떤 연결과 모델을 쓸지는 각 기능의 설정에서 고름." />
        {credentials.length ? null : <Note text="등록된 연결 없음. 아래에서 추가할 것." />}
        <Note text={COVERAGE} />
      </Section>
      {credentials.map((credential) => (
        <CredentialSection
          key={credential.id}
          ai={ai}
          credential={credential}
          uses={uses.filter((use) => use.resolution.connection?.id === credential.id)}
          openFeatures={() => props.openFeatures(credential.id)}
        />
      ))}
      <UnconnectedFeatures uses={uses.filter((use) => !use.resolution.connection)} />
      <Section title="연결 추가">
        <ButtonRow>
          {PROVIDER_OPTIONS.map(([label, provider]) => (
            <Button
              key={provider}
              label={label}
              variant="outline"
              size="small"
              onPress={() => void add(provider)}
            />
          ))}
        </ButtonRow>
      </Section>
      {ai.canExport ? (
        <Section title="내보내기·가져오기">
          <LinkRow
            label={EXPORT_TITLE}
            desc="모든 연결을 API 키와 로그인 토큰까지 비밀번호로 암호화해 파일로 저장하고, 그 파일에서 다시 가져옴."
            onPress={props.openExport}
          />
        </Section>
      ) : null}
    </ScreenPage>
  );
}

/** The plugin's settings: a row for each of its screens. */
function SettingsScreen(props: {
  ai: AiStore;
  navigation: Navigation;
  openConnections: () => void;
  openModels: () => void;
  openUsage: () => void;
  openRuns: () => void;
}) {
  const { ai } = props;
  const [, setTick] = useState(0);
  // The rows count what is stored, which may only now have loaded.
  useEffect(() => ai.onChange(() => setTick((tick) => tick + 1)), []);
  // What the rows sum up may have changed on the screens they open.
  useVisits(props.navigation);
  const credentials = ai.credentials();
  const answers = ai.usage().reduce((sum, row) => sum + row.answers, 0);
  const customModels = ai.customModels().filter((entry) => entry.model);
  const exempt = useBatteryExempt();
  const runs = ai.transcripts();

  return (
    <ScreenPage title={SETTINGS_TITLE} navigation={props.navigation}>
      <Section title="연결">
        <LinkRow
          label={CONNECTIONS_TITLE}
          desc={
            credentials.length
              ? `등록된 연결 ${credentials.length}개 · ${credentials.map(credentialLabel).join(', ')}`
              : '등록된 연결 없음. AI를 쓰는 기능이 사용할 연결을 추가할 것.'
          }
          onPress={props.openConnections}
        />
      </Section>
      <Section title="모델">
        <LinkRow
          label={MODELS_TITLE}
          desc={
            customModels.length
              ? `등록된 모델 ${customModels.length}개 · 모델 선택 목록에 표시됨.`
              : '목록에 없는 모델을 등록해 각 기능의 모델 선택 목록에 표시함.'
          }
          onPress={props.openModels}
        />
      </Section>
      <Section title="백그라운드 실행">
        <LinkRow
          label={BATTERY_TITLE}
          desc={
            exempt
              ? '이 앱은 배터리 최적화에서 제외되어 있음.'
              : '배터리 최적화가 켜져 있어 앱을 나가면 AI 응답이 끊길 수 있음.'
          }
          onPress={() => batteryScreen.open()}
        />
      </Section>
      <Section title="사용량·기록">
        <LinkRow
          label={USAGE_TITLE}
          desc={
            answers
              ? `응답 ${answers}회 · 연결, 모델, 기능별 합계.`
              : '앱을 시작한 뒤 받은 응답을 연결, 모델, 기능별로 셈.'
          }
          onPress={props.openUsage}
        />
        <LinkRow
          label={RUNS_TITLE}
          desc={
            runs.length
              ? `최근 실행 ${runs.length}회 · 프롬프트, 답변, 도구 호출.`
              : 'AI가 도구를 부르며 답한 실행의 프롬프트, 답변, 도구 호출을 보여줌.'
          }
          onPress={props.openRuns}
        />
      </Section>
    </ScreenPage>
  );
}

/** Adds the settings screens, and the row that opens them to Crack's settings list. Returns what opens the screen of the connections, and the undo. */
export function installSettingsUi(ai: AiStore): {
  openConnections: () => void;
  remove: () => void;
} {
  const modelsScreen = defineScreen('ai/models', (props) => (
    <CustomModelsScreen ai={ai} navigation={props.navigation} />
  ));
  const exportScreen = defineScreen('ai/export', (props) => (
    <ExportScreen ai={ai} navigation={props.navigation} />
  ));
  const usageScreen = defineScreen('ai/usage', (props) => (
    <UsageScreen ai={ai} navigation={props.navigation} />
  ));
  const runScreen = defineScreen<{ id: number }>('ai/run', (props) => (
    <RunScreen ai={ai} navigation={props.navigation} id={props.route.params.id} />
  ));
  const runsScreen = defineScreen('ai/runs', (props) => (
    <RunsScreen ai={ai} navigation={props.navigation} openRun={(id) => runScreen.open({ id })} />
  ));
  const featuresScreen = defineScreen<{ id: string }>('ai/features', (props) => (
    <ConnectionFeaturesScreen ai={ai} navigation={props.navigation} id={props.route.params.id} />
  ));
  const credentialsScreen = defineScreen('ai/credentials', (props) => (
    <CredentialsScreen
      ai={ai}
      navigation={props.navigation}
      openExport={() => exportScreen.open()}
      openFeatures={(id) => featuresScreen.open({ id })}
    />
  ));
  const screen = defineScreen('ai/settings', (props) => (
    <SettingsScreen
      ai={ai}
      navigation={props.navigation}
      openConnections={() => credentialsScreen.open()}
      openModels={() => modelsScreen.open()}
      openUsage={() => usageScreen.open()}
      openRuns={() => runsScreen.open()}
    />
  ));
  const unregisterModels = modelsScreen.register();
  const unregisterExport = exportScreen.register();
  const unregisterBattery = batteryScreen.register();
  const unregisterUsage = usageScreen.register();
  const unregisterRuns = runsScreen.register();
  const unregisterRun = runScreen.register();
  const unregisterFeatures = featuresScreen.register();
  const unregisterCredentials = credentialsScreen.register();
  const unregister = screen.register();
  const unwrap = registerSettingRow(SETTINGS_TITLE, () => screen.open());
  return {
    openConnections: () => credentialsScreen.open(),
    remove() {
      unwrap();
      unregister();
      unregisterModels();
      unregisterExport();
      unregisterBattery();
      unregisterUsage();
      unregisterRuns();
      unregisterRun();
      unregisterFeatures();
      unregisterCredentials();
    },
  };
}
