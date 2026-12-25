// SPDX-FileCopyrightText: 2026 MadKarma <me@madkarma.top>
// SPDX-License-Identifier: AGPL-3.0-or-later

// ReSharper disable CppUnusedIncludeDirective
#include "redirect/raw_redirect_events.h"
#include "redirect/raw_redirect_internal.h"
#include <fcntl.h>
#include <pthread.h>
#include <sys/syscall.h>
#include <unistd.h>
#include <array>
#include <cerrno>
// ReSharper restore CppUnusedIncludeDirective

namespace identity_crisis::redirect {
    namespace {
        // Bound redirected and preserved events independently.
        constexpr unsigned reported_event_limit = 256;

        void log_syscall_events(const int descriptor) {
            syscall_event event{};
            while (true) {
                const ssize_t length = read(descriptor, &event, sizeof(event));
                if (length < 0 && errno == EINTR) continue;
                if (length != sizeof(event)) break;

                log_event(event);
            }

            close(descriptor);
        }
    } // namespace

    // Without a logger thread the handler reports nothing.
    void start_event_logger(redirect_state &state) {
        std::array<int, 2> descriptors{};
        if (pipe2(descriptors.data(), O_CLOEXEC) != 0) return;

        // A full pipe must drop events rather than block the trapped thread.
        pthread_t logger{};
        const auto [read_pipe, write_pipe] = descriptors;
        if (fcntl(write_pipe, F_SETFL, O_NONBLOCK) == 0 &&
            pthread_create(
                &logger, nullptr,
                [](void *const descriptor_argument) -> void * {
                    // intptr_t is wider than int on 64-bit ABIs.
                    // ReSharper disable once CppRedundantCastExpression
                    log_syscall_events(static_cast<int>(reinterpret_cast<intptr_t>(descriptor_argument)));
                    return nullptr;
                },
                reinterpret_cast<void *>(static_cast<intptr_t>(read_pipe))) == 0) {

            pthread_detach(logger);

            state.event_pipe.store(write_pipe, std::memory_order_relaxed);

            return;
        }

        close(read_pipe);
        close(write_pipe);
    }

    // Hands the event to the logger thread. A full pipe drops it.
    void report_event(redirect_state &state, const int syscall, const long result, const int mapping,
                      const syscall_arguments &arguments, const uintptr_t caller) {
        const int event_pipe = state.event_pipe.load(std::memory_order_relaxed);
        if (event_pipe < 0) return;

        if (auto &counter = mapping >= 0 ? state.redirected_events : state.preserved_events;
            counter.fetch_add(1, std::memory_order_relaxed) >= reported_event_limit)
            return;

        const syscall_event event = describe_event(syscall, result, mapping, arguments, caller);
        identity_crisis_raw_syscall(__NR_write, event_pipe, reinterpret_cast<long>(&event), sizeof(event), 0, 0, 0);
    }

} // namespace identity_crisis::redirect
