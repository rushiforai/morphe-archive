import type { PatchConfig } from '../types/stremio';
import { ANDROID_SOURCES_SNAPSHOT } from './androidSourcesSnapshot';
import { buildHostReusePlayerSource } from './androidExtensionFallback';

export interface ExtensionSourceFile {
  relativePath: string;
  language: string;
  summary: string;
  content: string;
}

function applyPackage(source: string, pkg: string): string {
  return source.replace(
    /^package app\.tubestream\.extension\.stremio;/,
    `package ${pkg}.extension.stremio;`
  );
}

/**
 * Builds the Android extension Java source bundle directly from the canonical
 * morphe-patch/extensions/stremio/src/main/java/app/tubestream/extension/stremio/*.java
 * snapshot (auto-synced by scripts/sync-android-sources.mjs).
 */
export function buildAndroidExtensionSources(
  pkg: string,
  pkgPath: string,
  config: PatchConfig,
  timeoutMs: number
): ExtensionSourceFile[] {
  const encryptFlag = config.encryptManifestUrls ? 'true' : 'false';
  const reuseHostPlayer = config.playerMode === 'native-host-reuse';
  const useOrgJson = config.useAndroidOrgJson;
  const cacheMb = reuseHostPlayer ? 12 : 24;

  const hostUiBridgeSource = applyPackage(ANDROID_SOURCES_SNAPSHOT['HostUiBridge.java'], pkg);
  const stremioExtensionSource = applyPackage(ANDROID_SOURCES_SNAPSHOT['StremioExtension.java'], pkg);

  const addonStoreSource = applyPackage(ANDROID_SOURCES_SNAPSHOT['AddonStore.java'], pkg).replace(
    /private static final boolean ENCRYPT_ENABLED = (?:true|false);/,
    `private static final boolean ENCRYPT_ENABLED = ${encryptFlag};`
  );

  const libraryStoreSource = applyPackage(ANDROID_SOURCES_SNAPSHOT['LibraryStore.java'], pkg);

  const posterLoaderSource = applyPackage(ANDROID_SOURCES_SNAPSHOT['PosterLoader.java'], pkg).replace(
    /private static final int CACHE_KB = \d+ \* 1024;/,
    `private static final int CACHE_KB = ${cacheMb} * 1024;`
  );

  const stremioClientSource = applyPackage(ANDROID_SOURCES_SNAPSHOT['StremioClient.java'], pkg)
    .replace(
      /private static final int CONNECT_TIMEOUT_MS = \d+;/,
      `private static final int CONNECT_TIMEOUT_MS = Math.min(5000, ${timeoutMs});`
    )
    .replace(
      /private static final int READ_TIMEOUT_MS = \d+;/,
      `private static final int READ_TIMEOUT_MS = Math.min(9000, ${timeoutMs});`
    );

  const stremioActivitySource = applyPackage(ANDROID_SOURCES_SNAPSHOT['StremioActivity.java'], pkg);
  const standaloneMedia3PlayerSource = applyPackage(
    ANDROID_SOURCES_SNAPSHOT['YouTubeStyledPlayerActivity.java'],
    pkg
  );

  return [
    {
      relativePath: `extensions/stremio/src/main/java/${pkgPath}/extension/stremio/HostUiBridge.java`,
      language: 'java',
      summary: 'Zero-dependency runtime bridge reusing YouTube’s existing drawables (CC, gear, play/pause, back, fullscreen), theme colors, ripples, and player session hooks.',
      content: hostUiBridgeSource,
    },
    {
      relativePath: `extensions/stremio/src/main/java/${pkgPath}/extension/stremio/StremioExtension.java`,
      language: 'java',
      summary: 'Update-safe host bridge wiring YouTube’s top-left logo launcher, CC button, Settings gear, and SponsorBlock/RYD skip guard with Throwable safety.',
      content: stremioExtensionSource,
    },
    {
      relativePath: `extensions/stremio/src/main/java/${pkgPath}/extension/stremio/AddonStore.java`,
      language: 'java',
      summary: useOrgJson
        ? 'Hardware-backed Keystore AES-256-GCM addon URL store with first-launch Cinemeta seeding (removable) using built-in Android org.json.'
        : 'Hardware-backed Keystore AES-256-GCM addon URL store with first-launch Cinemeta seeding (removable).',
      content: addonStoreSource,
    },
    {
      relativePath: `extensions/stremio/src/main/java/${pkgPath}/extension/stremio/LibraryStore.java`,
      language: 'java',
      summary: 'On-device library, collections, Continue Watching, Downloads tracker, Wi-Fi only safeguard, layout/playback settings, and JSON backup import/export.',
      content: libraryStoreSource,
    },
    {
      relativePath: `extensions/stremio/src/main/java/${pkgPath}/extension/stremio/PosterLoader.java`,
      language: 'java',
      summary: `Zero-dependency ${cacheMb} MB memory LruCache + 30 MB SHA-256 disk poster cache (7-day TTL, auto-trim, no Glide/Coil).`,
      content: posterLoaderSource,
    },
    {
      relativePath: `extensions/stremio/src/main/java/${pkgPath}/extension/stremio/StremioClient.java`,
      language: 'java',
      summary: 'Stremio addon protocol client with disk TTL JSON cache, proxyHeaders extraction, and separate P2P vs external non-HTTP stream counts.',
      content: stremioClientSource,
    },
    {
      relativePath: `extensions/stremio/src/main/java/${pkgPath}/extension/stremio/StremioActivity.java`,
      language: 'java',
      summary: 'TubeStream programmatic UI: flat 4-tab bar, pull-to-refresh, parallel search with Retry, Library Downloads panel with Wi-Fi only toggle, persistent addon errors, and long-press DownloadManager downloads.',
      content: stremioActivitySource,
    },
    {
      relativePath: `extensions/stremio/src/main/java/${pkgPath}/extension/stremio/YouTubeStyledPlayerActivity.java`,
      language: 'java',
      summary: reuseHostPlayer
        ? 'Ultra-light VideoView fallback player reusing YouTube overlay icons plus external player (VLC/MX/mpv) handoff.'
        : 'Recommended Media3 ExoPlayer with proxyHeaders, HLS/MKV/multi-audio, real subtitle sync delay, and external player (VLC/MX/mpv) fallback.',
      content: reuseHostPlayer
        ? buildHostReusePlayerSource(pkg)
        : standaloneMedia3PlayerSource,
    },
    {
      relativePath: `extensions/stremio/src/main/java/${pkgPath}/extension/stremio/TubeStreamShortcutActivity.java`,
      language: 'java',
      summary: 'Invisible launcher shortcut trampoline that opens TubeStream Home directly from YouTube’s long-press icon menu without disturbing YouTube playback.',
      content: applyPackage(ANDROID_SOURCES_SNAPSHOT['TubeStreamShortcutActivity.java'], pkg),
    },
    {
      relativePath: `extensions/stremio/src/main/java/${pkgPath}/extension/stremio/CatalogNames.java`,
      language: 'java',
      summary: 'Converts raw catalog IDs into clean, readable shelf titles.',
      content: applyPackage(ANDROID_SOURCES_SNAPSHOT['CatalogNames.java'], pkg),
    },
    {
      relativePath: `extensions/stremio/src/main/java/${pkgPath}/extension/stremio/HomeRowOrder.java`,
      language: 'java',
      summary: 'Pure-Java Home shelf row ordering, move, and merge helpers.',
      content: applyPackage(ANDROID_SOURCES_SNAPSHOT['HomeRowOrder.java'], pkg),
    },
    {
      relativePath: `extensions/stremio/src/main/java/${pkgPath}/extension/stremio/LoadingRingView.java`,
      language: 'java',
      summary: 'Lightweight programmatic sweep-gradient loading ring view with zero external assets.',
      content: applyPackage(ANDROID_SOURCES_SNAPSHOT['LoadingRingView.java'], pkg),
    },
    {
      relativePath: `extensions/stremio/src/main/java/${pkgPath}/extension/stremio/SkipSegments.java`,
      language: 'java',
      summary: 'Parses and queries intro, recap, and outro skip intervals from IntroDB and AniSkip.',
      content: applyPackage(ANDROID_SOURCES_SNAPSHOT['SkipSegments.java'], pkg),
    },
    {
      relativePath: `extensions/stremio/src/main/java/${pkgPath}/extension/stremio/SourceFallback.java`,
      language: 'java',
      summary: 'Tracks failed playback sources per video and caps automatic fallback attempts.',
      content: applyPackage(ANDROID_SOURCES_SNAPSHOT['SourceFallback.java'], pkg),
    },
  ];
}
