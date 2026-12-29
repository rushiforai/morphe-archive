// Draws a forum post's picture again from its address. Story creators show made-up forum posts as
// pictures of one server, whose addresses hold the whole post and its comments. When the server
// fails, the archive gets this drawing in place of the picture. The layout is the userscript's.

/** Whether an address is a forum post's picture. */
export const isForumImage = (address: string): boolean =>
  /^https?:\/\/halo\.coik\.uk\/\?(?:[^#]*&)?raw=/i.test(address);

const INK = '#33363a';
const GRAY = '#787b80';
const WIDTH = 594;

const escape = (text: string) =>
  text.replace(/["&'<>]/g, (character) => `&#${character.charCodeAt(0)};`);
const clean = (text: string) =>
  // eslint-disable-next-line no-control-regex
  text.replace(/_/g, ' ').replace(/[\u0000-\u0008\u000b-\u001f\u007f]/g, '');
/** A character's width, as a part of the font size. */
const widthOf = (character: string) => (character.charCodeAt(0) < 128 ? 0.57 : 1);

/** The post an address holds, or '' when it holds none. */
function postOf(address: string): string {
  const raw = /[?&]raw=([^&#]*)/.exec(address)?.[1] ?? '';
  try {
    return decodeURIComponent(raw.replace(/\+/g, ' '));
  } catch {
    return '';
  }
}

interface TextStyle {
  size?: number;
  color?: string;
  bold?: boolean;
  /** Whether the text ends at its place, and does not start there. */
  end?: boolean;
}

/** The post as an SVG, or '' when the address does not hold one in the form that server takes. */
export function forumCopy(address: string): string {
  if (!isForumImage(address) || address.length > 100_000) {
    return '';
  }
  const raw = postOf(address);
  if (!raw || raw.length > 24_000) {
    return '';
  }
  const [post, thread = '', ...extra] = raw.split('@C|');
  const fields = post.split('|');
  const comments = thread ? thread.replace(/\|$/, '').split('|') : [];
  if (extra.length || fields.length !== 10 || comments.length % 5 || comments.length > 1000) {
    return '';
  }
  const [title, author, badge, stamp, views, likes, count, up, down, body] = fields;
  const isCount = (text: string) => /^[\d,]+$/.test(text);
  if (!title || !author || !body || ![views, likes, count, up, down].every(isCount)) {
    return '';
  }

  const parts: Array<string> = [];
  const rect = (
    [x, y, width, height]: [number, number, number, number],
    fill: string,
    radius = 0,
    stroke = 'none',
  ) =>
    `<rect x="${x}" y="${y}" width="${width}" height="${height}" rx="${radius}" fill="${fill}" stroke="${stroke}"/>`;
  const write = (x: number, y: number, text: string, style: TextStyle = {}) => {
    const { size = 12, color = INK, bold = false, end = false } = style;
    parts.push(
      `<text x="${x}" y="${y}" fill="${color}" font-size="${size}" font-weight="${bold ? 700 : 400}" text-anchor="${end ? 'end' : 'start'}">${escape(clean(text))}</text>`,
    );
  };
  /** Writes text over as many lines as it takes, and answers where the next line goes. */
  const wrap = (
    text: string,
    x: number,
    top: number,
    step: number,
    style: { size: number; bold?: boolean },
  ) => {
    let y = top;
    for (const line of clean(text).split(/\/n|\\n|\r?\n/)) {
      let row = '';
      let width = 0;
      for (const character of line) {
        const next = widthOf(character) * style.size;
        if (width + next > 575 - x) {
          write(x, y, row, style);
          y += step;
          row = '';
          width = 0;
        }
        row += character;
        width += next;
      }
      write(x, y, row, style);
      y += step;
    }
    return y;
  };
  const byline = (x: number, y: number, name: string, level: string) => {
    const label = Array.from(name).slice(0, 22);
    write(x, y, label.join(''), { size: 11, bold: true });
    if (level !== '0') {
      const width = label.reduce((sum, character) => sum + widthOf(character) * 11, 0);
      parts.push(rect([x + width + 5, y - 8, 9, 9], '#c6bdd9', 1));
    }
  };

  let y = wrap(title, 14, 26, 23, { size: 16, bold: true });
  parts.push(rect([14, y - 9, 566, 1], '#f1f1f1'));
  byline(14, y + 11, author, badge);
  write(580, y + 11, `${stamp}  |  조회 ${views}  |  추천 ${likes}  |  댓글 ${count}`, {
    size: 10,
    color: GRAY,
    end: true,
  });
  parts.push(rect([14, y + 25, 566, 1], '#dcdcdc'));
  y = wrap(body, 14, y + 56, 20, { size: 12 }) + 16;
  parts.push(
    rect([231, y, 61, 30], 'white', 15, '#ddd'),
    rect([302, y, 61, 30], 'white', 15, '#ddd'),
  );
  write(242, y + 20, '👍', { size: 11, color: '#d99a1e' });
  write(262, y + 20, up, { size: 11, color: '#bc4537' });
  write(313, y + 20, '👎', { size: 11, color: '#d99a1e' });
  write(333, y + 20, down, { size: 11, color: GRAY });
  y += 60;
  parts.push(rect([0, y, WIDTH, 37], '#f7f7f7'));
  write(14, y + 24, `댓글 ${comments.length / 5}`, { bold: true });
  y += 37;
  for (let at = 0; at < comments.length; at += 5) {
    const [depth, name, level, content, time] = comments.slice(at, at + 5);
    if (!/^\d+$/.test(depth)) {
      return '';
    }
    const x = 14 + Math.min(4, Number(depth)) * 30;
    const reply = x > 14;
    const background = parts.length;
    if (reply) {
      write(x - 20, y + 21, '└', { size: 11, color: GRAY });
    }
    byline(x, y + 21, name, level);
    write(580, y + 21, time, { size: 10, color: GRAY, end: true });
    const bottom = wrap(content, x, y + 44, 17, { size: 11 }) + 2;
    parts.splice(background, 0, rect([0, y, WIDTH, bottom - y], reply ? '#f1f1f1' : '#fafafa'));
    y = bottom;
  }
  return `<svg xmlns="http://www.w3.org/2000/svg" width="${WIDTH}" height="${y}" viewBox="0 0 ${WIDTH} ${y}" font-family="Arial, 'Malgun Gothic', sans-serif"><title>주소의 글과 댓글로 복원한 사본</title><rect width="100%" height="100%" fill="white"/>${parts.join('')}</svg>`;
}
