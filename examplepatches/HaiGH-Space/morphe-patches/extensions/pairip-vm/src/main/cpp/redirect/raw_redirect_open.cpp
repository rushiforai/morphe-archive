// SPDX-FileCopyrightText: 2026 MadKarma <me@madkarma.top>
// SPDX-License-Identifier: AGPL-3.0-or-later

// ReSharper disable CppUnusedIncludeDirective
#include "redirect/raw_redirect_internal.h"
#include <fcntl.h>
#include <sys/syscall.h>
#include <array>
#include <charconv>
#include <climits>
#include <optional>
#include <string_view>
#include <utility>
// ReSharper restore CppUnusedIncludeDirective

namespace identity_crisis::redirect {
    namespace {
        // Moves an APK descriptor the served-reads redirect opened to where the filter traps reads.
        long move_to_served_range(const long descriptor, const long flags) {
            const bool close_on_exec =
                (static_cast<unsigned long>(flags) & static_cast<unsigned long>(O_CLOEXEC)) != 0;
            const long moved = identity_crisis_raw_syscall(__NR_fcntl, descriptor,
                                                           close_on_exec ? F_DUPFD_CLOEXEC : F_DUPFD,
                                                           served_descriptor_floor, 0, 0, 0);
            if (moved < 0) return descriptor;

            identity_crisis_raw_syscall(__NR_close, descriptor, 0, 0, 0, 0, 0);
            return moved;
        }

        // The file and process of a /proc/<self or pid>/{maps,status} path the snapshots serve.
        std::optional<std::pair<proc_file, int>> proc_request(const redirect_state &state, std::string_view path) {
            const auto terminator = path.find('\0');
            if (terminator == std::string_view::npos) return std::nullopt;

            path = path.substr(0, terminator);
            if (!path.starts_with("/proc/")) return std::nullopt;
            path.remove_prefix(6);

            const auto separator = path.find('/');
            if (separator == std::string_view::npos) return std::nullopt;

            const auto identity = path.substr(0, separator);
            const auto file = path.substr(separator + 1);
            if (file != "maps" && file != "status") return std::nullopt;

            const auto requested = file == "maps" ? proc_file::maps : proc_file::status;
            const auto current_process = static_cast<int>(identity_crisis_raw_syscall(__NR_getpid, 0, 0, 0, 0, 0, 0));
            if (identity == "self") return std::pair{requested, current_process};

            int process = 0;
            if (const auto [parsed_end, parse_error] =
                    std::from_chars(identity.data(), identity.data() + identity.size(), process);
                parse_error != std::errc{} || parsed_end != identity.data() + identity.size() ||
                (process != current_process && process != state.installing_process))
                return std::nullopt;
            return std::pair{requested, process};
        }
    } // namespace

    // Replays a trapped open against the mapped replacement path.
    long redirect_open(const redirect_state &state, const int number, const syscall_arguments &arguments,
                       int &mapping) {
        const bool has_directory = number == __NR_openat;
        const auto *const requested_path =
            reinterpret_cast<const char *>(has_directory ? arguments.second : arguments.first);

        // Zeroing would cost a full PATH_MAX write per trapped open; read_path fills what is used.
        std::array<char, PATH_MAX> copied;
        const long length = read_path(requested_path, std::span(copied));
        mapping = find_mapping(state, copied.data(), length);

        // find_mapping returns a validated path-table index, or -1 for an unmatched path.
        const char *const path = mapping >= 0 && !state.redirect_file_contents
                                     ? element_at(state.paths, static_cast<size_t>(mapping)).replacement
                                     : requested_path;

        const long result =
            has_directory ? identity_crisis_raw_syscall(__NR_openat, arguments.first, reinterpret_cast<long>(path),
                                                  arguments.third, arguments.fourth, replay_marker, 0)
                          : identity_crisis_raw_syscall(number, reinterpret_cast<long>(path), arguments.second,
                                                  arguments.third, 0, replay_marker, 0);

        if (result >= 0 && mapping >= 0 && state.trap_served_reads_only)
            return move_to_served_range(result, has_directory ? arguments.third : arguments.second);
        if (result < 0 || !std::cmp_less(result, state.descriptor_count)) return result;

        const auto slot = static_cast<size_t>(result);
        if (const auto previous = state.proc_descriptors.slot(slot).exchange(-1, std::memory_order_acq_rel);
            previous >= 0)
            identity_crisis_raw_syscall(__NR_close, previous, 0, 0, 0, 0, 0);

        if (state.snapshot_proc_file == nullptr || length <= 0) return result;

        const auto request = proc_request(state, std::string_view(copied.data(), static_cast<size_t>(length)));
        if (!request) return result;

        const int snapshot = state.snapshot_proc_file(request->first, request->second);

        if (snapshot >= 0) {
            state.proc_descriptors.slot(slot).store(snapshot, std::memory_order_release);
            return result;
        }

        identity_crisis_raw_syscall(__NR_close, result, 0, 0, 0, 0, 0);
        return snapshot;
    }

} // namespace identity_crisis::redirect
