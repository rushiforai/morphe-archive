// Deletes what no room can read any more: checkpoints off every chain, with their revisions,
// excerpts, cues, links, and pins, and the vectors of models no pack is any more. A rewind or an
// import leaves such checkpoints behind, and an upgrade that replaced a pack's weights leaves such
// vectors. A vector of a pack stays with its revision, whichever pack its rooms choose now, so a
// room that switches back finds it. A vector is shared by the revisions that say its text
// (`shared_vector`), so what goes first is a revision's link to it, and the vector with its last link.
//
// A checkpoint stays while a room's head reaches it, while the change history of a room shows it
// (what a rewind on the room's chain took back, store/changelog.ts), or while it is a release a
// collection or any of those checkpoints uses. So a fork keeps what it shares with its original,
// whatever the original does.
import { PACKS, spaceOf } from '../embed/packs.ts';

export interface Swept {
  checkpoints: number;
  revisions: number;
  vectors: number;
}

/**
 * The checkpoints that stay. `chain` is every room's chain; `shown` adds the chains the rewinds on
 * those left, which the change history reads; `live` adds the releases of collections that exist
 * and those pinned along `shown`.
 */
const LIVE = `WITH RECURSIVE
chain(id) AS (
  SELECT head FROM room
  UNION
  SELECT c.parent_id FROM chain h JOIN checkpoint c ON c.id = h.id WHERE c.parent_id IS NOT NULL
),
shown(id) AS (
  SELECT id FROM chain
  UNION
  SELECT c.rewound_from FROM chain h JOIN checkpoint c ON c.id = h.id WHERE c.rewound_from IS NOT NULL
  UNION
  SELECT c.parent_id FROM shown s JOIN checkpoint c ON c.id = s.id WHERE c.parent_id IS NOT NULL
),
live(id) AS (
  SELECT id FROM shown
  UNION
  SELECT head FROM collection
  UNION
  SELECT p.release FROM shown s JOIN pin p ON p.checkpoint_id = s.id WHERE p.release IS NOT NULL
  UNION
  SELECT c.parent_id FROM live l JOIN checkpoint c ON c.id = l.id WHERE c.parent_id IS NOT NULL
)`;

const DEAD = `SELECT id FROM checkpoint WHERE id NOT IN (SELECT id FROM live)`;
const DEAD_REVISIONS = `SELECT id FROM revision WHERE checkpoint_id IN (${DEAD})`;

/**
 * In the order foreign keys allow. A rewind that stays only because another rewind left it forgets
 * the head it left itself: no room's history shows it. Deleting a revision deletes its vectors.
 */
const DELETE_UNREACHED = [
  `DELETE FROM evidence WHERE rev IN (${DEAD_REVISIONS})`,
  // What a checkpoint that goes confirmed of a revision that stays.
  `DELETE FROM evidence WHERE span_id IN (SELECT id FROM span WHERE checkpoint_id IN (${DEAD}))`,
  `DELETE FROM cue WHERE rev IN (${DEAD_REVISIONS})`,
  `DELETE FROM role WHERE rev IN (${DEAD_REVISIONS})`,
  `DELETE FROM span WHERE checkpoint_id IN (${DEAD})`,
  `DELETE FROM pin WHERE checkpoint_id IN (${DEAD})`,
  `UPDATE checkpoint SET rewound_from = NULL WHERE rewound_from IN (${DEAD})`,
].map((statement) => `${LIVE} ${statement}`);

const DELETE_REVISIONS = `${LIVE} DELETE FROM revision WHERE checkpoint_id IN (${DEAD})`;
const DELETE_CHECKPOINTS = `${LIVE} DELETE FROM checkpoint WHERE id IN (${DEAD})`;
const DELETE_NODES = `DELETE FROM node WHERE NOT EXISTS (SELECT 1 FROM revision r WHERE r.node_id = node.id) AND NOT EXISTS (SELECT 1 FROM role o WHERE o.target = node.id)`;

const DELETE_UNSHARED =
  'DELETE FROM shared_vector WHERE NOT EXISTS (SELECT 1 FROM vector_ref r WHERE r.space = shared_vector.space AND r.digest = shared_vector.digest)';

/** How many revisions have a vector. */
const vectorCount = async (tx: PalaceDatabase) =>
  Number((await tx.values('SELECT count(*) FROM vector_ref'))[0][0]);

/** Deletes unreachable checkpoints and the vectors of models no pack is in one transaction. Resolves to how much went. */
export function sweep(db: PalaceDatabase): Promise<Swept> {
  return db.transaction(async (tx) => {
    const vectorsBefore = await vectorCount(tx);
    for (const statement of DELETE_UNREACHED) {
      await tx.execute(statement);
    }
    await tx.execute(DELETE_REVISIONS);
    const revisions = Number((await tx.values('SELECT changes()'))[0][0]);
    const checkpoints = await tx.execute(DELETE_CHECKPOINTS);
    if (revisions) {
      await tx.execute(DELETE_NODES);
    }

    if (vectorsBefore) {
      const spaces = PACKS.map(spaceOf);
      await tx.execute(
        `DELETE FROM vector_ref WHERE space NOT IN (${spaces.map(() => '?').join(',')})`,
        spaces,
      );
    }
    await tx.execute(DELETE_UNSHARED);
    return {
      checkpoints,
      revisions,
      vectors: vectorsBefore ? vectorsBefore - (await vectorCount(tx)) : 0,
    };
  });
}
