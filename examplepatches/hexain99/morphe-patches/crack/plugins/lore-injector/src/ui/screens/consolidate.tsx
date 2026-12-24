// 로어 관리 > 중복 정리: picks entries of the chat's packs and merges them into one with a model.
// The similarity filter only narrows what is listed; what is merged is what the user checked.
import { canonicalMergeType, summaryText } from '../../core/consolidate.ts';
import type { MergeCandidates } from '../../core/consolidate.ts';
import { chatKeyOf } from '../../types.ts';
import type { EntryDraft, LoreEntry } from '../../types.ts';
import { errorMessage } from '../../../../lib/util.ts';
import { crack } from '../../../../lib/crack.ts';
import { ButtonRow, Note, NumberRow, Section, SelectRow, TextRow } from '../../../../lib/kit.tsx';
import type { Option } from '../../../../lib/kit.tsx';
import { Fragment, h, useState } from '../../../../lib/react.ts';
import type { Screen, Ui } from '../ui.ts';

const DEFAULT_THRESHOLD = 88;

function Consolidate(props: { ui: Ui }) {
  const { ui } = props;
  const { app } = ui;
  const merger = app.consolidator;
  const { Button, Divider, Switch, Typo, View } = crack();
  const entries = merger.entries(chatKeyOf(ui.chat.chatId));
  const [useThreshold, setUseThreshold] = useState(false);
  // The threshold in percent, 70 to 99.
  const [threshold, setThreshold] = useState(DEFAULT_THRESHOLD);
  const [candidates, setCandidates] = useState<MergeCandidates | null>(null);
  const [query, setQuery] = useState('');
  const [picked, setPicked] = useState<Array<number>>([]);
  const [targetId, setTargetId] = useState<number | null>(null);
  // The merged entry a model wrote, and the selection it was written for.
  const [preview, setPreview] = useState<{ key: string; draft: EntryDraft } | null>(null);
  const [failure, setFailure] = useState('');
  const [busy, setBusy] = useState<string | null>(null);

  const selected = entries.filter((entry) => picked.includes(entry.id));
  const key = selected.map((entry) => entry.id).join(',');
  const target =
    selected.find((entry) => entry.id === targetId) ||
    selected.find((entry) => entry.anchor) ||
    (selected.length ? selected[0] : null);
  const needle = query.trim().toLowerCase();
  const visible = entries.filter((entry) => {
    if (candidates && !candidates.ids.has(entry.id)) {
      return false;
    }
    return (
      !needle ||
      [entry.name, entry.type, entry.packName, summaryText(entry), ...(entry.triggers || [])]
        .join(' ')
        .toLowerCase()
        .includes(needle)
    );
  });

  function pick(ids: Array<number>) {
    setPicked(ids);
    setPreview(null);
    setFailure('');
  }

  async function buildPreview(): Promise<EntryDraft | null> {
    setBusy('AI 병합 결과 생성 중...');
    setFailure('');
    try {
      const draft = await merger.preview(selected);
      setPreview({ key, draft });
      return draft;
    } catch (error) {
      setPreview(null);
      setFailure(`실패: ${errorMessage(error)}`);
      return null;
    } finally {
      setBusy(null);
    }
  }

  async function merge() {
    if (selected.length < 2 || !target) {
      return;
    }
    const draft = preview?.key === key ? preview.draft : await buildPreview();
    if (!draft) {
      return;
    }
    const kinds = new Set(selected.map((entry) => canonicalMergeType(entry.type)));
    if (
      kinds.size > 1 &&
      !(await ui.confirm(
        '서로 다른 유형의 로어가 선택되었습니다. AI가 하나의 유형으로 정리하도록 계속할까요?',
      ))
    ) {
      return;
    }
    if (
      !(await ui.confirm(
        `${selected.length}개 로어를 하나로 병합하고 [${target.name}] 위치에 저장할까요?`,
        '병합',
      ))
    ) {
      return;
    }
    setBusy('병합 저장 중...');
    try {
      merger.apply(selected, target, draft);
      setPicked([]);
      setTargetId(null);
      setPreview(null);
      setCandidates(null);
      const packs = Array.from(new Set(selected.map((entry) => entry.packName)));
      ui.alert(`병합 완료. ${await merger.reembed(packs, setBusy)}`);
    } catch (error) {
      ui.alert(`병합 실패: ${errorMessage(error)}`);
    }
    setBusy(null);
    ui.refresh();
  }

  async function undo() {
    if (!(await ui.confirm('직전 병합을 취소하고 원본 로어를 복원할까요?', '복원'))) {
      return;
    }
    setBusy('복원 중...');
    try {
      const packs = merger.undo();
      setPicked([]);
      setPreview(null);
      ui.alert(
        packs.length
          ? `복원 완료. ${await merger.reembed(packs, setBusy)}`
          : '병합 후 로어가 변경되어 병합을 취소할 수 없습니다.',
      );
    } catch (error) {
      ui.alert(`복원 실패: ${errorMessage(error)}`);
    }
    setBusy(null);
    ui.refresh();
  }

  function findCandidates() {
    const found = merger.candidates(entries, threshold / 100);
    setCandidates(found);
    if (found.prepared < 2) {
      ui.alert('검색 준비된 로어가 2개 미만입니다. 로어팩 관리에서 검색 준비를 실행하세요.');
    }
  }

  const targetOptions: Array<Option> = selected.map((entry) => [
    `[${entry.packName}] ${entry.name}${entry.anchor ? ' (앵커)' : ''}`,
    String(entry.id),
  ]);
  const undoable = merger.undoable();
  const working = busy !== null;

  return (
    <Fragment>
      <Section title="선택한 로어 AI 병합">
        <Note text="현재 채팅에서 켠 로어팩의 로어 중 합칠 항목만 직접 선택합니다. 유사도 임계값은 후보를 좁힐 때만 사용하며, 최종 병합 대상은 체크한 로어로 확정됩니다. 병합 후 검색 준비는 자동으로 갱신됩니다." />
        <Switch
          accessibilityLabel="유사도 후보 필터"
          label="유사도 후보 필터"
          description="켜면 검색 준비된 로어 중 임계값 이상인 같은 유형의 후보만 찾습니다."
          value={useThreshold}
          onValueChange={(value) => {
            setUseThreshold(value);
            if (!value) {
              setCandidates(null);
            }
          }}
        />
        {useThreshold ? (
          <NumberRow
            label="후보 유사도 임계값(%)"
            value={threshold}
            min={70}
            max={99}
            onChange={setThreshold}
          />
        ) : null}
        <ButtonRow>
          {useThreshold ? (
            <Button
              variant="outline"
              size="small"
              label="유사한 후보 찾기"
              disabled={working}
              onPress={findCandidates}
            />
          ) : null}
          {candidates ? (
            <Button
              variant="outline"
              size="small"
              label="후보 필터 해제"
              disabled={working}
              onPress={() => setCandidates(null)}
            />
          ) : null}
          {undoable ? (
            <Button
              variant="outline"
              size="small"
              label={`직전 병합 취소 (${undoable}개 복원)`}
              disabled={working}
              onPress={() => void undo()}
            />
          ) : null}
        </ButtonRow>
        {busy ? <Note text={busy} /> : null}
      </Section>
      {entries.length < 2 ? (
        <Section>
          <Note
            text={
              entries.length || app.state.activePacks(chatKeyOf(ui.chat.chatId)).length
                ? '병합할 수 있는 로어가 2개 미만입니다.'
                : '현재 채팅에서 켠 로어팩이 없습니다.'
            }
          />
        </Section>
      ) : (
        <Fragment>
          <Section>
            <TextRow
              label="검색"
              value={query}
              placeholder="이름, 유형, 로어팩, 내용 검색"
              onChange={setQuery}
            />
            <Note
              text={`표시 ${visible.length}개 / 전체 ${entries.length}개 · 선택 ${selected.length}개`}
            />
            <ButtonRow>
              <Button
                variant="outline"
                size="small"
                label="보이는 로어 선택"
                disabled={working}
                onPress={() =>
                  pick(Array.from(new Set(picked.concat(visible.map((entry) => entry.id)))))
                }
              />
              <Button
                variant="outline"
                size="small"
                label="선택 해제"
                disabled={working}
                onPress={() => pick([])}
              />
            </ButtonRow>
            {visible.length ? null : (
              <Note text={candidates ? '조건에 맞는 후보가 없습니다.' : '검색 결과가 없습니다.'} />
            )}
            {visible.map((entry: LoreEntry) => {
              const score = candidates?.scores.get(entry.id);
              return (
                <Fragment key={entry.id}>
                  <Divider />
                  <View row items="center" gap={12}>
                    <View flex gap={2}>
                      <Typo
                        size="sm"
                        weight="medium"
                      >{`[${entry.type || '기타'}] ${entry.name || '이름 없음'}`}</Typo>
                      <Note text={summaryText(entry) || '(요약 없음)'} />
                      <Note
                        text={`${entry.packName}${score ? ` · ${(100 * score).toFixed(1)}%` : ''}`}
                      />
                    </View>
                    <Switch
                      accessibilityLabel={`${entry.name} 선택`}
                      value={picked.includes(entry.id)}
                      disabled={working}
                      onValueChange={(on) =>
                        pick(on ? picked.concat(entry.id) : picked.filter((id) => id !== entry.id))
                      }
                    />
                  </View>
                </Fragment>
              );
            })}
          </Section>
          <Section title="병합">
            {selected.length >= 2 && target ? (
              <SelectRow
                label="병합 결과를 저장할 기준 로어"
                value={String(target.id)}
                options={targetOptions}
                // The merged entry is the same wherever it is stored, so a preview stays.
                onChange={(value) => setTargetId(Number(value))}
              />
            ) : (
              <Note text="병합할 로어를 2개 이상 선택하세요." />
            )}
            <ButtonRow>
              <Button
                variant="outline"
                size="default"
                label="AI 병합 미리보기"
                disabled={working || selected.length < 2}
                onPress={() => void buildPreview()}
              />
              <Button
                variant="primary"
                size="default"
                label="선택한 로어 병합"
                disabled={working || selected.length < 2}
                onPress={() => void merge()}
              />
            </ButtonRow>
            {failure ? <Note text={failure} tone="error" /> : null}
            {preview?.key === key ? (
              <TextRow
                label="병합 결과"
                multiline
                disabled
                value={JSON.stringify(preview.draft, null, 2)}
                onChange={() => {}}
              />
            ) : null}
          </Section>
        </Fragment>
      )}
    </Fragment>
  );
}

export const consolidateScreen: Screen = { title: '중복 정리', body: Consolidate };
