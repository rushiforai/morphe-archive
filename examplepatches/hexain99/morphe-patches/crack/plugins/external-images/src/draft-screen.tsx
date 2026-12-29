// "AI로 템플릿 만들기": reads the story author's pinned (or most liked) comment, their replies to it, and the
// story's description, openings, and wiki main page, shows what was found and which connection
// would get it, and only when the user asks sends them to a writing model. The model drafts with
// tools (agent.ts): it sees the check of each draft against the notes' and the openings'
// addresses and corrects it, until it is done or the user stops it or leaves. The last draft goes
// to the editor unsaved. A connection that cannot call tools cannot draft.
import { SETTINGS_PLACE } from '../../ai/src/api.ts';
import type { Ai, AiFeatureRef } from '../../ai/src/api.ts';
import { crack } from '../../lib/crack.ts';
import { ButtonRow, Note, Section, TextRow } from '../../lib/kit.tsx';
import { h, useEffect, useRef, useState } from '../../lib/react.ts';
import { ScreenPage } from '../../lib/screen.tsx';
import type { Navigation } from '../../lib/screen.tsx';
import { errorMessage } from '../../lib/util.ts';
import { draftTools } from './agent.ts';
import { readAuthorNotes, REPLY_LIMIT } from './comments.ts';
import type { AuthorNotes, CrackGet } from './comments.ts';
import { draftPrompt, isClean, linkedDraft, listSetup } from './draft.ts';
import type { DraftCheck } from './draft.ts';
import { AI_TITLE } from './editor.tsx';
import { readStoryInfo } from './story.ts';
import type { StoryInfo } from './story.ts';
import { draftChoice } from './store.ts';
import type { Store } from './store.ts';
import type { Setup } from './template.ts';

export const PLUGIN = { id: 'external-images', name: '외부 이미지' };
export const DRAFT_FEATURE: AiFeatureRef = { plugin: PLUGIN.id, feature: 'draft' };

type Read =
  | { state: 'reading' }
  | { state: 'failed'; reason: string }
  /**
   * `found` is null for a story without a comment of its author's, and `story` is why the
   * story's pages could not be read when they could not.
   */
  | { state: 'read'; found: AuthorNotes | null; story: StoryInfo | string };

type Attempt =
  | { state: 'none' }
  /** How many drafts the model handed in so far, wiki pages it read, and image addresses it probed. */
  | { state: 'asking'; drafts: number; pages: number; images: number }
  | { state: 'failed'; reason: string }
  | Checked;

interface Checked {
  state: 'checked';
  check: DraftCheck;
  /** Why the model did not finish with the draft, or gave no other after it, when it did not. */
  cut?: string;
}

/** A run of the model, with the last draft it handed in, and the result that showed when it started. */
interface Run {
  before?: Checked;
  request: { readonly signal: { readonly aborted: boolean }; abort(): void };
  check?: DraftCheck;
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

/** What the draft makes, or the values it lacks. */
function summary(check: DraftCheck, found: AuthorNotes): string {
  if (check.unfilled.length) {
    return `댓글과 스토리 정보에 값이 없는 변수: ${check.unfilled.join(', ')}. 편집기에서 값을 입력해야 이미지를 볼 수 있습니다.`;
  }
  const source = found.urls.length ? '주소로' : '규칙으로';
  return `댓글의 ${source} 만든 초안입니다 · 이미지 ${check.count.toLocaleString()}장. 이미지가 있는지는 미리보기에서 확인하세요.`;
}

export function DraftScreen(props: {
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
  useEffect(() => store.onSettingsChange(redraw), []);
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
      readAuthorNotes(props.get, props.storyId),
      readStoryInfo(props.get, props.storyId).catch((error: unknown) => errorMessage(error)),
    ]).then(
      ([found, story]) => {
        if (!showing) {
          return;
        }
        setRead({ state: 'read', found, story });
        const check = found && linkedDraft(found, typeof story === 'string' ? null : story);
        if (check) {
          setAttempt({ state: 'checked', check });
        }
      },
      (error: unknown) => showing && setRead({ state: 'failed', reason: errorMessage(error) }),
    );
    return () => {
      showing = false;
    };
  }, [reads]);

  const found = read.state === 'read' ? read.found : null;
  const story = read.state === 'read' && typeof read.story !== 'string' ? read.story : null;
  const settings = store.ai();

  async function draft(notes: AuthorNotes) {
    const before = attempt.state === 'checked' ? attempt : undefined;
    const failed = (reason: string) =>
      setAttempt(before ? { ...before, cut: reason } : { state: 'failed', reason });
    const chosen = ai.resolve('generate', draftChoice(store.ai()));
    if (!chosen.ok) {
      return failed(chosen.reason);
    }
    const { instructions } = store.ai();
    const request = new AbortController();
    const { signal } = request;
    const stopped = () => signal.aborted;
    const run: Run = { request, before };
    running.current = run;
    const progress = { drafts: 0, pages: 0, images: 0 };
    const report = () => {
      if (!stopped()) {
        setAttempt({ state: 'asking', ...progress });
      }
    };
    report();
    const ran = await ai.agent(draftPrompt(notes, story, instructions), {
      credential: chosen.connection.id,
      model: store.ai().model || undefined,
      reasoning: store.ai().reasoning,
      reasoningBudget: store.ai().reasoningBudget,
      maxRetries: 1,
      signal,
      feature: DRAFT_FEATURE,
      tools: draftTools(
        notes,
        story,
        instructions,
        props.get,
        signal,
        (check) => {
          if (stopped()) {
            return;
          }
          run.check = check;
          progress.drafts++;
          report();
        },
        (pages) => {
          progress.pages += pages;
          report();
        },
        (images) => {
          progress.images += images;
          report();
        },
      ),
    });
    if (stopped()) {
      return;
    }
    if (run.check) {
      return setAttempt({
        state: 'checked',
        check: run.check,
        cut: ran.ok ? undefined : ran.error.message,
      });
    }
    failed(ran.ok ? '모델이 쓸 수 있는 템플릿을 내지 않았습니다.' : ran.error.message);
  }

  /** Stops the model, and keeps the last draft it handed in, or else the result from before it. */
  function stop() {
    const run = running.current;
    if (!run) {
      return;
    }
    run.request.abort();
    setAttempt(
      run.check
        ? { state: 'checked', check: run.check, cut: '사용자가 멈췄습니다.' }
        : (run.before ?? { state: 'none' }),
    );
  }

  const use = (setup: Setup) => {
    store.offerDraft({ storyId: props.storyId }, setup);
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
        {read.state === 'reading' ? <Note text="제작자의 댓글을 읽는 중입니다." /> : null}
        {read.state === 'failed' ? (
          <ButtonRow>
            <Note text={`댓글을 읽지 못했습니다. ${read.reason}`} tone="error" />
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
                ? `스토리 정보를 읽지 못해 댓글만 보냅니다. ${read.story}`
                : storyRead(read.story)
            }
          />
        ) : null}
      </Section>
      {found ? (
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
            onChange={(selection, connection) =>
              store.setAi({
                credential:
                  selection.connection.kind === 'explicit' && connection
                    ? connection.id
                    : settings.credential,
                model: selection.model,
                reasoning: selection.reasoning ?? settings.reasoning,
                reasoningBudget: selection.reasoningBudget ?? settings.reasoningBudget,
              })
            }
          />
          <TextRow
            label="덧붙일 지시"
            desc="모든 스토리에서 템플릿을 만들 때 AI가 따릅니다."
            multiline
            disabled={!settled}
            value={settings.instructions}
            placeholder="예: 캐릭터 이름은 한글로 표시하고 배경 이미지는 빼 줘"
            onChange={(instructions) => store.setAi({ instructions })}
          />
          <Note
            text={`제작자의 댓글과 답글, 거기서 찾은 주소, 덧붙인 지시를 보냅니다. ${story ? 'AI가 필요하다고 판단하면 스토리 소개·시작 설정·위키도 읽어 보냅니다. ' : ''}AI는 초안을 댓글의 주소와 대조하고, 제작자의 글에 나온 이미지 서버에 일부 주소의 이미지가 있는지 물어본 결과를 보고 고치며, 끝낼 때까지 여러 번 요청할 수 있습니다. 채팅 내용은 보내지 않습니다. 연결은 ${SETTINGS_PLACE}에서 등록합니다.`}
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
          {attempt.state === 'asking' && (attempt.drafts || attempt.pages || attempt.images) ? (
            <Note
              text={[
                attempt.drafts && `초안 ${attempt.drafts.toLocaleString()}개 확인`,
                attempt.pages && `위키 문서 ${attempt.pages.toLocaleString()}개 읽음`,
                attempt.images && `이미지 주소 ${attempt.images.toLocaleString()}개 확인`,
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
              text={`댓글과 스토리 정보에 없는 값: ${attempt.check.unsourced.join(', ')}. 모델이 지어낸 값일 수 있습니다.`}
              tone="error"
            />
          ) : null}
          {attempt.state === 'checked' && attempt.check.spaced.length ? (
            <Note
              text={`시작 설정의 주소와 달리 띄어쓰기가 있는 값: ${attempt.check.spaced.join(', ')}. 이름을 다르게 줄여 쓰는 주소일 수 있습니다.`}
              tone="error"
            />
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
            <Note text="목록으로 사용: 댓글에서 찾은 주소를 규칙 없이 그대로 목록으로 만듭니다." />
          ) : null}
        </Section>
      ) : null}
    </ScreenPage>
  );
}
