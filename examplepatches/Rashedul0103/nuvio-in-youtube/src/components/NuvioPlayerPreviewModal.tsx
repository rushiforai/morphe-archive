import { useEffect, useState } from 'react';
import { X } from 'lucide-react';
import type { ResolvedHttpStream } from '../types/stremio';
import { YouTubePlayerOverlay } from './YouTubePlayerOverlay';

const DEMO_STREAMS: ResolvedHttpStream[] = [
  {
    addonId: 'demo-debrid',
    addonName: 'Real-Debrid',
    url: '#demo-4k',
    title: 'Meridian.Nine.S01E04.2160p.DV.HDR10.EAC3.5.1.mkv',
    quality: '4K',
    sizeLabel: '14.2 GB',
    sourceLabel: 'Direct HTTPS',
    raw: { url: '#demo-4k' },
    tags: ['4K', 'HDR'],
  },
  {
    addonId: 'demo-debrid',
    addonName: 'Real-Debrid',
    url: '#demo-1080p',
    title: 'Meridian.Nine.S01E04.1080p.WEB-DL.DDP5.1.H264.mkv',
    quality: '1080p',
    sizeLabel: '4.8 GB',
    sourceLabel: 'Direct HTTPS',
    raw: { url: '#demo-1080p' },
    tags: ['1080p'],
  },
  {
    addonId: 'demo-http',
    addonName: 'Backup HTTP',
    url: '#demo-720p',
    title: 'Meridian.Nine.S01E04.720p.WEB-DL.AAC.mp4',
    quality: '720p',
    sizeLabel: '1.6 GB',
    sourceLabel: 'Direct HTTPS',
    raw: { url: '#demo-720p' },
    tags: ['720p'],
  },
];

const DEMO_EPISODES = [
  { id: 'demo-ep-1', label: 'S1E1 · First Signal', subtitle: '48 min' },
  { id: 'demo-ep-2', label: 'S1E2 · Quiet Orbit', subtitle: '44 min' },
  { id: 'demo-ep-3', label: 'S1E3 · Station Drift', subtitle: '51 min' },
  { id: 'demo-ep-4', label: 'S1E4 · Descent Window', subtitle: '45 min' },
  { id: 'demo-ep-5', label: 'S1E5 · Backup Relay', subtitle: '49 min' },
];

interface NuvioPlayerPreviewModalProps {
  open: boolean;
  onClose: () => void;
  doubleTapSeekSec?: 5 | 10 | 15 | 30;
}

export function NuvioPlayerPreviewModal({
  open,
  onClose,
  doubleTapSeekSec = 10,
}: NuvioPlayerPreviewModalProps) {
  const [selectedStream, setSelectedStream] = useState<ResolvedHttpStream>(DEMO_STREAMS[0]);
  const [selectedEp, setSelectedEp] = useState(DEMO_EPISODES[3]);

  useEffect(() => {
    if (!open) return;
    const onKeyDown = (e: KeyboardEvent) => {
      if (e.key === 'Escape') onClose();
    };
    document.addEventListener('keydown', onKeyDown);
    return () => document.removeEventListener('keydown', onKeyDown);
  }, [open, onClose]);

  if (!open) return null;

  return (
    <div
      onClick={onClose}
      className="fixed inset-0 z-50 bg-black/80 backdrop-blur-sm flex items-center justify-center p-4 sm:p-6"
      role="dialog"
      aria-modal="true"
      aria-label="TubeStream ExoPlayer landscape preview"
    >
      <div
        onClick={(e) => e.stopPropagation()}
        className="w-full max-w-[940px] space-y-3"
      >
        <div className="flex items-center justify-between gap-3 px-1">
          <div className="min-w-0">
            <h2 className="font-display text-sm sm:text-base font-semibold text-white truncate">
              TubeStream ExoPlayer Preview · Landscape
            </h2>
            <p className="text-[11px] sm:text-xs text-neutral-400 truncate">
              Interactive preview of the Android Media3 player — tap Sources, Audio, Subtitles, Episodes, or Settings (Speed, Aspect, External).
            </p>
          </div>
          <button
            onClick={onClose}
            aria-label="Close player preview"
            className="h-9 w-9 rounded-full bg-white/10 hover:bg-white/20 text-white flex items-center justify-center shrink-0 transition-colors"
          >
            <X className="h-4 w-4" />
          </button>
        </div>

        {/* Simulated Vivo Android 12 Landscape Device Frame */}
        <div className="rounded-[24px] border-[8px] border-[#1E2028] bg-black shadow-[0_30px_80px_rgba(0,0,0,0.75)] overflow-hidden aspect-[16/9] w-full">
          <YouTubePlayerOverlay
            stream={selectedStream}
            title="Meridian Nine"
            subtitleLabel={selectedEp.label}
            videoId={selectedEp.id}
            initialPositionSec={862}
            addonSubtitles={[]}
            subtitlesLoading={false}
            hasNextEpisode={selectedEp.id !== DEMO_EPISODES[DEMO_EPISODES.length - 1].id}
            nextEpisodeTitle="S1E5 · Backup Relay"
            doubleTapSeekSec={doubleTapSeekSec}
            demoMode
            isLandscapeFrame
            availableStreams={DEMO_STREAMS}
            episodes={DEMO_EPISODES}
            onSelectStream={setSelectedStream}
            onSelectEpisode={(ep) => {
              const found = DEMO_EPISODES.find((d) => d.id === ep.id);
              if (found) setSelectedEp(found);
            }}
            onProgress={() => {}}
            onEnded={() => {}}
            onNextEpisode={() => {
              const idx = DEMO_EPISODES.findIndex((e) => e.id === selectedEp.id);
              if (idx >= 0 && idx < DEMO_EPISODES.length - 1) setSelectedEp(DEMO_EPISODES[idx + 1]);
            }}
            onClose={onClose}
          />
        </div>
      </div>
    </div>
  );
}
