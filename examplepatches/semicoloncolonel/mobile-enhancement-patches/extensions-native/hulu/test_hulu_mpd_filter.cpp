/*
 * Copyright 2026 semicoloncolonel.
 * https://github.com/semicoloncolonel/mobile-enhancement-patches
 *
 * Written for Mobile Enhancement Patches and licensed under the GNU General Public
 * License version 3, with the additional terms in the LICENSE file. Under
 * term 7(b), this notice and the credits below must be kept in all copies and
 * modified versions of this file.
 */

// Host tests for hulu_mpd_filter. Build + run on the desktop (no Android).
//   clang++ -std=c++17 -fsanitize=address,undefined \
//     hulu_mpd_filter.cpp vendor/tinyxml2/tinyxml2.cpp test_hulu_mpd_filter.cpp -o t && ./t
//
// Mirrors the Python/JS suites (proxy/test_mpd_filter.py, inpage/test_browser.js)
// and adds native-specific edge cases.
#include <cstdio>
#include <string>
#include <vector>

#include "hulu_mpd_filter.h"
#include "vendor/tinyxml2/tinyxml2.h"

static int passed = 0, failed = 0;
static void check(const char* name, bool cond) {
    std::printf("  %s  %s\n", cond ? "PASS" : "FAIL", name);
    if (cond) passed++; else failed++;
}

static const char* NS = "urn:mpeg:dash:schema:mpd:2011";

// content / ad / content / bumper / ad — one per classification path.
static std::string SAMPLE =
    std::string("<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n<MPD xmlns=\"") + NS +
    "\" type=\"static\" mediaPresentationDuration=\"PT100.000S\">\n"
    "<Period id=\"content-0\" start=\"PT0S\" duration=\"PT40S\"><AssetIdentifier schemeIdUri=\"urn:com:hulu:content:asset-id:2018\" value=\"asset-0\"/><AdaptationSet/></Period>\n"
    "<Period id=\"x-1\" start=\"PT40S\" duration=\"PT15S\"><SupplementalProperty schemeIdUri=\"urn:com:hulu:content:manifest:period-type:2018\" value=\"ad\"/><AdaptationSet/></Period>\n"
    "<Period id=\"content-2\" start=\"PT55S\" duration=\"PT30S\"><AdaptationSet/></Period>\n"
    "<Period id=\"x-3\" start=\"PT85S\" duration=\"PT5S\"><AssetIdentifier schemeIdUri=\"urn:com:hulu:content:bumper-id:2018\" value=\"bump-0\"/><AdaptationSet/></Period>\n"
    "<Period id=\"ad-4\" start=\"PT90S\" duration=\"PT10S\"><AdaptationSet/></Period>\n</MPD>";

static std::string NO_ADS =
    std::string("<MPD xmlns=\"") + NS + "\" type=\"static\" mediaPresentationDuration=\"PT60.000S\">"
    "<Period id=\"content-0\" start=\"PT0S\" duration=\"PT30S\"><AdaptationSet/></Period>"
    "<Period id=\"content-1\" start=\"PT30S\" duration=\"PT30S\"><AdaptationSet/></Period></MPD>";

static std::string LIVE =
    std::string("<MPD xmlns=\"") + NS + "\" type=\"dynamic\" mediaPresentationDuration=\"PT100.000S\">"
    "<Period id=\"content-0\" start=\"PT0S\" duration=\"PT40S\"><AdaptationSet/></Period>"
    "<Period id=\"ad-1\" start=\"PT40S\" duration=\"PT15S\"><AdaptationSet/></Period></MPD>";

// Ad period is LAST and has no @duration -> must use mediaPresentationDuration.
static std::string LAST_NO_DUR =
    std::string("<MPD xmlns=\"") + NS + "\" type=\"static\" mediaPresentationDuration=\"PT50.000S\">"
    "<Period id=\"content-0\" start=\"PT0S\" duration=\"PT40S\"><AdaptationSet/></Period>"
    "<Period id=\"ad-1\" start=\"PT40S\"><AdaptationSet/></Period></MPD>";

static std::vector<std::string> periodIds(const std::string& xml) {
    std::vector<std::string> ids;
    tinyxml2::XMLDocument d;
    if (d.Parse(xml.data(), xml.size()) != tinyxml2::XML_SUCCESS) return ids;
    for (auto* e = d.RootElement()->FirstChildElement(); e; e = e->NextSiblingElement()) {
        std::string n = e->Name();
        if (n.rfind("Period", 0) == 0 || n.find(":Period") != std::string::npos) {
            const char* id = e->Attribute("id");
            ids.push_back(id ? id : "");
        }
    }
    return ids;
}

int main() {
    using namespace hulu;

    std::printf("duration round-trips\n");
    check("parse PT100.000S == 100000", parseDurationMs("PT100.000S") == 100000);
    check("parse PT1M30.000S == 90000", parseDurationMs("PT1M30.000S") == 90000);
    check("parse PT1H == 3600000", parseDurationMs("PT1H") == 3600000);
    check("parse P1DT2H == 93600000", parseDurationMs("P1DT2H") == 93600000);
    check("format 55000ms", formatDurationMs(55000) == "PT55.000S");
    check("format 70000ms", formatDurationMs(70000) == "PT70.000S");
    check("absent -> -1", parseDurationMs("") == -1);
    check("garbage -> -1", parseDurationMs("12abc") == -1);
    check("number no unit -> -1", parseDurationMs("PT5") == -1);
    check("out of order -> -1", parseDurationMs("PT1S1M") == -1);

    std::printf("\nsample: strips 2 ads + 1 bumper, keeps 2 content\n");
    StripResult r = stripMpd(SAMPLE);
    check("stripped", r.stripped);
    check("removed == 3", r.removed == 3);
    check("kept == 2", r.kept == 2);
    check("new duration == 70000", r.newDurationMs == 70000);
    auto ids = periodIds(r.output);
    check("only content-0, content-2 remain",
          ids.size() == 2 && ids[0] == "content-0" && ids[1] == "content-2");
    {
        tinyxml2::XMLDocument d;
        d.Parse(r.output.data(), r.output.size());
        auto* root = d.RootElement();
        std::string dur = root->Attribute("mediaPresentationDuration") ? root->Attribute("mediaPresentationDuration") : "";
        check("MPD duration shortened to PT70.000S", dur == "PT70.000S");
        // kept periods re-based contiguous: starts 0 and 40
        std::vector<std::string> starts;
        for (auto* e = root->FirstChildElement(); e; e = e->NextSiblingElement())
            if (std::string(e->Name()).find("Period") != std::string::npos)
                starts.push_back(e->Attribute("start") ? e->Attribute("start") : "");
        check("kept re-based PT0.000S, PT40.000S",
              starts.size() == 2 && starts[0] == "PT0.000S" && starts[1] == "PT40.000S");
        check("output keeps <Period> (no ns prefix mangling)",
              r.output.find("<Period") != std::string::npos && r.output.find("ns0:") == std::string::npos);
    }

    std::printf("\nad-free: unchanged (keep original)\n");
    StripResult r2 = stripMpd(NO_ADS);
    check("not stripped", !r2.stripped);
    check("empty output", r2.output.empty());

    std::printf("\nlive (dynamic): passed through\n");
    StripResult r3 = stripMpd(LIVE);
    check("not stripped", !r3.stripped);

    std::printf("\ngarbage in: fail-open, no crash\n");
    StripResult r4 = stripMpd("not xml at all <<<");
    check("not stripped", !r4.stripped);
    StripResult r5 = stripMpd("<MPD><Period id=\"ad-0\"/></MPD>");  // single period (<2)
    check("single period -> keep", !r5.stripped);
    StripResult r6 = stripMpd("<MPD xmlns=\"" + std::string(NS) + "\" type=\"static\"><Period id=\"content-0\" start=\"PT0S\" duration=\"PT5S\"/><Period id=\"content-1\" start=\"PT5S\" duration=\"PT5S\"/></MPD>");
    check("all content -> keep (removed==0)", !r6.stripped);

    std::printf("\nlast ad period, no @duration -> uses mediaPresentationDuration\n");
    StripResult r7 = stripMpd(LAST_NO_DUR);
    check("stripped", r7.stripped);
    check("removed == 1 (the 10s tail ad)", r7.removed == 1);
    check("new duration == 40000", r7.newDurationMs == 40000);

    std::printf("\nreal-world scheme variants (short form, year 2016)\n");
    {
        // Matches what a live Hulu manifest actually uses: "urn:com:hulu:asset-id:2016"
        // (content) and the short ad-id form. Ad period via id prefix + ad-id.
        std::string v2016 =
            std::string("<MPD xmlns=\"") + NS + "\" type=\"static\" mediaPresentationDuration=\"PT60.000S\">"
            "<Period id=\"p0\" start=\"PT0S\" duration=\"PT30S\"><AssetIdentifier schemeIdUri=\"urn:com:hulu:asset-id:2016\" value=\"c\"/><AdaptationSet/></Period>"
            "<Period id=\"p1\" start=\"PT30S\" duration=\"PT15S\"><AssetIdentifier schemeIdUri=\"urn:com:hulu:ad-id:2016\" value=\"a\"/><AdaptationSet/></Period>"
            "<Period id=\"p2\" start=\"PT45S\" duration=\"PT15S\"><AssetIdentifier schemeIdUri=\"urn:com:hulu:asset-id:2016\" value=\"c2\"/><AdaptationSet/></Period></MPD>";
        StripResult rv = stripMpd(v2016);
        check("2016 ad-id scheme: stripped", rv.stripped);
        check("2016: removed 1 ad", rv.removed == 1);
        check("2016: kept 2 content", rv.kept == 2);
        check("2016: asset-id kept as content (not stripped)", rv.newDurationMs == 45000);
    }

    std::printf("\ntruncated manifest -> fail-open (never corrupt a partial)\n");
    StripResult r8 = stripMpd(SAMPLE.substr(0, SAMPLE.size() - 40));
    check("not stripped (truncated)", !r8.stripped);

    std::printf("\n%d passed, %d failed\n", passed, failed);
    return failed ? 1 : 0;
}
