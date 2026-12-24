#!/usr/bin/env node
// @ts-check
/**
 * Read or tap the screen of the connected Android device as text, which costs far less than a screenshot.
 *
 * Usage: node scripts/device-ui.mjs dump            every visible label with its centre, in device pixels
 *        node scripts/device-ui.mjs tap "<label>"   taps the exact label, else the first that contains it
 *
 * Rows behind the keyboard are listed too: hide it first (adb shell input keyevent 111). ANDROID_SERIAL picks a device.
 */
import { spawnSync } from 'node:child_process';
import path from 'node:path';
import { fileURLToPath } from 'node:url';

const ENTITIES = { amp: '&', lt: '<', gt: '>', quot: '"', apos: "'" };
const decode = (/** @type {string} */ text) => text
  .replace(/&#(\d+);/g, (_, code) => String.fromCodePoint(Number(code)))
  .replace(/&(amp|lt|gt|quot|apos);/g, (_, name) => ENTITIES[/** @type {keyof typeof ENTITIES} */ (name)])
  .replace(/\s+/g, ' ').trim();

/** @param {string} xml */
export function labels(xml) {
  return [...xml.matchAll(/<node [^>]*>/g)].flatMap(([node]) => {
    const read = (/** @type {string} */ name) => new RegExp(` ${name}="([^"]*)"`).exec(node)?.[1] ?? '';
    const text = decode(read('text') || read('content-desc'));
    const box = read('bounds').match(/\d+/g)?.map(Number);
    return text && box?.length === 4 ? [{ text, x: (box[0] + box[2]) >> 1, y: (box[1] + box[3]) >> 1 }] : [];
  });
}

/** @param {{ text: string, x: number, y: number }[]} all @param {string} wanted */
export function pick(all, wanted) {
  const want = wanted.toLowerCase();
  return all.find(({ text }) => text.toLowerCase() === want) ?? all.find(({ text }) => text.toLowerCase().includes(want));
}

const adb = (/** @type {string[]} */ ...args) => spawnSync('adb', args, { encoding: 'utf8', maxBuffer: 1 << 26 });

if (process.argv[1] && path.resolve(process.argv[1]) === fileURLToPath(import.meta.url)) {
  const [command, wanted] = process.argv.slice(2);
  if (command !== 'dump' && !(command === 'tap' && wanted)) {
    console.error('usage: device-ui.mjs dump | tap "<label>"');
    process.exit(2);
  }
  adb('shell', 'uiautomator', 'dump', '/sdcard/tweakbox-ui.xml');
  const all = labels(adb('exec-out', 'cat', '/sdcard/tweakbox-ui.xml').stdout ?? '');
  adb('shell', 'rm', '-f', '/sdcard/tweakbox-ui.xml');
  if (command === 'dump') console.log(all.map(({ text, x, y }) => `${text.slice(0, 60)} @${x},${y}`).join('\n') || 'nothing readable');
  else {
    const hit = pick(all, wanted);
    if (hit) adb('shell', 'input', 'tap', String(hit.x), String(hit.y));
    console.log(hit ? `tapped ${hit.text.slice(0, 60)} @${hit.x},${hit.y}` : `not found: ${wanted}`);
    process.exitCode = hit ? 0 : 1;
  }
}
