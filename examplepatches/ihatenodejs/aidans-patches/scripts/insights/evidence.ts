import type { GitBlobEvidence, GitCommitEvidence } from './types';

export interface PublicEvidenceLink {
  url: string;
  label: string;
  kind: string;
  asOf: string;
}

/** Escape untrusted text for Markdown; HTML metacharacters are encoded too. */
export function escapeEvidenceText(text: string): string {
  return (
    text
      .replace(/&/g, '&amp;')
      .replace(/</g, '&lt;')
      .replace(/>/g, '&gt;')
      .replace(/[\\`*_{}[\]()#+.!|~-]/g, '\\$&')
      // oxlint-disable-next-line no-control-regex
      .replace(/[\u0000-\u001f\u007f]/g, ' ')
  );
}

/** Only immutable Git identity and its non-sensitive classification are exposed.
 * Notes, retention, digests and all other input properties are intentionally omitted.
 * A link is not proof that the repository, commit, lines, or claim are authentic. */
export function evidenceLink(
  repository: string,
  ref: GitBlobEvidence | GitCommitEvidence,
): PublicEvidenceLink {
  const base =
    /^https:\/\/github\.com\/([A-Za-z0-9_.-]+)\/([A-Za-z0-9_.-]+)(?![\s\S])/.exec(
      repository,
    );
  if (
    !base ||
    [base[1], base[2]].some(
      (s) => s === '.' || s === '..' || s.endsWith('.git'),
    )
  )
    throw new Error('Invalid public repository URL');
  if (!/^[0-9a-f]{40}(?![\s\S])/.test(ref.commit))
    throw new Error('Evidence requires a full immutable commit');
  const date = /^\d{4}-\d{2}-\d{2}(?![\s\S])/.test(ref.asOf)
    ? Date.parse(`${ref.asOf}T00:00:00Z`)
    : NaN;
  if (
    !['documented-source', 'git-history', 'review-decision'].includes(
      ref.kind,
    ) ||
    !Number.isFinite(date) ||
    new Date(date).toISOString().slice(0, 10) !== ref.asOf
  )
    throw new Error('Invalid public evidence classification');
  let url = `${repository}/commit/${ref.commit}`;
  let label = `commit ${ref.commit}`;
  if (ref.type === 'git-blob' || ref.type === 'docs-path') {
    const path = ref.path;
    if (
      !/^[A-Za-z0-9_@+.,~ -]+(?:\/[A-Za-z0-9_@+.,~ -]+)*(?![\s\S])/.test(
        path,
      ) ||
      path.split('/').some((part) => part === '.' || part === '..') ||
      (ref.type === 'docs-path' && !path.startsWith('docs/'))
    )
      throw new Error('Unsafe evidence path');
    let fragment = '';
    if (ref.lines !== null) {
      const { start, end } = ref.lines;
      if (
        !Number.isSafeInteger(start) ||
        !Number.isSafeInteger(end) ||
        start < 1 ||
        end < start ||
        end > 10_000_000
      )
        throw new Error('Invalid evidence lines');
      fragment = start === end ? `#L${start}` : `#L${start}-L${end}`;
    }
    url = `${repository}/blob/${ref.commit}/${path.split('/').map(encodeURIComponent).join('/')}${fragment}`;
    label = `${path}${ref.lines ? `:${ref.lines.start}-${ref.lines.end}` : ''}`;
  } else if (ref.type !== 'git-commit')
    throw new Error('Unsupported public evidence type');
  return {
    url,
    label: escapeEvidenceText(label),
    kind: ref.kind,
    asOf: ref.asOf,
  };
}
