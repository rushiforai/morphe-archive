import fallbackData from '../data/fallbackManifest.json';
import type {
  CategoryDef,
  CategoryId,
  ComparisonGroupDef,
  CompatibilityEntry,
  ManifestDiff,
  ManifestSnapshot,
  PatchEntry,
  PatchManifest,
} from '../types/manifest';

export const REPO_SLUG = 'assc0d3r/GLYPHCHEMY';
export const MANIFEST_URL = `https://raw.githubusercontent.com/${REPO_SLUG}/main/patches-list.json`;
export const GITHUB_URL = `https://github.com/${REPO_SLUG}`;
export const MANIFEST_BLOB_URL = `${GITHUB_URL}/blob/main/patches-list.json`;
export const LICENSE_URL = `${GITHUB_URL}/blob/main/LICENSE`;
export const MORPHE_ADD_URL = `https://morphe.software/add-source?github=${REPO_SLUG}`;
export const REFRESH_MS = 180_000;
export const SNAPSHOT_KEY = 'glyphchemy.manifest.snapshot.v2';
export const THEME_KEY = 'glyphchemy.appearance.v1';

export const CATEGORIES: CategoryDef[] = [
  {
    id: 'typing',
    label: 'Typing & gestures',
    re: /swipe|gesture|cursor|spacebar|keypress|typing|flick|glide|backspace|haptic|punctuation|trackpad|key repeat|multiglide/i,
  },
  {
    id: 'visuals',
    label: 'Themes & visuals',
    re: /theme|visual|glass|colour|color|icon|shape|rounded|amoled|dark mode|animation|translucent|panel|emoji size|background|glow|trail/i,
  },
  {
    id: 'voice',
    label: 'Voice & language input',
    re: /voice|speech|microphone|transcri|dictat|rambler|parakeet|ocr|scan text/i,
  },
  {
    id: 'writing',
    label: 'Writing & suggestions',
    re: /writing|grammar|dictionary|dictionar|suggestion|autofill|prediction|calculator|translation|spell|text correction/i,
  },
  {
    id: 'tools',
    label: 'Clipboard & tools',
    re: /clipboard|quick insert|toolbar|symbol|ftp|web search|server|productivity|utility|tasker event/i,
  },
  {
    id: 'layouts',
    label: 'Layouts & languages',
    re: /layout|split keyboard|qwerty|zhuyin|bottom row|tab order|key arrangement|language switch/i,
  },
  {
    id: 'privacy',
    label: 'Privacy & cleanup',
    re: /privacy|tracker|hijack|background sync|cloud backup|permission|offline only|remote update|signature bypass|play services|remove extra files/i,
  },
  {
    id: 'settings',
    label: 'Settings & automation',
    re: /setting|automation|tasker|backup|developer|package name|branding|preference|configuration|profile/i,
  },
  { id: 'other', label: 'Other / unclassified', re: null },
];

export const COMPARISON_GROUPS: ComparisonGroupDef[] = [
  {
    id: 'appearance',
    label: 'Themes & appearance',
    re: /theme|icon pack|key shape|g logo on spacebar|amoled|emoji size/i,
  },
  {
    id: 'effects',
    label: 'Glass & effects',
    re: /frosted glass|glass panel|glass press|translucent bottom bar|immersive keyboard|glide trail customization|typing effects/i,
  },
  {
    id: 'voice',
    label: 'Voice & language input',
    re: /rambler|parakeet|voice typing|microphone|ocr|scan text/i,
  },
  {
    id: 'writing',
    label: 'Writing & suggestions',
    re: /writing tools|grammar checker|inline suggestions|autofill|field adaptation|dictionary|translate limit|proactive suggestions|multilingual suggestion|suggestions/i,
  },
  {
    id: 'layouts',
    label: 'Layouts & accessibility',
    re: /layout|split keyboard|zhuyin|tab order|emoji key on right/i,
  },
  {
    id: 'controls',
    label: 'Privacy & app controls',
    re: /block app hijacking|cloud backup|play services|remove permissions|remove extra files|key mapper|per-app profiles|package name|custom branding|developer options|settings homepage|access points/i,
  },
  {
    id: 'productivity',
    label: 'Clipboard & productivity',
    re: /clipboard|toolbar|quick insert|ftp server|floating web search|tasker event|top toolbar|custom top row|backup & restore/i,
  },
  {
    id: 'typing',
    label: 'Typing & gestures',
    re: /swipe|flick|spacebar|backspace|multiglide|haptic|smart bar|keypress|punctuation|custom hold|thicc top bar|cursor trackpad/i,
  },
  {
    id: 'specialist',
    label: 'Specialist & experimental',
    re: /.+/i,
  },
];

export function cleanText(value: unknown): string {
  return String(value == null ? '' : value)
    .replace(/\s+/g, ' ')
    .trim();
}

export function readStorage(key: string): string | null {
  try {
    return window.localStorage.getItem(key);
  } catch {
    return null;
  }
}

export function writeStorage(key: string, value: string): boolean {
  try {
    window.localStorage.setItem(key, value);
    return true;
  } catch {
    return false;
  }
}

export function categoryOf(patch: PatchEntry): CategoryId {
  const text = `${cleanText(patch.name)} ${cleanText(patch.description)}`;
  for (const category of CATEGORIES) {
    if (category.id !== 'other' && category.re && category.re.test(text)) {
      return category.id;
    }
  }
  return 'other';
}

export function categoryName(id: CategoryId): string {
  const found = CATEGORIES.find((c) => c.id === id);
  return found ? found.label : CATEGORIES[CATEGORIES.length - 1].label;
}

export function validateManifest(data: unknown): PatchManifest {
  if (!data || typeof data !== 'object' || !Array.isArray((data as PatchManifest).patches)) {
    throw new Error('Manifest does not contain a patches array.');
  }
  const manifest = data as PatchManifest;
  const seen = new Set<string>();
  for (const p of manifest.patches) {
    if (!p || typeof p.name !== 'string' || !p.name.trim()) {
      throw new Error('A patch entry has no valid name.');
    }
    if (seen.has(p.name)) {
      throw new Error(`Duplicate patch name: ${p.name}`);
    }
    seen.add(p.name);
    if (p.dependencies != null && !Array.isArray(p.dependencies)) {
      throw new Error(`Invalid dependencies for ${p.name}`);
    }
    if (p.options != null && !Array.isArray(p.options)) {
      throw new Error(`Invalid options for ${p.name}`);
    }
    if (
      p.compatiblePackages != null &&
      (typeof p.compatiblePackages !== 'object' || Array.isArray(p.compatiblePackages))
    ) {
      throw new Error(`Invalid compatiblePackages for ${p.name}`);
    }
  }
  return manifest;
}

export async function fetchLiveManifest(url = MANIFEST_URL): Promise<PatchManifest> {
  const sep = url.includes('?') ? '&' : '?';
  const response = await fetch(`${url}${sep}v=${Date.now()}`, { cache: 'no-store' });
  if (!response.ok) {
    throw new Error(`${response.status} ${response.statusText}`);
  }
  const json: unknown = await response.json();
  return validateManifest(json);
}

export function getBundledManifest(): PatchManifest {
  return validateManifest(fallbackData);
}

export function formatClock(date = new Date()): string {
  return new Intl.DateTimeFormat(undefined, {
    hour: '2-digit',
    minute: '2-digit',
    month: 'short',
    day: 'numeric',
  }).format(date);
}

export function buildCompatibilityEntries(patches: PatchEntry[]): CompatibilityEntry[] {
  const map = new Map<string, CompatibilityEntry>();
  patches.forEach((p) => {
    Object.entries(p.compatiblePackages || {}).forEach(([pkg, versions]) => {
      (Array.isArray(versions) ? versions : []).forEach((version) => {
        const key = `${pkg}|${version}`;
        const existing = map.get(key);
        if (existing) {
          existing.count += 1;
        } else {
          map.set(key, { pkg, version, count: 1 });
        }
      });
    });
  });
  return [...map.values()].sort(
    (a, b) => a.pkg.localeCompare(b.pkg) || a.version.localeCompare(b.version),
  );
}

export function loadStoredSnapshot(): ManifestSnapshot | null {
  try {
    const raw = readStorage(SNAPSHOT_KEY);
    if (!raw) return null;
    const parsed = JSON.parse(raw) as ManifestSnapshot;
    return parsed && Array.isArray(parsed.patches) ? parsed : null;
  } catch {
    return null;
  }
}

export function saveStoredSnapshot(manifest: PatchManifest): void {
  const snapshot: ManifestSnapshot = {
    version: String(manifest.version || ''),
    savedAt: new Date().toISOString(),
    patches: manifest.patches,
  };
  writeStorage(SNAPSHOT_KEY, JSON.stringify(snapshot));
}

export function computeManifestDiff(
  previous: ManifestSnapshot | null,
  current: PatchManifest,
): ManifestDiff {
  if (!previous) {
    return {
      hasPrevious: false,
      windowLabel: 'Baseline saved',
      added: [],
      removed: [],
      modified: [],
    };
  }
  const before = new Map(previous.patches.map((p) => [p.name, p]));
  const after = new Map(current.patches.map((p) => [p.name, p]));
  const added = current.patches
    .filter((p) => !before.has(p.name))
    .map((p) => p.name)
    .sort();
  const modified = current.patches
    .filter((p) => before.has(p.name) && JSON.stringify(before.get(p.name)) !== JSON.stringify(p))
    .map((p) => p.name)
    .sort();
  const removed = previous.patches
    .filter((p) => !after.has(p.name))
    .map((p) => p.name)
    .sort();

  return {
    hasPrevious: true,
    windowLabel: `${previous.version || 'previous'} → ${current.version || 'current'}`,
    added,
    removed,
    modified,
  };
}

export function buildComparisonMatches(patches: PatchEntry[]): {
  byGroup: Record<string, PatchEntry[]>;
  totalMatched: number;
} {
  let totalMatched = 0;
  const unassigned = new Set(patches);
  const byGroup: Record<string, PatchEntry[]> = {};

  COMPARISON_GROUPS.forEach((group) => {
    const matches = patches
      .filter((p) => unassigned.has(p) && group.re.test(cleanText(p.name)))
      .sort((a, b) => a.name.localeCompare(b.name));
    matches.forEach((p) => unassigned.delete(p));
    totalMatched += matches.length;
    byGroup[group.id] = matches;
  });

  return { byGroup, totalMatched };
}
