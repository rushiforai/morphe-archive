// How an archive is made and how it looks when it opens. The names, colors, and defaults are the
// userscript's, whose reader takes these values as they are.
import * as v from 'valibot';
import { native } from '../../lib/react.ts';

/** What a palette's colors are for, in their order. */
export const COLOR_LABELS = ['배경', '본문·대사', '지문', '강조', '내 말풍선'];

export const PRESETS = {
  crack: {
    label: '크랙',
    dark: ['#141414', '#f4f4f4', '#858585', '#ff694b', '#272727'],
    light: ['#ffffff', '#1f1f1f', '#737373', '#db4024', '#f2f2f2'],
  },
  paper: {
    label: '세피아',
    dark: ['#28231e', '#efe1ca', '#ccb999', '#e0a461', '#493a2e'],
    light: ['#f7efdf', '#372d23', '#735c47', '#9d5427', '#e9d8bb'],
  },
  ocean: {
    label: '미드나이트',
    dark: ['#0e1729', '#e3edff', '#a7bbd9', '#75a8ff', '#253d62'],
    light: ['#eef4ff', '#1a2d4a', '#506581', '#2d5fba', '#d8e6fc'],
  },
  forest: {
    label: '포레스트',
    dark: ['#101f1b', '#e1f0e8', '#a2c5b7', '#6ecdaa', '#234538'],
    light: ['#eff6ee', '#1c362b', '#4b6658', '#217450', '#d3e9d8'],
  },
  lilac: {
    label: '라일락',
    dark: ['#201b2c', '#f0eafa', '#c4b5d7', '#c4a0ff', '#433457'],
    light: ['#f7f3fc', '#302442', '#685477', '#7e489f', '#e8def5'],
  },
};

export const isColor = (text: string): boolean => /^#[\da-f]{6}$/i.test(text);

const Colors = v.pipe(v.array(v.pipe(v.string(), v.check(isColor))), v.length(COLOR_LABELS.length));
const Command = v.fallback(v.picklist(['name', 'full', 'off']), 'name');
const on = v.fallback(v.boolean(), true);

const SettingsSchema = v.object({
  commands: v.fallback(
    v.object({
      shortcut: Command,
      bang: Command,
      ooc: Command,
      paragraph: v.fallback(v.boolean(), false),
    }),
    { shortcut: 'name', bang: 'name', ooc: 'name', paragraph: false },
  ),
  view: v.fallback(v.picklist(['chat', 'novel']), 'chat'),
  readMode: v.fallback(v.picklist(['scroll', 'paged']), 'scroll'),
  preset: v.fallback(v.picklist(['crack', 'paper', 'ocean', 'forest', 'lilac', 'custom']), 'crack'),
  /** The user's own colors, for the preset "custom". */
  palette: v.fallback(v.object({ dark: v.optional(Colors), light: v.optional(Colors) }), {}),
  theme: v.fallback(v.picklist(['dark', 'light']), () =>
    native().Appearance.getColorScheme() === 'light' ? 'light' : 'dark',
  ),
  font: v.fallback(v.picklist(['sans', 'maru', 'kopub', 'nanum', 'serif', 'mono']), 'sans'),
  showCode: on,
  /** Whether the pictures go into the file. Otherwise their addresses do. */
  embed: on,
  long: on,
  short: on,
  note: on,
  /** How many turns a chapter gets, or 0 for one chapter. */
  chunk: v.fallback(v.picklist([0, 10, 25, 50, 100, 200]), 0),
});

export type Settings = v.InferOutput<typeof SettingsSchema>;

export const readSettings = (stored: unknown): Settings => v.parse(SettingsSchema, stored ?? {});

/** The colors an archive opens with. */
export function colorsOf({ preset, palette, theme }: Settings): Array<string> {
  return preset === 'custom' ? (palette[theme] ?? PRESETS.crack[theme]) : PRESETS[preset][theme];
}
