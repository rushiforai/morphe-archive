// The rules a story's wiki pages make, by the markdown's structure alone: one for each section, the
// text between two headings, and several for a long one, split between its lines. The author's
// sentences are kept as written; nothing here judges what they say.
//
// A reminder adds only a rule's text to a message, never its title, so the text starts with the page
// and headings it stood under. Without them a section such as "외모" would not say whose it is. The
// main page's title is left out: it is the story's name, which every rule would then be found by.
import { size } from './compose/preview.ts';
import type { RuleDraft } from './store/graph.ts';
import { plainLine, withoutHtml } from '../../lib/story-wiki.ts';
import type { StoryWiki } from '../../lib/story-wiki.ts';

/** The rules one page makes. */
export interface PageRules {
  id: string;
  title: string;
  rules: Array<RuleDraft>;
}

/**
 * The most code points of a section one rule holds, unless a single line is longer. Encoders on the
 * device read only the start of a longer text (128 tokens), and a message has room for 700 of
 * reminders in all, or 1,400 when the reply before it holds them.
 */
const PART = 300;

/** A line of a section. A row of a table holds the line breaks of its cells. */
interface Line {
  text: string;
  /** Whether it is a row of a table. */
  row: boolean;
  /** Whether it is the first row of its table, which names the columns. */
  heads: boolean;
}

/**
 * The lines in parts of at most `PART` code points, where a table that goes on in another part repeats
 * its first row. A row longer than a part is split at the line breaks of its cells.
 */
function parts(lines: ReadonlyArray<Line>): Array<string> {
  const all: Array<Array<string>> = [];
  let part: Array<string> = [];
  let header = '';
  /** Whether the part ends with a table's first row, which goes to the next part with the row after it. */
  let bare = false;
  for (const { text, row, heads } of lines) {
    const pieces = size(text) > PART ? text.split('\n') : [text];
    const goesOn = row && !heads;
    if (!goesOn) {
      header = heads ? pieces[0] : '';
    }
    for (const piece of pieces) {
      if (part.length && size([...part, piece].join('\n')) > PART) {
        if (goesOn && bare) {
          part.pop();
        }
        if (part.length) {
          all.push(part);
        }
        part = goesOn ? [header] : [];
      }
      part.push(piece);
      bare = heads && pieces.length === 1;
    }
  }
  if (part.length) {
    all.push(part);
  }
  return all.map((each) => each.join('\n'));
}

const ROW = /^\s*\|/;
/** What stands under the first row of a table. */
const RULE = /^[\s|:]*-[\s|:-]*$/;
/** A line break in a cell, which does not end the row. */
const BREAK = '\v';

/** The sections of a page that hold text: the page and headings each stands under, and its lines. */
function sections(name: string, content: string): Array<{ path: string; lines: Array<Line> }> {
  const found: Array<{ path: string; lines: Array<Line> }> = [];
  const headings: Array<string> = [];
  let lines: Array<Line> = [];
  /** Whether the next row is the first of its table. */
  let fresh = true;
  const close = () => {
    const names = [name, ...headings].filter(Boolean);
    const path = names.filter((name, at) => name !== names[at - 1]).join(' › ');
    if (lines.length) {
      found.push({ path, lines });
    }
    lines = [];
  };
  const source = withoutHtml(
    content.replace(/^[ \t]*\|.*$/gm, (row) => row.replace(/<\/p>|<br\s*\/?>/gi, BREAK)),
  ).split('\n');
  source.forEach((line, at) => {
    const heading = /^(#{1,6})\s+(.*)$/.exec(line);
    if (heading) {
      close();
      headings.length = Math.min(headings.length, heading[1].length - 1);
      headings[heading[1].length - 1] = plainLine(heading[2]);
      fresh = true;
      return;
    }
    const row = ROW.test(line);
    // As in Markdown, a rule starts a table only under the first of the rows that stand together.
    fresh ||= row && !ROW.test(source[at - 1]) && RULE.test(source[at + 1]);
    const text = line.split(BREAK).map(plainLine).filter(Boolean).join('\n');
    if (text) {
      lines.push({ text, row, heads: row && fresh });
      fresh = !row;
    }
  });
  close();
  return found;
}

/**
 * The rules of each page, the main page first. No two have the same title: a section's later parts, and sections under the
 * same headings, are numbered from 2, so the same wiki gives the same titles again.
 */
export function wikiRules(pages: StoryWiki['pages']): Array<PageRules> {
  const uses = new Map<string, number>();
  return pages.map((page, at) => {
    const title = page.title.trim() || '제목 없음';
    const rules = sections(at ? title : '', page.content).flatMap(({ path, lines }) =>
      parts(lines).map((text) => {
        const name = path || title;
        const nth = (uses.get(name) || 0) + 1;
        uses.set(name, nth);
        return {
          title: nth > 1 ? `${name} (${nth})` : name,
          body: path ? `${path}: ${text}` : text,
        };
      }),
    );
    return { id: page.id, title, rules };
  });
}
