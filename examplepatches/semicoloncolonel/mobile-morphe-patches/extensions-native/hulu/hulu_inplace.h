/*
 * Copyright 2026 semicoloncolonel.
 * https://github.com/semicoloncolonel/mobile-enhancement-patches
 *
 * Written for Mobile Enhancement Patches and licensed under the GNU General Public
 * License version 3, with the additional terms in the LICENSE file. Under
 * term 7(b), this notice and the credits below must be kept in all copies and
 * modified versions of this file.
 */

// hulu_inplace.h — same-length in-place MPD rewrite for the SSL_read hook.
//
// SSL_read is a "pull" seam: the app reads decrypted HTTP bytes into its own
// buffer and (via Content-Length) expects a fixed body size. Rather than shrink
// the body — which would desync the app's HTTP parser and force a
// Content-Length rewrite — we strip the ad periods and PAD the result back to
// the manifest's original byte length with ignorable XML whitespace. The body
// length is unchanged, so no framing surgery is needed. Handles the common case
// where a complete <MPD>...</MPD> arrives in one read; the Reassembler covers
// the split-across-reads case.
#pragma once

#include <string>

namespace hulu {

// If `buf` contains a complete <MPD>...</MPD> with stitched ad periods, rewrite
// that region in place to the SAME length (ad periods removed, padded with
// whitespace) and return true. Otherwise leave `buf` untouched and return
// false. Never throws.
bool rewriteMpdInPlace(std::string& buf);

}  // namespace hulu
