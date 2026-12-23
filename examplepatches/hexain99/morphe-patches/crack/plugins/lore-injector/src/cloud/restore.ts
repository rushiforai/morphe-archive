// Bringing a cloud save into the store, as the userscript's 백업 menu does it: download, merge by
// the plan the user chose or replace, then make the vectors again, which a cloud save leaves out.
import type { App } from '../app.ts';
import { buildEmbeddingOpts } from '../providers/embed.ts';
import { apiMissingReason } from '../providers/generate.ts';
import { analyzeBackupConflicts, importFullBackup } from '../store/backup.ts';
import type { Backup, BackupAnalysis, ConflictPlan, ImportReport } from '../store/backup.ts';
import { TABLE_NAMES } from '../store/db.ts';
import type { Store } from '../store/store.ts';
import { errorMessage } from '../../../lib/util.ts';

export interface EmbedRestoreResult {
  skipped?: boolean;
  reason?: string;
  failed?: boolean;
  error?: string;
  count?: number;
}

/** Makes the vectors of the packs an import touched. Never rejects: lore without vectors still works. */
async function embedTouchedPacks(
  app: App,
  packNames: Array<string>,
  onStatus: (message: string) => void,
): Promise<EmbedRestoreResult> {
  const packs = Array.from(new Set(packNames.filter(Boolean)));
  if (!packs.length) {
    return { skipped: true, reason: '복원된 로어팩 없음' };
  }
  const config = app.store.settings.config;
  const missing = apiMissingReason(config, app.ai.resolve, 'embed');
  if (missing) {
    return { skipped: true, reason: missing };
  }
  const opts = buildEmbeddingOpts(
    config,
    app.ai.resolve,
    { model: config.embeddingModel || 'gemini-embedding-001' },
    { feature: 'serverRestoreEmbed', chatKey: 'global' },
  );
  let count = 0;
  try {
    for (let i = 0; i < packs.length; i++) {
      const packName = packs[i];
      onStatus(`검색 준비 중: ${packName} (${i + 1}/${packs.length})`);
      count += await app.embeddings.embedPack(packName, opts, (done, total) =>
        onStatus(`검색 준비 중: ${packName} ${done}/${total}`),
      );
    }
    return { count };
  } catch (error) {
    return { failed: true, error: errorMessage(error), count };
  }
}

/** What happened to the vectors, as the end of the result line. */
export function embedRestoreSuffix(result: EmbedRestoreResult): string {
  if (result.skipped) {
    return result.reason
      ? ` / 검색 준비 생략: ${result.reason.replace('임베딩용', '의미 검색용')}`
      : '';
  }
  if (result.failed) {
    return ` / 검색 준비 실패: ${result.error}`;
  }
  return ` / 검색 준비 ${result.count || 0}개 완료`;
}

export interface CloudRestore {
  report: ImportReport;
  embed: EmbedRestoreResult;
}

export interface CloudMerge {
  backup: Backup;
  /** What a merge would collide with, and the plan that overwrites nothing. */
  analysis: BackupAnalysis;
}

/** Downloads a cloud save to merge, with what it would collide with, so the user can choose a plan. */
export async function downloadForMerge(
  app: App,
  backupId: string,
  onStatus: (message: string) => void,
): Promise<CloudMerge> {
  onStatus('서버 백업 내려받는 중...');
  const backup = await app.cloud.download(backupId);
  return { backup, analysis: analyzeBackupConflicts(app.store, backup) };
}

/**
 * Adds a downloaded cloud save to what is stored, following the plan the user chose: what to do
 * with each pack whose name is taken, with entries of the same name, and with global and per-chat
 * settings. API keys are never in a cloud save, so the current ones stay.
 */
export async function mergeCloudSave(
  app: App,
  backup: Backup,
  conflictPlan: ConflictPlan,
  onStatus: (message: string) => void,
): Promise<CloudRestore> {
  onStatus('현재 데이터에 추가 중...');
  const report = importFullBackup(app.store, backup, 'merge', conflictPlan);
  return { report, embed: await embedTouchedPacks(app, report.touchedPacks, onStatus) };
}

/**
 * Downloads a cloud save and makes the store equal to it: the stored lore is cleared and the
 * backup's settings and per-chat state are taken. The current API keys stay.
 */
export async function replaceWithCloudSave(
  app: App,
  backupId: string,
  onStatus: (message: string) => void,
): Promise<CloudRestore> {
  onStatus('서버 백업 내려받는 중...');
  const backup = await app.cloud.download(backupId);
  onStatus('전체 복원 처리 중...');
  const report = importFullBackup(app.store, backup, 'replace');
  return { report, embed: await embedTouchedPacks(app, report.touchedPacks, onStatus) };
}

/** Deletes everything the injector stores on the device: lore, settings, vectors, and logs. */
export function clearLocalData(store: Store): void {
  TABLE_NAMES.forEach((name) => store.db[name].replaceAll([]));
  store.values.keys().forEach((key) => store.values.delete(key));
  store.settings.replace({});
}
