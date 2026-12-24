/*
 * Copyright 2026 semicoloncolonel.
 * https://github.com/semicoloncolonel/mobile-enhancement-patches
 *
 * Written for Mobile Enhancement Patches and licensed under the GNU General Public
 * License version 3, with the additional terms in the LICENSE file. Under
 * term 7(b), this notice and the credits below must be kept in all copies and
 * modified versions of this file.
 */

#include "hulu_mpd_filter.h"

#include <algorithm>
#include <cctype>
#include <cstdio>
#include <cstring>
#include <vector>

#include "vendor/tinyxml2/tinyxml2.h"

namespace hulu {
namespace {

using tinyxml2::XMLDocument;
using tinyxml2::XMLElement;
using tinyxml2::XMLPrinter;

// Hulu's scheme URIs vary by year and structure across manifests seen in the
// wild: "urn:com:hulu:content:manifest:period-type:2018" and the shorter
// "urn:com:hulu:asset-id:2016" both occur. Match loosely by marker substring
// (within a hulu scheme) so new years/variants still classify, and
// conservatively — only EXPLICIT ad markers are treated as ads, so the worst
// case is leaving ads in, never removing content.
bool huluSchemeHas(const std::string& scheme, const char* marker) {
    return scheme.find("hulu") != std::string::npos &&
           scheme.find(marker) != std::string::npos;
}

// Local name of a possibly-prefixed tag ("dash:Period" -> "Period").
std::string localName(const char* name) {
    if (!name) return "";
    const char* colon = std::strrchr(name, ':');
    return colon ? std::string(colon + 1) : std::string(name);
}

// Attribute value or "" if absent.
std::string attr(const XMLElement* el, const char* name) {
    const char* v = el ? el->Attribute(name) : nullptr;
    return v ? std::string(v) : std::string();
}

bool startsWith(const std::string& s, const char* p) {
    return s.rfind(p, 0) == 0;
}

std::string toLower(std::string s) {
    for (char& c : s) c = static_cast<char>(std::tolower(static_cast<unsigned char>(c)));
    return s;
}

// 'ad' | 'bumper' | 'content' | 'unknown' | "" (unknown/none) — Hulu's rules,
// checked in order: period-type descriptor, then AssetIdentifier, then id prefix.
std::string periodType(const XMLElement* period) {
    std::string descriptorType;  // empty = not set
    std::string assetType;
    bool haveDescriptor = false, haveAsset = false;
    for (const XMLElement* c = period->FirstChildElement(); c; c = c->NextSiblingElement()) {
        std::string scheme = attr(c, "schemeIdUri");
        if (!haveDescriptor && huluSchemeHas(scheme, "period-type")) {
            std::string value = attr(c, "value");
            descriptorType = (value == "ad" || value == "bumper" || value == "content")
                                 ? value
                                 : std::string("unknown");
            haveDescriptor = true;
        } else if (!haveAsset && localName(c->Name()) == "AssetIdentifier") {
            // bumper-id and ad-id first; asset-id is content. ("asset-id" does
            // not contain "ad-id", so order only matters for clarity.)
            if (huluSchemeHas(scheme, "bumper-id")) assetType = "bumper";
            else if (huluSchemeHas(scheme, "ad-id")) assetType = "ad";
            else if (huluSchemeHas(scheme, "asset-id")) assetType = "content";
            if (!assetType.empty()) haveAsset = true;
        }
    }
    if (haveDescriptor) return descriptorType;
    if (haveAsset) return assetType;
    std::string pid = toLower(attr(period, "id"));
    if (startsWith(pid, "ad-")) return "ad";
    if (startsWith(pid, "content-")) return "content";
    return "";
}

}  // namespace

// xs:duration subset PnDTnHnMnS -> milliseconds, or -1 if absent/unparseable.
// Mirrors the Java/Python regex ^P(nD)?(T(nH)?(nM)?(nS)?)?$ exactly.
long parseDurationMs(const std::string& raw) {
    // trim
    size_t a = 0, b = raw.size();
    while (a < b && std::isspace(static_cast<unsigned char>(raw[a]))) a++;
    while (b > a && std::isspace(static_cast<unsigned char>(raw[b - 1]))) b--;
    std::string v = raw.substr(a, b - a);
    if (v.empty() || v[0] != 'P') return -1;

    size_t i = 1;
    double seconds = 0.0;
    bool afterT = false;

    auto readNumber = [&](double& out) -> bool {
        size_t start = i;
        while (i < v.size() && (std::isdigit(static_cast<unsigned char>(v[i])) || v[i] == '.')) i++;
        if (i == start) return false;
        std::string num = v.substr(start, i - start);
        // reject a bare "." or multiple dots: let strtod + a dot-count guard it
        if (num == "." || std::count(num.begin(), num.end(), '.') > 1) return false;
        char* end = nullptr;
        out = std::strtod(num.c_str(), &end);
        return end && *end == '\0';
    };

    // Optional days before T.
    if (i < v.size() && v[i] != 'T') {
        double n;
        if (!readNumber(n)) return -1;
        if (i >= v.size() || v[i] != 'D') return -1;
        i++;  // consume 'D'
        seconds += n * 86400.0;
    }
    if (i < v.size() && v[i] == 'T') {
        afterT = true;
        i++;  // consume 'T'
        // Optional H, M, S in order.
        const char units[3] = {'H', 'M', 'S'};
        const double mult[3] = {3600.0, 60.0, 1.0};
        for (int u = 0; u < 3 && i < v.size(); ) {
            double n;
            size_t save = i;
            if (!readNumber(n)) break;
            if (i >= v.size()) return -1;  // number with no unit
            // find which unit this is; must be >= current u (ordered)
            int found = -1;
            for (int k = u; k < 3; k++) {
                if (v[i] == units[k]) { found = k; break; }
            }
            if (found < 0) return -1;  // out-of-order or unexpected unit
            i++;  // consume unit
            seconds += n * mult[found];
            u = found + 1;
            (void)save;
        }
    }
    (void)afterT;
    if (i != v.size()) return -1;  // trailing garbage
    return static_cast<long>(seconds * 1000.0 + (seconds >= 0 ? 0.5 : -0.5));
}

std::string formatDurationMs(long ms) {
    long whole = ms / 1000;
    long frac = ms % 1000;
    char buf[64];
    std::snprintf(buf, sizeof(buf), "PT%ld.%03ldS", whole, frac);
    return std::string(buf);
}

StripResult stripMpd(const std::string& mpd) {
    StripResult r;
    if (mpd.empty()) return r;

    XMLDocument doc;
    if (doc.Parse(mpd.data(), mpd.size()) != tinyxml2::XML_SUCCESS) return r;  // fail-open
    XMLElement* root = doc.RootElement();
    if (!root || localName(root->Name()) != "MPD") return r;
    if (toLower(attr(root, "type")) == "dynamic") return r;  // live

    std::vector<XMLElement*> periods;
    for (XMLElement* e = root->FirstChildElement(); e; e = e->NextSiblingElement()) {
        if (localName(e->Name()) == "Period") periods.push_back(e);
    }
    if (periods.size() < 2) return r;

    long total = parseDurationMs(attr(root, "mediaPresentationDuration"));
    size_t count = periods.size();
    std::vector<long> starts(count), durs(count);
    long cursor = 0;
    for (size_t i = 0; i < count; i++) {
        long start = parseDurationMs(attr(periods[i], "start"));
        starts[i] = start >= 0 ? start : cursor;
        long dur = parseDurationMs(attr(periods[i], "duration"));
        if (dur < 0 && i + 1 < count) {
            long next = parseDurationMs(attr(periods[i + 1], "start"));
            if (next >= 0) dur = next - starts[i];
        }
        if (dur < 0 && i + 1 == count && total >= 0) dur = total - starts[i];
        if (dur < 0) return r;  // cannot place safely -> keep original
        durs[i] = dur;
        cursor = starts[i] + dur;
    }

    int removed = 0, kept = 0;
    long newCursor = 0;
    // Collect ad periods first; deleting while iterating siblings is unsafe.
    std::vector<XMLElement*> toRemove;
    for (size_t i = 0; i < count; i++) {
        std::string type = periodType(periods[i]);
        bool ad = (type == "ad" || type == "bumper");
        if (ad) {
            toRemove.push_back(periods[i]);
            removed++;
        } else {
            periods[i]->SetAttribute("start", formatDurationMs(newCursor).c_str());
            newCursor += durs[i];
            kept++;
        }
    }
    if (removed == 0 || kept == 0) return r;  // never strip to nothing

    for (XMLElement* p : toRemove) root->DeleteChild(p);
    root->SetAttribute("mediaPresentationDuration", formatDurationMs(newCursor).c_str());

    XMLPrinter printer(nullptr, /*compact=*/true);
    doc.Print(&printer);
    std::string out(printer.CStr(), printer.CStrSize() ? printer.CStrSize() - 1 : 0);

    r.stripped = true;
    r.output = std::move(out);
    r.removed = removed;
    r.kept = kept;
    r.newDurationMs = newCursor;
    return r;
}

}  // namespace hulu
