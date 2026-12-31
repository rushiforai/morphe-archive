// What still holds in a room, for the 지금 상태 filter of its memory page: who has and where things are,
// how one feels about another, and the promises that still bind. It reads only the roles, values, and
// phases the learner stored, never the text of a memory, so a scene that retells an earlier handover
// or a report of one moves nothing here.
import { ADDRESSES } from '../store/view.ts';
import type { Entry, Known, RoomView } from '../store/view.ts';
import { PHASES } from './words.ts';

/** A memory that still holds. */
export interface CurrentRow {
  entry: Entry;
  /** What its stored roles and value or phase say. */
  about: string;
  /** A line for each person or thing it names that shares its name with another, to tell them apart. */
  namesakes: ReadonlyArray<string>;
}

/** The memories that still hold, by what they say, without the groups that have none. */
export function currentOf(
  view: RoomView,
): Array<{ title: string; rows: ReadonlyArray<CurrentRow> }> {
  const byRevision = new Map(view.known.map((row) => [row.revision, row]));
  const entities = new Map(
    view.known.filter((row) => row.kind === 'entity').map((row) => [row.nodeId, row]),
  );
  const named = new Map<string, number>();
  entities.forEach(({ title }) => named.set(title, (named.get(title) || 0) + 1));
  const phases = new Map(
    view.known
      .filter((row) => row.predicate === 'phase')
      .map((row) => [targetOf(row, 'subject'), row.value || '']),
  );
  const shared = (entity: Known) => (named.get(entity.title) || 0) > 1;
  const nameOf = (entity: Known) =>
    shared(entity) ? `${entity.title} (r${entity.revision})` : entity.title;

  const rowsOf = (
    kind: string,
    roles: ReadonlyArray<string>,
    say: (names: ReadonlyArray<string>, row: Known) => string,
  ) =>
    view.entries.flatMap((entry): Array<CurrentRow> => {
      const row = byRevision.get(entry.revision);
      if (!row || (row.kind === 'state' ? row.predicate : row.kind) !== kind) {
        return [];
      }
      const linked = roles.flatMap((role) => entities.get(targetOf(row, role) || '') || []);
      const about = say(linked.map(nameOf), row);
      const namesakes = [...new Set(linked.filter(shared))].map(
        (entity) => `${nameOf(entity)}: ${entity.body}`,
      );
      return about ? [{ entry, about, namesakes }] : [];
    });

  return [
    {
      title: '가진 물건',
      rows: rowsOf(
        'held_by',
        ['subject', 'holder'],
        ([thing, holder]) => `${thing} · 가진 사람 ${holder}`,
      ),
    },
    {
      title: '있는 곳',
      rows: rowsOf(
        'located_in',
        ['subject', 'place'],
        ([subject, place]) => `${subject} · 있는 곳 ${place}`,
      ),
    },
    {
      title: '관계',
      rows: ['relationship', ADDRESSES].flatMap((predicate) =>
        rowsOf(
          predicate,
          ['subject', 'qualifier'],
          (names, row) => `${names.join(' → ')} · ${row.value || ''}`,
        ),
      ),
    },
    {
      title: '남은 약속',
      rows: rowsOf('promise', ['actor', 'recipient'], (names, row) => {
        const phase = PHASES[phases.get(row.nodeId) || ''];
        return phase ? `${phase} · ${names.join(' → ')}` : '';
      }),
    },
  ].filter((group) => group.rows.length);
}

const targetOf = (row: Known, role: string): string | undefined =>
  row.roles.find((each) => each.name === role)?.target;
