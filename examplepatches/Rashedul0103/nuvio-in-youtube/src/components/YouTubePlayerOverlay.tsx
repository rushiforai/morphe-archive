import { useEffect, useRef, useState } from 'react';
import {
  AlertTriangle,
  ArrowLeft,
  ArrowLeftRight,
  AudioLines,
  Check,
  ChevronRight,
  Copy,
  ExternalLink,
  ListVideo,
  Lock,
  Pause,
  Play,
  RotateCcw,
  RotateCw,
  Settings,
  Subtitles,
  Sun,
  Unlock,
  Volume2,
  X,
} from 'lucide-react';
import { formatTimeSec } from '../lib/stremioClient';
import type { ResolvedHttpStream, StremioSubtitleTrack } from '../types/stremio';

interface BrowserAudioTrack {
  id?: string;
  label?: string;
  language?: string;
  enabled: boolean;
}

type SubtitleSize = 'small' | 'normal' | 'large' | 'xlarge';
type AspectMode = 'fit' | 'fill' | 'stretch';
type DrawerMenu = 'none' | 'settings' | 'speed' | 'subs' | 'sub-style' | 'audio' | 'sources' | 'episodes' | 'aspect';

interface PreviewEpisodeOption {
  id: string;
  label: string;
  subtitle?: string;
}

interface YouTubePlayerOverlayProps {
  stream: ResolvedHttpStream;
  title: string;
  subtitleLabel?: string;
  videoId: string;
  initialPositionSec: number;
  addonSubtitles: StremioSubtitleTrack[];
  subtitlesLoading: boolean;
  hasNextEpisode: boolean;
  nextEpisodeTitle?: string;
  reuseHostOverlay?: boolean;
  hostPlayerReuse?: boolean;
  doubleTapSeekSec?: 5 | 10 | 15 | 30;
  defaultAspectMode?: AspectMode;
  autoplayNext?: boolean;
  autoExternalOnError?: boolean;
  demoMode?: boolean;
  demoBackdropUrl?: string;
  availableStreams?: ResolvedHttpStream[];
  episodes?: PreviewEpisodeOption[];
  isLandscapeFrame?: boolean;
  onSelectStream?: (stream: ResolvedHttpStream) => void;
  onSelectEpisode?: (episode: PreviewEpisodeOption) => void;
  onAspectModeChange?: (mode: AspectMode) => void;
  onProgress: (positionSec: number, durationSec: number) => void;
  onEnded: () => void;
  onNextEpisode: () => void;
  onClose: () => void;
}

const SPEED_OPTIONS = [0.5, 0.75, 1, 1.25, 1.5, 2];
const ASPECT_LABELS: Record<AspectMode, string> = {
  fit: 'Fit',
  fill: 'Fill',
  stretch: 'Stretch',
};
const SUB_SIZE_PX: Record<SubtitleSize, string> = {
  small: '12px',
  normal: '15px',
  large: '19px',
  xlarge: '23px',
};
const SUB_SIZE_LABELS: Record<SubtitleSize, string> = {
  small: 'Small',
  normal: 'Normal',
  large: 'Large',
  xlarge: 'Extra large',
};

const DEMO_DURATION_SEC = 2740; // 45:40
const DEMO_AUDIO_TRACKS: BrowserAudioTrack[] = [
  { id: 'eng', label: 'English · 5.1 Surround', language: 'eng', enabled: true },
  { id: 'eng-st', label: 'English · Stereo', language: 'eng', enabled: false },
  { id: 'spa', label: 'Spanish · 5.1', language: 'spa', enabled: false },
  { id: 'jpn', label: 'Japanese · Original Stereo', language: 'jpn', enabled: false },
];
const DEMO_SUBTITLES: StremioSubtitleTrack[] = [
  { id: 'demo-en', url: '#demo-en', lang: 'English', addonName: 'OpenSubtitles v3' },
  { id: 'demo-en-hi', url: '#demo-en-hi', lang: 'English (HI)', addonName: 'Embedded' },
  { id: 'demo-es', url: '#demo-es', lang: 'Spanish', addonName: 'OpenSubtitles v3' },
];
const DEMO_CUES = [
  'We intercepted an unscheduled descent signal above the Pacific.',
  'Telemetry is locked to Station Nine — switch to backup relay.',
  'If that beacon is still transmitting, someone left the airlock open.',
  'Hold altitude for thirty seconds. Confirming visual on the horizon.',
];

function formatSpeed(s: number): string {
  return Number.isInteger(s) ? `${s}×` : `${s}×`;
}

export function YouTubePlayerOverlay({
  stream,
  title,
  subtitleLabel,
  videoId,
  initialPositionSec,
  addonSubtitles,
  subtitlesLoading,
  hasNextEpisode,
  nextEpisodeTitle,
  doubleTapSeekSec = 10,
  defaultAspectMode = 'fit',
  autoplayNext = true,
  autoExternalOnError = false,
  demoMode = false,
  demoBackdropUrl = '/src/assets/images/streaming_welcome_backdrop_1797921152982.jpg',
  availableStreams = [],
  episodes = [],
  isLandscapeFrame = false,
  onSelectStream,
  onSelectEpisode,
  onAspectModeChange,
  onProgress,
  onEnded,
  onNextEpisode,
  onClose,
}: YouTubePlayerOverlayProps) {
  const containerRef = useRef<HTMLDivElement>(null);
  const videoRef = useRef<HTMLVideoElement>(null);
  const hideTimerRef = useRef<number | null>(null);
  const gestureTimerRef = useRef<number | null>(null);
  const lastTapRef = useRef<{ time: number; side: 'left' | 'right' } | null>(null);
  const dragStartRef = useRef<{ y: number; side: 'left' | 'right'; startVal: number; moved: boolean } | null>(null);
  const pinchStartRef = useRef<{ dist: number; applied: boolean } | null>(null);
  const isPinchingRef = useRef(false);
  const seekFeedbackTimerRef = useRef<number | null>(null);
  const lastProgressRef = useRef<{ videoId: string; second: number }>({ videoId, second: initialPositionSec });
  const onNextEpisodeRef = useRef(onNextEpisode);
  onNextEpisodeRef.current = onNextEpisode;

  const [isPlaying, setIsPlaying] = useState(demoMode);
  const [currentTime, setCurrentTime] = useState(demoMode ? Math.max(initialPositionSec, 862) : initialPositionSec);
  const [duration, setDuration] = useState(demoMode ? DEMO_DURATION_SEC : 0);
  const [showRemaining, setShowRemaining] = useState(true);
  const [speed, setSpeed] = useState(1);
  const [aspectMode, setAspectMode] = useState<AspectMode>(defaultAspectMode);
  const [controlsVisible, setControlsVisible] = useState(true);
  const [isLocked, setIsLocked] = useState(false);
  const [errorText, setErrorText] = useState<string | null>(null);
  const [activeMenu, setActiveMenu] = useState<DrawerMenu>('none');
  const [seekFeedback, setSeekFeedback] = useState<string | null>(null);
  const [copiedUrl, setCopiedUrl] = useState(false);
  const [isBuffering, setIsBuffering] = useState(false);

  const [brightness, setBrightness] = useState(1);
  const [volume, setVolume] = useState(1);
  const [gestureHud, setGestureHud] = useState<{ kind: 'brightness' | 'volume' | 'info'; label: string } | null>(null);

  const [nextCountdown, setNextCountdown] = useState<number | null>(null);
  const [nextCancelled, setNextCancelled] = useState(false);

  const [selectedSubId, setSelectedSubId] = useState<string>(demoMode ? 'demo-en' : 'off');
  const [subSize, setSubSize] = useState<SubtitleSize>('normal');
  const [subBgBox, setSubBgBox] = useState(true);
  const [activeSubBlobUrl, setActiveSubBlobUrl] = useState<string | null>(null);
  const [subError, setSubError] = useState<string | null>(null);
  const [subLoadingOne, setSubLoadingOne] = useState(false);
  const [audioTracks, setAudioTracks] = useState<BrowserAudioTrack[]>(demoMode ? DEMO_AUDIO_TRACKS : []);
  const [selectedAudioIdx, setSelectedAudioIdx] = useState<number>(0);

  const effectiveSubs = demoMode && addonSubtitles.length === 0 ? DEMO_SUBTITLES : addonSubtitles;
  const effectiveStreams = availableStreams.length > 0 ? availableStreams : [stream];

  const scheduleHide = () => {
    if (hideTimerRef.current) window.clearTimeout(hideTimerRef.current);
    if (demoMode) return; // keep controls easy to inspect in preview mode
    hideTimerRef.current = window.setTimeout(() => {
      if (activeMenu === 'none') setControlsVisible(false);
    }, 3400);
  };

  useEffect(() => {
    setErrorText(null);
    setSubError(null);
    setNextCountdown(null);
    setNextCancelled(false);
    if (demoMode) {
      setDuration(DEMO_DURATION_SEC);
      setIsPlaying(true);
      setAudioTracks(DEMO_AUDIO_TRACKS);
      if (currentTime <= 0) setCurrentTime(862);
    } else {
      setSelectedSubId('off');
      setActiveSubBlobUrl(null);
      setCurrentTime(initialPositionSec);
      lastProgressRef.current = { videoId, second: initialPositionSec };
    }
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [stream.url, videoId, demoMode]);

  // Simulated clock for demo mode so timeline, remaining time, and cues animate live
  useEffect(() => {
    if (!demoMode || !isPlaying || isLocked) return;
    const id = window.setInterval(() => {
      setCurrentTime((t) => {
        const next = t + speed;
        if (next >= DEMO_DURATION_SEC) return 0;
        return next;
      });
    }, 1000);
    return () => window.clearInterval(id);
  }, [demoMode, isPlaying, isLocked, speed]);

  useEffect(() => {
    return () => {
      if (hideTimerRef.current) window.clearTimeout(hideTimerRef.current);
      if (gestureTimerRef.current) window.clearTimeout(gestureTimerRef.current);
      if (seekFeedbackTimerRef.current) window.clearTimeout(seekFeedbackTimerRef.current);
      if (activeSubBlobUrl) URL.revokeObjectURL(activeSubBlobUrl);
    };
  }, [activeSubBlobUrl]);

  useEffect(() => {
    if (nextCountdown === null) return;
    if (nextCountdown <= 0) {
      setNextCountdown(null);
      onNextEpisodeRef.current();
      return;
    }
    const timer = window.setTimeout(() => setNextCountdown((c) => (c === null ? null : c - 1)), 1000);
    return () => window.clearTimeout(timer);
  }, [nextCountdown]);

  const showInfoHud = (label: string) => {
    setGestureHud({ kind: 'info', label });
    if (gestureTimerRef.current) window.clearTimeout(gestureTimerRef.current);
    gestureTimerRef.current = window.setTimeout(() => setGestureHud(null), 950);
  };

  const handleLoadedMetadata = () => {
    const vid = videoRef.current;
    if (!vid) return;
    setDuration(Number.isFinite(vid.duration) ? vid.duration : 0);
    if (initialPositionSec > 5 && initialPositionSec < (vid.duration || Infinity) - 5) {
      vid.currentTime = initialPositionSec;
    }
    vid.playbackRate = speed;
    vid.volume = volume;

    const rawTracks = (vid as unknown as { audioTracks?: ArrayLike<BrowserAudioTrack> }).audioTracks;
    if (rawTracks && rawTracks.length > 0) {
      const list: BrowserAudioTrack[] = [];
      for (let i = 0; i < rawTracks.length; i += 1) {
        list.push(rawTracks[i]);
        if (rawTracks[i].enabled) setSelectedAudioIdx(i);
      }
      setAudioTracks(list);
    } else {
      setAudioTracks([]);
    }

    vid.play().catch(() => {
      setIsPlaying(false);
      setControlsVisible(true);
    });
  };

  const togglePlay = () => {
    if (isLocked) return;
    if (demoMode) {
      setIsPlaying((p) => !p);
      setControlsVisible(true);
      return;
    }
    const vid = videoRef.current;
    if (!vid) return;
    if (vid.ended) {
      vid.currentTime = 0;
      setCurrentTime(0);
      vid.play().catch(() => setErrorText('Browser could not start playback for this stream codec.'));
    } else if (vid.paused) {
      vid.play().catch(() => setErrorText('Browser could not start playback for this stream codec.'));
    } else {
      vid.pause();
    }
    setControlsVisible(true);
    scheduleHide();
  };

  const flashSeekFeedback = (label: string) => {
    setSeekFeedback(label);
    if (seekFeedbackTimerRef.current) window.clearTimeout(seekFeedbackTimerRef.current);
    seekFeedbackTimerRef.current = window.setTimeout(() => setSeekFeedback(null), 650);
  };

  const seekBy = (delta: number) => {
    if (isLocked) return;
    if (demoMode) {
      setCurrentTime((t) => Math.max(0, Math.min(duration, t + delta)));
      flashSeekFeedback(delta > 0 ? `+${delta}s` : `${delta}s`);
      return;
    }
    const vid = videoRef.current;
    if (!vid) return;
    const maxDur = Number.isFinite(vid.duration) && vid.duration > 0 ? vid.duration : duration || 0;
    const next = maxDur > 0 ? Math.max(0, Math.min(maxDur, vid.currentTime + delta)) : Math.max(0, vid.currentTime + delta);
    vid.currentTime = next;
    setCurrentTime(next);
    flashSeekFeedback(delta > 0 ? `+${delta}s` : `${delta}s`);
    scheduleHide();
  };

  const showGestureHud = (kind: 'brightness' | 'volume', value: number) => {
    setGestureHud({ kind, label: `${value}%` });
    if (gestureTimerRef.current) window.clearTimeout(gestureTimerRef.current);
    gestureTimerRef.current = window.setTimeout(() => setGestureHud(null), 900);
  };

  const getTouchDistance = (touches: React.TouchList) => {
    const dx = touches[0].clientX - touches[1].clientX;
    const dy = touches[0].clientY - touches[1].clientY;
    return Math.hypot(dx, dy);
  };

  const handleTouchStart = (e: React.TouchEvent<HTMLDivElement>) => {
    if (isLocked || activeMenu !== 'none') return;
    if (e.touches.length === 2) {
      isPinchingRef.current = true;
      dragStartRef.current = null;
      const dist = getTouchDistance(e.touches);
      pinchStartRef.current = dist > 10 ? { dist, applied: false } : null;
    }
  };

  const handleTouchMove = (e: React.TouchEvent<HTMLDivElement>) => {
    if (!isPinchingRef.current || e.touches.length !== 2 || !pinchStartRef.current || pinchStartRef.current.applied) {
      return;
    }
    const ratio = getTouchDistance(e.touches) / pinchStartRef.current.dist;
    if (ratio > 1.08 && aspectMode !== 'fill') {
      setAspectMode('fill');
      showInfoHud('Zoom · Fill');
      pinchStartRef.current.applied = true;
    } else if (ratio < 0.92 && aspectMode !== 'fit') {
      setAspectMode('fit');
      showInfoHud('Zoom · Fit');
      pinchStartRef.current.applied = true;
    }
  };

  const handleTouchEnd = (e: React.TouchEvent<HTMLDivElement>) => {
    if (e.touches.length < 2) {
      pinchStartRef.current = null;
      if (isPinchingRef.current) {
        window.setTimeout(() => {
          isPinchingRef.current = false;
        }, 120);
      }
    }
  };

  const handleWheel = (e: React.WheelEvent<HTMLDivElement>) => {
    if (isLocked || activeMenu !== 'none') return;
    if (!e.ctrlKey && !e.metaKey) return;
    e.preventDefault();
    if (e.deltaY < 0 && aspectMode !== 'fill') {
      setAspectMode('fill');
      showInfoHud('Zoom · Fill');
    } else if (e.deltaY > 0 && aspectMode !== 'fit') {
      setAspectMode('fit');
      showInfoHud('Zoom · Fit');
    }
  };

  const handlePointerDown = (e: React.PointerEvent<HTMLDivElement>) => {
    if (isLocked || activeMenu !== 'none' || isPinchingRef.current) return;
    const rect = e.currentTarget.getBoundingClientRect();
    const relX = (e.clientX - rect.left) / rect.width;
    const side: 'left' | 'right' = relX < 0.5 ? 'left' : 'right';
    dragStartRef.current = {
      y: e.clientY,
      side,
      startVal: side === 'left' ? brightness : volume,
      moved: false,
    };
  };

  const handlePointerMove = (e: React.PointerEvent<HTMLDivElement>) => {
    const start = dragStartRef.current;
    if (!start || isLocked || isPinchingRef.current) return;
    const dy = start.y - e.clientY;
    if (!start.moved && Math.abs(dy) < 14) return;
    start.moved = true;
    const delta = dy / 220;
    if (start.side === 'left') {
      const next = Math.max(0.25, Math.min(1.35, start.startVal + delta));
      setBrightness(next);
      showGestureHud('brightness', Math.round((next / 1.35) * 100));
    } else {
      const next = Math.max(0, Math.min(1, start.startVal + delta));
      setVolume(next);
      if (videoRef.current) videoRef.current.volume = next;
      showGestureHud('volume', Math.round(next * 100));
    }
  };

  const handlePointerUp = () => {
    if (dragStartRef.current?.moved) {
      window.setTimeout(() => {
        dragStartRef.current = null;
      }, 0);
      return;
    }
    dragStartRef.current = null;
  };

  const handleSurfaceClick = (e: React.MouseEvent<HTMLDivElement>) => {
    if (dragStartRef.current?.moved || isPinchingRef.current) return;
    if (isLocked) {
      setControlsVisible((v) => !v);
      return;
    }
    if (activeMenu !== 'none') {
      setActiveMenu('none');
      return;
    }
    const rect = e.currentTarget.getBoundingClientRect();
    const relX = (e.clientX - rect.left) / rect.width;
    const side: 'left' | 'right' = relX < 0.5 ? 'left' : 'right';
    const now = Date.now();

    if (lastTapRef.current && lastTapRef.current.side === side && now - lastTapRef.current.time < 280) {
      lastTapRef.current = null;
      seekBy(side === 'left' ? -doubleTapSeekSec : doubleTapSeekSec);
      return;
    }
    lastTapRef.current = { time: now, side };
    setControlsVisible((v) => !v);
    if (!controlsVisible) scheduleHide();
  };

  const changeSpeed = (nextSpeed: number) => {
    setSpeed(nextSpeed);
    if (videoRef.current) videoRef.current.playbackRate = nextSpeed;
    showInfoHud(`Speed · ${formatSpeed(nextSpeed)}`);
    setActiveMenu('none');
    scheduleHide();
  };

  const selectSubtitle = async (sub: StremioSubtitleTrack | null) => {
    setSubError(null);
    if (!sub) {
      setSelectedSubId('off');
      setActiveSubBlobUrl((prev) => {
        if (prev) URL.revokeObjectURL(prev);
        return null;
      });
      setActiveMenu('none');
      return;
    }
    if (demoMode || sub.url.startsWith('#demo')) {
      setSelectedSubId(sub.id);
      showInfoHud(`Subtitles · ${sub.lang}`);
      setActiveMenu('none');
      return;
    }
    setSelectedSubId(sub.id);
    setSubLoadingOne(true);
    try {
      const res = await fetch('/api/stremio/subtitle', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ url: sub.url }),
      });
      if (!res.ok) {
        const data = await res.json().catch(() => ({ error: 'Subtitle failed to load.' }));
        throw new Error(data.error || 'Subtitle unavailable.');
      }
      const vttText = await res.text();
      const blob = new Blob([vttText], { type: 'text/vtt' });
      const nextUrl = URL.createObjectURL(blob);
      setActiveSubBlobUrl((prev) => {
        if (prev) URL.revokeObjectURL(prev);
        return nextUrl;
      });
      setActiveMenu('none');
    } catch (err) {
      setSubError(err instanceof Error ? err.message : 'Subtitle track failed to load.');
    } finally {
      setSubLoadingOne(false);
    }
  };

  const selectAudioTrack = (index: number) => {
    if (!demoMode) {
      const vid = videoRef.current;
      const rawTracks = (vid as unknown as { audioTracks?: ArrayLike<BrowserAudioTrack> })?.audioTracks;
      if (rawTracks) {
        for (let i = 0; i < rawTracks.length; i += 1) {
          rawTracks[i].enabled = i === index;
        }
      }
    }
    setSelectedAudioIdx(index);
    const chosen = audioTracks[index];
    if (chosen) showInfoHud(`Audio · ${chosen.label || chosen.language || `Track ${index + 1}`}`);
    setActiveMenu('none');
  };

  const copyStreamUrl = () => {
    navigator.clipboard?.writeText(stream.url).catch(() => {});
    setCopiedUrl(true);
    showInfoHud('HTTP link copied');
    window.setTimeout(() => setCopiedUrl(false), 1800);
  };

  const progressPct = duration > 0 ? Math.min(100, (currentTime / duration) * 100) : 0;
  const bufferedPct = Math.min(100, progressPct + (demoMode ? 14 : 6));
  const objectFitClass =
    aspectMode === 'fill' ? 'object-cover' : aspectMode === 'stretch' ? 'object-fill' : 'object-contain';
  const activeDemoCue =
    demoMode && selectedSubId !== 'off'
      ? DEMO_CUES[Math.floor(currentTime / 7) % DEMO_CUES.length]
      : null;

  const subSizeClass =
    subSize === 'small'
      ? '[&_video::cue]:text-[12px]'
      : subSize === 'large'
      ? '[&_video::cue]:text-[19px]'
      : subSize === 'xlarge'
      ? '[&_video::cue]:text-[23px]'
      : '[&_video::cue]:text-[15px]';

  const drawerHeading =
    activeMenu === 'settings'
      ? 'Settings'
      : activeMenu === 'sources'
      ? 'Sources'
      : activeMenu === 'audio'
      ? 'Audio tracks'
      : activeMenu === 'subs'
      ? 'Subtitles'
      : activeMenu === 'sub-style'
      ? 'Subtitle appearance'
      : activeMenu === 'episodes'
      ? 'Episodes'
      : activeMenu === 'speed'
      ? 'Playback speed'
      : activeMenu === 'aspect'
      ? 'Aspect ratio'
      : '';

  const showDrawerBack = activeMenu === 'speed' || activeMenu === 'aspect' || activeMenu === 'sub-style';
  const handleDrawerBack = () => {
    if (activeMenu === 'sub-style') setActiveMenu('subs');
    else setActiveMenu('settings');
  };

  return (
    <div
      ref={containerRef}
      className={`${
        isLandscapeFrame ? 'relative w-full h-full' : 'absolute inset-0 z-50'
      } flex flex-col bg-black text-white select-none overflow-hidden`}
    >
      {/* Full-bleed Cinema Stage (supports 2-finger pinch & Ctrl/Cmd-wheel zoom) */}
      <div
        onPointerDown={handlePointerDown}
        onPointerMove={handlePointerMove}
        onPointerUp={handlePointerUp}
        onPointerCancel={handlePointerUp}
        onTouchStart={handleTouchStart}
        onTouchMove={handleTouchMove}
        onTouchEnd={handleTouchEnd}
        onTouchCancel={handleTouchEnd}
        onWheel={handleWheel}
        onClick={handleSurfaceClick}
        className={`relative flex-1 bg-black flex items-center justify-center overflow-hidden touch-none ${subSizeClass}`}
      >
        {demoMode ? (
          <img
            src={demoBackdropUrl}
            alt={title}
            referrerPolicy="no-referrer"
            className={`w-full h-full ${objectFitClass} transition-transform duration-1000 ${
              isPlaying ? 'scale-[1.03]' : 'scale-100'
            }`}
            style={{ filter: `brightness(${Math.min(1.15, brightness * 0.88)})` }}
          />
        ) : (
          <video
            ref={videoRef}
            src={stream.url}
            playsInline
            className={`w-full h-full ${objectFitClass} bg-black`}
            style={{ filter: `brightness(${brightness})` }}
            onLoadedMetadata={handleLoadedMetadata}
            onWaiting={() => setIsBuffering(true)}
            onPlaying={() => setIsBuffering(false)}
            onCanPlay={() => setIsBuffering(false)}
            onPlay={() => {
              setIsPlaying(true);
              scheduleHide();
            }}
            onPause={() => {
              setIsPlaying(false);
              if (videoRef.current) {
                onProgress(videoRef.current.currentTime, videoRef.current.duration || duration);
              }
            }}
            onTimeUpdate={() => {
              if (!videoRef.current) return;
              const t = videoRef.current.currentTime;
              const d = videoRef.current.duration || duration;
              setCurrentTime(t);
              const checkpoint = lastProgressRef.current;
              const movedBackwards = checkpoint.videoId !== videoId || t < checkpoint.second - 1;
              if (movedBackwards || t - checkpoint.second >= 5) {
                lastProgressRef.current = { videoId, second: t };
                onProgress(t, d);
              }
              if (
                hasNextEpisode &&
                autoplayNext &&
                !nextCancelled &&
                nextCountdown === null &&
                d > 40 &&
                d - t <= 20
              ) {
                setNextCountdown(8);
              }
            }}
            onEnded={() => {
              onProgress(0, duration);
              onEnded();
              if (hasNextEpisode && autoplayNext && !nextCancelled) {
                setNextCountdown(8);
              }
            }}
            onError={() => {
              setIsPlaying(false);
              setIsBuffering(false);
              setControlsVisible(true);
              setErrorText(
                autoExternalOnError
                  ? 'This stream could not play in the preview. On Android, "Auto-open external player on error" is ON, so Media3 hands this link straight to VLC / MX / mpv.'
                  : 'This stream could not play inside the browser preview (codec, CORS, or broken HTTP link). On Android 12, Media3 ExoPlayer plays MKV/AC3/HLS debrid streams natively.'
              );
            }}
          >
            {activeSubBlobUrl && (
              <track kind="subtitles" src={activeSubBlobUrl} default label={selectedSubId} />
            )}
          </video>
        )}

        {/* Demo Subtitle Cue Overlay (Mirrors Android TextView subtitle layer) */}
        {activeDemoCue && !errorText && (
          <div
            className={`pointer-events-none absolute inset-x-6 flex justify-center transition-[bottom] duration-150 ${
              controlsVisible && !isLocked
                ? isLandscapeFrame
                  ? 'bottom-[104px]'
                  : 'bottom-[116px]'
                : 'bottom-6'
            }`}
          >
            <p
              className={`max-w-[82%] text-center leading-snug text-white ${
                subBgBox ? 'px-3.5 py-1.5 rounded-md bg-black/65' : ''
              }`}
              style={{
                fontSize: SUB_SIZE_PX[subSize],
                textShadow: '0 2px 6px rgba(0,0,0,0.92)',
              }}
            >
              {activeDemoCue}
            </p>
          </div>
        )}

        {/* Buffering Spinner */}
        {isBuffering && !errorText && (
          <div className="pointer-events-none absolute inset-0 flex items-center justify-center">
            <div className="h-11 w-11 rounded-full border-2 border-white/25 border-t-white animate-spin" />
          </div>
        )}

        {/* Double-tap Seek Flash */}
        {seekFeedback && (
          <div className="pointer-events-none absolute inset-0 flex items-center justify-center">
            <div className="px-4 py-2 rounded-2xl bg-[#0E1016]/85 border border-white/15 text-white text-sm font-semibold tabular-nums">
              {seekFeedback}
            </div>
          </div>
        )}

        {/* Brightness / Volume / Info Glass HUD */}
        {gestureHud && (
          <div className="pointer-events-none absolute top-14 inset-x-0 flex justify-center z-30">
            <div className="px-3.5 py-1.5 rounded-xl bg-[#0E1016]/88 border border-white/15 text-white flex items-center gap-2 text-xs font-medium tabular-nums">
              {gestureHud.kind === 'brightness' && <Sun className="h-3.5 w-3.5 text-amber-300" />}
              {gestureHud.kind === 'volume' && <Volume2 className="h-3.5 w-3.5 text-white" />}
              <span>{gestureHud.label}</span>
            </div>
          </div>
        )}

        {/* Locked State Floating Unlock Control */}
        {isLocked && controlsVisible && (
          <button
            onClick={(e) => {
              e.stopPropagation();
              setIsLocked(false);
              setControlsVisible(true);
              scheduleHide();
            }}
            aria-label="Unlock controls"
            className="absolute bottom-7 left-1/2 -translate-x-1/2 px-4 py-2 rounded-full bg-[#101218]/90 border border-white/20 text-white text-xs font-semibold flex items-center gap-2 hover:bg-[#101218] pointer-events-auto"
          >
            <Unlock className="h-3.5 w-3.5" />
            Tap to unlock controls
          </button>
        )}

        {/* Nuvio Next Episode Glass Card */}
        {nextCountdown !== null && !errorText && (
          <div
            onClick={(e) => e.stopPropagation()}
            className="absolute right-4 bottom-[104px] z-20 max-w-[280px] rounded-2xl bg-[#0E1016]/94 border border-white/14 px-4 py-3 flex items-center gap-3 pointer-events-auto"
          >
            <div className="min-w-0 flex-1">
              <p className="text-[11px] font-semibold text-white tabular-nums">
                Next episode in {nextCountdown}s
              </p>
              <p className="text-[11px] text-[#B8BECA] truncate">
                {nextEpisodeTitle || 'Up next'}
              </p>
            </div>
            <button
              onClick={() => {
                setNextCountdown(null);
                setNextCancelled(true);
              }}
              className="text-[11px] font-medium text-[#B8BECA] hover:text-white px-1.5 py-1"
            >
              Dismiss
            </button>
            <button
              onClick={() => {
                setNextCountdown(null);
                onNextEpisode();
              }}
              className="h-8 px-3 rounded-lg bg-white hover:bg-white/90 text-[11px] font-semibold text-[#0B0D12] whitespace-nowrap"
            >
              Play now
            </button>
          </div>
        )}

        {/* Nuvio Controls Overlay (Measured Multi-Stop Scrims, Zero Blur, Borderless Cluster) */}
        {!isLocked && (controlsVisible || errorText) && (
          <div
            onClick={(e) => e.stopPropagation()}
            className="absolute inset-0 flex flex-col justify-between pointer-events-none"
            style={{
              background:
                'linear-gradient(to bottom, rgba(0,0,0,0.84) 0%, rgba(0,0,0,0.42) 22%, rgba(0,0,0,0.08) 46%, rgba(0,0,0,0.16) 62%, rgba(0,0,0,0.68) 82%, rgba(0,0,0,0.92) 100%)',
            }}
          >
            {/* Top Bar */}
            <div className="flex items-center justify-between gap-2 px-3 sm:px-4 pt-3 pb-4 pointer-events-auto">
              <div className="flex items-center gap-2.5 min-w-0">
                <button
                  onClick={() => {
                    if (!demoMode && videoRef.current) {
                      onProgress(videoRef.current.currentTime, videoRef.current.duration || duration);
                    }
                    onClose();
                  }}
                  aria-label="Close player"
                  className="h-9 w-9 rounded-full bg-[#101218]/78 border border-white/14 flex items-center justify-center hover:bg-white/16 transition-[background-color,transform] duration-150 active:scale-95 shrink-0"
                >
                  <ArrowLeft className="h-4.5 w-4.5" />
                </button>
                <div className="min-w-0">
                  <p className="text-[14px] sm:text-[15px] font-bold tracking-[-0.015em] truncate">
                    {title}
                  </p>
                  <p className="text-[11px] text-[#C8CCD6] truncate tabular-nums">
                    {subtitleLabel ? `${subtitleLabel} · ` : ''}
                    {stream.quality} · {stream.addonName}
                  </p>
                </div>
              </div>

              <div className="flex items-center gap-2 shrink-0">
                <button
                  onClick={() => {
                    setActiveMenu('none');
                    setIsLocked(true);
                    setControlsVisible(true);
                  }}
                  aria-label="Lock screen controls"
                  title="Lock screen"
                  className="h-9 w-9 rounded-full bg-[#101218]/78 border border-white/14 flex items-center justify-center hover:bg-white/16 transition-[background-color,transform] duration-150 active:scale-95"
                >
                  <Lock className="h-4 w-4" />
                </button>
                <button
                  onClick={() => setActiveMenu(activeMenu === 'settings' ? 'none' : 'settings')}
                  aria-label="Player settings"
                  title="Player settings"
                  className="h-9 w-9 rounded-full bg-[#101218]/78 border border-white/14 flex items-center justify-center hover:bg-white/16 transition-[background-color,transform] duration-150 active:scale-95"
                >
                  <Settings className="h-4 w-4" />
                </button>
              </div>
            </div>

            {/* Center Transport Cluster — Zero-Blur High-Contrast Controls */}
            {!errorText && (
              <div className="flex items-center justify-center gap-5 sm:gap-7 pointer-events-auto">
                <button
                  onClick={() => seekBy(-doubleTapSeekSec)}
                  aria-label={`Rewind ${doubleTapSeekSec} seconds`}
                  className="h-11 w-11 sm:h-12 sm:w-12 rounded-full bg-[#101218]/78 border border-white/18 flex flex-col items-center justify-center hover:bg-white/18 active:scale-[0.94] transition-[background-color,transform] duration-150"
                >
                  <RotateCcw className="h-4 w-4 sm:h-4.5 sm:w-4.5" />
                  <span className="text-[8px] font-semibold -mt-0.5 tabular-nums">{doubleTapSeekSec}</span>
                </button>

                <button
                  onClick={togglePlay}
                  aria-label={isPlaying ? 'Pause' : 'Play'}
                  className="h-[60px] w-[60px] sm:h-16 sm:w-16 rounded-full bg-white text-[#0B0D12] flex items-center justify-center hover:bg-white/92 active:scale-[0.94] transition-[background-color,transform] duration-150"
                >
                  {isPlaying ? (
                    <Pause className="h-6.5 w-6.5 fill-[#0B0D12]" />
                  ) : (
                    <Play className="h-6.5 w-6.5 fill-[#0B0D12] ml-0.5" />
                  )}
                </button>

                <button
                  onClick={() => seekBy(doubleTapSeekSec)}
                  aria-label={`Forward ${doubleTapSeekSec} seconds`}
                  className="h-11 w-11 sm:h-12 sm:w-12 rounded-full bg-[#101218]/78 border border-white/18 flex flex-col items-center justify-center hover:bg-white/18 active:scale-[0.94] transition-[background-color,transform] duration-150"
                >
                  <RotateCw className="h-4 w-4 sm:h-4.5 sm:w-4.5" />
                  <span className="text-[8px] font-semibold -mt-0.5 tabular-nums">{doubleTapSeekSec}</span>
                </button>
              </div>
            )}

            {/* Bottom Nuvio Cinema Dock */}
            <div className="px-3.5 sm:px-5 pb-2.5 pt-3 pointer-events-auto space-y-1.5">
              {/* Crisp White Seekbar */}
              <div className="group relative h-6 flex items-center">
                <div className="relative w-full h-[3.5px] group-hover:h-[5px] rounded-full bg-white/24 overflow-hidden transition-[height] duration-150">
                  <div
                    className="absolute inset-y-0 left-0 bg-white/38"
                    style={{ width: `${bufferedPct}%` }}
                  />
                  <div
                    className="absolute inset-y-0 left-0 bg-white"
                    style={{ width: `${progressPct}%` }}
                  />
                </div>
                <div
                  className="pointer-events-none absolute top-1/2 -translate-y-1/2 -translate-x-1/2 h-3.5 w-3.5 rounded-full bg-white"
                  style={{ left: `${progressPct}%` }}
                />
                <input
                  type="range"
                  min={0}
                  max={duration || 1}
                  step={0.5}
                  value={Math.min(currentTime, duration || 1)}
                  onChange={(e) => {
                    const val = Number(e.target.value);
                    if (!demoMode && videoRef.current) videoRef.current.currentTime = val;
                    setCurrentTime(val);
                  }}
                  aria-label="Seek timeline"
                  className="absolute inset-0 w-full opacity-0 cursor-pointer"
                />
              </div>

              {/* Elapsed / Remaining Timecodes */}
              <div className="flex items-center justify-between text-[11.5px] font-medium tabular-nums px-0.5">
                <span className="text-white">{formatTimeSec(currentTime)}</span>
                <button
                  onClick={() => setShowRemaining((r) => !r)}
                  className="text-[#C8CCD6] hover:text-white transition-colors duration-150"
                  title="Toggle remaining / total duration"
                >
                  {duration > 0
                    ? showRemaining
                      ? `-${formatTimeSec(Math.max(0, duration - currentTime))}`
                      : formatTimeSec(duration)
                    : '--:--'}
                </button>
              </div>

              {/* Quick Action Dock */}
              <div className="grid grid-flow-col auto-cols-fr gap-1 pt-0.5">
                <button
                  onClick={() => setActiveMenu(activeMenu === 'sources' ? 'none' : 'sources')}
                  className="flex flex-col items-center justify-center gap-0.5 py-1.5 rounded-lg hover:bg-white/10 active:scale-95 transition-[background-color,transform] duration-150 min-h-[44px]"
                >
                  <ArrowLeftRight className="h-4 w-4 text-white" />
                  <span className="text-[10px] text-[#C8CCD6] whitespace-nowrap">Sources</span>
                </button>

                <button
                  onClick={() => setActiveMenu(activeMenu === 'audio' ? 'none' : 'audio')}
                  className="flex flex-col items-center justify-center gap-0.5 py-1.5 rounded-lg hover:bg-white/10 active:scale-95 transition-[background-color,transform] duration-150 min-h-[44px]"
                >
                  <AudioLines className="h-4 w-4 text-white" />
                  <span className="text-[10px] text-[#C8CCD6] whitespace-nowrap">Audio</span>
                </button>

                <button
                  onClick={() => setActiveMenu(activeMenu === 'subs' ? 'none' : 'subs')}
                  className="relative flex flex-col items-center justify-center gap-0.5 py-1.5 rounded-lg hover:bg-white/10 active:scale-95 transition-[background-color,transform] duration-150 min-h-[44px]"
                >
                  <Subtitles className="h-4 w-4 text-white" />
                  <span className="text-[10px] text-[#C8CCD6] whitespace-nowrap">Subtitles</span>
                  <span
                    className={`absolute bottom-1 w-3.5 h-[2px] rounded-full transition-opacity duration-150 ${
                      selectedSubId !== 'off' ? 'bg-white opacity-100' : 'opacity-0'
                    }`}
                  />
                </button>

                {(episodes.length > 0 || demoMode) && (
                  <button
                    onClick={() => setActiveMenu(activeMenu === 'episodes' ? 'none' : 'episodes')}
                    className="flex flex-col items-center justify-center gap-0.5 py-1.5 rounded-lg hover:bg-white/10 active:scale-95 transition-[background-color,transform] duration-150 min-h-[44px]"
                  >
                    <ListVideo className="h-4 w-4 text-white" />
                    <span className="text-[10px] text-[#C8CCD6] whitespace-nowrap">Episodes</span>
                  </button>
                )}
              </div>
            </div>
          </div>
        )}

        {/* Nuvio Dark Error Overlay */}
        {errorText && (
          <div className="absolute inset-0 flex items-center justify-center p-5 bg-black/82 pointer-events-auto">
            <div className="w-full max-w-[360px] rounded-2xl bg-[#12141A] border border-white/15 p-5 space-y-3 text-left shadow-2xl">
              <div className="flex items-start gap-2.5">
                <AlertTriangle className="h-5 w-5 text-white/90 shrink-0 mt-0.5" />
                <div className="space-y-1">
                  <p className="text-[15px] font-semibold">Playback unavailable</p>
                  <p className="text-xs text-[#B8BECA] leading-relaxed">{errorText}</p>
                </div>
              </div>
              <div className="flex items-center justify-end gap-2 pt-2">
                <button
                  onClick={copyStreamUrl}
                  className="h-9 px-3.5 rounded-lg bg-white/10 border border-white/15 hover:bg-white/20 text-xs font-medium flex items-center gap-1.5 transition-colors"
                >
                  {copiedUrl ? <Check className="h-3.5 w-3.5" /> : <Copy className="h-3.5 w-3.5" />}
                  {copiedUrl ? 'Copied' : 'Copy link'}
                </button>
                <button
                  onClick={onClose}
                  className="h-9 px-4 rounded-lg bg-white hover:bg-white/90 text-xs font-semibold text-[#0B0D12] transition-colors"
                >
                  Close
                </button>
              </div>
            </div>
          </div>
        )}

        {/* Nuvio Right-Side Translucent Glass Drawer */}
        {activeMenu !== 'none' && !isLocked && (
          <div
            onClick={(e) => {
              e.stopPropagation();
              setActiveMenu('none');
            }}
            className="absolute inset-0 z-30 bg-black/50 flex justify-end pointer-events-auto"
          >
            <div
              onClick={(e) => e.stopPropagation()}
              className={`h-full ${
                isLandscapeFrame ? 'w-[300px] sm:w-[320px]' : 'w-[82%] max-w-[300px]'
              } bg-[#0D0F14]/97 border-l border-white/12 flex flex-col`}
            >
              {/* Drawer Header */}
              <div className="px-4 py-3.5 border-b border-white/10 flex items-center gap-2">
                {showDrawerBack && (
                  <button
                    onClick={handleDrawerBack}
                    aria-label="Back"
                    className="h-8 w-8 rounded-full flex items-center justify-center hover:bg-white/10"
                  >
                    <ArrowLeft className="h-4 w-4" />
                  </button>
                )}
                <p className="text-[15px] font-semibold flex-1 truncate">{drawerHeading}</p>
                <button
                  onClick={() => setActiveMenu('none')}
                  aria-label="Close panel"
                  className="h-8 w-8 rounded-full bg-white/8 hover:bg-white/16 flex items-center justify-center"
                >
                  <X className="h-4 w-4 text-[#C4C8D4]" />
                </button>
              </div>

              {/* Drawer Scroll Body */}
              <div className="flex-1 overflow-y-auto thin-scrollbar p-2.5 space-y-1">
                {activeMenu === 'settings' && (
                  <>
                    <button
                      onClick={() => setActiveMenu('speed')}
                      className="w-full px-3 py-3 rounded-xl hover:bg-white/8 text-left flex items-center justify-between"
                    >
                      <span className="text-[13px] font-medium">Playback speed</span>
                      <span className="text-[11.5px] text-[#B8BECA] tabular-nums">{formatSpeed(speed)}</span>
                    </button>
                    <button
                      onClick={() => setActiveMenu('aspect')}
                      className="w-full px-3 py-3 rounded-xl hover:bg-white/8 text-left flex items-center justify-between"
                    >
                      <span className="text-[13px] font-medium">Aspect ratio</span>
                      <span className="text-[11.5px] text-[#B8BECA]">{ASPECT_LABELS[aspectMode]}</span>
                    </button>
                    <button
                      onClick={copyStreamUrl}
                      className="w-full px-3 py-3 rounded-xl hover:bg-white/8 text-left flex items-center justify-between"
                    >
                      <div>
                        <p className="text-[13px] font-medium">Open in external player</p>
                        <p className="text-[11px] text-[#B8BECA]">VLC, MX Player, mpv</p>
                      </div>
                      <ExternalLink className="h-4 w-4 text-[#B8BECA]" />
                    </button>
                  </>
                )}

                {activeMenu === 'sources' &&
                  effectiveStreams.map((st, idx) => {
                    const active = st.url === stream.url && st.title === stream.title;
                    return (
                      <button
                        key={`${st.addonId}-${idx}`}
                        onClick={() => {
                          if (onSelectStream) onSelectStream(st);
                          showInfoHud(`Source · ${st.quality}`);
                          setActiveMenu('none');
                        }}
                        className={`w-full px-3 py-3 rounded-xl text-left flex items-center justify-between gap-2 transition-colors ${
                          active ? 'bg-white/12' : 'hover:bg-white/8'
                        }`}
                      >
                        <div className="min-w-0">
                          <p className="text-[13px] font-semibold truncate">
                            {st.quality} · {st.addonName}
                            {st.sizeLabel ? ` · ${st.sizeLabel}` : ''}
                          </p>
                          <p className="text-[11px] text-[#B8BECA] line-clamp-2 mt-0.5">{st.title}</p>
                        </div>
                        {active && <Check className="h-4 w-4 text-white shrink-0" />}
                      </button>
                    );
                  })}

                {activeMenu === 'audio' &&
                  (audioTracks.length === 0 ? (
                    <p className="text-xs text-[#B8BECA] px-3 py-3 leading-relaxed">
                      Default track active. On Android 12, Media3 ExoPlayer detects and switches all embedded multi-language tracks (AAC, EAC3, AC3, Opus).
                    </p>
                  ) : (
                    audioTracks.map((track, idx) => {
                      const active = selectedAudioIdx === idx;
                      return (
                        <button
                          key={track.id || idx}
                          onClick={() => selectAudioTrack(idx)}
                          className={`w-full px-3 py-3 rounded-xl text-left flex items-center justify-between ${
                            active ? 'bg-white/12 font-semibold' : 'hover:bg-white/8'
                          }`}
                        >
                          <span className="text-[13px]">{track.label || track.language || `Track ${idx + 1}`}</span>
                          {active && <Check className="h-4 w-4 text-white" />}
                        </button>
                      );
                    })
                  ))}

                {activeMenu === 'subs' && (
                  <>
                    <button
                      onClick={() => setActiveMenu('sub-style')}
                      className="w-full px-3 py-3 rounded-xl hover:bg-white/8 text-left flex items-center justify-between"
                    >
                      <div>
                        <p className="text-[13px] font-medium">Appearance</p>
                        <p className="text-[11px] text-[#B8BECA]">
                          {SUB_SIZE_LABELS[subSize]} · {subBgBox ? 'Box on' : 'Shadow only'}
                        </p>
                      </div>
                      <ChevronRight className="h-4 w-4 text-[#B8BECA]" />
                    </button>
                    {(subtitlesLoading || subLoadingOne) && (
                      <p className="text-[11px] text-[#B8BECA] px-3 py-1">Loading subtitles…</p>
                    )}
                    {subError && <p className="text-[11px] text-rose-400 px-3 py-1">{subError}</p>}
                    <button
                      onClick={() => selectSubtitle(null)}
                      className={`w-full px-3 py-3 rounded-xl text-left flex items-center justify-between ${
                        selectedSubId === 'off' ? 'bg-white/12 font-semibold' : 'hover:bg-white/8'
                      }`}
                    >
                      <span className="text-[13px]">Off</span>
                      {selectedSubId === 'off' && <Check className="h-4 w-4 text-white" />}
                    </button>
                    {effectiveSubs.slice(0, 20).map((sub) => {
                      const active = selectedSubId === sub.id;
                      return (
                        <button
                          key={sub.id}
                          onClick={() => selectSubtitle(sub)}
                          className={`w-full px-3 py-3 rounded-xl text-left flex items-center justify-between ${
                            active ? 'bg-white/12 font-semibold' : 'hover:bg-white/8'
                          }`}
                        >
                          <div>
                            <p className="text-[13px]">{sub.lang}</p>
                            <p className="text-[11px] text-[#B8BECA]">{sub.addonName}</p>
                          </div>
                          {active && <Check className="h-4 w-4 text-white" />}
                        </button>
                      );
                    })}
                  </>
                )}

                {activeMenu === 'sub-style' && (
                  <>
                    {(['small', 'normal', 'large', 'xlarge'] as const).map((sz) => {
                      const active = subSize === sz;
                      return (
                        <button
                          key={sz}
                          onClick={() => setSubSize(sz)}
                          className={`w-full px-3 py-3 rounded-xl text-left flex items-center justify-between ${
                            active ? 'bg-white/12 font-semibold' : 'hover:bg-white/8'
                          }`}
                        >
                          <span className="text-[13px]">Size: {SUB_SIZE_LABELS[sz]}</span>
                          {active && <Check className="h-4 w-4 text-white" />}
                        </button>
                      );
                    })}
                    <button
                      onClick={() => setSubBgBox((b) => !b)}
                      className={`w-full px-3 py-3 rounded-xl text-left flex items-center justify-between ${
                        subBgBox ? 'bg-white/12' : 'hover:bg-white/8'
                      }`}
                    >
                      <div>
                        <p className="text-[13px] font-medium">Background box</p>
                        <p className="text-[11px] text-[#B8BECA]">
                          {subBgBox ? 'Visible behind captions' : 'Off (drop shadow only)'}
                        </p>
                      </div>
                      <span className="text-[11.5px] text-[#B8BECA]">{subBgBox ? 'On' : 'Off'}</span>
                    </button>
                  </>
                )}

                {activeMenu === 'episodes' &&
                  episodes.map((ep) => {
                    const active = ep.id === videoId;
                    return (
                      <button
                        key={ep.id}
                        onClick={() => {
                          if (!active && onSelectEpisode) onSelectEpisode(ep);
                          setActiveMenu('none');
                        }}
                        className={`w-full px-3 py-3 rounded-xl text-left flex items-center justify-between ${
                          active ? 'bg-white/12' : 'hover:bg-white/8'
                        }`}
                      >
                        <div className="min-w-0">
                          <p className={`text-[13px] truncate ${active ? 'font-semibold' : ''}`}>{ep.label}</p>
                          <p className="text-[11px] text-[#B8BECA] truncate">
                            {active ? 'Now playing' : ep.subtitle || 'Tap to switch episode'}
                          </p>
                        </div>
                        {active && <Check className="h-4 w-4 text-white shrink-0" />}
                      </button>
                    );
                  })}

                {activeMenu === 'speed' &&
                  SPEED_OPTIONS.map((opt) => {
                    const active = speed === opt;
                    return (
                      <button
                        key={opt}
                        onClick={() => changeSpeed(opt)}
                        className={`w-full px-3 py-3 rounded-xl text-left flex items-center justify-between tabular-nums ${
                          active ? 'bg-white/12 font-semibold' : 'hover:bg-white/8'
                        }`}
                      >
                        <span className="text-[13px]">{opt === 1 ? 'Normal (1×)' : formatSpeed(opt)}</span>
                        {active && <Check className="h-4 w-4 text-white" />}
                      </button>
                    );
                  })}

                {activeMenu === 'aspect' &&
                  (['fit', 'fill', 'stretch'] as const).map((mode) => {
                    const active = aspectMode === mode;
                    return (
                      <button
                        key={mode}
                        onClick={() => {
                          setAspectMode(mode);
                          onAspectModeChange?.(mode);
                          showInfoHud(`Aspect · ${ASPECT_LABELS[mode]}`);
                          setActiveMenu('none');
                        }}
                        className={`w-full px-3 py-3 rounded-xl text-left flex items-center justify-between ${
                          active ? 'bg-white/12 font-semibold' : 'hover:bg-white/8'
                        }`}
                      >
                        <span className="text-[13px]">{ASPECT_LABELS[mode]}</span>
                        {active && <Check className="h-4 w-4 text-white" />}
                      </button>
                    );
                  })}
              </div>
            </div>
          </div>
        )}
      </div>
    </div>
  );
}
