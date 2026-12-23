// 로어 관리 > 목록: the stored entries of the packs that are on for the chat, by pack, and switches
// entries on and off for the chat.
import { embeddingState, entryEditText, removeEntry, saveEditedEntry } from '../../lore/library.ts';
import { buildEmbeddingOpts } from '../../providers/embed.ts';
import { apiMissingReason } from '../../providers/generate.ts';
import { chatKeyOf } from '../../types.ts';
import type { LoreEntry } from '../../types.ts';
import { errorMessage } from '../../../../lib/util.ts';
import { crack } from '../../../../lib/crack.ts';
import { ButtonRow, LinkRow, Note, Section, TextRow } from '../../../../lib/kit.tsx';
import { Fragment, h, useState } from '../../../../lib/react.ts';
import type { Screen, Ui } from '../ui.ts';
import { entryHistoryScreen } from './entry-history.tsx';

const EMBEDDING_LABELS = { ready: '준비됨', stale: '갱신 필요', none: '미준비' };

const embeddingModel = (ui: Ui): string =>
  ui.app.store.settings.config.embeddingModel || 'gemini-embedding-001';

/** One entry: its JSON to edit, and what can be done with it. */
function entryScreen(entryId: number): Screen {
  function Entry(props: { ui: Ui }) {
    const { ui } = props;
    const { app } = ui;
    const { store } = app;
    const { Button, Switch } = crack();
    const entry = store.db.entries.get(entryId);
    const [text, setText] = useState(() => (entry ? entryEditText(entry) : ''));
    const [busy, setBusy] = useState(false);
    if (!entry) {
      return (
        <Section>
          <Note text="삭제된 로어." />
        </Section>
      );
    }

    async function embed(target: LoreEntry) {
      const missing = apiMissingReason(store.settings.config, app.ai.resolve, 'embed');
      if (missing) {
        ui.alert(`검색 준비 실패: ${missing}`);
        return;
      }
      setBusy(true);
      try {
        await app.embeddings.ensure(
          target,
          buildEmbeddingOpts(
            store.settings.config,
            app.ai.resolve,
            { model: embeddingModel(ui) },
            { feature: 'embed', chatKey: 'global' },
          ),
        );
      } catch (error) {
        ui.alert(`검색 준비 실패: ${errorMessage(error)}`);
      }
      setBusy(false);
    }

    return (
      <Section title={`[${entry.type}] ${entry.name}`}>
        <Note
          text={`${entry.packName} · 검색 준비: ${EMBEDDING_LABELS[embeddingState(store, entry, embeddingModel(ui))]}`}
        />
        <Switch
          accessibilityLabel="앵커"
          label="앵커"
          description="summary/state/detail/call/inject 자동 덮어쓰기 차단, 재주입 우선도 최대"
          value={!!entry.anchor}
          onValueChange={(anchor) => {
            store.db.entries.update(entry.id, { anchor });
            ui.refresh();
          }}
        />
        <TextRow label="JSON" multiline value={text} onChange={setText} />
        <ButtonRow>
          <Button
            variant="primary"
            size="default"
            label="저장"
            onPress={() => {
              try {
                saveEditedEntry(store, entry, text);
                ui.refresh();
                ui.alert('수정됨. 검색 준비는 갱신 필요로 표시되며 필요 시 다시 실행하세요.');
              } catch (error) {
                ui.alert(errorMessage(error));
              }
            }}
          />
          <Button
            variant="outline"
            size="default"
            label={busy ? '...' : '검색 준비'}
            disabled={busy}
            onPress={() => void embed(entry)}
          />
          <Button
            variant="outline"
            size="default"
            label="이력"
            onPress={() => ui.open(entryHistoryScreen(entry.id))}
          />
          <Button
            variant="outline"
            size="default"
            label="삭제"
            onPress={async () => {
              if (
                !(await ui.confirm(
                  `[${entry.name}] 삭제? 이 로어의 검색 준비와 되돌리기 기록도 함께 삭제됩니다.`,
                  '삭제',
                ))
              ) {
                return;
              }
              removeEntry(store, entry);
              ui.back();
            }}
          />
        </ButtonRow>
      </Section>
    );
  }
  return { title: '로어 수정', body: Entry };
}

function PackEntries(props: { ui: Ui; packName: string; entries: Array<LoreEntry> }) {
  const { ui, packName, entries } = props;
  const { app } = ui;
  const { Divider, Pressable, Switch, Typo, View } = crack();
  const [expanded, setExpanded] = useState(false);
  const chatKey = chatKeyOf(ui.chat.chatId);
  const disabled = app.state.disabledEntries(chatKey);
  const sorted = entries.slice().sort((a, b) => a.type.localeCompare(b.type));

  return (
    <Section>
      <LinkRow
        label={`${packName} (${entries.length}개)`}
        expanded={expanded}
        onPress={() => setExpanded(!expanded)}
      />
      {expanded ? (
        <Switch
          accessibilityLabel="이 팩의 로어 모두 사용"
          label="이 팩의 로어 모두 사용"
          value={entries.every((entry) => !disabled.includes(entry.id))}
          onValueChange={(enabled) => {
            entries.forEach((entry) => app.state.setEntryEnabled(chatKey, entry, enabled));
            ui.refresh();
          }}
        />
      ) : null}
      {expanded
        ? sorted.map((entry) => (
            <Fragment key={entry.id}>
              <Divider />
              <View row items="center" gap={12}>
                <Pressable
                  flex
                  gap={4}
                  pressedEffect
                  accessibilityRole="button"
                  accessibilityLabel={`[${entry.type}] ${entry.name}`}
                  onPress={() => ui.open(entryScreen(entry.id))}
                >
                  <Typo size="sm" weight="medium">{`[${entry.type}] ${entry.name}`}</Typo>
                  <Note
                    text={`${entry.anchor ? '앵커 · ' : ''}${EMBEDDING_LABELS[embeddingState(app.store, entry, embeddingModel(ui))]}`}
                  />
                </Pressable>
                <Switch
                  accessibilityLabel={`${entry.name} 사용`}
                  value={!disabled.includes(entry.id)}
                  onValueChange={(enabled) => {
                    app.state.setEntryEnabled(chatKey, entry, enabled);
                    ui.refresh();
                  }}
                />
              </View>
            </Fragment>
          ))
        : null}
    </Section>
  );
}

function Lore(props: { ui: Ui }) {
  const { ui } = props;
  const { app } = ui;
  const active = app.state.activePacks(chatKeyOf(ui.chat.chatId));
  const byPack = new Map<string, Array<LoreEntry>>();
  app.store.db.entries.all().forEach((entry) => {
    if (!active.includes(entry.packName)) {
      return;
    }
    byPack.set(entry.packName, (byPack.get(entry.packName) || []).concat(entry));
  });
  const empty = !active.length
    ? '활성화된 팩이 없습니다. 로어팩 관리에서 사용할 팩을 켜 주세요.'
    : !byPack.size
      ? '활성 항목 없음.'
      : null;
  if (empty) {
    return (
      <Section>
        <Note text={empty} />
      </Section>
    );
  }
  return (
    <Fragment>
      {Array.from(byPack, ([packName, entries]) => (
        <PackEntries key={packName} ui={ui} packName={packName} entries={entries} />
      ))}
    </Fragment>
  );
}

export const loreScreen: Screen = { title: '로어 목록', body: Lore };
