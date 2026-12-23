// Which characters have met, per chat, as extraction records them. Nothing here reads them: they travel in backups, for the userscript.
import type { Database } from '../store/db.ts';
import type { EncounterRow } from '../types.ts';

/** A pair is stored once, in this order. */
function orderedPair(char1: string, char2: string): [string, string] {
  const [first, second] = [char1.trim(), char2.trim()].sort((a, b) => a.localeCompare(b));
  return [first, second];
}

function findEncounter(
  db: Database,
  char1: string,
  char2: string,
  chatKey = '',
): EncounterRow | null {
  const [first, second] = orderedPair(char1, char2);
  if (!first || !second) {
    return null;
  }
  const match = (scope: string, a: string, b: string) =>
    db.encounters
      .all()
      .find((row) => (row.chatKey || '') === scope && row.char1 === a && row.char2 === b);
  // Rows from before encounters were per chat have no chat key and were stored in either order.
  return match(chatKey, first, second) || (chatKey ? null : match('', second, first)) || null;
}

export function recordEncounter(
  db: Database,
  char1: string,
  char2: string,
  chatKey: string,
  turn: number,
  now: number = Date.now(),
): void {
  const [first, second] = orderedPair(char1, char2);
  if (!first || !second) {
    return;
  }
  const existing = findEncounter(db, first, second, chatKey);
  if (existing) {
    db.encounters.update(existing.id, {
      lastSeenTurn: turn,
      totalEncounters: (existing.totalEncounters || 1) + 1,
      lastSeenAt: now,
    });
    return;
  }
  db.encounters.put({
    chatKey,
    char1: first,
    char2: second,
    location: '',
    introducer: '',
    turnApprox: turn,
    firstMetTurn: turn,
    lastSeenTurn: turn,
    totalEncounters: 1,
    impressions: {},
    timestamp: now,
    lastSeenAt: now,
  });
}
