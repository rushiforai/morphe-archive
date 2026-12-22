// "AI로 템플릿 만들기": reads the replies the story's author left under their pinned (or most liked) comment and the
// story's description, openings, and wiki main page, shows what was found and which connection
// would get it, and only when the user asks sends them to a writing model. The model drafts with
// tools (agent.ts): it sees the check of each draft against the replies' and the openings'
// addresses and corrects it, until it is done or the user stops it or leaves. A connection that
// cannot call tools is asked once instead. The last draft goes to the editor unsaved.
import { type Ai, type AiFeatureRef, SETTINGS_PLACE } from '../../ai/src/api.ts';
import { crack } from '../../lib/crack.ts';
import { ButtonRow, Note, Section } from '../../lib/kit.tsx';
import { h, useEffect, useRef, useState } from '../../lib/react.ts';
import { type Navigation, ScreenPage } from '../../lib/screen.tsx';
import { errorMessage } from '../../lib/util.ts';
import { draftTools } from './agent.ts';
import { type AuthorReplies, type CrackGet, readAuthorReplies, REPLY_LIMIT } from './comments.ts';
import {
  checkDraft,
  type DraftCheck,
  draftPrompt,
  isClean,
  listSetup,
  parseDraft,
  sourcesOf,
} from './draft.ts';
import { AI_TITLE } from './editor.tsx';
import { readStoryInfo, type StoryInfo } from './story.ts';
import { draftChoice, type Store } from './store.ts';
import type { Setup } from './template.ts';

export const PLUGIN = { id: 'external-images', name: '외부 이미지' };
export const DRAFT_FEATURE: AiFeatureRef = { plugin: PLUGIN.id, feature: 'draft' };

/** How many addresses a list on the screen shows before it says how many more there are. */
const SHOWN = 8;

type Read =
  | { state: 'reading' }
  | { state: 'failed'; reason: string }
  /**
   * `found` is null for a story without a comment of its author's, and `story` is why the
   * story's pages could not be read when they could not.
   */
  | { state: 'read'; found: AuthorReplies | null; story: StoryInfo | string };

type Attempt =
  | { state: 'none' }
  /** How many drafts the model handed in so far, and how many wiki pages it read. */
  | { state: 'asking'; drafts: number; pages: number }
  | { state: 'failed'; reason: string }
  /** `cut` is why the model did not finish with the draft, when it did not. */
  | { state: 'checked'; check: DraftCheck; cut?: string };

/** A run of the model, with the last draft it handed in. */
interface Run {
  request: { readonly signal: { readonly aborted: boolean }; abort(): void };
  check?: DraftCheck;
}

function Addresses(props: { title: string; urls: string[] }) {
  const { Typo, View } = crack();
  if (!props.urls.length) return null;
  const more = props.urls.length - SHOWN;
  return (
    <View gap={4}>
      <Typo size="sm" weight="medium">
        {props.title}
      </Typo>
      {props.urls.slice(0, SHOWN).map((url) => (
        <Typo key={url} size="xs" fontColor="lineGray1">
          {url}
        </Typo>
      ))}
      {more > 0 ? <Note text={`외 ${more.toLocaleString()}개`} /> : null}
    </View>
  );
}

/** What of the story's pages was read. */
function storyRead(story: StoryInfo): string {
  const parts = [
    story.description && '소개',
    story.openings.length && `시작 설정 ${story.openings.length.toLocaleString()}개`,
    story.wiki && '위키',
  ].filter(Boolean);
  return parts.length ? `스토리 정보: ${parts.join(' · ')}` : '스토리 정보에 쓸 내용이 없습니다.';
}

/** How the draft compares with the addresses the replies and the openings hold. */
function summary(check: DraftCheck, found: AuthorReplies): string {
  if (check.unfilled.length)
    return `답글과 스토리 정보에 값이 없는 변수: ${check.unfilled.join(', ')}. 편집기에서 값을 입력해야 이미지를 볼 수 있습니다.`;
  const examples = check.examples.length
    ? ` · 시작 설정의 이미지 ${check.examples.length.toLocaleString()}개 중 ${(check.examples.length - check.examplesMissing.length).toLocaleString()}개`
    : '';
  if (found.urls.length)
    return `답글의 주소 ${found.urls.length.toLocaleString()}개 중 ${check.reproduced.toLocaleString()}개를 만듭니다 · 이미지 ${check.count.toLocaleString()}장 · 답글에 없는 주소 ${check.extra.length.toLocaleString()}개${examples}`;
  return `답글의 규칙으로 만든 초안입니다 · 이미지 ${check.count.toLocaleString()}장${examples}. 나머지 이미지가 있는지는 미리보기에서 확인하세요.`;
}

export function DraftScreen(props: {
  chatId: string;
  storyId: string;
  ai: Ai;
  get: CrackGet;
  store: Store;
  navigation: Navigation;
}) {
  const { Button, Typo } = crack();
  const { ai, store } = props;
  const [read, setRead] = useState<Read>({ state: 'reading' });
  const [attempt, setAttempt] = useState<Attempt>({ state: 'none' });
  const running = useRef<Run | null>(null);
  useEffect(() => () => running.current?.request.abort(), []);
  const [reads, setReads] = useState(0);
  const [, setTick] = useState(0);
  const redraw = () => setTick((tick) => tick + 1);
  useEffect(() => ai.onChange(redraw), []);
  // The picker shows the stored choice once it is read, and 만들기 waits for it.
  const [settled, setSettled] = useState(false);
  useEffect(() => {
    let showing = true;
    void store.settingsLoaded.then(() => showing && setSettled(true));
    return () => {
      showing = false;
    };
  }, []);
  useEffect(() => {
    let showing = true;
    setRead({ state: 'reading' });
    Promise.all([
      readAuthorReplies(props.get, props.storyId),
      readStoryInfo(props.get, props.storyId).catch((error: unknown) => errorMessage(error)),
    ]).then(
      ([found, story]) => showing && setRead({ state: 'read', found, story }),
      (error: unknown) => showing && setRead({ state: 'failed', reason: errorMessage(error) }),
    );
    return () => {
      showing = false;
    };
  }, [reads]);

  const found = read.state === 'read' ? read.found : null;
  const story = read.state === 'read' && typeof read.story !== 'string' ? read.story : null;
  const settings = store.ai();

  async function draft(replies: AuthorReplies) {
    const chosen = ai.resolve('generate', draftChoice(store.ai()));
    if (!chosen.ok) return setAttempt({ state: 'failed', reason: chosen.reason });
    const request = new AbortController();
    const { signal } = request;
    const stopped = () => signal.aborted;
    const run: Run = { request };
    running.current = run;
    const progress = { drafts: 0, pages: 0 };
    const report = () => {
      if (!stopped()) setAttempt({ state: 'asking', ...progress });
    };
    report();
    const asked = {
      credential: chosen.connection.id,
      model: store.ai().model || undefined,
      reasoning: store.ai().reasoning,
      reasoningBudget: store.ai().reasoningBudget,
      maxRetries: 1,
      signal,
      feature: DRAFT_FEATURE,
    };
    const ran = await ai.agent(draftPrompt(replies.replies, replies.urls, story, true), {
      ...asked,
      tools: draftTools(
        replies,
        story,
        props.get,
        (check) => {
          if (stopped()) return;
          run.check = check;
          progress.drafts++;
          report();
        },
        (pages) => {
          progress.pages += pages;
          report();
        },
      ),
    });
    if (stopped()) return;
    if (run.check)
      return setAttempt({
        state: 'checked',
        check: run.check,
        cut: ran.ok ? undefined : ran.error.message,
      });
    if (ran.ok)
      return setAttempt({ state: 'failed', reason: '모델이 쓸 수 있는 템플릿을 내지 않았습니다.' });
    if (ran.error.code !== 'unsupported-operation')
      return setAttempt({ state: 'failed', reason: ran.error.message });

    const answer = await ai.generate(draftPrompt(replies.replies, replies.urls, story), {
      ...asked,
      responseMimeType: 'application/json',
    });
    if (stopped()) return;
    if (!answer.ok) return setAttempt({ state: 'failed', reason: answer.error.message });
    const setup = parseDraft(answer.value.text);
    if (!setup)
      return setAttempt({ state: 'failed', reason: '모델의 답에서 템플릿을 읽지 못했습니다.' });
    const checked = checkDraft(setup, replies.urls, sourcesOf(replies.replies, story));
    setAttempt(
      checked.ok
        ? { state: 'checked', check: checked.check }
        : { state: 'failed', reason: `모델이 만든 템플릿을 쓸 수 없습니다. ${checked.reason}` },
    );
  }

  /** Stops the model, and keeps the last draft it handed in. */
  function stop() {
    const run = running.current;
    if (!run) return;
    run.request.abort();
    setAttempt(
      run.check
        ? { state: 'checked', check: run.check, cut: '사용자가 멈췄습니다.' }
        : { state: 'none' },
    );
  }

  const use = (setup: Setup) => {
    store.offerDraft(props, setup);
    props.navigation.goBack();
  };
  const asking = attempt.state === 'asking';
  const list = found && attempt.state !== 'none' && !asking ? listSetup(found.urls) : null;
  const complete =
    attempt.state === 'checked' &&
    found != null &&
    isClean(attempt.check) &&
    (found.urls.length > 0 || attempt.check.examples.length > 0);

  return (
    <ScreenPage title={AI_TITLE} navigation={props.navigation}>
      <Section title="가져올 내용">
        {read.state === 'reading' ? <Note text="제작자의 답글을 읽는 중입니다." /> : null}
        {read.state === 'failed' ? (
          <ButtonRow>
            <Note text={`답글을 읽지 못했습니다. ${read.reason}`} tone="error" />
            <Button
              label="다시 읽기"
              variant="outline"
              size="small"
              onPress={() => setReads((count) => count + 1)}
            />
          </ButtonRow>
        ) : null}
        {read.state === 'read' && !found ? (
          <Note text="이 스토리에는 제작자가 쓴 댓글이 없습니다." />
        ) : null}
        {found ? (
          <Typo size="sm" weight="medium" numberOfLines={3}>
            {`${found.comment.nickname || '제작자'} · ${found.comment.pinned ? '고정 댓글' : '좋아요 많은 댓글'}: ${found.comment.content}`}
          </Typo>
        ) : null}
        {found ? (
          <Note
            text={`제작자 답글 ${found.replies.length.toLocaleString()}개 · 찾은 주소 ${found.urls.length.toLocaleString()}개${found.truncated ? ` · 답글이 많아 처음 ${REPLY_LIMIT}개만 읽었습니다` : ''}`}
          />
        ) : null}
        {found && read.state === 'read' ? (
          <Note
            text={
              typeof read.story === 'string'
                ? `스토리 정보를 읽지 못해 답글만 보냅니다. ${read.story}`
                : storyRead(read.story)
            }
          />
        ) : null}
      </Section>
      {found && found.replies.length ? (
        <Section title="보낼 곳">
          <ai.AiModelPicker
            operation="generate"
            selection={{
              connection: draftChoice(settings),
              model: settings.model,
              reasoning: settings.reasoning,
              reasoningBudget: settings.reasoningBudget,
            }}
            labels={{ connection: '사용할 연결', model: '모델', defaultModel: '기본 모델' }}
            consequence="그동안은 템플릿을 직접 입력해야 합니다."
            onChange={(selection, connection) => {
              store.setAi({
                credential:
                  selection.connection.kind === 'explicit' && connection
                    ? connection.id
                    : settings.credential,
                model: selection.model,
                reasoning: selection.reasoning ?? settings.reasoning,
                reasoningBudget: selection.reasoningBudget ?? settings.reasoningBudget,
              });
              redraw();
            }}
          />
          <Note
            text={`제작자의 답글과 거기서 찾은 주소를 보냅니다. ${story ? 'AI가 필요하다고 판단하면 스토리 소개·시작 설정·위키도 읽어 보내며, 도구를 쓸 수 없는 연결에는 처음부터 보냅니다. ' : ''}AI는 초안을 답글의 주소와 대조한 결과를 보고 고치며, 끝낼 때까지 여러 번 요청할 수 있습니다. 채팅 내용은 보내지 않습니다. 연결은 ${SETTINGS_PLACE}에서 등록합니다.`}
          />
          <ButtonRow>
            <Button
              label={attempt.state === 'none' || asking ? '만들기' : '다시 만들기'}
              variant={attempt.state === 'checked' ? 'outline' : 'primary'}
              size="default"
              flex={1}
              loading={asking}
              disabled={!settled}
              onPress={() => void draft(found)}
            />
            {asking ? (
              <Button label="멈추기" variant="outline" size="default" onPress={stop} />
            ) : null}
          </ButtonRow>
          {attempt.state === 'asking' && (attempt.drafts || attempt.pages) ? (
            <Note
              text={[
                attempt.drafts && `초안 ${attempt.drafts.toLocaleString()}개 확인`,
                attempt.pages && `위키 문서 ${attempt.pages.toLocaleString()}개 읽음`,
              ]
                .filter(Boolean)
                .join(' · ')}
            />
          ) : null}
        </Section>
      ) : null}
      {found && (attempt.state === 'checked' || attempt.state === 'failed') ? (
        <Section title="결과">
          {attempt.state === 'failed' ? <Note text={attempt.reason} tone="error" /> : null}
          {attempt.state === 'checked' && attempt.cut ? (
            <Note
              text={`AI가 끝까지 다듬지 못해 마지막 초안을 보여줍니다. ${attempt.cut}`}
              tone="error"
            />
          ) : null}
          {attempt.state === 'checked' ? (
            <Typo size="sm" weight="medium">
              {attempt.check.setup.template}
            </Typo>
          ) : null}
          {attempt.state === 'checked' ? (
            <Note text={summary(attempt.check, found)} tone={complete ? 'ok' : undefined} />
          ) : null}
          {attempt.state === 'checked' && attempt.check.unsourced.length ? (
            <Note
              text={`답글과 스토리 정보에 없는 값: ${attempt.check.unsourced.join(', ')}. 모델이 지어낸 값일 수 있습니다.`}
              tone="error"
            />
          ) : null}
          {attempt.state === 'checked' && attempt.check.spaced.length ? (
            <Note
              text={`시작 설정의 주소와 달리 띄어쓰기가 있는 값: ${attempt.check.spaced.join(', ')}. 이름을 다르게 줄여 쓰는 주소일 수 있습니다.`}
              tone="error"
            />
          ) : null}
          {attempt.state === 'checked' ? (
            <Addresses title="빠진 주소" urls={attempt.check.missing} />
          ) : null}
          {attempt.state === 'checked' ? (
            <Addresses
              title="시작 설정에 있지만 만들지 않는 주소"
              urls={attempt.check.examplesMissing}
            />
          ) : null}
          {attempt.state === 'checked' && found.urls.length ? (
            <Addresses title="답글에 없는 주소" urls={attempt.check.extra} />
          ) : null}
          <ButtonRow>
            {list && !complete ? (
              <Button
                label="목록으로 사용"
                variant="outline"
                size="default"
                onPress={() => use(list)}
              />
            ) : null}
            {attempt.state === 'checked' ? (
              <Button
                label="편집기에서 열기"
                size="default"
                flex={1}
                onPress={() => use(attempt.check.setup)}
              />
            ) : null}
          </ButtonRow>
          {list && !complete ? (
            <Note text="목록으로 사용: 답글에서 찾은 주소를 규칙 없이 그대로 목록으로 만듭니다." />
          ) : null}
        </Section>
      ) : null}
    </ScreenPage>
  );
}
