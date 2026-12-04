import { useEffect, useState } from 'react';
import { Check, ChevronDown, ChevronUp, Copy, Download, ExternalLink } from 'lucide-react';

interface BundlePayload {
  name: string;
  version: string;
  filename: string;
  bytes: number;
  sha256: string;
  createdAt: string;
  description: string;
  repoUrl?: string;
  deepLinkUrl?: string;
  sourceUrl: string;
  downloadUrl: string;
  latestUrl: string;
  bundleJson: {
    created_at: string;
    description: string;
    download_url: string;
    signature_download_url: string;
    version: string;
  };
}

function formatBytes(bytes: number): string {
  if (!Number.isFinite(bytes) || bytes <= 0) return '—';
  const mib = bytes / (1024 * 1024);
  return `${mib.toFixed(2)} MB`;
}

function formatDate(isoLike: string): string {
  if (!isoLike) return '—';
  const parsed = new Date(isoLike.endsWith('Z') ? isoLike : `${isoLike}Z`);
  if (Number.isNaN(parsed.getTime())) return isoLike.slice(0, 10);
  return parsed.toLocaleDateString('en-US', {
    year: 'numeric',
    month: 'short',
    day: 'numeric',
  });
}

async function copyText(text: string): Promise<boolean> {
  try {
    if (navigator.clipboard && window.isSecureContext) {
      await navigator.clipboard.writeText(text);
      return true;
    }
  } catch {
    // fallback below
  }
  try {
    const area = document.createElement('textarea');
    area.value = text;
    area.style.position = 'fixed';
    area.style.opacity = '0';
    document.body.appendChild(area);
    area.focus();
    area.select();
    const ok = document.execCommand('copy');
    document.body.removeChild(area);
    return ok;
  } catch {
    return false;
  }
}

export function App() {
  const [bundle, setBundle] = useState<BundlePayload | null>(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);
  const [copiedUrl, setCopiedUrl] = useState(false);
  const [copiedHash, setCopiedHash] = useState(false);
  const [showJson, setShowJson] = useState(false);

  const repoUrl = bundle?.repoUrl || 'github.com/v1rtu0s/morphe-googlemaps-blitzer';
  const deepLinkUrl =
    bundle?.deepLinkUrl || 'https://morphe.software/add-source?github=v1rtu0s/morphe-googlemaps-blitzer';
  const sourceUrl =
    bundle?.sourceUrl ||
    'https://raw.githubusercontent.com/v1rtu0s/morphe-googlemaps-blitzer/main/patches-bundle.json';
  const downloadUrl =
    bundle?.downloadUrl ||
    'https://raw.githubusercontent.com/v1rtu0s/morphe-googlemaps-blitzer/main/bundles/patches-2.9.9-blitzer-v7.mpp';

  useEffect(() => {
    let cancelled = false;
    fetch('/api/bundle', { cache: 'no-store' })
      .then(async (res) => {
        if (!res.ok) {
          throw new Error(`HTTP ${res.status}`);
        }
        return (await res.json()) as BundlePayload;
      })
      .then((data) => {
        if (!cancelled) {
          setBundle(data);
          setError(null);
        }
      })
      .catch((err: unknown) => {
        if (!cancelled) {
          setError(err instanceof Error ? err.message : 'Unable to load bundle metadata');
        }
      })
      .finally(() => {
        if (!cancelled) setLoading(false);
      });
    return () => {
      cancelled = true;
    };
  }, []);

  const handleCopyUrl = async () => {
    const ok = await copyText(repoUrl);
    if (ok) {
      setCopiedUrl(true);
      window.setTimeout(() => setCopiedUrl(false), 2200);
    }
  };

  const handleCopyHash = async () => {
    if (!bundle?.sha256) return;
    const ok = await copyText(bundle.sha256);
    if (ok) {
      setCopiedHash(true);
      window.setTimeout(() => setCopiedHash(false), 2200);
    }
  };

  return (
    <div className="min-h-screen bg-slate-50 text-slate-900 flex flex-col">
      <header className="border-b border-slate-200 bg-white">
        <div className="max-w-4xl mx-auto px-6 h-16 flex items-center justify-between gap-8">
          <a
            href="/"
            className="font-display text-base font-semibold tracking-tight text-slate-900 whitespace-nowrap shrink-0"
          >
            Ungoogled Maps Patches
          </a>

          <nav className="hidden sm:flex items-center gap-6 text-sm text-slate-600">
            <a href="#setup" className="hover:text-slate-900 transition-colors whitespace-nowrap shrink-0">
              Setup
            </a>
            <a
              href="/patches-bundle.json"
              target="_blank"
              rel="noreferrer"
              className="hover:text-slate-900 transition-colors whitespace-nowrap shrink-0"
            >
              Bundle JSON
            </a>
            <a href="#verify" className="hover:text-slate-900 transition-colors whitespace-nowrap shrink-0">
              Verification
            </a>
          </nav>

          <a
            href={downloadUrl}
            download={bundle?.filename || 'patches-latest.mpp'}
            className="inline-flex items-center gap-2 px-4 py-2 rounded-lg text-xs font-medium bg-slate-900 text-white hover:bg-slate-800 transition-colors whitespace-nowrap shrink-0 focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-slate-900"
          >
            <Download className="w-3.5 h-3.5" aria-hidden="true" />
            <span>Download .mpp</span>
          </a>
        </div>
      </header>

      <main className="flex-1 max-w-4xl w-full mx-auto px-6 py-12 sm:py-16 space-y-12">
        <section className="space-y-6">
          <div className="space-y-3">
            <h1 className="font-display text-3xl sm:text-4xl font-bold tracking-tight text-slate-900 [text-wrap:balance]">
              Google Maps patch source for Morphe
            </h1>
            <p className="text-base text-slate-600 leading-relaxed max-w-2xl">
              Add this remote URL in Morphe Manager once to install the latest Google Maps speed camera bundle and
              receive future updates directly inside the app.
            </p>
            <div className="flex flex-wrap items-center gap-x-2.5 gap-y-1 text-xs text-slate-500 tabular-nums pt-1">
              <span>{loading ? 'Loading release...' : `Version ${bundle?.version || '2.9.9-blitzer.7'}`}</span>
              <span aria-hidden="true">·</span>
              <span>{bundle ? formatBytes(bundle.bytes) : '—'}</span>
              <span aria-hidden="true">·</span>
              <span>Google Maps only</span>
              {bundle?.createdAt && (
                <>
                  <span aria-hidden="true">·</span>
                  <span>Updated {formatDate(bundle.createdAt)}</span>
                </>
              )}
            </div>
          </div>

          {error && (
            <div className="rounded-lg border border-red-200 bg-red-50 px-4 py-3 text-sm text-red-800">
              Could not load live bundle metadata ({error}). The remote URL below is still ready to copy.
            </div>
          )}

          <div className="bg-white border border-slate-200 rounded-xl p-6 sm:p-8 space-y-5">
            <div className="space-y-2">
              <label htmlFor="morphe-source-url" className="block text-sm font-medium text-slate-900">
                Morphe remote source (GitHub repository)
              </label>
              <div className="flex flex-col sm:flex-row gap-3">
                <input
                  id="morphe-source-url"
                  type="text"
                  readOnly
                  value={repoUrl}
                  onFocus={(e) => e.currentTarget.select()}
                  className="flex-1 min-w-0 rounded-lg border border-slate-200 bg-slate-50 px-4 py-3 font-mono text-sm text-slate-900 focus:outline-none focus:ring-2 focus:ring-slate-900/15 focus:border-slate-400"
                />
                <button
                  type="button"
                  onClick={handleCopyUrl}
                  className="inline-flex items-center justify-center gap-2 px-5 py-3 rounded-lg bg-slate-900 text-white text-sm font-medium hover:bg-slate-800 active:scale-[0.99] transition-all whitespace-nowrap shrink-0 cursor-pointer focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-slate-900"
                >
                  {copiedUrl ? (
                    <>
                      <Check className="w-4 h-4 text-emerald-400" aria-hidden="true" />
                      <span>Copied URL</span>
                    </>
                  ) : (
                    <>
                      <Copy className="w-4 h-4" aria-hidden="true" />
                      <span>Copy source URL</span>
                    </>
                  )}
                </button>
              </div>
              <p className="text-xs text-slate-500">
                Direct JSON:{' '}
                <a
                  href={sourceUrl}
                  target="_blank"
                  rel="noreferrer"
                  className="font-mono text-slate-700 hover:text-slate-950 underline underline-offset-2 break-all"
                >
                  {sourceUrl}
                </a>
              </p>
            </div>

            <div className="flex flex-wrap items-center gap-x-6 gap-y-2 pt-1 text-sm">
              <a
                href={deepLinkUrl}
                target="_blank"
                rel="noreferrer"
                className="inline-flex items-center gap-1.5 font-medium text-slate-900 hover:text-slate-700 transition-colors whitespace-nowrap"
              >
                <ExternalLink className="w-4 h-4" aria-hidden="true" />
                <span>Open in Morphe Manager</span>
              </a>

              <a
                href={downloadUrl}
                download={bundle?.filename || 'patches-2.9.9-blitzer-v7.mpp'}
                className="inline-flex items-center gap-1.5 font-medium text-slate-700 hover:text-slate-950 transition-colors whitespace-nowrap"
              >
                <Download className="w-4 h-4" aria-hidden="true" />
                <span>Download {bundle?.filename || 'latest .mpp'}</span>
              </a>

              <button
                type="button"
                onClick={() => setShowJson((v) => !v)}
                className="inline-flex items-center gap-1.5 text-slate-600 hover:text-slate-900 transition-colors whitespace-nowrap cursor-pointer"
              >
                <span>Inspect patches-bundle.json</span>
                {showJson ? (
                  <ChevronUp className="w-4 h-4" aria-hidden="true" />
                ) : (
                  <ChevronDown className="w-4 h-4" aria-hidden="true" />
                )}
              </button>
            </div>

            {showJson && (
              <div className="pt-2 border-t border-slate-100">
                <pre className="rounded-lg bg-slate-950 text-slate-100 p-4 text-xs font-mono overflow-x-auto leading-relaxed">
                  {JSON.stringify(
                    bundle?.bundleJson ?? {
                      created_at: '',
                      description: '',
                      download_url: downloadUrl,
                      signature_download_url: '',
                      version: '2.9.9-blitzer.7',
                    },
                    null,
                    2,
                  )}
                </pre>
              </div>
            )}
          </div>
        </section>

        <section id="setup" className="border-t border-slate-200 pt-10 space-y-6">
          <h2 className="font-display text-xl font-semibold tracking-tight text-slate-900">
            How to add in Morphe Manager
          </h2>
          <ol className="grid grid-cols-1 md:grid-cols-3 gap-8">
            <li className="space-y-2">
              <p className="text-sm font-semibold text-slate-900">01. Open Sources</p>
              <p className="text-sm text-slate-600 leading-relaxed">
                Open Morphe Manager on your Android device, tap <strong className="font-medium text-slate-900">Sources</strong> in
                the bottom bar, and press <strong className="font-medium text-slate-900">+</strong>.
              </p>
            </li>
            <li className="space-y-2">
              <p className="text-sm font-semibold text-slate-900">02. Paste the remote URL</p>
              <p className="text-sm text-slate-600 leading-relaxed">
                Choose <strong className="font-medium text-slate-900">Remote</strong>, paste the{' '}
                <code className="font-mono text-xs text-slate-800">patches-bundle.json</code> link above, and tap{' '}
                <strong className="font-medium text-slate-900">Add</strong>.
              </p>
            </li>
            <li className="space-y-2">
              <p className="text-sm font-semibold text-slate-900">03. Update from the app</p>
              <p className="text-sm text-slate-600 leading-relaxed">
                When a newer <code className="font-mono text-xs text-slate-800">.mpp</code> build is published here,
                Morphe shows the update on the source card so you can re-patch in one tap.
              </p>
            </li>
          </ol>
        </section>

        <section id="verify" className="border-t border-slate-200 pt-10 grid grid-cols-1 md:grid-cols-2 gap-8">
          <div className="space-y-2">
            <h2 className="font-display text-base font-semibold text-slate-900">Manual local import</h2>
            <p className="text-sm text-slate-600 leading-relaxed">
              If you prefer importing the file directly, download the{' '}
              <code className="font-mono text-xs text-slate-800">.mpp</code> bundle and add it via{' '}
              <strong className="font-medium text-slate-900">Sources → + → Local</strong>. Opening a newer{' '}
              <code className="font-mono text-xs text-slate-800">.mpp</code> from your file manager updates the
              existing source in place.
            </p>
          </div>

          <div className="space-y-3">
            <h2 className="font-display text-base font-semibold text-slate-900">Current package</h2>
            <dl className="space-y-2 text-sm">
              <div className="flex items-baseline justify-between gap-4">
                <dt className="text-slate-500 shrink-0">File</dt>
                <dd className="font-mono text-xs text-slate-900 truncate">
                  {bundle?.filename || 'patches-2.9.9-blitzer-v7.mpp'}
                </dd>
              </div>
              <div className="flex items-baseline justify-between gap-4">
                <dt className="text-slate-500 shrink-0">Size</dt>
                <dd className="font-mono text-xs text-slate-900 tabular-nums">
                  {bundle ? `${formatBytes(bundle.bytes)} (${bundle.bytes.toLocaleString()} bytes)` : '—'}
                </dd>
              </div>
              <div className="flex items-center justify-between gap-4">
                <dt className="text-slate-500 shrink-0">SHA-256</dt>
                <dd className="flex items-center gap-2 min-w-0">
                  <span className="font-mono text-xs text-slate-900 truncate tabular-nums">
                    {bundle?.sha256 ? `${bundle.sha256.slice(0, 20)}…` : '—'}
                  </span>
                  {bundle?.sha256 && (
                    <button
                      type="button"
                      onClick={handleCopyHash}
                      className="text-xs font-medium text-slate-600 hover:text-slate-900 whitespace-nowrap shrink-0 cursor-pointer"
                    >
                      {copiedHash ? 'Copied' : 'Copy'}
                    </button>
                  )}
                </dd>
              </div>
            </dl>
          </div>
        </section>
      </main>

      <footer className="border-t border-slate-200 bg-white">
        <div className="max-w-4xl mx-auto px-6 py-5 flex flex-col sm:flex-row items-start sm:items-center justify-between gap-2 text-xs text-slate-500">
          <span>Ungoogled Maps patch bundle for Morphe Manager</span>
          <span className="font-mono tabular-nums">/patches-bundle.json · /patches-latest.mpp</span>
        </div>
      </footer>
    </div>
  );
}

export default App;
