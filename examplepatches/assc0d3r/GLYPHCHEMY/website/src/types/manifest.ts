export interface PatchOption {
  key?: string;
  title?: string;
  description?: string;
  type?: string;
  default?: unknown;
  values?: unknown[];
}

export interface PatchEntry {
  name: string;
  description?: string;
  use?: boolean;
  dependencies?: string[];
  compatiblePackages?: Record<string, string[] | null> | null;
  options?: PatchOption[];
}

export interface PatchManifest {
  version?: string;
  patches: PatchEntry[];
}

export interface ManifestSnapshot {
  version: string;
  savedAt: string;
  patches: PatchEntry[];
}

export type CategoryId =
  | 'typing'
  | 'visuals'
  | 'voice'
  | 'writing'
  | 'tools'
  | 'layouts'
  | 'privacy'
  | 'settings'
  | 'other';

export interface CategoryDef {
  id: CategoryId;
  label: string;
  re: RegExp | null;
}

export type ComparisonGroupId =
  | 'appearance'
  | 'effects'
  | 'voice'
  | 'writing'
  | 'layouts'
  | 'controls'
  | 'productivity'
  | 'typing'
  | 'specialist';

export interface ComparisonGroupDef {
  id: ComparisonGroupId;
  label: string;
  re: RegExp;
}

export interface CompatibilityEntry {
  pkg: string;
  version: string;
  count: number;
}

export interface ManifestDiff {
  hasPrevious: boolean;
  windowLabel: string;
  added: string[];
  removed: string[];
  modified: string[];
}

export type ThemeMode = 'system' | 'dark' | 'light';
export type SkinId = 'aurora' | 'obsidian' | 'ice' | 'ember';
export type StatusFilter = 'all' | 'enabled' | 'disabled';
export type SortOption = 'name' | 'enabled' | 'disabled' | 'options';
export type SyncState = 'loading' | 'live' | 'fallback' | 'error';
