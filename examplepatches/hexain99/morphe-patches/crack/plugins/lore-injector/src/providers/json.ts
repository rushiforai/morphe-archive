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
  const fenced = t.match(/```(?:json|javascript|js)?\s*([\s\S]*?)```/i);
  const whole = tryParse(t) ?? tryParse(fenced && fenced[1]);
  if (whole !== null) {
    return whole;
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
  return null;
}
