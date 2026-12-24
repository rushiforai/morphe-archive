/*
 * Copyright 2026 semicoloncolonel.
 * https://github.com/semicoloncolonel/mobile-enhancement-patches
 *
 * Written for Mobile Enhancement Patches and licensed under the GNU General Public
 * License version 3, with the additional terms in the LICENSE file. Under
 * term 7(b), this notice and the credits below must be kept in all copies and
 * modified versions of this file.
 */

#include "hulu_inplace.h"

#include "hulu_mpd_filter.h"

namespace hulu {

bool rewriteMpdInPlace(std::string& buf) {
    size_t mpdStart = buf.find("<MPD");
    if (mpdStart == std::string::npos) return false;
    size_t closeTag = buf.find("</MPD>", mpdStart);
    if (closeTag == std::string::npos) return false;
    size_t mpdEnd = closeTag + 6;  // past "</MPD>"
    size_t origLen = mpdEnd - mpdStart;

    std::string original = buf.substr(mpdStart, origLen);
    StripResult r = stripMpd(original);
    if (!r.stripped) return false;
    if (r.output.size() > origLen) return false;  // cannot pad down; bail safely

    // Pad the stripped MPD back to the original byte length with whitespace
    // inserted just before the closing tag (ignored by any DASH parser).
    std::string padded = std::move(r.output);
    size_t pad = origLen - padded.size();
    if (pad > 0) {
        size_t pos = padded.rfind("</MPD>");
        if (pos == std::string::npos) return false;  // unexpected; don't corrupt
        padded.insert(pos, std::string(pad, ' '));
    }
    if (padded.size() != origLen) return false;  // invariant guard

    buf.replace(mpdStart, origLen, padded);
    return true;
}

}  // namespace hulu
