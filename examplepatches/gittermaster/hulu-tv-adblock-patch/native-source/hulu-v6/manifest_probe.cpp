#include "tinyxml2.h"
#include <android/log.h>
#include <cstring>

#define LOG(...) __android_log_print( \
    ANDROID_LOG_INFO, "HuluDiagnostic", __VA_ARGS__)

using namespace tinyxml2;

static const char *local_name(const char *name) {
    const char *colon = std::strrchr(name, ':');
    return colon ? colon + 1 : name;
}

extern "C" void inspect_manifest(
    const char *data,
    unsigned int length
) {
    try {
        XMLDocument doc;

        if (doc.Parse(data, length) != XML_SUCCESS) {
            LOG("V5_XML parse_failed");
            return;
        }

        const XMLElement *root = doc.RootElement();

        if (!root ||
            std::strcmp(local_name(root->Name()), "MPD") != 0) {
            return;
        }

        unsigned int periods = 0;
        unsigned int ads = 0;
        unsigned int content = 0;
        unsigned int unknown = 0;
        unsigned int starts = 0;
        unsigned int durations = 0;

        for (auto *p = root->FirstChildElement();
             p; p = p->NextSiblingElement()) {

            if (std::strcmp(local_name(p->Name()), "Period") != 0)
                continue;

            periods++;

            const char *id = p->Attribute("id");

            if (id && std::strncmp(id, "ad-", 3) == 0) {
                ads++;
            } else if (id &&
                       std::strncmp(id, "content-", 8) == 0) {
                content++;
            } else {
                unknown++;
            }

            if (p->Attribute("start"))
                starts++;

            if (p->Attribute("duration"))
                durations++;
        }

        const char *type = root->Attribute("type");

        LOG("V5_XML periods=%u ads=%u content=%u unknown=%u",
            periods, ads, content, unknown);

        LOG("V5_TIMING starts=%u durations=%u total_duration=%d dynamic=%d",
            starts, durations,
            root->Attribute("mediaPresentationDuration") != nullptr,
            type && std::strcmp(type, "dynamic") == 0);

    } catch (...) {
        LOG("V5_XML inspection_failed");
    }
}
