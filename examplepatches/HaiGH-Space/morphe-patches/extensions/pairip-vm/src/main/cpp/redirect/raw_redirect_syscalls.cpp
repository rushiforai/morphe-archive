// SPDX-FileCopyrightText: 2026 MadKarma <me@madkarma.top>
// SPDX-License-Identifier: AGPL-3.0-or-later

// Which kind of file access a trapped syscall number is, for this ABI.

// ReSharper disable CppUnusedIncludeDirective
#include "redirect/raw_redirect_internal.h"
#include <sys/syscall.h>
#include <array>
#include <algorithm>
// ReSharper restore CppUnusedIncludeDirective

namespace identity_crisis::redirect {
    bool is_open_syscall(const int number) {
#ifdef __NR_open
        return number == __NR_openat || number == __NR_open;
#else
        return number == __NR_openat;
#endif
    }

    bool is_readlink_syscall(const int number) {
#ifdef __NR_readlink
        return number == __NR_readlinkat || number == __NR_readlink;
#else
        return number == __NR_readlinkat;
#endif
    }

    bool is_fstat_syscall(const int number) {
#ifdef __NR_fstat64
        return number == __NR_fstat || number == __NR_fstat64;
#else
        return number == __NR_fstat;
#endif
    }

    bool is_fstatat_syscall(const int number) {
        constexpr auto syscalls = std::to_array({
#ifdef __NR_newfstatat
            __NR_newfstatat,
#endif
#ifdef __NR_fstatat64
            __NR_fstatat64,
#endif
        });
        return std::ranges::contains(syscalls, number);
    }

    bool is_mmap_syscall(const int number) {
#ifdef __aarch64__
        return number == __NR_mmap;
#else
        return number == __NR_mmap2;
#endif
    }

    bool is_preadv_syscall(const int number) {
#ifdef __aarch64__
        // The 32-bit ABI splits the offset across two arguments, so only the 64-bit one is exact.
#ifdef __NR_preadv
        if (number == __NR_preadv) return true;
#endif
#ifdef __NR_preadv2
        if (number == __NR_preadv2) return true;
#endif
#else
        static_cast<void>(number);
#endif
        return false;
    }
} // namespace identity_crisis::redirect
