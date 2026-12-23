// Readers: how lore entries, which models write, become typed when they come in from a model's
// answer, a backup, or the entry editor. Data the userscript or this plugin writes in a fixed
// format, such as a backup's other tables and the cloud server's answers, is taken as written. Each
// reader is a Valibot schema. A value of the schema's type passes, the near misses models produce
// are converted (a number for a string), and anything else fails; `read` returns undefined then.
// The code past a reader relies on the types and checks nothing again.
//
// Objects, lists and maps keep the userscript's leniency: a field or member of another type is left
// out instead of failing the whole value, and keys without a schema are copied as they are, in
// their order. Valibot's looseObject differs on all of these: it accepts an array, drops a
// `constructor` key, moves unknown keys last, and fails when one field fails.
import * as v from 'valibot';
import { isRecord } from '../../../lib/util.ts';

/** A reader: a schema of any input whose output is T. */
export type Schema<T> = v.GenericSchema<unknown, T>;
/** What field schemas produce: each field optional, of the type its schema outputs. */
type Fields<E extends Record<string, Schema<unknown>>> = { [K in keyof E]?: v.InferOutput<E[K]> };

/** What `schema` makes of `value`, or undefined when the value does not have its type. */
export function read<T>(schema: Schema<T>, value: unknown): T | undefined {
  const result = v.safeParse(schema, value);
  return result.success ? result.output : undefined;
}

/**
 * A schema that converts what `schema` outputs with `convert`, which returns undefined when the
 * value does not have the type, such as a row without the field that identifies it.
 */
export function refine<I, O>(schema: Schema<I>, convert: (value: I) => O | undefined): Schema<O> {
  return v.pipe(
    schema,
    v.rawTransform(({ dataset, addIssue, NEVER }) => {
      const out = convert(dataset.value);
      if (out !== undefined) {
        return out;
      }
      addIssue();
      return NEVER;
    }),
  );
}

/** A plain object: not null and not an array. */
export const record = v.custom<Record<string, unknown>>(isRecord);

/** Any number, NaN included, which Valibot's number() rejects. */
const anyNumber = v.custom<number>((value) => typeof value === 'number');

export const text = v.union([v.string(), v.pipe(anyNumber, v.transform(String))]);

export const number = v.union([
  anyNumber,
  v.pipe(
    v.string(),
    v.check((value) => value.trim() !== ''),
    v.transform(Number),
    v.check((value) => Number.isFinite(value)),
  ),
]);

export const exactNumber = anyNumber;

export const flag = v.boolean();

export const anything = v.nonNullish(v.unknown());

/** A list of the members that have the item's type. */
export function list<T>(item: Schema<T>): Schema<Array<T>> {
  return v.pipe(
    v.array(v.unknown()),
    v.transform((values) =>
      values
        .map((value) => read(item, value))
        .filter((member): member is T => member !== undefined),
    ),
  );
}

/** An object of the values that have the item's type. */
export function map<T>(item: Schema<T>): Schema<Record<string, T>> {
  return v.pipe(
    record,
    v.transform((value) => {
      const out: Record<string, T> = {};
      for (const [key, raw] of Object.entries(value)) {
        const member = read(item, raw);
        if (member !== undefined) {
          out[key] = member;
        }
      }
      return out;
    }),
  );
}

/**
 * An object whose type is what its field schemas say. A field of another type is left out; keys
 * without a schema are copied as they are.
 */
export function object<E extends Record<string, Schema<unknown>>>(entries: E): Schema<Fields<E>> {
  const schemas = Object.entries(entries);
  const fields: Schema<Record<string, unknown>> = v.pipe(
    record,
    v.transform((value) => {
      const out = { ...value };
      for (const [key, schema] of schemas) {
        if (!(key in value)) {
          continue;
        }
        const result = v.safeParse(schema, value[key]);
        if (result.success) {
          out[key] = result.output;
        } else {
          delete out[key];
        }
      }
      return out;
    }),
  );
  return fields;
}
