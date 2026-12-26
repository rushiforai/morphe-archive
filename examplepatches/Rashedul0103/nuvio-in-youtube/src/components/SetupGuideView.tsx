import { useState } from 'react';
import { Check, Copy, Download, ExternalLink, Smartphone } from 'lucide-react';
import type { PatchConfig } from '../types/stremio';

interface SetupGuideViewProps {
  config: PatchConfig;
  onDownloadZip: () => void;
  downloading: boolean;
}

const VIVO_CHECKS = [
  'Install GmsCore (MicroG) and keep it excluded from Funtouch OS Background power consumption management.',
  'Allow Morphe Manager to install unknown apps in Android 12 Settings → Apps → Special app access.',
  'Set patched YouTube battery usage to Unrestricted so fullscreen rotation or background pauses never reset a stream.',
  'Keep your official MorpheApp/morphe-patches source enabled alongside your new custom source.',
  'Use a full YouTube APK (not split APKM/XAPK) matching the version shown in your patch compatibility block.',
];

export function SetupGuideView({ config, onDownloadZip, downloading }: SetupGuideViewProps) {
  const [checked, setChecked] = useState<Record<number, boolean>>({});
  const [copiedSource, setCopiedSource] = useState(false);

  const sourceString = `${config.repoOwner.trim() || 'your-username'}/${
    config.repoName.trim() || 'tubestream-morphe-patches'
  }`;

  const copySource = () => {
    navigator.clipboard?.writeText(sourceString).catch(() => {});
    setCopiedSource(true);
    window.setTimeout(() => setCopiedSource(false), 1600);
  };

  return (
    <div className="space-y-8 max-w-4xl">
      <div className="space-y-2">
        <h2 className="font-display text-2xl font-semibold tracking-tight">
          Add this patch to Morphe Manager on Vivo Android 12
        </h2>
        <p className="text-sm text-neutral-600 dark:text-neutral-400 leading-relaxed">
          No root required. Because this repository includes a pre-configured GitHub Actions workflow, GitHub compiles your <span className="font-mono text-xs">.mpp</span> patch bundle automatically so Morphe Manager can pull it right alongside the official patches.
        </p>
      </div>

      {/* Numbered Steps */}
      <ol className="divide-y divide-neutral-200 dark:divide-white/10 rounded-xl border border-neutral-200 dark:border-white/10 bg-white dark:bg-[#141414]">
        <li className="p-5 flex flex-col sm:flex-row sm:items-center justify-between gap-4">
          <div className="space-y-1">
            <h3 className="text-sm font-semibold">01. Download your customized patch repository</h3>
            <p className="text-xs text-neutral-600 dark:text-neutral-400 leading-relaxed">
              Contains the lightweight Kotlin Morphe patch, <span className="font-mono">HostUiBridge</span> (reuses YouTube’s player, CC/Gear buttons, icons & theme), Keystore encryption, built-in <span className="font-mono">org.json</span>, and CI workflow.
            </p>
          </div>
          <button
            onClick={onDownloadZip}
            disabled={downloading}
            className="h-9 px-4 rounded-lg bg-[#FF0033] hover:bg-[#E0002D] text-white text-xs font-medium inline-flex items-center gap-2 shrink-0 self-start sm:self-center transition-colors disabled:opacity-60"
          >
            <Download className="h-3.5 w-3.5" />
            {downloading ? 'Packaging...' : 'Download .zip'}
          </button>
        </li>

        <li className="p-5 space-y-1.5">
          <h3 className="text-sm font-semibold">02. Push to GitHub and wait for the release bundle</h3>
          <p className="text-xs text-neutral-600 dark:text-neutral-400 leading-relaxed">
            Create a new repository named <span className="font-mono text-neutral-900 dark:text-neutral-100">{config.repoName}</span>, unzip the downloaded folder into it, and push to <span className="font-mono">main</span>. The included <span className="font-mono">.github/workflows/build.yml</span> runs <span className="font-mono">./gradlew buildAndroid</span> and publishes the <span className="font-mono">.mpp</span> file to GitHub Releases.
          </p>
        </li>

        <li className="p-5 space-y-2.5">
          <h3 className="text-sm font-semibold">03. Register as a custom source in Morphe Manager</h3>
          <p className="text-xs text-neutral-600 dark:text-neutral-400 leading-relaxed">
            Open Morphe Manager → Settings → Patch Sources → Add Source, then paste your repository identifier:
          </p>
          <div className="flex items-center gap-2 max-w-md">
            <code className="flex-1 h-9 px-3 rounded-lg bg-neutral-100 dark:bg-[#0F0F0F] border border-neutral-200 dark:border-white/10 text-xs font-mono flex items-center truncate">
              {sourceString}
            </code>
            <button
              onClick={copySource}
              className="h-9 px-3 rounded-lg border border-neutral-200 dark:border-white/10 hover:bg-neutral-100 dark:hover:bg-white/10 text-xs font-medium inline-flex items-center gap-1.5 shrink-0"
            >
              {copiedSource ? <Check className="h-3.5 w-3.5 text-emerald-500" /> : <Copy className="h-3.5 w-3.5" />}
              {copiedSource ? 'Copied' : 'Copy'}
            </button>
          </div>
        </li>

        <li className="p-5 space-y-1.5">
          <h3 className="text-sm font-semibold">04. Patch YouTube alongside your official patches</h3>
          <p className="text-xs text-neutral-600 dark:text-neutral-400 leading-relaxed">
            In Morphe Manager, select YouTube <span className="font-mono tabular-nums">{config.youtubeTargetVersion}</span>, keep all your preferred official patches checked, add <strong>Stremio inside YouTube</strong>, tap Patch, and install over your existing non-rooted patched YouTube build.
          </p>
        </li>
      </ol>

      {/* Vivo Android 12 Checklist */}
      <section className="rounded-xl border border-neutral-200 dark:border-white/10 p-5 space-y-3 bg-white dark:bg-[#141414]">
        <div className="flex items-center gap-2">
          <Smartphone className="h-4.5 w-4.5 text-[#FF0033]" />
          <h3 className="font-display text-base font-semibold">Vivo Android 12 (Funtouch OS) checklist</h3>
        </div>
        <div className="space-y-2.5 pt-1">
          {VIVO_CHECKS.map((item, idx) => (
            <label key={idx} className="flex items-start gap-2.5 text-xs text-neutral-700 dark:text-neutral-300 cursor-pointer leading-relaxed">
              <input
                type="checkbox"
                checked={Boolean(checked[idx])}
                onChange={() => setChecked((p) => ({ ...p, [idx]: !p[idx] }))}
                className="accent-[#FF0033] h-4 w-4 mt-0.5 shrink-0"
              />
              <span className={checked[idx] ? 'line-through opacity-60' : ''}>{item}</span>
            </label>
          ))}
        </div>
      </section>

      {/* Upstream Reference Links */}
      <section className="space-y-2.5">
        <h3 className="text-xs font-semibold text-neutral-500 dark:text-neutral-400">
          Upstream references used by this patch design
        </h3>
        <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 gap-2.5 text-xs">
          {[
            { label: 'NuvioMobile-Enhanced (Home UI)', url: 'https://github.com/luqmanfadlli/NuvioMobile-Enhanced' },
            { label: 'NuvioMobile (Core UX)', url: 'https://github.com/NuvioMedia/NuvioMobile' },
            { label: 'Stremio Addon SDK', url: 'https://github.com/Stremio/stremio-addon-sdk' },
            { label: 'Stremio Core', url: 'https://github.com/Stremio/stremio-core' },
            { label: 'Stremio Web', url: 'https://github.com/Stremio/stremio-web' },
            { label: 'Morphe Official Patches', url: 'https://github.com/MorpheApp/morphe-patches' },
            { label: 'Morphe Patches Template', url: 'https://github.com/MorpheApp/morphe-patches-template' },
          ].map((link) => (
            <a
              key={link.url}
              href={link.url}
              target="_blank"
              rel="noreferrer"
              className="px-3 py-2.5 rounded-lg border border-neutral-200 dark:border-white/10 hover:bg-neutral-50 dark:hover:bg-white/5 flex items-center justify-between gap-2 transition-colors"
            >
              <span className="truncate font-medium">{link.label}</span>
              <ExternalLink className="h-3.5 w-3.5 text-neutral-400 shrink-0" />
            </a>
          ))}
        </div>
      </section>
    </div>
  );
}
