// Finding the pictures and links of a Markdown text with Crack's own copy of marked, which it draws
// its chats with, or by their form alone when that copy cannot be found or fails.
import { isFunction, text } from '../../lib/util.ts';

interface Token {
  type: string;
  href?: unknown;
  tokens?: Array<Token>;
}

/** Crack's marked, 5.0.5, as far as the plugin uses it. */
interface Marked {
  lexer: (source: string, options: { gfm: boolean; breaks: boolean }) => Array<Token>;
  walkTokens: (tokens: Array<Token>, visit: (token: Token) => void) => unknown;
}

export interface Reference {
  type: 'image' | 'link';
  address: string;
}

function parse({ lexer, walkTokens }: Marked, source: string): Array<Reference> {
  const found: Array<Reference> = [];
  walkTokens(lexer(source, { gfm: true, breaks: true }), ({ type, href, tokens }) => {
    const wraps = tokens?.some((inner) => inner.type === 'image');
    if (type === 'image' || (type === 'link' && !wraps)) {
      found.push({ type, address: text(href) });
    }
  });
  return found;
}

/** `](address`, with the `![` and description before it when it is a picture's. */
const TARGET =
  /(!\[(?:[^\]\n]|\](?!\()){0,500})?\]\(\s*(?:<([^<>\n]*)>|((?:\\.|[^\s()\\]|\([^\s()]*\))+))(?=\s*\)|\s+["'(])/g;

/** An address on its own, up to where bold, struck, or code text around it would end. */
const BARE = /https?:\/\/(?:(?!\*\*|~~)[^\s<>`])+/gi;

/** A bare address without the punctuation after it, or a parenthesis that opened before it. */
function trimmed(address: string): string {
  let end = address;
  for (let length = 0; length !== end.length;) {
    length = end.length;
    end = end.replace(/[?!.,:;*_'"~|\]]$/, '');
    if (end.endsWith(')') && end.split(')').length > end.split('(').length) {
      end = end.slice(0, -1);
    }
  }
  return end;
}

/**
 * Finds references without parsing. It also takes those in code, which the reader does not show as
 * pictures: one too many is only a larger file, and one too few is a picture the file lacks.
 */
function scan(source: string): Array<Reference> {
  const found: Array<Reference> = [];
  const rest = source.replace(
    TARGET,
    (_match, image?: string, enclosed?: string, plain?: string) => {
      const address = (enclosed ?? plain ?? '').replace(/\\([!-/:-@[-`{-~])/g, '$1');
      found.push({ type: image ? 'image' : 'link', address });
      return ' ';
    },
  );
  for (const address of rest.match(BARE) ?? []) {
    found.push({ type: 'link', address: trimmed(address) });
  }
  return found;
}

/** What finds the pictures and links of a Markdown text. Links that hold a picture may be left out. */
export function referenceFinder(): (source: string) => Array<Reference> {
  const [marked] = palace.modules.lookupModule(
    palace.modules.withProps<Marked>('lexer', 'walkTokens'),
  );
  if (!marked || !isFunction(marked.lexer) || !isFunction(marked.walkTokens)) {
    return scan;
  }
  return (source) => {
    try {
      return parse(marked, source);
    } catch {
      return scan(source);
    }
  };
}
