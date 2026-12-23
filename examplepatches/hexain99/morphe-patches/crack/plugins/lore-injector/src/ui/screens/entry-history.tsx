// 로어 수정 > 이력: an entry's earlier versions, newest first, and putting the entry back as one of
// them has it. The entry as it was before a restore becomes a version too, so a restore can be undone.
import { summaryText } from '../../core/consolidate.ts';
import { entryVersionData, listEntryVersions, restoreEntryVersion } from '../../lore/library.ts';
import type { EntryDraft, EntryVersionRow } from '../../types.ts';
import { errorMessage } from '../../../../lib/util.ts';
import { crack } from '../../../../lib/crack.ts';
import { Note, Section } from '../../../../lib/kit.tsx';
import { Fragment, h, useEffect, useState } from '../../../../lib/react.ts';
import type { Screen, Ui } from '../ui.ts';

/** Why a version was kept, in words. */
const REASON_LABELS: Partial<Record<string, string>> = {
  extract_patch: '추출 수정',
  temporal_patch: '장면 수정',
  extract_merge: '추출 병합',
  pre_merge: '중복 정리 전',
  pre_restore: '복원 전',
  auto: '자동 저장',
};

function VersionRow(props: {
  ui: Ui;
  version: EntryVersionRow;
  busy: boolean;
  onRestore: () => void;
}) {
  const { ui, version } = props;
  const { Button, Typo, View } = crack();
  // The version's entry, or why it cannot be read: one from a backup may be stored gzipped.
  const [entry, setEntry] = useState<EntryDraft | string | null>(null);
  useEffect(() => {
    entryVersionData(ui.app.binary, version).then(setEntry, (error: unknown) =>
      setEntry(errorMessage(error)),
    );
  }, []);
  const preview =
    entry === null
      ? '불러오는 중...'
      : typeof entry === 'string'
        ? entry
        : [summaryText(entry) || '(요약 없음)', entry.state ? `현재 상태: ${entry.state}` : '']
            .filter(Boolean)
            .join(' / ');

  return (
    <View row items="center" gap={12}>
      <View flex gap={4}>
        <Typo
          size="sm"
          weight="medium"
        >{`${new Date(version.ts).toLocaleString()} [${REASON_LABELS[version.reason] || version.reason || '자동 저장'}]`}</Typo>
        <Note text={preview} tone={typeof entry === 'string' ? 'error' : undefined} />
      </View>
      <Button
        variant="outline"
        size="small"
        label="복원"
        disabled={props.busy || typeof entry === 'string'}
        onPress={props.onRestore}
      />
    </View>
  );
}

export function entryHistoryScreen(entryId: number): Screen {
  function History(props: { ui: Ui }) {
    const { ui } = props;
    const { app } = ui;
    const { Divider } = crack();
    const [busy, setBusy] = useState(false);
    const versions = listEntryVersions(app.store, entryId);

    async function restore(version: EntryVersionRow) {
      if (!(await ui.confirm('이 버전으로 복원? 현재 상태는 이력에 자동 저장됨.', '복원'))) {
        return;
      }
      setBusy(true);
      try {
        const restored = await restoreEntryVersion(app.store, app.binary, version.id);
        if (restored) {
          ui.alert('복원됨. 복원 전 상태는 이력에 남아 있음. 검색 준비는 다시 실행하세요.');
          ui.back();
          return;
        }
        ui.alert('버전 또는 로어를 찾을 수 없음.');
      } catch (error) {
        ui.alert(`복원 실패: ${errorMessage(error)}`);
      }
      setBusy(false);
      ui.refresh();
    }

    return (
      <Section>
        <Note text={versions.length ? `${versions.length}개 버전 (최신순)` : '저장된 버전 없음.'} />
        {versions.map((version) => (
          <Fragment key={version.id}>
            <Divider />
            <VersionRow
              ui={ui}
              version={version}
              busy={busy}
              onRestore={() => void restore(version)}
            />
          </Fragment>
        ))}
      </Section>
    );
  }
  return { title: '로어 이력', body: History };
}
