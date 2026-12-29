// remote_strip.h — the proven in-place, same-length ad-strip, ported from the
// verified Frida bench (frida/cmod-strip2.js: scanVal/parseComplete/blankRanges).
//
// This is intentionally NOT the same algorithm as prs_filter.cpp. prs_filter.cpp
// was written for the (now-dead) inflate/SSL_read seam: it rebuilds a shrunk
// copy and assumes the buffer holds one complete, well-formed body. The memcpy
// seam is different in a way that makes that assumption unsafe: libignite
// copies the intraTitlePlaylist array in TRUNCATED 4-16KB chunks as well as the
// one large complete copy (~40-68KB) we actually want. Blanking a truncated
// chunk mid-element (e.g. inside a giant "Main" URL) corrupted playback in the
// original Frida bench (black screens) before the truncation guard was added.
//
// So this port keeps the bench's core safety invariant: parse the WHOLE array
// from '[' to its closing ']'; if ANY element or the array itself is truncated
// within the buffer, touch NOTHING. Only once the array is confirmed COMPLETE
// do we blank each Remote element (object + its trailing/leading comma) with
// ASCII spaces — same length in, same length out, so the JSON stays
// structurally valid and no length/offset bookkeeping is needed downstream.
//
// Pure, no allocation, no Android/zlib dependency — host-unit-testable exactly
// like manifest_filter.h / prs_filter.h.
#pragma once

#include <cstddef>

namespace pvfilter {

struct RemoteStripResult {
    static constexpr int kMaxRemoteDiagnostics = 8;
    static constexpr int kRemoteKeySummarySize = 192;

    bool found_marker = false;   // "intraTitlePlaylist":[ was found in the buffer
    bool complete = false;       // the array parsed to a closing ']' with no truncated element
    bool modified = false;       // at least one Remote element was neutralized
    int remote_items = 0;        // count of Remote elements neutralized
    int total_items = 0;         // count of elements in the array (informational)

    // DIAGNOSTIC (truncated case only): how many FULLY-CLOSED Remote elements
    // were parsed before the array hit its truncation point. If this is > 0 on
    // a title that still prerolled, it means ad items are present-and-complete
    // inside truncated chunk copies we currently skip — evidence the app may
    // parse ads from those chunks before the complete copy exists. Read-only;
    // does not change blanking behavior.
    int trunc_complete_remotes = 0;
    int trunc_complete_items = 0;

    // Set when blank_truncated_complete is enabled and at least one fully-closed
    // Remote element inside a TRUNCATED array was blanked. The truncated trailing
    // element (cut mid-body) is NEVER touched — that is the black-screen invariant.
    bool trunc_modified = false;
    int trunc_remote_blanked = 0;

    // Count of Remote elements deliberately LEFT IN PLACE because they resolve via
    // getVideoAds (PV_SKIP_GVA_REMOTES). These are handled by the geometry-safe
    // PATH 2 (empty the resolved response) instead of structural blanking here,
    // which desynced the player timeline (issue #14 restart). See hooks.cpp.
    int gva_skipped = 0;

    // Read-only diagnostics. Each entry contains top-level JSON key names only;
    // values such as URLs, IDs, and tokens are never copied or logged.
    int remote_diag_count = 0;
    char remote_keys[kMaxRemoteDiagnostics][kRemoteKeySummarySize] = {};
    bool remote_has_get_video_ads[kMaxRemoteDiagnostics] = {};
    bool remote_has_iad_path[kMaxRemoteDiagnostics] = {};
    size_t remote_start[kMaxRemoteDiagnostics] = {};
    size_t remote_end[kMaxRemoteDiagnostics] = {};
};

// Cheap pre-check used to gate the hot path before the full scan: does the
// buffer contain the literal marker `"intraTitlePlaylist":[`? Mirrors
// cmod-strip2.js's CModule find_marker (byte-anchor before any parsing).
bool find_intra_title_playlist(const char* buf, size_t len, size_t* out_marker_pos);

// Scans the buffer for "intraTitlePlaylist":[ and, ONLY if the array is
// completely present (closing ']', no truncated element), blanks every
// {"type":"Remote",...} element (plus its separating comma) in place with
// ASCII spaces. `buf` must be writable; length is never changed.
// If the array is truncated or the marker isn't found, `buf` is left
// untouched and the result reflects why.
//
// blank_truncated_complete: when true, and the array is TRUNCATED, also blank
// the Remote elements that fully closed before the truncation point (leaving the
// truncated trailing element untouched). This catches ad items that arrive in
// truncated chunk copies the app may parse before the complete copy exists.
// Default false preserves the original complete-only behavior.
//
// apply: when false, the function parses and counts exactly as normal (all
// result fields populated) but performs NO writes to buf — a dry-run used to
// prove/disprove whether our in-place edits (not our mere presence) cause a
// downstream failure such as a gzip CRC error during in-flight decompression.
RemoteStripResult strip_remote_items(char* buf, size_t len,
                                     bool blank_truncated_complete = false,
                                     bool apply = true);

// EXPERIMENT. Not called by the shipping build.
//
// Empty the urlsInPriorityOrder array of every getVideoAds Remote break, so the
// app cannot resolve that break at all. This is the alternative to emptying the
// resolved response. It is compiled unconditionally so the host harness can
// evaluate it on real captured payloads.
//
// Byte length is preserved. Returns the number of breaks altered.
int empty_remote_resolver_urls(char* buf, size_t len, bool apply = true);

// EXPERIMENT. Not called by the shipping build.
//
// Keep the resolver URL intact but overwrite the adDeliverySessionId value with
// same-length synthetic text. The break stays resolvable in shape, the literal
// getVideoAds survives so our own protection still recognises the break, and the
// request itself can never match a real ad session.
//
// Byte length is preserved. Returns the number of breaks altered.
int corrupt_remote_resolver_session(char* buf, size_t len, bool apply = true);

// Empty the pauseBehavior and pauseAdsResolutionUrl string values in a
// vodPlaylistedPlaybackUrls payload when they reference /getAds or PAUSE_ADS.
// Replaces each URL with "" followed by valid JSON whitespace spaces so the
// buffer byte length never changes.
//
// Returns the number of pause-ad URL fields emptied.
int strip_pause_ad_urls(char* buf, size_t len, bool apply = true);

// True when the buffer contains the intraTitlePlaylist marker. Cheap check used
// to report schedules refused by the copy size gate.
bool contains_marker(const char* buf, size_t len);

} // namespace pvfilter
