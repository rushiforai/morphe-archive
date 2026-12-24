/*
 * Copyright 2026 semicoloncolonel.
 * https://github.com/semicoloncolonel/mobile-enhancement-patches
 *
 * Written for Mobile Enhancement Patches and licensed under the GNU General Public
 * License version 3, with the additional terms in the LICENSE file. Under
 * term 7(b), this notice and the credits below must be kept in all copies and
 * modified versions of this file.
 */

// Host test for hulu::rewriteMpdInPlace — same-length, headers intact, stripped.
#include <cstdio>
#include <string>

#include "hulu_inplace.h"
#include "hulu_mpd_filter.h"
#include "vendor/tinyxml2/tinyxml2.h"

static int passed = 0, failed = 0;
static void check(const char* n, bool c) {
    std::printf("  %s  %s\n", c ? "PASS" : "FAIL", n);
    if (c) passed++; else failed++;
}

static const char* NS = "urn:mpeg:dash:schema:mpd:2011";
static std::string MPD =
    std::string("<?xml version=\"1.0\" encoding=\"UTF-8\"?><MPD xmlns=\"") + NS +
    "\" type=\"static\" mediaPresentationDuration=\"PT100.000S\">"
    "<Period id=\"content-0\" start=\"PT0S\" duration=\"PT40S\"><AdaptationSet/></Period>"
    "<Period id=\"ad-1\" start=\"PT40S\" duration=\"PT15S\"><AdaptationSet/></Period>"
    "<Period id=\"content-2\" start=\"PT55S\" duration=\"PT30S\"><AdaptationSet/></Period></MPD>";

static int countPeriods(const std::string& xml) {
    tinyxml2::XMLDocument d;
    size_t s = xml.find("<MPD");
    if (d.Parse(xml.data() + s, xml.size() - s) != tinyxml2::XML_SUCCESS) return -1;
    int c = 0;
    for (auto* e = d.RootElement()->FirstChildElement(); e; e = e->NextSiblingElement())
        if (std::string(e->Name()).find("Period") != std::string::npos) c++;
    return c;
}

int main() {
    std::printf("complete HTTP response (headers + MPD) in one buffer\n");
    {
        std::string headers =
            "HTTP/1.1 200 OK\r\nContent-Type: application/dash+xml\r\nContent-Length: " +
            std::to_string(MPD.size()) + "\r\n\r\n";
        std::string buf = headers + MPD;
        size_t before = buf.size();
        bool ok = hulu::rewriteMpdInPlace(buf);
        check("rewrote", ok);
        check("total length unchanged", buf.size() == before);
        check("headers intact (Content-Length untouched)",
              buf.find(headers) == 0);
        check("ad period removed (3 -> 2)", countPeriods(buf) == 2);
        // the padded MPD must still parse and carry the shortened duration
        tinyxml2::XMLDocument d;
        size_t s = buf.find("<MPD");
        bool parses = d.Parse(buf.data() + s, buf.size() - s) == tinyxml2::XML_SUCCESS;
        check("padded MPD still parses", parses);
        if (parses) {
            const char* dur = d.RootElement()->Attribute("mediaPresentationDuration");
            check("duration shortened to PT70.000S", dur && std::string(dur) == "PT70.000S");
        }
    }

    std::printf("\nbuffer with no MPD: untouched\n");
    {
        std::string seg = "\x00\x00 not a manifest";
        std::string copy = seg;
        check("returns false", !hulu::rewriteMpdInPlace(seg));
        check("buffer unchanged", seg == copy);
    }

    std::printf("\nincomplete MPD (no close tag yet): untouched\n");
    {
        std::string partial = MPD.substr(0, MPD.size() - 20);
        std::string copy = partial;
        check("returns false", !hulu::rewriteMpdInPlace(partial));
        check("buffer unchanged", partial == copy);
    }

    std::printf("\nad-free MPD: returns false (nothing to strip)\n");
    {
        std::string noads = std::string("<MPD xmlns=\"") + NS +
            "\" type=\"static\" mediaPresentationDuration=\"PT60.000S\">"
            "<Period id=\"content-0\" start=\"PT0S\" duration=\"PT30S\"><AdaptationSet/></Period>"
            "<Period id=\"content-1\" start=\"PT30S\" duration=\"PT30S\"><AdaptationSet/></Period></MPD>";
        std::string copy = noads;
        check("returns false", !hulu::rewriteMpdInPlace(noads));
        check("buffer unchanged", noads == copy);
    }

    std::printf("\n%d passed, %d failed\n", passed, failed);
    return failed ? 1 : 0;
}
