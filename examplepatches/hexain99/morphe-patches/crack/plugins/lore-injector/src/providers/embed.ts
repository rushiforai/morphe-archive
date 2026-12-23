// Gemini embeddings, the vectors behind similarity search, and their storage per lore entry.
// Follows the userscript's embedTexts and core-embedding.js. The ai plugin makes the requests.
import { buildEmbeddingText, EMBEDDING_SCHEMA_VERSION } from '../core/embedding-text.ts';
import type { EmbeddingField } from '../core/embedding-text.ts';
import type { Ai } from '../../../ai/src/api.ts';
import { CORE_DEFAULTS } from '../defaults.ts';
import type { Config } from '../defaults.ts';
import type { Database } from '../store/db.ts';
import type { EmbeddingRow, LoreEntry } from '../types.ts';
import { serial, simpleHash } from '../util.ts';
import { errorMessage, isRecord, sleep } from '../../../lib/util.ts';
import type { CostContext, CostLog } from './cost.ts';
import { embeddingChoice, featureRef } from './generate.ts';

export interface EmbeddingOpts {
  /** The ID of the ai plugin's Gemini connection to ask. */
  credential?: string;
  model?: string;
  dimensions?: number;
  taskType?: string;
  maxRetries?: number;
  timeoutMs?: number;
  costContext?: CostContext | null;
  /** Run now instead of after the calls already waiting. */
  skipEmbeddingQueue?: boolean;
  embeddingBatchSize?: number;
  embeddingBatchGapMs?: number;
}

/** Resolves to one unit-length vector per text. Rejects when the API fails. */
export type EmbedTexts = (
  texts: Array<string>,
  opts?: EmbeddingOpts,
) => Promise<Array<Array<number>>>;

function normalizeVector(vector: Array<number>): Array<number> {
  let norm = 0;
  for (let i = 0; i < vector.length; i++) {
    norm += vector[i] * vector[i];
  }
  norm = Math.sqrt(norm);
  return norm === 0 ? vector : vector.map((value) => value / norm);
}

/** Whether a failed embedding call is worth repeating later: rate limits, server errors, time limits, and network trouble. */
export function isTransientEmbeddingFailure(error: unknown): boolean {
  return isRecord(error) && error.transient === true;
}

/**
 * The embedding calls, which the ai plugin makes on the connection a call names and retries as
 * often as the call allows. Here they are queued, their vectors scaled to unit length, and their
 * cost logged from the tokens the provider reported.
 */
export function createEmbedTexts(ai: Pick<Ai, 'embed'>, costs: CostLog): EmbedTexts {
  /** One embedding call at a time, at most one a second, to stay under the API's rate limit. */
  const queue = serial(1000);

  async function embedNow(
    texts: Array<string>,
    opts: EmbeddingOpts,
  ): Promise<Array<Array<number>>> {
    const model = opts.model || CORE_DEFAULTS.embeddingModel;
    if (!opts.credential) {
      throw new Error('API 키 누락');
    }
    const result = await ai.embed(texts, {
      credential: opts.credential,
      model,
      dimensions: opts.dimensions || CORE_DEFAULTS.embeddingDimensions,
      task: opts.taskType || CORE_DEFAULTS.embeddingTaskType,
      timeoutMs: opts.timeoutMs || 45_000,
      retries: opts.maxRetries ?? 4,
      feature: featureRef(null, 'embed'),
    });
    try {
      const ctx = opts.costContext || { feature: 'embed', chatKey: 'global' };
      // Only the tokens the provider reported are logged. An answer without them is logged as a call of unknown cost, never with a guess.
      for (const usage of result.usage) {
        costs.record({
          chatKey: ctx.chatKey,
          feature: ctx.feature,
          model,
          inTok: usage.tokens === 'reported' ? usage.inTok : 0,
          outTok: usage.tokens === 'reported' ? usage.outTok : 0,
          uncounted: usage.tokens !== 'reported',
        });
      }
    } catch {
      // The cost log is not worth failing an embedding for.
    }
    if (!result.ok) {
      throw Object.assign(
        new Error(
          `${texts.length === 1 ? '임베딩 API 실패' : '배치 임베딩 API 실패'}: ${result.error.message}`,
        ),
        { status: result.error.status, transient: result.error.retryable },
      );
    }
    return result.value.vectors.map(normalizeVector);
  }

  return (texts, opts = {}) =>
    opts.skipEmbeddingQueue ? embedNow(texts, opts) : queue(() => embedNow(texts, opts));
}

/**
 * The embedding options the settings call for, with the ID of the Gemini connection they choose
 * among the ai plugin's. The ID is empty when there is none, the one chosen has no key, or the one
 * chosen was removed: no other is taken in its place.
 */
export function buildEmbeddingOpts(
  config: Config,
  resolve: Ai['resolve'],
  overrides: EmbeddingOpts = {},
  costContext: CostContext | null = null,
): EmbeddingOpts {
  const chosen = resolve('embed', embeddingChoice(config));
  return {
    credential: chosen.ok ? chosen.connection.id : '',
    model: config.embeddingModel || 'gemini-embedding-001',
    costContext,
    ...overrides,
  };
}

// region Stored embeddings

type Field = EmbeddingField;
const FIELDS: Array<Field> = ['summary', 'condition'];

function documentTaskType(opts: EmbeddingOpts): string | undefined {
  return (opts.model || '').includes('embedding-001') ? 'RETRIEVAL_DOCUMENT' : opts.taskType;
}

function isFresh(
  existing: EmbeddingRow | undefined,
  entry: LoreEntry,
  text: string,
  model: string,
  taskType: string | undefined,
): boolean {
  if (!existing || !text) {
    return false;
  }
  const taskTypeMismatch =
    taskType != null && existing.taskType != null && existing.taskType !== taskType;
  return !(
    (existing.sourceHash || existing.hash) !== simpleHash(text) ||
    (existing.model && existing.model !== model) ||
    taskTypeMismatch ||
    existing.schemaVersion !== EMBEDDING_SCHEMA_VERSION ||
    existing.packName !== entry.packName
  );
}

function embeddingRow(
  entry: LoreEntry,
  field: Field,
  text: string,
  model: string,
  taskType: string | undefined,
  vector: Array<number>,
  existing?: EmbeddingRow,
): Omit<EmbeddingRow, 'id'> & { id?: number } {
  return {
    id: existing?.id,
    entryId: entry.id,
    field,
    packName: entry.packName,
    entryUpdatedAt: entry.lastUpdated || entry.ts || 0,
    sourceHash: simpleHash(text),
    hash: simpleHash(text),
    schemaVersion: EMBEDDING_SCHEMA_VERSION,
    model,
    taskType,
    updatedAt: Date.now(),
    vector,
  };
}

function needsCondition(entry: LoreEntry): boolean {
  return (
    (entry.type === 'promise' || entry.type === 'prom') && !!buildEmbeddingText(entry, 'condition')
  );
}

const storedRow = (db: Database, entryId: number, field: Field) =>
  db.embeddings.filter((row) => row.entryId === entryId && row.field === field)[0];

/** Removes vectors whose entry is gone, moved, or changed, or that another model made. Returns how many. */
export function cleanupStaleEmbeddings(
  db: Database,
  packName: string | null,
  model: string = CORE_DEFAULTS.embeddingModel,
): number {
  return db.embeddings.deleteWhere((row) => {
    const entry = db.entries.get(row.entryId);
    if (packName && (entry ? entry.packName : row.packName) !== packName) {
      return false;
    }
    return (
      !entry ||
      (!!row.packName && row.packName !== entry.packName) ||
      (row.sourceHash || row.hash) !== simpleHash(buildEmbeddingText(entry, row.field)) ||
      (!!model && !!row.model && row.model !== model)
    );
  });
}

export interface Embeddings {
  /** Makes one entry's vectors current. */
  ensure(entry: LoreEntry, opts: EmbeddingOpts): Promise<void>;
  /** Makes a pack's vectors current, in batches. Resolves to the number of entries embedded. */
  embedPack(
    packName: string,
    opts: EmbeddingOpts,
    onProgress?: (done: number, total: number) => void,
  ): Promise<number>;
}

export function createEmbeddings(
  db: Database,
  embedTexts: EmbedTexts,
  wait: (ms: number) => Promise<void> = sleep,
): Embeddings {
  async function ensure(entry: LoreEntry, opts: EmbeddingOpts): Promise<void> {
    const taskType = documentTaskType(opts);
    const model = opts.model || CORE_DEFAULTS.embeddingModel;
    for (const field of FIELDS) {
      if (field === 'condition' && !needsCondition(entry)) {
        continue;
      }
      const text = buildEmbeddingText(entry, field);
      if (!text) {
        return;
      }
      const existing = storedRow(db, entry.id, field);
      if (isFresh(existing, entry, text, model, taskType)) {
        continue;
      }
      const [vector] = await embedTexts([text], { ...opts, taskType, model });
      db.embeddings.put(
        embeddingRow(entry, field, text, model, taskType, vector, storedRow(db, entry.id, field)),
      );
    }
  }

  return {
    ensure,
    async embedPack(packName, opts, onProgress) {
      const taskType = documentTaskType(opts);
      const model = opts.model || CORE_DEFAULTS.embeddingModel;
      const entries = db.entries.filter((entry) => entry.packName === packName);
      const pendingOf = (field: Field) =>
        entries.filter((entry) => {
          if (field === 'condition' && !needsCondition(entry)) {
            return false;
          }
          const text = buildEmbeddingText(entry, field);
          return !!text && !isFresh(storedRow(db, entry.id, field), entry, text, model, taskType);
        });
      const required = new Map<number, Set<Field>>();
      FIELDS.forEach((field) =>
        pendingOf(field).forEach((entry) => {
          const fields = required.get(entry.id) || new Set<Field>();
          fields.add(field);
          required.set(entry.id, fields);
        }),
      );
      const total = required.size;
      if (!total) {
        cleanupStaleEmbeddings(db, packName, model);
        onProgress?.(0, 0);
        return 0;
      }
      const completed = new Set<number>();
      const failed: Array<{ entry: LoreEntry; error: unknown }> = [];
      const failedIds = new Set<number>();
      const markDone = (entry: LoreEntry, field: Field) => {
        const fields = required.get(entry.id);
        if (!fields) {
          return;
        }
        fields.delete(field);
        if (!fields.size) {
          completed.add(entry.id);
        }
        onProgress?.(completed.size, total);
      };
      const batchSize = Math.max(1, opts.embeddingBatchSize || 5);
      const batchGapMs = Math.max(0, opts.embeddingBatchGapMs ?? 1200);

      for (const field of FIELDS) {
        const pending = pendingOf(field).filter((entry) => !failedIds.has(entry.id));
        for (let i = 0; i < pending.length; i += batchSize) {
          const batch = pending.slice(i, i + batchSize);
          try {
            const texts = batch.map((entry) => buildEmbeddingText(entry, field));
            const vectors = await embedTexts(texts, { ...opts, taskType, model });
            batch.forEach((entry, index) => {
              db.embeddings.put(
                embeddingRow(
                  entry,
                  field,
                  texts[index],
                  model,
                  taskType,
                  vectors[index],
                  storedRow(db, entry.id, field),
                ),
              );
              markDone(entry, field);
            });
          } catch (batchError) {
            // A rate limit or outage will fail every entry the same way, so stop instead of retrying each.
            if (isTransientEmbeddingFailure(batchError)) {
              throw batchError;
            }
            for (const entry of batch) {
              try {
                await ensure(entry, { ...opts, model });
                FIELDS.forEach((done) => markDone(entry, done));
              } catch (entryError) {
                failedIds.add(entry.id);
                failed.push({ entry, error: entryError });
              }
            }
          }
          if (batchGapMs > 0 && i + batchSize < pending.length) {
            await wait(batchGapMs);
          }
        }
      }
      if (failed.length) {
        const names = failed
          .slice(0, 3)
          .map((item) => item.entry.name || '이름 없는 로어')
          .join(', ');
        throw new Error(
          `검색 준비 실패: ${failed.length}개 항목 (${names}) / ${errorMessage(failed[0].error)}`,
        );
      }
      cleanupStaleEmbeddings(db, packName, model);
      return completed.size;
    },
  };
}
