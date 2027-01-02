export const MOST_PHOTOS = 3, MAX_PHOTO = 500_000;

/** The picture without what a camera writes beside it, such as the place and the phone. Null if it is no JPEG. */
export function plain(jpeg: Uint8Array): Uint8Array | null {
  if (jpeg.length < 4 || jpeg[0] !== 0xff || jpeg[1] !== 0xd8) return null;
  const kept: Uint8Array[] = [jpeg.subarray(0, 2)];
  for (let i = 2; i + 4 <= jpeg.length;) {
    if (jpeg[i] !== 0xff) return null;
    const mark = jpeg[i + 1], next = i + 2 + (jpeg[i + 2] << 8 | jpeg[i + 3]);
    if (next < i + 4 || next > jpeg.length) return null;
    // From here on it is the picture itself.
    if (mark === 0xda) { kept.push(jpeg.subarray(i)); return join(kept); }
    // E0 is the header and EE tells the colours; the other E's and the comment are not needed to show it.
    if (!(mark > 0xe0 && mark <= 0xef && mark !== 0xee) && mark !== 0xfe) kept.push(jpeg.subarray(i, next));
    i = next;
  }
  return null;
}
function join(parts: Uint8Array[]): Uint8Array {
  const all = new Uint8Array(parts.reduce((n, p) => n + p.length, 0));
  let at = 0;
  for (const p of parts) { all.set(p, at); at += p.length; }
  return all;
}

/** D1 gives bytes back as a list of numbers, which is slow, so they are kept as text. */
export function toText(bytes: Uint8Array): string {
  let text = "";
  for (let i = 0; i < bytes.length; i += 8192) text += String.fromCharCode(...bytes.subarray(i, i + 8192));
  return btoa(text);
}
export const toBytes = (text: string) => Uint8Array.from(atob(text), c => c.charCodeAt(0));
