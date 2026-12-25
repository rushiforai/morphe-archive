// SPDX-FileCopyrightText: 2026 MadKarma <me@madkarma.top>
// SPDX-License-Identifier: AGPL-3.0-or-later

#pragma once

// ReSharper disable CppUnusedIncludeDirective
#include <android/log.h>

#include <atomic>
// ReSharper restore CppUnusedIncludeDirective

// Set from the patch's diagnostics option right after loading. When off, nothing is logged.
inline constinit std::atomic diagnostics{false};

inline bool diagnostics_enabled() { return diagnostics.load(std::memory_order_relaxed); }

#define LOG(priority, ...)                                                                    \
    do {                                                                                      \
        if (diagnostics_enabled())                                                            \
            __android_log_print(priority, "IdentityCrisis", __VA_ARGS__);                    \
    } while (false)

#define LOG_DEBUG(...) LOG(ANDROID_LOG_DEBUG, __VA_ARGS__)
#define LOG_INFO(...) LOG(ANDROID_LOG_INFO, __VA_ARGS__)
#define LOG_WARN(...) LOG(ANDROID_LOG_WARN, __VA_ARGS__)
#define LOG_ERROR(...) LOG(ANDROID_LOG_ERROR, __VA_ARGS__)

// Admits only the first events of a frequent kind, so hot paths cannot flood logcat.
inline bool admit_event(std::atomic<unsigned> &count, const unsigned limit, const char *const kind) {
    if (!diagnostics_enabled()) return false;

    const unsigned number = count.fetch_add(1, std::memory_order_relaxed) + 1;
    if (number == limit + 1) LOG_DEBUG("Later %s are not logged", kind);
    return number <= limit;
}
