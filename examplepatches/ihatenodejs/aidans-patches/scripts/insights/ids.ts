const PACKAGE_NAME =
  /^[A-Za-z][A-Za-z0-9_]*(?:\.[A-Za-z][A-Za-z0-9_]*)+(?![\s\S])/;

/** Encode an exact Android package name for use in record IDs, not as identity. */
export function packageSlug(packageName: string): string {
  if (
    typeof packageName !== 'string' ||
    packageName.length > 255 ||
    !PACKAGE_NAME.test(packageName)
  ) {
    throw new Error('Invalid Android package name');
  }
  return packageName
    .toLowerCase()
    .replace(/[^a-z0-9]+/g, '-')
    .replace(/^-|-$/g, '');
}

/** Encode an exact version name for a directory; collisions require dataset-level checks. */
export function versionSlug(versionName: string): string {
  if (
    typeof versionName !== 'string' ||
    versionName.length === 0 ||
    versionName.length > 200 ||
    !/\S/u.test(versionName)
  ) {
    throw new Error('Invalid version name');
  }
  if (/(?:^|[\\/])\.{1,2}(?:[\\/]|$)/u.test(versionName)) {
    throw new Error('Version name contains a traversal component');
  }
  const slug =
    versionName
      .replace(/[^A-Za-z0-9._~-]/gu, '-')
      .replace(/-+/g, '-')
      .replace(/^-|-$/g, '') || 'unknown';
  if (slug === '.' || slug === '..') throw new Error('Reserved version slug');
  return slug === 'coverage.json' || slug === 'coverage-candidates.json'
    ? `~${slug}`
    : slug;
}
