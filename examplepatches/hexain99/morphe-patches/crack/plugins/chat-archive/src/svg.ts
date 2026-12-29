// Makes an SVG picture safe to keep in an archive: without scripts, event handlers, animations, and
// anything it would load from elsewhere. It keeps the still XHTML that cards hold in foreignObject,
// and pictures embedded in it. The rules are the userscript's, which has the browser parse the XML.
//
// The parser checks that the XML is well-formed but knows no namespaces, so they are resolved here.
import { parseXml, XmlElement, XmlText } from '@rgrove/parse-xml';

const SVG = 'http://www.w3.org/2000/svg';
const XHTML = 'http://www.w3.org/1999/xhtml';

const SAFE_HTML =
  /^(?:div|span|p|b|em|i|u|strong|s|sub|sup|small|big|pre|code|br|hr|ol|ul|li|dl|dt|dd|time|mark|table|thead|tbody|tfoot|tr|td|th|section|article|header|main|footer|aside|nav|h[1-6]|a|button|img|figure|figcaption|blockquote|style|label|ruby|rt|rp|wbr)$/i;
const BLOCKED_SVG =
  /^(?:script|iframe|object|embed|handler|listener|audio|video|discard|set|animate.*|mpath)$/i;
const BLOCKED_ATTRIBUTE =
  /^on|^(?:base|srcdoc|srcset|formaction|action|target|ping|download|is|autofocus|contenteditable|tabindex)$/;
const SAFE_REFERENCE = /^#[^\s]*$|^data:image\/(?:png|jpeg|gif|webp|avif);base64,[a-z0-9+/]+=*$/i;

/** Whether CSS loads or runs something. */
const isUnsafeStyle = (css: string) =>
  /@import|@namespace|expression\s*\(|javascript\s*:|url\s*\(\s*["']?(?![#'"])/i.test(
    css.replace(/\/\*[\s\S]*?\*\//g, ''),
  );

/** The styles of a style element without what they load, or '' when that is not enough to make them safe. */
function safeStyles(css: string): string {
  const kept = css
    .replace(/@import\b[^;{}]*;/gi, '')
    .replace(/@font-face\s*\{[^{}]*\}/gi, (rule) => (isUnsafeStyle(rule) ? '' : rule));
  return isUnsafeStyle(kept) ? '' : kept;
}

/** Text as XML writes it, in an element or in a quoted attribute. */
const escape = (text: string) =>
  text.replace(/[&<>"\t\n\r]/g, (character) => `&#${character.charCodeAt(0)};`);

/** Namespaces by prefix, with the default one under ''. */
type Scope = Record<string, string>;

const isDeclaration = (name: string) => name === 'xmlns' || name.startsWith('xmlns:');

/** The namespace and the local name of a name. Throws when its prefix is not declared. */
function resolve(name: string, scope: Scope): [namespace: string, local: string] {
  const colon = name.indexOf(':');
  const local = name.slice(colon + 1);
  if (colon < 0) {
    return [scope[''], local];
  }
  const namespace = colon && scope[name.slice(0, colon)];
  if (!namespace || !local || local.includes(':')) {
    throw new Error(`Bad name ${name}`);
  }
  return [namespace, local];
}

function isUnsafeAttribute(local: string, written: string): boolean {
  const name = local.toLowerCase();
  const value = written.trim();
  return (
    BLOCKED_ATTRIBUTE.test(name) ||
    (/^(?:href|src)$/.test(name) ? !SAFE_REFERENCE.test(value) : isUnsafeStyle(value))
  );
}

/** An element as XML without what is not safe, or '' when nothing of it may stay. */
function write(element: XmlElement, outer: Scope): string {
  const attributes = Object.entries(element.attributes);
  const scope = { ...outer };
  for (const [name, value] of attributes) {
    if (isDeclaration(name)) {
      scope[name.slice('xmlns:'.length)] = value;
    }
  }
  const [namespace, tag] = resolve(element.name, scope);
  const start = attributes
    .filter(
      ([name, value]) => isDeclaration(name) || !isUnsafeAttribute(resolve(name, scope)[1], value),
    )
    .map(([name, value]) => ` ${name}="${escape(value)}"`)
    .join('');
  // Also of an element that goes, since a bad name anywhere means the picture is no XML.
  const children = element.children.map((child) =>
    child instanceof XmlElement
      ? write(child, scope)
      : child instanceof XmlText
        ? escape(child.text)
        : '',
  );
  const allowed =
    namespace === SVG ? !BLOCKED_SVG.test(tag) : namespace === XHTML && SAFE_HTML.test(tag);
  if (!allowed) {
    return '';
  }
  const content =
    tag.toLowerCase() === 'style' ? escape(safeStyles(element.text)) : children.join('');
  return `<${element.name}${start}>${content}</${element.name}>`;
}

/** The SVG as a picture that stands on its own, or '' when the text is no SVG. */
export function staticSvg(source: string): string {
  let xml = source.replace(/^\uFEFF/, '').trim();
  // Text that was not UTF-8 decodes with this character in it.
  if (!xml.startsWith('<') || xml.includes('\uFFFD') || /<!ENTITY\b|<!DOCTYPE[^>]*\[/i.test(xml)) {
    return '';
  }
  xml = xml
    .replace(/<!DOCTYPE\s+svg\b[^>]*>/i, '')
    .replace(/<\?xml-stylesheet\b[\s\S]*?\?>/gi, '')
    .trim();
  const body = xml.replace(/^(?:(?:<\?xml\s[^?]*\?>|<!--[\s\S]*?-->)\s*)*/, '');
  const tag = /^<svg(?:\s[^>]*)?>/.exec(body)?.[0];
  if (!tag) {
    return '';
  }
  try {
    const { root } = parseXml(
      /\sxmlns\s*=/.test(tag) ? body : body.replace(/^<svg/, `<svg xmlns="${SVG}"`),
    );
    return root?.attributes.xmlns === SVG
      ? write(root, { '': '', xml: 'http://www.w3.org/XML/1998/namespace' })
      : '';
  } catch {
    return '';
  }
}
