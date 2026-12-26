import { CheckCircle2, Info, ShieldCheck, AlertTriangle } from 'lucide-react';
import type { PatchConfig, TabPlacementStrategy } from '../types/stremio';

interface CompatibilityViewProps {
  config: PatchConfig;
  onSelectPlacement: (placement: TabPlacementStrategy) => void;
}

const MATRIX_ROWS = [
  {
    officialPatch: 'Navigation bar (hide/reorder tabs, floating glass)',
    logoSlot: { level: 'safe', note: 'Untouched — reuses existing top-left logo slot with zero visual change.' },
    topBar: { level: 'caution', note: 'Unavailable: no verified top-menu host fingerprint is included.' },
    youMenu: { level: 'caution', note: 'Unavailable: the current hook does not insert a You-menu row.' },
  },
  {
    officialPatch: 'Custom branding (YouTube / Premium / custom logo)',
    logoSlot: { level: 'safe', note: 'Brand-agnostic — keeps whichever logo Morphe displays and attaches click handler.' },
    topBar: { level: 'caution', note: 'Not implemented in the verified patch.' },
    youMenu: { level: 'caution', note: 'Not implemented in the verified patch.' },
  },
  {
    officialPatch: 'Hide Shorts / Hide Create button',
    logoSlot: { level: 'safe', note: 'Zero overlap.' },
    topBar: { level: 'caution', note: 'Not implemented in the verified patch.' },
    youMenu: { level: 'caution', note: 'Not implemented in the verified patch.' },
  },
  {
    officialPatch: 'SponsorBlock & Return YouTube Dislike',
    logoSlot: { level: 'caution', note: 'No dedicated SponsorBlock/Return YouTube Dislike bypass hook is generated; test these integrations before relying on compatibility.' },
    topBar: { level: 'caution', note: 'No top-menu hook is generated.' },
    youMenu: { level: 'caution', note: 'No You-menu row hook is generated.' },
  },
  {
    officialPatch: 'Theme / Dark AMOLED / Custom colors',
    logoSlot: { level: 'safe', note: 'Reads yt_black1 / yt_white1 / yt_red_brand directly.' },
    topBar: { level: 'caution', note: 'Not available in the current integration.' },
    youMenu: { level: 'caution', note: 'Not available in the current integration.' },
  },
  {
    officialPatch: 'GmsCore / MicroG support (non-rooted Vivo)',
    logoSlot: { level: 'safe', note: 'Zero GMS deps; runs cleanly on MicroG/GmsCore builds.' },
    topBar: { level: 'caution', note: 'No top-menu entry is generated.' },
    youMenu: { level: 'caution', note: 'No You-menu row is generated.' },
  },
];

function StatusText({ level, note }: { level: string; note: string }) {
  return (
    <div className="space-y-0.5">
      <div className="flex items-center gap-1.5 text-xs font-medium">
        {level === 'safe' ? (
          <>
            <CheckCircle2 className="h-3.5 w-3.5 text-emerald-600 dark:text-emerald-400 shrink-0" />
            <span className="text-emerald-700 dark:text-emerald-400">Compatible</span>
          </>
        ) : (
          <>
            <AlertTriangle className="h-3.5 w-3.5 text-amber-600 dark:text-amber-400 shrink-0" />
            <span className="text-amber-700 dark:text-amber-400">Caution</span>
          </>
        )}
      </div>
      <p className="text-[11px] text-neutral-500 dark:text-neutral-400 leading-snug">{note}</p>
    </div>
  );
}

export function CompatibilityView({ config, onSelectPlacement }: CompatibilityViewProps) {
  return (
    <div className="space-y-8">
      {/* Placement Selector & Conflict Matrix */}
      <section className="space-y-4">
        <div className="space-y-1">
          <h2 className="font-display text-xl font-semibold tracking-tight">
            Placement & official Morphe patch compatibility
          </h2>
          <p className="text-sm text-neutral-600 dark:text-neutral-400 max-w-2xl">
            Official Morphe patches modify YouTube’s bottom navigation bar heavily across releases. Using the existing top-left logo slot keeps your YouTube, Premium, or custom logo completely unchanged while giving one-tap access with zero bar conflicts.
          </p>
        </div>

        <div className="grid grid-cols-1 max-w-2xl gap-4">
          {(
            [
              {
                id: 'logo-slot' as const,
                title: 'Top-left logo slot',
                verdict: 'Recommended default',
                desc: 'Zero visual change — keeps your YouTube, Premium, or custom Morphe logo untouched and turns tapping it into the TubeStream launcher via ID, description, leftmost-child geometry, and hierarchy listeners.',
              },
            ]
          ).map((opt) => {
            const active = config.placement === opt.id;
            return (
              <button
                key={opt.id}
                onClick={() => onSelectPlacement(opt.id)}
                className={`p-5 rounded-xl border text-left space-y-2 transition-colors ${
                  active
                    ? 'border-[#FF0033] bg-[#FF0033]/[0.04]'
                    : 'border-neutral-200 dark:border-white/10 hover:bg-neutral-50 dark:hover:bg-white/[0.03]'
                }`}
              >
                <div className="flex items-center justify-between gap-2">
                  <span className="font-display text-sm font-semibold">{opt.title}</span>
                  <span className={`text-[11px] font-medium ${active ? 'text-[#FF0033]' : 'text-neutral-500 dark:text-neutral-400'}`}>
                    {active ? 'Selected' : 'Choose'}
                  </span>
                </div>
                <p className="text-xs text-neutral-500 dark:text-neutral-400">{opt.verdict}</p>
                <p className="text-xs text-neutral-600 dark:text-neutral-300 leading-relaxed pt-1">
                  {opt.desc}
                </p>
              </button>
            );
          })}
        </div>

        <div className="rounded-xl border border-neutral-200 dark:border-white/10 overflow-x-auto">
          <table className="w-full text-left border-collapse min-w-[700px]">
            <thead>
              <tr className="border-b border-neutral-200 dark:border-white/10 bg-neutral-50 dark:bg-[#161616] text-xs font-semibold text-neutral-700 dark:text-neutral-200">
                <th className="py-3 px-4 w-[28%]">Official Morphe Patch</th>
                <th className="py-3 px-4 w-[24%]">Top-left logo slot</th>
                <th className="py-3 px-4 w-[24%]">Top bar icon (unavailable)</th>
                <th className="py-3 px-4 w-[24%]">You menu (unavailable)</th>
              </tr>
            </thead>
            <tbody className="divide-y divide-neutral-200 dark:divide-white/10 bg-white dark:bg-[#121212]">
              {MATRIX_ROWS.map((row) => (
                <tr key={row.officialPatch}>
                  <td className="py-3.5 px-4 text-xs font-medium text-neutral-900 dark:text-neutral-100 align-top">
                    {row.officialPatch}
                  </td>
                  <td className="py-3.5 px-4 align-top">
                    <StatusText level={row.logoSlot.level} note={row.logoSlot.note} />
                  </td>
                  <td className="py-3.5 px-4 align-top">
                    <StatusText level={row.topBar.level} note={row.topBar.note} />
                  </td>
                  <td className="py-3.5 px-4 align-top">
                    <StatusText level={row.youMenu.level} note={row.youMenu.note} />
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      </section>

      {/* Lightweight Host Reuse Breakdown */}
      <section className="space-y-3">
        <h3 className="font-display text-lg font-semibold tracking-tight">
          YouTube & Android components reused (0 KB bundled)
        </h3>
        <div className="rounded-xl border border-neutral-200 dark:border-white/10 overflow-x-auto">
          <table className="w-full text-left border-collapse min-w-[640px]">
            <thead>
              <tr className="border-b border-neutral-200 dark:border-white/10 bg-neutral-50 dark:bg-[#161616] text-xs font-semibold text-neutral-700 dark:text-neutral-200">
                <th className="py-2.5 px-4">Feature</th>
                <th className="py-2.5 px-4">Reused host component</th>
                <th className="py-2.5 px-4 text-right">Saved</th>
              </tr>
            </thead>
            <tbody className="divide-y divide-neutral-200 dark:divide-white/10 bg-white dark:bg-[#121212] text-xs">
              <tr>
                <td className="py-2.5 px-4 font-medium">Video playback</td>
                <td className="py-2.5 px-4 text-neutral-600 dark:text-neutral-400">YouTube player hook (+ Android <span className="font-mono">VideoView</span> fallback)</td>
                <td className="py-2.5 px-4 text-right font-mono text-emerald-600 dark:text-emerald-400">~4.9 MB</td>
              </tr>
              <tr>
                <td className="py-2.5 px-4 font-medium">Subtitles button</td>
                <td className="py-2.5 px-4 text-neutral-600 dark:text-neutral-400">YouTube’s native <strong>CC</strong> overlay button & red underline</td>
                <td className="py-2.5 px-4 text-right font-mono text-emerald-600 dark:text-emerald-400">0 KB</td>
              </tr>
              <tr>
                <td className="py-2.5 px-4 font-medium">Audio & speed menu</td>
                <td className="py-2.5 px-4 text-neutral-600 dark:text-neutral-400">YouTube’s native <strong>Settings Gear</strong> overlay button</td>
                <td className="py-2.5 px-4 text-right font-mono text-emerald-600 dark:text-emerald-400">0 KB</td>
              </tr>
              <tr>
                <td className="py-2.5 px-4 font-medium">Icons, ripples & theme</td>
                <td className="py-2.5 px-4 text-neutral-600 dark:text-neutral-400"><span className="font-mono">HostUiBridge</span> resolves <span className="font-mono">yt_*</span> drawables & color tokens at runtime</td>
                <td className="py-2.5 px-4 text-right font-mono text-emerald-600 dark:text-emerald-400">~18 KB</td>
              </tr>
              <tr>
                <td className="py-2.5 px-4 font-medium">JSON parsing</td>
                <td className="py-2.5 px-4 text-neutral-600 dark:text-neutral-400">Android built-in <span className="font-mono">org.json</span> instead of Gson</td>
                <td className="py-2.5 px-4 text-right font-mono text-emerald-600 dark:text-emerald-400">~285 KB</td>
              </tr>
              <tr>
                <td className="py-2.5 px-4 font-medium">Poster thumbnails</td>
                <td className="py-2.5 px-4 text-neutral-600 dark:text-neutral-400">Android SDK <span className="font-mono">LruCache</span> + <span className="font-mono">HttpURLConnection</span> (no Glide/Coil)</td>
                <td className="py-2.5 px-4 text-right font-mono text-emerald-600 dark:text-emerald-400">~500 KB</td>
              </tr>
            </tbody>
          </table>
        </div>
      </section>

      {/* Player Architecture & Privacy Split */}
      <div className="grid grid-cols-1 lg:grid-cols-2 gap-6 items-stretch">
        <section className="rounded-xl border border-neutral-200 dark:border-white/10 p-5 space-y-3 bg-white dark:bg-[#141414]">
          <div className="flex items-center gap-2">
            <Info className="h-4.5 w-4.5 text-[#FF0033]" />
            <h3 className="font-display text-base font-semibold">Player strategy: Host-reuse first</h3>
          </div>
          <p className="text-sm text-neutral-600 dark:text-neutral-400 leading-relaxed">
            By default, <span className="font-mono text-xs">YouTubeStyledPlayerActivity</span> acts as a tiny (~36 KB) bridge that hands HTTP streams into YouTube’s own player and intercepts YouTube’s native <strong>CC</strong> and <strong>Settings Gear</strong> buttons via <span className="font-mono text-xs">HostUiBridge</span>.
          </p>
          <p className="text-xs text-neutral-500 dark:text-neutral-400 leading-relaxed">
            If a future YouTube update breaks the player hook, it falls back cleanly to Android’s built-in <span className="font-mono">VideoView</span> skinned with YouTube’s icons — or you can flip the toggle in Patch Code to ship the standalone Media3 ExoPlayer fallback.
          </p>
        </section>

        <section className="rounded-xl border border-neutral-200 dark:border-white/10 p-5 space-y-3 bg-white dark:bg-[#141414]">
          <div className="flex items-center gap-2">
            <ShieldCheck className="h-4.5 w-4.5 text-emerald-600 dark:text-emerald-400" />
            <h3 className="font-display text-base font-semibold">Private addon key protection</h3>
          </div>
          <ul className="space-y-2 text-sm text-neutral-600 dark:text-neutral-400 leading-relaxed">
            <li>• On Android, manifest URLs are encrypted via the hardware-backed Android Keystore (AES-256-GCM) inside <span className="font-mono text-xs">MODE_PRIVATE</span> storage.</li>
            <li>• URLs containing debrid or API keys are masked in the UI and never written to Logcat or crash traces.</li>
            <li>• In this web preview, addon calls travel in POST bodies through the local proxy so secret tokens never show up in URL query logs.</li>
            <li>• All torrent / <span className="font-mono text-xs">infoHash</span> streams are strictly filtered out — HTTP and HTTPS direct links only.</li>
          </ul>
        </section>
      </div>
    </div>
  );
}
