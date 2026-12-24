/*
 * Copyright 2026 semicoloncolonel.
 * https://github.com/semicoloncolonel/mobile-enhancement-patches
 *
 * Written for Mobile Enhancement Patches and licensed under the GNU General Public
 * License version 3, with the additional terms in the LICENSE file. Under
 * term 7(b), this notice and the credits below must be kept in all copies and
 * modified versions of this file.
 */

// hulu_reassembler.h — reassemble a Hulu DASH manifest delivered across
// SSL_read chunks, filter the complete body once, and re-serve it.
//
// Adapted from ajstrick81's ssl_reassembly.h (native-adstrip-toolkit, GPL-3.0).
// ALL CREDIT FOR THE REASSEMBLY DESIGN GOES TO ajstrick81. Narrowed to Hulu:
// DASH only (manifests start with '<', contain "<MPD"), and the filter is
// hulu::stripMpd. One instance == one HTTP response body; keying by SSL* and
// resetting on response boundaries is the hook's job (hooks.cpp).
#pragma once

#include <cstddef>
#include <cstring>
#include <string>

#include "hulu_mpd_filter.h"

namespace hulu {

class Reassembler {
public:
    enum class Mode { Undecided, Buffering, Passthrough };

    Mode mode() const { return mode_; }

    // Accumulate bytes just read from the real SSL_read, and (re)classify.
    Mode feed(const char* data, size_t n) {
        acc_.append(data, n);
        if (mode_ == Mode::Undecided) classify(false);
        return mode_;
    }

    // Body complete: decide any still-Undecided stream, filter if Buffering.
    void finish() {
        if (mode_ == Mode::Undecided) classify(true);
        if (mode_ == Mode::Buffering && !filtered_) {
            StripResult r = stripMpd(acc_);
            if (r.stripped) {
                acc_ = std::move(r.output);
                stripped_ = true;
            }
            filtered_ = true;
        }
    }

    // Copy up to `cap` bytes of the served body into `out`; 0 once drained.
    size_t serve(char* out, size_t cap) {
        size_t remain = acc_.size() - served_;
        size_t n = remain < cap ? remain : cap;
        if (n) memcpy(out, acc_.data() + served_, n);
        served_ += n;
        return n;
    }

    bool stripped() const { return stripped_; }
    const std::string& body() const { return acc_; }
    size_t size() const { return acc_.size(); }

private:
    // Decide Buffering vs Passthrough from the accumulated prefix. A Hulu
    // manifest starts with '<' and contains "<MPD"; anything else is a media
    // segment or other body -> Passthrough, so segments are never buffered.
    void classify(bool force) {
        const char* p = acc_.data();
        const char* end = p + acc_.size();
        if (acc_.size() >= 3 && (unsigned char)p[0] == 0xEF &&
            (unsigned char)p[1] == 0xBB && (unsigned char)p[2] == 0xBF) p += 3;  // BOM
        while (p < end && (*p == ' ' || *p == '\t' || *p == '\r' || *p == '\n')) ++p;
        if (p == end) { if (force) mode_ = Mode::Passthrough; return; }
        if (*p != '<') { mode_ = Mode::Passthrough; return; }  // not XML -> segment
        if (acc_.find("<MPD") != std::string::npos) { mode_ = Mode::Buffering; return; }
        // Viable XML prefix ("<?xml..." before "<MPD"): give it room, then give up.
        if (force || acc_.size() >= DECIDE_BYTES) mode_ = Mode::Passthrough;
    }

    static const size_t DECIDE_BYTES = 4096;

    Mode        mode_ = Mode::Undecided;
    std::string acc_;
    size_t      served_ = 0;
    bool        filtered_ = false;
    bool        stripped_ = false;
};

}  // namespace hulu
