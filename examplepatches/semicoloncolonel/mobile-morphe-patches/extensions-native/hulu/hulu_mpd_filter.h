/*
 * Copyright 2026 semicoloncolonel.
 * https://github.com/semicoloncolonel/mobile-enhancement-patches
 *
 * Written for Mobile Enhancement Patches and licensed under the GNU General Public
 * License version 3, with the additional terms in the LICENSE file. Under
 * term 7(b), this notice and the credits below must be kept in all copies and
 * modified versions of this file.
 */

// Hulu DASH manifest ad stripper — native (C++) port.
//
// Ported from the canonical HuluMpdFilter.java in
// semicoloncolonel/mobile-enhancement-patches, whose period removal, re-basing and
// resume mapping follow ajstrick81's PlutoDashManifestProbe (GPL-3.0). ALL
// CREDIT FOR THAT DESIGN GOES TO ajstrick81.
//
// This is the in-process transform for the Android TV native hook: Hulu's TV
// app (com.hulu.livingroomplus) fetches the DASH manifest through libcurl +
// OpenSSL in libwkf_support.so, so the plaintext MPD is available at the
// SSL_read seam. We parse the whole MPD, drop the stitched ad/bumper <Period>s
// by Hulu's own rules, re-base the kept periods contiguous, shorten
// mediaPresentationDuration, and re-serialize. Any surprise returns "keep
// original" so ads remain rather than playback breaking (fail-open).
#ifndef HULU_MPD_FILTER_H
#define HULU_MPD_FILTER_H

#include <string>

namespace hulu {

struct StripResult {
    bool stripped = false;     // true only when ad periods were removed
    std::string output;        // the rewritten MPD (valid only when stripped)
    int removed = 0;
    int kept = 0;
    long newDurationMs = 0;
};

// Returns a StripResult. When stripped is false, serve the original bytes
// unchanged (live, too few periods, nothing to remove, or any parse surprise).
// Never throws.
StripResult stripMpd(const std::string& mpd);

// Exposed for host tests.
long parseDurationMs(const std::string& value);  // -1 if absent/unparseable
std::string formatDurationMs(long ms);           // "PT<sec>.<ms>S"

}  // namespace hulu

#endif  // HULU_MPD_FILTER_H
