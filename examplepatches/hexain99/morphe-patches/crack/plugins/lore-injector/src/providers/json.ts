/** Parses a model's JSON answer, tolerating code fences and text around the JSON. Null when none parses. */
export function parseJsonLoose(text: string | null | undefined): unknown {
  if (!text) {
    return null;
  }
  const t = text.trim();
  const tryParse = (s: string | null): unknown => {
    if (!s) {
      return null;
    }
    try {
      return JSON.parse(s.trim());
    } catch {
      return null;
    }
  };
  const stripFence = (s: string) =>
    s
      .trim()
      .replace(/^\uFEFF/, '')
      .replace(/^```(?:json|javascript|js)?\s*/i, '')
      .replace(/\s*```\s*$/i, '')
      .trim();
  const fenced = t.match(/```(?:json|javascript|js)?\s*([\s\S]*?)```/i);
  const candidates = [t, stripFence(t)];
  if (fenced?.[1]) {
    candidates.push(stripFence(fenced[1]));
  }
  for (const candidate of candidates) {
    const parsed = tryParse(candidate);
    if (parsed !== null) {
      return parsed;
    }
  }

  function extractBalanced(s: string, start: number): string | null {
    const open = s[start];
    const close = open === '[' ? ']' : '}';
    let depth = 0;
    let inString = false;
    let escaped = false;
    for (let i = start; i < s.length; i++) {
      const ch = s[i];
      if (inString) {
        if (escaped) {
          escaped = false;
        } else if (ch === '\\') {
          escaped = true;
        } else if (ch === '"') {
          inString = false;
        }
      } else if (ch === '"') {
        inString = true;
      } else if (ch === open) {
        depth++;
      } else if (ch === close && --depth === 0) {
        return s.slice(start, i + 1);
      }
    }
    return null;
  }
  for (let i = 0; i < t.length; i++) {
    if (t[i] !== '[' && t[i] !== '{') {
      continue;
    }
    const parsed = tryParse(extractBalanced(t, i));
    if (parsed !== null) {
      return parsed;
    }
  }
  const first = t.search(/[[{]/);
  if (first >= 0) {
    const lastClose = t.lastIndexOf(t[first] === '[' ? ']' : '}');
    if (lastClose > first) {
      return tryParse(t.slice(first, lastClose + 1));
    }
  }
  return null;
}
