// Which characters have met, per chat, as extraction records them. Nothing here reads them: they travel in backups, for the userscript.
import type { Database } from '../store/db.ts';

export function recordEncounter(
  db: Database,
  char1: string,
  char2: string,
  chatKey: string,
  turn: number,
  now: number,
): void {
  // A pair is stored once, in this order.
  const [first, second] = [char1.trim(), char2.trim()].sort((a, b) => a.localeCompare(b));
  if (!first || !second) {
    return;
  }
  const existing = db.encounters
    .all()
    .find((row) => row.chatKey === chatKey && row.char1 === first && row.char2 === second);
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
