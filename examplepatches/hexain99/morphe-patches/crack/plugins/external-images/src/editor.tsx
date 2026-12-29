// The room's template editor, which the row in a chat's settings and the one in a story's menu open: the template URL, one card
// per placeholder with its name, how its values are read, the values, and its role in the gallery,
// what the setup makes, and the switch 스포일러 방지, one choice for every room's gallery. Nothing is
// asked of an image host here: 미리보기 saves the setup for the room and opens the gallery.
import { crack, showToast } from '../../lib/crack.ts';
import { errorMessage } from '../../lib/util.ts';
import { ButtonRow, LinkRow, Note, Section, SelectRow, TextRow } from '../../lib/kit.tsx';
import { h, useEffect, useState, useSyncExternalStore } from '../../lib/react.ts';
import { ScreenPage, useVisits } from '../../lib/screen.tsx';
import type { Navigation } from '../../lib/screen.tsx';
import type { GalleryRoom, Store } from './store.ts';
import {
  addParam,
  expand,
  importSiranLink,
  renameParam,
  renameProblem,
  withTemplate,
} from './template.ts';
import type { Param, ParamRole, ParamType, Setup } from './template.ts';

export const TITLE = '외부 이미지';
export const AI_TITLE = 'AI로 템플릿 만들기';
const SPOILERS = '스포일러 방지';

const EMPTY: Setup = { template: '', params: [] };
const TYPES: Array<[string, ParamType]> = [
  ['목록', 'list'],
  ['범위', 'range'],
  ['고정값', 'fixed'],
];
const ROLES: Array<[string, ParamRole]> = [
  ['그룹으로 나누기', 'group'],
  ['그룹 안의 이미지', 'image'],
];
const PLACEHOLDERS: Record<ParamType, string> = {
  list: 'A,B=이름,s01..03',
  range: 's01..09',
  fixed: 'webp',
};

/** The most characters of a parameter's values its folded card shows. */
const SUMMARY = 40;

/** What a folded card says about its parameter: its role, or that it is fixed, and the start of its values. */
function summaryOf(param: Param): string {
  const shown = param.type === 'fixed' ? param.type : param.role;
  const kind = [...TYPES, ...ROLES].find(([, value]) => value === shown)?.[0];
  const values =
    param.values.length > SUMMARY ? `${param.values.slice(0, SUMMARY)}…` : param.values;
  return `${kind} · ${values}`;
}

/** A parameter's card, folded to its name and a summary, or its problem, until it is pressed. */
function ParamCard(props: {
  param: Param;
  problem?: string;
  /** Why the name typed cannot be used, while it cannot. */
  nameProblem?: string;
  onRename(name: string): void;
  onChange(change: Partial<Param>): void;
}) {
  const { View } = crack();
  const { param } = props;
  const [open, setOpen] = useState(false);
  const toggle = () => {
    // The box that shows a refused name goes away, so the name goes with it.
    if (open && props.nameProblem) {
      props.onRename(param.name);
    }
    setOpen(!open);
  };
  const row = (
    <LinkRow
      label={param.name}
      desc={open ? undefined : (props.problem ?? summaryOf(param))}
      tone={!open && props.problem ? 'error' : undefined}
      expanded={open}
      onPress={toggle}
    />
  );
  if (!open) {
    return (
      <View border rounded={8} ph={12} pv={8}>
        {row}
      </View>
    );
  }
  return (
    <View border rounded={8} ph={12} pt={8} pb={12} gap={12}>
      {row}
      <TextRow label="변수 이름" value={param.name} onChange={(name) => props.onRename(name)} />
      {props.nameProblem ? <Note text={props.nameProblem} tone="error" /> : null}
      <SelectRow
        label="값 형식"
        value={param.type}
        options={TYPES}
        onChange={(type) => props.onChange({ type })}
      />
      <TextRow
        label="값"
        value={param.values}
        placeholder={PLACEHOLDERS[param.type]}
        onChange={(values) => props.onChange({ values })}
      />
      {props.problem ? <Note text={props.problem} tone="error" /> : null}
      {param.type === 'fixed' ? null : (
        <SelectRow
          label="갤러리에서"
          value={param.role}
          options={ROLES}
          onChange={(role) => props.onChange({ role })}
        />
      )}
    </View>
  );
}

export function EditorScreen(props: {
  chat: GalleryRoom;
  store: Store;
  navigation: Navigation;
  openDraft(storyId: string): void;
  openGallery(): void;
}) {
  const { Button, Switch, showDialog } = crack();
  const { chat, store } = props;
  /** The setup being edited, or null until the room's saved one has been read. */
  const [setup, setSetup] = useState<Setup | null>(null);
  const [drafted, setDrafted] = useState(false);
  /** Why the room's saved setup could not be read. Nothing is edited then, so it is not replaced. */
  const [unread, setUnread] = useState<string | null>(null);
  const [reads, setReads] = useState(0);
  /** By a card's position, why the name typed in it was not taken. The card still shows that text. */
  const [badNames, setBadNames] = useState<Record<number, string>>({});
  const [busy, setBusy] = useState(false);
  const preventSpoilers = useSyncExternalStore(store.onSettingsChange, store.preventSpoilers);
  const visits = useVisits(props.navigation);
  useEffect(() => {
    let showing = true;
    setUnread(null);
    // The switch shows once the stored settings are read too.
    Promise.all([store.setup(chat), store.settingsLoaded]).then(
      ([saved]) => showing && setSetup((current) => current ?? saved ?? EMPTY),
      (error: unknown) => showing && setUnread(errorMessage(error)),
    );
    return () => {
      showing = false;
    };
  }, [reads]);
  // Back from the AI screen with a draft: it replaces what is being edited, and is not saved yet.
  useEffect(() => {
    const draft = store.takeDraft(chat);
    if (!draft) {
      return;
    }
    setSetup(draft);
    setBadNames({});
    setDrafted(true);
  }, [visits]);

  if (!setup) {
    return (
      <ScreenPage title={TITLE} navigation={props.navigation}>
        <Section>
          {unread == null ? null : (
            <ButtonRow>
              <Note text={`저장된 설정을 읽지 못했습니다. ${unread}`} tone="error" />
              <Button
                label="다시 읽기"
                variant="outline"
                size="small"
                onPress={() => setReads((count) => count + 1)}
              />
            </ButtonRow>
          )}
        </Section>
      </ScreenPage>
    );
  }

  const expansion = expand(setup);
  const problems = expansion.ok ? [] : expansion.problems;
  const editParam = (name: string, change: Partial<Param>) =>
    setSetup({
      ...setup,
      params: setup.params.map((param) => (param.name === name ? { ...param, ...change } : param)),
    });
  const rename = (at: number, from: string, name: string) => {
    const problem = renameProblem(setup, from, name);
    setBadNames((names) => {
      const others = Object.fromEntries(
        Object.entries(names).filter(([key]) => key !== String(at)),
      );
      return problem ? { ...others, [at]: problem } : others;
    });
    if (!problem) {
      setSetup(renameParam(setup, from, name));
    }
  };
  const editTemplate = (text: string) => {
    const next = importSiranLink(text) ?? withTemplate(setup, text);
    // A refused name goes away once its card is another parameter's.
    setBadNames((names) =>
      Object.fromEntries(
        Object.entries(names).filter(
          ([at]) => next.params[Number(at)]?.name === setup.params[Number(at)].name,
        ),
      ),
    );
    setSetup(next);
  };
  const namesOk = setup.params.every((_, at) => !badNames[at]);
  const storyId = chat.kind === 'episode' ? chat.storyId : undefined;
  /** Whose setup this is: a story chat edits its story's, which every chat of the story shows. */
  const scope = chat.storyId ? '스토리' : '채팅';

  return (
    <ScreenPage title={TITLE} navigation={props.navigation}>
      <Section title="템플릿">
        {storyId ? (
          <LinkRow
            label={AI_TITLE}
            desc="제작자의 고정 댓글(없으면 좋아요 많은 댓글)과 그 답글, 스토리 정보에서 이미지 주소 규칙을 찾습니다."
            onPress={() => props.openDraft(storyId)}
          />
        ) : null}
        <TextRow
          label="템플릿 URL"
          desc="한 줄에 URL을 하나씩 입력하세요. {이름}이 같은 변수는 값을 공유합니다."
          multiline
          value={setup.template}
          placeholder="https://…/{캐릭터}_{컷}.webp"
          onChange={editTemplate}
        />
        <ButtonRow>
          <Button
            label="변수 추가"
            variant="outline"
            size="small"
            onPress={() => setSetup(addParam(setup))}
          />
        </ButtonRow>
      </Section>
      {setup.params.length ? (
        <Section title="변수">
          {drafted ? <Note text="초안입니다. 아직 저장되지 않았습니다." /> : null}
          {setup.params.map((param, at) => (
            // By position, so a card keeps its text boxes while its parameter is renamed.
            <ParamCard
              key={at}
              param={param}
              problem={problems.find((problem) => problem.param === param.name)?.message}
              nameProblem={badNames[at]}
              onRename={(name) => rename(at, param.name, name)}
              onChange={(change) => editParam(param.name, change)}
            />
          ))}
        </Section>
      ) : null}
      <Section title="갤러리">
        <Switch
          label={SPOILERS}
          description="채팅에 나오지 않은 이미지를 흐리게 표시합니다. 모든 채팅에 적용됩니다."
          value={preventSpoilers}
          onValueChange={(on) => store.setPreventSpoilers(on)}
        />
      </Section>
      <Section title="확인">
        {expansion.ok ? (
          <Note
            text={`이미지 ${expansion.gallery.count.toLocaleString()}장 · 그룹 ${expansion.gallery.groups.length.toLocaleString()}개 · ${expansion.gallery.host}`}
            tone="ok"
          />
        ) : (
          problems
            .filter((problem) => !problem.param)
            .map((problem) => (
              <Note
                key={problem.message}
                text={problem.message}
                tone={setup.template.trim() ? 'error' : undefined}
              />
            ))
        )}
        <Note text="미리보기를 누르기 전에는 이미지를 불러오지 않습니다. 이미지는 위 주소의 서버에서 받습니다." />
        <ButtonRow>
          <Button
            label="초기화"
            variant="outline"
            size="default"
            onPress={() => {
              void showDialog({
                title: `이 ${scope}의 외부 이미지 설정을 지울까요?`,
                description: '크랙이 받아 둔 이미지는 그대로 둡니다.',
                size: 'small',
                primaryLabel: '초기화',
                secondaryLabel: '취소',
              }).then((answer) => {
                if (answer !== 'primary') {
                  return;
                }
                return store.clear(chat).then(
                  () => {
                    setSetup(EMPTY);
                    setBadNames({});
                    setDrafted(false);
                    showToast(`이 ${scope}의 외부 이미지 설정을 지웠습니다`, 'ok');
                  },
                  (error: unknown) =>
                    showToast(`설정을 지우지 못했습니다 — ${errorMessage(error)}`, 'error'),
                );
              });
            }}
          />
          <Button
            label="미리보기"
            size="default"
            flex={1}
            disabled={!expansion.ok || !namesOk}
            loading={busy}
            onPress={() => {
              setBusy(true);
              store
                .save(chat, { ...setup, template: setup.template.trim() })
                .then(
                  () => {
                    setDrafted(false);
                    props.openGallery();
                  },
                  (error: unknown) =>
                    showToast(`설정을 저장하지 못했습니다 — ${errorMessage(error)}`, 'error'),
                )
                .finally(() => setBusy(false));
            }}
          />
        </ButtonRow>
      </Section>
    </ScreenPage>
  );
}
