// The encoder packs a room can choose. Most are sentence encoders converted for the Tract runtime
// by scripts/build-pack.py, with their tokenizers, which the player downloads: a pack's files are
// fetched from `<packs URL>/<id>/<file>` and kept only when they have the size and SHA-256 named
// here. A cloud pack has no files: a provider encodes its texts with the player's AI connection.
import type { CloudModel } from './cloud.ts';

export interface PackFile {
  name: string;
  bytes: number;
  sha256: string;
}

/** How close a memory must be to a text to be recalled for it, from the least to the most. */
export const STRICTNESSES = ['loosest', 'looser', 'standard', 'stricter', 'strictest'] as const;
export type Strictness = (typeof STRICTNESSES)[number];

export interface Pack {
  id: string;
  title: string;
  note: string;
  /** What a draft and a memory's text start with, as the model was trained. */
  queryPrefix: string;
  passagePrefix: string;
  /**
   * How alike a draft and a memory must be, as cosine, for the memory to be recalled by semantic search
   * alone. Each model spreads its scores its own way, so every strictness has a value per pack, chosen
   * for a like effect on the test drafts. Missing a memory is worse than recalling one that does not
   * matter, so `standard` lets about 2.5 irrelevant memories through a draft, `looser` about 4, and
   * `loosest` about 6. `stricter` and `strictest` recall nothing for an everyday line. The cloud packs'
   * `standard` is just above the most such a line reached.
   */
  cutoffs: Record<Strictness, number>;
  files: ReadonlyArray<PackFile>;
  /** The provider's model that encodes the pack's texts, for a cloud pack. */
  cloud?: CloudModel;
}

export const PACKS: ReadonlyArray<Pack> = [
  {
    id: 'ko-sroberta-multitask',
    title: 'Ko-SRoBERTa',
    note: '가장 잘 찾습니다. 한국어 전용이고 가장 느립니다.',
    queryPrefix: '',
    passagePrefix: '',
    cutoffs: { loosest: 0.2, looser: 0.24, standard: 0.27, stricter: 0.45, strictest: 0.53 },
    files: [
      {
        name: 'model.nnef.tar',
        bytes: 117_647_360,
        sha256: '9759fbbb72da37d5dcff8dc9e1299b3a39ba90b1ad72120d33bb5253db9b4406',
      },
      {
        name: 'tokenizer.json',
        bytes: 495_027,
        sha256: '70f194d3bd8fc273ee0bca77b49404c6230ebaca2cfe0af04d6b82964e054660',
      },
    ],
  },
  {
    id: 'multilingual-e5-small-ko',
    title: 'Korean E5 small',
    note: '빠르고 고르게 찾습니다. 한국어 외의 글도 다룹니다.',
    queryPrefix: 'query: ',
    passagePrefix: 'passage: ',
    cutoffs: { loosest: 0.31, looser: 0.34, standard: 0.37, stricter: 0.51, strictest: 0.57 },
    files: [
      {
        name: 'model.nnef.tar',
        bytes: 125_419_520,
        sha256: '04ca04e9efcb2f0501909f185082d14ffb97a8abd4a303f4a5d33c3b0dcd6cbf',
      },
      {
        name: 'tokenizer.json',
        bytes: 17_083_053,
        sha256: 'ef04f2b385d1514f500e779207ace0f53e30895ce37563179e29f4022d28ca38',
      },
    ],
  },
  {
    id: 'albert-small-kor-sbert',
    title: 'ALBERT small (한국어)',
    note: '가장 작습니다. 내려받는 모델 중 빠뜨리는 기억이 가장 많습니다.',
    queryPrefix: '',
    passagePrefix: '',
    cutoffs: { loosest: 0.28, looser: 0.33, standard: 0.38, stricter: 0.63, strictest: 0.69 },
    files: [
      {
        name: 'model.nnef.tar',
        bytes: 24_801_280,
        sha256: '6a12f417f0f87bda0ea0191773fe570f8aa3acbb03f7597fad829c93b462f80e',
      },
      {
        name: 'tokenizer.json',
        bytes: 2_285_567,
        sha256: 'f6f9f8cb78aa41888ce8a593b9f00d7f3961f84147abe90e18c188eceb65b971',
      },
    ],
  },
  {
    id: 'embeddinggemma-2-text',
    title: 'EmbeddingGemma 2',
    note: '뜻이 가까운 기억을 가장 잘 고릅니다. 여러 언어를 다루고 가장 큽니다.',
    queryPrefix: 'task: sentence similarity | query: ',
    passagePrefix: 'task: sentence similarity | query: ',
    cutoffs: { loosest: 0.79, looser: 0.8, standard: 0.81, stricter: 0.86, strictest: 0.87 },
    files: [
      {
        name: 'model.nnef.tar',
        bytes: 289_269_760,
        sha256: '082e0bc7f0f8d038696b184e30fd2ef1effeae99ca530f7204e2251ab40b9b2f',
      },
      {
        name: 'tokenizer.json',
        bytes: 32_170_510,
        sha256: '4d777ef5bdc1aa36227abdfb77c3e49e7b9c892d16e1b6bda41c393504828be4',
      },
    ],
  },
  {
    id: 'gemini-embedding-2',
    title: 'Gemini Embedding 2 (클라우드)',
    note: '가장 잘 찾습니다. 내려받지 않고 AI 설정의 Gemini 연결로 Google에 보냅니다.',
    queryPrefix: 'task: sentence similarity | query: ',
    passagePrefix: 'task: sentence similarity | query: ',
    cutoffs: { loosest: 0.78, looser: 0.79, standard: 0.8, stricter: 0.85, strictest: 0.87 },
    files: [],
    cloud: { providers: ['gemini'], model: 'gemini-embedding-2', dimensions: 768 },
  },
  {
    id: 'openai-3-small',
    title: 'OpenAI text-embedding-3-small (클라우드)',
    note: '한국어에서는 가장 덜 정확합니다. 내려받지 않고 AI 설정의 OpenAI API나 OpenAI 호환 연결로 보냅니다.',
    queryPrefix: '',
    passagePrefix: '',
    cutoffs: { loosest: 0.35, looser: 0.37, standard: 0.39, stricter: 0.44, strictest: 0.52 },
    files: [],
    cloud: {
      providers: ['openai-api', 'openai'],
      model: 'text-embedding-3-small',
      dimensions: 768,
    },
  },
];

export const packBytes = (pack: Pack): number =>
  pack.files.reduce((sum, file) => sum + file.bytes, 0);

/** Names the vectors a pack gives a memory's text: its model, and how the text is made (`passage`). */
export const spaceOf = (pack: Pack): string =>
  pack.cloud
    ? `${pack.id}:${pack.cloud.model}:${pack.cloud.dimensions || 0}:1`
    : `${pack.id}:${pack.files[0].sha256.slice(0, 12)}:1`;

/** The text of a memory that is encoded: what the test drafts were scored against. */
export const passage = (pack: Pack, entry: { title: string; body: string }): string =>
  `${pack.passagePrefix}${entry.title}. ${entry.body}`;
