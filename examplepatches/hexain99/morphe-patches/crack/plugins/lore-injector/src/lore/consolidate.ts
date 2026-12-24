// 로어 관리 > 중복 정리: merging entries the user picked into one, with a model writing the merged
// entry. Follows the userscript's lore merge (로어 병합): its prompt, what it stores, and one undo.
import type { Ai } from '../../../ai/src/api.ts';
import { combineMerged, findMergeCandidates } from '../core/consolidate.ts';
import type { MergeCandidates } from '../core/consolidate.ts';
import { embeddingSourceHash } from '../core/embedding-text.ts';
import { read } from '../core/read.ts';
import { entryDraft } from '../core/read-entry.ts';
import { buildEmbeddingOpts } from '../providers/embed.ts';
import type { Embeddings } from '../providers/embed.ts';
import { apiMissingReason, buildGenerationOpts } from '../providers/generate.ts';
import type { Generate } from '../providers/generate.ts';
import { parseJsonLoose } from '../providers/json.ts';
import { saveEntryVersion } from '../store/history.ts';
import { updatePackCount } from '../store/packs.ts';
import type { Store } from '../store/store.ts';
import type { EntryDraft, EntryVersionRow, LoreEntry } from '../types.ts';
import * as prompts from '../upstream/prompts.ts';
import { cloneJson } from '../util.ts';
import { errorMessage, isRecord } from '../../../lib/util.ts';
import type { ChatState } from './chat-state.ts';

export interface ConsolidatorDeps {
  store: Store;
  state: ChatState;
  generate: Generate;
  /** Which of the ai plugin's connections a stored choice stands for now, or why none. */
  resolve: Ai['resolve'];
  embeddings: Embeddings;
  now?: () => number;
}

export interface Consolidator {
  /** The entries of the packs that are on for the chat: what can be merged from it. */
  entries(chatKey: string): Array<LoreEntry>;
  /** Which of the entries resemble another of their kind, by the vectors that are current. */
  candidates(entries: Array<LoreEntry>, threshold: number): MergeCandidates;
  /** Asks a model to merge the entries into one. Stores nothing. Rejects with the reason to show the user. */
  preview(entries: Array<LoreEntry>): Promise<EntryDraft>;
  /**
   * Stores the merged entry in place of `target` and deletes the other entries. The entries'
   * vectors go, since they describe text that changed. Returns the stored entry.
   */
  apply(entries: Array<LoreEntry>, target: LoreEntry, merged: EntryDraft): LoreEntry;
  /**
   * How many entries undoing the last merge would bring back; 0 when there is none to undo, or when
   * the lore it touched has changed since, so undoing it would lose that change.
   */
  undoable(): number;
  /** Takes the last merge back. Returns the packs it touched, none when `undoable` is 0. */
  undo(): Array<string>;
  /** Makes the packs' vectors current again after a merge or an undo, and says how that went. */
  reembed(packNames: Array<string>, onProgress?: (text: string) => void): Promise<string>;
}

/** The last merge, kept until the next one or until the app closes, as the userscript keeps it. */
interface Undo {
  mergedId: number;
  /** What the merge stored, as `contentOf` gives it. */
  mergedContent: string;
  originals: Array<LoreEntry>;
  /** The earlier versions of the entries the merge deleted. */
  versions: Array<EntryVersionRow>;
  /** Per pack of the originals, the IDs of the entries the merge left in it. */
  left: Map<string, Set<number>>;
  /** The entries table's `replacements` at the merge. */
  replacements: number;
}

/** An entry's content, to tell whether it was edited. Injecting an entry only notes the turn. */
const contentOf = (entry: LoreEntry) => JSON.stringify({ ...entry, lastMentionedTurn: undefined });

export function createConsolidator(deps: ConsolidatorDeps): Consolidator {
  const { store, state, generate, resolve, embeddings } = deps;
  const { db } = store;
  const now = deps.now || Date.now;
  let last: Undo | null = null;

  /** The last merge, while the lore it touched is still as the merge left it. */
  function current(): Undo | null {
    if (!last || last.replacements !== db.entries.replacements()) {
      return null;
    }
    const { mergedId, mergedContent, originals, left } = last;
    const merged = db.entries.get(mergedId);
    if (!merged || contentOf(merged) !== mergedContent) {
      return null;
    }
    if (originals.some(({ id }) => id !== mergedId && db.entries.get(id))) {
      return null;
    }
    // A pack that lost every entry the merge left in it was deleted, renamed, or restored. One the
    // merge emptied may be gone, since listing the packs removes it, but entries in it are newer.
    const packsKept = Array.from(left).every(([packName, ids]) => {
      const rows = db.entries.filter((entry) => entry.packName === packName);
      return ids.size ? rows.some((entry) => ids.has(entry.id)) : !rows.length;
    });
    return packsKept ? last : null;
  }

  return {
    entries(chatKey) {
      const packs = state.activePacks(chatKey);
      return db.entries.filter((entry) => packs.includes(entry.packName));
    },

    candidates(entries, threshold) {
      const byId = new Map(entries.map((entry) => [entry.id, entry]));
      const vectors = new Map<number, Array<number>>();
      db.embeddings.all().forEach((row) => {
        if (row.field !== 'summary') {
          return;
        }
        const entry = byId.get(row.entryId);
        if (!entry || (row.packName && row.packName !== entry.packName)) {
          return;
        }
        // A vector made from text the entry no longer has says nothing about it.
        if ((row.sourceHash || row.hash) === embeddingSourceHash(entry, 'summary')) {
          vectors.set(entry.id, row.vector);
        }
      });
      return findMergeCandidates(entries, vectors, threshold);
    },

    async preview(entries) {
      const config = store.settings.config;
      const missing = apiMissingReason(config, resolve, 'generate');
      if (missing) {
        throw new Error(missing);
      }
      const clean = entries.map(
        ({ id: _id, packName: _packName, project: _project, enabled: _enabled, ...rest }) => rest,
      );
      const opts = buildGenerationOpts(
        config,
        { maxRetries: 2 },
        { feature: 'merge', chatKey: 'global' },
      );
      const res = await generate(prompts.MERGE_PROMPT + JSON.stringify(clean, null, 2), opts);
      if (!res.text) {
        throw new Error(`AI 병합 응답 없음: ${res.error || '알 수 없는 오류'}`);
      }
      const parsed = parseJsonLoose(res.text);
      const draft = isRecord(parsed) ? read(entryDraft, parsed) : undefined;
      if (!draft) {
        throw new Error(`AI 병합 응답을 읽을 수 없음: ${res.text.slice(0, 100)}`);
      }
      return combineMerged(draft, entries);
    },

    apply(entries, target, merged) {
      const originals = cloneJson(entries);
      const removed = new Set(
        entries.filter((entry) => entry.id !== target.id).map((entry) => entry.id),
      );
      const versions = cloneJson(db.entryVersions.filter((row) => removed.has(row.entryId)));
      entries.forEach((entry) => saveEntryVersion(db, entry, 'pre_merge', now()));
      const stored = db.entries.put({
        ...merged,
        id: target.id,
        name: merged.name ?? target.name,
        type: merged.type ?? target.type,
        packName: target.packName,
        project: target.project,
        enabled: target.enabled !== false,
        lastUpdated: now(),
      });
      const ids = new Set(entries.map((entry) => entry.id));
      db.entries.deleteWhere((entry) => removed.has(entry.id));
      db.entryVersions.deleteWhere((row) => removed.has(row.entryId));
      db.embeddings.deleteWhere((row) => ids.has(row.entryId));
      const left = new Map<string, Set<number>>();
      new Set(entries.map((entry) => entry.packName)).forEach((packName) => {
        updatePackCount(db, packName);
        const rows = db.entries.filter((entry) => entry.packName === packName);
        left.set(packName, new Set(rows.map((entry) => entry.id)));
      });
      last = {
        mergedId: target.id,
        mergedContent: contentOf(stored),
        originals,
        versions,
        left,
        replacements: db.entries.replacements(),
      };
      return stored;
    },

    undoable: () => current()?.originals.length ?? 0,

    undo() {
      const undo = current();
      if (!undo) {
        return [];
      }
      const { mergedId, originals, versions } = undo;
      const ids = new Set(originals.map((entry) => entry.id).concat(mergedId));
      db.entries.delete(mergedId);
      originals.forEach((entry) => db.entries.put(entry));
      versions.forEach((row) => db.entryVersions.put(row));
      db.embeddings.deleteWhere((row) => ids.has(row.entryId));
      const packs = Array.from(new Set(originals.map((entry) => entry.packName)));
      packs.forEach((packName) => updatePackCount(db, packName));
      last = null;
      return packs;
    },

    async reembed(packNames, onProgress) {
      const config = store.settings.config;
      const packs = Array.from(new Set(packNames)).filter(
        (packName) => db.entries.filter((entry) => entry.packName === packName).length,
      );
      const missing = apiMissingReason(config, resolve, 'embed');
      if (missing) {
        return `검색 준비 생략: ${missing}`;
      }
      try {
        const opts = buildEmbeddingOpts(
          config,
          resolve,
          { model: config.embeddingModel || 'gemini-embedding-001' },
          { feature: 'embed', chatKey: 'global' },
        );
        let count = 0;
        for (const packName of packs) {
          onProgress?.(`검색 준비 중: ${packName}`);
          count += await embeddings.embedPack(packName, opts);
        }
        return `검색 준비 ${count}개 갱신 완료.`;
      } catch (error) {
        return `검색 준비 갱신 실패: ${errorMessage(error)}`;
      }
    },
  };
}
