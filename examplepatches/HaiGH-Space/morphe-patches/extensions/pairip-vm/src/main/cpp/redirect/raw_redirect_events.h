// SPDX-FileCopyrightText: 2026 MadKarma <me@madkarma.top>
// SPDX-License-Identifier: AGPL-3.0-or-later

#pragma once

// ReSharper disable CppUnusedIncludeDirective
#include <array>

#include "redirect/raw_redirect_internal.h"
// ReSharper restore CppUnusedIncludeDirective

namespace identity_crisis::redirect {
    // A trapped syscall, as the signal handler hands it to the logger thread.
    struct syscall_event {
        int syscall;
        long result;
        // A negative index means the original path was preserved.
        int mapping;
        // The descriptor, position and length the trapped call used, when it has them.
        int descriptor;
        long offset;
        long length;
        int whence;
        uintptr_t caller;
        // The path an open asked for, or the protection a mprotect set; empty or -1 otherwise.
        std::array<char, 256> path;
        int protection;
    };

    // The event for [syscall], with the descriptor, position and length [arguments] carry. Safe to
    // call on the signal stack.
    syscall_event describe_event(int syscall, long result, int mapping, const syscall_arguments &arguments,
                                 uintptr_t caller);

    // Logs [event]; runs on the logger thread.
    void log_event(const syscall_event &event);
} // namespace identity_crisis::redirect
