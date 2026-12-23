// 로어 관리 > 로어팩 관리: the stored packs. A pack takes part in a chat only while it is on for it.
import { exportPack, listPacks, packFileName, removePack, renamePack } from '../../lore/library.ts';
import { buildEmbeddingOpts, cleanupStaleEmbeddings } from '../../providers/embed.ts';
import { apiMissingReason } from '../../providers/generate.ts';
import type { UserFiles } from '../../../../lib/user-files.ts';
import { chatKeyOf } from '../../types.ts';
import type { Pack } from '../../types.ts';
import { errorMessage } from '../../../../lib/util.ts';
import { crack } from '../../../../lib/crack.ts';
import { ButtonRow, LinkRow, Note, Section, TextRow } from '../../../../lib/kit.tsx';
import { Fragment, h, useState } from '../../../../lib/react.ts';
import type { Screen, Ui } from '../ui.ts';
import { importScreen } from './import.tsx';

function PackCard(props: { ui: Ui; pack: Pack; onChanged(): void }) {
  const { ui, pack } = props;
  const { app } = ui;
  const { store, state, userFiles } = app;
  const { Button, Switch } = crack();
  const chatKey = chatKeyOf(ui.chat.chatId);
  const [renaming, setRenaming] = useState<string | null>(null);
  const [progress, setProgress] = useState<string | null>(null);
  const embeddingModel = () => store.settings.config.embeddingModel || 'gemini-embedding-001';

  async function embed() {
    const missing = apiMissingReason(store.settings.config, app.ai.resolve, 'embed');
    if (missing) {
      ui.alert(missing);
      return;
    }
    if (!(await ui.confirm(`[${pack.name}] 의미 검색 준비를 시작할까요?`))) {
      return;
    }
    setProgress('...');
    try {
      const opts = buildEmbeddingOpts(
        store.settings.config,
        app.ai.resolve,
        { model: embeddingModel() },
        { feature: 'embed', chatKey: 'global' },
      );
      const count = await app.embeddings.embedPack(pack.name, opts, (done, total) =>
        setProgress(`${done}/${total}`),
      );
      setProgress(`완료 ${count}`);
    } catch (error) {
      setProgress(null);
      ui.alert(`검색 준비 실패: ${errorMessage(error)}`);
    }
  }

  async function exportToFile(userFiles: UserFiles) {
    const text = exportPack(store, pack.name);
    if (!text) {
      ui.alert('항목 없음.');
      return;
    }
    try {
      ui.alert(
        `내보냄: ${await userFiles.saveText(packFileName(pack.name), text, 'application/json')}`,
      );
    } catch (error) {
      ui.alert(`내보내기 실패: ${errorMessage(error)}`);
    }
  }

  return (
    <Section title={`${pack.name} (${pack.entryCount}개)`}>
      <Switch
        accessibilityLabel="이 채팅에서 사용"
        label="이 채팅에서 사용"
        value={state.activePacks(chatKey).includes(pack.name)}
        onValueChange={(enabled) => {
          state.setPackEnabled(chatKey, pack.name, enabled);
          ui.refresh();
        }}
      />
      {renaming === null ? null : (
        <Fragment>
          <TextRow label="새 로어팩 이름" value={renaming} onChange={setRenaming} />
          <ButtonRow>
            <Button variant="outline" size="small" label="취소" onPress={() => setRenaming(null)} />
            <Button
              variant="primary"
              size="small"
              label="저장"
              onPress={() => {
                try {
                  renamePack(store, pack.name, renaming);
                  setRenaming(null);
                  props.onChanged();
                } catch (error) {
                  ui.alert(`이름 변경 실패: ${errorMessage(error)}`);
                }
              }}
            />
          </ButtonRow>
        </Fragment>
      )}
      <ButtonRow>
        <Button
          variant="outline"
          size="small"
          label="이름 변경"
          onPress={() => setRenaming(pack.name)}
        />
        <Button
          variant="outline"
          size="small"
          label="로어 추가"
          onPress={() => ui.open(importScreen(pack.name))}
        />
        {userFiles ? (
          <Button
            variant="outline"
            size="small"
            label="내보내기"
            onPress={() => void exportToFile(userFiles)}
          />
        ) : null}
        <Button
          variant="outline"
          size="small"
          label={progress || '검색 준비'}
          disabled={progress !== null && !progress.startsWith('완료')}
          onPress={() => void embed()}
        />
        <Button
          variant="outline"
          size="small"
          label="정리"
          onPress={() => {
            ui.alert(
              `검색 준비 정리 완료: ${cleanupStaleEmbeddings(store.db, pack.name, embeddingModel())}개 삭제`,
            );
          }}
        />
        <Button
          variant="outline"
          size="small"
          label="삭제"
          onPress={async () => {
            if (
              !(await ui.confirm(
                `[${pack.name}] 삭제? 이 팩의 로어, 검색 준비, 되돌리기 기록도 함께 삭제됩니다.`,
                '삭제',
              ))
            ) {
              return;
            }
            removePack(store, pack.name);
            props.onChanged();
          }}
        />
      </ButtonRow>
    </Section>
  );
}

function Packs(props: { ui: Ui }) {
  const { ui } = props;
  const [packs, setPacks] = useState(() => listPacks(ui.app.store));
  const reload = () => setPacks(listPacks(ui.app.store));
  return (
    <Fragment>
      <Section>
        <LinkRow
          label="로어팩 가져오기"
          desc="JSON 파일이나 직접 입력한 JSON으로 새 팩을 만들거나 기존 팩에 로어 추가"
          onPress={() => ui.open(importScreen())}
        />
      </Section>
      {packs.length ? null : (
        <Section>
          <Note text="등록된 팩이 없습니다." />
        </Section>
      )}
      {packs.map((pack) => (
        <PackCard key={pack.name} ui={ui} pack={pack} onChanged={reload} />
      ))}
    </Fragment>
  );
}

export const packsScreen: Screen = { title: '로어팩 관리', body: Packs };
