// SPDX-FileCopyrightText: 2026 MadKarma <me@madkarma.top>
// SPDX-License-Identifier: AGPL-3.0-or-later

// The libc metadata and link hooks, and the same calls made through libc's syscall().

// ReSharper disable CppUnusedIncludeDirective
// The kernel's stat layouts must be declared before libc's stat header.
#include "redirect/kernel_stat.h"

#include "import_file_identity.h"

#include <sys/stat.h>
#include <sys/syscall.h>
#include <sys/types.h>
#include <unistd.h>

#include <algorithm>
#include <array>
#include <climits>

#include "bytehook.h"
// ReSharper restore CppUnusedIncludeDirective

namespace identity_crisis::imports {
    namespace {
        // The proxies also serve the 64-bit symbols: bionic's stat64 has the same layout. Readers
        // such as libzip size the file by path before reading it through a redirected open.
        int stat_proxy(const char *const pathname, struct stat *const buffer) {
            BYTEHOOK_STACK_SCOPE();
            const metadata_scope scope(BYTEHOOK_RETURN_ADDRESS());
            const int result = BYTEHOOK_CALL_PREV(stat_proxy, pathname, buffer);
            if (result == 0) describe_as_installed(*buffer, true, metadata_scope::caller());
            return result;
        }

        int lstat_proxy(const char *const pathname, struct stat *const buffer) {
            BYTEHOOK_STACK_SCOPE();
            const metadata_scope scope(BYTEHOOK_RETURN_ADDRESS());
            const int result = BYTEHOOK_CALL_PREV(lstat_proxy, pathname, buffer);
            if (result == 0) describe_as_installed(*buffer, true, metadata_scope::caller());
            return result;
        }

        // An empty path with AT_EMPTY_PATH describes the descriptor, like fstat.
        bool names_path(const char *const pathname) { return pathname != nullptr && *pathname != '\0'; }

        int fstatat_proxy(const int directory, const char *const pathname, struct stat *const buffer,
                          const int flags) {
            BYTEHOOK_STACK_SCOPE();
            const metadata_scope scope(BYTEHOOK_RETURN_ADDRESS());
            const int result = BYTEHOOK_CALL_PREV(fstatat_proxy, directory, pathname, buffer, flags);
            if (result == 0)
                describe_as_installed(*buffer, names_path(pathname), metadata_scope::caller());
            return result;
        }

        int fstat_proxy(const int descriptor, struct stat *const buffer) {
            BYTEHOOK_STACK_SCOPE();
            const metadata_scope scope(BYTEHOOK_RETURN_ADDRESS());
            const int result = BYTEHOOK_CALL_PREV(fstat_proxy, descriptor, buffer);
            if (result == 0) describe_as_installed(*buffer, false, metadata_scope::caller());
            return result;
        }

        ssize_t readlink_proxy(const char *const pathname, char *const buffer, const size_t size) {
            BYTEHOOK_STACK_SCOPE();
            // libc's readlink forwards to its own readlinkat import, which follows this caller.
            const metadata_scope scope(BYTEHOOK_RETURN_ADDRESS());
            std::array<char, PATH_MAX> target;
            const ssize_t length = BYTEHOOK_CALL_PREV(readlink_proxy, pathname, target.data(),
                                                      target.size());
            return mask_link_target(length, target.data(), buffer, size, metadata_scope::caller());
        }

        ssize_t readlinkat_proxy(const int directory, const char *const pathname, char *const buffer,
                                 const size_t size) {
            BYTEHOOK_STACK_SCOPE();
            const metadata_scope scope(BYTEHOOK_RETURN_ADDRESS());
            std::array<char, PATH_MAX> target;
            const ssize_t length = BYTEHOOK_CALL_PREV(readlinkat_proxy, directory, pathname,
                                                      target.data(), target.size());
            return mask_link_target(length, target.data(), buffer, size, metadata_scope::caller());
        }

        // FORTIFY builds call this checked entry point when the buffer size is known.
        ssize_t readlink_chk_proxy(const char *const pathname, char *const buffer, const size_t size,
                                   const size_t buffer_size) {
            BYTEHOOK_STACK_SCOPE();
            const metadata_scope scope(BYTEHOOK_RETURN_ADDRESS());
            std::array<char, PATH_MAX> target;
            const ssize_t length = BYTEHOOK_CALL_PREV(readlink_chk_proxy, pathname, target.data(),
                                                      target.size(), target.size());
            return mask_link_target(length, target.data(), buffer, std::min(size, buffer_size),
                                    metadata_scope::caller());
        }

        const auto hooks = std::to_array<import_hook>({
            {.symbol = "stat", .proxy = reinterpret_cast<void *>(stat_proxy)},
            {.symbol = "stat64", .proxy = reinterpret_cast<void *>(stat_proxy)},
            {.symbol = "lstat", .proxy = reinterpret_cast<void *>(lstat_proxy)},
            {.symbol = "lstat64", .proxy = reinterpret_cast<void *>(lstat_proxy)},
            {.symbol = "fstatat", .proxy = reinterpret_cast<void *>(fstatat_proxy)},
            {.symbol = "fstatat64", .proxy = reinterpret_cast<void *>(fstatat_proxy)},
            {.symbol = "fstat", .proxy = reinterpret_cast<void *>(fstat_proxy)},
            {.symbol = "fstat64", .proxy = reinterpret_cast<void *>(fstat_proxy)},
            {.symbol = "readlink", .proxy = reinterpret_cast<void *>(readlink_proxy)},
            {.symbol = "readlinkat", .proxy = reinterpret_cast<void *>(readlinkat_proxy)},
            {.symbol = "__readlink_chk", .proxy = reinterpret_cast<void *>(readlink_chk_proxy)},
        });

        // The raw metadata syscalls whose buffer has libc's struct stat layout. 32-bit Android's
        // plain fstat fills an older layout, which bionic never uses.
#ifdef __NR_newfstatat
        constexpr long fstat_syscall = __NR_fstat;
        constexpr long fstatat_syscall = __NR_newfstatat;
        static_assert(sizeof(identity_crisis_kernel_stat) == sizeof(struct stat));
#else
        constexpr long fstat_syscall = __NR_fstat64;
        constexpr long fstatat_syscall = __NR_fstatat64;
        static_assert(sizeof(identity_crisis_kernel_stat64) == sizeof(struct stat));
#endif

        long forward_stat_syscall(const long number, const std::array<long, 6> &arguments,
                                  const syscall_forwarder forward) {
            const bool at = number == fstatat_syscall;
            const long result = forward(number, arguments);
            if (result != 0) return result;

            const bool by_path = at && names_path(reinterpret_cast<const char *>(arguments.at(1)));
            auto *const buffer = reinterpret_cast<struct stat *>(arguments.at(at ? 2 : 1));
            describe_as_installed(*buffer, by_path, metadata_scope::caller());
            return result;
        }

        // Reads the link into a full buffer, so a short caller buffer cannot hide the replacement.
        long forward_link_syscall(const long number, const std::array<long, 6> &arguments,
                                  const syscall_forwarder forward) {
            const size_t buffer_index = number == __NR_readlinkat ? 2 : 1;
            std::array<char, PATH_MAX> target;
            std::array<long, 6> replay = arguments;
            replay.at(buffer_index) = reinterpret_cast<long>(target.data());
            replay.at(buffer_index + 1) = static_cast<long>(target.size());

            const long length = forward(number, replay);
            return mask_link_target(length, target.data(),
                                    reinterpret_cast<char *>(arguments.at(buffer_index)),
                                    static_cast<size_t>(arguments.at(buffer_index + 1)),
                                    metadata_scope::caller());
        }

        bool is_link_syscall(const long number) {
#ifdef __NR_readlink
            if (number == __NR_readlink) return true;
#endif
            return number == __NR_readlinkat;
        }
    } // namespace

    std::span<const import_hook> metadata_hooks() { return hooks; }

    std::optional<long> forward_metadata_syscall(const void *const caller, const long number,
                                                 const std::array<long, 6> &arguments,
                                                 const syscall_forwarder forward) {
        const bool stat_syscall = number == fstat_syscall || number == fstatat_syscall;
        if (!stat_syscall && !is_link_syscall(number)) return std::nullopt;

        const metadata_scope scope(caller);
        return stat_syscall ? forward_stat_syscall(number, arguments, forward)
                            : forward_link_syscall(number, arguments, forward);
    }
} // namespace identity_crisis::imports
