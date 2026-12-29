// The plugin's screens, opened from a row in a story chat's settings: the switch and what goes with a message, the story's wiki on the device with
// its pages, and a preview of what a message would be given.
import { master as bookOpen } from '@master/icons/data/native/24/sharp/book-open';
import { registerChatSettingRow, STORY_ADVANCED_SETTINGS_TITLE } from '../../lib/chat-screen.ts';
import { crack, findCopy, masterIcon, showToast } from '../../lib/crack.ts';
import {
  ButtonRow,
  ItemRow,
  LinkRow,
  Note,
  NumberRow,
  Section,
  SelectRow,
  TextRow,
} from '../../lib/kit.tsx';
import type { Room } from '../../chat/src/api.ts';
import { Fragment, h, useEffect, useState } from '../../lib/react.ts';
import type { Node } from '../../lib/react.ts';
import { defineScreen, ScreenPage } from '../../lib/screen.tsx';
import type { ScreenProps } from '../../lib/screen.tsx';
import type { SettingsStore } from '../../lib/settings.ts';
import { errorMessage, formatCount } from '../../lib/util.ts';
import type { Injector } from './injector.ts';
import type { Library, Shelf } from './library.ts';
import { lettersOf, mentions, RULE } from './select.ts';
import type { Selection } from './select.ts';
import {
  BUDGET,
  choiceOf,
  ownRule,
  readSettings,
  RECENT,
  RULE_MAX,
  ruleProblem,
} from './settings.ts';
import type { ChatChoice, Settings } from './settings.ts';
import type { Doc } from './wiki.ts';

const TITLE = '위키 인덱스';
const SWITCH = '이 채팅에서 위키 넣기';
const ABOUT =
  '메시지를 보내기 직전에 크랙 서버의 직전 답변 뒤에 위키를 잠시 붙이고, 답변이 시작되면 지웁니다. 그 사이에는 붙인 내용이 답변에 보일 수 있습니다. 다시 생성과 자동 진행에는 넣지 않습니다.';
/** The most pages listed at once. */
const LISTED = 100;
const RowIcon = masterIcon(bookOpen);

export interface UiDeps {
  library: Library;
  injector: Injector;
  settings: SettingsStore<Settings>;
  warn: (message: string) => void;
}

async function confirmed(title: string, description: string, primaryLabel: string) {
  const answer = await crack().showDialog({
    title,
    description,
    primaryLabel,
    secondaryLabel: '취소',
  });
  return answer === 'primary';
}

/** How a page reads in a list. */
const aboutDoc = (doc: Doc): string =>
  [doc.main ? '본문' : '', lettersOf(doc.content), doc.spoiler ? '스포일러 문서' : '']
    .filter(Boolean)
    .join(' · ');

function aboutWork({ work, stored, reading }: Shelf): string {
  if (reading) {
    return `문서 읽는 중 · ${reading.done} / ${reading.total}`;
  }
  if (!work) {
    return stored
      ? '저장본이 있지만 지금은 쓰지 않습니다.'
      : '본문과 연결된 하위 문서를 읽어 이 기기에 저장합니다.';
  }
  const at = new Date(work.at);
  const letters = work.docs.reduce((sum, doc) => sum + Array.from(doc.content).length, 0);
  return [
    `문서 ${formatCount(work.docs.length)}개`,
    `${formatCount(letters)}자`,
    `${at.getMonth() + 1}월 ${at.getDate()}일에 읽음`,
    work.foreign ? `다른 작품 ${work.foreign}개 제외` : '',
  ]
    .filter(Boolean)
    .join(' · ');
}

/** Adds the screens and the row that opens them. Returns the undo. */
export function installUi(deps: UiDeps): () => void {
  const { library, injector, settings } = deps;
  const choose = (chatId: string, change: Partial<ChatChoice>) =>
    settings.change((before) => ({
      ...before,
      chats: { ...before.chats, [chatId]: { ...choiceOf(before, chatId), ...change } },
    }));

  /** A hook: draws the screen again when anything it shows changes. */
  function useChanges(): void {
    const [, setTick] = useState(0);
    useEffect(() => {
      const refresh = () => setTick((tick) => tick + 1);
      const stops = [
        library.onChange(refresh),
        injector.onChange(refresh),
        settings.subscribe(refresh),
      ];
      return () => stops.forEach((stop) => stop());
    }, []);
  }

  /** Runs what a button does. What fails is told in a toast. */
  const run = (work: () => Promise<unknown>) => () =>
    void work().catch((error: unknown) => {
      deps.warn(errorMessage(error));
      showToast(`하지 못했습니다 — ${errorMessage(error)}`, 'error');
    });

  function WikiSection({ story, room }: { story: string; room: Room }) {
    const { Button } = crack();
    const shelf = library.shelf(story);
    const { work, stored, reading, note, bad } = shelf;
    return (
      <Section title="작품 위키">
        <ItemRow
          label={work?.name ?? (stored ? '저장된 위키' : '저장된 위키 없음')}
          desc={aboutWork(shelf)}
        />
        {note ? <Note text={note} tone={bad ? 'error' : undefined} /> : null}
        <ButtonRow>
          {reading ? (
            <Button
              label="중단"
              variant="outline"
              size="default"
              onPress={() => library.cancel(story)}
            />
          ) : (
            <Button
              label={work || stored ? '새로고침' : '불러오기'}
              variant={work ? 'outline' : 'primary'}
              size="default"
              onPress={run(() => library.load(story, room.chatId))}
            />
          )}
          {work?.errors.length && !reading ? (
            <Button
              label="누락 재시도"
              variant="outline"
              size="default"
              onPress={run(() => library.load(story, room.chatId, true))}
            />
          ) : null}
          {stored && !reading ? (
            <Button
              label="저장본 삭제"
              variant="outline"
              size="default"
              onPress={run(async () => {
                if (
                  await confirmed(
                    '저장한 위키를 지울까요?',
                    '이 작품의 모든 채팅에서 위키를 넣지 않게 됩니다. 내 지침은 남습니다.',
                    '지우기',
                  )
                ) {
                  await library.remove(story);
                }
              })}
            />
          ) : null}
        </ButtonRow>
        {work ? (
          <Fragment>
            <LinkRow label="문서 목록" onPress={() => documents.open({ story })} />
            <LinkRow label="미리보기" onPress={() => preview.open({ room })} />
          </Fragment>
        ) : null}
      </Section>
    );
  }

  function AmountSection({ chatId }: { chatId: string }) {
    const { Switch } = crack();
    const current = settings.get();
    const choice = choiceOf(current, chatId);
    const edit = (change: Partial<Settings>) =>
      settings.change((before) => readSettings({ ...before, ...change }));
    return (
      <Section title="넣는 방식">
        <SelectRow
          label="이 채팅에 넣을 내용"
          desc={
            choice.mode === 'auto'
              ? '보낼 메시지와 최근 대화에 나온 말로 관련 대목을 최대 6개 고릅니다. 없으면 위키 없이 보냅니다.'
              : '스포일러까지 위키 전체를 메시지마다 넣습니다. 답변 하나는 원문을 포함해 8,000자까지입니다.'
          }
          value={choice.mode}
          options={[
            ['자동 선별', 'auto'],
            ['위키 전체', 'full'],
          ]}
          onChange={(mode) => {
            if (mode === 'auto') {
              choose(chatId, { mode });
              return;
            }
            void confirmed(
              '위키 전체를 넣을까요?',
              '스포일러로 표시된 내용까지 위키 전체를 메시지마다 AI에게 보냅니다. 스포일러가 답변에 나올 수 있습니다.',
              '전체 넣기',
            ).then((yes) => {
              if (yes) {
                choose(chatId, { mode });
              }
            });
          }}
        />
        {choice.mode === 'auto' ? (
          <Fragment>
            <Switch
              label="스포일러 포함"
              description="스포일러로 표시된 내용도 고릅니다."
              value={choice.spoilers}
              onValueChange={(spoilers) => choose(chatId, { spoilers })}
            />
            <NumberRow
              label="추가 분량 상한 (자)"
              value={current.budget}
              min={BUDGET.min}
              max={BUDGET.max}
              onChange={(budget) => edit({ budget })}
            />
            <NumberRow
              label="최근 대화 참조 (개)"
              value={current.recent}
              min={RECENT.min}
              max={RECENT.max}
              onChange={(recent) => edit({ recent })}
            />
            <Note text="분량(지침 포함 400~8,000자)과 참조 개수(0~20개)는 모든 채팅에 적용됩니다." />
          </Fragment>
        ) : (
          <Switch
            label="여러 답변에 나눠 넣기"
            description="한 답변에 안 들어가면 최근 답변 최대 6개에 나눕니다."
            value={choice.spread}
            onValueChange={(spread) => choose(chatId, { spread })}
          />
        )}
      </Section>
    );
  }

  function RuleSection({ story, chatId }: { story: string; chatId: string }) {
    const { Button, Switch } = crack();
    const current = settings.get();
    const rule = ownRule(current, story);
    const problem = ruleProblem(current, story, choiceOf(current, chatId).mode);
    const edit = (change: Partial<typeof rule>) =>
      settings.change((before) => ({
        ...before,
        rules: { ...before.rules, [story]: { ...ownRule(before, story), ...change } },
      }));
    return (
      <Section title="AI 참고 지침">
        <Switch
          label="내 지침 쓰기"
          description="AI가 위키를 어떻게 참고할지 이 작품에만 따로 정합니다."
          value={rule.on}
          onValueChange={(on) => edit({ on })}
        />
        {rule.on ? (
          <Fragment>
            <TextRow
              multiline
              placeholder="AI가 위키를 어떻게 활용할지 쓰세요."
              value={rule.text}
              onChange={(text) => edit({ text: text.slice(0, RULE_MAX) })}
            />
            <Note text={`${formatCount(rule.text.length)} / ${formatCount(RULE_MAX)}자`} />
            {rule.text === RULE ? null : (
              <ButtonRow>
                <Button
                  label="기본 지침으로 되돌리기"
                  variant="outline"
                  size="default"
                  onPress={run(async () => {
                    if (
                      await confirmed('내 지침을 되돌릴까요?', '쓴 내용이 지워집니다.', '되돌리기')
                    ) {
                      edit({ text: RULE });
                    }
                  })}
                />
              </ButtonRow>
            )}
          </Fragment>
        ) : (
          <Note text={RULE} />
        )}
        {problem ? <Note text={problem} tone="error" /> : null}
      </Section>
    );
  }

  function SettingsScreen({ navigation, route }: ScreenProps<{ room: Room }>): Node {
    const { room } = route.params;
    const { chatId } = room;
    const { Switch } = crack();
    useChanges();
    const [story, setStory] = useState('');
    const [problem, setProblem] = useState('');
    useEffect(() => {
      injector.storyOf(chatId).then(
        (found) => {
          setStory(found);
          void library.open(found);
        },
        (error: unknown) => {
          deps.warn(errorMessage(error));
          setProblem('작품 정보를 불러오지 못했습니다. 화면을 다시 열어 주세요.');
        },
      );
    }, []);
    const last = injector.last(chatId);
    return (
      <ScreenPage title={TITLE} navigation={navigation}>
        <Section>
          <Switch
            label={SWITCH}
            value={choiceOf(settings.get(), chatId).on}
            onValueChange={(on) => choose(chatId, { on })}
          />
          <Note text={ABOUT} />
          {last ? (
            <Note text={`직전 전송 · ${last.text}`} tone={last.bad ? 'error' : undefined} />
          ) : null}
          {problem ? <Note text={problem} tone="error" /> : null}
        </Section>
        {story ? <WikiSection story={story} room={room} /> : null}
        <AmountSection chatId={chatId} />
        {story ? <RuleSection story={story} chatId={chatId} /> : null}
      </ScreenPage>
    );
  }

  function DocumentsScreen({ navigation, route }: ScreenProps<{ story: string }>): Node {
    const { InputBar } = crack();
    const { story } = route.params;
    useChanges();
    const [query, setQuery] = useState('');
    const work = library.shelf(story).work;
    const found = (work?.docs ?? []).filter((doc) => !query.trim() || mentions(doc, query));
    return (
      <ScreenPage title="문서 목록" navigation={navigation}>
        <Section>
          <InputBar value={query} onChangeText={setQuery} placeholder="제목 또는 본문 검색" />
          {found.slice(0, LISTED).map((doc) => (
            <LinkRow
              key={doc.id}
              label={doc.title}
              desc={aboutDoc(doc)}
              onPress={() => page.open({ doc })}
            />
          ))}
          {found.length ? null : <Note text="문서가 없습니다." />}
          {found.length > LISTED ? (
            <Note
              text={`${formatCount(found.length - LISTED)}개 더 있습니다. 검색해 좁혀 보세요.`}
            />
          ) : null}
        </Section>
        {work?.errors.length ? (
          <Section title="읽지 못한 문서">
            {work.errors.map(({ id, reason }) => (
              <ItemRow key={id} label={id} desc={reason} tone="error" />
            ))}
          </Section>
        ) : null}
      </ScreenPage>
    );
  }

  function DocumentScreen({ navigation, route }: ScreenProps<{ doc: Doc }>): Node {
    const { Button, Typo } = crack();
    const { doc } = route.params;
    const [shown, setShown] = useState(!doc.spoiler && !/<spoiler\b/i.test(doc.content));
    return (
      <ScreenPage title={doc.title} navigation={navigation}>
        <Section>
          <Note text={aboutDoc(doc)} />
          {shown ? (
            <Typo size="sm">{doc.content}</Typo>
          ) : (
            <Fragment>
              <Note text="스포일러가 있는 문서입니다." tone="error" />
              <ButtonRow>
                <Button
                  label="원문 보기"
                  variant="outline"
                  size="default"
                  onPress={() => setShown(true)}
                />
              </ButtonRow>
            </Fragment>
          )}
        </Section>
      </ScreenPage>
    );
  }

  function Given({ title, selection }: { title: string; selection: Selection }) {
    const { Button, Typo } = crack();
    const { extra, chosen } = selection;
    const copy = findCopy();
    return (
      <Section title={title}>
        <Note
          text={
            extra
              ? `${chosen.length ? `${chosen.length}개 대목` : '전체'} · ${lettersOf(extra)}`
              : '넣을 대목 없음'
          }
        />
        {chosen.map(({ label, source, words }, at) => (
          <ItemRow key={at} label={label} desc={`${source} · ${words}`} />
        ))}
        {extra ? <Typo size="xs">{extra.trim()}</Typo> : null}
        {extra && copy ? (
          <ButtonRow>
            <Button
              label="복사"
              variant="outline"
              size="default"
              onPress={() => {
                copy(extra.trim());
                showToast('참고문을 복사했습니다', 'ok');
              }}
            />
          </ButtonRow>
        ) : null}
      </Section>
    );
  }

  function PreviewScreen({ navigation, route }: ScreenProps<{ room: Room }>): Node {
    const { Button } = crack();
    const { chatId } = route.params.room;
    useChanges();
    const [message, setMessage] = useState('');
    const [selection, setSelection] = useState<Selection | null>(null);
    const [working, setWorking] = useState(false);
    const last = injector.last(chatId);
    return (
      <ScreenPage title="미리보기" navigation={navigation}>
        <Section>
          <TextRow
            label="시험할 메시지"
            desc="보내지 않습니다. 비워 두면 최근 대화만으로 고릅니다. 실제 분량은 직전 답변의 남은 공간에 맞춥니다."
            multiline
            value={message}
            onChange={setMessage}
          />
          <ButtonRow>
            <Button
              label="골라 보기"
              size="default"
              loading={working}
              onPress={run(async () => {
                setWorking(true);
                try {
                  setSelection(await injector.preview(chatId, message));
                } finally {
                  setWorking(false);
                }
              })}
            />
          </ButtonRow>
        </Section>
        {selection ? <Given title="지금 보내면" selection={selection} /> : null}
        {last?.extra ? <Given title="직전 전송" selection={last} /> : null}
      </ScreenPage>
    );
  }

  const screen = defineScreen<{ room: Room }>('wiki-index/settings', SettingsScreen);
  const documents = defineScreen<{ story: string }>('wiki-index/documents', DocumentsScreen);
  const page = defineScreen<{ doc: Doc }>('wiki-index/document', DocumentScreen);
  const preview = defineScreen<{ room: Room }>('wiki-index/preview', PreviewScreen);
  const undos = [
    screen.register(),
    documents.register(),
    page.register(),
    preview.register(),
    registerChatSettingRow({
      section: TITLE,
      crackSection: () => STORY_ADVANCED_SETTINGS_TITLE,
      shows: (chat) => chat.kind === 'episode',
      title: TITLE,
      icon: RowIcon,
      onPress: ({ chatId, kind }) => screen.open({ room: { chatId, kind } }),
    }),
  ];
  return () => undos.forEach((undo) => undo());
}
