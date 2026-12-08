import { createHash } from 'node:crypto';

function assertString(value: string): void {
  if (!value.isWellFormed())
    throw new Error('Canonical JSON cannot encode an unpaired surrogate');
}

/** Serialize JSON values without coercion, omission, or array reordering. */
export function canonicalJson(value: unknown): string {
  const active = new Set<object>();
  function render(item: unknown, depth: number): string {
    if (item === null) return 'null';
    if (typeof item === 'string') {
      assertString(item);
      return JSON.stringify(item);
    }
    if (typeof item === 'boolean') return String(item);
    if (typeof item === 'number') {
      if (!Number.isFinite(item) || Object.is(item, -0))
        throw new Error('Canonical JSON requires finite, lossless numbers');
      return JSON.stringify(item);
    }
    if (typeof item !== 'object')
      throw new Error('Canonical JSON accepts JSON values only');
    if (active.has(item))
      throw new Error('Canonical JSON cannot encode cycles');
    active.add(item);
    try {
      const indent = '  '.repeat(depth);
      const childIndent = '  '.repeat(depth + 1);
      if (Array.isArray(item)) {
        if (
          Reflect.ownKeys(item).some(
            (key) =>
              key !== 'length' &&
              (typeof key !== 'string' ||
                !/^(0|[1-9][0-9]*)$/.test(key) ||
                Number(key) >= item.length),
          )
        )
          throw new Error('Canonical JSON cannot encode array properties');
        const values: string[] = [];
        for (let index = 0; index < item.length; index++) {
          const descriptor = Object.getOwnPropertyDescriptor(
            item,
            String(index),
          );
          if (!descriptor || !('value' in descriptor) || !descriptor.enumerable)
            throw new Error(
              'Canonical JSON cannot encode sparse or accessor arrays',
            );
          values.push(render(descriptor.value, depth + 1));
        }
        return values.length
          ? `[\n${childIndent}${values.join(`,\n${childIndent}`)}\n${indent}]`
          : '[]';
      }
      const prototype = Object.getPrototypeOf(item);
      if (prototype !== Object.prototype && prototype !== null)
        throw new Error('Canonical JSON requires plain objects');
      const keys = Reflect.ownKeys(item);
      if (keys.some((key) => typeof key !== 'string'))
        throw new Error('Canonical JSON cannot encode symbol keys');
      const names = keys as string[];
      for (const key of names) assertString(key);
      const sorted = names.sort((a, b) =>
        Buffer.compare(Buffer.from(a), Buffer.from(b)),
      );
      const entries = sorted.map((key) => {
        const descriptor = Object.getOwnPropertyDescriptor(item, key)!;
        if (!('value' in descriptor) || !descriptor.enumerable)
          throw new Error(
            'Canonical JSON cannot encode hidden or accessor properties',
          );
        return `${JSON.stringify(key)}: ${render(descriptor.value, depth + 1)}`;
      });
      return entries.length
        ? `{\n${childIndent}${entries.join(`,\n${childIndent}`)}\n${indent}}`
        : '{}';
    } finally {
      active.delete(item);
    }
  }
  return `${render(value, 0)}\n`;
}

/** Hash RFC 8785 JSON, independently of the human-readable storage format. */
export function fingerprint(value: unknown): string {
  canonicalJson(value);
  function jcs(item: unknown): string {
    if (item === null || typeof item !== 'object') return JSON.stringify(item);
    if (Array.isArray(item)) return `[${item.map(jcs).join(',')}]`;
    const object = item as Record<string, unknown>;
    return `{${Object.keys(object)
      .sort()
      .map((key) => `${JSON.stringify(key)}:${jcs(object[key])}`)
      .join(',')}}`;
  }
  return createHash('sha256').update(jcs(value), 'utf8').digest('hex');
}
