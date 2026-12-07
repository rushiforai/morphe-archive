// Everything that changes between people's Wrappeds, drawn from a generator seeded by their user
// ID: the same person always gets the same look, different people get visibly different ones.

/** Riso ink pairs: p is the bright plate printed on top, b the main plate, text the ink for small type. */
const THEMES = [
  {
    name: "pink and blue",
    p: "#FF48B0",
    b: "#0078BF",
    text: "#2C3E86",
    papers: ["white", "lilac", "mint", "lemon", "sky", "peach"],
  },
  {
    name: "orange and teal",
    p: "#F2622A",
    b: "#00838A",
    text: "#0F4A50",
    papers: ["white", "mint", "lemon", "sky", "lilac", "blush"],
  },
  {
    name: "red and purple",
    p: "#F15060",
    b: "#6A4FA0",
    text: "#36245F",
    papers: ["white", "lilac", "lemon", "sky", "mint", "peach"],
  },
  {
    name: "pink and teal",
    p: "#FF48B0",
    b: "#00838A",
    text: "#0F4A50",
    papers: ["white", "lemon", "sky", "mint", "peach", "lilac"],
  },
  {
    name: "orange and blue",
    p: "#F2622A",
    b: "#0078BF",
    text: "#2C3E86",
    papers: ["white", "sky", "lilac", "mint", "lemon", "blush"],
  },
  {
    name: "green and blue",
    p: "#00A95C",
    b: "#3255A4",
    text: "#1F2D66",
    papers: ["white", "lemon", "sky", "blush", "peach", "lilac"],
  },
] as const;

const PAPERS: Record<string, string> = {
  white: "#FBFBF8",
  lilac: "#E3DCF6",
  mint: "#D0EEDD",
  lemon: "#FFF1A1",
  sky: "#D5E7F6",
  peach: "#FFDDCB",
  blush: "#FBDDE8",
};

/** Where the top plate sits relative to the main one, in em. */
const REGISTER: [number, number][] = [
  [0.035, -0.022],
  [-0.032, -0.026],
  [0.03, 0.028],
  [-0.036, 0.02],
];

/** sfc32, seeded from a SHA-256 of the user ID. */
function generator(seed: string) {
  const bytes = new Bun.CryptoHasher("sha256").update(seed).digest();
  let [a, b, c, d] = [0, 4, 8, 12].map((i) => bytes.readUInt32LE(i)) as [
    number,
    number,
    number,
    number,
  ];
  const next = () => {
    a |= 0;
    b |= 0;
    c |= 0;
    d |= 0;
    const t = (((a + b) | 0) + d) | 0;
    d = (d + 1) | 0;
    a = b ^ (b >>> 9);
    b = (c + (c << 3)) | 0;
    c = (c << 21) | (c >>> 11);
    c = (c + t) | 0;
    return (t >>> 0) / 4294967296;
  };
  // The first few outputs still echo the seed; throw them away.
  for (let i = 0; i < 16; i++) next();
  return next;
}

export type Headline = "cond" | "mid";

export class Style {
  readonly theme: (typeof THEMES)[number];
  /** Paper stocks for the four page roles a, b, c and d. */
  readonly papers: string[];
  readonly register: [number, number];
  readonly head: Headline;
  readonly cover: "stack" | "split";
  readonly minutes: "dots" | "months";
  readonly lists: "thumbs" | "plain";
  readonly timing: "hours" | "week";
  readonly card: "left" | "right";
  readonly swapMiddle: boolean;
  readonly swapLate: boolean;
  private readonly copy: number;

  constructor(userId: string, year = new Date().getFullYear()) {
    const random = generator(`huddlefm-wrapped-${year}:${userId}`);
    const choice = <T>(options: readonly T[]) =>
      options[Math.floor(random() * options.length)]!;
    this.theme = choice(THEMES);
    const pool = [...this.theme.papers];
    this.papers = Array.from(
      { length: 4 },
      () => pool.splice(Math.floor(random() * pool.length), 1)[0]!,
    );
    this.register = choice(REGISTER);
    this.head = choice(["cond", "mid"] as const);
    this.cover = choice(["stack", "split"] as const);
    this.minutes = choice(["dots", "months"] as const);
    this.lists = choice(["thumbs", "plain"] as const);
    this.timing = choice(["hours", "week"] as const);
    this.card = choice(["left", "right"] as const);
    this.swapMiddle = random() < 0.5;
    this.swapLate = random() < 0.5;
    this.copy = Math.floor(random() * 2);
  }

  /** One of two phrasings, picked once per person. */
  pick(first: string, second: string) {
    return this.copy ? second : first;
  }

  css() {
    const { p, b, text } = this.theme;
    const [mx, my] = this.register;
    const [pa, pb, pc, pd] = this.papers.map((name) => PAPERS[name]);
    return (
      `:root{--pink:${p};--blue:${b};--fed:${text};--surround:${text};--floodtext:${darken(text, 0.45)};` +
      `--pa:${pa};--pb:${pb};--pc:${pc};--pd:${pd};` +
      `--mx:${mx}em;--my:${my}em;--dx:${round(mx * 45)}%;--dy:${round(my * 45)}%}`
    );
  }

  /** Duotone filters: an image's darkness becomes how much of each ink prints. */
  svg() {
    const filter = (id: string, color: string, alpha: string) => {
      const [r, g, b] = rgb(color).map((c) => c.toFixed(3));
      return (
        `<filter id="${id}" color-interpolation-filters="sRGB"><feColorMatrix type="matrix" ` +
        `values="0 0 0 0 ${r}  0 0 0 0 ${g}  0 0 0 0 ${b}  ${alpha}"/></filter>`
      );
    };
    return (
      '<svg class="defs" width="0" height="0" style="position:absolute" aria-hidden="true">' +
      filter("to-blue", this.theme.b, "-.34 -1.05 -.12 0 1.18") +
      filter("to-pink", this.theme.p, "-.3 -.9 -.1 0 .95") +
      "</svg>"
    );
  }

  describe() {
    return (
      `${this.theme.name} on ${this.papers.join(", ")}; headlines ${this.head}; cover ${this.cover}; ` +
      `minutes ${this.minutes}; lists ${this.lists}; timing ${this.timing}; card ${this.card}`
    );
  }
}

const round = (value: number) => Math.round(value * 1000) / 1000;

function rgb(hex: string) {
  return [1, 3, 5].map((i) => parseInt(hex.slice(i, i + 2), 16) / 255) as [
    number,
    number,
    number,
  ];
}

function darken(hex: string, amount: number) {
  return (
    "#" +
    rgb(hex)
      .map((c) =>
        Math.round(c * 255 * (1 - amount))
          .toString(16)
          .padStart(2, "0")
          .toUpperCase(),
      )
      .join("")
  );
}
