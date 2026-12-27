import { createParser } from 'eventsource-parser';
import * as v from 'valibot';
import { isRecord } from '../../lib/util.ts';

/**
 * The data of each event in a server-sent event stream, an event's `data:` lines joined by
 * newlines. An event the stream ends without a blank line after counts too.
 */
export function sseData(body: string): Array<string> {
  const data: Array<string> = [];
  createParser({ onEvent: (event) => data.push(event.data) }).feed(`${body}\n\n`);
  return data;
}

/** The object a JSON text holds, or an empty one for any other text. */
export function parse(body: string): Record<string, unknown> {
  try {
    const parsed: unknown = JSON.parse(body);
    return isRecord(parsed) ? parsed : {};
  } catch {
    return {};
  }
}

/** A plain object: not null and not an array, which Valibot's object takes. */
export const record = v.custom<Record<string, unknown>>(isRecord);

/** A text field as typed, or '' when it is missing or of another type. */
export const textField = v.fallback(v.string(), '');

/** A text field trimmed, or '' when it is missing or of another type. */
export const lineField = v.fallback(v.pipe(v.string(), v.trim()), '');

/**
 * A list of the objects that have the item's type and an ID, the first of each ID only; [] for a
 * value that is not a list. Valibot's array fails on one bad member.
 */
export function listById<T extends { id: string }>(
  item: v.GenericSchema<Record<string, unknown>, T>,
) {
  const member = v.pipe(
    record,
    item,
    v.check(({ id }) => id !== ''),
  );
  return v.fallback(
    v.pipe(
      v.array(v.unknown()),
      v.transform((values) => {
        const list: Array<T> = [];
        for (const value of values) {
          const result = v.safeParse(member, value);
          if (result.success && !list.some((known) => known.id === result.output.id)) {
            list.push(result.output);
          }
        }
        return list;
      }),
    ),
    (): Array<T> => [],
  );
}
