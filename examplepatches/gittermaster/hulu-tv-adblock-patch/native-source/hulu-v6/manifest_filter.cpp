#include "tinyxml2.h"
#include <android/log.h>
#include <cstring>
#include <cstdlib>
#include <cmath>
#include <string>
#include <vector>
#include <sstream>
#include <iomanip>
#include <locale>

#define LOG(...) __android_log_print( \
    ANDROID_LOG_INFO, "HuluDiagnostic", __VA_ARGS__)

using namespace tinyxml2;

static const char *local_name(const char *name) {
    const char *colon = std::strrchr(name, ':');
    return colon ? colon + 1 : name;
}

static bool parse_duration(const char *s, double &seconds) {
    if (!s || std::strncmp(s, "PT", 2) != 0)
        return false;

    s += 2;
    seconds = 0;
    int previous = 0;
    bool found = false;

    while (*s) {
        if (*s < '0' || *s > '9')
            return false;

        char *end = nullptr;
        double value = std::strtod(s, &end);

        if (end == s || !std::isfinite(value) ||
            value < 0 || value > 1000000)
            return false;

        int order;
        double multiplier;

        switch (*end) {
            case 'H': order = 1; multiplier = 3600; break;
            case 'M': order = 2; multiplier = 60; break;
            case 'S': order = 3; multiplier = 1; break;
            default: return false;
        }

        if (order <= previous)
            return false;

        previous = order;
        seconds += value * multiplier;
        found = true;
        s = end + 1;
    }

    return found && std::isfinite(seconds);
}

static std::string duration_string(double seconds) {
    std::ostringstream out;
    out.imbue(std::locale::classic());
    out << "PT" << std::fixed
        << std::setprecision(6) << seconds << "S";
    return out.str();
}

struct PeriodInfo {
    XMLElement *element;
    double start;
    double duration;
    bool ad;
};

extern "C" char *rewrite_manifest(
    const char *data,
    unsigned int length,
    unsigned int *new_length
) {
    try {
        if (!data || !new_length ||
            length == 0 || length > 4194304)
            return nullptr;

        XMLDocument doc;

        if (doc.Parse(data, length) != XML_SUCCESS)
            return nullptr;

        XMLElement *root = doc.RootElement();

        if (!root ||
            std::strcmp(local_name(root->Name()), "MPD") != 0)
            return nullptr;

        const char *type = root->Attribute("type");

        if (type && std::strcmp(type, "static") != 0)
            return nullptr;

        double original_total;

        if (!parse_duration(
                root->Attribute("mediaPresentationDuration"),
                original_total))
            return nullptr;

        std::vector<PeriodInfo> periods;

        unsigned int ads = 0;
        unsigned int content = 0;

        double expected_start = 0;
        double removed_seconds = 0;

        // Validate the complete timeline before editing.

        for (auto *p = root->FirstChildElement();
             p; p = p->NextSiblingElement()) {

            if (std::strcmp(local_name(p->Name()), "Period") != 0)
                continue;

            const char *id = p->Attribute("id");

            if (!id)
                return nullptr;

            bool ad = std::strncmp(id, "ad-", 3) == 0;
            bool keep = std::strncmp(id, "content-", 8) == 0;

            if (!ad && !keep) {
                LOG("V6_SKIP unknown_period");
                return nullptr;
            }

            double start, duration;

            if (!parse_duration(p->Attribute("start"), start) ||
                !parse_duration(p->Attribute("duration"), duration) ||
                duration <= 0) {

                LOG("V6_SKIP invalid_timing");
                return nullptr;
            }

            if (std::fabs(start - expected_start) > 0.005) {
                LOG("V6_SKIP noncontiguous_timeline");
                return nullptr;
            }

            expected_start = start + duration;

            periods.push_back({p, start, duration, ad});

            if (ad) {
                ads++;
                removed_seconds += duration;
            } else {
                content++;
            }
        }

        if (!ads || !content)
            return nullptr;

        if (std::fabs(expected_start - original_total) > 0.005) {
            LOG("V6_SKIP duration_mismatch");
            return nullptr;
        }

        // Remove ad periods and rebuild the content timeline.

        double cursor = 0;

        for (auto &p : periods) {
            if (p.ad) {
                doc.DeleteNode(p.element);
            } else {
                std::string start = duration_string(cursor);
                p.element->SetAttribute("start", start.c_str());
                cursor += p.duration;
            }
        }

        std::string total = duration_string(cursor);

        root->SetAttribute(
            "mediaPresentationDuration", total.c_str()
        );

        XMLPrinter printer(nullptr, true);
        doc.Print(&printer);

        unsigned int size = printer.CStrSize() - 1;

        if (!size || size > 4194304)
            return nullptr;

        // Reparse the generated XML before returning it.

        XMLDocument check;

        if (check.Parse(printer.CStr(), size) != XML_SUCCESS) {
            LOG("V6_SKIP output_validation_failed");
            return nullptr;
        }

        char *output = static_cast<char *>(
            std::malloc(size + 1)
        );

        if (!output)
            return nullptr;

        std::memcpy(output, printer.CStr(), size + 1);

        *new_length = size;

        LOG("V6_FILTER removed=%u kept=%u removed_seconds=%.3f",
            ads, content, removed_seconds);

        LOG("V6_DURATION original=%.3f new=%.3f",
            original_total, cursor);

        LOG("V6_SIZE original=%u new=%u",
            length, size);

        return output;

    } catch (...) {
        LOG("V6_SKIP exception");
        return nullptr;
    }
}
