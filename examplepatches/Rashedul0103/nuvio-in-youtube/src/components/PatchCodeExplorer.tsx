import { useMemo, useState } from 'react';
import { Check, Copy, Download, FileCode2, FolderOpen } from 'lucide-react';
import { estimateExtensionSize, generateMorpheRepoFiles } from '../lib/morpheRepoGenerator';
import type { PatchConfig } from '../types/stremio';

interface PatchCodeExplorerProps {
  config: PatchConfig;
  onConfigChange: (next: PatchConfig) => void;
  onDownloadZip: () => void;
  downloading: boolean;
}

export function PatchCodeExplorer({
  config,
  onConfigChange,
  onDownloadZip,
  downloading,
}: PatchCodeExplorerProps) {
  const files = useMemo(() => generateMorpheRepoFiles(config), [config]);
  const sizeEstimate = useMemo(() => estimateExtensionSize(config), [config]);
  const [selectedPath, setSelectedPath] = useState<string>(files[6]?.path ?? files[0].path);
  const [copied, setCopied] = useState(false);

  const activeFile = useMemo(
    () => files.find((f) => f.path === selectedPath) ?? files[0],
    [files, selectedPath]
  );

  const handleCopy = () => {
    navigator.clipboard?.writeText(activeFile.content).catch(() => {});
    setCopied(true);
    window.setTimeout(() => setCopied(false), 1600);
  };

  return (
    <div className="space-y-6">
      {/* Live Repository Customization Strip */}
      <div className="rounded-xl border border-neutral-200 dark:border-white/10 bg-neutral-50 dark:bg-[#161616] p-5 space-y-4">
        <div className="flex flex-wrap items-center justify-between gap-4">
          <div className="space-y-0.5">
            <h2 className="font-display text-lg font-semibold tracking-tight">
              Morphe patch repository settings
            </h2>
            <p className="text-sm text-neutral-600 dark:text-neutral-400">
              Updates the Kotlin patch DSL, Android extension Java classes, GitHub Actions workflow, and ZIP export immediately.
            </p>
          </div>
          <button
            onClick={onDownloadZip}
            disabled={downloading}
            className="h-10 px-4 rounded-lg bg-[#FF0033] hover:bg-[#E0002D] text-white text-sm font-medium inline-flex items-center gap-2 transition-colors whitespace-nowrap shrink-0 disabled:opacity-60"
          >
            <Download className="h-4 w-4" />
            {downloading ? 'Packaging...' : 'Download .zip'}
          </button>
        </div>

        <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-4 pt-1">
          <label className="space-y-1.5 text-xs">
            <span className="font-medium text-neutral-600 dark:text-neutral-300">Package group</span>
            <input
              type="text"
              value={config.patchGroup}
              onChange={(e) => onConfigChange({ ...config, patchGroup: e.target.value })}
              className="w-full h-9 px-3 rounded-lg border border-neutral-200 dark:border-white/10 bg-white dark:bg-[#0F0F0F] font-mono text-xs outline-none focus:border-[#FF0033]"
            />
          </label>
          <label className="space-y-1.5 text-xs">
            <span className="font-medium text-neutral-600 dark:text-neutral-300">GitHub username</span>
            <input
              type="text"
              value={config.repoOwner}
              onChange={(e) => onConfigChange({ ...config, repoOwner: e.target.value })}
              className="w-full h-9 px-3 rounded-lg border border-neutral-200 dark:border-white/10 bg-white dark:bg-[#0F0F0F] font-mono text-xs outline-none focus:border-[#FF0033]"
            />
          </label>
          <label className="space-y-1.5 text-xs">
            <span className="font-medium text-neutral-600 dark:text-neutral-300">Repository name</span>
            <input
              type="text"
              value={config.repoName}
              onChange={(e) => onConfigChange({ ...config, repoName: e.target.value })}
              className="w-full h-9 px-3 rounded-lg border border-neutral-200 dark:border-white/10 bg-white dark:bg-[#0F0F0F] font-mono text-xs outline-none focus:border-[#FF0033]"
            />
          </label>
          <label className="space-y-1.5 text-xs">
            <span className="font-medium text-neutral-600 dark:text-neutral-300">YouTube target version</span>
            <input
              type="text"
              value={config.youtubeTargetVersion}
              onChange={(e) => onConfigChange({ ...config, youtubeTargetVersion: e.target.value })}
              className="w-full h-9 px-3 rounded-lg border border-neutral-200 dark:border-white/10 bg-white dark:bg-[#0F0F0F] font-mono text-xs outline-none focus:border-[#FF0033] tabular-nums"
            />
          </label>
        </div>

        <div className="flex flex-wrap items-center gap-x-6 gap-y-2.5 pt-1 text-xs text-neutral-700 dark:text-neutral-300">
          <label className="inline-flex items-center gap-2 cursor-pointer">
            <input
              type="checkbox"
              checked={config.playerMode === 'native-host-reuse'}
              onChange={(e) =>
                onConfigChange({
                  ...config,
                  playerMode: e.target.checked ? 'native-host-reuse' : 'v1-standalone',
                })
              }
              className="accent-[#FF0033] h-4 w-4"
            />
            <span>Use Android VideoView fallback (no Media3 AARs)</span>
          </label>
          <label className="inline-flex items-center gap-2 cursor-pointer">
            <input
              type="checkbox"
              checked={config.reuseHostOverlay}
              onChange={(e) => onConfigChange({ ...config, reuseHostOverlay: e.target.checked })}
              className="accent-[#FF0033] h-4 w-4"
            />
            <span>Reuse YouTube icon assets where available</span>
          </label>
          <label className="inline-flex items-center gap-2 cursor-pointer">
            <input
              type="checkbox"
              checked={config.useAndroidOrgJson}
              onChange={(e) => onConfigChange({ ...config, useAndroidOrgJson: e.target.checked })}
              className="accent-[#FF0033] h-4 w-4"
            />
            <span>Use built-in org.json (no Gson)</span>
          </label>
          <span className="inline-flex items-center gap-2 text-neutral-500 dark:text-neutral-400">
            SponsorBlock/RYD bypass is not wired into the current patch.
          </span>
          <label className="inline-flex items-center gap-2 cursor-pointer">
            <input
              type="checkbox"
              checked={config.encryptManifestUrls}
              onChange={(e) => onConfigChange({ ...config, encryptManifestUrls: e.target.checked })}
              className="accent-[#FF0033] h-4 w-4"
            />
            <span>Encrypt manifest URLs (Keystore AES-256-GCM)</span>
          </label>
          <span className="inline-flex items-center gap-2 text-neutral-500 dark:text-neutral-400">
            Theme sync is always handled by the Activity lifecycle hook.
          </span>
          <label className="inline-flex items-center gap-2 cursor-pointer">
            <input
              type="checkbox"
              checked={config.allowCleartextHttp}
              onChange={(e) => onConfigChange({ ...config, allowCleartextHttp: e.target.checked })}
              className="accent-[#FF0033] h-4 w-4"
            />
            <span>Allow cleartext HTTP (local/debrid relays)</span>
          </label>
        </div>

        {/* Live Extension Size Footprint Strip */}
        <div className="pt-3 border-t border-neutral-200 dark:border-white/10 space-y-2">
          <div className="flex flex-wrap items-center justify-between gap-2 text-xs">
            <span className="font-semibold text-neutral-800 dark:text-neutral-200">
              Estimated extension footprint inside YouTube:{' '}
              <span className="font-mono text-emerald-600 dark:text-emerald-400 tabular-nums">
                {sizeEstimate.formattedTotal}
              </span>
            </span>
            {Number(sizeEstimate.savedVsHeavyMb) > 0 && (
              <span className="text-[11px] text-neutral-500 dark:text-neutral-400 tabular-nums">
                Saves ~{sizeEstimate.savedVsHeavyMb} MB vs bundling Media3 + Gson + custom icons
              </span>
            )}
          </div>
          <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-5 gap-2 text-[11px]">
            {sizeEstimate.breakdown.map((item) => (
              <div
                key={item.label}
                className="rounded-lg bg-white dark:bg-[#0F0F0F] border border-neutral-200 dark:border-white/10 px-2.5 py-2 space-y-0.5"
              >
                <div className="flex items-center justify-between gap-1 font-medium">
                  <span className="truncate">{item.label}</span>
                  <span className={`font-mono shrink-0 tabular-nums ${item.kb === 0 ? 'text-emerald-600 dark:text-emerald-400' : ''}`}>
                    {item.kb >= 1024 ? `${(item.kb / 1024).toFixed(1)} MB` : `${item.kb} KB`}
                  </span>
                </div>
                <p className="text-[10px] text-neutral-500 dark:text-neutral-400 leading-tight">
                  {item.note}
                </p>
              </div>
            ))}
          </div>
        </div>
      </div>

      {/* File Explorer + Code Viewer */}
      <div className="rounded-xl border border-neutral-200 dark:border-white/10 overflow-hidden grid grid-cols-1 lg:grid-cols-[290px_1fr] bg-white dark:bg-[#141414]">
        {/* Sidebar Tree */}
        <div className="border-b lg:border-b-0 lg:border-r border-neutral-200 dark:border-white/10 bg-neutral-50 dark:bg-[#111111] p-3 space-y-1 max-h-[300px] lg:max-h-[640px] overflow-y-auto thin-scrollbar">
          <div className="px-2 py-1.5 flex items-center gap-2 text-xs font-medium text-neutral-500 dark:text-neutral-400">
            <FolderOpen className="h-3.5 w-3.5" />
            <span className="truncate font-mono">{config.repoName}</span>
          </div>
          {files.map((file) => {
            const active = file.path === activeFile.path;
            const shortName = file.path.split('/').pop() ?? file.path;
            const dirName = file.path.includes('/')
              ? file.path.slice(0, file.path.lastIndexOf('/'))
              : '';
            return (
              <button
                key={file.path}
                onClick={() => setSelectedPath(file.path)}
                className={`w-full px-2.5 py-2 rounded-lg text-left transition-colors flex items-start gap-2 ${
                  active
                    ? 'bg-neutral-200/80 dark:bg-white/10 text-neutral-900 dark:text-white'
                    : 'text-neutral-600 dark:text-neutral-400 hover:bg-neutral-100 dark:hover:bg-white/5'
                }`}
              >
                <FileCode2
                  className={`h-3.5 w-3.5 shrink-0 mt-0.5 ${
                    active ? 'text-[#FF0033]' : 'opacity-60'
                  }`}
                />
                <div className="min-w-0">
                  <p className="text-xs font-mono font-medium truncate">{shortName}</p>
                  {dirName && (
                    <p className="text-[10px] font-mono opacity-60 truncate">{dirName}</p>
                  )}
                </div>
              </button>
            );
          })}
        </div>

        {/* Code Pane */}
        <div className="flex flex-col min-w-0">
          <div className="px-4 py-3 border-b border-neutral-200 dark:border-white/10 flex flex-wrap items-center justify-between gap-3 bg-white dark:bg-[#141414]">
            <div className="min-w-0 space-y-0.5">
              <p className="text-xs font-mono font-semibold truncate">{activeFile.path}</p>
              <p className="text-xs text-neutral-500 dark:text-neutral-400">{activeFile.summary}</p>
            </div>
            <button
              onClick={handleCopy}
              className="h-8 px-3 rounded-lg border border-neutral-200 dark:border-white/10 hover:bg-neutral-100 dark:hover:bg-white/10 text-xs font-medium inline-flex items-center gap-1.5 transition-colors shrink-0"
            >
              {copied ? <Check className="h-3.5 w-3.5 text-emerald-500" /> : <Copy className="h-3.5 w-3.5" />}
              {copied ? 'Copied' : 'Copy file'}
            </button>
          </div>
          <div className="overflow-auto thin-scrollbar max-h-[560px] bg-neutral-950 text-neutral-100 p-4">
            <pre className="text-[12px] leading-relaxed font-mono whitespace-pre">
              <code>{activeFile.content}</code>
            </pre>
          </div>
        </div>
      </div>
    </div>
  );
}
