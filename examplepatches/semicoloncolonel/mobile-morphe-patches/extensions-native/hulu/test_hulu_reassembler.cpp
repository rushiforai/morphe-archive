/*
 * Copyright 2026 semicoloncolonel.
 * https://github.com/semicoloncolonel/mobile-enhancement-patches
 *
 * Written for Mobile Enhancement Patches and licensed under the GNU General Public
 * License version 3, with the additional terms in the LICENSE file. Under
 * term 7(b), this notice and the credits below must be kept in all copies and
 * modified versions of this file.
 */

// Host test for hulu::Reassembler — chunk-boundary invariance + passthrough.
#include <cstdio>
#include <string>

#include "hulu_mpd_filter.h"
#include "hulu_reassembler.h"

static int passed = 0, failed = 0;
static void check(const char* n, bool c) {
    std::printf("  %s  %s\n", c ? "PASS" : "FAIL", n);
    if (c) passed++; else failed++;
}

static const char* NS = "urn:mpeg:dash:schema:mpd:2011";
static std::string SAMPLE =
    std::string("<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n<MPD xmlns=\"") + NS +
    "\" type=\"static\" mediaPresentationDuration=\"PT100.000S\">\n"
    "<Period id=\"content-0\" start=\"PT0S\" duration=\"PT40S\"><AssetIdentifier schemeIdUri=\"urn:com:hulu:content:asset-id:2018\" value=\"a\"/><AdaptationSet/></Period>\n"
    "<Period id=\"ad-1\" start=\"PT40S\" duration=\"PT15S\"><AdaptationSet/></Period>\n"
    "<Period id=\"content-2\" start=\"PT55S\" duration=\"PT30S\"><AdaptationSet/></Period>\n</MPD>";

// Drive the whole body through in `chunk`-byte feeds, finish, drain via serve().
static std::string run(hulu::Reassembler& ra, const std::string& body, size_t chunk) {
    for (size_t i = 0; i < body.size(); i += chunk)
        ra.feed(body.data() + i, std::min(chunk, body.size() - i));
    ra.finish();
    std::string out;
    char buf[13];
    for (;;) {
        size_t n = ra.serve(buf, sizeof(buf));
        if (!n) break;
        out.append(buf, n);
    }
    return out;
}

int main() {
    using hulu::Reassembler;

    // Reference: filter the whole body at once.
    hulu::StripResult ref = hulu::stripMpd(SAMPLE);

    std::printf("manifest delivered in small chunks reassembles + strips\n");
    for (size_t cs : {1u, 7u, 64u, 100000u}) {
        Reassembler ra;
        std::string out = run(ra, SAMPLE, cs);
        char label[64];
        std::snprintf(label, sizeof(label), "chunk=%zu: Buffering + stripped", cs);
        bool ok = ra.mode() == Reassembler::Mode::Buffering && ra.stripped() && out == ref.output;
        check(label, ok);
    }

    std::printf("\nmanifest with no ads: buffered, served unchanged\n");
    {
        std::string noads = std::string("<MPD xmlns=\"") + NS +
            "\" type=\"static\" mediaPresentationDuration=\"PT60.000S\">"
            "<Period id=\"content-0\" start=\"PT0S\" duration=\"PT30S\"><AdaptationSet/></Period>"
            "<Period id=\"content-1\" start=\"PT30S\" duration=\"PT30S\"><AdaptationSet/></Period></MPD>";
        Reassembler ra;
        std::string out = run(ra, noads, 9);
        check("not stripped, body preserved", !ra.stripped() && out == noads);
    }

    std::printf("\nbinary media segment: passthrough, never buffered as manifest\n");
    {
        std::string seg = std::string("\x00\x00\x00\x18", 4) + "ftypmp42" + std::string("\x00\x00\x00\x00", 4);
        Reassembler ra;
        ra.feed(seg.data(), seg.size());
        check("Passthrough on first bytes", ra.mode() == Reassembler::Mode::Passthrough);
        ra.finish();
        std::string out;
        char b[32]; size_t n;
        while ((n = ra.serve(b, sizeof(b)))) out.append(b, n);
        check("segment bytes preserved", out == seg && !ra.stripped());
    }

    std::printf("\n<MPD straddles a chunk boundary: still detected\n");
    {
        Reassembler ra;
        // split right inside "<MPD"
        size_t cut = SAMPLE.find("<MPD") + 2;
        ra.feed(SAMPLE.data(), cut);
        check("undecided before <MPD completes", ra.mode() == Reassembler::Mode::Undecided);
        ra.feed(SAMPLE.data() + cut, SAMPLE.size() - cut);
        ra.finish();
        check("buffered + stripped after boundary", ra.stripped());
    }

    std::printf("\n%d passed, %d failed\n", passed, failed);
    return failed ? 1 : 0;
}
