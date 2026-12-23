// 로어 관리 > 복원 지점: the snapshots taken of a pack before extraction changed it, and putting a
// pack back as one of them has it.
import { summaryText } from '../../core/consolidate.ts';
import {
  listSnapshots,
  removeSnapshot,
  restoreSnapshot,
  snapshotEntries,
} from '../../lore/library.ts';
import type { EntryDraft, SnapshotRow } from '../../types.ts';
import { errorMessage } from '../../../../lib/util.ts';
import { crack } from '../../../../lib/crack.ts';
import { ButtonRow, LinkRow, Note, Section } from '../../../../lib/kit.tsx';
import { Fragment, h, useState } from '../../../../lib/react.ts';
import type { Screen, Ui } from '../ui.ts';

function SnapshotCard(props: { ui: Ui; snapshot: SnapshotRow }) {
  const { ui, snapshot } = props;
  const { app } = ui;
  const { Button, Divider, Typo, View } = crack();
  // What the snapshot holds, read when it is first opened: entries, or why they cannot be read.
  const [content, setContent] = useState<Array<EntryDraft> | string | null>(null);
  const [expanded, setExpanded] = useState(false);
  const [busy, setBusy] = useState(false);
  const count = snapshot.itemCount ?? snapshot.data?.length ?? '?';

  function toggle() {
    setExpanded(!expanded);
    if (content !== null) {
      return;
    }
    snapshotEntries(app.binary, snapshot).then(setContent, (error: unknown) =>
      setContent(`내용을 열 수 없음: ${errorMessage(error)}`),
    );
  }

  async function restore() {
    if (
      !(await ui.confirm(
        `[${snapshot.packName}] 팩을 이 시점으로 복원할 것?\n기존 데이터는 덮어씌워집니다.`,
        '복원',
      ))
    ) {
      return;
    }
    setBusy(true);
    try {
      const restored = await restoreSnapshot(app.store, app.binary, snapshot.id);
      ui.alert(
        restored === null
          ? '스냅샷을 찾을 수 없음.'
          : `복원 완료: 로어 ${restored}개. 검색 준비는 로어팩 관리에서 다시 실행하세요.`,
      );
    } catch (error) {
      ui.alert(`복원 실패: ${errorMessage(error)}`);
    }
    setBusy(false);
    ui.refresh();
  }

  return (
    <Section title={`[${snapshot.packName}] ${snapshot.label} (${count}개)`}>
      <Note text={new Date(snapshot.timestamp).toLocaleString()} />
      <ButtonRow>
        <Button
          variant="outline"
          size="small"
          label={busy ? '...' : '복원'}
          disabled={busy}
          onPress={() => void restore()}
        />
        <Button
          variant="outline"
          size="small"
          label="삭제"
          disabled={busy}
          onPress={async () => {
            if (!(await ui.confirm('이 복원 지점을 삭제할까요?', '삭제'))) {
              return;
            }
            removeSnapshot(app.store, snapshot.id);
            ui.refresh();
          }}
        />
      </ButtonRow>
      <LinkRow label="저장된 내용 보기" expanded={expanded} onPress={toggle} />
      {!expanded ? null : content === null ? (
        <Note text="불러오는 중..." />
      ) : typeof content === 'string' ? (
        <Note text={content} tone="error" />
      ) : !content.length ? (
        <Note text="이 스냅샷에서 확인할 로어가 없음." />
      ) : (
        content.map((entry, index) => (
          <Fragment key={index}>
            <Divider />
            <View gap={2}>
              <Typo
                size="sm"
                weight="medium"
              >{`[${entry.type || 'lore'}] ${entry.name || entry.title || '(이름 없음)'}`}</Typo>
              {entry.state ? <Note text={`현재 상태: ${entry.state}`} /> : null}
              {summaryText(entry) ? <Note text={summaryText(entry)} /> : null}
              {entry.triggers?.length ? (
                <Note text={`호출 단서: ${entry.triggers.join(', ')}`} />
              ) : null}
            </View>
          </Fragment>
        ))
      )}
    </Section>
  );
}

function Snapshots(props: { ui: Ui }) {
  const { ui } = props;
  const snapshots = listSnapshots(ui.app.store);
  return (
    <Fragment>
      <Section>
        <Note text="로어 추출이 로어팩을 바꾸기 전에 자동으로 저장한 상태. 로어팩마다 최근 3개까지 보관함." />
        {snapshots.length ? null : <Note text="저장된 스냅샷이 없습니다." />}
      </Section>
      {snapshots.map((snapshot) => (
        <SnapshotCard key={snapshot.id} ui={ui} snapshot={snapshot} />
      ))}
    </Fragment>
  );
}

export const snapshotsScreen: Screen = { title: '복원 지점', body: Snapshots };
