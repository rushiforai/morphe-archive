// 백업: cloud saves on the userscript's backup server, shared with it through one account, and
// deleting what this device stores.
import {
  clearLocalData,
  downloadForMerge,
  embedRestoreSuffix,
  mergeCloudSave,
  replaceWithCloudSave,
} from '../../cloud/restore.ts';
import type { CloudMerge } from '../../cloud/restore.ts';
import type { CloudBackupItem } from '../../cloud/cloud-save.ts';
import type { ConflictPlan, EntryConflictMode, PackAction, PageMode } from '../../store/backup.ts';
import { cloneJson } from '../../util.ts';
import { errorMessage } from '../../../../lib/util.ts';
import { crack } from '../../../../lib/crack.ts';
import { ButtonRow, Note, Section, SelectRow, TextRow } from '../../../../lib/kit.tsx';
import type { Option } from '../../../../lib/kit.tsx';
import { Fragment, h, useEffect, useState } from '../../../../lib/react.ts';
import type { Screen, Ui } from '../ui.ts';

/** One cloud save as a line: when it was made and what is in it. */
function backupLabel(item: CloudBackupItem): string {
  const meta = item.meta;
  const label = meta
    ? (meta.packs || []).slice(0, 4).join(', ') || '로어팩 없음'
    : item.title || item.backupId;
  const embeddings = meta?.embeddingExcluded
    ? ' / 검색 준비는 복원 후 생성'
    : meta
      ? ` / 검색 준비 ${meta.embeddingCount || 0}개`
      : '';
  const time = item.createdAt ? new Date(item.createdAt).toLocaleString() : '-';
  const slim = meta?.historyExcluded ? ' / 이력 제외' : '';
  const compressed = meta?.payloadCompressed ? ' / 압축됨' : '';
  return `${time} / ${label} / 로어 ${meta?.entryCount ?? '?'}개${embeddings}${slim}${compressed}`;
}

interface Status {
  text: string;
  ok: boolean;
}

const PACK_ACTIONS: Array<Option<PackAction>> = [
  ['새 이름으로 가져오기', 'rename'],
  ['기존 팩에 병합', 'merge'],
  ['기존 팩 교체', 'replace'],
  ['가져오지 않기', 'skip'],
];
const ENTRY_MODES: Array<Option<EntryConflictMode>> = [
  ['새 항목으로 추가', 'add_new'],
  ['현재 로어 유지', 'keep'],
  ['백업 로어로 갱신', 'update'],
];
const SETTINGS_MODES: Array<Option<'keep' | 'backup'>> = [
  ['현재 설정 유지', 'keep'],
  ['백업 설정 사용', 'backup'],
];
const PAGE_MODES: Array<Option<PageMode>> = [
  ['없는 채팅만 추가', 'add_missing'],
  ['현재 값 유지', 'keep'],
  ['백업 값 사용', 'backup'],
];

const PAGE_BACKUP_WARNING =
  '주의: 서버 백업에는 로그가 저장되지 않음. 백업 값 사용을 고르면 모든 채팅의 채팅별 설정이 백업 값으로 바뀌고, 이 기기의 로어 주입·추출·응답 교정 기록이 모두 지워짐.';

/** Why the plan cannot run: a pack renamed to nothing, or to a name another pack has or will have. */
function planProblem(plan: Required<ConflictPlan>, existing: Set<string>): string | null {
  const targets = new Map<string, string>();
  for (const [name, { action, targetName }] of Object.entries(plan.packPlan)) {
    if (action === 'skip') {
      continue;
    }
    if (action === 'rename') {
      if (!targetName) {
        return `새 로어팩 이름을 입력해야 함: ${name}`;
      }
      if (existing.has(targetName)) {
        return `이미 있는 로어팩 이름: ${targetName}`;
      }
    }
    const other = targets.get(targetName);
    if (other !== undefined && other !== name) {
      return `가져올 로어팩 이름이 겹침: ${targetName}`;
    }
    targets.set(targetName, name);
  }
  return null;
}

/**
 * 백업 병합 확인: what to do with each pack whose name is taken, with entries of the same name, and
 * with global and per-chat settings, as the userscript's merge dialog asks. It starts from the plan
 * that overwrites nothing, and runs the merge itself so that its progress shows here.
 */
function mergeScreen(merge: CloudMerge): Screen {
  function MergePlan(props: { ui: Ui }) {
    const { ui } = props;
    const { app } = ui;
    const { Button } = crack();
    const { analysis, backup } = merge;
    const [plan, setPlan] = useState<Required<ConflictPlan>>(() => cloneJson(analysis.defaultPlan));
    const [status, setStatus] = useState<Status | null>(null);
    const [busy, setBusy] = useState(false);
    const s = analysis.summary;
    const edit = (change: (next: Required<ConflictPlan>) => void) => {
      const next = cloneJson(plan);
      change(next);
      setPlan(next);
    };
    /** The name a renamed pack comes in under, kept while another action is picked. */
    const [renames, setRenames] = useState<Record<string, string>>(() =>
      Object.fromEntries(analysis.packConflicts.map((c) => [c.name, c.targetName])),
    );

    async function run(): Promise<void> {
      const problem = planProblem(plan, new Set(app.store.db.packs.all().map((pack) => pack.name)));
      if (problem) {
        return ui.alert(problem);
      }
      const replaced = Object.entries(plan.packPlan)
        .filter(([, p]) => p.action === 'replace')
        .map(([name]) => name);
      if (
        replaced.length &&
        !(await ui.confirm(
          `현재 로어팩 [${replaced.join(', ')}]의 로어, 검색 준비, 되돌리기 기록(이력·복원 지점)을 지우고 백업 내용으로 바꿈. 계속할까요?`,
          '교체',
        ))
      ) {
        return;
      }
      setBusy(true);
      const say = (text: string) => setStatus({ text, ok: true });
      try {
        const result = await mergeCloudSave(app, backup, plan, say);
        ui.alert(
          `서버 백업 추가 완료: 로어 ${result.report.entries}개${embedRestoreSuffix(result.embed)}`,
        );
        ui.back();
      } catch (error) {
        setStatus({ text: `서버 백업 추가 실패: ${errorMessage(error)}`, ok: false });
        setBusy(false);
      }
    }

    return (
      <Fragment>
        <Section>
          <Note
            text={`로어팩 ${s.packs}개, 로어 ${s.entries}개, 검색 준비 ${s.embeddings}개. 이름 충돌 로어팩 ${s.packConflicts}개, 같은 이름 로어 ${s.entryConflicts}개. 기본 설정에서는 현재 로어를 지우지 않고 백업 내용을 추가함.`}
          />
        </Section>
        <Section title="로어팩 이름 충돌">
          <Note text="같은 이름의 로어팩은 기본적으로 새 이름으로 가져옴. 기존 로어팩을 자동으로 덮어쓰지 않음." />
          {analysis.packConflicts.length ? null : <Note text="겹치는 로어팩 이름 없음." />}
          {analysis.packConflicts.map((conflict) => {
            const action = plan.packPlan[conflict.name].action;
            return (
              <Fragment key={conflict.name}>
                <SelectRow
                  label={`${conflict.name} (현재 ${conflict.existingCount}개 / 백업 ${conflict.incomingCount}개)`}
                  value={action}
                  options={PACK_ACTIONS}
                  onChange={(picked) =>
                    edit((next) => {
                      next.packPlan[conflict.name] = {
                        action: picked,
                        targetName:
                          picked === 'rename' ? renames[conflict.name].trim() : conflict.name,
                      };
                    })
                  }
                />
                {action === 'rename' ? (
                  <TextRow
                    label={`'${conflict.name}'의 새 로어팩 이름`}
                    value={renames[conflict.name]}
                    onChange={(value) => {
                      setRenames({ ...renames, [conflict.name]: value });
                      edit((next) => (next.packPlan[conflict.name].targetName = value.trim()));
                    }}
                  />
                ) : null}
              </Fragment>
            );
          })}
        </Section>
        <Section title="같은 이름 로어 처리">
          <SelectRow
            label="같은 이름의 로어"
            desc="기존 로어팩에 병합할 때 같은 이름의 로어가 있으면 어떻게 처리할지 선택함."
            value={plan.entryConflictMode}
            options={ENTRY_MODES}
            onChange={(value) => edit((next) => (next.entryConflictMode = value))}
          />
        </Section>
        <Section title="설정 가져오기">
          <Note text="전역 설정과 채팅별 설정은 별도로 처리함. 기본값은 현재 전역 설정 유지, 없는 채팅별 설정만 추가. API 키는 서버 백업에 없으므로 현재 값을 유지함." />
          <SelectRow
            label="전역 설정"
            value={plan.settingsMode}
            options={SETTINGS_MODES}
            onChange={(value) => edit((next) => (next.settingsMode = value))}
          />
          <SelectRow
            label="채팅별 설정"
            desc="채팅마다 켠 로어팩, 추출할 로어팩, 턴 수와 기록."
            value={plan.pageMode}
            options={PAGE_MODES}
            onChange={(value) => edit((next) => (next.pageMode = value))}
          />
          {/* A cloud save carries the logs empty, and the backup's per-chat values replace the current ones whole. */}
          {plan.pageMode === 'backup' ? <Note tone="error" text={PAGE_BACKUP_WARNING} /> : null}
        </Section>
        <Section>
          {status ? <Note text={status.text} tone={status.ok ? undefined : 'error'} /> : null}
          <ButtonRow>
            <Button
              variant="outline"
              size="default"
              label="취소"
              disabled={busy}
              onPress={ui.back}
            />
            <Button
              variant="primary"
              size="default"
              label="가져오기 실행"
              disabled={busy}
              onPress={() => void run()}
            />
          </ButtonRow>
        </Section>
      </Fragment>
    );
  }
  return { title: '백업 병합 확인', body: MergePlan };
}

function CloudSaves(props: { ui: Ui }) {
  const { ui } = props;
  const { app } = ui;
  const { cloud } = app;
  const { Button, Pressable, Typo } = crack();
  const [userId, setUserId] = useState(cloud.userId());
  const [password, setPassword] = useState('');
  const [items, setItems] = useState<Array<CloudBackupItem> | null>(null);
  const [selected, setSelected] = useState<string | null>(null);
  const [status, setStatus] = useState<Status | null>(null);
  const [busy, setBusy] = useState(false);
  const loggedIn = cloud.loggedIn();

  /** Runs one server job at a time, showing what it does and how it ended. */
  async function work(
    start: string,
    job: (say: (message: string) => void) => Promise<string | null>,
    failed: string,
  ): Promise<void> {
    setBusy(true);
    const say = (text: string) => setStatus({ text, ok: true });
    say(start);
    try {
      const done = await job(say);
      if (done) {
        say(done);
      }
    } catch (error) {
      setStatus({ text: `${failed}${errorMessage(error)}`, ok: false });
    }
    setBusy(false);
  }

  async function loadList(): Promise<string> {
    const list = await cloud.list();
    setItems(list);
    setSelected(null);
    return list.length
      ? `목록 갱신 완료. 서버 백업 ${list.length}개.`
      : '목록 갱신 완료. 서버 백업 없음.';
  }

  /** Loads the list after a job that worked, and returns how both went. A list that does not load leaves no old one on show. */
  async function thenLoadList(done: string): Promise<string> {
    try {
      await loadList();
      return done;
    } catch (error) {
      setItems(null);
      setSelected(null);
      return `${done} 목록 불러오기 실패: ${errorMessage(error)}`;
    }
  }

  useEffect(() => {
    if (loggedIn) {
      void work('서버 백업 목록 불러오는 중...', loadList, '목록 불러오기 실패: ');
    }
  }, []);

  function requireSelected(): string {
    if (!selected) {
      throw new Error('가져올 서버 백업을 선택해야 함.');
    }
    return selected;
  }

  async function replace(say: (message: string) => void): Promise<string> {
    const result = await replaceWithCloudSave(app, requireSelected(), say);
    const message = `서버 백업 전체 복원 완료: 로어 ${result.report.entries}개${embedRestoreSuffix(result.embed)}`;
    ui.alert(message);
    return `${message}.`;
  }

  if (!loggedIn) {
    return (
      <Fragment>
        <TextRow label="ID" value={userId} onChange={setUserId} />
        <TextRow label="비밀번호" secret value={password} onChange={setPassword} />
        <ButtonRow>
          <Button
            variant="outline"
            size="small"
            label="ID 확인"
            disabled={busy}
            onPress={() =>
              void work(
                'ID 중복 확인 중...',
                async () =>
                  (await cloud.checkId(userId)) ? '사용 가능한 ID.' : '이미 사용 중인 ID.',
                'ID 확인 실패: ',
              )
            }
          />
          <Button
            variant="outline"
            size="small"
            label="계정 만들기"
            disabled={busy}
            onPress={() =>
              void work(
                '계정 생성 중...',
                async (say) => {
                  await cloud.register(userId, password);
                  say('계정 생성 완료. 로그인 처리 중...');
                  await cloud.login(userId, password);
                  return thenLoadList('계정 생성 및 로그인 완료.');
                },
                '계정 생성 실패: ',
              )
            }
          />
          <Button
            variant="primary"
            size="small"
            label="로그인"
            disabled={busy}
            onPress={() =>
              void work(
                '로그인 중...',
                async () => {
                  await cloud.login(userId, password);
                  return thenLoadList('로그인 완료.');
                },
                '로그인 실패: ',
              )
            }
          />
        </ButtonRow>
        <Note
          text={status ? status.text : '로그인하면 현재 계정의 서버 백업 목록이 표시됨.'}
          tone={status && !status.ok ? 'error' : undefined}
        />
      </Fragment>
    );
  }

  return (
    <Fragment>
      <Note text={`로그인됨: ${cloud.userId()}`} tone="ok" />
      <ButtonRow>
        <Button
          variant="outline"
          size="small"
          label="목록 새로고침"
          disabled={busy}
          onPress={() => void work('불러오는 중...', loadList, '목록 불러오기 실패: ')}
        />
        <Button
          variant="outline"
          size="small"
          label="로그아웃"
          disabled={busy}
          onPress={() => {
            cloud.logout();
            setItems(null);
            setPassword('');
            setStatus({ text: '로그아웃 완료.', ok: true });
          }}
        />
      </ButtonRow>
      {items && !items.length ? <Note text="서버 백업 없음." /> : null}
      {(items || []).map((item) => (
        <Pressable
          key={item.backupId}
          border
          borderColor={selected === item.backupId ? 'brandStroke' : 'border'}
          rounded={8}
          p={10}
          pressedEffect
          accessibilityRole="button"
          accessibilityLabel={backupLabel(item)}
          onPress={() => setSelected(item.backupId)}
        >
          <Typo size="sm">{backupLabel(item)}</Typo>
        </Pressable>
      ))}
      {status ? <Note text={status.text} tone={status.ok ? undefined : 'error'} /> : null}
      <Button
        variant="primary"
        size="default"
        fullWidth
        label="현재 데이터를 서버에 백업"
        disabled={busy}
        onPress={() =>
          void work(
            '서버 저장 준비 중...',
            async (say) => {
              const { migrated } = await cloud.upload(say);
              return thenLoadList(
                migrated ? `서버 저장 완료. 기존 백업 ${migrated}개도 압축함.` : '서버 저장 완료.',
              );
            },
            '서버 저장 실패: ',
          )
        }
      />
      <Note text="현재 로어와 설정을 새 서버 백업으로 추가합니다. 기존 서버 백업은 덮어쓰지 않습니다. 검색 준비, 변경 이력, 스냅샷, 로그와 API 키는 제외하고 압축·암호화합니다." />
      <Button
        variant="outline"
        size="default"
        fullWidth
        label="선택 백업을 현재 데이터에 추가"
        disabled={busy}
        onPress={() =>
          void work(
            '서버 백업 가져오기 준비 중...',
            async (say) => {
              // The merge screen goes on top, and this one shows a fresh list when it comes back.
              ui.open(mergeScreen(await downloadForMerge(app, requireSelected(), say)));
              return null;
            },
            '서버 백업 추가 실패: ',
          )
        }
      />
      <Button
        variant="outline"
        size="default"
        fullWidth
        label="선택 백업 기준으로 전체 복원"
        disabled={busy}
        onPress={async () => {
          const question =
            '현재 로컬 로어와 로어팩을 지우고 선택한 서버 백업 기준으로 전체 복원합니다. 현재 상태가 필요하면 먼저 서버에 백업하세요. API 키는 서버에 저장되지 않으며 이 기기의 현재 값을 유지합니다. 계속할까요?';
          if (!selected || (await ui.confirm(question))) {
            void work('서버 백업 전체 복원 준비 중...', replace, '서버 백업 전체 복원 실패: ');
          }
        }}
      />
      <Note text="추가는 기본적으로 현재 로어와 설정을 유지하며, 겹치는 로어팩·로어·설정의 처리 방식을 고른 뒤 가져옴. 전체 복원은 현재 로어를 모두 지우고 백업의 로어와 설정으로 다시 구성함." />
      <Button
        variant="outline"
        size="default"
        fullWidth
        label="선택 백업 삭제"
        disabled={busy}
        onPress={() =>
          void work(
            '서버 백업 삭제 준비 중...',
            async (say) => {
              if (!selected) {
                throw new Error('삭제할 서버 백업을 선택해야 함.');
              }
              if (
                !(await ui.confirm(
                  '선택한 서버 백업을 삭제함. 로컬 데이터는 삭제되지 않음.',
                  '삭제',
                ))
              ) {
                return '서버 백업 삭제 취소됨.';
              }
              say('서버 백업 삭제 중...');
              await cloud.delete(selected);
              return thenLoadList('서버 백업 삭제 완료.');
            },
            '서버 삭제 실패: ',
          )
        }
      />
    </Fragment>
  );
}

function Backup(props: { ui: Ui }) {
  const { ui } = props;
  const { app } = ui;
  const { Button } = crack();
  return (
    <Fragment>
      <Section title="서버 동기화">
        <Note text="계정으로 로그인하면 PC/모바일에서 같은 서버 백업을 볼 수 있음. 서버에는 로어/팩/채팅별 활성 상태 중심으로 저장하고, 검색 준비/이력/로그는 복원 후 필요한 만큼 다시 생성함." />
        <CloudSaves ui={ui} />
      </Section>
      <Section title="로컬 데이터 삭제">
        <Note text="이 기기에 저장된 로어, 설정, 검색 준비, 로그를 모두 삭제함. 서버 백업은 삭제되지 않음." />
        <Button
          variant="outline"
          size="default"
          fullWidth
          label="이 기기의 로어 데이터 삭제"
          onPress={async () => {
            if (
              !(await ui.confirm(
                '이 기기의 로어/설정/검색 준비/로그가 모두 삭제됨. 서버 백업은 남음. 계속할까요?',
                '삭제',
              ))
            ) {
              return;
            }
            clearLocalData(app.store);
            ui.refresh();
            ui.alert('로컬 데이터 삭제 완료.');
          }}
        />
      </Section>
    </Fragment>
  );
}

export const backupScreen: Screen = { title: '백업', body: Backup };
