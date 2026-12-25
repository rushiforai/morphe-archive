// SPDX-FileCopyrightText: 2026 MadKarma <me@madkarma.top>
// SPDX-License-Identifier: AGPL-3.0-or-later

// What the raw redirect logs about each trapped syscall.

// ReSharper disable CppUnusedIncludeDirective
#include "redirect/raw_redirect_events.h"
#include "logging.h"
#include <sys/syscall.h>
#include <unistd.h>
#include <algorithm>
#include <array>
#include <climits>
#include <cstdio>
// ReSharper restore CppUnusedIncludeDirective

namespace identity_crisis::redirect {
    namespace {
        // Names a trapped syscall for the log, which runs on the logger thread.
        const char *syscall_name(const int number) {
            if (number == __NR_readlinkat) return "readlinkat";
            if (number == __NR_read) return "read";
            if (number == __NR_pread64) return "pread64";
#ifdef __NR_preadv
            if (number == __NR_preadv) return "preadv";
#endif
#ifdef __NR_preadv2
            if (number == __NR_preadv2) return "preadv2";
#endif
            if (number == __NR_close) return "close";
            if (number == __NR_mprotect) return "mprotect";
#ifdef __NR_mmap
            if (number == __NR_mmap) return "mmap";
#endif
#ifdef __NR_mmap2
            if (number == __NR_mmap2) return "mmap2";
#endif
#ifdef __NR_lseek
            if (number == __NR_lseek) return "lseek";
#endif
#ifdef __NR__llseek
            if (number == __NR__llseek) return "_llseek";
#endif
            if (number == __NR_fstat) return "fstat";
#ifdef __NR_open
            if (number == __NR_open) return "open";
#endif
#ifdef __NR_readlink
            if (number == __NR_readlink) return "readlink";
#endif
#ifdef __NR_fstat64
            if (number == __NR_fstat64) return "fstat64";
#endif
#ifdef __NR_newfstatat
            if (number == __NR_newfstatat) return "newfstatat";
#endif
#ifdef __NR_fstatat64
            if (number == __NR_fstatat64) return "fstatat64";
#endif
            return "openat";
        }

        // Records the descriptor, position and length a trapped call used, so a logged read can be
        // compared with the APK's own structure.
        void describe_transfer(const int number, const syscall_arguments &arguments, syscall_event &event) {
            event.descriptor = -1;
            event.offset = -1;
            event.length = -1;
            event.whence = -1;

            if (number == __NR_read || number == __NR_pread64) {
                event.descriptor = static_cast<int>(arguments.first);
                event.length = arguments.third;
                if (number == __NR_pread64) event.offset = arguments.fourth;
                return;
            }

            if (is_preadv_syscall(number)) {
                event.descriptor = static_cast<int>(arguments.first);
                // The length is an iovec count here; the kernel sums the entries.
                event.offset = arguments.fourth;
                event.length = arguments.third;
                return;
            }

            if (is_mmap_syscall(number)) {
                event.descriptor = static_cast<int>(arguments.fifth);
                event.length = arguments.second;
#ifdef __aarch64__
                event.offset = arguments.sixth;
#else
                // mmap2 offsets are in 4096-byte units, also on larger pages.
                event.offset = arguments.sixth << 12;
#endif
                return;
            }

            if (is_fstat_syscall(number)) {
                event.descriptor = static_cast<int>(arguments.first);
                return;
            }

#ifdef __NR_lseek
            if (number == __NR_lseek) {
                event.descriptor = static_cast<int>(arguments.first);
                event.offset = arguments.second;
                event.whence = static_cast<int>(arguments.third);
            }
#endif
#ifdef __NR__llseek
            if (number == __NR__llseek) {
                event.descriptor = static_cast<int>(arguments.first);
                event.offset = (static_cast<uint64_t>(static_cast<uint32_t>(arguments.second)) << 32U) |
                               static_cast<uint32_t>(arguments.third);
                event.whence = static_cast<int>(arguments.fifth);
            }
#endif
        }

        // Names the target of a descriptor the trapped call used. It reads as empty once the caller
        // closed the descriptor before this thread ran.
        void describe_descriptor(const int descriptor, char *const buffer, const size_t capacity) {
            // readlink does not terminate the path; leaving the last byte zero does.
            std::fill_n(buffer, capacity, '\0');
            if (descriptor < 0) return;

            std::array<char, 64> link{};
            if (const int formatted = snprintf(link.data(), link.size(), "/proc/self/fd/%d", descriptor);
                formatted <= 0 || static_cast<size_t>(formatted) >= link.size())
                return;

            // The name stays empty when readlink fails.
            if (readlink(link.data(), buffer, capacity - 1) < 0) buffer[0] = '\0';
        }
    } // namespace

    syscall_event describe_event(const int syscall, const long result, const int mapping,
                                 const syscall_arguments &arguments, const uintptr_t caller) {
        syscall_event event{
            .syscall = syscall,
            .result = result,
            .mapping = mapping,
            .descriptor = -1,
            .offset = -1,
            .length = -1,
            .whence = -1,
            .caller = caller,
            .path = {},
            .protection = -1,
        };

        describe_transfer(syscall, arguments, event);
        if (is_open_syscall(syscall)) {
#ifdef __NR_open
            const long path = syscall == __NR_open ? arguments.first : arguments.second;
#else
            const long path = arguments.second;
#endif
            // The path starts zeroed, so leaving its last byte unread keeps it terminated.
            read_path(reinterpret_cast<const char *>(path), std::span(event.path).first(event.path.size() - 1));
        }
        if (syscall == __NR_mprotect) {
            event.offset = arguments.first;
            event.length = arguments.second;
            event.protection = static_cast<int>(arguments.third);
        }
        return event;
    }

    void log_event(const syscall_event &event) {
        const char *const action = event.mapping >= 0 ? "redirected" : "preserved";
        std::array<char, PATH_MAX> target;
        describe_descriptor(event.descriptor, target.data(), target.size());

        if (event.path.front() != '\0') {
            LOG_INFO("Raw %s %s: caller %p, path %s, mapping %d, kernel result %ld", syscall_name(event.syscall),
                     action, reinterpret_cast<void *>(event.caller), event.path.data(), event.mapping, event.result);
            return;
        }

        if (event.protection >= 0) {
            LOG_INFO("Raw mprotect: caller %p, [%#lx +%#lx] protection %d, kernel result %ld",
                     reinterpret_cast<void *>(event.caller), event.offset, event.length, event.protection,
                     event.result);
            return;
        }

        if (event.length >= 0) {
            LOG_INFO("Raw %s %s: caller %p, fd %d -> %s, offset %ld, length %ld, mapping %d, "
                     "kernel result %ld",
                     syscall_name(event.syscall), action,
                     reinterpret_cast<void *>(event.caller), event.descriptor, target.data(),
                     event.offset, event.length, event.mapping, event.result);
            return;
        }

        if (event.whence >= 0) {
            LOG_INFO("Raw %s %s: caller %p, fd %d -> %s, offset %ld, whence %d, mapping %d, "
                     "kernel result %ld",
                     syscall_name(event.syscall), action,
                     reinterpret_cast<void *>(event.caller), event.descriptor, target.data(),
                     event.offset, event.whence, event.mapping, event.result);
            return;
        }

        if (event.descriptor >= 0) {
            LOG_INFO("Raw %s %s: caller %p, fd %d -> %s, mapping %d, kernel result %ld",
                     syscall_name(event.syscall), action,
                     reinterpret_cast<void *>(event.caller), event.descriptor, target.data(),
                     event.mapping, event.result);
            return;
        }

        LOG_INFO("Raw %s %s: caller %p, mapping %d, kernel result %ld", syscall_name(event.syscall),
                 action, reinterpret_cast<void *>(event.caller), event.mapping, event.result);
    }
} // namespace identity_crisis::redirect
